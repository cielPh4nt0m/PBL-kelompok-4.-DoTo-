<?php

declare(strict_types=1);

namespace App\Services;

use App\Database;
use App\Http\ConflictException;
use App\Http\HttpException;
use App\Http\NotFoundException;
use App\Repositories\ProjectMemberRepository;
use App\Repositories\ProjectRepository;
use App\Support\Uuid;

final class ProjectService
{
    private const DEFAULT_ARCHIVE_AFTER_HOURS = 72;

    public static function createProject(string $key, string $name, string $createdBy): array
    {
        $pdo = Database::connection();

        if (ProjectRepository::findByKey($pdo, $key) !== null) {
            throw new ConflictException('A project with this key already exists');
        }

        $row = [
            'id' => Uuid::v4(),
            'key' => $key,
            'name' => $name,
            'next_seq' => 1,
            'archive_after_hours' => self::DEFAULT_ARCHIVE_AFTER_HOURS,
            'created_by' => $createdBy,
            'created_at' => Database::nowMs(),
        ];

        Database::transaction(function (\PDO $tx) use ($row, $createdBy): void {
            ProjectRepository::insert($tx, $row);
            ProjectMemberRepository::add($tx, $row['id'], $createdBy, $row['created_at']);
        });

        return $row;
    }

    public static function listProjects(): array
    {
        return ProjectRepository::listAll(Database::connection());
    }

    public static function getProjectByKeyOrThrow(string $key): array
    {
        $project = ProjectRepository::findByKey(Database::connection(), $key);
        if ($project === null) {
            throw new NotFoundException('Project not found');
        }
        return $project;
    }

    public static function deleteProject(string $key, string $actorUserId): void
    {
        $pdo = Database::connection();
        $project = self::getProjectByKeyOrThrow($key);

        if ($project['created_by'] !== $actorUserId && !ProjectMemberRepository::isMember($pdo, $project['id'], $actorUserId)) {
            throw new HttpException(403, 'Only project members can cancel this project');
        }

        Database::transaction(function (\PDO $tx) use ($project): void {
            ProjectRepository::deleteById($tx, $project['id']);
        });
    }
}
