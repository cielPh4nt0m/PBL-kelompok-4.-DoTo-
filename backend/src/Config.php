<?php

declare(strict_types=1);

namespace App;

final class Config
{
    private static array $values = [];
    private static bool $loaded = false;

    // Baca backend/.env (format KEY=VALUE). Env var sistem tetap diprioritaskan.
    public static function load(string $rootDir): void
    {
        $envFile = rtrim($rootDir, '/') . '/.env';

        if (is_readable($envFile)) {
            foreach (file($envFile, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES) as $line) {
                $line = trim($line);
                if ($line === '' || str_starts_with($line, '#') || !str_contains($line, '=')) {
                    continue;
                }
                [$key, $value] = explode('=', $line, 2);
                self::$values[trim($key)] = trim($value);
            }
        }

        self::$loaded = true;
    }

    public static function get(string $key, ?string $default = null): ?string
    {
        if (!self::$loaded) {
            throw new \RuntimeException('Config::load() must be called before Config::get()');
        }

        $fromEnv = getenv($key);
        if ($fromEnv !== false) {
            return $fromEnv;
        }

        return self::$values[$key] ?? $default;
    }

    public static function dsn(): string
    {
        return sprintf(
            'mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4',
            self::get('DB_HOST', '127.0.0.1'),
            self::get('DB_PORT', '3306'),
            self::databaseName()
        );
    }

    public static function databaseName(): string
    {
        return self::get('DB_NAME', 'doto');
    }

    public static function dbUser(): string
    {
        return self::get('DB_USER', 'root');
    }

    public static function dbPass(): string
    {
        return self::get('DB_PASS', '');
    }

    public static function cookieSecure(): bool
    {
        $val = strtolower(trim(self::get('COOKIE_SECURE', 'auto') ?? 'auto', " \t\n\r\0\x0B'\""));
        if ($val === 'true' || $val === '1') {
            return true;
        }
        if ($val === 'false' || $val === '0') {
            return false;
        }
        return (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off')
            || strtolower((string) ($_SERVER['HTTP_X_FORWARDED_PROTO'] ?? '')) === 'https';
    }

    public static function googleClientId(): string
    {
        return trim(self::get('GOOGLE_CLIENT_ID', '') ?? '', " \t\n\r\0\x0B'\"");
    }

    public static function googleApiKey(): string
    {
        $provider = self::aiProvider();
        $key = $provider === 'vertex'
            ? (self::get('GOOGLE_API_KEY') ?? self::get('GEMINI_API_KEY') ?? '')
            : (self::get('GEMINI_API_KEY') ?? self::get('GOOGLE_API_KEY') ?? '');
        return trim($key, " \t\n\r\0\x0B'\"");
    }

    public static function aiProvider(): string
    {
        $raw = strtolower(trim(self::get('AI_PROVIDER', 'gemini') ?? 'gemini', " \t\n\r\0\x0B'\""));
        return $raw === 'vertex' ? 'vertex' : 'gemini';
    }

    public static function aiModel(): string
    {
        $raw = trim(self::get('AI_MODEL', 'gemini-4-neon') ?? 'gemini-4-neon', " \t\n\r\0\x0B'\"");
        return $raw !== '' ? $raw : 'gemini-4-neon';
    }

    public static function aiThinkingLevel(): string
    {
        $raw = strtoupper(trim(self::get('AI_THINKING_LEVEL', 'MEDIUM') ?? 'MEDIUM', " \t\n\r\0\x0B'\""));
        return $raw !== '' ? $raw : 'MEDIUM';
    }

    public static function mailDriver(): string
    {
        $raw = strtolower(trim(self::get('MAIL_DRIVER', 'smtp') ?? 'smtp', " \t\n\r\0\x0B'\""));
        return $raw === 'memory' ? 'memory' : 'smtp';
    }

    public static function smtpHost(): string
    {
        $raw = self::get('SMTP_HOST') ?? self::get('MAIL_HOST') ?? '';
        return trim($raw, " \t\n\r\0\x0B'\"");
    }

    public static function smtpPort(): int
    {
        $raw = trim(self::get('SMTP_PORT', '587') ?? '587', " \t\n\r\0\x0B'\"");
        $port = (int) $raw;
        return $port > 0 ? $port : 587;
    }

    public static function smtpEncryption(): string
    {
        $raw = strtolower(trim(self::get('SMTP_ENCRYPTION', 'tls') ?? 'tls', " \t\n\r\0\x0B'\""));
        return in_array($raw, ['tls', 'ssl', 'none'], true) ? $raw : 'tls';
    }

    public static function smtpUser(): string
    {
        return trim(self::get('SMTP_USER', '') ?? '', " \t\n\r\0\x0B'\"");
    }

    public static function smtpPass(): string
    {
        $raw = trim(self::get('SMTP_PASS', '') ?? '', " \t\n\r\0\x0B'\"");
        if ($raw !== '' && str_contains(strtolower(self::smtpHost()), 'gmail.com')) {
            // Gmail App Passwords are often copied as 4 groups separated by spaces.
            $raw = str_replace(' ', '', $raw);
        }
        return $raw;
    }

    public static function mailFromAddress(): string
    {
        $addr = trim(self::get('MAIL_FROM_ADDRESS', '') ?? '', " \t\n\r\0\x0B'\"");
        return $addr !== '' ? $addr : self::smtpUser();
    }

    public static function mailFromName(): string
    {
        $name = trim(self::get('MAIL_FROM_NAME', 'DoTo') ?? 'DoTo', " \t\n\r\0\x0B'\"");
        return $name !== '' ? $name : 'DoTo';
    }

    public static function isMailConfigured(): bool
    {
        if (self::mailDriver() === 'memory') {
            return true;
        }
        return self::smtpHost() !== ''
            && self::smtpUser() !== ''
            && self::smtpPass() !== ''
            && self::mailFromAddress() !== '';
    }
}
