import { getFirestore, doc, getDoc } from 'firebase-admin/firestore';
import { initializeApp, cert } from 'firebase-admin/app';
import { getMessaging } from 'firebase-admin/messaging';

// Initialize Firebase Admin from environment variables
function initializeFirebaseAdmin(env: any) {
  const projectId = env.FIREBASE_PROJECT_ID || 'kashishji';
  const clientEmail = env.FIREBASE_CLIENT_EMAIL;
  const privateKey = env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, '\n');

  if (!clientEmail || !privateKey) {
    throw new Error('Missing FIREBASE_CLIENT_EMAIL or FIREBASE_PRIVATE_KEY environment variables');
  }

  const firebaseApp = initializeApp({
    credential: cert({
      projectId,
      clientEmail,
      privateKey,
    }),
  });

  return {
    db: getFirestore(firebaseApp),
    messaging: getMessaging(firebaseApp),
  };
}

interface SendPayload {
  type: 'notification' | 'overlay';
  title: string;
  message: string;
  imageUrl?: string;
  soundUrl?: string;
  buttons?: Array<{ label: string; action: string; payload?: string }>;
  targetUser?: string;
  targetUserName?: string;
  targetUserEmail?: string;
  targetUserUid?: string;
  createdAt: number;
  scheduledFor?: number;
  status?: string;
  seen?: boolean;
  dismissed?: boolean;
}

export default {
  async fetch(request: Request, env: any, ctx: any): Promise<Response> {
    // CORS headers
    const corsHeaders = {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'POST, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type, X-Admin-Secret',
    };

    if (request.method === 'OPTIONS') {
      return new Response(null, { headers: corsHeaders });
    }

    if (request.method !== 'POST') {
      return new Response('Method Not Allowed', { status: 405, headers: corsHeaders });
    }

    // Verify admin secret
    const adminSecret = request.headers.get('X-Admin-Secret');
    const expectedSecret = env.ADMIN_SECRET || 'Kashish@#742';

    if (adminSecret !== expectedSecret) {
      return new Response(JSON.stringify({ error: 'Unauthorized' }), {
        status: 401,
        headers: corsHeaders
      });
    }

    try {
      const payload = await request.json() as {
        type: 'notification' | 'overlay';
        title: string;
        message: string;
        imageUrl?: string;
        soundUrl?: string;
        buttons?: Array<{ label: string; action: string; payload?: string }>;
        targetUser?: string;
        targetUserName?: string;
        targetUserEmail?: string;
        targetUserUid?: string;
        createdAt: number;
        scheduledFor?: number;
        status?: string;
        seen?: boolean;
        dismissed?: boolean;
      };

      const { type, title, message, imageUrl, soundUrl, buttons, targetUserUid, scheduledFor, createdAt } = payload;

      // Initialize Firebase Admin from environment
      const { db, messaging } = initializeFirebaseAdmin(env);

      // Get FCM token from Firestore
      const deviceStatusDoc = await db.collection('settings').doc('device_status').get();
      if (!deviceStatusDoc.exists) {
        return new Response(JSON.stringify({ error: 'Device not registered' }), {
          status: 404,
          headers: { ...corsHeaders, 'Content-Type': 'application/json' }
        });
      }

      const deviceData = deviceStatusDoc.data();
      const fcmToken = deviceData?.fcmToken;

      if (!fcmToken) {
        return new Response(JSON.stringify({ error: 'FCM token not registered' }), {
          status: 404,
          headers: { ...corsHeaders, 'Content-Type': 'application/json' }
        });
      }

      // Transform Admin Panel payload to EXACT format expected by Android FCM service
      const docId = `overlay_${Date.now()}`;
      const scheduledFor = payload.scheduledFor || payload.createdAt || Date.now();

      // Build FCM message with EXACT field names expected by Android app
      const fcmPayload: any = {
        token: fcmToken,
        data: {
          type: 'overlay',
          id: `overlay_${Date.now()}`,
          overlayDocId: docId,
          title: payload.title || 'Thinking of You 💖',
          message: payload.message || 'Tap to open Kashishhh 💖',
          imageUrl: payload.imageUrl || '',
          soundUrl: payload.soundUrl || '',
          theme: 'velvet-rose',
          fontStyle: 'romantic-serif',
          phoneNumber: '9817905531',
          buttonItemsJson: JSON.stringify(payload.buttons || []),
          buttonsJson: JSON.stringify(payload.buttons || []),
          phoneNumber: '9817905531',
          targetUserUid: payload.targetUserUid || '',
          scheduledFor: scheduledFor,
        },
        android: {
          priority: 'high',
          ttl: 3600,
        },
        apns: {
          headers: {
            'apns-priority': '10',
            'apns-push-type': 'alert',
          },
        },
      };

      // Send FCM
      const response = await messaging.send(fcmPayload);
      console.log('FCM sent successfully:', response);

      return new Response(JSON.stringify({ success: true, messageId: response }), {
        status: 200,
        headers: { ...corsHeaders, 'Content-Type': 'application/json' }
      });

    } catch (error: any) {
      console.error('Worker error:', error);
      return new Response(JSON.stringify({ error: error.message }), {
        status: 500,
        headers: { ...corsHeaders, 'Content-Type': 'application/json' }
      });
    }
  },
};