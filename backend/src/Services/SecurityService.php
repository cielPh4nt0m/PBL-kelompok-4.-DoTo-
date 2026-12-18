<?php

declare(strict_types=1);

namespace App\Services;

use App\Controllers\MeController;
use App\Database;
use App\Http\ConflictException;
use App\Http\ValidationException;
use App\Repositories\ApiTokenRepository;
use App\Repositories\SecurityAuditRepository;
use App\Repositories\UserRepository;
use App\Support\Totp;

final class SecurityService
{
    /**
     * @return array{secret:string,otpauthUrl:string}
     */
    public static function setupTwoFactor(array $user, ?string $ip = null): array
    {
        if (!empty($user['google_sub']) && empty($user['password_hash'])) {
            throw new ValidationException('2FA is managed by Google');
        }
        if ((bool) ($user['two_factor_enabled'] ?? false)) {
            throw new ConflictException('Two-factor authentication is already enabled');
        }

        $secret = Totp::generateSecret();
        UserRepository::updateFields(Database::connection(), $user['id'], [
            'two_factor_pending_secret' => $secret,
        ]);

        return [
            'secret' => $secret,
            'otpauthUrl' => Totp::otpauthUrl($user['email'], $secret),
        ];
    }

    /**
     * @return array{enabled:bool,backupCodes:string[]}
     */
    public static function enableTwoFactor(array $user, string $code, ?string $ip = null): array
    {
        $pdo = Database::connection();
        $pending = $user['two_factor_pending_secret'] ?? null;
        if (!is_string($pending) || $pending === '') {
            throw new ValidationException('Run 2FA setup first');
        }

        if (!Totp::verify($pending, $code)) {
            SecurityAuditRepository::record($pdo, $user['id'], 'twofa_enable', 'failed', 'kode salah', $ip);
            throw new ValidationException('Invalid authentication code', ['code' => 'Invalid authentication code']);
        }

        $codes = Totp::generateBackupCodes(8);
        UserRepository::updateFields($pdo, $user['id'], [
            'two_factor_enabled' => 1,
            'two_factor_secret' => $pending,
            'two_factor_pending_secret' => null,
            'two_factor_backup_codes' => json_encode($codes['hashes']),
        ]);

        SecurityAuditRepository::record($pdo, $user['id'], 'twofa_enable', 'ok', null, $ip);

        return [
            'enabled' => true,
            'backupCodes' => $codes['plain'],
        ];
    }

    /**
     * @return array{enabled:bool}
     */
    public static function disableTwoFactor(array $user, string $code, ?string $ip = null): array
    {
        $pdo = Database::connection();
        if (!(bool) ($user['two_factor_enabled'] ?? false)) {
            throw new ConflictException('Two-factor authentication is not enabled');
        }

        $secret = (string) ($user['two_factor_secret'] ?? '');
        $valid = $secret !== '' && Totp::verify($secret, $code);

        if (!$valid) {
            $hashes = json_decode((string) ($user['two_factor_backup_codes'] ?? '[]'), true);
            $valid = is_array($hashes) && Totp::consumeBackupCode($hashes, $code) !== null;
        }

        if (!$valid) {
            SecurityAuditRepository::record($pdo, $user['id'], 'twofa_disable', 'failed', 'kode salah', $ip);
            throw new ValidationException('Invalid authentication code', ['code' => 'Invalid authentication code']);
        }

        UserRepository::updateFields($pdo, $user['id'], [
            'two_factor_enabled' => 0,
            'two_factor_secret' => null,
            'two_factor_pending_secret' => null,
            'two_factor_backup_codes' => null,
        ]);

        SecurityAuditRepository::record($pdo, $user['id'], 'twofa_disable', 'ok', null, $ip);

        return ['enabled' => false];
    }

    public static function verifyLoginSecondFactor(array $user, string $code, ?string $ip = null): bool
    {
        $pdo = Database::connection();
        $secret = (string) ($user['two_factor_secret'] ?? '');

        if ($secret !== '' && Totp::verify($secret, $code)) {
            SecurityAuditRepository::record($pdo, $user['id'], 'login_2fa', 'ok', 'totp', $ip);
            return true;
        }

        $hashes = json_decode((string) ($user['two_factor_backup_codes'] ?? '[]'), true);
        if (is_array($hashes)) {
            $remaining = Totp::consumeBackupCode($hashes, $code);
            if ($remaining !== null) {
                UserRepository::updateFields($pdo, $user['id'], [
                    'two_factor_backup_codes' => json_encode($remaining),
                ]);
                SecurityAuditRepository::record($pdo, $user['id'], 'login_2fa', 'ok', 'backup_code', $ip);
                return true;
            }
        }

        SecurityAuditRepository::record($pdo, $user['id'], 'login_2fa', 'failed', 'kode salah', $ip);
        return false;
    }

    public static function logoutAll(string $userId, ?string $ip = null): int
    {
        $pdo = Database::connection();
        $version = UserRepository::incrementSessionVersion($pdo, $userId);
        SecurityAuditRepository::record($pdo, $userId, 'logout_all', 'ok', null, $ip);
        return $version;
    }

    /**
     * @return array{sent:bool,email?:string,cooldown?:bool,expiresInSeconds:int,cooldownSeconds:int}
     */
    public static function requestPasswordReset(array $user, ?string $ip = null): array
    {
        $res = EmailOtpService::issueAndSend(
            $user,
            EmailOtpService::PURPOSE_PASSWORD_RESET,
            $ip,
            true
        );

        SecurityAuditRepository::record(
            Database::connection(),
            $user['id'],
            'password_reset_request',
            'ok',
            'security_panel',
            $ip
        );

        return $res;
    }

