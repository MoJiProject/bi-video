const PAGE_BACKGROUND_MODE_KEY = 'pageBackgroundEnabled';
const LEGACY_BACKGROUND_MODE_KEY = 'backgroundModel';
const PAGE_BACKGROUND_PATHS = ['/account', '/message', '/dynamic', '/dynamicDetail', '/video'];

export function getPageBackgroundEnabled() {
  const stored = localStorage.getItem(PAGE_BACKGROUND_MODE_KEY);
  if (stored !== null) return stored === '1';

  const legacy = localStorage.getItem(LEGACY_BACKGROUND_MODE_KEY);
  if (legacy === null) return false;

  const enabled = legacy === '1';
  localStorage.setItem(PAGE_BACKGROUND_MODE_KEY, enabled ? '1' : '0');
  localStorage.removeItem(LEGACY_BACKGROUND_MODE_KEY);
  return enabled;
}

export function applyPageBackground(userInformation) {
  const backgroundUrl = userInformation?.pageBackgroundAddress || userInformation?.pageBackgroundUrl;
  const path = window.location.pathname.replace(/\/+$/, '') || '/';
  const supportedPage = PAGE_BACKGROUND_PATHS.some(page => path === page || path.startsWith(`${page}/`));
  const visible = supportedPage && Boolean(backgroundUrl);
  const enabled = visible && getPageBackgroundEnabled();
  const root = document.documentElement;

  root.classList.toggle('page-background-visible', visible);
  root.classList.toggle('page-background-enabled', enabled);
  if (!visible) {
    root.style.removeProperty('--page-background-image');
    return;
  }

  const escapedUrl = backgroundUrl.replace(/["\\\n\r]/g, character => `\\${character}`);
  root.style.setProperty('--page-background-image', `url("${escapedUrl}")`);
}

export function setPageBackgroundEnabled(enabled, userInformation) {
  localStorage.setItem(PAGE_BACKGROUND_MODE_KEY, enabled ? '1' : '0');
  applyPageBackground(userInformation);
}
