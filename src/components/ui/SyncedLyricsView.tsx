import React, { useEffect, useRef } from 'react';

export interface SyncedLyricLine {
  timeSec: number;
  text: string;
}

interface SyncedLyricsViewProps {
  lines: SyncedLyricLine[];
  isPlaying: boolean;
  getCurrentTime: () => number;
  onSeekLine?: (timeSec: number) => void;
  className?: string;
}

export const SyncedLyricsView: React.FC<SyncedLyricsViewProps> = ({
  lines,
  isPlaying,
  getCurrentTime,
  onSeekLine,
  className = '',
}) => {
  const containerRef = useRef<HTMLDivElement>(null);
  const lineRefs = useRef<(HTMLButtonElement | null)[]>([]);
  const activeIdxRef = useRef<number>(-1);
  const manualPauseUntilRef = useRef<number>(0);

  useEffect(() => {
    const container = containerRef.current;
    if (!container || lines.length === 0) return;

    let raf = 0;

    const tick = () => {
      const nowTime = getCurrentTime();
      let activeIdx = 0;
      for (let i = 0; i < lines.length; i++) {
        if (lines[i].timeSec <= nowTime) activeIdx = i;
        else break;
      }

      if (activeIdxRef.current !== activeIdx) {
        const prevEl = lineRefs.current[activeIdxRef.current];
        if (prevEl) {
          prevEl.removeAttribute('data-active');
          prevEl.style.setProperty('--line-progress', activeIdxRef.current < activeIdx ? '100%' : '0%');
        }
        activeIdxRef.current = activeIdx;
      }

      const activeEl = lineRefs.current[activeIdx];
      if (activeEl) {
        activeEl.setAttribute('data-active', 'true');
        const start = lines[activeIdx].timeSec;
        const end = activeIdx + 1 < lines.length ? lines[activeIdx + 1].timeSec : start + 4;
        const span = Math.max(0.25, end - start);
        const pct = Math.max(0, Math.min(100, ((nowTime - start) / span) * 100));
        activeEl.style.setProperty('--line-progress', `${pct.toFixed(1)}%`);

        // Smooth center auto-scroll unless user manually scrolled within 2500ms
        if (Date.now() > manualPauseUntilRef.current) {
          const targetTop = activeEl.offsetTop - container.clientHeight / 2 + activeEl.clientHeight / 2;
          const diff = targetTop - container.scrollTop;
          if (Math.abs(diff) > 0.5) {
            container.scrollTop += diff * 0.12;
          }
        }
      }

      if (isPlaying) {
        raf = requestAnimationFrame(tick);
      }
    };

    raf = requestAnimationFrame(tick);
    return () => {
      if (raf) cancelAnimationFrame(raf);
    };
  }, [lines, isPlaying, getCurrentTime]);

  const handleWheel = () => {
    manualPauseUntilRef.current = Date.now() + 2500;
  };

  return (
    <div className={`relative overflow-hidden rounded-2xl ${className}`}>
      {/* Ambient Mesh Canvas */}
      <div aria-hidden="true" className="pointer-events-none absolute inset-0 overflow-hidden z-0">
        <div
          data-paused={!isPlaying}
          className="lyrics-ambient-blob absolute -top-12 -left-12 w-56 h-56 rounded-full bg-pink-500/20 blur-3xl"
        />
        <div
          data-paused={!isPlaying}
          className="lyrics-ambient-blob absolute -bottom-12 -right-12 w-64 h-64 rounded-full bg-violet-500/20 blur-3xl"
        />
      </div>

      <div
        ref={containerRef}
        onWheel={handleWheel}
        className="relative z-10 h-full overflow-y-auto px-5 py-10 space-y-4 no-scrollbar"
      >
        {lines.map((line, idx) => (
          <button
            key={`${idx}-${line.timeSec}`}
            ref={(el) => {
              lineRefs.current[idx] = el;
            }}
            type="button"
            onClick={() => onSeekLine?.(line.timeSec)}
            className="synced-lyric-line block w-full text-left text-lg sm:text-xl font-bold leading-snug cursor-pointer focus:outline-none"
          >
            <span className="synced-lyric-fill">{line.text}</span>
          </button>
        ))}
      </div>
    </div>
  );
};
