import {
  api, icon, esc, fmtMoney, fmtDate, fmtNumber, toast, openModal, confirmDialog,
  statusPill, initThemeToggles, logout, currentUser, daysBetween, todayISO,
} from '../ui.js';
import { ENTITIES, RELATIONS, NAV, ENUMS, pageMeta } from './schemas.js';

const state = {
  user: null,
  page: 'dashboard',
  cache: {},
  relations: {},
  entitySearch: '',
};

const content = document.getElementById('admin-content');
const pageTitle = document.getElementById('page-title');
const pageSub = document.getElementById('page-sub');
const primaryAction = document.getElementById('primary-action');
const sidebar = document.getElementById('sidebar');
const scrim = document.getElementById('drawer-scrim');

const isAgencyAdmin = () => state.user?.role === 'AGENCE_ADMIN';
const myAgenceId = () => state.user?.agenceId || 0;
const AGENCY_PAGES = ['dashboard', 'vehicule', 'reservation'];

/* ================= init ================= */
async function init() {
  initThemeToggles();
  document.querySelectorAll('[data-icon]').forEach((el) => { el.innerHTML = icon(el.dataset.icon); });

  state.user = await currentUser();
  if (!state.user || !['ADMIN', 'AGENCE_ADMIN'].includes(state.user.role)) {
    location.href = 'login.html';
    return;
  }
  renderUserChip();
  bindShell();
  window.addEventListener('hashchange', route);
  route();
}

function renderUserChip() {
  const username = state.user?.username || 'admin';
  document.getElementById('user-chip').innerHTML = `
    <span class="avatar">${esc(username.slice(0, 2).toUpperCase())}</span>
    <span class="user-chip-info">
      <span class="user-chip-name">${esc(username)}</span>
      <span class="user-chip-role">${isAgencyAdmin() ? `Admin agence · ${esc(state.user.agenceNom || '')}` : 'Administrateur'}</span>
    </span>`;
}

function bindShell() {
  document.getElementById('admin-nav').addEventListener('click', (e) => {
    const btn = e.target.closest('[data-nav]');
    if (btn) location.hash = `#/${btn.dataset.nav}`;
  });
  document.getElementById('menu-btn').addEventListener('click', () => {
    sidebar.classList.add('open');
    scrim.classList.add('open');
  });
  const closeDrawer = () => {
    sidebar.classList.remove('open');
    scrim.classList.remove('open');
  };
  document.getElementById('drawer-close').addEventListener('click', closeDrawer);
  scrim.addEventListener('click', closeDrawer);
  document.getElementById('logout-btn').addEventListener('click', logout);
  document.getElementById('global-search').addEventListener('input', (e) => {
    if (!ENTITIES[state.page]) return;
    const query = e.target.value.toLowerCase();
    content.querySelectorAll('tbody tr[data-row]').forEach((row) => {
      row.classList.toggle('hidden', Boolean(query) && !row.dataset.search.includes(query));
    });
  });
  content.addEventListener('click', (e) => {
    const link = e.target.closest('[data-nav-link]');
    if (link) location.hash = `#/${link.dataset.navLink}`;
  });
}