    public static function exportAccount(array $user, ?string $ip = null): array
    {
        $pdo = Database::connection();

        $profile = MeController::toMeDTO($user) + ['createdAt' => (int) $user['created_at']];

        $projStmt = $pdo->prepare(
            'SELECT p.`key`, p.name, m.joined_at, p.created_by
             FROM project_members m
             JOIN projects p ON p.id = m.project_id
             WHERE m.user_id = :user_id
             ORDER BY m.joined_at DESC'
        );
        $projStmt->execute(['user_id' => $user['id']]);
        $projects = array_map(static fn (array $p): array => [
            'key' => $p['key'],
            'name' => $p['name'],
            'joinedAt' => (int) $p['joined_at'],
            'isCreator' => $p['created_by'] === $user['id'],
        ], $projStmt->fetchAll());

        $taskStmt = $pdo->prepare(
            'SELECT * FROM v_task_detail
             WHERE created_by = :uid1
                OR assignee_id = :uid2
                OR description LIKE :meta_prefix
             ORDER BY updated_at DESC'
        );
        $taskStmt->execute([
            'uid1' => $user['id'],
            'uid2' => $user['id'],
            'meta_prefix' => '%<!--doto-meta:%',
        ]);

        $tasks = [];
        foreach ($taskStmt->fetchAll() as $row) {
            if ($row['created_by'] !== $user['id']
                && $row['assignee_id'] !== $user['id']
                && !self::isTargetedInMeta($row['description'] ?? null, $user)
            ) {
                continue;
            }
            $tasks[] = TaskService::toTaskDTO($pdo, $row);
        }

        $actStmt = $pdo->prepare(
            'SELECT * FROM v_task_history_detail
             WHERE actor_user_id = :user_id
             ORDER BY created_at DESC
             LIMIT 500'
        );
        $actStmt->execute(['user_id' => $user['id']]);
        $activity = array_map(
            static fn (array $r): array => TaskService::toHistoryDTO($r),
            $actStmt->fetchAll()
        );

        SecurityAuditRepository::record($pdo, $user['id'], 'data_export', 'ok', null, $ip);

        return [
            'exportedAt' => gmdate('c'),
            'profile' => $profile,
            'projects' => $projects,
            'tasks' => $tasks,
            'activity' => $activity,
        ];
    }

    public static function deleteAccount(array $user, string $confirm, ?string $ip = null): void
    {
        $pdo = Database::connection();

        SecurityAuditRepository::record($pdo, $user['id'], 'account_delete_attempt', 'requested', null, $ip);

        if ($confirm !== $user['username']) {
            SecurityAuditRepository::record(
                $pdo,
                $user['id'],
                'account_delete',
                'failed',
                'konfirmasi username tidak cocok',
                $ip
            );
            throw new ValidationException(
                'Confirmation does not match your username',
                ['confirm' => 'Confirmation does not match your username']
            );
        }

        Database::transaction(function (\PDO $tx) use ($user, $ip): void {
            $short = substr(str_replace('-', '', $user['id']), 0, 8);
            $candidate = $short;
            $idx = 0;
            while (
                UserRepository::findByUsername($tx, 'deleted_' . $candidate) !== null
                || UserRepository::findByEmail($tx, 'deleted-' . $candidate . '@deleted.invalid') !== null
            ) {
                $idx++;
                $candidate = $short . $idx;
            }

            $nowMs = Database::nowMs();

            UserRepository::updateFields($tx, $user['id'], [
                'username' => 'deleted_' . $candidate,
                'email' => 'deleted-' . $candidate . '@deleted.invalid',
                'name' => 'Akun dihapus',
                'password_hash' => null,
                'google_sub' => null,
                'role' => null,
                'bio' => null,
                'team_key' => null,
                'email_verified' => 0,
                'avatar_data' => null,
                'visibility' => 'private',
                'two_factor_enabled' => 0,
                'two_factor_secret' => null,
                'two_factor_pending_secret' => null,
                'two_factor_backup_codes' => null,
                'email_otp_hash' => null,
                'email_otp_purpose' => null,
                'email_otp_expires_at' => null,
                'email_otp_attempts' => 0,
                'email_otp_sent_at' => null,
                'deleted_at' => $nowMs,
                'session_version' => (int) ($user['session_version'] ?? 1) + 1,
            ]);

            ApiTokenRepository::revokeAllByUser($tx, $user['id'], $nowMs);
            $tx->prepare('DELETE FROM notification_preferences WHERE user_id = ?')->execute([$user['id']]);
            SecurityAuditRepository::record(
                $tx,
                $user['id'],
                'account_delete',
                'ok',
                'username lama: ' . $user['username'],
                $ip
            );
        });
    }

    private static function isTargetedInMeta(?string $description, array $user): bool
    {
        if ($description === null || $description === '') {
            return false;
        }
        $marker = '<!--doto-meta:';
        $pos = strrpos($description, $marker);
        if ($pos === false || !str_ends_with($description, '-->')) {
            return false;
        }
        $rawJson = substr($description, $pos + strlen($marker), -3);
        $meta = json_decode($rawJson, true);
        if (!is_array($meta) || !isset($meta['to']) || !is_string($meta['to'])) {
            return false;
        }
        $to = strtolower(trim($meta['to']));
        return $to !== '' && (
            $to === strtolower((string) $user['username'])
            || $to === strtolower((string) $user['name'])
        );
    }
}
