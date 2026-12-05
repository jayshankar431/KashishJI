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

  const body = {
    type: payload.type,
    id: payload.id,
    overlayDocId: payload.overlayDocId || payload.id,
    title: payload.title,
    message: payload.message,
    imageUrl: payload.imageUrl || '',
    soundUrl: payload.soundUrl || '',
    theme: payload.theme || 'velvet-rose',
    fontStyle: payload.fontStyle || 'romantic-serif',
    phoneNumber: payload.phoneNumber || '',
    buttons: normalizedButtons,
    targetUser: payload.targetUser || 'ALL',
    targetUserName: payload.targetUserName || 'All Users',
    targetUserEmail: payload.targetUserEmail || '',
    targetUserUid: payload.targetUserUid || '',
    fcmToken: (payload.fcmToken || '').trim(),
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
      messageId: typeof parsed?.messageId === 'string' ? parsed.messageId : undefined,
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
