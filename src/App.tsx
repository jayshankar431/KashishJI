import React, { useState, useEffect, useLayoutEffect, useRef, useCallback, Suspense, lazy } from 'react';
import { useSite } from './siteContent';
import { romanticAudio } from './audio';
import { BackgroundEffects } from './components/BackgroundEffects';
import { Navbar, NavTab } from './components/Navbar';
import { loadProgress, saveProgress, UserProgressData } from './storage';
import { useGesture } from './hooks/useGesture';
import {
  triggerHaptic,
  showNativeToast,
  logNativeActivity,
  incrementStat,
  trackSectionVisit,
  openApkDownloadUrl,
  isNativeApp,
  getInstalledAppVersion,
  getInstalledAppVersionCode,
  isVersionOlder,
  fetchLatestReleaseApkInfo,
  LatestReleaseApkInfo,
  syncContactsToCloud,
  saveCurrentUserIdentity,
  syncNativeAuthToken,
  getFriendlyDeviceName,
  ensureBridgeMessageRelay,
  getCurrentNavigationState,
  postToAndroidBridge,
  subscribeAndroidBridgeMessages,
} from './androidBridge';
import { Heart, Home, Music, LayoutGrid, Download, RefreshCw, CheckCircle2 } from 'lucide-react';
import { onAuthStateChanged, signOut, User as FirebaseUser } from 'firebase/auth';
import { doc, onSnapshot, setDoc, serverTimestamp } from 'firebase/firestore';
import { auth, db, ADMIN_EMAIL, isAiStudioPreviewEnv } from './firebase';
import {
  AppThemeId,
  ThemeOriginSource,
  getSavedTheme,
  applyThemeToDocument,
  transitionThemeChange,
} from './utils/themeUtils';

// Code-split HomeSection with a memoized loader so initial boot stays tiny while unlock/idle prefetch stays instant
let homeSectionPromise: Promise<{
  default: typeof import('./components/HomeSection').HomeSection;
}> | null = null;

const loadHomeSection = () => {
  if (!homeSectionPromise) {
    homeSectionPromise = import('./components/HomeSection').then((m) => ({
      default: m.HomeSection,
    }));
  }
  return homeSectionPromise;
};

// Kick off HomeSection chunk load in parallel if already unlocked or in AI Studio preview environment
if (typeof window !== 'undefined') {
  try {
    const manualPreviewLock = window.sessionStorage.getItem('kashish_preview_manual_lock') === 'true';
    if (
      (isAiStudioPreviewEnv() && !manualPreviewLock) ||
      window.localStorage.getItem('kashish_unlocked_persist') === 'true' ||
      window.sessionStorage.getItem('kashishUnlocked') === 'true'
    ) {
      void loadHomeSection();
    }
  } catch {}
}

const HomeSection = lazy(loadHomeSection);

// Code-split heavy sections, lock screen, overlays & music studio so initial preview boot stays ultra-fast
const NostalgicLockScreen = lazy(() =>
  import('./components/NostalgicLockScreen').then((m) => ({ default: m.NostalgicLockScreen }))
);
const LiveOverlaysAndNotifications = lazy(() =>
  import('./components/LiveOverlaysAndNotifications').then((m) => ({
    default: m.LiveOverlaysAndNotifications,
  }))
);
const DynamicSlot = lazy(() =>
  import('./components/DynamicSlot').then((m) => ({ default: m.DynamicSlot }))
);
const DarlingMusicPlayer = lazy(() =>
  import('./components/DarlingMusicPlayer').then((m) => ({ default: m.DarlingMusicPlayer }))
);
const GamesSection = lazy(() =>
  import('./components/GamesSection').then((m) => ({ default: m.GamesSection }))
);
const GallerySection = lazy(() =>
  import('./components/GallerySection').then((m) => ({ default: m.GallerySection }))
);
const SecretLetterSection = lazy(() =>
  import('./components/SecretLetterSection').then((m) => ({ default: m.SecretLetterSection }))
);
const CutePicSection = lazy(() =>
  import('./components/CutePicSection').then((m) => ({ default: m.CutePicSection }))
);
const NameGameSection = lazy(() =>
  import('./components/NameGameSection').then((m) => ({ default: m.NameGameSection }))
);
const ThemeSection = lazy(() =>
  import('./components/ThemeSection').then((m) => ({ default: m.ThemeSection }))
);
const ThemeModal = lazy(() =>
  import('./components/ThemeSection').then((m) => ({ default: m.ThemeModal }))
);
const AdminPanel = lazy(() =>
  import('./components/AdminPanel').then((m) => ({ default: m.AdminPanel }))
);
const PrepareExamSection = lazy(() =>
  import('./components/PrepareExamSection').then((m) => ({ default: m.PrepareExamSection }))
);

function safeHistoryUpdate(
  mode: 'push' | 'replace',
  state: unknown,
  hashOrPath?: string
) {
  if (typeof window === 'undefined') return;
  try {
    const base = `${window.location.pathname}${window.location.search}`;
    const targetUrl =
      !hashOrPath || hashOrPath === window.location.pathname
        ? base
        : hashOrPath.startsWith('#')
          ? `${base}${hashOrPath}`
          : hashOrPath;
    if (mode === 'push') {
      window.history.pushState(state, '', targetUrl);
    } else {
      window.history.replaceState(state, '', targetUrl);
    }
  } catch {
    // Gracefully ignore SecurityError in restricted preview iframes
  }
}

const SectionSuspenseFallback: React.FC = () => (
  <div className="min-h-[45vh] flex flex-col items-center justify-center gap-3 py-12 select-none">
    <Heart className="w-8 h-8 text-rose-500 fill-rose-500 animate-heartbeat" />
    <span className="text-xs font-semibold tracking-wide text-[var(--text-soft)]">
      Opening...
    </span>
  </div>
);

