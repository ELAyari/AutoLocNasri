import {
  api, icon, esc, fmtMoney, toast, openModal, initReveal, initThemeToggles,
  countUp, statusPill, daysBetween, todayISO, currentUser,
} from './ui.js';
import { mountViewer, CAR_COLORS } from './viewer3d.js';

const state = {
  vehicles: [],
  category: 'TOUTES',
  availableOnly: false,
  sort: 'default',
  user: null,
};

const CATEGORIES = ['TOUTES', 'CITADINE', 'BERLINE', 'SUV', 'UTILITAIRE'];
const CATEGORY_LABELS = {
  TOUTES: 'Toutes', CITADINE: 'Citadine', BERLINE: 'Berline', SUV: 'SUV', UTILITAIRE: 'Utilitaire',
};

async function init() {
  initThemeToggles();
  initReveal();
  document.querySelectorAll('[data-count]').forEach((el) => countUp(el, Number(el.dataset.count)));
  document.getElementById('year').textContent = new Date().getFullYear();

  state.user = await currentUser();
  updateAuthUi();
  renderChips();
  bindFilters();
  await Promise.all([loadVehicles(), loadAgencies()]);
}

function updateAuthUi() {
  const link = document.getElementById('login-link');
  if (!link || !state.user) return;
  const admin = state.user.role === 'ADMIN';
  link.textContent = admin ? 'Admin' : 'Mon compte';
  link.href = admin ? 'admin.html' : 'compte.html';
}

/* ---------------- fleet ---------------- */
async function loadVehicles() {
  const grid = document.getElementById('vehicle-grid');
  try {
    state.vehicles = await api('Vehicule/list');
    renderFleet();
  } catch (e) {
    grid.innerHTML = `<div class="empty"><strong>Impossible de charger la flotte</strong>
      <span class="small">${esc(e.message)}</span></div>`;
  }
}

function renderChips() {
  document.getElementById('category-chips').innerHTML = CATEGORIES.map((c) =>
    `<button class="chip ${state.category === c ? 'active' : ''}" data-cat="${c}">${CATEGORY_LABELS[c]}</button>`,
  ).join('');
}

function filtered() {
  let list = [...state.vehicles];
  if (state.category !== 'TOUTES') list = list.filter((v) => v.categorie === state.category);
  if (state.availableOnly) list = list.filter((v) => v.statut === 'DISPONIBLE');
  if (state.sort === 'price-asc') list.sort((a, b) => a.tarifJournalier - b.tarifJournalier);
  if (state.sort === 'price-desc') list.sort((a, b) => b.tarifJournalier - a.tarifJournalier);
  return list;
}

function vehicleCard(v) {
  const equipements = v.equipements || [];
  const chips = equipements.slice(0, 3)
    .map((e) => `<span class="eq-chip">${esc(e.libelle)}</span>`)
    .join('') + (equipements.length > 3 ? `<span class="eq-chip">+${equipements.length - 3}</span>` : '');
  return `<article class="vehicle-card reveal">
    <div class="vehicle-visual cat-${esc(v.categorie)}">
      <span class="plate">${esc(v.immatriculation)}</span>
      ${statusPill(v.statut, { onVisual: true })}
      ${icon('car', 'vehicle-glyph')}
    </div>
    <div class="vehicle-body">
      <h3 class="vehicle-title">${esc(v.marque)} <span>${esc(v.modele)}</span></h3>
      <div class="vehicle-meta">${icon('pin', 'icon icon-sm')} ${esc(v.agence?.ville || 'Agence non affectée')}
        <span class="faint">·</span> ${esc(v.categorie)}
      </div>
      <div class="vehicle-chips">${chips || '<span class="eq-chip">Aucun équipement</span>'}</div>
      <div class="vehicle-foot">
        <div class="price"><strong>${fmtMoney(v.tarifJournalier)}</strong><span class="price-unit">/ jour</span></div>
        <div class="vehicle-actions">
          <button class="btn btn-ghost btn-sm" data-view="${v.idVehicule}">${icon('cube', 'icon icon-sm')} 3D</button>
          <button class="btn btn-accent btn-sm" data-book="${v.idVehicule}">Réserver</button>
        </div>
      </div>
    </div>
  </article>`;
}

