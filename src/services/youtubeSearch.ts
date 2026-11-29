import {
  searchNativeYouTubeMusicAsync,
  searchNativeYouTubeVideosAsync,
  fetchNativeSuggestionsAsync,
} from '../androidBridge';

export interface YouTubeTrack {
  videoId: string;
  title: string;
  artist: string;
  album?: string;
  thumbnail: string;
  durationText: string;
  durationSeconds?: number;
  viewsText?: string;
  mediaType?: 'song' | 'video';
  catalogSource?: 'youtube_music' | 'youtube_video';
}

interface CachedSearchItem {
  tracks: YouTubeTrack[];
  cachedAt: number;
}

const memoryCache = new Map<string, CachedSearchItem>();
const videoMemoryCache = new Map<string, CachedSearchItem>();
const inFlightSearches = new Map<string, Promise<YouTubeTrack[]>>();
const inFlightVideoSearches = new Map<string, Promise<YouTubeTrack[]>>();
const SESSION_CACHE_KEY = 'kashish_ytmusic_catalog_cache_v5';
const SESSION_VIDEO_CACHE_KEY = 'kashish_ytvideo_catalog_cache_v1';
export const SEARCH_CACHE_STALE_MS = 5 * 60 * 1000; // 5 minutes Stale-While-Revalidate threshold

export function getHighResThumbnailUrl(videoId: string): string {
  if (!videoId) return '';
  return `https://i.ytimg.com/vi/${videoId}/hq720.jpg`;
}

export function normalizeSquareThumbnail(rawUrl: string | undefined, videoId: string): string {
  const clean = (rawUrl || '').trim();
  if (clean.includes('googleusercontent.com') || clean.includes('ggpht.com')) {
    return clean.replace(/=w\d+-h\d+[^&?]*/, '=w544-h544-l90-rj');
  }
  // Preserve any valid original-source artwork URL (avoid overwriting original artwork with YouTube thumbnails)
  if (clean && (clean.startsWith('https://') || clean.startsWith('http://'))) {
    return clean;
  }
  if (videoId) {
    return `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`;
  }
  return clean;
}

// Hydrate session cache on module load
try {
  if (typeof window !== 'undefined' && window.sessionStorage) {
    const raw = window.sessionStorage.getItem(SESSION_CACHE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Record<string, CachedSearchItem>;
      Object.entries(parsed).forEach(([k, v]) => {
        if (v && Array.isArray(v.tracks) && v.tracks.length > 0) {
          memoryCache.set(k, {
            tracks: v.tracks,
            cachedAt: typeof v.cachedAt === 'number' ? v.cachedAt : Date.now(),
          });
        }
      });
    }
    const rawVid = window.sessionStorage.getItem(SESSION_VIDEO_CACHE_KEY);
    if (rawVid) {
      const parsedVid = JSON.parse(rawVid) as Record<string, CachedSearchItem>;
      Object.entries(parsedVid).forEach(([k, v]) => {
        if (v && Array.isArray(v.tracks) && v.tracks.length > 0) {
          videoMemoryCache.set(k, {
            tracks: v.tracks,
            cachedAt: typeof v.cachedAt === 'number' ? v.cachedAt : Date.now(),
          });
        }
      });
    }
  }
} catch {
  // Ignore storage errors
}

function saveToCache(key: string, results: YouTubeTrack[]) {
  if (!results.length) return;
  const entry: CachedSearchItem = {
    tracks: results,
    cachedAt: Date.now(),
  };
  memoryCache.set(key, entry);
  try {
    if (typeof window !== 'undefined' && window.sessionStorage) {
      const obj: Record<string, CachedSearchItem> = {};
      const entries = Array.from(memoryCache.entries()).slice(-30);
      for (const [k, v] of entries) {
        obj[k] = v;
      }
      window.sessionStorage.setItem(SESSION_CACHE_KEY, JSON.stringify(obj));
    }
  } catch {
    // Ignore quota errors
  }
}

function saveToVideoCache(key: string, results: YouTubeTrack[]) {
  if (!results.length) return;
  const entry: CachedSearchItem = {
    tracks: results,
    cachedAt: Date.now(),
  };
  videoMemoryCache.set(key, entry);
  try {
    if (typeof window !== 'undefined' && window.sessionStorage) {
      const obj: Record<string, CachedSearchItem> = {};
      const entries = Array.from(videoMemoryCache.entries()).slice(-30);
      for (const [k, v] of entries) {
        obj[k] = v;
      }
      window.sessionStorage.setItem(SESSION_VIDEO_CACHE_KEY, JSON.stringify(obj));
    }
  } catch {
    // Ignore quota errors
  }
}

export function getCachedSearchEntry(
  rawQuery: string
): { tracks: YouTubeTrack[]; isStale: boolean; cachedAt: number } | null {
  const normalized = rawQuery.trim().toLowerCase();
  if (!normalized) return null;
  const entry = memoryCache.get(normalized);
  if (!entry || entry.tracks.length === 0) return null;
  const isStale = Date.now() - entry.cachedAt > SEARCH_CACHE_STALE_MS;
  return {
    tracks: entry.tracks,
    isStale,
    cachedAt: entry.cachedAt,
  };
}

export function getCachedVideoSearchEntry(
  rawQuery: string
): { tracks: YouTubeTrack[]; isStale: boolean; cachedAt: number } | null {
  const normalized = rawQuery.trim().toLowerCase();
  if (!normalized) return null;
  const entry = videoMemoryCache.get(normalized);
  if (!entry || entry.tracks.length === 0) return null;
  const isStale = Date.now() - entry.cachedAt > SEARCH_CACHE_STALE_MS;
  return {
    tracks: entry.tracks,
    isStale,
    cachedAt: entry.cachedAt,
  };
}

export function getCachedSearchResults(rawQuery: string): YouTubeTrack[] | null {
  const entry = getCachedSearchEntry(rawQuery);
  return entry ? entry.tracks : null;
}

// ============================================================================
// User-Scoped LocalStorage Persistence (Strictly Isolated Per User ID)
// ============================================================================

function normalizeUserScope(userId?: string | null): string {
  const clean = (userId || 'guest').trim().replace(/[^a-zA-Z0-9_-]/g, '_');
  return clean || 'guest';
}

function getLastPlayedStorageKey(userId?: string | null): string {
  return `kashish_ytm_last_played_v2_${normalizeUserScope(userId)}`;
}

function getLastSearchStorageKey(userId?: string | null): string {
  return `kashish_ytm_last_search_v2_${normalizeUserScope(userId)}`;
}

function getRecentSearchesStorageKey(userId?: string | null): string {
  return `kashish_ytm_recent_queries_v1_${normalizeUserScope(userId)}`;
}

export function loadUserLastPlayedTrack(userId?: string | null): YouTubeTrack | null {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return null;
    const raw = window.localStorage.getItem(getLastPlayedStorageKey(userId));
    if (!raw) return null;
    const parsed = JSON.parse(raw) as YouTubeTrack;
    if (parsed && typeof parsed.videoId === 'string' && parsed.videoId && parsed.title) {
      return {
        ...parsed,
        thumbnail: normalizeSquareThumbnail(parsed.thumbnail, parsed.videoId),
      };
    }
  } catch {}
  return null;
}

export function saveUserLastPlayedTrack(
  userId: string | null | undefined,
  track: YouTubeTrack | null
): void {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return;
    const key = getLastPlayedStorageKey(userId);
    if (!track) {
      window.localStorage.removeItem(key);
    } else {
      window.localStorage.setItem(key, JSON.stringify(track));
      saveUserRecentPlayedTrack(userId, track);
    }
  } catch {}
}

function getRecentPlayedStorageKey(userId?: string | null): string {
  return `kashish_ytm_recent_played_v2_${normalizeUserScope(userId)}`;
}

export function loadUserRecentPlayedTracks(userId?: string | null): YouTubeTrack[] {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return [];
    const raw = window.localStorage.getItem(getRecentPlayedStorageKey(userId));
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed)) {
      return parsed
        .filter((t): t is YouTubeTrack => t && typeof t.videoId === 'string' && t.videoId && t.title)
        .map((t) => ({
          ...t,
          thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
        }));
    }
  } catch {}
  return [];
}

