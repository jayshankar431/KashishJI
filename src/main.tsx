import React from 'react';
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

class AppErrorBoundary extends React.Component<
  { children: React.ReactNode },
  { hasError: boolean; message: string }
> {
  constructor(props: { children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error: unknown) {
    return {
      hasError: true,
      message: error instanceof Error ? error.message : String(error || 'Unexpected error'),
    };
  }

  componentDidCatch(error: unknown) {
    console.error('[AppErrorBoundary]', error);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div
          style={{
            minHeight: '100dvh',
            backgroundColor: '#140c1e',
            color: '#fdf2f4',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            padding: '24px',
            textAlign: 'center',
            fontFamily: 'system-ui, -apple-system, sans-serif',
          }}
        >
          <div style={{ fontSize: '40px', marginBottom: '12px' }}>💖</div>
          <h1 style={{ fontSize: '20px', fontWeight: 700, marginBottom: '8px' }}>
            Kashish&apos;s World encountered a temporary error
          </h1>
          <p style={{ fontSize: '13px', opacity: 0.78, maxWidth: '380px', marginBottom: '20px' }}>
            {this.state.message}
          </p>
          <button
            type="button"
            onClick={() => window.location.reload()}
            style={{
              backgroundColor: '#f43f5e',
              color: '#ffffff',
              border: 'none',
              borderRadius: '9999px',
              padding: '10px 22px',
              fontSize: '14px',
              fontWeight: 700,
              cursor: 'pointer',
            }}
          >
            Reload App
          </button>
        </div>
      );
    }
    return this.props.children;
  }
}

createRoot(document.getElementById('root')!).render(
  <AppErrorBoundary>
    <SiteContentProvider>
      <App />
    </SiteContentProvider>
  </AppErrorBoundary>
);
