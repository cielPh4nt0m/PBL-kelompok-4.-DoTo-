# Graph Report - PBL-kelompok-4.-DoTo-  (2026-12-18)

## Corpus Check
- 99 files · ~430,654 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 846 nodes · 1937 edges · 46 communities (41 shown, 5 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 57 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `69c57ebe`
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
- SecurityAuditRepository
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
- ProjectRepository
- initProfilePage
- fe-shell.js
- API
- Desain Database DoTo
- 2. Unified Modeling Language (UML)
- DashboardRepository
- 1. Data Flow Diagram (DFD)
- Permintaan ke Backend: AI Preferences (pengaturan, izin, dan riwayat Agen AI)
- Permintaan ke Backend: pengaturan & pemicu notifikasi
- Menjalankan & Pengujian Lokal
- database.md

## God Nodes (most connected - your core abstractions)
1. `Request` - 77 edges
2. `Database` - 76 edges
3. `Authenticator` - 70 edges
4. `Response` - 68 edges
5. `UserService` - 46 edges
6. `Validator` - 44 edges
7. `TaskService` - 42 edges
8. `Config` - 40 edges
9. `UserRepository` - 38 edges
10. `errorText()` - 33 edges

## Surprising Connections (you probably didn't know these)
- `startTwoFactor()` --calls--> `errorText()`  [EXTRACTED]
  public/assets/js/security.js → public/assets/js/api.js
- `init()` --indirect_call--> `holdButton()`  [INFERRED]
  public/assets/js/fe-shell.js → public/assets/js/pages/profile-settings.js
- `checkAiReminders()` --calls--> `addLog()`  [EXTRACTED]
  public/assets/js/notify.js → public/assets/js/ai-prefs.js
- `resolve()` --calls--> `updateLog()`  [EXTRACTED]
  public/assets/js/pages/ai.js → public/assets/js/ai-prefs.js
- `myActiveTasks()` --calls--> `unpackMeta()`  [EXTRACTED]
  public/assets/js/ai-prefs.js → public/assets/js/meta.js

## Import Cycles
- None detected.

## Communities (46 total, 5 thin omitted)

### Community 0 - "Request"
Cohesion: 0.05
Nodes (20): Authenticator, AiController, AuthController, DashboardController, MeController, ProjectController, ProjectMemberController, SecurityController (+12 more)

### Community 1 - "board.js"
Cohesion: 0.07
Nodes (66): api, ApiError, apiWithHeaders(), errorText(), request(), formatDate(), h(), param() (+58 more)

### Community 2 - "ValidationException"
Cohesion: 0.10
Nodes (7): ConflictException, HttpException, NotFoundException, UnauthorizedException, ValidationException, Router, RuntimeException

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
Nodes (35): addLog(), packDescription(), actionCard(), activeSegments, agentApi, applyPerms(), askBackendOrFallback(), cellsOf() (+27 more)

### Community 7 - "doto.js"
Cohesion: 0.16
Nodes (11): api, COMMANDS, configPath, fail(), help(), main(), PRIORITIES, readConfig() (+3 more)

### Community 8 - "Kamus Data Lengkap (Data Dictionary — 13 Tabel)"
Cohesion: 0.14
Nodes (14): 10. `task_archive_queue`, 11. `task_assignment_history`, 12. `security_audit_logs`, 13. `schema_migrations` *(dibuat otomatis oleh `migrate.php`)*, 1. `users`, 2. `api_tokens`, 3. `notification_preferences`, 4. `projects` (+6 more)

### Community 9 - "Database"
Cohesion: 0.12
Nodes (4): Database, PDO, PDO, Uuid

### Community 11 - "SecurityAuditRepository"
Cohesion: 0.24
Nodes (3): SecurityAuditRepository, EmailOtpService, PDO

### Community 12 - "schema.sql"
Cohesion: 0.32
Nodes (16): api_tokens, notification_preferences, project_members, projects, security_audit_logs, segments, task_archive_queue, task_assignment_history (+8 more)

### Community 13 - "ApiTokenRepository"
Cohesion: 0.11
Nodes (4): ApiTokenRepository, PDO, Enums, Token

### Community 14 - "ai-prefs.js"
Cohesion: 0.09
Nodes (52): AI_DEFAULTS, B_ENUMS, buildAutoMessages(), clearLog(), clone(), composeAuto(), dueEnd(), ENUMS (+44 more)

### Community 15 - "server.js"
Cohesion: 0.25
Nodes (5): api, apiUrl, priority, server, status

### Community 16 - "TaskRepository"
Cohesion: 0.06
Nodes (11): AuthContext, PDO, ProjectMemberRepository, PDO, TaskHistoryRepository, PDO, TaskRepository, PDO (+3 more)

### Community 17 - "DoTo — Panduan Arsitektur & Konvensi Repo"
Cohesion: 0.25
Nodes (7): Catatan Branch `origin/FE`, DoTo — Panduan Arsitektur & Konvensi Repo, graphify, Peta Modul Backend (`backend/src/`), Peta Modul Frontend (`public/assets/js/`), Rujukan & Verifikasi, Stack & Web Root

### Community 18 - "DoTo — Panduan Arsitektur & Konvensi Repo"
Cohesion: 0.25
Nodes (7): Catatan Branch `origin/FE`, DoTo — Panduan Arsitektur & Konvensi Repo, graphify, Peta Modul Backend (`backend/src/`), Peta Modul Frontend (`public/assets/js/`), Rujukan & Verifikasi, Stack & Web Root

### Community 19 - "calendar.js"
Cohesion: 0.17
Nodes (19): colorOf(), COLORS, diffDays(), esc(), fmtDate(), load(), parseDate(), plusDays() (+11 more)

### Community 21 - "public/assets/js/theme.js"
Cohesion: 0.39
Nodes (6): apply(), banner(), missingFiles(), report(), resolve(), sync()

### Community 32 - "UserRepository"
Cohesion: 0.21
Nodes (3): PDO, UserRepository, PDO

### Community 33 - "i18n.js"
Cohesion: 0.20
Nodes (11): initGoogleAuth(), handleGoogleResponse(), tryInit(), apply(), attrs(), fill(), start(), text() (+3 more)

### Community 35 - "initProfilePage"
Cohesion: 0.33
Nodes (10): initProfilePage(), available(), buildTeams(), fill(), live(), sendProfileOtp(), showVerify(), startPfCooldown() (+2 more)

### Community 36 - "fe-shell.js"
Cohesion: 0.05
Nodes (58): ACTION_LABEL, activityFeed(), ago(), dyn(), e(), renderDashboardViews(), STATUS_LABEL, tasksTable() (+50 more)

### Community 40 - "API"
Cohesion: 0.33
Nodes (6): AI Assistant, API, Konfigurasi & Autentikasi, Profil, Notifikasi, Keamanan, 2FA & Token, Projects, Members & Segments, Tasks

### Community 41 - "Desain Database DoTo"
Cohesion: 0.22
Nodes (9): CDM (Conceptual Data Model), Constraint dan Index (36 Definisi), Daftar Entitas CDM (12 Entitas Bisnis), Desain Database DoTo, Kardinalitas Relasi CDM (16 Relasi), Nilai Enum, PDM (Physical Data Model), Trigger MySQL/MariaDB (+1 more)

### Community 42 - "2. Unified Modeling Language (UML)"
Cohesion: 0.29
Nodes (7): 2.1 Use Case Diagram, 2.2 Activity Diagram 1 — Siklus Hidup Tugas & Trigger Arsip Otomatis, 2.3 Activity Diagram 2 — Chat Asisten AI (Human-in-the-Loop), 2.4 Sequence Diagram 1 — Autentikasi Google OAuth 2.0 & Auto-Join K4, 2.5 Sequence Diagram 2 — Perubahan Status Tugas ke `done` & 3 Trigger MySQL, 2.6 Class Diagram — Arsitektur Berlapis Backend PHP Native (`App\*`), 2. Unified Modeling Language (UML)

### Community 44 - "DashboardRepository"
Cohesion: 0.29
Nodes (3): DashboardRepository, PDO, DashboardService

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
- **137 isolated node(s):** `STATUSES`, `PRIORITIES`, `STATUS_LABEL`, `configPath`, `api` (+132 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **5 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Database` connect `Database` to `Request`, `UserRepository`, `ValidationException`, `ProjectRepository`, `SegmentRepository`, `SecurityAuditRepository`, `DashboardRepository`, `ApiTokenRepository`, `TaskRepository`, `SecurityService`, `Config`?**
  _High betweenness centrality (0.051) - this node is a cross-community bridge._
- **Why does `Config` connect `Config` to `Request`, `Database`, `ValidationException`, `ApiTokenRepository`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Why does `Request` connect `Request` to `ValidationException`, `ApiTokenRepository`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `UserService` (e.g. with `.add()` and `.archiveEligibleTasks()`) actually correct?**
  _`UserService` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `STATUSES`, `PRIORITIES`, `STATUS_LABEL` to the rest of the system?**
  _137 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Request` be split into smaller, more focused modules?**
  _Cohesion score 0.05093503937007874 - nodes in this community are weakly interconnected._
- **Should `board.js` be split into smaller, more focused modules?**
  _Cohesion score 0.07416267942583732 - nodes in this community are weakly interconnected._