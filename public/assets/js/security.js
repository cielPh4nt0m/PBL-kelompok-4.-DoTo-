// Settings > Security & Privacy. Logika halaman dipisah dari fe-shell.js; makeActions/validatePasswords/buildAccountZip bisa diuji tanpa DOM.
import { errorText } from './api.js';
import { zipBlob } from './zip.js';

export const MIN_PASSWORD = 6;

export function makeActions(api) {
  return {
    changePassword: (currentPassword, newPassword) => api.post('/me/password', { currentPassword, newPassword }),
    resetPassword: (code, newPassword) => api.post('/me/password', { code, newPassword, reset: true }),
    requestReset: () => api.post('/me/password-reset'),
    sendVerifyOtp: () => api.post('/me/email/send-otp'),
    verifyEmail: (code) => api.post('/me/email/verify', { code }),
    setupTwoFactor: () => api.post('/me/2fa/setup'),
    enableTwoFactor: (code) => api.post('/me/2fa/enable', { code }),
    disableTwoFactor: (code) => api.post('/me/2fa/disable', { code }),
    setVisibility: (visibility) => api.patch('/me', { visibility }),
    logoutAll: () => api.post('/auth/logout-all'),
    deleteAccount: (confirm) => api.post('/me/delete', { confirm }),
  };
}

export function validatePasswords({ current = '', next = '', confirm = '' }, needCurrent = true) {
  const e = {};
  if (needCurrent && !current) e.current = 'Kata sandi saat ini wajib diisi.';
  if (next.length < MIN_PASSWORD) e.next = `Kata sandi baru minimal ${MIN_PASSWORD} karakter.`;
  else if (needCurrent && next === current) e.next = 'Kata sandi baru harus berbeda dari yang lama.';
  if (confirm !== next) e.confirm = 'Konfirmasi tidak sama dengan kata sandi baru.';
  return e;
}

export const LOCAL_KEYS = (uid) => [`doto-notif:${uid}`, `doto-ai-prefs:${uid}`, `doto-ai-log:${uid}`, `doto-photo:${uid}`, `doto-profile:${uid}`, `doto-notified:${uid}`, `doto-snap:${uid}`, `doto-ai-rem-last:${uid}`];
export function clearLocalData(uid, storage) {
  LOCAL_KEYS(uid).forEach((k) => { try { storage.removeItem(k); } catch { /* abaikan */ } });
}

export async function buildAccountZip(api, user, readLocal) {
  const ex = await api.get('/me/export');
  const json = (o) => JSON.stringify(o, null, 2);
  const files = [
    { name: 'README.txt', data: `Arsip data akun Doto\nDiekspor: ${ex.exportedAt}\nAkun: @${user.username}\n\nprofile.json      profil akun (foto profil disimpan di browser dan tidak disertakan)\nsettings.json     pengaturan notifikasi, tampilan, dan AI\nai-activity.json  riwayat aktivitas Agen AI\nprojects.json     proyek yang Anda ikuti\ntasks.json        tugas yang Anda buat atau yang ditujukan kepada Anda\nactivity.json     aktivitas Anda pada tugas (komentar, perubahan)\n` },
    { name: 'profile.json', data: json(ex.profile) },
    { name: 'settings.json', data: json({ notifikasi: readLocal(`doto-notif:${user.id}`), tampilan: readLocal('doto-appearance'), ai: readLocal(`doto-ai-prefs:${user.id}`) }) },
    { name: 'ai-activity.json', data: json(readLocal(`doto-ai-log:${user.id}`) || []) },
    { name: 'projects.json', data: json(ex.projects) },
    { name: 'tasks.json', data: json(ex.tasks) },
    { name: 'activity.json', data: json(ex.activity) },
  ];
  return { blob: zipBlob(files), files: files.map((f) => f.name) };
}

function detectDevice() {
  const ua = (typeof navigator !== 'undefined' && navigator.userAgent) || '';
  const isMobile = /Android|iPhone|iPad|iPod|Mobile/i.test(ua);
  const browser = /Edg\//i.test(ua) ? 'Edge'
    : /OPR\/|Opera/i.test(ua) ? 'Opera'
    : /Chrome\//i.test(ua) && !/Chromium/i.test(ua) ? 'Chrome'
    : /Firefox\//i.test(ua) ? 'Firefox'
    : /Safari\//i.test(ua) && !/Chrome\//i.test(ua) ? 'Safari'
    : 'Browser';
  const os = /Windows/i.test(ua) ? 'Windows'
    : /Android/i.test(ua) ? 'Android'
    : /iPhone|iPad|iPod/i.test(ua) ? 'iOS'
    : /Mac OS X|Macintosh/i.test(ua) ? 'macOS'
    : /Linux/i.test(ua) ? 'Linux'
    : 'Perangkat ini';
  return { isMobile, label: `${browser} · ${os}` };
}

