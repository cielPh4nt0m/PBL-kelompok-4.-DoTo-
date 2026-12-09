/* Doto – section "Ringkasan Database" di dashboard (welcome.html).
   READ-ONLY: menampilkan 4 view (v_project_summary, v_user_workload,
   v_task_detail, v_task_history_detail). Tidak ada aksi edit di sini;
   kartu shortcut di kanan bawah mengarah ke halaman yang sesuai. */
import { api } from './api.js';

// [kunci camelCase dari API, label, kelas status di design.css (.s-<status> -> --c)]
const STATUSES = [
  ['idea', 'Idea', 'idea'],
  ['todo', 'Todo', 'todo'],
  ['inProgress', 'In Progress', 'in_progress'],
  ['needsReview', 'Needs Review', 'needs_review'],
  ['done', 'Done', 'done'],
];

const STATUS_LABEL = {
  idea: 'Idea', todo: 'Todo', in_progress: 'In Progress',
  needs_review: 'Needs Review', done: 'Done', archived: 'Archived',
};

const e = (s) => (window.Doto && window.Doto.esc ? window.Doto.esc(s) : String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c])));
// Teks dinamis dari user: jangan diterjemahkan oleh i18n (aturan CLAUDE.md).
const dyn = (s) => `<span data-no-i18n="1">${e(s)}</span>`;

function ago(ms) {
  const t = Number(ms);
  if (!t) return '';
  const s = Math.max(1, Math.round((Date.now() - t) / 1000));
  if (s < 60) return 'baru saja';
  const m = Math.round(s / 60);
  if (m < 60) return `${m} mnt lalu`;
  const h = Math.round(m / 60);
  if (h < 24) return `${h} jam lalu`;
  const d = Math.round(h / 24);
  if (d < 30) return `${d} hari lalu`;
  return new Date(t).toLocaleDateString('id-ID', { day: 'numeric', month: 'short', year: 'numeric' });
}

function projectCard(p) {
  const total = Math.max(1, p.idea + p.todo + p.inProgress + p.needsReview + p.done);
  const pct = Math.round((p.done / total) * 100);
  const segs = STATUSES.map(([k, label, st]) => `<i class="dv-seg s-${st}" style="flex:${p[k]}" title="${label}: ${p[k]}"></i>`).join('');
  const counts = STATUSES.map(([k, label, st]) => `<li class="s-${st}"><b>${p[k]}</b><span>${label}</span></li>`).join('');
  return `
    <a class="project-card g2 lift dv-card" href="board.html?key=${encodeURIComponent(p.key)}">
      <div class="dv-card-head">
        <span class="key">${dyn(p.key)}</span>
        <h3>${dyn(p.name)}</h3>
        <em class="dv-pct">${pct}%</em>
      </div>
      <div class="dv-stack" role="img" aria-label="Distribusi status">${segs}</div>
      <ul class="dv-counts">${counts}</ul>
      <div class="dv-meta"><span>${p.segmentCount} segment</span><span>${p.totalTasks} tugas</span><span>${p.archived} arsip</span></div>
    </a>`;
}

function workloadCard(w) {
  const rows = [
    ['idea', 'Idea', w.idea], ['todo', 'Todo', w.todo],
    ['in_progress', 'In Progress', w.inProgress], ['needs_review', 'Needs Review', w.needsReview],
  ];
  const max = Math.max(1, ...rows.map((r) => r[2]));
  return `
    <div class="g2 dv-card dv-work">
      <div class="dv-eyebrow">Beban kerja saya</div>
      <div class="dv-big"><b>${w.activeTasks}</b><span>tugas aktif</span></div>
      <div class="dv-hot ${w.highPriority ? 'on' : ''}">${w.highPriority} prioritas tinggi / urgent</div>
      <div class="dv-bars">
        ${rows.map(([k, label, n]) => `
          <div class="dv-bar"><span>${label}</span>
            <div class="track s-${k}"><div class="dv-fill" style="width:${Math.round((n / max) * 100)}%"></div></div>
            <b>${n}</b></div>`).join('')}
      </div>
    </div>`;
}

