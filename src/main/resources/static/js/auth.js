import { api, apiUrl, toast, initThemeToggles } from './ui.js';

initThemeToggles();

const params = new URLSearchParams(location.search);
if (params.has('error')) {
  toast('Identifiants invalides. Réessayez.', 'error');
}

// The native login form needs the CSRF token in a hidden field.
fetch(apiUrl('auth/csrf'), { credentials: 'same-origin' })
  .then((res) => res.json())
  .then((token) => { document.getElementById('login-csrf').value = token.token; })
  .catch(() => toast('Impossible de préparer le formulaire de connexion.', 'error'));

// Tabs
document.querySelectorAll('.auth-tab').forEach((tab) => tab.addEventListener('click', () => {
  document.querySelectorAll('.auth-tab').forEach((t) => {
    t.classList.toggle('active', t === tab);
    t.setAttribute('aria-selected', String(t === tab));
  });
  const isLogin = tab.dataset.tab === 'login';
  document.getElementById('login-form').classList.toggle('hidden', !isLogin);
  document.getElementById('register-form').classList.toggle('hidden', isLogin);
}));

const value = (id) => document.getElementById(id).value.trim();

// Registration
document.getElementById('register-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const body = {
    nom: value('reg-nom'),
    prenom: value('reg-prenom'),
    email: value('reg-email'),
    telephone: value('reg-tel'),
    numPermis: value('reg-permis'),
    username: value('reg-username'),
    password: document.getElementById('reg-password').value,
  };
  try {
    await api('auth/register', { method: 'POST', body });
    toast('Compte créé ! Connectez-vous maintenant.', 'success');
    document.querySelector('[data-tab="login"]').click();
    document.getElementById('username').value = body.username;
    document.getElementById('password').focus();
  } catch (err) {
    toast(err.message, 'error');
  }
});
