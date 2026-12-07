import type { NeetQuestion, NeetSubjectId } from '../components/PrepareExamSection';

export interface IdbSubjectQuestionCache {
  cacheKey: string;
  subjectId: NeetSubjectId;
  chapterId: string;
  slots: Record<number, NeetQuestion>;
  questions: NeetQuestion[];
  totalTarget: number;
  updatedAt: number;
}

const IDB_DB_NAME = 'kashish_neet_exam_idb_v1';
const IDB_DB_VERSION = 1;
const IDB_STORE_CACHE = 'question_caches';
const LS_PREFIX_CACHE = 'kashish_neet_qcache_v1_';

// In-memory mirror hydrated from IndexedDB + localStorage for 0ms synchronous reads & offline access
const memoryCacheMirror = new Map<string, IdbSubjectQuestionCache>();
let idbOpenPromise: Promise<IDBDatabase | null> | null = null;

export function buildNeetCacheKey(
  subjectId: NeetSubjectId,
  chapterId?: string | null
): string {
  if (chapterId && chapterId !== 'all') {
    return `${subjectId}__${chapterId}`;
  }
  return subjectId;
}

function normalizeSlots(
  rawSlots?: Record<number, NeetQuestion>,
  rawQuestions?: NeetQuestion[]
): { slots: Record<number, NeetQuestion>; ordered: NeetQuestion[] } {
  const slots: Record<number, NeetQuestion> = {};
  if (rawSlots && typeof rawSlots === 'object') {
    Object.entries(rawSlots).forEach(([k, v]) => {
      const idx = Number(k);
      if (Number.isInteger(idx) && idx >= 0 && v && v.question) {
        slots[idx] = { ...v, id: idx + 1 };
      }
    });
  } else if (Array.isArray(rawQuestions)) {
    rawQuestions.forEach((q, idx) => {
      if (q && q.question) {
        slots[idx] = { ...q, id: idx + 1 };
      }
    });
  }
  const ordered = Object.keys(slots)
    .map(Number)
    .sort((a, b) => a - b)
    .map((idx) => slots[idx]);
  return { slots, ordered };
}

function openNeetIdb(): Promise<IDBDatabase | null> {
  if (typeof window === 'undefined' || !('indexedDB' in window)) {
    return Promise.resolve(null);
  }
  if (idbOpenPromise) {
    return idbOpenPromise;
  }
  idbOpenPromise = new Promise((resolve) => {
    try {
      const request = window.indexedDB.open(IDB_DB_NAME, IDB_DB_VERSION);
      request.onupgradeneeded = () => {
        const db = request.result;
        if (!db.objectStoreNames.contains(IDB_STORE_CACHE)) {
          db.createObjectStore(IDB_STORE_CACHE, { keyPath: 'cacheKey' });
        }
      };
      request.onsuccess = () => {
        resolve(request.result);
      };
      request.onerror = () => {
        idbOpenPromise = null;
        resolve(null);
      };
    } catch {
      idbOpenPromise = null;
      resolve(null);
    }
  });
  return idbOpenPromise;
}

/**
 * Hydrates all cached question sets from IndexedDB into the fast in-memory mirror
 * so offline mode and subject/chapter cards have instant access to all cached questions.
 */
export async function hydrateAllNeetIdbCaches(): Promise<number> {
  const db = await openNeetIdb();
  if (!db) return 0;

  return new Promise((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE_CACHE, 'readonly');
      const store = tx.objectStore(IDB_STORE_CACHE);
      const req = store.getAll();
      req.onsuccess = () => {
        const rows = Array.isArray(req.result) ? req.result : [];
        let hydratedCount = 0;
        rows.forEach((item: any) => {
          if (!item || !item.cacheKey || !item.subjectId) return;
          const { slots, ordered } = normalizeSlots(item.slots, item.questions);
          if (ordered.length === 0) return;
          const record: IdbSubjectQuestionCache = {
            cacheKey: String(item.cacheKey),
            subjectId: item.subjectId,
            chapterId: String(item.chapterId || 'all'),
            slots,
            questions: ordered,
            totalTarget: Number(item.totalTarget || 45),
            updatedAt: Number(item.updatedAt || Date.now()),
          };
          memoryCacheMirror.set(record.cacheKey, record);
          hydratedCount += 1;
        });
        resolve(hydratedCount);
      };
      req.onerror = () => resolve(0);
    } catch {
      resolve(0);
    }
  });
}

/**
 * Synchronous read from in-memory IndexedDB mirror (with localStorage fallback).
 */