export function saveUserRecentPlayedTrack(
  userId?: string | null,
  track?: YouTubeTrack | null
): YouTubeTrack[] {
  if (!track || !track.videoId) return loadUserRecentPlayedTracks(userId);
  const current = loadUserRecentPlayedTracks(userId);
  const deduplicated = [
    track,
    ...current.filter((item) => item.videoId !== track.videoId),
  ].slice(0, 15);
  try {
    if (typeof window === 'undefined' || !window.localStorage) return deduplicated;
    window.localStorage.setItem(
      getRecentPlayedStorageKey(userId),
      JSON.stringify(deduplicated)
    );
  } catch {}
  return deduplicated;
}

export interface PersistedLastSearch {
  query: string;
  results: YouTubeTrack[];
  videoResults?: YouTubeTrack[];
  timestamp: number;
}

export function loadUserLastSearch(userId?: string | null): PersistedLastSearch | null {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return null;
    const raw = window.localStorage.getItem(getLastSearchStorageKey(userId));
    if (!raw) return null;
    const parsed = JSON.parse(raw) as PersistedLastSearch;
    if (
      parsed &&
      typeof parsed.query === 'string' &&
      parsed.query.trim() &&
      Array.isArray(parsed.results)
    ) {
      return {
        ...parsed,
        results: parsed.results.map((t) => ({
          ...t,
          thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
        })),
        videoResults: Array.isArray(parsed.videoResults)
          ? parsed.videoResults.map((t) => ({
              ...t,
              mediaType: 'video',
              thumbnail: t.thumbnail || `https://i.ytimg.com/vi/${t.videoId}/mqdefault.jpg`,
            }))
          : [],
      };
    }
  } catch {}
  return null;
}

export function saveUserLastSearch(
  userId: string | null | undefined,
  query: string,
  results: YouTubeTrack[],
  videoResults?: YouTubeTrack[]
): void {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return;
    const trimmed = query.trim();
    if (!trimmed) return;
    const existing = loadUserLastSearch(userId);
    const effectiveVideos =
      videoResults !== undefined
        ? videoResults
        : existing && existing.query.toLowerCase() === trimmed.toLowerCase()
          ? existing.videoResults || []
          : [];
    const payload: PersistedLastSearch = {
      query: trimmed,
      results,
      videoResults: effectiveVideos,
      timestamp: Date.now(),
    };
    window.localStorage.setItem(getLastSearchStorageKey(userId), JSON.stringify(payload));
    if (results.length > 0) {
      saveToCache(trimmed.toLowerCase(), results);
    }
    if (effectiveVideos.length > 0) {
      saveToVideoCache(trimmed.toLowerCase(), effectiveVideos);
    }
  } catch {}
}

export function loadUserRecentSearches(userId?: string | null): string[] {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return [];
    const raw = window.localStorage.getItem(getRecentSearchesStorageKey(userId));
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed)) {
      return parsed.filter((q): q is string => typeof q === 'string' && q.trim().length > 0);
    }
  } catch {}
  return [];
}

export function saveUserRecentSearch(userId: string | null | undefined, query: string): string[] {
  const trimmed = query.trim();
  if (!trimmed) return loadUserRecentSearches(userId);
  const current = loadUserRecentSearches(userId);
  const deduplicated = [
    trimmed,
    ...current.filter((item) => item.toLowerCase() !== trimmed.toLowerCase()),
  ].slice(0, 8);
  try {
    if (typeof window !== 'undefined' && window.localStorage) {
      window.localStorage.setItem(
        getRecentSearchesStorageKey(userId),
        JSON.stringify(deduplicated)
      );
    }
  } catch {}
  return deduplicated;
}

export function removeUserRecentSearch(
  userId: string | null | undefined,
  queryToRemove: string
): string[] {
  const current = loadUserRecentSearches(userId);
  const next = current.filter((item) => item.toLowerCase() !== queryToRemove.toLowerCase());
  try {
    if (typeof window !== 'undefined' && window.localStorage) {
      window.localStorage.setItem(getRecentSearchesStorageKey(userId), JSON.stringify(next));
    }
  } catch {}
  return next;
}

export function formatDuration(seconds?: number): string {
  if (!seconds || !Number.isFinite(seconds) || seconds <= 0) return '';
  const mins = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);
  return `${mins}:${secs < 10 ? '0' : ''}${secs}`;
}

export function extractYouTubeId(input: string): string | null {
  const trimmed = input.trim();
  if (/^[a-zA-Z0-9_-]{11}$/.test(trimmed)) {
    return trimmed;
  }
  const regex =
    /(?:(?:music\.)?youtube\.com\/(?:[^/]+\/.+\/|(?:v|e(?:mbed)?|shorts|live)\/|.*[?&]v=)|youtu\.be\/)([a-zA-Z0-9_-]{11})/;
  const match = trimmed.match(regex);
  return match ? match[1] : null;
}

function fetchWithTimeout(
  url: string,
  parentSignal?: AbortSignal,
  timeoutMs = 4200
): Promise<Response> {
  const controller = new AbortController();
  const timer = globalThis.setTimeout(() => controller.abort(), timeoutMs);

  const onParentAbort = () => controller.abort();
  if (parentSignal) {
    if (parentSignal.aborted) {
      globalThis.clearTimeout(timer);
      controller.abort();
    } else {
      parentSignal.addEventListener('abort', onParentAbort, { once: true });
    }
  }

  return fetch(url, { signal: controller.signal }).finally(() => {
    globalThis.clearTimeout(timer);
    if (parentSignal) {
      parentSignal.removeEventListener('abort', onParentAbort);
    }
  });
}

/**
 * Primary YouTube Music catalog search via the backend `/api/ytmusic/search` route
 * (which executes the sigma67/ytmusicapi WEB_REMIX InnerTube Songs search against music.youtube.com).
 */
async function searchViaBackendYTMusicApi(
  query: string,
  refresh = false,
  signal?: AbortSignal
): Promise<YouTubeTrack[]> {
  const endpoint = `/api/ytmusic/search?q=${encodeURIComponent(query)}&type=songs${refresh ? '&refresh=1' : ''}`;
  const res = await fetchWithTimeout(endpoint, signal, 4500);
  if (!res.ok) {
    let errDetail = `HTTP ${res.status}`;
    try {
      const errBody = await res.json();
      if (errBody?.error) errDetail = errBody.error;
    } catch {}
    throw new Error(`ytmusicapi backend error: ${errDetail}`);
  }
  const data = await res.json();
  const tracks: YouTubeTrack[] = Array.isArray(data?.tracks) ? data.tracks : [];
  if (tracks.length === 0) {
    throw new Error(`No YouTube Music catalog tracks returned for "${query}"`);
  }
  return tracks;
}

/**
 * Primary YouTube Videos search via backend `/api/ytmusic/search?type=videos`
 * (combines YouTube Music Videos + standard YouTube WEB video search).
 */
async function searchVideosViaBackendApi(
  query: string,
  refresh = false,
  signal?: AbortSignal
): Promise<YouTubeTrack[]> {
  const endpoint = `/api/ytmusic/search?q=${encodeURIComponent(query)}&type=videos${refresh ? '&refresh=1' : ''}`;
  const res = await fetchWithTimeout(endpoint, signal, 5000);
  if (!res.ok) {
    let errDetail = `HTTP ${res.status}`;
    try {
      const errBody = await res.json();
      if (errBody?.error) errDetail = errBody.error;
    } catch {}
    throw new Error(`video search backend error: ${errDetail}`);
  }
  const data = await res.json();
  const videos: YouTubeTrack[] = Array.isArray(data?.videos)
    ? data.videos
    : Array.isArray(data?.tracks)
      ? data.tracks
      : [];
  if (videos.length === 0) {
    throw new Error(`No YouTube videos returned for "${query}"`);
  }
  return videos.map((v) => ({
    ...v,
    mediaType: 'video',
    thumbnail: v.thumbnail?.trim() ? normalizeSquareThumbnail(v.thumbnail, v.videoId) : getHighResThumbnailUrl(v.videoId),
  }));
}