function tasksTable(tasks) {
  if (!tasks.length) return '<div class="cal-empty">Belum ada tugas di proyekmu.</div>';
  const rows = tasks.map((t) => `
    <tr>
      <td class="mono">${dyn(t.displayId)}</td>
      <td class="dv-title">${dyn(t.title)}<small>${dyn(t.projectKey)} · ${dyn(t.segmentName || '-')}</small></td>
      <td><span class="dv-badge s-${e(t.status)}">${e(STATUS_LABEL[t.status] || t.status)}</span></td>
      <td><span class="pill ${e(t.priority)}">${e(t.priority)}</span></td>
      <td class="dv-hide-sm">${t.assigneeName || t.assigneeUsername ? dyn(t.assigneeName || t.assigneeUsername) : '<em>—</em>'}</td>
      <td class="dv-hide-sm dv-time">${e(t.dueDate || ago(t.updatedAt))}</td>
    </tr>`).join('');
  return `
    <div class="dv-scroll"><table class="dv-table">
      <thead><tr><th>ID</th><th>Tugas</th><th>Status</th><th>Prioritas</th><th class="dv-hide-sm">Assignee</th><th class="dv-hide-sm">Due / Update</th></tr></thead>
      <tbody>${rows}</tbody></table></div>`;
}

function activityFeed(items) {
  if (!items.length) return '<div class="cal-empty">Belum ada aktivitas.</div>';
  return `<ol class="dv-feed">${items.map((a) => {
    const who = a.actorName || a.actorUsername || a.actor || 'Sistem';
    const channel = a.channel || a.source || 'web';
    const action = a.action || a.type || 'update';
    const detail = a.fromStatus && a.toStatus
      ? `${STATUS_LABEL[a.fromStatus] || a.fromStatus} → ${STATUS_LABEL[a.toStatus] || a.toStatus}`
      : (a.field ? `${a.field}` : '');
    return `
      <li>
        <span class="avatar">${e(String(who).charAt(0).toUpperCase())}</span>
        <div>
          <p>${dyn(who)} · ${e(action)} <b>${dyn(a.taskDisplayId || '')}</b></p>
          <small>${detail ? e(detail) + ' · ' : ''}${e(ago(a.createdAt))}</small>
        </div>
        <span class="dv-chan dv-chan-${e(channel)}">${e(channel)}</span>
      </li>`;
  }).join('')}</ol>`;
}

function shortcuts() {
  const items = [
    ['board.html', 'Kanban Board', 'Kelola tugas'],
    ['calendar.html', 'Calendar', 'Lihat tenggat'],
    ['projects.html', 'Semua Proyek', 'Daftar proyek'],
    ['ai.html', 'Asisten AI', 'Izin & aktivitas'],
  ];
  return `<div class="dv-shortcuts">${items.map(([href, title, sub]) => `
    <a class="g2 lift dv-short" href="${href}"><strong>${title}</strong><span>${sub}</span><i aria-hidden="true">↗</i></a>`).join('')}</div>`;
}

export async function renderDashboardViews(host) {
  if (!host) return;
  host.innerHTML = '<div class="dv-loading g2">Memuat ringkasan…</div>';
  let d;
  try {
    d = await api.get('/dashboard');
  } catch (err) {
    console.error(err);
    host.innerHTML = '<div class="cal-empty">Ringkasan database tidak bisa dimuat.</div>';
    return;
  }
  host.innerHTML = `
    <section class="dv" aria-label="Ringkasan database">
      <header class="dv-head">
        <h2>Ringkasan database</h2>
        <span class="chip" title="Data berasal dari view database, tidak bisa diedit di sini">Read-only</span>
      </header>

      <div class="dv-grid-top">
        ${workloadCard(d.workload)}
        <div class="dv-projects">${d.projects.length ? d.projects.map(projectCard).join('') : '<div class="cal-empty">Belum ada proyek.</div>'}</div>
      </div>

      <div class="dv-grid-bottom">
        <div class="g1 dv-panel"><h3>Tugas terbaru</h3>${tasksTable(d.tasks)}</div>
        <div class="g1 dv-panel"><h3>Aktivitas terbaru</h3>${activityFeed(d.activity)}</div>
      </div>

      ${shortcuts()}
    </section>`;
}