/* ================= router ================= */
function route() {
  const requested = location.hash.replace(/^#\/?/, '') || 'dashboard';
  const page = isAgencyAdmin() && !AGENCY_PAGES.includes(requested) ? 'dashboard' : requested;
  state.page = page;
  state.entitySearch = '';
  sidebar.classList.remove('open');
  scrim.classList.remove('open');
  renderNav();
  updateTopbar();

  if (page === 'dashboard') renderDashboard();
  else if (page === 'users') renderUsers();
  else if (ENTITIES[page]) renderEntity(page);
  else renderDashboard();
}

function renderNav() {
  const groups = NAV.map((group) => ({
    ...group,
    items: isAgencyAdmin() ? group.items.filter((key) => AGENCY_PAGES.includes(key)) : group.items,
  })).filter((group) => group.items.length > 0);
  document.getElementById('admin-nav').innerHTML = groups.map((group) => `
    <div class="nav-section">${group.section}</div>
    ${group.items.map((key) => {
      const meta = pageMeta(key);
      return `<button class="nav-item ${state.page === key ? 'active' : ''}" data-nav="${key}">
        ${icon(meta.icon, 'icon icon-sm')} ${meta.title}
      </button>`;
    }).join('')}
  `).join('');
}

function updateTopbar() {
  const meta = pageMeta(state.page);
  pageTitle.textContent = meta.title;
  pageSub.textContent = meta.sub;
  const isEntity = Boolean(ENTITIES[state.page]);
  primaryAction.classList.toggle('hidden', !isEntity);
  primaryAction.innerHTML = `${icon('plus', 'icon icon-sm')} Ajouter`;
  primaryAction.onclick = () => ENTITIES[state.page] && openForm(state.page);
  document.querySelector('.topbar-actions .search-box')?.classList.toggle('hidden', !isEntity);
}

const errorPanel = (message) => `<div class="panel"><div class="empty">
  ${icon('alert')}
  <strong>Une erreur est survenue</strong>
  <span class="small">${esc(message)}</span>
</div></div>`;

/* ================= dashboard ================= */
async function renderDashboard() {
  content.innerHTML = `
    <div class="kpi-grid">${Array(4).fill('<div class="skeleton" style="height:118px"></div>').join('')}</div>
    <div class="skeleton" style="height:320px"></div>`;
  try {
    const agency = isAgencyAdmin();
    let vehicules; let reservations; let clients = []; let paiements = [];
    if (agency) {
      [vehicules, reservations] = await Promise.all([api('Vehicule/list'), api('reservation/list')]);
      vehicules = vehicules.filter((v) => v.agence?.idAgence === myAgenceId());
    } else {
      [vehicules, reservations, clients, paiements] = await Promise.all([
        api('Vehicule/list'), api('reservation/list'), api('client/list'), api('paiement/list'),
      ]);
    }
    Object.assign(state.cache, { vehicule: vehicules, reservation: reservations, client: clients, paiement: paiements });

    const disponibles = vehicules.filter((v) => v.statut === 'DISPONIBLE').length;
    const actives = reservations.filter((r) => ['EN_ATTENTE', 'CONFIRMEE'].includes(r.statut)).length;
    const revenus = paiements.reduce((sum, p) => sum + Number(p.montant || 0), 0);
    const months = revenueByMonth(
      agency ? reservations.map((r) => ({ datePaiement: r.dateDebut, montant: 1 })) : paiements, 6);

    const catCount = {};
    vehicules.forEach((v) => { catCount[v.categorie] = (catCount[v.categorie] || 0) + 1; });
    const maxCat = Math.max(...Object.values(catCount), 1);
    const bars = Object.entries(catCount).sort((a, b) => b[1] - a[1]).map(([cat, count]) => `
      <div class="bar-row">
        <span>${esc(cat)}</span>
        <div class="bar-track"><div class="bar-fill" style="width:${(count / maxCat) * 100}%"></div></div>
        <span class="bar-value">${count}</span>
      </div>`).join('') || '<p class="muted small">Aucun véhicule.</p>';

    const feed = [...reservations].sort((a, b) => b.idReservation - a.idReservation).slice(0, 5).map((r) => `
      <div class="feed-item">
        <span class="avatar" style="background:var(--surface-3);color:var(--fg)">${esc((r.client?.prenom || '?').slice(0, 1))}${esc((r.client?.nom || '').slice(0, 1))}</span>
        <div class="feed-main">
          <div class="feed-title">${esc(r.client?.prenom || 'Client')} ${esc(r.client?.nom || '')} · ${esc(r.vehicule?.marque || '')} ${esc(r.vehicule?.modele || '')}</div>
          <div class="feed-meta">${fmtDate(r.dateDebut)} → ${fmtDate(r.dateFin)}</div>
        </div>
        ${statusPill(r.statut)}
      </div>`).join('') || '<p class="muted small">Aucune réservation.</p>';

    content.innerHTML = `
      <div class="kpi-grid">
        ${kpi('Flotte totale', fmtNumber(vehicules.length), 'véhicules enregistrés', 'car')}
        ${kpi('Disponibles', fmtNumber(disponibles), 'prêts à louer', 'check')}
        ${kpi('Réservations actives', fmtNumber(actives), 'en attente ou confirmées', 'calendar')}
        ${agency
          ? kpi('Réservations totales', fmtNumber(reservations.length), esc(state.user.agenceNom || 'votre agence'), 'calendar')
          : kpi('Revenus encaissés', fmtMoney(revenus), `${paiements.length} paiement(s)`, 'card')}
      </div>

      <div class="bento">
        <div class="panel">
          <div class="panel-head">
            <h3 class="panel-title">${icon('card', 'icon icon-sm')} ${agency ? 'Réservations des 6 derniers mois' : 'Revenus des 6 derniers mois'}</h3>
            <span class="pill pill-info">TND</span>
          </div>
          ${sparkline(months.map((m) => m.total))}
          <div class="sparkline-labels">${months.map((m) => `<span>${m.label}</span>`).join('')}</div>
        </div>
        <div class="panel">
          <div class="panel-head"><h3 class="panel-title">${icon('car', 'icon icon-sm')} Flotte par catégorie</h3></div>
          <div class="bars">${bars}</div>
        </div>
      </div>

      <div class="bento">
        <div class="panel">
          <div class="panel-head">
            <h3 class="panel-title">${icon('calendar', 'icon icon-sm')} Dernières réservations</h3>
            <button class="btn btn-ghost btn-sm" data-nav-link="reservation">Tout voir ${icon('arrow-right', 'icon icon-sm')}</button>
          </div>
          <div class="feed">${feed}</div>
        </div>
        <div class="panel">
          <div class="panel-head"><h3 class="panel-title">${icon('zap', 'icon icon-sm')} Actions rapides</h3></div>
          <div style="display:flex;flex-direction:column;gap:8px">
            <button class="btn btn-outline" data-nav-link="vehicule">${icon('plus', 'icon icon-sm')} Ajouter un véhicule</button>
            <button class="btn btn-outline" data-nav-link="reservation">${icon('calendar', 'icon icon-sm')} Gérer les réservations</button>
            ${agency ? '' : `<button class="btn btn-outline" data-nav-link="paiement">${icon('card', 'icon icon-sm')} Voir les paiements</button>
            <button class="btn btn-outline" data-nav-link="users">${icon('key', 'icon icon-sm')} Gérer les utilisateurs</button>`}
          </div>
        </div>
      </div>`;
  } catch (e) {
    content.innerHTML = errorPanel(e.message);
  }
}

const kpi = (label, value, foot, iconName) => `<div class="kpi">
  <div class="kpi-label">${icon(iconName, 'icon icon-sm')} ${label}</div>
  <div class="kpi-value">${value}</div>
  <div class="kpi-foot">${foot}</div>
</div>`;

function revenueByMonth(paiements, count) {
  const now = new Date();
  const months = [];
  for (let i = count - 1; i >= 0; i -= 1) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1);
    months.push({
      key: `${d.getFullYear()}-${d.getMonth()}`,
      label: d.toLocaleDateString('fr-FR', { month: 'short' }),
      total: 0,
    });
  }
  paiements.forEach((p) => {
    if (!p.datePaiement) return;
    const d = new Date(p.datePaiement);
    const month = months.find((m) => m.key === `${d.getFullYear()}-${d.getMonth()}`);
    if (month) month.total += Number(p.montant || 0);
  });
  return months;
}