export function sanitizeSongTitle(rawTitle: string): string {
  let clean = String(rawTitle || '').trim();
  if (!clean) return 'Untitled Song';
  clean = clean
    .replace(
      /\s*[\(\[\{]\s*(?:official\s*(?:music\s*)?video|full\s*video(?:\s*song)?|video\s*song|lyrical(?:\s*video)?|lyric\s*video|official\s*lyric\s*video|official\s*audio|audio\s*song|full\s*audio|4k\s*video|hd\s*video|8k\s*video|full\s*song(?:\s*with\s*lyrics)?)\s*[\)\]\}]\s*/gi,
      ' '
    )
    .replace(
      /\s*(?:[-|•:]\s*)?(?:full\s*video(?:\s*song)?|official\s*(?:music\s*)?video|video\s*song|lyrical\s*video)\b.*$/i,
      ''
    )
    .trim();
  if (clean.includes('|')) {
    const firstPipe = clean.split('|')[0].trim();
    if (firstPipe.length >= 2) {
      clean = firstPipe;
    }
  }
  return clean.replace(/\s+/g, ' ').trim() || String(rawTitle || '').trim();
}

export function sanitizeSongArtist(rawArtist: string): string {
  const clean = String(rawArtist || '')
    .replace(/\s*-\s*Topic$/i, '')
    .replace(/\bVEVO$/i, '')
    .trim();
  return clean || 'Music Artist';
}

export function isGenuineSongItem(title: string, durationSec?: number): boolean {
  const lower = String(title || '').toLowerCase();
  if (!lower) return false;
  if (
    /\b(official\s*trailer|movie\s*trailer|teaser|making\s*of|behind\s*the\s*scenes|dialogue\s*promo|full\s*movie|whatsapp\s*status|status\s*video|reaction\s*to|interview|press\s*conference|#shorts|yt\s*shorts)\b/i.test(
      lower
    )
  ) {
    return false;
  }
  if (typeof durationSec === 'number' && durationSec > 0 && (durationSec < 45 || durationSec > 960)) {
    return false;
  }
  return true;
}

/**
 * Secondary YouTube Music catalog search (`filter=music_songs` ONLY — never generic YouTube videos)
 * used if running in a standalone static WebView where `/api/ytmusic/search` is not local.
 */
async function searchViaPipedMusicSongsOnly(
  baseUrl: string,
  query: string,
  signal?: AbortSignal
): Promise<YouTubeTrack[]> {
  const url = `${baseUrl}/search?q=${encodeURIComponent(query)}&filter=music_songs`;
  const res = await fetchWithTimeout(url, signal, 4200);
  if (!res.ok) throw new Error(`YouTube Music catalog endpoint (${baseUrl}) HTTP ${res.status}`);
  const data = await res.json();
  const items = Array.isArray(data?.items) ? data.items : [];
  const tracks: YouTubeTrack[] = [];
  const seen = new Set<string>();

  for (const item of items) {
    const rawUrl: string = item?.url || '';
    const idMatch =
      rawUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/) || rawUrl.match(/\/([a-zA-Z0-9_-]{11})$/);
    const videoId = item?.id || (idMatch ? idMatch[1] : '');
    if (!videoId || seen.has(videoId)) continue;

    const rawTitle = String(item?.title || '').trim();
    const durSec = typeof item.duration === 'number' ? item.duration : 0;
    if (!isGenuineSongItem(rawTitle, durSec)) continue;

    seen.add(videoId);
    tracks.push({
      videoId,
      title: sanitizeSongTitle(rawTitle),
      artist: sanitizeSongArtist(item.uploaderName || 'YouTube Music Artist'),
      thumbnail: normalizeSquareThumbnail(item.thumbnail, videoId),
      durationText: formatDuration(durSec),
      durationSeconds: durSec,
      mediaType: 'song',
      catalogSource: 'youtube_music',
    });
  }

  // Fetch second page from Piped if available so standalone WebViews also get full song lists
  if (typeof data?.nextpage === 'string' && data.nextpage) {
    try {
      const nextUrl = `${baseUrl}/nextpage/search?nextpage=${encodeURIComponent(
        data.nextpage
      )}&q=${encodeURIComponent(query)}&filter=music_songs`;
      const nextRes = await fetchWithTimeout(nextUrl, signal, 3500);
      if (nextRes.ok) {
        const nextData = await nextRes.json();
        const nextItems = Array.isArray(nextData?.items) ? nextData.items : [];
        for (const item of nextItems) {
          const rawUrl: string = item?.url || '';
          const idMatch =
            rawUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/) || rawUrl.match(/\/([a-zA-Z0-9_-]{11})$/);
          const videoId = item?.id || (idMatch ? idMatch[1] : '');
          if (!videoId || seen.has(videoId)) continue;
          const rawTitle = String(item?.title || '').trim();
          const durSec = typeof item.duration === 'number' ? item.duration : 0;
          if (!isGenuineSongItem(rawTitle, durSec)) continue;

          seen.add(videoId);
          tracks.push({
            videoId,
            title: sanitizeSongTitle(rawTitle),
            artist: sanitizeSongArtist(item.uploaderName || 'YouTube Music Artist'),
            thumbnail: normalizeSquareThumbnail(item.thumbnail, videoId),
            durationText: formatDuration(durSec),
            durationSeconds: durSec,
            mediaType: 'song',
            catalogSource: 'youtube_music',
          });
        }
      }
    } catch {
      // Ignore nextpage error if first page succeeded
    }
  }

  if (tracks.length === 0) {
    throw new Error(`No YouTube Music songs found on ${baseUrl}`);
  }
  return tracks;
}

/**
 * Secondary Piped video search (`filter=videos` + `filter=music_videos`) for standalone APK/WebViews.
 */
async function searchViaPipedVideos(
  baseUrl: string,
  query: string,
  signal?: AbortSignal
): Promise<YouTubeTrack[]> {
  const [musicVideosOutcome, generalVideosOutcome] = await Promise.allSettled([
    fetchWithTimeout(`${baseUrl}/search?q=${encodeURIComponent(query)}&filter=music_videos`, signal, 4200).then(
      (r) => (r.ok ? r.json() : null)
    ),
    fetchWithTimeout(`${baseUrl}/search?q=${encodeURIComponent(query)}&filter=videos`, signal, 4200).then(
      (r) => (r.ok ? r.json() : null)
    ),
  ]);

  const combinedItems: any[] = [];
  if (musicVideosOutcome.status === 'fulfilled' && Array.isArray(musicVideosOutcome.value?.items)) {
    combinedItems.push(...musicVideosOutcome.value.items);
  }
  if (generalVideosOutcome.status === 'fulfilled' && Array.isArray(generalVideosOutcome.value?.items)) {
    combinedItems.push(...generalVideosOutcome.value.items);
  }

  const videos: YouTubeTrack[] = [];
  const seen = new Set<string>();

  for (const item of combinedItems) {
    const rawUrl: string = item?.url || '';
    const idMatch =
      rawUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/) || rawUrl.match(/\/([a-zA-Z0-9_-]{11})$/);
    const videoId = item?.id || (idMatch ? idMatch[1] : '');
    if (!videoId || seen.has(videoId)) continue;
    seen.add(videoId);

    const durSec = typeof item.duration === 'number' ? item.duration : 0;
    const views =
      typeof item.views === 'number' && item.views > 0
        ? item.views >= 1_000_000
          ? `${(item.views / 1_000_000).toFixed(1)}M views`
          : item.views >= 1_000
            ? `${Math.round(item.views / 1_000)}K views`
            : `${item.views} views`
        : undefined;

    videos.push({
      videoId,
      title: item.title || 'Untitled Video',
      artist: item.uploaderName?.replace(/ - Topic$/i, '') || 'YouTube Video',
      thumbnail: item.thumbnail?.trim() ? normalizeSquareThumbnail(item.thumbnail, videoId) : getHighResThumbnailUrl(videoId),
      durationText: formatDuration(durSec),
      durationSeconds: durSec,
      viewsText: views,
      mediaType: 'video',
      catalogSource: 'youtube_video',
    });
  }

  if (videos.length === 0) {
    throw new Error(`No YouTube videos found on ${baseUrl}`);
  }
  return videos;
}

