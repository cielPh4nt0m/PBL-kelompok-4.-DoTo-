/* Doto – section "Ringkasan" di dashboard (welcome.html). READ-ONLY.
   Sumber: v_task_detail dan v_task_history_detail
   lewat GET /api/dashboard. Tidak ada aksi edit; link di kanan bawah hanya pintasan ke halaman terkait. */
import { api } from './api.js';

const STATUS_LABEL = {
  idea: 'Idea', todo: 'Todo', in_progress: 'In Progress',
  needs_review: 'Needs Review', done: 'Done', archived: 'Archived',
};
const ACTION_LABEL = {
  created: 'membuat', status_changed: 'mengubah status', updated: 'mengubah',
  commented: 'mengomentari', assigned: 'menugaskan', archived: 'mengarsipkan',
};

const e = (s) => (window.Doto && window.Doto.esc ? window.Doto.esc(s) : String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c])));
// Teks dinamis dari user: jangan diterjemahkan i18n (aturan CLAUDE.md).
const dyn = (s) => `<span data-no-i18n="1">${e(s)}</span>`;

function ago(ms) {
  const t = Number(ms);
  if (!t) return '';
  const m = Math.round((Date.now() - t) / 60000);
  if (m < 1) return 'baru saja';
  if (m < 60) return `${m} mnt`;
  const h = Math.round(m / 60);
  if (h < 24) return `${h} jam`;
  const d = Math.round(h / 24);
  if (d < 30) return `${d} hari`;
  return new Date(t).toLocaleDateString('id-ID', { day: 'numeric', month: 'short' });
}

function tasksTable(tasks) {
  if (!tasks.length) return '<p class="cal-empty">Belum ada tugas di proyekmu.</p>';
  return `
    <table class="dv-table">
      <tbody>${tasks.slice(0, 5).map((t) => `
        <tr>
          <td class="mono">${dyn(t.displayId)}</td>
          <td class="dv-title">${dyn(t.title)}</td>
          <td><span class="dv-badge s-${e(t.status)}">${e(STATUS_LABEL[t.status] || t.status)}</span></td>
          <td class="dv-time">${e(t.dueDate || '')}</td>
        </tr>`).join('')}
      </tbody>
    </table>`;
}

function activityFeed(items) {
  if (!items.length) return '<p class="cal-empty">Belum ada aktivitas.</p>';
  return `<ul class="dv-feed">${items.slice(0, 5).map((a) => {
    const who = a.agentName || a.actorName || a.actorUsername || 'Sistem';
    const act = ACTION_LABEL[a.action] || a.action || 'mengubah';
    const to = a.fieldName === 'status' && a.newValue ? ` → ${STATUS_LABEL[a.newValue] || a.newValue}` : '';
    return `<li><span>${dyn(who)} ${e(act)} <b>${dyn(a.taskDisplayId || '')}</b>${e(to)}</span><time>${e(ago(a.createdAt))}</time></li>`;
  }).join('')}</ul>`;
}

export async function renderDashboardViews(host) {
  if (!host) return;
  let d;
  try {
    d = await api.get('/dashboard');
  } catch (err) {
    console.error(err);
    host.innerHTML = '<p class="cal-empty">Ringkasan tidak bisa dimuat.</p>';
    return;
  }
  host.innerHTML = `
    <section class="dv" aria-label="Terbaru">
      <div class="dv-grid-bottom">
        <div class="g1 dv-panel"><h3>Tugas terbaru</h3>${tasksTable(d.tasks)}</div>
        <div class="g1 dv-panel"><h3>Aktivitas terbaru</h3>${activityFeed(d.activity)}</div>
      </div>

      <nav class="dv-links" aria-label="Pintasan">
        <a class="g2 lift" href="board.html">Kanban Board ↗</a>
        <a class="g2 lift" href="calendar.html">Kalender ↗</a>
        <a class="g2 lift" href="projects.html">Semua Proyek ↗</a>
      </nav>
    </section>`;
}
