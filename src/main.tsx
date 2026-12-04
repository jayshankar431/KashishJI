import { createRoot } from 'react-dom/client';
import App from './App.tsx';
import { SiteContentProvider } from './siteContent';
import './index.css';
import { registerSW } from 'virtual:pwa-register';
import { detectAndApplyPerfTier } from './utils/perfTier';

// Detect hardware/motion performance tier once at startup (`data-perf="low"|"high"`)
detectAndApplyPerfTier();

// Register service worker on Web/PWA browsers ONLY.
// Inside the Android APK WebView, LocalBundleAssetInterceptor serves bundled `assets/www/` directly
// so skipping SW registration ensures APK updates never serve stale cached JS/AdminPanel chunks.
const isInsideAndroidWebView =
  typeof window !== 'undefined' &&
  ((window as any).isNativeApp === true || !!(window as any).AndroidApp);

if (isInsideAndroidWebView || import.meta.env.DEV) {
  if (typeof navigator !== 'undefined' && 'serviceWorker' in navigator) {
    navigator.serviceWorker
      .getRegistrations()
      .then((regs) => Promise.all(regs.map((r) => r.unregister())))
      .catch(() => {});
  }
} else {
  const updateSW = registerSW({
    immediate: true,
    onNeedRefresh() {
      updateSW(true);
    },
    onRegisteredSW(_swUrl, registration) {
      if (registration) {
        // Check for updates when app returns to foreground
        document.addEventListener('visibilitychange', () => {
          if (document.visibilityState === 'visible') {
            registration.update().catch(() => {});
          }
        });
        // Check for updates periodically every 60 seconds
        setInterval(() => {
          registration.update().catch(() => {});
        }, 60 * 1000);
      }
    }
  });
}

createRoot(document.getElementById('root')!).render(
  <SiteContentProvider>
    <App />
  </SiteContentProvider>
);
