/**
 * KashishJI Pure-REST Cloudflare Worker (FCM HTTP v1 Data-Only Push)
 * - Zero Node/firebase-admin dependencies (100% Web Crypto + Fetch)
 * - Reuses `fcmToken` passed by Admin Panel (0 Firestore reads), with 1-doc Firestore REST fallback
 * - Guarantees every FCM `data` value is a string + `android.priority = "HIGH"` for lockscreen/closed wakeup
 */

export interface WorkerEnv {
  ADMIN_SECRET?: string;
  FIREBASE_PROJECT_ID?: string;
  FIREBASE_CLIENT_EMAIL?: string;
  FIREBASE_PRIVATE_KEY?: string;
  ALLOWED_ORIGINS?: string;
}

interface ActionButton {
  label?: string;
  action?: string;
  payload?: string;
}

interface IncomingPushRequest {
  type?: 'notification' | 'overlay' | string;
  id?: string;
  docId?: string;
  overlayDocId?: string;
  title?: string;
  message?: string;
  imageUrl?: string;
  soundUrl?: string;
  sound?: string;
  theme?: string;
  popupColor?: string;
  fontStyle?: string;
  phoneNumber?: string;
  buttons?: ActionButton[] | string;
  buttonItems?: ActionButton[] | string;
  targetUser?: string;
  targetUserName?: string;
  targetUserEmail?: string;
  targetUserUid?: string;
  fcmToken?: string;
  token?: string;
  createdAt?: number | string;
  scheduledFor?: number | string | null;
}

const GOOGLE_TOKEN_URL = 'https://oauth2.googleapis.com/token';
const OAUTH_SCOPE =
  'https://www.googleapis.com/auth/firebase.messaging https://www.googleapis.com/auth/datastore';

// In-memory short-lived Google OAuth2 token cache per Worker isolate
let cachedAccessToken: { token: string; expiresAtMs: number; clientEmail: string } | null = null;

function buildCorsHeaders(request: Request, env: WorkerEnv): Record<string, string> {
  const origin = request.headers.get('Origin') || '';
  const allowList = (env.ALLOWED_ORIGINS || '')
    .split(',')
    .map((o) => o.trim())
    .filter(Boolean);

  const allowOrigin =
    allowList.length > 0
      ? allowList.includes(origin)
        ? origin
        : allowList[0]
      : origin || '*';

  return {
    'Access-Control-Allow-Origin': allowOrigin,
    'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type, X-Admin-Secret',
    'Vary': 'Origin',
  };
}

function jsonResponse(
  body: Record<string, unknown>,
  status: number,
  corsHeaders: Record<string, string>
): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      ...corsHeaders,
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': 'no-store',
    },
  });
}

function timingSafeEqual(a: string, b: string): boolean {
  const enc = new TextEncoder();
  const bytesA = enc.encode(a);
  const bytesB = enc.encode(b);
  const maxLen = Math.max(bytesA.length, bytesB.length);
  let diff = bytesA.length ^ bytesB.length;
  for (let i = 0; i < maxLen; i++) {
    diff |= (bytesA[i] ?? 0) ^ (bytesB[i] ?? 0);
  }
  return diff === 0;
}

