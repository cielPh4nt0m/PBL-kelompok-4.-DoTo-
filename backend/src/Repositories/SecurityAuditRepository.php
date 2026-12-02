<?php

declare(strict_types=1);

namespace App\Repositories;

use App\Database;
use App\Support\Uuid;

final class SecurityAuditRepository
{
    public static function record(
        \PDO $pdo,
        ?string $userId,
        string $action,
        string $status,
        ?string $detail = null,
        ?string $ip = null
    ): void {
        $trimmedDetail = $detail !== null ? mb_substr($detail, 0, 255) : null;
        $trimmedIp = $ip !== null ? substr(trim($ip), 0, 64) : null;

        $stmt = $pdo->prepare(
            'INSERT INTO security_audit_logs (id, user_id, action, status, detail, ip_address, created_at)
             VALUES (:id, :user_id, :action, :status, :detail, :ip_address, :created_at)'
        );
        $stmt->execute([
            'id' => Uuid::v4(),
            'user_id' => $userId,
            'action' => substr($action, 0, 64),
            'status' => substr($status, 0, 24),
            'detail' => $trimmedDetail,
            'ip_address' => $trimmedIp,
            'created_at' => Database::nowMs(),
        ]);
    }
}
