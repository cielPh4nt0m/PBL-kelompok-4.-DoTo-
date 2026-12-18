<?php

declare(strict_types=1);

require __DIR__ . '/../autoload.php';

use App\Auth\AuthContext;
use App\Auth\Authenticator;
use App\Config;
use App\Controllers\MeController;
use App\Database;
use App\Http\HttpException;
use App\Http\UnauthorizedException;
use App\Http\ValidationException;
use App\Request;
use App\Response;
use App\Router;
use App\Services\ProjectService;
use App\Services\SegmentService;
use App\Services\TaskService;
use App\Services\UserService;
use App\Support\Mailer;
use App\Support\Totp;

putenv('MAIL_DRIVER=memory');
Config::load(dirname(__DIR__));

// Gunakan buffer output agar pemanggilan session_start/setcookie di CLI tidak terhalang output awal.
ob_start();

$passed = 0;
$check = static function (bool $condition, string $message) use (&$passed): void {
    if (!$condition) {
        throw new RuntimeException('GAGAL: ' . $message);
    }
    $passed++;
};

$makeRequest = static function (
    string $method,
    string $path,
    ?array $body = null,
    array $headers = [],
    array $cookies = [],
    array $query = []
): Request {
    $rc = new ReflectionClass(Request::class);
    $req = $rc->newInstanceWithoutConstructor();
    $ctor = $rc->getConstructor();
    $ctor->setAccessible(true);
    $rawBody = $body === null ? '' : json_encode($body, JSON_UNESCAPED_SLASHES);
    $ctor->invoke($req, $method, $path, $query, $headers, $cookies, $rawBody);
    return $req;
};

$readResponse = static function (Response $res): array {
    $statusProp = new ReflectionProperty(Response::class, 'status');
    $statusProp->setAccessible(true);
    $dataProp = new ReflectionProperty(Response::class, 'data');
    $dataProp->setAccessible(true);
    return [
        'status' => $statusProp->getValue($res),
        'data' => $dataProp->getValue($res),
    ];
};

// =========================================================================
// 1. Unit Tests: App\Support\Totp
// =========================================================================

// RFC 6238 SHA1 vector: secret "12345678901234567890" -> Base32 GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ
$rfcSecret = 'GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ';
$check(Totp::base32Encode('12345678901234567890') === $rfcSecret, 'RFC 6238 base32Encode');
$check(Totp::base32Decode('gezd gnbv-gy3t qojq gezd gnbv gy3t qojq') === '12345678901234567890', 'base32Decode abaikan spasi/strip & case');
$check(Totp::codeAt($rfcSecret, 59) === '287082', 'RFC 6238 SHA1 6-digit pada t=59 adalah 287082');

$invalidThrown = false;
try {
    Totp::base32Decode('INVALID189!');
} catch (InvalidArgumentException) {
    $invalidThrown = true;
}
$check($invalidThrown, 'base32Decode lempar InvalidArgumentException untuk karakter tidak valid');

$genSecret = Totp::generateSecret();
$check(preg_match('/^[A-Z2-7]{32}$/', $genSecret) === 1, 'generateSecret menghasilkan 32 char Base32');

$now = 1700000015;
$codeNow = Totp::codeAt($genSecret, $now);
$codePrev = Totp::codeAt($genSecret, $now - 30);
$codeNext = Totp::codeAt($genSecret, $now + 30);
$codeFar = Totp::codeAt($genSecret, $now + 90);
$check(Totp::verify($genSecret, $codeNow, $now) === true, 'verify menerima kode langkah saat ini');
$check(Totp::verify($genSecret, substr($codeNow, 0, 3) . ' ' . substr($codeNow, 3, 3), $now) === true, 'verify normalisasi spasi');
$check(Totp::verify($genSecret, $codePrev, $now) === true, 'verify menerima -1 step dalam window');
$check(Totp::verify($genSecret, $codeNext, $now) === true, 'verify menerima +1 step dalam window');
$check(Totp::verify($genSecret, $codeFar, $now) === false, 'verify menolak kode di luar window');
$check(Totp::verify($genSecret, '12345', $now) === false, 'verify menolak kode bukan 6 digit');
$check(Totp::verify($genSecret, 'abcdef', $now) === false, 'verify menolak kode non-angka');

