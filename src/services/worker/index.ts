import { cloudflareWorker } from '../../config';

export interface WorkerActionButton {
  label: string;
  action: string;
  payload?: string;
}

export interface WorkerPushPayload {
  type: 'notification' | 'overlay';
  id: string;
  overlayDocId?: string;
  title: string;
  message: string;
  imageUrl?: string;
  soundUrl?: string;
  theme?: string;
  fontStyle?: string;
  phoneNumber?: string;
  buttons?: WorkerActionButton[];
  targetUser?: string;
  targetUserName?: string;
  targetUserEmail?: string;
  targetUserUid?: string;
  fcmToken?: string;
  createdAt: number;
  scheduledFor?: number | null;
}

export interface WorkerPushResult {
  ok: boolean;
  status: number;
  messageId?: string;
  error?: string;
}

/**
 * Dispatches a flat JSON notification/overlay push request to the Cloudflare Worker `/send` endpoint.
 * Reuses any already-loaded FCM token from Admin Panel state (0 extra Firestore reads);
 * the Worker falls back to a 1-document Firestore REST lookup if `fcmToken` is empty.
 */
export async function sendPushViaWorker(payload: WorkerPushPayload): Promise<WorkerPushResult> {
  const baseUrl = (cloudflareWorker?.url || '').trim().replace(/\/+$/, '');
  const adminSecret = (cloudflareWorker?.adminSecret || '').trim();

  if (!baseUrl) {
    return {
      ok: false,
      status: 0,
      error: 'Cloudflare Worker URL is not configured.',
    };
  }

  const normalizedButtons = Array.isArray(payload.buttons)
    ? payload.buttons
        .filter((b) => b && b.label && b.label.trim().length > 0)
        .slice(0, 3)
        .map((b) => ({
          label: b.label.trim(),
          action: b.action || 'dismiss',
          payload: (b.payload || '').trim(),
        }))
    : [];

  const cleanToken = (payload.fcmToken || '').trim();
  const docId = (payload.overlayDocId || payload.id || '').trim();
  const serializedButtons = JSON.stringify(normalizedButtons);
  const scheduledForStr =
    payload.scheduledFor !== null &&
    payload.scheduledFor !== undefined &&
    Number.isFinite(Number(payload.scheduledFor)) &&
    Number(payload.scheduledFor) > 0
      ? String(Math.floor(Number(payload.scheduledFor)))
      : '';

  // Nested string-only `data` map required by the live Cloudflare Worker (`const { token, data } = await request.json()`)
  const fcmData: Record<string, string> = {
    type: payload.type,
    id: docId,
    overlayDocId: docId,
    title: payload.title || (payload.type === 'overlay' ? 'Thinking of You 💖' : 'Message from Jay 💖'),
    message: payload.message || 'Tap to open Kashishhh 💖',
    imageUrl: payload.imageUrl || '',
    soundUrl: payload.soundUrl || '',
    sound: payload.soundUrl || '',
    theme: payload.theme || 'velvet-rose',
    fontStyle: payload.fontStyle || 'romantic-serif',
    phoneNumber: payload.phoneNumber || '',
    buttonItems: serializedButtons,
    buttons: serializedButtons,
    buttonItemsJson: serializedButtons,
    buttonsJson: serializedButtons,
    targetUserUid: payload.targetUserUid || '',
    targetUserEmail: payload.targetUserEmail || '',
    targetUser: payload.targetUser || 'ALL',
    targetUserName: payload.targetUserName || 'All Users',
    scheduledFor: scheduledForStr,
  };

  const body = {
    token: cleanToken,
    fcmToken: cleanToken,
    data: fcmData,
    type: payload.type,
    id: docId,
    overlayDocId: docId,
    title: fcmData.title,
    message: fcmData.message,
    imageUrl: fcmData.imageUrl,
    soundUrl: fcmData.soundUrl,
    sound: fcmData.sound,
    theme: fcmData.theme,
    fontStyle: fcmData.fontStyle,
    phoneNumber: fcmData.phoneNumber,
    buttons: normalizedButtons,
    buttonItems: normalizedButtons,
    targetUser: payload.targetUser || 'ALL',
    targetUserName: payload.targetUserName || 'All Users',
    targetUserEmail: payload.targetUserEmail || '',
    targetUserUid: payload.targetUserUid || '',
    createdAt: payload.createdAt,
    scheduledFor: payload.scheduledFor ?? null,
  };

  try {
    const response = await fetch(`${baseUrl}/send`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Admin-Secret': adminSecret,
      },
      body: JSON.stringify(body),
    });

    const rawText = await response.text().catch(() => '');
    let parsed: Record<string, any> | null = null;
    try {
      parsed = rawText ? (JSON.parse(rawText) as Record<string, any>) : null;
    } catch {
      parsed = null;
    }

    if (!response.ok) {
      const detail =
        (parsed && typeof parsed.error === 'string' && parsed.error) ||
        (parsed && typeof parsed.error?.message === 'string' && parsed.error.message) ||
        rawText.slice(0, 180) ||
        response.statusText ||
        'Request rejected';
      return {
        ok: false,
        status: response.status,
        error: `HTTP ${response.status}: ${detail}`,
      };
    }

    return {
      ok: true,
      status: response.status,
      messageId:
        typeof parsed?.messageId === 'string'
          ? parsed.messageId
          : typeof parsed?.name === 'string'
          ? parsed.name
          : undefined,
    };
  } catch (workerErr: unknown) {
    const errMsg =
      workerErr instanceof Error ? workerErr.message : 'Network error reaching Cloudflare Worker';
    return {
      ok: false,
      status: 0,
      error: errMsg,
    };
  }
}
