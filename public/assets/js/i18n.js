/* Doto – terjemahan antarmuka (Indonesia <-> English).
   Bahasa diambil dari localStorage "doto-lang" (diatur di Settings > Language). Dimuat sinkron oleh theme.js.
   Cara kerja: setiap teks yang tampil (termasuk yang dirender JS) dicocokkan utuh dengan kamus PAIRS atau pola PATTERNS,
   lalu diganti ke bahasa terpilih. Kamus berlaku dua arah, jadi halaman yang aslinya berbahasa Inggris
   ikut menjadi Indonesia saat memilih Bahasa Indonesia, dan sebaliknya.
   Menambah terjemahan: tambahkan pasangan [indonesia, inggris] ke PAIRS ({0}, {1} = bagian dinamis di PATTERNS). */
(function () {
  'use strict';
  var LANG = 'id';
  try { LANG = localStorage.getItem('doto-lang') === 'en' ? 'en' : 'id'; } catch (e) { /* default id */ }
  var root = document.documentElement;
  root.lang = LANG;
  window.DotoLang = { get: function () { return LANG; } };

  /* ---------- kamus kalimat tetap: [indonesia, inggris] ---------- */
  var PAIRS = [
    ['Lakukan semuanya dalam sekejap mata -', 'Do everything in a blink of an eye -'], ['Token API', 'API Tokens'], ['Pilih proyek', 'Select project'],
    ['Selamat Datang', 'Welcome'], ['Selamat datang di Doto,', 'Welcome to Doto,'], ['Token', 'Tokens'], ['Token API', 'API tokens'], ['Ciutkan', 'Collapse'], ['Perluas', 'Expand'],
    ['{0} task di {1} segment. Task Done diarsipkan setelah {2} jam.', '{0} tasks across {1} segments. Done tasks are archived after {2} hours.'],
    ['1 task di {0} segment. Task Done diarsipkan setelah {1} jam.', '1 task across {0} segments. Done tasks are archived after {1} hours.'],
    ['{0} task di 1 segment. Task Done diarsipkan setelah {1} jam.', '{0} tasks across 1 segment. Done tasks are archived after {1} hours.'],
    ['1 task di 1 segment. Task Done diarsipkan setelah {0} jam.', '1 task across 1 segment. Done tasks are archived after {0} hours.'],
    ['Pindahkan ke Settings', 'Move to Settings'],
    // navigasi & kerangka
    ['Doto : Manajemen Tugas Tim & Agen AI', 'Doto: Team Task & AI Agent Management'], ['Manajemen Tugas Tim & Agen AI', 'Team Task & AI Agent Management'],
    ['Log out', 'Log out'], ['Keluar', 'Log out'], ['Settings', 'Settings'], ['Pengaturan', 'Settings'],
    ['Welcome', 'Welcome'], ['Calendar', 'Calendar'], ['Kalender', 'Calendar'], ['Projects', 'Projects'], ['Proyek', 'Projects'],
    ['AI', 'AI'], ['Tokens', 'Tokens'], ['Workspace', 'Workspace'], ['Ruang Kerja', 'Workspace'],
    ['Menu utama', 'Main menu'], ['Dashboard Proyek', 'Project Dashboard'], ['Daftar Tugas', 'Task List'], ['Daftar Tugas (Projects)', 'Task List (Projects)'],
    ['Tokens & Integrasi', 'Tokens & Integrations'], ['Agen AI', 'AI Agent'], ['Tambah tugas', 'Add task'], ['+ Tambah Tugas', '+ Add Task'],
    ['Kanban Board', 'Kanban Board'], ['Asisten AI', 'AI Assistant'], ['Akun', 'Account'], ['Tutup', 'Close'],
    ['Collapse sidebar', 'Collapse sidebar'], ['Notifikasi', 'Notifications'], ['Memuat…', 'Loading…'], ['Loading…', 'Loading…'],
    ['Kembali ke Settings', 'Back to Settings'], ['Ke halaman Welcome', 'Go to Welcome page'], ['Panel', 'Panel'],
    // welcome
    ['Progress per proyek', 'Progress per project'], ['Belum ada tugas yang ditujukan untukmu.', 'No tasks assigned to you yet.'],
    ['{0}% selesai · {1} dari {2} tugas untukmu', '{0}% done · {1} of {2} tasks assigned to you'],
    ['Welcome to Doto,', 'Welcome to Doto,'],
    ['{0} — Kalender', '{0} — Calendar'], ['{0} — Kanban Board', '{0} — Kanban Board'],
    ['Lihat tenggat tugas di kalender, jadwal terdekat, dan filter anggota tim →', 'See task deadlines on the calendar, upcoming schedule, and filter by team member →'],
    ['Kelola kolom segment, kartu tugas, dan riwayat aktivitas →', 'Manage segment columns, task cards, and activity history →'],
    ['Asisten Agen AI', 'AI Agent Assistant'], ['Buat task, ubah status/prioritas, dan ringkas board dengan persetujuan →', 'Create tasks, change status/priority, and summarize the board with your approval →'],
    ['Semua Proyek ({0})', 'All Projects ({0})'], ['Kelola seluruh proyek tim dan pengaturan token API →', 'Manage all team projects and API token settings →'],
    ['Semua sistem & database terhubung aktif.', 'All systems & databases are connected and active.'],
    ['Isi judul tugas.', 'Enter a task title.'], ['Tugas ditambahkan ke {0}.', 'Task added to {0}.'], ['{0} belum tersedia.', '{0} is not available yet.'],
    ['Notifikasi belum tersedia.', 'Notifications are not available yet.'],
    // kalender
    ['Hari ini', 'Today'], ['Anggota tim', 'Team members'], ['Anggota tim dan jadwal terdekat', 'Team members and upcoming schedule'],
    ['Jadwal terdekat', 'Upcoming schedule'], ['Keterangan', 'Legend'], ['Semua', 'All'], ['Lewat tenggat', 'Overdue'],
    ['Buka panel jadwal', 'Open schedule panel'], ['Tutup panel jadwal', 'Close schedule panel'], ['Bulan sebelumnya', 'Previous month'], ['Bulan berikutnya', 'Next month'],
    ['Kalender tenggat tugas', 'Task deadline calendar'], ['Tidak ada jadwal mendekat.', 'No upcoming schedule.'], ['Belum ada proyek.', 'No projects yet.'],
    ['{0} tugas', '{0} tasks'], ['{0} lagi', '{0} more'], ['+{0} lagi', '+{0} more'], ['{0} tugas · {1} aktif', '{0} tasks · {1} active'],
    ['{0} · {1} tugas', '{0} · {1} tasks'], ['Terlambat {0} hari', '{0} days overdue'], ['{0} hari lagi', '{0} days left'],
    ['Target: {0}', 'Target: {0}'], ['Tenggat: {0}', 'Due: {0}'], ['Buka detail →', 'Open details →'], ['Dosen Pembina', 'Advisor'],
    ['Belum ada tugas.', 'No tasks yet.'], ['Tugas', 'Tasks'], ['Kanban →', 'Kanban →'],
    // login / register
    ['Sign in', 'Sign in'], ['Masuk', 'Sign in'], ['Do everything in a blink of an eye -', 'Do everything in a blink of an eye -'],
    ['Username or email', 'Username or email'], ['Username atau email', 'Username or email'], ['Password', 'Password'], ['Kata sandi', 'Password'],
    ['Show', 'Show'], ['Lihat', 'Show'], ['Show password', 'Show password'], ['Hold to show password', 'Hold to show password'],
    ['Authentication code', 'Authentication code'], ['Kode autentikasi', 'Authentication code'], ['6-digit code or backup code', '6-digit code or backup code'],
    ['Forgot Password?', 'Forgot Password?'], ['Lupa Kata Sandi?', 'Forgot Password?'], ['Get Started', 'Get Started'], ['Mulai', 'Get Started'],
    ["Don't have an account?", "Don't have an account?"], ['Belum punya akun?', "Don't have an account?"], ['Register', 'Register'], ['Daftar', 'Register'],
    ['or', 'or'], ['atau', 'or'], ['Sign in with Google', 'Sign in with Google'], ['Masuk dengan Google', 'Sign in with Google'],
    ['Signing in…', 'Signing in…'], ['Sedang masuk…', 'Signing in…'], ['Verify', 'Verify'], ['Verifikasi', 'Verify'],
    ['Enter your username or email.', 'Enter your username or email.'], ['Masukkan username atau email Anda.', 'Enter your username or email.'],
    ['Password must be at least 6 characters.', 'Password must be at least 6 characters.'], ['Kata sandi minimal 6 karakter.', 'Password must be at least 6 characters.'],
    ['Sign in failed.', 'Sign in failed.'], ['Gagal masuk.', 'Sign in failed.'],
    ['Enter the 6-digit code from your authenticator app.', 'Enter the 6-digit code from your authenticator app.'], ['Masukkan kode 6 digit dari aplikasi authenticator.', 'Enter the 6-digit code from your authenticator app.'],
    ['Akun Anda telah dihapus.', 'Your account has been deleted.'], ['Akun berhasil dibuat. Silakan login.', 'Account created. Please sign in.'],
    ['Kata sandi berhasil diperbarui. Silakan login.', 'Password updated successfully. Please sign in.'],
    ['Enter your username or email to receive a 6-digit OTP code.', 'Enter your username or email to receive a 6-digit OTP code.'],
    ['Masukkan username atau email untuk menerima kode OTP 6 digit.', 'Enter your username or email to receive a 6-digit OTP code.'],
    ['Check your email inbox and enter the 6-digit OTP code.', 'Check your email inbox and enter the 6-digit OTP code.'],
    ['Periksa kotak masuk email Anda dan masukkan kode OTP 6 digit.', 'Check your email inbox and enter the 6-digit OTP code.'],
    ['Set a new password for your account.', 'Set a new password for your account.'],
    ['Atur kata sandi baru untuk akun Anda.', 'Set a new password for your account.'],
    ['Send OTP Code', 'Send OTP Code'], ['Kirim Kode OTP', 'Send OTP Code'],
    ['Verify Code', 'Verify Code'], ['Verifikasi Kode', 'Verify Code'],
    ['Reset Password', 'Reset Password'], ['Atur Ulang Kata Sandi', 'Reset Password'],
    ['6-digit OTP code', '6-digit OTP code'], ['Kode OTP 6 digit', '6-digit OTP code'],
    ['New password', 'New password'], ['Confirm new password', 'Confirm new password'],
    ['Remember your password?', 'Remember your password?'], ['Ingat kata sandi Anda?', 'Remember your password?'],
    ['Kode OTP dikirim ke akun', 'OTP code sent to account'], ['Ganti', 'Change'],
    ['Kode OTP harus 6 digit angka.', 'OTP code must be 6 digits.'],
    ['Jika akun terdaftar, kode OTP 6 digit telah dikirim ke email Anda.', 'If the account exists, a 6-digit OTP code has been sent to your email.'],
    ['Jika akun terdaftar, kode OTP baru telah dikirim ke email Anda.', 'If the account exists, a new OTP code has been sent to your email.'],
    ['Kode OTP terverifikasi. Silakan masukkan kata sandi baru.', 'OTP verified. Please enter your new password.'],
    ['Google Sign-In belum dikonfigurasi.', 'Google Sign-In is not configured yet.'],
    ['Already have an account?', 'Already have an account?'], ['Sudah punya akun?', 'Already have an account?'], ['Username', 'Username'], ['Email', 'Email'],
    ["let's finish your work with us!", "let's finish your work with us!"], ['ayo selesaikan pekerjaanmu bersama kami!', "let's finish your work with us!"],
    ['Open Doto', 'Open Doto'], ['Buka Doto', 'Open Doto'],
    // settings
    ['SETTINGS', 'SETTINGS'], ['PENGATURAN', 'SETTINGS'], ['Manage your account and workspace preferences.', 'Manage your account and workspace preferences.'],
    ['Kelola preferensi akun dan ruang kerja Anda.', 'Manage your account and workspace preferences.'],
    ['Search', 'Search'], ['Cari pengaturan', 'Search settings'], ['Tidak ada pengaturan yang cocok.', 'No matching settings.'],
    ['Profile', 'Profile'], ['Profil', 'Profile'], ['Account Settings', 'Account Settings'], ['Pengaturan Akun', 'Account Settings'],
    ['Nama, email, foto profil', 'Name, email, profile photo'], ['Notifications', 'Notifications'], ['Notification', 'Notifications'],
    ['Pengingat deadline dan aktivitas tim', 'Deadline reminders and team activity'], ['Appearance', 'Appearance'], ['Tampilan', 'Appearance'],
    ['Tema dan tampilan aplikasi', 'App theme and appearance'], ['AI Preferences', 'AI Preferences'], ['Preferensi AI', 'AI Preferences'],
    ['Preferensi Agen AI DOTO', 'DOTO AI Agent preferences'], ['Security & Privacy', 'Security & Privacy'], ['Keamanan & Privasi', 'Security & Privacy'],
    ['Keamanan akun dan privasi data', 'Account security and data privacy'], ['Language', 'Language'], ['Bahasa', 'Language'],
    ['Pilih bahasa pilihan anda', 'Choose your preferred language'], ['Bahasa Indonesia', 'Bahasa Indonesia'], ['English', 'English'],
    ['Pilihan bahasa disimpan. Terjemahan antarmuka menyusul.', 'Language saved.'],
    // appearance
    ['Tema dan tampilan aplikasi DOTO.', 'DOTO app theme and appearance.'], ['1. Tema', '1. Theme'], ['Tema', 'Theme'], ['2. Warna Aksen', '2. Accent Color'],
    ['3. Preferensi Tampilan', '3. Display Preferences'], ['4. Pratinjau', '4. Preview'],
    ['Pilih tema tampilan aplikasi. Tema Sistem mengikuti pengaturan perangkat Anda.', 'Choose the app theme. System theme follows your device settings.'],
    ['Pilih warna aksen utama untuk tombol, tautan, dan elemen aktif.', 'Choose the main accent color for buttons, links, and active elements.'],
    ['Warna Aksen:', 'Accent Color:'], ['Warna aksen', 'Accent color'], ['Ukuran Teks', 'Text Size'], ['Ukuran teks', 'Text size'], ['Adjust text readability.', 'Adjust text readability.'],
    ['Sesuaikan keterbacaan teks.', 'Adjust text readability.'], ['Default Task View', 'Default Task View'], ['Tampilan Tugas Default', 'Default Task View'],
    ['Default task view', 'Default task view'], ['Choose how your tasks are displayed.', 'Choose how your tasks are displayed.'], ['Pilih cara tugas Anda ditampilkan.', 'Choose how your tasks are displayed.'],
    ['Compact Mode', 'Compact Mode'], ['Mode Ringkas', 'Compact Mode'], ['Tampilan lebih rapat dan padat', 'A tighter, denser layout'],
    ['Reduce Animations', 'Reduce Animations'], ['Kurangi Animasi', 'Reduce Animations'], ['Kurangi efek animasi UI', 'Reduce UI animation effects'],
    ['Lihat bagaimana tampilan aplikasi dengan pengaturan saat ini.', 'See how the app looks with the current settings.'],
    ['Simpan Pengaturan', 'Save Settings'], ['Reset ke Default', 'Reset to Default'], ['Tekan dan tahan', 'Press and hold'],
    ['Tekan dan tahan tombol selama 1,2 detik untuk menyimpan atau mereset.', 'Press and hold the button for 1.2 seconds to save or reset.'],
    ['Ada perubahan yang belum disimpan. Tahan "Simpan Pengaturan" untuk menerapkannya ke seluruh aplikasi.', 'You have unsaved changes. Hold "Save Settings" to apply them across the app.'],
    ['Ada perubahan yang belum disimpan. Tahan "Simpan Preferensi" untuk menerapkannya.', 'You have unsaved changes. Hold "Save Preferences" to apply them.'],
    ['Simpan Preferensi', 'Save Preferences'], ['Pengaturan disimpan.', 'Settings saved.'], ['Pengaturan dikembalikan ke default.', 'Settings restored to default.'],
    ['Light', 'Light'], ['Terang', 'Light'], ['Dark', 'Dark'], ['Gelap', 'Dark'], ['System', 'System'], ['Sistem', 'System'],
    ['Small', 'Small'], ['Kecil', 'Small'], ['Medium', 'Medium'], ['Sedang', 'Medium'], ['Large', 'Large'], ['Besar', 'Large'], ['List', 'List'], ['Daftar', 'List'], ['Board', 'Board'],
    ['Blue', 'Blue'], ['Biru', 'Blue'], ['Purple', 'Purple'], ['Ungu', 'Purple'], ['Teal', 'Teal'], ['Hijau Tosca', 'Teal'], ['Orange', 'Orange'], ['Oranye', 'Orange'], ['Pink', 'Pink'], ['Merah Muda', 'Pink'],
    ['{0} (aktif)', '{0} (active)'], ['Tim Kelompok 4', 'Group 4 Team'],
    // notifikasi
    ['Manage how and when you receive notifications.', 'Manage how and when you receive notifications.'], ['Atur bagaimana dan kapan Anda menerima notifikasi.', 'Manage how and when you receive notifications.'],
    ['Izinkan notifikasi', 'Allow notifications'], ['Kirim notifikasi uji', 'Send test notification'],
    ['Izinkan notifikasi browser dulu agar pengingat muncul.', 'Allow browser notifications first so reminders can appear.'],
    ['Notifikasi browser aktif. Pengingat akan muncul sesuai pengaturan di bawah.', 'Browser notifications are on. Reminders will appear according to the settings below.'],
    ['Browser belum mengizinkan notifikasi dari Doto. Aktifkan agar pengingat bisa muncul.', 'Your browser has not allowed notifications from Doto. Turn them on so reminders can appear.'],
    ['Notifikasi diblokir di browser. Klik ikon gembok di address bar Chrome, ubah Notifications menjadi Allow, lalu muat ulang halaman.', 'Notifications are blocked in the browser. Click the lock icon in the Chrome address bar, set Notifications to Allow, then reload the page.'],
    ['Notifikasi browser hanya berjalan lewat https atau http://localhost (bukan file://).', 'Browser notifications only work over https or http://localhost (not file://).'],
    ['Browser ini tidak mendukung notifikasi.', 'This browser does not support notifications.'], ['Notifikasi uji dikirim.', 'Test notification sent.'],
    ['Notifikasi uji gagal dikirim.', 'Failed to send the test notification.'], ['Pusat notifikasi di dalam aplikasi belum tersedia.', 'The in-app notification center is not available yet.'],
    ['1. Task Updates', '1. Task Updates'], ['Notifikasi perubahan dan penyelesaian tugas', 'Notifications for task changes and completion'],
    ['Tugas baru diberikan kepada saya', 'A new task is assigned to me'], ['Tugas diperbarui', 'Task updated'], ['Status tugas berubah', 'Task status changed'],
    ['Deadline tugas berubah', 'Task deadline changed'], ['Tugas selesai', 'Task completed'], ['2. Deadline Reminders', '2. Deadline Reminders'],
    ['Pengingat batas waktu tugas', 'Task deadline reminders'], ['Pengingat 1 hari sebelum deadline', 'Reminder 1 day before deadline'], ['Pengingat 1 jam sebelum deadline', 'Reminder 1 hour before deadline'],
    ['Pemberitahuan tugas terlambat', 'Overdue task alerts'], ['Pengingat tugas yang belum selesai', 'Reminder for unfinished tasks'], ['3. Comments & Mentions', '3. Comments & Mentions'],
    ['Aktivitas komentar dan sebutan', 'Comment and mention activity'], ['Seseorang menyebut saya (@username)', 'Someone mentions me (@username)'],
    ['Ada komentar baru pada tugas saya', 'New comment on my task'], ['Ada balasan komentar saya', 'Reply to my comment'], ['4. Team Activity', '4. Team Activity'],
    ['Aktivitas dan perubahan anggota tim', 'Team member activity and changes'], ['Anggota ditambahkan ke proyek', 'Member added to a project'], ['Perubahan anggota tim', 'Team member changes'],
    ['Pengumuman proyek', 'Project announcements'], ['Aktivitas penting dalam proyek', 'Important project activity'], ['5. AI Agent Updates', '5. AI Agent Updates'],
    ['Pembaruan dan laporan dari Agen AI DOTO', 'Updates and reports from the DOTO AI Agent'], ['Agen AI selesai mengerjakan tugas', 'AI Agent finished a task'],
    ['Agen AI gagal menjalankan tugas', 'AI Agent failed to run a task'], ['Agen AI membutuhkan persetujuan', 'AI Agent needs approval'], ['Laporan atau ringkasan tugas selesai dibuat', 'A task report or summary is ready'],
    // AI preferences
    ['Konfigurasi perilaku, izin, dan preferensi Agen AI Anda.', 'Configure the behavior, permissions, and preferences of your AI Agent.'],
    ['Riwayat Aktivitas Agen AI', 'AI Agent Activity History'], ['Lihat log tindakan yang dilakukan AI dalam sesi chat Anda.', 'View the log of actions the AI performed in your chat sessions.'],
    ['Belum ada aktivitas AI.', 'No AI activity yet.'], ['Status Pekerjaan AI', 'AI Job Status'], ['Periksa tugas yang sedang dan telah diproses oleh AI.', 'Check the tasks currently or previously processed by the AI.'],
    ['Hasil Pekerjaan AI', 'AI Work Results'], ['Tinjau output dan rekomendasi yang dihasilkan AI.', 'Review the output and recommendations produced by the AI.'], ['Belum ada hasil pekerjaan AI.', 'No AI work results yet.'],
    ['Informasi Penggunaan Data', 'Data Usage Information'], ['Pelajari data apa saja yang digunakan untuk melatih dan menjalankan AI.', 'Learn what data is used to train and run the AI.'],
    ['Retensi & Penghapusan Riwayat', 'Retention & History Deletion'], ['Keterangan fitur ini bergantung pada kebijakan tim dan dukungan platform.', 'Availability of this feature depends on team policy and platform support.'],
    ['Simpan riwayat selama', 'Keep history for'], ['7 hari', '7 days'], ['30 hari', '30 days'], ['90 hari', '90 days'],
    ['Response Preferences', 'Response Preferences'], ['Preferensi Respons', 'Response Preferences'], ['Mengatur cara AI berkomunikasi dengan pengguna.', 'Controls how the AI communicates with users.'],
    ['Response Style', 'Response Style'], ['Gaya Respons', 'Response Style'], ['Concise', 'Concise'], ['Ringkas', 'Concise'], ['Singkat & langsung', 'Short & direct'],
    ['Tone', 'Tone'], ['Nada', 'Tone'], ['Professional', 'Professional'], ['Profesional', 'Professional'], ['Friendly', 'Friendly'], ['Ramah', 'Friendly'],
    ['AI Behavior', 'AI Behavior'], ['Perilaku AI', 'AI Behavior'], ['Mengatur bagaimana Agen AI membantu pekerjaan.', 'Controls how the AI Agent helps with your work.'],
    ['Task Summary', 'Task Summary'], ['Ringkasan Tugas', 'Task Summary'], ['Ringkasan otomatis tugas-tugas aktif', 'Automatic summary of active tasks'],
    ['AI Permissions', 'AI Permissions'], ['Izin AI', 'AI Permissions'], ['Mengatur batas akses dan tindakan Agen AI.', 'Controls the access limits and actions of the AI Agent.'],
    ['Read project & task data', 'Read project & task data'], ['Baca data proyek & tugas', 'Read project & task data'], ['AI dapat membaca informasi proyek yang diizinkan.', 'The AI can read the project information you allow.'],
    ['Access team information', 'Access team information'], ['Akses informasi tim', 'Access team information'], ['AI dapat melihat informasi tim yang diperlukan.', 'The AI can view the team information it needs.'],
    ['Create or modify tasks', 'Create or modify tasks'], ['Buat atau ubah tugas', 'Create or modify tasks'], ['AI dapat mengusulkan atau melakukan perubahan tugas sesuai izin.', 'The AI can propose or make task changes according to permissions.'],
    ['Delete task permission', 'Delete task permission'], ['Izin hapus tugas', 'Delete task permission'], ['AI tidak dapat menghapus tugas tanpa konfirmasi eksplisit.', 'The AI cannot delete tasks without explicit confirmation.'],
    ['Confirm before important actions', 'Confirm before important actions'], ['Konfirmasi sebelum tindakan penting', 'Confirm before important actions'],
    ['Minta persetujuan sebelum menghapus atau mengubah data penting.', 'Ask for approval before deleting or changing important data.'],
    ['Akses mengikuti role, izin proyek, dan kebijakan tim.', 'Access follows role, project permissions, and team policy.'],
    ['AI Activity & Privacy', 'AI Activity & Privacy'], ['Aktivitas & Privasi AI', 'AI Activity & Privacy'], ['Pantau dan kelola aktivitas serta data Agen AI.', 'Monitor and manage AI Agent activity and data.'],
    ['Semua riwayat AI dihapus.', 'All AI history deleted.'], ['Preferensi AI disimpan.', 'AI preferences saved.'], ['Preferensi AI dikembalikan ke default.', 'AI preferences restored to default.'],
    // keamanan
    ['Kelola keamanan akun, sesi login, dan privasi data Anda.', 'Manage your account security, login sessions, and data privacy.'],
    ['1. Password & Authentication', '1. Password & Authentication'], ['Jaga keamanan akun Anda tetap terlindungi.', 'Keep your account secure and protected.'],
    ['Change Password', 'Change Password'], ['Ubah Kata Sandi', 'Change Password'], ['Perbarui kata sandi akun Anda.', 'Update your account password.'],
    ['Kata sandi akun ini dikelola oleh Google.', 'This account password is managed by Google.'], ['Forgot Password', 'Forgot Password'], ['Lupa Kata Sandi', 'Forgot Password'],
    ['Reset kata sandi jika Anda lupa.', 'Reset your password if you forgot it.'], ['Two-Factor Authentication (2FA)', 'Two-Factor Authentication (2FA)'], ['Autentikasi Dua Faktor (2FA)', 'Two-Factor Authentication (2FA)'],
    ['Two-Factor Authentication', 'Two-Factor Authentication'], ['Autentikasi Dua Faktor', 'Two-Factor Authentication'],
    ['Tambahkan lapisan keamanan ekstra pada akun Anda.', 'Add an extra layer of security to your account.'], ['Keamanan dua langkah dikelola oleh Google.', 'Two-step security is managed by Google.'],
    ['Dikelola Google', 'Managed by Google'], ['Email Verification', 'Email Verification'], ['Verifikasi Email', 'Email Verification'],
    ['Verifikasi alamat email untuk keamanan tambahan.', 'Verify your email address for extra security.'], ['Terverifikasi', 'Verified'],
    ['2. Login & Sessions', '2. Login & Sessions'], ['Contoh tampilan sesi; bukan data login akun Anda.', 'Sample session view; not your account login data.'],
    ['Perangkat yang Sedang Login', 'Devices Currently Signed In'], ['3. Privacy & Data', '3. Privacy & Data'], ['Kendalikan visibilitas profil dan penggunaan data Anda.', 'Control your profile visibility and data usage.'],
    ['Tim saja', 'Team only'], ['Publik', 'Public'], ['Privat', 'Private'], ['Pengaturan Penggunaan Data oleh AI', 'AI Data Usage Settings'], ['Kelola bagaimana data proyek Anda digunakan Agen AI.', 'Manage how your project data is used by the AI Agent.'],
    ['Informasi Pengelolaan Data', 'Data Management Information'], ['Pelajari cara data Anda disimpan dan dikelola.', 'Learn how your data is stored and managed.'],
    ['Unduh salinan data akun Anda dalam format arsip (ZIP).', 'Download a copy of your account data as an archive (ZIP).'], ['(opsional)', '(optional)'],
    ['Hapus akun', 'Delete account'], ['Atur ulang kata sandi', 'Reset password'], ['Masukkan kata sandi baru untuk akun Anda.', 'Enter a new password for your account.'],
    ['Masukkan kata sandi saat ini, lalu kata sandi baru.', 'Enter your current password, then a new one.'], ['Kata sandi saat ini', 'Current password'],
    ['Nonaktifkan 2FA', 'Disable 2FA'], ['Aktifkan 2FA', 'Enable 2FA'], ['2FA aktif', '2FA enabled'], ['Kata sandi berhasil diperbarui.', 'Password updated successfully.'],
    ['2FA dinonaktifkan.', '2FA disabled.'], ['Kode tidak valid. Coba lagi.', 'Invalid code. Try again.'], ['Menyiapkan arsip data…', 'Preparing data archive…'],
    ['Profil terlihat oleh anggota tim.', 'Profile is visible to team members.'], ['Profil bersifat publik.', 'Profile is public.'], ['Profil bersifat privat.', 'Profile is private.'],
    ['Kode OTP reset dikirim ke email Anda.', 'Password reset OTP sent to your email.'],
    ['Kode OTP verifikasi dikirim ke email Anda.', 'Verification OTP sent to your email.'],
    ['Kode OTP baru telah dikirim ke email Anda.', 'A new OTP code has been sent to your email.'],
    ['Kode OTP email (6 digit)', 'Email OTP code (6 digits)'], ['Kirim ulang OTP', 'Resend OTP'],
    ['Email berhasil diverifikasi.', 'Email verified successfully.'], ['Kode cadangan disalin.', 'Backup code copied.'],
    ['Kata sandi saat ini wajib diisi.', 'Current password is required.'], ['Kata sandi baru harus berbeda dari yang lama.', 'The new password must differ from the old one.'],
    ['Konfirmasi tidak sama dengan kata sandi baru.', 'Confirmation does not match the new password.'],
    ['Buat task baru', 'Create new task'], ['Ringkas board', 'Summarize board'], ['Task yang macet', 'Stuck tasks'], ['Ubah status', 'Change status'], ['Cari task', 'Search tasks'],
    ['Daftar dengan Google', 'Sign up with Google'], ['Salin kunci', 'Copy key'], ['Kunci setup disalin.', 'Setup key copied.'],
    ['Sesi saat ini', 'Current session'], ['Sesi saat ini · Aktif', 'Current session · Active'],
    ['Belum ada proyek. Buat proyek pertama →', 'No projects yet. Create the first one →'],
    ['Belum ada percakapan. Pilih salah satu chip di atas atau ketik perintah untuk mulai.', 'No messages yet. Pick a chip above or type a command to start.'],
    ['Belum ada segment. Tambahkan segment pertama di samping.', 'No segments yet. Add your first segment on the right.'],
  ];

  /* Halaman yang aslinya berbahasa Inggris: pasangan ditulis [inggris, indonesia], dibalik otomatis */
  PAIRS.push(['· Tenggat {0}', '· Due {0}'], ['Email disembunyikan (profil privat)', 'Email hidden (private profile)']);
  var PAIRS_EN = [
    // board / task / projects / members / tokens (aslinya Inggris)
    ['Workspace', 'Workspace'], ['All projects', 'Semua proyek'], ['New project', 'Proyek baru'], ['Create project', 'Buat proyek'], ['Open board →', 'Buka board →'],
    ['Project key', 'Kode proyek'], ['Project name', 'Nama proyek'], ['KEY (e.g. WEB)', 'KODE (mis. WEB)'], ['Key', 'Kode'], ['Name', 'Nama'],
    ['Key must be 2–10 characters, start with a letter, letters/numbers only.', 'Kode harus 2–10 karakter, diawali huruf, hanya huruf/angka.'], ['Enter a project name.', 'Masukkan nama proyek.'],
    ['No projects yet. Create the first one →', 'Belum ada proyek. Buat yang pertama →'], ['{0} projects — pick one to open its board.', '{0} proyek — pilih satu untuk membuka board-nya.'], ['1 project — pick one to open its board.', '1 proyek — pilih satu untuk membuka board-nya.'],
    ['+ Task', '+ Tugas'], ['Task title', 'Judul tugas'], ['Due date (default 2 minggu)', 'Tenggat (default 2 minggu)'],
    ['Target', 'Target'], ['Add', 'Tambah'], ['Cancel', 'Batal'], ['New segment', 'Segment baru'], ['New segment name', 'Nama segment baru'], ['Add segment', 'Tambah segment'],
    ['Members', 'Anggota'], ['Show archived', 'Tampilkan arsip'], ['Hide archived', 'Sembunyikan arsip'], 
    ['Priority', 'Prioritas'], ['Due date', 'Tenggat'], ['Description', 'Deskripsi'], ['No description.', 'Tidak ada deskripsi.'], ['Activity', 'Aktivitas'], ['No activity yet.', 'Belum ada aktivitas.'],
    ['Add a comment…', 'Tambah komentar…'], ['Send', 'Kirim'], ['Status', 'Status'], ['Assignee', 'Penanggung jawab'], ['Reassign to email…', 'Ganti penanggung jawab ke email…'],
    ['Reassign', 'Ganti'], ['Tags', 'Tag'], ['Created {0}', 'Dibuat {0}'], ['Updated {0}', 'Diperbarui {0}'],
    ['Project members', 'Anggota proyek'], ['Registered user email', 'Email pengguna terdaftar'], ['User email', 'Email pengguna'], ['Add member', 'Tambah anggota'], ['Remove', 'Hapus'],
    ['Only the project creator can manage members.', 'Hanya pembuat proyek yang dapat mengelola anggota.'], 
    ['{0} members. Only members can be assigned tasks.', '{0} anggota. Hanya anggota yang dapat diberi tugas.'], ['1 member. Only members can be assigned tasks.', '1 anggota. Hanya anggota yang dapat diberi tugas.'], ['{0} · Project creator', '{0} · Pembuat proyek'],
    ['Account', 'Akun'], ['API tokens', 'Token API'], ['Tokens let the doto CLI and AI agents (MCP) act as you. Treat them like passwords.', 'Token memungkinkan CLI doto dan agen AI (MCP) bertindak atas namamu. Perlakukan seperti kata sandi.'],
    ['New token', 'Token baru'], ['Your tokens', 'Token Anda'], ['Label', 'Label'], ['Created', 'Dibuat'], ['Last used', 'Terakhir dipakai'], ['No tokens yet.', 'Belum ada token.'],
    ['Create token', 'Buat token'], ['Label (e.g. laptop CLI)', 'Label (mis. CLI laptop)'], ['Token label', 'Label token'], ['Active', 'Aktif'], ['Never', 'Belum pernah'], ['Revoke', 'Cabut'],
    ['Copy', 'Salin'], ['Copied', 'Tersalin'], ['Save it now — it will not be shown again.', 'Simpan sekarang — token tidak akan ditampilkan lagi.'],
    // AI assistant
    ['AI assistant', 'Asisten AI'], ['Smart Agent · Live API', 'Agen Pintar · API Langsung'], ['Project:', 'Proyek:'], ['Active project', 'Proyek aktif'], ['Message', 'Pesan'],
    ['Ask the AI to create, search, summarize, or update tasks. Every action is executed on the database after your approval.', 'Minta AI untuk membuat, mencari, meringkas, atau memperbarui tugas. Setiap tindakan dijalankan di database setelah Anda setujui.'],
    ['Start a new conversation', 'Mulai percakapan baru'], ['Send', 'Kirim'], ['Proposed action', 'Tindakan yang diusulkan'], ['Accept', 'Setuju'], ['Reject', 'Tolak'], ['Rejected', 'Ditolak'],
    ['Executing…', 'Menjalankan…'], ['Open task →', 'Buka tugas →'], ['AI is thinking…', 'AI sedang berpikir…'], ['The AI failed to respond. Please try again.', 'AI gagal merespons. Silakan coba lagi.'],
    ['Ask the AI for {0}… (e.g. ringkas board minggu ini / buat task baru)', 'Tanya AI untuk {0}… (mis. ringkas board minggu ini / buat task baru)'],
    ['Execution failed: {0}', 'Eksekusi gagal: {0}']
  ];
  PAIRS_EN.forEach(function (p) { PAIRS.push([p[1], p[0]]); });

  /* ---------- nama bulan & hari ---------- */
  var MON_ID = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
  var MON_EN = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
  var DAY_ID = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
  var DAY_EN = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
  var DOW_ID = ['Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab', 'Min'];
  var DOW_EN = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
  window.DotoLang.months = LANG === 'en' ? MON_EN : MON_ID;
  window.DotoLang.days = LANG === 'en' ? DAY_EN : DAY_ID;
  window.DotoLang.dow = LANG === 'en' ? DOW_EN : DOW_ID;
  window.DotoLang.locale = LANG === 'en' ? 'en-GB' : 'id-ID';
  var DOW_SHORT = {}; DOW_ID.forEach(function (d, i) { DOW_SHORT[d] = DOW_EN[i]; });
  var DOW_BACK = {}; DOW_EN.forEach(function (d, i) { DOW_BACK[d] = DOW_ID[i]; });

  /* ---------- kompilasi ---------- */
  var norm = function (s) { return String(s).replace(/\s+/g, ' ').trim(); };
  var toEn = new Map(), toId = new Map(), patEn = [], patId = [];
  var esc = function (s) { return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'); };
  function compile(tpl) {
    var n = 0;
    var re = esc(tpl).replace(/\\\{(\d)\\\}/g, function () { n++; return '(.+?)'; });
    return { re: new RegExp('^' + re + '$'), n: n };
  }
  function fill(tpl, caps) { return tpl.replace(/\{(\d)\}/g, function (_, i) { return caps[+i] == null ? '' : caps[+i]; }); }
  var real = PAIRS.filter(function (p) { return p[0] !== p[1]; }), same = PAIRS.filter(function (p) { return p[0] === p[1]; });
  real.concat(same).forEach(function (p) {
    var id = p[0], en = p[1];
    if (/\{\d\}/.test(id) || /\{\d\}/.test(en)) {
      var cid = compile(id), cen = compile(en);
      patEn.push({ re: cid.re, to: en }); patId.push({ re: cen.re, to: id });
    } else {
      if (!toEn.has(norm(id))) toEn.set(norm(id), en);
      if (!toId.has(norm(en))) toId.set(norm(en), id);
    }
  });
  var dict = LANG === 'en' ? toEn : toId;
  var pats = LANG === 'en' ? patEn : patId;
  var MON_FROM = LANG === 'en' ? MON_ID : MON_EN, MON_TO = LANG === 'en' ? MON_EN : MON_ID;
  var DAY_FROM = LANG === 'en' ? DAY_ID : DAY_EN, DAY_TO = LANG === 'en' ? DAY_EN : DAY_ID;
  var monRe = new RegExp('\\b(' + MON_FROM.join('|') + ')\\b'), dayRe = new RegExp('^(' + DAY_FROM.join('|') + '),');

  function tr(s) {
    var n = norm(s);
    if (!n || n.length > 400) return null;
    var hit = dict.get(n);
    if (hit != null) return hit;
    for (var i = 0; i < pats.length; i++) {
      var m = pats[i].re.exec(n);
      if (m) return fill(pats[i].to, m.slice(1).map(function (c) { var t = tr(c); return t == null ? c : t; }));
    }
    // tanggal panjang: "Senin, 5 Desember 2026" / "Desember 2026"
    if (monRe.test(n) && /\d{4}/.test(n) && n.length < 40) {
      var out = n.replace(monRe, function (x) { return MON_TO[MON_FROM.indexOf(x)]; }).replace(dayRe, function (x, d) { return DAY_TO[DAY_FROM.indexOf(d)] + ','; });
      return out === n ? null : out;
    }
    return null;
  }
  window.DotoLang.t = function (s) { var r = tr(s); return r == null ? s : r; };

  /* ---------- penerapan ke DOM ---------- */
  var SKIP = { SCRIPT: 1, STYLE: 1, TEXTAREA: 1, OPTION: 1, CODE: 1, PRE: 1, NOSCRIPT: 1 };
  var ATTRS = ['placeholder', 'title', 'aria-label', 'alt'];
  var busy = false;
  function text(node) {
    var v = node.nodeValue;
    if (!v || !v.trim()) return;
    var r = tr(v);
    if (r == null || r === norm(v)) return;
    var lead = v.match(/^\s*/)[0], trail = v.match(/\s*$/)[0];
    node.nodeValue = lead + r + trail;
  }
  function attrs(el) {
    for (var i = 0; i < ATTRS.length; i++) {
      var v = el.getAttribute && el.getAttribute(ATTRS[i]);
      if (!v) continue;
      var r = tr(v);
      if (r != null && r !== v) el.setAttribute(ATTRS[i], r);
    }
  }
  function walk(node) {
    if (node.nodeType === 3) { if (!(node.parentNode && SKIP[node.parentNode.nodeName])) text(node); return; }
    if (node.nodeType !== 1 || SKIP[node.nodeName] || (node.closest && node.closest('[data-no-i18n]'))) return;
    attrs(node);
    if (node.nodeName === 'INPUT' && /^(button|submit)$/.test(node.type) && node.value) { var r = tr(node.value); if (r != null) node.value = r; }
    for (var c = node.firstChild; c; c = c.nextSibling) walk(c);
  }
  function titleFix() {
    var t = document.title, m = /^(Doto [–-] )(.+)$/.exec(t);
    if (!m) return;
    var parts = m[2].split(' · '), first = tr(parts[0]);
    if (first != null) { parts[0] = first; var nt = m[1] + parts.join(' · '); if (nt !== t) document.title = nt; }
  }
  function apply(node) { if (busy) return; busy = true; try { walk(node); titleFix(); } finally { busy = false; } }

  var obs = new MutationObserver(function (list) {
    if (busy) return;
    busy = true;
    try {
      list.forEach(function (m) {
        if (m.type === 'childList') m.addedNodes.forEach(function (n) { walk(n); });
        else if (m.type === 'characterData') { if (!(m.target.parentNode && SKIP[m.target.parentNode.nodeName])) text(m.target); }
        else if (m.type === 'attributes') attrs(m.target);
      });
      titleFix();
    } finally { busy = false; }
  });
  function start() {
    obs.disconnect();
    apply(document.documentElement);
    obs.observe(document.documentElement, { childList: true, subtree: true, characterData: true, attributes: true, attributeFilter: ATTRS });
  }
  if (document.readyState === 'loading') {
    obs.observe(document.documentElement, { childList: true, subtree: true });
    document.addEventListener('DOMContentLoaded', start);
  } else {
    start();
  }

  // Bahasa diganti di tab lain -> muat ulang supaya semua teks ikut berganti
  addEventListener('storage', function (e) { if (e.key === 'doto-lang') location.reload(); });
})();
