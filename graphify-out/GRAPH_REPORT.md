# Graph Report - PBL-kelompok-4.-DoTo-  (2026-12-02)

## Corpus Check
- 93 files · ~380,300 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 772 nodes · 1751 edges · 48 communities (42 shown, 6 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 51 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `93a9aea0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Request
- board.js
- ValidationException
- DoTo
- schema-postgres.sql
- package.json
- ai.js
- doto.js
- Kamus Data Lengkap (Data Dictionary — 13 Tabel)
- Database
- SegmentRepository
- security.js
- schema.sql
- ApiTokenRepository
- ai-prefs.js
- server.js
- TaskRepository
- DoTo — Panduan Arsitektur & Konvensi Repo
- DoTo — Panduan Arsitektur & Konvensi Repo
- calendar.js
- SecurityService
- public/assets/js/theme.js
- Config
- UserRepository
- i18n.js
- UserService.php
- notify.js
- fe-shell.js
- initProfilePage
- startNotifier
- loadAiPrefs
- API
- Desain Database DoTo
- 2. Unified Modeling Language (UML)
- 1. Data Flow Diagram (DFD)
- Permintaan ke Backend: AI Preferences (pengaturan, izin, dan riwayat Agen AI)
- Permintaan ke Backend: pengaturan & pemicu notifikasi
- Menjalankan & Pengujian Lokal
- database.md

## God Nodes (most connected - your core abstractions)
1. `Request` - 69 edges
2. `Database` - 66 edges
3. `Authenticator` - 62 edges
4. `Response` - 60 edges
5. `TaskService` - 41 edges
6. `Validator` - 40 edges
7. `UserService` - 39 edges
8. `UserRepository` - 33 edges
9. `errorText()` - 30 edges
10. `h()` - 30 edges

## Surprising Connections (you probably didn't know these)
- `startTwoFactor()` --calls--> `errorText()`  [EXTRACTED]
  public/assets/js/security.js → public/assets/js/api.js
- `init()` --indirect_call--> `holdButton()`  [INFERRED]
  public/assets/js/fe-shell.js → public/assets/js/pages/profile-settings.js
- `UnauthorizedException` --inherits--> `HttpException`  [EXTRACTED]
  backend/src/Http/UnauthorizedException.php → backend/src/Http/HttpException.php
- `checkAiReminders()` --calls--> `loadAiPrefs()`  [EXTRACTED]
  public/assets/js/notify.js → public/assets/js/ai-prefs.js
- `activityRows()` --calls--> `loadLog()`  [EXTRACTED]
  public/assets/js/pages/profile-settings.js → public/assets/js/ai-prefs.js

## Import Cycles
- None detected.

## Communities (48 total, 6 thin omitted)

### Community 0 - "Request"
Cohesion: 0.06
Nodes (19): Authenticator, AiController, AuthController, MeController, ProjectController, ProjectMemberController, SecurityController, SegmentController (+11 more)

### Community 1 - "board.js"
Cohesion: 0.09
Nodes (54): api, ApiError, apiWithHeaders(), errorText(), request(), formatDate(), h(), param() (+46 more)

### Community 2 - "ValidationException"
Cohesion: 0.06
Nodes (11): ConflictException, HttpException, NotFoundException, ValidationException, PDO, ProjectMemberRepository, PDO, ProjectRepository (+3 more)

### Community 3 - "DoTo"
Cohesion: 0.33
Nodes (6): CLI, DoTo, Fitur Web (`public/`), Kebutuhan, MCP Server (Agent AI), Struktur

### Community 4 - "schema-postgres.sql"
Cohesion: 0.29
Nodes (13): api_tokens, create_project(), create_task(), projects, segments, task_history, task_tags, tasks (+5 more)

### Community 5 - "package.json"
Cohesion: 0.12
Nodes (16): bin, doto-mcp, dependencies, @modelcontextprotocol/sdk, zod, description, engines, node (+8 more)

### Community 6 - "ai.js"
Cohesion: 0.11
Nodes (34): NOTICE, actionCard(), activeSegments, agentApi, applyPerms(), askBackendOrFallback(), cellsOf(), content (+26 more)

### Community 7 - "doto.js"
Cohesion: 0.16
Nodes (11): api, COMMANDS, configPath, fail(), help(), main(), PRIORITIES, readConfig() (+3 more)

### Community 8 - "Kamus Data Lengkap (Data Dictionary — 13 Tabel)"
Cohesion: 0.14
Nodes (14): 10. `task_archive_queue`, 11. `task_assignment_history`, 12. `security_audit_logs`, 13. `schema_migrations` *(dibuat otomatis oleh `migrate.php`)*, 1. `users`, 2. `api_tokens`, 3. `notification_preferences`, 4. `projects` (+6 more)

### Community 9 - "Database"
Cohesion: 0.11
Nodes (5): Database, PDO, PDO, PDO, Uuid

### Community 11 - "security.js"
Cohesion: 0.15
Nodes (21): buildAccountZip(), clearLocalData(), detectDevice(), initSecurityPage(), doDelete(), doDownload(), doLogoutAll(), onSubmit() (+13 more)

### Community 12 - "schema.sql"
Cohesion: 0.32
Nodes (16): api_tokens, notification_preferences, project_members, projects, security_audit_logs, segments, task_archive_queue, task_assignment_history (+8 more)

### Community 14 - "ai-prefs.js"
Cohesion: 0.20
Nodes (20): addLog(), B_ENUMS, buildAutoMessages(), clearLog(), composeAuto(), dueEnd(), ENUMS, fmtDue() (+12 more)

### Community 15 - "server.js"
Cohesion: 0.25
Nodes (5): api, apiUrl, priority, server, status

### Community 16 - "TaskRepository"
Cohesion: 0.08
Nodes (9): AuthContext, PDO, TaskHistoryRepository, PDO, TaskRepository, PDO, TaskTagRepository, PDO (+1 more)

### Community 17 - "DoTo — Panduan Arsitektur & Konvensi Repo"
Cohesion: 0.25
Nodes (7): Catatan Branch `origin/FE`, DoTo — Panduan Arsitektur & Konvensi Repo, graphify, Peta Modul Backend (`backend/src/`), Peta Modul Frontend (`public/assets/js/`), Rujukan & Verifikasi, Stack & Web Root

### Community 18 - "DoTo — Panduan Arsitektur & Konvensi Repo"
Cohesion: 0.25
Nodes (7): Catatan Branch `origin/FE`, DoTo — Panduan Arsitektur & Konvensi Repo, graphify, Peta Modul Backend (`backend/src/`), Peta Modul Frontend (`public/assets/js/`), Rujukan & Verifikasi, Stack & Web Root

### Community 19 - "calendar.js"
Cohesion: 0.11
Nodes (30): META_END, META_MARKER, stripMeta(), unpackMeta(), colorOf(), COLORS, diffDays(), esc() (+22 more)

### Community 20 - "SecurityService"
Cohesion: 0.12
Nodes (3): SecurityAuditRepository, SecurityService, Totp

### Community 21 - "public/assets/js/theme.js"
Cohesion: 0.39
Nodes (6): apply(), banner(), missingFiles(), report(), resolve(), sync()

### Community 33 - "i18n.js"
Cohesion: 0.20
Nodes (11): initGoogleAuth(), handleGoogleResponse(), tryInit(), apply(), attrs(), fill(), start(), text() (+3 more)

### Community 35 - "notify.js"
Cohesion: 0.27
Nodes (10): AI_DEFAULTS, GROUP_OF, GROUPS, isOn(), permission(), savePrefs(), show(), testNotification() (+2 more)

### Community 36 - "fe-shell.js"
Cohesion: 0.10
Nodes (30): allProjects, buildSidebar(), colorOf(), COLORS, diffDays(), DotoTasks, ensureProjectAndTasks(), esc() (+22 more)

### Community 37 - "initProfilePage"
Cohesion: 0.39
Nodes (7): initProfilePage(), available(), buildTeams(), fill(), live(), showVerify(), validate()

### Community 38 - "startNotifier"
Cohesion: 0.41
Nodes (13): emit(), loadPrefs(), rd(), startNotifier(), checkAiReminders(), checkDeadlines(), classify(), diffTasks() (+5 more)

### Community 39 - "loadAiPrefs"
Cohesion: 0.29
Nodes (9): clone(), loadAiPrefs(), sanitize(), saveAiPrefs(), holdButton(), initAiPrefsPage(), activityRows(), render() (+1 more)

### Community 40 - "API"
Cohesion: 0.33
Nodes (6): AI Assistant, API, Konfigurasi & Autentikasi, Profil, Notifikasi, Keamanan, 2FA & Token, Projects, Members & Segments, Tasks

### Community 41 - "Desain Database DoTo"
Cohesion: 0.22
Nodes (9): CDM (Conceptual Data Model), Constraint dan Index (36 Definisi), Daftar Entitas CDM (12 Entitas Bisnis), Desain Database DoTo, Kardinalitas Relasi CDM (16 Relasi), Nilai Enum, PDM (Physical Data Model), Trigger MySQL/MariaDB (+1 more)

### Community 42 - "2. Unified Modeling Language (UML)"
Cohesion: 0.29
Nodes (7): 2.1 Use Case Diagram, 2.2 Activity Diagram 1 — Siklus Hidup Tugas & Trigger Arsip Otomatis, 2.3 Activity Diagram 2 — Chat Asisten AI (Human-in-the-Loop), 2.4 Sequence Diagram 1 — Autentikasi Google OAuth 2.0 & Auto-Join K4, 2.5 Sequence Diagram 2 — Perubahan Status Tugas ke `done` & 3 Trigger MySQL, 2.6 Class Diagram — Arsitektur Berlapis Backend PHP Native (`App\*`), 2. Unified Modeling Language (UML)

### Community 48 - "1. Data Flow Diagram (DFD)"
Cohesion: 0.40
Nodes (5): 1.1 DFD Level 0 (Diagram Konteks), 1.2 DFD Level 1 (Dekomposisi 6 Proses Utama), 1.3 DFD Level 2 — Proses 3.0 (Pengelolaan Tugas & Integrasi Trigger), 1. Data Flow Diagram (DFD), Desain Sistem DoTo (DFD & UML)

### Community 53 - "Permintaan ke Backend: AI Preferences (pengaturan, izin, dan riwayat Agen AI)"
Cohesion: 0.25
Nodes (7): 1. Preferensi AI per akun (bukan per proyek), 2. Penegakan izin di server (wajib), 3. Persetujuan aksi (Confirm before important actions), 4. Riwayat aktivitas AI (menu "AI Activity & Privacy"), 5. Pesan otomatis & pengingat (logika yang sekarang ada di frontend), Permintaan ke Backend: AI Preferences (pengaturan, izin, dan riwayat Agen AI), Pesan siap kirim

### Community 54 - "Permintaan ke Backend: pengaturan & pemicu notifikasi"
Cohesion: 0.29
Nodes (6): 1. Simpan pengaturan per akun, 2. Syarat data agar pengecekan frontend akurat, 3. Pemicu yang belum punya sumber data, 4. Ke depan: push dari server, Permintaan ke Backend: pengaturan & pemicu notifikasi, Pesan siap kirim

### Community 57 - "Menjalankan & Pengujian Lokal"
Cohesion: 0.33
Nodes (6): 1. Siapkan database, 2. Konfigurasi dan migrasi, 3. Jalankan server pengembangan, 4. Pengujian lokal, 5. Archive otomatis (opsional), Menjalankan & Pengujian Lokal

## Knowledge Gaps
- **135 isolated node(s):** `STATUSES`, `PRIORITIES`, `STATUS_LABEL`, `configPath`, `api` (+130 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **6 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Database` connect `Database` to `Request`, `UserService.php`, `ValidationException`, `SegmentRepository`, `ApiTokenRepository`, `TaskRepository`, `SecurityService`, `Config`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Why does `Request` connect `Request` to `UserService.php`, `ValidationException`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Why does `TaskService` connect `Request` to `ValidationException`, `SegmentRepository`, `TaskRepository`, `SecurityService`, `Config`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **What connects `STATUSES`, `PRIORITIES`, `STATUS_LABEL` to the rest of the system?**
  _135 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Request` be split into smaller, more focused modules?**
  _Cohesion score 0.0568234746157429 - nodes in this community are weakly interconnected._
- **Should `board.js` be split into smaller, more focused modules?**
  _Cohesion score 0.09216589861751152 - nodes in this community are weakly interconnected._
- **Should `ValidationException` be split into smaller, more focused modules?**
  _Cohesion score 0.058673469387755105 - nodes in this community are weakly interconnected._