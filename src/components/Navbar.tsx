import React, { memo, useCallback } from 'react';
import { CONFIG } from '../config';
import { isNativeApp } from '../androidBridge';
import {
  Home,
  Sun,
  Moon,
  ArrowLeft,
  ShieldCheck,
} from 'lucide-react';
import { auth, ADMIN_EMAIL } from '../firebase';
import type { AppThemeId } from './ThemeSection';
import { useGesture } from '../hooks/useGesture';

export type NavTab =
  | 'home'
  | 'melodies'
  | 'rooms'
  | 'gallery'
  | 'games'
  | 'cute-pic'
  | 'secret-letter'
  | 'name-game'
  | 'theme'
  | `custom_tab_${string}`;

interface NavbarProps {
  name: string;
  activeTab: NavTab;
  onSelectTab: (tab: NavTab) => void;
  isDarkMode: boolean;
  onToggleDarkMode: (origin?: React.MouseEvent<HTMLElement>) => void;
  currentTheme?: AppThemeId;
  onOpenThemeModal?: () => void;
  onReopenEnvelope?: () => void;
  onShowAdmin: () => void;
}

export const Navbar: React.FC<NavbarProps> = memo(({
  name,
  activeTab,
  onSelectTab,
  isDarkMode,
  onToggleDarkMode,
  currentTheme = 'default',
  onOpenThemeModal,
  onReopenEnvelope,
  onShowAdmin,
}) => {
  const isSubRoom =
    activeTab !== 'home' && activeTab !== 'melodies' && activeTab !== 'rooms';

  const brandGesture = useGesture({
    hapticMs: 16,
    pressedScale: 0.96,
    onTrigger: useCallback(() => {
      onSelectTab('home');
      window.scrollTo(0, 0);
    }, [onSelectTab]),
  });

  const backGesture = useGesture({
    hapticMs: 16,
    pressedScale: 0.94,
    onTrigger: useCallback(() => {
      onSelectTab(isSubRoom ? 'rooms' : 'home');
      window.scrollTo(0, 0);
    }, [isSubRoom, onSelectTab]),
  });

  const themeToggleGesture = useGesture({
    hapticMs: 18,
    pressedScale: 0.92,
    onTrigger: useCallback(
      (e) => {
        onToggleDarkMode(e as React.MouseEvent<HTMLElement>);
      },
      [onToggleDarkMode]
    ),
  });

  const adminGesture = useGesture({
    hapticMs: 22,
    pressedScale: 0.94,
    onTrigger: useCallback(() => {
      onShowAdmin();
    }, [onShowAdmin]),
  });

  return (
    <header
      style={{
        backgroundColor: 'var(--nav-bg)',
        borderColor: 'var(--card-border)',
        color: 'var(--text)',
        paddingTop: 'env(safe-area-inset-top, 0px)',
        transform: 'translate3d(0, 0, 0)',
        backfaceVisibility: 'hidden',
        contain: 'layout style paint',
        overscrollBehavior: 'none',
        touchAction: 'manipulation',
      }}
      className="fixed top-0 left-0 right-0 z-[90] w-full border-b shadow-xs select-none"
    >
      <div className="max-w-5xl mx-auto px-2 sm:px-4 h-14 flex items-center justify-between gap-1.5 sm:gap-2 flex-nowrap">
        {/* Left Side: Fixed-slot Brand Logo + Back to Rooms pill (when inside a sub-room) */}
        <div className="flex items-center gap-1.5 sm:gap-2 min-w-0 flex-1">
          {/* Brand Wordmark Pill Button (pinned at exact left position across all pages) */}
          <button
            type="button"
            {...brandGesture}
            style={{
              backgroundColor: 'var(--card-subtle)',
              borderColor: 'var(--card-border)',
              color: 'var(--text)',
              transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1)',
            }}
            className="flex items-center gap-1.5 sm:gap-2 pl-1 pr-3 sm:pl-1.5 sm:pr-3.5 h-9 rounded-full border shadow-xs group text-left cursor-pointer touch-manipulation select-none min-w-0 max-w-full hover:border-amber-400/60"
            aria-label={`${name}'s World home`}
          >
            <div
              className="w-6 h-6 sm:w-7 sm:h-7 rounded-full border-2 border-amber-400 overflow-hidden shrink-0 flex items-center justify-center bg-black relative"
            >
              <img
                src="https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_128/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png"
                alt="Logo"
                width={28}
                height={28}
                decoding="async"
                className="w-full h-full object-cover"
                onError={(e) => {
                  const target = e.target as HTMLImageElement;
                  if (!target.dataset.triedSvg) {
                    target.dataset.triedSvg = 'true';
                    target.src = '/assets/golden_gaze_logo.svg';
                  }
                }}
              />
            </div>
            <div className="min-w-0 flex items-center">
              <span
                style={{ color: 'var(--text)' }}
                className="font-serif font-bold text-[13px] sm:text-sm tracking-tight leading-none whitespace-nowrap truncate block group-hover:text-amber-500"
              >
                {name}'s World
              </span>
            </div>
          </button>

          {isSubRoom && (
            <button
              type="button"
              {...backGesture}
              className="flex items-center gap-1 px-2.5 sm:px-3 h-9 rounded-full border text-[11px] sm:text-xs font-bold cursor-pointer touch-manipulation shadow-xs shrink-0 whitespace-nowrap"
              style={{
                backgroundColor: 'var(--card-subtle)',
                borderColor: 'var(--card-border)',
                color: 'var(--accent)',
                transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1)',
              }}
              title="Back to Rooms"
              aria-label="Back to Rooms"
            >
              <ArrowLeft className="w-3.5 h-3.5 shrink-0" />
              <span>Rooms</span>
            </button>
          )}
        </div>

        {/* Right Action Icons: Dark/Light, Admin — pinned fixed slots */}
        <div className="flex items-center gap-1.5 shrink-0 flex-nowrap">
          {/* Sun/Moon Dark/Light Mode Toggle Button */}
          <button
            type="button"
            id="kashish-theme-toggle-btn"
            {...themeToggleGesture}
            title="Switch Theme"
            aria-label="Quick switch theme"
            style={{
              backgroundColor: 'var(--card-subtle)',
              color: 'var(--text)',
              borderColor: 'var(--card-border)',
              transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1)',
            }}
            className="w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer touch-manipulation shadow-xs shrink-0"
          >
            {isDarkMode ? (
              <Sun className="w-4 h-4 sm:w-5 sm:h-5 text-amber-300" />
            ) : (
              <Moon className="w-4 h-4 sm:w-5 sm:h-5 text-[var(--accent)]" />
            )}
          </button>

          {/* Admin Panel Access - Restricted to owner email on both Web and APK */}
          {auth.currentUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase() && (
            <button
              type="button"
              {...adminGesture}
              title="Admin Panel"
              aria-label="Admin Panel"
              style={{
                backgroundColor: 'var(--card-subtle)',
                color: 'var(--text)',
                borderColor: 'var(--card-border)',
                transition: 'transform 110ms cubic-bezier(0.22, 1, 0.36, 1)',
              }}
              className="w-9 h-9 sm:w-auto sm:px-2.5 rounded-full border text-[11px] sm:text-xs font-semibold flex items-center justify-center gap-1 cursor-pointer touch-manipulation shadow-xs shrink-0 border-amber-400/50"
            >
              <ShieldCheck className="w-3.5 h-3.5 text-amber-500 shrink-0" />
              <span className="hidden md:inline text-amber-600 dark:text-amber-400">Admin</span>
            </button>
          )}
        </div>
      </div>
    </header>
  );
});
