// Entity schemas driving the generic admin CRUD screens.

export const RELATIONS = {
  agence: {
    base: 'agence',
    idField: 'idAgence',
    label: (a) => a?.nom || `Agence #${a?.idAgence}`,
  },
  equipement: {
    base: 'eq',
    idField: 'idEquipement',
    label: (e) => e?.libelle || `Équipement #${e?.idEquipement}`,
  },
  vehicule: {
    base: 'Vehicule',
    idField: 'idVehicule',
    label: (v) => `${v?.marque || ''} ${v?.modele || ''} · ${v?.immatriculation || ''}`.trim(),
  },
  client: {
    base: 'client',
    idField: 'idClient',
    label: (c) => `${c?.prenom || ''} ${c?.nom || ''}`.trim(),
  },
  contrat: {
    base: 'contrat',
    idField: 'idContrat',
    label: (c) => `Contrat #${c?.idContrat}${c?.montantTotal != null ? ` · ${Number(c.montantTotal).toLocaleString('fr-TN')} TND` : ''}`,
  },
};

export const ENUMS = {
  categorie: ['CITADINE', 'BERLINE', 'SUV', 'UTILITAIRE'],
  statutVehicule: ['DISPONIBLE', 'LOUE', 'MAINTENANCE'],
  statutReservation: ['EN_ATTENTE', 'CONFIRMEE', 'ANNULEE', 'TERMINEE'],
  roleEmploye: ['AGENT', 'MANAGER'],
  modePaiement: ['CARTE', 'ESPECES', 'VIREMENT'],
  roleUser: ['ADMIN', 'AGENCE_ADMIN', 'CLIENT'],
};

