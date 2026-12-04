import { useEffect, useRef } from 'react';

export function isDesktopFinePointer(): boolean {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') return false;
  const fine = window.matchMedia('(hover: hover) and (pointer: fine)').matches;
  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  return fine && !reduced;
}

/**
 * Zero-setState desktop-only cursor physics hook.
 * Updates CSS variables `--cursor-x`, `--cursor-y` on the container via rAF.
 */
export function useDesktopCursorPhysics(containerRef: React.RefObject<HTMLElement | null>) {
  const rafRef = useRef<number>(0);
  const coordsRef = useRef<{ x: number; y: number; active: boolean }>({ x: 0, y: 0, active: false });

  useEffect(() => {
    const el = containerRef.current;
    if (!el || !isDesktopFinePointer()) return;

    const flush = () => {
      rafRef.current = 0;
      const { x, y } = coordsRef.current;
      el.style.setProperty('--cursor-x', `${x}px`);
      el.style.setProperty('--cursor-y', `${y}px`);
    };

    const onMove = (e: PointerEvent) => {
      const rect = el.getBoundingClientRect();
      coordsRef.current.x = e.clientX - rect.left;
      coordsRef.current.y = e.clientY - rect.top;
      if (!rafRef.current) {
        rafRef.current = requestAnimationFrame(flush);
      }
    };

    const onEnter = () => {
      coordsRef.current.active = true;
      el.style.setProperty('--spotlight-opacity', '1');
    };

    const onLeave = () => {
      coordsRef.current.active = false;
      el.style.setProperty('--spotlight-opacity', '0');
    };

    el.addEventListener('pointermove', onMove, { passive: true });
    el.addEventListener('pointerenter', onEnter, { passive: true });
    el.addEventListener('pointerleave', onLeave, { passive: true });

    return () => {
      if (rafRef.current) cancelAnimationFrame(rafRef.current);
      el.removeEventListener('pointermove', onMove);
      el.removeEventListener('pointerenter', onEnter);
      el.removeEventListener('pointerleave', onLeave);
    };
  }, [containerRef]);
}