async function resolveDirectVideoId(
  videoId: string,
  signal?: AbortSignal,
  mediaType: 'song' | 'video' = 'song'
): Promise<YouTubeTrack> {
  const res = await fetchWithTimeout(
    `https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=${videoId}&format=json`,
    signal,
    3000
  );
  if (!res.ok) {
    throw new Error(`Invalid or unembeddable YouTube track ID (${videoId}): HTTP ${res.status}`);
  }
  const info = await res.json();
  return {
    videoId,
    title: info?.title || `Track ${videoId}`,
    artist: info?.author_name?.replace(/ - Topic$/i, '') || 'YouTube Artist',
    thumbnail: getHighResThumbnailUrl(videoId),
    durationText: 'Direct',
    mediaType,
    catalogSource: mediaType === 'video' ? 'youtube_video' : 'youtube_music',
  };
}

/**
 * Searches the genuine YouTube Music Song Catalog (`WEB_REMIX` InnerTube / `filter=music_songs`).
 */
export async function searchYouTubeSongs(
  rawQuery: string,
  signal?: AbortSignal,
  options?: { bypassCache?: boolean }
): Promise<YouTubeTrack[]> {
  const query = rawQuery.trim();
  if (!query) return [];

  // 1. Direct YouTube Music / YouTube video ID or URL
  const directId = extractYouTubeId(query);
  if (directId) {
    const track = await resolveDirectVideoId(directId, signal, 'song');
    return [track];
  }

  const normalizedKey = query.toLowerCase();

  // 2. Return cached results immediately unless bypassCache is requested
  if (!options?.bypassCache) {
    const cached = memoryCache.get(normalizedKey);
    if (cached && cached.tracks.length > 0) {
      return cached.tracks;
    }
  }

  // 3. Deduplicate in-flight requests for the same query
  const existingInFlight = inFlightSearches.get(normalizedKey);
  if (existingInFlight && !signal?.aborted && !options?.bypassCache) {
    return existingInFlight;
  }

  const raceController = new AbortController();
  const onAbort = () => raceController.abort();
  if (signal) {
    if (signal.aborted) {
      raceController.abort();
      throw new DOMException('Aborted', 'AbortError');
    }
    signal.addEventListener('abort', onAbort, { once: true });
  }

  const searchPromise = (async () => {
    try {
      const nativeBridgeSearch = async (): Promise<YouTubeTrack[]> => {
        const bridge = typeof window !== 'undefined' ? window.AndroidApp : null;
        if (!bridge) {
          throw new Error('Native bridge search unavailable');
        }
        // Prefer non-blocking 4-thread Kotlin pool + disk cache on v3.2+ APK
        if (typeof bridge.searchYouTubeMusicAsync === 'function') {
          const parsed = await searchNativeYouTubeMusicAsync(query, raceController.signal);
          return parsed.map((t: any) => ({
            ...t,
            mediaType: 'song' as const,
            thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
          }));
        }
        // Legacy fallback for older APK versions
        if (typeof bridge.searchYouTubeMusic !== 'function') {
          throw new Error('Native bridge search unavailable');
        }
        const rawJson = bridge.searchYouTubeMusic(query);
        const parsed = JSON.parse(rawJson || '[]');
        if (!Array.isArray(parsed) || parsed.length === 0) {
          throw new Error('Empty native YTMusic response');
        }
        return parsed.map((t: any) => ({
          ...t,
          mediaType: 'song' as const,
          thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
        }));
      };

      const isStaticHost =
        typeof window !== 'undefined' &&
        (window.location.hostname.endsWith('.web.app') ||
          window.location.hostname.endsWith('.firebaseapp.com'));
      const hasNativeBridge =
        typeof window !== 'undefined' &&
        Boolean(
          window.AndroidApp &&
            (typeof window.AndroidApp.searchYouTubeMusicAsync === 'function' ||
              typeof window.AndroidApp.searchYouTubeMusic === 'function')
        );
      // Let official YouTube Music WEB_REMIX API (native APK bridge or backend /api/ytmusic/search) win first
      // so songs always carry genuine 1:1 lh3.googleusercontent.com album artwork instead of video thumbnails
      const fallbackDelayMs = hasNativeBridge || !isStaticHost ? 1600 : 0;

      const delayedPipedFallback = (baseUrl: string) =>
        new Promise<YouTubeTrack[]>((resolve, reject) => {
          const timer = globalThis.setTimeout(() => {
            searchViaPipedMusicSongsOnly(baseUrl, query, raceController.signal).then(resolve, reject);
          }, fallbackDelayMs);
          raceController.signal.addEventListener(
            'abort',
            () => {
              globalThis.clearTimeout(timer);
              reject(new DOMException('Aborted', 'AbortError'));
            },
            { once: true }
          );
        });

      const catalogProviders: Promise<YouTubeTrack[]>[] = [
        nativeBridgeSearch(),
        ...(isStaticHost
          ? []
          : [searchViaBackendYTMusicApi(query, Boolean(options?.bypassCache), raceController.signal)]),
        delayedPipedFallback('https://pipedapi.ducks.party'),
        delayedPipedFallback('https://api.piped.private.coffee'),
      ];

      const isOfficialYtmArt = (url?: string) =>
        Boolean(url) && (url!.includes('googleusercontent.com') || url!.includes('ggpht.com'));

      const winner = (await Promise.any(catalogProviders))
        .filter((t) => isGenuineSongItem(t.title, t.durationSeconds))
        .map((t) => ({
          ...t,
          title: sanitizeSongTitle(t.title),
          artist: sanitizeSongArtist(t.artist),
          mediaType: 'song' as const,
          catalogSource: 'youtube_music' as const,
          thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
        }))
        .sort((a, b) => Number(isOfficialYtmArt(b.thumbnail)) - Number(isOfficialYtmArt(a.thumbnail)));
      raceController.abort();
      saveToCache(normalizedKey, winner);
      return winner;
    } catch (err: any) {
      if (signal?.aborted) {
        throw new DOMException('Aborted', 'AbortError');
      }
      const subErrors: string[] = Array.isArray(err?.errors)
        ? err.errors.map((e: any) => e?.message || String(e))
        : [err?.message || 'Unknown YouTube Music search error'];
      throw new Error(`YouTube Music catalog search failed: ${subErrors[0]}`);
    } finally {
      inFlightSearches.delete(normalizedKey);
      if (signal) {
        signal.removeEventListener('abort', onAbort);
      }
    }
  })();

  inFlightSearches.set(normalizedKey, searchPromise);
  return searchPromise;
}

/**
 * Searches YouTube Music Videos AND general YouTube Videos so any song that is missing
 * from the YouTube Music audio catalog still appears in the Videos section.
 */
