<?php

declare(strict_types=1);

namespace App\Repositories;

final class SegmentRepository
{
    public static function findById(\PDO $pdo, string $id): ?array
    {
        $stmt = $pdo->prepare('SELECT * FROM segments WHERE id = :id');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row === false ? null : $row;
    }

    public static function findByProjectAndName(\PDO $pdo, string $projectId, string $name): ?array
    {
        $stmt = $pdo->prepare('SELECT * FROM segments WHERE project_id = :project_id AND name = :name');
        $stmt->execute(['project_id' => $projectId, 'name' => $name]);
        $row = $stmt->fetch();
        return $row === false ? null : $row;
    }

    public static function listByProject(\PDO $pdo, string $projectId): array
    {
        $stmt = $pdo->prepare('SELECT * FROM segments WHERE project_id = :project_id ORDER BY position ASC');
        $stmt->execute(['project_id' => $projectId]);
        return $stmt->fetchAll();
    }

    public static function maxPosition(\PDO $pdo, string $projectId): int
    {
        $stmt = $pdo->prepare('SELECT MAX(position) AS max_position FROM segments WHERE project_id = :project_id');
        $stmt->execute(['project_id' => $projectId]);
        $value = $stmt->fetchColumn();
        return $value === null ? 0 : (int) $value;
    }

    public static function insert(\PDO $pdo, array $row): void
    {
        $stmt = $pdo->prepare(
            'INSERT INTO segments (id, project_id, name, position, created_at)
             VALUES (:id, :project_id, :name, :position, :created_at)'
        );
        $stmt->execute([
            'id' => $row['id'],
            'project_id' => $row['project_id'],
            'name' => $row['name'],
            'position' => $row['position'],
            'created_at' => $row['created_at'],
        ]);
    }

    public static function deleteById(\PDO $pdo, string $segmentId): void
    {
        $pdo->prepare('DELETE tt FROM task_tags tt INNER JOIN tasks t ON t.id = tt.task_id WHERE t.segment_id = ?')
            ->execute([$segmentId]);
        $pdo->prepare('DELETE th FROM task_history th INNER JOIN tasks t ON t.id = th.task_id WHERE t.segment_id = ?')
            ->execute([$segmentId]);
        $pdo->prepare('DELETE taq FROM task_archive_queue taq INNER JOIN tasks t ON t.id = taq.task_id WHERE t.segment_id = ?')
            ->execute([$segmentId]);
        $pdo->prepare('DELETE tah FROM task_assignment_history tah INNER JOIN tasks t ON t.id = tah.task_id WHERE t.segment_id = ?')
            ->execute([$segmentId]);
        $pdo->prepare('DELETE FROM tasks WHERE segment_id = ?')
            ->execute([$segmentId]);
        $pdo->prepare('DELETE FROM segments WHERE id = ?')
            ->execute([$segmentId]);
    }
}