function base64UrlEncodeBytes(bytes: Uint8Array): string {
  let binary = '';
  for (let i = 0; i < bytes.length; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
}

function base64UrlEncodeJson(obj: Record<string, unknown>): string {
  return base64UrlEncodeBytes(new TextEncoder().encode(JSON.stringify(obj)));
}

function pemToArrayBuffer(pem: string): ArrayBuffer {
  const normalized = pem
    .replace(/\\n/g, '\n')
    .replace(/-----BEGIN [A-Z ]+-----/g, '')
    .replace(/-----END [A-Z ]+-----/g, '')
    .replace(/\s+/g, '');
  const binary = atob(normalized);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes.buffer;
}

async function getGoogleAccessToken(env: WorkerEnv): Promise<string> {
  const clientEmail = (env.FIREBASE_CLIENT_EMAIL || '').trim();
  const privateKeyPem = (env.FIREBASE_PRIVATE_KEY || '').trim();

  if (!clientEmail || !privateKeyPem) {
    throw new Error(
      'Worker missing FIREBASE_CLIENT_EMAIL or FIREBASE_PRIVATE_KEY secret configuration'
    );
  }

  const nowMs = Date.now();
  if (
    cachedAccessToken &&
    cachedAccessToken.clientEmail === clientEmail &&
    cachedAccessToken.expiresAtMs > nowMs + 60_000
  ) {
    return cachedAccessToken.token;
  }

  const nowSec = Math.floor(nowMs / 1000);
  const headerB64 = base64UrlEncodeJson({ alg: 'RS256', typ: 'JWT' });
  const claimB64 = base64UrlEncodeJson({
    iss: clientEmail,
    scope: OAUTH_SCOPE,
    aud: GOOGLE_TOKEN_URL,
    iat: nowSec,
    exp: nowSec + 3600,
  });

  const signingInput = `${headerB64}.${claimB64}`;
  const cryptoKey = await crypto.subtle.importKey(
    'pkcs8',
    pemToArrayBuffer(privateKeyPem),
    { name: 'RSASSA-PKCS1-v1_5', hash: 'SHA-256' },
    false,
    ['sign']
  );

  const signature = await crypto.subtle.sign(
    'RSASSA-PKCS1-v1_5',
    cryptoKey,
    new TextEncoder().encode(signingInput)
  );
  const assertion = `${signingInput}.${base64UrlEncodeBytes(new Uint8Array(signature))}`;

  const tokenResp = await fetch(GOOGLE_TOKEN_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer',
      assertion,
    }),
  });

  if (!tokenResp.ok) {
    const errText = await tokenResp.text().catch(() => '');
    throw new Error(`Google OAuth token exchange failed (HTTP ${tokenResp.status}): ${errText}`);
  }

  const tokenJson = (await tokenResp.json()) as { access_token?: string; expires_in?: number };
  if (!tokenJson.access_token) {
    throw new Error('Google OAuth response did not include access_token');
  }

  const ttlSec = Number(tokenJson.expires_in) || 3600;
  cachedAccessToken = {
    token: tokenJson.access_token,
    expiresAtMs: nowMs + Math.max(300, ttlSec - 120) * 1000,
    clientEmail,
  };
  return tokenJson.access_token;
}

