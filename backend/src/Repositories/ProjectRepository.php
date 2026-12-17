<?php

declare(strict_types=1);

namespace App\Repositories;

final class ProjectRepository
{
    public static function findByKey(\PDO $pdo, string $key): ?array
    {
        $stmt = $pdo->prepare('SELECT * FROM projects WHERE `key` = :key');
        $stmt->execute(['key' => $key]);
        $row = $stmt->fetch();
        return $row === false ? null : $row;
    }

    public static function findById(\PDO $pdo, string $id): ?array
    {
        $stmt = $pdo->prepare('SELECT * FROM projects WHERE id = :id');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row === false ? null : $row;
    }

    public static function listAll(\PDO $pdo): array
    {
        $stmt = $pdo->query('SELECT * FROM projects ORDER BY created_at ASC');
        return $stmt->fetchAll();
    }

    public static function insert(\PDO $pdo, array $row): void
    {
        $stmt = $pdo->prepare(
            'INSERT INTO projects (id, `key`, name, next_seq, archive_after_hours, created_by, created_at)
             VALUES (:id, :key, :name, :next_seq, :archive_after_hours, :created_by, :created_at)'
        );
        $stmt->execute([
            'id' => $row['id'],
            'key' => $row['key'],
            'name' => $row['name'],
            'next_seq' => $row['next_seq'],
            'archive_after_hours' => $row['archive_after_hours'],
            'created_by' => $row['created_by'],
            'created_at' => $row['created_at'],
        ]);
    }

    public static function deleteById(\PDO $pdo, string $projectId): void
    {
        $pdo->prepare('DELETE tt FROM task_tags tt INNER JOIN tasks t ON t.id = tt.task_id WHERE t.project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE th FROM task_history th INNER JOIN tasks t ON t.id = th.task_id WHERE t.project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE taq FROM task_archive_queue taq INNER JOIN tasks t ON t.id = taq.task_id WHERE t.project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE tah FROM task_assignment_history tah INNER JOIN tasks t ON t.id = tah.task_id WHERE t.project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE FROM tasks WHERE project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE FROM segments WHERE project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE FROM project_members WHERE project_id = ?')
            ->execute([$projectId]);
        $pdo->prepare('DELETE FROM projects WHERE id = ?')
            ->execute([$projectId]);
    }
}