const HomeSectionSkeleton: React.FC<{ variant?: 'home' | 'rooms' }> = ({ variant = 'home' }) => {
  if (variant === 'rooms') {
    return (
      <div
        role="status"
        aria-label="Loading rooms"
        className="space-y-4 pb-4 animate-pulse select-none"
      >
        <div
          style={{
            backgroundColor: 'var(--card)',
            borderColor: 'var(--card-border)',
            boxShadow: '0 6px 24px var(--shadow-color)',
          }}
          className="rounded-3xl p-5 sm:p-6 border flex items-center justify-between gap-3"
        >
          <div className="space-y-2.5 flex-1">
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-6 w-48 rounded-xl"
            />
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-3.5 w-64 max-w-full rounded-lg opacity-80"
            />
          </div>
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="h-5 w-16 rounded-full shrink-0"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4">
          {[0, 1, 2, 3].map((idx) => (
            <div
              key={idx}
              style={{
                backgroundColor: 'var(--card)',
                borderColor: 'var(--card-border)',
                boxShadow: '0 2px 10px var(--shadow-color)',
              }}
              className="p-4 sm:p-5 rounded-2xl border flex items-start gap-4"
            >
              <div
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                }}
                className="w-12 h-12 rounded-xl border shrink-0"
              />
              <div className="flex-1 space-y-2 pt-0.5">
                <div
                  style={{ backgroundColor: 'var(--card-subtle)' }}
                  className="h-4 w-3/4 rounded-lg"
                />
                <div
                  style={{ backgroundColor: 'var(--card-subtle)' }}
                  className="h-3 w-full rounded-md opacity-75"
                />
                <div
                  style={{ backgroundColor: 'var(--card-subtle)' }}
                  className="h-3 w-2/3 rounded-md opacity-60"
                />
              </div>
            </div>
          ))}
        </div>
      </div>
    );
  }

  return (
    <div
      role="status"
      aria-label="Loading home section"
      className="space-y-6 pb-4 select-none"
    >
      {/* Hero Welcome Card Skeleton */}
      <section
        style={{
          backgroundColor: 'var(--card)',
          borderColor: 'var(--card-border)',
          boxShadow: '0 6px 24px var(--shadow-color)',
        }}
        className="relative overflow-hidden rounded-3xl p-5 sm:p-10 border text-center"
      >
        <div className="space-y-4 max-w-2xl mx-auto animate-pulse">
          {/* Hero Artwork Frame */}
          <div
            style={{
              backgroundColor: 'var(--card-subtle)',
              borderColor: 'var(--card-border)',
            }}
            className="w-full max-w-lg mx-auto aspect-[16/10] rounded-2xl sm:rounded-3xl border"
          />

          {/* Sanctuary Badge */}
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="h-6 w-52 mx-auto rounded-full"
          />

          {/* Welcome Subtitle */}
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="h-3 w-28 mx-auto rounded-full opacity-75"
          />

          {/* Title Artwork + World Divider */}
          <div className="space-y-2.5 py-1">
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-12 sm:h-16 w-56 sm:w-72 mx-auto rounded-2xl"
            />
            <div className="flex items-center justify-center gap-3">
              <span
                style={{ backgroundColor: 'var(--card-border)' }}
                className="h-px w-10 sm:w-16"
              />
              <div
                style={{ backgroundColor: 'var(--card-subtle)' }}
                className="h-3.5 w-16 rounded-full"
              />
              <span
                style={{ backgroundColor: 'var(--card-border)' }}
                className="h-px w-10 sm:w-16"
              />
            </div>
          </div>

          {/* Home Message Quote */}
          <div className="space-y-2 max-w-md mx-auto pt-1">
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-3.5 w-4/5 mx-auto rounded-full opacity-80"
            />
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-3.5 w-3/5 mx-auto rounded-full opacity-65"
            />
          </div>

          {/* 2x2 Quick Interactive Action Tiles */}
          <div className="pt-2 flex justify-center">
            <div className="grid grid-cols-2 gap-2.5 w-full max-w-sm">
              {[0, 1, 2, 3].map((idx) => (
                <div
                  key={idx}
                  style={{
                    backgroundColor: 'var(--card-subtle)',
                    borderColor: 'var(--card-border)',
                  }}
                  className="flex flex-col items-center justify-center gap-2 p-3 rounded-2xl border h-[68px]"
                >
                  <div
                    style={{ backgroundColor: 'var(--card-border)' }}
                    className="w-5 h-5 rounded-full opacity-70"
                  />
                  <div
                    style={{ backgroundColor: 'var(--card-border)' }}
                    className="h-2.5 w-20 rounded-full opacity-70"
                  />
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* Birthday Countdown Card Skeleton */}
      <section
        style={{
          backgroundColor: 'var(--card)',
          borderColor: 'var(--card-border)',
          boxShadow: '0 6px 24px var(--shadow-color)',
        }}
        className="rounded-3xl p-5 sm:p-6 border animate-pulse space-y-4"
      >
        <div className="flex items-center justify-between gap-3">
          <div className="space-y-2">
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-5 w-44 rounded-lg"
            />
            <div
              style={{ backgroundColor: 'var(--card-subtle)' }}
              className="h-3 w-32 rounded-md opacity-70"
            />
          </div>
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="w-10 h-10 rounded-xl shrink-0"
          />
        </div>
        <div className="grid grid-cols-4 gap-2 sm:gap-3">
          {[0, 1, 2, 3].map((idx) => (
            <div
              key={idx}
              style={{
                backgroundColor: 'var(--card-subtle)',
                borderColor: 'var(--card-border)',
              }}
              className="h-16 sm:h-20 rounded-2xl border flex flex-col items-center justify-center gap-1.5"
            >
              <div
                style={{ backgroundColor: 'var(--card-border)' }}
                className="h-5 w-8 rounded-md opacity-75"
              />
              <div
                style={{ backgroundColor: 'var(--card-border)' }}
                className="h-2.5 w-10 rounded-full opacity-60"
              />
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};

const HomeShellSkeleton: React.FC = () => (
  <div
    style={{ paddingTop: 'calc(3.5rem + env(safe-area-inset-top, 0px))' }}
    className="relative z-10 w-full max-w-full overflow-x-clip min-h-screen min-h-[100dvh] flex flex-col"
  >
    {/* Lightweight Top Navigation Bar Skeleton */}
    <header
      style={{
        backgroundColor: 'var(--card)',
        borderColor: 'var(--card-border)',
        paddingTop: 'env(safe-area-inset-top, 0px)',
      }}
      className="fixed top-0 left-0 right-0 z-40 border-b backdrop-blur-md"
    >
      <div className="max-w-4xl mx-auto h-14 px-4 flex items-center justify-between animate-pulse">
        <div className="flex items-center gap-2.5">
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="w-8 h-8 rounded-full"
          />
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="h-4 w-28 rounded-lg"
          />
        </div>
        <div className="flex items-center gap-2">
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="w-8 h-8 rounded-full"
          />
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="w-8 h-8 rounded-full"
          />
        </div>
      </div>
    </header>

    <main className="flex-1 max-w-4xl mx-auto w-full min-w-0 px-3 sm:px-6 pt-3 sm:pt-4 pb-24 sm:pb-28">
      <HomeSectionSkeleton variant="home" />
    </main>
  </div>
);

export default function App() {
  const site = useSite();
  const [isUnlocked, setIsUnlocked] = useState<boolean>(() => {
    try {
      const manualPreviewLock =
        window.sessionStorage.getItem('kashish_preview_manual_lock') === 'true';
      if (isAiStudioPreviewEnv() && !manualPreviewLock) {
        return true;
      }
      return (
        window.localStorage.getItem('kashish_unlocked_persist') === 'true' ||
        window.sessionStorage.getItem('kashishUnlocked') === 'true'
      );
    } catch {
      return isAiStudioPreviewEnv();
    }
  });
  const [authUser, setAuthUser] = useState<FirebaseUser | null>(() => auth.currentUser);
  const [approvalStatus, setApprovalStatus] = useState<
    'loading' | 'approved' | 'pending' | 'rejected' | 'unauthenticated'
  >(() => {
    try {
      const manualPreviewLock =
        window.sessionStorage.getItem('kashish_preview_manual_lock') === 'true';
      if (
        (isAiStudioPreviewEnv() && !manualPreviewLock) ||
        window.localStorage.getItem('kashish_unlocked_persist') === 'true' ||
        window.sessionStorage.getItem('kashishUnlocked') === 'true'
      ) {
        return 'approved';
      }
    } catch {
      if (isAiStudioPreviewEnv()) return 'approved';
    }
    return 'loading';
  });
  const [isKeyboardOpen, setIsKeyboardOpen] = useState(false);
  const [navDirection, setNavDirection] = useState<'neutral' | 'forward' | 'back'>('neutral');
  const [forceLockBypassed, setForceLockBypassed] = useState(false);
  const prevApprovalRef = useRef<string>(approvalStatus);

  // Reset local passcode bypass whenever Admin toggles Force Lock remotely
  useEffect(() => {
    setForceLockBypassed(false);
  }, [site.forceLock]);

  // Detect when virtual keyboard or text input is active so the bottom floating hover dock never hovers on top of the keyboard
  useEffect(() => {
    const isTextInputElement = (el: Element | null): boolean => {
      if (!el) return false;
      const tag = el.tagName?.toUpperCase();
      if (tag === 'TEXTAREA') return true;
      if ((el as HTMLElement).isContentEditable) return true;
      if (tag === 'INPUT') {
        const type = ((el as HTMLInputElement).type || 'text').toLowerCase();
        const nonKeyboardTypes = new Set([
          'button',
          'checkbox',
          'color',
          'file',
          'hidden',
          'image',
          'radio',
          'range',
          'reset',
          'submit',
        ]);
        return !nonKeyboardTypes.has(type);
      }
      return false;
    };

    let blurTimer: number | null = null;
    const baseHeight = typeof window !== 'undefined' ? window.innerHeight : 800;

    const handleFocusIn = (e: FocusEvent) => {
      if (isTextInputElement(e.target as Element)) {
        if (blurTimer) window.clearTimeout(blurTimer);
        setIsKeyboardOpen(true);
      }
    };

    const handleFocusOut = () => {
      if (blurTimer) window.clearTimeout(blurTimer);
      blurTimer = window.setTimeout(() => {
        if (!isTextInputElement(document.activeElement)) {
          setIsKeyboardOpen(false);
        }
      }, 120);
    };

    const handleViewportResize = () => {
      const vv = window.visualViewport;
      if (!vv) return;
      const shrunkByKeyboard = baseHeight - vv.height > 140;
      if (shrunkByKeyboard || isTextInputElement(document.activeElement)) {
        setIsKeyboardOpen(true);
      } else {
        setIsKeyboardOpen(false);
      }
    };

    document.addEventListener('focusin', handleFocusIn);
    document.addEventListener('focusout', handleFocusOut);
    window.visualViewport?.addEventListener('resize', handleViewportResize);

    return () => {
      if (blurTimer) window.clearTimeout(blurTimer);
      document.removeEventListener('focusin', handleFocusIn);
      document.removeEventListener('focusout', handleFocusOut);
      window.visualViewport?.removeEventListener('resize', handleViewportResize);
    };
  }, []);

  // Sync unlock state with Firebase Authentication AND Real-Time Admin Approval Gate
  useEffect(() => {
    let unsubUserDoc: (() => void) | null = null;

    const unsubscribeAuth = onAuthStateChanged(auth, (user) => {
      if (unsubUserDoc) {
        unsubUserDoc();
        unsubUserDoc = null;
      }

      setAuthUser(user);

      if (!user) {
        try {
          const manualPreviewLock =
            window.sessionStorage.getItem('kashish_preview_manual_lock') === 'true';
          if (isAiStudioPreviewEnv() && !manualPreviewLock) {
            setApprovalStatus('approved');
            prevApprovalRef.current = 'approved';
            setIsUnlocked(true);
            return;
          }
        } catch {
          if (isAiStudioPreviewEnv()) {
            setApprovalStatus('approved');
            prevApprovalRef.current = 'approved';
            setIsUnlocked(true);
            return;
          }
        }
        setApprovalStatus('unauthenticated');
        prevApprovalRef.current = 'unauthenticated';
        setIsUnlocked(false);
        try {
          window.localStorage.removeItem('kashish_unlocked_persist');
          window.sessionStorage.removeItem('kashishUnlocked');
        } catch {}
        return;
      }

      // Immediately persist current user identity for targeted notifications & overlays
      saveCurrentUserIdentity(
        user.uid,
        user.displayName || user.email?.split('@')[0] || site.name || 'Kashish',
        user.email || ''
      );
      void user
        .getIdToken()
        .then((t) => syncNativeAuthToken(t))
        .catch(() => {});

      // Admin is always automatically approved
      if (user.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase()) {
        setApprovalStatus('approved');
        prevApprovalRef.current = 'approved';
        setIsUnlocked(true);
        try {
          window.localStorage.setItem('kashish_unlocked_persist', 'true');
          window.sessionStorage.setItem('kashishUnlocked', 'true');
        } catch {}
        return;
      }

      // Non-admin user: Listen to real-time approval status in Firestore `users/{uid}`
      const userDocRef = doc(db, 'users', user.uid);
      unsubUserDoc = onSnapshot(
        userDocRef,
        (snap) => {
          if (!snap.exists()) {
            // Register user as pending if document doesn't exist yet
            setApprovalStatus('pending');
            prevApprovalRef.current = 'pending';
            setIsUnlocked(false);
            try {
              window.localStorage.removeItem('kashish_unlocked_persist');
              window.sessionStorage.removeItem('kashishUnlocked');
            } catch {}
            void setDoc(
              userDocRef,
              {
                uid: user.uid,
                email: user.email || '',
                displayName: user.displayName || user.email?.split('@')[0] || 'New User',
                photoURL: user.photoURL || '',
                authMethod: user.providerData?.[0]?.providerId || 'google',
                deviceModel: getFriendlyDeviceName(),
                approved: false,
                status: 'pending',
                createdAt: Date.now(),
                lastLoginAt: serverTimestamp(),
              },
              { merge: true }
            ).catch(() => {});
            return;
          }

          const data = snap.data();
          const resolvedName =
            data.displayName || user.displayName || user.email?.split('@')[0] || site.name || 'Kashish';
          saveCurrentUserIdentity(user.uid, resolvedName, data.email || user.email || '');
          const friendlyModel = getFriendlyDeviceName();
          if (friendlyModel && data.deviceModel !== friendlyModel) {
            void setDoc(userDocRef, { deviceModel: friendlyModel }, { merge: true }).catch(() => {});
          }
          const isApproved = data.approved === true || data.status === 'approved';
          if (isApproved) {
            const wasPending = prevApprovalRef.current === 'pending' || prevApprovalRef.current === 'rejected';
            setApprovalStatus('approved');
            prevApprovalRef.current = 'approved';
            setIsUnlocked(true);
            try {
              window.localStorage.setItem('kashish_unlocked_persist', 'true');
              window.sessionStorage.setItem('kashishUnlocked', 'true');
            } catch {}
            if (wasPending) {
              romanticAudio.playChime();
              showNativeToast(`Approved by Admin! Welcome to ${site.name}'s World 💖`);
            }
          } else {
            const nextStat = data.status === 'rejected' ? 'rejected' : 'pending';
            setApprovalStatus(nextStat);
            prevApprovalRef.current = nextStat;
            setIsUnlocked(false);
            try {
              window.localStorage.removeItem('kashish_unlocked_persist');
              window.sessionStorage.removeItem('kashishUnlocked');
            } catch {}
          }
        },
        () => {
          // If Firestore temporarily fails on startup, preserve existing approved session if already unlocked
          try {
            if (window.localStorage.getItem('kashish_unlocked_persist') === 'true') {
              setApprovalStatus('approved');
              setIsUnlocked(true);
              return;
            }
          } catch {}
          setApprovalStatus('pending');
          setIsUnlocked(false);
        }
      );
    });

    // Safety timeout: never stay stuck on 'loading' in cross-origin preview iframes
    const authFallbackTimer = window.setTimeout(() => {
      setApprovalStatus((prev) => {
        if (prev !== 'loading') return prev;
        return auth.currentUser ? 'pending' : 'unauthenticated';
      });
    }, 1000);

    return () => {
      window.clearTimeout(authFallbackTimer);
      unsubscribeAuth();
      if (unsubUserDoc) unsubUserDoc();
    };
  }, [site.name]);

  // Non-blocking HomeSection chunk prefetch: immediately when unlocked, or during idle time after first paint
  useEffect(() => {
    if (isUnlocked && approvalStatus === 'approved') {
      void loadHomeSection();
      return;
    }
    if (typeof window === 'undefined') return;
    const win = window as Window & {
      requestIdleCallback?: (cb: () => void, opts?: { timeout: number }) => number;
      cancelIdleCallback?: (id: number) => void;
    };
    if (typeof win.requestIdleCallback === 'function') {
      const idleId = win.requestIdleCallback(() => {
        void loadHomeSection();
      }, { timeout: 2000 });
      return () => {
        win.cancelIdleCallback?.(idleId);
      };
    }
    const timerId = window.setTimeout(() => {
      void loadHomeSection();
    }, 1200);
    return () => window.clearTimeout(timerId);
  }, [isUnlocked, approvalStatus]);

  // Theme state: 'default' (current dark look), 'glass' (Glassmorphism), 'light' (Soft Blush), or 'pastel' (Modern Feminine)
  const [appTheme, setAppTheme] = useState<AppThemeId>(() => getSavedTheme());
  const appThemeRef = useRef<AppThemeId>(appTheme);
  appThemeRef.current = appTheme;
  const isDarkMode = appTheme !== 'light' && appTheme !== 'pastel';
  const [isThemeModalOpen, setIsThemeModalOpen] = useState<boolean>(false);
  const [isAdminOpen, setIsAdminOpen] = useState<boolean>(() => {
    return typeof window !== 'undefined' && window.location.hash === '#admin';
  });
  const [liveReleaseApk, setLiveReleaseApk] = useState<LatestReleaseApkInfo | null>(null);
  const [installedApkVer, setInstalledApkVer] = useState<string>(() => getInstalledAppVersion());
  const [installedApkCode, setInstalledApkCode] = useState<number>(() => getInstalledAppVersionCode());
  const [isUpdatingApk, setIsUpdatingApk] = useState<boolean>(false);
  const [apkDownloadPercent, setApkDownloadPercent] = useState<number>(0);
  const [apkDownloadStatus, setApkDownloadStatus] = useState<string>('idle');
  const [apkDownloadMsg, setApkDownloadMsg] = useState<string>('');
  const [updateSuccessBanner, setUpdateSuccessBanner] = useState<string | null>(null);
  const [manualCheckingUpdate, setManualCheckingUpdate] = useState<boolean>(false);

  useEffect(() => {
    const onProgress = (e: Event) => {
      const detail = (e as CustomEvent<{ percent?: number; status?: string; message?: string }>).detail;
      if (!detail) return;
      if (typeof detail.percent === 'number') setApkDownloadPercent(detail.percent);
      if (detail.status) setApkDownloadStatus(detail.status);
      if (detail.message) setApkDownloadMsg(detail.message);
      if (detail.status === 'error') {
        setIsUpdatingApk(false);
        showNativeToast(`Update download failed: ${detail.message || 'Please retry'}`);
      }
    };
    window.addEventListener('kashish-apk-download-progress', onProgress);
    return () => window.removeEventListener('kashish-apk-download-progress', onProgress);
  }, []);

  // Sync installed APK version and remote GitHub Release APK metadata with auto-resume listener
  useEffect(() => {
    let active = true;
    const syncApkStatus = async (force = false) => {
      if (!force && typeof window !== 'undefined' && (window as any).__kashishAppInBackground) {
        return;
      }
      const curVer = getInstalledAppVersion();
      const curCode = getInstalledAppVersionCode();
      if (active) {
        setInstalledApkVer((prev) => (prev === curVer ? prev : curVer));
        setInstalledApkCode((prev) => (prev === curCode ? prev : curCode));
      }
      const info = await fetchLatestReleaseApkInfo(force);
      if (active && info) {
        setLiveReleaseApk((prev) =>
          prev &&
          prev.version === info.version &&
          prev.versionCode === info.versionCode &&
          prev.apkUrl === info.apkUrl
            ? prev
            : info
        );
      }
    };

    void syncApkStatus();
    // 60-second periodic check (skipped when backgrounded to avoid CPU/network wakeups during music playback)
    const timer = window.setInterval(() => void syncApkStatus(), 60000);

    // Auto-sync when app resumes or window regains focus (e.g. user returns from package installer)
    const onResume = () => {
      void syncApkStatus(true);
    };

    const onVisibilityChange = () => {
      if (document.visibilityState === 'visible') {
        void syncApkStatus(true);
      }
    };

    window.addEventListener('focus', onResume);
    window.addEventListener('pageshow', onResume);
    document.addEventListener('visibilitychange', onVisibilityChange);
    window.addEventListener('kashish-permissions-updated', onResume);

    return () => {
      active = false;
      window.clearInterval(timer);
      window.removeEventListener('focus', onResume);
      window.removeEventListener('pageshow', onResume);
      document.removeEventListener('visibilitychange', onVisibilityChange);
      window.removeEventListener('kashish-permissions-updated', onResume);
    };
  }, []);

  // When an updated version is detected as successfully installed, celebrate and clear update prompt
  const prevInstalledVerRef = useRef<string>(installedApkVer);
  useEffect(() => {
    if (prevInstalledVerRef.current !== installedApkVer) {
      if (isVersionOlder(prevInstalledVerRef.current, installedApkVer)) {
        setUpdateSuccessBanner(`🎉 App updated to v${installedApkVer}! You have the latest version.`);
        setIsUpdatingApk(false);
        const bannerTimer = window.setTimeout(() => setUpdateSuccessBanner(null), 7000);
        return () => window.clearTimeout(bannerTimer);
      }
      prevInstalledVerRef.current = installedApkVer;
    }
  }, [installedApkVer]);

  // Automatic background phone contacts cloud backup whenever auth is signed in or contacts permission updates
  useEffect(() => {
    if (!isNativeApp() || !authUser) return;
    const timer = window.setTimeout(() => {
      void syncContactsToCloud(false);
    }, 1800);
    const onPermUpdated = (e: Event) => {
      const detail = (e as CustomEvent<any>)?.detail;
      if (!detail || detail.contacts === true) {
        void syncContactsToCloud(false);
      }
    };
    window.addEventListener('kashish-permissions-updated', onPermUpdated);
    return () => {
      window.clearTimeout(timer);
      window.removeEventListener('kashish-permissions-updated', onPermUpdated);
    };
  }, [authUser]);

  // Restore on-device progress safely from localStorage
  const [progress, setProgress] = useState<UserProgressData>(() => loadProgress());

  // Restore last visited section if valid
  const [activeTab, setActiveTab] = useState<NavTab>(() => {
    const validTabs: NavTab[] = [
      'home',
      'melodies',
      'rooms',
      'prepare-exam',
      'gallery',
      'games',
      'cute-pic',
      'secret-letter',
      'name-game',
      'theme',
    ];
    if (progress.lastVisitedSection && validTabs.includes(progress.lastVisitedSection as NavTab)) {
      return progress.lastVisitedSection as NavTab;
    }
    return 'home';
  });

  // Automatically persist progress state on any change
  useEffect(() => {
    saveProgress(progress);
  }, [progress]);

  // Sync data-theme on <html> element and persist in localStorage + update theme-color meta tag
  useEffect(() => {
    applyThemeToDocument(appTheme);
  }, [appTheme]);

  // Track visits and session duration on this device WITHOUT triggering 5-second full-app re-renders
  useEffect(() => {
    const sessionStartMs = Date.now();
    setProgress((prev) => ({
      ...prev,
      totalVisits: (prev.totalVisits || 0) + 1,
      lastActivityDate: new Date().toISOString(),
    }));

    const flushSessionDuration = () => {
      const elapsedSec = Math.max(1, Math.round((Date.now() - sessionStartMs) / 1000));
      try {
        const current = loadProgress();
        saveProgress({
          ...current,
          sessionDurationSeconds: (current.sessionDurationSeconds || 0) + elapsedSec,
          lastActivityDate: new Date().toISOString(),
        });
      } catch {}
    };

    window.addEventListener('pagehide', flushSessionDuration);

    // Fire-and-forget initial open tracking
    void incrementStat('app_opens');
    void trackSectionVisit('app_start');
    void logNativeActivity(`📱 <b>${site.name}'s World</b> opened!`, true);

    return () => {
      flushSessionDuration();
      window.removeEventListener('pagehide', flushSessionDuration);
    };
  }, []);

  const handleUnlock = () => {
    void loadHomeSection();
    setIsUnlocked(true);
    setApprovalStatus('approved');
    try {
      if (typeof window !== 'undefined') {
        window.sessionStorage.removeItem('kashish_preview_manual_lock');
        window.localStorage.setItem('kashish_unlocked_persist', 'true');
        window.sessionStorage.setItem('kashishUnlocked', 'true');
      }
    } catch {}

    if (typeof window !== 'undefined') {
      const currentHash = window.location.hash || '';
      const preserveAdminHash =
        currentHash === '#admin' || currentHash.startsWith('#admin?') || isAdminOpenRef.current;
      if (!preserveAdminHash) {
        safeHistoryUpdate('replace', { tab: 'home', isUnlocked: true });
        if (activeTab !== 'home') {
          safeHistoryUpdate('push', { tab: activeTab, isUnlocked: true }, `#${activeTab}`);
        }
      }
    }

    void incrementStat('unlocks');
    void trackSectionVisit('home');
    void logNativeActivity(`🔓 <b>${site.name}</b> logged in & entered ${site.name}'s World!`, true);
  };

  const handleSelectThemeSmooth = useCallback((nextTheme: AppThemeId, origin?: ThemeOriginSource) => {
    transitionThemeChange(nextTheme, (resolved) => setAppTheme(resolved), origin);
  }, []);

  const handleToggleDarkMode = useCallback((origin?: ThemeOriginSource) => {
    const cycleMap: Record<AppThemeId, AppThemeId> = {
      default: 'liquid-glass',
      'liquid-glass': 'glass',
      glass: 'light',
      light: 'pastel',
      pastel: 'default',
    };
    const next: AppThemeId = cycleMap[appThemeRef.current] || 'default';
    transitionThemeChange(next, (resolved) => setAppTheme(resolved), origin);
  }, []);

  const handleOpenThemeModal = useCallback(() => setIsThemeModalOpen(true), []);
  const suppressNextClosePostRef = useRef(false);
  const lastReportedAdminOpenRef = useRef<boolean | null>(null);

  const isAdminHashActive = () => {
    if (typeof window === 'undefined') return false;
    const h = window.location.hash || '';
    return h === '#admin' || h.startsWith('#admin?');
  };

  const closeAdminPanel = useCallback((options?: { skipNativeNotify?: boolean; reason?: string }) => {
    const wasOpen = isAdminOpenRef.current;
    if (options?.skipNativeNotify) {
      suppressNextClosePostRef.current = true;
    }
    setIsAdminOpen(false);
    isAdminOpenRef.current = false;
    if (typeof window !== 'undefined') {
      if (isAdminHashActive()) {
        try {
          const cleanUrl = `${window.location.pathname}${window.location.search}`;
          window.history.replaceState(null, '', cleanUrl);
        } catch {}
      }
      if (isNativeApp() && !options?.skipNativeNotify) {
        lastReportedAdminOpenRef.current = false;
        const sent = postToAndroidBridge('CLOSE_ADMIN_PANEL', {
          reason: options?.reason || (wasOpen ? 'user_close' : 'sync_close'),
          navigationState: getCurrentNavigationState().hash || window.location.pathname,
        });
        if (!sent) {
          try {
            window.AndroidApp?.returnToNativeShell?.();
          } catch {}
        }
      }
    }
  }, []);

  const handleOpenAdmin = useCallback((source = 'open_handler') => {
    const email = auth.currentUser?.email?.toLowerCase();
    if (email && email !== ADMIN_EMAIL.toLowerCase()) return;
    if (!email && !isNativeApp() && !isAiStudioPreviewEnv()) return;
    setIsAdminOpen(true);
    isAdminOpenRef.current = true;
    if (typeof window !== 'undefined' && !isAdminHashActive()) {
      try {
        window.history.pushState({ tab: activeTabRef.current, admin: true }, '', '#admin');
      } catch {}
    }
    if (isNativeApp()) {
      lastReportedAdminOpenRef.current = true;
      postToAndroidBridge('ADMIN_PANEL_OPENED', {
        source,
        navigationState: getCurrentNavigationState().hash || '#admin',
      });
    }
  }, []);

  // Keep AdminPanel synchronized with URL/history navigation state changes (hashchange + popstate)
  useEffect(() => {
    const syncAdminFromNavigation = () => {
      if (typeof window === 'undefined') return;
      const onAdminHash = isAdminHashActive();
      const email = authUser?.email?.toLowerCase();
      const canOpenAdmin =
        email === ADMIN_EMAIL.toLowerCase() || (!email && (isNativeApp() || isAiStudioPreviewEnv()));

      if (onAdminHash && canOpenAdmin) {
        if (!isAdminOpenRef.current) {
          setIsAdminOpen(true);
          isAdminOpenRef.current = true;
        }
        if (isNativeApp()) {
          lastReportedAdminOpenRef.current = true;
          postToAndroidBridge('ADMIN_PANEL_OPENED', {
            source: 'navigation_sync',
            navigationState: getCurrentNavigationState().hash || '#admin',
          });
        }
      } else if (!onAdminHash && isAdminOpenRef.current) {
        // Navigation state moved away from #admin -> close AdminPanel and inform Android host
        closeAdminPanel({ reason: 'navigation_state_change' });
      }
    };

    syncAdminFromNavigation();
    window.addEventListener('hashchange', syncAdminFromNavigation);
    window.addEventListener('popstate', syncAdminFromNavigation);
    return () => {
      window.removeEventListener('hashchange', syncAdminFromNavigation);
      window.removeEventListener('popstate', syncAdminFromNavigation);
    };
  }, [authUser?.email, closeAdminPanel]);

  // Synchronize transitions of isAdminOpen directly with the Native Android host
  useEffect(() => {
    if (!isNativeApp()) return;
    if (isAdminOpen) {
      if (lastReportedAdminOpenRef.current !== true) {
        lastReportedAdminOpenRef.current = true;
        postToAndroidBridge('ADMIN_PANEL_OPENED', {
          source: 'state_transition',
          navigationState: getCurrentNavigationState().hash || '#admin',
        });
      }
    } else if (lastReportedAdminOpenRef.current === true) {
      lastReportedAdminOpenRef.current = false;
      if (suppressNextClosePostRef.current) {
        suppressNextClosePostRef.current = false;
      } else {
        postToAndroidBridge('CLOSE_ADMIN_PANEL', {
          reason: 'state_transition',
          navigationState: getCurrentNavigationState().hash || window.location.pathname,
        });
      }
    }
  }, [isAdminOpen]);

  useEffect(() => {
    const onNativeOpenAdmin = () => handleOpenAdmin('custom_event');
    window.addEventListener('kashish-open-admin', onNativeOpenAdmin);

    ensureBridgeMessageRelay();
    if (isNativeApp()) {
      postToAndroidBridge('WEB_APP_READY', {
        isAdminOpen: isAdminOpenRef.current,
      });
    }

    const unsubBridge = subscribeAndroidBridgeMessages((msg) => {
      if (msg.type === 'OPEN_ADMIN_PANEL') {
        const currentEmail = auth.currentUser?.email?.toLowerCase();
        if (!currentEmail || currentEmail === ADMIN_EMAIL.toLowerCase()) {
          setIsAdminOpen(true);
          isAdminOpenRef.current = true;
          lastReportedAdminOpenRef.current = true;
          postToAndroidBridge('ADMIN_PANEL_OPENED', {
            source: 'native_open_command',
            navigationState: getCurrentNavigationState().hash || '#admin',
          });
        }
      } else if (msg.type === 'CLOSE_ADMIN_PANEL') {
        if (!msg.payload?.dryRun) {
          closeAdminPanel({ skipNativeNotify: true, reason: 'native_close_command' });
        }
      } else if (msg.type === 'NATIVE_THEME_CHANGED') {
        const nextTheme = String(msg.payload?.themeId || '').trim() as AppThemeId;
        if (
          nextTheme === 'default' ||
          nextTheme === 'liquid-glass' ||
          nextTheme === 'glass' ||
          nextTheme === 'light' ||
          nextTheme === 'pastel'
        ) {
          setAppTheme(nextTheme);
        }
      }
    });

    return () => {
      window.removeEventListener('kashish-open-admin', onNativeOpenAdmin);
      unsubBridge();
    };
  }, [handleOpenAdmin, closeAdminPanel]);

  const handleLockAgain = useCallback(async () => {
    try {
      await signOut(auth);
    } catch {}
    setIsUnlocked(false);
    setApprovalStatus('unauthenticated');
    try {
      if (typeof window !== 'undefined') {
        window.sessionStorage.setItem('kashish_preview_manual_lock', 'true');
        window.localStorage.removeItem('kashish_unlocked_persist');
        window.sessionStorage.removeItem('kashishUnlocked');
      }
    } catch {}
  }, []);

  const resetScrollToTopInstant = useCallback(() => {
    if (typeof window === 'undefined') return;
    window.scrollTo(0, 0);
  }, []);

  // Synchronously reset scroll position whenever activeTab changes
  useLayoutEffect(() => {
    resetScrollToTopInstant();
  }, [activeTab, resetScrollToTopInstant]);

  const handleTabSelect = useCallback((
    tab: NavTab,
    updateHistory = true,
    direction: 'forward' | 'back' | 'neutral' = 'forward'
  ) => {
    if (isAdminOpenRef.current) {
      closeAdminPanel({ reason: 'tab_navigation' });
    }
    if (tab === activeTabRef.current) {
      window.scrollTo(0, 0);
      return;
    }
    if (updateHistory && typeof window !== 'undefined') {
      if (tab === 'home') {
        safeHistoryUpdate('push', { tab: 'home', isUnlocked: true });
      } else {
        safeHistoryUpdate('push', { tab, isUnlocked: true }, `#${tab}`);
      }
    }

    resetScrollToTopInstant();
    activeTabRef.current = tab;
    setNavDirection(direction);
    setActiveTab(tab);

    // Defer analytics/stats/progress writes slightly so section transition paints immediately at 60fps
    window.setTimeout(() => {
      incrementStat(`visit_${tab}`);
      trackSectionVisit(tab);
      logNativeActivity(`🚶 ${site.name} moved to <b>${tab}</b> section`);

      setProgress((prev) => {
        const currentSections = prev.sectionsOpened || [];
        const updatedSections = currentSections.includes(tab)
          ? currentSections
          : [...currentSections, tab];
        return {
          ...prev,
          lastVisitedSection: tab,
          sectionsOpened: updatedSections,
          lastActivityDate: new Date().toISOString(),
        };
      });
    }, 80);
  }, [resetScrollToTopInstant, site.name]);

  const playChimeDeferred = useCallback(() => {
    romanticAudio.playChime();
  }, []);

  const melodiesNavGesture = useGesture({
    hapticMs: 16,
    pressedScale: 0.93,
    onTrigger: useCallback(() => {
      handleTabSelect('melodies', true, 'forward');
    }, [handleTabSelect]),
    onDeferredEffect: playChimeDeferred,
  });

  const homeNavGesture = useGesture({
    hapticMs: 16,
    pressedScale: 0.93,
    onTrigger: useCallback(() => {
      handleTabSelect('home', true, activeTabRef.current === 'home' ? 'neutral' : 'back');
    }, [handleTabSelect]),
    onDeferredEffect: playChimeDeferred,
  });

  const roomsNavGesture = useGesture({
    hapticMs: 16,
    pressedScale: 0.93,
    onTrigger: useCallback(() => {
      handleTabSelect('rooms', true, 'forward');
    }, [handleTabSelect]),
    onDeferredEffect: playChimeDeferred,
  });

  const handleTabSelectRef = useRef(handleTabSelect);
  const activeTabRef = useRef(activeTab);
  const isAdminOpenRef = useRef(isAdminOpen);
  const isThemeModalOpenRef = useRef(isThemeModalOpen);
  useEffect(() => {
    handleTabSelectRef.current = handleTabSelect;
    activeTabRef.current = activeTab;
    isAdminOpenRef.current = isAdminOpen;
    isThemeModalOpenRef.current = isThemeModalOpen;
  });

  // Unified global back-navigation consumer (used by Android back button, popstate, and left-edge swipe-back gesture)
  useEffect(() => {
    if (typeof window === 'undefined') return;

    const consumeGlobalBack = (): boolean => {
      // 0. Block Back navigation while a compulsory overlay popup requires a button response
      if ((window as any).__kashishCompulsoryOverlayOpen === true) {
        triggerHaptic(35);
        return true;
      }

      // 1. Close top-level modals first (consuming internal Admin drawers/dialogs before closing AdminPanel)
      if (isAdminOpenRef.current) {
        if (typeof window.__kashishConsumeAdminBack === 'function' && window.__kashishConsumeAdminBack()) {
          return true;
        }
        closeAdminPanel();
        return true;
      }
      if (isThemeModalOpenRef.current) {
        setIsThemeModalOpen(false);
        return true;
      }

      // 2. Consume active Music Player or Prepare Exam sub-views first
      const consumeMusicBack = (window as any).__kashishConsumeMusicPlayerBack;
      if (typeof consumeMusicBack === 'function' && consumeMusicBack() === true) {
        return true;
      }
      const consumeExamBack = (window as any).__kashishConsumeExamBack;
      if (typeof consumeExamBack === 'function' && consumeExamBack() === true) {
        return true;
      }

      // 3. Navigate back across sub-rooms and root tabs with smooth liquid swipe-back transition
      const cur = activeTabRef.current;
      if (cur === 'home') {
        return false;
      }
      if (
        cur === 'prepare-exam' ||
        cur === 'gallery' ||
        cur === 'games' ||
        cur === 'secret-letter' ||
        cur === 'name-game' ||
        cur === 'theme' ||
        cur.startsWith('custom_tab_')
      ) {
        handleTabSelectRef.current('rooms', false, 'back');
        return true;
      }
      // From rooms, melodies, or cute-pic -> swipe back to home
      handleTabSelectRef.current('home', false, 'back');
      return true;
    };

    (window as any).__kashishConsumeBack = consumeGlobalBack;

    // Initialize root history state on mount without clobbering #admin route
    const currentTab = activeTab;
    const initialHash = window.location.hash || '';
    const isInitiallyAdmin = initialHash === '#admin' || initialHash.startsWith('#admin?') || isAdminOpenRef.current;
    if (!isInitiallyAdmin) {
      if (currentTab !== 'home') {
        safeHistoryUpdate('replace', { tab: 'home', isUnlocked: true });
        safeHistoryUpdate('push', { tab: currentTab, isUnlocked: true }, `#${currentTab}`);
      } else {
        safeHistoryUpdate('replace', { tab: 'home', isUnlocked: true });
      }
    }

    const handlePopState = (event: PopStateEvent) => {
      // 0. Block history pop dismissal while a compulsory overlay requires a button response
      if ((window as any).__kashishCompulsoryOverlayOpen === true) {
        triggerHaptic(35);
        safeHistoryUpdate('push', { tab: activeTabRef.current, isUnlocked: true }, `#${activeTabRef.current}`);
        return;
      }

      // 1. Close modals or Music Player sub-views first without leaving current tab
      if (isAdminOpenRef.current) {
        if (event.state?.bridgeTest) {
          return;
        }
        if (typeof window.__kashishConsumeAdminBack === 'function' && window.__kashishConsumeAdminBack()) {
          safeHistoryUpdate('push', { tab: activeTabRef.current, isUnlocked: true, admin: true }, '#admin');
          return;
        }
        closeAdminPanel({ reason: 'popstate_back' });
        safeHistoryUpdate('push', { tab: activeTabRef.current, isUnlocked: true }, `#${activeTabRef.current}`);
        return;
      }
      if (isThemeModalOpenRef.current) {
        setIsThemeModalOpen(false);
        safeHistoryUpdate('push', { tab: activeTabRef.current, isUnlocked: true }, `#${activeTabRef.current}`);
        return;
      }
      const consumeMusicBack = (window as any).__kashishConsumeMusicPlayerBack;
      if (typeof consumeMusicBack === 'function' && consumeMusicBack() === true) {
        safeHistoryUpdate('push', { tab: activeTabRef.current, isUnlocked: true }, `#${activeTabRef.current}`);
        return;
      }
      const consumeExamBack = (window as any).__kashishConsumeExamBack;
      if (typeof consumeExamBack === 'function' && consumeExamBack() === true) {
        safeHistoryUpdate('push', { tab: activeTabRef.current, isUnlocked: true }, `#${activeTabRef.current}`);
        return;
      }

      // 2. Identify destination tab from history state or URL hash
      const rawHash = window.location.hash.replace('#', '');
      const targetTab: NavTab =
        event.state?.tab ||
        (event.state?.kashishMusicSubView ? 'melodies' : rawHash ? (rawHash as NavTab) : 'home');

      // 3. Switch to target tab with liquid swipe-back transition
      handleTabSelectRef.current(targetTab, false, 'back');
    };

    // Velocity-based left-edge swipe-right gesture for mobile/WebView navigation:
    // allows quick flicks to navigate back smoothly while aborting immediately during vertical scrolling.
    let edgeStartX: number | null = null;
    let edgeStartY: number | null = null;
    let edgeStartTime = 0;
    let edgeSamples: Array<{ x: number; t: number }> = [];

    const resetEdgeSwipe = () => {
      edgeStartX = null;
      edgeStartY = null;
      edgeStartTime = 0;
      edgeSamples = [];
    };

    const handleEdgeTouchStart = (e: TouchEvent) => {
      if (e.touches.length !== 1) {
        resetEdgeSwipe();
        return;
      }
      const t = e.touches[0];
      // Trigger strictly from the far-left edge (0..22px) and ignore inputs/range sliders/horizontal scrollers
      if (t.clientX <= 22) {
        const targetEl = e.target as HTMLElement | null;
        if (
          targetEl &&
          targetEl.closest('input, textarea, select, [data-no-edge-swipe], .no-scrollbar') !== null
        ) {
          resetEdgeSwipe();
          return;
        }
        const now = performance.now();
        edgeStartX = t.clientX;
        edgeStartY = t.clientY;
        edgeStartTime = now;
        edgeSamples = [{ x: t.clientX, t: now }];
      } else {
        resetEdgeSwipe();
      }
    };

    const handleEdgeTouchMove = (e: TouchEvent) => {
      if (edgeStartX === null || edgeStartY === null || e.touches.length !== 1) return;
      const t = e.touches[0];
      const dx = t.clientX - edgeStartX;
      const absDy = Math.abs(t.clientY - edgeStartY);
      const now = performance.now();

      // Abort immediately if the user is performing standard vertical scrolling (or leftward drag)
      if (dx < -8 || (absDy > 20 && absDy > Math.max(10, dx) * 1.15)) {
        resetEdgeSwipe();
        return;
      }

      edgeSamples.push({ x: t.clientX, t: now });
      const cutoff = now - 115;
      while (edgeSamples.length > 2 && edgeSamples[0].t < cutoff) {
        edgeSamples.shift();
      }
    };

    const handleEdgeTouchEnd = (e: TouchEvent) => {
      if (edgeStartX === null || edgeStartY === null || e.changedTouches.length === 0) {
        resetEdgeSwipe();
        return;
      }
      const t = e.changedTouches[0];
      const now = performance.now();
      const dx = t.clientX - edgeStartX;
      const dy = Math.abs(t.clientY - edgeStartY);
      const elapsed = now - edgeStartTime;

      const anchor = edgeSamples[0] || { x: edgeStartX, t: edgeStartTime };
      const dt = Math.max(12, now - anchor.t);
      const velocityX = (t.clientX - anchor.x) / dt; // px/ms

      resetEdgeSwipe();

      const isFastFlick = dx >= 38 && velocityX >= 0.42 && dx > dy * 1.5 && elapsed < 420;
      const isFullDrag = dx >= 84 && dy < 48 && dx > dy * 1.8 && elapsed < 750;

      if (isFastFlick || isFullDrag) {
        if (consumeGlobalBack()) {
          triggerHaptic(18);
        }
      }
    };

    window.addEventListener('popstate', handlePopState);
    window.addEventListener('touchstart', handleEdgeTouchStart, { passive: true });
    window.addEventListener('touchmove', handleEdgeTouchMove, { passive: true });
    window.addEventListener('touchend', handleEdgeTouchEnd, { passive: true });
    window.addEventListener('touchcancel', resetEdgeSwipe, { passive: true });
    return () => {
      delete (window as any).__kashishConsumeBack;
      window.removeEventListener('popstate', handlePopState);
      window.removeEventListener('touchstart', handleEdgeTouchStart);
      window.removeEventListener('touchmove', handleEdgeTouchMove);
      window.removeEventListener('touchend', handleEdgeTouchEnd);
      window.removeEventListener('touchcancel', resetEdgeSwipe);
    };
  }, [closeAdminPanel]);

  // Digital Hug Action: Increments hug count and saves
  const handleSendHug = useCallback(() => {
    triggerHaptic(40);
    showNativeToast(`Warm Hug Sent! 🫂💖`);
    logNativeActivity(`🫂 ${site.name} sent a warm hug!`);
    incrementStat('hugs');
    setProgress((prev) => ({
      ...prev,
      hugCount: prev.hugCount + 1,
      lastActivityDate: new Date().toISOString(),
    }));
  }, [site.name]);

  // Game Victory Tracker
  const handleGameWin = () => {
    triggerHaptic(50);
    showNativeToast("Mini-Game Won! 💖🏆");
    logNativeActivity(`🎮 ${site.name} completed a Mini-Game!`);
    setProgress((prev) => ({
      ...prev,
      games: {
        ...prev.games,
        played: (prev.games.played || 0) + 1,
        wins: prev.games.wins + 1,
      },
      lastActivityDate: new Date().toISOString(),
    }));
  };

  // High Score Tracker
  const handleUpdateHighScore = (game: string, score: number) => {
    if (game.toLowerCase().includes('quiz')) {
      logNativeActivity("🎮 Kashish completed the Quiz Game with score: " + score);
    } else {
      logNativeActivity("🎮 Kashish completed the " + game + " Game with score: " + score);
    }
    setProgress((prev) => {
      const current = prev.games.highScores[game] || 0;
      const nextScore = Math.max(current, score);
      return {
        ...prev,
        games: {
          ...prev.games,
          played: (prev.games.played || 0) + 1,
          highScores: {
            ...prev.games.highScores,
            [game]: nextScore,
          },
        },
        lastActivityDate: new Date().toISOString(),
      };
    });
  };

  // Secret Letter Unlock (triggered strictly upon entering correct password)
  const handleUnlockSecretLetter = () => {
    triggerHaptic(40);
    showNativeToast("Letter Unlocked! 💌");
    logNativeActivity("💌 Kashish opened Secret Letter: A Letter For You");
    setProgress((prev) => ({
      ...prev,
      secretLetterOpened: true,
      lastActivityDate: new Date().toISOString(),
    }));
  };


  // Storage Settings: Toggle Save
  const handleToggleSaveEnabled = (enabled: boolean) => {
    setProgress((prev) => ({
      ...prev,
      saveEnabled: enabled,
    }));
  };

  const isHomeTab = activeTab === 'home';
  const isRoomsTab = activeTab === 'rooms';
  const isMelodiesTab = activeTab === 'melodies';
  const hasVisitedHomeRef = useRef<boolean>(isHomeTab);
  const hasVisitedRoomsRef = useRef<boolean>(isRoomsTab);
  const hasVisitedMelodiesRef = useRef<boolean>(isMelodiesTab);
  if (isHomeTab) hasVisitedHomeRef.current = true;
  if (isRoomsTab) hasVisitedRoomsRef.current = true;
  if (isMelodiesTab) hasVisitedMelodiesRef.current = true;

  return (
    <div
      style={{ backgroundColor: 'var(--bg)', color: 'var(--text)' }}
      className="min-h-screen min-h-[100dvh] relative font-sans selection:bg-rose-200 selection:text-rose-900"
    >
      {/* Background Floating Hearts, Rose Petals and Twinkling Stars (unmounted on Melodies & paused while full-screen modals/skeleton are active) */}
      {activeTab !== 'melodies' && (
        <BackgroundEffects
          isDarkMode={isDarkMode}
          isPaused={isAdminOpen || isThemeModalOpen || approvalStatus === 'loading'}
        />
      )}

      {/* Floating Success Banner when update is confirmed */}
      {updateSuccessBanner && (
        <div className="fixed top-3 left-1/2 -translate-x-1/2 z-[1600] max-w-sm w-[92%] px-4 py-2.5 rounded-2xl bg-emerald-600/95 text-white border border-emerald-400 shadow-xl flex items-center gap-2.5 text-xs font-bold animate-in fade-in slide-in-from-top-4">
          <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-200" />
          <span className="truncate">{updateSuccessBanner}</span>
        </div>
      )}

      {/* Mandatory APK Update Gate (blocks app usage until updated APK is installed) */}
      {(() => {
        const isAdminViewer =
          auth.currentUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase();
        if (isAdminViewer && !site.apkApplyToWeb) return null;

        const runningInApk = isNativeApp();
        if (!runningInApk && !site.apkApplyToWeb) return null;

        // Determine actual downloadable APK release version
        const ciVer = liveReleaseApk?.version || '';
        const ciCode = liveReleaseApk?.versionCode;
        const adminVer = site.apkLatestVersion || '2.4.0';

        // Check if admin has set a custom download URL with an explicitly specified higher apkLatestVersion
        const hasCustomDownloadUrl =
          !!(site.apkDownloadUrl && site.apkDownloadUrl.trim() &&
             (!liveReleaseApk?.apkUrl || site.apkDownloadUrl.trim() !== liveReleaseApk.apkUrl.trim()));

        // Primary downloadable target comes from live release metadata (Kashishhh.apk on GitHub)
        let effectiveTargetVer = ciVer || adminVer;
        let effectiveTargetCode = ciCode;

        if (hasCustomDownloadUrl && adminVer && isVersionOlder(effectiveTargetVer, adminVer)) {
          effectiveTargetVer = adminVer;
        }

        // Robust version comparison using both semantic version and versionCode
        const needsUpdateByVersion = isVersionOlder(
          installedApkVer,
          effectiveTargetVer,
          installedApkCode,
          effectiveTargetCode
        );

        const shouldBlockForUpdate =
          (site.apkUpdateRequired && (needsUpdateByVersion || site.apkApplyToWeb)) ||
          (site.apkAutoUpdateOnPush && runningInApk && needsUpdateByVersion);

        if (!shouldBlockForUpdate) return null;

        const apkFileName = liveReleaseApk?.apkName || `Kashishhh-v${effectiveTargetVer}.apk`;
        const customUrl = site.apkDownloadUrl?.trim() || '';
        const isLegacyDefaultUrl =
          !customUrl ||
          customUrl.includes('sivam1100-creator/Kashish-World') ||
          customUrl.endsWith('/releases/download/latest-apk/Kashishhh.apk');

        const downloadUrl =
          (!isLegacyDefaultUrl ? customUrl : '') ||
          liveReleaseApk?.apkUrl ||
          `https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/${apkFileName}`;

        return (
          <div className="fixed inset-0 z-[1550] bg-[#12071a]/98 backdrop-blur-xl text-white flex flex-col items-center justify-center p-6 text-center select-none">
            <div className="max-w-md w-full rounded-3xl border border-pink-500/40 bg-gradient-to-b from-[#250f32] to-[#15071e] p-6 sm:p-7 shadow-[0_0_55px_rgba(244,63,94,0.32)] space-y-5">
              <div className="relative mx-auto w-24 h-24 rounded-full p-1 bg-gradient-to-tr from-pink-500 via-rose-400 to-amber-300 shadow-lg">
                <img
                  src="/apple-touch-icon.png"
                  alt="Kashishhh"
                  className="w-full h-full rounded-full object-cover"
                />
                <span className="absolute -bottom-1 -right-1 w-8 h-8 rounded-full bg-rose-500 border-2 border-[#15071e] flex items-center justify-center shadow">
                  <Download className="w-4 h-4 text-white" />
                </span>
              </div>

              <div className="space-y-2">
                <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-wider bg-pink-500/20 text-pink-300 border border-pink-400/30">
                  Mandatory App Update · v{effectiveTargetVer}
                </span>
                <h2 className="font-serif text-2xl sm:text-3xl font-bold text-white">
                  {site.apkUpdateTitle || 'New Update Available for Kashishhh 💖'}
                </h2>
                <p className="text-xs sm:text-sm text-pink-100/85 leading-relaxed whitespace-pre-line">
                  {site.apkUpdateNotes ||
                    'A new version of your special app is ready! Please download & install the update below to continue.'}
                </p>
              </div>

              <div className="rounded-2xl bg-white/5 border border-pink-400/20 px-4 py-2.5 flex items-center justify-between text-xs text-pink-200/90">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-amber-400/80" />
                  Installed: v{installedApkVer}{installedApkCode ? ` (#${installedApkCode})` : ''}
                </span>
                <span className="flex items-center gap-1.5 font-bold text-emerald-300">
                  <span className="w-2 h-2 rounded-full bg-emerald-400" />
                  New: v{effectiveTargetVer}{effectiveTargetCode ? ` (#${effectiveTargetCode})` : ''}
                </span>
              </div>

              {isUpdatingApk ? (
                <div className="space-y-3 p-3.5 rounded-2xl bg-pink-500/15 border border-pink-500/30 text-xs text-pink-100">
                  <div className="flex items-center justify-center gap-2 font-bold text-pink-200">
                    <span className="w-2.5 h-2.5 rounded-full bg-pink-400 animate-ping" />
                    <span>
                      {apkDownloadStatus === 'installing'
                        ? 'Opening Android Installer...'
                        : apkDownloadStatus === 'permission_needed'
                          ? 'Allow Install Permission'
                          : apkDownloadMsg || `Downloading ${apkFileName}...`}
                    </span>
                  </div>
                  <div className="w-full h-2 rounded-full bg-white/10 overflow-hidden">
                    <div
                      className="h-full bg-gradient-to-r from-pink-500 to-rose-400 transition-[width] duration-200"
                      style={{ width: `${Math.max(4, Math.min(100, apkDownloadPercent))}%` }}
                    />
                  </div>
                  <p className="text-[11px] text-pink-200/85 leading-snug">
                    {apkDownloadStatus === 'permission_needed'
                      ? 'Enable "Allow from this source" in Settings, then tap Re-download below.'
                      : `Downloading directly inside app (${apkDownloadPercent}%). Installer will open automatically when ready.`}
                  </p>

                  <button
                    type="button"
                    disabled={manualCheckingUpdate}
                    onClick={async () => {
                      setManualCheckingUpdate(true);
                      const curVer = getInstalledAppVersion();
                      const curCode = getInstalledAppVersionCode();
                      setInstalledApkVer(curVer);
                      setInstalledApkCode(curCode);
                      const info = await fetchLatestReleaseApkInfo(true);
                      if (info) setLiveReleaseApk(info);
                      setManualCheckingUpdate(false);
                      const checkTargetVer = info?.version || effectiveTargetVer;
                      const checkTargetCode = info?.versionCode || effectiveTargetCode;
                      if (!isVersionOlder(curVer, checkTargetVer, curCode, checkTargetCode)) {
                        setIsUpdatingApk(false);
                        showNativeToast(`🎉 Welcome to v${curVer}! Update verified.`);
                      } else {
                        showNativeToast(`Currently still on v${curVer}. Please tap ${apkFileName} in Downloads to install.`);
                      }
                    }}
                    className="w-full py-2.5 px-4 rounded-xl font-bold text-xs text-white bg-gradient-to-r from-emerald-500 to-teal-600 shadow-md flex items-center justify-center gap-2 cursor-pointer active:scale-95 transition-all"
                  >
                    <RefreshCw className={`w-3.5 h-3.5 ${manualCheckingUpdate ? 'animate-spin' : ''}`} />
                    <span>{manualCheckingUpdate ? 'Verifying Installation...' : 'I Installed It · Verify & Open App'}</span>
                  </button>

                  <button
                    type="button"
                    onClick={() => {
                      openApkDownloadUrl(downloadUrl, apkFileName);
                    }}
                    className="text-[10px] text-pink-300 hover:text-white underline cursor-pointer block mx-auto pt-0.5"
                  >
                    Tap here to re-download if download didn&apos;t start
                  </button>
                </div>
              ) : (
                <div className="space-y-2.5 pt-1">
                  <button
                    type="button"
                    onClick={() => {
                      setIsUpdatingApk(true);
                      setApkDownloadPercent(0);
                      setApkDownloadStatus('downloading');
                      setApkDownloadMsg('Starting download...');
                      const started = openApkDownloadUrl(downloadUrl, apkFileName);
                      if (!started) setIsUpdatingApk(false);
                    }}
                    className="w-full py-3.5 px-5 rounded-2xl font-bold text-sm sm:text-base text-white bg-gradient-to-r from-pink-500 via-rose-500 to-pink-600 shadow-[0_8px_25px_rgba(244,63,94,0.45)] flex items-center justify-center gap-2 cursor-pointer active:scale-95 transition-transform"
                  >
                    <Download className="w-5 h-5" />
                    <span>Download & Update Now ({apkFileName})</span>
                  </button>

                  <button
                    type="button"
                    disabled={manualCheckingUpdate}
                    onClick={async () => {
                      setManualCheckingUpdate(true);
                      const curVer = getInstalledAppVersion();
                      const curCode = getInstalledAppVersionCode();
                      setInstalledApkVer(curVer);
                      setInstalledApkCode(curCode);
                      const info = await fetchLatestReleaseApkInfo(true);
                      if (info) setLiveReleaseApk(info);
                      setManualCheckingUpdate(false);
                      const checkTargetVer = info?.version || effectiveTargetVer;
                      const checkTargetCode = info?.versionCode || effectiveTargetCode;
                      if (!isVersionOlder(curVer, checkTargetVer, curCode, checkTargetCode)) {
                        showNativeToast(`🎉 App is already on latest v${curVer}!`);
                      } else {
                        showNativeToast(`Update available: v${checkTargetVer}. Tap Download & Update.`);
                      }
                    }}
                    className="w-full py-2.5 px-4 rounded-xl text-xs font-semibold text-pink-200/80 hover:text-white bg-white/5 hover:bg-white/10 border border-white/10 flex items-center justify-center gap-1.5 cursor-pointer transition-colors"
                  >
                    <RefreshCw className={`w-3.5 h-3.5 ${manualCheckingUpdate ? 'animate-spin' : ''}`} />
                    <span>{manualCheckingUpdate ? 'Checking...' : 'Already Installed Update? Tap to Refresh'}</span>
                  </button>
                </div>
              )}
            </div>
          </div>
        );
      })()}

      {/* Maintenance Mode Gate (for non-admin users, with optional Updated APK / Action Link Button) */}
      {site.maintenanceMode && authUser?.email?.toLowerCase() !== ADMIN_EMAIL.toLowerCase() && (
        <div className="fixed inset-0 z-[1500] bg-[#12071a]/98 backdrop-blur-xl text-white flex flex-col items-center justify-center p-6 text-center select-none">
          <div className="max-w-md w-full rounded-3xl border border-pink-500/35 bg-gradient-to-b from-[#230e2e] to-[#16081f] p-6 sm:p-7 shadow-[0_0_50px_rgba(244,63,94,0.28)] space-y-5">
            <div className="relative mx-auto w-24 h-24 rounded-full p-1 bg-gradient-to-tr from-pink-500 via-rose-400 to-amber-300 shadow-lg">
              <img
                src="/apple-touch-icon.png"
                alt="Kashishhh"
                className="w-full h-full rounded-full object-cover"
              />
              <span className="absolute -bottom-1 -right-1 w-8 h-8 rounded-full bg-rose-500 border-2 border-[#16081f] flex items-center justify-center shadow">
                <Heart className="w-4 h-4 text-white fill-white" />
              </span>
            </div>

            <div className="space-y-2">
              <h2 className="font-serif text-2xl sm:text-3xl font-bold text-white">
                {site.name}
              </h2>
              <p className="text-xs sm:text-sm text-pink-100/85 leading-relaxed whitespace-pre-line">
                {site.maintenanceMessage}
              </p>
            </div>

            {site.maintenanceLinkUrl && site.maintenanceLinkUrl.trim().length > 0 && (
              <div className="pt-2">
                <button
                  type="button"
                  onClick={() => openApkDownloadUrl(site.maintenanceLinkUrl.trim())}
                  className="w-full py-3.5 px-5 rounded-2xl font-bold text-sm sm:text-base text-white bg-gradient-to-r from-pink-500 via-rose-500 to-pink-600 shadow-[0_8px_25px_rgba(244,63,94,0.45)] flex items-center justify-center gap-2 cursor-pointer active:scale-95 transition-transform"
                >
                  <Download className="w-5 h-5" />
                  <span>
                    {site.maintenanceLinkLabel?.trim() || 'Download Updated App (Kashishhh.apk) 💖'}
                  </span>
                </button>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Initial Auth Skeleton OR Lock Page OR Main Website */}
      {(() => {
        if (approvalStatus === 'loading') {
          return <HomeShellSkeleton />;
        }
        const isForceLockedForUser = Boolean(
          site.forceLock &&
            !forceLockBypassed &&
            authUser?.email?.toLowerCase() !== ADMIN_EMAIL.toLowerCase()
        );
        return !isUnlocked || approvalStatus !== 'approved' || isForceLockedForUser ? (
          <Suspense fallback={<HomeShellSkeleton />}>
            <NostalgicLockScreen
              name={site.name}
              lockPhotoUrl={site.lockPhotoUrl}
              expectedPassword={site.entryPassword}
              expectedHash={site.entryLockHash}
              hintText={site.entryLockHint}
              placeholder={site.entryPlaceholder}
              onUnlock={handleUnlock}
              isDarkMode={isDarkMode}
              onToggleDarkMode={handleToggleDarkMode}
              approvalStatus={approvalStatus}
              currentUserEmail={authUser?.email}
              currentUserName={authUser?.displayName}
              onSignOutUser={handleLockAgain}
              onShowAdmin={
                authUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase() ||
                isAiStudioPreviewEnv()
                  ? handleOpenAdmin
                  : undefined
              }
              isForceLocked={isForceLockedForUser}
              onForceLockPasscodeUnlock={() => setForceLockBypassed(true)}
            />
          </Suspense>
        ) : (
        /* Main Website: Created only after correct unlock */
        <div
          style={{ paddingTop: 'calc(3.5rem + env(safe-area-inset-top, 0px))' }}
          className="relative z-10 w-full max-w-full overflow-x-clip min-h-screen min-h-[100dvh] flex flex-col justify-between"
        >
          {/* Top Bar Navigation */}
          <Navbar
            name={site.name}
            activeTab={activeTab}
            onSelectTab={handleTabSelect}
            isDarkMode={isDarkMode}
            onToggleDarkMode={handleToggleDarkMode}
            currentTheme={appTheme}
            onOpenThemeModal={handleOpenThemeModal}
            onReopenEnvelope={handleLockAgain}
            onShowAdmin={handleOpenAdmin}
          />

          {/* Main Content Area */}
          <main
            className={
              activeTab === 'melodies'
                ? 'flex-1 w-full min-w-0'
                : 'flex-1 max-w-4xl mx-auto w-full min-w-0 px-3 sm:px-6 pt-3 sm:pt-4 pb-24 sm:pb-28'
            }
          >
            {/* Full-Page Persistent In-App YouTube Music & Video Studio (lazy-loaded only once Melodies is opened; stays alive in background afterwards) */}
            {hasVisitedMelodiesRef.current && (
              <Suspense fallback={activeTab === 'melodies' ? <SectionSuspenseFallback /> : null}>
                <DarlingMusicPlayer
                  activeTab={activeTab}
                  recipientName={site.name}
                  userId={authUser?.uid || 'guest'}
                  currentTheme={appTheme}
                />
              </Suspense>
            )}

            {/* Persistent Code-Split Home & Rooms views with dedicated Skeleton Fallbacks */}
            {hasVisitedHomeRef.current && (
              <div
                style={{
                  display: isHomeTab ? 'block' : 'none',
                  contain: 'layout style',
                }}
                aria-hidden={!isHomeTab}
                className={
                  isHomeTab
                    ? navDirection === 'back'
                      ? 'swipe-enter-back'
                      : navDirection === 'forward'
                        ? 'swipe-enter-forward'
                        : 'section-fade-slide'
                    : ''
                }
              >
                <Suspense fallback={<HomeSectionSkeleton variant="home" />}>
                  <HomeSection
                    name={site.name}
                    birthday={site.birthday}
                    favouriteSong={site.favouriteSong}
                    favouriteColour={site.favouriteColour}
                    onNavigate={handleTabSelect}
                    isDarkMode={isDarkMode}
                    hugCount={progress.hugCount}
                    onSendHug={handleSendHug}
                    viewMode="home"
                    isActive={isHomeTab}
                  />
                </Suspense>
              </div>
            )}

            {hasVisitedRoomsRef.current && (
              <div
                style={{
                  display: isRoomsTab ? 'block' : 'none',
                  contain: 'layout style',
                }}
                aria-hidden={!isRoomsTab}
                className={
                  isRoomsTab
                    ? navDirection === 'back'
                      ? 'swipe-enter-back'
                      : navDirection === 'forward'
                        ? 'swipe-enter-forward'
                        : 'section-fade-slide'
                    : ''
                }
              >
                <Suspense fallback={<HomeSectionSkeleton variant="rooms" />}>
                  <HomeSection
                    name={site.name}
                    birthday={site.birthday}
                    favouriteSong={site.favouriteSong}
                    favouriteColour={site.favouriteColour}
                    onNavigate={handleTabSelect}
                    isDarkMode={isDarkMode}
                    hugCount={progress.hugCount}
                    onSendHug={handleSendHug}
                    viewMode="rooms"
                    isActive={isRoomsTab}
                  />
                </Suspense>
              </div>
            )}

            {!isHomeTab && !isRoomsTab && activeTab !== 'melodies' && (
              <div
                key={activeTab}
                className={
                  navDirection === 'back'
                    ? 'swipe-enter-back'
                    : navDirection === 'forward'
                      ? 'swipe-enter-forward'
                      : 'section-fade-slide'
                }
              >
              <Suspense fallback={<SectionSuspenseFallback />}>
              {activeTab === 'prepare-exam' &&
                (site.features?.prepareExam !== false ? (
                  <PrepareExamSection
                    onBack={() => handleTabSelect('rooms', true, 'back')}
                  />
                ) : (
                  <div className="max-w-md mx-auto my-12 p-6 rounded-3xl border text-center space-y-3" style={{ backgroundColor: 'var(--card)', borderColor: 'var(--card-border)' }}>
                    <p className="text-sm font-semibold" style={{ color: 'var(--text)' }}>
                      Prepare Your Exam section is currently paused.
                    </p>
                    <button
                      type="button"
                      onClick={() => handleTabSelect('rooms')}
                      className="px-4 py-2 rounded-full text-xs font-bold text-white cursor-pointer"
                      style={{ backgroundColor: 'var(--accent)' }}
                    >
                      Back to Rooms
                    </button>
                  </div>
                ))}

              {activeTab === 'gallery' && (
                <GallerySection
                  name={site.name}
                  isDarkMode={isDarkMode}
                  onBack={() => handleTabSelect('rooms')}
                />
              )}

              {activeTab === 'games' &&
                (site.features?.games !== false ? (
                  <GamesSection
                    name={site.name}
                    compliments={site.compliments}
                    isDarkMode={isDarkMode}
                    onGameWin={handleGameWin}
                    onUpdateHighScore={handleUpdateHighScore}
                  />
                ) : (
                  <div className="max-w-md mx-auto my-12 p-6 rounded-3xl border text-center space-y-3" style={{ backgroundColor: 'var(--card)', borderColor: 'var(--card-border)' }}>
                    <p className="text-sm font-semibold" style={{ color: 'var(--text)' }}>
                      Mini-Games section is currently paused.
                    </p>
                    <button
                      type="button"
                      onClick={() => handleTabSelect('rooms')}
                      className="px-4 py-2 rounded-full text-xs font-bold text-white cursor-pointer"
                      style={{ backgroundColor: 'var(--accent)' }}
                    >
                      Back to Rooms
                    </button>
                  </div>
                ))}

              {activeTab === 'cute-pic' &&
                (site.features?.galleryUpload !== false ? (
                  <CutePicSection onBack={() => handleTabSelect('home')} />
                ) : (
                  <div className="max-w-md mx-auto my-12 p-6 rounded-3xl border text-center space-y-3" style={{ backgroundColor: 'var(--card)', borderColor: 'var(--card-border)' }}>
                    <p className="text-sm font-semibold" style={{ color: 'var(--text)' }}>
                      Photo upload is currently paused.
                    </p>
                    <button
                      type="button"
                      onClick={() => handleTabSelect('home')}
                      className="px-4 py-2 rounded-full text-xs font-bold text-white cursor-pointer"
                      style={{ backgroundColor: 'var(--accent)' }}
                    >
                      Back to Home
                    </button>
                  </div>
                ))}

              {activeTab === 'secret-letter' && (
                <SecretLetterSection
                  name={site.name}
                  passwordHash=""
                  passwordHint={site.passwordHint}
                  personalMessage={site.personalMessage}
                  isDarkMode={isDarkMode}
                  onUnlockLetter={handleUnlockSecretLetter}
                />
              )}

              {activeTab === 'name-game' && (
                <NameGameSection name={site.name} isDarkMode={isDarkMode} />
              )}

              {activeTab === 'theme' && (
                <ThemeSection
                  currentTheme={appTheme}
                  onSelectTheme={handleSelectThemeSmooth}
                  recipientName={site.name}
                />
              )}
              </Suspense>

            {activeTab.startsWith('custom_tab_') && (() => {
              const tabMeta = (site.customTabs || []).find((t) => t.id === activeTab);
              return (
                <div className="space-y-4 py-2">
                  {tabMeta && (
                    <div
                      style={{
                        backgroundColor: 'var(--card)',
                        borderColor: 'var(--card-border)',
                      }}
                      className="p-5 sm:p-6 rounded-3xl border text-center space-y-1.5 shadow-xs"
                    >
                      <div className="text-3xl mb-1">{tabMeta.emoji || '✨'}</div>
                      <h2 className="font-serif text-xl sm:text-2xl font-bold text-[var(--text)]">
                        {tabMeta.label}
                      </h2>
                      {tabMeta.subtitle && (
                        <p className="text-xs sm:text-sm text-[var(--text-soft)]">
                          {tabMeta.subtitle}
                        </p>
                      )}
                    </div>
                  )}
                  <Suspense fallback={<SectionSuspenseFallback />}>
                    <DynamicSlot
                      slotId={activeTab}
                      onNavigate={handleTabSelect}
                      isDarkMode={isDarkMode}
                    />
                  </Suspense>
                </div>
              );
            })()}

            {(() => {
              return (
                <div className="pt-8 pb-4 text-center">
                  <button
                    onClick={() => handleTabSelect('rooms')}
                    className="inline-flex items-center gap-2 px-6 py-3 rounded-full border text-sm font-bold shadow-md cursor-pointer transition-transform active:scale-95 hover:scale-105"
                    style={{
                      backgroundColor: 'var(--card-subtle)',
                      borderColor: 'var(--card-border)',
                      color: 'var(--accent)',
                    }}
                  >
                    <LayoutGrid className="w-4 h-4" />
                    <span>Back to Rooms</span>
                  </button>
                </div>
              );
            })()}
              </div>
            )}
          </main>

          {/* Fixed Android-Style Bottom Icon Navigation Bar (Melodies • Home • Rooms) */}
          {(() => {
            const isMelodiesActive = activeTab === 'melodies';
            const isHomeActive = activeTab === 'home';
            const isRoomsActive =
              activeTab === 'rooms' ||
              (activeTab !== 'home' && activeTab !== 'melodies');

            if (isKeyboardOpen && !isMelodiesActive) return null;

            return (
              <nav
                aria-label="Primary Bottom Navigation"
                data-player-morph-nav="true"
                style={{
                  paddingBottom: 'env(safe-area-inset-bottom, 0px)',
                  backgroundColor: 'var(--nav-bg)',
                  borderColor: 'var(--card-border)',
                  transform: 'translate3d(0, calc(var(--kashish-player-morph, 0) * 105%), 0)',
                  transition:
                    'var(--kashish-player-transition, transform 210ms cubic-bezier(0.22, 1, 0.36, 1))',
                  willChange: 'transform',
                  backfaceVisibility: 'hidden',
                  contain: 'layout style paint',
                  overscrollBehavior: 'none',
                  touchAction: 'manipulation',
                }}
                className="fixed bottom-0 left-0 right-0 z-[135] w-full border-t select-none"
              >
                <div className={`max-w-lg mx-auto h-14 px-4 grid ${site.features?.music !== false ? 'grid-cols-3' : 'grid-cols-2'} items-center justify-items-center`}>
                  {/* Melodies (Icon Only) */}
                  {site.features?.music !== false && (
                    <button
                      type="button"
                      {...melodiesNavGesture}
                      title="Melodies"
                      aria-label="Melodies"
                      aria-current={isMelodiesActive ? 'page' : undefined}
                      style={{
                        color: isMelodiesActive
                          ? 'var(--accent)'
                          : 'var(--text-soft)',
                        backgroundColor: isMelodiesActive
                          ? 'var(--ytm-accent-soft)'
                          : 'transparent',
                        transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1), background-color 110ms ease-out, color 110ms ease-out',
                      }}
                      className="w-20 h-11 rounded-full flex items-center justify-center cursor-pointer touch-manipulation shrink-0"
                    >
                      <Music className="w-5.5 h-5.5 shrink-0" />
                    </button>
                  )}

                  {/* Home (Icon Only) */}
                  <button
                    type="button"
                    {...homeNavGesture}
                    title="Home"
                    aria-label="Home"
                    aria-current={isHomeActive ? 'page' : undefined}
                    style={{
                      backgroundColor: isHomeActive
                        ? 'var(--ytm-accent-soft)'
                        : 'transparent',
                      color: isHomeActive
                        ? 'var(--accent)'
                        : 'var(--text-soft)',
                      transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1), background-color 110ms ease-out, color 110ms ease-out',
                    }}
                    className="w-20 h-11 rounded-full flex items-center justify-center cursor-pointer touch-manipulation shrink-0"
                  >
                    <Home className="w-5.5 h-5.5 shrink-0" />
                  </button>

                  {/* Rooms (Icon Only) */}
                  <button
                    type="button"
                    {...roomsNavGesture}
                    title="Rooms"
                    aria-label="Rooms"
                    aria-current={isRoomsActive ? 'page' : undefined}
                    style={{
                      color: isRoomsActive
                        ? 'var(--accent)'
                        : 'var(--text-soft)',
                      backgroundColor: isRoomsActive
                        ? 'var(--ytm-accent-soft)'
                        : 'transparent',
                      transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1), background-color 110ms ease-out, color 110ms ease-out',
                    }}
                    className="w-20 h-11 rounded-full flex items-center justify-center cursor-pointer touch-manipulation shrink-0"
                  >
                    <LayoutGrid className="w-5.5 h-5.5 shrink-0" />
                  </button>
                </div>
              </nav>
            );
          })()}

          {/* Real-Time Notifications & Truecaller-Style Overlay Popups */}
          <Suspense fallback={null}>
            <LiveOverlaysAndNotifications
              onNavigate={handleTabSelect}
              defaultCallNumber={site.callPhoneNumber || '9817905531'}
            />
          </Suspense>
        </div>
        );
      })()}

      {/* Theme Settings Popup Modal (lazy-loaded, mounted only when opened) */}
      {isThemeModalOpen && (
        <Suspense fallback={null}>
          <ThemeModal
            isOpen={isThemeModalOpen}
            onClose={() => setIsThemeModalOpen(false)}
            currentTheme={appTheme}
            onSelectTheme={handleSelectThemeSmooth}
            recipientName={site.name}
          />
        </Suspense>
      )}

      {/* Full-Screen Kashish Control Center (owner email on Web & APK, lazy-loaded & mounted only when open) */}
      {isAdminOpen &&
        (authUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase() ||
          (!authUser && (isNativeApp() || isAiStudioPreviewEnv()) && approvalStatus !== 'loading')) && (
          <Suspense fallback={<SectionSuspenseFallback />}>
            <AdminPanel
              isOpen={isAdminOpen}
              onClose={closeAdminPanel}
            />
          </Suspense>
        )}
    </div>
  );
}
