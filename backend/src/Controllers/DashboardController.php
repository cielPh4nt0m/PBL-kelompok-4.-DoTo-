<?php

declare(strict_types=1);

namespace App\Controllers;

use App\Auth\Authenticator;
use App\Request;
use App\Response;
use App\Services\DashboardService;

final class DashboardController
{
    public static function overview(Request $req): Response
    {
        $auth = Authenticator::resolveUser($req);

        return Response::json(DashboardService::overview($auth->user));
    }
}
