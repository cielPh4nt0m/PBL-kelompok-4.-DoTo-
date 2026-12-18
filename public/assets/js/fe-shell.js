// Shell halaman sidebar (welcome.html & settings/*): terhubung ke backend PHP REST API (/api/*).
import { api, errorText } from './api.js';
import { packDescription, unpackMeta, DEFAULT_DUE_DAYS } from './meta.js';
import { permission, startNotifier } from './notify.js';
import { initSecurityPage } from './security.js';
import { renderDashboardViews } from './dashboard-views.js';
import {
  holdButton,
  initNotificationsPage,
  initAppearancePage,
  initAiPrefsPage,
  initProfilePage,
  initSettingsPage,
} from './pages/profile-settings.js';

const $ = (id) => document.getElementById(id);
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const ini = (n) => String(n ?? 'U').trim().slice(0, 2).toUpperCase();
const COLORS = ['#6fd3f7', '#b08060', '#12c4cf', '#f3b95f', '#a78bfa'];
const colorOf = (u) => COLORS[[...String(u ?? 'U')].reduce((s, c) => s + c.charCodeAt(0), 0) % COLORS.length];

const STATUS_KEYS = ['idea', 'todo', 'in_progress', 'needs_review', 'done'];
const STATUS_LABEL = { idea: 'Idea', todo: 'Todo', in_progress: 'In Progress', needs_review: 'Needs Review', done: 'Done' };

const T0 = new Date();
T0.setHours(0, 0, 0, 0);

const parseDate = (s) => {
  if (!s || !/^\d{4}-\d{2}-\d{2}$/.test(s)) return null;
  const [y, m, d] = s.split('-').map(Number);
  return new Date(y, m - 1, d);
};
const fmtDate = (d) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
const plusDays = (n) => {
  const d = new Date(T0);
  d.setDate(d.getDate() + n);
  return fmtDate(d);
};
const diffDays = (s) => Math.round((parseDate(s) - T0) / 864e5);

function unpackTask(dto, fallbackBy = 'Tim') {
  const { text, meta } = unpackMeta(dto.description);
  return {
    id: dto.displayId,
    displayId: dto.displayId,
    t: dto.title,
    d: text,
    due: dto.dueDate || null,
    to: meta.to || dto.assigneeName || dto.assigneeUsername || 'Semua tim',
    by: meta.by || fallbackBy,
    status: dto.status,
    updatedAt: dto.updatedAt || dto.createdAt || Date.now(),
  };
}

let currentUser = null;
const urlParams = new URLSearchParams(location.search);
const requestedKey = (urlParams.get('key') || '').trim().toUpperCase();
let allProjects = [];
let activeProject = null;
let defaultSegmentName = 'To Do';
let hasSegments = false;
let tasks = [];
let projectMembers = [];
let myTasks = [];

function syncBellDots() {
  const active = permission() === 'granted' && myTasks.some((t) => t.status !== 'done' && t.due && diffDays(t.due) <= 1);
  document.querySelectorAll('.bell i').forEach((dot) => {
    dot.hidden = !active;
  });
}

async function ensureProjectAndTasks() {
  const projects = await api.get('/projects');
  allProjects = projects;
  const target =
    (requestedKey && projects.find((p) => p.key.toUpperCase() === requestedKey)) ||
    projects.find((p) => p.key === 'K4') ||
    projects[0] ||
    null;

  if (!target) {
    activeProject = null;
    hasSegments = false;
    defaultSegmentName = 'To Do';
    projectMembers = [];
    tasks = [];
    document.dispatchEvent(new CustomEvent('doto:tasks-changed'));
    return;
  }

  activeProject = target;
  const pk = encodeURIComponent(activeProject.key);
  const board = await api.get(`/projects/${pk}/board?includeArchived=true`);
  hasSegments = Boolean(board.segments && board.segments.length > 0);
  defaultSegmentName = board.segments?.[0]?.segment?.name || 'To Do';

  try {
    projectMembers = await api.get(`/projects/${pk}/members`);
  } catch {
    projectMembers = [];
  }

  tasks = (board.segments || []).flatMap((s) => s.tasks || []).map((dto) => unpackTask(dto, currentUser?.username || 'Tim'));
  document.dispatchEvent(new CustomEvent('doto:tasks-changed'));
}