function renderFleet() {
  const list = filtered();
  document.getElementById('vehicle-grid').innerHTML = list.map(vehicleCard).join('');
  document.getElementById('fleet-empty').classList.toggle('hidden', list.length > 0);
  initReveal();
}

function bindFilters() {
  document.getElementById('category-chips').addEventListener('click', (e) => {
    const chip = e.target.closest('[data-cat]');
    if (!chip) return;
    state.category = chip.dataset.cat;
    renderChips();
    renderFleet();
  });
  document.getElementById('available-only').addEventListener('change', (e) => {
    state.availableOnly = e.target.checked;
    renderFleet();
  });
  document.getElementById('sort-select').addEventListener('change', (e) => {
    state.sort = e.target.value;
    renderFleet();
  });
  document.getElementById('vehicle-grid').addEventListener('click', (e) => {
    const view = e.target.closest('[data-view]');
    const book = e.target.closest('[data-book]');
    if (!view && !book) return;
    const id = Number(view ? view.dataset.view : book.dataset.book);
    const vehicle = state.vehicles.find((v) => v.idVehicule === id);
    if (vehicle) openVehicle(vehicle);
  });
}

/* ---------------- vehicle detail + booking ---------------- */
function bookingSection() {
  if (!state.user) {
    return `<div class="booking-form">
      <p class="small muted">Connectez-vous pour réserver ce véhicule.</p>
      <a class="btn btn-accent btn-block" href="login.html">Se connecter</a>
    </div>`;
  }
  if (!state.user.clientId) {
    return `<div class="booking-form">
      <p class="small muted">La réservation en ligne est ouverte aux comptes client. Connectez-vous avec un compte client pour réserver.</p>
    </div>`;
  }
  return `<form class="booking-form" id="booking-form">
    <div class="field-row">
      <div class="field"><label class="label" for="book-start">Début</label>
        <input class="input" type="date" id="book-start" min="${todayISO()}" value="${todayISO()}" required></div>
      <div class="field"><label class="label" for="book-end">Fin</label>
        <input class="input" type="date" id="book-end" min="${todayISO()}" required></div>
    </div>
    <div class="total-row"><span>Total estimé</span><strong id="booking-total">—</strong></div>
    <button class="btn btn-accent btn-block" type="submit">${icon('calendar')} Réserver ce véhicule</button>
  </form>`;
}

