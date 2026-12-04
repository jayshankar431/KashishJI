import { initializeApp } from "firebase/app";
import { getAnalytics, isSupported } from "firebase/analytics";
import { getAuth, GoogleAuthProvider } from "firebase/auth";
import {
  getFirestore,
  initializeFirestore,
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

// Initialize Firebase
export const app = initializeApp(firebaseConfig);

// Suppress transient Firestore WebChannel reconnect console noise in iframe/mobile networks
try {
  setLogLevel("silent");
} catch {}

// Initialize Analytics safely in browser environments
export const analyticsPromise = typeof window !== "undefined"
  ? isSupported().then((yes) => (yes ? getAnalytics(app) : null)).catch(() => null)
  : Promise.resolve(null);

// Initialize Firebase Authentication & Firestore with persistent offline cache + long-polling fallback for WebView stability
export const auth = getAuth(app);
export const googleProvider = new GoogleAuthProvider();
export const db = (() => {
  try {
    return initializeFirestore(app, {
      localCache: persistentLocalCache({ tabManager: persistentMultipleTabManager() }),
      experimentalAutoDetectLongPolling: true,
    });
  } catch {
    try {
      return initializeFirestore(app, {
        experimentalAutoDetectLongPolling: true,
      });
    } catch {
      return getFirestore(app);
    }
  }
})();


