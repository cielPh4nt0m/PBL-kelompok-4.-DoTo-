<?php

declare(strict_types=1);

namespace App\Services;

use App\Database;
use App\Http\HttpException;
use App\Http\NotFoundException;
use App\Http\ValidationException;
use App\Repositories\SecurityAuditRepository;
use App\Repositories\UserRepository;
use App\Support\Mailer;
use App\Support\Token;

final class EmailOtpService
{
    public const PURPOSE_PASSWORD_RESET = 'password_reset';
    public const PURPOSE_EMAIL_VERIFY = 'email_verify';

    public const TTL_MS = 600_000;
    public const COOLDOWN_MS = 60_000;
    public const MAX_ATTEMPTS = 5;

    public static function normalizeCode(string $raw): string
    {
        return preg_replace('/[\s-]+/', '', trim($raw)) ?? '';
    }

    /**
     * @return array{sent:bool,email?:string,cooldown?:bool,expiresInSeconds:int,cooldownSeconds:int}
     */
    public static function issueAndSend(
        array $user,
        string $purpose,
        ?string $ip = null,
        bool $throwOnCooldown = true
    ): array {
        if (!in_array($purpose, [self::PURPOSE_PASSWORD_RESET, self::PURPOSE_EMAIL_VERIFY], true)) {
            throw new ValidationException('Invalid OTP purpose');
        }

        Mailer::assertConfigured();

        $pdo = Database::connection();
        $fresh = UserRepository::findById($pdo, (string) $user['id']);
        if ($fresh === null || ($fresh['deleted_at'] ?? null) !== null) {
            throw new NotFoundException('User not found');
        }

        $now = Database::nowMs();
        $sentAt = (int) ($fresh['email_otp_sent_at'] ?? 0);
        if ($sentAt > 0 && ($now - $sentAt) < self::COOLDOWN_MS) {
            if ($throwOnCooldown) {
                $waitSec = max(1, (int) ceil((self::COOLDOWN_MS - ($now - $sentAt)) / 1000));
                throw new HttpException(429, "Tunggu {$waitSec} detik sebelum meminta kode OTP baru.");
            }
            return [
                'sent' => true,
                'cooldown' => true,
                'expiresInSeconds' => (int) (self::TTL_MS / 1000),
                'cooldownSeconds' => (int) (self::COOLDOWN_MS / 1000),
            ];
        }

        $code = str_pad((string) random_int(0, 999999), 6, '0', STR_PAD_LEFT);
        UserRepository::updateFields($pdo, $fresh['id'], [
            'email_otp_hash' => self::hashCode($purpose, $fresh['id'], $code),
            'email_otp_purpose' => $purpose,
            'email_otp_expires_at' => $now + self::TTL_MS,
            'email_otp_attempts' => 0,
            'email_otp_sent_at' => $now,
        ]);

        try {
            $displayName = (string) (($fresh['name'] ?? '') !== '' ? $fresh['name'] : $fresh['username']);
            Mailer::sendOtpEmail((string) $fresh['email'], $displayName, $code, $purpose, (int) (self::TTL_MS / 60_000));
        } catch (\Throwable $e) {
            self::clearOtp($pdo, $fresh['id']);
            SecurityAuditRepository::record($pdo, $fresh['id'], 'email_otp_send', 'failed', $purpose, $ip);
            throw $e;
        }

        SecurityAuditRepository::record($pdo, $fresh['id'], 'email_otp_send', 'ok', $purpose, $ip);

        return [
            'sent' => true,
            'email' => (string) $fresh['email'],
            'expiresInSeconds' => (int) (self::TTL_MS / 1000),
            'cooldownSeconds' => (int) (self::COOLDOWN_MS / 1000),
        ];
    }

    public static function verifyCode(
        array $user,
        string $purpose,
        string $rawCode,
        bool $consume,
        ?string $ip = null
    ): void {
        if (!in_array($purpose, [self::PURPOSE_PASSWORD_RESET, self::PURPOSE_EMAIL_VERIFY], true)) {
            throw new ValidationException('Invalid OTP purpose');
        }

        $code = self::normalizeCode($rawCode);
        if (preg_match('/^\d{6}$/', $code) !== 1) {
            throw new ValidationException('Kode OTP harus 6 digit angka.', ['code' => 'Kode OTP harus 6 digit angka.']);
        }

        $pdo = Database::connection();
        $fresh = UserRepository::findById($pdo, (string) $user['id']);
        if ($fresh === null || ($fresh['deleted_at'] ?? null) !== null) {
            throw new ValidationException('Kode OTP tidak valid atau sudah kedaluwarsa.', ['code' => 'Kode OTP tidak valid atau sudah kedaluwarsa.']);
        }

        $now = Database::nowMs();
        $storedHash = $fresh['email_otp_hash'] ?? null;
        $storedPurpose = $fresh['email_otp_purpose'] ?? null;
        $expiresAt = (int) ($fresh['email_otp_expires_at'] ?? 0);
        $attempts = (int) ($fresh['email_otp_attempts'] ?? 0);

        if (
            !is_string($storedHash)
            || $storedHash === ''
            || $storedPurpose !== $purpose
            || $expiresAt < $now
            || $attempts >= self::MAX_ATTEMPTS
        ) {
            SecurityAuditRepository::record($pdo, $fresh['id'], 'email_otp_verify', 'failed', $purpose . ':expired_or_missing', $ip);
            throw new ValidationException('Kode OTP tidak valid atau sudah kedaluwarsa.', ['code' => 'Kode OTP tidak valid atau sudah kedaluwarsa.']);
        }

        $candidateHash = self::hashCode($purpose, $fresh['id'], $code);
        if (!hash_equals($storedHash, $candidateHash)) {
            $nextAttempts = $attempts + 1;
            $updates = ['email_otp_attempts' => $nextAttempts];
            if ($nextAttempts >= self::MAX_ATTEMPTS) {
                $updates['email_otp_hash'] = null;
                $updates['email_otp_purpose'] = null;
                $updates['email_otp_expires_at'] = null;
            }
            UserRepository::updateFields($pdo, $fresh['id'], $updates);
            SecurityAuditRepository::record($pdo, $fresh['id'], 'email_otp_verify', 'failed', $purpose . ':mismatch', $ip);
            throw new ValidationException('Kode OTP tidak valid atau sudah kedaluwarsa.', ['code' => 'Kode OTP tidak valid atau sudah kedaluwarsa.']);
        }

        if ($consume) {
            self::clearOtp($pdo, $fresh['id']);
            SecurityAuditRepository::record($pdo, $fresh['id'], 'email_otp_verify', 'ok', $purpose, $ip);
        }
    }

    public static function clearOtp(\PDO $pdo, string $userId): void
    {
        UserRepository::updateFields($pdo, $userId, [
            'email_otp_hash' => null,
            'email_otp_purpose' => null,
            'email_otp_expires_at' => null,
            'email_otp_attempts' => 0,
            'email_otp_sent_at' => null,
        ]);
    }

    private static function hashCode(string $purpose, string $userId, string $code): string
    {
        return Token::hash($purpose . ':' . $userId . ':' . $code);
    }
}