export async function searchYouTubeVideos(
  rawQuery: string,
  signal?: AbortSignal,
  options?: { bypassCache?: boolean }
): Promise<YouTubeTrack[]> {
  const query = rawQuery.trim();
  if (!query) return [];

  const directId = extractYouTubeId(query);
  if (directId) {
    const track = await resolveDirectVideoId(directId, signal, 'video');
    return [track];
  }

  const normalizedKey = query.toLowerCase();

  if (!options?.bypassCache) {
    const cached = videoMemoryCache.get(normalizedKey);
    if (cached && cached.tracks.length > 0) {
      return cached.tracks;
    }
  }

  const existingInFlight = inFlightVideoSearches.get(normalizedKey);
  if (existingInFlight && !signal?.aborted && !options?.bypassCache) {
    return existingInFlight;
  }

  const raceController = new AbortController();
  const onAbort = () => raceController.abort();
  if (signal) {
    if (signal.aborted) {
      raceController.abort();
      throw new DOMException('Aborted', 'AbortError');
    }
    signal.addEventListener('abort', onAbort, { once: true });
  }

  const videoSearchPromise = (async () => {
    try {
      const isStaticHost =
        typeof window !== 'undefined' &&
        (window.location.hostname.endsWith('.web.app') ||
          window.location.hostname.endsWith('.firebaseapp.com'));
      const fallbackDelayMs = isStaticHost ? 0 : 150;

      const delayedPipedVideoFallback = (baseUrl: string) =>
        new Promise<YouTubeTrack[]>((resolve, reject) => {
          const timer = globalThis.setTimeout(() => {
            searchViaPipedVideos(baseUrl, query, raceController.signal).then(resolve, reject);
          }, fallbackDelayMs);
          raceController.signal.addEventListener(
            'abort',
            () => {
              globalThis.clearTimeout(timer);
              reject(new DOMException('Aborted', 'AbortError'));
            },
            { once: true }
          );
        });

      const nativeVideoSearch = async (): Promise<YouTubeTrack[]> => {
        const parsed = await searchNativeYouTubeVideosAsync(query, raceController.signal);
        return parsed.map((t: any) => ({
          ...t,
          mediaType: 'video' as const,
          thumbnail: getHighResThumbnailUrl(t.videoId),
        }));
      };

      const videoProviders: Promise<YouTubeTrack[]>[] = [
        nativeVideoSearch(),
        ...(isStaticHost
          ? []
          : [searchVideosViaBackendApi(query, Boolean(options?.bypassCache), raceController.signal)]),
        delayedPipedVideoFallback('https://pipedapi.ducks.party'),
        delayedPipedVideoFallback('https://api.piped.private.coffee'),
      ];

      const winner = (await Promise.any(videoProviders)).map((t) => ({
        ...t,
        mediaType: 'video' as const,
        thumbnail: getHighResThumbnailUrl(t.videoId),
      }));
      raceController.abort();
      saveToVideoCache(normalizedKey, winner);
      return winner;
    } catch (err: any) {
      if (signal?.aborted) {
        throw new DOMException('Aborted', 'AbortError');
      }
      const subErrors: string[] = Array.isArray(err?.errors)
        ? err.errors.map((e: any) => e?.message || String(e))
        : [err?.message || 'Unknown YouTube Video search error'];
      throw new Error(`YouTube Video search failed: ${subErrors[0]}`);
    } finally {
      inFlightVideoSearches.delete(normalizedKey);
      if (signal) {
        signal.removeEventListener('abort', onAbort);
      }
    }
  })();

  inFlightVideoSearches.set(normalizedKey, videoSearchPromise);
  return videoSearchPromise;
}

/**
 * Revalidates a stale cached search query in the background without blocking UI.
 */
export async function refreshSearchInBackground(
  rawQuery: string
): Promise<{ songs: YouTubeTrack[] | null; videos: YouTubeTrack[] | null }> {
  const [songsRes, videosRes] = await Promise.allSettled([
    searchYouTubeSongs(rawQuery, undefined, { bypassCache: true }),
    searchYouTubeVideos(rawQuery, undefined, { bypassCache: true }),
  ]);
  return {
    songs: songsRes.status === 'fulfilled' ? songsRes.value : null,
    videos: videosRes.status === 'fulfilled' ? videosRes.value : null,
  };
}

const verifiedPlayableIdMap = new Map<string, string>();

export function getKnownPlayableVideoId(videoId: string): string {
  return verifiedPlayableIdMap.get(videoId) || videoId;
}

export function rememberPlayableAlternative(originalVideoId: string, workingVideoId: string): void {
  if (originalVideoId && workingVideoId) {
    verifiedPlayableIdMap.set(originalVideoId, workingVideoId);
  }
}

/**
 * Finds an embeddable YouTube video or song alternative if the primary track has
 * third-party embedding disabled by the uploader (YouTube Error 101 / 150 / 152).
 * Prioritizes standard YouTube videos and lyrical/audio uploads because Topic Art Tracks frequently block embeds.
 */
export async function findEmbeddableAlternative(
  track: YouTubeTrack,
  triedVideoIds: Set<string>,
  signal?: AbortSignal
): Promise<YouTubeTrack | null> {
  try {
    const cleanTitle = (track.title || '')
      .replace(/\(.*?\)|\[.*?\]/g, '')
      .replace(/official\s*(music\s*)?video|full\s*video|music\s*video|lyric\s*video/gi, '')
      .trim();
    const primaryArtist = (track.artist || '')
      .replace(/ - Topic$/i, '')
      .split(/[,&·|/]/)[0]
      .trim();
    const altQuery = `${cleanTitle || track.title} ${primaryArtist}`.trim();
    const [videosRes, songsRes] = await Promise.allSettled([
      searchYouTubeVideos(altQuery, signal),
      searchYouTubeSongs(`${altQuery} song`, signal),
    ]);
    const candidates: YouTubeTrack[] = [];
    if (videosRes.status === 'fulfilled') candidates.push(...videosRes.value);
    if (songsRes.status === 'fulfilled') candidates.push(...songsRes.value);

    const normalizeWords = (str: string) =>
      str
        .toLowerCase()
        .replace(/[^a-z0-9\s]/g, ' ')
        .split(/\s+/)
        .filter((w) => w.length >= 2);

    const targetWords = normalizeWords(cleanTitle || track.title);

    // 1. Prefer candidates whose title contains the key words of the requested track
    for (const candidate of candidates) {
      if (!candidate.videoId || triedVideoIds.has(candidate.videoId)) continue;
      const candTitleLower = candidate.title.toLowerCase();
      if (
        targetWords.length === 0 ||
        targetWords.every((w) => candTitleLower.includes(w)) ||
        (targetWords.length >= 2 &&
          targetWords.slice(0, 2).every((w) => candTitleLower.includes(w)))
      ) {
        rememberPlayableAlternative(track.videoId, candidate.videoId);
        return candidate;
      }
    }

    // 2. Fallback to any candidate sharing at least the primary title word
    if (targetWords.length > 0) {
      const primaryWord = targetWords[0];
      for (const candidate of candidates) {
        if (
          candidate.videoId &&
          !triedVideoIds.has(candidate.videoId) &&
          candidate.title.toLowerCase().includes(primaryWord)
        ) {
          rememberPlayableAlternative(track.videoId, candidate.videoId);
          return candidate;
        }
      }
    }

    // 3. Final fallback: first untried candidate from the specific title+artist query
    for (const candidate of candidates) {
      if (candidate.videoId && !triedVideoIds.has(candidate.videoId)) {
        rememberPlayableAlternative(track.videoId, candidate.videoId);
        return candidate;
      }
    }
  } catch {
    // Ignore errors
  }
  return null;
}

/**
 * Proactively verifies whether `track.videoId` is embeddable and warms up its stream/artwork
 * in the background so `Next` starts with near-zero delay.
 */
export function prewarmTrackPlayback(videoId?: string): void {
  const cleanId = (videoId || '').trim();
  if (!cleanId) return;
  const playableId = getKnownPlayableVideoId(cleanId);
  try {
    if (typeof window !== 'undefined' && typeof window.AndroidApp?.nativePreloadTrack === 'function') {
      window.AndroidApp.nativePreloadTrack(playableId);
    }
  } catch {}
}