$url = Totp::otpauthUrl('user@example.com', $rfcSecret, 'Doto');
$check(
    $url === 'otpauth://totp/Doto%3Auser%40example.com?secret=' . $rfcSecret . '&issuer=Doto&algorithm=SHA1&digits=6&period=30',
    'otpauthUrl format sesuai spesifikasi'
);

$backup = Totp::generateBackupCodes(8);
$check(count($backup['plain']) === 8 && count($backup['hashes']) === 8, 'generateBackupCodes menghasilkan 8 kode');
$check(preg_match('/^[a-z2-9]{5}-[a-z2-9]{5}$/', $backup['plain'][0]) === 1, 'format backup code xxxxx-xxxxx');
$noDashUpper = strtoupper(str_replace('-', ' ', $backup['plain'][0]));
$remaining = Totp::consumeBackupCode($backup['hashes'], $noDashUpper);
$check($remaining !== null && count($remaining) === 7, 'consumeBackupCode menerima dan menghapus 1 kode');
$check(Totp::consumeBackupCode($remaining, $backup['plain'][0]) === null, 'consumeBackupCode menolak pemakaian kedua');
$check(Totp::consumeBackupCode($remaining, 'not-a-valid-code') === null, 'consumeBackupCode menolak kode acak');

// =========================================================================
// 2. End-to-End Tests (Service + Controller + Router + MySQL lokal doto)
// =========================================================================

$pdo = Database::connection();
$router = new Router();
$registerRoutes = require __DIR__ . '/../routes.php';
$registerRoutes($router);

$rand = bin2hex(random_bytes(4));
$userAId = null;
$userBId = null;
$projectId = null;

