# Pesan untuk Backend: endpoint `GET /api/dashboard`

Halo, frontend menambahkan bagian **"Tugas terbaru"** dan **"Aktivitas terbaru"** di `welcome.html`. Saat ini datanya masih dari `mock-api.js`. Tolong sediakan endpoint di bawah supaya bisa dipakai data asli.

## Ringkasan

| | |
|---|---|
| Endpoint | `GET /api/dashboard` |
| Auth | Sama seperti endpoint lain (`Authenticator::resolveUser`): sesi cookie atau Bearer token |
| Sifat | **Read-only**. Tidak ada POST/PATCH/DELETE. |
| Parameter | Tidak ada |
| Cakupan data | Hanya proyek yang diikuti user yang login (`project_members`) |
| Sumber | Empat view yang **sudah ada** di `schema.sql`. **Tidak perlu migrasi.** |

## Bentuk respons (200)

```json
{
  "projects": [
    { "id": "uuid", "key": "UIUX", "name": "Agenda Lomba UI/UX",
      "segmentCount": 1, "totalTasks": 3,
      "idea": 0, "todo": 1, "inProgress": 1, "needsReview": 0, "done": 0, "archived": 1 }
  ],
  "workload": {
    "activeTasks": 2, "idea": 0, "todo": 1, "inProgress": 1,
    "needsReview": 0, "highPriority": 1
  },
  "tasks": [
    { "displayId": "UIUX-1", "title": "Riset kompetitor lomba", "projectKey": "UIUX",
      "segmentName": "To Do", "status": "in_progress", "priority": "high",
      "dueDate": "2026-12-16", "assigneeName": "Erhan", "assigneeUsername": "erhan",
      "updatedAt": 1781000000000 }
  ],
  "activity": [
    { "id": "uuid", "taskId": "uuid", "taskDisplayId": "UIUX-1",
      "actorUserId": "uuid", "actorUsername": "erhan", "actorChannel": "web",
      "agentName": null, "action": "created", "fieldName": null,
      "oldValue": null, "newValue": "UIUX-1", "comment": null,
      "createdAt": 1781000000000 }
  ],
  "generatedAt": 1781000000000
}
```

Catatan format:
- Semua waktu berupa epoch **milidetik** (sama seperti kolom lain).
- `dueDate` berformat `YYYY-MM-DD` atau `null`.
- Isi `activity` memakai bentuk yang sama dengan `TaskService::toHistoryDTO`, ditambah `taskDisplayId`.
- Isi `tasks` maksimal 8 baris dan `activity` maksimal 12 baris, urut terbaru dulu. Frontend menampilkan 5 teratas dari masing-masing.

## Sumber data per bagian

| Bagian respons | View | Aturan |
|---|---|---|
| `projects` | `v_project_summary` | `WHERE id IN (proyek yang diikuti user)`, urut nama |
| `workload` | `v_user_workload` | `WHERE id = user login` (hanya milik sendiri) |
| `tasks` | `v_task_detail` | `archived_at IS NULL` dan proyek yang diikuti, urut `updated_at DESC`, limit 8 |
| `activity` | `v_task_history_detail` | Proyek yang diikuti, urut `created_at DESC`, limit 12 |

## File yang sudah disiapkan frontend

Draf lengkap sudah ada dan lolos `php -l`. Silakan dipakai atau disesuaikan.

- `backend/routes.php`: ditambah `use App\Controllers\DashboardController;` dan satu baris:
  `$router->add('GET', '/api/dashboard', [DashboardController::class, 'overview']);`
- `backend/src/Controllers/DashboardController.php`
- `backend/src/Services/DashboardService.php`
- `backend/src/Repositories/DashboardRepository.php`

## Yang tolong dicek

1. Query belum dijalankan ke database sungguhan. Nama kolom dicocokkan dengan definisi view di `schema.sql`, tapi tolong uji sekali.
2. Pastikan user yang **bukan anggota** proyek tidak melihat tugas atau aktivitasnya (seharusnya tertangani oleh filter `project_members`).
3. Pastikan user tanpa proyek tetap mendapat 200 dengan `projects: []`, `tasks: []`, `activity: []` dan `workload` berisi angka 0.
4. `LIMIT` di-clamp 1 sampai 50 di repository, tidak diambil dari input user.

## Setelah backend siap

Frontend cukup mematikan mock: ubah `USE_MOCK = false` di `assets/js/mock-api.js` (atau hapus tag `<script>`-nya di `welcome.html`). Tidak ada perubahan kode frontend lain.

## Opsional, kalau nanti dibutuhkan

`projects` dan `workload` saat ini **belum ditampilkan** di UI (dianggap duplikat dengan statistik di atas halaman), tapi tetap dikirim supaya mudah dimunculkan lagi. Kalau ingin ringan, boleh dilewati dulu: frontend hanya membaca `tasks` dan `activity`.
