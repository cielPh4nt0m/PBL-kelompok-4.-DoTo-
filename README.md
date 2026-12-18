# DoTo

DoTo: aplikasi manajemen tugas tim & agen AI. Proyek PBL Kelompok 4.

Setiap **proyek** (mis. `WEB`) memiliki **segment** (kolom board) dan **tugas** (`WEB-1`, `WEB-2`, …) dengan alur status `idea → todo → in_progress → needs_review → done`, prioritas, assignee, tag, tautan, komentar, dan riwayat perubahan lengkap per kanal (`web`, `cli`, `agent`). Tugas berstatus `done` lebih dari 72 jam diarsipkan otomatis.

DoTo dapat diakses melalui tiga jalur:

- **Web (`public/`)**: HTML/CSS/Vanilla ES Modules dengan login password + 2FA TOTP/kode cadangan serta Google Sign-In.
- **CLI (`cli/doto.js`)**: Node.js tanpa dependensi eksternal, autentikasi via API token.
- **MCP Server (`mcp/server.js`)**: integrasi agent AI via Model Context Protocol dengan API token.

## Fitur Web (`public/`)

Semua antarmuka web dilayani dari web root tunggal `public/`:

- **Autentikasi & Onboarding**: `login.html` (password, verifikasi 2FA TOTP / kode cadangan, Google Sign-In), `register.html`, `welcome.html`.
- **Workspace & Tugas**:
  - `projects.html` — daftar dan pembuatan proyek.
  - `board.html` — papan Kanban dengan drag-and-drop berbasis Pointer Events antar status dan antar segment.
  - `calendar.html` — kalender & daftar target/jadwal terdekat (tanpa batas 5 item) dengan filter penuh.
  - `compact.html` — tampilan ringkas daftar tugas lintas status.
  - `task.html` — detail tugas, edit field, komentar, dan riwayat perubahan.
  - `members.html` & `tokens.html` — manajemen anggota proyek dan API token pribadi.
- **Asisten AI**: `ai.html` (terhubung ke `POST /api/ai/chat`, fallback lokal otomatis, dan renderer tabel Markdown) serta `ai-preferences.html`.
- **Akun, Preferensi & Keamanan**:
  - `profile.html` (`avatarUrl`, bio, peran, tim), `settings.html`, `appearance.html` (tema & mode tampilan).
  - `notifications.html` (preferensi notifikasi tersinkron ke server).
  - `security.html` (2FA TOTP RFC 6238 + 8 kode cadangan, daftar sesi aktif & logout semua perangkat, visibilitas profil `team`/`public`/`private`, ekspor arsip ZIP akun, serta penghapusan/anonimasi akun beserta log audit keamanan).
- **Dwibahasa**: dukungan penuh Bahasa Indonesia ↔ English melalui `i18n.js`.

## Struktur

```text
public/                   web root tunggal (halaman HTML, router.php, api/index.php)
  router.php              router dev server: alias case-insensitive & redirect 302 /todo.html → calendar.html
  api/index.php           front controller API (+ .htaccess untuk Apache/XAMPP)
  assets/css/design.css   stylesheet tunggal aplikasi web
  assets/js/              modul ES frontend (fe-shell.js, theme.js, i18n.js, security.js, pages/*, dll.)
backend/                  kode PHP native (di luar web root)
  autoload.php            autoloader PSR-4 sederhana untuk namespace App\
  routes.php              definisi seluruh rute HTTP /api/*
  bin/archive-cron.php    skrip cron pengarsipan tugas done > 72 jam
  database/
    setup.sql             inisialisasi database & user lokal
    schema.sql            skema tabel utama MySQL/MariaDB
    migrate.php           runner migrasi skema & trigger
    triggers/             4 trigger MySQL/MariaDB (01..04)
  src/
    Auth/                 Authenticator & AuthContext (cookie doto_session / Bearer token)
    Controllers/          handler HTTP tipis per domain
    Http/                 pengecualian HTTP terstruktur
    Repositories/         kueri PDO MySQL/MariaDB & audit log
    Services/             logika bisnis (User, Project, ProjectMember, Segment, Task, Security)
    Support/              Enums, Token, Totp, Uuid, Validator
  tests/
    security_2fa_test.php    uji unit & integrasi fitur keamanan/2FA/akun
    trigger_integration.php  uji integrasi trigger database pada DB scratch
cli/doto.js               CLI DoTo (Node ≥ 20, tanpa dependency)
mcp/                      MCP server untuk agent AI (Node ≥ 20)
docs/                     dokumentasi desain: database.md, system-design.md, diagram CDM/PDM/UML/DFD
```

Dokumentasi arsitektur lengkap tersedia di [`docs/database.md`](docs/database.md) dan [`docs/system-design.md`](docs/system-design.md).

