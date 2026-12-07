import React, { useState, useEffect, useRef, useCallback, useMemo } from 'react';
import {
  ArrowLeft,
  Settings,
  RefreshCw,
  BookOpen,
  CheckCircle2,
  XCircle,
  Lock,
  Unlock,
  KeyRound,
  AlertCircle,
  ChevronLeft,
  ChevronRight,
  Eye,
  EyeOff,
  Award,
  Atom,
  FlaskConical,
  Sprout,
  HeartPulse,
  Dna,
  GraduationCap,
  Sparkles,
  Layers,
  X,
  Database,
  WifiOff,
  Zap,
} from 'lucide-react';
import { triggerHaptic, showNativeToast, logNativeActivity } from '../androidBridge';
import { romanticAudio } from '../audio';
import {
  NeetChapterSpec,
  getChaptersForSubject,
} from '../data/neetChapters';
import {
  hydrateAllNeetIdbCaches,
  loadNeetCacheSync,
  loadNeetCacheFromIdb,
  saveNeetCacheToIdb,
  clearNeetCacheFromIdb,
} from '../utils/neetIdbCache';

export type NeetSubjectId =
  | 'physics'
  | 'chemistry'
  | 'botany'
  | 'zoology'
  | 'complete_biology'
  | 'full_mock';

export interface NeetSectionSlice {
  key: string;
  label: string;
  promptTopic: string;
  startIndex: number;
  count: number;
}

export interface NeetSubjectSpec {
  id: NeetSubjectId;
  title: string;
  totalQuestions: number;
  maxMarks: number;
  subtitle: string;
  batchSubjects: string[];
  sections: NeetSectionSlice[];
}

export interface NeetQuestion {
  id: number;
  question: string;
  options: [string, string, string, string];
  correctIndex: number;
  explanation: string;
  subjectTag?: string;
}

interface SubjectQuestionCache {
  subjectId: NeetSubjectId;
  chapterId?: string;
  slots?: Record<number, NeetQuestion>;
  questions: NeetQuestion[];
  totalTarget: number;
  updatedAt: number;
}

interface ActiveQuizAttempt {
  subjectId: NeetSubjectId;
  chapterId?: string;
  currentIndex: number;
  answers: Record<number, number>;
  updatedAt: number;
}

interface SubjectLatestScore {
  subjectId: NeetSubjectId;
  chapterName?: string;
  attempted: number;
  skipped: number;
  correct: number;
  wrong: number;
  score: number;
  maxMarks: number;
  totalQuestions: number;
  completedAt: number;
}

const STORAGE_KEY_API = 'kashish_neet_gemini_api_key_v1';
const STORAGE_PREFIX_ATTEMPT = 'kashish_neet_attempt_v1_';
const STORAGE_PREFIX_SCORE = 'kashish_neet_score_v1_';
const FIRST_BATCH_SIZE = 6;
const PREFETCH_NEXT_SIZE = 5;
const NEXT_BATCH_SIZE = 10;

export const NEET_SUBJECTS: NeetSubjectSpec[] = [
  {
    id: 'physics',
    title: 'Physics',
    totalQuestions: 45,
    maxMarks: 180,
    subtitle: 'Class 11 & 12 NCERT Mechanics, Electrodynamics, Optics & Modern Physics',
    batchSubjects: ['Physics', 'Physics', 'Physics'],
    sections: [
      { key: 'physics', label: 'Physics', promptTopic: 'Physics', startIndex: 0, count: 45 },
    ],
  },
  {
    id: 'chemistry',
    title: 'Chemistry',
    totalQuestions: 45,
    maxMarks: 180,
    subtitle: 'Physical, Organic & Inorganic Chemistry strictly from rationalised NCERT',
    batchSubjects: [
      'Physical Chemistry (NCERT Class 11 & 12)',
      'Organic Chemistry (NCERT Class 11 & 12)',
      'Inorganic Chemistry (NCERT Class 11 & 12)',
    ],
    sections: [
      {
        key: 'chemistry',
        label: 'Chemistry',
        promptTopic: 'Chemistry (Physical, Organic & Inorganic NCERT Class 11 & 12)',
        startIndex: 0,
        count: 45,
      },
    ],
  },
  {
    id: 'botany',
    title: 'Botany',
    totalQuestions: 45,
    maxMarks: 180,
    subtitle: 'Plant Diversity, Cell Biology, Plant Physiology, Genetics & Ecology',
    batchSubjects: ['Botany', 'Botany', 'Botany'],
    sections: [
      { key: 'botany', label: 'Botany', promptTopic: 'Botany', startIndex: 0, count: 45 },
    ],
  },
  {
    id: 'zoology',
    title: 'Zoology',
    totalQuestions: 45,
    maxMarks: 180,
    subtitle: 'Animal Kingdom, Human Physiology, Reproduction, Evolution & Biotechnology',
    batchSubjects: ['Zoology', 'Zoology', 'Zoology'],
    sections: [
      { key: 'zoology', label: 'Zoology', promptTopic: 'Zoology', startIndex: 0, count: 45 },
    ],
  },
  {
    id: 'complete_biology',
    title: 'Complete Biology',
    totalQuestions: 90,
    maxMarks: 360,
    subtitle: 'Full 90-question NEET Biology paper combining Botany (45) & Zoology (45)',
    batchSubjects: ['Botany', 'Botany', 'Botany', 'Zoology', 'Zoology', 'Zoology'],
    sections: [
      { key: 'botany', label: 'Botany', promptTopic: 'Botany', startIndex: 0, count: 45 },
      { key: 'zoology', label: 'Zoology', promptTopic: 'Zoology', startIndex: 45, count: 45 },
    ],
  },
  {
    id: 'full_mock',
    title: 'Full NEET Mock Test',
    totalQuestions: 180,
    maxMarks: 720,
    subtitle: 'Complete NTA pattern: Physics (45), Chemistry (45), Botany (45) & Zoology (45)',
    batchSubjects: [
      'Physics',
      'Physics',
      'Physics',
      'Chemistry',
      'Chemistry',
      'Chemistry',
      'Botany',
      'Botany',
      'Botany',
      'Zoology',
      'Zoology',
      'Zoology',
    ],
    sections: [
      { key: 'physics', label: 'Physics', promptTopic: 'Physics', startIndex: 0, count: 45 },
      { key: 'chemistry', label: 'Chemistry', promptTopic: 'Chemistry', startIndex: 45, count: 45 },
      { key: 'botany', label: 'Botany', promptTopic: 'Botany', startIndex: 90, count: 45 },
      { key: 'zoology', label: 'Zoology', promptTopic: 'Zoology', startIndex: 135, count: 45 },
    ],
  },
];

function getEffectiveSections(
  subject: NeetSubjectSpec,
  chapter: NeetChapterSpec | null
): NeetSectionSlice[] {
  if (chapter && chapter.id !== 'all') {
    const areaLabel = chapter.subjectArea || subject.title;
    return [
      {
        key: chapter.id,
        label: chapter.name,
        promptTopic: `${areaLabel} — NCERT Class ${chapter.classLevel} Chapter "${chapter.name}" ONLY`,
        startIndex: 0,
        count: 45,
      },
    ];
  }
  return subject.sections;
}

function getEffectiveTotalQuestions(
  subject: NeetSubjectSpec,
  chapter: NeetChapterSpec | null
): number {
  if (chapter && chapter.id !== 'all') {
    return 45;
  }
  return subject.totalQuestions;
}

function getStorageKeyPart(subjectId: NeetSubjectId, chapterId?: string | null): string {
  if (chapterId && chapterId !== 'all') {
    return `${subjectId}__${chapterId}`;
  }
  return subjectId;
}

function getSubjectIcon(id: NeetSubjectId) {
  switch (id) {
    case 'physics':
      return Atom;
    case 'chemistry':
      return FlaskConical;
    case 'botany':
      return Sprout;
    case 'zoology':
      return HeartPulse;
    case 'complete_biology':
      return Dna;
    case 'full_mock':
      return GraduationCap;
  }
}

function loadStoredApiKey(): string {
  try {
    return (window.localStorage.getItem(STORAGE_KEY_API) || '').trim();
  } catch {
    return '';
  }
}

function saveStoredApiKey(key: string): void {
  try {
    const trimmed = key.trim();
    if (trimmed) {
      window.localStorage.setItem(STORAGE_KEY_API, trimmed);
    } else {
      window.localStorage.removeItem(STORAGE_KEY_API);
    }
  } catch {}
}

function loadSubjectCache(
  subjectId: NeetSubjectId,
  chapterId?: string | null
): SubjectQuestionCache | null {
  const idbCached = loadNeetCacheSync(subjectId, chapterId);
  if (!idbCached) return null;
  return {
    subjectId: idbCached.subjectId,
    chapterId: idbCached.chapterId,
    slots: idbCached.slots,
    questions: idbCached.questions,
    totalTarget: idbCached.totalTarget,
    updatedAt: idbCached.updatedAt,
  };
}

function saveSubjectCache(
  subjectId: NeetSubjectId,
  chapterId: string | null | undefined,
  slotMap: Record<number, NeetQuestion>,
  totalTarget: number
): void {
  void saveNeetCacheToIdb(subjectId, chapterId, slotMap, totalTarget);
}

function clearSubjectCache(subjectId?: NeetSubjectId, chapterId?: string | null): void {
  void clearNeetCacheFromIdb(subjectId, chapterId);
  try {
    if (subjectId) {
      const keyPart = getStorageKeyPart(subjectId, chapterId);
      window.localStorage.removeItem(`${STORAGE_PREFIX_ATTEMPT}${keyPart}`);
    } else {
      const keysToRemove: string[] = [];
      for (let i = 0; i < window.localStorage.length; i++) {
        const k = window.localStorage.key(i);
        if (k && k.startsWith(STORAGE_PREFIX_ATTEMPT)) {
          keysToRemove.push(k);
        }
      }
      keysToRemove.forEach((k) => window.localStorage.removeItem(k));
    }
  } catch {}
}

function loadActiveAttempt(
  subjectId: NeetSubjectId,
  chapterId?: string | null
): ActiveQuizAttempt | null {
  try {
    const keyPart = getStorageKeyPart(subjectId, chapterId);
    const raw = window.localStorage.getItem(`${STORAGE_PREFIX_ATTEMPT}${keyPart}`);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as ActiveQuizAttempt;
    if (!parsed || typeof parsed.currentIndex !== 'number' || !parsed.answers) return null;
    return parsed;
  } catch {
    return null;
  }
}

function saveActiveAttempt(
  subjectId: NeetSubjectId,
  chapterId: string | null | undefined,
  currentIndex: number,
  answers: Record<number, number>
): void {
  try {
    const keyPart = getStorageKeyPart(subjectId, chapterId);
    const attempt: ActiveQuizAttempt = {
      subjectId,
      chapterId: chapterId || 'all',
      currentIndex,
      answers,
      updatedAt: Date.now(),
    };
    window.localStorage.setItem(`${STORAGE_PREFIX_ATTEMPT}${keyPart}`, JSON.stringify(attempt));
  } catch {}
}

function clearActiveAttempt(subjectId: NeetSubjectId, chapterId?: string | null): void {
  try {
    const keyPart = getStorageKeyPart(subjectId, chapterId);
    window.localStorage.removeItem(`${STORAGE_PREFIX_ATTEMPT}${keyPart}`);
  } catch {}
}

function loadAllLatestScores(): Partial<Record<NeetSubjectId, SubjectLatestScore>> {
  const result: Partial<Record<NeetSubjectId, SubjectLatestScore>> = {};
  try {
    NEET_SUBJECTS.forEach((s) => {
      const raw = window.localStorage.getItem(`${STORAGE_PREFIX_SCORE}${s.id}`);
      if (raw) {
        const parsed = JSON.parse(raw) as SubjectLatestScore;
        if (parsed && typeof parsed.score === 'number') {
          result[s.id] = parsed;
        }
      }
    });
  } catch {}
  return result;
}

function saveLatestScore(scoreData: SubjectLatestScore): void {
  try {
    window.localStorage.setItem(
      `${STORAGE_PREFIX_SCORE}${scoreData.subjectId}`,
      JSON.stringify(scoreData)
    );
  } catch {}
}

