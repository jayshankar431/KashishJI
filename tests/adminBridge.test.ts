import assert from 'node:assert/strict';
import test from 'node:test';

/**
 * Bi-Directional postMessage Bridge Integration Test
 *
 * Tests the real `src/androidBridge.ts` relay against a faithful simulation of:
 *  - Android WebView DOM (`window`, `location`, `history.pushState`/`replaceState`, `PopStateEvent`, `MessageEvent`)
 *  - `WebViewCompat.addWebMessageListener("KashishNativeBridge", ...)` + `JavaScriptReplyProxy`
 *  - `AndroidAppInterface` (`window.AndroidApp.postMessage`)
 *  - `MainActivity.kt` handler state machine (`OPEN_ADMIN_PANEL`, `ADMIN_PANEL_OPENED`, `CLOSE_ADMIN_PANEL`, `PING`, `REQUEST_NATIVE_STATE`)
 *
 * Ensures `ADMIN_PANEL_OPENED` and `CLOSE_ADMIN_PANEL` are reliably delivered and acknowledged
 * before and after WebView navigation state changes (`hashchange`, `popstate`, `history.pushState`).
 */

type Listener = (event: any) => void;

class MockEventTarget {
  private listeners = new Map<string, Set<Listener>>();

  addEventListener(type: string, cb: Listener) {
    if (!this.listeners.has(type)) this.listeners.set(type, new Set());
    this.listeners.get(type)!.add(cb);
  }

  removeEventListener(type: string, cb: Listener) {
    this.listeners.get(type)?.delete(cb);
  }

  dispatchEvent(event: any) {
    const set = this.listeners.get(event?.type);
    if (!set) return true;
    for (const cb of [...set]) {
      cb(event);
    }
    return true;
  }
}

