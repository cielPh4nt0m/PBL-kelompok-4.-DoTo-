<?php

declare(strict_types=1);

use App\Controllers\AiController;
use App\Controllers\AuthController;
use App\Controllers\DashboardController;
use App\Controllers\MeController;
use App\Controllers\ProjectController;
use App\Controllers\ProjectMemberController;
use App\Controllers\SecurityController;
use App\Controllers\SegmentController;
use App\Controllers\TaskController;
use App\Controllers\TokenController;
use App\Router;

return function (Router $router): void {
    $router->add('GET', '/api/config/public', [AuthController::class, 'publicConfig']);

    $router->add('POST', '/api/auth/register', [AuthController::class, 'register']);
    $router->add('POST', '/api/auth/login', [AuthController::class, 'login']);
    $router->add('POST', '/api/auth/google', [AuthController::class, 'google']);
    $router->add('POST', '/api/auth/forgot-password', [AuthController::class, 'forgotPassword']);
    $router->add('POST', '/api/auth/verify-reset-otp', [AuthController::class, 'verifyResetOtp']);
    $router->add('POST', '/api/auth/reset-password', [AuthController::class, 'resetPassword']);
    $router->add('POST', '/api/auth/logout', [AuthController::class, 'logout']);
    $router->add('POST', '/api/auth/logout-all', [SecurityController::class, 'logoutAll']);

    $router->add('GET', '/api/users/check', [MeController::class, 'check']);

    $router->add('GET', '/api/me', [MeController::class, 'me']);
    $router->add('PATCH', '/api/me', [MeController::class, 'update']);
    $router->add('POST', '/api/me/email/send-otp', [MeController::class, 'sendEmailVerificationOtp']);
    $router->add('POST', '/api/me/email/verify', [MeController::class, 'verifyEmail']);
    $router->add('POST', '/api/me/password', [MeController::class, 'changePassword']);
    $router->add('POST', '/api/me/password-reset', [SecurityController::class, 'requestPasswordReset']);
    $router->add('POST', '/api/me/2fa/setup', [SecurityController::class, 'setupTwoFactor']);
    $router->add('POST', '/api/me/2fa/enable', [SecurityController::class, 'enableTwoFactor']);
    $router->add('POST', '/api/me/2fa/disable', [SecurityController::class, 'disableTwoFactor']);
    $router->add('GET', '/api/me/export', [SecurityController::class, 'exportAccount']);
    $router->add('POST', '/api/me/delete', [SecurityController::class, 'deleteAccount']);
    $router->add('GET', '/api/me/notification-preferences', [MeController::class, 'getNotificationPreferences']);
    $router->add('PUT', '/api/me/notification-preferences', [MeController::class, 'saveNotificationPreferences']);

    $router->add('GET', '/api/me/tokens', [TokenController::class, 'list']);
    $router->add('POST', '/api/me/tokens', [TokenController::class, 'create']);
    $router->add('DELETE', '/api/tokens/:id', [TokenController::class, 'revoke']);

    $router->add('POST', '/api/ai/chat', [AiController::class, 'chat']);

    $router->add('GET', '/api/dashboard', [DashboardController::class, 'overview']);

    $router->add('GET', '/api/projects', [ProjectController::class, 'list']);
    $router->add('POST', '/api/projects', [ProjectController::class, 'create']);
    $router->add('GET', '/api/projects/:key', [ProjectController::class, 'get']);
    $router->add('DELETE', '/api/projects/:key', [ProjectController::class, 'delete']);
    $router->add('GET', '/api/projects/:key/board', [ProjectController::class, 'board']);
    $router->add('GET', '/api/projects/:key/members', [ProjectMemberController::class, 'list']);
    $router->add('POST', '/api/projects/:key/members', [ProjectMemberController::class, 'add']);
    $router->add('DELETE', '/api/projects/:key/members/:userId', [ProjectMemberController::class, 'remove']);

    $router->add('GET', '/api/projects/:key/segments', [SegmentController::class, 'list']);
    $router->add('POST', '/api/projects/:key/segments', [SegmentController::class, 'create']);
    $router->add('DELETE', '/api/projects/:key/segments/:segmentId', [SegmentController::class, 'delete']);

    $router->add('POST', '/api/projects/:key/tasks', [TaskController::class, 'create']);

    // Harus didaftarkan sebelum /api/tasks/:displayId: router ini mencocokkan
    // berurutan, tidak memprioritaskan path statis seperti Fastify.
    $router->add('GET', '/api/tasks/search', [TaskController::class, 'search']);

    $router->add('GET', '/api/tasks/:displayId', [TaskController::class, 'get']);
    $router->add('PATCH', '/api/tasks/:displayId', [TaskController::class, 'updateFields']);
    $router->add('PATCH', '/api/tasks/:displayId/status', [TaskController::class, 'updateStatus']);
    $router->add('PATCH', '/api/tasks/:displayId/priority', [TaskController::class, 'updatePriority']);
    $router->add('PATCH', '/api/tasks/:displayId/assignee', [TaskController::class, 'reassign']);
    $router->add('POST', '/api/tasks/:displayId/comments', [TaskController::class, 'addComment']);
    $router->add('GET', '/api/tasks/:displayId/history', [TaskController::class, 'history']);
};