try {
    // 2a. Register user A via Router
    $usernameA = 't2fa_' . $rand;
    $emailA = 't2fa_' . $rand . '@example.test';
    $passA = 'pass12345';

    $regRes = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/register', [
        'username' => $usernameA,
        'email' => $emailA,
        'password' => $passA,
    ])));
    $check($regRes['status'] === 201, 'register status 201');
    $userAId = $regRes['data']['id'];
    $check($regRes['data']['twoFactorEnabled'] === false, 'MeDTO twoFactorEnabled=false');
    $check($regRes['data']['visibility'] === 'team', 'MeDTO visibility=team');
    $check($regRes['data']['authProvider'] === 'password', 'MeDTO authProvider=password');

    $tokenA = UserService::createTokenForUser($userAId, 'test-2fa')['token'];
    $authHeaderA = ['Authorization' => 'Bearer ' . $tokenA, 'X-Forwarded-For' => '127.0.0.42'];

    // Simpan preferensi notifikasi agar teruji ikut terhapus saat deleteAccount
    UserService::saveNotificationPreferences($userAId, ['g' => ['tasks' => true], 'i' => []]);

    // 2b. Setup & Enable 2FA
    $setupRes = $readResponse($router->dispatch($makeRequest('POST', '/api/me/2fa/setup', [], $authHeaderA)));
    $check($setupRes['status'] === 200, '2fa setup status 200');
    $secret = $setupRes['data']['secret'];
    $check(is_string($secret) && strlen($secret) >= 16, '2fa setup kembalikan secret');
    $check(str_starts_with($setupRes['data']['otpauthUrl'], 'otpauth://totp/'), '2fa setup kembalikan otpauthUrl');

    $badEnableThrown = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/me/2fa/enable', ['code' => '000000'], $authHeaderA));
    } catch (ValidationException $e) {
        $badEnableThrown = ($e->statusCode === 400);
    }
    $check($badEnableThrown, '2fa enable dengan kode salah melempar 400');

    $validCode = Totp::codeAt($secret, time());
    $enableRes = $readResponse($router->dispatch($makeRequest('POST', '/api/me/2fa/enable', ['code' => $validCode], $authHeaderA)));
    $check($enableRes['status'] === 200 && $enableRes['data']['enabled'] === true, '2fa enable berhasil status 200');
    $backupCodes = $enableRes['data']['backupCodes'];
    $check(is_array($backupCodes) && count($backupCodes) === 8, '2fa enable kembalikan 8 backup codes');

    // 2c. Login 2FA flow
    $loginNoCode = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/login', [
        'login' => $usernameA,
        'password' => $passA,
    ])));
    $check($loginNoCode['status'] === 200 && ($loginNoCode['data']['twoFactorRequired'] ?? false) === true,
        'login tanpa code saat 2FA aktif kembalikan twoFactorRequired=true');

    $badLogin2fa = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/auth/login', [
            'login' => $usernameA,
            'password' => $passA,
            'code' => '000000',
        ]));
    } catch (UnauthorizedException $e) {
        $badLogin2fa = ($e->statusCode === 401);
    }
    $check($badLogin2fa, 'login 2FA dengan kode salah melempar 401');

    $loginTotp = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/login', [
        'login' => $usernameA,
        'password' => $passA,
        'code' => Totp::codeAt($secret, time()),
    ])));
    $check($loginTotp['status'] === 200 && $loginTotp['data']['twoFactorEnabled'] === true,
        'login 2FA dengan kode TOTP valid kembalikan MeDTO');

    $loginBackup = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/login', [
        'login' => $usernameA,
        'password' => $passA,
        'code' => $backupCodes[0],
    ])));
    $check($loginBackup['status'] === 200 && $loginBackup['data']['id'] === $userAId,
        'login 2FA dengan backup code berhasil');

    $reuseBackup = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/auth/login', [
            'login' => $usernameA,
            'password' => $passA,
            'code' => $backupCodes[0],
        ]));
    } catch (UnauthorizedException $e) {
        $reuseBackup = ($e->statusCode === 401);
    }
    $check($reuseBackup, 'pemakaian ulang backup code yang sama ditolak 401');

    // 2d. Visibility private & project members
    $userB = UserService::register('t2fa_b_' . $rand, 't2fa_b_' . $rand . '@example.test', 'pass12345');
    $userBId = $userB['id'];
    $tokenB = UserService::createTokenForUser($userBId, 'test-viewer')['token'];
    $authHeaderB = ['Authorization' => 'Bearer ' . $tokenB];

    $projectKey = 'T2' . strtoupper(substr($rand, 0, 6));
    $project = ProjectService::createProject($projectKey, 'Temp 2FA Project', $userAId);
    $projectId = $project['id'];
    $pdo->prepare('INSERT INTO project_members (project_id, user_id, joined_at) VALUES (?, ?, ?)')
        ->execute([$projectId, $userBId, Database::nowMs()]);

    $patchVis = $readResponse($router->dispatch($makeRequest('PATCH', '/api/me', [
        'role' => 'Backend Engineer',
        'bio' => 'Private bio',
        'visibility' => 'private',
    ], $authHeaderA)));
    $check($patchVis['status'] === 200 && $patchVis['data']['visibility'] === 'private', 'PATCH /api/me ubah visibility ke private');

    $membersAsOther = $readResponse($router->dispatch($makeRequest('GET', '/api/projects/' . $projectKey . '/members', null, $authHeaderB)));
    $memberAForOther = null;
    foreach ($membersAsOther['data'] as $m) {
        if ($m['id'] === $userAId) {
            $memberAForOther = $m;
        }
    }
    $check(
        $memberAForOther !== null
        && $memberAForOther['email'] === null
        && $memberAForOther['role'] === null
        && $memberAForOther['bio'] === null
        && $memberAForOther['visibility'] === 'private',
        'visibility private menyembunyikan email/role/bio dari viewer lain'
    );

    $membersAsSelf = $readResponse($router->dispatch($makeRequest('GET', '/api/projects/' . $projectKey . '/members', null, $authHeaderA)));
    $memberAForSelf = null;
    foreach ($membersAsSelf['data'] as $m) {
        if ($m['id'] === $userAId) {
            $memberAForSelf = $m;
        }
    }
    $check(
        $memberAForSelf !== null
        && $memberAForSelf['email'] === $emailA
        && $memberAForSelf['role'] === 'Backend Engineer'
        && $memberAForSelf['bio'] === 'Private bio',
        'visibility private tetap menampilkan profil lengkap untuk diri sendiri'
    );

    // 2e. Export account (dengan 1 tugas & aktivitas nyata)
    $seg = SegmentService::createSegment($projectId, 'To Do');
    $userARow = \App\Repositories\UserRepository::findById($pdo, $userAId);
    $task = TaskService::createTask($project, $seg, ['title' => 'Export test task'], new AuthContext($userARow, 'web', null));
    $exportRes = $readResponse($router->dispatch($makeRequest('GET', '/api/me/export', null, $authHeaderA)));
    $export = $exportRes['data'];
    $check(
        $exportRes['status'] === 200
        && isset($export['exportedAt'], $export['profile'], $export['projects'], $export['tasks'], $export['activity'])
        && count($export['projects']) === 1
        && count($export['tasks']) === 1
        && $export['tasks'][0]['id'] === $task['id']
        && count($export['activity']) >= 1,
        'exportAccount mengembalikan exportedAt, profile, projects, tasks, activity'
    );

    // 2f. Logout all & session_version
    $verBefore = (int) $pdo->query("SELECT session_version FROM users WHERE id = " . $pdo->quote($userAId))->fetchColumn();
    $logoutAllRes = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/logout-all', [], $authHeaderA)));
    $check($logoutAllRes['status'] === 200 && $logoutAllRes['data']['ok'] === true, 'logoutAll status 200');
    $verAfter = (int) $pdo->query("SELECT session_version FROM users WHERE id = " . $pdo->quote($userAId))->fetchColumn();
    $check($verAfter === $verBefore + 1, 'logoutAll menaikkan session_version');

    // Simulasikan sesi lama dengan session_version kedaluwarsa ditolak Authenticator::resolveUser
    if (session_status() === PHP_SESSION_ACTIVE) {
        session_write_close();
    }
    Authenticator::startSession();
    $_SESSION['user_id'] = $userAId;
    $_SESSION['session_version'] = $verBefore;
    session_write_close();
    $staleSessionRejected = false;
    try {
        Authenticator::resolveUser($makeRequest('GET', '/api/me', null, [], [Authenticator::SESSION_COOKIE => session_id()]));
    } catch (UnauthorizedException $e) {
        $staleSessionRejected = ($e->getMessage() === 'Session expired');
    }
    $check($staleSessionRejected, 'sesi dengan session_version lama ditolak');

    // 2g. Change password menaikkan session_version & refreshSessionVersion menjaga sesi aktif
    $passA2 = 'newpass12345';
    Authenticator::startSession();
    $_SESSION['user_id'] = $userAId;
    $_SESSION['session_version'] = $verAfter;
    session_write_close();
    $chgPassRes = $readResponse($router->dispatch($makeRequest(
        'POST',
        '/api/me/password',
        ['currentPassword' => $passA, 'newPassword' => $passA2],
        $authHeaderA,
        [Authenticator::SESSION_COOKIE => session_id()]
    )));
    $check($chgPassRes['status'] === 200 && $chgPassRes['data']['ok'] === true, 'changePassword berhasil');
    $verAfterPass = (int) $pdo->query("SELECT session_version FROM users WHERE id = " . $pdo->quote($userAId))->fetchColumn();
    $check($verAfterPass === $verAfter + 1, 'changePassword menaikkan session_version');
    $activeAuth = Authenticator::resolveUser($makeRequest('GET', '/api/me', null, [], [Authenticator::SESSION_COOKIE => session_id()]));
    $check($activeAuth->user['id'] === $userAId, 'refreshSessionVersion menjaga sesi saat ini tetap login');

    // 2h. Disable 2FA
    $disableRes = $readResponse($router->dispatch($makeRequest(
        'POST',
        '/api/me/2fa/disable',
        ['code' => Totp::codeAt($secret, time())],
        $authHeaderA
    )));
    $check($disableRes['status'] === 200 && $disableRes['data']['enabled'] === false, 'disableTwoFactor menonaktifkan 2FA');
    $meAfterDisable = $readResponse($router->dispatch($makeRequest('GET', '/api/me', null, $authHeaderA)));
    $check($meAfterDisable['data']['twoFactorEnabled'] === false, 'MeDTO twoFactorEnabled=false setelah disable');

    // 2h2. Email OTP Verification & Password Reset
    Mailer::clearOutbox();
    $verifyWithoutOtp = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/me/email/verify', ['code' => '123456'], $authHeaderA));
    } catch (ValidationException $e) {
        $verifyWithoutOtp = ($e->statusCode === 400);
    }
    $check($verifyWithoutOtp, 'verifyEmail menolak kode tanpa OTP aktif');

    $sendVerifyRes = $readResponse($router->dispatch($makeRequest('POST', '/api/me/email/send-otp', [], $authHeaderA)));
    $check($sendVerifyRes['status'] === 200 && $sendVerifyRes['data']['sent'] === true, 'sendEmailVerificationOtp berhasil');
    $check(count(Mailer::outbox()) === 1, 'Mailer outbox mencatat 1 email verifikasi');
    $verifyOtpCode = Mailer::outbox()[0]['code'];
    $check(preg_match('/^\d{6}$/', $verifyOtpCode) === 1, 'OTP verifikasi 6 digit');

    $cooldownHit = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/me/email/send-otp', [], $authHeaderA));
    } catch (HttpException $e) {
        $cooldownHit = ($e->statusCode === 429);
    }
    $check($cooldownHit, 'sendEmailVerificationOtp menegakkan cooldown 60 detik (429)');

    $wrongOtpCode = $verifyOtpCode === '000000' ? '111111' : '000000';
    $wrongVerifyRejected = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/me/email/verify', ['code' => $wrongOtpCode], $authHeaderA));
    } catch (ValidationException $e) {
        $wrongVerifyRejected = ($e->statusCode === 400);
    }
    $check($wrongVerifyRejected, 'verifyEmail menolak kode OTP salah');

    $verifyOkRes = $readResponse($router->dispatch($makeRequest('POST', '/api/me/email/verify', ['code' => $verifyOtpCode], $authHeaderA)));
    $check($verifyOkRes['status'] === 200 && $verifyOkRes['data']['emailVerified'] === true, 'verifyEmail dengan kode benar menandai emailVerified=true');

    // Ubah email mereset emailVerified dan menghapus OTP lama
    $emailA2 = 't2fa2_' . $rand . '@example.test';
    $patchEmailRes = $readResponse($router->dispatch($makeRequest('PATCH', '/api/me', ['email' => $emailA2], $authHeaderA)));
    $check($patchEmailRes['status'] === 200 && $patchEmailRes['data']['emailVerified'] === false, 'ganti email mereset emailVerified=false');

    // Bypass reset:true tanpa OTP harus ditolak
    $bypassRejected = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/me/password', ['newPassword' => 'bypass999', 'reset' => true], $authHeaderA));
    } catch (ValidationException $e) {
        $bypassRejected = ($e->statusCode === 400);
    }
    $check($bypassRejected, 'changePassword reset=true tanpa kode OTP ditolak');

    // Authenticated password reset dengan OTP
    Mailer::clearOutbox();
    $reqResetRes = $readResponse($router->dispatch($makeRequest('POST', '/api/me/password-reset', [], $authHeaderA)));
    $check($reqResetRes['status'] === 200 && $reqResetRes['data']['sent'] === true, 'requestPasswordReset mengirim OTP');
    $authResetCode = Mailer::outbox()[0]['code'];
    $passA3 = 'rahasia789';
    $resetAuthRes = $readResponse($router->dispatch($makeRequest(
        'POST',
        '/api/me/password',
        ['reset' => true, 'code' => $authResetCode, 'newPassword' => $passA3],
        $authHeaderA
    )));
    $check($resetAuthRes['status'] === 200 && $resetAuthRes['data']['ok'] === true, 'changePassword reset=true dengan OTP valid berhasil');

    // Public forgot-password anti-enumeration (akun tidak ada -> 200 tanpa kirim email)
    Mailer::clearOutbox();
    $unknownForgot = $readResponse($router->dispatch($makeRequest(
        'POST',
        '/api/auth/forgot-password',
        ['login' => 'tidak_ada_' . $rand . '@example.test']
    )));
    $check($unknownForgot['status'] === 200 && $unknownForgot['data']['sent'] === true, 'forgotPassword akun tidak terdaftar tetap 200');
    $check(count(Mailer::outbox()) === 0, 'forgotPassword akun tidak terdaftar tidak mengirim email');

    // Public forgot-password + lockout 5x percobaan salah
    $pdo->prepare('UPDATE users SET email_otp_sent_at = NULL WHERE id = ?')->execute([$userAId]);
    $pubForgot1 = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/forgot-password', ['login' => $emailA2])));
    $check($pubForgot1['status'] === 200 && count(Mailer::outbox()) === 1, 'forgotPassword mengirim OTP ke email aktif');
    $pubCode1 = Mailer::outbox()[0]['code'];
    $wrongPubCode = $pubCode1 === '999999' ? '888888' : '999999';
    for ($attempt = 0; $attempt < 5; $attempt++) {
        $failedAttempt = false;
        try {
            $router->dispatch($makeRequest('POST', '/api/auth/verify-reset-otp', ['login' => $emailA2, 'code' => $wrongPubCode]));
        } catch (ValidationException $e) {
            $failedAttempt = ($e->statusCode === 400);
        }
        $check($failedAttempt, 'verifyResetOtp salah percobaan #' . ($attempt + 1) . ' ditolak');
    }
    $lockedOut = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/auth/verify-reset-otp', ['login' => $emailA2, 'code' => $pubCode1]));
    } catch (ValidationException $e) {
        $lockedOut = ($e->statusCode === 400);
    }
    $check($lockedOut, 'OTP hangus setelah 5 percobaan salah berturut-turut');

    // Re-issue OTP -> verifyResetOtp -> resetPassword -> session_version naik & bisa login password baru
    Mailer::clearOutbox();
    $pdo->prepare('UPDATE users SET email_otp_sent_at = NULL WHERE id = ?')->execute([$userAId]);
    $pubForgot2 = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/forgot-password', ['login' => $usernameA])));
    $check($pubForgot2['status'] === 200 && count(Mailer::outbox()) === 1, 'forgotPassword via username berhasil kirim OTP');
    $pubCode2 = Mailer::outbox()[0]['code'];

    $verifyResetOk = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/verify-reset-otp', ['login' => $usernameA, 'code' => $pubCode2])));
    $check($verifyResetOk['status'] === 200 && $verifyResetOk['data']['valid'] === true, 'verifyResetOtp dengan kode benar lulus');

    $verBeforePubReset = (int) $pdo->query("SELECT session_version FROM users WHERE id = " . $pdo->quote($userAId))->fetchColumn();
    $passA4 = 'barupub999';
    $pubResetOk = $readResponse($router->dispatch($makeRequest(
        'POST',
        '/api/auth/reset-password',
        ['login' => $usernameA, 'code' => $pubCode2, 'newPassword' => $passA4]
    )));
    $check($pubResetOk['status'] === 200 && $pubResetOk['data']['ok'] === true, 'resetPassword publik berhasil');
    $verAfterPubReset = (int) $pdo->query("SELECT session_version FROM users WHERE id = " . $pdo->quote($userAId))->fetchColumn();
    $check($verAfterPubReset === $verBeforePubReset + 1, 'resetPassword menaikkan session_version');

    $loginNewPass = $readResponse($router->dispatch($makeRequest('POST', '/api/auth/login', ['login' => $emailA2, 'password' => $passA4])));
    $check($loginNewPass['status'] === 200 && $loginNewPass['data']['id'] === $userAId, 'login berhasil dengan password baru hasil reset OTP');
    $passA2 = $passA4;

    // 2i. Delete account (konfirmasi salah -> 400 + audit; konfirmasi benar -> anonimisasi + revoke)
    $badDeleteThrown = false;
    try {
        $router->dispatch($makeRequest('POST', '/api/me/delete', ['confirm' => 'salah_username'], $authHeaderA));
    } catch (ValidationException $e) {
        $badDeleteThrown = ($e->statusCode === 400);
    }
    $check($badDeleteThrown, 'deleteAccount konfirmasi salah melempar 400');

    $attemptStmt = $pdo->prepare("SELECT COUNT(*) FROM security_audit_logs WHERE user_id = ? AND action = 'account_delete_attempt' AND status = 'requested'");
    $attemptStmt->execute([$userAId]);
    $check((int) $attemptStmt->fetchColumn() === 1, 'audit account_delete_attempt/requested tercatat');

    $failedDelStmt = $pdo->prepare("SELECT COUNT(*) FROM security_audit_logs WHERE user_id = ? AND action = 'account_delete' AND status = 'failed'");
    $failedDelStmt->execute([$userAId]);
    $check((int) $failedDelStmt->fetchColumn() === 1, 'audit account_delete/failed tercatat');

    $delRes = $readResponse($router->dispatch($makeRequest('POST', '/api/me/delete', ['confirm' => $usernameA], $authHeaderA)));
    $check($delRes['status'] === 200 && $delRes['data']['deleted'] === true, 'deleteAccount konfirmasi benar berhasil');

    $deletedUser = \App\Repositories\UserRepository::findById($pdo, $userAId);
    $check(
        $deletedUser !== null
        && str_starts_with($deletedUser['username'], 'deleted_')
        && str_ends_with($deletedUser['email'], '@deleted.invalid')
        && $deletedUser['deleted_at'] !== null
        && $deletedUser['password_hash'] === null,
        'akun dianonimkan dan deleted_at terisi'
    );

    $activeTokStmt = $pdo->prepare('SELECT COUNT(*) FROM api_tokens WHERE user_id = ? AND revoked_at IS NULL');
    $activeTokStmt->execute([$userAId]);
    $check((int) $activeTokStmt->fetchColumn() === 0, 'semua api_tokens dicabut setelah deleteAccount');

    $notifStmt = $pdo->prepare('SELECT COUNT(*) FROM notification_preferences WHERE user_id = ?');
    $notifStmt->execute([$userAId]);
    $check((int) $notifStmt->fetchColumn() === 0, 'notification_preferences dihapus setelah deleteAccount');

    $okDelStmt = $pdo->prepare("SELECT COUNT(*) FROM security_audit_logs WHERE user_id = ? AND action = 'account_delete' AND status = 'ok'");
    $okDelStmt->execute([$userAId]);
    $check((int) $okDelStmt->fetchColumn() === 1, 'audit account_delete/ok tercatat');

    $check(UserService::verifyCredentials($deletedUser['username'], $passA2) === null, 'verifyCredentials tolak akun terhapus');
} finally {
    // Bersihkan hanya data milik user & proyek test sementara.
    if ($projectId !== null) {
        $taskIds = $pdo->prepare('SELECT id FROM tasks WHERE project_id = ?');
        $taskIds->execute([$projectId]);
        $ids = $taskIds->fetchAll(PDO::FETCH_COLUMN);
        if ($ids !== []) {
            $in = implode(',', array_fill(0, count($ids), '?'));
            $pdo->prepare("DELETE FROM task_archive_queue WHERE task_id IN ($in)")->execute($ids);
            $pdo->prepare("DELETE FROM task_assignment_history WHERE task_id IN ($in)")->execute($ids);
            $pdo->prepare("DELETE FROM task_history WHERE task_id IN ($in)")->execute($ids);
            $pdo->prepare("DELETE FROM task_tags WHERE task_id IN ($in)")->execute($ids);
            $pdo->prepare("DELETE FROM tasks WHERE id IN ($in)")->execute($ids);
        }
        $pdo->prepare('DELETE FROM segments WHERE project_id = ?')->execute([$projectId]);
        $pdo->prepare('DELETE FROM project_members WHERE project_id = ?')->execute([$projectId]);
        $pdo->prepare('DELETE FROM projects WHERE id = ?')->execute([$projectId]);
    }

    foreach (array_filter([$userAId, $userBId]) as $uid) {
        $pdo->prepare('DELETE FROM security_audit_logs WHERE user_id = ?')->execute([$uid]);
        $pdo->prepare('DELETE FROM notification_preferences WHERE user_id = ?')->execute([$uid]);
        $pdo->prepare('DELETE FROM api_tokens WHERE user_id = ?')->execute([$uid]);
        $pdo->prepare('DELETE FROM project_members WHERE user_id = ?')->execute([$uid]);
        $pdo->prepare('DELETE FROM users WHERE id = ?')->execute([$uid]);
    }
}

ob_end_clean();
echo "PASS: $passed assertion berhasil pada security_2fa_test.php\n";