function sparkline(values, { width = 560, height = 140 } = {}) {
  if (!values.length) return '';
  const max = Math.max(...values, 1);
  const stepX = width / Math.max(values.length - 1, 1);
  const pad = 14;
  const points = values.map((v, i) => [
    i * stepX,
    height - pad - (v / max) * (height - pad * 2),
  ]);
  const line = points.map(([x, y]) => `${x.toFixed(1)},${y.toFixed(1)}`).join(' ');
  const area = `0,${height} ${line} ${width},${height}`;
  const last = points[points.length - 1];
  return `<svg class="sparkline" viewBox="0 0 ${width} ${height}" preserveAspectRatio="none" aria-hidden="true">
    <defs>
      <linearGradient id="spark-gradient" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#dc2626" stop-opacity=".30"/>
        <stop offset="100%" stop-color="#dc2626" stop-opacity="0"/>
      </linearGradient>
    </defs>
    <polygon points="${area}" fill="url(#spark-gradient)"/>
    <polyline class="line" points="${line}" vector-effect="non-scaling-stroke"/>
    <circle class="dot" cx="${last[0]}" cy="${last[1]}" r="4" vector-effect="non-scaling-stroke"/>
  </svg>`;
}

/* ================= generic entity view ================= */
async function renderEntity(key) {
  content.innerHTML = `<div class="panel"><div class="skeleton" style="height:300px"></div></div>`;
  try {
    if (!state.cache[key]) state.cache[key] = await api(`${ENTITIES[key].base}/list`);
    renderEntityTable(key);
  } catch (e) {
    content.innerHTML = errorPanel(e.message);
  }
}

