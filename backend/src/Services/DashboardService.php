<?php

declare(strict_types=1);

namespace App\Services;

use App\Database;
use App\Repositories\DashboardRepository;

final class DashboardService
{
    private const TASK_LIMIT = 8;
    private const ACTIVITY_LIMIT = 12;

    /**
     * Ringkasan read-only dari 4 view database untuk user yang login.
     */
    public static function overview(array $user): array
    {
        $pdo = Database::connection();
        $userId = $user['id'];

        $projects = array_map(static fn (array $r): array => [
            'id' => $r['id'],
            'key' => $r['project_key'],
            'name' => $r['project_name'],
            'segmentCount' => (int) $r['segment_count'],
            'totalTasks' => (int) $r['total_tasks'],
            'idea' => (int) $r['idea_count'],
            'todo' => (int) $r['todo_count'],
            'inProgress' => (int) $r['in_progress_count'],
            'needsReview' => (int) $r['needs_review_count'],
            'done' => (int) $r['done_count'],
            'archived' => (int) $r['archived_count'],
        ], DashboardRepository::projectSummaries($pdo, $userId));

        $w = DashboardRepository::userWorkload($pdo, $userId) ?? [];
        $workload = [
            'activeTasks' => (int) ($w['active_tasks'] ?? 0),
            'idea' => (int) ($w['idea_count'] ?? 0),
            'todo' => (int) ($w['todo_count'] ?? 0),
            'inProgress' => (int) ($w['in_progress_count'] ?? 0),
            'needsReview' => (int) ($w['needs_review_count'] ?? 0),
            'highPriority' => (int) ($w['high_priority_count'] ?? 0),
        ];

        $tasks = array_map(static fn (array $r): array => [
            'displayId' => $r['display_id'],
            'title' => $r['title'],
            'projectKey' => $r['project_key'],
            'segmentName' => $r['segment_name'],
            'status' => $r['status'],
            'priority' => $r['priority'],
            'dueDate' => $r['due_date'] ?? null,
            'assigneeName' => $r['assignee_name'],
            'assigneeUsername' => $r['assignee_username'],
            'updatedAt' => (int) $r['updated_at'],
        ], DashboardRepository::recentTasks($pdo, $userId, self::TASK_LIMIT));

        $activity = array_map(
            static fn (array $r): array => TaskService::toHistoryDTO($r) + ['taskDisplayId' => $r['task_display_id']],
            DashboardRepository::recentActivity($pdo, $userId, self::ACTIVITY_LIMIT)
        );

        return [
            'projects' => $projects,
            'workload' => $workload,
            'tasks' => $tasks,
            'activity' => $activity,
            'generatedAt' => Database::nowMs(),
        ];
    }
}
