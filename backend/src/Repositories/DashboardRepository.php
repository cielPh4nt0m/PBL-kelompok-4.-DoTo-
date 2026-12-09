<?php

declare(strict_types=1);

namespace App\Repositories;

// Hanya membaca view (v_*). Semua query dibatasi ke proyek yang diikuti user.
final class DashboardRepository
{
    private const MY_PROJECTS = '(SELECT project_id FROM project_members WHERE user_id = ?)';

    public static function projectSummaries(\PDO $pdo, string $userId): array
    {
        $stmt = $pdo->prepare(
            'SELECT * FROM v_project_summary WHERE id IN ' . self::MY_PROJECTS . ' ORDER BY project_name'
        );
        $stmt->execute([$userId]);
        return $stmt->fetchAll();
    }

    public static function userWorkload(\PDO $pdo, string $userId): ?array
    {
        $stmt = $pdo->prepare('SELECT * FROM v_user_workload WHERE id = ?');
        $stmt->execute([$userId]);
        $row = $stmt->fetch();
        return $row === false ? null : $row;
    }

    public static function recentTasks(\PDO $pdo, string $userId, int $limit): array
    {
        $limit = max(1, min(50, $limit));
        $stmt = $pdo->prepare(
            'SELECT * FROM v_task_detail
             WHERE archived_at IS NULL AND project_id IN ' . self::MY_PROJECTS . '
             ORDER BY updated_at DESC LIMIT ' . $limit
        );
        $stmt->execute([$userId]);
        return $stmt->fetchAll();
    }

    public static function recentActivity(\PDO $pdo, string $userId, int $limit): array
    {
        $limit = max(1, min(50, $limit));
        $stmt = $pdo->prepare(
            'SELECT h.* FROM v_task_history_detail h
             JOIN tasks t ON t.id = h.task_id
             WHERE t.project_id IN ' . self::MY_PROJECTS . '
             ORDER BY h.created_at DESC LIMIT ' . $limit
        );
        $stmt->execute([$userId]);
        return $stmt->fetchAll();
    }
}
