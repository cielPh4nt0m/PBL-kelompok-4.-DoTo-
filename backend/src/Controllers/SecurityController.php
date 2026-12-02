<?php

declare(strict_types=1);

namespace App\Controllers;

use App\Auth\Authenticator;
use App\Request;
use App\Response;
use App\Services\SecurityService;
use App\Support\Validator;

final class SecurityController
{
    public static function setupTwoFactor(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        return Response::json(SecurityService::setupTwoFactor($auth->user, Authenticator::clientIp($req)));
    }

    public static function enableTwoFactor(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        $code = Validator::requireString($req->body(), 'code');
        return Response::json(SecurityService::enableTwoFactor($auth->user, $code, Authenticator::clientIp($req)));
    }

    public static function disableTwoFactor(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        $code = Validator::requireString($req->body(), 'code');
        return Response::json(SecurityService::disableTwoFactor($auth->user, $code, Authenticator::clientIp($req)));
    }

    public static function logoutAll(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        SecurityService::logoutAll($auth->user['id'], Authenticator::clientIp($req));
        Authenticator::logOut($req);
        return Response::json(['ok' => true]);
    }

    public static function requestPasswordReset(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        return Response::json(SecurityService::requestPasswordReset($auth->user, Authenticator::clientIp($req)));
    }

    public static function exportAccount(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        return Response::json(SecurityService::exportAccount($auth->user, Authenticator::clientIp($req)));
    }

    public static function deleteAccount(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);
        $confirm = (string) ($req->body()['confirm'] ?? '');
        SecurityService::deleteAccount($auth->user, $confirm, Authenticator::clientIp($req));
        Authenticator::logOut($req);
        return Response::json(['deleted' => true]);
    }
}
