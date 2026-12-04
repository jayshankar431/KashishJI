import React, { useEffect, useRef } from 'react';
import { isLowPerfDevice } from '../utils/perfTier';

interface BackgroundEffectsProps {
  isDarkMode: boolean;
  isPaused?: boolean;
}

interface Particle {
  x: number;
  y: number;
  size: number;
  speedY: number;
  speedX: number;
  opacity: number;
  fadeSpeed: number;
  rotation: number;
  rotSpeed: number;
  type: 'heart' | 'sparkle' | 'petal';
}

export const BackgroundEffects: React.FC<BackgroundEffectsProps> = ({
  isDarkMode,
  isPaused = false,
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const isDarkModeRef = useRef<boolean>(isDarkMode);
  const isPausedRef = useRef<boolean>(isPaused);
  const syncActiveRef = useRef<(() => void) | null>(null);

  useEffect(() => {
    isDarkModeRef.current = isDarkMode;
  }, [isDarkMode]);

  useEffect(() => {
    isPausedRef.current = isPaused;
    syncActiveRef.current?.();
  }, [isPaused]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d', { alpha: true });
    if (!ctx) return;

    // Respect prefers-reduced-motion
    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    if (prefersReducedMotion) {
      return;
    }

    const lowPerf = isLowPerfDevice();
    let animationFrameId: number | null = null;
    let overlayLocked = false;
    let isScrolling = false;
    let scrollIdleTimer: number | null = null;
    let lastFrameTime = 0;

    // Frame budget: ~28fps on high-end, ~12.5fps on APK/mobile so UI/scroll/audio threads stay silky smooth
    const minFrameIntervalMs = lowPerf ? 80 : 35;

    const checkIsActive = () =>
      !document.hidden &&
      !Boolean((window as any).__kashishAppInBackground) &&
      !isPausedRef.current &&
      !overlayLocked &&
      !isScrolling;

    let isVisible = checkIsActive();

    // Cap devicePixelRatio: 1.0 on low-perf/APK devices, 1.5 on desktop
    const dpr = lowPerf
      ? 1
      : Math.min(typeof window !== 'undefined' ? window.devicePixelRatio || 1 : 1, 1.5);

    let width = window.innerWidth;
    let height = window.innerHeight;

    const setupCanvas = () => {
      if (!canvas) return;
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      canvas.style.width = `${width}px`;
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };

    setupCanvas();

    const handleResize = () => {
      setupCanvas();
    };

    window.addEventListener('resize', handleResize, { passive: true });

    const syncAnimationState = (active: boolean) => {
      isVisible = active;
      if (!isVisible) {
        if (animationFrameId !== null) {
          cancelAnimationFrame(animationFrameId);
          animationFrameId = null;
        }
      } else if (animationFrameId === null) {
        lastTime = performance.now();
        animationFrameId = requestAnimationFrame(render);
      }
    };

    syncActiveRef.current = () => {
      syncAnimationState(checkIsActive());
    };

    // Pause particle drawing immediately during touch-scroll so 100% of GPU compositor budget goes to scrolling
    const handleScrollActivity = () => {
      if (!isScrolling) {
        isScrolling = true;
        syncAnimationState(false);
      }
      if (scrollIdleTimer !== null) {
        window.clearTimeout(scrollIdleTimer);
      }
      scrollIdleTimer = window.setTimeout(() => {
        isScrolling = false;
        syncAnimationState(checkIsActive());
      }, 180);
    };

    // Pause animation loop whenever tab is hidden, native app is backgrounded, or a full-screen modal/player opens
    const handleVisibilityChange = () => {
      syncAnimationState(checkIsActive());
    };
    const handleNativeBackgroundState = (ev: Event) => {
      const detail = (ev as CustomEvent<{ backgrounded?: boolean }>).detail;
      const inBg = Boolean(detail?.backgrounded ?? (window as any).__kashishAppInBackground);
      syncAnimationState(!inBg && checkIsActive());
    };
    const handleOverlayPauseEvent = (ev: Event) => {
      const detail = (ev as CustomEvent<{ paused?: boolean }>).detail;
      overlayLocked = Boolean(detail?.paused);
      syncAnimationState(checkIsActive());
    };
    const handleWindowBlur = () => {
      if ((window as any).__kashishAppInBackground) {
        syncAnimationState(false);
      }
    };
    const handleWindowFocus = () => {
      syncAnimationState(checkIsActive());
    };

    window.addEventListener('scroll', handleScrollActivity, { passive: true, capture: true });
    document.addEventListener('visibilitychange', handleVisibilityChange);
    window.addEventListener('kashish-app-background-state', handleNativeBackgroundState as EventListener);
    window.addEventListener('kashish-overlay-pause', handleOverlayPauseEvent as EventListener);
    window.addEventListener('blur', handleWindowBlur);
    window.addEventListener('focus', handleWindowFocus);

    // Lightweight particle counts: max 10 on APK/mobile, 28 on desktop
    const baseCount = width < 640 ? 16 : 28;
    const particleCount = lowPerf ? (width < 640 ? 6 : 10) : baseCount;
    const particles: Particle[] = [];

    for (let i = 0; i < particleCount; i++) {
      particles.push({
        x: Math.random() * width,
        y: Math.random() * height,
        size: Math.random() * 8 + 4,
        speedY: Math.random() * 0.9 + 0.35,
        speedX: (Math.random() - 0.5) * 0.25,
        opacity: Math.random() * 0.45 + 0.15,
        fadeSpeed: (Math.random() - 0.5) * 0.005,
        rotation: Math.random() * Math.PI * 2,
        rotSpeed: (Math.random() - 0.5) * 0.012,
        type: Math.random() > 0.45 ? 'heart' : Math.random() > 0.5 ? 'petal' : 'sparkle',
      });
    }

    const drawHeart = (c: CanvasRenderingContext2D, x: number, y: number, s: number, color: string, alpha: number) => {
      c.globalAlpha = alpha;
      c.fillStyle = color;
      c.beginPath();
      const topCurveHeight = s * 0.3;
      c.moveTo(x, y + topCurveHeight);
      c.bezierCurveTo(x, y, x - s / 2, y, x - s / 2, y + topCurveHeight);
      c.bezierCurveTo(x - s / 2, y + (s + topCurveHeight) / 2, x, y + (s + topCurveHeight) / 1.4, x, y + s);
      c.bezierCurveTo(x, y + (s + topCurveHeight) / 1.4, x + s / 2, y + (s + topCurveHeight) / 2, x + s / 2, y + topCurveHeight);
      c.bezierCurveTo(x + s / 2, y, x, y, x, y + topCurveHeight);
      c.fill();
    };

    const drawPetal = (c: CanvasRenderingContext2D, x: number, y: number, s: number, rot: number, color: string, alpha: number) => {
      c.globalAlpha = alpha;
      c.fillStyle = color;
      c.beginPath();
      c.ellipse(x, y, s * 0.35, s * 0.85, rot, 0, Math.PI * 2);
      c.fill();
    };

    const drawSparkle = (c: CanvasRenderingContext2D, x: number, y: number, s: number, color: string, alpha: number) => {
      c.globalAlpha = alpha;
      c.fillStyle = color;
      c.beginPath();
      c.arc(x, y, s * 0.22, 0, Math.PI * 2);
      c.fill();
    };

    // Smoothly interpolate between light (0) and dark (1) palette without resetting particles
    let themeMix = isDarkModeRef.current ? 1 : 0;
    const lerpChannel = (a: number, b: number, t: number) => Math.round(a + (b - a) * t);

    let lastTime = performance.now();

    const render = (currentTime: number) => {
      if (!isVisible || !checkIsActive()) {
        animationFrameId = null;
        return;
      }

      if (currentTime - lastFrameTime < minFrameIntervalMs) {
        animationFrameId = requestAnimationFrame(render);
        return;
      }
      lastFrameTime = currentTime;

      const elapsed = currentTime - lastTime;
      lastTime = currentTime;
      const dt = Math.min(elapsed / 16.67, 2.5);

      const targetMix = isDarkModeRef.current ? 1 : 0;
      if (Math.abs(targetMix - themeMix) > 0.002) {
        themeMix += (targetMix - themeMix) * Math.min(1, 0.14 * dt);
      } else {
        themeMix = targetMix;
      }

      ctx.clearRect(0, 0, width, height);

      const heartColor = `rgb(${lerpChannel(251, 244, themeMix)}, ${lerpChannel(113, 114, themeMix)}, ${lerpChannel(133, 182, themeMix)})`;
      const petalColor = `rgb(${lerpChannel(251, 232, themeMix)}, ${lerpChannel(207, 121, themeMix)}, ${lerpChannel(232, 249, themeMix)})`;
      const sparkleColor = `rgb(${lerpChannel(253, 254, themeMix)}, ${lerpChannel(224, 240, themeMix)}, ${lerpChannel(71, 138, themeMix)})`;

      for (let i = 0; i < particles.length; i++) {
        const p = particles[i];
        p.y += p.speedY * dt;
        p.x += p.speedX * dt;
        p.rotation += p.rotSpeed * dt;
        p.opacity += p.fadeSpeed * dt;

        if (p.opacity > 0.75 || p.opacity < 0.12) {
          p.fadeSpeed = -p.fadeSpeed;
        }

        if (p.y > height + 16) {
          p.y = -16;
          p.x = Math.random() * width;
        }
        if (p.x < -16) p.x = width + 16;
        if (p.x > width + 16) p.x = -16;

        if (p.type === 'heart') {
          drawHeart(ctx, p.x, p.y, p.size, heartColor, p.opacity);
        } else if (p.type === 'petal') {
          drawPetal(ctx, p.x, p.y, p.size, p.rotation, petalColor, p.opacity * 0.65);
        } else {
          drawSparkle(ctx, p.x, p.y, p.size, sparkleColor, p.opacity);
        }
      }
      ctx.globalAlpha = 1;

      animationFrameId = requestAnimationFrame(render);
    };

    if (isVisible) {
      animationFrameId = requestAnimationFrame(render);
    }

    return () => {
      syncActiveRef.current = null;
      if (animationFrameId !== null) cancelAnimationFrame(animationFrameId);
      if (scrollIdleTimer !== null) window.clearTimeout(scrollIdleTimer);
      window.removeEventListener('scroll', handleScrollActivity, true);
      window.removeEventListener('resize', handleResize);
      document.removeEventListener('visibilitychange', handleVisibilityChange);
      window.removeEventListener('kashish-app-background-state', handleNativeBackgroundState as EventListener);
      window.removeEventListener('kashish-overlay-pause', handleOverlayPauseEvent as EventListener);
      window.removeEventListener('blur', handleWindowBlur);
      window.removeEventListener('focus', handleWindowFocus);
    };
  }, []);

  return (
    <canvas
      ref={canvasRef}
      aria-hidden="true"
      className="fixed inset-0 pointer-events-none z-0"
      style={{
        opacity: isDarkMode ? 0.45 : 0.65,
        transform: 'translate3d(0, 0, 0)',
      }}
    />
  );
};