const targetNames = () => ['Dosen Pembina', 'Semua tim', ...projectMembers.map((m) => m.name || m.username)];

async function loadMine() {
  const all = await api.get('/tasks/search?includeArchived=true');
  const keys = [currentUser?.username, currentUser?.name].filter(Boolean).map((x) => String(x).toLowerCase());
  myTasks = all
    .map((d) => ({ ...unpackTask(d), projectId: d.projectId }))
    .filter((t) => keys.includes(String(t.to).toLowerCase()));
  syncBellDots();
}

const DotoTasks = {
  loadMine,
  mine: () => myTasks,
  list: () => tasks,
  add: async (o) => {
    if (!activeProject) throw new Error('Buat proyek terlebih dahulu di halaman Projects.');
    const pk = encodeURIComponent(activeProject.key);
    if (!hasSegments) {
      await api.post(`/projects/${pk}/segments`, { name: defaultSegmentName });
      hasSegments = true;
    }
    await api.post(`/projects/${pk}/tasks`, {
      segmentName: defaultSegmentName,
      title: o.t,
      description: packDescription(o.d || '', { to: o.to || 'Semua tim', by: o.by || currentUser?.username || 'Tim' }),
      dueDate: o.due || plusDays(DEFAULT_DUE_DAYS),
      status: 'todo',
      priority: 'medium',
      tags: ['mandatory'],
    });
    await ensureProjectAndTasks();
  },
};

window.DotoTasks = DotoTasks;

function buildSidebar() {
  return `<aside class="side">
    <div class="logo">
      <svg viewBox="0 0 40 40" aria-hidden="true"><defs><linearGradient id="lg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#4fe3f0"/><stop offset=".55" stop-color="#3a8be6"/><stop offset="1" stop-color="#6a3fa8"/></linearGradient></defs><rect x="2" y="2" width="36" height="36" rx="11" fill="url(#lg)"/><path d="M14 10h7a10 10 0 0 1 0 20h-7z" fill="#0f1e3d" opacity=".85"/><path d="M18 15l7 5-7 5z" fill="#fff"/></svg>
      <div class="lbl"><b>Doto</b><small>Manajemen Tugas Tim &amp; Agen AI</small></div>
    </div>

    <button class="user" id="userBtn" aria-expanded="false" aria-controls="menu" title="Akun">
      <span class="av" id="avMain">UP</span>
      <span class="who lbl"><b id="nmMain">User Pengguna</b><small id="emMain"></small></span>
      <svg class="chev hide-c" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 15l6-6 6 6"/></svg>
    </button>

    <nav aria-label="Menu utama">
      <button class="item" data-nav="dashboard" title="Dashboard Proyek"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg><span class="lbl">Dashboard Proyek</span></button>
      <button class="item" data-nav="tugas" title="Daftar Tugas (Projects)"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M9 6h12M9 12h12M9 18h12"/><circle cx="4.5" cy="6" r="1" fill="currentColor"/><circle cx="4.5" cy="12" r="1" fill="currentColor"/><circle cx="4.5" cy="18" r="1" fill="currentColor"/></svg><span class="lbl">Daftar Tugas</span></button>
      <button class="item" data-nav="tim" title="Tokens &amp; Integrasi"><svg viewBox="0 0 24 24" fill="currentColor"><circle cx="9" cy="8" r="4"/><path d="M1 21c0-4.4 3.6-7 8-7s8 2.6 8 7z"/><circle cx="17" cy="8.5" r="3" opacity=".7"/><path d="M18 14.2c3 .4 5 2.3 5 5.8h-4.5c0-2.4-.3-4.2-.5-5.8z" opacity=".7"/></svg><span class="lbl">API Tokens</span></button>
      <button class="item" data-nav="ai" title="Agen AI"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M11 2h2v3h-2z"/><circle cx="12" cy="2.5" r="1.5"/><path d="M5 6h14a3 3 0 0 1 3 3v9a3 3 0 0 1-3 3H5a3 3 0 0 1-3-3V9a3 3 0 0 1 3-3z"/><circle cx="8.5" cy="12" r="2" fill="#fff"/><circle cx="15.5" cy="12" r="2" fill="#fff"/><rect x="8" y="16" width="8" height="2" rx="1" fill="#fff"/></svg><span class="lbl">Agen AI</span></button>
    </nav>

    <section class="projects hide-c" aria-label="Projects" id="sidebarProjects">
      <div class="projects-head">
        <h2>Projects</h2>
        <button class="add" id="addBtn" aria-label="Kelola proyek" title="Kelola proyek"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg><span>Proyek</span></button>
      </div>
      <div id="projectListNav">
        <div class="prow">
          <button class="proj" id="p4" aria-expanded="false" aria-controls="p4sub"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg><span id="activeProjName">Memuat…</span></button>
        </div>
        <ul class="psub sublist" id="p4sub" hidden>
          <li><button class="subi" data-sub="calendar">Calendar</button></li>
          <li><button class="subi" data-sub="board">Kanban Board</button></li>
          <li><button class="subi" data-sub="ai">Asisten AI</button></li>
        </ul>
      </div>
      <div id="otherProjectsNav"></div>
    </section>

    <div class="foot">
      <button class="item" id="settingsBtn" title="Settings"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z"/></svg><span class="lbl">Settings</span></button>
      <button class="item" id="collapse" aria-label="Collapse sidebar" title="Collapse"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 6l-6 6 6 6"/></svg><span class="lbl" id="collapseLbl">Collapse</span></button>
    </div>

    <div class="menu" id="menu" hidden role="menu"></div>
  </aside>`;
}

