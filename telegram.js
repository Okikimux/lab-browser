(() => {
  const tg = window.Telegram && window.Telegram.WebApp;
  if (!tg) return;

  document.body.classList.add('telegram-mini-app');

  const root = document.documentElement;
  const systemTheme = () => (localStorage.getItem('lab_theme') || 'system') === 'system';

  function applyTelegramTheme() {
    const p = tg.themeParams || {};
    const dark = tg.colorScheme === 'dark';
    if (systemTheme()) {
      document.body.dataset.theme = dark ? 'dark' : 'light';
      const values = {
        '--page': p.bg_color,
        '--surface': p.bg_color,
        '--chrome': p.secondary_bg_color || p.section_bg_color,
        '--text': p.text_color,
        '--muted': p.hint_color,
        '--line': p.section_separator_color || p.hint_color,
        '--hover': p.secondary_bg_color,
        '--accent': p.link_color || p.button_color
      };
      Object.entries(values).forEach(([key, value]) => {
        if (value) root.style.setProperty(key, value);
      });
    }
    const header = p.header_bg_color || p.bg_color;
    if (header && typeof tg.setHeaderColor === 'function') tg.setHeaderColor(header);
    if (p.bg_color && typeof tg.setBackgroundColor === 'function') tg.setBackgroundColor(p.bg_color);
  }

  function syncBackButton(viewName) {
    if (!tg.BackButton) return;
    if (viewName && viewName !== 'home') {
      tg.BackButton.show();
    } else if (typeof tg.BackButton.hide === 'function') {
      tg.BackButton.hide();
    }
  }

  const originalShowView = window.showView;
  if (typeof originalShowView === 'function') {
    window.showView = function (name) {
      originalShowView(name);
      syncBackButton(name);
    };
  }

  if (tg.BackButton && typeof tg.BackButton.onClick === 'function') {
    tg.BackButton.onClick(() => {
      const activeView = document.querySelector('.view.active');
      const viewName = activeView ? activeView.id.replace(/View$/, '') : 'home';
      if (viewName === 'web' && typeof window.current === 'function') {
        const tab = window.current();
        if (tab && tab.stack && tab.stack.length && typeof window.goBack === 'function') {
          window.goBack();
          return;
        }
        if (tab && tab.url && typeof window.home === 'function') {
          window.home();
          return;
        }
      }
      if (typeof window.home === 'function') window.home();
      else if (typeof window.showView === 'function') window.showView('home');
    });
  }

  if (typeof window.openExternal === 'function' && typeof tg.openLink === 'function') {
    const originalOpenExternal = window.openExternal;
    window.openExternal = function (url) {
      const tab = typeof window.current === 'function' ? window.current() : null;
      const target = url || (tab && tab.url);
      if (target) tg.openLink(target);
      else originalOpenExternal();
    };
  }

  tg.onEvent && tg.onEvent('themeChanged', applyTelegramTheme);
  tg.onEvent && tg.onEvent('viewportChanged', () => {
    root.style.setProperty('--lab-telegram-viewport-height', (tg.viewportStableHeight || tg.viewportHeight || 0) + 'px');
  });

  applyTelegramTheme();
  syncBackButton('home');
  if (typeof tg.expand === 'function') tg.expand();
  if (typeof tg.ready === 'function') tg.ready();
})();
