<?php

declare(strict_types=1);

namespace App\Controllers;

use App\Auth\Authenticator;
use App\Config;
use App\Http\UnauthorizedException;
use App\Http\ValidationException;
use App\Request;
use App\Response;
use App\Services\SecurityService;
use App\Services\UserService;
use App\Support\Validator;

final class AuthController
{
    public static function publicConfig(Request $req): Response
    {
        $clientId = Config::googleClientId();
        $apiKey = Config::googleApiKey();
        $provider = Config::aiProvider();
        return Response::json([
            'googleClientId' => $clientId !== '' ? $clientId : null,
            'aiEnabled' => true,
            'aiProvider' => $apiKey !== ''
                ? ($provider === 'vertex' ? 'gemini-vertex' : 'gemini-aistudio')
                : 'smart-rule',
            'aiModel' => $apiKey !== '' ? Config::aiModel() : null,
        ]);
    }

    public static function register(Request $req): Response
    {
        $body = $req->body();
        $username = Validator::requireUsername($body, 'username');
        $email = Validator::requireEmail($body, 'email');
        $password = Validator::requireString($body, 'password', 6);

        $user = UserService::register($username, $email, $password);
        Authenticator::logInUser($user);

        return Response::json(MeController::toMeDTO($user), 201);
    }

    public static function login(Request $req): Response
    {
        $body = $req->body();
        $login = trim(Validator::requireString($body, 'login'));
        $password = Validator::requireString($body, 'password');

        $user = UserService::verifyCredentials($login, $password);
        if ($user === null) {
            // Pesan sengaja umum: jangan bocorkan apakah username/email terdaftar.
            throw new UnauthorizedException('Wrong username/email or password');
        }

        if ((bool) ($user['two_factor_enabled'] ?? false)) {
            $code = isset($body['code']) && is_string($body['code']) ? trim($body['code']) : '';
            if ($code === '') {
                return Response::json(['twoFactorRequired' => true]);
            }
            if (!SecurityService::verifyLoginSecondFactor($user, $code, Authenticator::clientIp($req))) {
                throw new UnauthorizedException('Invalid authentication code');
            }
        }

        Authenticator::logInUser($user);

        return Response::json(MeController::toMeDTO($user));
    }

    public static function google(Request $req): Response
    {
        $body = $req->body();
        $credential = $body['credential'] ?? $body['idToken'] ?? null;
        if (!is_string($credential) || trim($credential) === '') {
            throw new ValidationException('Google ID token diperlukan');
        }

        $payload = self::verifyGoogleIdToken(trim($credential));
        $sub = (string) ($payload['sub'] ?? '');
        $email = (string) ($payload['email'] ?? '');
        $name = (string) ($payload['name'] ?? '');

        if ($sub === '' || $email === '') {
            throw new UnauthorizedException('Token Google tidak memuat informasi akun yang lengkap');
        }

        $user = UserService::findOrCreateGoogleUser($sub, $email, $name);
        Authenticator::logInUser($user);

        return Response::json(MeController::toMeDTO($user));
    }

    public static function logout(Request $req): Response
    {
        Authenticator::logOut($req);

        return Response::json(['ok' => true]);
    }

    public static function forgotPassword(Request $req): Response
    {
        $body = $req->body();
        $login = Validator::requireString($body, 'login', 1);
        $res = UserService::requestForgotPasswordOtp($login, Authenticator::clientIp($req));

        return Response::json($res);
    }

    public static function verifyResetOtp(Request $req): Response
    {
        $body = $req->body();
        $login = Validator::requireString($body, 'login', 1);
        $code = Validator::requireString($body, 'code', 1);
        UserService::verifyForgotPasswordOtp($login, $code, Authenticator::clientIp($req));

        return Response::json(['valid' => true]);
    }

    public static function resetPassword(Request $req): Response
    {
        $body = $req->body();
        $login = Validator::requireString($body, 'login', 1);
        $code = Validator::requireString($body, 'code', 1);
        $newPassword = Validator::requireString($body, 'newPassword', 6);
        UserService::resetPasswordWithOtp($login, $code, $newPassword, Authenticator::clientIp($req));

        return Response::json(['ok' => true]);
    }