function openVehicle(v) {
  const reduced = matchMedia('(prefers-reduced-motion: reduce)').matches;
  const swatches = CAR_COLORS.map((c, i) =>
    `<button class="swatch ${i === 0 ? 'active' : ''}" style="background:${c.hex}" data-color="${c.hex}"
       title="${esc(c.name)}" aria-label="${esc(c.name)}"></button>`).join('');
  const equipements = (v.equipements || []).map((e) => `<span class="eq-chip">${esc(e.libelle)}</span>`).join('')
    || '<span class="eq-chip">Aucun équipement</span>';

  let viewer = null;
  const modal = openModal(`
    <div class="modal-head">
      <h3 class="modal-title">${esc(v.marque)} ${esc(v.modele)} ${statusPill(v.statut)}</h3>
      <button class="btn btn-ghost btn-icon" data-close aria-label="Fermer">${icon('x')}</button>
    </div>
    <div class="vehicle-detail">
      <div class="detail-viewer">
        <div class="viewer" id="vehicle-viewer">
          <div class="viewer-loading"><span class="spinner"></span> Chargement du showroom 3D…</div>
        </div>
        <div class="viewer-hint">${icon('refresh', 'icon icon-sm')} Glisser pour tourner</div>
        <div class="viewer-controls">
          <div class="swatches">${swatches}</div>
          <div style="display:flex;gap:6px">
            <button class="viewer-btn" id="viewer-rotate" aria-pressed="${reduced ? 'false' : 'true'}">
              ${icon('refresh', 'icon icon-sm')} Rotation</button>
            <button class="viewer-btn" id="viewer-reset">${icon('eye', 'icon icon-sm')} Recentrer</button>
          </div>
        </div>
      </div>
      <div class="detail-info">
        <div class="detail-title">
          <h3>${esc(v.marque)} ${esc(v.modele)}</h3>
          <div class="vehicle-meta">
            <span class="plate">${esc(v.immatriculation)}</span>
            <span>${esc(v.agence?.nom || 'Sans agence')}${v.agence?.ville ? ` · ${esc(v.agence.ville)}` : ''}</span>
          </div>
        </div>
        <div class="spec-grid">
          <div class="spec"><div class="spec-label">Catégorie</div><div class="spec-value">${esc(v.categorie)}</div></div>
          <div class="spec"><div class="spec-label">Tarif / jour</div><div class="spec-value">${fmtMoney(v.tarifJournalier)}</div></div>
          <div class="spec"><div class="spec-label">Statut</div><div class="spec-value">${statusPill(v.statut)}</div></div>
          <div class="spec"><div class="spec-label">Agence</div><div class="spec-value">${esc(v.agence?.ville || '—')}</div></div>
        </div>
        <div>
          <div class="spec-label" style="margin-bottom:6px">Équipements</div>
          <div class="vehicle-chips">${equipements}</div>
        </div>
        ${bookingSection()}
      </div>
    </div>
  `, { onClose: () => viewer?.dispose() });

  mountViewer(modal.root.querySelector('#vehicle-viewer'), {
    category: v.categorie,
    color: CAR_COLORS[0].hex,
    reducedMotion: reduced,
  }).then((mounted) => {
    viewer = mounted;
    if (!viewer) return;
    modal.root.querySelectorAll('.swatch').forEach((swatch) => swatch.addEventListener('click', () => {
      modal.root.querySelectorAll('.swatch').forEach((s) => s.classList.remove('active'));
      swatch.classList.add('active');
      viewer.setColor(swatch.dataset.color);
    }));
    const rotateBtn = modal.root.querySelector('#viewer-rotate');
    rotateBtn?.addEventListener('click', () => {
      const on = rotateBtn.getAttribute('aria-pressed') !== 'true';
      rotateBtn.setAttribute('aria-pressed', String(on));
      viewer.setAutoRotate(on);
    });
    modal.root.querySelector('#viewer-reset')?.addEventListener('click', () => viewer.reset());
  });

  const form = modal.root.querySelector('#booking-form');
  if (form) {
    const start = form.querySelector('#book-start');
    const end = form.querySelector('#book-end');
    const total = form.querySelector('#booking-total');
    const refresh = () => {
      const days = daysBetween(start.value, end.value);
      total.textContent = days > 0 ? fmtMoney(days * v.tarifJournalier) : '—';
    };
    start.addEventListener('change', refresh);
    end.addEventListener('change', refresh);
    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (!start.value || !end.value || end.value <= start.value) {
        toast('Choisissez une date de fin après la date de début.', 'error');
        return;
      }
      try {
        await api('reservation/add', {
          method: 'POST',
          body: {
            dateDebut: start.value,
            dateFin: end.value,
            statut: 'EN_ATTENTE',
            vehicule: { idVehicule: v.idVehicule },
            client: { idClient: state.user.clientId },
          },
        });
        modal.close();
        toast('Réservation envoyée ! Retrouvez-la dans votre espace.', 'success');
      } catch (err) {
        toast(err.message, 'error');
      }
    });
  }
}

/* ---------------- agencies ---------------- */
async function loadAgencies() {
  const grid = document.getElementById('agency-grid');
  try {
    const agences = await api('agence/list');
    grid.innerHTML = agences.map((a) => `<div class="agency-card reveal">
      <span class="agency-city">${esc(a.ville)}</span>
      <span class="agency-name">${esc(a.nom)}</span>
      <span class="agency-line">${icon('pin', 'icon icon-sm')} ${esc(a.adresse || '')}</span>
      <span class="agency-line">${icon('phone', 'icon icon-sm')} ${esc(a.telephone || '')}</span>
    </div>`).join('');
    initReveal();
  } catch (e) {
    grid.innerHTML = `<p class="muted small">${esc(e.message)}</p>`;
  }
}

init();