function createSimulatedWebViewAndHost(options?: { useWebMessageListener?: boolean }) {
  const useWebMessageListener = options?.useWebMessageListener ?? true;
  const eventTarget = new MockEventTarget();
  const locationState = {
    origin: 'https://kashishji.web.app',
    pathname: '/',
    search: '',
    hash: '',
    get href() {
      return `${this.origin}${this.pathname}${this.search}${this.hash}`;
    },
  };

  let historyState: any = null;

  const nativeHostState = {
    isAdminWebViewOpen: false,
    isNativeMode: true,
    activeNativeTab: 'home',
    adminOpenedAckCount: 0,
    adminClosedAckCount: 0,
    receivedEvents: [] as Array<{ type: string; payload: Record<string, any>; requestId?: string }>,
    lastBridgeEvent: '',
    lastBridgeNavigationState: '',
  };

  const portListeners = new Set<Listener>();
  let portOnMessage: Listener | null = null;

  const postFromNative = (type: string, payload: Record<string, any>, requestId?: string) => {
    const envelope = JSON.stringify({
      source: 'kashish-android-native',
      type,
      requestId,
      timestamp: Date.now(),
      payload,
    });
    if (useWebMessageListener) {
      const msgEvt = { type: 'message', data: envelope };
      if (portListeners.size > 0) {
        portListeners.forEach((cb) => cb(msgEvt));
      } else if (portOnMessage) {
        portOnMessage(msgEvt);
      }
    } else {
      const parsed = JSON.parse(envelope);
      win.postMessage(parsed, locationState.origin);
    }
  };

  const handleNativeReceive = (rawJson: string) => {
    const msg = JSON.parse(rawJson);
    const type = String(msg.type || '');
    const requestId = msg.requestId as string | undefined;
    const payload = (msg.payload || {}) as Record<string, any>;
    const navState = String(payload.navigationState || '');
    nativeHostState.receivedEvents.push({ type, payload, requestId });
    nativeHostState.lastBridgeEvent = type;
    if (navState) nativeHostState.lastBridgeNavigationState = navState;

    if (type === 'PING') {
      postFromNative(
        'PONG',
        {
          ok: true,
          isAdminWebViewOpen: nativeHostState.isAdminWebViewOpen,
          isNativeMode: nativeHostState.isNativeMode,
          navigationState: navState,
        },
        requestId
      );
      return;
    }

    if (type === 'REQUEST_NATIVE_STATE' || type === 'ADMIN_PANEL_READY') {
      if (type === 'ADMIN_PANEL_READY') {
        nativeHostState.isAdminWebViewOpen = true;
        nativeHostState.isNativeMode = false;
      }
      postFromNative(
        'NATIVE_STATE',
        {
          isNativeApp: true,
          isAuthorizedAdmin: true,
          adminEmail: 'jayshankar431@gmail.com',
          appVersion: '3.2.100',
          appVersionCode: 2100,
          deviceName: 'Pixel Test',
          activeTheme: 'default',
          activeNativeTab: nativeHostState.activeNativeTab,
          isAdminWebViewOpen: nativeHostState.isAdminWebViewOpen,
          lastBridgeEvent: nativeHostState.lastBridgeEvent,
          adminOpenedAckCount: nativeHostState.adminOpenedAckCount,
          adminClosedAckCount: nativeHostState.adminClosedAckCount,
          bundledFrontend: true,
          hasAdminPanelBundle: true,
          audioCacheMb: 1.2,
          artCacheMb: 0.4,
          apiCacheMb: 0.2,
        },
        requestId
      );
      return;
    }

    if (type === 'ADMIN_PANEL_OPENED') {
      nativeHostState.isAdminWebViewOpen = true;
      nativeHostState.isNativeMode = false;
      nativeHostState.adminOpenedAckCount += 1;
      postFromNative(
        'NATIVE_STATE',
        {
          ok: true,
          ackEvent: 'ADMIN_PANEL_OPENED',
          isNativeApp: true,
          isAuthorizedAdmin: true,
          adminEmail: 'jayshankar431@gmail.com',
          appVersion: '3.2.100',
          appVersionCode: 2100,
          deviceName: 'Pixel Test',
          activeTheme: 'default',
          activeNativeTab: nativeHostState.activeNativeTab,
          isAdminWebViewOpen: true,
          lastBridgeEvent: 'ADMIN_PANEL_OPENED',
          adminOpenedAckCount: nativeHostState.adminOpenedAckCount,
          adminClosedAckCount: nativeHostState.adminClosedAckCount,
          navigationState: navState,
          bundledFrontend: true,
          hasAdminPanelBundle: true,
          audioCacheMb: 1.2,
          artCacheMb: 0.4,
          apiCacheMb: 0.2,
        },
        requestId
      );
      return;
    }

    if (type === 'CLOSE_ADMIN_PANEL' || type === 'RETURN_TO_NATIVE') {
      const dryRun = Boolean(payload.dryRun);
      nativeHostState.adminClosedAckCount += 1;
      if (!dryRun) {
        nativeHostState.isAdminWebViewOpen = false;
        nativeHostState.isNativeMode = true;
      }
      postFromNative(
        'ACTION_RESULT',
        {
          ok: true,
          ackEvent: 'CLOSE_ADMIN_PANEL',
          dryRun,
          isAdminWebViewOpen: nativeHostState.isAdminWebViewOpen,
          adminClosedAckCount: nativeHostState.adminClosedAckCount,
          navigationState: navState,
        },
        requestId
      );
    }
  };

  const updateUrlParts = (rawUrl: string) => {
    const u = new URL(rawUrl, locationState.origin);
    locationState.pathname = u.pathname;
    locationState.search = u.search;
    locationState.hash = u.hash;
  };

  const win: any = {
    isNativeApp: true,
    location: locationState,
    history: {
      get state() {
        return historyState;
      },
      pushState(state: any, _title: string, url?: string) {
        historyState = state;
        if (url) updateUrlParts(url);
      },
      replaceState(state: any, _title: string, url?: string) {
        historyState = state;
        if (url) updateUrlParts(url);
      },
    },
    addEventListener: eventTarget.addEventListener.bind(eventTarget),
    removeEventListener: eventTarget.removeEventListener.bind(eventTarget),
    dispatchEvent: eventTarget.dispatchEvent.bind(eventTarget),
    postMessage(data: any, _origin?: string) {
      queueMicrotask(() => {
        eventTarget.dispatchEvent({
          type: 'message',
          data,
          source: win,
        });
      });
    },
    AndroidApp: {
      isNativeApp: () => true,
      getAppVersion: () => '3.2.100',
      getAppVersionCode: () => 2100,
      getDeviceName: () => 'Pixel Test',
      hasBundledFrontend: () => true,
      postMessage: (rawJson: string) => handleNativeReceive(rawJson),
    },
  };

  if (useWebMessageListener) {
    win.KashishNativeBridge = {
      postMessage: (rawJson: string) => handleNativeReceive(rawJson),
      addEventListener: (_type: string, cb: Listener) => {
        portListeners.add(cb);
      },
      removeEventListener: (_type: string, cb: Listener) => {
        portListeners.delete(cb);
      },
      set onmessage(cb: Listener | null) {
        portOnMessage = cb;
      },
      get onmessage() {
        return portOnMessage;
      },
    };
  }

  return { win, nativeHostState, postFromNative, eventTarget, locationState };
}

