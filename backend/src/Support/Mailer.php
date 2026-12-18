<?php

declare(strict_types=1);

namespace App\Support;

use App\Config;
use App\Http\HttpException;

final class Mailer
{
    /** @var array<int, array{to:string,name:string,subject:string,code:string,purpose:string,text:string,html:string}> */
    private static array $outbox = [];

    /**
     * @return array<int, array{to:string,name:string,subject:string,code:string,purpose:string,text:string,html:string}>
     */
    public static function outbox(): array
    {
        return self::$outbox;
    }

    public static function clearOutbox(): void
    {
        self::$outbox = [];
    }

    public static function assertConfigured(): void
    {
        if (!Config::isMailConfigured()) {
            throw new HttpException(503, 'Layanan email belum dikonfigurasi di server. Hubungi administrator.');
        }
    }

    public static function sendOtpEmail(
        string $toEmail,
        string $recipientName,
        string $code,
        string $purpose,
        int $ttlMinutes = 10
    ): void {
        if (preg_match('/[\r\n]/', $toEmail) === 1 || !filter_var($toEmail, FILTER_VALIDATE_EMAIL)) {
            throw new HttpException(400, 'Alamat email tujuan tidak valid.');
        }

        $safeName = trim(preg_replace('/[\r\n]+/', ' ', $recipientName) ?? '');
        if ($safeName === '') {
            $safeName = 'Pengguna DoTo';
        }

        $isReset = $purpose === 'password_reset';
        $subject = $isReset ? 'Kode Reset Kata Sandi DoTo' : 'Kode Verifikasi Email DoTo';
        $actionLabel = $isReset ? 'mengatur ulang kata sandi akun DoTo Anda' : 'memverifikasi alamat email akun DoTo Anda';
        $ignoreNote = $isReset
            ? 'Jika Anda tidak meminta reset kata sandi, abaikan email ini. Kata sandi Anda tidak akan berubah.'
            : 'Jika Anda tidak meminta verifikasi email, Anda dapat mengabaikan email ini.';

        $textBody = implode("\r\n", [
            "Halo {$safeName},",
            '',
            "Gunakan kode OTP berikut untuk {$actionLabel}:",
            '',
            "    {$code}",
            '',
            "Kode ini berlaku selama {$ttlMinutes} menit dan hanya dapat digunakan satu kali.",
            'Jangan bagikan kode ini kepada siapa pun.',
            '',
            $ignoreNote,
            '',
            '— DoTo',
        ]);

        $escapedName = htmlspecialchars($safeName, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $escapedCode = htmlspecialchars($code, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $escapedAction = htmlspecialchars($actionLabel, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $escapedIgnore = htmlspecialchars($ignoreNote, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $escapedTitle = htmlspecialchars($subject, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');

        $htmlBody = <<<HTML
<!DOCTYPE html>
<html lang="id">
<head><meta charset="utf-8"><title>{$escapedTitle}</title></head>
<body style="margin:0;padding:24px;background:#0b1220;font-family:Inter,Segoe UI,Arial,sans-serif;color:#e6eefc;">
  <div style="max-width:480px;margin:0 auto;background:#131f38;border:1px solid #263a63;border-radius:14px;padding:28px;">
    <h2 style="margin:0 0 12px;font-size:20px;color:#ffffff;">{$escapedTitle}</h2>
    <p style="margin:0 0 14px;font-size:14px;line-height:1.6;color:#cbd8f0;">Halo {$escapedName},</p>
    <p style="margin:0 0 18px;font-size:14px;line-height:1.6;color:#cbd8f0;">Gunakan kode OTP berikut untuk {$escapedAction}:</p>
    <div style="margin:0 0 18px;padding:16px;text-align:center;background:#0b1220;border:1px solid #3a8be6;border-radius:10px;font-family:JetBrains Mono,Consolas,monospace;font-size:30px;font-weight:700;letter-spacing:8px;color:#4fe3f0;">{$escapedCode}</div>
    <p style="margin:0 0 10px;font-size:13px;line-height:1.5;color:#9eb3d6;">Kode ini berlaku selama <strong>{$ttlMinutes} menit</strong> dan hanya dapat digunakan satu kali. Jangan bagikan kode ini kepada siapa pun.</p>
    <p style="margin:0;font-size:12px;line-height:1.5;color:#7e93b8;">{$escapedIgnore}</p>
  </div>
</body>
</html>
HTML;

        if (Config::mailDriver() === 'memory') {
            self::$outbox[] = [
                'to' => $toEmail,
                'name' => $safeName,
                'subject' => $subject,
                'code' => $code,
                'purpose' => $purpose,
                'text' => $textBody,
                'html' => $htmlBody,
            ];
            return;
        }

        self::assertConfigured();
        self::sendSmtp($toEmail, $safeName, $subject, $textBody, $htmlBody);
    }

    private static function sendSmtp(
        string $toEmail,
        string $toName,
        string $subject,
        string $textBody,
        string $htmlBody
    ): void {
        $host = Config::smtpHost();
        $port = Config::smtpPort();
        $enc = Config::smtpEncryption();
        $user = Config::smtpUser();
        $pass = Config::smtpPass();
        $fromAddr = Config::mailFromAddress();
        $fromName = Config::mailFromName();

        if (preg_match('/[\r\n]/', $fromAddr) === 1 || !filter_var($fromAddr, FILTER_VALIDATE_EMAIL)) {
            throw new HttpException(503, 'Konfigurasi MAIL_FROM_ADDRESS tidak valid.');
        }

        $remote = ($enc === 'ssl' ? 'ssl://' : 'tcp://') . $host . ':' . $port;
        $context = stream_context_create([
            'ssl' => [
                'verify_peer' => true,
                'verify_peer_name' => true,
                'allow_self_signed' => false,
                'peer_name' => $host,
            ],
        ]);

        $errno = 0;
        $errstr = '';
        $fp = @stream_socket_client($remote, $errno, $errstr, 10, STREAM_CLIENT_CONNECT, $context);
        if (!is_resource($fp)) {
            throw new HttpException(502, 'Gagal terhubung ke server email SMTP.');
        }

        stream_set_timeout($fp, 10);

        try {
            self::readResponse($fp, [220]);
            self::sendCommand($fp, 'EHLO doto.local', [250]);

            if ($enc === 'tls') {
                self::sendCommand($fp, 'STARTTLS', [220]);
                $crypto = STREAM_CRYPTO_METHOD_TLSv1_2_CLIENT;
                if (defined('STREAM_CRYPTO_METHOD_TLSv1_3_CLIENT')) {
                    $crypto |= STREAM_CRYPTO_METHOD_TLSv1_3_CLIENT;
                }
                if (!@stream_socket_enable_crypto($fp, true, $crypto)) {
                    throw new HttpException(502, 'Gagal mengaktifkan enkripsi TLS SMTP.');
                }
                self::sendCommand($fp, 'EHLO doto.local', [250]);
            }

            self::sendCommand($fp, 'AUTH LOGIN', [334]);
            self::sendCommand($fp, base64_encode($user), [334]);
            self::sendCommand($fp, base64_encode($pass), [235]);

            self::sendCommand($fp, 'MAIL FROM:<' . $fromAddr . '>', [250]);
            self::sendCommand($fp, 'RCPT TO:<' . $toEmail . '>', [250, 251]);
            self::sendCommand($fp, 'DATA', [354]);

            $boundary = 'doto_' . bin2hex(random_bytes(12));
            $domain = substr(strrchr($fromAddr, '@') ?: '@doto.local', 1);
            $msgId = '<' . bin2hex(random_bytes(12)) . '@' . $domain . '>';

            $headers = [
                'From: ' . self::formatAddress($fromName, $fromAddr),
                'To: ' . self::formatAddress($toName, $toEmail),
                'Subject: ' . self::encodeHeader($subject),
                'Date: ' . gmdate('D, d M Y H:i:s') . ' +0000',
                'Message-ID: ' . $msgId,
                'MIME-Version: 1.0',
                'Content-Type: multipart/alternative; boundary="' . $boundary . '"',
            ];

            $body = implode("\r\n", [
                '--' . $boundary,
                'Content-Type: text/plain; charset=UTF-8',
                'Content-Transfer-Encoding: base64',
                '',
                rtrim(chunk_split(base64_encode($textBody), 76, "\r\n")),
                '--' . $boundary,
                'Content-Type: text/html; charset=UTF-8',
                'Content-Transfer-Encoding: base64',
                '',
                rtrim(chunk_split(base64_encode($htmlBody), 76, "\r\n")),
                '--' . $boundary . '--',
                '',
            ]);

            $payload = implode("\r\n", $headers) . "\r\n\r\n" . $body;
            $payload = str_replace(["\r\n", "\r"], "\n", $payload);
            $payload = str_replace("\n", "\r\n", $payload);
            $payload = preg_replace('/^\./m', '..', $payload) ?? $payload;

            self::writeAll($fp, $payload . "\r\n.\r\n");
            self::readResponse($fp, [250]);

            @fwrite($fp, "QUIT\r\n");
        } finally {
            fclose($fp);
        }
    }

    /**
     * @param resource $fp
     * @param array<int, int> $expectedCodes
     */
    private static function sendCommand($fp, string $command, array $expectedCodes): void
    {
        self::writeAll($fp, $command . "\r\n");
        self::readResponse($fp, $expectedCodes);
    }

    /**
     * @param resource $fp
     */
    private static function writeAll($fp, string $data): void
    {
        $total = strlen($data);
        $written = 0;
        while ($written < $total) {
            $n = @fwrite($fp, substr($data, $written));
            if ($n === false || $n === 0) {
                throw new HttpException(502, 'Gagal mengirim data ke server email SMTP.');
            }
            $written += $n;
        }
    }

    /**
     * @param resource $fp
     * @param array<int, int> $expectedCodes
     */
    private static function readResponse($fp, array $expectedCodes): void
    {
        $code = null;
        while (true) {
            $line = fgets($fp, 1024);
            if ($line === false) {
                throw new HttpException(502, 'Koneksi server email SMTP terputus atau timeout.');
            }
            if (preg_match('/^(\d{3})([ -])/', $line, $m) === 1) {
                $code = (int) $m[1];
                if ($m[2] === ' ') {
                    break;
                }
            }
        }

        if ($code === null || !in_array($code, $expectedCodes, true)) {
            throw new HttpException(502, 'Gagal mengirim email OTP via SMTP.');
        }
    }

    private static function encodeHeader(string $value): string
    {
        $clean = trim(preg_replace('/[\r\n]+/', ' ', $value) ?? '');
        return '=?UTF-8?B?' . base64_encode($clean) . '?=';
    }

    private static function formatAddress(string $name, string $email): string
    {
        $clean = trim(preg_replace('/[\r\n]+/', ' ', $name) ?? '');
        if ($clean === '') {
            return '<' . $email . '>';
        }
        return self::encodeHeader($clean) . ' <' . $email . '>';
    }
}