function cell(field, item) {
  const value = item[field.name];
  if (field.type === 'multi') return `<span class="muted small">${(value || []).length} élément(s)</span>`;
  if (field.type === 'relation') {
    return value ? esc(RELATIONS[field.relation].label(value)) : '<span class="faint">—</span>';
  }
  if (value == null || value === '') return '<span class="faint">—</span>';
  if (field.pill) return statusPill(value);
  if (field.money) return `<span class="mono">${fmtMoney(value)}</span>`;
  if (field.plate) return `<span class="plate">${esc(value)}</span>`;
  if (field.type === 'date') return fmtDate(value);
  if (field.type === 'checkbox') return value ? 'Oui' : 'Non';
  return esc(value);
}

function visibleItems(key) {
  const items = state.cache[key] || [];
  if (!isAgencyAdmin()) return items;
  if (key === 'vehicule') return items.filter((v) => v.agence?.idAgence === myAgenceId());
  if (key === 'reservation') return items.filter((r) => r.vehicule?.agence?.idAgence === myAgenceId());
  return items;
}

function renderEntityTable(key) {
  const schema = ENTITIES[key];
  const items = visibleItems(key);
  const cols = schema.fields.filter((f) => f.table);

  content.innerHTML = `<div class="panel">
    <div class="panel-head">
      <div>
        <h2 class="panel-title">${icon(schema.icon, 'icon icon-sm')} ${schema.title}</h2>
        <p class="panel-sub">${items.length} enregistrement(s)</p>
      </div>
      <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
        <div class="search-box">${icon('search', 'icon icon-sm')}
          <input id="entity-filter" placeholder="Filtrer..." value="${esc(state.entitySearch)}">
        </div>
        <button class="btn btn-accent btn-sm" id="entity-add">${icon('plus', 'icon icon-sm')} Ajouter</button>
      </div>
    </div>
    <div class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>#</th>
            ${cols.map((c) => `<th>${esc(c.label)}</th>`).join('')}
            <th style="text-align:right">Actions</th>
          </tr>
        </thead>
        <tbody>
          ${items.map((item) => `<tr data-row data-search="${esc(JSON.stringify(item).toLowerCase())}">
            <td class="mono small muted">${item[schema.idField]}</td>
            ${cols.map((c) => `<td>${cell(c, item)}</td>`).join('')}
            <td><div class="row-actions">
              ${rowActions(key, item)}
              <button class="btn btn-ghost btn-icon btn-sm" data-edit="${item[schema.idField]}" aria-label="Modifier">${icon('edit', 'icon icon-sm')}</button>
              <button class="btn btn-ghost btn-icon btn-sm" data-delete="${item[schema.idField]}" aria-label="Supprimer">${icon('trash', 'icon icon-sm')}</button>
            </div></td>
          </tr>`).join('') || `<tr><td colspan="${cols.length + 2}"><div class="empty">${icon('box')} Aucun enregistrement</div></td></tr>`}
        </tbody>
      </table>
    </div>
  </div>`;

  bindEntityEvents(key);
}

function rowActions(key, item) {
  if (key === 'reservation' && item.statut === 'EN_ATTENTE') {
    return `<button class="btn btn-ghost btn-sm" data-action="confirm" data-id="${item.idReservation}">${icon('check', 'icon icon-sm')} Confirmer</button>`;
  }
  if (key === 'reservation' && item.statut === 'CONFIRMEE' && !item.contrat) {
    return `<button class="btn btn-ghost btn-sm" data-action="contract" data-id="${item.idReservation}">${icon('file', 'icon icon-sm')} Contrat</button>`;
  }
  if (key === 'contrat') {
    return `<button class="btn btn-ghost btn-sm" data-action="pay" data-id="${item.idContrat}">${icon('card', 'icon icon-sm')} Encaisser</button>`;
  }
  return '';
}