function installGlobalBrowserShims(win: any) {
  (globalThis as any).window = win;
  (globalThis as any).document = { title: "Kashishhh's World" };
  (globalThis as any).Event = class ShimEvent {
    type: string;
    constructor(type: string) {
      this.type = type;
    }
  };
  (globalThis as any).PopStateEvent = class ShimPopStateEvent {
    type: string;
    state: any;
    constructor(type: string, init?: { state?: any }) {
      this.type = type;
      this.state = init?.state ?? null;
    }
  };
}

test('bi-directional postMessage bridge delivers ADMIN_PANEL_OPENED and CLOSE_ADMIN_PANEL across navigation state changes (WebMessageListener)', async () => {
  const { win, nativeHostState, postFromNative } = createSimulatedWebViewAndHost({
    useWebMessageListener: true,
  });
  installGlobalBrowserShims(win);

  const bridge = await import('../src/androidBridge');
  bridge.resetAndroidBridgeStateForTesting();
  bridge.ensureBridgeMessageRelay();

  const receivedFromNative: string[] = [];
  const unsub = bridge.subscribeAndroidBridgeMessages((msg) => {
    receivedFromNative.push(msg.type);
  });

  // 1. Native host sends OPEN_ADMIN_PANEL -> React WebView opens & emits ADMIN_PANEL_OPENED
  postFromNative('OPEN_ADMIN_PANEL', { isNativeApp: true, isAuthorizedAdmin: true, appVersion: '3.2.100' });
  await new Promise((r) => setTimeout(r, 20));
  assert.ok(receivedFromNative.includes('OPEN_ADMIN_PANEL'), 'WebView subscriber must receive OPEN_ADMIN_PANEL');

  // 2. Run full bi-directional diagnostic suite including SPA navigation state change
  let navigatedInsideAdmin = false;
  const report = await bridge.runAdminBridgeBiDirectionalTest({
    onNavigate: () => {
      navigatedInsideAdmin = true;
    },
  });

  assert.equal(navigatedInsideAdmin, true, 'Navigation callback should run');
  assert.equal(report.ok, true, `All steps should pass: ${JSON.stringify(report.steps)}`);
  assert.equal(report.transport, 'web-message-listener');
  assert.equal(report.steps.length, 6);
  for (const step of report.steps) {
    assert.equal(step.passed, true, `Step ${step.id} failed: ${step.detail}`);
  }

  // 3. Simulate a WebView navigation state change followed by a replaced KashishNativeBridge port + real CLOSE_ADMIN_PANEL
  win.history.pushState({ tab: 'rooms' }, '', '/#rooms');
  win.dispatchEvent(new (globalThis as any).Event('hashchange'));
  win.dispatchEvent(new (globalThis as any).PopStateEvent('popstate', { state: { tab: 'rooms' } }));

  const closeAck = await bridge.requestAndroidBridge('CLOSE_ADMIN_PANEL', {
    reason: 'navigation_away_from_admin',
    navigationState: '/#rooms',
  });
  assert.equal(closeAck.ok, true);
  assert.equal(closeAck.ackEvent, 'CLOSE_ADMIN_PANEL');
  assert.equal(nativeHostState.isAdminWebViewOpen, false);
  assert.equal(nativeHostState.isNativeMode, true);
  assert.equal(nativeHostState.lastBridgeNavigationState, '/#rooms');

  const openedCount = nativeHostState.receivedEvents.filter((e) => e.type === 'ADMIN_PANEL_OPENED').length;
  const closedCount = nativeHostState.receivedEvents.filter((e) => e.type === 'CLOSE_ADMIN_PANEL').length;
  assert.ok(openedCount >= 2, `Expected >=2 ADMIN_PANEL_OPENED events, got ${openedCount}`);
  assert.ok(closedCount >= 2, `Expected >=2 CLOSE_ADMIN_PANEL events, got ${closedCount}`);

  // 4. Native-initiated CLOSE_ADMIN_PANEL (switchToNativeMode) reaches WebView subscribers
  postFromNative('CLOSE_ADMIN_PANEL', { reason: 'native_switch' });
  await new Promise((r) => setTimeout(r, 20));
  assert.ok(receivedFromNative.includes('CLOSE_ADMIN_PANEL'), 'WebView must receive CLOSE_ADMIN_PANEL from native');

  unsub();
  bridge.resetAndroidBridgeStateForTesting();
});

