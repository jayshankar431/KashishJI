import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.tsx';
import { SiteContentProvider } from './siteContent';
import './index.css';
import { registerSW } from 'virtual:pwa-register';
import { detectAndApplyPerfTier } from './utils/perfTier';

// Detect hardware/motion performance tier once at startup (`data-perf="low"|"high"`)
detectAndApplyPerfTier();

// Register service worker on top-level standalone production Web/PWA browsers ONLY.
// Never register a Service Worker inside the Android APK WebView or AI Studio preview (.run.app / iframe),
// where a cached production index.html would conflict with live dev/preview updates.
const isInsideAndroidWebView =
  typeof window !== 'undefined' &&
  ((window as any).isNativeApp === true || !!(window as any).AndroidApp);

const isPreviewOrDevHost = (() => {
  if (typeof window === 'undefined') return true;
  try {
    if (window.self !== window.top) return true;
  } catch {
    return true;
  }
  const host = (window.location.hostname || '').toLowerCase();
  return (
    import.meta.env.DEV ||
    host.endsWith('.run.app') ||
    host === 'localhost' ||
    host === '127.0.0.1'
  );
})();

if (isInsideAndroidWebView || isPreviewOrDevHost) {
  if (typeof navigator !== 'undefined' && 'serviceWorker' in navigator) {
    navigator.serviceWorker
      .getRegistrations()
      .then((regs) => Promise.all(regs.map((r) => r.unregister())))
      .catch(() => {});
  }
  if (typeof window !== 'undefined' && 'caches' in window) {
    window.caches
      .keys()
      .then((keys) => Promise.all(keys.map((k) => window.caches.delete(k))))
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

if (typeof window !== 'undefined') {
  (window as any).__KASHISH_APP_MOUNTED__ = true;
}

const rootElement = document.getElementById('root') as (HTMLElement & {
  __kashishReactRoot?: ReturnType<typeof createRoot>;
}) | null;

if (rootElement) {
  const globalWin = window as unknown as {
    __KASHISH_REACT_ROOT__?: ReturnType<typeof createRoot>;
  };
  const reactRoot =
    rootElement.__kashishReactRoot ||
    globalWin.__KASHISH_REACT_ROOT__ ||
    createRoot(rootElement);

  rootElement.__kashishReactRoot = reactRoot;
  globalWin.__KASHISH_REACT_ROOT__ = reactRoot;

  reactRoot.render(
    <AppErrorBoundary>
      <SiteContentProvider>
        <App />
      </SiteContentProvider>
    </AppErrorBoundary>
  );
}