async function fetchFirestoreStringField(
  projectId: string,
  accessToken: string,
  documentPath: string,
  fieldName: string
): Promise<string> {
  const url = `https://firestore.googleapis.com/v1/projects/${encodeURIComponent(
    projectId
  )}/databases/(default)/documents/${documentPath}`;
  const resp = await fetch(url, {
    method: 'GET',
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!resp.ok) return '';
  const docJson = (await resp.json().catch(() => null)) as {
    fields?: Record<string, { stringValue?: string }>;
  } | null;
  return (docJson?.fields?.[fieldName]?.stringValue || '').trim();
}

function asCleanString(value: unknown, maxLen = 2000): string {
  if (value === null || value === undefined) return '';
  const str = typeof value === 'string' ? value : String(value);
  return str.length > maxLen ? str.slice(0, maxLen) : str;
}

function serializeButtons(buttons: ActionButton[] | string | undefined): string {
  if (!buttons) return '[]';
  if (typeof buttons === 'string') {
    const trimmed = buttons.trim();
    if (!trimmed) return '[]';
    try {
      const parsed = JSON.parse(trimmed);
      if (Array.isArray(parsed)) return JSON.stringify(parsed.slice(0, 3));
    } catch {
      return '[]';
    }
    return '[]';
  }
  if (!Array.isArray(buttons)) return '[]';
  const cleaned = buttons
    .filter((b) => b && typeof b.label === 'string' && b.label.trim().length > 0)
    .slice(0, 3)
    .map((b) => ({
      label: b.label!.trim().slice(0, 80),
      action: asCleanString(b.action || 'dismiss', 40),
      payload: asCleanString(b.payload || '', 500),
    }));
  return JSON.stringify(cleaned);
}

export default {
  async fetch(request: Request, env: WorkerEnv): Promise<Response> {
    const corsHeaders = buildCorsHeaders(request, env);
    const url = new URL(request.url);
    const pathname = url.pathname.replace(/\/+$/, '') || '/';

    if (request.method === 'OPTIONS') {
      return new Response(null, { status: 204, headers: corsHeaders });
    }

    if (request.method === 'GET' && pathname === '/health') {
      return jsonResponse({ ok: true, service: 'kashish-overlay-worker' }, 200, corsHeaders);
    }

    if (pathname !== '/' && pathname !== '/send') {
      return jsonResponse({ error: `Not Found: ${pathname}` }, 404, corsHeaders);
    }

    if (request.method !== 'POST') {
      return jsonResponse({ error: 'Method Not Allowed' }, 405, corsHeaders);
    }

    const expectedSecret = (env.ADMIN_SECRET || '').trim();
    if (!expectedSecret) {
      return jsonResponse(
        { error: 'Worker misconfigured: ADMIN_SECRET secret is not set' },
        500,
        corsHeaders
      );
    }

    const providedSecret = (request.headers.get('X-Admin-Secret') || '').trim();
    if (!providedSecret || !timingSafeEqual(providedSecret, expectedSecret)) {
      return jsonResponse({ error: 'Unauthorized: invalid X-Admin-Secret' }, 401, corsHeaders);
    }

    let payload: IncomingPushRequest;
    try {
      const parsed = await request.json();
      if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
        return jsonResponse({ error: 'Invalid JSON body: expected object' }, 400, corsHeaders);
      }
      const rawObj = parsed as Record<string, unknown>;
      const nestedData =
        rawObj.data && typeof rawObj.data === 'object' && !Array.isArray(rawObj.data)
          ? (rawObj.data as Record<string, unknown>)
          : {};
      payload = { ...nestedData, ...rawObj } as IncomingPushRequest;
    } catch {
      return jsonResponse({ error: 'Malformed JSON request body' }, 400, corsHeaders);
    }

    const normalizedType = payload.type === 'overlay' ? 'overlay' : 'notification';
    const title = asCleanString(payload.title, 200).trim();
    const message = asCleanString(payload.message, 1500).trim();
    if (!title && !message) {
      return jsonResponse({ error: 'title or message is required' }, 400, corsHeaders);
    }

    const projectId = (env.FIREBASE_PROJECT_ID || 'kashishji').trim();

    try {
      const accessToken = await getGoogleAccessToken(env);

      // 1. Prefer FCM token supplied directly from Admin Panel state (0 Firestore reads)
      let fcmToken = asCleanString(payload.fcmToken || payload.token, 512).trim();
      const targetUserUid = asCleanString(payload.targetUserUid, 128).trim();

      // 2. Fallback: 1-document Firestore REST lookup if Admin state did not include a token
      if (!fcmToken && targetUserUid && /^[a-zA-Z0-9_-]{4,128}$/.test(targetUserUid)) {
        fcmToken = await fetchFirestoreStringField(
          projectId,
          accessToken,
          `users/${encodeURIComponent(targetUserUid)}`,
          'fcmToken'
        );
      }
      if (!fcmToken) {
        fcmToken = await fetchFirestoreStringField(
          projectId,
          accessToken,
          'settings/device_status',
          'fcmToken'
        );
      }

      if (!fcmToken) {
        return jsonResponse(
          { error: 'FCM token not registered on target device yet' },
          404,
          corsHeaders
        );
      }

      const docId =
        asCleanString(payload.overlayDocId || payload.docId || payload.id, 128).trim() ||
        `${normalizedType}_${Date.now()}`;
      const imageUrl = asCleanString(payload.imageUrl, 2048).trim();
      const soundUrl = asCleanString(payload.soundUrl || payload.sound, 2048).trim();
      const theme = asCleanString(payload.theme || payload.popupColor, 64).trim() || 'velvet-rose';
      const fontStyle = asCleanString(payload.fontStyle, 64).trim() || 'romantic-serif';
      const phoneNumber = asCleanString(payload.phoneNumber, 32).trim();
      const serializedButtons = serializeButtons(payload.buttonItems ?? payload.buttons);

      const scheduledNum =
        payload.scheduledFor !== null &&
        payload.scheduledFor !== undefined &&
        String(payload.scheduledFor).trim() !== ''
          ? Number(payload.scheduledFor)
          : NaN;
      const scheduledForStr =
        Number.isFinite(scheduledNum) && scheduledNum > 0 ? String(Math.floor(scheduledNum)) : '';

      const targetUserEmail = asCleanString(payload.targetUserEmail, 256).trim();
      const targetUser = asCleanString(payload.targetUser, 128).trim() || 'ALL';
      const targetUserName = asCleanString(payload.targetUserName, 128).trim();

      // Strictly data-only FCM HTTP v1 payload (every value MUST be a string)
      const fcmMessage = {
        message: {
          token: fcmToken,
          data: {
            type: normalizedType,
            id: docId,
            overlayDocId: docId,
            title: title || (normalizedType === 'overlay' ? 'Thinking of You 💖' : 'Message from Jay 💖'),
            message: message || 'Tap to open Kashishhh 💖',
            imageUrl,
            soundUrl,
            sound: soundUrl,
            theme,
            fontStyle,
            phoneNumber,
            buttonItems: serializedButtons,
            buttons: serializedButtons,
            buttonItemsJson: serializedButtons,
            buttonsJson: serializedButtons,
            targetUserUid,
            targetUserEmail,
            targetUser,
            targetUserName,
            scheduledFor: scheduledForStr,
          },
          android: {
            priority: 'HIGH',
            ttl: '3600s',
          },
          apns: {
            headers: {
              'apns-priority': '10',
              'apns-push-type': 'background',
            },
            payload: {
              aps: {
                'content-available': 1,
              },
            },
          },
        },
      };

      const fcmUrl = `https://fcm.googleapis.com/v1/projects/${encodeURIComponent(
        projectId
      )}/messages:send`;

      const fcmResp = await fetch(fcmUrl, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${accessToken}`,
        },
        body: JSON.stringify(fcmMessage),
      });

      const fcmText = await fcmResp.text();
      if (!fcmResp.ok) {
        let fcmDetail = fcmText;
        try {
          const parsedErr = JSON.parse(fcmText);
          fcmDetail = parsedErr?.error?.message || fcmText;
        } catch {
          // keep raw text
        }
        return jsonResponse(
          {
            success: false,
            error: `FCM rejected push (HTTP ${fcmResp.status}): ${fcmDetail}`,
            fcmStatus: fcmResp.status,
          },
          fcmResp.status >= 400 && fcmResp.status < 500 ? fcmResp.status : 502,
          corsHeaders
        );
      }

      let messageId = '';
      try {
        const parsedOk = JSON.parse(fcmText) as { name?: string };
        messageId = parsedOk.name || '';
      } catch {
        // ignore
      }

      return jsonResponse(
        {
          success: true,
          type: normalizedType,
          docId,
          messageId,
        },
        200,
        corsHeaders
      );
    } catch (error: unknown) {
      const errMsg = error instanceof Error ? error.message : 'Unexpected Worker error';
      return jsonResponse({ success: false, error: errMsg }, 500, corsHeaders);
    }
  },
};