export async function preloadNextTrackResources(
  track: YouTubeTrack,
  isHighQuality: boolean,
  signal?: AbortSignal
): Promise<string> {
  if (!track?.videoId) return '';

  const knownId = verifiedPlayableIdMap.get(track.videoId);
  if (knownId) {
    prewarmTrackPlayback(knownId);
    return knownId;
  }

  // 0. Immediately warm native ExoPlayer stream resolver without waiting for oEmbed
  prewarmTrackPlayback(track.videoId);

  // 1. Pre-warm original-source thumbnail artwork
  if (typeof window !== 'undefined' && typeof Image !== 'undefined') {
    const img = new Image();
    img.src = normalizeSquareThumbnail(track.thumbnail, track.videoId);
  }

  // 2. Verify oEmbed availability; if 401/403/404, resolve an embeddable alternative ahead of time
  let playableId = track.videoId;
  try {
    const oembedRes = await fetchWithTimeout(
      `https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=${encodeURIComponent(
        track.videoId
      )}&format=json`,
      signal,
      2800
    );
    if (oembedRes.ok) {
      verifiedPlayableIdMap.set(track.videoId, track.videoId);
    } else if (oembedRes.status === 401 || oembedRes.status === 403 || oembedRes.status === 404) {
      const alt = await findEmbeddableAlternative(track, new Set([track.videoId]), signal);
      if (alt?.videoId) {
        playableId = alt.videoId;
        verifiedPlayableIdMap.set(track.videoId, playableId);
      }
    }
  } catch {
    // Network/abort — keep original ID
  }

  if (signal?.aborted) return playableId;

  // 3. Warm native ExoPlayer or server audio stream resolver in background so Next starts instantly
  try {
    if (typeof window !== 'undefined' && typeof window.AndroidApp?.nativePreloadTrack === 'function') {
      window.AndroidApp.nativePreloadTrack(playableId);
    }

    const isStaticHost =
      typeof window !== 'undefined' &&
      (window.location.hostname.endsWith('.web.app') ||
        window.location.hostname.endsWith('.firebaseapp.com'));

    if (!isStaticHost) {
      const infoRes = await fetchWithTimeout(
        `/api/ytmusic/stream-info?videoId=${encodeURIComponent(playableId)}`,
        signal,
        3200
      );
      if (infoRes.ok && !signal?.aborted) {
        // Pre-buffer ~30 seconds of audio (~480KB at 128kbps; or ~192KB in Data Saver mode) into browser HTTP cache
        const preloadBytes = isHighQuality ? 491520 : 196608;
        void fetch(`/api/ytmusic/stream?videoId=${encodeURIComponent(playableId)}`, {
          headers: { Range: `bytes=0-${preloadBytes}` },
          signal,
        }).catch(() => {});
      }
    }
  } catch {
    // Ignore stream pre-buffer errors
  }

  return playableId;
}


const POPULAR_MUSIC_SUGGESTIONS: string[] = [
  'Tum Hi Ho Arijit Singh',
  'Kesariya Brahmastra',
  'Apna Bana Le Arijit Singh',
  'Pehle Bhi Main Vishal Mishra',
  'Satranga Animal',
  'O Maahi Dunki',
  'Chaleya Jawan',
  'Heeriye Jasleen Royal',
  'Raataan Lambiyan Shershaah',
  'Agar Tum Saath Ho',
  'Tere Hawaale Arijit Singh',
  'Sajni Laapataa Ladies',
  'Arijit Singh Romantic Hits',
  'Atif Aslam Best Songs',
  'Shreya Ghoshal Melodies',
  'KK Best Hindi Songs',
  'Zara Sa Jannat',
  'Tujh Mein Rab Dikhta Hai',
  'Kabira Yeh Jawaani Hai Deewani',
  'Ve Kamleya Rocky Aur Rani',
  'Phir Aur Kya Chahiye',
  'Husn Anuv Jain',
  'Diljit Dosanjh Hits',
  'Kishore Kumar Evergreen Songs',
  '90s Bollywood Romantic Songs',
  'Hindi Lo-Fi Chill Songs',
];

const suggestionMemoryCache = new Map<string, string[]>();

