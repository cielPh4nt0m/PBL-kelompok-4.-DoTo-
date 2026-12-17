import { api, errorText } from '../api.js';
import { h } from '../dom.js';
import { initLayout, showPageError } from '../layout.js';

const content = document.getElementById('content');
let currentUser = null;

function cancelProjectBtn(p) {
  const btn = h('button', {
    class: 'project-cancel-btn',
    type: 'button',
    title: `Batalkan / hapus proyek ${p.name}`,
    'aria-label': `Batalkan proyek ${p.name}`,
    onclick: async (e) => {
      e.preventDefault();
      e.stopPropagation();
      if (!window.confirm(`Batalkan / hapus proyek "${p.name}" (${p.key}) beserta seluruh tugasnya?`)) return;
      btn.disabled = true;
      try {
        await api.del(`/projects/${encodeURIComponent(p.key)}`);
        await render();
      } catch (ex) {
        btn.disabled = false;
        window.alert(errorText(ex));
      }
    },
  }, '×');
  return btn;
}

function projectCard(p) {
  const isOwner = currentUser && p.createdBy === currentUser.id;
  const children = [
    h('a', { class: 'project-card-link', href: `board.html?key=${encodeURIComponent(p.key)}` },
      h('span', { class: 'key' }, p.key),
      h('h3', {}, p.name),
      h('p', {}, 'Open board →')),
  ];
  if (isOwner) children.push(cancelProjectBtn(p));
  return h('div', { class: 'project-card g2 project-card-wrap' }, ...children);
}

function projectRow(p) {
  const isOwner = currentUser && p.createdBy === currentUser.id;
  const children = [
    h('a', { class: 'project-row-link', href: `board.html?key=${encodeURIComponent(p.key)}` },
      h('span', { class: 'key' }, p.key),
      h('b', {}, p.name),
      h('span', { class: 'go' }, 'Open board →')),
  ];
  if (isOwner) children.push(cancelProjectBtn(p));
  return h('div', { class: 'project-row' }, ...children);
}

async function render(me) {
  if (me) currentUser = me;
  const projects = await api.get('/projects');

  const keyInput = h('input', { placeholder: 'KEY (e.g. WEB)', maxlength: 10, 'aria-label': 'Project key',
    oninput: (e) => { e.target.value = e.target.value.toUpperCase(); } });
  const nameInput = h('input', { placeholder: 'Project name', 'aria-label': 'Project name' });
  const err = h('p', { class: 'form-error', role: 'alert' });
  const submit = h('button', { class: 'btn btn-primary', type: 'submit' }, 'Create project');

  const form = h('form', {
    class: 'field-list', novalidate: true,
    onsubmit: async (e) => {
      e.preventDefault();
      err.textContent = '';
      const key = keyInput.value.trim().toUpperCase();
      const name = nameInput.value.trim();
      if (!/^[A-Z][A-Z0-9]{1,9}$/.test(key)) {
        err.textContent = 'Key must be 2–10 characters, start with a letter, letters/numbers only.';
        return keyInput.focus();
      }
      if (!name) { err.textContent = 'Enter a project name.'; return nameInput.focus(); }
      submit.disabled = true;
      try {
        await api.post('/projects', { key, name });
        await render();
      } catch (ex) {
        err.textContent = errorText(ex);
        submit.disabled = false;
      }
    },
  },
  h('div', {}, h('label', {}, 'Key'), keyInput),
  h('div', {}, h('label', {}, 'Name'), nameInput),
  submit, err);

  content.replaceChildren(
    h('div', { class: 'page-head' },
      h('div', {},
        h('p', { class: 'eyebrow' }, 'Workspace'),
        h('h1', {}, 'Projects'),
        h('p', { class: 'sub' }, `${projects.length} project${projects.length === 1 ? '' : 's'} — pick one to open its board.`))),
    h('div', { class: 'layout-2' },
      h('section', { class: 'panel g1' },
        h('h2', {}, 'All projects'),
        projects.length
          ? (window.DotoPrefs && window.DotoPrefs.get().taskView === 'list'
            ? h('div', { class: 'project-list' }, projects.map(projectRow))
            : h('div', { class: 'project-grid' }, projects.map(projectCard)))
          : h('p', { class: 'empty' }, 'No projects yet. Create the first one →')),
      h('aside', { class: 'panel g1' }, h('h2', {}, 'New project'), form)));
}

initLayout('projects').then(render).catch((e) => showPageError(content, e));
