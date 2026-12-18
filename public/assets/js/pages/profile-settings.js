// Halaman Settings & Profile (dipisah dari fe-shell.js).
import { errorText } from '../api.js';
import { GROUPS, loadPrefs, savePrefs, permission, testNotification } from '../notify.js';
import { AI_DEFAULTS, loadAiPrefs, saveAiPrefs, loadLog, clearLog } from '../ai-prefs.js';

const $ = (id) => document.getElementById(id);

// Tombol tahan: harus ditekan 1,2 detik (isi progres kiri -> kanan). Sengaja TIDAK bisa lewat keyboard (Enter/Spasi).
export function holdButton(btn, ms, onDone) {
  let timer = null;
  const stop = () => {
    if (timer) clearTimeout(timer);
    timer = null;
    btn.classList.remove('holding');
  };
  btn.addEventListener('pointerdown', (e) => {
    if (e.button > 0) return;
    stop();
    btn.classList.add('holding');
    timer = setTimeout(() => {
      stop();
      onDone();
    }, ms);
  });
  ['pointerup', 'pointercancel', 'pointerleave'].forEach((ev) => btn.addEventListener(ev, stop));
  btn.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' || e.key === ' ') e.preventDefault();
  });
  btn.addEventListener('click', (e) => e.preventDefault());
  btn.addEventListener('contextmenu', (e) => e.preventDefault());
}

export function initNotificationsPage(ctx) {
  if (!$('nfGrid')) return;
  const { toast, getUser } = ctx;
  const currentUser = getUser();
  const prefs = loadPrefs(currentUser.id);
  const S = 'width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"';
  const ICON = {
    tasks: `<svg ${S}><rect x="3" y="3" width="18" height="18" rx="3"/><path d="M8 12l3 3 5-6"/></svg>`,
    deadline: `<svg ${S}><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>`,
    comments: `<svg ${S}><path d="M21 12a8 8 0 0 1-11.6 7.1L4 20l1-4.6A8 8 0 1 1 21 12z"/></svg>`,
    team: `<svg ${S}><circle cx="9" cy="8" r="3.5"/><path d="M2 20a7 7 0 0 1 14 0"/><circle cx="17" cy="9" r="2.5"/><path d="M18 14.5a5.5 5.5 0 0 1 4 5.5"/></svg>`,
    ai: `<svg ${S}><path d="M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z"/><path d="M19 15l.8 2.2L22 18l-2.2.8L19 21l-.8-2.2L16 18l2.2-.8z"/></svg>`,
  };
  const sw = (id, on, label) => `<button type="button" class="nf-sw" role="switch" aria-checked="${on}" aria-label="${label}" data-id="${id}"><i></i></button>`;
  const grp = (gr) => `<section class="nf-grp${prefs.g[gr.id] ? '' : ' off'}" data-g="${gr.id}">
      <header><span class="nf-ico">${ICON[gr.id]}</span><div><h2>${gr.title}</h2><small>${gr.sub}</small></div>${sw(`g:${gr.id}`, prefs.g[gr.id], gr.title)}</header>
      <ul>${gr.items.map((it) => `<li><span class="nf-dot"></span><span class="nf-lbl">${it.label}</span>${sw(`i:${it.k}`, prefs.i[it.k], it.label)}</li>`).join('')}</ul></section>`;
  $('nfLeft').innerHTML = GROUPS.slice(0, 3).map(grp).join('');
  $('nfRight').innerHTML = GROUPS.slice(3).map(grp).join('');

  $('nfGrid').addEventListener('click', (e) => {
    const b = e.target.closest('.nf-sw');
    if (!b) return;
    const [type, id] = b.dataset.id.split(':');
    const section = b.closest('.nf-grp');
    if (type === 'i' && !prefs.g[section.dataset.g]) return;
    const v = b.getAttribute('aria-checked') !== 'true';
    b.setAttribute('aria-checked', String(v));
    (type === 'g' ? prefs.g : prefs.i)[id] = v;
    if (type === 'g') section.classList.toggle('off', !v);
    savePrefs(currentUser.id, prefs);
    if (v && permission() === 'default') toast('Izinkan notifikasi browser dulu agar pengingat muncul.');
  });

  const p0 = () => permission();
  const paintPerm = () => {
    const p = !window.isSecureContext && p0() !== 'granted' ? 'insecure' : p0();
    const T = {
      granted: 'Notifikasi browser aktif. Pengingat akan muncul sesuai pengaturan di bawah.',
      default: 'Browser belum mengizinkan notifikasi dari Doto. Aktifkan agar pengingat bisa muncul.',
      denied: 'Notifikasi diblokir di browser. Klik ikon gembok di address bar Chrome, ubah Notifications menjadi Allow, lalu muat ulang halaman.',
      insecure: 'Notifikasi browser hanya berjalan lewat https atau http://localhost (bukan file://).',
      unsupported: 'Browser ini tidak mendukung notifikasi.',
    };
    $('nfBanner').dataset.state = p;
    $('nfPermTxt').textContent = T[p];
    const showPerm = p === 'default';
    const showTest = p === 'granted';
    $('nfPermBtn').hidden = !showPerm;
    $('nfPermBtn').style.display = showPerm ? '' : 'none';
    $('nfTestBtn').hidden = !showTest;
    $('nfTestBtn').style.display = showTest ? '' : 'none';
  };
  $('nfPermBtn').onclick = async () => {
    try { await Notification.requestPermission(); } catch { /* diabaikan */ }
    paintPerm();
  };
  $('nfTestBtn').onclick = () => toast(testNotification() ? 'Notifikasi uji dikirim.' : 'Notifikasi uji gagal dikirim.');
  $('nfBell').onclick = () => {
    const perm = 'Notification' in window ? Notification.permission : 'unsupported';
    const msg = !window.isSecureContext
      ? 'Izin notifikasi browser membutuhkan HTTPS atau localhost.'
      : perm === 'granted'
        ? 'Notifikasi browser aktif untuk pengingat tugas.'
        : 'Aktifkan toggle dan izinkan notifikasi browser di halaman ini.';
    toast(msg);
  };
  paintPerm();
}

