import React, { useRef } from 'react';
import { isDesktopFinePointer, useDesktopCursorPhysics } from '../../hooks/useDesktopCursorPhysics';

export const CursorSpotlight: React.FC<{ children: React.ReactNode; className?: string }> = ({
  children,
  className = '',
}) => {
  const containerRef = useRef<HTMLDivElement>(null);
  useDesktopCursorPhysics(containerRef);
  const hasPosition = /\b(fixed|absolute|sticky|relative)\b/.test(className);

  return (
    <div ref={containerRef} className={`${hasPosition ? '' : 'relative'} ${className}`}>
      <div
        aria-hidden="true"
        className="desktop-cursor-spotlight absolute inset-0 z-0 overflow-hidden"
        style={{
          opacity: 'var(--spotlight-opacity, 0)',
          background:
            'radial-gradient(360px circle at var(--cursor-x, 50%) var(--cursor-y, 50%), rgba(244, 63, 94, 0.08), transparent 70%)',
        }}
      />
      <div className="relative z-10 flex-1 flex flex-col min-h-0">{children}</div>
    </div>
  );
};

interface TiltCardProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  children: React.ReactNode;
  className?: string;
}

export const TiltCard: React.FC<TiltCardProps> = ({ children, className = '', ...rest }) => {
  const cardRef = useRef<HTMLButtonElement>(null);
  const rafRef = useRef<number>(0);

  const handlePointerMove = (e: React.PointerEvent<HTMLButtonElement>) => {
    if (!isDesktopFinePointer() || !cardRef.current) return;
    const el = cardRef.current;
    const rect = el.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width - 0.5;
    const py = (e.clientY - rect.top) / rect.height - 0.5;
    const rotY = Math.max(-6, Math.min(6, px * 12));
    const rotX = Math.max(-6, Math.min(6, -py * 12));

    if (rafRef.current) cancelAnimationFrame(rafRef.current);
    rafRef.current = requestAnimationFrame(() => {
      el.setAttribute('data-tilting', 'true');
      el.style.transform = `perspective(1000px) rotateX(${rotX.toFixed(2)}deg) rotateY(${rotY.toFixed(2)}deg) translate3d(0,0,0)`;
    });
  };

  const handlePointerLeave = () => {
    if (!cardRef.current) return;
    if (rafRef.current) cancelAnimationFrame(rafRef.current);
    cardRef.current.removeAttribute('data-tilting');
    cardRef.current.style.transform = 'perspective(1000px) rotateX(0deg) rotateY(0deg) translate3d(0,0,0)';
  };

  return (
    <button
      ref={cardRef}
      onPointerMove={handlePointerMove}
      onPointerLeave={handlePointerLeave}
      className={`desktop-tilt-card ${className}`}
      {...rest}
    >
      {children}
    </button>
  );
};

interface MagneticButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  children: React.ReactNode;
  className?: string;
}

export const MagneticButton: React.FC<MagneticButtonProps> = ({ children, className = '', ...rest }) => {
  const btnRef = useRef<HTMLButtonElement>(null);
  const rafRef = useRef<number>(0);

  const handlePointerMove = (e: React.PointerEvent<HTMLButtonElement>) => {
    if (!isDesktopFinePointer() || !btnRef.current) return;
    const el = btnRef.current;
    const rect = el.getBoundingClientRect();
    const dx = Math.max(-6, Math.min(6, (e.clientX - (rect.left + rect.width / 2)) * 0.25));
    const dy = Math.max(-6, Math.min(6, (e.clientY - (rect.top + rect.height / 2)) * 0.25));
    if (rafRef.current) cancelAnimationFrame(rafRef.current);
    rafRef.current = requestAnimationFrame(() => {
      el.setAttribute('data-magnetic', 'true');
      el.style.transform = `translate3d(${dx.toFixed(2)}px, ${dy.toFixed(2)}px, 0)`;
    });
  };

  const handlePointerLeave = () => {
    if (!btnRef.current) return;
    if (rafRef.current) cancelAnimationFrame(rafRef.current);
    btnRef.current.removeAttribute('data-magnetic');
    btnRef.current.style.transform = 'translate3d(0, 0, 0)';
  };

  return (
    <button
      ref={btnRef}
      onPointerMove={handlePointerMove}
      onPointerLeave={handlePointerLeave}
      className={`desktop-magnetic-btn ${className}`}
      {...rest}
    >
      {children}
    </button>
  );
};

export const BackgroundParallax: React.FC = () => {
  const orb1Ref = useRef<HTMLDivElement>(null);
  const orb2Ref = useRef<HTMLDivElement>(null);

  React.useEffect(() => {
    if (!isDesktopFinePointer()) return;
    let raf = 0;
    const onMove = (e: PointerEvent) => {
      if (raf) return;
      raf = requestAnimationFrame(() => {
        raf = 0;
        const cx = e.clientX - window.innerWidth / 2;
        const cy = e.clientY - window.innerHeight / 2;
        const tx = Math.max(-18, Math.min(18, cx * -0.02));
        const ty = Math.max(-18, Math.min(18, cy * -0.02));
        if (orb1Ref.current) orb1Ref.current.style.transform = `translate3d(${tx}px, ${ty}px, 0)`;
        if (orb2Ref.current) orb2Ref.current.style.transform = `translate3d(${-tx}px, ${-ty}px, 0)`;
      });
    };
    window.addEventListener('pointermove', onMove, { passive: true });
    return () => {
      if (raf) cancelAnimationFrame(raf);
      window.removeEventListener('pointermove', onMove);
    };
  }, []);

  return (
    <div aria-hidden="true" className="pointer-events-none absolute inset-0 overflow-hidden z-0">
      <div
        ref={orb1Ref}
        className="desktop-parallax-orb absolute -top-24 -left-24 w-80 h-80 rounded-full bg-pink-600/15 blur-3xl"
      />
      <div
        ref={orb2Ref}
        className="desktop-parallax-orb absolute -bottom-24 -right-24 w-96 h-96 rounded-full bg-violet-600/15 blur-3xl"
      />
    </div>
  );
};
