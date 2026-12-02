// Helper bersama untuk halaman login.html dan register.html (validasi field, hold-password, Google OAuth, redirect).

export function setFieldError(input, msg, errId) {
  if (!input) return;
  input.setAttribute('aria-invalid', String(Boolean(msg)));
  const out = document.getElementById(errId);
  if (out) out.textContent = msg || '';
}

export function bindHoldPassword(input, toggleBtn) {
  if (!input || !toggleBtn) return;
  toggleBtn.setAttribute('aria-label', 'Hold to show password');
  toggleBtn.style.userSelect = 'none';
  toggleBtn.style.webkitUserSelect = 'none';
  toggleBtn.style.touchAction = 'none';
  const reveal = (on) => {
    input.type = on ? 'text' : 'password';
    toggleBtn.setAttribute('aria-pressed', String(on));
  };
  toggleBtn.addEventListener('pointerdown', (ev) => {
    ev.preventDefault();
    reveal(true);
  });
  ['pointerup', 'pointerleave', 'pointercancel', 'blur'].forEach((ev) => {
    toggleBtn.addEventListener(ev, () => reveal(false));
  });
  toggleBtn.addEventListener('keydown', (ev) => {
    if (ev.key === ' ' || ev.key === 'Enter') {
      ev.preventDefault();
      reveal(true);
    }
  });
  toggleBtn.addEventListener('keyup', (ev) => {
    if (ev.key === ' ' || ev.key === 'Enter') reveal(false);
  });
  toggleBtn.addEventListener('contextmenu', (ev) => ev.preventDefault());
}

export function redirectIfAuthenticated() {
  fetch('api/me', { credentials: 'same-origin' })
    .then((res) => {
      if (res.ok) location.replace('welcome.html');
    })
    .catch(() => {});
}

export function initGoogleAuth({ btn, wrap, statusEl, text = 'signin_with', onSuccess } = {}) {
  let googleClientId = null;
  let googleInitialized = false;
  let configLoaded = false;

  async function handleGoogleResponse(response) {
    if (!response || !response.credential) return;
    if (statusEl) statusEl.textContent = 'Memverifikasi akun Google…';
    try {
      const res = await fetch('api/auth/google', {
        method: 'POST',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ credential: response.credential }),
      });
      if (res.ok) {
        if (onSuccess) onSuccess();
        else window.dotoGo('welcome.html');
        return;
      }
      const data = await res.json().catch(() => ({}));
      throw new Error(data.error || 'Login Google gagal.');
    } catch (err) {
      if (statusEl) statusEl.textContent = err.message;
    }
  }

  function tryInit() {
    if (!googleClientId || !window.google?.accounts?.id || googleInitialized) return false;
    googleInitialized = true;
    window.google.accounts.id.initialize({
      client_id: googleClientId,
      callback: handleGoogleResponse,
      ux_mode: 'popup',
    });
    if (wrap) {
      const btnW = wrap.clientWidth > 0 ? Math.min(300, wrap.clientWidth) : 280;
      window.google.accounts.id.renderButton(wrap, {
        theme: 'outline',
        size: 'large',
        width: btnW,
        text,
        shape: 'pill',
      });
      if (btn) btn.style.display = 'none';
    }
    return true;
  }

  fetch('api/config/public', { credentials: 'same-origin' })
    .then((r) => r.json())
    .then((cfg) => {
      configLoaded = true;
      if (cfg && cfg.googleClientId) {
        googleClientId = cfg.googleClientId;
        if (!tryInit()) {
          const iv = setInterval(() => {
            if (tryInit()) clearInterval(iv);
          }, 300);
          setTimeout(() => clearInterval(iv), 8000);
        }
      }
    })
    .catch(() => {
      configLoaded = true;
    });

  if (btn) {
    btn.onclick = () => {
      if (tryInit() || googleInitialized) {
        window.google.accounts.id.prompt();
      } else if (configLoaded && !googleClientId) {
        if (statusEl) statusEl.textContent = 'Google Sign-In belum dikonfigurasi pada server (GOOGLE_CLIENT_ID kosong).';
      } else if (statusEl) {
        statusEl.textContent = 'Memuat layanan Google Sign-In… Pastikan koneksi internet & Origin Google Cloud Console aktif.';
      }
    };
  }
}