const MODAL = `<div class="scrim" id="scrim" hidden>
  <form class="modal glass" id="taskForm" novalidate role="dialog" aria-modal="true" aria-labelledby="mt">
    <h3 id="mt">Tambah tugas</h3>
    <p class="sub2">Proyek: <span id="modalProjName">—</span>. Tersimpan langsung di database Doto.</p>
    <div class="field"><label for="tt">Judul tugas</label><input id="tt" aria-describedby="ett"><p class="error" id="ett"></p></div>
    <div class="field"><label for="td">Deskripsi</label><textarea id="td"></textarea></div>
    <div class="row2">
      <div class="field"><label for="tdue">Tenggat</label><input id="tdue" type="date"></div>
      <div class="field"><label for="ttg">Target</label><select id="ttg"></select></div>
    </div>
    <div class="mact"><button type="button" class="wb" id="cancel">Batal</button><button type="submit" class="wb pri" id="taskSubmitBtn">Tambah tugas</button></div>
  </form>
</div>
<div class="toast" id="toast" role="status"></div>`;

async function init() {
  const root = $('app');
  if (!root) return;

  try {
    currentUser = await api.get('/me');
    startNotifier(currentUser);
  } catch (err) {
    if (err?.status === 401) {
      location.replace('login.html');
      return;
    }
    throw err;
  }

  root.insertAdjacentHTML('afterbegin', buildSidebar());
  document.body.insertAdjacentHTML('beforeend', MODAL);
  syncBellDots();

  const COL = 'doto_collapsed';
  const ROUTES = {
    dashboard: 'welcome.html',
    tugas: 'projects.html',
    tim: 'tokens.html',
    ai: 'ai.html',
  };

  const read = (k, d) => {
    try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; }
  };
  const write = (k, v) => {
    try { localStorage.setItem(k, JSON.stringify(v)); } catch {}
  };

  let tt;
  function toast(msg) {
    const t = $('toast');
    if (!t) return;
    t.textContent = msg;
    t.classList.add('on');
    clearTimeout(tt);
    tt = setTimeout(() => t.classList.remove('on'), 2600);
  }

  function renderAccount() {
    if (!currentUser) return;
    const uname = currentUser.username || 'User';
    const uemail = currentUser.email || '';
    let photo = currentUser.avatarUrl || '';
    if (!photo) {
      try { photo = localStorage.getItem(`doto-photo:${currentUser.id}`) || ''; } catch { /* abaikan */ }
    }
    $('avMain').textContent = photo ? '' : ini(uname);
    $('avMain').style.background = photo ? `center / cover url(${photo})` : colorOf(uname);
    $('nmMain').textContent = uname;
    $('emMain').textContent = uemail;

    $('menu').innerHTML =
      `<div class="acc"><span class="av" style="background:${colorOf(uname)}">${esc(ini(uname))}</span><span class="who"><b>${esc(uname)}</b><small>${esc(uemail)}</small></span><button class="chip btnx" data-act="logout">Logout</button></div>` +
      `<div class="sep"></div>
       <button class="mi" data-act="projects"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm5 11h-4v4h-2v-4H7v-2h4V7h2v4h4z"/></svg>Buka Semua Proyek (Kanban)</button>
       <button class="mi" data-act="logoutAll"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/></svg>Logout dari sesi ini</button>`;
    const miniAv = $('menu').querySelector('.av');
    if (miniAv && photo) {
      miniAv.textContent = '';
      miniAv.style.background = `center / cover url(${photo})`;
    }
  }

  const menu = $('menu');
  const ub = $('userBtn');
  const setMenu = (on) => {
    menu.hidden = !on;
    ub.setAttribute('aria-expanded', String(on));
  };
  ub.onclick = (e) => {
    e.stopPropagation();
    setMenu(menu.hidden);
  };
  document.addEventListener('click', (e) => {
    if (!menu.hidden && !menu.contains(e.target)) setMenu(false);
  });
  menu.addEventListener('click', async (e) => {
    const b = e.target.closest('[data-act]');
    if (!b) return;
    const act = b.dataset.act;
    if (act === 'logout' || act === 'logoutAll') {
      await api.post('/auth/logout');
      window.dotoGo('login.html');
    } else if (act === 'projects') {
      window.dotoGo('projects.html');
    }
  });

  function setCollapsed(c) {
    root.classList.toggle('collapsed', c);
    write(COL, c);
    setMenu(false);
    $('collapse').setAttribute('aria-label', c ? 'Expand sidebar' : 'Collapse sidebar');
    $('collapse').title = c ? 'Expand' : 'Collapse';
    $('collapseLbl').textContent = 'Collapse';
  }
  $('collapse').onclick = () => setCollapsed(!root.classList.contains('collapsed'));
  $('settingsBtn').onclick = () => { if (!/settings\.html$/i.test(location.pathname)) window.dotoGo('settings.html'); };
  setCollapsed(read(COL, innerWidth < 760));

  document.querySelectorAll('[data-nav]').forEach((b) => {
    b.onclick = () => {
      const to = ROUTES[b.dataset.nav];
      if (to) window.dotoGo(to);
      else toast(`${b.title} belum tersedia.`);
    };
  });

  $('p4').onclick = () => {
    if (!activeProject) {
      window.dotoGo('projects.html');
      return;
    }
    const o = $('p4').getAttribute('aria-expanded') === 'true';
    $('p4').setAttribute('aria-expanded', String(!o));
    $('p4sub').hidden = o;
  };

  const pageName = location.pathname.split('/').pop() || '';
  const activeSub = pageName === 'calendar.html' ? 'calendar' : pageName === 'board.html' ? 'board' : pageName === 'ai.html' ? 'ai' : '';
  if (activeSub) {
    document.querySelectorAll('[data-sub]').forEach((b) => b.classList.toggle('on', b.dataset.sub === activeSub));
    $('p4').setAttribute('aria-expanded', 'true');
    $('p4sub').hidden = false;
  }

  const scrim = $('scrim');
  const tf = $('taskForm');
  const openM = () => {
    if (!activeProject) {
      toast('Buat proyek terlebih dahulu di halaman Projects.');
      window.dotoGo('projects.html');
      return;
    }
    if ($('modalProjName')) $('modalProjName').textContent = activeProject.name;
    scrim.hidden = false;
    if (!$('tdue').value) $('tdue').value = plusDays(DEFAULT_DUE_DAYS);
    $('tt').focus();
  };
  const closeM = () => {
    scrim.hidden = true;
    tf.reset();
    $('ett').textContent = '';
    $('tt').removeAttribute('aria-invalid');
    $('addBtn').focus();
  };
  $('addBtn').onclick = () => window.dotoGo('projects.html');
  $('cancel').onclick = closeM;
  scrim.addEventListener('mousedown', (e) => {
    if (e.target === scrim) closeM();
  });
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      if (!scrim.hidden) closeM();
      else setMenu(false);
    }
  });
  const fillTargets = () => {
    $('ttg').innerHTML = targetNames().map((n) => `<option>${esc(n)}</option>`).join('');
  };
  fillTargets();

  tf.onsubmit = async (e) => {
    e.preventDefault();
    const title = $('tt').value.trim();
    if (!title) {
      $('tt').setAttribute('aria-invalid', 'true');
      $('ett').textContent = 'Isi judul tugas.';
      $('tt').focus();
      return;
    }
    const submitBtn = $('taskSubmitBtn');
    submitBtn.disabled = true;
    try {
      await DotoTasks.add({
        t: title,
        d: $('td').value.trim(),
        due: $('tdue').value,
        to: $('ttg').value,
        by: currentUser?.username || 'Tim',
      });
      closeM();
      toast(`Tugas ditambahkan ke ${activeProject.name}.`);
    } catch (err) {
      $('ett').textContent = errorText(err);
    } finally {
      submitBtn.disabled = false;
    }
  };

  const logo = document.querySelector('.logo');
  logo.setAttribute('role', 'link');
  logo.tabIndex = 0;
  logo.title = 'Ke halaman Welcome';
  logo.onclick = () => window.dotoGo(ROUTES.dashboard);
  logo.onkeydown = (e) => {
    if (e.key === 'Enter') logo.onclick();
  };

  document.querySelectorAll('[data-sub]').forEach((b) => {
    b.onclick = () => {
      const sub = b.dataset.sub;
      if (sub === 'ai') {
        window.dotoGo('ai.html');
        return;
      }
      if (!activeProject) {
        toast('Buat proyek terlebih dahulu di halaman Projects.');
        window.dotoGo('projects.html');
        return;
      }
      if (sub === 'calendar') window.dotoGo(`calendar.html?key=${encodeURIComponent(activeProject.key)}`);
      else if (sub === 'board') window.dotoGo(`board.html?key=${encodeURIComponent(activeProject.key)}`);
    };
  });

  window.Doto = { $, read, write, esc, colorOf, toast, me: () => currentUser?.username || 'Users' };
  renderAccount();
  document.addEventListener('doto:user-changed', renderAccount);

  await ensureProjectAndTasks();
  fillTargets();

  if ($('activeProjName')) $('activeProjName').textContent = activeProject ? activeProject.name : 'Belum ada proyek';
  const otherNav = $('otherProjectsNav');
  if (otherNav) {
    const others = activeProject ? allProjects.filter((p) => p.key !== activeProject.key) : [];
    otherNav.innerHTML = others
      .map(
        (p) =>
          `<div class="prow"><button class="proj" data-proj-key="${esc(p.key)}"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg>${esc(p.name)}</button></div>`
      )
      .join('');
    otherNav.querySelectorAll('[data-proj-key]').forEach((b) => {
      b.onclick = () => {
        const k = b.dataset.projKey;
        window.dotoGo(`welcome.html?key=${encodeURIComponent(k)}`);
      };
    });
  }

  const ctx = {
    api,
    toast,
    esc,
    colorOf,
    holdButton,
    getUser: () => currentUser,
    setUser: (u) => {
      currentUser = { ...currentUser, ...u };
      document.dispatchEvent(new CustomEvent('doto:user-changed'));
    },
    getAllProjects: () => allProjects,
    go: (url) => window.dotoGo(url),
    storage: localStorage,
  };

  initWelcomePage();
  initSettingsPage(ctx);
  initProfilePage(ctx);
  initNotificationsPage(ctx);
  initAppearancePage(ctx);
  initAiPrefsPage(ctx);
  initSecurityPage(ctx);
}