export const ENTITIES = {
  vehicule: {
    title: 'Véhicules',
    singular: 'un véhicule',
    icon: 'car',
    base: 'Vehicule',
    idField: 'idVehicule',
    fields: [
      { name: 'immatriculation', label: 'Immatriculation', type: 'text', required: true, table: true, plate: true },
      { name: 'marque', label: 'Marque', type: 'text', required: true, table: true },
      { name: 'modele', label: 'Modèle', type: 'text', required: true, table: true },
      { name: 'categorie', label: 'Catégorie', type: 'select', options: ENUMS.categorie, required: true, table: true },
      { name: 'tarifJournalier', label: 'Tarif / jour (TND)', type: 'number', required: true, table: true, money: true },
      { name: 'statut', label: 'Statut', type: 'select', options: ENUMS.statutVehicule, required: true, table: true, pill: true },
      { name: 'agence', label: 'Agence', type: 'relation', relation: 'agence', table: true },
      { name: 'equipements', label: 'Équipements', type: 'multi', relation: 'equipement' },
    ],
  },
  reservation: {
    title: 'Réservations',
    singular: 'une réservation',
    icon: 'calendar',
    base: 'reservation',
    idField: 'idReservation',
    fields: [
      { name: 'dateDebut', label: 'Début', type: 'date', required: true, table: true },
      { name: 'dateFin', label: 'Fin', type: 'date', required: true, table: true },
      { name: 'statut', label: 'Statut', type: 'select', options: ENUMS.statutReservation, required: true, table: true, pill: true },
      { name: 'vehicule', label: 'Véhicule', type: 'relation', relation: 'vehicule', table: true },
      { name: 'client', label: 'Client', type: 'relation', relation: 'client', table: true },
      { name: 'contrat', label: 'Contrat', type: 'relation', relation: 'contrat', table: true },
    ],
  },
  contrat: {
    title: 'Contrats',
    singular: 'un contrat',
    icon: 'file',
    base: 'contrat',
    idField: 'idContrat',
    fields: [
      { name: 'dateSignature', label: 'Date de signature', type: 'date', table: true },
      { name: 'montantTotal', label: 'Montant total (TND)', type: 'number', table: true, money: true },
      { name: 'valide', label: 'Contrat validé', type: 'checkbox', table: true },
    ],
  },
  paiement: {
    title: 'Paiements',
    singular: 'un paiement',
    icon: 'card',
    base: 'paiement',
    idField: 'idPaiement',
    fields: [
      { name: 'montant', label: 'Montant (TND)', type: 'number', required: true, table: true, money: true },
      { name: 'datePaiement', label: 'Date', type: 'date', table: true },
      { name: 'modePaiement', label: 'Mode', type: 'select', options: ENUMS.modePaiement, required: true, table: true, pill: true },
      { name: 'c', label: 'Contrat', type: 'relation', relation: 'contrat', table: true },
    ],
  },
  maintenance: {
    title: 'Maintenances',
    singular: 'une maintenance',
    icon: 'wrench',
    base: 'main',
    idField: 'idMaintenance',
    fields: [
      { name: 'dateDebut', label: 'Début', type: 'date', table: true },
      { name: 'dateFin', label: 'Fin', type: 'date', table: true },
      { name: 'description', label: 'Description', type: 'text', table: true },
      { name: 'vehicule', label: 'Véhicule', type: 'relation', relation: 'vehicule', table: true },
    ],
  },
  client: {
    title: 'Clients',
    singular: 'un client',
    icon: 'users',
    base: 'client',
    idField: 'idClient',
    fields: [
      { name: 'nom', label: 'Nom', type: 'text', required: true, table: true },
      { name: 'prenom', label: 'Prénom', type: 'text', required: true, table: true },
      { name: 'email', label: 'Email', type: 'text', table: true },
      { name: 'telephone', label: 'Téléphone', type: 'text', table: true },
      { name: 'numPermis', label: 'N° permis', type: 'text', table: true },
      { name: 'dateInscription', label: 'Inscription', type: 'date', table: true },
    ],
  },
  agence: {
    title: 'Agences',
    singular: 'une agence',
    icon: 'pin',
    base: 'agence',
    idField: 'idAgence',
    fields: [
      { name: 'nom', label: 'Nom', type: 'text', required: true, table: true },
      { name: 'ville', label: 'Ville', type: 'text', required: true, table: true },
      { name: 'adresse', label: 'Adresse', type: 'text', table: true },
      { name: 'telephone', label: 'Téléphone', type: 'text', table: true },
    ],
  },
  employe: {
    title: 'Employés',
    singular: 'un employé',
    icon: 'user',
    base: 'employe',
    idField: 'idEmploye',
    fields: [
      { name: 'nom', label: 'Nom', type: 'text', required: true, table: true },
      { name: 'prenom', label: 'Prénom', type: 'text', required: true, table: true },
      { name: 'role', label: 'Rôle', type: 'select', options: ENUMS.roleEmploye, required: true, table: true, pill: true },
      { name: 'agence', label: 'Agence', type: 'relation', relation: 'agence', table: true },
    ],
  },
  equipement: {
    title: 'Équipements',
    singular: 'un équipement',
    icon: 'box',
    base: 'eq',
    idField: 'idEquipement',
    fields: [
      { name: 'libelle', label: 'Libellé', type: 'text', required: true, table: true },
    ],
  },
};

export const NAV = [
  { section: 'Pilotage', items: ['dashboard'] },
  { section: 'Flotte', items: ['vehicule', 'equipement', 'maintenance'] },
  { section: 'Location', items: ['reservation', 'contrat', 'paiement'] },
  { section: 'Tiers', items: ['client', 'agence', 'employe'] },
  { section: 'Système', items: ['users'] },
];

export const PAGES = {
  dashboard: { title: 'Dashboard', sub: "Vue d'ensemble de l'activité", icon: 'gauge' },
  users: { title: 'Utilisateurs', sub: 'Comptes et rôles de connexion', icon: 'key' },
};

export function pageMeta(key) {
  if (ENTITIES[key]) {
    return { title: ENTITIES[key].title, sub: `Gestion des ${ENTITIES[key].title.toLowerCase()}`, icon: ENTITIES[key].icon };
  }
  return PAGES[key] || PAGES.dashboard;
}
