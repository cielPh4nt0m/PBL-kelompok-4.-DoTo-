# DoTo — Panduan Arsitektur & Konvensi Repo

## Stack & Web Root

- **Backend (`backend/`)**: PHP ≥ 8.1 native tanpa framework, autoloader PSR-4 sederhana (`backend/autoload.php`), rute terpusat di `backend/routes.php`.
- **Database**: MySQL / MariaDB (`backend/database/schema.sql` + tepat 4 trigger di `backend/database/triggers/01..04`).
- **Frontend (`public/`)**: web root tunggal yang dilayani oleh `public/router.php` (alias case-insensitive + redirect 302 `/todo.html` → `calendar.html`) dan `public/api/index.php`. Menggunakan Vanilla ES Modules (`public/assets/js/`) dan satu stylesheet (`public/assets/css/design.css`). Tidak ada file statis duplikat di root repo.

## Peta Modul Frontend (`public/assets/js/`)

- **Shell & pengaturan**:
  - `fe-shell.js`: sidebar, status akun/`avatarUrl`, modal tugas, dan `welcome.html`.
  - `pages/profile-settings.js`: `holdButton`, Profile, Settings, Appearance, Notifications, dan AI Preferences.
  - `security.js` + `zip.js`: pengaturan 2FA TOTP, sesi aktif, visibilitas profil (`team`/`public`/`private`), ekspor ZIP akun, dan penghapusan/anonimasi akun.
  - `auth-page.js`: helper bersama `login.html` & `register.html` (hold-to-reveal password + Google Sign-In).
- **Tema, notifikasi & i18n**:
  - `theme.js`: memuat sinkron `i18n.js` dua arah ID↔EN dengan `MutationObserver`; wajib beri `data-no-i18n="1"` pada teks dinamis user, isi chat AI, serta kode/secret 2FA agar tidak ikut diterjemahkan.
  - `notify.js`: preferensi notifikasi tersinkron ke `/api/me/notification-preferences`.
  - `ai-prefs.js`: preferensi AI di `localStorage`.
- **Halaman utama**:
  - `pages/board.js`: Kanban board dengan drag-and-drop Pointer Events lintas status dan lintas segment.
  - `pages/calendar.js`: jadwal & daftar target terdekat tanpa batas 5 item.
  - `pages/compact.js`: daftar tugas ringkas lintas status.
  - `pages/ai.js`: asisten AI (`POST /api/ai/chat`) dengan fallback lokal + renderer tabel Markdown.
  - `pages/projects.js`, `pages/task.js`, `pages/members.js`, `pages/tokens.js`.

## Peta Modul Backend (`backend/src/`)

- **Auth & sesi**: `Auth/Authenticator.php` — autentikasi Bearer token (`api_tokens`) atau cookie `doto_session`, memvalidasi `users.session_version` dan `users.deleted_at`.
- **Keamanan & 2FA**:
  - `Support/Totp.php` (RFC 6238 SHA1 6-digit + 8 kode cadangan hash SHA-256).
  - `Services/SecurityService.php`, `Controllers/SecurityController.php`, `Repositories/SecurityAuditRepository.php` (`security_audit_logs`).
- **Domain utama**: `Services/UserService.php`, `Services/ProjectService.php`, `Services/ProjectMemberService.php` (menghormati `users.visibility = 'private'`), `Services/SegmentService.php`, `Services/TaskService.php`, `Controllers/AiController.php`.

## Catatan Branch `origin/FE`

Branch `origin/FE` berisi prototipe antarmuka berbasis `mock-api.js` di root repo. **Jangan di-merge mentah ke `main`** karena akan menimpa integrasi backend di `public/`; porting perubahan UI secara selektif ke dalam `public/`.

## Rujukan & Verifikasi

- Dokumen utama: `README.md`, `docs/database.md`, `docs/system-design.md`.
- Migrasi DB: `php -d extension=pdo_mysql backend/database/migrate.php`
- Pengujian:
  - `php -d extension=pdo_mysql backend/tests/security_2fa_test.php`
  - `DB_NAME=doto_trigger_scratch php -d extension=pdo_mysql backend/tests/trigger_integration.php`
- Lint sebelum commit: `php -l` untuk file PHP yang diubah, `node --check` untuk file JS/ESM yang diubah, dan `graphify update .` setelah mengubah kode.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- For codebase questions, first run `graphify query "<question>"` when graphify-out/graph.json exists. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