test('bi-directional postMessage bridge falls back reliably to AndroidApp.postMessage after navigation state change', async () => {
  const { win, nativeHostState } = createSimulatedWebViewAndHost({
    useWebMessageListener: false,
  });
  installGlobalBrowserShims(win);

  const bridge = await import('../src/androidBridge');
  bridge.resetAndroidBridgeStateForTesting();
  bridge.ensureBridgeMessageRelay();

  // Navigate to #admin before testing fallback transport
  win.history.pushState({ tab: 'admin' }, '', '/#admin');
  win.dispatchEvent(new (globalThis as any).Event('hashchange'));

  const report = await bridge.runAdminBridgeBiDirectionalTest();
  assert.equal(report.ok, true, `Fallback bridge test should pass: ${JSON.stringify(report.steps)}`);
  assert.equal(report.transport, 'js-interface');
  assert.ok(nativeHostState.adminOpenedAckCount >= 2);
  assert.ok(nativeHostState.adminClosedAckCount >= 1);

  // Untrusted source messages must be ignored
  let untrustedSeen = false;
  const unsub = bridge.subscribeAndroidBridgeMessages(() => {
    untrustedSeen = true;
  });
  win.postMessage({ source: 'malicious-origin', type: 'OPEN_ADMIN_PANEL', payload: {} }, 'https://evil.example');
  await new Promise((r) => setTimeout(r, 15));
  assert.equal(untrustedSeen, false, 'Untrusted bridge message source must be ignored');

  unsub();
  bridge.resetAndroidBridgeStateForTesting();
});

test('bridge re-attaches KashishNativeBridge port when replaced during a navigation state change', async () => {
  const { win, nativeHostState } = createSimulatedWebViewAndHost({
    useWebMessageListener: true,
  });
  installGlobalBrowserShims(win);

  const bridge = await import('../src/androidBridge');
  bridge.resetAndroidBridgeStateForTesting();
  bridge.ensureBridgeMessageRelay();

  // Replace window.KashishNativeBridge with a fresh port instance after navigation
  const freshListeners = new Set<Listener>();
  win.KashishNativeBridge = {
    postMessage: (rawJson: string) => {
      const msg = JSON.parse(rawJson);
      nativeHostState.receivedEvents.push({
        type: msg.type,
        payload: msg.payload || {},
        requestId: msg.requestId,
      });
      const replyEnvelope = JSON.stringify({
        source: 'kashish-android-native',
        type: msg.type === 'CLOSE_ADMIN_PANEL' ? 'ACTION_RESULT' : 'NATIVE_STATE',
        requestId: msg.requestId,
        timestamp: Date.now(),
        payload: {
          ok: true,
          ackEvent: msg.type,
          isNativeApp: true,
          isAuthorizedAdmin: true,
          isAdminWebViewOpen: msg.type === 'ADMIN_PANEL_OPENED',
          appVersion: '3.2.100',
          navigationState: msg.payload?.navigationState || '',
        },
      });
      freshListeners.forEach((cb) => cb({ type: 'message', data: replyEnvelope }));
    },
    addEventListener: (_type: string, cb: Listener) => {
      freshListeners.add(cb);
    },
    removeEventListener: (_type: string, cb: Listener) => {
      freshListeners.delete(cb);
    },
  };

  win.history.pushState({ tab: 'admin' }, '', '/#admin?rebound=1');
  win.dispatchEvent(new (globalThis as any).Event('hashchange'));
  win.dispatchEvent(new (globalThis as any).PopStateEvent('popstate', { state: { tab: 'admin' } }));

  const openedAck = await bridge.requestAndroidBridge('ADMIN_PANEL_OPENED', {
    navigationState: '/#admin?rebound=1',
  });
  assert.equal(openedAck.ok, true);
  assert.equal(openedAck.ackEvent, 'ADMIN_PANEL_OPENED');

  const closedAck = await bridge.requestAndroidBridge('CLOSE_ADMIN_PANEL', {
    dryRun: true,
    navigationState: '/#admin?rebound=1',
  });
  assert.equal(closedAck.ok, true);
  assert.equal(closedAck.ackEvent, 'CLOSE_ADMIN_PANEL');

  bridge.resetAndroidBridgeStateForTesting();
});

