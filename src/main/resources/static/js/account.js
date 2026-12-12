import {
  api, icon, esc, fmtMoney, fmtDate, toast, statusPill, daysBetween,
  currentUser, logout, initThemeToggles, confirmDialog,
} from './ui.js';

initThemeToggles();
document.getElementById('logout-btn').addEventListener('click', logout);

const root = document.getElementById('account-root');

async function init() {
  const user = await currentUser();
  if (!user) {
    location.href = 'login.html';
    return;
  }
  if (user.role === 'ADMIN') {
    root.innerHTML = `<div class="panel" style="align-items:flex-start">
      <h1 class="section-title">Bonjour, ${esc(user.username)}</h1>
      <p class="muted">Vous êtes connecté en tant qu'administrateur.</p>
      <a class="btn btn-accent" href="admin.html">Ouvrir le back-office ${icon('arrow-right')}</a>
    </div>`;
    return;
  }
  try {
    const reservations = await api('auth/reservations');
    render(user, reservations);
  } catch (e) {
    root.innerHTML = `<div class="panel"><p class="muted">${esc(e.message)}</p></div>`;
  }
}

function reservationCard(r) {
  const days = Math.max(1, daysBetween(r.dateDebut, r.dateFin));
  const total = r.contrat?.montantTotal ?? days * (r.vehicule?.tarifJournalier || 0);
  return `<div class="panel" style="flex-direction:row;align-items:center;gap:16px;flex-wrap:wrap">
    <div class="cat-${esc(r.vehicule?.categorie || 'BERLINE')}" style="width:64px;height:64px;border-radius:16px;display:grid;place-items:center;color:#fff;flex:none">
      ${icon('car', 'icon icon-lg')}
    </div>
    <div style="flex:1;min-width:190px">
      <div style="font-weight:700">${esc(r.vehicule?.marque || 'Véhicule')} ${esc(r.vehicule?.modele || '')}
        <span class="plate" style="margin-left:6px">${esc(r.vehicule?.immatriculation || '')}</span>
      </div>
      <div class="small muted" style="display:flex;align-items:center;gap:6px">
        ${icon('calendar', 'icon icon-sm')} ${fmtDate(r.dateDebut)} → ${fmtDate(r.dateFin)} · ${days} jour(s)
      </div>
    </div>
    ${statusPill(r.statut)}
    <div class="mono" style="font-weight:700">${fmtMoney(total)}</div>
    ${r.statut === 'EN_ATTENTE' ? `<button class="btn btn-outline btn-sm" data-cancel="${r.idReservation}">Annuler</button>` : ''}
  </div>`;
}

function render(user, reservations) {
  root.innerHTML = `
    <div class="section-head" style="margin-bottom:24px">
      <div>
        <p class="eyebrow">Mon espace</p>
        <h1 class="section-title">Bonjour, ${esc(user.username)}</h1>
        <p class="muted small" style="margin-top:6px">${reservations.length} réservation(s) au total.</p>
      </div>
      <a class="btn btn-accent" href="index.html#flotte">${icon('plus')} Nouvelle réservation</a>
    </div>
    ${reservations.length === 0
      ? `<div class="empty" style="background:var(--surface);border:1px solid var(--border);border-radius:var(--radius)">
           ${icon('car')}
           <strong>Aucune réservation pour le moment</strong>
           <span class="small">Parcourez la flotte et réservez votre première voiture.</span>
           <a class="btn btn-accent btn-sm" href="index.html#flotte">Voir la flotte</a>
         </div>`
      : `<div style="display:flex;flex-direction:column;gap:12px">${reservations.map(reservationCard).join('')}</div>`}
  `;
}

// Delegated once: the root element survives re-renders.
root.addEventListener('click', async (e) => {
  const btn = e.target.closest('[data-cancel]');
  if (!btn) return;
  const ok = await confirmDialog({
    title: 'Annuler la réservation',
    message: 'Voulez-vous vraiment annuler cette réservation ?',
    confirmLabel: 'Annuler la réservation',
    danger: true,
  });
  if (!ok) return;
  try {
    await api(`auth/reservations/${btn.dataset.cancel}/annuler`, { method: 'PUT' });
    toast('Réservation annulée.', 'success');
    init();
  } catch (err) {
    toast(err.message, 'error');
  }
});

init();