function initWelcomePage() {
  if (!$('hello')) return;
  const { me, esc } = window.Doto;
  const greet = () => {
    $('hello').textContent = me();
  };
  greet();
  document.addEventListener('doto:user-changed', greet);
  $('bell').onclick = () => window.dotoGo('notifications.html');

  const dash = $('welcomeDash');
  if (!dash) return;

  function renderDash() {
    if (!activeProject) {
      dash.innerHTML = `
        <div class="project-grid" style="margin-top:24px">
          <a class="project-card g2 lift" href="projects.html">
            <span class="key">NEW</span>
            <h3>Belum ada proyek. Buat proyek pertama →</h3>
            <p>Kelola seluruh proyek tim dan pengaturan token API →</p>
          </a>
          <a class="project-card g2 lift" href="ai.html">
            <span class="key">AI</span>
            <h3>Asisten Agen AI</h3>
            <p>Buat task, ubah status/prioritas, dan ringkas board dengan persetujuan →</p>
          </a>
        </div>
      `;
      return;
    }
    const mine = DotoTasks.mine();
    const c = { idea: 0, todo: 0, in_progress: 0, needs_review: 0, done: 0 };
    mine.forEach((t) => {
      if (c[t.status] !== undefined) c[t.status]++;
    });
    const total = mine.length;
    const pct = total ? Math.round((c.done / total) * 100) : 0;
    const k = encodeURIComponent(activeProject.key);
    const per = allProjects
      .map((p) => {
        const ts = mine.filter((t) => t.projectId === p.id);
        return { p, n: ts.length, d: ts.filter((t) => t.status === 'done').length };
      })
      .filter((x) => x.n > 0);
    dash.innerHTML = `
      <section class="stats five" style="margin-top:24px">
        ${STATUS_KEYS.map((s) => `<div class="stat s-${s}"><b>${c[s]}</b><span>${STATUS_LABEL[s]}</span></div>`).join('')}
      </section>
      <div class="prog"><div class="track"><div class="fill" style="width:${pct}%"></div></div><span>${pct}% selesai · ${c.done} dari ${total} tugas untukmu</span></div>
      <section class="mine" aria-label="Progress per proyek">
        <h3>Progress per proyek</h3>
        ${per.length ? per.map(({ p, n, d }) => `<a class="mine-row" href="board.html?key=${encodeURIComponent(p.key)}"><span class="mine-name">${esc(p.name)}</span><span class="mine-bar"><i style="width:${Math.round((d / n) * 100)}%"></i></span><span class="mine-num">${d}/${n}</span></a>`).join('') : '<p class="cal-empty">Belum ada tugas yang ditujukan untukmu.</p>'}
      </section>
      <div class="project-grid" style="margin-top:18px">
        <a class="project-card g2 lift" href="calendar.html?key=${k}">
          <span class="key">${esc(activeProject.key)}</span>
          <h3>${esc(activeProject.name)} — Calendar</h3>
          <p>Lihat tenggat tugas di kalender, jadwal terdekat, dan filter anggota tim →</p>
        </a>
        <a class="project-card g2 lift" href="board.html?key=${k}">
          <span class="key">${esc(activeProject.key)}</span>
          <h3>${esc(activeProject.name)} — Kanban Board</h3>
          <p>Kelola kolom segment, kartu tugas, dan riwayat aktivitas →</p>
        </a>
        <a class="project-card g2 lift" href="ai.html">
          <span class="key">AI</span>
          <h3>Asisten Agen AI</h3>
          <p>Buat task, ubah status/prioritas, dan ringkas board dengan persetujuan →</p>
        </a>
        <a class="project-card g2 lift" href="projects.html">
          <span class="key">ALL</span>
          <h3>Semua Proyek (${allProjects.length})</h3>
          <p>Kelola seluruh proyek tim dan pengaturan token API →</p>
        </a>
      </div>
      <div id="dashViews"></div>
    `;
    renderDashboardViews(document.getElementById('dashViews'));
  }
  const refresh = async () => {
    try {
      await DotoTasks.loadMine();
    } catch (err) {
      console.error(err);
    }
    renderDash();
  };
  refresh();
  document.addEventListener('doto:tasks-changed', refresh);
}

init().catch((err) => {
  console.error(err);
});