export function loadNeetCacheSync(
  subjectId: NeetSubjectId,
  chapterId?: string | null
): IdbSubjectQuestionCache | null {
  const cacheKey = buildNeetCacheKey(subjectId, chapterId);
  const mirrored = memoryCacheMirror.get(cacheKey);
  if (mirrored && mirrored.questions.length > 0) {
    return mirrored;
  }

  try {
    const raw = window.localStorage.getItem(`${LS_PREFIX_CACHE}${cacheKey}`);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed) return null;
    const { slots, ordered } = normalizeSlots(parsed.slots, parsed.questions);
    if (ordered.length === 0) return null;
    const record: IdbSubjectQuestionCache = {
      cacheKey,
      subjectId,
      chapterId: chapterId || 'all',
      slots,
      questions: ordered,
      totalTarget: Number(parsed.totalTarget || 45),
      updatedAt: Number(parsed.updatedAt || Date.now()),
    };
    memoryCacheMirror.set(cacheKey, record);
    return record;
  } catch {
    return null;
  }
}

/**
 * Asynchronous read directly from IndexedDB (with memory + localStorage fallback)
 * for instant offline loading.
 */
export async function loadNeetCacheFromIdb(
  subjectId: NeetSubjectId,
  chapterId?: string | null
): Promise<IdbSubjectQuestionCache | null> {
  const cacheKey = buildNeetCacheKey(subjectId, chapterId);
  const db = await openNeetIdb();
  if (db) {
    const idbRecord = await new Promise<IdbSubjectQuestionCache | null>((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE_CACHE, 'readonly');
        const store = tx.objectStore(IDB_STORE_CACHE);
        const req = store.get(cacheKey);
        req.onsuccess = () => {
          const item = req.result;
          if (!item) {
            resolve(null);
            return;
          }
          const { slots, ordered } = normalizeSlots(item.slots, item.questions);
          if (ordered.length === 0) {
            resolve(null);
            return;
          }
          const normalized: IdbSubjectQuestionCache = {
            cacheKey,
            subjectId,
            chapterId: String(item.chapterId || chapterId || 'all'),
            slots,
            questions: ordered,
            totalTarget: Number(item.totalTarget || 45),
            updatedAt: Number(item.updatedAt || Date.now()),
          };
          memoryCacheMirror.set(cacheKey, normalized);
          resolve(normalized);
        };
        req.onerror = () => resolve(null);
      } catch {
        resolve(null);
      }
    });

    if (idbRecord) {
      return idbRecord;
    }
  }

  return loadNeetCacheSync(subjectId, chapterId);
}

/**
 * Persists question slots to both IndexedDB (primary offline store) and localStorage (fast fallback).
 */
export async function saveNeetCacheToIdb(
  subjectId: NeetSubjectId,
  chapterId: string | null | undefined,
  slotMap: Record<number, NeetQuestion>,
  totalTarget: number
): Promise<void> {
  const cacheKey = buildNeetCacheKey(subjectId, chapterId);
  const { slots, ordered } = normalizeSlots(slotMap);
  const payload: IdbSubjectQuestionCache = {
    cacheKey,
    subjectId,
    chapterId: chapterId || 'all',
    slots,
    questions: ordered,
    totalTarget,
    updatedAt: Date.now(),
  };

  memoryCacheMirror.set(cacheKey, payload);

  try {
    window.localStorage.setItem(`${LS_PREFIX_CACHE}${cacheKey}`, JSON.stringify(payload));
  } catch {
    // IndexedDB handles large 180-question payloads even if localStorage quota is full
  }

  const db = await openNeetIdb();
  if (!db) return;

  await new Promise<void>((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE_CACHE, 'readwrite');
      const store = tx.objectStore(IDB_STORE_CACHE);
      store.put(payload);
      tx.oncomplete = () => resolve();
      tx.onerror = () => resolve();
    } catch {
      resolve();
    }
  });
}

/**
 * Clears cached questions from IndexedDB, memory mirror, and localStorage.
 */
export async function clearNeetCacheFromIdb(
  subjectId?: NeetSubjectId,
  chapterId?: string | null
): Promise<void> {
  if (subjectId) {
    const cacheKey = buildNeetCacheKey(subjectId, chapterId);
    memoryCacheMirror.delete(cacheKey);
    try {
      window.localStorage.removeItem(`${LS_PREFIX_CACHE}${cacheKey}`);
    } catch {}

    const db = await openNeetIdb();
    if (!db) return;
    await new Promise<void>((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE_CACHE, 'readwrite');
        tx.objectStore(IDB_STORE_CACHE).delete(cacheKey);
        tx.oncomplete = () => resolve();
        tx.onerror = () => resolve();
      } catch {
        resolve();
      }
    });
  } else {
    memoryCacheMirror.clear();
    try {
      const keysToRemove: string[] = [];
      for (let i = 0; i < window.localStorage.length; i++) {
        const k = window.localStorage.key(i);
        if (k && k.startsWith(LS_PREFIX_CACHE)) {
          keysToRemove.push(k);
        }
      }
      keysToRemove.forEach((k) => window.localStorage.removeItem(k));
    } catch {}

    const db = await openNeetIdb();
    if (!db) return;
    await new Promise<void>((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE_CACHE, 'readwrite');
        tx.objectStore(IDB_STORE_CACHE).clear();
        tx.oncomplete = () => resolve();
        tx.onerror = () => resolve();
      } catch {
        resolve();
      }
    });
  }
}