function bindEntityEvents(key) {
  const schema = ENTITIES[key];

  document.getElementById('entity-filter')?.addEventListener('input', (e) => {
    state.entitySearch = e.target.value;
    const query = e.target.value.toLowerCase();
    content.querySelectorAll('tbody tr[data-row]').forEach((row) => {
      row.classList.toggle('hidden', Boolean(query) && !row.dataset.search.includes(query));
    });
  });

  document.getElementById('entity-add')?.addEventListener('click', () => openForm(key));

  content.querySelectorAll('[data-edit]').forEach((btn) => btn.addEventListener('click', () => {
    const item = (state.cache[key] || []).find((i) => String(i[schema.idField]) === btn.dataset.edit);
    if (item) openForm(key, item);
  }));

  content.querySelectorAll('[data-delete]').forEach((btn) => btn.addEventListener('click', async () => {
    const item = (state.cache[key] || []).find((i) => String(i[schema.idField]) === btn.dataset.delete);
    if (!item) return;
    const ok = await confirmDialog({
      title: `Supprimer ${schema.singular}`,
      message: 'Cette action est définitive. Continuer ?',
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!ok) return;
    try {
      await api(`${schema.base}/delete/${item[schema.idField]}`, { method: 'DELETE' });
      delete state.cache[key];
      state.relations = {};
      toast('Enregistrement supprimé.', 'success');
      renderEntity(key);
    } catch (e) {
      toast(e.message, 'error');
    }
  }));

  content.querySelectorAll('[data-action]').forEach((btn) => btn.addEventListener('click', () => {
    runRowAction(key, btn.dataset.action, btn.dataset.id);
  }));
}

async function runRowAction(key, action, id) {
  const item = (state.cache[key] || []).find((i) => String(i[ENTITIES[key].idField]) === String(id));
  if (!item) return;
  if (action === 'confirm') {
    try {
      await api('reservation/update', { method: 'PUT', body: { ...item, statut: 'CONFIRMEE' } });
      delete state.cache.reservation;
      toast('Réservation confirmée.', 'success');
      renderEntity('reservation');
    } catch (e) {
      toast(e.message, 'error');
    }
  } else if (action === 'contract') {
    openContractFlow(item);
  } else if (action === 'pay') {
    openPaymentFlow(item);
  }
}

/* ================= forms ================= */
async function loadRelation(key) {
  if (!state.relations[key]) {
    try {
      state.relations[key] = await api(`${RELATIONS[key].base}/list`);
    } catch {
      state.relations[key] = [];
    }
  }
  return state.relations[key];
}

function fieldInput(field, item) {
  const value = item?.[field.name];
  const id = `f-${field.name}`;
  const full = field.type === 'multi' || field.type === 'textarea' ? ' field-full' : '';

  if (field.type === 'checkbox') {
    return `<div class="field${full}">
      <label class="check"><input type="checkbox" id="${id}" ${value ? 'checked' : ''}> ${esc(field.label)}</label>
    </div>`;
  }

  let control;
  switch (field.type) {
    case 'select':
      control = `<select class="select" id="${id}">
        ${field.required ? '' : '<option value="">— Aucun —</option>'}
        ${field.options.map((o) => `<option value="${o}" ${value === o ? 'selected' : ''}>${o}</option>`).join('')}
      </select>`;
      break;
    case 'relation': {
      const rel = RELATIONS[field.relation];
      let list = state.relations[field.relation] || [];
      if (isAgencyAdmin() && field.name === 'vehicule') {
        list = list.filter((v) => v.agence?.idAgence === myAgenceId());
      }
      const current = value?.[rel.idField] ?? '';
      control = `<select class="select" id="${id}">
        <option value="">— Aucun —</option>
        ${list.map((o) => `<option value="${o[rel.idField]}" ${String(current) === String(o[rel.idField]) ? 'selected' : ''}>${esc(rel.label(o))}</option>`).join('')}
      </select>`;
      break;
    }
    case 'multi': {
      const rel = RELATIONS[field.relation];
      const list = state.relations[field.relation] || [];
      const current = new Set((value || []).map((v) => String(v[rel.idField])));
      control = `<div class="chips" id="${id}">
        ${list.map((o) => {
          const oid = o[rel.idField];
          const active = current.has(String(oid));
          return `<label class="chip ${active ? 'active' : ''}" style="cursor:pointer">
            <input type="checkbox" value="${oid}" ${active ? 'checked' : ''} style="display:none">${esc(rel.label(o))}
          </label>`;
        }).join('') || '<span class="muted small">Aucun élément disponible.</span>'}
      </div>`;
      break;
    }
    case 'textarea':
      control = `<textarea class="textarea" id="${id}">${esc(value ?? '')}</textarea>`;
      break;
    case 'number':
      control = `<input class="input" type="number" step="0.01" id="${id}" value="${value ?? ''}" ${field.required ? 'required' : ''}>`;
      break;
    case 'date':
      control = `<input class="input" type="date" id="${id}" value="${value ?? ''}" ${field.required ? 'required' : ''}>`;
      break;
    default:
      control = `<input class="input" type="text" id="${id}" value="${esc(value ?? '')}" ${field.required ? 'required' : ''}>`;
  }

  return `<div class="field${full}">
    <label class="label" for="${id}">${esc(field.label)}${field.required ? ' *' : ''}</label>
    ${control}
  </div>`;
}

async function openForm(key, item = null) {
  const schema = ENTITIES[key];
  const relationKeys = [...new Set(schema.fields.filter((f) => f.relation).map((f) => f.relation))];
  try {
    await Promise.all(relationKeys.map(loadRelation));
  } catch (e) {
    toast(e.message, 'error');
    return;
  }

  const modal = openModal(`
    <div class="modal-head">
      <h3 class="modal-title">${icon(schema.icon, 'icon icon-sm')} ${item ? 'Modifier' : 'Ajouter'} ${schema.singular}</h3>
      <button class="btn btn-ghost btn-icon" data-close aria-label="Fermer">${icon('x')}</button>
    </div>
    <form id="entity-form">
      <div class="modal-body">
        <div class="form-grid">${schema.fields.map((f) => fieldInput(f, item)).join('')}</div>
      </div>
      <div class="modal-foot">
        <button type="button" class="btn btn-outline" data-close>Annuler</button>
        <button type="submit" class="btn btn-accent">${item ? 'Enregistrer' : 'Créer'}</button>
      </div>
    </form>`, { size: 'modal-sm' });

  modal.root.querySelectorAll('.chips .chip input').forEach((input) => {
    input.addEventListener('change', () => input.closest('.chip').classList.toggle('active', input.checked));
  });

  if (isAgencyAdmin() && key === 'vehicule') {
    const agenceSelect = modal.root.querySelector('#f-agence');
    if (agenceSelect) {
      agenceSelect.value = String(myAgenceId());
      agenceSelect.disabled = true;
    }
  }

  modal.root.querySelector('#entity-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const values = collectForm(schema, modal.root);
    const payload = item ? { ...item, ...values } : values;
    try {
      await api(`${schema.base}/${item ? 'update' : 'add'}`, {
        method: item ? 'PUT' : 'POST',
        body: payload,
      });
      modal.close();
      delete state.cache[key];
      state.relations = {};
      toast(`${schema.singular.charAt(0).toUpperCase() + schema.singular.slice(1)} ${item ? 'mis à jour' : 'créé'}.`, 'success');
      renderEntity(key);
    } catch (err) {
      toast(err.message, 'error');
    }
  });
}