function sanitizeGeminiApiKey(rawKey: string): string {
  return rawKey
    .trim()
    .replace(/^["'\s]+|["'\s]+$/g, '')
    .replace(/^Bearer\s+/i, '')
    .replace(/\s+/g, '');
}

function buildSystemInstruction(subjectLabel: string): string {
  return `You are an official NTA NEET UG paper setter. Generate strictly NEET-UG level MCQs for ${subjectLabel} strictly from NCERT Class 11 & 12 rationalised syllabus. Zero out-of-syllabus or non-NEET questions. Use plain Unicode symbols (Δ, θ, λ, α, β, γ, μ, Ω, π, √, →, ⇌, ×, ², ³, ⁻) instead of LaTeX backslash commands. Return ONLY a valid JSON array: [{"id": 1, "question": "", "options": ["", "", "", ""], "correctIndex": 0, "explanation": ""}]`;
}

function sanitizeRawGeminiJsonText(rawText: string): string {
  let cleaned = rawText.trim();
  if (cleaned.startsWith('```')) {
    cleaned = cleaned.replace(/^```(?:json)?/i, '').replace(/```$/, '').trim();
  }
  const firstBracket = cleaned.indexOf('[');
  const lastBracket = cleaned.lastIndexOf(']');
  if (firstBracket !== -1 && lastBracket > firstBracket) {
    cleaned = cleaned.slice(firstBracket, lastBracket + 1);
  } else if (firstBracket !== -1) {
    // Recover truncated JSON array up to the last complete object '}'
    const sliceFromBracket = cleaned.slice(firstBracket);
    const lastBrace = sliceFromBracket.lastIndexOf('}');
    if (lastBrace !== -1) {
      cleaned = `${sliceFromBracket.slice(0, lastBrace + 1)}]`;
    }
  }

  // Replace common LaTeX math sequences that collide with JSON escape chars (\f, \t, \b, \r) or invalid escapes
  cleaned = cleaned
    .replace(/\\\\/g, '__KASHISH_DBL_BS__')
    .replace(/\\"/g, '__KASHISH_ESC_QUOTE__')
    .replace(/\\n/g, '__KASHISH_ESC_NL__')
    .replace(/\\t(?![a-zA-Z])/g, ' ')
    .replace(/\\theta/g, 'θ')
    .replace(/\\times/g, '×')
    .replace(/\\tau/g, 'τ')
    .replace(/\\beta/g, 'β')
    .replace(/\\rightarrow/g, '→')
    .replace(/\\rightleftharpoons/g, '⇌')
    .replace(/\\rho/g, 'ρ')
    .replace(/\\frac/g, 'frac')
    .replace(/\\Delta/g, 'Δ')
    .replace(/\\lambda/g, 'λ')
    .replace(/\\alpha/g, 'α')
    .replace(/\\gamma/g, 'γ')
    .replace(/\\mu/g, 'μ')
    .replace(/\\Omega/g, 'Ω')
    .replace(/\\omega/g, 'ω')
    .replace(/\\pi/g, 'π')
    .replace(/\\sigma/g, 'σ')
    .replace(/\\sqrt/g, '√')
    .replace(/\\infty/g, '∞')
    .replace(/\\pm/g, '±')
    .replace(/\\leq/g, '≤')
    .replace(/\\geq/g, '≥')
    .replace(/\\neq/g, '≠')
    .replace(/\\approx/g, '≈')
    .replace(/\\cdot/g, '·')
    .replace(/\\degree|\\circ/g, '°')
    .replace(/\\(?:vec|hat|bar|overline|text|mathrm)\b/g, '')
    .replace(/\\(?![/u][0-9a-fA-F]{4})/g, '')
    .replace(/__KASHISH_ESC_NL__/g, '\\n')
    .replace(/__KASHISH_ESC_QUOTE__/g, '\\"')
    .replace(/__KASHISH_DBL_BS__/g, '\\\\');

  return cleaned;
}

function parseQuestionsJson(
  rawText: string,
  startId: number,
  subjectTag: string
): NeetQuestion[] {
  const sanitized = sanitizeRawGeminiJsonText(rawText);
  let parsed: any;
  try {
    parsed = JSON.parse(sanitized);
  } catch {
    // Fallback: extract individual JSON objects if outer array had trailing syntax noise
    const objMatches = sanitized.match(/\{[\s\S]*?"question"\s*:[\s\S]*?"options"\s*:\s*\[[\s\S]*?\][\s\S]*?\}/g);
    if (objMatches && objMatches.length > 0) {
      parsed = objMatches
        .map((m) => {
          try {
            return JSON.parse(m);
          } catch {
            return null;
          }
        })
        .filter(Boolean);
    } else {
      throw new Error('Could not parse MCQ JSON response from Gemini.');
    }
  }

  if (parsed && !Array.isArray(parsed) && Array.isArray(parsed.questions)) {
    parsed = parsed.questions;
  }
  if (!Array.isArray(parsed)) {
    throw new Error('Model response was not a JSON array.');
  }

  const normalized: NeetQuestion[] = [];
  parsed.forEach((item: any) => {
    const qText = String(item?.question || '').trim();
    const rawOpts = Array.isArray(item?.options) ? item.options : [];
    if (!qText || rawOpts.length < 4) return;
    const opts: [string, string, string, string] = [
      String(rawOpts[0] ?? '').trim().replace(/^[A-D][).:\-\s]+/i, ''),
      String(rawOpts[1] ?? '').trim().replace(/^[A-D][).:\-\s]+/i, ''),
      String(rawOpts[2] ?? '').trim().replace(/^[A-D][).:\-\s]+/i, ''),
      String(rawOpts[3] ?? '').trim().replace(/^[A-D][).:\-\s]+/i, ''),
    ];
    let cIdx = Number(item?.correctIndex);
    if (!Number.isInteger(cIdx) || cIdx < 0 || cIdx > 3) {
      cIdx = 0;
    }
    const exp = String(
      item?.explanation || 'Based on NCERT Class 11 & 12 rationalised syllabus.'
    ).trim();
    normalized.push({
      id: startId + normalized.length,
      question: qText,
      options: opts,
      correctIndex: cIdx,
      explanation: exp,
      subjectTag,
    });
  });

  if (normalized.length === 0) {
    throw new Error('No valid MCQs found in Gemini response.');
  }
  return normalized;
}

interface GeminiBatchError extends Error {
  status?: number;
  isInvalidKey?: boolean;
}

const GEMINI_MODEL_CANDIDATES = [
  'gemini-2.5-flash',
  'gemini-2.5-flash-lite',
  'gemini-4-hydrogen',
  'gemini-3.1-flash-lite',
];

const NEET_QUESTION_RESPONSE_SCHEMA = {
  type: 'ARRAY',
  items: {
    type: 'OBJECT',
    properties: {
      id: { type: 'INTEGER' },
      question: { type: 'STRING' },
      options: {
        type: 'ARRAY',
        items: { type: 'STRING' },
      },
      correctIndex: { type: 'INTEGER' },
      explanation: { type: 'STRING' },
    },
    required: ['id', 'question', 'options', 'correctIndex', 'explanation'],
  },
};

function isGenuineApiKeyError(status: number, rawCode: string, errMsg: string): boolean {
  const lower = errMsg.toLowerCase();
  if (
    lower.includes('api key not valid') ||
    lower.includes('api_key_invalid') ||
    lower.includes('api key expired') ||
    lower.includes('invalid api key') ||
    lower.includes('unregistered callers') ||
    lower.includes('bad api key') ||
    lower.includes('pass a valid api key')
  ) {
    return true;
  }
  if ((status === 401 || status === 403) && (rawCode === 'PERMISSION_DENIED' || rawCode === 'UNAUTHENTICATED' || lower.includes('key'))) {
    return true;
  }
  return false;
}

function buildGenerationConfigForModel(modelName: string, minimalOnly: boolean): Record<string, any> {
  if (minimalOnly) {
    return {
      responseMimeType: 'application/json',
    };
  }
  const lower = modelName.toLowerCase();
  if (lower.startsWith('gemini-4')) {
    return {
      responseMimeType: 'application/json',
      responseSchema: NEET_QUESTION_RESPONSE_SCHEMA,
      thinkingConfig: { thinkingLevel: 'LOW' },
    };
  }
  if (lower.startsWith('gemini-3')) {
    return {
      responseMimeType: 'application/json',
      responseSchema: NEET_QUESTION_RESPONSE_SCHEMA,
      thinkingConfig: { thinkingLevel: 'MINIMAL' },
    };
  }
  if (lower.startsWith('gemini-2.5')) {
    return {
      responseMimeType: 'application/json',
      responseSchema: NEET_QUESTION_RESPONSE_SCHEMA,
      temperature: 0.4,
      thinkingConfig: { thinkingBudget: 0 },
    };
  }
  return {
    responseMimeType: 'application/json',
    responseSchema: NEET_QUESTION_RESPONSE_SCHEMA,
  };
}