    /**
     * @return array<string,mixed>
     */
    private static function verifyGoogleIdToken(string $idToken): array
    {
        $parts = explode('.', $idToken);
        if (count($parts) === 3 && function_exists('openssl_verify')) {
            $header = self::decodeJwtSegment($parts[0]);
            $payload = self::decodeJwtSegment($parts[1]);
            $sig = self::base64UrlDecode($parts[2]);

            if (
                is_array($header)
                && is_array($payload)
                && $sig !== null
                && ($header['alg'] ?? '') === 'RS256'
                && is_string($header['kid'] ?? null)
            ) {
                $pem = self::googlePublicKeyPem($header['kid']);
                if ($pem !== null) {
                    $ok = openssl_verify($parts[0] . '.' . $parts[1], $sig, $pem, OPENSSL_ALGO_SHA256);
                    if ($ok === 1) {
                        return self::validateGoogleClaims($payload);
                    }
                    throw new UnauthorizedException('Signature token Google tidak valid');
                }
            }
        }

        $url = 'https://oauth2.googleapis.com/tokeninfo?id_token=' . urlencode($idToken);
        $raw = self::httpGet($url, 5);
        if ($raw === null) {
            throw new UnauthorizedException('Verifikasi token Google gagal atau kedaluwarsa');
        }

        $data = json_decode($raw, true);
        if (!is_array($data) || isset($data['error'])) {
            throw new UnauthorizedException('Token Google tidak valid');
        }

        return self::validateGoogleClaims($data);
    }

    /**
     * @param array<string,mixed> $data
     * @return array<string,mixed>
     */
    private static function validateGoogleClaims(array $data): array
    {
        $iss = (string) ($data['iss'] ?? '');
        if ($iss !== 'accounts.google.com' && $iss !== 'https://accounts.google.com') {
            throw new UnauthorizedException('Issuer token Google tidak sesuai');
        }

        $expectedAud = Config::googleClientId();
        if ($expectedAud !== '' && ($data['aud'] ?? '') !== $expectedAud) {
            throw new UnauthorizedException('Client ID Google tidak cocok');
        }

        $exp = (int) ($data['exp'] ?? 0);
        if ($exp > 0 && $exp < time()) {
            throw new UnauthorizedException('Token Google sudah kedaluwarsa');
        }

        $emailVerified = $data['email_verified'] ?? false;
        if ($emailVerified !== true && $emailVerified !== 'true') {
            throw new UnauthorizedException('Email Google belum terverifikasi');
        }

        return $data;
    }

    /**
     * @return array<string,mixed>|null
     */
    private static function decodeJwtSegment(string $segment): ?array
    {
        $raw = self::base64UrlDecode($segment);
        if ($raw === null) {
            return null;
        }
        $decoded = json_decode($raw, true);
        return is_array($decoded) ? $decoded : null;
    }

    private static function base64UrlDecode(string $input): ?string
    {
        $pad = strlen($input) % 4;
        if ($pad > 0) {
            $input .= str_repeat('=', 4 - $pad);
        }
        $decoded = base64_decode(strtr($input, '-_', '+/'), true);
        return is_string($decoded) ? $decoded : null;
    }

    private static function googlePublicKeyPem(string $kid): ?string
    {
        $cacheFile = sys_get_temp_dir() . '/doto_google_certs_v1.json';
        $certs = null;

        if (is_file($cacheFile) && (time() - (int) @filemtime($cacheFile)) < 21600) {
            $cached = json_decode((string) @file_get_contents($cacheFile), true);
            if (is_array($cached)) {
                $certs = $cached;
            }
        }

        if (!is_array($certs) || !isset($certs[$kid])) {
            $raw = self::httpGet('https://www.googleapis.com/oauth2/v1/certs', 4);
            if ($raw !== null) {
                $fetched = json_decode($raw, true);
                if (is_array($fetched)) {
                    $certs = $fetched;
                    @file_put_contents($cacheFile, $raw);
                }
            }
        }

        if (!is_array($certs) && is_file($cacheFile)) {
            $stale = json_decode((string) @file_get_contents($cacheFile), true);
            if (is_array($stale)) {
                $certs = $stale;
            }
        }

        $pem = is_array($certs) ? ($certs[$kid] ?? null) : null;
        return is_string($pem) && $pem !== '' ? $pem : null;
    }

    private static function httpGet(string $url, int $timeoutSeconds): ?string
    {
        if (function_exists('curl_init')) {
            $ch = curl_init($url);
            curl_setopt_array($ch, [
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_TIMEOUT => $timeoutSeconds,
                CURLOPT_CONNECTTIMEOUT => $timeoutSeconds,
                CURLOPT_FOLLOWLOCATION => true,
            ]);
            $res = curl_exec($ch);
            $statusCode = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
            curl_close($ch);
            return is_string($res) && $statusCode === 200 ? $res : null;
        }

        $ctx = stream_context_create(['http' => ['timeout' => $timeoutSeconds, 'ignore_errors' => true]]);
        $res = @file_get_contents($url, false, $ctx);
        return is_string($res) ? $res : null;
    }
}
