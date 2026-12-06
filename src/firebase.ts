import { initializeApp } from "firebase/app";
import { getAnalytics, isSupported } from "firebase/analytics";
import {
  getAuth,
  initializeAuth,
  inMemoryPersistence,
  GoogleAuthProvider,
} from "firebase/auth";
import {
  getFirestore,
  initializeFirestore,
  memoryLocalCache,
  persistentLocalCache,
  persistentMultipleTabManager,
  setLogLevel,
} from "firebase/firestore";

export const firebaseConfig = {
  apiKey: "AIzaSyAKgj9SY8sz6ESJWKr1SnKhp9CmaB_ls3o",
  authDomain: "kashishji.firebaseapp.com",
  projectId: "kashishji",
  storageBucket: "kashishji.firebasestorage.app",
  messagingSenderId: "1054034943951",
  appId: "1:1054034943951:web:cc9657fde35cf3983efcba",
  measurementId: "G-K6QQ1PPXJF"
};

export const ADMIN_EMAIL = "jayshankar431@gmail.com";

export const isEmbeddedIframe = (() => {
  if (typeof window === "undefined") return false;
  try {
    return window.self !== window.top;
  } catch {
    return true;
  }
})();

export function isAiStudioPreviewEnv(): boolean {
  if (typeof window === "undefined") return false;
  const win = window as Window & {
    isNativeApp?: boolean;
    AndroidApp?: unknown;
    KashishNativeBridge?: unknown;
  };
  if (win.isNativeApp === true || !!win.AndroidApp || !!win.KashishNativeBridge) {
    return false;
  }
  if (isEmbeddedIframe) return true;
  const host = (window.location.hostname || "").toLowerCase();
  return (
    host.endsWith(".run.app") ||
    host === "localhost" ||
    host === "127.0.0.1"
  );
}

// Initialize Firebase
export const app = initializeApp(firebaseConfig);

// Suppress transient Firestore WebChannel reconnect console noise in iframe/mobile networks
try {
  setLogLevel("silent");
} catch {}

// Initialize Analytics safely in top-level browser environments (skip inside cross-origin preview iframes)
export const analyticsPromise =
  typeof window !== "undefined" && !isEmbeddedIframe
    ? isSupported()
        .then((yes) => (yes ? getAnalytics(app) : null))
        .catch(() => null)
    : Promise.resolve(null);

// Initialize Firebase Authentication & Firestore safely across Web, APK WebView, and cross-origin preview iframes
export const auth = (() => {
  if (isEmbeddedIframe) {
    try {
      return initializeAuth(app, { persistence: inMemoryPersistence });
    } catch {
      return getAuth(app);
    }
  }
  try {
    return getAuth(app);
  } catch {
    try {
      return initializeAuth(app, { persistence: inMemoryPersistence });
    } catch {
      return getAuth(app);
    }
  }
})();

export const googleProvider = new GoogleAuthProvider();

export const db = (() => {
  // In embedded cross-origin iframes (like AI Studio preview), IndexedDB / multi-tab locks
  // can be blocked or stall startup, so prefer in-memory cache with auto-detected long polling.
  if (isEmbeddedIframe) {
    try {
      return initializeFirestore(app, {
        localCache: memoryLocalCache(),
        experimentalAutoDetectLongPolling: true,
      });
    } catch {
      return getFirestore(app);
    }
  }

  try {
    return initializeFirestore(app, {
      localCache: persistentLocalCache({ tabManager: persistentMultipleTabManager() }),
      experimentalAutoDetectLongPolling: true,
    });
  } catch {
    try {
      return initializeFirestore(app, {
        localCache: memoryLocalCache(),
        experimentalAutoDetectLongPolling: true,
      });
    } catch {
      return getFirestore(app);
    }
  }
})();


