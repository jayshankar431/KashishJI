import React, { useCallback, useRef } from 'react';
import { triggerHaptic } from '../androidBridge';

export interface UseGestureOptions {
  /**
   * Callback executed synchronously on the first interaction event (`onTouchStart` or `onClick`).
   * Guarantees 0ms visual state updates on mobile/WebView without waiting for touchEnd/click synthesis.
   */
  onTrigger: (event: React.TouchEvent<HTMLElement> | React.MouseEvent<HTMLElement>) => void;
  /**
   * Optional non-blocking side effects (audio chime, analytics, etc.) deferred via requestAnimationFrame / microtask
   * so they never block the active visual state transition.
   */
  onDeferredEffect?: () => void;
  /**
   * Optional haptic duration in ms triggered immediately on touch/press. Set to 0 to disable.
   */
  hapticMs?: number;
  /**
   * Pressed scale factor applied immediately via inline transform on touchStart/pointerDown.
   * Default: 0.94 (ColorOS 17 Living Flow tactile feedback).
   */
  pressedScale?: number;
}

export interface UseGestureHandlers {
  onTouchStart: (e: React.TouchEvent<HTMLElement>) => void;
  onTouchEnd: (e: React.TouchEvent<HTMLElement>) => void;
  onTouchCancel: (e: React.TouchEvent<HTMLElement>) => void;
  onMouseDown: (e: React.MouseEvent<HTMLElement>) => void;
  onMouseUp: (e: React.MouseEvent<HTMLElement>) => void;
  onMouseLeave: (e: React.MouseEvent<HTMLElement>) => void;
  onClick: (e: React.MouseEvent<HTMLElement>) => void;
}

/**
 * ColorOS 17-inspired zero-latency gesture hook for navigation bar buttons.
 *
 * - Updates visual state & invokes `onTrigger` immediately on `onTouchStart` (0ms delay).
 * - Applies hardware-accelerated scale feedback directly to the target element on press and releases smoothly on `onTouchEnd`.
 * - Suppresses the synthesized follow-up `onClick` after a touch sequence to prevent double-firing.
 * - Defers non-visual side effects (like audio synthesis) out of the synchronous press path.
 */
export function useGesture({
  onTrigger,
  onDeferredEffect,
  hapticMs = 16,
  pressedScale = 0.94,
}: UseGestureOptions): UseGestureHandlers {
  const lastTouchTimestampRef = useRef<number>(0);

  const applyPressedVisual = useCallback(
    (el: HTMLElement | null, isPressed: boolean) => {
      if (!el) return;
      el.style.transform = isPressed ? `scale3d(${pressedScale}, ${pressedScale}, 1)` : 'scale3d(1, 1, 1)';
    },
    [pressedScale]
  );

  const runDeferred = useCallback(() => {
    if (!onDeferredEffect) return;
    if (typeof window !== 'undefined' && typeof window.requestAnimationFrame === 'function') {
      window.requestAnimationFrame(() => {
        onDeferredEffect();
      });
    } else {
      setTimeout(onDeferredEffect, 0);
    }
  }, [onDeferredEffect]);

  const onTouchStart = useCallback(
    (e: React.TouchEvent<HTMLElement>) => {
      lastTouchTimestampRef.current = performance.now();
      applyPressedVisual(e.currentTarget, true);
      if (hapticMs > 0) {
        triggerHaptic(hapticMs);
      }
      onTrigger(e);
      runDeferred();
    },
    [applyPressedVisual, hapticMs, onTrigger, runDeferred]
  );

  const onTouchEnd = useCallback(
    (e: React.TouchEvent<HTMLElement>) => {
      lastTouchTimestampRef.current = performance.now();
      applyPressedVisual(e.currentTarget, false);
    },
    [applyPressedVisual]
  );

  const onTouchCancel = useCallback(
    (e: React.TouchEvent<HTMLElement>) => {
      applyPressedVisual(e.currentTarget, false);
    },
    [applyPressedVisual]
  );

  const onMouseDown = useCallback(
    (e: React.MouseEvent<HTMLElement>) => {
      if (performance.now() - lastTouchTimestampRef.current < 500) return;
      applyPressedVisual(e.currentTarget, true);
    },
    [applyPressedVisual]
  );

  const onMouseUp = useCallback(
    (e: React.MouseEvent<HTMLElement>) => {
      applyPressedVisual(e.currentTarget, false);
    },
    [applyPressedVisual]
  );

  const onMouseLeave = useCallback(
    (e: React.MouseEvent<HTMLElement>) => {
      applyPressedVisual(e.currentTarget, false);
    },
    [applyPressedVisual]
  );

  const onClick = useCallback(
    (e: React.MouseEvent<HTMLElement>) => {
      applyPressedVisual(e.currentTarget, false);
      // Skip synthesized click if touchStart already triggered the action
      if (performance.now() - lastTouchTimestampRef.current < 550) {
        return;
      }
      if (hapticMs > 0) {
        triggerHaptic(hapticMs);
      }
      onTrigger(e);
      runDeferred();
    },
    [applyPressedVisual, hapticMs, onTrigger, runDeferred]
  );

  return {
    onTouchStart,
    onTouchEnd,
    onTouchCancel,
    onMouseDown,
    onMouseUp,
    onMouseLeave,
    onClick,
  };
}