function collectForm(schema, root) {
  const values = {};
  schema.fields.forEach((field) => {
    const el = root.querySelector(`#f-${field.name}`);
    if (!el) return;
    switch (field.type) {
      case 'relation':
        values[field.name] = el.value ? { [RELATIONS[field.relation].idField]: Number(el.value) } : null;
        break;
      case 'multi':
        values[field.name] = [...el.querySelectorAll('input:checked')]
          .map((input) => ({ [RELATIONS[field.relation].idField]: Number(input.value) }));
        break;
      case 'checkbox':
        values[field.name] = el.checked;
        break;
      case 'number':
        values[field.name] = el.value === '' ? null : Number(el.value);
        break;
      default:
        values[field.name] = el.value === '' ? null : el.value;
    }
  });
  return values;
}

/* ================= reservation workflow ================= */
function openContractFlow(reservation) {
  const days = Math.max(1, daysBetween(reservation.dateDebut, reservation.dateFin));
  const suggested = days * Number(reservation.vehicule?.tarifJournalier || 0);

  const modal = openModal(`
    <div class="modal-head">
      <h3 class="modal-title">${icon('file', 'icon icon-sm')} Générer le contrat</h3>
      <button class="btn btn-ghost btn-icon" data-close aria-label="Fermer">${icon('x')}</button>
    </div>
    <form id="contract-form">
      <div class="modal-body">
        <p class="small muted" style="margin-bottom:16px">
          Réservation #${reservation.idReservation} · ${esc(reservation.client?.prenom || '')} ${esc(reservation.client?.nom || '')}
          · ${esc(reservation.vehicule?.marque || '')} ${esc(reservation.vehicule?.modele || '')}
          · ${days} jour(s)
        </p>
        <div class="form-grid">
          <div class="field"><label class="label" for="c-date">Date de signature</label>
            <input class="input" type="date" id="c-date" value="${todayISO()}" required></div>
          <div class="field"><label class="label" for="c-montant">Montant total (TND)</label>
            <input class="input" type="number" step="0.01" id="c-montant" value="${suggested.toFixed(2)}" required></div>
        </div>
      </div>
      <div class="modal-foot">
        <button type="button" class="btn btn-outline" data-close>Annuler</button>
        <button type="submit" class="btn btn-accent">Créer le contrat</button>
      </div>
    </form>`, { size: 'modal-sm' });

  modal.root.querySelector('#contract-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      const contrat = await api('contrat/add', {
        method: 'POST',
        body: {
          dateSignature: modal.root.querySelector('#c-date').value,
          montantTotal: Number(modal.root.querySelector('#c-montant').value),
          valide: true,
        },
      });
      await api('reservation/update', {
        method: 'PUT',
        body: { ...reservation, contrat: { idContrat: contrat.idContrat } },
      });
      modal.close();
      delete state.cache.reservation;
      delete state.cache.contrat;
      state.relations = {};
      toast('Contrat créé et rattaché à la réservation.', 'success');
      renderEntity('reservation');
    } catch (err) {
      toast(err.message, 'error');
    }
  });
}