function sanitizeSuggestionQueryToSong(rawText: string): string {
  const cleaned = String(rawText || '')
    .replace(/\b(?:full\s*video(?:\s*song)?|official\s*(?:music\s*)?video|video\s*song|music\s*video|hd\s*video|4k\s*video|lyrical\s*video|whatsapp\s*status|status\s*video|movie\s*trailer|official\s*trailer|teaser|#shorts|shorts)\b/gi, '')
    .replace(/\s+/g, ' ')
    .trim();
  return cleaned;
}

function isVideoSuggestionNoise(rawText: string): boolean {
  const lower = String(rawText || '').toLowerCase().trim();
  if (!lower) return true;
  if (
    /\b(trailer|teaser|full\s*movie|episode|interview|reaction|behind\s*the\s*scenes|making\s*of|whatsapp\s*status|status\s*video|shorts|vlog|gameplay)\b/i.test(
      lower
    )
  ) {
    return true;
  }
  return false;
}

/**
 * Returns instant 0ms search suggestions combining recent user searches,
 * cached track titles/artists, and popular music queries — strictly filtered for Songs (no video noise).
 */
export function getInstantSuggestions(
  rawQuery: string,
  recentSearches: string[] = [],
  limit = 6
): string[] {
  const q = rawQuery.replace(/\s+/g, ' ').trim().toLowerCase();
  const seen = new Set<string>();
  const results: string[] = [];

  const normalizeKey = (str: string) =>
    str
      .replace(/\s+/g, ' ')
      .replace(/\s*-\s*/g, ' - ')
      .trim()
      .toLowerCase();

  const pushUnique = (text: string) => {
    if (isVideoSuggestionNoise(text)) return;
    const clean = sanitizeSuggestionQueryToSong(text);
    if (!clean || clean.length < 2) return;
    const key = normalizeKey(clean);
    if (!key || seen.has(key)) return;
    seen.add(key);
    results.push(clean);
  };

  if (!q) {
    for (const r of recentSearches) {
      pushUnique(r);
      if (results.length >= limit) return results;
    }
    for (const p of POPULAR_MUSIC_SUGGESTIONS) {
      pushUnique(p);
      if (results.length >= limit) return results;
    }
    return results;
  }

  // 1. Prefix matches in recent searches (excluding short partial substrings identical to current typing)
  for (const r of recentSearches) {
    const rKey = normalizeKey(r);
    if (rKey.includes(q) && (rKey !== q || q.length >= 4)) {
      pushUnique(r);
      if (results.length >= limit) return results;
    }
  }

  // 2. Cached suggestions from previous network autocomplete
  const cachedNet = suggestionMemoryCache.get(q);
  if (cachedNet) {
    for (const item of cachedNet) {
      pushUnique(item);
      if (results.length >= limit) return results;
    }
  }

  // 3. Popular music suggestions matching prefix first, then substring
  for (const p of POPULAR_MUSIC_SUGGESTIONS) {
    if (p.toLowerCase().startsWith(q)) {
      pushUnique(p);
      if (results.length >= limit) return results;
    }
  }
  for (const p of POPULAR_MUSIC_SUGGESTIONS) {
    if (p.toLowerCase().includes(q)) {
      pushUnique(p);
      if (results.length >= limit) return results;
    }
  }

  // 4. Cached song titles from session memory (only song mediaType)
  for (const [, entry] of memoryCache.entries()) {
    for (const t of entry.tracks) {
      if (t.mediaType === 'video') continue;
      if (t.title.toLowerCase().includes(q) || t.artist.toLowerCase().includes(q)) {
        pushUnique(`${sanitizeSongTitle(t.title)} - ${sanitizeSongArtist(t.artist)}`);
        if (results.length >= limit) return results;
      }
    }
  }

  return results;
}

/**
 * Returns instant playable Song objects matching the current search query from session cache
 * and the provided discovery song catalog so the Suggestions dropdown shows real Songs
 * (with 1:1 album art, song title, and artist) instead of videos.
 */
export function getSuggestedSongsForQuery(
  rawQuery: string,
  catalogTracks: YouTubeTrack[] = [],
  limit = 5
): YouTubeTrack[] {
  const q = rawQuery.replace(/\s+/g, ' ').trim().toLowerCase();
  const seenIds = new Set<string>();
  const seenTitleKeys = new Set<string>();
  const prefixMatches: YouTubeTrack[] = [];
  const substringMatches: YouTubeTrack[] = [];

  const addCandidate = (t: YouTubeTrack, isPrefix: boolean) => {
    if (!t?.videoId || t.mediaType === 'video') return;
    if (!isGenuineSongItem(t.title, t.durationSeconds)) return;
    if (seenIds.has(t.videoId)) return;
    const cleanTitle = sanitizeSongTitle(t.title);
    const cleanArtist = sanitizeSongArtist(t.artist);
    const titleKey = `${cleanTitle.toLowerCase()}::${cleanArtist.toLowerCase()}`;
    if (seenTitleKeys.has(titleKey)) return;

    seenIds.add(t.videoId);
    seenTitleKeys.add(titleKey);
    const normalizedTrack: YouTubeTrack = {
      ...t,
      title: cleanTitle,
      artist: cleanArtist,
      mediaType: 'song',
      thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
    };
    if (isPrefix) {
      prefixMatches.push(normalizedTrack);
    } else {
      substringMatches.push(normalizedTrack);
    }
  };

  if (!q) {
    for (const t of catalogTracks) {
      addCandidate(t, true);
      if (prefixMatches.length >= limit) break;
    }
    return prefixMatches.slice(0, limit);
  }

  const allPools: YouTubeTrack[] = [...catalogTracks];
  for (const [, entry] of memoryCache.entries()) {
    for (const t of entry.tracks) {
      if (t.mediaType !== 'video') {
        allPools.push(t);
      }
    }
  }

  const tokens = q.split(/\s+/).filter(Boolean);

  for (const t of allPools) {
    const titleLower = sanitizeSongTitle(t.title).toLowerCase();
    const artistLower = sanitizeSongArtist(t.artist).toLowerCase();
    const combined = `${titleLower} ${artistLower}`;
    if (titleLower.startsWith(q) || artistLower.startsWith(q)) {
      addCandidate(t, true);
    } else if (tokens.every((tok) => combined.includes(tok))) {
      addCandidate(t, false);
    }
    if (prefixMatches.length >= limit) break;
  }

  return [...prefixMatches, ...substringMatches].slice(0, limit);
}

/**
 * Fetches live YouTube Music song search autocomplete suggestions combined with instant local matches
 * using pure fetch (never injecting cross-origin <script> tags) and stripping video clutter.
 */
export async function fetchYouTubeSuggestions(
  rawQuery: string,
  recentSearches: string[] = [],
  signal?: AbortSignal,
  limit = 6
): Promise<string[]> {
  const query = rawQuery.replace(/\s+/g, ' ').trim();
  const instant = getInstantSuggestions(query, recentSearches, limit);
  if (!query) return instant;

  const key = query.toLowerCase();
  const cached = suggestionMemoryCache.get(key);
  if (cached && cached.length > 0) {
    return getInstantSuggestions(query, recentSearches, limit);
  }

  const fetchPipedSuggestions = async (baseUrl: string): Promise<string[]> => {
    const res = await fetchWithTimeout(
      `${baseUrl}/suggestions?query=${encodeURIComponent(query)}`,
      signal,
      2000
    );
    if (!res.ok) throw new Error('Piped suggestions failed');
    const data = await res.json();
    if (!Array.isArray(data) || data.length === 0) throw new Error('Empty suggestions');
    return data
      .map((s: any) => String(s || '').trim())
      .filter((s: string) => Boolean(s) && !isVideoSuggestionNoise(s))
      .map((s: string) => sanitizeSuggestionQueryToSong(s))
      .filter((s: string) => s.length >= 2);
  };

  const fetchNativeMusicSuggestions = async (): Promise<string[]> => {
    const list = await fetchNativeSuggestionsAsync(query, signal);
    const cleaned = list
      .filter((s: string) => Boolean(s) && !isVideoSuggestionNoise(s))
      .map((s: string) => sanitizeSuggestionQueryToSong(s))
      .filter((s: string) => s.length >= 2);
    if (cleaned.length === 0) throw new Error('Empty native music suggestions');
    return cleaned;
  };

  try {
    const liveList = await Promise.any([
      fetchNativeMusicSuggestions(),
      fetchPipedSuggestions('https://pipedapi.ducks.party'),
      fetchPipedSuggestions('https://api.piped.private.coffee'),
    ]);

    if (signal?.aborted) return instant;

    suggestionMemoryCache.set(key, liveList);
    const merged: string[] = [];
    const seen = new Set<string>();
    const normalizeKey = (str: string) =>
      str
        .replace(/\s+/g, ' ')
        .replace(/\s*-\s*/g, ' - ')
        .trim()
        .toLowerCase();

    const add = (val: string) => {
      if (isVideoSuggestionNoise(val)) return;
      const clean = sanitizeSuggestionQueryToSong(val);
      if (!clean || clean.length < 2) return;
      const k = normalizeKey(clean);
      if (!k || seen.has(k)) return;
      seen.add(k);
      merged.push(clean);
    };

    for (const r of recentSearches) {
      const rKey = normalizeKey(r);
      if (rKey.includes(key) && (rKey !== key || key.length >= 4)) add(r);
    }
    for (const s of liveList) {
      add(s);
      if (merged.length >= limit) break;
    }
    for (const i of instant) {
      if (merged.length >= limit) break;
      add(i);
    }
    return merged.slice(0, limit);
  } catch {
    return instant;
  }
}

export type SearchFilterCategory =
  | 'all'
  | 'songs'
  | 'videos'
  | 'albums'
  | 'artists'
  | 'community_playlists'
  | 'featured_playlists'
  | 'podcasts'
  | 'episodes';

export interface SearchCatalogItem {
  id: string;
  category: Exclude<SearchFilterCategory, 'all'>;
  title: string;
  subtitle: string;
  thumbnail: string;
  videoId?: string;
  browseId?: string;
  durationText?: string;
  durationSeconds?: number;
  viewsText?: string;
  album?: string;
  artist?: string;
  mediaType?: 'song' | 'video';
}

export interface CategorizedSearchResults {
  songs: YouTubeTrack[];
  videos: YouTubeTrack[];
  albums: SearchCatalogItem[];
  artists: SearchCatalogItem[];
  community_playlists: SearchCatalogItem[];
  featured_playlists: SearchCatalogItem[];
  podcasts: SearchCatalogItem[];
  episodes: SearchCatalogItem[];
}

export function createEmptyCategorizedResults(): CategorizedSearchResults {
  return {
    songs: [],
    videos: [],
    albums: [],
    artists: [],
    community_playlists: [],
    featured_playlists: [],
    podcasts: [],
    episodes: [],
  };
}

const categorizedMemoryCache = new Map<
  string,
  { data: CategorizedSearchResults; cachedAt: number }
>();

function extractYouTubeIdFromPipedUrl(url: string | undefined): string {
  if (!url) return '';
  const match = url.match(/(?:v=|\/watch\?v=|youtu\.be\/)([a-zA-Z0-9_-]{11})/);
  return match ? match[1] : '';
}

async function fetchPipedCategoryFallback(
  query: string,
  filter: Exclude<SearchFilterCategory, 'all' | 'songs' | 'videos'>,
  signal?: AbortSignal
): Promise<SearchCatalogItem[]> {
  const pipedFilterMap: Record<Exclude<SearchFilterCategory, 'all' | 'songs' | 'videos'>, string> = {
    albums: 'music_albums',
    artists: 'music_artists',
    community_playlists: 'playlists',
    featured_playlists: 'playlists',
    podcasts: 'channels',
    episodes: 'videos',
  };
  const pipedFilter = pipedFilterMap[filter];
  const searchQuery =
    filter === 'podcasts'
      ? `${query} podcast`
      : filter === 'episodes'
        ? `${query} podcast episode`
        : filter === 'featured_playlists'
          ? `${query} official playlist`
          : query;

  const hosts = ['https://pipedapi.ducks.party', 'https://api.piped.private.coffee'];
  for (const host of hosts) {
    try {
      const res = await fetchWithTimeout(
        `${host}/search?q=${encodeURIComponent(searchQuery)}&filter=${encodeURIComponent(pipedFilter)}`,
        signal,
        3200
      );
      if (!res.ok) continue;
      const data = await res.json();
      const rawItems: any[] = Array.isArray(data?.items) ? data.items : [];
      const mapped: SearchCatalogItem[] = [];
      const seen = new Set<string>();
      for (const item of rawItems) {
        const title = String(item?.name || item?.title || '').trim();
        if (!title) continue;
        const vid = extractYouTubeIdFromPipedUrl(item?.url);
        const browseId = String(item?.url || '').replace(/^\//, '');
        const id = vid || browseId || `${filter}_${title.toLowerCase()}`;
        if (seen.has(id)) continue;
        seen.add(id);

        const subParts: string[] = [];
        if (item?.uploaderName) subParts.push(String(item.uploaderName));
        if (typeof item?.subscribers === 'number' && item.subscribers > 0) {
          const subs =
            item.subscribers >= 1_000_000
              ? `${(item.subscribers / 1_000_000).toFixed(1)}M subscribers`
              : item.subscribers >= 1_000
                ? `${Math.round(item.subscribers / 1_000)}K subscribers`
                : `${item.subscribers} subscribers`;
          subParts.push(subs);
        } else if (typeof item?.videos === 'number' && item.videos > 0) {
          subParts.push(`${item.videos} tracks`);
        }

        mapped.push({
          id,
          category: filter,
          title,
          subtitle: subParts.join(' • ') || (filter === 'artists' ? 'Artist' : 'YouTube Music'),
          thumbnail: String(item?.thumbnail || (vid ? `https://i.ytimg.com/vi/${vid}/hqdefault.jpg` : '')),
          videoId: vid || undefined,
          browseId: browseId || undefined,
          durationSeconds: typeof item?.duration === 'number' && item.duration > 0 ? item.duration : undefined,
          artist: item?.uploaderName ? String(item.uploaderName) : undefined,
          mediaType: filter === 'episodes' ? 'song' : undefined,
        });
        if (mapped.length >= 16) break;
      }
      if (mapped.length > 0) return mapped;
    } catch {
      // Try next host
    }
  }
  return [];
}

/**
 * Fetches full YouTube Music categorized search results across all 9 filters:
 * All, Songs, Videos, Albums, Artists, Community playlists, Featured playlists, Podcasts, Episodes.
 * Uses local backend InnerTube endpoint first, then gracefully falls back to parallel
 * native/Piped queries so both Web and offline/static APK builds populate every filter smoothly.
 */
export async function searchYouTubeCategorized(
  rawQuery: string,
  filter: SearchFilterCategory = 'all',
  signal?: AbortSignal
): Promise<CategorizedSearchResults> {
  const query = rawQuery.replace(/\s+/g, ' ').trim();
  if (!query) return createEmptyCategorizedResults();

  const cacheKey = `${filter}::${query.toLowerCase()}`;
  const cached = categorizedMemoryCache.get(cacheKey);
  if (cached && Date.now() - cached.cachedAt < SEARCH_CACHE_STALE_MS) {
    return cached.data;
  }

  // 1. Primary path: server-side YouTube Music WEB_REMIX InnerTube categorized endpoint
  try {
    const res = await fetchWithTimeout(
      `/api/ytmusic/search?q=${encodeURIComponent(query)}&type=categorized&filter=${encodeURIComponent(filter)}`,
      signal,
      5800
    );
    if (res.ok) {
      const contentType = res.headers.get('content-type') || '';
      if (contentType.includes('application/json')) {
        const json = await res.json();
        if (json && (Array.isArray(json.songs) || Array.isArray(json.albums) || Array.isArray(json.artists))) {
          const parsed: CategorizedSearchResults = {
            songs: Array.isArray(json.songs) ? json.songs : [],
            videos: Array.isArray(json.videos) ? json.videos : [],
            albums: Array.isArray(json.albums) ? json.albums : [],
            artists: Array.isArray(json.artists) ? json.artists : [],
            community_playlists: Array.isArray(json.community_playlists) ? json.community_playlists : [],
            featured_playlists: Array.isArray(json.featured_playlists) ? json.featured_playlists : [],
            podcasts: Array.isArray(json.podcasts) ? json.podcasts : [],
            episodes: Array.isArray(json.episodes) ? json.episodes : [],
          };
          const hasAny =
            parsed.songs.length > 0 ||
            parsed.videos.length > 0 ||
            parsed.albums.length > 0 ||
            parsed.artists.length > 0 ||
            parsed.community_playlists.length > 0 ||
            parsed.featured_playlists.length > 0 ||
            parsed.podcasts.length > 0 ||
            parsed.episodes.length > 0;
          if (hasAny) {
            categorizedMemoryCache.set(cacheKey, { data: parsed, cachedAt: Date.now() });
            return parsed;
          }
        }
      }
    }
  } catch {
    // Fall through to client/native fallback (static Firebase hosting or APK)
  }

  if (signal?.aborted) return createEmptyCategorizedResults();

  // 2. Static Hosting / APK Fallback: build categorized shelves via native bridge + Piped API
  const fallback = createEmptyCategorizedResults();

  if (filter === 'all') {
    const [songsRes, videosRes, albumsRes, artistsRes, playlistsRes] = await Promise.allSettled([
      searchYouTubeSongs(query, signal),
      searchYouTubeVideos(query, signal),
      fetchPipedCategoryFallback(query, 'albums', signal),
      fetchPipedCategoryFallback(query, 'artists', signal),
      fetchPipedCategoryFallback(query, 'community_playlists', signal),
    ]);
    if (songsRes.status === 'fulfilled') fallback.songs = songsRes.value;
    if (videosRes.status === 'fulfilled') fallback.videos = videosRes.value;
    if (albumsRes.status === 'fulfilled') fallback.albums = albumsRes.value;
    if (artistsRes.status === 'fulfilled') fallback.artists = artistsRes.value;
    if (playlistsRes.status === 'fulfilled') fallback.community_playlists = playlistsRes.value;
  } else if (filter === 'songs') {
    fallback.songs = await searchYouTubeSongs(query, signal);
  } else if (filter === 'videos') {
    fallback.videos = await searchYouTubeVideos(query, signal);
  } else {
    fallback[filter] = await fetchPipedCategoryFallback(query, filter, signal);
  }

  // Synthesize artist & album cards from songs if upstream artist/album endpoints were rate-limited
  if (filter === 'all' || filter === 'artists') {
    if (fallback.artists.length === 0 && fallback.songs.length > 0) {
      const seenArtists = new Set<string>();
      for (const s of fallback.songs) {
        const primaryArtist = (s.artist || '').split(/[,&]/)[0].trim();
        if (!primaryArtist || primaryArtist.toLowerCase().includes('youtube music') || seenArtists.has(primaryArtist.toLowerCase())) {
          continue;
        }
        seenArtists.add(primaryArtist.toLowerCase());
        fallback.artists.push({
          id: `artist_${primaryArtist.toLowerCase().replace(/[^a-z0-9]+/g, '_')}`,
          category: 'artists',
          title: primaryArtist,
          subtitle: 'Artist',
          thumbnail: s.thumbnail,
          artist: primaryArtist,
        });
        if (fallback.artists.length >= 6) break;
      }
    }
  }

  if (filter === 'all' || filter === 'albums') {
    if (fallback.albums.length === 0 && fallback.songs.length > 0) {
      const seenAlbums = new Set<string>();
      for (const s of fallback.songs) {
        const albumName = (s.album || '').trim();
        if (!albumName || seenAlbums.has(albumName.toLowerCase())) continue;
        seenAlbums.add(albumName.toLowerCase());
        fallback.albums.push({
          id: `album_${albumName.toLowerCase().replace(/[^a-z0-9]+/g, '_')}`,
          category: 'albums',
          title: albumName,
          subtitle: `Album • ${s.artist}`,
          thumbnail: s.thumbnail,
          artist: s.artist,
          album: albumName,
        });
        if (fallback.albums.length >= 6) break;
      }
    }
  }

  categorizedMemoryCache.set(cacheKey, { data: fallback, cachedAt: Date.now() });
  return fallback;
}