export function initAppearancePage(ctx) {
  if (!$('apGrid')) return;
  const { toast, go } = ctx;
  const P = window.DotoPrefs;
  const clone = (o) => JSON.parse(JSON.stringify(o));
  let draft = clone(P.get());
  const NAMES = { blue: 'Blue', purple: 'Purple', teal: 'Teal', orange: 'Orange', pink: 'Pink' };
  const S = 'viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"';
  const ic = {
    light: `<svg ${S}><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>`,
    dark: `<svg ${S}><path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8z"/></svg>`,
    system: `<svg ${S}><rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20h8M12 16v4"/></svg>`,
    check: `<svg ${S}><path d="M5 12l5 5 9-10"/></svg>`,
    list: `<svg ${S}><path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01"/></svg>`,
    board: `<svg ${S}><rect x="3" y="4" width="7" height="16" rx="1.5"/><rect x="14" y="4" width="7" height="10" rx="1.5"/></svg>`,
  };
  const THEMES = [['light', 'Light', 'lt'], ['dark', 'Dark', 'dk'], ['system', 'System', 'sy']];
  const SAMPLE = [
    { t: 'Desain UI Halaman Dashboard', d: 'Buat wireframe dan prototipe halaman utama aplikasi.', due: '20 Jun 2025', u: '@ocipiyik', s: 'In Progress' },
    { t: 'Rancang API Notifikasi', d: 'Tentukan endpoint dan format data.', due: '24 Jun 2025', u: '@erhan', s: 'Todo' },
    { t: 'Tulis Laporan Mingguan', d: 'Rangkum progres tim.', due: '27 Jun 2025', u: '@fadila', s: 'Needs Review' },
  ];
  const sw = (k, on) => `<button type="button" class="nf-sw" role="switch" aria-checked="${on}" data-k="${k}" aria-label="${k}"><i></i></button>`;

  function renderControls() {
    $('apThemes').innerHTML = THEMES.map(([k, label, c]) => `<button type="button" class="ap-theme" role="radio" aria-checked="${draft.theme === k}" data-theme="${k}"><span class="ap-th ${c === 'dk' ? 'dk' : c === 'sy' ? 'sy' : ''}"><i></i><b></b><b></b></span><span>${ic[k]}${label}<em class="ck">${ic.check}</em></span></button>`).join('');
    $('apAccents').innerHTML = Object.keys(P.ACCENTS).map((k) => `<button type="button" class="ap-acc" role="radio" aria-checked="${draft.accent === k}" data-accent="${k}" style="--c:${P.ACCENTS[k]}"><i>${ic.check}</i>${NAMES[k]}</button>`).join('');
    $('apSize').innerHTML = [['small', 'Small'], ['medium', 'Medium'], ['large', 'Large']].map(([k, l]) => `<button type="button" role="radio" aria-checked="${draft.text === k}" data-text="${k}">${l}</button>`).join('');
    $('apView').innerHTML = [['list', 'List'], ['board', 'Board']].map(([k, l]) => `<button type="button" role="radio" aria-checked="${draft.taskView === k}" data-view="${k}">${ic[k]}${l}</button>`).join('');
    $('apCompact').innerHTML = sw('compact', draft.compact);
    $('apMotion').innerHTML = sw('reduceMotion', draft.reduceMotion);
  }
  function renderPreview() {
    const pv = $('pv');
    pv.dataset.theme = P.resolve(draft);
    pv.dataset.accent = draft.accent;
    pv.dataset.text = draft.text;
    pv.dataset.view = draft.taskView;
    pv.dataset.motion = draft.reduceMotion ? 'reduce' : 'full';
    const card = (x) => `<article class="pv-task"><div><b>${x.t}</b><span class="pv-chip">${x.s}</span></div><p>${x.d}</p><footer><span class="d">Due: ${x.due}</span><span>${x.u}</span></footer></article>`;
    $('pvTasks').innerHTML = draft.taskView === 'list' ? SAMPLE.map(card).join('') : card(SAMPLE[0]);
    $('pvAcc').textContent = `${NAMES[draft.accent]} (aktif)`;
    $('apDirty').hidden = JSON.stringify(draft) === JSON.stringify(P.get());
  }
  const renderAll = () => {
    renderControls();
    renderPreview();
  };

  $('apGrid').addEventListener('click', (e) => {
    const b = e.target.closest('button');
    if (!b || b.classList.contains('hold')) return;
    if (b.dataset.theme) draft.theme = b.dataset.theme;
    else if (b.dataset.accent) draft.accent = b.dataset.accent;
    else if (b.dataset.text) draft.text = b.dataset.text;
    else if (b.dataset.view) draft.taskView = b.dataset.view;
    else if (b.dataset.k) draft[b.dataset.k] = b.getAttribute('aria-checked') !== 'true';
    else return;
    renderAll();
  });
  holdButton($('apSave'), 1200, () => {
    P.set(draft);
    renderAll();
    toast('Pengaturan disimpan.');
  });
  holdButton($('apReset'), 1200, () => {
    draft = clone(P.DEFAULTS);
    P.set(draft);
    renderAll();
    toast('Pengaturan dikembalikan ke default.');
  });
  $('apBell').onclick = () => go('notifications.html');
  matchMedia('(prefers-color-scheme: dark)').addEventListener('change', renderPreview);
  renderAll();
}