function openPaymentFlow(contrat) {
  const modal = openModal(`
    <div class="modal-head">
      <h3 class="modal-title">${icon('card', 'icon icon-sm')} Encaisser le contrat #${contrat.idContrat}</h3>
      <button class="btn btn-ghost btn-icon" data-close aria-label="Fermer">${icon('x')}</button>
    </div>
    <form id="payment-form">
      <div class="modal-body">
        <div class="form-grid">
          <div class="field"><label class="label" for="p-montant">Montant (TND)</label>
            <input class="input" type="number" step="0.01" id="p-montant" value="${Number(contrat.montantTotal || 0).toFixed(2)}" required></div>
          <div class="field"><label class="label" for="p-date">Date du paiement</label>
            <input class="input" type="date" id="p-date" value="${todayISO()}" required></div>
          <div class="field field-full"><label class="label" for="p-mode">Mode de paiement</label>
            <select class="select" id="p-mode">${ENUMS.modePaiement.map((m) => `<option value="${m}">${m}</option>`).join('')}</select></div>
        </div>
      </div>
      <div class="modal-foot">
        <button type="button" class="btn btn-outline" data-close>Annuler</button>
        <button type="submit" class="btn btn-accent">Enregistrer le paiement</button>
      </div>
    </form>`, { size: 'modal-sm' });

  modal.root.querySelector('#payment-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      await api('paiement/add', {
        method: 'POST',
        body: {
          montant: Number(modal.root.querySelector('#p-montant').value),
          datePaiement: modal.root.querySelector('#p-date').value,
          modePaiement: modal.root.querySelector('#p-mode').value,
          c: { idContrat: contrat.idContrat },
        },
      });
      modal.close();
      delete state.cache.paiement;
      toast('Paiement enregistré.', 'success');
      renderEntity('contrat');
    } catch (err) {
      toast(err.message, 'error');
    }
  });
}