export function initSecurityPage(ctx) {
  const $ = (id) => document.getElementById(id);
  if (!$('secGrid')) return;
  const { api, toast, esc, holdButton } = ctx;
  const A = makeActions(api);
  let me = ctx.getUser();
  const S = 'width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"';
  const ic = {
    lock: `<svg ${S}><rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/></svg>`,
    key: `<svg ${S}><circle cx="8" cy="15" r="4"/><path d="M11 12l9-9M16 7l3 3"/></svg>`,
    help: `<svg ${S}><circle cx="12" cy="12" r="9"/><path d="M9.5 9a2.5 2.5 0 0 1 5 0c0 1.5-2.5 2-2.5 3.5M12 17h.01"/></svg>`,
    shield: `<svg ${S}><path d="M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z"/></svg>`,
    mail: `<svg ${S}><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 7l9 6 9-6"/></svg>`,
    desk: `<svg ${S}><rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20h8M12 16v4"/></svg>`,
    phone: `<svg ${S}><rect x="7" y="3" width="10" height="18" rx="2"/><path d="M11 18h2"/></svg>`,
    eye: `<svg ${S}><path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/></svg>`,
    chip: `<svg ${S}><rect x="6" y="6" width="12" height="12" rx="2"/><path d="M9 2v4M15 2v4M9 18v4M15 18v4M2 9h4M2 15h4M18 9h4M18 15h4"/></svg>`,
    db: `<svg ${S}><ellipse cx="12" cy="6" rx="8" ry="3"/><path d="M4 6v6c0 1.7 3.6 3 8 3s8-1.3 8-3V6M4 12v6c0 1.7 3.6 3 8 3s8-1.3 8-3v-6"/></svg>`,
    dl: `<svg ${S}><path d="M12 3v12M7 11l5 5 5-5M4 21h16"/></svg>`,
    out: `<svg ${S}><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/></svg>`,
    warn: `<svg ${S}><path d="M12 3l10 18H2z"/><path d="M12 10v5M12 18h.01"/></svg>`,
    trash: `<svg ${S}><path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/></svg>`,
    chev: `<svg class="sec-chev" ${S}><path d="M9 6l6 6-6 6"/></svg>`,
  };
  const sw = (act, on, label) => `<button type="button" class="nf-sw" role="switch" aria-checked="${on}" aria-label="${esc(label)}" data-act="${act}"><i></i></button>`;
  const link = (act, icon, title, desc, danger) => `<button type="button" class="aip-row sec-link${danger ? ' danger' : ''}" data-act="${act}">${ic[icon]}<div><b>${title}</b><small>${desc}</small></div>${ic.chev}</button>`;
  const ctl = (icon, title, desc, control, extra = '') => `<div class="aip-row">${ic[icon]}<div><b>${title}</b><small>${desc}</small>${extra}</div>${control}</div>`;
  const card = (cls, icon, title, sub, body) => `<section class="aip-card ${cls}"><header><span class="nf-ico">${icon}</span><div><h2>${title}</h2><small>${sub}</small></div></header><div class="aip-body">${body}</div></section>`;
  const badge = (txt, tone = '') => `<span class="sec-badge ${tone}">${txt}</span>`;

  function render() {
    me = ctx.getUser() || me;
    const google = me.authProvider === 'google' || me.hasPassword === false;
    const rowsAuth = [
      google ? ctl('key', 'Change Password', 'Kata sandi akun ini dikelola oleh Google.', badge('Google')) : link('pw', 'key', 'Change Password', 'Perbarui kata sandi akun Anda.'),
      google ? '' : ctl('help', 'Forgot Password', 'Reset kata sandi jika Anda lupa.', '<button type="button" class="sec-chip" data-act="reset">Reset</button>'),
      ctl('shield', 'Two-Factor Authentication (2FA)', google ? 'Keamanan dua langkah dikelola oleh Google.' : 'Tambahkan lapisan keamanan ekstra pada akun Anda.', google ? badge('Dikelola Google') : sw('2fa', Boolean(me.twoFactorEnabled), 'Two-Factor Authentication')),
      ctl('mail', 'Email Verification', 'Verifikasi alamat email untuk keamanan tambahan.', me.emailVerified === false ? '<button type="button" class="sec-chip" data-act="verify">Verifikasi</button>' : badge('Terverifikasi', 'ok')),
    ].join('');
    const dev = detectDevice();
    $('secLeft').innerHTML =
      card('', ic.lock, '1. Password & Authentication', 'Jaga keamanan akun Anda tetap terlindungi.', rowsAuth) +
      card('', ic.desk, '2. Login & Sessions', 'Sesi perangkat aktif saat ini dan kontrol keluar dari seluruh sesi.',
        `<b class="sec-sub">Perangkat yang Sedang Login</b>
         <div class="sec-dev">${dev.isMobile ? ic.phone : ic.desk}<div><b data-no-i18n="1">${esc(dev.label)}</b><small>Sesi saat ini · Aktif</small></div>${badge('Aktif', 'ok')}</div>
         <button type="button" class="aip-row sec-link danger hold" id="secLogoutAll" title="Tekan dan tahan">${ic.out}<div><b>Logout dari Semua Perangkat</b><small>Keluar dari seluruh sesi di semua perangkat. Tekan dan tahan 1,2 detik.</small></div>${ic.chev}</button>`);
    const vis = [['team', 'Tim saja'], ['public', 'Publik'], ['private', 'Privat']];
    $('secRight').innerHTML =
      card('', ic.eye, '3. Privacy & Data', 'Kendalikan visibilitas profil dan penggunaan data Anda.',
        `<div class="aip-row">${ic.eye}<div><b>Profile Visibility</b><small>Privat menyembunyikan email, role, dan bio Anda dari anggota lain.</small></div></div>
         <div class="ap-seg" role="radiogroup" aria-label="Profile Visibility">${vis.map(([v, l]) => `<button type="button" role="radio" aria-checked="${(me.visibility || 'team') === v}" data-vis="${v}">${l}</button>`).join('')}</div>` +
        link('ai', 'chip', 'Pengaturan Penggunaan Data oleh AI', 'Kelola bagaimana data proyek Anda digunakan Agen AI.') +
        link('info', 'db', 'Informasi Pengelolaan Data', 'Pelajari cara data Anda disimpan dan dikelola.') +
        link('dl', 'dl', 'Download Data Akun <small class="opt">(opsional)</small>', 'Unduh salinan data akun Anda dalam format arsip (ZIP).') +
        '<p class="aip-note warn">Ketersediaan dan cara unduh mengikuti kebijakan tim.</p>') +
      `<section class="aip-card sec-danger"><header><span class="nf-ico">${ic.warn}</span><div><h2>Danger Zone</h2><small>Tindakan ini bersifat permanen dan tidak dapat dibatalkan.</small></div></header>
        <div class="aip-body"><div><b>Delete Account</b><p class="sec-p">Penghapusan akun memerlukan konfirmasi eksplisit. Data yang dihapus atau tetap disimpan mengikuti kebijakan proyek, tim, dan retensi data.</p>
        <button type="button" class="ap-btn aip-del" data-act="del">${ic.trash}<span>Hapus Akun Saya</span></button></div></div></section>`;
    if ($('secLogoutAll')) holdButton($('secLogoutAll'), 1200, doLogoutAll);
  }

  /* ---------- modal ---------- */
  const modal = (html) => {
    $('secModal').innerHTML = `<div class="sec-dialog" role="dialog" aria-modal="true">${html}</div>`;
    $('secModal').hidden = false;
  };
  const closeModal = () => { $('secModal').hidden = true; $('secModal').innerHTML = ''; };
  const setErr = (id, text) => { const el = $(id); if (el) { el.textContent = text || ''; el.hidden = !text; } };
  const val = (id) => ($(id) ? $(id).value : '');
  const field = (id, label, type = 'password', extra = '') => `<label class="pf-field" for="${id}"><span class="pf-lab">${label}</span><input id="${id}" type="${type}" ${extra}><small class="pf-msg" id="${id}-msg" role="alert" hidden></small></label>`;
  const head = (title, desc) => `<h3>${title}</h3>${desc ? `<p class="sec-p">${desc}</p>` : ''}`;
  const foot = (primary, formId) => `<div class="sec-actions"><button type="button" class="ap-btn ap-reset" data-close="1"><span>Batal</span></button>${primary ? `<button type="submit" class="ap-btn ap-save" form="${formId}"><span>${primary}</span></button>` : ''}</div>`;

  const pwModal = (reset) => modal(head(reset ? 'Atur ulang kata sandi' : 'Change Password', reset ? `Masukkan kode OTP 6 digit yang dikirim ke <b data-no-i18n="1">${esc(me.email)}</b>, lalu masukkan kata sandi baru.` : 'Masukkan kata sandi saat ini, lalu kata sandi baru.') +
    `<form id="secForm" data-kind="${reset ? 'reset' : 'pw'}" novalidate>${reset ? field('secOtp', 'Kode OTP email (6 digit)', 'text', 'inputmode="numeric" autocomplete="one-time-code" maxlength="6" placeholder="000000" data-no-i18n="1"') + '<div class="sec-otp-resend"><button type="button" class="sec-chip sm" data-act="resend-reset-otp">Kirim ulang OTP</button></div>' : field('secCur', 'Kata sandi saat ini', 'password', 'autocomplete="current-password"')}${field('secNew', 'Kata sandi baru', 'password', 'autocomplete="new-password"')}${field('secConf', 'Konfirmasi kata sandi baru', 'password', 'autocomplete="new-password"')}</form>${foot('Simpan', 'secForm')}`);
  const verifyEmailModal = () => modal(head('Verifikasi Email', `Masukkan kode OTP 6 digit yang dikirim ke <b data-no-i18n="1">${esc(me.email)}</b>.`) +
    `<form id="secForm" data-kind="verify-email" novalidate>${field('secVerifyOtp', 'Kode OTP email (6 digit)', 'text', 'inputmode="numeric" autocomplete="one-time-code" maxlength="6" placeholder="000000" data-no-i18n="1"')}<div class="sec-otp-resend"><button type="button" class="sec-chip sm" data-act="resend-verify-otp">Kirim ulang OTP</button></div></form>${foot('Verifikasi', 'secForm')}`);
  const twoOffModal = () => modal(head('Nonaktifkan 2FA', 'Masukkan kode 6 digit dari aplikasi authenticator, atau salah satu kode cadangan.') + `<form id="secForm" data-kind="2fa-off" novalidate>${field('secCode', 'Kode autentikasi', 'text', 'inputmode="text" autocomplete="one-time-code" maxlength="11" data-no-i18n="1"')}</form>${foot('Nonaktifkan', 'secForm')}`);
  const infoModal = () => modal(head('Informasi Pengelolaan Data') + '<p class="sec-p">Data akun (profil, proyek, dan tugas) disimpan di akun Anda dan hanya dapat dilihat anggota proyek sesuai pengaturan visibilitas profil.</p><p class="sec-p">Preferensi notifikasi, tampilan, dan AI disimpan per akun atau per perangkat. Riwayat aktivitas AI mengikuti pilihan retensi di AI Preferences.</p><p class="sec-p">Data profil, proyek, tugas, preferensi notifikasi, dan log keamanan tersimpan di server akun Doto Anda.</p><p class="sec-p">Anda dapat mengunduh salinan data kapan saja lewat Download Data Akun, dan menghapus akun lewat Danger Zone.</p>' + foot(''));
  const delModal = () => modal(head('Hapus akun', 'Akun Anda akan dianonimkan: nama dan email dilepas, semua sesi berakhir. Tugas, komentar, dan riwayat tetap ada tanpa identitas Anda, dan proyek yang Anda buat tetap ada.') +
    `<form id="secForm" data-kind="del" novalidate>${field('secDelName', `Ketik <b>${esc(me.username)}</b> untuk konfirmasi`, 'text', 'autocomplete="off" autocapitalize="none" spellcheck="false"')}</form>
     <p class="aip-note warn">Setiap percobaan penghapusan akun dicatat di log keamanan.</p>
     <div class="sec-actions"><button type="button" class="ap-btn ap-reset" data-close="1"><span>Batal</span></button><button type="button" class="ap-btn aip-del hold" id="secDelHold" title="Tekan dan tahan">${ic.trash}<span>Tahan untuk menghapus</span></button></div>`);

  async function refresh() { me = await api.get('/me'); ctx.setUser(me); render(); }

  async function startTwoFactor() {
    try {
      const s = await A.setupTwoFactor();
      const grouped = (s.secret.match(/.{1,4}/g) || [s.secret]).join(' ');
      modal(head('Aktifkan 2FA', 'Buka aplikasi authenticator (Google Authenticator, Authy, dan sejenisnya), pilih "Masukkan kunci setup", lalu ketik kunci berikut:') +
        `<div class="sec-secret-row"><div class="sec-secret" id="secSecret" data-no-i18n="1">${esc(grouped)}</div><button type="button" class="sec-chip sm" data-copy-key="${esc(s.secret)}">Salin kunci</button></div>
         <p class="sec-p"><a href="${esc(s.otpauthUrl)}">Buka langsung di aplikasi authenticator</a></p>
         <form id="secForm" data-kind="2fa-on" novalidate>${field('secCode', 'Kode 6 digit dari aplikasi', 'text', 'inputmode="numeric" autocomplete="one-time-code" maxlength="6" data-no-i18n="1"')}</form>${foot('Aktifkan', 'secForm')}`);
    } catch (e) { toast(errorText(e)); }
  }
  function showBackupCodes(codes) {
    modal(head('2FA aktif', 'Simpan kode cadangan ini di tempat aman. Setiap kode hanya berlaku sekali dan tidak akan ditampilkan lagi.') +
      `<div class="sec-keys" id="secKeys" data-no-i18n="1">${codes.map((c) => `<code>${esc(c)}</code>`).join('')}</div>
       <div class="sec-actions"><button type="button" class="ap-btn ap-reset" data-copy="${esc(codes.join('\n'))}"><span>Salin kode</span></button><button type="button" class="ap-btn ap-save" data-close="1"><span>Selesai</span></button></div>`);
  }

  async function onSubmit(e) {
    const f = e.target;
    const kind = f && f.dataset && f.dataset.kind;
    if (!kind) return;
    e.preventDefault();
    try {
      if (kind === 'pw' || kind === 'reset') {
        const otp = kind === 'reset' ? val('secOtp').replace(/\D/g, '') : '';
        const otpErr = kind === 'reset' && !/^\d{6}$/.test(otp) ? 'Kode OTP harus 6 digit angka.' : '';
        const v = { current: val('secCur'), next: val('secNew'), confirm: val('secConf') };
        const errs = validatePasswords(v, kind === 'pw');
        setErr('secOtp-msg', otpErr); setErr('secCur-msg', errs.current); setErr('secNew-msg', errs.next); setErr('secConf-msg', errs.confirm);
        if (otpErr || Object.keys(errs).length) return;
        await (kind === 'pw' ? A.changePassword(v.current, v.next) : A.resetPassword(otp, v.next));
        closeModal(); await refresh(); toast('Kata sandi berhasil diperbarui.');
      } else if (kind === 'verify-email') {
        const otp = val('secVerifyOtp').replace(/\D/g, '');
        if (!/^\d{6}$/.test(otp)) {
          setErr('secVerifyOtp-msg', 'Kode OTP harus 6 digit angka.');
          return;
        }
        setErr('secVerifyOtp-msg', '');
        await A.verifyEmail(otp);
        closeModal(); await refresh(); toast('Email berhasil diverifikasi.');
      } else if (kind === '2fa-on') {
        const r = await A.enableTwoFactor(val('secCode').trim());
        await refresh(); showBackupCodes(r.backupCodes);
      } else if (kind === '2fa-off') {
        await A.disableTwoFactor(val('secCode').trim());
        closeModal(); await refresh(); toast('2FA dinonaktifkan.');
      }
    } catch (err) {
      const msg = errorText(err);
      if (kind === 'pw' && /current\s*password|lama|tidak sesuai|salah|incorrect/i.test(msg)) setErr('secCur-msg', /currentPassword/i.test(msg) ? 'Kata sandi saat ini wajib diisi.' : msg);
      else if (kind === 'reset' && /otp|kedaluwarsa|kode/i.test(msg)) setErr('secOtp-msg', msg);
      else if (kind === 'verify-email') setErr('secVerifyOtp-msg', msg);
      else if ((kind === 'pw' || kind === 'reset') && /berbeda|same|different/i.test(msg)) setErr('secNew-msg', msg);
      else if (kind.startsWith('2fa')) setErr('secCode-msg', /code/i.test(msg) ? 'Kode tidak valid. Coba lagi.' : msg);
      else toast(msg);
    }
  }

  async function doLogoutAll() {
    try { await A.logoutAll(); } catch { /* sesi sudah berakhir */ }
    ctx.go('login.html');
  }
  async function doDelete() {
    try {
      await A.deleteAccount(val('secDelName').trim());
      clearLocalData(me.id, ctx.storage || localStorage);
      ctx.go('login.html?deleted=1');
    } catch (err) {
      setErr('secDelName-msg', /confirm/i.test(errorText(err)) ? 'Username yang diketik tidak cocok. Percobaan ini dicatat.' : errorText(err));
    }
  }
  async function doDownload() {
    toast('Menyiapkan arsip data…');
    try {
      const readLocal = (k) => { try { return JSON.parse((ctx.storage || localStorage).getItem(k)); } catch { return null; } };
      const { blob, files } = await buildAccountZip(api, me, readLocal);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url; a.download = `doto-data-${me.username}.zip`; a.setAttribute('download', '');
      document.body.appendChild(a); a.click(); a.remove();
      setTimeout(() => URL.revokeObjectURL(url), 5000);
      toast(`Arsip diunduh (${files.length} file).`);
    } catch (err) { toast(errorText(err)); }
  }

  $('secGrid').addEventListener('click', async (e) => {
    const b = e.target.closest('button');
    if (!b || b.classList.contains('hold')) return;
    try {
      if (b.dataset.vis) {
        me = await A.setVisibility(b.dataset.vis); ctx.setUser(me); render();
        toast({ team: 'Profil terlihat oleh anggota tim.', public: 'Profil bersifat publik.', private: 'Profil bersifat privat.' }[b.dataset.vis]);
        return;
      }
      switch (b.dataset.act) {
        case 'pw': pwModal(false); break;
        case 'reset':
          b.disabled = true;
          try {
            await A.requestReset();
            toast('Kode OTP reset dikirim ke email Anda.');
            pwModal(true);
          } finally { b.disabled = false; }
          break;
        case '2fa': if (me.twoFactorEnabled) twoOffModal(); else await startTwoFactor(); break;
        case 'verify':
          b.disabled = true;
          try {
            await A.sendVerifyOtp();
            toast('Kode OTP verifikasi dikirim ke email Anda.');
            verifyEmailModal();
          } finally { b.disabled = false; }
          break;
        case 'ai': ctx.go('ai-preferences.html'); break;
        case 'info': infoModal(); break;
        case 'dl': await doDownload(); break;
        case 'del': delModal(); holdButton($('secDelHold'), 1200, doDelete); break;
        default: break;
      }
    } catch (err) { toast(errorText(err)); }
  });
  $('secModal').addEventListener('click', async (e) => {
    const t = e.target;
    if (t === $('secModal') || (t.closest && t.closest('[data-close]'))) { closeModal(); return; }
    const actBtn = t.closest && t.closest('[data-act]');
    if (actBtn) {
      const act = actBtn.dataset.act;
      if (act === 'resend-reset-otp' || act === 'resend-verify-otp') {
        actBtn.disabled = true;
        try {
          if (act === 'resend-reset-otp') await A.requestReset();
          else await A.sendVerifyOtp();
          toast('Kode OTP baru telah dikirim ke email Anda.');
        } catch (err) { toast(errorText(err)); }
        finally { actBtn.disabled = false; }
        return;
      }
    }
    const copy = t.closest && t.closest('[data-copy]');
    if (copy && navigator.clipboard) navigator.clipboard.writeText(copy.dataset.copy).then(() => toast('Kode cadangan disalin.')).catch(() => {});
    const copyKey = t.closest && t.closest('[data-copy-key]');
    if (copyKey && navigator.clipboard) navigator.clipboard.writeText(copyKey.dataset.copyKey).then(() => toast('Kunci setup disalin.')).catch(() => {});
  });
  $('secModal').addEventListener('submit', onSubmit);
  document.addEventListener('keydown', (e) => { if (e.key === 'Escape' && !$('secModal').hidden) closeModal(); });
  $('secBell').onclick = () => ctx.go('notifications.html');
  render();
  return { A, render, get me() { return me; } };
}