export function initAiPrefsPage(ctx) {
  if (!$('aipGrid')) return;
  const { toast, esc, getUser, go } = ctx;
  const uid = getUser().id;
  const clone = (o) => JSON.parse(JSON.stringify(o));
  let draft = loadAiPrefs(uid);
  const open = new Set();
  const S = 'width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"';
  const ic = {
    chat: `<svg ${S}><path d="M21 12a8 8 0 0 1-11.6 7.1L4 20l1-4.6A8 8 0 1 1 21 12z"/></svg>`,
    shield: `<svg ${S}><path d="M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z"/></svg>`,
    chip: `<svg ${S}><rect x="6" y="6" width="12" height="12" rx="2"/><path d="M9 2v4M15 2v4M9 18v4M15 18v4M2 9h4M2 15h4M18 9h4M18 15h4"/></svg>`,
    pulse: `<svg ${S}><path d="M3 12h4l3-8 4 16 3-8h4"/></svg>`,
    eye: `<svg ${S}><path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/></svg>`,
    users: `<svg ${S}><circle cx="9" cy="8" r="3.5"/><path d="M2 20a7 7 0 0 1 14 0"/><circle cx="17" cy="9" r="2.5"/></svg>`,
    edit: `<svg ${S}><path d="M4 20h4L19 9l-4-4L4 16z"/></svg>`,
    trash: `<svg ${S}><path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/></svg>`,
    lock: `<svg ${S}><rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/></svg>`,
    spark: `<svg ${S}><path d="M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z"/></svg>`,
    pin: `<svg ${S}><path d="M12 21s7-6 7-12a7 7 0 0 0-14 0c0 6 7 12 7 12z"/><circle cx="12" cy="9" r="2"/></svg>`,
    bell: `<svg ${S}><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/></svg>`,
    list: `<svg ${S}><path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01"/></svg>`,
    db: `<svg ${S}><ellipse cx="12" cy="6" rx="8" ry="3"/><path d="M4 6v6c0 1.7 3.6 3 8 3s8-1.3 8-3V6M4 12v6c0 1.7 3.6 3 8 3s8-1.3 8-3v-6"/></svg>`,
    clock: `<svg ${S}><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>`,
  };
  const sw = (k, on, label) => `<button type="button" class="nf-sw" role="switch" aria-checked="${on}" aria-label="${esc(label)}" data-k="${k}"><i></i></button>`;
  const seg = (name, opts, cur) => `<div class="ap-seg" role="radiogroup">${opts.map(([v, l]) => `<button type="button" role="radio" aria-checked="${cur === v}" data-seg="${name}" data-v="${v}">${l}</button>`).join('')}</div>`;
  const card = (n, title, sub, icon, body) => `<section class="aip-card"><header><span class="nf-ico">${icon}</span><div><h2>${n}. ${title}</h2><small>${sub}</small></div></header><div class="aip-body">${body}</div></section>`;
  const when = (ts) => new Date(ts).toLocaleString((window.DotoLang || {}).locale || 'id-ID', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' });
  const li = (e) => `<li><small>${when(e.ts)}</small><b>${esc(e.title || '')}</b>${e.status ? `<span class="aip-st st-${e.status}">${e.status}</span>` : ''}${e.detail ? `<small class="aip-d">${esc(e.detail)}</small>` : ''}</li>`;
  const list = (items, empty) => (items.length ? `<ul class="aip-list">${items.map(li).join('')}</ul>` : `<p class="cal-empty">${empty}</p>`);

  function activityRows() {
    const log = loadLog(uid);
    const acts = log.filter((e) => e.kind === 'action');
    const outs = log.filter((e) => e.output);
    const count = (s) => acts.filter((e) => e.status === s).length;
    const rows = [
      ['hist', 'clock', 'Riwayat Aktivitas Agen AI', 'Lihat log tindakan yang dilakukan AI dalam sesi chat Anda.', list(log.slice(0, 30), 'Belum ada aktivitas AI.')],
      ['stat', 'pulse', 'Status Pekerjaan AI', 'Periksa tugas yang sedang dan telah diproses oleh AI.',
        `<p class="aip-sum">Menunggu ${count('menunggu')} · Selesai ${count('selesai') + count('otomatis')} · Ditolak ${count('ditolak')} · Gagal ${count('gagal')} · Diblokir ${count('diblokir')}</p>${list(acts.slice(0, 20), 'Belum ada tugas yang diproses AI.')}`],
      ['res', 'list', 'Hasil Pekerjaan AI', 'Tinjau output dan rekomendasi yang dihasilkan AI.', list(outs.slice(0, 20), 'Belum ada hasil pekerjaan AI.')],
      ['info', 'db', 'Informasi Penggunaan Data', 'Pelajari data apa saja yang digunakan untuk melatih dan menjalankan AI.',
        '<p>Agen AI hanya memakai data proyek dan tugas yang Anda izinkan di bagian AI Permissions untuk menyusun ringkasan, saran, dan pengingat.</p><p>Preferensi dan riwayat aktivitas ini milik akun Anda dan tidak dibagikan di luar proyek tanpa izin eksplisit.</p>'],
      ['ret', 'trash', 'Retensi & Penghapusan Riwayat', 'Keterangan fitur ini bergantung pada kebijakan tim dan dukungan platform.',
        `<label class="ap-lab" for="aipRet">Simpan riwayat selama</label><select id="aipRet" class="aip-sel" data-sel="retention">${[['7', '7 hari'], ['30', '30 hari'], ['90', '90 hari'], ['forever', 'Selamanya']].map(([v, l]) => `<option value="${v}"${draft.retention === v ? ' selected' : ''}>${l}</option>`).join('')}</select><p class="aip-sum">${log.length} entri tersimpan. Entri yang lebih lama dari pilihan ini dihapus otomatis setelah disimpan.</p><button type="button" class="ap-btn aip-del hold" id="aipDel" title="Tekan dan tahan">${ic.trash}<span>Hapus semua riwayat</span></button><p class="ap-note">Tekan dan tahan 1,2 detik.</p>`],
    ];
    return rows.map(([k, i, t, d, body]) => `<details class="aip-act" data-d="${k}"${open.has(k) ? ' open' : ''}><summary>${ic[i]}<div><b>${t}</b><small>${d}</small></div></summary><div class="aip-panel">${body}</div></details>`).join('');
  }

  function render() {
    const p = draft;
    const perm = (k, icon, title, desc) => `<div class="aip-row">${ic[icon]}<div><b>${title}</b><small>${desc}</small></div>${sw(`perm:${k}`, p.perms[k], title)}</div>`;
    $('aipLeft').innerHTML =
      card(1, 'Response Preferences', 'Mengatur cara AI berkomunikasi dengan pengguna.', ic.chat,
        `<div class="aip-f"><div class="ap-lab">Response Style</div><div class="aip-opts" role="radiogroup">${[['concise', 'Concise', 'Singkat & langsung'], ['detailed', 'Detailed', 'Lengkap & terperinci']].map(([v, t, d]) => `<button type="button" class="aip-opt" role="radio" aria-checked="${p.style === v}" data-seg="style" data-v="${v}"><b>${t}</b><small>${d}</small></button>`).join('')}</div></div>
         <div class="aip-f"><div class="ap-lab">Tone</div>${seg('tone', [['professional', 'Professional'], ['friendly', 'Friendly']], p.tone)}</div>
         <div class="aip-f"><div class="ap-lab">Response Format</div>${seg('format', [['paragraph', 'Paragraph'], ['bullets', 'Bullet Points']], p.format)}</div>`) +
      card(3, 'AI Behavior', 'Mengatur bagaimana Agen AI membantu pekerjaan.', ic.chip,
        `<div class="aip-row">${ic.spark}<div><b>Task Summary</b><small>Ringkasan otomatis tugas-tugas aktif</small></div>${sw('beh:summary', p.behavior.summary, 'Task Summary')}</div>
         <div class="aip-row">${ic.pin}<div><b>Task Suggestions</b><small>Saran tugas berdasarkan konteks proyek</small></div>${sw('beh:suggestions', p.behavior.suggestions, 'Task Suggestions')}</div>
         <div class="aip-f"><div class="ap-lab">${ic.list}Prioritas Rekomendasi Tugas</div>${seg('priority', [['deadline', 'Deadline'], ['priority', 'Prioritas'], ['workload', 'Workload']], p.behavior.priority)}</div>
         <div class="aip-f"><label class="ap-lab" for="aipRem">${ic.bell}Preferensi Pengingat melalui AI</label><select id="aipRem" class="aip-sel" data-sel="reminder">${[['off', 'Tidak ada pengingat'], ['30', '30 menit sebelum deadline'], ['60', '1 jam sebelum deadline'], ['180', '3 jam sebelum deadline'], ['1440', '1 hari sebelum deadline']].map(([v, l]) => `<option value="${v}"${p.behavior.reminder === v ? ' selected' : ''}>${l}</option>`).join('')}</select><p class="ap-hint">Misalnya, AI membantu menyarankan tugas yang harus dikerjakan lebih dulu.</p></div>`);
    $('aipRight').innerHTML =
      card(2, 'AI Permissions', 'Mengatur batas akses dan tindakan Agen AI.', ic.shield,
        perm('read', 'eye', 'Read project & task data', 'AI dapat membaca informasi proyek yang diizinkan.') +
        perm('team', 'users', 'Access team information', 'AI dapat melihat informasi tim yang diperlukan.') +
        perm('modify', 'edit', 'Create or modify tasks', 'AI dapat mengusulkan atau melakukan perubahan tugas sesuai izin.') +
        perm('delete', 'trash', 'Delete task permission', 'AI tidak dapat menghapus tugas tanpa konfirmasi eksplisit.') +
        perm('confirm', 'lock', 'Confirm before important actions', 'Minta persetujuan sebelum menghapus atau mengubah data penting.') +
        '<p class="aip-note warn">Akses mengikuti role, izin proyek, dan kebijakan tim.</p>') +
      card(4, 'AI Activity & Privacy', 'Pantau dan kelola aktivitas serta data Agen AI.', ic.pulse,
        `<div class="aip-acts">${activityRows()}</div><p class="aip-note ok">Data aktivitas AI tidak digunakan untuk keperluan di luar proyek Anda tanpa izin eksplisit.</p>`);
    $('aipDirty').hidden = JSON.stringify(draft) === JSON.stringify(loadAiPrefs(uid));
    if ($('aipDel')) {
      holdButton($('aipDel'), 1200, () => {
        clearLog(uid);
        toast('Semua riwayat AI dihapus.');
        render();
      });
    }
  }

  $('aipGrid').addEventListener('click', (e) => {
    const b = e.target.closest('button');
    if (!b || b.classList.contains('hold')) return;
    if (b.dataset.seg) {
      const k = b.dataset.seg;
      if (k === 'priority') draft.behavior.priority = b.dataset.v;
      else draft[k] = b.dataset.v;
    } else if (b.dataset.k) {
      const [grp, key] = b.dataset.k.split(':');
      const target = grp === 'perm' ? draft.perms : draft.behavior;
      target[key] = b.getAttribute('aria-checked') !== 'true';
    } else return;
    render();
  });
  $('aipGrid').addEventListener('change', (e) => {
    const s = e.target.dataset && e.target.dataset.sel;
    if (s === 'reminder') draft.behavior.reminder = e.target.value;
    else if (s === 'retention') draft.retention = e.target.value;
    else return;
    render();
  });
  $('aipGrid').addEventListener('toggle', (e) => {
    const d = e.target && e.target.dataset && e.target.dataset.d;
    if (!d) return;
    if (e.target.open) open.add(d);
    else open.delete(d);
  }, true);
  holdButton($('aipSave'), 1200, () => {
    saveAiPrefs(uid, draft);
    draft = loadAiPrefs(uid);
    render();
    toast('Preferensi AI disimpan.');
  });
  holdButton($('aipReset'), 1200, () => {
    draft = clone(AI_DEFAULTS);
    saveAiPrefs(uid, draft);
    render();
    toast('Preferensi AI dikembalikan ke default.');
  });
  $('aipBell').onclick = () => go('notifications.html');
  render();
}

const PF_I18N = {
  id: {
    title: 'Profil', sub: 'Lihat dan kelola informasi profil Anda',
    secA: 'A. Informasi Profil', secB: 'B. Informasi Pekerjaan', secC: 'C. Aksi Profil', photo: 'Ganti Foto',
    lName: 'Nama Lengkap', phName: 'Nama lengkap Anda', lUser: 'Username', phUser: 'huruf kecil, angka, titik, _',
    lMail: 'Email', phMail: 'nama@email.com', lRole: 'Role Pengguna (bidang keahlian)', phRole: 'Contoh: Engineer, Chef, Desainer...',
    lBio: 'Bio Singkat', phBio: 'Tulis sedikit tentang diri Anda...', lTeam: 'Nama Tim (tim utama)', lJoined: 'Tanggal Bergabung',
    lProjects: 'Daftar Proyek yang Diikuti (opsional)', bEdit: 'Edit Profil', bSave: 'Simpan Perubahan', bCancel: 'Batalkan',
    sendOtpBtn: 'Kirim Kode OTP', verifyBtn: 'Verifikasi', verifyNote: 'Kirim kode OTP 6 digit ke alamat email Anda untuk menyelesaikan verifikasi.',
    verifyMsg: (e) => `Email ${e} belum terverifikasi.`, otpSent: 'Kode OTP verifikasi dikirim ke email Anda.', otpBad: 'Masukkan kode OTP 6 digit angka.', verified: 'Email berhasil diverifikasi.',
    needEdit: 'Klik "Edit Profil" terlebih dahulu jika ingin mengisi kolom ini.', autoJoined: 'Terisi otomatis oleh sistem.',
    nameReq: 'Nama lengkap wajib diisi (2–60 karakter).', userFmt: 'Username 3–32 karakter: huruf kecil, angka, titik, atau _ (tanpa spasi).',
    userTaken: 'Username sudah dipakai. Silakan ganti dengan yang lain.', mailFmt: 'Format email tidak valid.', mailTaken: 'Email sudah terdaftar di akun lain.',
    teamReq: 'Pilih tim utama Anda.', pickTeam: 'Pilih tim utama…', noTeam: 'Belum mengikuti tim', singleTeam: 'Hanya ada satu tim, jadi otomatis menjadi tim utama.',
    fixErrors: 'Periksa kolom yang berwarna merah.', saved: 'Profil berhasil disimpan.', cancelled: 'Perubahan dibatalkan.',
    saveFail: 'Gagal menyimpan foto: penyimpanan browser penuh.', photoNeedEdit: 'Klik Edit Profil dulu untuk mengganti foto.',
    photoBad: 'Pilih file gambar maksimal 5 MB.', photoErr: 'Gambar tidak bisa dibaca.', loadingProj: 'Memuat…', noProj: 'Belum mengikuti proyek.', code: 'Kode', kanban: 'Kanban', cal: 'Kalender',
  },
  en: {
    title: 'Profile', sub: 'View and manage your profile information',
    secA: 'A. Profile Information', secB: 'B. Work Information', secC: 'C. Profile Actions', photo: 'Change Photo',
    lName: 'Full Name', phName: 'Your full name', lUser: 'Username', phUser: 'lowercase letters, numbers, dot, _',
    lMail: 'Email', phMail: 'name@email.com', lRole: 'User Role (field of expertise)', phRole: 'e.g. Engineer, Chef, Designer...',
    lBio: 'Short Bio', phBio: 'Write a little about yourself...', lTeam: 'Team Name (main team)', lJoined: 'Joined Date',
    lProjects: 'Projects You Follow (optional)', bEdit: 'Edit Profile', bSave: 'Save Changes', bCancel: 'Cancel',
    sendOtpBtn: 'Send OTP Code', verifyBtn: 'Verify', verifyNote: 'Send a 6-digit OTP code to your email address to complete verification.',
    verifyMsg: (e) => `Email ${e} is not verified yet.`, otpSent: 'Verification OTP sent to your email.', otpBad: 'Enter the 6-digit OTP code.', verified: 'Email verified successfully.',
    needEdit: 'Click "Edit Profile" first if you want to fill in this field.', autoJoined: 'Filled in automatically by the system.',
    nameReq: 'Full name is required (2–60 characters).', userFmt: 'Username must be 3–32 characters: lowercase letters, numbers, dot, or _ (no spaces).',
    userTaken: 'This username is already taken. Please choose another one.', mailFmt: 'Invalid email format.', mailTaken: 'This email is already registered to another account.',
    teamReq: 'Please choose your main team.', pickTeam: 'Choose main team…', noTeam: 'Not in any team yet', singleTeam: 'There is only one team, so it is your main team automatically.',
    fixErrors: 'Please check the fields marked in red.', saved: 'Profile saved.', cancelled: 'Changes discarded.',
    saveFail: 'Could not save the photo: browser storage is full.', photoNeedEdit: 'Click Edit Profile first to change the photo.',
    photoBad: 'Choose an image file up to 5 MB.', photoErr: 'The image could not be read.', loadingProj: 'Loading…', noProj: 'Not following any project yet.', code: 'Code', kanban: 'Kanban', cal: 'Calendar',
  },
};

export function initProfilePage(ctx) {
  if (!$('pfForm')) return;
  const { api, toast, esc, colorOf, getUser, setUser, getAllProjects, go } = ctx;
  let lang = 'id';
  try {
    lang = localStorage.getItem('doto-lang') === 'en' ? 'en' : 'id';
  } catch {
    /* pakai default */
  }
  const tr = (k, ...a) => {
    const v = PF_I18N[lang][k] ?? PF_I18N.id[k] ?? k;
    return typeof v === 'function' ? v(...a) : v;
  };
  document.querySelectorAll('[data-i18n]').forEach((el) => {
    el.textContent = tr(el.dataset.i18n);
  });
  document.querySelectorAll('[data-i18n-ph]').forEach((el) => {
    el.placeholder = tr(el.dataset.i18nPh);
  });
  document.documentElement.lang = lang;

  const F = { name: 'pfName', user: 'pfUser', mail: 'pfMail', role: 'pfRole', bio: 'pfBio', team: 'pfTeam', joined: 'pfJoined' };
  const USER_RE = /^[a-z0-9._]{3,32}$/;
  const MAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  let me = { ...getUser() };
  let editing = false;
  let draftPhoto;
  let projects = [];
  const taken = { user: false, mail: false };
  const timers = {};

  const dispName = () => (me.name && me.name !== me.username ? me.name : '');
  const photoKey = () => `doto-photo:${me.id}`;
  const getPhoto = () => {
    if (me.avatarUrl) return me.avatarUrl;
    try {
      return localStorage.getItem(photoKey()) || '';
    } catch {
      return '';
    }
  };
  const msg = (k, text, ok) => {
    const m = $(`${F[k]}-msg`);
    m.textContent = text || '';
    m.hidden = !text;
    m.classList.toggle('ok', Boolean(ok));
    $(F[k]).classList.toggle('bad', Boolean(text) && !ok);
  };
  const val = (k) => $(F[k]).value.trim();
  const paintAvatar = (photo) => {
    const av = $('pfAvatar');
    av.style.background = photo ? `center / cover url(${photo})` : colorOf(me.username);
    av.textContent = photo ? '' : String(dispName() || me.username).trim().slice(0, 2).toUpperCase();
  };
  const joinedOf = (key) => {
    const row = projects.find((r) => r.p.key === key);
    return row && row.joinedAt
      ? new Date(row.joinedAt).toLocaleDateString(lang === 'en' ? 'en-GB' : 'id-ID', { day: 'numeric', month: 'long', year: 'numeric' })
      : '';
  };
  function buildTeams() {
    const sel = $('pfTeam');
    sel.innerHTML = !projects.length
      ? `<option value="">${esc(tr('noTeam'))}</option>`
      : (projects.length > 1 ? `<option value="">${esc(tr('pickTeam'))}</option>` : '') + projects.map(({ p }) => `<option value="${esc(p.key)}">${esc(p.name)}</option>`).join('');
    sel.value = me.teamKey && projects.some((r) => r.p.key === me.teamKey) ? me.teamKey : projects.length === 1 ? projects[0].p.key : '';
    $('pfJoined').value = joinedOf(sel.value);
  }
  let pfOtpCooldown = 0;
  let pfOtpTimer = null;
  function updatePfResendBtn() {
    const btn = $('pfResendOtpBtn');
    if (!btn) return;
    if (pfOtpCooldown > 0) {
      btn.disabled = true;
      btn.textContent = lang === 'en' ? `Resend (${pfOtpCooldown}s)` : `Kirim ulang (${pfOtpCooldown}s)`;
    } else {
      btn.disabled = false;
      btn.textContent = lang === 'en' ? 'Resend' : 'Kirim ulang';
    }
  }
  function startPfCooldown(sec = 60) {
    if (pfOtpTimer) clearInterval(pfOtpTimer);
    pfOtpCooldown = Math.max(0, Number(sec) || 60);
    updatePfResendBtn();
    if (pfOtpCooldown <= 0) return;
    pfOtpTimer = setInterval(() => {
      pfOtpCooldown -= 1;
      if (pfOtpCooldown <= 0) {
        pfOtpCooldown = 0;
        clearInterval(pfOtpTimer);
        pfOtpTimer = null;
      }
      updatePfResendBtn();
    }, 1000);
  }
  function showVerify() {
    const unverified = me.emailVerified === false;
    $('pfVerify').hidden = !unverified;
    $('pfVerifyTxt').textContent = tr('verifyMsg', me.email);
    if (!unverified) {
      $('pfOtpWrap').hidden = true;
      $('pfSendOtpBtn').hidden = false;
      $('pfOtpInput').value = '';
    }
    updatePfResendBtn();
  }
  function fill() {
    $('pfName').value = dispName();
    $('pfUser').value = me.username;
    $('pfMail').value = me.email || '';
    $('pfRole').value = me.role || '';
    $('pfBio').value = me.bio || '';
    $('pfCount').textContent = `${$('pfBio').value.length}/200`;
    buildTeams();
    paintAvatar(getPhoto());
    showVerify();
  }
  function setEditing(on) {
    editing = on;
    $('pfForm').classList.toggle('editing', on);
    ['name', 'user', 'mail', 'role', 'bio'].forEach((k) => {
      $(F[k]).readOnly = !on;
    });
    $('pfEdit').disabled = on;
    $('pfSave').disabled = !on;
    $('pfCancel').disabled = !on;
    Object.keys(F).forEach((k) => msg(k, ''));
  }

  function validate(k) {
    const v = val(k);
    if (k === 'name') return v.length >= 2 && v.length <= 60 ? '' : tr('nameReq');
    if (k === 'user') return USER_RE.test(v) ? '' : tr('userFmt');
    if (k === 'mail') return MAIL_RE.test(v) ? '' : tr('mailFmt');
    if (k === 'team') return projects.length > 1 && !v ? tr('teamReq') : '';
    return '';
  }
  async function available(kind, value) {
    try {
      return Boolean((await api.get(`/users/check?${kind}=${encodeURIComponent(value)}`)).available);
    } catch {
      return true;
    }
  }
  function live(k) {
    if (!editing) return;
    taken[k] = false;
    const err = validate(k);
    msg(k, err);
    clearTimeout(timers[k]);
    if (err || (k !== 'user' && k !== 'mail')) return;
    const v = val(k);
    if (v === (k === 'user' ? me.username : me.email)) return;
    timers[k] = setTimeout(async () => {
      const ok = await available(k === 'user' ? 'username' : 'email', v);
      if (val(k) !== v) return;
      taken[k] = !ok;
      msg(k, ok ? '' : tr(k === 'user' ? 'userTaken' : 'mailTaken'));
    }, 500);
  }

  Object.keys(F).forEach((k) => {
    ['focus', 'click', 'keydown'].forEach((ev) =>
      $(F[k]).addEventListener(ev, () => {
        if (!editing) msg(k, tr(k === 'joined' ? 'autoJoined' : 'needEdit'));
      })
    );
  });
  $('pfTeam').addEventListener('mousedown', (e) => {
    if (!editing || projects.length <= 1) {
      e.preventDefault();
      if (editing) msg('team', tr('singleTeam'), true);
    }
  });
  $('pfTeam').addEventListener('keydown', (e) => {
    if ((!editing || projects.length <= 1) && e.key !== 'Tab') e.preventDefault();
  });
  $('pfTeam').addEventListener('change', () => {
    $('pfJoined').value = joinedOf($('pfTeam').value);
    live('team');
  });
  $('pfUser').addEventListener('input', (e) => {
    const v = e.target.value.toLowerCase();
    if (v !== e.target.value) e.target.value = v;
    live('user');
  });
  $('pfMail').addEventListener('input', () => live('mail'));
  $('pfName').addEventListener('input', () => live('name'));
  $('pfBio').addEventListener('input', () => {
    $('pfCount').textContent = `${$('pfBio').value.length}/200`;
  });

  $('pfForm').onsubmit = (e) => e.preventDefault();
  $('pfEdit').onclick = () => {
    setEditing(true);
    $('pfName').focus();
  };
  $('pfCancel').onclick = () => {
    draftPhoto = undefined;
    fill();
    setEditing(false);
    toast(tr('cancelled'));
  };
  $('pfSave').onclick = async () => {
    let bad = false;
    ['name', 'user', 'mail', 'team'].forEach((k) => {
      const err = validate(k) || (taken[k] ? tr(k === 'user' ? 'userTaken' : 'mailTaken') : '');
      msg(k, err);
      if (err) bad = true;
    });
    if (bad) {
      toast(tr('fixErrors'));
      return;
    }
    const body = {};
    if (val('name') !== dispName()) body.name = val('name');
    if (val('user') !== me.username) body.username = val('user');
    if (val('mail') !== me.email) body.email = val('mail');
    if (val('role') !== (me.role || '')) body.role = val('role');
    if (val('bio') !== (me.bio || '')) body.bio = val('bio');
    if ((val('team') || null) !== (me.teamKey || null)) body.teamKey = val('team') || null;
    if (draftPhoto !== undefined) body.avatarUrl = draftPhoto;
    try {
      if (Object.keys(body).length) me = await api.patch('/me', body);
    } catch (err) {
      if (err.status === 409) msg(/username/i.test(err.message) ? 'user' : 'mail', tr(/username/i.test(err.message) ? 'userTaken' : 'mailTaken'));
      else toast(errorText(err));
      return;
    }
    if (draftPhoto !== undefined) {
      try {
        localStorage.setItem(photoKey(), draftPhoto);
      } catch {
        /* abaikan bila localStorage penuh karena sudah tersimpan di server */
      }
      draftPhoto = undefined;
    }
    setUser(me);
    fill();
    setEditing(false);
    toast(tr('saved'));
  };
  async function sendProfileOtp(triggerBtn) {
    if (triggerBtn) triggerBtn.disabled = true;
    try {
      const res = await api.post('/me/email/send-otp');
      $('pfSendOtpBtn').hidden = true;
      $('pfOtpWrap').hidden = false;
      $('pfOtpInput').focus();
      startPfCooldown(res.cooldownSeconds || 60);
      toast(tr('otpSent'));
    } catch (err) {
      toast(errorText(err));
      if (triggerBtn && triggerBtn.id === 'pfSendOtpBtn') triggerBtn.disabled = false;
      else updatePfResendBtn();
    }
  }
  $('pfSendOtpBtn').onclick = () => sendProfileOtp($('pfSendOtpBtn'));
  $('pfResendOtpBtn').onclick = () => { if (pfOtpCooldown <= 0) sendProfileOtp($('pfResendOtpBtn')); };
  $('pfOtpInput').addEventListener('input', () => {
    $('pfOtpInput').value = $('pfOtpInput').value.replace(/\D/g, '').slice(0, 6);
  });
  $('pfVerifyBtn').onclick = async () => {
    const code = $('pfOtpInput').value.replace(/\D/g, '');
    if (!/^\d{6}$/.test(code)) {
      toast(tr('otpBad'));
      $('pfOtpInput').focus();
      return;
    }
    $('pfVerifyBtn').disabled = true;
    try {
      me = await api.post('/me/email/verify', { code });
      setUser(me);
      showVerify();
      toast(tr('verified'));
    } catch (err) {
      toast(errorText(err));
    } finally {
      $('pfVerifyBtn').disabled = false;
    }
  };

  $('pfPhotoBtn').onclick = () => {
    if (!editing) {
      toast(tr('photoNeedEdit'));
      return;
    }
    $('pfFile').click();
  };
  $('pfFile').onchange = (e) => {
    const f = e.target.files[0];
    if (!f) return;
    if (!f.type.startsWith('image/') || f.size > 5 * 1024 * 1024) {
      toast(tr('photoBad'));
      return;
    }
    const url = URL.createObjectURL(f);
    const img = new Image();
    img.onload = () => {
      const s = 192;
      const m = Math.min(img.width, img.height);
      const c = document.createElement('canvas');
      c.width = s;
      c.height = s;
      c.getContext('2d').drawImage(img, (img.width - m) / 2, (img.height - m) / 2, m, m, 0, 0, s, s);
      draftPhoto = c.toDataURL('image/jpeg', 0.85);
      paintAvatar(draftPhoto);
      URL.revokeObjectURL(url);
    };
    img.onerror = () => {
      URL.revokeObjectURL(url);
      toast(tr('photoErr'));
    };
    img.src = url;
    e.target.value = '';
  };

  const allProjects = getAllProjects();
  $('pfProjects').innerHTML = `<p class="cal-empty" style="padding:12px">${esc(tr('loadingProj'))}</p>`;
  Promise.all(allProjects.map((p) => api.get(`/projects/${encodeURIComponent(p.key)}/members`).then((m) => ({ p, m })).catch(() => ({ p, m: [] })))).then((rows) => {
    projects = rows
      .map(({ p, m }) => ({ p, joinedAt: (m.find((x) => x.id === me.id) || {}).joinedAt }))
      .filter((r) => r.joinedAt !== undefined);
    $('pfProjects').innerHTML = projects.length
      ? projects
          .map(({ p }) => `<details class="pf-proj"><summary>${esc(p.name)}</summary><p>${esc(tr('code'))} <b>${esc(p.key)}</b> · <a href="board.html?key=${encodeURIComponent(p.key)}">${esc(tr('kanban'))}</a> · <a href="calendar.html?key=${encodeURIComponent(p.key)}">${esc(tr('cal'))}</a></p></details>`)
          .join('')
      : `<p class="cal-empty" style="padding:12px">${esc(tr('noProj'))}</p>`;
    buildTeams();
  });
  $('pfBell').onclick = () => go('notifications.html');
  fill();
  setEditing(false);
}

export function initSettingsPage(ctx) {
  if (!$('setList')) return;
  const { toast, go } = ctx;
  const SETTINGS_PAGES = {
    profile: 'profile.html',
    notifications: 'notifications.html',
    appearance: 'appearance.html',
    ai: 'ai-preferences.html',
    security: 'security.html',
  };
  const norm = (s) => String(s ?? '').toLowerCase();
  const rows = [...document.querySelectorAll('.set-row[data-key]')];

  rows.forEach((r) => {
    r.onclick = () => {
      const to = SETTINGS_PAGES[r.dataset.key];
      if (to) go(to);
      else toast(`${r.querySelector('b').textContent} belum tersedia.`);
    };
  });

  const search = (q) => {
    const k = norm(q).trim();
    let shown = 0;
    rows.forEach((r) => {
      const hit = !k || norm(`${r.textContent} ${r.dataset.kw}`).includes(k);
      r.hidden = !hit;
      if (hit) shown++;
    });
    $('setEmpty').hidden = shown > 0;
  };
  $('setSearch').oninput = (e) => search(e.target.value);
  $('setSearch').onkeydown = (e) => {
    if (e.key === 'Escape') {
      e.target.value = '';
      search('');
    }
  };

  const paintLang = (l) => document.querySelectorAll('#setLang button').forEach((b) => b.setAttribute('aria-pressed', String(b.dataset.lang === l)));
  let lang = 'id';
  try { lang = localStorage.getItem('doto-lang') === 'en' ? 'en' : 'id'; } catch { /* abaikan */ }
  paintLang(lang);
  $('setLang').onclick = (e) => {
    const b = e.target.closest('button[data-lang]');
    if (!b) return;
    try { localStorage.setItem('doto-lang', b.dataset.lang); } catch { /* abaikan */ }
    if (b.dataset.lang === lang) return;
    paintLang(b.dataset.lang);
    location.reload();
  };
  $('setBell').onclick = () => go('notifications.html');
}