/* ================= users ================= */
async function renderUsers() {
  content.innerHTML = `<div class="panel"><div class="skeleton" style="height:260px"></div></div>`;
  try {
    const users = await api('admin/users');
    content.innerHTML = `<div class="panel">
      <div class="panel-head">
        <div><h2 class="panel-title">${icon('key', 'icon icon-sm')} Utilisateurs</h2>
        <p class="panel-sub">${users.length} compte(s)</p></div>
        <button class="btn btn-accent btn-sm" id="user-add">${icon('plus', 'icon icon-sm')} Ajouter</button>
      </div>
      <div class="table-wrap">
        <table class="table" style="min-width:520px">
          <thead><tr><th>#</th><th>Identifiant</th><th>Rôle</th><th>Client lié</th><th>Agence</th><th style="text-align:right">Actions</th></tr></thead>
          <tbody>
            ${users.map((u) => `<tr>
              <td class="mono small muted">${u.id}</td>
              <td><strong>${esc(u.username)}</strong></td>
              <td>${statusPill(u.role)}</td>
              <td>${u.clientId ? `<span class="mono small">Client #${u.clientId}</span>` : '<span class="faint">—</span>'}</td>
              <td>${u.agenceId ? `<span class="mono small">Agence #${u.agenceId}</span>` : '<span class="faint">—</span>'}</td>
              <td><div class="row-actions">
                <button class="btn btn-ghost btn-icon btn-sm" data-user-edit="${u.id}" data-username="${esc(u.username)}" data-role="${u.role}" data-agence="${u.agenceId || ''}" aria-label="Modifier">${icon('edit', 'icon icon-sm')}</button>
                <button class="btn btn-ghost btn-icon btn-sm" data-user-delete="${u.id}" aria-label="Supprimer">${icon('trash', 'icon icon-sm')}</button>
              </div></td>
            </tr>`).join('')}
          </tbody>
        </table>
      </div>
    </div>`;

    document.getElementById('user-add').addEventListener('click', () => openUserForm());
    content.querySelectorAll('[data-user-edit]').forEach((btn) => btn.addEventListener('click', () => openUserForm({
      id: btn.dataset.userEdit, username: btn.dataset.username, role: btn.dataset.role, agenceId: btn.dataset.agence,
    })));
    content.querySelectorAll('[data-user-delete]').forEach((btn) => btn.addEventListener('click', async () => {
      const ok = await confirmDialog({
        title: 'Supprimer cet utilisateur',
        message: 'Ce compte ne pourra plus se connecter. Continuer ?',
        confirmLabel: 'Supprimer',
        danger: true,
      });
      if (!ok) return;
      try {
        await api(`admin/users/${btn.dataset.userDelete}`, { method: 'DELETE' });
        toast('Utilisateur supprimé.', 'success');
        renderUsers();
      } catch (e) {
        toast(e.message, 'error');
      }
    }));
  } catch (e) {
    content.innerHTML = errorPanel(e.message);
  }
}

async function openUserForm(user = null) {
  let agences = [];
  try { agences = await api('agence/list'); } catch { agences = []; }
  const modal = openModal(`
    <div class="modal-head">
      <h3 class="modal-title">${icon('key', 'icon icon-sm')} ${user ? 'Modifier' : 'Ajouter'} un utilisateur</h3>
      <button class="btn btn-ghost btn-icon" data-close aria-label="Fermer">${icon('x')}</button>
    </div>
    <form id="user-form">
      <div class="modal-body">
        <div class="form-grid">
          <div class="field"><label class="label" for="u-username">Identifiant</label>
            <input class="input" id="u-username" value="${esc(user?.username || '')}" ${user ? 'disabled' : 'required'}></div>
          <div class="field"><label class="label" for="u-role">Rôle</label>
            <select class="select" id="u-role">${ENUMS.roleUser.map((r) => `<option value="${r}" ${user?.role === r ? 'selected' : ''}>${r}</option>`).join('')}</select></div>
          <div class="field"><label class="label" for="u-agence">Agence (admin agence)</label>
            <select class="select" id="u-agence"><option value="">— Aucune —</option>
            ${agences.map((a) => `<option value="${a.idAgence}" ${String(user?.agenceId || '') === String(a.idAgence) ? 'selected' : ''}>${esc(a.nom)}</option>`).join('')}</select></div>
          <div class="field field-full"><label class="label" for="u-password">Mot de passe ${user ? '(laisser vide pour ne pas changer)' : ''}</label>
            <input class="input" type="password" id="u-password" ${user ? '' : 'required minlength="6"'}></div>
        </div>
      </div>
      <div class="modal-foot">
        <button type="button" class="btn btn-outline" data-close>Annuler</button>
        <button type="submit" class="btn btn-accent">${user ? 'Enregistrer' : 'Créer'}</button>
      </div>
    </form>`, { size: 'modal-sm' });

  modal.root.querySelector('#user-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const agenceVal = modal.root.querySelector('#u-agence')?.value || '';
    const body = {
      username: modal.root.querySelector('#u-username').value.trim(),
      role: modal.root.querySelector('#u-role').value,
      password: modal.root.querySelector('#u-password').value,
      agenceId: agenceVal ? Number(agenceVal) : null,
    };
    try {
      await api(user ? `admin/users/${user.id}` : 'admin/users', {
        method: user ? 'PUT' : 'POST',
        body,
      });
      modal.close();
      toast(`Utilisateur ${user ? 'mis à jour' : 'créé'}.`, 'success');
      renderUsers();
    } catch (err) {
      toast(err.message, 'error');
    }
  });
}

init();
