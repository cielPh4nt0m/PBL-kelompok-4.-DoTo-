<?php

declare(strict_types=1);

namespace App\Support;

final class Totp
{
    private const BASE32_ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ234567';
    private const BACKUP_ALPHABET = 'abcdefghjkmnpqrstuvwxyz23456789';

    public static function generateSecret(int $bytes = 20): string
    {
        return self::base32Encode(random_bytes($bytes));
    }

    public static function base32Encode(string $raw): string
    {
        if ($raw === '') {
            return '';
        }

        $out = '';
        $buffer = 0;
        $bitsLeft = 0;
        $len = strlen($raw);

        for ($i = 0; $i < $len; $i++) {
            $buffer = ($buffer << 8) | ord($raw[$i]);
            $bitsLeft += 8;
            while ($bitsLeft >= 5) {
                $bitsLeft -= 5;
                $out .= self::BASE32_ALPHABET[($buffer >> $bitsLeft) & 0x1f];
            }
        }

        if ($bitsLeft > 0) {
            $out .= self::BASE32_ALPHABET[($buffer << (5 - $bitsLeft)) & 0x1f];
        }

        return $out;
    }

    public static function base32Decode(string $secret): string
    {
        $clean = strtoupper((string) preg_replace('/[\s-]+/', '', $secret));
        if ($clean === '') {
            return '';
        }
        if (preg_match('/^[A-Z2-7]+$/', $clean) !== 1) {
            throw new \InvalidArgumentException('Invalid Base32 secret');
        }

        $out = '';
        $buffer = 0;
        $bitsLeft = 0;
        $len = strlen($clean);

        for ($i = 0; $i < $len; $i++) {
            $val = strpos(self::BASE32_ALPHABET, $clean[$i]);
            $buffer = ($buffer << 5) | $val;
            $bitsLeft += 5;
            if ($bitsLeft >= 8) {
                $bitsLeft -= 8;
                $out .= chr(($buffer >> $bitsLeft) & 0xff);
            }
        }

        return $out;
    }

    public static function codeAt(string $secret, int $unixSeconds, int $period = 30, int $digits = 6): string
    {
        $rawKey = self::base32Decode($secret);
        $counter = pack('J', intdiv($unixSeconds, $period));
        $hash = hash_hmac('sha1', $counter, $rawKey, true);

        $offset = ord($hash[19]) & 0x0f;
        $binary = ((ord($hash[$offset]) & 0x7f) << 24)
            | ((ord($hash[$offset + 1]) & 0xff) << 16)
            | ((ord($hash[$offset + 2]) & 0xff) << 8)
            | (ord($hash[$offset + 3]) & 0xff);

        $otp = $binary % (10 ** $digits);
        return str_pad((string) $otp, $digits, '0', STR_PAD_LEFT);
    }

    public static function verify(string $secret, string $code, ?int $nowSeconds = null, int $window = 1): bool
    {
        $normalized = (string) preg_replace('/[\s-]+/', '', trim($code));
        if (preg_match('/^\d{6}$/', $normalized) !== 1) {
            return false;
        }

        $now = $nowSeconds ?? time();
        $matched = false;
        for ($step = -$window; $step <= $window; $step++) {
            $candidate = self::codeAt($secret, $now + ($step * 30));
            if (hash_equals($candidate, $normalized)) {
                $matched = true;
            }
        }

        return $matched;
    }

    public static function otpauthUrl(string $email, string $secret, string $issuer = 'Doto'): string
    {
        return 'otpauth://totp/' . rawurlencode($issuer . ':' . $email)
            . '?secret=' . rawurlencode($secret)
            . '&issuer=' . rawurlencode($issuer)
            . '&algorithm=SHA1&digits=6&period=30';
    }

    /**
     * @return array{plain:string[],hashes:string[]}
     */
    public static function generateBackupCodes(int $count = 8): array
    {
        $alphabetLen = strlen(self::BACKUP_ALPHABET);
        $plain = [];
        $hashes = [];

        for ($i = 0; $i < $count; $i++) {
            $chars = '';
            for ($j = 0; $j < 10; $j++) {
                $chars .= self::BACKUP_ALPHABET[random_int(0, $alphabetLen - 1)];
            }
            $formatted = substr($chars, 0, 5) . '-' . substr($chars, 5, 5);
            $plain[] = $formatted;
            $hashes[] = hash('sha256', $formatted);
        }

        return ['plain' => $plain, 'hashes' => $hashes];
    }

    /**
     * @param string[] $hashes
     * @return string[]|null
     */
    public static function consumeBackupCode(array $hashes, string $input): ?array
    {
        $clean = (string) preg_replace('/[\s-]+/', '', strtolower(trim($input)));
        if (preg_match('/^[a-z0-9]{10}$/', $clean) !== 1) {
            return null;
        }

        $formatted = substr($clean, 0, 5) . '-' . substr($clean, 5, 5);
        $targetHash = hash('sha256', $formatted);

        $matchIndex = null;
        foreach ($hashes as $idx => $hash) {
            if (is_string($hash) && hash_equals($hash, $targetHash)) {
                $matchIndex = $idx;
            }
        }

        if ($matchIndex === null) {
            return null;
        }

        unset($hashes[$matchIndex]);
        return array_values($hashes);
    }
}