async function discoverAvailableGeminiModels(
  cleanKey: string,
  alreadyTried: Set<string>,
  signal?: AbortSignal
): Promise<string[]> {
  try {
    const isProxy = cleanKey === 'GEMINI_API_KEY';
    const url = isProxy
      ? 'https://generativelanguage.googleapis.com/v1beta/models'
      : `https://generativelanguage.googleapis.com/v1beta/models?key=${encodeURIComponent(cleanKey)}`;
    const headers: Record<string, string> = {};
    if (isProxy) {
      headers['x-goog-api-key'] = 'GEMINI_API_KEY';
    }
    const res = await fetch(url, { method: 'GET', headers, signal });
    if (!res.ok) return [];
    const json = await res.json();
    const list: any[] = Array.isArray(json?.models) ? json.models : [];
    const excludedTokens = [
      'embedding',
      'imagen',
      'veo',
      'tts',
      'live',
      'audio',
      'transcribe',
      'image',
      'aqa',
      'robotics',
      'computer-use',
      'deep-research',
      'decision',
      'lyria',
      'genie',
      'gemma',
      '1.0',
      '1.5',
      '2.0',
    ];
    const candidates = list
      .filter((m) => {
        const methods: string[] = Array.isArray(m?.supportedGenerationMethods)
          ? m.supportedGenerationMethods
          : [];
        if (!methods.includes('generateContent')) return false;
        const name = String(m?.name || '').replace(/^models\//, '');
        if (!name || alreadyTried.has(name)) return false;
        const lower = name.toLowerCase();
        if (!lower.startsWith('gemini-')) return false;
        return !excludedTokens.some((tok) => lower.includes(tok));
      })
      .map((m) => String(m.name).replace(/^models\//, ''));

    // Prioritize flash / hydrogen / lite models for fast MCQ generation
    candidates.sort((a, b) => {
      const score = (name: string) => {
        const l = name.toLowerCase();
        if (l.includes('flash') && !l.includes('lite')) return 0;
        if (l.includes('hydrogen')) return 1;
        if (l.includes('lite')) return 2;
        return 3;
      };
      return score(a) - score(b);
    });
    return candidates.slice(0, 3);
  } catch {
    return [];
  }
}

async function fetchNeetBatchFromGemini(params: {
  apiKey: string;
  subjectLabel: string;
  sectionTag?: string;
  count: number;
  startId: number;
  avoidQuestionSamples: string[];
  freshNonce?: string;
  signal?: AbortSignal;
}): Promise<NeetQuestion[]> {
  const {
    apiKey,
    subjectLabel,
    sectionTag,
    count,
    startId,
    avoidQuestionSamples,
    freshNonce,
    signal,
  } = params;

  const cleanKey = sanitizeGeminiApiKey(apiKey);
  if (!cleanKey) {
    const emptyErr: GeminiBatchError = new Error('Please enter your Gemini API key.');
    emptyErr.isInvalidKey = true;
    throw emptyErr;
  }

  const systemText = buildSystemInstruction(subjectLabel);
  const avoidClause =
    avoidQuestionSamples.length > 0
      ? `\nDo NOT repeat or closely paraphrase any of these questions:\n- ${avoidQuestionSamples.slice(-18).join('\n- ')}`
      : '';
  const freshClause = freshNonce
    ? ` Fresh paper variation code: ${freshNonce} (generate completely new NCERT concepts & numericals).`
    : '';

  const userPrompt =
    `Generate exactly ${count} unique, high-yield NTA NEET UG compulsory MCQs for ${subjectLabel} strictly from NCERT Class 11 & 12 rationalised syllabus.${freshClause} ` +
    `Mix conceptual, statement-based, assertion-reason, and numerical questions matching latest NTA NEET UG difficulty. ` +
    `Start question "id" from ${startId}. Each item MUST have 4 concise options (without A/B/C/D prefixes), a 0-based "correctIndex" (0, 1, 2, or 3), and a crisp 1-sentence NCERT "explanation". ` +
    `Use plain Unicode symbols (Δ, θ, λ, α, β, μ, Ω, π, √, →, ×) instead of LaTeX backslashes.` +
    avoidClause;

  const modelsQueue: string[] = [...GEMINI_MODEL_CANDIDATES];
  const triedModels = new Set<string>();
  let discoveredAlready = false;
  let meaningfulError: GeminiBatchError | null = null;
  let lastError: GeminiBatchError | null = null;

  for (let mIdx = 0; mIdx < modelsQueue.length; mIdx++) {
    const modelName = modelsQueue[mIdx];
    if (triedModels.has(modelName)) continue;
    triedModels.add(modelName);

    const isAiStudioProxyToken = cleanKey === 'GEMINI_API_KEY';
    const endpoint = isAiStudioProxyToken
      ? `https://generativelanguage.googleapis.com/v1beta/models/${modelName}:generateContent`
      : `https://generativelanguage.googleapis.com/v1beta/models/${modelName}:generateContent?key=${encodeURIComponent(cleanKey)}`;

    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
    };
    if (isAiStudioProxyToken) {
      headers['x-goog-api-key'] = 'GEMINI_API_KEY';
    }

    // Try with full schema config first; if HTTP 400 rejects a config field, retry once with minimal JSON config
    for (let attempt = 0; attempt < 2; attempt++) {
      const minimalOnly = attempt === 1;
      const generationConfig = buildGenerationConfigForModel(modelName, minimalOnly);

      try {
        const response = await fetch(endpoint, {
          method: 'POST',
          headers,
          body: JSON.stringify({
            systemInstruction: {
              parts: [{ text: systemText }],
            },
            contents: [
              {
                role: 'user',
                parts: [{ text: userPrompt }],
              },
            ],
            generationConfig,
          }),
          signal,
        });

        if (!response.ok) {
          let errMsg = `Google Gemini API error (HTTP ${response.status})`;
          let rawCode = '';
          try {
            const errJson = await response.json();
            errMsg = errJson?.error?.message || errMsg;
            rawCode = String(errJson?.error?.status || '');
            const detailsStr = JSON.stringify(errJson?.error?.details || '');
            if (detailsStr.includes('API_KEY_INVALID')) {
              errMsg = `Invalid Gemini API key: ${errMsg}`;
            }
          } catch {}

          const err: GeminiBatchError = new Error(errMsg);
          err.status = response.status;
          err.isInvalidKey = isGenuineApiKeyError(response.status, rawCode, errMsg);

          // If the API key itself is genuinely invalid, stop immediately so user can update it
          if (err.isInvalidKey) {
            throw err;
          }

          // On HTTP 400 (e.g., thinkingConfig/schema unsupported on this model), retry same model with minimal config
          if (response.status === 400 && !minimalOnly) {
            continue;
          }

          // Preserve first meaningful non-404 error (like 429 quota or 400) so a fallback 404 never hides it
          if (response.status !== 404 && !meaningfulError) {
            meaningfulError = err;
          }
          lastError = err;

          // If rate limited (429) or transient server overload (503), brief wait before trying next model
          if (response.status === 429 || response.status === 503) {
            await new Promise((r) => setTimeout(r, 900));
          }
          break;
        }

        const data = await response.json();
        const textOut: string =
          data?.candidates?.[0]?.content?.parts
            ?.filter((p: any) => !p?.thought)
            ?.map((p: any) => p?.text || '')
            .join('') || '';

        if (!textOut.trim()) {
          throw new Error(`Empty response received from ${modelName}.`);
        }

        return parseQuestionsJson(textOut, startId, sectionTag || subjectLabel);
      } catch (err: any) {
        if (signal?.aborted || err?.name === 'AbortError') {
          throw err;
        }
        if (err?.isInvalidKey) {
          throw err;
        }
        const wrapped: GeminiBatchError =
          err instanceof Error ? err : new Error(String(err || 'Gemini request failed'));
        if (!meaningfulError) {
          meaningfulError = wrapped;
        }
        lastError = wrapped;
        break;
      }
    }

    // If all preset models have been exhausted without success, dynamically query ListModels once for this API key
    if (mIdx === modelsQueue.length - 1 && !discoveredAlready) {
      discoveredAlready = true;
      const discovered = await discoverAvailableGeminiModels(cleanKey, triedModels, signal);
      if (discovered.length > 0) {
        modelsQueue.push(...discovered);
      }
    }
  }

  const finalErr = meaningfulError || lastError;
  if (finalErr?.status === 429) {
    const quotaErr: GeminiBatchError = new Error(
      'Gemini API rate limit / quota exceeded (429). Please wait 30 seconds and tap Try Again, or switch to another API key.'
    );
    quotaErr.status = 429;
    throw quotaErr;
  }

  throw (
    finalErr ||
    new Error('Unable to fetch NEET questions from Google Gemini API. Please try again.')
  );
}

interface PrepareExamSectionProps {
  onBack: () => void;
}

type ExamScreenView = 'subjects' | 'quiz' | 'result';

export const PrepareExamSection: React.FC<PrepareExamSectionProps> = ({ onBack }) => {
  const [view, setView] = useState<ExamScreenView>('subjects');
  const [apiKey, setApiKey] = useState<string>(() => loadStoredApiKey());
  const [isKeyModalOpen, setIsKeyModalOpen] = useState<boolean>(false);
  const [keyInput, setKeyInput] = useState<string>(() => loadStoredApiKey());
  const [showKeyText, setShowKeyText] = useState<boolean>(false);
  const [keyModalError, setKeyModalError] = useState<string>('');

  const [pendingSubject, setPendingSubject] = useState<NeetSubjectSpec | null>(null);
  const [pendingChapter, setPendingChapter] = useState<NeetChapterSpec | null>(null);
  const [activeSubject, setActiveSubject] = useState<NeetSubjectSpec | null>(null);
  const [activeChapter, setActiveChapter] = useState<NeetChapterSpec | null>(null);

  // Chapter Picker Modal state (Class 11 & 12 NCERT rationalised filter)
  const [chapterPickerSubject, setChapterPickerSubject] = useState<NeetSubjectSpec | null>(null);
  const [chapterClassFilter, setChapterClassFilter] = useState<'all' | 11 | 12>('all');

  // Sparse slot map: 0-based slot index -> NeetQuestion (lets all sections load independently & fast!)
  const [questionMap, setQuestionMap] = useState<Record<number, NeetQuestion>>({});
  const questionMapRef = useRef<Record<number, NeetQuestion>>({});
  const [currentIndex, setCurrentIndex] = useState<number>(0);
  const [answers, setAnswers] = useState<Record<number, number>>({});
  const [justLockedOption, setJustLockedOption] = useState<number | null>(null);
  const [slideDirection, setSlideDirection] = useState<'next' | 'prev'>('next');

  const [isFetchingInitial, setIsFetchingInitial] = useState<boolean>(false);
  const [isFetchingBackground, setIsFetchingBackground] = useState<boolean>(false);
  const [isPrefetchingNextFive, setIsPrefetchingNextFive] = useState<boolean>(false);
  const [isOffline, setIsOffline] = useState<boolean>(() =>
    typeof navigator !== 'undefined' ? !navigator.onLine : false
  );
  const [idbHydrated, setIdbHydrated] = useState<boolean>(false);
  const [loadingStatusLabel, setLoadingStatusLabel] = useState<string>('');
  const [slotRetryNotice, setSlotRetryNotice] = useState<string>('');
  const [fetchError, setFetchError] = useState<{
    message: string;
    isInvalidKey: boolean;
  } | null>(null);
  const [autoLoadTick, setAutoLoadTick] = useState<number>(0);

  const [latestScores, setLatestScores] = useState<
    Partial<Record<NeetSubjectId, SubjectLatestScore>>
  >(() => loadAllLatestScores());
  const [cacheVersionTick, setCacheVersionTick] = useState<number>(0);

  // 3-Digit Math Lock state for "View Answers"
  const [isMathModalOpen, setIsMathModalOpen] = useState<boolean>(false);
  const [mathFactorA, setMathFactorA] = useState<number>(347);
  const [mathFactorB, setMathFactorB] = useState<number>(629);
  const [mathInput, setMathInput] = useState<string>('');
  const [answersUnlocked, setAnswersUnlocked] = useState<boolean>(false);
  const [mathLockNotice, setMathLockNotice] = useState<string>('');

  const abortControllerRef = useRef<AbortController | null>(null);
  const autoAdvanceTimerRef = useRef<number | null>(null);
  const touchStartRef = useRef<{ x: number; y: number; t: number } | null>(null);
  const isBatchInFlightRef = useRef<boolean>(false);
  const sessionIdRef = useRef<number>(0);
  const avoidStemsRef = useRef<string[]>([]);
  const freshNonceRef = useRef<string>('');
  const cooldownUntilRef = useRef<number>(0);
  const retryTimerRef = useRef<number | null>(null);

  const questions = useMemo(() => {
    return Object.keys(questionMap)
      .map(Number)
      .sort((a, b) => a - b)
      .map((idx) => questionMap[idx]);
  }, [questionMap]);

  const activeSections = useMemo(() => {
    if (!activeSubject) return [];
    return getEffectiveSections(activeSubject, activeChapter);
  }, [activeSubject, activeChapter]);

  const totalTargetQuestions = useMemo(() => {
    if (!activeSubject) return 45;
    return getEffectiveTotalQuestions(activeSubject, activeChapter);
  }, [activeSubject, activeChapter]);

  const effectiveMaxMarks = totalTargetQuestions * 4;

  const cancelInFlightFetch = useCallback(() => {
    sessionIdRef.current += 1;
    isBatchInFlightRef.current = false;
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
      abortControllerRef.current = null;
    }
    if (autoAdvanceTimerRef.current !== null) {
      window.clearTimeout(autoAdvanceTimerRef.current);
      autoAdvanceTimerRef.current = null;
    }
    if (retryTimerRef.current !== null) {
      window.clearTimeout(retryTimerRef.current);
      retryTimerRef.current = null;
    }
    setIsFetchingInitial(false);
    setIsFetchingBackground(false);
    setIsPrefetchingNextFive(false);
  }, []);

  useEffect(() => {
    return () => {
      cancelInFlightFetch();
    };
  }, [cancelInFlightFetch]);

  // Hydrate IndexedDB question caches on mount and listen for online/offline transitions
  useEffect(() => {
    let mounted = true;
    void hydrateAllNeetIdbCaches().then(() => {
      if (mounted) {
        setIdbHydrated(true);
        setCacheVersionTick((t) => t + 1);
      }
    });

    const handleOnline = () => {
      setIsOffline(false);
      cooldownUntilRef.current = 0;
      setAutoLoadTick((t) => t + 1);
    };
    const handleOffline = () => {
      setIsOffline(true);
    };

    window.addEventListener('online', handleOnline);
    window.addEventListener('offline', handleOffline);
    return () => {
      mounted = false;
      window.removeEventListener('online', handleOnline);
      window.removeEventListener('offline', handleOffline);
    };
  }, []);

  // Register back handler hook so Android hardware back button steps back inside PrepareExamSection first
  useEffect(() => {
    const prevConsumer = (window as any).__kashishConsumeExamBack;
    (window as any).__kashishConsumeExamBack = (): boolean => {
      if (isMathModalOpen) {
        setIsMathModalOpen(false);
        setAnswersUnlocked(false);
        setMathLockNotice('Try by yourself');
        return true;
      }
      if (isKeyModalOpen) {
        setIsKeyModalOpen(false);
        return true;
      }
      if (chapterPickerSubject) {
        setChapterPickerSubject(null);
        return true;
      }
      if (view === 'quiz' || view === 'result') {
        cancelInFlightFetch();
        setView('subjects');
        setCacheVersionTick((t) => t + 1);
        return true;
      }
      return false;
    };
    return () => {
      (window as any).__kashishConsumeExamBack = prevConsumer;
    };
  }, [isMathModalOpen, isKeyModalOpen, chapterPickerSubject, view, cancelInFlightFetch]);

  // Core slot batch fetcher: populates exact [startSlot .. startSlot + count - 1] cleanly
  const fetchSlotBatch = useCallback(
    async (opts: {
      subject: NeetSubjectSpec;
      chapter: NeetChapterSpec | null;
      section: NeetSectionSlice;
      startSlot: number;
      count: number;
      keyToUse: string;
      isInitialCall: boolean;
      sessionId: number;
    }) => {
      const {
        subject,
        chapter,
        section,
        startSlot,
        count,
        keyToUse,
        isInitialCall,
        sessionId,
      } = opts;

      if (isBatchInFlightRef.current || sessionId !== sessionIdRef.current) return;
      isBatchInFlightRef.current = true;

      const controller = new AbortController();
      abortControllerRef.current = controller;

      if (isInitialCall) {
        setIsFetchingInitial(true);
      } else {
        setIsFetchingBackground(true);
      }
      setSlotRetryNotice('');
      setLoadingStatusLabel(
        `${section.label} · Q${startSlot + 1}–${startSlot + count}`
      );

      const currentMap = questionMapRef.current;
      const existingStems = Object.values(currentMap).map((q) => q.question);
      const combinedAvoid = [...avoidStemsRef.current, ...existingStems].slice(-18);

      try {
        const batchQuestions = await fetchNeetBatchFromGemini({
          apiKey: keyToUse,
          subjectLabel: section.promptTopic,
          sectionTag: section.label,
          count,
          startId: startSlot + 1,
          avoidQuestionSamples: combinedAvoid,
          freshNonce: freshNonceRef.current || undefined,
          signal: controller.signal,
        });

        if (controller.signal.aborted || sessionId !== sessionIdRef.current) return;

        const nextMap: Record<number, NeetQuestion> = { ...questionMapRef.current };
        const sectionEnd = section.startIndex + section.count;
        let writeCursor = startSlot;

        for (const q of batchQuestions) {
          while (writeCursor < sectionEnd && nextMap[writeCursor]) {
            writeCursor += 1;
          }
          if (writeCursor >= sectionEnd) break;
          nextMap[writeCursor] = {
            ...q,
            id: writeCursor + 1,
            subjectTag: section.label,
          };
          writeCursor += 1;
        }

        questionMapRef.current = nextMap;
        setQuestionMap(nextMap);

        const totalTarget = getEffectiveTotalQuestions(subject, chapter);
        saveSubjectCache(subject.id, chapter?.id || 'all', nextMap, totalTarget);
        setCacheVersionTick((t) => t + 1);
        cooldownUntilRef.current = 0;

        if (isInitialCall) {
          setIsFetchingInitial(false);
          saveActiveAttempt(subject.id, chapter?.id || 'all', startSlot, {});
          logNativeActivity(
            `📚 Started NEET ${subject.title}${chapter ? ` (${chapter.name})` : ''} preparation`
          );
        }
      } catch (err: any) {
        if (controller.signal.aborted || err?.name === 'AbortError' || sessionId !== sessionIdRef.current) {
          return;
        }
        const isInvalid = Boolean(err?.isInvalidKey);
        const totalLoadedNow = Object.keys(questionMapRef.current).length;

        if (totalLoadedNow === 0 || isInvalid) {
          setFetchError({
            message: isInvalid
              ? err?.message || 'Invalid or unauthorized Gemini API key (400/403). Please update your API key.'
              : err?.message || 'Unable to fetch NEET questions. Please check your connection and try again.',
            isInvalidKey: isInvalid,
          });
        } else {
          // Already have playable questions -> brief cooldown & auto-retry instead of breaking the quiz
          cooldownUntilRef.current = Date.now() + 3500;
          setSlotRetryNotice(
            err?.status === 429
              ? 'Rate limit hit — retrying next questions in 4s...'
              : 'Network hiccup — tap Load Next or wait 4s...'
          );
          if (retryTimerRef.current !== null) {
            window.clearTimeout(retryTimerRef.current);
          }
          retryTimerRef.current = window.setTimeout(() => {
            retryTimerRef.current = null;
            if (sessionId === sessionIdRef.current) {
              setAutoLoadTick((t) => t + 1);
            }
          }, 3800);
        }
      } finally {
        if (sessionId === sessionIdRef.current) {
          isBatchInFlightRef.current = false;
          setIsFetchingInitial(false);
          setIsFetchingBackground(false);
          setAutoLoadTick((t) => t + 1);
        }
      }
    },
    []
  );

  // 'Pre-fetch Next' mechanism: caches the next 5 questions in the background into IndexedDB as the user answers
  const prefetchNextFiveQuestions = useCallback(
    (anchorIndex: number) => {
      if (!activeSubject) return;
      if (typeof navigator !== 'undefined' && !navigator.onLine) return;

      const storedKey = sanitizeGeminiApiKey(apiKey || loadStoredApiKey());
      if (!storedKey) return;

      const sections = getEffectiveSections(activeSubject, activeChapter);
      if (sections.length === 0) return;

      const currentSection =
        sections.find(
          (s) => anchorIndex >= s.startIndex && anchorIndex < s.startIndex + s.count
        ) || sections[0];
      const secEnd = currentSection.startIndex + currentSection.count;
      const map = questionMapRef.current;

      // Check the next 5 slots starting at anchorIndex + 1 (or anchorIndex if not loaded)
      const windowStart = map[anchorIndex] ? anchorIndex + 1 : anchorIndex;
      const windowEnd = Math.min(secEnd, windowStart + PREFETCH_NEXT_SIZE);

      let firstMissing = -1;
      for (let i = windowStart; i < windowEnd; i++) {
        if (!map[i]) {
          firstMissing = i;
          break;
        }
      }

      // If all next 5 in current window are already cached, look for the next missing 5 in this section
      if (firstMissing === -1) {
        for (let i = windowEnd; i < Math.min(secEnd, windowEnd + PREFETCH_NEXT_SIZE); i++) {
          if (!map[i]) {
            firstMissing = i;
            break;
          }
        }
      }

      if (firstMissing === -1) return;

      let countToFetch = 0;
      for (
        let i = firstMissing;
        i < secEnd && countToFetch < PREFETCH_NEXT_SIZE;
        i++
      ) {
        if (!map[i]) countToFetch += 1;
        else break;
      }

      if (countToFetch <= 0) return;

      // If a batch is currently in flight, schedule a re-check via autoLoadTick
      if (isBatchInFlightRef.current) {
        setAutoLoadTick((t) => t + 1);
        return;
      }

      setIsPrefetchingNextFive(true);
      const capturedSessionId = sessionIdRef.current;
      void fetchSlotBatch({
        subject: activeSubject,
        chapter: activeChapter,
        section: currentSection,
        startSlot: firstMissing,
        count: countToFetch,
        keyToUse: storedKey,
        isInitialCall: false,
        sessionId: capturedSessionId,
      }).finally(() => {
        if (capturedSessionId === sessionIdRef.current) {
          setIsPrefetchingNextFive(false);
        }
      });
    },
    [activeSubject, activeChapter, apiKey, fetchSlotBatch]
  );

  // Automatic Lookahead & All-Sections Prefetcher:
  // 1) Immediately loads currentIndex if missing (e.g. jumped to Q31 or another section)
  // 2) Pre-fetches the next 5 questions ahead of currentIndex into IndexedDB as the user answers
  // 3) Ensures EVERY section in multi-section tests (Physics/Chem/Botany/Zoology) gets starter questions
  // 4) Smoothly fills remaining slots in the background until all 45/90/180 questions are ready
  useEffect(() => {
    if (view !== 'quiz' || !activeSubject || fetchError) return;
    if (isBatchInFlightRef.current) return;
    if (typeof navigator !== 'undefined' && !navigator.onLine) return;

    const storedKey = sanitizeGeminiApiKey(apiKey || loadStoredApiKey());
    if (!storedKey) return;

    const now = Date.now();
    if (cooldownUntilRef.current > now) return;

    const map = questionMapRef.current;
    const sections = getEffectiveSections(activeSubject, activeChapter);
    if (sections.length === 0) return;

    const currentSection =
      sections.find(
        (s) => currentIndex >= s.startIndex && currentIndex < s.startIndex + s.count
      ) || sections[0];

    const findFirstMissingInRange = (start: number, endExclusive: number): number => {
      for (let i = start; i < endExclusive; i++) {
        if (!map[i]) return i;
      }
      return -1;
    };

    const countContiguousMissing = (start: number, endExclusive: number, maxCount: number): number => {
      let c = 0;
      for (let i = start; i < endExclusive && c < maxCount; i++) {
        if (!map[i]) c += 1;
        else break;
      }
      return c;
    };

    const countLoadedInSection = (sec: NeetSectionSlice): number => {
      let c = 0;
      for (let i = sec.startIndex; i < sec.startIndex + sec.count; i++) {
        if (map[i]) c += 1;
      }
      return c;
    };

    let taskSection: NeetSectionSlice | null = null;
    let taskStart = -1;
    let taskCount = 0;
    let delayMs = 0;

    const curSecEnd = currentSection.startIndex + currentSection.count;
    const curSecLoaded = countLoadedInSection(currentSection);

    // Priority 1: Current slot itself is unloaded -> fetch immediately!
    if (!map[currentIndex]) {
      const targetSize = curSecLoaded === 0 ? FIRST_BATCH_SIZE : NEXT_BATCH_SIZE;
      taskSection = currentSection;
      taskStart = currentIndex;
      taskCount = countContiguousMissing(currentIndex, curSecEnd, targetSize);
      delayMs = 0;
    }

    // Priority 1.5: Pre-fetch Next 5 questions immediately ahead of currentIndex into IndexedDB as user answers!
    if (!taskSection) {
      const nextFiveEnd = Math.min(curSecEnd, currentIndex + 1 + PREFETCH_NEXT_SIZE);
      const missingInNextFive = findFirstMissingInRange(currentIndex + 1, nextFiveEnd);
      if (missingInNextFive !== -1) {
        taskSection = currentSection;
        taskStart = missingInNextFive;
        taskCount = countContiguousMissing(missingInNextFive, curSecEnd, PREFETCH_NEXT_SIZE);
        delayMs = 120;
      }
    }

    // Priority 2: Multi-section coverage -> ensure EVERY section gets its first 6 starter questions right away!
    if (!taskSection && sections.length > 1) {
      const emptySec = sections.find((sec) => countLoadedInSection(sec) === 0);
      if (emptySec) {
        taskSection = emptySec;
        taskStart = emptySec.startIndex;
        taskCount = Math.min(FIRST_BATCH_SIZE, emptySec.count);
        delayMs = 650;
      }
    }

    // Priority 3: Lookahead ahead of currentIndex in the active section (e.g., reaching Q30 of 45 -> auto-load Q31-45!)
    if (!taskSection) {
      const aheadMissing = findFirstMissingInRange(currentIndex, curSecEnd);
      if (aheadMissing !== -1) {
        const distance = aheadMissing - currentIndex;
        taskSection = currentSection;
        taskStart = aheadMissing;
        taskCount = countContiguousMissing(aheadMissing, curSecEnd, NEXT_BATCH_SIZE);
        // Immediate if within 16 questions of running out; gentle 950ms pacing otherwise
        delayMs = distance <= 16 ? 250 : 950;
      }
    }

    // Priority 4: Fill any remaining unloaded slots in current section (before currentIndex) or other sections
    if (!taskSection) {
      for (const sec of [currentSection, ...sections.filter((s) => s.key !== currentSection.key)]) {
        const missing = findFirstMissingInRange(sec.startIndex, sec.startIndex + sec.count);
        if (missing !== -1) {
          taskSection = sec;
          taskStart = missing;
          taskCount = countContiguousMissing(
            missing,
            sec.startIndex + sec.count,
            NEXT_BATCH_SIZE
          );
          delayMs = 1100;
          break;
        }
      }
    }

    if (!taskSection || taskStart < 0 || taskCount <= 0) return;

    const capturedSessionId = sessionIdRef.current;
    const isInitialCall = Object.keys(map).length === 0;

    const timer = window.setTimeout(() => {
      if (capturedSessionId !== sessionIdRef.current) return;
      void fetchSlotBatch({
        subject: activeSubject,
        chapter: activeChapter,
        section: taskSection!,
        startSlot: taskStart,
        count: taskCount,
        keyToUse: storedKey,
        isInitialCall,
        sessionId: capturedSessionId,
      });
    }, delayMs);

    return () => {
      window.clearTimeout(timer);
    };
  }, [
    view,
    activeSubject,
    activeChapter,
    currentIndex,
    apiKey,
    fetchError,
    autoLoadTick,
    fetchSlotBatch,
  ]);

  const startSubjectQuizFlow = useCallback(
    async (
      subject: NeetSubjectSpec,
      keyToUse: string,
      forceRefresh = false,
      chapter: NeetChapterSpec | null = null
    ) => {
      const previousStems = forceRefresh
        ? Object.values(questionMapRef.current)
            .map((q) => q.question)
            .slice(0, 18)
        : [];

      cancelInFlightFetch();
      const newSessionId = sessionIdRef.current;

      setActiveSubject(subject);
      setActiveChapter(chapter);
      setPendingSubject(subject);
      setPendingChapter(chapter);
      setChapterPickerSubject(null);
      setFetchError(null);
      setSlotRetryNotice('');
      setAnswersUnlocked(false);
      setMathLockNotice('');
      setJustLockedOption(null);
      cooldownUntilRef.current = 0;

      if (forceRefresh) {
        avoidStemsRef.current = previousStems;
        freshNonceRef.current = `SET-${Date.now().toString(36).slice(-5)}-${Math.floor(100 + Math.random() * 900)}`;
        clearSubjectCache(subject.id, chapter?.id || 'all');
        setCacheVersionTick((t) => t + 1);
      } else {
        avoidStemsRef.current = [];
        freshNonceRef.current = '';
      }

      // Read from IndexedDB (and memory mirror / localStorage fallback) for instant offline loading
      const cached = !forceRefresh
        ? (await loadNeetCacheFromIdb(subject.id, chapter?.id || 'all')) ||
          loadSubjectCache(subject.id, chapter?.id || 'all')
        : null;
      const savedAttempt = !forceRefresh ? loadActiveAttempt(subject.id, chapter?.id || 'all') : null;
      const totalTarget = getEffectiveTotalQuestions(subject, chapter);

      if (cached && cached.slots && Object.keys(cached.slots).length > 0) {
        questionMapRef.current = cached.slots;
        setQuestionMap(cached.slots);
        const restoredAnswers = savedAttempt?.answers || {};
        const restoredIdx = savedAttempt
          ? Math.min(Math.max(0, savedAttempt.currentIndex), totalTarget - 1)
          : 0;
        setAnswers(restoredAnswers);
        setCurrentIndex(restoredIdx);
        setSlideDirection('next');
        setView('quiz');
        setIsFetchingInitial(false);
        setAutoLoadTick((t) => t + 1);
        return;
      }

      if (typeof navigator !== 'undefined' && !navigator.onLine) {
        questionMapRef.current = {};
        setQuestionMap({});
        setAnswers({});
        setCurrentIndex(0);
        setView('quiz');
        setIsFetchingInitial(false);
        setFetchError({
          message:
            'You are currently offline and no cached questions were found in IndexedDB for this subject yet. Connect to the internet once to cache questions for offline practice.',
          isInvalidKey: false,
        });
        return;
      }

      // No cache (or forceRefresh) -> fetch fast Batch 1 of 6 immediately!
      questionMapRef.current = {};
      setQuestionMap({});
      setAnswers({});
      setCurrentIndex(0);
      setSlideDirection('next');
      setView('quiz');
      setIsFetchingInitial(true);
      setIsFetchingBackground(false);

      const sections = getEffectiveSections(subject, chapter);
      const firstSection = sections[0];
      void fetchSlotBatch({
        subject,
        chapter,
        section: firstSection,
        startSlot: firstSection.startIndex,
        count: Math.min(FIRST_BATCH_SIZE, firstSection.count),
        keyToUse,
        isInitialCall: true,
        sessionId: newSessionId,
      });
    },
    [cancelInFlightFetch, fetchSlotBatch]
  );

  const launchSubjectOrChapter = useCallback(
    (subject: NeetSubjectSpec, chapter: NeetChapterSpec | null) => {
      const storedKey = sanitizeGeminiApiKey(loadStoredApiKey());
      const offlineCached = loadSubjectCache(subject.id, chapter?.id || 'all');
      // If questions are already cached in IndexedDB, allow instant launch even when offline or without prompting for API key!
      if (!storedKey && (!offlineCached || offlineCached.questions.length === 0)) {
        setPendingSubject(subject);
        setPendingChapter(chapter);
        setChapterPickerSubject(null);
        setKeyInput('');
        setKeyModalError('');
        setIsKeyModalOpen(true);
        return;
      }
      if (storedKey) {
        setApiKey(storedKey);
      }
      void startSubjectQuizFlow(subject, storedKey, false, chapter);
    },
    [startSubjectQuizFlow]
  );

  const handleSelectSubject = useCallback(
    (subject: NeetSubjectSpec) => {
      triggerHaptic(22);
      romanticAudio.playChime();
      const chapters = getChaptersForSubject(subject.id);
      if (chapters.length > 0) {
        setChapterClassFilter('all');
        setChapterPickerSubject(subject);
        return;
      }
      launchSubjectOrChapter(subject, null);
    },
    [launchSubjectOrChapter]
  );

  const handleSaveAndFetchKey = useCallback(
    (e?: React.FormEvent) => {
      if (e) e.preventDefault();
      const cleaned = sanitizeGeminiApiKey(keyInput);
      if (!cleaned) {
        setKeyModalError('Please enter a valid Gemini API key.');
        triggerHaptic(30);
        return;
      }
      triggerHaptic(25);
      saveStoredApiKey(cleaned);
      setApiKey(cleaned);
      setKeyInput(cleaned);
      setKeyModalError('');
      setIsKeyModalOpen(false);
      showNativeToast('Gemini API Key saved locally');

      const targetSubject = pendingSubject || activeSubject;
      const targetChapter = pendingSubject ? pendingChapter : activeChapter;
      if (targetSubject) {
        void startSubjectQuizFlow(
          targetSubject,
          cleaned,
          Object.keys(questionMapRef.current).length === 0,
          targetChapter
        );
      }
    },
    [
      keyInput,
      pendingSubject,
      pendingChapter,
      activeSubject,
      activeChapter,
      startSubjectQuizFlow,
    ]
  );

  const handleOpenSettingsModal = useCallback(() => {
    triggerHaptic(18);
    setKeyInput(loadStoredApiKey());
    setKeyModalError('');
    setIsKeyModalOpen(true);
  }, []);

  const handleRefreshAllFromHub = useCallback(() => {
    triggerHaptic(28);
    clearSubjectCache();
    setCacheVersionTick((t) => t + 1);
    const storedKey = loadStoredApiKey();
    if (!storedKey) {
      showNativeToast('Cache cleared! Tap any subject to enter your API key & fetch.');
      return;
    }
    showNativeToast('All cached NEET questions cleared! Tap any subject for fresh questions.');
  }, []);

  const handleRefreshActiveSubject = useCallback(() => {
    if (!activeSubject) return;
    triggerHaptic(28);
    const storedKey = sanitizeGeminiApiKey(loadStoredApiKey());
    if (!storedKey) {
      setPendingSubject(activeSubject);
      setPendingChapter(activeChapter);
      setKeyInput('');
      setKeyModalError('');
      setIsKeyModalOpen(true);
      return;
    }
    const label = activeChapter ? activeChapter.name : activeSubject.title;
    showNativeToast(`Generating fresh NEET ${label} questions...`);
    void startSubjectQuizFlow(activeSubject, storedKey, true, activeChapter);
  }, [activeSubject, activeChapter, startSubjectQuizFlow]);

  const handleForceLoadCurrentSlot = useCallback(() => {
    if (!activeSubject) return;
    triggerHaptic(20);
    cooldownUntilRef.current = 0;
    setSlotRetryNotice('');
    setFetchError(null);
    setAutoLoadTick((t) => t + 1);
  }, [activeSubject]);

  const finishAndShowResults = useCallback(
    (finalAnswersMap?: Record<number, number>) => {
      if (!activeSubject) return;
      if (autoAdvanceTimerRef.current !== null) {
        window.clearTimeout(autoAdvanceTimerRef.current);
        autoAdvanceTimerRef.current = null;
      }
      const effectiveAnswers = finalAnswersMap || answers;
      let correctCount = 0;
      let wrongCount = 0;

      questions.forEach((q) => {
        const chosen = effectiveAnswers[q.id];
        if (typeof chosen === 'number') {
          if (chosen === q.correctIndex) {
            correctCount += 1;
          } else {
            wrongCount += 1;
          }
        }
      });

      const attemptedCount = correctCount + wrongCount;
      const totalTarget = Math.max(totalTargetQuestions, questions.length);
      const maxMarks = totalTarget * 4;
      const skippedCount = Math.max(0, totalTarget - attemptedCount);
      const finalScore = correctCount * 4 - wrongCount * 1;

      const snapshot: SubjectLatestScore = {
        subjectId: activeSubject.id,
        chapterName: activeChapter?.name,
        attempted: attemptedCount,
        skipped: skippedCount,
        correct: correctCount,
        wrong: wrongCount,
        score: finalScore,
        maxMarks,
        totalQuestions: totalTarget,
        completedAt: Date.now(),
      };

      saveLatestScore(snapshot);
      clearActiveAttempt(activeSubject.id, activeChapter?.id || 'all');
      setLatestScores((prev) => ({ ...prev, [activeSubject.id]: snapshot }));
      setAnswersUnlocked(false);
      setMathLockNotice('');
      setIsMathModalOpen(false);
      setView('result');
      setCacheVersionTick((t) => t + 1);
      logNativeActivity(
        `🎯 Completed NEET ${activeSubject.title}${activeChapter ? ` (${activeChapter.name})` : ''}: ${finalScore}/${maxMarks} (${attemptedCount} attempted)`
      );
    },
    [activeSubject, activeChapter, answers, questions, totalTargetQuestions]
  );

  const handleGoToQuestion = useCallback(
    (nextIndex: number, dir: 'next' | 'prev') => {
      if (!activeSubject) return;
      if (nextIndex < 0 || nextIndex >= totalTargetQuestions) return;
      if (autoAdvanceTimerRef.current !== null) {
        window.clearTimeout(autoAdvanceTimerRef.current);
        autoAdvanceTimerRef.current = null;
      }
      setJustLockedOption(null);
      setSlideDirection(dir);
      setCurrentIndex(nextIndex);
      saveActiveAttempt(activeSubject.id, activeChapter?.id || 'all', nextIndex, answers);
    },
    [activeSubject, activeChapter, totalTargetQuestions, answers]
  );

  const handleJumpToSection = useCallback(
    (sec: NeetSectionSlice) => {
      if (!activeSubject) return;
      triggerHaptic(18);
      // Jump to first unanswered question in this section (or section start)
      let targetIdx = sec.startIndex;
      const secEnd = sec.startIndex + sec.count;
      for (let i = sec.startIndex; i < secEnd; i++) {
        const q = questionMapRef.current[i];
        if (!q || typeof answers[q.id] !== 'number') {
          targetIdx = i;
          break;
        }
      }
      const dir = targetIdx >= currentIndex ? 'next' : 'prev';
      handleGoToQuestion(targetIdx, dir);
      cooldownUntilRef.current = 0;
      setAutoLoadTick((t) => t + 1);
    },
    [activeSubject, answers, currentIndex, handleGoToQuestion]
  );

  // Immediate Option Lock + Auto-Advance Right-to-Left
  const handleSelectOption = useCallback(
    (optionIndex: number) => {
      if (!activeSubject) return;
      const currentQ = questionMapRef.current[currentIndex];
      if (!currentQ) return;

      // If already locked, do not allow changing the locked option
      if (typeof answers[currentQ.id] === 'number') {
        triggerHaptic(14);
        return;
      }

      triggerHaptic(24);
      const updatedAnswers = {
        ...answers,
        [currentQ.id]: optionIndex,
      };
      setAnswers(updatedAnswers);
      setJustLockedOption(optionIndex);

      const nextIdx = currentIndex + 1;
      const isLastTargetQuestion = nextIdx >= totalTargetQuestions;

      saveActiveAttempt(
        activeSubject.id,
        activeChapter?.id || 'all',
        isLastTargetQuestion ? currentIndex : nextIdx,
        updatedAnswers
      );

      // Trigger 'Pre-fetch Next' to cache the next 5 questions in the background as the user answers
      if (!isLastTargetQuestion) {
        prefetchNextFiveQuestions(nextIdx);
      }

      if (autoAdvanceTimerRef.current !== null) {
        window.clearTimeout(autoAdvanceTimerRef.current);
      }

      autoAdvanceTimerRef.current = window.setTimeout(() => {
        autoAdvanceTimerRef.current = null;
        setJustLockedOption(null);
        if (isLastTargetQuestion) {
          finishAndShowResults(updatedAnswers);
        } else {
          setSlideDirection('next');
          setCurrentIndex(nextIdx);
        }
      }, 250);
    },
    [
      activeSubject,
      activeChapter,
      currentIndex,
      totalTargetQuestions,
      answers,
      finishAndShowResults,
      prefetchNextFiveQuestions,
    ]
  );

  // Touch swipe handlers for Right-to-Left / Left-to-Right question transitions
  const handleTouchStart = (e: React.TouchEvent) => {
    if (e.touches.length !== 1) return;
    touchStartRef.current = {
      x: e.touches[0].clientX,
      y: e.touches[0].clientY,
      t: performance.now(),
    };
  };

  const handleTouchEnd = (e: React.TouchEvent) => {
    if (!touchStartRef.current || e.changedTouches.length === 0 || !activeSubject) return;
    const dx = e.changedTouches[0].clientX - touchStartRef.current.x;
    const dy = Math.abs(e.changedTouches[0].clientY - touchStartRef.current.y);
    const dt = Math.max(10, performance.now() - touchStartRef.current.t);
    touchStartRef.current = null;

    const isHorizontalSwipe =
      (Math.abs(dx) >= 48 && Math.abs(dx) > dy * 1.35) ||
      (Math.abs(dx) >= 30 && Math.abs(dx) / dt >= 0.35 && Math.abs(dx) > dy * 1.5);

    if (!isHorizontalSwipe) return;

    if (dx < 0 && currentIndex + 1 < totalTargetQuestions) {
      triggerHaptic(16);
      handleGoToQuestion(currentIndex + 1, 'next');
    } else if (dx > 0 && currentIndex > 0) {
      triggerHaptic(16);
      handleGoToQuestion(currentIndex - 1, 'prev');
    }
  };

  const handleOpenMathLock = useCallback(() => {
    triggerHaptic(35);
    romanticAudio.playChime();
    setIsMathModalOpen(false);
    setAnswersUnlocked(true);
    setMathLockNotice('');
    showNativeToast('Answers Unlocked! Reviewing NCERT explanations');
  }, []);

  // Computed Result Breakdown
  const resultMetrics = useMemo(() => {
    const totalTarget = totalTargetQuestions || questions.length || 45;
    const maxMarks = effectiveMaxMarks || totalTarget * 4;
    let correct = 0;
    let wrong = 0;
    questions.forEach((q) => {
      const chosen = answers[q.id];
      if (typeof chosen === 'number') {
        if (chosen === q.correctIndex) correct += 1;
        else wrong += 1;
      }
    });
    const attempted = correct + wrong;
    const skipped = Math.max(0, totalTarget - attempted);
    const score = correct * 4 - wrong * 1;
    return {
      totalTarget,
      maxMarks,
      attempted,
      skipped,
      correct,
      wrong,
      score,
    };
  }, [totalTargetQuestions, effectiveMaxMarks, questions, answers]);

  // Subject cards metadata snapshot
  const subjectMetaMap = useMemo(() => {
    void cacheVersionTick;
    const map: Record<
      NeetSubjectId,
      { cachedCount: number; activeAttemptCount: number }
    > = {
      physics: { cachedCount: 0, activeAttemptCount: 0 },
      chemistry: { cachedCount: 0, activeAttemptCount: 0 },
      botany: { cachedCount: 0, activeAttemptCount: 0 },
      zoology: { cachedCount: 0, activeAttemptCount: 0 },
      complete_biology: { cachedCount: 0, activeAttemptCount: 0 },
      full_mock: { cachedCount: 0, activeAttemptCount: 0 },
    };
    NEET_SUBJECTS.forEach((s) => {
      const c = loadSubjectCache(s.id, 'all');
      const a = loadActiveAttempt(s.id, 'all');
      map[s.id] = {
        cachedCount: c ? c.questions.length : 0,
        activeAttemptCount: a ? Object.keys(a.answers || {}).length : 0,
      };
    });
    return map;
  }, [cacheVersionTick]);

  const currentQuestion = questionMap[currentIndex] || null;
  const attemptedSoFarCount = Object.keys(answers).length;
  const currentSectionObj = useMemo(() => {
    return (
      activeSections.find(
        (s) => currentIndex >= s.startIndex && currentIndex < s.startIndex + s.count
      ) || activeSections[0] || null
    );
  }, [activeSections, currentIndex]);

  // Count how many of the next 5 questions ahead of currentIndex are already cached in IndexedDB
  const nextFiveCachedStats = useMemo(() => {
    if (!currentSectionObj) return { cachedNext5: 0, targetNext5: 0 };
    const secEnd = currentSectionObj.startIndex + currentSectionObj.count;
    const start = currentIndex + 1;
    const end = Math.min(secEnd, start + PREFETCH_NEXT_SIZE);
    const targetNext5 = Math.max(0, end - start);
    let cachedNext5 = 0;
    for (let i = start; i < end; i++) {
      if (questionMap[i]) cachedNext5 += 1;
    }
    return { cachedNext5, targetNext5 };
  }, [currentSectionObj, currentIndex, questionMap]);

  return (
    <div
      data-no-edge-swipe="true"
      className="w-full max-w-[520px] mx-auto min-h-[calc(100dvh-8.5rem)] flex flex-col justify-between select-none"
    >
      {/* ==================== 1. SUBJECT SELECTION SCREEN ==================== */}
      {view === 'subjects' && (
        <div className="flex flex-col flex-1 min-h-0 space-y-3.5 pb-2">
          {/* Top Bar: Back, Title "Choose Your Subject", Settings (⚙️), Refresh (🔄) */}
          <header
            style={{
              backgroundColor: 'var(--card)',
              borderColor: 'var(--card-border)',
              boxShadow: '0 4px 18px var(--shadow-color)',
            }}
            className="rounded-2xl border px-3 py-2.5 flex items-center justify-between gap-2 shrink-0"
          >
            <div className="flex items-center gap-2 min-w-0 flex-1">
              <button
                type="button"
                onClick={() => {
                  triggerHaptic(18);
                  onBack();
                }}
                aria-label="Back to Rooms"
                title="Back to Rooms"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--text)',
                }}
                className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center shrink-0 cursor-pointer active:scale-95 transition-transform touch-manipulation"
              >
                <ArrowLeft className="w-5 h-5" />
              </button>

              <div className="min-w-0 flex-1">
                <h1
                  style={{ color: 'var(--text)' }}
                  className="font-serif text-base sm:text-lg font-bold tracking-tight truncate"
                >
                  Choose Your Subject
                </h1>
                <p
                  style={{ color: 'var(--text-soft)' }}
                  className="text-[11px] truncate"
                >
                  NTA NEET UG · NCERT Class 11 &amp; 12 · +4 / -1
                </p>
              </div>
            </div>

            <div className="flex items-center gap-1.5 shrink-0">
              <button
                type="button"
                onClick={handleOpenSettingsModal}
                aria-label="Gemini API Key Settings"
                title="Add or Edit Gemini API Key"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: apiKey ? 'var(--card-border)' : 'var(--accent)',
                  color: apiKey ? 'var(--text)' : 'var(--accent)',
                }}
                className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center cursor-pointer active:scale-95 transition-transform touch-manipulation"
              >
                <Settings className="w-5 h-5" />
              </button>

              <button
                type="button"
                onClick={handleRefreshAllFromHub}
                aria-label="Clear Cache and Fetch New NEET Questions"
                title="Clear Cache & Refresh Questions"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--accent)',
                }}
                className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center cursor-pointer active:scale-95 transition-transform touch-manipulation"
              >
                <RefreshCw className="w-5 h-5" />
              </button>
            </div>
          </header>

          {/* Subtle API Key & IndexedDB Offline Cache status bar */}
          <div
            style={{
              backgroundColor: 'var(--card)',
              borderColor: 'var(--card-border)',
            }}
            className="rounded-2xl border px-3.5 py-2.5 flex items-center justify-between gap-2 text-xs shrink-0"
          >
            <div className="flex items-center gap-2 min-w-0">
              {isOffline ? (
                <WifiOff className="w-4 h-4 shrink-0 text-amber-500" />
              ) : (
                <Database
                  className="w-4 h-4 shrink-0"
                  style={{ color: apiKey || idbHydrated ? '#10b981' : 'var(--accent)' }}
                />
              )}
              <span
                style={{ color: 'var(--text-soft)' }}
                className="truncate font-medium"
              >
                {isOffline
                  ? 'Offline Mode · Cached subjects load instantly from IndexedDB'
                  : apiKey
                    ? 'IndexedDB Offline Cache + Next-5 Pre-fetch active'
                    : 'Tap any subject to set your Gemini API Key (cached sets work offline)'}
              </span>
            </div>
            <button
              type="button"
              onClick={handleOpenSettingsModal}
              style={{ color: 'var(--accent)' }}
              className="text-xs font-bold shrink-0 hover:underline cursor-pointer px-1.5 py-1"
            >
              {apiKey ? 'Edit Key' : 'Add Key'}
            </button>
          </div>

          {/* NTA NEET UG Subject List */}
          <div className="flex-1 min-h-0 overflow-y-auto space-y-2.5 pr-0.5">
            {NEET_SUBJECTS.map((subj) => {
              const Icon = getSubjectIcon(subj.id);
              const meta = subjectMetaMap[subj.id];
              const latest = latestScores[subj.id];

              return (
                <button
                  key={subj.id}
                  type="button"
                  onClick={() => handleSelectSubject(subj)}
                  style={{
                    backgroundColor: 'var(--card)',
                    borderColor: 'var(--card-border)',
                    boxShadow: '0 2px 10px var(--shadow-color)',
                  }}
                  className="w-full text-left rounded-2xl border p-3.5 sm:p-4 flex items-center gap-3.5 transition-all duration-150 hover:border-[var(--accent)] active:scale-[0.985] cursor-pointer touch-manipulation min-h-[76px]"
                >
                  <div
                    style={{
                      backgroundColor: 'var(--card-subtle)',
                      borderColor: 'var(--card-border)',
                      color: 'var(--accent)',
                    }}
                    className="w-12 h-12 rounded-xl border flex items-center justify-center shrink-0"
                  >
                    <Icon className="w-6 h-6" />
                  </div>

                  <div className="flex-1 min-w-0 space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <h2
                        style={{ color: 'var(--text)' }}
                        className="font-serif text-base font-bold truncate"
                      >
                        {subj.title}
                      </h2>
                      <ChevronRight
                        className="w-4 h-4 shrink-0"
                        style={{ color: 'var(--text-soft)' }}
                      />
                    </div>

                    {/* Unboxed NTA pattern metadata */}
                    <div
                      style={{ color: 'var(--accent)' }}
                      className="text-xs font-bold tabular-nums flex items-center gap-1.5 flex-wrap"
                    >
                      <span>{subj.totalQuestions} Questions</span>
                      <span aria-hidden="true">|</span>
                      <span>{subj.maxMarks} Marks</span>
                    </div>

                    <p
                      style={{ color: 'var(--text-soft)' }}
                      className="text-[11px] line-clamp-1 leading-relaxed"
                    >
                      {subj.subtitle}
                    </p>

                    {(meta.activeAttemptCount > 0 ||
                      meta.cachedCount > 0 ||
                      latest) && (
                      <div
                        style={{ color: 'var(--text-soft)' }}
                        className="pt-0.5 text-[11px] tabular-nums flex items-center gap-1.5 flex-wrap font-medium"
                      >
                        {meta.activeAttemptCount > 0 && (
                          <span className="text-emerald-500 font-semibold">
                            Resume: {meta.activeAttemptCount}/{subj.totalQuestions} answered
                          </span>
                        )}
                        {meta.activeAttemptCount > 0 &&
                          (meta.cachedCount > 0 || latest) && (
                            <span aria-hidden="true">·</span>
                          )}
                        {meta.cachedCount > 0 && (
                          <span>
                            IndexedDB Offline: {meta.cachedCount}/{subj.totalQuestions} Qs
                          </span>
                        )}
                        {meta.cachedCount > 0 && latest && (
                          <span aria-hidden="true">·</span>
                        )}
                        {latest && (
                          <span>
                            Last Score: {latest.score}/{latest.maxMarks}
                          </span>
                        )}
                      </div>
                    )}
                  </div>
                </button>
              );
            })}
          </div>
        </div>
      )}

      {/* ==================== 2. QUIZ SCREEN (RIGHT-TO-LEFT SLIDE) ==================== */}
      {view === 'quiz' && activeSubject && (
        <div className="flex flex-col flex-1 min-h-0 space-y-3 pb-2">
          {/* Quiz Top Bar: Back, Question Counter (12 / 45), Subject Refresh (🔄), Finish / View Result */}
          <header
            style={{
              backgroundColor: 'var(--card)',
              borderColor: 'var(--card-border)',
              boxShadow: '0 4px 16px var(--shadow-color)',
            }}
            className="rounded-2xl border px-2.5 sm:px-3.5 py-2 flex items-center justify-between gap-2 shrink-0"
          >
            <div className="flex items-center gap-2 min-w-0">
              <button
                type="button"
                onClick={() => {
                  triggerHaptic(18);
                  cancelInFlightFetch();
                  setView('subjects');
                  setCacheVersionTick((t) => t + 1);
                }}
                aria-label="Back to Subjects"
                title="Back to Subjects"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--text)',
                }}
                className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center shrink-0 cursor-pointer active:scale-95 transition-transform touch-manipulation"
              >
                <ArrowLeft className="w-5 h-5" />
              </button>

              <div className="min-w-0">
                <div className="flex items-center gap-1.5">
                  <span
                    style={{ color: 'var(--text)' }}
                    className="font-mono text-sm sm:text-base font-bold tabular-nums whitespace-nowrap"
                  >
                    {Math.min(currentIndex + 1, totalTargetQuestions)} /{' '}
                    {totalTargetQuestions}
                  </span>
                  {isFetchingBackground && (
                    <RefreshCw
                      className="w-3.5 h-3.5 animate-spin shrink-0"
                      style={{ color: 'var(--accent)' }}
                      aria-label="Loading remaining question batches in background"
                    />
                  )}
                </div>
                <p
                  style={{ color: 'var(--text-soft)' }}
                  className="text-[11px] truncate max-w-[140px] sm:max-w-[190px]"
                >
                  {activeChapter
                    ? `${activeSubject.title} · ${activeChapter.name}`
                    : activeSubject.title}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-1.5 shrink-0">
              <button
                type="button"
                onClick={handleRefreshActiveSubject}
                aria-label="Refresh Subject Questions"
                title="Clear cache & fetch brand-new questions"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--accent)',
                }}
                className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center cursor-pointer active:scale-95 transition-transform touch-manipulation"
              >
                <RefreshCw
                  className={`w-4 h-4 ${isFetchingInitial ? 'animate-spin' : ''}`}
                />
              </button>

              <button
                type="button"
                onClick={() => {
                  triggerHaptic(26);
                  finishAndShowResults();
                }}
                style={{
                  backgroundColor: 'var(--accent)',
                  color: 'var(--accent-text)',
                }}
                className="min-h-[44px] px-3.5 rounded-xl text-xs font-bold whitespace-nowrap shrink-0 cursor-pointer active:scale-95 transition-transform shadow-sm touch-manipulation"
              >
                Finish / View Result
              </button>
            </div>
          </header>

          {/* Multi-Section Switcher Bar (Complete Biology / Full NEET Mock Test) */}
          {activeSections.length > 1 && (
            <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5 shrink-0 no-scrollbar">
              {activeSections.map((sec) => {
                const isActiveSec = currentSectionObj?.key === sec.key;
                let secLoaded = 0;
                for (let i = sec.startIndex; i < sec.startIndex + sec.count; i++) {
                  if (questionMap[i]) secLoaded += 1;
                }
                return (
                  <button
                    key={sec.key}
                    type="button"
                    onClick={() => handleJumpToSection(sec)}
                    style={{
                      backgroundColor: isActiveSec ? 'var(--accent)' : 'var(--card)',
                      borderColor: isActiveSec ? 'var(--accent)' : 'var(--card-border)',
                      color: isActiveSec ? 'var(--accent-text)' : 'var(--text)',
                    }}
                    className="min-h-[38px] px-3 rounded-xl border text-xs font-bold whitespace-nowrap flex items-center gap-1.5 shrink-0 cursor-pointer active:scale-95 transition-all touch-manipulation"
                  >
                    <span>{sec.label}</span>
                    <span
                      className="text-[10px] font-mono tabular-nums opacity-85"
                    >
                      {secLoaded}/{sec.count}
                    </span>
                  </button>
                );
              })}
            </div>
          )}

          {/* Thin Progress Strip */}
          <div
            style={{ backgroundColor: 'var(--card-subtle)' }}
            className="w-full h-1.5 rounded-full overflow-hidden shrink-0"
          >
            <div
              style={{
                width: `${Math.min(
                  100,
                  Math.max(3, ((currentIndex + 1) / totalTargetQuestions) * 100)
                )}%`,
                backgroundColor: 'var(--accent)',
              }}
              className="h-full transition-[width] duration-200 ease-out"
            />
          </div>

          {/* Quiz Body: Initial Loader / Error Recovery / Single-Question Card */}
          <div
            onTouchStart={handleTouchStart}
            onTouchEnd={handleTouchEnd}
            className="flex-1 min-h-0 flex flex-col"
          >
            {fetchError && questions.length === 0 ? (
              <div
                style={{
                  backgroundColor: 'var(--card)',
                  borderColor: 'var(--card-border)',
                }}
                className="rounded-3xl border p-6 my-auto text-center space-y-4"
              >
                <div className="w-12 h-12 rounded-2xl bg-red-500/15 border border-red-500/30 text-red-500 flex items-center justify-center mx-auto">
                  <AlertCircle className="w-6 h-6" />
                </div>
                <div className="space-y-1.5">
                  <h2
                    style={{ color: 'var(--text)' }}
                    className="font-serif text-lg font-bold"
                  >
                    {fetchError.isInvalidKey
                      ? 'Gemini API Key Error'
                      : 'Could Not Load NEET Questions'}
                  </h2>
                  <p
                    style={{ color: 'var(--text-soft)' }}
                    className="text-xs leading-relaxed max-w-sm mx-auto"
                  >
                    {fetchError.message}
                  </p>
                </div>

                <div className="flex flex-col sm:flex-row items-center justify-center gap-2.5 pt-1">
                  <button
                    type="button"
                    onClick={() => {
                      triggerHaptic(22);
                      setPendingSubject(activeSubject);
                      setPendingChapter(activeChapter);
                      setKeyInput(apiKey);
                      setKeyModalError('');
                      setIsKeyModalOpen(true);
                    }}
                    style={{
                      backgroundColor: 'var(--accent)',
                      color: 'var(--accent-text)',
                    }}
                    className="w-full sm:w-auto min-h-[44px] px-5 rounded-xl text-xs font-bold cursor-pointer active:scale-95 transition-transform"
                  >
                    Update API Key
                  </button>

                  <button
                    type="button"
                    onClick={handleRefreshActiveSubject}
                    style={{
                      backgroundColor: 'var(--card-subtle)',
                      borderColor: 'var(--card-border)',
                      color: 'var(--text)',
                    }}
                    className="w-full sm:w-auto min-h-[44px] px-5 rounded-xl border text-xs font-bold cursor-pointer active:scale-95 transition-transform"
                  >
                    Try Again
                  </button>
                </div>
              </div>
            ) : isFetchingInitial || !currentQuestion ? (
              <div
                style={{
                  backgroundColor: 'var(--card)',
                  borderColor: 'var(--card-border)',
                }}
                className="rounded-3xl border p-7 my-auto text-center space-y-4"
              >
                <div
                  style={{
                    backgroundColor: 'var(--card-subtle)',
                    borderColor: 'var(--card-border)',
                    color: 'var(--accent)',
                  }}
                  className="w-14 h-14 rounded-2xl border flex items-center justify-center mx-auto"
                >
                  <RefreshCw className="w-6 h-6 animate-spin" />
                </div>
                <div className="space-y-1.5">
                  <h2
                    style={{ color: 'var(--text)' }}
                    className="font-serif text-lg font-bold"
                  >
                    {questions.length > 0
                      ? `Loading Question ${currentIndex + 1}...`
                      : `Preparing ${activeChapter ? activeChapter.name : activeSubject.title}...`}
                  </h2>
                  <p
                    style={{ color: 'var(--text-soft)' }}
                    className="text-xs leading-relaxed max-w-xs mx-auto"
                  >
                    {slotRetryNotice
                      ? slotRetryNotice
                      : questions.length > 0
                        ? `Auto-loading next NCERT questions (${questions.length}/${totalTargetQuestions} ready${loadingStatusLabel ? ` · ${loadingStatusLabel}` : ''})...`
                        : 'Fast-loading first 6 strict NCERT Class 11 & 12 NEET MCQs...'}
                  </p>
                </div>

                {questions.length > 0 && (
                  <div className="flex items-center justify-center gap-2 pt-1">
                    {currentIndex > 0 && (
                      <button
                        type="button"
                        onClick={() => handleGoToQuestion(currentIndex - 1, 'prev')}
                        style={{
                          backgroundColor: 'var(--card-subtle)',
                          borderColor: 'var(--card-border)',
                          color: 'var(--text)',
                        }}
                        className="min-h-[42px] px-4 rounded-xl border text-xs font-bold cursor-pointer"
                      >
                        Prev Question
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={handleForceLoadCurrentSlot}
                      style={{
                        backgroundColor: 'var(--accent)',
                        color: 'var(--accent-text)',
                      }}
                      className="min-h-[42px] px-4 rounded-xl text-xs font-bold cursor-pointer active:scale-95 transition-transform"
                    >
                      Load Now
                    </button>
                  </div>
                )}
              </div>
            ) : (
              /* Single-Question Scrollable Card with Right-to-Left Slide Transition */
              <div
                key={`q_${currentQuestion.id}_${currentIndex}`}
                style={{
                  backgroundColor: 'var(--card)',
                  borderColor: 'var(--card-border)',
                  boxShadow: '0 6px 22px var(--shadow-color)',
                  animation:
                    slideDirection === 'next'
                      ? 'kashishExamSlideRTL 240ms cubic-bezier(0.22, 1, 0.36, 1)'
                      : 'kashishExamSlideLTR 240ms cubic-bezier(0.22, 1, 0.36, 1)',
                }}
                className="flex-1 min-h-0 rounded-3xl border p-4 sm:p-5 flex flex-col justify-between overflow-y-auto"
              >
                {/* Question Header & Stem */}
                <div className="space-y-4">
                  <div className="flex items-center justify-between gap-2 text-xs">
                    <span
                      style={{ color: 'var(--accent)' }}
                      className="font-bold tracking-tight"
                    >
                      Question {currentIndex + 1}
                      {currentQuestion.subjectTag
                        ? ` · ${currentQuestion.subjectTag}`
                        : ''}
                    </span>
                    <span
                      style={{ color: 'var(--text-soft)' }}
                      className="tabular-nums font-medium"
                    >
                      +4 Correct · -1 Wrong
                    </span>
                  </div>

                  <p
                    style={{ color: 'var(--text)' }}
                    className="text-[15px] sm:text-base font-medium leading-relaxed whitespace-pre-line break-words"
                  >
                    {currentQuestion.question}
                  </p>

                  {/* 4 MCQ Options (A, B, C, D) */}
                  <div className="space-y-2.5 pt-1">
                    {currentQuestion.options.map((optText, optIdx) => {
                      const optionLetter = ['A', 'B', 'C', 'D'][optIdx] || 'A';
                      const lockedChoice = answers[currentQuestion.id];
                      const isLocked = typeof lockedChoice === 'number';
                      const isSelected =
                        lockedChoice === optIdx || justLockedOption === optIdx;

                      return (
                        <button
                          key={optIdx}
                          type="button"
                          onClick={() => handleSelectOption(optIdx)}
                          style={{
                            backgroundColor: isSelected
                              ? 'var(--accent)'
                              : 'var(--card-subtle)',
                            borderColor: isSelected
                              ? 'var(--accent)'
                              : 'var(--card-border)',
                            color: isSelected
                              ? 'var(--accent-text)'
                              : 'var(--text)',
                          }}
                          className={`w-full min-h-[50px] p-3 sm:p-3.5 rounded-2xl border text-left flex items-start gap-3 transition-all duration-150 touch-manipulation ${
                            isLocked && !isSelected
                              ? 'opacity-70 cursor-default'
                              : 'cursor-pointer active:scale-[0.985] hover:border-[var(--accent)]'
                          }`}
                        >
                          <span
                            style={{
                              backgroundColor: isSelected
                                ? 'rgba(255,255,255,0.22)'
                                : 'var(--card)',
                              borderColor: isSelected
                                ? 'rgba(255,255,255,0.4)'
                                : 'var(--card-border)',
                              color: isSelected
                                ? 'var(--accent-text)'
                                : 'var(--accent)',
                            }}
                            className="w-7 h-7 rounded-lg border text-xs font-bold flex items-center justify-center shrink-0 mt-0.5 tabular-nums"
                          >
                            {optionLetter}
                          </span>

                          <span className="flex-1 text-sm sm:text-[15px] leading-snug font-medium break-words">
                            {optText}
                          </span>

                          {isSelected && (
                            <Lock className="w-4 h-4 shrink-0 mt-1 opacity-90" />
                          )}
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* Compact Bottom Swipe Navigation Row */}
                <div
                  style={{ borderColor: 'var(--card-border)' }}
                  className="pt-3 mt-4 border-t flex items-center justify-between gap-2 text-xs shrink-0"
                >
                  <button
                    type="button"
                    disabled={currentIndex === 0}
                    onClick={() => {
                      triggerHaptic(16);
                      handleGoToQuestion(currentIndex - 1, 'prev');
                    }}
                    style={{
                      backgroundColor: 'var(--card-subtle)',
                      borderColor: 'var(--card-border)',
                      color: 'var(--text)',
                    }}
                    className="min-h-[44px] px-3.5 rounded-xl border font-semibold flex items-center gap-1 disabled:opacity-40 cursor-pointer disabled:cursor-not-allowed touch-manipulation"
                  >
                    <ChevronLeft className="w-4 h-4" />
                    <span>Prev</span>
                  </button>

                  <div className="flex flex-col items-center gap-0.5 text-center">
                    <span
                      style={{ color: 'var(--text-soft)' }}
                      className="text-[11px] font-medium tabular-nums"
                    >
                      {attemptedSoFarCount} attempted · {questions.length}/{totalTargetQuestions} in IndexedDB
                    </span>
                    {nextFiveCachedStats.targetNext5 > 0 && (
                      <button
                        type="button"
                        onClick={() => {
                          triggerHaptic(14);
                          prefetchNextFiveQuestions(currentIndex);
                        }}
                        style={{
                          color:
                            nextFiveCachedStats.cachedNext5 >= nextFiveCachedStats.targetNext5
                              ? '#10b981'
                              : 'var(--accent)',
                        }}
                        className="text-[10px] font-bold flex items-center gap-1 cursor-pointer hover:underline"
                      >
                        <Zap className="w-3 h-3" />
                        <span>
                          {isPrefetchingNextFive || isFetchingBackground
                            ? `Pre-fetching next ${PREFETCH_NEXT_SIZE} Qs...`
                            : nextFiveCachedStats.cachedNext5 >= nextFiveCachedStats.targetNext5
                              ? `Next ${nextFiveCachedStats.targetNext5} Qs cached offline ✓`
                              : `Pre-fetch Next (${nextFiveCachedStats.cachedNext5}/${nextFiveCachedStats.targetNext5} cached)`}
                        </span>
                      </button>
                    )}
                  </div>

                  <button
                    type="button"
                    disabled={currentIndex + 1 >= totalTargetQuestions}
                    onClick={() => {
                      triggerHaptic(16);
                      handleGoToQuestion(currentIndex + 1, 'next');
                    }}
                    style={{
                      backgroundColor: 'var(--card-subtle)',
                      borderColor: 'var(--card-border)',
                      color: 'var(--text)',
                    }}
                    className="min-h-[44px] px-3.5 rounded-xl border font-semibold flex items-center gap-1 disabled:opacity-40 cursor-pointer disabled:cursor-not-allowed touch-manipulation"
                  >
                    <span>Next</span>
                    <ChevronRight className="w-4 h-4" />
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}

      {/* ==================== 3. RESULT & NEGATIVE MARKING SCREEN ==================== */}
      {view === 'result' && activeSubject && (
        <div className="flex flex-col flex-1 min-h-0 space-y-3.5 pb-2 overflow-y-auto">
          {/* Top Bar */}
          <header
            style={{
              backgroundColor: 'var(--card)',
              borderColor: 'var(--card-border)',
              boxShadow: '0 4px 16px var(--shadow-color)',
            }}
            className="rounded-2xl border px-3 py-2.5 flex items-center justify-between gap-2 shrink-0"
          >
            <div className="flex items-center gap-2 min-w-0">
              <button
                type="button"
                onClick={() => {
                  triggerHaptic(18);
                  setView('subjects');
                }}
                aria-label="Back to Choose Your Subject"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--text)',
                }}
                className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center shrink-0 cursor-pointer active:scale-95 transition-transform"
              >
                <ArrowLeft className="w-5 h-5" />
              </button>
              <div className="min-w-0">
                <h1
                  style={{ color: 'var(--text)' }}
                  className="font-serif text-base sm:text-lg font-bold truncate"
                >
                  {activeChapter
                    ? `${activeChapter.name} Result`
                    : `${activeSubject.title} Result`}
                </h1>
                <p
                  style={{ color: 'var(--text-soft)' }}
                  className="text-[11px] truncate"
                >
                  {activeChapter
                    ? `${activeSubject.title} · Class ${activeChapter.classLevel} NCERT · +4 / -1`
                    : 'NTA NEET UG Official Marking (+4 / -1 / 0)'}
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={handleRefreshActiveSubject}
              aria-label="New Paper"
              title="Fetch fresh paper for this subject"
              style={{
                backgroundColor: 'var(--card-subtle)',
                borderColor: 'var(--card-border)',
                color: 'var(--accent)',
              }}
              className="min-w-[44px] min-h-[44px] rounded-xl border flex items-center justify-center shrink-0 cursor-pointer active:scale-95 transition-transform"
            >
              <RefreshCw className="w-4 h-4" />
            </button>
          </header>

          {/* Main Scorecard */}
          <section
            style={{
              backgroundColor: 'var(--card)',
              borderColor: 'var(--card-border)',
              boxShadow: '0 6px 24px var(--shadow-color)',
            }}
            className="rounded-3xl border p-5 text-center space-y-4 shrink-0"
          >
            <div
              style={{
                backgroundColor: 'var(--card-subtle)',
                borderColor: 'var(--card-border)',
                color: 'var(--accent)',
              }}
              className="w-12 h-12 rounded-2xl border flex items-center justify-center mx-auto"
            >
              <Award className="w-6 h-6" />
            </div>

            <div className="space-y-1">
              <span
                style={{ color: 'var(--text-soft)' }}
                className="text-xs font-semibold"
              >
                Final NEET Score
              </span>
              <div className="flex items-baseline justify-center gap-1.5 tabular-nums">
                <span
                  style={{ color: 'var(--text)' }}
                  className="font-serif text-4xl sm:text-5xl font-bold"
                >
                  {resultMetrics.score}
                </span>
                <span
                  style={{ color: 'var(--text-soft)' }}
                  className="text-lg font-semibold"
                >
                  / {resultMetrics.maxMarks}
                </span>
              </div>
              <p
                style={{ color: 'var(--text-soft)' }}
                className="text-xs font-mono tabular-nums"
              >
                ({resultMetrics.correct} × 4) − ({resultMetrics.wrong} × 1) ={' '}
                {resultMetrics.score} Marks
              </p>
            </div>

            {/* 4-Metric Breakdown Grid */}
            <div className="grid grid-cols-2 gap-2.5 text-left pt-1">
              <div
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                }}
                className="p-3 rounded-2xl border space-y-0.5"
              >
                <span
                  style={{ color: 'var(--text-soft)' }}
                  className="text-[11px] font-medium block"
                >
                  Attempted
                </span>
                <span
                  style={{ color: 'var(--text)' }}
                  className="text-lg font-bold tabular-nums block"
                >
                  {resultMetrics.attempted} / {resultMetrics.totalTarget}
                </span>
              </div>

              <div
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                }}
                className="p-3 rounded-2xl border space-y-0.5"
              >
                <span
                  style={{ color: 'var(--text-soft)' }}
                  className="text-[11px] font-medium block"
                >
                  Skipped (0 Marks)
                </span>
                <span
                  style={{ color: 'var(--text)' }}
                  className="text-lg font-bold tabular-nums block"
                >
                  {resultMetrics.skipped}
                </span>
              </div>

              <div
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                }}
                className="p-3 rounded-2xl border space-y-0.5"
              >
                <span className="text-[11px] font-semibold text-emerald-500 flex items-center gap-1">
                  <CheckCircle2 className="w-3.5 h-3.5 shrink-0" />
                  <span>Correct (+4 each)</span>
                </span>
                <span className="text-lg font-bold tabular-nums text-emerald-500 block">
                  {resultMetrics.correct} (+{resultMetrics.correct * 4})
                </span>
              </div>

              <div className="p-3 rounded-2xl border border-red-500/40 bg-red-500/10 space-y-0.5">
                <span className="text-[11px] font-semibold text-red-500 flex items-center gap-1">
                  <XCircle className="w-3.5 h-3.5 shrink-0" />
                  <span>Wrong (-1 each)</span>
                </span>
                <span className="text-lg font-bold tabular-nums text-red-500 block">
                  {resultMetrics.wrong} (−{resultMetrics.wrong})
                </span>
              </div>
            </div>

            {/* Action Buttons: View Answers & Back to Subjects */}
            <div className="space-y-2.5 pt-2">
              {!answersUnlocked ? (
                <button
                  type="button"
                  onClick={handleOpenMathLock}
                  style={{
                    backgroundColor: 'var(--accent)',
                    color: 'var(--accent-text)',
                  }}
                  className="w-full min-h-[48px] rounded-2xl font-bold text-sm flex items-center justify-center gap-2 shadow-md cursor-pointer active:scale-[0.985] transition-transform touch-manipulation"
                >
                  <BookOpen className="w-4 h-4" />
                  <span>View Answers</span>
                </button>
              ) : (
                <div className="py-2 px-3 rounded-xl bg-emerald-500/15 border border-emerald-500/30 text-emerald-500 text-xs font-bold flex items-center justify-center gap-1.5">
                  <Unlock className="w-4 h-4" />
                  <span>Answer Key &amp; NCERT Explanations Unlocked Below</span>
                </div>
              )}

              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => {
                    triggerHaptic(20);
                    setView('subjects');
                  }}
                  style={{
                    backgroundColor: 'var(--card-subtle)',
                    borderColor: 'var(--card-border)',
                    color: 'var(--text)',
                  }}
                  className="min-h-[44px] rounded-xl border text-xs font-bold cursor-pointer active:scale-95 transition-transform"
                >
                  Choose Subject
                </button>

                <button
                  type="button"
                  onClick={handleRefreshActiveSubject}
                  style={{
                    backgroundColor: 'var(--card-subtle)',
                    borderColor: 'var(--card-border)',
                    color: 'var(--accent)',
                  }}
                  className="min-h-[44px] rounded-xl border text-xs font-bold cursor-pointer active:scale-95 transition-transform"
                >
                  Fresh Paper (🔄)
                </button>
              </div>
            </div>
          </section>

          {/* Unlocked NCERT Answer Key & Explanations */}
          {answersUnlocked && (
            <section className="space-y-2.5 pb-4">
              <div className="px-1 flex items-center justify-between">
                <h2
                  style={{ color: 'var(--text)' }}
                  className="font-serif text-base font-bold flex items-center gap-1.5"
                >
                  <BookOpen
                    className="w-4 h-4"
                    style={{ color: 'var(--accent)' }}
                  />
                  <span>NCERT Answer Key &amp; Solutions</span>
                </h2>
                <span
                  style={{ color: 'var(--text-soft)' }}
                  className="text-xs tabular-nums"
                >
                  {questions.length} Questions
                </span>
              </div>

              {questions.map((q, idx) => {
                const userChoice = answers[q.id];
                const isAttempted = typeof userChoice === 'number';
                const isCorrect = isAttempted && userChoice === q.correctIndex;
                const letters = ['A', 'B', 'C', 'D'];

                return (
                  <div
                    key={q.id}
                    style={{
                      backgroundColor: 'var(--card)',
                      borderColor: 'var(--card-border)',
                    }}
                    className="rounded-2xl border p-4 space-y-2.5 text-left"
                  >
                    <div className="flex items-center justify-between gap-2 text-xs">
                      <span
                        style={{ color: 'var(--accent)' }}
                        className="font-bold tabular-nums"
                      >
                        Q{q.id}
                        {q.subjectTag ? ` · ${q.subjectTag}` : ''}
                      </span>

                      {!isAttempted ? (
                        <span
                          style={{ color: 'var(--text-soft)' }}
                          className="font-semibold"
                        >
                          Skipped (0)
                        </span>
                      ) : isCorrect ? (
                        <span className="text-emerald-500 font-bold flex items-center gap-1">
                          <CheckCircle2 className="w-3.5 h-3.5" />
                          <span>Correct (+4)</span>
                        </span>
                      ) : (
                        <span className="text-red-500 font-bold flex items-center gap-1">
                          <XCircle className="w-3.5 h-3.5" />
                          <span>Wrong (-1)</span>
                        </span>
                      )}
                    </div>

                    <p
                      style={{ color: 'var(--text)' }}
                      className="text-sm font-medium leading-relaxed whitespace-pre-line"
                    >
                      {q.question}
                    </p>

                    <div className="space-y-1.5">
                      {q.options.map((opt, oIdx) => {
                        const isRightOpt = oIdx === q.correctIndex;
                        const isUserWrongOpt =
                          isAttempted && userChoice === oIdx && !isRightOpt;
                        return (
                          <div
                            key={oIdx}
                            style={{
                              backgroundColor: isRightOpt
                                ? 'rgba(16, 185, 129, 0.14)'
                                : isUserWrongOpt
                                  ? 'rgba(239, 68, 68, 0.14)'
                                  : 'var(--card-subtle)',
                              borderColor: isRightOpt
                                ? 'rgba(16, 185, 129, 0.45)'
                                : isUserWrongOpt
                                  ? 'rgba(239, 68, 68, 0.45)'
                                  : 'var(--card-border)',
                              color: 'var(--text)',
                            }}
                            className="p-2.5 rounded-xl border text-xs flex items-start gap-2"
                          >
                            <span className="font-bold shrink-0">
                              {letters[oIdx]}.
                            </span>
                            <span className="flex-1">{opt}</span>
                            {isRightOpt && (
                              <span className="text-emerald-500 font-bold shrink-0">
                                ✓ Correct
                              </span>
                            )}
                            {isUserWrongOpt && (
                              <span className="text-red-500 font-bold shrink-0">
                                ✗ Your Choice
                              </span>
                            )}
                          </div>
                        );
                      })}
                    </div>

                    <div
                      style={{
                        backgroundColor: 'var(--card-subtle)',
                        borderColor: 'var(--card-border)',
                        color: 'var(--text-soft)',
                      }}
                      className="p-3 rounded-xl border text-xs leading-relaxed"
                    >
                      <strong style={{ color: 'var(--text)' }}>
                        NCERT Explanation:{' '}
                      </strong>
                      {q.explanation}
                    </div>
                  </div>
                );
              })}
            </section>
          )}
        </div>
      )}

      {/* ==================== 3.5 NCERT CHAPTER PICKER MODAL (CLASS 11 & 12) ==================== */}
      {chapterPickerSubject && (
        <div
          onClick={() => setChapterPickerSubject(null)}
          style={{
            backdropFilter: 'blur(28px) saturate(150%)',
            WebkitBackdropFilter: 'blur(28px) saturate(150%)',
          }}
          className="fixed inset-0 z-[1390] bg-black/60 backdrop-blur-2xl flex items-end sm:items-center justify-center p-2.5 sm:p-4"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            style={{
              backgroundColor: 'color-mix(in srgb, var(--card-solid) 88%, transparent)',
              borderColor: 'var(--card-border)',
              backdropFilter: 'blur(36px) saturate(165%)',
              WebkitBackdropFilter: 'blur(36px) saturate(165%)',
              boxShadow: '0 20px 56px rgba(0,0,0,0.62)',
            }}
            className="w-full max-w-md max-h-[84dvh] rounded-3xl border p-4 sm:p-5 flex flex-col gap-3.5"
          >
            {/* Header */}
            <div className="flex items-center justify-between gap-2 shrink-0">
              <div className="flex items-center gap-2.5 min-w-0">
                <div
                  style={{
                    backgroundColor: 'var(--card-subtle)',
                    borderColor: 'var(--card-border)',
                    color: 'var(--accent)',
                  }}
                  className="w-10 h-10 rounded-xl border flex items-center justify-center shrink-0"
                >
                  <Layers className="w-5 h-5" />
                </div>
                <div className="min-w-0">
                  <h2
                    style={{ color: 'var(--text)' }}
                    className="font-serif text-base sm:text-lg font-bold truncate"
                  >
                    {chapterPickerSubject.title} Chapters
                  </h2>
                  <p
                    style={{ color: 'var(--text-soft)' }}
                    className="text-[11px] truncate"
                  >
                    NCERT Class 11 &amp; 12 Rationalised Syllabus
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setChapterPickerSubject(null)}
                aria-label="Close chapter picker"
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--text)',
                }}
                className="w-9 h-9 rounded-xl border flex items-center justify-center shrink-0 cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {/* 1-Tap Full Syllabus Primary Button */}
            {(() => {
              const allCache = loadSubjectCache(chapterPickerSubject.id, 'all');
              const allAttempt = loadActiveAttempt(chapterPickerSubject.id, 'all');
              const cachedCnt = allCache ? allCache.questions.length : 0;
              const attemptedCnt = allAttempt ? Object.keys(allAttempt.answers || {}).length : 0;
              return (
                <button
                  type="button"
                  onClick={() => {
                    triggerHaptic(22);
                    launchSubjectOrChapter(chapterPickerSubject, null);
                  }}
                  style={{
                    backgroundColor: 'var(--accent)',
                    color: 'var(--accent-text)',
                  }}
                  className="w-full min-h-[54px] px-4 py-3 rounded-2xl text-left flex items-center justify-between gap-2 shadow-sm cursor-pointer active:scale-[0.985] transition-transform shrink-0"
                >
                  <div className="min-w-0">
                    <div className="text-sm font-bold truncate">
                      All Chapters (Full Syllabus)
                    </div>
                    <div className="text-[11px] opacity-90 tabular-nums">
                      {chapterPickerSubject.totalQuestions} Qs · {chapterPickerSubject.maxMarks} Marks
                      {cachedCnt > 0 ? ` · ${cachedCnt} ready` : ''}
                      {attemptedCnt > 0 ? ` · ${attemptedCnt} answered` : ''}
                    </div>
                  </div>
                  <ChevronRight className="w-5 h-5 shrink-0" />
                </button>
              );
            })()}

            {/* Class 11 / 12 Filter Tabs */}
            <div className="grid grid-cols-3 gap-1.5 shrink-0">
              {([
                { key: 'all', label: 'All Classes' },
                { key: 11, label: 'Class 11' },
                { key: 12, label: 'Class 12' },
              ] as const).map((tab) => {
                const active = chapterClassFilter === tab.key;
                return (
                  <button
                    key={String(tab.key)}
                    type="button"
                    onClick={() => {
                      triggerHaptic(14);
                      setChapterClassFilter(tab.key);
                    }}
                    style={{
                      backgroundColor: active
                        ? 'var(--accent)'
                        : 'color-mix(in srgb, var(--card-subtle) 86%, transparent)',
                      borderColor: active ? 'var(--accent)' : 'var(--card-border)',
                      color: active ? 'var(--accent-text)' : 'var(--text)',
                      backdropFilter: 'blur(18px)',
                      WebkitBackdropFilter: 'blur(18px)',
                    }}
                    className="min-h-[38px] rounded-xl border text-xs font-bold cursor-pointer transition-colors"
                  >
                    {tab.label}
                  </button>
                );
              })}
            </div>

            {/* Scrollable Chapter List */}
            <div className="flex-1 min-h-0 overflow-y-auto space-y-2 pr-0.5">
              {getChaptersForSubject(chapterPickerSubject.id)
                .filter((ch) =>
                  chapterClassFilter === 'all' ? true : ch.classLevel === chapterClassFilter
                )
                .map((ch) => {
                  const chCache = loadSubjectCache(chapterPickerSubject.id, ch.id);
                  const chCachedCnt = chCache ? chCache.questions.length : 0;
                  return (
                    <button
                      key={ch.id}
                      type="button"
                      onClick={() => {
                        triggerHaptic(20);
                        launchSubjectOrChapter(chapterPickerSubject, ch);
                      }}
                      style={{
                        backgroundColor: 'color-mix(in srgb, var(--card-subtle) 88%, transparent)',
                        borderColor: 'var(--card-border)',
                        color: 'var(--text)',
                        backdropFilter: 'blur(22px) saturate(140%)',
                        WebkitBackdropFilter: 'blur(22px) saturate(140%)',
                      }}
                      className="w-full min-h-[52px] px-3.5 py-2.5 rounded-2xl border text-left flex items-center justify-between gap-2.5 hover:border-[var(--accent)] active:scale-[0.985] transition-all cursor-pointer"
                    >
                      <div className="min-w-0 flex-1">
                        <div className="text-xs sm:text-[13px] font-bold leading-snug">
                          {ch.name}
                        </div>
                        <div
                          style={{ color: 'var(--text-soft)' }}
                          className="text-[11px] font-medium flex items-center gap-1.5 mt-0.5"
                        >
                          <span>Class {ch.classLevel}</span>
                          {ch.subjectArea && (
                            <>
                              <span aria-hidden="true">·</span>
                              <span>{ch.subjectArea}</span>
                            </>
                          )}
                          <span aria-hidden="true">·</span>
                          <span>45 Qs</span>
                          {chCachedCnt > 0 && (
                            <>
                              <span aria-hidden="true">·</span>
                              <span className="text-emerald-500 font-semibold">
                                {chCachedCnt} ready
                              </span>
                            </>
                          )}
                        </div>
                      </div>
                      <ChevronRight
                        className="w-4 h-4 shrink-0"
                        style={{ color: 'var(--text-soft)' }}
                      />
                    </button>
                  );
                })}
            </div>
          </div>
        </div>
      )}

      {/* ==================== 4. ON-DEMAND GEMINI API KEY MODAL ==================== */}
      {isKeyModalOpen && (
        <div
          onClick={() => setIsKeyModalOpen(false)}
          className="fixed inset-0 z-[1400] bg-black/75 backdrop-blur-xs flex items-center justify-center p-4"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            style={{
              backgroundColor: 'var(--card-solid)',
              borderColor: 'var(--card-border)',
              boxShadow: '0 12px 36px rgba(0,0,0,0.55)',
            }}
            className="w-full max-w-md rounded-3xl border p-5 sm:p-6 space-y-4"
          >
            <div className="flex items-center gap-3">
              <div
                style={{
                  backgroundColor: 'var(--card-subtle)',
                  borderColor: 'var(--card-border)',
                  color: 'var(--accent)',
                }}
                className="w-11 h-11 rounded-2xl border flex items-center justify-center shrink-0"
              >
                <KeyRound className="w-5 h-5" />
              </div>
              <div>
                <h2
                  style={{ color: 'var(--text)' }}
                  className="font-serif text-lg font-bold"
                >
                  Enter Gemini API Key
                </h2>
                <p
                  style={{ color: 'var(--text-soft)' }}
                  className="text-xs"
                >
                  {pendingSubject
                    ? `Required to fetch ${pendingSubject.title} (${pendingSubject.totalQuestions} NEET MCQs)`
                    : 'Saved locally on your device only'}
                </p>
              </div>
            </div>

            <form onSubmit={handleSaveAndFetchKey} className="space-y-3.5">
              <div className="relative">
                <input
                  type={showKeyText ? 'text' : 'password'}
                  value={keyInput}
                  onChange={(e) => {
                    setKeyInput(e.target.value);
                    if (keyModalError) setKeyModalError('');
                  }}
                  placeholder="AIzaSy..."
                  autoFocus
                  style={{
                    backgroundColor: 'var(--input-bg)',
                    borderColor: 'var(--card-border)',
                    color: 'var(--text)',
                  }}
                  className="w-full min-h-[48px] pl-3.5 pr-11 rounded-2xl border text-sm font-mono focus:outline-none focus:border-[var(--accent)]"
                />
                <button
                  type="button"
                  onClick={() => setShowKeyText((s) => !s)}
                  aria-label={showKeyText ? 'Hide API key' : 'Show API key'}
                  style={{ color: 'var(--text-soft)' }}
                  className="absolute right-2 top-1/2 -translate-y-1/2 w-9 h-9 flex items-center justify-center cursor-pointer"
                >
                  {showKeyText ? (
                    <EyeOff className="w-4 h-4" />
                  ) : (
                    <Eye className="w-4 h-4" />
                  )}
                </button>
              </div>

              {keyModalError && (
                <p className="text-xs font-semibold text-red-500">
                  {keyModalError}
                </p>
              )}

              {typeof window !== 'undefined' &&
                ((window as any).GEMINI_API_KEY === 'GEMINI_API_KEY' ||
                  window.self !== window.top) && (
                  <button
                    type="button"
                    onClick={() => {
                      triggerHaptic(20);
                      const proxyToken = 'GEMINI_API_KEY';
                      saveStoredApiKey(proxyToken);
                      setApiKey(proxyToken);
                      setKeyInput(proxyToken);
                      setKeyModalError('');
                      setIsKeyModalOpen(false);
                      showNativeToast('Using AI Studio Built-in Gemini Key');
                      const targetSubject = pendingSubject || activeSubject;
                      const targetChapter = pendingSubject ? pendingChapter : activeChapter;
                      if (targetSubject) {
                        void startSubjectQuizFlow(
                          targetSubject,
                          proxyToken,
                          Object.keys(questionMapRef.current).length === 0,
                          targetChapter
                        );
                      }
                    }}
                    style={{
                      backgroundColor: 'var(--card-subtle)',
                      borderColor: 'var(--accent)',
                      color: 'var(--accent)',
                    }}
                    className="w-full min-h-[42px] px-3.5 rounded-xl border text-xs font-bold cursor-pointer active:scale-95 transition-transform flex items-center justify-center gap-1.5"
                  >
                    <Sparkles className="w-3.5 h-3.5" />
                    Use AI Studio Built-in Gemini Key
                  </button>
                )}

              <p
                style={{ color: 'var(--text-soft)' }}
                className="text-[11px] leading-relaxed"
              >
                Your key is stored strictly in local storage on this device and calls{' '}
                <code className="font-mono">gemini-2.5-flash</code> directly for NCERT Class 11 &amp; 12 NEET questions.
              </p>

              <div className="flex items-center justify-end gap-2 pt-1">
                <button
                  type="button"
                  onClick={() => setIsKeyModalOpen(false)}
                  style={{
                    backgroundColor: 'var(--card-subtle)',
                    borderColor: 'var(--card-border)',
                    color: 'var(--text)',
                  }}
                  className="min-h-[44px] px-4 rounded-xl border text-xs font-bold cursor-pointer"
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  style={{
                    backgroundColor: 'var(--accent)',
                    color: 'var(--accent-text)',
                  }}
                  className="min-h-[44px] px-5 rounded-xl text-xs font-bold shadow-sm cursor-pointer active:scale-95 transition-transform"
                >
                  Save &amp; Fetch
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Keyframe animations for Right-to-Left & Left-to-Right question slides */}
      <style>{`
        @keyframes kashishExamSlideRTL {
          0% {
            opacity: 0;
            transform: translate3d(38px, 0, 0);
          }
          100% {
            opacity: 1;
            transform: translate3d(0, 0, 0);
          }
        }
        @keyframes kashishExamSlideLTR {
          0% {
            opacity: 0;
            transform: translate3d(-38px, 0, 0);
          }
          100% {
            opacity: 1;
            transform: translate3d(0, 0, 0);
          }
        }
      `}</style>
    </div>
  );
};