## Kebutuhan

- PHP ≥ 8.1 dengan ekstensi `pdo_mysql` (plus `openssl`/`curl` bila mengaktifkan fitur OAuth/AI eksternal)
- MySQL atau MariaDB
- Node.js ≥ 20 (untuk CLI dan MCP server)

## Menjalankan & Pengujian Lokal

### 1. Siapkan database

**MariaDB/MySQL:** buat database `doto` dan user `doto`:

```bash
sudo mariadb < backend/database/setup.sql
```

**XAMPP:** buat database `doto` lewat phpMyAdmin, lalu di `backend/.env` isi `DB_USER=root` dan kosongkan `DB_PASS=`.

### 2. Konfigurasi dan migrasi

```bash
cp backend/.env.example backend/.env    # sesuaikan DB, Google Client ID, atau API key AI bila perlu
php -d extension=pdo_mysql backend/database/migrate.php
```

> Flag `-d extension=pdo_mysql` diperlukan jika ekstensi `pdo_mysql` belum diaktifkan di `php.ini`. Migrasi memasang skema tabel serta 4 trigger MySQL/MariaDB secara idempoten; detail trigger ada di [`docs/database.md`](docs/database.md#trigger-mysqlmariadb).

### 3. Jalankan server pengembangan

```bash
php -d extension=pdo_mysql -S 127.0.0.1:8080 -t public public/router.php
```

Buka `http://127.0.0.1:8080`, lalu **Register** untuk membuat akun atau login dengan Google Sign-In jika dikonfigurasi.

**XAMPP:** salin folder repo ke `htdocs/`, lalu akses `http://localhost/<nama-folder>/public/`. File `public/api/.htaccess` meneruskan seluruh permintaan API ke `public/api/index.php`.

### 4. Pengujian lokal

```bash
php -d extension=pdo_mysql backend/tests/security_2fa_test.php
DB_NAME=doto_trigger_scratch php -d extension=pdo_mysql backend/tests/trigger_integration.php
```

> `trigger_integration.php` mewajibkan nama database berawalan `doto_trigger_scratch` agar tidak menyentuh database utama.

### 5. Archive otomatis (opsional)

Board otomatis mengarsipkan tugas `done` > 72 jam saat dibuka. Untuk penjadwalan berkala di server:

```cron
0 * * * * php -d extension=pdo_mysql /path/ke/repo/backend/bin/archive-cron.php
```

## CLI

Buat API token di halaman **Tokens** (`tokens.html`), lalu jalankan:

```bash
node cli/doto.js config set-url http://127.0.0.1:8080
node cli/doto.js config set-token doto_xxxxx
node cli/doto.js board WEB
node cli/doto.js task create WEB "To Do" "Tulis laporan" -p high -t docs
node cli/doto.js task status WEB-1 in_progress
node cli/doto.js help
```

Konfigurasi CLI disimpan di `~/.config/doto/config.json`.

## MCP Server (Agent AI)

```bash
cd mcp && npm install
```

Contoh konfigurasi pada klien MCP:

```json
{
  "mcpServers": {
    "doto": {
      "command": "node",
      "args": ["/path/ke/repo/mcp/server.js"],
      "env": {
        "DOTO_API_URL": "http://127.0.0.1:8080",
        "DOTO_API_TOKEN": "doto_xxxxx",
        "DOTO_AGENT_NAME": "ai-agent"
      }
    }
  }
}
```

Tool yang tersedia: `list_projects`, `get_board`, `get_task`, `create_task`, `update_task_status`, `update_task_priority`, `reassign_task`, `add_comment`, `get_task_history`, dan `search_tasks`.

## API

Semua endpoint didefinisikan di `backend/routes.php` di bawah prefix `/api` menggunakan format JSON. Kecuali endpoint publik/login/registrasi, request wajib terautentikasi melalui:

- cookie sesi `doto_session` (login web, divalidasi terhadap `users.session_version` dan `users.deleted_at`), atau
- header `Authorization: Bearer doto_...` (token dari `api_tokens`).

Header opsional `X-Client-Channel: web|cli|agent` dan `X-Agent-Name` dicatat pada riwayat perubahan tugas.

### Konfigurasi & Autentikasi

| Method | Path | Keterangan |
|---|---|---|
| `GET` | `/api/config/public` | Konfigurasi publik frontend (mis. Google Client ID, status fitur) — tanpa login |
| `POST` | `/api/auth/register` | `{username, email, password}` — buat akun baru (tanpa login) |
| `POST` | `/api/auth/login` | `{login, password, code?}` — login username/email + verifikasi 2FA bila aktif (tanpa login) |
| `POST` | `/api/auth/google` | `{credential}` atau `{idToken}` — login/registrasi Google OAuth (tanpa login) |
| `POST` | `/api/auth/forgot-password` | `{login}` — kirim kode OTP 6 digit ke email akun untuk reset kata sandi (tanpa login) |
| `POST` | `/api/auth/verify-reset-otp` | `{login, code}` — validasi kode OTP 6 digit sebelum menyetel kata sandi baru (tanpa login) |
| `POST` | `/api/auth/reset-password` | `{login, code, newPassword}` — verifikasi & konsumsi OTP, lalu perbarui kata sandi (tanpa login) |
| `POST` | `/api/auth/logout` | Akhiri sesi browser saat ini |
| `POST` | `/api/auth/logout-all` | Putus seluruh sesi aktif dengan menaikkan `session_version` |

### Profil, Notifikasi, Keamanan, 2FA & Token

| Method | Path | Keterangan |
|---|---|---|
| `GET` | `/api/users/check` | Cek ketersediaan `?username=` atau `?email=` |
| `GET` / `PATCH` | `/api/me` | Ambil atau perbarui profil (`name`, `username`, `email`, `role`, `bio`, `teamKey`, `avatarUrl`, `visibility`) |
| `POST` | `/api/me/email/send-otp` | Kirim kode OTP 6 digit ke email akun aktif untuk verifikasi |
| `POST` | `/api/me/email/verify` | `{code}` — verifikasi email akun menggunakan kode OTP 6 digit |
| `POST` | `/api/me/password` | Ubah atau reset password `{currentPassword?, newPassword, reset?, code?}` (`code` wajib saat `reset: true`) |
| `POST` | `/api/me/password-reset` | Kirim kode OTP reset kata sandi ke email akun aktif & catat audit keamanan |
| `GET` / `PUT` | `/api/me/notification-preferences` | Ambil atau simpan preferensi notifikasi user ke server |
| `POST` | `/api/me/2fa/setup` | Hasilkan secret TOTP & URI provisioning 2FA |
| `POST` | `/api/me/2fa/enable` | `{code}` — aktifkan 2FA & terbitkan 8 kode cadangan |
| `POST` | `/api/me/2fa/disable` | `{code}` — nonaktifkan 2FA (kode TOTP atau kode cadangan) |
| `GET` | `/api/me/export` | Unduh data akun lengkap (profil, proyek, tugas, log audit) untuk arsip ZIP |
| `POST` | `/api/me/delete` | `{confirm}` — hapus/anonimasi akun & catat log audit |
| `GET` / `POST` | `/api/me/tokens` | Daftar token API pribadi / buat token `{label}` |
| `DELETE` | `/api/tokens/:id` | Cabut token API milik sendiri |

### AI Assistant

| Method | Path | Keterangan |
|---|---|---|
| `POST` | `/api/ai/chat` | `{message, projectKey?, history?}` — chat asisten AI dengan konteks proyek |

### Projects, Members & Segments

| Method | Path | Keterangan |
|---|---|---|
| `GET` / `POST` | `/api/projects` | Daftar proyek user / buat proyek `{key, name}` |
| `GET` | `/api/projects/:key` | Detail proyek |
| `GET` | `/api/projects/:key/board` | Data board lengkap (`?includeArchived=true`) |
| `GET` | `/api/projects/:key/members` | Daftar anggota proyek (menghormati `users.visibility = 'private'`) |
| `POST` | `/api/projects/:key/members` | Pembuat proyek menambah anggota terdaftar `{email}` |
| `DELETE` | `/api/projects/:key/members/:userId` | Pembuat proyek menghapus anggota tanpa tugas aktif |
| `GET` / `POST` | `/api/projects/:key/segments` | Daftar atau buat segment `{name}` |

### Tasks

| Method | Path | Keterangan |
|---|---|---|
| `POST` | `/api/projects/:key/tasks` | `{segmentName, title, description?, status?, priority?, tags?, assigneeEmail?}` (status awal tidak boleh `done`) |
| `GET` | `/api/tasks/search` | Cari tugas `?q&project&status&assignee&includeArchived` |
| `GET` / `PATCH` | `/api/tasks/:displayId` | Detail tugas / ubah field `{title?, description?, segmentId?, links?, tags?}` |
| `PATCH` | `/api/tasks/:displayId/status` | `{status}` — perbarui status tugas |
| `PATCH` | `/api/tasks/:displayId/priority` | `{priority}` — perbarui prioritas tugas |
| `PATCH` | `/api/tasks/:displayId/assignee` | `{assigneeEmail}` — tugaskan ulang |
| `POST` | `/api/tasks/:displayId/comments` | `{comment}` — tambah komentar pada tugas |
| `GET` | `/api/tasks/:displayId/history` | Riwayat perubahan tugas (`?limit`) |
