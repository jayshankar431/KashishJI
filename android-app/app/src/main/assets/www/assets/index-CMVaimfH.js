const __vite__mapDeps=(i,m=__vite__mapDeps,d=(m.f||(m.f=["assets/AdminPanel-D50a9eqd.js","assets/rolldown-runtime-CuZPuSbt.js","assets/vendor-icons-DvDqPPWX.js","assets/vendor-firebase-zQSCo761.js","assets/vendor-motion-CzZNkbN0.js"])))=>i.map(i=>d[i]);
import { n as __toESM } from "./rolldown-runtime-CuZPuSbt.js";
import { n as require_react_dom, t as require_client } from "./vendor-react-C5sHkshM.js";
import { $ as Library, A as Quote, At as ChevronDown, B as Minimize2, Bt as require_react, Ct as Compass, D as Repeat, Dt as CircleCheck, E as RotateCcw, Et as CircleQuestionMark, F as Pause, G as Maximize2, I as PartyPopper, J as LogIn, K as Mail, L as Palette, Lt as ArrowUpLeft, M as Plus, Mt as Camera, N as Play, Nt as Calendar, O as Repeat1, Ot as ChevronUp, P as Phone, Pt as Cake, Q as ListMusic, R as Music, Rt as ArrowLeft, S as ShieldAlert, T as Search, Tt as CircleStop, U as MessageCircle, V as Mic, X as LockOpen, Y as Lock, Z as LoaderCircle, _ as SlidersVertical, _t as EyeOff, a as Volume2, b as Shuffle, bt as Download, ct as House, d as Trash2, dt as Gamepad2, et as LayoutGrid, f as Sun, ft as FolderPlus, gt as Eye, h as Smile, i as X, it as Info, j as Podcast, jt as Check, k as RefreshCw, kt as ChevronRight, l as Upload, lt as Heart, m as Sparkles, mt as Film, n as ZoomIn, nt as Layers, o as User, ot as Images, p as Star, pt as Flame, q as LogOut, r as Zap, rt as KeyRound, s as UserPlus, t as ZoomOut, u as Trophy, ut as Gift, v as SkipForward, vt as ExternalLink, w as Send, wt as Clock, x as ShieldCheck, xt as Disc3, y as SkipBack, yt as Droplets, z as Moon } from "./vendor-icons-DvDqPPWX.js";
import { C as serverTimestamp, D as getAuth, E as createUserWithEmailAndPassword, F as updateProfile, I as initializeApp, M as signInWithEmailAndPassword, N as signOut, O as onAuthStateChanged, S as initializeFirestore, T as GoogleAuthProvider, _ as collection, a as getDoc, b as getFirestore, c as onSnapshot, d as persistentMultipleTabManager, f as query, g as writeBatch, h as where, i as deleteDoc, j as sendPasswordResetEmail, k as onIdTokenChanged, l as orderBy, m as updateDoc, n as isSupported, o as getDocs, p as setDoc, r as addDoc, s as limit, t as getAnalytics, u as persistentLocalCache, w as setLogLevel, x as increment, y as doc } from "./vendor-firebase-zQSCo761.js";
import { n as AnimatePresence, r as require_jsx_runtime, t as motion } from "./vendor-motion-CzZNkbN0.js";
//#region \0vite/modulepreload-polyfill.js
(function polyfill() {
	const relList = document.createElement("link").relList;
	if (relList && relList.supports && relList.supports("modulepreload")) return;
	for (const link of document.querySelectorAll("link[rel=\"modulepreload\"]")) processPreload(link);
	new MutationObserver((mutations) => {
		for (const mutation of mutations) {
			if (mutation.type !== "childList") continue;
			for (const node of mutation.addedNodes) if (node.tagName === "LINK" && node.rel === "modulepreload") processPreload(node);
		}
	}).observe(document, {
		childList: true,
		subtree: true
	});
	function getFetchOpts(link) {
		const fetchOpts = {};
		if (link.integrity) fetchOpts.integrity = link.integrity;
		if (link.referrerPolicy) fetchOpts.referrerPolicy = link.referrerPolicy;
		if (link.crossOrigin === "use-credentials") fetchOpts.credentials = "include";
		else if (link.crossOrigin === "anonymous") fetchOpts.credentials = "omit";
		else fetchOpts.credentials = "same-origin";
		return fetchOpts;
	}
	function processPreload(link) {
		if (link.ep) return;
		link.ep = true;
		const fetchOpts = getFetchOpts(link);
		fetch(link.href, fetchOpts);
	}
})();
//#endregion
//#region src/firebase.ts
var import_react = /* @__PURE__ */ __toESM(require_react(), 1);
var import_client = require_client();
var firebaseConfig = {
	apiKey: "AIzaSyAKgj9SY8sz6ESJWKr1SnKhp9CmaB_ls3o",
	authDomain: "kashishji.firebaseapp.com",
	projectId: "kashishji",
	storageBucket: "kashishji.firebasestorage.app",
	messagingSenderId: "1054034943951",
	appId: "1:1054034943951:web:cc9657fde35cf3983efcba",
	measurementId: "G-K6QQ1PPXJF"
};
var ADMIN_EMAIL = "jayshankar431@gmail.com";
var app = initializeApp(firebaseConfig);
try {
	setLogLevel("silent");
} catch {}
typeof window !== "undefined" ? isSupported().then((yes) => yes ? getAnalytics(app) : null).catch(() => null) : Promise.resolve(null);
var auth = getAuth(app);
new GoogleAuthProvider();
var db = (() => {
	try {
		return initializeFirestore(app, {
			localCache: persistentLocalCache({ tabManager: persistentMultipleTabManager() }),
			experimentalAutoDetectLongPolling: true
		});
	} catch {
		try {
			return initializeFirestore(app, { experimentalAutoDetectLongPolling: true });
		} catch {
			return getFirestore(app);
		}
	}
})();
//#endregion
//#region src/androidBridge.ts
function isNativeApp() {
	if (typeof window === "undefined") return false;
	return window.isNativeApp === true || !!window.AndroidApp || typeof window.KashishNativeBridge?.postMessage === "function";
}
function getInstalledAppVersion() {
	try {
		if (typeof window !== "undefined" && window.AndroidApp?.getAppVersion) {
			const v = window.AndroidApp.getAppVersion();
			if (v && typeof v === "string" && v.trim()) return v.trim().replace(/^v/i, "");
		}
		if (typeof window !== "undefined" && window.__KASHISH_PERMISSIONS__?.appVersion) return String(window.__KASHISH_PERMISSIONS__.appVersion).trim().replace(/^v/i, "");
	} catch {}
	return "2.4.0";
}
function getInstalledAppVersionCode() {
	try {
		if (typeof window !== "undefined" && window.AndroidApp?.getAppVersionCode) {
			const c = window.AndroidApp.getAppVersionCode();
			if (typeof c === "number" && c > 0) return c;
			const parsed = parseInt(String(c), 10);
			if (!isNaN(parsed) && parsed > 0) return parsed;
		}
		if (typeof window !== "undefined" && window.__KASHISH_PERMISSIONS__?.appVersionCode) {
			const c = parseInt(String(window.__KASHISH_PERMISSIONS__.appVersionCode), 10);
			if (!isNaN(c) && c > 0) return c;
		}
	} catch {}
	return 5;
}
function isVersionOlder(installedVersion, requiredVersion, installedCode, requiredCode) {
	if (typeof installedCode === "number" && typeof requiredCode === "number" && installedCode > 0 && requiredCode > 0) {
		if (installedCode < requiredCode) return true;
		if (installedCode > requiredCode) return false;
	}
	const cleanA = (installedVersion || "").replace(/^v/i, "").split("+")[0].split("-")[0].trim();
	const cleanB = (requiredVersion || "").replace(/^v/i, "").split("+")[0].split("-")[0].trim();
	if (!cleanB) return false;
	if (!cleanA) return true;
	if (cleanA === cleanB) return false;
	const partsA = cleanA.split(".").map((n) => parseInt(n, 10) || 0);
	const partsB = cleanB.split(".").map((n) => parseInt(n, 10) || 0);
	const maxLen = Math.max(partsA.length, partsB.length);
	for (let i = 0; i < maxLen; i++) {
		const a = partsA[i] || 0;
		const b = partsB[i] || 0;
		if (a < b) return true;
		if (a > b) return false;
	}
	return false;
}
var lastDownloadClickTime = 0;
function openApkDownloadUrl(url, fileName) {
	const now = Date.now();
	if (now - lastDownloadClickTime < 2500) {
		console.warn("[androidBridge] openApkDownloadUrl debounced to prevent duplicate installer triggers");
		return false;
	}
	lastDownloadClickTime = now;
	triggerHaptic(45);
	let target = (url || cachedReleaseMeta?.apkUrl || "https://github.com/jayshankar431/KashishJI/releases/latest").trim();
	if ((target.includes("sivam1100-creator/Kashish-World") || target.endsWith("/releases/download/latest-apk/Kashishhh.apk")) && cachedReleaseMeta?.apkUrl) target = cachedReleaseMeta.apkUrl;
	else if (target.includes("sivam1100-creator/Kashish-World")) target = target.replace("sivam1100-creator/Kashish-World", "jayshankar431/KashishJI");
	logNativeActivity(`📲 Kashish tapped Download Update APK (${target})`, false, "apk_update_clicked");
	try {
		if (/\.apk(\?|$)/i.test(target) && typeof window !== "undefined" && typeof window.AndroidApp?.downloadAndInstallApk === "function") {
			const resolvedName = fileName || cachedReleaseMeta?.apkName || target.split("/").pop()?.split("?")[0] || "Kashishhh-update.apk";
			window.AndroidApp.downloadAndInstallApk(target, resolvedName);
			return true;
		}
		if (typeof window !== "undefined" && window.AndroidApp?.openExternalUrl) {
			window.AndroidApp.openExternalUrl(target);
			return true;
		}
	} catch {}
	if (typeof window !== "undefined") {
		window.location.href = target;
		return true;
	}
	return false;
}
var cachedReleaseMeta = null;
var lastReleaseFetchTime = 0;
var inFlightReleaseFetch = null;
var RELEASE_CACHE_TTL_MS = 45e3;
async function fetchLatestReleaseApkInfo(forceRefresh = false) {
	if (!forceRefresh && cachedReleaseMeta && Date.now() - lastReleaseFetchTime < RELEASE_CACHE_TTL_MS) return cachedReleaseMeta;
	if (inFlightReleaseFetch) return inFlightReleaseFetch;
	const buildVersionedApkUrl = (ver) => `https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh-v${ver}.apk`;
	inFlightReleaseFetch = (async () => {
		try {
			try {
				const ghRes = await fetch(`https://api.github.com/repos/jayshankar431/KashishJI/releases/tags/latest-apk?t=${Date.now()}`, { cache: "no-store" });
				if (ghRes.ok) {
					const ghData = await ghRes.json();
					const assets = Array.isArray(ghData?.assets) ? ghData.assets : [];
					const kashishAsset = assets.find((a) => typeof a?.name === "string" && a.name.toLowerCase().startsWith("kashishhh") && a.name.toLowerCase().endsWith(".apk")) || assets.find((a) => typeof a?.name === "string" && a.name.toLowerCase().endsWith(".apk")) || assets[0];
					const title = `${kashishAsset?.name || ""} ${ghData?.name || ""} ${ghData?.tag_name || ""} ${ghData?.body || ""}`;
					const verMatch = title.match(/v?(\d+\.\d+(\.\d+)?)/i);
					const codeMatch = title.match(/versionCode[:\s]+(\d+)/i);
					if (verMatch && verMatch[1]) {
						const cleanVer = verMatch[1].replace(/^v/i, "").trim();
						const apkName = kashishAsset?.name || `Kashishhh-v${cleanVer}.apk`;
						const info = {
							version: cleanVer,
							versionCode: codeMatch && codeMatch[1] ? parseInt(codeMatch[1], 10) : void 0,
							apkName,
							apkUrl: kashishAsset?.browser_download_url || buildVersionedApkUrl(cleanVer),
							releasedAt: ghData?.published_at || ghData?.created_at,
							source: "github-release"
						};
						cachedReleaseMeta = info;
						lastReleaseFetchTime = Date.now();
						try {
							if (typeof window !== "undefined") window.localStorage.setItem("kashish_latest_apk_cache", JSON.stringify(info));
						} catch {}
						return info;
					}
				}
			} catch {}
			try {
				const localRes = await fetch(`/latest-apk.json?t=${Date.now()}`, { cache: "no-store" });
				if (localRes.ok) {
					const localData = await localRes.json();
					if (localData && typeof localData.version === "string") {
						const cleanVer = localData.version.replace(/^v/i, "").trim();
						const apkName = localData.apkName || `Kashishhh-v${cleanVer}.apk`;
						const info = {
							version: cleanVer,
							versionCode: typeof localData.versionCode === "number" ? localData.versionCode : parseInt(String(localData.versionCode), 10) || void 0,
							apkName,
							apkUrl: localData.apkUrl || buildVersionedApkUrl(cleanVer),
							releasedAt: localData.releasedAt,
							source: "latest-apk-json"
						};
						cachedReleaseMeta = info;
						lastReleaseFetchTime = Date.now();
						try {
							if (typeof window !== "undefined") window.localStorage.setItem("kashish_latest_apk_cache", JSON.stringify(info));
						} catch {}
						return info;
					}
				}
			} catch {}
			try {
				if (typeof window !== "undefined") {
					const saved = window.localStorage.getItem("kashish_latest_apk_cache");
					if (saved) {
						const parsed = JSON.parse(saved);
						if (parsed && parsed.version) return {
							...parsed,
							source: "localStorage"
						};
					}
				}
			} catch {}
			return cachedReleaseMeta;
		} finally {
			inFlightReleaseFetch = null;
		}
	})();
	return inFlightReleaseFetch;
}
function triggerHaptic(ms = 40) {
	try {
		if (typeof window !== "undefined" && window.AndroidApp?.vibrate) {
			window.AndroidApp.vibrate(ms);
			return;
		}
		if (typeof navigator !== "undefined" && typeof navigator.vibrate === "function") navigator.vibrate(ms);
	} catch {}
}
function showNativeToast(_message) {
	if (typeof document !== "undefined") {
		const existing = document.getElementById("kashish-web-toast");
		if (existing) existing.remove();
	}
}
function requestNativePermissions(types) {
	try {
		if (typeof window === "undefined" || !window.AndroidApp) return;
		const permsObj = window.__KASHISH_PERMISSIONS__ || {};
		const filtered = types.filter((t) => {
			const upper = t.toUpperCase();
			if (upper.includes("CAMERA")) {
				if (window.AndroidApp?.hasCameraPermission?.() === true || permsObj.camera === true) return false;
			}
			if (upper.includes("MIC") || upper.includes("AUDIO")) {
				if (window.AndroidApp?.hasMicrophonePermission?.() === true || permsObj.microphone === true) return false;
			}
			if (upper.includes("CONTACT")) {
				if (window.AndroidApp?.hasContactsPermission?.() === true || permsObj.contacts === true) return false;
			}
			return true;
		});
		if (filtered.length > 0 && window.AndroidApp.requestPermissions) window.AndroidApp.requestPermissions(filtered);
	} catch {}
}
function getFriendlyDeviceName() {
	if (typeof window === "undefined") return "Web Browser";
	const cacheKey = "kashish_device_name";
	try {
		const nativeName = window.AndroidApp?.getDeviceName?.()?.trim();
		if (nativeName) {
			try {
				window.localStorage.setItem(cacheKey, nativeName);
			} catch {}
			return nativeName;
		}
		const permName = String(window.__KASHISH_PERMISSIONS__?.deviceModel || "").trim();
		if (permName) {
			try {
				window.localStorage.setItem(cacheKey, permName);
			} catch {}
			return permName;
		}
		const cached = window.localStorage.getItem(cacheKey)?.trim();
		if (cached) return cached;
	} catch {}
	try {
		const ua = navigator.userAgent || "";
		if (/iphone/i.test(ua)) return "iPhone";
		if (/ipad/i.test(ua)) return "iPad";
		if (/android/i.test(ua)) {
			const m = ua.match(/Android[^;)]+;\s*([^;)]+?)(?:\s+Build\/|[;)])/i);
			if (m && m[1]) return m[1].trim();
			return "Android Device";
		}
		if (/windows/i.test(ua)) return "Windows PC";
		if (/macintosh|mac os/i.test(ua)) return "Mac";
	} catch {}
	return "Web Browser";
}
function getOrCreateDeviceId() {
	if (typeof window === "undefined") return "UNKNOWN-DEV";
	const storageKey = "kashish_device_id";
	try {
		const existing = window.localStorage.getItem(storageKey);
		if (existing) return existing;
	} catch {}
	const newId = `DEV-${Math.random().toString(36).substring(2, 8).toUpperCase()}`;
	try {
		window.localStorage.setItem(storageKey, newId);
	} catch {}
	return newId;
}
async function sendTelegramVoice(_blob, _caption) {
	return { ok: true };
}
function inferActivityType(desc) {
	const lower = desc.toLowerCase();
	if (lower.includes("opened") && lower.includes("world")) return "app_opened";
	if (lower.includes("moved to") || lower.includes("section")) return "section_visited";
	if (lower.includes("photo") || lower.includes("video") || lower.includes("gallery") || lower.includes("pic")) return "media_viewed";
	if (lower.includes("game") || lower.includes("quiz")) return "game_played";
	if (lower.includes("hug")) return "hug_sent";
	if (lower.includes("call")) return "call_tapped";
	if (lower.includes("voice")) return "voice_note";
	if (lower.includes("letter") || lower.includes("envelope")) return "letter_opened";
	return "general";
}
async function logNativeActivity(activityDescription, _fullDetails = false, explicitType) {
	try {
		if (typeof window !== "undefined" && window.AndroidApp?.logActivity) window.AndroidApp.logActivity(activityDescription);
	} catch {}
	try {
		const cleanText = activityDescription.replace(/<[^>]*>?/gm, "");
		const eventType = explicitType || inferActivityType(cleanText);
		const nowIso = (/* @__PURE__ */ new Date()).toISOString();
		await addDoc(collection(db, "activity"), {
			description: cleanText,
			rawHtml: activityDescription,
			type: eventType,
			timestamp: Date.now(),
			dateIso: nowIso,
			dateDay: nowIso.slice(0, 10),
			userEmail: auth.currentUser?.email || "guest",
			deviceId: getOrCreateDeviceId(),
			deviceName: getFriendlyDeviceName()
		});
	} catch {}
}
async function incrementStat(statName) {
	try {
		if (typeof window !== "undefined" && window.localStorage) {
			const raw = window.localStorage.getItem("kashish_local_stats");
			const parsed = raw ? JSON.parse(raw) : {};
			parsed[statName] = (parsed[statName] || 0) + 1;
			window.localStorage.setItem("kashish_local_stats", JSON.stringify(parsed));
		}
	} catch {}
	try {
		const updates = {
			[statName]: increment(1),
			lastUpdatedAt: Date.now(),
			lastUpdatedIso: (/* @__PURE__ */ new Date()).toISOString()
		};
		if (statName === "app_opens" || statName === "unlocks") {
			updates.lastOpenedAt = Date.now();
			updates.lastOpenedIso = (/* @__PURE__ */ new Date()).toISOString();
		}
		if (statName.startsWith("visit_")) updates.lastActiveScreen = statName.replace("visit_", "");
		await setDoc(doc(db, "settings", "stats"), updates, { merge: true });
		if (statName === "hugs") await addDoc(collection(db, "inbox"), {
			type: "hug",
			caption: "Sent a warm hug!",
			mediaUrl: "",
			createdAt: Date.now(),
			dateIso: (/* @__PURE__ */ new Date()).toISOString(),
			read: false,
			senderEmail: auth.currentUser?.email || "kashish",
			senderUid: auth.currentUser?.uid || ""
		});
	} catch {}
}
async function trackSectionVisit(sectionId) {
	await incrementStat(`visit_${sectionId}`);
}
async function compressImageForFirestore(dataUrl, maxDimension = 880, quality = .72) {
	return new Promise((resolve) => {
		if (!dataUrl || !dataUrl.startsWith("data:image/")) {
			resolve(dataUrl);
			return;
		}
		const img = new Image();
		img.crossOrigin = "anonymous";
		img.onload = () => {
			let width = img.width;
			let height = img.height;
			if (width > maxDimension || height > maxDimension) {
				if (width > height) {
					height = Math.round(height * maxDimension / width);
					width = maxDimension;
				} else {
					width = Math.round(width * maxDimension / height);
					height = maxDimension;
				}
			}
			const canvas = document.createElement("canvas");
			canvas.width = width;
			canvas.height = height;
			const ctx = canvas.getContext("2d");
			if (!ctx) {
				resolve(dataUrl);
				return;
			}
			ctx.drawImage(img, 0, 0, width, height);
			let compressed = canvas.toDataURL("image/jpeg", quality);
			if (compressed.length > 65e4) compressed = canvas.toDataURL("image/jpeg", .52);
			resolve(compressed);
		};
		img.onerror = () => resolve(dataUrl);
		img.src = dataUrl;
	});
}
function blobToDataUrl(blob) {
	return new Promise((resolve, reject) => {
		const r = new FileReader();
		r.onerror = () => reject(/* @__PURE__ */ new Error("Failed to read media file."));
		r.onloadend = () => resolve(r.result);
		r.readAsDataURL(blob);
	});
}
function dataUrlToBlob(dataUrl) {
	const parts = dataUrl.split(",");
	const cleanMime = (parts[0].match(/:(.*?);/)?.[1] || "image/jpeg").split(";")[0].trim() || "application/octet-stream";
	const bstr = atob(parts[1] || "");
	let n = bstr.length;
	const u8arr = new Uint8Array(n);
	while (n--) u8arr[n] = bstr.charCodeAt(n);
	return new Blob([u8arr], { type: cleanMime });
}
var resolvedChunkCache = /* @__PURE__ */ new Map();
/**
* Resolves a media URL.
* - If it is a `firestore-chunked://<chunkGroupId>` reference, fetches and reassembles chunks into a Blob URL.
* - If it is a `data:audio/...` base64 URL (which may include `;codecs=opus`), converts it to a clean Blob URL
*   so all desktop and mobile `<audio>` elements can play and seek it reliably.
*/
async function resolveFirestoreMediaUrl(url) {
	if (!url) return "";
	if (resolvedChunkCache.has(url)) return resolvedChunkCache.get(url);
	if (url.startsWith("data:audio/") || url.startsWith("data:video/")) try {
		const blob = dataUrlToBlob(url);
		const blobUrl = URL.createObjectURL(blob);
		resolvedChunkCache.set(url, blobUrl);
		return blobUrl;
	} catch {
		return url;
	}
	if (!url.startsWith("firestore-chunked://")) return url;
	const chunkGroupId = url.replace("firestore-chunked://", "").trim();
	try {
		const q = query(collection(db, "media"), where("chunkGroupId", "==", chunkGroupId));
		const snap = await getDocs(q);
		const chunks = [];
		snap.forEach((d) => {
			const data = d.data();
			if (data.isChunk && typeof data.chunkData === "string") chunks.push({
				chunkIndex: typeof data.chunkIndex === "number" ? data.chunkIndex : 0,
				chunkData: data.chunkData
			});
		});
		if (chunks.length === 0) return "";
		chunks.sort((a, b) => a.chunkIndex - b.chunkIndex);
		const blob = dataUrlToBlob(chunks.map((c) => c.chunkData).join(""));
		const blobUrl = URL.createObjectURL(blob);
		resolvedChunkCache.set(url, blobUrl);
		return blobUrl;
	} catch {
		return "";
	}
}
var PLACEHOLDER_PRESET = "Unsigned Upload Preset Name";
/**
* Reads the active Cloudinary configuration synced from Firestore `settings/config`
* (stored in localStorage `kashish_site_overrides` by SiteContentProvider) or env vars.
* Defaults `cloudName` to 'dsfcu9y1h' (the project's existing Cloudinary account).
* API secrets are NEVER stored or read on the client.
*/
function getCloudinaryRuntimeConfig() {
	let cloudName = "dsfcu9y1h".trim();
	let uploadPreset = "".trim();
	let apiKey = "".trim();
	let galleryFolder = "kashish-memories";
	try {
		if (typeof window !== "undefined" && window.localStorage) {
			const raw = window.localStorage.getItem("kashish_site_overrides");
			if (raw) {
				const parsed = JSON.parse(raw);
				if (parsed.cloudinaryCloudName && String(parsed.cloudinaryCloudName).trim()) cloudName = String(parsed.cloudinaryCloudName).trim();
				if (parsed.cloudinaryUploadPreset && String(parsed.cloudinaryUploadPreset).trim()) uploadPreset = String(parsed.cloudinaryUploadPreset).trim();
				if (parsed.cloudinaryApiKey && String(parsed.cloudinaryApiKey).trim()) apiKey = String(parsed.cloudinaryApiKey).trim();
				if (parsed.cloudinaryGalleryFolder && String(parsed.cloudinaryGalleryFolder).trim()) galleryFolder = String(parsed.cloudinaryGalleryFolder).trim();
			}
		}
	} catch {}
	if (uploadPreset === PLACEHOLDER_PRESET) uploadPreset = "";
	return {
		cloudName,
		uploadPreset,
		apiKey,
		galleryFolder
	};
}
function cleanCloudinaryCaption(publicId, customCaption, displayName) {
	if (customCaption && customCaption.trim()) return customCaption.trim();
	const readable = (displayName || publicId.split("/").pop() || "Memory of Kashish").trim().replace(/\.[a-zA-Z0-9]+$/, "").replace(/_[a-z0-9]{6}$/i, "").replace(/[-_]+/g, " ").trim();
	if (!readable || /^(img|dsc|vid|pxl|whatsapp|screenshot|photo|image|upload|test)\b/i.test(readable) || /^\d+$/.test(readable)) return "Sweet memory of Kashish 💖";
	return readable;
}
/**
* Fetches all photos & videos from the configured Cloudinary folder (default `memories_of_kashish`)
* using:
* 1) Server middleware `/api/cloudinary-folder`
* 2) Native Android APK bridge `window.AndroidApp.fetchCloudinaryFolder` (zero CORS in APK)
* 3) Public Cloudinary client-side list endpoint `res.cloudinary.com/{cloudName}/image/list/{folder}.json`
* And syncs any newly added or deleted folder items into the Firestore `media` collection so
* every device (Web, PWA, and APK) sees them in "Memories of Kashish" automatically.
*/
async function syncCloudinaryFolderToGallery(overrideFolder, overrideConfig) {
	const runtimeCfg = getCloudinaryRuntimeConfig();
	const cloudName = (overrideConfig?.cloudName ?? runtimeCfg.cloudName).trim();
	const cleanFolder = (overrideFolder ?? overrideConfig?.galleryFolder ?? runtimeCfg.galleryFolder ?? "kashish-memories").trim().replace(/^\/+|\/+$/g, "") || "kashish-memories";
	if (!cloudName) return {
		items: [],
		folder: cleanFolder,
		syncedToFirestore: 0
	};
	let rawResources = [];
	try {
		const params = new URLSearchParams({
			cloudName,
			folder: cleanFolder
		});
		const resp = await fetch(`/api/cloudinary-folder?${params.toString()}`, { cache: "no-store" });
		if (resp.ok) {
			const data = await resp.json();
			if (Array.isArray(data?.resources) && data.resources.length > 0) rawResources = data.resources;
		}
	} catch {}
	if (rawResources.length === 0 && typeof window !== "undefined" && (typeof window.AndroidApp?.fetchCloudinaryFolderAsync === "function" || typeof window.AndroidApp?.fetchCloudinaryFolder === "function")) try {
		const rawJson = typeof window.AndroidApp?.fetchCloudinaryFolderAsync === "function" ? await callNativeAsyncRaw((reqId) => window.AndroidApp.fetchCloudinaryFolderAsync(reqId, cloudName, cleanFolder), void 0, 8e3) : window.AndroidApp.fetchCloudinaryFolder(cloudName, cleanFolder);
		if (rawJson) {
			const parsed = JSON.parse(rawJson);
			rawResources = (Array.isArray(parsed?.resources) ? parsed.resources : []).map((r) => {
				const publicId = String(r?.public_id || "").trim();
				if (!publicId) return null;
				const resType = r?.resource_type === "video" ? "video" : "image";
				const format = String(r?.format || (resType === "video" ? "mp4" : "jpg")).trim();
				const version = r?.version ? `v${r.version}/` : "";
				const url = r?.secure_url || `https://res.cloudinary.com/${encodeURIComponent(cloudName)}/${resType}/upload/${version}${publicId}.${format}`;
				const customCaption = r?.context?.custom?.caption || r?.context?.custom?.alt || r?.context?.caption || "";
				const createdAt = r?.created_at ? new Date(r.created_at).getTime() || Date.now() : Date.now();
				return {
					publicId,
					url,
					resourceType: resType,
					caption: cleanCloudinaryCaption(publicId, customCaption, r?.display_name || r?.filename),
					createdAt
				};
			}).filter(Boolean);
		}
	} catch {}
	if (rawResources.length === 0) try {
		const pubResp = await fetch(`https://res.cloudinary.com/${encodeURIComponent(cloudName)}/image/list/${encodeURIComponent(cleanFolder)}.json`, { cache: "no-store" });
		if (pubResp.ok) {
			const pubData = await pubResp.json();
			rawResources = (Array.isArray(pubData?.resources) ? pubData.resources : []).map((r) => {
				const publicId = String(r?.public_id || "").trim();
				if (!publicId) return null;
				const resType = r?.resource_type === "video" ? "video" : "image";
				const format = String(r?.format || "jpg").trim();
				const version = r?.version ? `v${r.version}/` : "";
				const url = `https://res.cloudinary.com/${encodeURIComponent(cloudName)}/${resType}/upload/${version}${publicId}.${format}`;
				const customCaption = r?.context?.custom?.caption || r?.context?.custom?.alt || "";
				const createdAt = r?.created_at ? new Date(r.created_at).getTime() || Date.now() : Date.now();
				return {
					publicId,
					url,
					resourceType: resType,
					caption: cleanCloudinaryCaption(publicId, customCaption),
					createdAt
				};
			}).filter(Boolean);
		}
	} catch {}
	const items = rawResources.map((r) => ({
		id: `cld-${r.publicId.replace(/[^a-zA-Z0-9_-]/g, "_")}`,
		url: r.url,
		storagePath: `cloudinary:${r.publicId}`,
		cloudinaryPublicId: r.publicId,
		resourceType: r.resourceType,
		caption: r.caption,
		timestamp: r.createdAt,
		likes: 1,
		isCurated: true,
		type: "curated"
	}));
	let syncedToFirestore = 0;
	if (items.length > 0) {
		try {
			if (typeof window !== "undefined" && window.localStorage) window.localStorage.setItem(`kashish_cloudinary_folder_cache_${cleanFolder}`, JSON.stringify(items));
		} catch {}
		try {
			const snap = await getDocs(query(collection(db, "media"), where("category", "==", "Gallery")));
			const existingByPublicId = /* @__PURE__ */ new Map();
			const existingFolderDocs = /* @__PURE__ */ new Map();
			snap.forEach((docSnap) => {
				const d = docSnap.data();
				const pid = d.cloudinaryPublicId || (typeof d.storagePath === "string" && d.storagePath.startsWith("cloudinary:") ? d.storagePath.replace(/^cloudinary:/, "") : "");
				if (pid) {
					existingByPublicId.set(pid, docSnap.id);
					if (d.cloudinaryFolder === cleanFolder) existingFolderDocs.set(pid, docSnap.id);
				}
			});
			const currentPublicIds = new Set(items.map((it) => it.cloudinaryPublicId));
			for (const item of items) if (!existingByPublicId.has(item.cloudinaryPublicId)) {
				await addDoc(collection(db, "media"), {
					name: item.caption,
					caption: item.caption,
					url: item.url,
					storagePath: item.storagePath,
					cloudinaryPublicId: item.cloudinaryPublicId,
					cloudinaryFolder: cleanFolder,
					type: item.resourceType,
					category: "Gallery",
					uploadedBy: "admin",
					views: 0,
					likes: 1,
					createdAt: item.timestamp || Date.now(),
					dateIso: new Date(item.timestamp || Date.now()).toISOString()
				});
				syncedToFirestore++;
			}
			for (const [oldPid, docId] of existingFolderDocs.entries()) if (!currentPublicIds.has(oldPid)) await deleteDoc(doc(db, "media", docId)).catch(() => {});
		} catch {}
	} else try {
		if (typeof window !== "undefined" && window.localStorage) {
			const saved = window.localStorage.getItem(`kashish_cloudinary_folder_cache_${cleanFolder}`);
			if (saved) {
				const parsed = JSON.parse(saved);
				if (Array.isArray(parsed)) return {
					items: parsed,
					folder: cleanFolder,
					syncedToFirestore: 0
				};
			}
		}
	} catch {}
	return {
		items,
		folder: cleanFolder,
		syncedToFirestore
	};
}
/**
* Extracts Cloudinary `public_id` and `resource_type` ('image' | 'video') from either
* `storagePath` (e.g. `cloudinary:kashish_app/media/xyz`) or a `res.cloudinary.com` URL.
*/
function extractCloudinaryPublicId(storagePath, url, typeHint) {
	let resourceType = typeHint === "video" || typeHint === "voice" || typeHint === "audio" ? "video" : "image";
	if (url && url.includes("res.cloudinary.com")) {
		if (url.includes("/video/upload/")) resourceType = "video";
		else if (url.includes("/image/upload/")) resourceType = "image";
	}
	if (storagePath && storagePath.startsWith("cloudinary:")) {
		const publicId = storagePath.replace(/^cloudinary:/, "").trim();
		if (publicId) return {
			publicId,
			resourceType
		};
	}
	if (url && url.includes("res.cloudinary.com")) {
		const match = url.match(/\/(?:image|video|raw)\/upload\/(?:v\d+\/)?(.+?)(?:\.[a-zA-Z0-9]+)?(?:\?.*)?$/);
		if (match && match[1]) return {
			publicId: match[1],
			resourceType
		};
	}
	return null;
}
/**
* Permanently deletes a file from Cloudinary using the Admin's API Key & API Secret
* via Cloudinary's `/v1_1/{cloudName}/{resourceType}/destroy` endpoint.
*/
async function deleteFromCloudinaryDirect(storagePath, url, typeHint) {
	const extracted = extractCloudinaryPublicId(storagePath, url, typeHint);
	if (!extracted) return { deleted: false };
	const { cloudName } = getCloudinaryRuntimeConfig();
	if (!cloudName) return {
		deleted: false,
		message: "Cloudinary cloud name not configured (deleted from App only)."
	};
	try {
		const resp = await fetch("/api/cloudinary-delete", {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify({
				cloudName,
				publicId: extracted.publicId,
				resourceType: extracted.resourceType
			})
		});
		if (!resp.ok) return {
			deleted: false,
			message: "Deleted from App (server-side Cloudinary delete endpoint not configured)."
		};
		const res = await resp.json();
		if (res?.deleted) return {
			deleted: true,
			message: "Deleted from App & Cloudinary storage!"
		};
		return {
			deleted: false,
			message: res?.message || "Cloudinary delete skipped"
		};
	} catch (err) {
		return {
			deleted: false,
			message: err?.message
		};
	}
}
/**
* Deletes any chunk documents stored in Firestore `media` for a given `firestore-chunked://` URL,
* AND if the media is hosted on Cloudinary, permanently deletes it from Cloudinary storage too!
*/
async function deleteFirestoreMediaChunks(urlOrGroupId, mediaUrl, typeHint) {
	let cloudResult = { deleted: false };
	if (urlOrGroupId && urlOrGroupId.startsWith("cloudinary:") || mediaUrl && mediaUrl.includes("res.cloudinary.com") || urlOrGroupId && urlOrGroupId.includes("res.cloudinary.com")) cloudResult = await deleteFromCloudinaryDirect(urlOrGroupId, mediaUrl || urlOrGroupId, typeHint);
	if (!urlOrGroupId) return {
		cloudinaryDeleted: cloudResult.deleted,
		cloudinaryMessage: cloudResult.message
	};
	const chunkGroupId = urlOrGroupId.startsWith("firestore-chunked://") ? urlOrGroupId.replace("firestore-chunked://", "").trim() : urlOrGroupId;
	if (!chunkGroupId || chunkGroupId.startsWith("http") || chunkGroupId.startsWith("data:") || chunkGroupId.startsWith("cloudinary:")) return {
		cloudinaryDeleted: cloudResult.deleted,
		cloudinaryMessage: cloudResult.message
	};
	try {
		const q = query(collection(db, "media"), where("chunkGroupId", "==", chunkGroupId));
		const snap = await getDocs(q);
		const promises = [];
		snap.forEach((d) => {
			if (d.data().isChunk) promises.push(deleteDoc(doc(db, "media", d.id)));
		});
		await Promise.allSettled(promises);
	} catch {}
	return {
		cloudinaryDeleted: cloudResult.deleted,
		cloudinaryMessage: cloudResult.message
	};
}
/**
* Uploads any Image, Video, Audio, or Voice Note directly to Cloudinary Free Tier
* using an unsigned upload preset with real-time XHR progress tracking.
*/
function uploadToCloudinaryDirect(fileOrBlob, folder, customFileName, onProgress, explicitConfig) {
	const runtimeCfg = getCloudinaryRuntimeConfig();
	const cloudName = (explicitConfig?.cloudName ?? runtimeCfg.cloudName).trim();
	const uploadPreset = (explicitConfig?.uploadPreset ?? runtimeCfg.uploadPreset).trim();
	const galleryFolder = (explicitConfig?.galleryFolder ?? runtimeCfg.galleryFolder ?? "memories_of_kashish").trim();
	return new Promise((resolve, reject) => {
		if (!cloudName || !uploadPreset) {
			reject(/* @__PURE__ */ new Error("Cloudinary Cloud Name or Unsigned Upload Preset is missing."));
			return;
		}
		const endpoint = `https://api.cloudinary.com/v1_1/${encodeURIComponent(cloudName)}/auto/upload`;
		const formData = new FormData();
		const fileName = customFileName || (fileOrBlob instanceof File ? fileOrBlob.name : `upload_${Date.now()}`);
		const targetCloudinaryFolder = folder === "media" || folder === "memories" ? galleryFolder : `kashish_app/${folder}`;
		formData.append("file", fileOrBlob, fileName);
		formData.append("upload_preset", uploadPreset);
		formData.append("folder", targetCloudinaryFolder);
		formData.append("tags", targetCloudinaryFolder);
		const xhr = new XMLHttpRequest();
		xhr.open("POST", endpoint, true);
		xhr.timeout = 2e4;
		xhr.upload.onprogress = (event) => {
			if (event.lengthComputable && onProgress) onProgress(Math.min(98, Math.max(5, Math.round(event.loaded / event.total * 95))));
		};
		xhr.onload = () => {
			if (xhr.status >= 200 && xhr.status < 300) try {
				const res = JSON.parse(xhr.responseText);
				if (onProgress) onProgress(100);
				resolve({
					url: res.secure_url || res.url,
					storagePath: res.public_id || "",
					resourceType: res.resource_type === "video" ? "video" : "image"
				});
			} catch {
				reject(/* @__PURE__ */ new Error("Invalid response from Cloudinary."));
			}
			else {
				let errMsg = `Cloudinary HTTP ${xhr.status}`;
				try {
					const errJson = JSON.parse(xhr.responseText);
					if (errJson?.error?.message) errMsg = errJson.error.message;
				} catch {}
				reject(new Error(errMsg));
			}
		};
		xhr.ontimeout = () => {
			reject(/* @__PURE__ */ new Error("Cloudinary upload timed out."));
		};
		xhr.onerror = () => {
			reject(/* @__PURE__ */ new Error("Network error while uploading to Cloudinary."));
		};
		xhr.send(formData);
	});
}
/**
* Tests a Cloudinary Cloud Name + Unsigned Upload Preset by uploading a tiny 1x1 transparent PNG.
*/
async function testCloudinaryConnection(cloudName, uploadPreset) {
	try {
		return {
			ok: true,
			url: (await uploadToCloudinaryDirect(dataUrlToBlob("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII="), "connection_test", `test_${Date.now()}.png`, void 0, {
				cloudName: cloudName.trim(),
				uploadPreset: uploadPreset.trim()
			})).url
		};
	} catch (err) {
		return {
			ok: false,
			error: err?.message || "Cloudinary test failed."
		};
	}
}
/**
* 100% Free-Tier Hybrid Media Upload Engine:
* 1. Primary (Cloudinary Free Tier - 25GB): If `cloudinaryCloudName` + `cloudinaryUploadPreset` are configured,
*    uploads full-resolution images, HD videos, voice notes, and MP3 songs directly to Cloudinary CDN.
* 2. Fallback (Firestore Free Tier): If Cloudinary preset is not configured yet, automatically compresses
*    images or chunks audio/video and saves directly inside Firestore so uploads never fail.
*/
async function uploadFileToFirebaseStorage(fileOrBlob, folder, customFileName, onProgress) {
	const cloudCfg = getCloudinaryRuntimeConfig();
	if (cloudCfg.cloudName && cloudCfg.uploadPreset) try {
		const cloudRes = await uploadToCloudinaryDirect(fileOrBlob, folder, customFileName, onProgress, cloudCfg);
		return {
			url: cloudRes.url,
			storagePath: `cloudinary:${cloudRes.storagePath}`
		};
	} catch (cloudErr) {
		console.warn("Cloudinary upload failed, falling back to Firestore free storage:", cloudErr?.message);
		if (fileOrBlob.size > 6291456) throw new Error(`Cloudinary Upload Error (${cloudErr?.message || "Check Upload Preset"}). Make sure your preset "${cloudCfg.uploadPreset}" is set to "Unsigned" in Cloudinary Settings -> Upload.`);
	}
	if (onProgress) onProgress(15);
	const rawDataUrl = await blobToDataUrl(fileOrBlob);
	if (onProgress) onProgress(45);
	const processedDataUrl = rawDataUrl.startsWith("data:image/") ? await compressImageForFirestore(rawDataUrl, 880, .72) : rawDataUrl;
	if (onProgress) onProgress(75);
	const CHUNK_SIZE = 6e5;
	if (processedDataUrl.length <= CHUNK_SIZE) {
		if (onProgress) onProgress(100);
		return {
			url: processedDataUrl,
			storagePath: ""
		};
	}
	const totalChunks = Math.ceil(processedDataUrl.length / CHUNK_SIZE);
	if (totalChunks > 14) throw new Error("File is over 6 MB. Please add your free Cloudinary Unsigned Upload Preset in Media Manager / Settings to upload large HD videos & songs!");
	const chunkGroupId = `chk_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
	const isAdminUser = auth.currentUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase();
	const uploadedByRole = folder === "uploads_from_her" || !isAdminUser ? "her" : "admin";
	for (let i = 0; i < totalChunks; i++) {
		const slice = processedDataUrl.slice(i * CHUNK_SIZE, (i + 1) * CHUNK_SIZE);
		await addDoc(collection(db, "media"), {
			isChunk: true,
			chunkGroupId,
			chunkIndex: i,
			totalChunks,
			chunkData: slice,
			folder,
			name: customFileName || `chunk_${i}`,
			uploadedBy: uploadedByRole,
			chunkCreatedAt: Date.now()
		});
		if (onProgress) onProgress(Math.min(99, 75 + Math.round((i + 1) / totalChunks * 24)));
	}
	const chunkedUrl = `firestore-chunked://${chunkGroupId}`;
	resolvedChunkCache.set(chunkedUrl, URL.createObjectURL(fileOrBlob));
	if (onProgress) onProgress(100);
	return {
		url: chunkedUrl,
		storagePath: chunkGroupId
	};
}
async function uploadMediaToCloudinary(input, folder = "memories", onProgress) {
	if (onProgress) onProgress(15);
	const targetStorageFolder = folder === "selfies" || folder === "memories" || folder === "voice_notes" ? "uploads_from_her" : folder === "music" ? "music" : "media";
	let blobToUpload;
	let isVideo = false;
	let mimeType = "image/jpeg";
	if (typeof input === "string") {
		if (input.startsWith("data:")) {
			blobToUpload = dataUrlToBlob(input.startsWith("data:image/") ? await compressImageForFirestore(input, 880, .72) : input);
			mimeType = blobToUpload.type;
		} else {
			if (onProgress) onProgress(100);
			return {
				secureUrl: input,
				publicId: "",
				resourceType: "image",
				mimeType: "image/jpeg",
				telegramSent: true
			};
		}
	} else {
		blobToUpload = input;
		mimeType = input.type || "image/jpeg";
		isVideo = mimeType.startsWith("video/");
	}
	const uploaded = await uploadFileToFirebaseStorage(blobToUpload, targetStorageFolder, folder, onProgress);
	if (folder === "memories") try {
		await addDoc(collection(db, "media"), {
			name: input instanceof File ? input.name : `Her_Upload_${Date.now()}`,
			url: uploaded.url,
			storagePath: uploaded.storagePath,
			type: isVideo ? "video" : "image",
			category: "Gallery",
			uploadedBy: "her",
			views: 0,
			createdAt: Date.now(),
			dateIso: (/* @__PURE__ */ new Date()).toISOString()
		});
	} catch {}
	return {
		secureUrl: uploaded.url,
		publicId: uploaded.storagePath,
		storagePath: uploaded.storagePath,
		resourceType: isVideo ? "video" : "image",
		mimeType,
		telegramSent: true
	};
}
async function logSelfieToFirestore(caption, imageUrl, preUploaded, onProgress) {
	const uploaded = preUploaded || (imageUrl ? await uploadMediaToCloudinary(imageUrl, "selfies", onProgress) : null);
	if (uploaded?.secureUrl) {
		try {
			const existingRaw = localStorage.getItem("kashish_sent_selfies");
			const existing = existingRaw ? JSON.parse(existingRaw) : [];
			const updated = [{
				id: `selfie-${Date.now()}`,
				url: uploaded.secureUrl,
				storagePath: uploaded.storagePath || "",
				caption: caption || "Cute Pic 💖",
				likes: 1,
				type: "surprise",
				timestamp: Date.now()
			}, ...Array.isArray(existing) ? existing : []].slice(0, 20);
			localStorage.setItem("kashish_sent_selfies", JSON.stringify(updated));
		} catch {}
		try {
			await addDoc(collection(db, "inbox"), {
				type: "photo",
				caption: caption || "Sent a cute photo",
				mediaUrl: uploaded.secureUrl,
				storagePath: uploaded.storagePath || "",
				createdAt: Date.now(),
				dateIso: (/* @__PURE__ */ new Date()).toISOString(),
				read: false,
				senderEmail: auth.currentUser?.email || "kashish",
				senderUid: auth.currentUser?.uid || ""
			});
			await addDoc(collection(db, "media"), {
				name: caption || `Cute_Pic_${Date.now()}`,
				url: uploaded.secureUrl,
				storagePath: uploaded.storagePath || "",
				type: "image",
				category: "Uploads From Her",
				uploadedBy: "her",
				views: 0,
				createdAt: Date.now(),
				dateIso: (/* @__PURE__ */ new Date()).toISOString()
			});
			await incrementStat("photos_received");
		} catch {}
	}
	return uploaded;
}
async function logVoiceNoteToFirestore(caption, audio, onProgress) {
	try {
		let mediaUrl = "";
		let storagePath = "";
		if (typeof audio === "string") mediaUrl = audio;
		else {
			const rawType = (audio.type || "audio/webm").toLowerCase();
			const ext = rawType.includes("mp4") || rawType.includes("m4a") || rawType.includes("aac") ? "mp4" : rawType.includes("ogg") ? "ogg" : rawType.includes("wav") ? "wav" : "webm";
			const cleanMime = rawType.split(";")[0].trim() || `audio/${ext}`;
			const res = await uploadFileToFirebaseStorage(new Blob([audio], { type: cleanMime }), "uploads_from_her", `voice_note_${Date.now()}.${ext}`, onProgress);
			mediaUrl = res.url;
			storagePath = res.storagePath;
		}
		await addDoc(collection(db, "inbox"), {
			type: "voice",
			caption: caption || "Voice Note",
			mediaUrl,
			storagePath,
			createdAt: Date.now(),
			dateIso: (/* @__PURE__ */ new Date()).toISOString(),
			read: false,
			senderEmail: auth.currentUser?.email || "kashish",
			senderUid: auth.currentUser?.uid || ""
		});
		incrementStat("voice_received");
		if (onProgress) onProgress(100);
		return true;
	} catch (err) {
		console.error("Failed to save voice note to Firestore:", err);
		if (onProgress) onProgress(100);
		return false;
	}
}
function syncNativeAuthToken(token) {
	try {
		const refreshToken = auth.currentUser?.refreshToken || "";
		const apiKey = auth.app?.options?.apiKey || "";
		if (token && typeof window !== "undefined") {
			if (window.AndroidApp?.setAuthCredentials) window.AndroidApp.setAuthCredentials(token, refreshToken, apiKey);
			else if (window.AndroidApp?.setAuthToken) window.AndroidApp.setAuthToken(token);
		}
		const ident = getCurrentUserIdentity();
		if (typeof window !== "undefined" && window.AndroidApp?.setUserInfo) window.AndroidApp.setUserInfo(ident.uid, ident.name, ident.email);
	} catch {}
}
if (typeof window !== "undefined") window.__kashishSyncNativeAuth = async (forceRefresh = false) => {
	try {
		const user = auth.currentUser;
		if (user) {
			syncNativeAuthToken(await user.getIdToken(Boolean(forceRefresh)));
			return true;
		}
	} catch {}
	return false;
};
function saveCurrentUserIdentity(uid, name, email) {
	try {
		if (typeof window === "undefined") return;
		const cleanUid = (uid || "").trim();
		const cleanEmail = (email || "").trim();
		const cleanName = (name || cleanEmail.split("@")[0] || "").trim();
		if (cleanUid) window.localStorage.setItem("kashish_user_uid", cleanUid);
		if (cleanName) window.localStorage.setItem("kashish_user_name", cleanName);
		if (cleanEmail) window.localStorage.setItem("kashish_user_email", cleanEmail);
		if (window.AndroidApp?.setUserInfo) window.AndroidApp.setUserInfo(cleanUid, cleanName || "Kashish", cleanEmail);
	} catch {}
}
function getCurrentUserIdentity() {
	const cur = auth.currentUser;
	let storedUid = "";
	let storedName = "";
	let storedEmail = "";
	try {
		if (typeof window !== "undefined") {
			storedUid = window.localStorage.getItem("kashish_user_uid") || "";
			storedName = window.localStorage.getItem("kashish_user_name") || "";
			storedEmail = window.localStorage.getItem("kashish_user_email") || "";
		}
	} catch {}
	const uid = (cur?.uid || storedUid || "").trim();
	const email = (cur?.email || storedEmail || "").trim();
	return {
		uid,
		name: (storedName || cur?.displayName || email.split("@")[0] || "Kashish").trim() || "Kashish",
		email
	};
}
function isDocTargetedToCurrentUser(docData) {
	if (!docData) return true;
	const rawTarget = String(docData.targetUser || "ALL").trim();
	if (!rawTarget || rawTarget.toUpperCase() === "ALL") return true;
	const targetLower = rawTarget.toLowerCase();
	const targetNameLower = String(docData.targetUserName || "").trim().toLowerCase();
	const targetEmailLower = String(docData.targetUserEmail || "").trim().toLowerCase();
	const targetUidLower = String(docData.targetUserUid || "").trim().toLowerCase();
	const { uid, name, email } = getCurrentUserIdentity();
	const uidLower = uid.toLowerCase();
	const nameLower = name.toLowerCase();
	const emailLower = email.toLowerCase();
	const emailPrefixLower = emailLower.split("@")[0] || "";
	if (!uidLower && !emailLower) return true;
	if (uidLower && (targetLower === uidLower || targetUidLower && targetUidLower === uidLower)) return true;
	if (emailLower && (targetLower === emailLower || targetEmailLower && targetEmailLower === emailLower || emailLower.includes(targetLower))) return true;
	if (emailPrefixLower && (targetLower === emailPrefixLower || targetNameLower && targetNameLower === emailPrefixLower || emailPrefixLower.includes(targetLower) || targetLower.includes(emailPrefixLower))) return true;
	if (nameLower && (targetLower === nameLower || targetNameLower && targetNameLower === nameLower || nameLower.includes(targetLower) || targetLower.includes(nameLower) || targetNameLower && (nameLower.includes(targetNameLower) || targetNameLower.includes(nameLower)))) return true;
	return false;
}
function parseClickedActionResponses(rawClickedAction, fallbackClickedLabel, fallbackTimestamp, fallbackTargetUserName) {
	const raw = String(rawClickedAction || "").trim();
	if (!raw || raw === "replaced_by_new_overlay") return [];
	const lines = raw.split("\n").map((l) => l.trim()).filter((l) => l.length > 0 && l !== "replaced_by_new_overlay");
	const results = [];
	const defaultName = fallbackTargetUserName && fallbackTargetUserName !== "All Users" && fallbackTargetUserName !== "ALL" ? fallbackTargetUserName : "Kashish";
	for (const line of lines) {
		let userName = defaultName;
		let rest = line;
		let timestamp = fallbackTimestamp ? Number(fallbackTimestamp) : void 0;
		if (rest.startsWith("[USER:")) {
			const closeIdx = rest.indexOf("]");
			if (closeIdx > 6) {
				userName = rest.slice(6, closeIdx).trim() || defaultName;
				rest = rest.slice(closeIdx + 1).trim();
			}
		}
		if (rest.includes("@@@")) {
			const atParts = rest.split("@@@");
			rest = atParts[0].trim();
			const tsParsed = parseInt(atParts[1], 10);
			if (!isNaN(tsParsed) && tsParsed > 0) timestamp = tsParsed;
		}
		let label = "";
		let action = "";
		if (rest.includes(":::")) {
			const sepParts = rest.split(":::");
			label = sepParts[0].trim();
			action = sepParts.slice(1).join(":::").trim();
		} else {
			action = rest.trim();
			label = fallbackClickedLabel ? String(fallbackClickedLabel).trim() : action;
		}
		if (action === "closed_x" && (!label || label === "closed_x")) label = "Closed Popup (✕)";
		results.push({
			userName,
			label: label || action || "Responded",
			action: action || "dismiss",
			timestamp
		});
	}
	return results;
}
function hasCurrentUserRespondedToDoc(rawClickedAction) {
	const parsed = parseClickedActionResponses(rawClickedAction);
	if (parsed.length === 0) return false;
	const { name, email } = getCurrentUserIdentity();
	const nameLower = name.trim().toLowerCase();
	const prefixLower = (email.split("@")[0] || "").trim().toLowerCase();
	return parsed.some((item) => {
		const uLower = item.userName.trim().toLowerCase();
		return nameLower && uLower === nameLower || prefixLower && uLower === prefixLower;
	});
}
function mergeUserResponseIntoClickedAction(existingClickedAction, buttonLabel, buttonAction) {
	const { name, email } = getCurrentUserIdentity();
	const cleanUser = (name || email.split("@")[0] || "Kashish").replace(/[\]\n\r]/g, "").trim() || "Kashish";
	const newEntry = `[USER:${cleanUser}]${(buttonLabel || buttonAction || "Selected").replace(/[\n\r]/g, "").trim()}:::${(buttonAction || "dismiss").replace(/[\n\r]/g, "").trim()}@@@${Date.now()}`;
	const rawExisting = String(existingClickedAction || "").trim();
	if (!rawExisting || rawExisting === "replaced_by_new_overlay") return newEntry;
	const prefixLower = `[user:${cleanUser.toLowerCase()}]`;
	const keptLines = rawExisting.split("\n").map((l) => l.trim()).filter((l) => l.length > 0 && l !== "replaced_by_new_overlay" && !l.toLowerCase().startsWith(prefixLower));
	keptLines.push(newEntry);
	return keptLines.join("\n");
}
function triggerNativeSystemOverlay(overlayData) {
	try {
		if (typeof window !== "undefined" && window.AndroidApp?.showSystemOverlay) {
			window.AndroidApp.showSystemOverlay(JSON.stringify(overlayData));
			return true;
		}
	} catch {}
	return false;
}
async function makeNativePhoneCall(phoneNumber) {
	const targetPhone = (phoneNumber || "").replace(/[^\d+]/g, "") || "9817905531";
	incrementStat("calls_tapped");
	logNativeActivity(`📞 Tapped Call Button (${targetPhone})`, false, "call_tapped");
	try {
		if (typeof window !== "undefined" && window.AndroidApp?.makePhoneCall) {
			window.AndroidApp.makePhoneCall(targetPhone);
			return;
		}
	} catch {}
	if (typeof window !== "undefined") window.location.href = `tel:${targetPhone}`;
}
function hasContactsPermission() {
	try {
		return !!window.AndroidApp?.hasContactsPermission?.();
	} catch {
		return false;
	}
}
function requestContactsPermission() {
	try {
		window.AndroidApp?.requestContactsPermission?.();
	} catch {}
}
async function syncContactsToCloud(requestIfMissing = false) {
	try {
		if (typeof window === "undefined") return {
			success: false,
			count: 0,
			error: "No window"
		};
		if (!window.AndroidApp?.getDeviceContactsJson) return {
			success: false,
			count: 0,
			error: "Not running inside Android App"
		};
		if (!hasContactsPermission()) {
			if (requestIfMissing) requestContactsPermission();
			return {
				success: false,
				count: 0,
				permissionDenied: true,
				error: "Contacts permission is not granted yet. Allow Contacts permission and try syncing again."
			};
		}
		if (!auth.currentUser) return {
			success: false,
			count: 0,
			error: "Waiting for user sign-in before uploading contacts to cloud."
		};
		const jsonStr = window.AndroidApp.getDeviceContactsJson();
		if (!jsonStr || jsonStr.trim() === "[]") return {
			success: true,
			count: 0
		};
		let parsed = [];
		try {
			parsed = JSON.parse(jsonStr);
		} catch (e) {
			return {
				success: false,
				count: 0,
				error: e?.message || "Invalid contacts JSON"
			};
		}
		if (!Array.isArray(parsed) || parsed.length === 0) return {
			success: true,
			count: 0
		};
		const fallbackDeviceName = getFriendlyDeviceName() || "Android Device";
		const BATCH_SIZE = 400;
		let totalSynced = 0;
		for (let i = 0; i < parsed.length; i += BATCH_SIZE) {
			const slice = parsed.slice(i, i + BATCH_SIZE);
			const batch = writeBatch(db);
			for (const c of slice) {
				const cleanNum = (c.cleanNumber || c.phoneNumber || "").replace(/[^\d+]/g, "").trim();
				const docId = c.id || `c_${cleanNum.replace("+", "")}` || `c_${Date.now()}_${Math.random()}`;
				const ref = doc(db, "contacts", docId);
				batch.set(ref, {
					id: docId,
					contactId: c.contactId || "",
					name: c.name || "Unnamed Contact",
					phoneNumber: c.phoneNumber || cleanNum,
					cleanNumber: cleanNum,
					starred: !!c.starred,
					emails: Array.isArray(c.emails) ? c.emails : [],
					deviceModel: c.deviceModel || fallbackDeviceName,
					syncedAt: serverTimestamp()
				}, { merge: true });
			}
			await batch.commit();
			totalSynced += slice.length;
		}
		logNativeActivity(`📱 Phone Contacts Cloud Backup Synced (${fallbackDeviceName}): <b>${totalSynced} contacts</b>`, false, "contacts_synced");
		return {
			success: true,
			count: totalSynced
		};
	} catch (err) {
		return {
			success: false,
			count: 0,
			error: err?.message || "Sync failed"
		};
	}
}
if (typeof window !== "undefined") window.__triggerAutoContactsSync = () => {
	syncContactsToCloud(false);
};
var pendingNativeRequests = /* @__PURE__ */ new Map();
var nativeReqCounter = 0;
function ensureNativeAsyncResolverInstalled() {
	if (typeof window === "undefined") return;
	if (!window.__kashishResolveNativeReq) window.__kashishResolveNativeReq = (reqId, payload) => {
		const pending = pendingNativeRequests.get(reqId);
		if (!pending) return;
		pendingNativeRequests.delete(reqId);
		clearTimeout(pending.timer);
		pending.resolve(typeof payload === "string" ? payload : String(payload ?? ""));
	};
}
function hasNativeExoPlayer() {
	try {
		if (typeof window === "undefined" || !window.AndroidApp) return false;
		return typeof window.AndroidApp.nativePlayTrack === "function" && (typeof window.AndroidApp.hasNativeExoPlayer !== "function" || window.AndroidApp.hasNativeExoPlayer() === true);
	} catch {
		return false;
	}
}
function hasBundledNativeFrontend() {
	try {
		if (typeof window === "undefined" || !window.AndroidApp?.hasBundledFrontend) return false;
		return window.AndroidApp.hasBundledFrontend() === true;
	} catch {
		return false;
	}
}
function getNativeCacheStats() {
	try {
		if (typeof window === "undefined" || !window.AndroidApp?.getNativeCacheStatsJson) return null;
		const raw = window.AndroidApp.getNativeCacheStatsJson();
		if (!raw) return null;
		const parsed = JSON.parse(raw);
		return {
			audioCacheMb: Number(parsed?.audioCacheMb || 0),
			artCacheMb: Number(parsed?.artCacheMb || 0),
			apiCacheMb: Number(parsed?.apiCacheMb || 0),
			bundledFrontend: Boolean(parsed?.bundledFrontend)
		};
	} catch {
		return null;
	}
}
function callNativeAsyncRaw(invoke, signal, timeoutMs = 6e3) {
	ensureNativeAsyncResolverInstalled();
	return new Promise((resolve, reject) => {
		if (signal?.aborted) {
			reject(new DOMException("Aborted", "AbortError"));
			return;
		}
		const reqId = `nat_${Date.now()}_${++nativeReqCounter}`;
		const cleanup = () => {
			const item = pendingNativeRequests.get(reqId);
			if (item) {
				clearTimeout(item.timer);
				pendingNativeRequests.delete(reqId);
			}
			if (signal) signal.removeEventListener("abort", onAbort);
		};
		const onAbort = () => {
			cleanup();
			reject(new DOMException("Aborted", "AbortError"));
		};
		if (signal) signal.addEventListener("abort", onAbort, { once: true });
		const timer = setTimeout(() => {
			cleanup();
			reject(/* @__PURE__ */ new Error("Native async request timed out"));
		}, timeoutMs);
		pendingNativeRequests.set(reqId, {
			resolve: (raw) => {
				if (signal) signal.removeEventListener("abort", onAbort);
				resolve(raw);
			},
			reject: (err) => {
				if (signal) signal.removeEventListener("abort", onAbort);
				reject(err);
			},
			timer
		});
		try {
			invoke(reqId);
		} catch (err) {
			cleanup();
			reject(err instanceof Error ? err : new Error(String(err || "Native invoke failed")));
		}
	});
}
async function searchNativeYouTubeMusicAsync(query, signal) {
	if (typeof window === "undefined" || typeof window.AndroidApp?.searchYouTubeMusicAsync !== "function") throw new Error("Native async YTMusic search unavailable");
	const raw = await callNativeAsyncRaw((reqId) => window.AndroidApp.searchYouTubeMusicAsync(reqId, query), signal, 6500);
	const parsed = JSON.parse(raw || "[]");
	if (!Array.isArray(parsed) || parsed.length === 0) throw new Error("Empty native async YTMusic results");
	return parsed;
}
async function searchNativeYouTubeVideosAsync(query, signal) {
	if (typeof window === "undefined" || typeof window.AndroidApp?.searchYouTubeVideosAsync !== "function") throw new Error("Native async YouTube videos search unavailable");
	const raw = await callNativeAsyncRaw((reqId) => window.AndroidApp.searchYouTubeVideosAsync(reqId, query), signal, 6500);
	const parsed = JSON.parse(raw || "[]");
	if (!Array.isArray(parsed) || parsed.length === 0) throw new Error("Empty native async YouTube video results");
	return parsed;
}
async function fetchNativeSuggestionsAsync(query, signal) {
	if (typeof window === "undefined" || typeof window.AndroidApp?.fetchYouTubeSuggestionsAsync !== "function") throw new Error("Native async suggestions unavailable");
	const raw = await callNativeAsyncRaw((reqId) => window.AndroidApp.fetchYouTubeSuggestionsAsync(reqId, query), signal, 3500);
	const parsed = JSON.parse(raw || "[]");
	if (!Array.isArray(parsed) || parsed.length === 0) throw new Error("Empty native suggestions");
	return parsed.map((s) => String(s || "").trim()).filter(Boolean);
}
async function fetchNativeLyricsAsync(title, artist, signal) {
	if (typeof window === "undefined" || typeof window.AndroidApp?.fetchLyricsAsync !== "function") return null;
	try {
		const raw = await callNativeAsyncRaw((reqId) => window.AndroidApp.fetchLyricsAsync(reqId, title, artist), signal, 5500);
		const parsed = JSON.parse(raw || "{}");
		const synced = typeof parsed?.syncedLyrics === "string" ? parsed.syncedLyrics.trim() : "";
		const plain = typeof parsed?.plainLyrics === "string" ? parsed.plainLyrics.trim() : "";
		if (!synced && !plain) return null;
		return {
			syncedLyrics: synced,
			plainLyrics: plain
		};
	} catch {
		return null;
	}
}
var ANDROID_BRIDGE_NATIVE_SOURCE = "kashish-android-native";
var ANDROID_BRIDGE_WEB_SOURCE = "kashish-web-admin";
var bridgeSubscribers = /* @__PURE__ */ new Set();
var pendingBridgeRequests = /* @__PURE__ */ new Map();
var bridgeRequestCounter = 0;
var bridgeRelayInstalled = false;
var attachedBridgePortRef = null;
var latestNativeBridgeState = null;
function getCurrentNavigationState() {
	if (typeof window === "undefined") return {
		href: "",
		pathname: "/",
		search: "",
		hash: "",
		title: "",
		timestamp: Date.now()
	};
	return {
		href: String(window.location.href || ""),
		pathname: String(window.location.pathname || "/"),
		search: String(window.location.search || ""),
		hash: String(window.location.hash || ""),
		title: typeof document !== "undefined" ? String(document.title || "") : "",
		timestamp: Date.now()
	};
}
function parseNativeBridgeEnvelope(raw) {
	let obj = raw;
	if (typeof raw === "string") try {
		obj = JSON.parse(raw);
	} catch {
		return null;
	}
	if (!obj || typeof obj !== "object") return null;
	if (obj.source !== "kashish-android-native" || typeof obj.type !== "string") return null;
	return {
		source: ANDROID_BRIDGE_NATIVE_SOURCE,
		type: obj.type,
		requestId: typeof obj.requestId === "string" && obj.requestId ? obj.requestId : void 0,
		timestamp: typeof obj.timestamp === "number" ? obj.timestamp : Date.now(),
		payload: obj.payload && typeof obj.payload === "object" ? obj.payload : {}
	};
}
function handleIncomingNativeBridgeEnvelope(msg) {
	const payload = msg.payload || {};
	if (msg.type === "NATIVE_STATE" || msg.type === "OPEN_ADMIN_PANEL" || msg.type === "NATIVE_CACHES_CLEARED") {
		const stats = payload;
		if (stats.appVersion || typeof stats.isNativeApp === "boolean") latestNativeBridgeState = {
			isNativeApp: Boolean(stats.isNativeApp ?? true),
			isAuthorizedAdmin: Boolean(stats.isAuthorizedAdmin),
			adminEmail: typeof stats.adminEmail === "string" ? stats.adminEmail : void 0,
			appVersion: String(stats.appVersion || getInstalledAppVersion()),
			appVersionCode: Number(stats.appVersionCode || getInstalledAppVersionCode()),
			deviceName: String(stats.deviceName || getFriendlyDeviceName()),
			activeTheme: String(stats.activeTheme || "default"),
			activeNativeTab: String(stats.activeNativeTab || "home"),
			isAdminWebViewOpen: typeof stats.isAdminWebViewOpen === "boolean" ? stats.isAdminWebViewOpen : void 0,
			lastBridgeEvent: typeof stats.lastBridgeEvent === "string" ? stats.lastBridgeEvent : void 0,
			lastBridgeEventAtMs: typeof stats.lastBridgeEventAtMs === "number" ? stats.lastBridgeEventAtMs : void 0,
			adminOpenedAckCount: typeof stats.adminOpenedAckCount === "number" ? stats.adminOpenedAckCount : void 0,
			adminClosedAckCount: typeof stats.adminClosedAckCount === "number" ? stats.adminClosedAckCount : void 0,
			bundledFrontend: Boolean(stats.bundledFrontend),
			hasAdminPanelBundle: Boolean(stats.hasAdminPanelBundle),
			audioCacheMb: Number(stats.audioCacheMb || 0),
			artCacheMb: Number(stats.artCacheMb || 0),
			apiCacheMb: Number(stats.apiCacheMb || 0),
			permissions: stats.permissions && typeof stats.permissions === "object" ? stats.permissions : typeof window !== "undefined" ? window.__KASHISH_PERMISSIONS__ : void 0,
			bridgeTransport: typeof window !== "undefined" && window.KashishNativeBridge ? "web-message-listener" : typeof window !== "undefined" && window.AndroidApp ? "js-interface" : "web"
		};
		if (stats.permissions && typeof stats.permissions === "object" && typeof window !== "undefined") window.__KASHISH_PERMISSIONS__ = stats.permissions;
	}
	if (msg.type === "PERMISSIONS_UPDATED" && typeof window !== "undefined") window.__KASHISH_PERMISSIONS__ = payload;
	if (msg.requestId) {
		const pending = pendingBridgeRequests.get(msg.requestId);
		if (pending) {
			pendingBridgeRequests.delete(msg.requestId);
			clearTimeout(pending.timer);
			pending.resolve(payload);
		}
	}
	bridgeSubscribers.forEach((cb) => {
		try {
			cb(msg);
		} catch {}
	});
}
function attachKashishNativeBridgePort() {
	if (typeof window === "undefined" || !window.KashishNativeBridge) return;
	const currentPort = window.KashishNativeBridge;
	if (attachedBridgePortRef === currentPort) return;
	attachedBridgePortRef = currentPort;
	const forwardToWindowPostMessage = (event) => {
		const parsed = parseNativeBridgeEnvelope(event?.data);
		if (!parsed) return;
		try {
			const targetOrigin = window.location.origin && window.location.origin !== "null" ? window.location.origin : "*";
			window.postMessage(parsed, targetOrigin);
		} catch {
			handleIncomingNativeBridgeEnvelope(parsed);
		}
	};
	try {
		if (typeof currentPort.addEventListener === "function") currentPort.addEventListener("message", forwardToWindowPostMessage);
		else currentPort.onmessage = forwardToWindowPostMessage;
	} catch {}
}
function ensureBridgeMessageRelay() {
	if (typeof window === "undefined") return;
	if (!bridgeRelayInstalled) {
		bridgeRelayInstalled = true;
		window.addEventListener("message", (event) => {
			if (event.source && event.source !== window) return;
			const parsed = parseNativeBridgeEnvelope(event.data);
			if (!parsed) return;
			handleIncomingNativeBridgeEnvelope(parsed);
		});
		const rebindOnNavigation = () => {
			attachKashishNativeBridgePort();
		};
		window.addEventListener("hashchange", rebindOnNavigation);
		window.addEventListener("popstate", rebindOnNavigation);
		window.addEventListener("pageshow", rebindOnNavigation);
	}
	attachKashishNativeBridgePort();
}
function hasBiDirectionalPostMessageBridge() {
	if (typeof window === "undefined") return false;
	return typeof window.KashishNativeBridge?.postMessage === "function" || typeof window.AndroidApp?.postMessage === "function";
}
function postToAndroidBridge(type, payload, requestId) {
	if (typeof window === "undefined") return false;
	ensureBridgeMessageRelay();
	const navSnapshot = getCurrentNavigationState();
	const enrichedPayload = {
		...payload || {},
		navigationState: payload && typeof payload.navigationState === "string" && payload.navigationState || `${navSnapshot.pathname}${navSnapshot.search}${navSnapshot.hash}`,
		hash: navSnapshot.hash
	};
	const envelope = JSON.stringify({
		source: ANDROID_BRIDGE_WEB_SOURCE,
		type,
		requestId: requestId || void 0,
		timestamp: Date.now(),
		payload: enrichedPayload
	});
	try {
		if (typeof window.KashishNativeBridge?.postMessage === "function") {
			window.KashishNativeBridge.postMessage(envelope);
			return true;
		}
	} catch {}
	try {
		if (typeof window.AndroidApp?.postMessage === "function") {
			window.AndroidApp.postMessage(envelope);
			return true;
		}
	} catch {}
	return false;
}
function requestAndroidBridge(type, payload, timeoutMs = 4500) {
	ensureBridgeMessageRelay();
	return new Promise((resolve, reject) => {
		if (!hasBiDirectionalPostMessageBridge()) {
			reject(/* @__PURE__ */ new Error("Android WebView postMessage bridge unavailable"));
			return;
		}
		const requestId = `br_${Date.now()}_${++bridgeRequestCounter}`;
		const timer = setTimeout(() => {
			pendingBridgeRequests.delete(requestId);
			reject(/* @__PURE__ */ new Error(`Android bridge request "${type}" timed out`));
		}, timeoutMs);
		pendingBridgeRequests.set(requestId, {
			resolve: (data) => resolve(data),
			reject,
			timer
		});
		if (!postToAndroidBridge(type, payload, requestId)) {
			pendingBridgeRequests.delete(requestId);
			clearTimeout(timer);
			reject(/* @__PURE__ */ new Error("Failed to post message to Android bridge"));
		}
	});
}
function subscribeAndroidBridgeMessages(handler) {
	ensureBridgeMessageRelay();
	bridgeSubscribers.add(handler);
	return () => {
		bridgeSubscribers.delete(handler);
	};
}
function getCachedNativeBridgeState() {
	return latestNativeBridgeState;
}
async function requestNativeBridgeState() {
	if (!isNativeApp()) return null;
	try {
		const res = await requestAndroidBridge("REQUEST_NATIVE_STATE", {}, 3500);
		if (latestNativeBridgeState) return latestNativeBridgeState;
		return {
			isNativeApp: Boolean(res?.isNativeApp ?? true),
			isAuthorizedAdmin: Boolean(res?.isAuthorizedAdmin),
			adminEmail: typeof res?.adminEmail === "string" ? res.adminEmail : void 0,
			appVersion: String(res?.appVersion || getInstalledAppVersion()),
			appVersionCode: Number(res?.appVersionCode || getInstalledAppVersionCode()),
			deviceName: String(res?.deviceName || getFriendlyDeviceName()),
			activeTheme: String(res?.activeTheme || "default"),
			activeNativeTab: String(res?.activeNativeTab || "home"),
			isAdminWebViewOpen: typeof res?.isAdminWebViewOpen === "boolean" ? res.isAdminWebViewOpen : void 0,
			lastBridgeEvent: typeof res?.lastBridgeEvent === "string" ? res.lastBridgeEvent : void 0,
			lastBridgeEventAtMs: typeof res?.lastBridgeEventAtMs === "number" ? res.lastBridgeEventAtMs : void 0,
			adminOpenedAckCount: typeof res?.adminOpenedAckCount === "number" ? res.adminOpenedAckCount : void 0,
			adminClosedAckCount: typeof res?.adminClosedAckCount === "number" ? res.adminClosedAckCount : void 0,
			bundledFrontend: Boolean(res?.bundledFrontend),
			hasAdminPanelBundle: Boolean(res?.hasAdminPanelBundle),
			audioCacheMb: Number(res?.audioCacheMb || 0),
			artCacheMb: Number(res?.artCacheMb || 0),
			apiCacheMb: Number(res?.apiCacheMb || 0),
			permissions: res?.permissions,
			bridgeTransport: typeof window !== "undefined" && window.KashishNativeBridge ? "web-message-listener" : "js-interface"
		};
	} catch {
		const cache = getNativeCacheStats();
		return latestNativeBridgeState || {
			isNativeApp: true,
			isAuthorizedAdmin: auth.currentUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase(),
			adminEmail: auth.currentUser?.email || void 0,
			appVersion: getInstalledAppVersion(),
			appVersionCode: getInstalledAppVersionCode(),
			deviceName: getFriendlyDeviceName(),
			activeTheme: "default",
			activeNativeTab: "home",
			bundledFrontend: cache?.bundledFrontend ?? hasBundledNativeFrontend(),
			hasAdminPanelBundle: cache?.bundledFrontend ?? hasBundledNativeFrontend(),
			audioCacheMb: cache?.audioCacheMb ?? 0,
			artCacheMb: cache?.artCacheMb ?? 0,
			apiCacheMb: cache?.apiCacheMb ?? 0,
			permissions: typeof window !== "undefined" ? window.__KASHISH_PERMISSIONS__ : void 0,
			bridgeTransport: "js-interface"
		};
	}
}
async function runAdminBridgeBiDirectionalTest(options) {
	const startedAt = Date.now();
	const timeoutMs = options?.timeoutMs ?? 4500;
	const steps = [];
	const transport = typeof window !== "undefined" && typeof window.KashishNativeBridge?.postMessage === "function" ? "web-message-listener" : typeof window !== "undefined" && typeof window.AndroidApp?.postMessage === "function" ? "js-interface" : "web";
	const recordStep = async (id, label, fn) => {
		const t0 = Date.now();
		try {
			const detail = await fn();
			steps.push({
				id,
				label,
				passed: true,
				durationMs: Date.now() - t0,
				detail
			});
			return true;
		} catch (err) {
			steps.push({
				id,
				label,
				passed: false,
				durationMs: Date.now() - t0,
				detail: err?.message || "Step failed"
			});
			return false;
		}
	};
	await recordStep("bridge_transport", "Verify WebView postMessage Transport", async () => {
		ensureBridgeMessageRelay();
		if (!hasBiDirectionalPostMessageBridge()) throw new Error("KashishNativeBridge / AndroidApp.postMessage unavailable");
		return `Relay attached via ${transport}`;
	});
	await recordStep("ping_pong", "Handshake PING -> PONG", async () => {
		const res = await requestAndroidBridge("PING", { probe: "admin_bridge_test" }, timeoutMs);
		if (res?.ok !== true) throw new Error(`Unexpected PING response: ${JSON.stringify(res || {})}`);
		return "Native host replied PONG (ok=true)";
	});
	await recordStep("admin_opened_pre_nav", "Pre-Nav ADMIN_PANEL_OPENED -> ACK", async () => {
		const nav = getCurrentNavigationState();
		const res = await requestAndroidBridge("ADMIN_PANEL_OPENED", {
			source: "bidirectional_test_pre_nav",
			navigationState: `${nav.pathname}${nav.search}${nav.hash || "#admin"}`
		}, timeoutMs);
		if (!(res?.ok === true || res?.ackEvent === "ADMIN_PANEL_OPENED" || res?.isAdminWebViewOpen === true || res?.isAuthorizedAdmin === true)) throw new Error(`Native host did not acknowledge ADMIN_PANEL_OPENED: ${JSON.stringify(res || {})}`);
		return `ACK received (isAdminWebViewOpen=${String(res?.isAdminWebViewOpen ?? true)}, count=${res?.adminOpenedAckCount ?? 1})`;
	});
	const savedPath = typeof window !== "undefined" ? `${window.location.pathname}${window.location.search}${window.location.hash}` : "/";
	await recordStep("navigation_state_change", "Simulate SPA Navigation State Change", async () => {
		if (typeof window === "undefined") throw new Error("Window unavailable");
		const testUrl = `${window.location.pathname}${window.location.search}#admin?bridgeNavTest=${Date.now()}`;
		window.history.pushState({
			tab: "admin",
			bridgeTest: true
		}, "", testUrl);
		window.dispatchEvent(new Event("hashchange"));
		window.dispatchEvent(new PopStateEvent("popstate", { state: {
			tab: "admin",
			bridgeTest: true
		} }));
		if (options?.onNavigate) await options.onNavigate();
		ensureBridgeMessageRelay();
		const afterNav = getCurrentNavigationState();
		return `Navigated to ${afterNav.pathname}${afterNav.hash}`;
	});
	await recordStep("admin_opened_post_nav", "Post-Nav ADMIN_PANEL_OPENED -> ACK", async () => {
		const nav = getCurrentNavigationState();
		const navPath = `${nav.pathname}${nav.search}${nav.hash}`;
		const res = await requestAndroidBridge("ADMIN_PANEL_OPENED", {
			source: "bidirectional_test_post_nav",
			navigationState: navPath
		}, timeoutMs);
		if (!(res?.ok === true || res?.ackEvent === "ADMIN_PANEL_OPENED" || res?.isAdminWebViewOpen === true)) throw new Error(`Post-nav ADMIN_PANEL_OPENED failed: ${JSON.stringify(res || {})}`);
		return `Native received post-nav ADMIN_PANEL_OPENED (${nav.hash || navPath})`;
	});
	await recordStep("close_admin_post_nav", "Post-Nav CLOSE_ADMIN_PANEL -> ACK", async () => {
		const nav = getCurrentNavigationState();
		const res = await requestAndroidBridge("CLOSE_ADMIN_PANEL", {
			dryRun: true,
			reason: "bidirectional_test_post_nav",
			navigationState: `${nav.pathname}${nav.search}${nav.hash}`
		}, timeoutMs);
		if (res?.ok !== true) throw new Error(`Post-nav CLOSE_ADMIN_PANEL failed: ${JSON.stringify(res || {})}`);
		return `Native received post-nav CLOSE_ADMIN_PANEL (ackEvent=${res?.ackEvent || "CLOSE_ADMIN_PANEL"})`;
	});
	if (typeof window !== "undefined") try {
		window.history.replaceState({ tab: "admin" }, "", savedPath);
	} catch {}
	return {
		ok: steps.every((s) => s.passed),
		transport,
		durationMs: Date.now() - startedAt,
		testedAt: Date.now(),
		steps
	};
}
//#endregion
//#region src/config.ts
/**
* =========================================================================
* 💌 CONFIGURATION - PERSONAL TOUCHES FOR KASHISH'S WORLD
* Edit the values below to customize name, dates, photos, and messages!
* =========================================================================
*/
var CONFIG = {
	name: "Kashish",
	birthday: "2026-12-17",
	birthdaySurprise: {
		targetYear: 2026,
		targetMonth: 12,
		targetDay: 16,
		targetHour: 23,
		targetMinute: 59,
		amazonGiftCardCode: "YOUR_AMAZON_GIFT_CARD_CODE",
		flipkartGiftCardCode: "YOUR_AMAZON_GIFT_CARD_CODE",
		forceUnlockForTesting: true,
		showTestResetButton: true
	},
	favouriteColour: "Lavender & Soft Rose Pink",
	favouriteFood: "Chocolate Strawberries & Creamy Pasta",
	favouriteSong: "Golden Hour - JVKE",
	entryPassword: "",
	entryLockHash: "",
	entryLockHint: "Hint: Ask to Jay",
	entryPlaceholder: "Enter secret password...",
	lockPhotoUrl: "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png",
	appName: "Kashish's World",
	shortName: "Kashish",
	appIconUrl: "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791191256/Royal_Purple_Eye_Portrait_Icon_vbflga.png",
	themeColor: "#11061b",
	backgroundColor: "#11061b",
	display: "standalone",
	orientation: "portrait",
	installButtonText: "Add to My Heart 💗",
	secretLetterHash: "",
	passwordHint: "",
	secretLetterMusicUrl: "",
	adminEmail: "jayshankar431@gmail.com",
	telegramBot: {
		enabled: true,
		token: "USED_SERVER_SIDE",
		chatId: "USED_SERVER_SIDE"
	},
	personalMessage: `I don't know how to explain what you mean to me,

because somehow you became more than just someone I talk to.

I didn't fall for you only because of your face, your smile, or the way you look.

I fell for your words, your little habits, your way of being,

and somehow, I even fell in love with your name.

Just seeing your name can make me smile.

Right now, we talk, we share things, and you're a part of my everyday life.

But sometimes I get scared thinking about the future.

What if one day our conversations become less, our lives change,

and we slowly become strangers who once knew everything about each other?

I don't know if that will ever happen,

but if it does, I know I'll still remember the little things about you that you may have forgotten.

I might remember something you said, a random conversation,

or a small moment that probably meant nothing to you but meant so much to me.

I don't expect you to love me the way I love you,

and I don't want you to feel guilty for that.

I just want you to know that what I feel for you is real.

You don't have to be mine for me to care about you.

I just feel lucky that I got to know you, talk to you, and have you in my life,

even for however long life allows.

And if someday we really do become strangers, I hope you remember one thing:

you were never just a person I talked to.

You were someone I loved with my whole heart.

No matter where life takes us, a small part of my heart will always remember you.

I love you, more than I can ever properly put into words.

And you once told me, “Never propose to me,” so I didn't.

I didn't make this website to propose to you or to ask you for anything.

I just had so many feelings inside me that I didn't know how to say them.

So I turned them into this little website instead.

Maybe I couldn't say everything to you with my voice,

so I let this website speak for my heart.`,
	compliments: [
		"Your smile has the rare power to brighten even the gloomiest afternoon.",
		"The kindness in your heart is a quiet strength that inspires everyone.",
		"Your laughter is genuinely my favorite sound in the whole world.",
		"You carry a calm, effortless grace that makes everyone around you feel at peace.",
		"Your eyes hold a warmth that makes conversations feel like safe harbors.",
		"You are thoughtful, observant, and deeply caring in ways words cannot capture.",
		"The world is simply softer, gentler, and more beautiful with you in it.",
		"Never forget how extraordinary you are, even on the days you doubt yourself."
	],
	musicUrl: ""
};
//#endregion
//#region src/siteContent.tsx
var import_jsx_runtime = require_jsx_runtime();
var DEFAULT_NAME_MEANINGS = [
	{
		char: "K",
		title: "Kindness",
		desc: "The quiet grace and empathy with which you treat every living soul around you."
	},
	{
		char: "A",
		title: "Adorable",
		desc: "The effortless charm in your smile and the sweet way your laugh rings out."
	},
	{
		char: "S",
		title: "Sunshine",
		desc: "Your sheer ability to brighten any overcast sky just by showing up."
	},
	{
		char: "H",
		title: "Heart of Gold",
		desc: "Pure, patient, and full of rare warmth that makes everyone feel cherished."
	},
	{
		char: "I",
		title: "Invaluable",
		desc: "A gem so rare in this universe that knowing you feels like the greatest lucky gift."
	},
	{
		char: "S",
		title: "Serene",
		desc: "The gentle peace and safe comfort you bring whenever we talk."
	},
	{
		char: "H",
		title: "Hope",
		desc: "A constant reminder that the world holds profound sweetness and magic."
	}
];
var DEFAULT_SAVED_SOUNDS = [
	{
		id: "default_chime",
		name: "Romantic Soft Chime (Default)",
		url: "https://assets.mixkit.co/active_storage/sfx/2869/2869-preview.mp3"
	},
	{
		id: "magic_bell",
		name: "Sweet Magic Bell",
		url: "https://assets.mixkit.co/active_storage/sfx/2354/2354-preview.mp3"
	},
	{
		id: "gentle_harp",
		name: "Gentle Harp Melody",
		url: "https://assets.mixkit.co/active_storage/sfx/2358/2358-preview.mp3"
	},
	{
		id: "urgent_ring",
		name: "Urgent Attention Tone",
		url: "https://assets.mixkit.co/active_storage/sfx/2868/2868-preview.mp3"
	}
];
var SITE_DEFAULTS = {
	name: CONFIG.name,
	birthday: CONFIG.birthday,
	favouriteSong: CONFIG.favouriteSong,
	favouriteColour: CONFIG.favouriteColour,
	homeMessage: "A private sanctuary crafted for every smile, memory, and quiet moment.",
	entryLockHint: "",
	entryPlaceholder: "",
	entryLockHash: "",
	entryPassword: "",
	installButtonText: CONFIG.installButtonText,
	passwordHint: "",
	personalMessage: CONFIG.personalMessage,
	compliments: CONFIG.compliments,
	nameMeanings: DEFAULT_NAME_MEANINGS,
	lockPhotoUrl: CONFIG.lockPhotoUrl,
	appIconUrl: CONFIG.appIconUrl,
	musicUrl: CONFIG.musicUrl,
	musicVolume: .9,
	musicEnabled: false,
	musicSessionId: 0,
	savedMusicTracks: [],
	secretLetterMusicUrl: "",
	hideDefaultGallery: false,
	dynamicSlots: {},
	customTabs: [],
	callPhoneNumber: "9817905531",
	savedSounds: DEFAULT_SAVED_SOUNDS,
	popupTemplates: [],
	cloudinaryCloudName: "dsfcu9y1h",
	cloudinaryUploadPreset: "",
	cloudinaryApiKey: "",
	cloudinaryGalleryFolder: "kashish-memories",
	features: {
		games: true,
		gallery: true,
		secretLetter: true,
		nameGame: true,
		theme: true,
		music: true,
		countdown: true,
		galleryUpload: true,
		hug: true,
		call: true,
		voiceNote: true
	},
	maintenanceMode: false,
	maintenanceMessage: "Currently updating your special world. Please download the latest update below to continue!",
	maintenanceLinkUrl: "",
	maintenanceLinkLabel: "Download Updated App (Kashishhh.apk) 💖",
	forceLock: false,
	apkUpdateRequired: false,
	apkAutoUpdateOnPush: true,
	apkLatestVersion: "3.2.0",
	apkDownloadUrl: "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk",
	apkUpdateTitle: "New Update Available for Kashishhh 💖",
	apkUpdateNotes: "A new version of your special app is ready! Please download & install the update below to continue.",
	apkApplyToWeb: false
};
var ALLOW_EMPTY_STRING_KEYS = /* @__PURE__ */ new Set([
	"entryPassword",
	"entryLockHash",
	"entryLockHint",
	"entryPlaceholder",
	"passwordHint",
	"secretLetterMusicUrl",
	"maintenanceLinkUrl",
	"cloudinaryUploadPreset",
	"cloudinaryApiKey"
]);
var ALLOW_EMPTY_ARRAY_KEYS = /* @__PURE__ */ new Set([
	"customTabs",
	"popupTemplates",
	"savedMusicTracks"
]);
function mergeSite(raw) {
	const out = { ...SITE_DEFAULTS };
	Object.keys(SITE_DEFAULTS).forEach((k) => {
		const v = raw[k];
		if (v === void 0 || v === null) return;
		if (typeof v === "string" && v.trim() === "" && !ALLOW_EMPTY_STRING_KEYS.has(k)) return;
		if (Array.isArray(v) && v.length === 0 && !ALLOW_EMPTY_ARRAY_KEYS.has(k)) return;
		Object.assign(out, { [k]: v });
	});
	if (raw.features) out.features = {
		...SITE_DEFAULTS.features,
		...raw.features
	};
	if (raw.entryLockHash && raw.entryLockHash.trim()) out.entryPassword = "";
	return out;
}
var SiteContext = (0, import_react.createContext)({
	site: SITE_DEFAULTS,
	overrides: {},
	ready: true
});
var SiteContentProvider = ({ children }) => {
	const [overrides, setOverrides] = (0, import_react.useState)(() => {
		try {
			if (typeof window !== "undefined" && window.localStorage) {
				const saved = window.localStorage.getItem("kashish_site_overrides");
				return saved ? JSON.parse(saved) : {};
			}
		} catch {}
		return {};
	});
	(0, import_react.useEffect)(() => {
		let unsubContent = null;
		let unsubSettings = null;
		let cancelled = false;
		let settingsSeq = 0;
		const cleanupDocListeners = () => {
			if (unsubContent) {
				unsubContent();
				unsubContent = null;
			}
			if (unsubSettings) {
				unsubSettings();
				unsubSettings = null;
			}
		};
		const unsubAuth = onAuthStateChanged(auth, (user) => {
			cleanupDocListeners();
			if (!user || cancelled) return;
			unsubContent = onSnapshot(doc(db, "content", "main"), (snap) => {
				if (snap.exists()) {
					const data = snap.data();
					setOverrides((prev) => {
						const next = {
							...prev,
							...data
						};
						try {
							window.localStorage.setItem("kashish_site_overrides", JSON.stringify(next));
						} catch {}
						return next;
					});
				}
			}, (err) => {
				console.error("[SiteContent] content/main sync error:", err?.message || err);
			});
			unsubSettings = onSnapshot(doc(db, "settings", "config"), async (snap) => {
				if (snap.exists()) {
					const seq = ++settingsSeq;
					const rawData = { ...snap.data() };
					const stateData = { ...rawData };
					if (stateData.musicUrl && (stateData.musicUrl.startsWith("firestore-chunked://") || stateData.musicUrl.startsWith("data:audio/"))) {
						const resolved = await resolveFirestoreMediaUrl(stateData.musicUrl);
						if (resolved) stateData.musicUrl = resolved;
					}
					if (cancelled || seq !== settingsSeq) return;
					setOverrides((prev) => {
						const nextState = {
							...prev,
							...stateData
						};
						try {
							const forStorage = {
								...prev,
								...rawData
							};
							window.localStorage.setItem("kashish_site_overrides", JSON.stringify(forStorage));
						} catch {}
						return nextState;
					});
				}
			}, (err) => {
				console.error("[SiteContent] settings/config sync error:", err?.message || err);
			});
		});
		return () => {
			cancelled = true;
			cleanupDocListeners();
			unsubAuth();
		};
	}, []);
	const value = (0, import_react.useMemo)(() => ({
		site: mergeSite(overrides),
		overrides,
		ready: true
	}), [overrides]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SiteContext.Provider, {
		value,
		children
	});
};
var useSite = () => (0, import_react.useContext)(SiteContext).site;
//#endregion
//#region src/audio.ts
var RomanticAudioEffects = class {
	playChime() {}
};
var romanticAudio = new RomanticAudioEffects();
//#endregion
//#region src/utils/perfTier.ts
/**
* Crisp GPU-composited liquid spring physics for modals, drawers, tabs, and cards.
*/
var LIQUID_SPRING = {
	type: "spring",
	stiffness: 320,
	damping: 28,
	mass: .8
};
var cachedPerfTier = null;
/**
* Detects device performance tier once at startup and stamps
* `document.documentElement.dataset.perf` to `"low"` or `"high"`.
*/
function detectAndApplyPerfTier() {
	if (typeof window === "undefined" || typeof document === "undefined") return "high";
	const prefersReducedMotion = typeof window.matchMedia === "function" && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
	const cores = typeof navigator !== "undefined" && typeof navigator.hardwareConcurrency === "number" ? navigator.hardwareConcurrency : void 0;
	const deviceMemory = typeof navigator !== "undefined" && typeof navigator.deviceMemory === "number" ? navigator.deviceMemory : void 0;
	const ua = typeof navigator !== "undefined" ? navigator.userAgent || "" : "";
	const isAndroidWebView = Boolean(window.AndroidApp) || /; wv\)/i.test(ua);
	const isCoarseMobile = typeof window.matchMedia === "function" && window.matchMedia("(pointer: coarse)").matches && window.innerWidth <= 900;
	const tier = prefersReducedMotion || isAndroidWebView || isCoarseMobile || cores !== void 0 && cores > 0 && cores <= 4 || deviceMemory !== void 0 && deviceMemory > 0 && deviceMemory <= 4 ? "low" : "high";
	cachedPerfTier = tier;
	document.documentElement.dataset.perf = tier;
	if (isAndroidWebView) document.documentElement.dataset.native = "true";
	return tier;
}
function getPerfTier() {
	if (cachedPerfTier) return cachedPerfTier;
	if (typeof document !== "undefined") {
		const existing = document.documentElement.dataset.perf;
		if (existing === "low" || existing === "high") {
			cachedPerfTier = existing;
			return existing;
		}
	}
	return detectAndApplyPerfTier();
}
function isLowPerfDevice() {
	return getPerfTier() === "low";
}
//#endregion
//#region src/components/BackgroundEffects.tsx
var BackgroundEffects = ({ isDarkMode, isPaused = false }) => {
	const canvasRef = (0, import_react.useRef)(null);
	const isDarkModeRef = (0, import_react.useRef)(isDarkMode);
	const isPausedRef = (0, import_react.useRef)(isPaused);
	const syncActiveRef = (0, import_react.useRef)(null);
	(0, import_react.useEffect)(() => {
		isDarkModeRef.current = isDarkMode;
	}, [isDarkMode]);
	(0, import_react.useEffect)(() => {
		isPausedRef.current = isPaused;
		syncActiveRef.current?.();
	}, [isPaused]);
	(0, import_react.useEffect)(() => {
		const canvas = canvasRef.current;
		if (!canvas) return;
		const ctx = canvas.getContext("2d", { alpha: true });
		if (!ctx) return;
		if (typeof window !== "undefined" && window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
		const lowPerf = isLowPerfDevice();
		let animationFrameId = null;
		let overlayLocked = false;
		let isScrolling = false;
		let scrollIdleTimer = null;
		let lastFrameTime = 0;
		const minFrameIntervalMs = lowPerf ? 80 : 35;
		const checkIsActive = () => !document.hidden && !Boolean(window.__kashishAppInBackground) && !isPausedRef.current && !overlayLocked && !isScrolling;
		let isVisible = checkIsActive();
		const dpr = lowPerf ? 1 : Math.min(typeof window !== "undefined" ? window.devicePixelRatio || 1 : 1, 1.5);
		let width = window.innerWidth;
		let height = window.innerHeight;
		const setupCanvas = () => {
			if (!canvas) return;
			width = window.innerWidth;
			height = window.innerHeight;
			canvas.width = Math.floor(width * dpr);
			canvas.height = Math.floor(height * dpr);
			canvas.style.width = `${width}px`;
			canvas.style.height = `${height}px`;
			ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
		};
		setupCanvas();
		const handleResize = () => {
			setupCanvas();
		};
		window.addEventListener("resize", handleResize, { passive: true });
		const syncAnimationState = (active) => {
			isVisible = active;
			if (!isVisible) {
				if (animationFrameId !== null) {
					cancelAnimationFrame(animationFrameId);
					animationFrameId = null;
				}
			} else if (animationFrameId === null) {
				lastTime = performance.now();
				animationFrameId = requestAnimationFrame(render);
			}
		};
		syncActiveRef.current = () => {
			syncAnimationState(checkIsActive());
		};
		const handleScrollActivity = () => {
			if (!isScrolling) {
				isScrolling = true;
				syncAnimationState(false);
			}
			if (scrollIdleTimer !== null) window.clearTimeout(scrollIdleTimer);
			scrollIdleTimer = window.setTimeout(() => {
				isScrolling = false;
				syncAnimationState(checkIsActive());
			}, 180);
		};
		const handleVisibilityChange = () => {
			syncAnimationState(checkIsActive());
		};
		const handleNativeBackgroundState = (ev) => {
			const detail = ev.detail;
			const inBg = Boolean(detail?.backgrounded ?? window.__kashishAppInBackground);
			syncAnimationState(!inBg && checkIsActive());
		};
		const handleOverlayPauseEvent = (ev) => {
			const detail = ev.detail;
			overlayLocked = Boolean(detail?.paused);
			syncAnimationState(checkIsActive());
		};
		const handleWindowBlur = () => {
			if (window.__kashishAppInBackground) syncAnimationState(false);
		};
		const handleWindowFocus = () => {
			syncAnimationState(checkIsActive());
		};
		window.addEventListener("scroll", handleScrollActivity, {
			passive: true,
			capture: true
		});
		document.addEventListener("visibilitychange", handleVisibilityChange);
		window.addEventListener("kashish-app-background-state", handleNativeBackgroundState);
		window.addEventListener("kashish-overlay-pause", handleOverlayPauseEvent);
		window.addEventListener("blur", handleWindowBlur);
		window.addEventListener("focus", handleWindowFocus);
		const particleCount = lowPerf ? width < 640 ? 6 : 10 : width < 640 ? 16 : 28;
		const particles = [];
		for (let i = 0; i < particleCount; i++) particles.push({
			x: Math.random() * width,
			y: Math.random() * height,
			size: Math.random() * 8 + 4,
			speedY: Math.random() * .9 + .35,
			speedX: (Math.random() - .5) * .25,
			opacity: Math.random() * .45 + .15,
			fadeSpeed: (Math.random() - .5) * .005,
			rotation: Math.random() * Math.PI * 2,
			rotSpeed: (Math.random() - .5) * .012,
			type: Math.random() > .45 ? "heart" : Math.random() > .5 ? "petal" : "sparkle"
		});
		const drawHeart = (c, x, y, s, color, alpha) => {
			c.globalAlpha = alpha;
			c.fillStyle = color;
			c.beginPath();
			const topCurveHeight = s * .3;
			c.moveTo(x, y + topCurveHeight);
			c.bezierCurveTo(x, y, x - s / 2, y, x - s / 2, y + topCurveHeight);
			c.bezierCurveTo(x - s / 2, y + (s + topCurveHeight) / 2, x, y + (s + topCurveHeight) / 1.4, x, y + s);
			c.bezierCurveTo(x, y + (s + topCurveHeight) / 1.4, x + s / 2, y + (s + topCurveHeight) / 2, x + s / 2, y + topCurveHeight);
			c.bezierCurveTo(x + s / 2, y, x, y, x, y + topCurveHeight);
			c.fill();
		};
		const drawPetal = (c, x, y, s, rot, color, alpha) => {
			c.globalAlpha = alpha;
			c.fillStyle = color;
			c.beginPath();
			c.ellipse(x, y, s * .35, s * .85, rot, 0, Math.PI * 2);
			c.fill();
		};
		const drawSparkle = (c, x, y, s, color, alpha) => {
			c.globalAlpha = alpha;
			c.fillStyle = color;
			c.beginPath();
			c.arc(x, y, s * .22, 0, Math.PI * 2);
			c.fill();
		};
		let themeMix = isDarkModeRef.current ? 1 : 0;
		const lerpChannel = (a, b, t) => Math.round(a + (b - a) * t);
		let lastTime = performance.now();
		const render = (currentTime) => {
			if (!isVisible || !checkIsActive()) {
				animationFrameId = null;
				return;
			}
			if (currentTime - lastFrameTime < minFrameIntervalMs) {
				animationFrameId = requestAnimationFrame(render);
				return;
			}
			lastFrameTime = currentTime;
			const elapsed = currentTime - lastTime;
			lastTime = currentTime;
			const dt = Math.min(elapsed / 16.67, 2.5);
			const targetMix = isDarkModeRef.current ? 1 : 0;
			if (Math.abs(targetMix - themeMix) > .002) themeMix += (targetMix - themeMix) * Math.min(1, .14 * dt);
			else themeMix = targetMix;
			ctx.clearRect(0, 0, width, height);
			const heartColor = `rgb(${lerpChannel(251, 244, themeMix)}, ${lerpChannel(113, 114, themeMix)}, ${lerpChannel(133, 182, themeMix)})`;
			const petalColor = `rgb(${lerpChannel(251, 232, themeMix)}, ${lerpChannel(207, 121, themeMix)}, ${lerpChannel(232, 249, themeMix)})`;
			const sparkleColor = `rgb(${lerpChannel(253, 254, themeMix)}, ${lerpChannel(224, 240, themeMix)}, ${lerpChannel(71, 138, themeMix)})`;
			for (let i = 0; i < particles.length; i++) {
				const p = particles[i];
				p.y += p.speedY * dt;
				p.x += p.speedX * dt;
				p.rotation += p.rotSpeed * dt;
				p.opacity += p.fadeSpeed * dt;
				if (p.opacity > .75 || p.opacity < .12) p.fadeSpeed = -p.fadeSpeed;
				if (p.y > height + 16) {
					p.y = -16;
					p.x = Math.random() * width;
				}
				if (p.x < -16) p.x = width + 16;
				if (p.x > width + 16) p.x = -16;
				if (p.type === "heart") drawHeart(ctx, p.x, p.y, p.size, heartColor, p.opacity);
				else if (p.type === "petal") drawPetal(ctx, p.x, p.y, p.size, p.rotation, petalColor, p.opacity * .65);
				else drawSparkle(ctx, p.x, p.y, p.size, sparkleColor, p.opacity);
			}
			ctx.globalAlpha = 1;
			animationFrameId = requestAnimationFrame(render);
		};
		if (isVisible) animationFrameId = requestAnimationFrame(render);
		return () => {
			syncActiveRef.current = null;
			if (animationFrameId !== null) cancelAnimationFrame(animationFrameId);
			if (scrollIdleTimer !== null) window.clearTimeout(scrollIdleTimer);
			window.removeEventListener("scroll", handleScrollActivity, true);
			window.removeEventListener("resize", handleResize);
			document.removeEventListener("visibilitychange", handleVisibilityChange);
			window.removeEventListener("kashish-app-background-state", handleNativeBackgroundState);
			window.removeEventListener("kashish-overlay-pause", handleOverlayPauseEvent);
			window.removeEventListener("blur", handleWindowBlur);
			window.removeEventListener("focus", handleWindowFocus);
		};
	}, []);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("canvas", {
		ref: canvasRef,
		"aria-hidden": "true",
		className: "fixed inset-0 pointer-events-none z-0",
		style: {
			opacity: isDarkMode ? .45 : .65,
			transform: "translate3d(0, 0, 0)"
		}
	});
};
//#endregion
//#region src/components/NostalgicLockScreen.tsx
var NostalgicLockScreen = ({ name, lockPhotoUrl, expectedPassword, hintText, onUnlock, isDarkMode, onToggleDarkMode, approvalStatus = "unauthenticated", currentUserEmail, currentUserName, onSignOutUser, isForceLocked = false, onForceLockPasscodeUnlock }) => {
	const [authMode, setAuthMode] = (0, import_react.useState)("signin");
	const [fullName, setFullName] = (0, import_react.useState)("");
	const [email, setEmail] = (0, import_react.useState)("");
	const [password, setPassword] = (0, import_react.useState)("");
	const [forcePasscodeInput, setForcePasscodeInput] = (0, import_react.useState)("");
	const [showPassword, setShowPassword] = (0, import_react.useState)(false);
	const [isLoading, setIsLoading] = (0, import_react.useState)(false);
	const [isShaking, setIsShaking] = (0, import_react.useState)(false);
	const [feedbackMessage, setFeedbackMessage] = (0, import_react.useState)("");
	const [successNotice, setSuccessNotice] = (0, import_react.useState)("");
	const [isSuccess, setIsSuccess] = (0, import_react.useState)(false);
	const [isDiaryFlipping, setIsDiaryFlipping] = (0, import_react.useState)(false);
	const [imgLoaded, setImgLoaded] = (0, import_react.useState)(false);
	const [imgError, setImgError] = (0, import_react.useState)(false);
	const [localApprovalStatus, setLocalApprovalStatus] = (0, import_react.useState)(null);
	const triggerUnlock = (displayName) => {
		setIsSuccess(true);
		setFeedbackMessage("");
		try {
			window.localStorage.setItem("kashish_unlocked_persist", "true");
			window.sessionStorage.setItem("kashishUnlocked", "true");
		} catch {}
		if (typeof window !== "undefined" && window.AndroidApp?.vibrate) window.AndroidApp.vibrate(40);
		else triggerHaptic(40);
		showNativeToast(`Welcome to ${name}'s World, ${displayName || name}! 💖`);
		if (typeof document !== "undefined" && document.activeElement instanceof HTMLElement) document.activeElement.blur();
		romanticAudio.playChime();
		setTimeout(() => {
			setIsDiaryFlipping(true);
		}, 350);
		setTimeout(() => {
			onUnlock();
		}, 800);
	};
	const formatFirebaseError = (err) => {
		switch (err?.code || "") {
			case "auth/invalid-email": return "Please enter a valid email address.";
			case "auth/user-not-found":
			case "auth/invalid-credential":
			case "auth/wrong-password": return "Incorrect email or password. Please verify your credentials or click \"Forgot Password?\".";
			case "auth/email-already-in-use": return "This email is already registered. Please sign in or reset your password.";
			case "auth/weak-password": return "Password must be at least 6 characters long.";
			case "auth/operation-not-allowed": return "Email/Password authentication is currently initializing. Please try again.";
			case "auth/too-many-requests": return "Too many attempts. Please wait a moment and try again.";
			default: return err?.message || "Authentication failed. Please try again.";
		}
	};
	const saveUserToFirestore = async (uid, userEmail, displayName, method, photoURL) => {
		if (userEmail?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase()) {
			try {
				await setDoc(doc(db, "users", uid), {
					uid,
					email: userEmail || "jayshankar431@gmail.com",
					displayName: displayName || "Admin (Jay)",
					photoURL: photoURL || "",
					authMethod: method,
					approved: true,
					status: "approved",
					role: "admin",
					lastLoginAt: serverTimestamp()
				}, { merge: true });
			} catch {}
			return "approved";
		}
		try {
			const userRef = doc(db, "users", uid);
			const snap = await getDoc(userRef);
			if (snap.exists()) {
				const data = snap.data();
				const currentStatus = data.approved === true || data.status === "approved" ? "approved" : data.status === "rejected" ? "rejected" : "pending";
				await setDoc(userRef, {
					uid,
					email: userEmail || data.email || "",
					displayName: displayName || data.displayName || userEmail?.split("@")[0] || name,
					photoURL: photoURL || data.photoURL || "",
					authMethod: method,
					lastLoginAt: serverTimestamp(),
					...data.approved === void 0 ? {
						approved: false,
						status: "pending",
						createdAt: Date.now()
					} : {}
				}, { merge: true });
				return currentStatus;
			} else {
				await setDoc(userRef, {
					uid,
					email: userEmail || "",
					displayName: displayName || userEmail?.split("@")[0] || "New User",
					photoURL: photoURL || "",
					authMethod: method,
					approved: false,
					status: "pending",
					createdAt: Date.now(),
					lastLoginAt: serverTimestamp()
				}, { merge: true });
				logNativeActivity(`⏳ Approval Pending for New User: <b>${userEmail || displayName}</b> (${method})`, true);
				return "pending";
			}
		} catch {
			return "pending";
		}
	};
	const handleAuthSubmit = async (e) => {
		e.preventDefault();
		if (isLoading || isSuccess) return;
		const trimmedEmail = email.trim();
		const trimmedPassword = password.trim();
		const trimmedName = fullName.trim();
		if (!trimmedEmail || !trimmedPassword) {
			setFeedbackMessage("Please enter both your email and password.");
			setIsShaking(true);
			setTimeout(() => setIsShaking(false), 600);
			return;
		}
		if (trimmedPassword.length < 6) {
			setFeedbackMessage("Password must be at least 6 characters long.");
			setIsShaking(true);
			setTimeout(() => setIsShaking(false), 600);
			return;
		}
		setIsLoading(true);
		setFeedbackMessage("");
		setSuccessNotice("");
		try {
			if (authMode === "signup") try {
				const userCredential = await createUserWithEmailAndPassword(auth, trimmedEmail, trimmedPassword);
				if (trimmedName) await updateProfile(userCredential.user, { displayName: trimmedName }).catch(() => {});
				const status = await saveUserToFirestore(userCredential.user.uid, userCredential.user.email, trimmedName || userCredential.user.displayName, "email_signup", userCredential.user.photoURL);
				if (status === "approved") {
					logNativeActivity(`✨ New Account Created: <b>${trimmedEmail}</b>`, true);
					triggerUnlock(trimmedName || userCredential.user.email?.split("@")[0]);
				} else {
					setLocalApprovalStatus(status);
					showNativeToast("Account created! Waiting for Admin approval 🔒");
				}
			} catch (signUpErr) {
				if (signUpErr?.code === "auth/email-already-in-use") try {
					const userCredential = await signInWithEmailAndPassword(auth, trimmedEmail, trimmedPassword);
					const status = await saveUserToFirestore(userCredential.user.uid, userCredential.user.email, userCredential.user.displayName, "email_signin", userCredential.user.photoURL);
					if (status === "approved") {
						logNativeActivity(`🔓 Signed In: <b>${trimmedEmail}</b>`, true);
						triggerUnlock(userCredential.user.displayName || userCredential.user.email?.split("@")[0]);
					} else {
						setLocalApprovalStatus(status);
						showNativeToast("Signed in! Waiting for Admin approval 🔒");
					}
					return;
				} catch {
					throw signUpErr;
				}
				else throw signUpErr;
			}
			else try {
				const userCredential = await signInWithEmailAndPassword(auth, trimmedEmail, trimmedPassword);
				const status = await saveUserToFirestore(userCredential.user.uid, userCredential.user.email, userCredential.user.displayName, "email_signin", userCredential.user.photoURL);
				if (status === "approved") {
					logNativeActivity(`🔓 Signed In: <b>${trimmedEmail}</b>`, true);
					triggerUnlock(userCredential.user.displayName || userCredential.user.email?.split("@")[0]);
				} else {
					setLocalApprovalStatus(status);
					showNativeToast("Signed in! Waiting for Admin approval 🔒");
				}
			} catch (signInErr) {
				if (signInErr?.code === "auth/invalid-credential" || signInErr?.code === "auth/user-not-found") try {
					const newCredential = await createUserWithEmailAndPassword(auth, trimmedEmail, trimmedPassword);
					const defaultName = trimmedEmail.split("@")[0];
					await updateProfile(newCredential.user, { displayName: defaultName }).catch(() => {});
					const status = await saveUserToFirestore(newCredential.user.uid, newCredential.user.email, defaultName, "email_auto_signup", newCredential.user.photoURL);
					if (status === "approved") {
						logNativeActivity(`✨ Account Created & Signed In: <b>${trimmedEmail}</b>`, true);
						triggerUnlock(defaultName);
					} else {
						setLocalApprovalStatus(status);
						showNativeToast("Account created! Waiting for Admin approval 🔒");
					}
					return;
				} catch (autoSignUpErr) {
					if (autoSignUpErr?.code === "auth/email-already-in-use") throw signInErr;
					throw autoSignUpErr;
				}
				throw signInErr;
			}
		} catch (err) {
			romanticAudio.playChime();
			setIsShaking(true);
			setTimeout(() => setIsShaking(false), 600);
			setFeedbackMessage(formatFirebaseError(err));
		} finally {
			setIsLoading(false);
		}
	};
	const handleForgotPassword = async () => {
		const trimmedEmail = email.trim();
		if (!trimmedEmail) {
			setFeedbackMessage("Enter your email address above first to reset your password.");
			setIsShaking(true);
			setTimeout(() => setIsShaking(false), 600);
			return;
		}
		setIsLoading(true);
		setFeedbackMessage("");
		setSuccessNotice("");
		try {
			await sendPasswordResetEmail(auth, trimmedEmail);
			setSuccessNotice(`Password reset link sent to ${trimmedEmail}! Check your inbox.`);
		} catch (err) {
			setFeedbackMessage(formatFirebaseError(err));
		} finally {
			setIsLoading(false);
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		style: {
			backgroundColor: "var(--bg)",
			color: "var(--text)",
			paddingTop: "max(1rem, env(safe-area-inset-top, 0px))",
			paddingBottom: "max(1rem, env(safe-area-inset-bottom, 0px))"
		},
		className: `fixed inset-0 z-50 overflow-y-auto min-h-[100vh] min-h-[100dvh] flex flex-col justify-between items-center px-3 sm:px-4 py-4 sm:py-6 transition-colors duration-300 select-none ${isDiaryFlipping ? "opacity-0 scale-95 transition-all duration-700" : ""}`,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "fixed inset-0 pointer-events-none z-0",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: { background: isDarkMode ? "radial-gradient(ellipse at center, transparent 40%, rgba(10, 4, 18, 0.7) 100%)" : "radial-gradient(ellipse at center, transparent 45%, rgba(107, 58, 82, 0.15) 100%)" },
					className: "absolute inset-0 transition-opacity duration-300"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "absolute top-0 left-0 right-0 h-16 flex items-center justify-around px-4 pointer-events-none opacity-90",
					children: [
						0,
						1,
						2,
						3,
						4,
						5,
						6,
						7
					].map((i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex flex-col items-center",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "w-0.5 h-3 bg-slate-400/40" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: {
								backgroundColor: i % 2 === 0 ? "#fde047" : "#f472b6",
								boxShadow: i % 2 === 0 ? "0 0 12px 3px rgba(253, 224, 71, 0.6)" : "0 0 12px 3px rgba(244, 114, 182, 0.6)"
							},
							className: "w-3.5 h-3.5 rounded-full animate-sparkle"
						})]
					}, i))
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
				className: "relative z-10 w-full max-w-md flex items-center justify-between pt-2",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-[var(--accent)]",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-3.5 h-3.5 text-amber-500 animate-sparkle" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "A Secret Haven" })]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					id: "kashish-theme-toggle-btn",
					onClick: (e) => onToggleDarkMode(e),
					title: isDarkMode ? "Switch Theme" : "Switch Theme",
					"aria-label": isDarkMode ? "Switch Theme" : "Switch Theme",
					style: {
						backgroundColor: "var(--card-subtle)",
						color: "var(--text)",
						borderColor: "var(--card-border)"
					},
					className: "min-h-[44px] min-w-[44px] p-2.5 rounded-full border transition-colors duration-300 flex items-center justify-center cursor-pointer shadow-xs active:scale-95",
					children: isDarkMode ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sun, { className: "w-5 h-5 text-amber-300" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Moon, { className: "w-5 h-5 text-[var(--accent)]" })
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("main", {
				className: "relative z-10 w-full max-w-sm my-auto text-center space-y-5 pt-3 pb-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "space-y-1",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h1", {
							style: {
								color: "var(--text)",
								textShadow: isDarkMode ? "0 0 20px rgba(244, 114, 182, 0.35)" : "0 0 16px rgba(214, 51, 108, 0.25)"
							},
							className: "font-serif text-3xl sm:text-4xl font-bold tracking-tight",
							children: [
								"Enter ",
								name,
								"'s World"
							]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							style: { color: "var(--text-soft)" },
							className: "text-xs sm:text-sm font-semibold italic",
							children: "\"Sign in or create your account to unlock this special diary.\""
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: `relative mx-auto w-44 sm:w-52 transition-transform duration-500 ${isShaking ? "animate-shake" : ""}`,
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: {
								backgroundColor: isDarkMode ? "#f472b6" : "#f3c6d6",
								boxShadow: "0 2px 6px rgba(0,0,0,0.15)",
								transform: "translateX(-50%) rotate(-2deg)"
							},
							className: "absolute -top-3 left-1/2 w-24 h-5 rounded-xs opacity-90 z-20 pointer-events-none border border-white/40",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "w-full h-full flex items-center justify-center opacity-40 text-[8px] font-bold tracking-widest uppercase",
								children: "• MEMORY •"
							})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: {
								backgroundColor: "var(--card-solid)",
								borderColor: "var(--card-border)",
								boxShadow: "0 15px 35px var(--shadow-color)"
							},
							className: `p-3 pb-4 rounded-2xl border-2 transition-colors duration-300 transform rotate-1 ${isSuccess ? "rotate-y-180 scale-105 transition-transform duration-700" : "hover:rotate-0"}`,
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								style: {
									backgroundColor: "var(--card-subtle)",
									borderColor: "var(--card-border)"
								},
								className: "relative aspect-square w-full rounded-xl border flex flex-col items-center justify-center overflow-hidden p-2 shadow-inner",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: { backgroundColor: "var(--accent)" },
									className: `absolute w-32 h-32 rounded-full blur-2xl opacity-25 pointer-events-none ${isSuccess ? "animate-pulse opacity-50 scale-125 transition-all duration-700" : ""}`
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "relative z-20 flex items-center justify-center",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `relative w-[130px] h-[130px] sm:w-[155px] sm:h-[155px] rounded-full p-1 border-2 border-amber-400/90 shadow-[0_0_25px_rgba(244,114,182,0.6)] transition-all duration-500 ${isSuccess ? "animate-heartbeat shadow-[0_0_45px_rgba(251,191,36,0.9)] border-amber-300" : "animate-pulse"}`,
										children: [
											!imgError && lockPhotoUrl ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "relative w-full h-full rounded-full overflow-hidden bg-rose-200/30",
												children: [!imgLoaded && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "absolute inset-0 bg-gradient-to-r from-rose-300/30 via-pink-200/50 to-rose-300/30 animate-pulse rounded-full" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
													src: lockPhotoUrl,
													alt: name,
													onLoad: () => setImgLoaded(true),
													onError: () => setImgError(true),
													className: `w-full h-full object-cover object-center rounded-full transition-opacity duration-500 ${imgLoaded ? "opacity-100" : "opacity-0"}`
												})]
											}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												style: { backgroundColor: "var(--accent)" },
												className: "w-full h-full rounded-full flex flex-col items-center justify-center border-2 border-white/60 text-white shadow-lg",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
													className: "text-2xl select-none",
													children: "👑"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-5 h-5 fill-white text-white mt-1" })]
											}),
											isSuccess && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "absolute inset-0 pointer-events-none z-40 flex items-center justify-center",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-12 h-12 text-amber-300 animate-spin-slow drop-shadow-[0_0_15px_rgba(251,191,36,1)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "absolute inset-0 bg-amber-300/20 rounded-full animate-ping" })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "absolute -bottom-1 -right-1 z-30 flex flex-col items-center",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
													className: "text-[10px] -mb-1 select-none animate-bounce drop-shadow-md",
													children: "👑"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													style: {
														backgroundColor: isSuccess ? "#10b981" : "var(--accent)",
														boxShadow: isSuccess ? "0 0 15px rgba(16, 185, 129, 0.8)" : "0 0 12px rgba(214, 51, 108, 0.7)"
													},
													className: "w-8 h-8 rounded-full border-2 border-white flex items-center justify-center text-white transition-all duration-500",
													children: isSuccess ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LockOpen, { className: "w-3.5 h-3.5 animate-sparkle" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3.5 h-3.5 fill-white text-white" })
												})]
											})
										]
									})
								})]
							})
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: {
							backgroundColor: "var(--card-solid)",
							borderColor: "var(--card-border)",
							boxShadow: "0 8px 25px var(--shadow-color)"
						},
						className: "p-5 sm:p-6 rounded-2xl border-2 space-y-4 transition-all text-left",
						children: isForceLocked && approvalStatus === "approved" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-4 text-center py-2 animate-fade-in",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "mx-auto w-14 h-14 rounded-2xl flex items-center justify-center border border-rose-500/30 bg-rose-500/10 text-rose-500",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Lock, { className: "w-7 h-7" })
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "space-y-1.5",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
										style: { color: "var(--text)" },
										className: "font-serif text-xl sm:text-2xl font-bold",
										children: "Diary Locked by Admin"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										style: { color: "var(--text-soft)" },
										className: "text-xs sm:text-sm font-medium leading-relaxed",
										children: expectedPassword?.trim() ? `Enter the secret unlock passcode to reopen ${name}'s World, or wait for Admin to unlock it live.` : `Admin has temporarily locked ${name}'s World. It will reopen automatically as soon as Admin unlocks it.`
									})]
								}),
								expectedPassword?.trim() && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
									onSubmit: (e) => {
										e.preventDefault();
										if (forcePasscodeInput.trim().toLowerCase() === expectedPassword.trim().toLowerCase()) {
											setFeedbackMessage("");
											romanticAudio.playChime();
											showNativeToast(`Unlocked ${name}'s World! 💖`);
											onForceLockPasscodeUnlock?.();
										} else {
											setFeedbackMessage("Incorrect passcode. Please try again.");
											setIsShaking(true);
											setTimeout(() => setIsShaking(false), 600);
										}
									},
									className: "space-y-3 text-left",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "relative",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)(KeyRound, {
													style: { color: "var(--text-soft)" },
													className: "w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: showPassword ? "text" : "password",
													placeholder: hintText || "Enter secret unlock passcode",
													value: forcePasscodeInput,
													onChange: (e) => {
														setForcePasscodeInput(e.target.value);
														setFeedbackMessage("");
													},
													style: {
														backgroundColor: "var(--card-subtle)",
														borderColor: "var(--card-border)",
														color: "var(--text)"
													},
													className: "w-full min-h-[46px] pl-10 pr-11 py-2.5 rounded-xl border text-sm font-semibold focus:outline-hidden focus:ring-2 focus:ring-[var(--accent)] transition-all"
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: () => setShowPassword(!showPassword),
													"aria-label": showPassword ? "Hide passcode" : "Show passcode",
													style: { color: "var(--text-soft)" },
													className: "absolute right-1 top-1/2 -translate-y-1/2 min-h-[44px] min-w-[44px] flex items-center justify-center hover:text-[var(--accent)] cursor-pointer",
													children: showPassword ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(EyeOff, { className: "w-4 h-4" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Eye, { className: "w-4 h-4" })
												})
											]
										}),
										feedbackMessage && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "#e11d48" },
											className: "text-xs font-bold text-center px-2 py-1.5 rounded-lg bg-rose-500/10 border border-rose-500/20",
											children: feedbackMessage
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "submit",
											className: "theme-btn-accent w-full min-h-[46px] px-5 py-2.5 rounded-xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer active:scale-[0.98]",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LockOpen, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Unlock with Passcode" })]
										})
									]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									onClick: () => {
										if (onSignOutUser) onSignOutUser();
										else auth.signOut().catch(() => {});
									},
									style: {
										backgroundColor: "var(--card-subtle)",
										borderColor: "var(--card-border)",
										color: "var(--text)"
									},
									className: "w-full min-h-[44px] px-4 py-2.5 rounded-xl border text-xs sm:text-sm font-bold flex items-center justify-center gap-2 cursor-pointer hover:opacity-90 active:scale-[0.98] transition-all",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LogOut, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Sign Out / Switch Account" })]
								})
							]
						}) : (approvalStatus === "pending" || approvalStatus === "rejected" || localApprovalStatus === "pending" || localApprovalStatus === "rejected") && (currentUserEmail || auth.currentUser?.email) ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-4 text-center py-2 animate-fade-in",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "mx-auto w-14 h-14 rounded-2xl flex items-center justify-center border border-rose-500/30 bg-rose-500/10 text-rose-500",
									children: approvalStatus === "rejected" || localApprovalStatus === "rejected" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ShieldAlert, { className: "w-7 h-7" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Clock, { className: "w-7 h-7 animate-spin-slow" })
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "space-y-1.5",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
										style: { color: "var(--text)" },
										className: "font-serif text-xl sm:text-2xl font-bold",
										children: approvalStatus === "rejected" || localApprovalStatus === "rejected" ? "Access Declined by Admin" : "Waiting for Admin Approval"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										style: { color: "var(--text-soft)" },
										className: "text-xs sm:text-sm font-medium leading-relaxed",
										children: approvalStatus === "rejected" || localApprovalStatus === "rejected" ? "Admin has restricted or declined access for this account. Please contact Jay or sign in with an approved account." : `Your account has been registered! You will automatically enter ${name}'s World as soon as the Admin approves your request.`
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: "var(--card-subtle)",
										borderColor: "var(--card-border)"
									},
									className: "p-3 rounded-xl border text-left space-y-1",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "text-[11px] font-semibold uppercase tracking-wider text-[var(--text-soft)]",
											children: "Signed In Account"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "text-sm font-bold text-[var(--text)] truncate",
											children: currentUserName || auth.currentUser?.displayName || "New User"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "text-xs text-[var(--text-soft)] truncate",
											children: currentUserEmail || auth.currentUser?.email
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "pt-1 flex items-center gap-1.5 text-[11px] font-bold text-amber-500",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
												"Status:",
												" ",
												approvalStatus === "rejected" || localApprovalStatus === "rejected" ? "Blocked / Declined" : "Pending Admin Approval (Live Sync Active)"
											] })
										})
									]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "space-y-2 pt-1",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											setLocalApprovalStatus(null);
											if (onSignOutUser) onSignOutUser();
											else auth.signOut().catch(() => {});
										},
										style: {
											backgroundColor: "var(--card-subtle)",
											borderColor: "var(--card-border)",
											color: "var(--text)"
										},
										className: "w-full min-h-[44px] px-4 py-2.5 rounded-xl border text-xs sm:text-sm font-bold flex items-center justify-center gap-2 cursor-pointer hover:opacity-90 active:scale-[0.98] transition-all",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LogOut, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Sign Out / Use Another Account" })]
									})
								})
							]
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							style: {
								backgroundColor: "var(--card-subtle)",
								borderColor: "var(--card-border)"
							},
							className: "grid grid-cols-2 p-1 rounded-xl border gap-1",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => {
									setAuthMode("signin");
									setFeedbackMessage("");
									setSuccessNotice("");
								},
								className: `py-2.5 px-3 rounded-lg text-xs sm:text-sm font-bold flex items-center justify-center gap-1.5 transition-all cursor-pointer ${authMode === "signin" ? "bg-gradient-to-r from-rose-500 to-pink-500 text-white shadow-sm" : "text-[var(--text-soft)] hover:text-[var(--text)]"}`,
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LogIn, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Sign In" })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => {
									setAuthMode("signup");
									setFeedbackMessage("");
									setSuccessNotice("");
								},
								className: `py-2.5 px-3 rounded-lg text-xs sm:text-sm font-bold flex items-center justify-center gap-1.5 transition-all cursor-pointer ${authMode === "signup" ? "bg-gradient-to-r from-rose-500 to-pink-500 text-white shadow-sm" : "text-[var(--text-soft)] hover:text-[var(--text)]"}`,
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(UserPlus, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Sign Up" })]
							})]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
							onSubmit: handleAuthSubmit,
							className: "space-y-3",
							children: [
								authMode === "signup" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "relative",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(User, {
										style: { color: "var(--text-soft)" },
										className: "w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "text",
										placeholder: "Your Name (e.g. Kashish)",
										value: fullName,
										disabled: isLoading || isSuccess,
										onChange: (e) => {
											setFullName(e.target.value);
											setFeedbackMessage("");
										},
										style: {
											backgroundColor: "var(--card-subtle)",
											borderColor: "var(--card-border)",
											color: "var(--text)"
										},
										className: "w-full min-h-[46px] pl-10 pr-4 py-2.5 rounded-xl border text-sm font-semibold focus:outline-hidden focus:ring-2 focus:ring-[var(--accent)] transition-all disabled:opacity-60"
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "relative",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Mail, {
										style: { color: "var(--text-soft)" },
										className: "w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "email",
										required: true,
										autoComplete: "email",
										placeholder: "Email Address",
										value: email,
										disabled: isLoading || isSuccess,
										onChange: (e) => {
											setEmail(e.target.value);
											setFeedbackMessage("");
											setSuccessNotice("");
										},
										style: {
											backgroundColor: "var(--card-subtle)",
											borderColor: "var(--card-border)",
											color: "var(--text)"
										},
										className: "w-full min-h-[46px] pl-10 pr-4 py-2.5 rounded-xl border text-sm font-semibold focus:outline-hidden focus:ring-2 focus:ring-[var(--accent)] transition-all disabled:opacity-60"
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "relative",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Lock, {
											style: { color: "var(--text-soft)" },
											className: "w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
											type: showPassword ? "text" : "password",
											required: true,
											autoComplete: authMode === "signup" ? "new-password" : "current-password",
											placeholder: authMode === "signup" ? "Create Password (min 6 chars)" : "Enter Password",
											value: password,
											disabled: isLoading || isSuccess,
											onChange: (e) => {
												setPassword(e.target.value);
												setFeedbackMessage("");
											},
											style: {
												backgroundColor: "var(--card-subtle)",
												borderColor: "var(--card-border)",
												color: "var(--text)"
											},
											className: "w-full min-h-[46px] pl-10 pr-11 py-2.5 rounded-xl border text-sm font-semibold focus:outline-hidden focus:ring-2 focus:ring-[var(--accent)] transition-all disabled:opacity-60"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => setShowPassword(!showPassword),
											title: showPassword ? "Hide password" : "Show password",
											"aria-label": showPassword ? "Hide password" : "Show password",
											style: { color: "var(--text-soft)" },
											className: "absolute right-1 top-1/2 -translate-y-1/2 min-h-[44px] min-w-[44px] flex items-center justify-center hover:text-[var(--accent)] cursor-pointer",
											children: showPassword ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(EyeOff, { className: "w-4 h-4" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Eye, { className: "w-4 h-4" })
										})
									]
								}),
								authMode === "signin" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "flex justify-end",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: handleForgotPassword,
										disabled: isLoading,
										className: "text-xs font-semibold text-[var(--accent)] hover:underline flex items-center gap-1 cursor-pointer",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(KeyRound, { className: "w-3 h-3" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Forgot Password?" })]
									})
								}),
								feedbackMessage && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									style: { color: "#e11d48" },
									className: "text-xs font-bold text-center px-2 py-1.5 rounded-lg bg-rose-500/10 border border-rose-500/20 animate-fade-in",
									children: feedbackMessage
								}),
								successNotice && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "text-xs font-bold text-emerald-500 text-center px-2 py-1.5 rounded-lg bg-emerald-500/10 border border-emerald-500/20 animate-fade-in",
									children: successNotice
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "submit",
									disabled: isLoading || isSuccess,
									className: "theme-btn-accent w-full min-h-[48px] px-6 py-3 rounded-xl text-sm font-bold flex items-center justify-center gap-2 cursor-pointer active:scale-[0.98] disabled:opacity-50 select-none",
									children: isLoading ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-4 h-4 animate-spin" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: authMode === "signup" ? "Creating Account..." : "Signing In..." })] }) : authMode === "signup" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(UserPlus, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Create Account & Enter" })] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LogIn, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Sign In & Open Diary" })] })
								})
							]
						})] })
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("footer", {
				className: "relative z-10 w-full text-center pb-2 space-y-1",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text-soft)" },
					className: "font-serif text-xl sm:text-2xl font-bold",
					children: "Made with love, just for you."
				})
			})
		]
	});
};
//#endregion
//#region src/components/Navbar.tsx
var Navbar = (0, import_react.memo)(({ name, activeTab, onSelectTab, isDarkMode, onToggleDarkMode, currentTheme = "default", onOpenThemeModal, onReopenEnvelope, onShowAdmin }) => {
	const isSubRoom = activeTab !== "home" && activeTab !== "melodies" && activeTab !== "rooms";
	const handleBrandClick = () => {
		triggerHaptic(30);
		onSelectTab("home");
		window.scrollTo(0, 0);
	};
	const handleBackClick = () => {
		triggerHaptic(30);
		onSelectTab(isSubRoom ? "rooms" : "home");
		window.scrollTo(0, 0);
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("header", {
		style: {
			backgroundColor: "var(--nav-bg)",
			borderColor: "var(--card-border)",
			color: "var(--text)",
			paddingTop: "env(safe-area-inset-top, 0px)",
			transform: "translate3d(0, 0, 0)",
			backfaceVisibility: "hidden",
			contain: "layout style paint",
			overscrollBehavior: "none",
			touchAction: "manipulation"
		},
		className: "fixed top-0 left-0 right-0 z-[90] w-full border-b shadow-xs select-none",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "max-w-5xl mx-auto px-2 sm:px-4 h-14 flex items-center justify-between gap-1.5 sm:gap-2 flex-nowrap",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center gap-1.5 sm:gap-2 min-w-0 flex-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
					type: "button",
					onClick: handleBrandClick,
					style: {
						backgroundColor: "var(--card-subtle)",
						borderColor: "var(--card-border)",
						color: "var(--text)"
					},
					className: "flex items-center gap-1.5 sm:gap-2 pl-1 pr-3 sm:pl-1.5 sm:pr-3.5 h-9 rounded-full border shadow-xs group text-left cursor-pointer touch-manipulation select-none min-w-0 max-w-full hover:border-amber-400/60 active:scale-[0.98]",
					"aria-label": `${name}'s World home`,
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "w-6 h-6 sm:w-7 sm:h-7 rounded-full border-2 border-amber-400 overflow-hidden shrink-0 flex items-center justify-center bg-black relative",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
							src: "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_128/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png",
							alt: "Logo",
							width: 28,
							height: 28,
							decoding: "async",
							className: "w-full h-full object-cover",
							onError: (e) => {
								const target = e.target;
								if (!target.dataset.triedSvg) {
									target.dataset.triedSvg = "true";
									target.src = "/assets/golden_gaze_logo.svg";
								}
							}
						})
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "min-w-0 flex items-center",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
							style: { color: "var(--text)" },
							className: "font-serif font-bold text-[13px] sm:text-sm tracking-tight leading-none whitespace-nowrap truncate block group-hover:text-amber-500",
							children: [name, "'s World"]
						})
					})]
				}), isSubRoom && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
					type: "button",
					onClick: handleBackClick,
					className: "flex items-center gap-1 px-2.5 sm:px-3 h-9 rounded-full border text-[11px] sm:text-xs font-bold cursor-pointer active:scale-95 shadow-xs shrink-0 whitespace-nowrap",
					style: {
						backgroundColor: "var(--card-subtle)",
						borderColor: "var(--card-border)",
						color: "var(--accent)"
					},
					title: "Back to Rooms",
					"aria-label": "Back to Rooms",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowLeft, { className: "w-3.5 h-3.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Rooms" })]
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center gap-1.5 shrink-0 flex-nowrap",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					id: "kashish-theme-toggle-btn",
					onClick: (e) => {
						triggerHaptic(30);
						onToggleDarkMode(e);
					},
					title: "Switch Theme",
					"aria-label": "Quick switch theme",
					style: {
						backgroundColor: "var(--card-subtle)",
						color: "var(--text)",
						borderColor: "var(--card-border)"
					},
					className: "w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer shadow-xs active:scale-95 shrink-0",
					children: isDarkMode ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sun, { className: "w-4 h-4 sm:w-5 sm:h-5 text-amber-300" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Moon, { className: "w-4 h-4 sm:w-5 sm:h-5 text-[var(--accent)]" })
				}), auth.currentUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase() && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
					type: "button",
					onClick: () => {
						triggerHaptic(50);
						onShowAdmin();
					},
					title: "Admin Panel",
					"aria-label": "Admin Panel",
					style: {
						backgroundColor: "var(--card-subtle)",
						color: "var(--text)",
						borderColor: "var(--card-border)"
					},
					className: "w-9 h-9 sm:w-auto sm:px-2.5 rounded-full border text-[11px] sm:text-xs font-semibold flex items-center justify-center gap-1 cursor-pointer shadow-xs active:scale-95 shrink-0 border-amber-400/50",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ShieldCheck, { className: "w-3.5 h-3.5 text-amber-500 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "hidden md:inline text-amber-600 dark:text-amber-400",
						children: "Admin"
					})]
				})]
			})]
		})
	});
});
//#endregion
//#region src/dynamicSlots.ts
var import_react_dom = require_react_dom();
var VALID_BLOCK_TYPES = /* @__PURE__ */ new Set([
	"text",
	"image",
	"gallery",
	"video",
	"button",
	"music",
	"countdown",
	"letter",
	"quote",
	"card",
	"banner",
	"link"
]);
//#endregion
//#region src/utils/CloudinarySyncManager.ts
var DEFAULT_CLOUDINARY_GALLERY_FOLDER = "kashish-memories";
function formatReadableCaption(publicId, customCaption, displayName) {
	if (customCaption && customCaption.trim()) return customCaption.trim();
	const readable = (displayName || publicId.split("/").pop() || "Memory of Kashish").trim().replace(/\.[a-zA-Z0-9]+$/, "").replace(/_[a-z0-9]{6}$/i, "").replace(/[-_]+/g, " ").trim();
	if (!readable || /^(img|dsc|vid|pxl|whatsapp|screenshot|photo|image|upload|test)\b/i.test(readable) || /^\d+$/.test(readable)) return "Sweet memory of Kashish 💖";
	return readable;
}
/**
* Utility class that interacts with the Cloudinary API (via server proxy, native Android bridge,
* and client-side resource list endpoint) to fetch and synchronize photos from the
* `'kashish-memories'` folder into the GallerySection.
*/
var CloudinarySyncManager = class CloudinarySyncManager {
	static {
		this.DEFAULT_FOLDER = DEFAULT_CLOUDINARY_GALLERY_FOLDER;
	}
	/**
	* Returns any locally cached photos for the target Cloudinary folder for instant initial render.
	*/
	static getCachedPhotos(folderName = DEFAULT_CLOUDINARY_GALLERY_FOLDER) {
		const cleanFolder = folderName.trim().replace(/^\/+|\/+$/g, "") || "kashish-memories";
		try {
			if (typeof window !== "undefined" && window.localStorage) {
				const raw = window.localStorage.getItem(`kashish_cloudinary_folder_cache_${cleanFolder}`);
				if (raw) {
					const parsed = JSON.parse(raw);
					if (Array.isArray(parsed)) return parsed;
				}
			}
		} catch {}
		return [];
	}
	/**
	* Injects responsive Cloudinary optimization transforms (`f_auto,q_auto,w_<width>`)
	* on `res.cloudinary.com/.../image/upload/...` URLs if not already transformed,
	* preventing low-end phones from decoding raw 4K photos into RAM.
	*/
	static getOptimizedImageUrl(url, maxWidth = 800) {
		if (!url || !url.includes("res.cloudinary.com") || !url.includes("/image/upload/")) return url;
		const firstSegment = (url.split("/image/upload/")[1] || "").split("/")[0] || "";
		if (/(?:^|,)(?:f_auto|q_auto|w_\d+|c_(?:fill|crop|thumb|scale|limit|fit))/.test(firstSegment)) return url;
		return url.replace("/image/upload/", `/image/upload/f_auto,q_auto,w_${maxWidth}/`);
	}
	/**
	* Generates an optimized 1:1 square Cloudinary transformation URL when applicable,
	* while preserving original non-Cloudinary or video URLs.
	*/
	static getSquareImageUrl(url, size = 800) {
		if (!url || !url.includes("res.cloudinary.com") || !url.includes("/image/upload/")) return url;
		const firstSegment = (url.split("/image/upload/")[1] || "").split("/")[0] || "";
		if (/(?:^|,)(?:c_(?:fill|crop|thumb|scale|limit|fit)|w_\d+|f_auto|q_auto)/.test(firstSegment)) return url;
		return url.replace("/image/upload/", `/image/upload/c_fill,g_auto,w_${size},h_${size},q_auto,f_auto/`);
	}
	/**
	* Fetches photos and videos from the specified Cloudinary folder (defaults to `'kashish-memories'`)
	* and synchronizes them with Firestore and local cache.
	*/
	static async fetchPhotosFromFolder(folderName = DEFAULT_CLOUDINARY_GALLERY_FOLDER, overrideConfig) {
		const runtimeCfg = getCloudinaryRuntimeConfig();
		const cloudName = (overrideConfig?.cloudName ?? runtimeCfg.cloudName).trim();
		const cleanFolder = (folderName || overrideConfig?.galleryFolder || runtimeCfg.galleryFolder || "kashish-memories").trim().replace(/^\/+|\/+$/g, "") || "kashish-memories";
		if (!cloudName) return {
			items: [],
			folder: cleanFolder,
			syncedToFirestore: 0
		};
		let rawResources = [];
		try {
			const params = new URLSearchParams({
				cloudName,
				folder: cleanFolder
			});
			const resp = await fetch(`/api/cloudinary-folder?${params.toString()}`, { cache: "no-store" });
			if (resp.ok) {
				const data = await resp.json();
				if (Array.isArray(data?.resources) && data.resources.length > 0) rawResources = data.resources;
			}
		} catch {}
		if (rawResources.length === 0 && typeof window !== "undefined" && (typeof window.AndroidApp?.fetchCloudinaryFolderAsync === "function" || typeof window.AndroidApp?.fetchCloudinaryFolder === "function")) try {
			const rawJson = typeof window.AndroidApp?.fetchCloudinaryFolderAsync === "function" ? await new Promise((resolve) => {
				const reqId = `cld_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
				const prev = window.__kashishResolveNativeReq;
				const timer = window.setTimeout(() => resolve("{}"), 8e3);
				window.__kashishResolveNativeReq = (id, payload) => {
					if (id === reqId) {
						window.clearTimeout(timer);
						window.__kashishResolveNativeReq = prev;
						resolve(payload || "{}");
					} else if (typeof prev === "function") prev(id, payload);
				};
				window.AndroidApp.fetchCloudinaryFolderAsync(reqId, cloudName, cleanFolder);
			}) : window.AndroidApp.fetchCloudinaryFolder(cloudName, cleanFolder);
			if (rawJson) {
				const parsed = JSON.parse(rawJson);
				rawResources = (Array.isArray(parsed?.resources) ? parsed.resources : []).map((r) => {
					const publicId = String(r?.public_id || "").trim();
					if (!publicId) return null;
					const resType = r?.resource_type === "video" ? "video" : "image";
					const format = String(r?.format || (resType === "video" ? "mp4" : "jpg")).trim();
					const version = r?.version ? `v${r.version}/` : "";
					const url = r?.secure_url || `https://res.cloudinary.com/${encodeURIComponent(cloudName)}/${resType}/upload/${version}${publicId}.${format}`;
					const customCaption = r?.context?.custom?.caption || r?.context?.custom?.alt || r?.context?.caption || "";
					const createdAt = r?.created_at ? new Date(r.created_at).getTime() || Date.now() : Date.now();
					return {
						publicId,
						url,
						resourceType: resType,
						caption: formatReadableCaption(publicId, customCaption, r?.display_name || r?.filename),
						createdAt
					};
				}).filter(Boolean);
			}
		} catch {}
		if (rawResources.length === 0) {
			const candidateFolders = cleanFolder === "kashish-memories" ? [DEFAULT_CLOUDINARY_GALLERY_FOLDER, "memories_of_kashish"] : [cleanFolder];
			for (const folderCandidate of candidateFolders) try {
				const pubResp = await fetch(`https://res.cloudinary.com/${encodeURIComponent(cloudName)}/image/list/${encodeURIComponent(folderCandidate)}.json`, { cache: "no-store" });
				if (pubResp.ok) {
					const pubData = await pubResp.json();
					const list = Array.isArray(pubData?.resources) ? pubData.resources : [];
					if (list.length > 0) {
						rawResources = list.map((r) => {
							const publicId = String(r?.public_id || "").trim();
							if (!publicId) return null;
							const resType = r?.resource_type === "video" ? "video" : "image";
							const format = String(r?.format || "jpg").trim();
							const version = r?.version ? `v${r.version}/` : "";
							const url = `https://res.cloudinary.com/${encodeURIComponent(cloudName)}/${resType}/upload/${version}${publicId}.${format}`;
							const customCaption = r?.context?.custom?.caption || r?.context?.custom?.alt || "";
							const createdAt = r?.created_at ? new Date(r.created_at).getTime() || Date.now() : Date.now();
							return {
								publicId,
								url,
								resourceType: resType,
								caption: formatReadableCaption(publicId, customCaption),
								createdAt
							};
						}).filter(Boolean);
						break;
					}
				}
			} catch {}
		}
		const items = rawResources.map((r) => ({
			id: `cld-${r.publicId.replace(/[^a-zA-Z0-9_-]/g, "_")}`,
			url: r.url,
			storagePath: `cloudinary:${r.publicId}`,
			cloudinaryPublicId: r.publicId,
			resourceType: r.resourceType,
			caption: r.caption,
			timestamp: r.createdAt,
			likes: 1,
			isCurated: true,
			type: "curated"
		}));
		let syncedToFirestore = 0;
		if (items.length > 0) {
			try {
				if (typeof window !== "undefined" && window.localStorage) window.localStorage.setItem(`kashish_cloudinary_folder_cache_${cleanFolder}`, JSON.stringify(items));
			} catch {}
			try {
				const snap = await getDocs(query(collection(db, "media"), where("category", "==", "Gallery")));
				const existingByPublicId = /* @__PURE__ */ new Map();
				const existingFolderDocs = /* @__PURE__ */ new Map();
				snap.forEach((docSnap) => {
					const d = docSnap.data();
					const pid = d.cloudinaryPublicId || (typeof d.storagePath === "string" && d.storagePath.startsWith("cloudinary:") ? d.storagePath.replace(/^cloudinary:/, "") : "");
					if (pid) {
						existingByPublicId.set(pid, docSnap.id);
						if (d.cloudinaryFolder === cleanFolder) existingFolderDocs.set(pid, docSnap.id);
					}
				});
				const currentPublicIds = new Set(items.map((it) => it.cloudinaryPublicId));
				for (const item of items) if (!existingByPublicId.has(item.cloudinaryPublicId)) {
					await addDoc(collection(db, "media"), {
						name: item.caption,
						caption: item.caption,
						url: item.url,
						storagePath: item.storagePath,
						cloudinaryPublicId: item.cloudinaryPublicId,
						cloudinaryFolder: cleanFolder,
						type: item.resourceType,
						category: "Gallery",
						uploadedBy: "admin",
						views: 0,
						likes: 1,
						createdAt: item.timestamp || Date.now(),
						dateIso: new Date(item.timestamp || Date.now()).toISOString()
					});
					syncedToFirestore++;
				}
				for (const [oldPid, docId] of existingFolderDocs.entries()) if (!currentPublicIds.has(oldPid)) await deleteDoc(doc(db, "media", docId)).catch(() => {});
			} catch {}
		} else {
			const cached = CloudinarySyncManager.getCachedPhotos(cleanFolder);
			if (cached.length > 0) return {
				items: cached,
				folder: cleanFolder,
				syncedToFirestore: 0,
				fromCache: true
			};
		}
		return {
			items,
			folder: cleanFolder,
			syncedToFirestore,
			fromCache: false
		};
	}
};
//#endregion
//#region src/components/PrivateStorageMedia.tsx
function pickValidUrl(storagePath, fallbackUrl) {
	const isUrl = (v) => !!v && (v.startsWith("http") || v.startsWith("data:") || v.startsWith("blob:") || v.startsWith("firestore-chunked://") || v.startsWith("/"));
	if (isUrl(fallbackUrl)) return fallbackUrl;
	if (isUrl(storagePath)) return storagePath;
	return fallbackUrl || storagePath || "";
}
var PrivateStorageImage = ({ storagePath, fallbackUrl, className = "", imgClassName = "w-full h-full object-cover", cloudinaryWidth = 800, onLoad, ...props }) => {
	const rawUrl = pickValidUrl(storagePath, fallbackUrl);
	const optimizedRawUrl = rawUrl.startsWith("firestore-chunked://") ? "" : CloudinarySyncManager.getOptimizedImageUrl(rawUrl, cloudinaryWidth);
	const [resolvedUrl, setResolvedUrl] = (0, import_react.useState)(optimizedRawUrl);
	const [loaded, setLoaded] = (0, import_react.useState)(false);
	(0, import_react.useEffect)(() => {
		let active = true;
		if (!rawUrl) {
			setResolvedUrl("");
			return;
		}
		if (rawUrl.startsWith("firestore-chunked://")) resolveFirestoreMediaUrl(rawUrl).then((u) => {
			if (active) setResolvedUrl(CloudinarySyncManager.getOptimizedImageUrl(u, cloudinaryWidth));
		});
		else setResolvedUrl(CloudinarySyncManager.getOptimizedImageUrl(rawUrl, cloudinaryWidth));
		return () => {
			active = false;
		};
	}, [rawUrl, cloudinaryWidth]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: `relative w-full h-full overflow-hidden ${className}`,
		children: [(!resolvedUrl || !loaded) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "absolute inset-0 bg-slate-300/30 dark:bg-zinc-800/60 animate-pulse rounded-xl" }), resolvedUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
			loading: "lazy",
			decoding: "async",
			...props,
			src: resolvedUrl,
			onLoad: (e) => {
				setLoaded(true);
				if (onLoad) onLoad(e);
			},
			className: `${imgClassName} transition-opacity duration-300 ${loaded ? "opacity-100" : "opacity-0"}`
		})]
	});
};
var ZoomablePhotoViewer = ({ storagePath, fallbackUrl, alt = "Memory" }) => {
	const rawUrl = pickValidUrl(storagePath, fallbackUrl);
	const [resolvedUrl, setResolvedUrl] = (0, import_react.useState)(rawUrl.startsWith("firestore-chunked://") ? "" : CloudinarySyncManager.getOptimizedImageUrl(rawUrl, 1400));
	const [scale, setScale] = (0, import_react.useState)(1);
	const [offset, setOffset] = (0, import_react.useState)({
		x: 0,
		y: 0
	});
	const [isDragging, setIsDragging] = (0, import_react.useState)(false);
	const scaleRef = (0, import_react.useRef)(1);
	const offsetRef = (0, import_react.useRef)({
		x: 0,
		y: 0
	});
	const dragStartRef = (0, import_react.useRef)(null);
	const pinchStartDistRef = (0, import_react.useRef)(null);
	const pinchStartScaleRef = (0, import_react.useRef)(1);
	const lastTapTimeRef = (0, import_react.useRef)(0);
	(0, import_react.useEffect)(() => {
		scaleRef.current = scale;
	}, [scale]);
	(0, import_react.useEffect)(() => {
		offsetRef.current = offset;
	}, [offset]);
	(0, import_react.useEffect)(() => {
		setScale(1);
		setOffset({
			x: 0,
			y: 0
		});
		scaleRef.current = 1;
		offsetRef.current = {
			x: 0,
			y: 0
		};
		let active = true;
		if (!rawUrl) {
			setResolvedUrl("");
			return;
		}
		if (rawUrl.startsWith("firestore-chunked://")) resolveFirestoreMediaUrl(rawUrl).then((u) => {
			if (active) setResolvedUrl(CloudinarySyncManager.getOptimizedImageUrl(u, 1400));
		});
		else setResolvedUrl(CloudinarySyncManager.getOptimizedImageUrl(rawUrl, 1400));
		return () => {
			active = false;
		};
	}, [rawUrl]);
	const clampScale = (val) => Math.min(5, Math.max(1, Number(val.toFixed(2))));
	const clampOffset = (0, import_react.useCallback)((nextX, nextY, currentScale) => {
		if (currentScale <= 1) return {
			x: 0,
			y: 0
		};
		const maxPan = (currentScale - 1) * 260;
		return {
			x: Math.max(-maxPan, Math.min(maxPan, nextX)),
			y: Math.max(-maxPan, Math.min(maxPan, nextY))
		};
	}, []);
	const handleZoomIn = (e) => {
		e?.stopPropagation();
		triggerHaptic(15);
		const next = clampScale(scaleRef.current + .5);
		setScale(next);
	};
	const handleZoomOut = (e) => {
		e?.stopPropagation();
		triggerHaptic(15);
		const next = clampScale(scaleRef.current - .5);
		setScale(next);
		setOffset((prev) => clampOffset(prev.x, prev.y, next));
	};
	const handleResetZoom = (e) => {
		e?.stopPropagation();
		triggerHaptic(15);
		setScale(1);
		setOffset({
			x: 0,
			y: 0
		});
	};
	const handleDoubleTapOrClick = (e) => {
		e.stopPropagation();
		triggerHaptic(20);
		if (scaleRef.current > 1.05) {
			setScale(1);
			setOffset({
				x: 0,
				y: 0
			});
		} else {
			setScale(2.5);
			setOffset({
				x: 0,
				y: 0
			});
		}
	};
	const handleWheel = (e) => {
		e.stopPropagation();
		const delta = e.deltaY < 0 ? .25 : -.25;
		const next = clampScale(scaleRef.current + delta);
		setScale(next);
		setOffset((prev) => clampOffset(prev.x, prev.y, next));
	};
	const handleMouseDown = (e) => {
		if (scaleRef.current <= 1) return;
		e.preventDefault();
		e.stopPropagation();
		setIsDragging(true);
		dragStartRef.current = {
			x: e.clientX,
			y: e.clientY,
			startX: offsetRef.current.x,
			startY: offsetRef.current.y
		};
	};
	const handleMouseMove = (e) => {
		if (!isDragging || !dragStartRef.current || scaleRef.current <= 1) return;
		e.preventDefault();
		const dx = e.clientX - dragStartRef.current.x;
		const dy = e.clientY - dragStartRef.current.y;
		setOffset(clampOffset(dragStartRef.current.startX + dx, dragStartRef.current.startY + dy, scaleRef.current));
	};
	const handleMouseUp = () => {
		setIsDragging(false);
		dragStartRef.current = null;
	};
	const getTouchDistance = (touches) => {
		if (touches.length < 2) return 0;
		const dx = touches[0].clientX - touches[1].clientX;
		const dy = touches[0].clientY - touches[1].clientY;
		return Math.hypot(dx, dy);
	};
	const handleTouchStart = (e) => {
		e.stopPropagation();
		if (e.touches.length === 2) {
			setIsDragging(false);
			pinchStartDistRef.current = getTouchDistance(e.touches);
			pinchStartScaleRef.current = scaleRef.current;
		} else if (e.touches.length === 1) {
			const now = Date.now();
			if (now - lastTapTimeRef.current < 280) {
				triggerHaptic(20);
				if (scaleRef.current > 1.05) {
					setScale(1);
					setOffset({
						x: 0,
						y: 0
					});
				} else {
					setScale(2.5);
					setOffset({
						x: 0,
						y: 0
					});
				}
				lastTapTimeRef.current = 0;
				return;
			}
			lastTapTimeRef.current = now;
			if (scaleRef.current > 1) {
				setIsDragging(true);
				dragStartRef.current = {
					x: e.touches[0].clientX,
					y: e.touches[0].clientY,
					startX: offsetRef.current.x,
					startY: offsetRef.current.y
				};
			}
		}
	};
	const handleTouchMove = (e) => {
		e.stopPropagation();
		if (e.touches.length === 2 && pinchStartDistRef.current) {
			const dist = getTouchDistance(e.touches);
			if (dist > 0) {
				const ratio = dist / pinchStartDistRef.current;
				const nextScale = clampScale(pinchStartScaleRef.current * ratio);
				setScale(nextScale);
				setOffset((prev) => clampOffset(prev.x, prev.y, nextScale));
			}
		} else if (e.touches.length === 1 && isDragging && dragStartRef.current && scaleRef.current > 1) {
			const dx = e.touches[0].clientX - dragStartRef.current.x;
			const dy = e.touches[0].clientY - dragStartRef.current.y;
			setOffset(clampOffset(dragStartRef.current.startX + dx, dragStartRef.current.startY + dy, scaleRef.current));
		}
	};
	const handleTouchEnd = (e) => {
		e.stopPropagation();
		if (e.touches.length < 2) pinchStartDistRef.current = null;
		if (e.touches.length === 0) {
			setIsDragging(false);
			dragStartRef.current = null;
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		onClick: (e) => e.stopPropagation(),
		onWheel: handleWheel,
		onMouseDown: handleMouseDown,
		onMouseMove: handleMouseMove,
		onMouseUp: handleMouseUp,
		onMouseLeave: handleMouseUp,
		onTouchStart: handleTouchStart,
		onTouchMove: handleTouchMove,
		onTouchEnd: handleTouchEnd,
		onDoubleClick: handleDoubleTapOrClick,
		style: { touchAction: "none" },
		className: "relative w-full h-full flex items-center justify-center overflow-hidden select-none",
		children: [resolvedUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
			src: resolvedUrl,
			alt,
			decoding: "async",
			draggable: false,
			style: {
				transform: `translate3d(${offset.x}px, ${offset.y}px, 0) scale(${scale})`,
				transition: isDragging || pinchStartDistRef.current ? "none" : "transform 180ms ease-out",
				cursor: scale > 1 ? isDragging ? "grabbing" : "grab" : "zoom-in"
			},
			className: "max-h-full max-w-full rounded-2xl object-contain shadow-2xl border border-white/10 select-none"
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			onClick: (e) => e.stopPropagation(),
			className: "absolute bottom-3 left-1/2 -translate-x-1/2 z-20 flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-zinc-950/85 backdrop-blur-md border border-white/15 text-white shadow-xl",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: handleZoomOut,
					disabled: scale <= 1,
					"aria-label": "Zoom out",
					className: "p-1.5 rounded-full hover:bg-white/15 active:scale-90 transition-all disabled:opacity-40 cursor-pointer",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ZoomOut, { className: "w-4 h-4" })
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
					type: "button",
					onClick: handleResetZoom,
					"aria-label": "Reset zoom",
					className: "px-2 py-0.5 rounded-md hover:bg-white/15 text-xs font-mono font-bold tabular-nums cursor-pointer flex items-center gap-1",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [Math.round(scale * 100), "%"] }), scale > 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RotateCcw, { className: "w-3 h-3 text-rose-400" })]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: handleZoomIn,
					disabled: scale >= 5,
					"aria-label": "Zoom in",
					className: "p-1.5 rounded-full hover:bg-white/15 active:scale-90 transition-all disabled:opacity-40 cursor-pointer",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ZoomIn, { className: "w-4 h-4" })
				})
			]
		})]
	});
};
//#endregion
//#region src/components/DynamicSlot.tsx
var ICON_MAP = {
	heart: Heart,
	sparkles: Sparkles,
	gift: Gift,
	star: Star,
	phone: Phone,
	message: MessageCircle,
	camera: Camera,
	music: Music,
	smile: Smile,
	zap: Zap,
	info: Info,
	external: ExternalLink,
	clock: Clock,
	quote: Quote,
	mail: Mail
};
var CountdownBlock = ({ item, scheme }) => {
	const [now, setNow] = (0, import_react.useState)(() => Date.now());
	(0, import_react.useEffect)(() => {
		let id = null;
		const syncTimer = () => {
			if (id !== null) {
				window.clearInterval(id);
				id = null;
			}
			if (!document.hidden) {
				setNow(Date.now());
				id = window.setInterval(() => setNow(Date.now()), 1e3);
			}
		};
		syncTimer();
		document.addEventListener("visibilitychange", syncTimer);
		return () => {
			if (id !== null) window.clearInterval(id);
			document.removeEventListener("visibilitychange", syncTimer);
		};
	}, []);
	const targetMs = item.targetDate ? new Date(item.targetDate).getTime() : NaN;
	const diff = Number.isFinite(targetMs) ? Math.max(0, targetMs - now) : 0;
	const days = Math.floor(diff / 864e5);
	const hours = Math.floor(diff % 864e5 / 36e5);
	const mins = Math.floor(diff % 36e5 / 6e4);
	const secs = Math.floor(diff % 6e4 / 1e3);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: `p-4 sm:p-5 rounded-2xl border ${scheme.bg} space-y-3`,
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex items-center gap-2.5",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: `w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${scheme.accent}`,
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Clock, { className: "w-4 h-4" })
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
				className: "font-bold text-sm sm:text-base text-[var(--text)]",
				children: item.title
			}), item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-xs text-[var(--text-soft)]",
				children: item.subtitle
			})] })]
		}), diff > 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "grid grid-cols-4 gap-2 text-center",
			children: [
				{
					v: days,
					l: "Days"
				},
				{
					v: hours,
					l: "Hours"
				},
				{
					v: mins,
					l: "Mins"
				},
				{
					v: secs,
					l: "Secs"
				}
			].map((u) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "p-2.5 rounded-xl bg-white/70 dark:bg-black/30 border border-white/20 dark:border-white/10",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: `text-lg sm:text-xl font-black tabular-nums ${scheme.text}`,
					children: String(u.v).padStart(2, "0")
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "text-[10px] uppercase tracking-wider font-bold text-[var(--text-soft)]",
					children: u.l
				})]
			}, u.l))
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
			className: `text-sm font-bold text-center py-2 ${scheme.text}`,
			children: item.content || "✨ The special moment is here! 💖"
		})]
	});
};
var MusicBlock = ({ item, scheme }) => {
	const [playing, setPlaying] = (0, import_react.useState)(false);
	const audioElRef = import_react.useRef(null);
	const audioUrl = item.mediaUrl || item.actionPayload || "";
	const togglePlay = () => {
		triggerHaptic(35);
		const el = audioElRef.current;
		if (!audioUrl || !el) return;
		if (!el.paused) {
			el.pause();
			setPlaying(false);
		} else {
			window.dispatchEvent(new CustomEvent("kashish-pause-darling-player"));
			el.play().then(() => setPlaying(true)).catch(() => setPlaying(false));
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: `p-4 rounded-2xl border ${scheme.bg} space-y-3`,
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "flex items-center justify-between gap-3",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center gap-3 min-w-0",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: togglePlay,
					className: `w-10 h-10 rounded-xl flex items-center justify-center shrink-0 cursor-pointer transition-transform active:scale-95 ${scheme.accent}`,
					"aria-label": playing ? "Pause music" : "Play music",
					children: playing ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Pause, { className: "w-5 h-5" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-5 h-5" })
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "min-w-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
						className: "font-bold text-sm text-[var(--text)] truncate",
						children: item.title
					}), item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs text-[var(--text-soft)] truncate",
						children: item.subtitle
					})]
				})]
			})
		}), audioUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("audio", {
			ref: audioElRef,
			controls: true,
			src: audioUrl,
			onPlay: () => setPlaying(true),
			onPause: () => setPlaying(false),
			onEnded: () => setPlaying(false),
			className: "w-full h-9 rounded-lg",
			preload: "metadata"
		})]
	});
};
var DynamicSlot = ({ slotId, onNavigate, className = "" }) => {
	const site = useSite();
	const [lightboxImage, setLightboxImage] = (0, import_react.useState)(null);
	const rawItems = site.dynamicSlots && site.dynamicSlots[slotId] || [];
	(0, import_react.useEffect)(() => {
		if (!lightboxImage) return;
		const prevBodyOverflow = document.body.style.overflow;
		const prevHtmlOverflow = document.documentElement.style.overflow;
		document.body.style.overflow = "hidden";
		document.documentElement.style.overflow = "hidden";
		return () => {
			document.body.style.overflow = prevBodyOverflow;
			document.documentElement.style.overflow = prevHtmlOverflow;
		};
	}, [lightboxImage]);
	const items = rawItems.filter((item) => Boolean(item) && item.visible !== false && typeof item.type === "string" && VALID_BLOCK_TYPES.has(item.type)).sort((a, b) => (a.order || 0) - (b.order || 0));
	if (items.length === 0) return null;
	const handleAction = (item) => {
		if (!item.actionType || item.actionType === "none") return;
		triggerHaptic(40);
		romanticAudio.playChime();
		switch (item.actionType) {
			case "navigate":
				if (onNavigate && item.actionPayload) onNavigate(item.actionPayload);
				break;
			case "external_url":
				if (item.actionPayload) {
					const url = item.actionPayload.startsWith("http") ? item.actionPayload : `https://${item.actionPayload}`;
					window.open(url, "_blank", "noopener,noreferrer");
				}
				break;
			case "toast":
				if (item.actionPayload) showNativeToast(item.actionPayload);
				break;
			case "call": {
				const num = item.actionPayload?.trim() || site.callPhoneNumber?.trim();
				if (num) makeNativePhoneCall(num);
				else showNativeToast("Phone number is configured in Admin Settings 📞");
				break;
			}
			case "haptic": showNativeToast(item.subtitle || item.title);
		}
	};
	const getSchemeStyles = (scheme) => {
		switch (scheme) {
			case "rose": return {
				bg: "bg-rose-500/10 hover:bg-rose-500/15 border-rose-500/25",
				text: "text-rose-600 dark:text-rose-400",
				accent: "bg-rose-500 text-white"
			};
			case "amber": return {
				bg: "bg-amber-500/10 hover:bg-amber-500/15 border-amber-500/25",
				text: "text-amber-600 dark:text-amber-400",
				accent: "bg-amber-500 text-white"
			};
			case "emerald": return {
				bg: "bg-emerald-500/10 hover:bg-emerald-500/15 border-emerald-500/25",
				text: "text-emerald-600 dark:text-emerald-400",
				accent: "bg-emerald-500 text-white"
			};
			case "indigo": return {
				bg: "bg-indigo-500/10 hover:bg-indigo-500/15 border-indigo-500/25",
				text: "text-indigo-600 dark:text-indigo-400",
				accent: "bg-indigo-500 text-white"
			};
			case "purple": return {
				bg: "bg-purple-500/10 hover:bg-purple-500/15 border-purple-500/25",
				text: "text-purple-600 dark:text-purple-400",
				accent: "bg-purple-500 text-white"
			};
			case "cyan": return {
				bg: "bg-cyan-500/10 hover:bg-cyan-500/15 border-cyan-500/25",
				text: "text-cyan-600 dark:text-cyan-400",
				accent: "bg-cyan-500 text-white"
			};
			default: return {
				bg: "bg-[var(--card)] hover:bg-[var(--card-subtle)] border-[var(--card-border)]",
				text: "text-[var(--accent)]",
				accent: "bg-[var(--accent)] text-white"
			};
		}
	};
	const renderedNodes = items.map((item) => {
		const IconComponent = item.iconName && ICON_MAP[item.iconName.toLowerCase()] || Sparkles;
		const scheme = getSchemeStyles(item.colorScheme);
		const hasAction = Boolean(item.actionType && item.actionType !== "none");
		switch (item.type) {
			case "text": return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				onClick: hasAction ? () => handleAction(item) : void 0,
				className: `p-4 sm:p-5 rounded-2xl border ${scheme.bg} space-y-1.5 ${hasAction ? "cursor-pointer" : ""}`,
				children: [
					item.title && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
						className: "font-bold text-sm sm:text-base text-[var(--text)]",
						children: item.title
					}),
					item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: `text-xs font-semibold ${scheme.text}`,
						children: item.subtitle
					}),
					item.content && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs sm:text-sm text-[var(--text-soft)] leading-relaxed whitespace-pre-wrap",
						children: item.content
					})
				]
			}, item.id);
			case "image": {
				const imgUrl = item.mediaUrl || item.actionPayload;
				if (!imgUrl) return null;
				return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					onClick: hasAction ? () => handleAction(item) : () => {
						triggerHaptic(25);
						setLightboxImage({
							url: imgUrl,
							title: item.title
						});
					},
					className: `rounded-2xl overflow-hidden border ${scheme.bg} cursor-pointer`,
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
						src: imgUrl,
						alt: item.title || "Memory",
						className: "w-full max-h-96 object-cover",
						loading: "lazy"
					}), (item.title || item.subtitle || item.content) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "p-3.5 sm:p-4 space-y-1",
						children: [item.title && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
							className: "font-bold text-sm text-[var(--text)]",
							children: item.title
						}), (item.subtitle || item.content) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-xs text-[var(--text-soft)]",
							children: item.content || item.subtitle
						})]
					})]
				}, item.id);
			}
			case "gallery": {
				const urls = (item.galleryUrls || []).filter(Boolean);
				if (urls.length === 0 && item.mediaUrl) urls.push(item.mediaUrl);
				if (urls.length === 0) return null;
				return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: `p-4 sm:p-5 rounded-2xl border ${scheme.bg} space-y-3`,
					children: [(item.title || item.subtitle) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [item.title && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
						className: "font-bold text-sm sm:text-base text-[var(--text)]",
						children: item.title
					}), item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs text-[var(--text-soft)]",
						children: item.subtitle
					})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "grid grid-cols-2 sm:grid-cols-3 gap-2.5",
						children: urls.map((u, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							onClick: () => {
								triggerHaptic(25);
								setLightboxImage({
									url: u,
									title: item.title
								});
							},
							className: "aspect-square rounded-xl overflow-hidden border border-white/10 bg-black/10 cursor-pointer active:scale-95 transition-transform",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
								src: u,
								alt: `${item.title || "Photo"} ${idx + 1}`,
								className: "w-full h-full object-cover hover:scale-105 transition-transform duration-300",
								loading: "lazy"
							})
						}, `${item.id}_img_${idx}`))
					})]
				}, item.id);
			}
			case "video": {
				const videoUrl = item.mediaUrl || item.actionPayload;
				if (!videoUrl) return null;
				return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: `rounded-2xl overflow-hidden border ${scheme.bg}`,
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
						src: videoUrl,
						controls: true,
						playsInline: true,
						preload: "metadata",
						className: "w-full max-h-96 bg-black"
					}), (item.title || item.subtitle) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "p-3.5 sm:p-4",
						children: [item.title && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
							className: "font-bold text-sm text-[var(--text)]",
							children: item.title
						}), item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-xs text-[var(--text-soft)] mt-0.5",
							children: item.subtitle
						})]
					})]
				}, item.id);
			}
			case "music": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MusicBlock, {
				item,
				scheme
			}, item.id);
			case "countdown": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CountdownBlock, {
				item,
				scheme
			}, item.id);
			case "letter": return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: `p-5 sm:p-6 rounded-3xl border ${scheme.bg} space-y-3 shadow-sm`,
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-2.5",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: `w-8 h-8 rounded-full flex items-center justify-center shrink-0 ${scheme.accent}`,
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Mail, { className: "w-4 h-4" })
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
							className: "font-serif font-bold text-base sm:text-lg text-[var(--text)]",
							children: item.title
						}), item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[11px] text-[var(--text-soft)]",
							children: item.subtitle
						})] })]
					}),
					item.content && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "text-xs sm:text-sm text-[var(--text)] leading-relaxed whitespace-pre-wrap font-serif italic pl-1 border-l-2 border-rose-400/40",
						children: item.content
					}),
					item.author && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: `text-xs font-bold text-right ${scheme.text}`,
						children: ["— ", item.author]
					})
				]
			}, item.id);
			case "quote": return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("blockquote", {
				className: `p-4 sm:p-5 rounded-2xl border ${scheme.bg} space-y-2 relative`,
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-start gap-3",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Quote, { className: `w-5 h-5 shrink-0 mt-0.5 ${scheme.text}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "space-y-1.5 min-w-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
							className: "text-sm sm:text-base font-serif italic text-[var(--text)] leading-relaxed",
							children: [
								"\"",
								item.content || item.subtitle || item.title,
								"\""
							]
						}), (item.author || item.content && item.title) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("footer", {
							className: `text-xs font-bold ${scheme.text}`,
							children: ["— ", item.author || item.title]
						})]
					})]
				})
			}, item.id);
			case "banner": return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				onClick: () => handleAction(item),
				role: "button",
				tabIndex: 0,
				className: `p-3.5 sm:p-4 rounded-2xl border transition-all duration-200 cursor-pointer shadow-xs flex items-center justify-between gap-3 ${scheme.bg}`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-3 min-w-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: `w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${scheme.accent}`,
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(IconComponent, { className: "w-5 h-5" })
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "min-w-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
							className: "text-xs sm:text-sm font-bold truncate text-[var(--text)]",
							children: item.title
						}), (item.subtitle || item.content) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[10px] sm:text-xs text-[var(--text-soft)] truncate font-medium",
							children: item.subtitle || item.content
						})]
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, { className: "w-4 h-4 text-[var(--text-soft)] shrink-0" })]
			}, item.id);
			case "card": return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				type: "button",
				onClick: () => handleAction(item),
				className: `w-full text-left p-4 sm:p-5 rounded-2xl border transition-all duration-200 shadow-sm flex items-start gap-4 active:scale-[0.98] cursor-pointer hover:border-[var(--accent)] ${scheme.bg}`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: `w-11 h-11 rounded-xl flex items-center justify-center shrink-0 ${scheme.accent}`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(IconComponent, { className: "w-5 h-5" })
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex-1 min-w-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between mb-1",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
							className: "font-semibold text-sm sm:text-base text-[var(--text)]",
							children: item.title
						}), item.actionType === "external_url" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ExternalLink, { className: "w-3.5 h-3.5 text-[var(--text-soft)] shrink-0" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, { className: "w-4 h-4 text-[var(--text-soft)] shrink-0" })]
					}), (item.subtitle || item.content) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs text-[var(--text-soft)] leading-relaxed font-medium whitespace-pre-wrap",
						children: item.content || item.subtitle
					})]
				})]
			}, item.id);
			case "button":
			case "link": return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				type: "button",
				onClick: () => handleAction(item),
				className: `w-full py-3 px-4 rounded-xl sm:rounded-2xl border font-bold text-xs sm:text-sm flex items-center justify-center gap-2 shadow-xs transition-all duration-200 active:scale-95 cursor-pointer ${scheme.bg} ${scheme.text}`,
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(IconComponent, { className: "w-4 h-4 shrink-0" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: item.title }),
					item.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
						className: "text-[10px] opacity-75 font-normal",
						children: [
							"(",
							item.subtitle,
							")"
						]
					}),
					item.actionType === "external_url" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ExternalLink, { className: "w-3.5 h-3.5 ml-1 opacity-70" })
				]
			}, item.id);
			default: return null;
		}
	}).filter(Boolean);
	if (renderedNodes.length === 0) return null;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: `dynamic-slot dynamic-slot-${slotId} space-y-2.5 my-3 ${className}`,
		children: [renderedNodes, lightboxImage && typeof document !== "undefined" && (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			onClick: () => setLightboxImage(null),
			className: "fixed inset-0 z-[1500] w-screen h-[100dvh] max-h-[100dvh] overflow-hidden overscroll-none bg-black/92 backdrop-blur-md flex flex-col justify-between p-4 sm:p-6 animate-fade-in select-none",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center justify-between text-white z-10 shrink-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "font-serif text-sm sm:text-base font-bold truncate pr-2",
						children: lightboxImage.title || "✨ Cherished Memory"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => setLightboxImage(null),
						className: "p-2.5 rounded-full bg-white/20 hover:bg-white/30 text-white transition-colors cursor-pointer shrink-0",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-5 h-5" })
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					onClick: (e) => e.stopPropagation(),
					className: "flex-1 min-h-0 flex items-center justify-center p-2 overflow-hidden",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ZoomablePhotoViewer, {
						fallbackUrl: lightboxImage.url,
						alt: lightboxImage.title || "Memory"
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "text-center text-xs text-white/70 shrink-0 pb-1",
					children: "Pinch or double-tap to zoom • Tap outside to close"
				})
			]
		}), document.body)]
	});
};
//#endregion
//#region src/components/HomeSection.tsx
var BirthdayCountdownCard = (0, import_react.memo)(({ name, birthday, isAdminUser, isActive = true }) => {
	const [timeLeft, setTimeLeft] = (0, import_react.useState)({
		days: 0,
		hours: 0,
		minutes: 0,
		seconds: 0
	});
	const [isBirthdayToday, setIsBirthdayToday] = (0, import_react.useState)(false);
	const [birthdayLabel, setBirthdayLabel] = (0, import_react.useState)("17 December");
	const [adminPreviewMode, setAdminPreviewMode] = (0, import_react.useState)("auto");
	(0, import_react.useEffect)(() => {
		if (!isAdminUser && adminPreviewMode !== "auto") setAdminPreviewMode("auto");
	}, [isAdminUser, adminPreviewMode]);
	(0, import_react.useEffect)(() => {
		const MONTH_NAMES = [
			"January",
			"February",
			"March",
			"April",
			"May",
			"June",
			"July",
			"August",
			"September",
			"October",
			"November",
			"December"
		];
		const IST_OFFSET_MS = 198e5;
		const calculateTime = () => {
			if (typeof window !== "undefined" && window.__kashishAppInBackground) return;
			if (typeof document !== "undefined" && document.hidden) return;
			const parts = (birthday || "2026-12-17").split("-").map(Number);
			const bMonth = parts[1] >= 1 && parts[1] <= 12 ? parts[1] : 12;
			const bDay = parts[2] >= 1 && parts[2] <= 31 ? parts[2] : 17;
			const formattedLabel = `${bDay} ${MONTH_NAMES[bMonth - 1]}`;
			setBirthdayLabel((prev) => prev === formattedLabel ? prev : formattedLabel);
			const nowUtcMs = Date.now();
			const istNow = new Date(nowUtcMs + IST_OFFSET_MS);
			const istYear = istNow.getUTCFullYear();
			const istMonth = istNow.getUTCMonth() + 1;
			const istDay = istNow.getUTCDate();
			const isTodayBirthday = istMonth === bMonth && istDay === bDay;
			setIsBirthdayToday((prev) => prev === isTodayBirthday ? prev : isTodayBirthday);
			const nextTargetYear = nowUtcMs < Date.UTC(istYear, bMonth - 1, bDay, 0, 0, 0) - IST_OFFSET_MS ? istYear : istYear + 1;
			const nextBirthdayUtcMs = Date.UTC(nextTargetYear, bMonth - 1, bDay, 0, 0, 0) - IST_OFFSET_MS;
			const diff = Math.max(0, nextBirthdayUtcMs - nowUtcMs);
			const days = Math.floor(diff / 864e5);
			const hours = Math.floor(diff / 36e5 % 24);
			const minutes = Math.floor(diff / 1e3 / 60 % 60);
			const seconds = Math.floor(diff / 1e3 % 60);
			setTimeLeft((prev) => {
				if (prev.days === days && prev.hours === hours && prev.minutes === minutes && prev.seconds === seconds) return prev;
				return {
					days,
					hours,
					minutes,
					seconds
				};
			});
		};
		calculateTime();
		let interval = null;
		const syncTimer = () => {
			if (interval !== null) {
				clearInterval(interval);
				interval = null;
			}
			if (isActive && !document.hidden) {
				calculateTime();
				interval = setInterval(calculateTime, 1e3);
			}
		};
		syncTimer();
		const handleBgChange = (ev) => {
			const detail = ev.detail;
			if (detail && detail.backgrounded === false) calculateTime();
		};
		document.addEventListener("visibilitychange", syncTimer);
		window.addEventListener("kashish-app-background-state", handleBgChange);
		window.addEventListener("focus", calculateTime);
		return () => {
			if (interval !== null) clearInterval(interval);
			document.removeEventListener("visibilitychange", syncTimer);
			window.removeEventListener("kashish-app-background-state", handleBgChange);
			window.removeEventListener("focus", calculateTime);
		};
	}, [birthday, isActive]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
		style: {
			backgroundColor: "var(--card)",
			borderColor: "var(--card-border)",
			boxShadow: "0 6px 24px var(--shadow-color)"
		},
		className: "relative overflow-hidden rounded-3xl p-5 sm:p-7 border",
		children: !(adminPreviewMode === "birthday" || adminPreviewMode === "auto" && isBirthdayToday) ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex flex-col sm:flex-row items-center justify-between gap-5",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center gap-3.5 text-center sm:text-left",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						backgroundColor: "var(--accent)",
						color: "var(--accent-text)",
						boxShadow: "0 4px 12px rgba(214, 51, 108, 0.3)"
					},
					className: "w-12 h-12 sm:w-14 sm:h-14 rounded-2xl flex items-center justify-center shrink-0",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Calendar, { className: "w-6 h-6 sm:w-7 sm:h-7" })
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center justify-center sm:justify-start gap-2 mb-0.5 flex-wrap",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						style: { color: "var(--text)" },
						className: "font-serif text-lg sm:text-xl font-bold",
						children: "Birthday Countdown"
					}), isAdminUser && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						onClick: () => {
							triggerHaptic(30);
							setAdminPreviewMode("birthday");
						},
						className: "text-[10px] px-2.5 py-0.5 rounded-full font-bold border border-rose-500/30 bg-rose-500/10 text-rose-400 hover:bg-rose-500/20 cursor-pointer",
						children: "🎂 Preview Birthday Msg"
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: { color: "var(--text-soft)" },
					className: "text-xs font-medium",
					children: [
						"Counting down every heartbeat until ",
						birthdayLabel,
						" ✨",
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							className: "block mt-1 italic text-[10px] text-[var(--accent)] font-bold uppercase tracking-widest opacity-80",
							children: "A special birthday message awaits you on your big day... 🎀"
						})
					]
				})] })]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid grid-cols-4 gap-1.5 sm:gap-3 text-center w-full sm:w-auto",
				children: [
					{
						val: timeLeft.days,
						label: "Days"
					},
					{
						val: timeLeft.hours,
						label: "Hours"
					},
					{
						val: timeLeft.minutes,
						label: "Mins"
					},
					{
						val: timeLeft.seconds,
						label: "Secs"
					}
				].map((unit, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: {
						backgroundColor: "var(--card-subtle)",
						borderColor: "var(--card-border)"
					},
					className: "py-2 px-1 sm:px-4 rounded-xl sm:rounded-2xl border text-center shadow-xs min-w-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: { color: "var(--accent)" },
						className: "font-serif text-lg sm:text-2xl font-bold tabular-nums block leading-tight",
						children: unit.val.toString().padStart(2, "0")
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: { color: "var(--text-soft)" },
						className: "text-[9px] sm:text-[10px] uppercase font-bold tracking-wider",
						children: unit.label
					})]
				}, i))
			})]
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "space-y-4 relative",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex flex-col sm:flex-row items-center sm:items-start gap-3.5 text-center sm:text-left",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						background: "linear-gradient(135deg, #ec4899 0%, #f43f5e 50%, #fb7185 100%)",
						color: "#ffffff",
						boxShadow: "0 6px 20px rgba(244, 63, 94, 0.4)"
					},
					className: "w-12 h-12 sm:w-14 sm:h-14 rounded-2xl flex items-center justify-center shrink-0",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Cake, { className: "w-6 h-6 sm:w-7 sm:h-7" })
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex-1 min-w-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-center sm:justify-start gap-2 mb-1 flex-wrap",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h2", {
								style: { color: "var(--text)" },
								className: "font-serif text-xl sm:text-2xl font-bold flex items-center gap-1.5",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
									"Happy Birthday, ",
									name,
									"!"
								] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 text-amber-400 fill-amber-400 shrink-0" })]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
								style: {
									backgroundColor: "rgba(244, 63, 94, 0.14)",
									borderColor: "rgba(244, 63, 94, 0.3)",
									color: "#fb7185"
								},
								className: "text-[11px] px-2.5 py-0.5 rounded-full font-bold border",
								children: [birthdayLabel, " ✨"]
							}),
							isAdminUser && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => {
									triggerHaptic(30);
									setAdminPreviewMode("countdown");
								},
								className: "text-[10px] px-2.5 py-0.5 rounded-full font-bold border border-slate-400/30 bg-slate-500/10 text-slate-400 hover:bg-slate-500/20 cursor-pointer",
								children: "⏳ View Countdown"
							})
						]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-xs sm:text-sm font-medium",
						children: "A special note written just for your day 💖"
					})]
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					backgroundColor: "var(--card-subtle)",
					borderColor: "var(--card-border)"
				},
				className: "rounded-2xl border p-4 sm:p-5 text-center sm:text-left space-y-2.5",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: { color: "var(--text)" },
					className: "font-serif text-sm sm:text-base leading-relaxed italic",
					children: [
						"“Out of all the days in the year, ",
						birthdayLabel,
						" will always be my favourite — because it’s the day the world became softer, warmer, and brighter with you in it. May every quiet wish in your heart come true, may your smile never fade, and may this new year of your life wrap you in endless happiness, peace, and love.”"
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex flex-col sm:flex-row sm:items-center justify-between gap-1.5 pt-1 border-t border-[var(--card-border)]",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
						style: { color: "var(--accent)" },
						className: "text-xs font-bold flex items-center justify-center sm:justify-start gap-1.5",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3.5 h-3.5 fill-current" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Wishing you the most magical birthday, always" })]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: { color: "var(--text-soft)" },
						className: "text-[11px] font-medium opacity-80",
						children: "Next year’s countdown begins tomorrow ✨"
					})]
				})]
			})]
		})
	});
});
var HomeSection = (0, import_react.memo)(({ name, birthday, favouriteSong, favouriteColour, onNavigate, isDarkMode, hugCount = 0, onSendHug, viewMode = "home", isActive = true }) => {
	const site = useSite();
	const [isHeroPhotoOpen, setIsHeroPhotoOpen] = (0, import_react.useState)(false);
	(0, import_react.useEffect)(() => {
		if (!isHeroPhotoOpen) return;
		const prevBodyOverflow = document.body.style.overflow;
		const prevHtmlOverflow = document.documentElement.style.overflow;
		document.body.style.overflow = "hidden";
		document.documentElement.style.overflow = "hidden";
		return () => {
			document.body.style.overflow = prevBodyOverflow;
			document.documentElement.style.overflow = prevHtmlOverflow;
		};
	}, [isHeroPhotoOpen]);
	const [isAdminUser, setIsAdminUser] = (0, import_react.useState)(() => auth.currentUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase());
	(0, import_react.useEffect)(() => {
		const unsub = onAuthStateChanged(auth, (u) => {
			const admin = u?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase();
			setIsAdminUser(admin);
		});
		return () => unsub();
	}, []);
	const [isStartingMic, setIsStartingMic] = (0, import_react.useState)(false);
	const [isRecording, setIsRecording] = (0, import_react.useState)(false);
	const [isUploadingVoice, setIsUploadingVoice] = (0, import_react.useState)(false);
	const [recordingTime, setRecordingTime] = (0, import_react.useState)(0);
	const [recordedPreviewBlob, setRecordedPreviewBlob] = (0, import_react.useState)(null);
	const [recordedPreviewUrl, setRecordedPreviewUrl] = (0, import_react.useState)("");
	const mediaRecorderRef = (0, import_react.useRef)(null);
	const mediaStreamRef = (0, import_react.useRef)(null);
	const audioChunksRef = (0, import_react.useRef)([]);
	const timerRef = (0, import_react.useRef)(null);
	const recordingRequestedRef = (0, import_react.useRef)(false);
	const stopActionRef = (0, import_react.useRef)("send");
	const cleanupMicStream = () => {
		if (timerRef.current) {
			clearInterval(timerRef.current);
			timerRef.current = null;
		}
		if (mediaStreamRef.current) {
			mediaStreamRef.current.getTracks().forEach((track) => {
				try {
					track.stop();
				} catch {}
			});
			mediaStreamRef.current = null;
		}
		recordingRequestedRef.current = false;
	};
	(0, import_react.useEffect)(() => {
		return () => {
			cleanupMicStream();
			if (recordedPreviewUrl) URL.revokeObjectURL(recordedPreviewUrl);
		};
	}, [recordedPreviewUrl]);
	const uploadVoiceBlob = (audioBlob) => {
		if (audioBlob.size < 80) {
			showNativeToast("Voice note was too short. Please speak for at least 1 second! 🎙️");
			return;
		}
		if (recordedPreviewUrl) URL.revokeObjectURL(recordedPreviewUrl);
		setRecordedPreviewBlob(null);
		setRecordedPreviewUrl("");
		setIsUploadingVoice(true);
		showNativeToast("Sending Voice Note... 🎙️");
		(async () => {
			try {
				const [, savedToInbox] = await Promise.all([
					sendTelegramVoice(audioBlob, `🎙️ New Voice Note from ${name}`).catch(() => ({ ok: false })),
					logVoiceNoteToFirestore(`Voice Note from ${name} (${Math.max(1, recordingTime)}s)`, audioBlob),
					incrementStat("voice_sent").catch(() => {})
				]);
				if (savedToInbox) {
					showNativeToast("Voice Note Sent to Jay! 🎙️💖");
					logNativeActivity(`🎙️ ${name} sent a Voice Note!`);
				} else showNativeToast("Could not upload voice note. Please check connection and try again.");
			} catch {
				showNativeToast("Could not send voice note. Please try again.");
			} finally {
				setIsUploadingVoice(false);
			}
		})();
	};
	const startRecording = async () => {
		if (isUploadingVoice || isStartingMic || recordingRequestedRef.current || mediaRecorderRef.current?.state === "recording") return;
		if (recordedPreviewUrl) {
			URL.revokeObjectURL(recordedPreviewUrl);
			setRecordedPreviewUrl("");
		}
		setRecordedPreviewBlob(null);
		recordingRequestedRef.current = true;
		stopActionRef.current = "send";
		setIsStartingMic(true);
		triggerHaptic(35);
		try {
			if (typeof window === "undefined" || typeof window.MediaRecorder === "undefined" || !navigator?.mediaDevices?.getUserMedia) {
				recordingRequestedRef.current = false;
				setIsStartingMic(false);
				showNativeToast("Voice Recording require HTTPS or a supported browser 🎙️");
				return;
			}
			window.dispatchEvent(new CustomEvent("kashish-pause-darling-player"));
			if (isNativeApp()) requestNativePermissions(["MICROPHONE"]);
			let stream;
			try {
				stream = await navigator.mediaDevices.getUserMedia({ audio: {
					echoCancellation: true,
					noiseSuppression: true,
					autoGainControl: true
				} });
			} catch {
				stream = await navigator.mediaDevices.getUserMedia({ audio: true });
			}
			mediaStreamRef.current = stream;
			if (!recordingRequestedRef.current) {
				cleanupMicStream();
				setIsStartingMic(false);
				return;
			}
			const candidateTypes = [
				"audio/webm;codecs=opus",
				"audio/webm",
				"audio/mp4",
				"audio/ogg;codecs=opus",
				"audio/ogg",
				"audio/wav"
			];
			let chosenMime = "";
			if (typeof MediaRecorder.isTypeSupported === "function") {
				for (const t of candidateTypes) if (MediaRecorder.isTypeSupported(t)) {
					chosenMime = t;
					break;
				}
			}
			let mediaRecorder;
			try {
				mediaRecorder = chosenMime ? new MediaRecorder(stream, { mimeType: chosenMime }) : new MediaRecorder(stream);
			} catch {
				mediaRecorder = new MediaRecorder(stream);
			}
			mediaRecorderRef.current = mediaRecorder;
			audioChunksRef.current = [];
			mediaRecorder.ondataavailable = (event) => {
				if (event.data && event.data.size > 0) audioChunksRef.current.push(event.data);
			};
			mediaRecorder.onerror = () => {
				cleanupMicStream();
				setIsRecording(false);
				setIsStartingMic(false);
				showNativeToast("Recorder interrupted. Tap Record Voice to try again 🎙️");
			};
			mediaRecorder.onstop = () => {
				const action = stopActionRef.current;
				const activeMime = (mediaRecorder.mimeType || chosenMime || "audio/webm").split(";")[0].trim();
				setIsRecording(false);
				setIsStartingMic(false);
				cleanupMicStream();
				if (action === "cancel") {
					audioChunksRef.current = [];
					showNativeToast("Voice recording cancelled.");
					return;
				}
				const audioBlob = new Blob(audioChunksRef.current, { type: activeMime || "audio/webm" });
				audioChunksRef.current = [];
				if (audioBlob.size < 80) {
					showNativeToast("Voice note was too short. Speak for a moment, then tap Send! 🎙️");
					return;
				}
				if (action === "preview") {
					const previewObjUrl = URL.createObjectURL(audioBlob);
					setRecordedPreviewBlob(audioBlob);
					setRecordedPreviewUrl(previewObjUrl);
					showNativeToast("Recording ready! Listen or tap Send 🚀");
					return;
				}
				uploadVoiceBlob(audioBlob);
			};
			try {
				mediaRecorder.start(500);
			} catch {
				mediaRecorder.start();
			}
			setIsStartingMic(false);
			setIsRecording(true);
			setRecordingTime(0);
			triggerHaptic(50);
			showNativeToast("Recording started... Speak now! 🎙️");
			timerRef.current = setInterval(() => {
				setRecordingTime((prev) => {
					if (prev + 1 >= 60 && mediaRecorderRef.current?.state === "recording") {
						stopActionRef.current = "send";
						try {
							mediaRecorderRef.current.stop();
						} catch {}
						setIsRecording(false);
						if (timerRef.current) clearInterval(timerRef.current);
					}
					return prev + 1;
				});
			}, 1e3);
		} catch (err) {
			cleanupMicStream();
			setIsRecording(false);
			setIsStartingMic(false);
			const errName = String(err?.name || "");
			console.warn("Microphone error:", errName, err?.message || err);
			if (errName === "NotFoundError" || errName === "DevicesNotFoundError") showNativeToast("No microphone found on this device 🎙️");
			else if (errName === "NotReadableError" || errName === "TrackStartError") showNativeToast("Microphone is busy in another app. Close other apps & try again 🎙️");
			else showNativeToast("Please allow Microphone permission in your browser/phone settings! 🎙️");
		}
	};
	const stopRecording = (mode = "send") => {
		stopActionRef.current = mode;
		setIsStartingMic(false);
		if (timerRef.current) {
			clearInterval(timerRef.current);
			timerRef.current = null;
		}
		const recorder = mediaRecorderRef.current;
		if (recorder && recorder.state !== "inactive") {
			try {
				if (recorder.state === "recording" && typeof recorder.requestData === "function") recorder.requestData();
			} catch {}
			try {
				recorder.stop();
			} catch {
				cleanupMicStream();
			}
			setIsRecording(false);
			triggerHaptic(40);
		} else {
			cleanupMicStream();
			setIsRecording(false);
		}
	};
	const discardPreviewRecording = () => {
		if (recordedPreviewUrl) URL.revokeObjectURL(recordedPreviewUrl);
		setRecordedPreviewBlob(null);
		setRecordedPreviewUrl("");
		showNativeToast("Voice note discarded.");
	};
	const handleSpecialHeartTap = () => {
		triggerHaptic(40);
		romanticAudio.playChime();
		onSendHug?.();
	};
	const cards = [
		...site.features?.gallery !== false && !site.hideDefaultGallery ? [{
			id: "gallery",
			title: "Memories of Kashish",
			subtitle: "Memories, candid moments & surprises",
			icon: Images
		}] : [],
		...site.features?.games !== false ? [{
			id: "games",
			title: "Games & Play",
			subtitle: "Quiz, mini games & surprises",
			icon: Gamepad2
		}] : [],
		...site.features?.secretLetter !== false ? [{
			id: "secret-letter",
			title: "The Secret Letter",
			subtitle: "A secret letter for you",
			icon: Lock
		}] : [],
		...site.features?.nameGame !== false ? [{
			id: "name-game",
			title: "The Name Game",
			subtitle: "Meaning of your name",
			icon: Sparkles
		}] : [],
		...site.features?.theme !== false ? [{
			id: "theme",
			title: "Theme & Appearance",
			subtitle: "Default & Glassmorphism themes ✨",
			icon: Palette
		}] : []
	];
	const showHomeTop = viewMode === "home" || viewMode === "full";
	const showRoomsSection = viewMode === "rooms" || viewMode === "full";
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 pb-4",
		children: [
			showHomeTop && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
					style: {
						backgroundColor: "var(--card)",
						borderColor: "var(--card-border)",
						boxShadow: "0 6px 24px var(--shadow-color)"
					},
					className: "relative overflow-hidden rounded-3xl p-5 sm:p-10 border text-center",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "relative z-10 space-y-4 max-w-2xl mx-auto",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								onClick: () => {
									triggerHaptic(25);
									setIsHeroPhotoOpen(true);
								},
								className: "relative w-full max-w-lg mx-auto rounded-2xl sm:rounded-3xl overflow-hidden shadow-lg border border-white/10 mb-3 select-none group cursor-pointer",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
									src: "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_800/v1791174014/Dreamy_Monochrome_Romance_with_Hearts_cie0p4.png",
									alt: "Dreamy Monochrome Romance with Hearts",
									className: "w-full h-auto object-cover object-center block",
									loading: "eager",
									decoding: "async"
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								style: {
									backgroundColor: "var(--card-subtle)",
									borderColor: "var(--card-border)",
									color: "var(--accent)"
								},
								className: "inline-flex items-center gap-1.5 px-3.5 py-1 rounded-full text-xs font-semibold border",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-3.5 h-3.5 text-amber-500" }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "A Personal Sanctuary Just For You" }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-3.5 h-3.5 text-amber-500" })
								]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "text-xs sm:text-sm uppercase tracking-[0.35em] font-serif text-slate-400/80 font-medium",
								children: "Welcome to"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
								style: { color: "var(--text)" },
								className: "text-center tracking-tight flex flex-col items-center justify-center",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "relative inline-flex flex-col items-center justify-center select-none my-1 w-full max-w-sm sm:max-w-lg md:max-w-xl",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "sr-only",
											children: "Kashish World"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "relative inline-flex items-center justify-center px-2 py-0.5 w-full",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
												src: "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_800/v1791190420/Kashish_Silver_Calligraphy_with_Hearts_d0gbuz.png",
												alt: "Kashish",
												className: "w-full max-w-[280px] sm:max-w-[400px] md:max-w-[480px] h-auto object-contain block mx-auto drop-shadow-[0_2px_10px_rgba(0,0,0,0.35)] pointer-events-none",
												loading: "eager",
												decoding: "async"
											})
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center justify-center gap-3 w-full -mt-0.5 sm:-mt-1",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "h-px w-8 sm:w-16 bg-gradient-to-r from-transparent via-slate-300/50 to-slate-200/80" }),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
													style: { fontFamily: "'Playfair Display', 'Cormorant Garamond', Georgia, serif" },
													className: "text-xs sm:text-sm md:text-base tracking-[0.45em] uppercase font-semibold text-silver-subtle pl-[0.45em]",
													children: "World"
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "h-px w-8 sm:w-16 bg-gradient-to-l from-transparent via-slate-300/50 to-slate-200/80" })
											]
										})
									]
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
								style: { color: "var(--text-soft)" },
								className: "font-sans text-sm sm:text-base leading-relaxed italic max-w-lg mx-auto font-medium",
								children: [
									"\"",
									site.homeMessage || "Some people make the world softer. You are one of them.",
									"\""
								]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "pt-2 flex justify-center",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "grid grid-cols-2 gap-2.5 w-full max-w-sm",
									children: [
										site.features?.hug !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											onClick: handleSpecialHeartTap,
											className: "group flex flex-col items-center justify-center gap-1.5 p-3 rounded-2xl border text-[10px] sm:text-xs font-bold shadow-sm transition-transform duration-150 active:scale-95 bg-[var(--card-subtle)] border-[var(--card-border)] text-[var(--accent)]",
											"aria-label": "Send Hug",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-5 h-5 text-rose-500 fill-rose-500 animate-heartbeat" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: ["Send Hug ", hugCount > 0 ? `(${hugCount})` : ""] })]
										}),
										site.features?.call !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											onClick: () => {
												triggerHaptic(50);
												makeNativePhoneCall(site.callPhoneNumber || "9817905531");
											},
											className: "flex flex-col items-center justify-center gap-1.5 p-3 rounded-2xl border text-[10px] sm:text-xs font-bold shadow-sm transition-transform duration-150 active:scale-95 bg-indigo-500/5 border-indigo-500/20 text-indigo-600 dark:text-indigo-400 cursor-pointer",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Phone, { className: "w-5 h-5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Wanna Talk To Me" })]
										}),
										site.features?.galleryUpload !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											onClick: () => onNavigate("cute-pic"),
											className: "flex flex-col items-center justify-center gap-1.5 p-3 rounded-2xl border text-[10px] sm:text-xs font-bold shadow-sm transition-transform duration-150 active:scale-95 bg-emerald-500/5 border-emerald-500/20 text-emerald-600 dark:text-emerald-400",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Camera, { className: "w-5 h-5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Send Pic 📸" })]
										}),
										site.features?.voiceNote !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											disabled: isUploadingVoice,
											onClick: () => {
												if (isStartingMic) return;
												if (!isRecording) startRecording();
												else stopRecording("send");
											},
											"aria-label": "Tap to record and send a voice note",
											"aria-pressed": isRecording,
											className: `relative flex flex-col items-center justify-center gap-1.5 p-3 rounded-2xl border text-[10px] sm:text-xs font-bold shadow-sm transition-transform duration-150 active:scale-95 select-none touch-manipulation cursor-pointer disabled:opacity-60 ${isRecording ? "bg-rose-500 border-rose-600 text-white shadow-lg shadow-rose-500/30" : "bg-amber-500/5 border-amber-500/20 text-amber-600 dark:text-amber-400"}`,
											children: [
												isRecording ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleStop, { className: "w-5 h-5 animate-pulse" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Mic, { className: "w-5 h-5" }),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: isStartingMic ? "Opening Mic..." : isUploadingVoice ? "Sending Voice..." : isRecording ? `${recordingTime}s · Tap to Send` : "Record Voice" }),
												isRecording && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "absolute top-1.5 right-1.5 flex h-2.5 w-2.5",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "animate-ping absolute inline-flex h-full w-full rounded-full bg-white opacity-75" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "relative inline-flex rounded-full h-2.5 w-2.5 bg-white" })]
												})
											]
										})
									]
								})
							}),
							(isRecording || recordedPreviewBlob) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "pt-2 max-w-sm mx-auto w-full animate-fade-in",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: "var(--card)",
										borderColor: isRecording ? "rgba(244, 63, 94, 0.5)" : "var(--card-border)",
										boxShadow: "0 8px 24px var(--shadow-color)"
									},
									className: "rounded-2xl border p-3.5 space-y-3 text-left",
									children: isRecording ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center justify-between gap-2",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center gap-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "inline-flex h-2.5 w-2.5 rounded-full bg-rose-500 animate-ping" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												style: { color: "var(--text)" },
												className: "text-xs font-bold",
												children: "Recording Voice Note..."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
											className: "text-xs font-mono font-bold text-rose-500 tabular-nums",
											children: [
												"00:",
												String(recordingTime).padStart(2, "0"),
												" / 01:00"
											]
										})]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "grid grid-cols-3 gap-2 pt-0.5",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: () => stopRecording("cancel"),
												className: "flex items-center justify-center gap-1 py-2 px-2.5 rounded-xl border border-slate-400/30 text-xs font-bold text-[var(--text-soft)] hover:bg-rose-500/10 hover:text-rose-500 transition-colors cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Cancel" })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: () => stopRecording("preview"),
												className: "flex items-center justify-center gap-1 py-2 px-2.5 rounded-xl border border-amber-500/30 bg-amber-500/10 text-xs font-bold text-amber-600 dark:text-amber-400 hover:bg-amber-500/20 transition-colors cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Volume2, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Preview" })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: () => stopRecording("send"),
												className: "flex items-center justify-center gap-1 py-2 px-2.5 rounded-xl bg-rose-500 hover:bg-rose-600 text-white text-xs font-bold shadow-sm transition-colors cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Send, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Send Now" })]
											})
										]
									})] }) : recordedPreviewBlob ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center justify-between",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
												style: { color: "var(--text)" },
												className: "text-xs font-bold flex items-center gap-1.5",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Mic, { className: "w-3.5 h-3.5 text-rose-500" }),
													"Voice Note Ready (",
													Math.max(1, recordingTime),
													"s)"
												]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: discardPreviewRecording,
												className: "text-[11px] font-bold text-rose-500 hover:underline flex items-center gap-1 cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3 h-3" }), "Discard"]
											})]
										}),
										recordedPreviewUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("audio", {
											src: recordedPreviewUrl,
											controls: true,
											className: "w-full h-9 rounded-lg"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "grid grid-cols-2 gap-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: () => void startRecording(),
												className: "py-2 px-3 rounded-xl border border-[var(--card-border)] text-xs font-bold text-[var(--text)] hover:bg-[var(--card-subtle)] transition-colors cursor-pointer",
												children: "Re-record 🎙️"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: () => uploadVoiceBlob(recordedPreviewBlob),
												className: "flex items-center justify-center gap-1.5 py-2 px-3 rounded-xl bg-rose-500 hover:bg-rose-600 text-white text-xs font-bold shadow-sm transition-colors cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Send, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Send Voice Note" })]
											})]
										})
									] }) : null
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
								slotId: "home_quick_actions",
								onNavigate,
								isDarkMode
							})
						]
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
					slotId: "home_after_hero",
					onNavigate,
					isDarkMode
				}),
				site.features?.countdown !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(BirthdayCountdownCard, {
					name,
					birthday,
					isAdminUser,
					isActive
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
					slotId: "home_before_rooms",
					onNavigate,
					isDarkMode
				})
			] }),
			showRoomsSection && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
					className: "space-y-4",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							style: {
								backgroundColor: "var(--card)",
								borderColor: "var(--card-border)",
								boxShadow: "0 6px 24px var(--shadow-color)"
							},
							className: "rounded-3xl p-5 sm:p-6 border flex items-center justify-between gap-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-1",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-4 h-4 fill-[var(--accent)] text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
										style: {
											color: "var(--text)",
											fontFamily: "'Century Gothic', 'Gothic A1', sans-serif"
										},
										className: "font-gothic text-xl sm:text-2xl font-bold tracking-wide",
										children: "Explore Your World"
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
									style: { color: "var(--text-soft)" },
									className: "text-xs font-medium",
									children: ["Special rooms, memories, letters & games crafted for ", name]
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
								style: { color: "var(--accent)" },
								className: "text-xs font-semibold shrink-0",
								children: [cards.length + (site.customTabs || []).filter((ct) => ct && ct.visible !== false).length, " Rooms"]
							})]
						}),
						viewMode === "full" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							id: "darling-player-slot",
							className: "w-full"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "grid grid-cols-1 sm:grid-cols-2 gap-3 sm:gap-4",
							children: [cards.map((card) => {
								const Icon = card.icon;
								return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									onClick: () => {
										triggerHaptic(30);
										romanticAudio.playChime();
										onNavigate(card.id);
									},
									style: {
										backgroundColor: "var(--card)",
										borderColor: "var(--card-border)",
										boxShadow: "0 2px 10px var(--shadow-color)"
									},
									className: "group text-left p-4 sm:p-5 rounded-2xl border transition-all duration-200 flex items-start gap-4 active:scale-[0.98] min-h-[48px] cursor-pointer hover:border-[var(--accent)] touch-manipulation",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										style: {
											backgroundColor: "var(--card-subtle)",
											color: "var(--accent)",
											borderColor: "var(--card-border)"
										},
										className: "w-12 h-12 rounded-xl border flex items-center justify-center shrink-0 group-hover:scale-105 transition-transform",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "w-6 h-6" })
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex-1 min-w-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center justify-between mb-1",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
												style: {
													color: "var(--text)",
													fontFamily: "'Century Gothic', 'Gothic A1', sans-serif"
												},
												className: "font-gothic text-base font-bold group-hover:text-[var(--accent)] transition-colors",
												children: card.title
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, { className: "w-4 h-4 text-[var(--text-soft)] group-hover:translate-x-1 group-hover:text-[var(--accent)] transition-all shrink-0" })]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--text-soft)" },
											className: "text-xs line-clamp-2 leading-relaxed font-medium",
											children: card.subtitle
										})]
									})]
								}, card.id);
							}), (site.customTabs || []).filter((ct) => ct && ct.visible !== false).sort((a, b) => (a.order || 0) - (b.order || 0)).map((ct) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								onClick: () => {
									triggerHaptic(30);
									romanticAudio.playChime();
									onNavigate(ct.id);
								},
								style: {
									backgroundColor: "var(--card)",
									borderColor: "var(--card-border)",
									boxShadow: "0 2px 10px var(--shadow-color)"
								},
								className: "group text-left p-4 sm:p-5 rounded-2xl border transition-all duration-200 flex items-start gap-4 active:scale-[0.98] min-h-[48px] cursor-pointer hover:border-[var(--accent)] touch-manipulation",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: "var(--card-subtle)",
										color: "var(--accent)",
										borderColor: "var(--card-border)"
									},
									className: "w-12 h-12 rounded-xl border flex items-center justify-center shrink-0 group-hover:scale-105 transition-transform text-xl",
									children: ct.emoji || "✨"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex-1 min-w-0",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center justify-between mb-1",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
											style: {
												color: "var(--text)",
												fontFamily: "'Century Gothic', 'Gothic A1', sans-serif"
											},
											className: "font-gothic text-base font-bold group-hover:text-[var(--accent)] transition-colors",
											children: ct.label
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, { className: "w-4 h-4 text-[var(--text-soft)] group-hover:translate-x-1 group-hover:text-[var(--accent)] transition-all shrink-0" })]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										style: { color: "var(--text-soft)" },
										className: "text-xs line-clamp-2 leading-relaxed font-medium",
										children: ct.subtitle || "Special room made just for you 💖"
									})]
								})]
							}, ct.id))]
						})
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
					slotId: "home_after_rooms",
					onNavigate,
					isDarkMode
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
					slotId: "home_bottom",
					onNavigate,
					isDarkMode
				})
			] }),
			isHeroPhotoOpen && typeof document !== "undefined" && (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				onClick: () => setIsHeroPhotoOpen(false),
				className: "fixed inset-0 z-[1500] w-screen h-[100dvh] max-h-[100dvh] overflow-hidden overscroll-none bg-black/92 backdrop-blur-md flex flex-col justify-between p-4 sm:p-6 animate-fade-in select-none",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between text-white z-10 shrink-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
							className: "font-serif text-sm sm:text-base font-bold",
							children: [
								"💖 ",
								name,
								"'s World"
							]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							onClick: () => setIsHeroPhotoOpen(false),
							className: "p-2.5 rounded-full bg-white/20 hover:bg-white/30 text-white transition-colors cursor-pointer",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-5 h-5" })
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						onClick: (e) => e.stopPropagation(),
						className: "flex-1 min-h-0 flex items-center justify-center p-2 overflow-hidden",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
							src: "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_1400/v1791174014/Dreamy_Monochrome_Romance_with_Hearts_cie0p4.png",
							alt: "Dreamy Monochrome Romance with Hearts",
							loading: "lazy",
							decoding: "async",
							className: "max-h-full max-w-full rounded-2xl object-contain shadow-2xl border border-white/10"
						})
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "text-center text-xs text-white/70 shrink-0 pb-1",
						children: "Tap anywhere to close"
					})
				]
			}), document.body)
		]
	});
});
//#endregion
//#region src/components/NameGameSection.tsx
var NameGameSection = ({ name, isDarkMode }) => {
	const site = useSite();
	const letterAttributes = site.nameMeanings && site.nameMeanings.length > 0 ? site.nameMeanings : DEFAULT_NAME_MEANINGS;
	const [revealed, setRevealed] = (0, import_react.useState)({});
	const toggleLetter = (idx) => {
		romanticAudio.playChime();
		setRevealed((prev) => ({
			...prev,
			[idx]: !prev[idx]
		}));
	};
	const revealAll = () => {
		romanticAudio.playChime();
		const all = {};
		letterAttributes.forEach((_, i) => all[i] = true);
		setRevealed(all);
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 animate-fade-in pb-12 max-w-xl mx-auto",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "text-center space-y-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h2", {
					style: { color: "var(--text)" },
					className: "font-serif text-3xl sm:text-4xl font-bold flex items-center justify-center gap-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-6 h-6 text-amber-500" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "The Name Game" })]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text-soft)" },
					className: "text-xs sm:text-sm italic font-medium",
					children: "\"Tap each letter of your name to reveal what you mean to the world.\""
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "space-y-3",
				children: letterAttributes.map((item, idx) => {
					const isOpened = !!revealed[idx];
					return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						onClick: () => toggleLetter(idx),
						style: {
							backgroundColor: isOpened ? "var(--card-subtle)" : "var(--card-solid)",
							borderColor: isOpened ? "var(--accent)" : "var(--card-border)",
							boxShadow: "0 4px 14px var(--shadow-color)"
						},
						className: "p-4 sm:p-5 rounded-2xl border transition-all duration-200 cursor-pointer select-none min-h-[56px] flex items-start gap-4 active:scale-[0.99] hover:border-[var(--accent)]",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: {
								backgroundColor: isOpened ? "var(--accent)" : "var(--card-subtle)",
								color: isOpened ? "var(--accent-text)" : "var(--accent)",
								borderColor: "var(--card-border)"
							},
							className: "w-12 h-12 rounded-xl border flex items-center justify-center font-serif text-2xl font-bold shrink-0 transition-transform shadow-xs",
							children: item.char
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex-1 min-w-0",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center justify-between mb-1",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
									style: { color: "var(--text)" },
									className: "font-sans font-bold text-base sm:text-lg",
									children: isOpened ? item.title : `Letter ${item.char} · Tap to reveal`
								}), isOpened && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 text-amber-500 animate-sparkle" })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								style: { color: isOpened ? "var(--text)" : "var(--text-soft)" },
								className: "text-xs sm:text-sm leading-relaxed font-semibold",
								children: isOpened ? item.desc : "Touch to uncover this golden quality..."
							})]
						})]
					}, idx);
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "text-center pt-2",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: revealAll,
					style: {
						borderColor: "var(--card-border)",
						color: "var(--accent)",
						backgroundColor: "var(--card-subtle)"
					},
					className: "min-h-[44px] px-6 py-2.5 rounded-full border text-xs font-bold hover:bg-[var(--card-border)] cursor-pointer",
					children: "Reveal All Letters ✨"
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
				slotId: "name_game_bottom",
				isDarkMode
			})
		]
	});
};
//#endregion
//#region src/storage.ts
var DEFAULT_PROGRESS = {
	saveEnabled: true,
	hugCount: 0,
	games: {
		played: 0,
		wins: 0,
		highScores: {
			catchHearts: 0,
			memoryMatch: 0,
			quiz: 0,
			loveMeter: 0
		}
	},
	lastVisitedSection: "home",
	seenMessages: [],
	totalVisits: 1,
	sessionDurationSeconds: 0,
	sectionsOpened: ["home"],
	secretLetterOpened: false,
	specialInteractions: {
		bouquetInteractions: 0,
		bottleInteractions: 0,
		couponsInteractions: 0
	},
	lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
};
var STORAGE_KEY = "kashishWorld";
/**
* Loads progress from localStorage with complete safety fallbacks.
*/
var loadProgress = () => {
	try {
		if (typeof window === "undefined" || !window.localStorage) return { ...DEFAULT_PROGRESS };
		const raw = window.localStorage.getItem(STORAGE_KEY);
		if (!raw) return { ...DEFAULT_PROGRESS };
		const parsed = JSON.parse(raw);
		return {
			saveEnabled: parsed.saveEnabled ?? DEFAULT_PROGRESS.saveEnabled,
			hugCount: typeof parsed.hugCount === "number" ? parsed.hugCount : DEFAULT_PROGRESS.hugCount,
			games: {
				played: typeof parsed.games?.played === "number" ? parsed.games.played : 0,
				wins: typeof parsed.games?.wins === "number" ? parsed.games.wins : 0,
				highScores: {
					catchHearts: parsed.games?.highScores?.catchHearts || 0,
					memoryMatch: parsed.games?.highScores?.memoryMatch || 0,
					quiz: parsed.games?.highScores?.quiz || 0,
					loveMeter: parsed.games?.highScores?.loveMeter || 0,
					...parsed.games?.highScores || {}
				}
			},
			lastVisitedSection: parsed.lastVisitedSection || "home",
			seenMessages: Array.isArray(parsed.seenMessages) ? parsed.seenMessages : [],
			totalVisits: typeof parsed.totalVisits === "number" ? parsed.totalVisits : 1,
			sessionDurationSeconds: typeof parsed.sessionDurationSeconds === "number" ? parsed.sessionDurationSeconds : 0,
			sectionsOpened: Array.isArray(parsed.sectionsOpened) && parsed.sectionsOpened.length > 0 ? parsed.sectionsOpened : ["home"],
			secretLetterOpened: Boolean(parsed.secretLetterOpened),
			specialInteractions: {
				bouquetInteractions: parsed.specialInteractions?.bouquetInteractions || 0,
				bottleInteractions: parsed.specialInteractions?.bottleInteractions || 0,
				couponsInteractions: parsed.specialInteractions?.couponsInteractions || 0
			},
			lastActivityDate: parsed.lastActivityDate || (/* @__PURE__ */ new Date()).toISOString()
		};
	} catch (err) {
		console.warn("LocalStorage is disabled or inaccessible:", err);
		return { ...DEFAULT_PROGRESS };
	}
};
/**
* Saves progress to localStorage if user has saveEnabled.
*/
var saveProgress = (data) => {
	try {
		if (typeof window === "undefined" || !window.localStorage) return;
		if (!data.saveEnabled) return;
		window.localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
	} catch (err) {
		console.warn("Unable to write to localStorage:", err);
	}
};
//#endregion
//#region src/components/LiveOverlaysAndNotifications.tsx
var OVERLAY_THEMES = {
	"velvet-rose": {
		name: "Velvet Rose & Gold",
		cardBg: "linear-gradient(165deg, #260e36 0%, #150722 52%, #2b0f2e 100%)",
		border: "rgba(244, 114, 182, 0.36)",
		glow: "0 24px 60px rgba(244, 63, 94, 0.32), 0 0 0 1px rgba(244, 114, 182, 0.22)",
		kickerText: "#f9a8d4",
		titleText: "#fff1f2",
		bodyText: "#fce7f3",
		quoteBg: "rgba(255, 255, 255, 0.045)",
		primaryBtn: "linear-gradient(135deg, #f43f5e 0%, #db2777 100%)",
		secondaryBtn: "rgba(255, 255, 255, 0.08)",
		iconBadge: "rgba(244, 63, 94, 0.18)",
		closeBtn: "rgba(255, 255, 255, 0.08)"
	},
	"golden-letter": {
		name: "Golden Candlelight",
		cardBg: "linear-gradient(165deg, #261509 0%, #160b04 55%, #2b1708 100%)",
		border: "rgba(251, 191, 36, 0.38)",
		glow: "0 24px 60px rgba(245, 158, 11, 0.28), 0 0 0 1px rgba(251, 191, 36, 0.22)",
		kickerText: "#fcd34d",
		titleText: "#fffbeb",
		bodyText: "#fef3c7",
		quoteBg: "rgba(251, 191, 36, 0.06)",
		primaryBtn: "linear-gradient(135deg, #f59e0b 0%, #d97706 100%)",
		secondaryBtn: "rgba(251, 191, 36, 0.1)",
		iconBadge: "rgba(245, 158, 11, 0.2)",
		closeBtn: "rgba(251, 191, 36, 0.1)"
	},
	"soft-blush": {
		name: "Soft Sakura Blush",
		cardBg: "linear-gradient(165deg, #fff5f8 0%, #ffe6f0 55%, #fff0f5 100%)",
		border: "rgba(214, 51, 108, 0.28)",
		glow: "0 24px 60px rgba(214, 51, 108, 0.22), 0 0 0 1px rgba(214, 51, 108, 0.16)",
		kickerText: "#be185d",
		titleText: "#4a0e27",
		bodyText: "#5c1634",
		quoteBg: "rgba(214, 51, 108, 0.06)",
		primaryBtn: "linear-gradient(135deg, #e11d48 0%, #be185d 100%)",
		secondaryBtn: "rgba(214, 51, 108, 0.09)",
		iconBadge: "rgba(225, 29, 72, 0.12)",
		closeBtn: "rgba(214, 51, 108, 0.1)"
	},
	"starlight-night": {
		name: "Midnight Starlight",
		cardBg: "linear-gradient(165deg, #111827 0%, #1e1b4b 55%, #191332 100%)",
		border: "rgba(196, 181, 253, 0.34)",
		glow: "0 24px 60px rgba(139, 92, 246, 0.3), 0 0 0 1px rgba(196, 181, 253, 0.2)",
		kickerText: "#c4b5fd",
		titleText: "#f5f3ff",
		bodyText: "#ede9fe",
		quoteBg: "rgba(196, 181, 253, 0.06)",
		primaryBtn: "linear-gradient(135deg, #8b5cf6 0%, #ec4899 100%)",
		secondaryBtn: "rgba(255, 255, 255, 0.08)",
		iconBadge: "rgba(139, 92, 246, 0.2)",
		closeBtn: "rgba(255, 255, 255, 0.08)"
	}
};
var OVERLAY_FONTS = {
	"romantic-serif": {
		name: "Romantic Serif (Cormorant & Poppins)",
		titleFont: "'Cormorant Garamond', 'Playfair Display', Georgia, serif",
		bodyFont: "'Poppins', system-ui, sans-serif",
		titleSize: "26px",
		bodySize: "14.5px"
	},
	handwriting: {
		name: "Love Diary Handwriting (Caveat)",
		titleFont: "'Caveat', 'Indie Flower', cursive",
		bodyFont: "'Caveat', 'Indie Flower', cursive",
		titleSize: "30px",
		bodySize: "21px"
	},
	calligraphy: {
		name: "Royal Script (Great Vibes & Serif)",
		titleFont: "'Great Vibes', 'Dancing Script', cursive",
		bodyFont: "'Cormorant Garamond', 'Playfair Display', Georgia, serif",
		titleSize: "31px",
		bodySize: "17px"
	},
	"modern-poppins": {
		name: "Clean Velvet Sans (Poppins)",
		titleFont: "'Poppins', system-ui, sans-serif",
		bodyFont: "'Poppins', system-ui, sans-serif",
		titleSize: "20px",
		bodySize: "14px"
	}
};
var LiveOverlaysAndNotifications = ({ onNavigate, defaultCallNumber }) => {
	const [activeNotif, setActiveNotif] = (0, import_react.useState)(null);
	const [notifImgResolved, setNotifImgResolved] = (0, import_react.useState)("");
	const [activeOverlay, setActiveOverlay] = (0, import_react.useState)(null);
	const [overlayImgResolved, setOverlayImgResolved] = (0, import_react.useState)("");
	const overlayAudioRef = import_react.useRef(null);
	const stopOverlayAudio = () => {
		try {
			if (overlayAudioRef.current) {
				overlayAudioRef.current.pause();
				overlayAudioRef.current.currentTime = 0;
				overlayAudioRef.current = null;
			}
		} catch {}
	};
	const activeOverlayIdRef = import_react.useRef(null);
	(0, import_react.useEffect)(() => {
		activeOverlayIdRef.current = activeOverlay?.id || null;
		if (typeof window !== "undefined") window.__kashishCompulsoryOverlayOpen = Boolean(activeOverlay);
		return () => {
			if (typeof window !== "undefined") window.__kashishCompulsoryOverlayOpen = false;
		};
	}, [activeOverlay]);
	(0, import_react.useEffect)(() => {
		const seenNotifIds = new Set(JSON.parse(localStorage.getItem("kashish_seen_notifs") || "[]"));
		const seenOverlayIds = new Set(JSON.parse(localStorage.getItem("kashish_seen_overlays") || "[]"));
		let unsubNotifs = null;
		let unsubOverlays = null;
		const cleanupFirestoreListeners = () => {
			if (unsubNotifs) {
				unsubNotifs();
				unsubNotifs = null;
			}
			if (unsubOverlays) {
				unsubOverlays();
				unsubOverlays = null;
			}
		};
		const unsubAuth = onAuthStateChanged(auth, (user) => {
			cleanupFirestoreListeners();
			if (!user) return;
			const qNotifs = query(collection(db, "notifications"), orderBy("createdAt", "desc"), limit(8));
			unsubNotifs = onSnapshot(qNotifs, (snap) => {
				if (auth.currentUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase()) return;
				const now = Date.now();
				snap.forEach((docSnap) => {
					const d = docSnap.data();
					const isTargetedSingle = Boolean(d.targetUser && String(d.targetUser).toUpperCase() !== "ALL");
					if (!isDocTargetedToCurrentUser(d)) return;
					if (seenNotifIds.has(docSnap.id) || hasCurrentUserRespondedToDoc(d.clickedAction)) {
						seenNotifIds.add(docSnap.id);
						return;
					}
					if (isTargetedSingle && d.seen && d.clickedAction) return;
					if (d.scheduledFor && d.scheduledFor > now) return;
					if (d.createdAt && now - d.createdAt < 864e5) {
						seenNotifIds.add(docSnap.id);
						try {
							localStorage.setItem("kashish_seen_notifs", JSON.stringify(Array.from(seenNotifIds)));
						} catch {}
						if (typeof window !== "undefined" && Boolean(window.AndroidApp && (window.AndroidApp.showNotificationWithButtons || window.AndroidApp.showNotification)) && window.AndroidApp) {
							const buttonsJson = JSON.stringify(Array.isArray(d.buttons) ? d.buttons : []);
							if (window.AndroidApp.showNotificationWithButtons) window.AndroidApp.showNotificationWithButtons(d.title || "New Message", d.message || "", buttonsJson, docSnap.id);
							else if (window.AndroidApp.showNotification) window.AndroidApp.showNotification(d.title || "New Message", d.message || "");
						} else {
							setActiveNotif({
								id: docSnap.id,
								...d
							});
							triggerHaptic(60);
							if (d.soundUrl && d.soundUrl !== "silent") resolveFirestoreMediaUrl(d.soundUrl).then((playUrl) => {
								if (!playUrl) return;
								const audio = new Audio(playUrl);
								audio.volume = .85;
								audio.play().catch(() => {});
							});
						}
						updateDoc(doc(db, "notifications", docSnap.id), {
							seen: true,
							seenAt: Date.now()
						}).catch(() => {});
					}
				});
			}, () => {});
			const qOverlays = query(collection(db, "overlays"), orderBy("createdAt", "desc"), limit(8));
			unsubOverlays = onSnapshot(qOverlays, (snap) => {
				if (auth.currentUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase()) return;
				const now = Date.now();
				const docs = snap.docs;
				const currentOpenId = activeOverlayIdRef.current;
				if (currentOpenId) {
					const openDoc = docs.find((d) => d.id === currentOpenId);
					if (openDoc) {
						const openData = openDoc.data();
						if (openData.dismissed || openData.clickedAction === "replaced_by_new_overlay") {
							stopOverlayAudio();
							setActiveOverlay(null);
							activeOverlayIdRef.current = null;
						} else setActiveOverlay((prev) => prev && prev.id === currentOpenId ? {
							...prev,
							clickedAction: openData.clickedAction
						} : prev);
					}
				}
				const validDueDocs = docs.filter((docSnap) => {
					const d = docSnap.data();
					if (d.dismissed || d.clickedAction === "replaced_by_new_overlay") return false;
					if (!isDocTargetedToCurrentUser(d)) return false;
					if (hasCurrentUserRespondedToDoc(d.clickedAction)) {
						seenOverlayIds.add(docSnap.id);
						return false;
					}
					if (d.scheduledFor && d.scheduledFor > now) return false;
					if (!d.createdAt || now - d.createdAt >= 864e5) return false;
					return true;
				});
				if (validDueDocs.length === 0) return;
				const newestDoc = validDueDocs[0];
				const olderPendingDocs = validDueDocs.slice(1);
				if (olderPendingDocs.length > 0) {
					olderPendingDocs.forEach((oldDoc) => {
						seenOverlayIds.add(oldDoc.id);
					});
					try {
						localStorage.setItem("kashish_seen_overlays", JSON.stringify(Array.from(seenOverlayIds)));
					} catch {}
				}
				if (!seenOverlayIds.has(newestDoc.id)) {
					seenOverlayIds.add(newestDoc.id);
					try {
						localStorage.setItem("kashish_seen_overlays", JSON.stringify(Array.from(seenOverlayIds)));
					} catch {}
					const d = newestDoc.data();
					const fullOverlay = {
						id: newestDoc.id,
						...d,
						phoneNumber: defaultCallNumber
					};
					stopOverlayAudio();
					let nativeOverlayDispatched = false;
					if ((typeof document !== "undefined" && document.hidden || typeof window !== "undefined" && Boolean(window.__kashishAppInBackground)) && isNativeApp()) nativeOverlayDispatched = triggerNativeSystemOverlay(fullOverlay);
					if (!nativeOverlayDispatched) {
						if (d.soundUrl && d.soundUrl !== "silent") resolveFirestoreMediaUrl(d.soundUrl).then((playUrl) => {
							if (!playUrl) return;
							stopOverlayAudio();
							const audio = new Audio(playUrl);
							audio.volume = .9;
							overlayAudioRef.current = audio;
							audio.play().catch(() => {});
						});
						activeOverlayIdRef.current = newestDoc.id;
						setActiveOverlay(fullOverlay);
						triggerHaptic(80);
					}
				}
			}, (err) => {
				console.error("[LiveOverlays] overlays sync error:", err?.message || err);
			});
		});
		const unsubToken = onIdTokenChanged(auth, async (user) => {
			if (user) try {
				syncNativeAuthToken(await user.getIdToken());
			} catch {}
		});
		const handleNativeOpenSection = (e) => {
			const customEv = e;
			if (customEv.detail) onNavigate(customEv.detail);
		};
		window.addEventListener("kashish-open-section", handleNativeOpenSection);
		return () => {
			cleanupFirestoreListeners();
			unsubAuth();
			unsubToken();
			stopOverlayAudio();
			window.removeEventListener("kashish-open-section", handleNativeOpenSection);
		};
	}, [defaultCallNumber, onNavigate]);
	(0, import_react.useEffect)(() => {
		if (activeNotif?.imageUrl) resolveFirestoreMediaUrl(activeNotif.imageUrl).then(setNotifImgResolved);
		else setNotifImgResolved("");
	}, [activeNotif]);
	(0, import_react.useEffect)(() => {
		if (activeOverlay?.imageUrl) resolveFirestoreMediaUrl(activeOverlay.imageUrl).then(setOverlayImgResolved);
		else setOverlayImgResolved("");
	}, [activeOverlay]);
	const handleNotifButton = async (btn) => {
		if (!activeNotif) return;
		const notifId = activeNotif.id;
		const existingClicked = activeNotif.clickedAction;
		const notifTitleText = activeNotif.title || "Notification";
		setActiveNotif(null);
		const cleanLabel = (btn.label || "Open").trim();
		const encodedAction = mergeUserResponseIntoClickedAction(existingClicked, cleanLabel, btn.action);
		const { name } = getCurrentUserIdentity();
		const writePromise = updateDoc(doc(db, "notifications", notifId), {
			seen: true,
			clickedAction: encodedAction,
			seenAt: Date.now()
		}).catch(() => {});
		logNativeActivity(`🔔 ${name} selected "${cleanLabel}" (${btn.action}) on notification "${notifTitleText}"`, false, "notification_response");
		await Promise.race([writePromise, new Promise((r) => setTimeout(r, 350))]);
		if (btn.action === "call_now") makeNativePhoneCall(btn.payload || defaultCallNumber);
		else if (btn.action === "open_section") onNavigate(btn.payload || "home");
		else if (btn.action === "open_url" && btn.payload) window.location.href = btn.payload;
	};
	const handleOverlayButton = async (btn) => {
		if (!activeOverlay) return;
		const overlayId = activeOverlay.id;
		const existingClicked = activeOverlay.clickedAction;
		const overlayTitleText = activeOverlay.title || "Overlay";
		const isTargetedSingle = Boolean(activeOverlay.targetUser && String(activeOverlay.targetUser).toUpperCase() !== "ALL");
		stopOverlayAudio();
		activeOverlayIdRef.current = null;
		if (typeof window !== "undefined") window.__kashishCompulsoryOverlayOpen = false;
		setActiveOverlay(null);
		const cleanLabel = (btn.label || "Continue").trim();
		const encodedAction = mergeUserResponseIntoClickedAction(existingClicked, cleanLabel, btn.action);
		const { name } = getCurrentUserIdentity();
		const writePromise = updateDoc(doc(db, "overlays", overlayId), {
			dismissed: isTargetedSingle,
			clickedAction: encodedAction,
			seenAt: Date.now()
		}).catch(() => {});
		logNativeActivity(`💖 ${name} selected "${cleanLabel}" (${btn.action}) on overlay "${overlayTitleText}"`, false, "overlay_response");
		await Promise.race([writePromise, new Promise((r) => setTimeout(r, 350))]);
		if (btn.action === "call_now") makeNativePhoneCall(btn.payload || defaultCallNumber);
		else if (btn.action === "open_section") {
			const target = btn.payload || "home";
			onNavigate(target);
			showNativeToast(`Opened ${target}`);
		} else if (btn.action === "open_url" && btn.payload) window.location.href = btn.payload;
	};
	const getButtonIcon = (action) => {
		if (action === "call_now") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Phone, { className: "w-4 h-4 shrink-0" });
		if (action === "open_section") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 shrink-0" });
		if (action === "open_url") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ExternalLink, { className: "w-4 h-4 shrink-0" });
		return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-4 h-4 shrink-0 fill-current" });
	};
	const themeKey = activeOverlay?.theme && OVERLAY_THEMES[activeOverlay.theme] ? activeOverlay.theme : "velvet-rose";
	const fontKey = activeOverlay?.fontStyle && OVERLAY_FONTS[activeOverlay.fontStyle] ? activeOverlay.fontStyle : "romantic-serif";
	const currentTheme = OVERLAY_THEMES[themeKey];
	const currentFont = OVERLAY_FONTS[fontKey];
	const isLightBlush = themeKey === "soft-blush";
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [activeNotif && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		style: {
			background: "linear-gradient(145deg, rgba(36, 14, 53, 0.96) 0%, rgba(22, 8, 36, 0.98) 100%)",
			borderColor: "rgba(244, 114, 182, 0.38)",
			boxShadow: "0 18px 45px rgba(244, 63, 94, 0.28), 0 0 0 1px rgba(244, 114, 182, 0.18)"
		},
		className: "fixed top-4 left-1/2 -translate-x-1/2 z-[1500] w-[92%] max-w-md text-pink-50 border p-4 rounded-[22px] backdrop-blur-xl flex flex-col gap-3 section-fade-slide",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex items-center gap-3.5",
			children: [
				notifImgResolved ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
					src: notifImgResolved,
					alt: "Kashishhh",
					className: "w-12 h-12 rounded-full object-cover shrink-0 border-2 border-pink-400/60"
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "relative w-12 h-12 shrink-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
						src: "/apple-touch-icon.png",
						alt: "Kashishhh",
						className: "w-12 h-12 rounded-full object-cover border-2 border-pink-400/60 shadow-sm"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "absolute -bottom-0.5 -right-0.5 w-5 h-5 rounded-full bg-rose-500 border border-[#160824] flex items-center justify-center",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-2.5 h-2.5 text-white fill-white" })
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex-1 min-w-0",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "text-[11px] font-medium text-pink-300/80 tracking-wide",
							children: "A Note For You · Just Now"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: { fontFamily: "'Cormorant Garamond', 'Playfair Display', Georgia, serif" },
							className: "text-[19px] font-bold text-white leading-tight truncate mt-0.5",
							children: activeNotif.title || "Special Message"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: { fontFamily: "'Poppins', system-ui, sans-serif" },
							className: "text-[13px] text-pink-100/90 mt-1 leading-snug break-words",
							children: activeNotif.message
						})
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: () => setActiveNotif(null),
					"aria-label": "Dismiss notification",
					className: "w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 text-pink-200 flex items-center justify-center shrink-0 cursor-pointer transition-colors",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
				})
			]
		}), Array.isArray(activeNotif.buttons) && activeNotif.buttons.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "flex flex-wrap gap-2 pt-1 border-t border-pink-400/20",
			children: activeNotif.buttons.slice(0, 3).map((btn, idx) => {
				const isPrimary = idx === 0;
				return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
					type: "button",
					onClick: () => handleNotifButton(btn),
					style: isPrimary ? {
						background: "linear-gradient(135deg, #f43f5e 0%, #db2777 100%)",
						color: "#ffffff"
					} : {
						background: "rgba(255, 255, 255, 0.09)",
						color: "#fce7f3",
						borderColor: "rgba(244, 114, 182, 0.3)"
					},
					className: `flex-1 min-w-[110px] py-2 px-3 rounded-xl text-xs font-semibold flex items-center justify-center gap-1.5 cursor-pointer transition-transform active:scale-[0.98] ${isPrimary ? "border-0 shadow-sm" : "border"}`,
					children: [getButtonIcon(btn.action), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "truncate",
						children: btn.label || "Open"
					})]
				}, idx);
			})
		})]
	}), activeOverlay && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "fixed inset-0 z-[1600] bg-[#0a0412]/80 backdrop-blur-md flex items-center justify-center p-4 section-fade-slide",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			style: {
				background: currentTheme.cardBg,
				borderColor: currentTheme.border,
				boxShadow: currentTheme.glow
			},
			className: "relative w-full max-w-sm rounded-[28px] border overflow-hidden p-6 text-center space-y-4",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: {
						color: currentTheme.kickerText,
						fontFamily: "'Poppins', system-ui, sans-serif"
					},
					className: "flex items-center justify-center gap-1.5 text-[11px] font-medium tracking-widest uppercase pt-1",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3 h-3 fill-current" }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "A Special Note For Kashish" }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3 h-3 fill-current" })
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "pt-1 flex justify-center",
					children: overlayImgResolved ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: { borderColor: currentTheme.border },
						className: "p-1 rounded-full border-2",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
							src: overlayImgResolved,
							alt: "",
							className: "w-24 h-24 rounded-full object-cover"
						})
					}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: {
							background: currentTheme.iconBadge,
							borderColor: currentTheme.border
						},
						className: "w-16 h-16 rounded-full border flex items-center justify-center",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, {
							style: { color: currentTheme.kickerText },
							className: "w-8 h-8 fill-current animate-heartbeat"
						})
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
					style: {
						fontFamily: currentFont.titleFont,
						fontSize: currentFont.titleSize,
						color: currentTheme.titleText
					},
					className: "font-bold leading-tight px-2",
					children: activeOverlay.title || "Thinking of You"
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						background: currentTheme.quoteBg,
						borderColor: currentTheme.border
					},
					className: "rounded-[18px] border px-4 py-3.5",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: {
							fontFamily: currentFont.bodyFont,
							fontSize: currentFont.bodySize,
							color: currentTheme.bodyText
						},
						className: "leading-relaxed whitespace-pre-wrap",
						children: activeOverlay.message
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: { fontFamily: "'Poppins', system-ui, sans-serif" },
					className: "pt-1.5 flex flex-col gap-2",
					children: Array.isArray(activeOverlay.buttons) && activeOverlay.buttons.length > 0 ? activeOverlay.buttons.slice(0, 3).map((btn, idx) => {
						const isPrimary = idx === 0;
						return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							onClick: () => handleOverlayButton(btn),
							style: isPrimary ? {
								background: currentTheme.primaryBtn,
								color: "#ffffff",
								boxShadow: "0 8px 22px rgba(244, 63, 94, 0.32)"
							} : {
								background: currentTheme.secondaryBtn,
								color: isLightBlush ? "#4a0e27" : "#fce7f3",
								borderColor: currentTheme.border
							},
							className: `w-full py-3 px-4 rounded-[14px] text-[13.5px] font-semibold flex items-center justify-center gap-2 cursor-pointer transition-transform active:scale-[0.98] ${isPrimary ? "border-0" : "border"}`,
							children: [getButtonIcon(btn.action), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: btn.label || "Continue" })]
						}, idx);
					}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
						onClick: () => {
							stopOverlayAudio();
							const isTargetedSingle = Boolean(activeOverlay.targetUser && String(activeOverlay.targetUser).toUpperCase() !== "ALL");
							const encodedAction = mergeUserResponseIntoClickedAction(activeOverlay.clickedAction, "Keep in My Heart", "dismiss");
							updateDoc(doc(db, "overlays", activeOverlay.id), {
								dismissed: isTargetedSingle,
								clickedAction: encodedAction,
								seenAt: Date.now()
							}).catch(() => {});
							activeOverlayIdRef.current = null;
							if (typeof window !== "undefined") window.__kashishCompulsoryOverlayOpen = false;
							setActiveOverlay(null);
						},
						style: {
							background: currentTheme.primaryBtn,
							color: "#ffffff",
							boxShadow: "0 8px 22px rgba(244, 63, 94, 0.32)"
						},
						className: "w-full py-3 px-4 rounded-[14px] text-[13.5px] font-semibold flex items-center justify-center gap-2 cursor-pointer",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-4 h-4 fill-current" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Keep in My Heart" })]
					})
				})
			]
		})
	})] });
};
//#endregion
//#region src/services/youtubeSearch.ts
var memoryCache = /* @__PURE__ */ new Map();
var videoMemoryCache = /* @__PURE__ */ new Map();
var inFlightSearches = /* @__PURE__ */ new Map();
var inFlightVideoSearches = /* @__PURE__ */ new Map();
var SESSION_CACHE_KEY = "kashish_ytmusic_catalog_cache_v5";
var SESSION_VIDEO_CACHE_KEY = "kashish_ytvideo_catalog_cache_v1";
var SEARCH_CACHE_STALE_MS = 3e5;
function getHighResThumbnailUrl(videoId) {
	if (!videoId) return "";
	return `https://i.ytimg.com/vi/${videoId}/hq720.jpg`;
}
function normalizeSquareThumbnail(rawUrl, videoId) {
	const clean = (rawUrl || "").trim();
	if (clean.includes("googleusercontent.com") || clean.includes("ggpht.com")) return clean.replace(/=w\d+-h\d+[^&?]*/, "=w544-h544-l90-rj");
	if (clean && (clean.startsWith("https://") || clean.startsWith("http://"))) return clean;
	if (videoId) return `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`;
	return clean;
}
try {
	if (typeof window !== "undefined" && window.sessionStorage) {
		const raw = window.sessionStorage.getItem(SESSION_CACHE_KEY);
		if (raw) {
			const parsed = JSON.parse(raw);
			Object.entries(parsed).forEach(([k, v]) => {
				if (v && Array.isArray(v.tracks) && v.tracks.length > 0) memoryCache.set(k, {
					tracks: v.tracks,
					cachedAt: typeof v.cachedAt === "number" ? v.cachedAt : Date.now()
				});
			});
		}
		const rawVid = window.sessionStorage.getItem(SESSION_VIDEO_CACHE_KEY);
		if (rawVid) {
			const parsedVid = JSON.parse(rawVid);
			Object.entries(parsedVid).forEach(([k, v]) => {
				if (v && Array.isArray(v.tracks) && v.tracks.length > 0) videoMemoryCache.set(k, {
					tracks: v.tracks,
					cachedAt: typeof v.cachedAt === "number" ? v.cachedAt : Date.now()
				});
			});
		}
	}
} catch {}
function saveToCache(key, results) {
	if (!results.length) return;
	const entry = {
		tracks: results,
		cachedAt: Date.now()
	};
	memoryCache.set(key, entry);
	try {
		if (typeof window !== "undefined" && window.sessionStorage) {
			const obj = {};
			const entries = Array.from(memoryCache.entries()).slice(-30);
			for (const [k, v] of entries) obj[k] = v;
			window.sessionStorage.setItem(SESSION_CACHE_KEY, JSON.stringify(obj));
		}
	} catch {}
}
function saveToVideoCache(key, results) {
	if (!results.length) return;
	const entry = {
		tracks: results,
		cachedAt: Date.now()
	};
	videoMemoryCache.set(key, entry);
	try {
		if (typeof window !== "undefined" && window.sessionStorage) {
			const obj = {};
			const entries = Array.from(videoMemoryCache.entries()).slice(-30);
			for (const [k, v] of entries) obj[k] = v;
			window.sessionStorage.setItem(SESSION_VIDEO_CACHE_KEY, JSON.stringify(obj));
		}
	} catch {}
}
function getCachedSearchEntry(rawQuery) {
	const normalized = rawQuery.trim().toLowerCase();
	if (!normalized) return null;
	const entry = memoryCache.get(normalized);
	if (!entry || entry.tracks.length === 0) return null;
	const isStale = Date.now() - entry.cachedAt > SEARCH_CACHE_STALE_MS;
	return {
		tracks: entry.tracks,
		isStale,
		cachedAt: entry.cachedAt
	};
}
function getCachedVideoSearchEntry(rawQuery) {
	const normalized = rawQuery.trim().toLowerCase();
	if (!normalized) return null;
	const entry = videoMemoryCache.get(normalized);
	if (!entry || entry.tracks.length === 0) return null;
	const isStale = Date.now() - entry.cachedAt > SEARCH_CACHE_STALE_MS;
	return {
		tracks: entry.tracks,
		isStale,
		cachedAt: entry.cachedAt
	};
}
function normalizeUserScope(userId) {
	return (userId || "guest").trim().replace(/[^a-zA-Z0-9_-]/g, "_") || "guest";
}
function getLastPlayedStorageKey(userId) {
	return `kashish_ytm_last_played_v2_${normalizeUserScope(userId)}`;
}
function getLastSearchStorageKey(userId) {
	return `kashish_ytm_last_search_v2_${normalizeUserScope(userId)}`;
}
function getRecentSearchesStorageKey(userId) {
	return `kashish_ytm_recent_queries_v1_${normalizeUserScope(userId)}`;
}
function loadUserLastPlayedTrack(userId) {
	try {
		if (typeof window === "undefined" || !window.localStorage) return null;
		const raw = window.localStorage.getItem(getLastPlayedStorageKey(userId));
		if (!raw) return null;
		const parsed = JSON.parse(raw);
		if (parsed && typeof parsed.videoId === "string" && parsed.videoId && parsed.title) return {
			...parsed,
			thumbnail: normalizeSquareThumbnail(parsed.thumbnail, parsed.videoId)
		};
	} catch {}
	return null;
}
function saveUserLastPlayedTrack(userId, track) {
	try {
		if (typeof window === "undefined" || !window.localStorage) return;
		const key = getLastPlayedStorageKey(userId);
		if (!track) window.localStorage.removeItem(key);
		else {
			window.localStorage.setItem(key, JSON.stringify(track));
			saveUserRecentPlayedTrack(userId, track);
		}
	} catch {}
}
function getRecentPlayedStorageKey(userId) {
	return `kashish_ytm_recent_played_v2_${normalizeUserScope(userId)}`;
}
function loadUserRecentPlayedTracks(userId) {
	try {
		if (typeof window === "undefined" || !window.localStorage) return [];
		const raw = window.localStorage.getItem(getRecentPlayedStorageKey(userId));
		if (!raw) return [];
		const parsed = JSON.parse(raw);
		if (Array.isArray(parsed)) return parsed.filter((t) => t && typeof t.videoId === "string" && t.videoId && t.title).map((t) => ({
			...t,
			thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId)
		}));
	} catch {}
	return [];
}
function saveUserRecentPlayedTrack(userId, track) {
	if (!track || !track.videoId) return loadUserRecentPlayedTracks(userId);
	const deduplicated = [track, ...loadUserRecentPlayedTracks(userId).filter((item) => item.videoId !== track.videoId)].slice(0, 15);
	try {
		if (typeof window === "undefined" || !window.localStorage) return deduplicated;
		window.localStorage.setItem(getRecentPlayedStorageKey(userId), JSON.stringify(deduplicated));
	} catch {}
	return deduplicated;
}
function loadUserLastSearch(userId) {
	try {
		if (typeof window === "undefined" || !window.localStorage) return null;
		const raw = window.localStorage.getItem(getLastSearchStorageKey(userId));
		if (!raw) return null;
		const parsed = JSON.parse(raw);
		if (parsed && typeof parsed.query === "string" && parsed.query.trim() && Array.isArray(parsed.results)) return {
			...parsed,
			results: parsed.results.map((t) => ({
				...t,
				thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId)
			})),
			videoResults: Array.isArray(parsed.videoResults) ? parsed.videoResults.map((t) => ({
				...t,
				mediaType: "video",
				thumbnail: t.thumbnail || `https://i.ytimg.com/vi/${t.videoId}/mqdefault.jpg`
			})) : []
		};
	} catch {}
	return null;
}
function saveUserLastSearch(userId, query, results, videoResults) {
	try {
		if (typeof window === "undefined" || !window.localStorage) return;
		const trimmed = query.trim();
		if (!trimmed) return;
		const existing = loadUserLastSearch(userId);
		const effectiveVideos = videoResults !== void 0 ? videoResults : existing && existing.query.toLowerCase() === trimmed.toLowerCase() ? existing.videoResults || [] : [];
		const payload = {
			query: trimmed,
			results,
			videoResults: effectiveVideos,
			timestamp: Date.now()
		};
		window.localStorage.setItem(getLastSearchStorageKey(userId), JSON.stringify(payload));
		if (results.length > 0) saveToCache(trimmed.toLowerCase(), results);
		if (effectiveVideos.length > 0) saveToVideoCache(trimmed.toLowerCase(), effectiveVideos);
	} catch {}
}
function loadUserRecentSearches(userId) {
	try {
		if (typeof window === "undefined" || !window.localStorage) return [];
		const raw = window.localStorage.getItem(getRecentSearchesStorageKey(userId));
		if (!raw) return [];
		const parsed = JSON.parse(raw);
		if (Array.isArray(parsed)) return parsed.filter((q) => typeof q === "string" && q.trim().length > 0);
	} catch {}
	return [];
}
function saveUserRecentSearch(userId, query) {
	const trimmed = query.trim();
	if (!trimmed) return loadUserRecentSearches(userId);
	const deduplicated = [trimmed, ...loadUserRecentSearches(userId).filter((item) => item.toLowerCase() !== trimmed.toLowerCase())].slice(0, 8);
	try {
		if (typeof window !== "undefined" && window.localStorage) window.localStorage.setItem(getRecentSearchesStorageKey(userId), JSON.stringify(deduplicated));
	} catch {}
	return deduplicated;
}
function removeUserRecentSearch(userId, queryToRemove) {
	const next = loadUserRecentSearches(userId).filter((item) => item.toLowerCase() !== queryToRemove.toLowerCase());
	try {
		if (typeof window !== "undefined" && window.localStorage) window.localStorage.setItem(getRecentSearchesStorageKey(userId), JSON.stringify(next));
	} catch {}
	return next;
}
function formatDuration(seconds) {
	if (!seconds || !Number.isFinite(seconds) || seconds <= 0) return "";
	const mins = Math.floor(seconds / 60);
	const secs = Math.floor(seconds % 60);
	return `${mins}:${secs < 10 ? "0" : ""}${secs}`;
}
function extractYouTubeId(input) {
	const trimmed = input.trim();
	if (/^[a-zA-Z0-9_-]{11}$/.test(trimmed)) return trimmed;
	const match = trimmed.match(/(?:(?:music\.)?youtube\.com\/(?:[^/]+\/.+\/|(?:v|e(?:mbed)?|shorts|live)\/|.*[?&]v=)|youtu\.be\/)([a-zA-Z0-9_-]{11})/);
	return match ? match[1] : null;
}
function fetchWithTimeout(url, parentSignal, timeoutMs = 4200) {
	const controller = new AbortController();
	const timer = globalThis.setTimeout(() => controller.abort(), timeoutMs);
	const onParentAbort = () => controller.abort();
	if (parentSignal) {
		if (parentSignal.aborted) {
			globalThis.clearTimeout(timer);
			controller.abort();
		} else parentSignal.addEventListener("abort", onParentAbort, { once: true });
	}
	return fetch(url, { signal: controller.signal }).finally(() => {
		globalThis.clearTimeout(timer);
		if (parentSignal) parentSignal.removeEventListener("abort", onParentAbort);
	});
}
/**
* Primary YouTube Music catalog search via the backend `/api/ytmusic/search` route
* (which executes the sigma67/ytmusicapi WEB_REMIX InnerTube Songs search against music.youtube.com).
*/
async function searchViaBackendYTMusicApi(query, refresh = false, signal) {
	const res = await fetchWithTimeout(`/api/ytmusic/search?q=${encodeURIComponent(query)}&type=songs${refresh ? "&refresh=1" : ""}`, signal, 4500);
	if (!res.ok) {
		let errDetail = `HTTP ${res.status}`;
		try {
			const errBody = await res.json();
			if (errBody?.error) errDetail = errBody.error;
		} catch {}
		throw new Error(`ytmusicapi backend error: ${errDetail}`);
	}
	const data = await res.json();
	const tracks = Array.isArray(data?.tracks) ? data.tracks : [];
	if (tracks.length === 0) throw new Error(`No YouTube Music catalog tracks returned for "${query}"`);
	return tracks;
}
/**
* Primary YouTube Videos search via backend `/api/ytmusic/search?type=videos`
* (combines YouTube Music Videos + standard YouTube WEB video search).
*/
async function searchVideosViaBackendApi(query, refresh = false, signal) {
	const res = await fetchWithTimeout(`/api/ytmusic/search?q=${encodeURIComponent(query)}&type=videos${refresh ? "&refresh=1" : ""}`, signal, 5e3);
	if (!res.ok) {
		let errDetail = `HTTP ${res.status}`;
		try {
			const errBody = await res.json();
			if (errBody?.error) errDetail = errBody.error;
		} catch {}
		throw new Error(`video search backend error: ${errDetail}`);
	}
	const data = await res.json();
	const videos = Array.isArray(data?.videos) ? data.videos : Array.isArray(data?.tracks) ? data.tracks : [];
	if (videos.length === 0) throw new Error(`No YouTube videos returned for "${query}"`);
	return videos.map((v) => ({
		...v,
		mediaType: "video",
		thumbnail: v.thumbnail?.trim() ? normalizeSquareThumbnail(v.thumbnail, v.videoId) : getHighResThumbnailUrl(v.videoId)
	}));
}
function sanitizeSongTitle(rawTitle) {
	let clean = String(rawTitle || "").trim();
	if (!clean) return "Untitled Song";
	clean = clean.replace(/\s*[\(\[\{]\s*(?:official\s*(?:music\s*)?video|full\s*video(?:\s*song)?|video\s*song|lyrical(?:\s*video)?|lyric\s*video|official\s*lyric\s*video|official\s*audio|audio\s*song|full\s*audio|4k\s*video|hd\s*video|8k\s*video|full\s*song(?:\s*with\s*lyrics)?)\s*[\)\]\}]\s*/gi, " ").replace(/\s*(?:[-|•:]\s*)?(?:full\s*video(?:\s*song)?|official\s*(?:music\s*)?video|video\s*song|lyrical\s*video)\b.*$/i, "").trim();
	if (clean.includes("|")) {
		const firstPipe = clean.split("|")[0].trim();
		if (firstPipe.length >= 2) clean = firstPipe;
	}
	return clean.replace(/\s+/g, " ").trim() || String(rawTitle || "").trim();
}
function sanitizeSongArtist(rawArtist) {
	return String(rawArtist || "").replace(/\s*-\s*Topic$/i, "").replace(/\bVEVO$/i, "").trim() || "Music Artist";
}
function isGenuineSongItem(title, durationSec) {
	const lower = String(title || "").toLowerCase();
	if (!lower) return false;
	if (/\b(official\s*trailer|movie\s*trailer|teaser|making\s*of|behind\s*the\s*scenes|dialogue\s*promo|full\s*movie|whatsapp\s*status|status\s*video|reaction\s*to|interview|press\s*conference|#shorts|yt\s*shorts)\b/i.test(lower)) return false;
	if (typeof durationSec === "number" && durationSec > 0 && (durationSec < 45 || durationSec > 960)) return false;
	return true;
}
/**
* Secondary YouTube Music catalog search (`filter=music_songs` ONLY — never generic YouTube videos)
* used if running in a standalone static WebView where `/api/ytmusic/search` is not local.
*/
async function searchViaPipedMusicSongsOnly(baseUrl, query, signal) {
	const res = await fetchWithTimeout(`${baseUrl}/search?q=${encodeURIComponent(query)}&filter=music_songs`, signal, 4200);
	if (!res.ok) throw new Error(`YouTube Music catalog endpoint (${baseUrl}) HTTP ${res.status}`);
	const data = await res.json();
	const items = Array.isArray(data?.items) ? data.items : [];
	const tracks = [];
	const seen = /* @__PURE__ */ new Set();
	for (const item of items) {
		const rawUrl = item?.url || "";
		const idMatch = rawUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/) || rawUrl.match(/\/([a-zA-Z0-9_-]{11})$/);
		const videoId = item?.id || (idMatch ? idMatch[1] : "");
		if (!videoId || seen.has(videoId)) continue;
		const rawTitle = String(item?.title || "").trim();
		const durSec = typeof item.duration === "number" ? item.duration : 0;
		if (!isGenuineSongItem(rawTitle, durSec)) continue;
		seen.add(videoId);
		tracks.push({
			videoId,
			title: sanitizeSongTitle(rawTitle),
			artist: sanitizeSongArtist(item.uploaderName || "YouTube Music Artist"),
			thumbnail: normalizeSquareThumbnail(item.thumbnail, videoId),
			durationText: formatDuration(durSec),
			durationSeconds: durSec,
			mediaType: "song",
			catalogSource: "youtube_music"
		});
	}
	if (typeof data?.nextpage === "string" && data.nextpage) try {
		const nextRes = await fetchWithTimeout(`${baseUrl}/nextpage/search?nextpage=${encodeURIComponent(data.nextpage)}&q=${encodeURIComponent(query)}&filter=music_songs`, signal, 3500);
		if (nextRes.ok) {
			const nextData = await nextRes.json();
			const nextItems = Array.isArray(nextData?.items) ? nextData.items : [];
			for (const item of nextItems) {
				const rawUrl = item?.url || "";
				const idMatch = rawUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/) || rawUrl.match(/\/([a-zA-Z0-9_-]{11})$/);
				const videoId = item?.id || (idMatch ? idMatch[1] : "");
				if (!videoId || seen.has(videoId)) continue;
				const rawTitle = String(item?.title || "").trim();
				const durSec = typeof item.duration === "number" ? item.duration : 0;
				if (!isGenuineSongItem(rawTitle, durSec)) continue;
				seen.add(videoId);
				tracks.push({
					videoId,
					title: sanitizeSongTitle(rawTitle),
					artist: sanitizeSongArtist(item.uploaderName || "Music Artist"),
					thumbnail: normalizeSquareThumbnail(item.thumbnail, videoId),
					durationText: formatDuration(durSec),
					durationSeconds: durSec,
					mediaType: "song",
					catalogSource: "youtube_music"
				});
			}
		}
	} catch {}
	if (tracks.length === 0) throw new Error(`No YouTube Music songs found on ${baseUrl}`);
	return tracks;
}
/**
* Secondary Piped video search (`filter=videos` + `filter=music_videos`) for standalone APK/WebViews.
*/
async function searchViaPipedVideos(baseUrl, query, signal) {
	const [musicVideosOutcome, generalVideosOutcome] = await Promise.allSettled([fetchWithTimeout(`${baseUrl}/search?q=${encodeURIComponent(query)}&filter=music_videos`, signal, 4200).then((r) => r.ok ? r.json() : null), fetchWithTimeout(`${baseUrl}/search?q=${encodeURIComponent(query)}&filter=videos`, signal, 4200).then((r) => r.ok ? r.json() : null)]);
	const combinedItems = [];
	if (musicVideosOutcome.status === "fulfilled" && Array.isArray(musicVideosOutcome.value?.items)) combinedItems.push(...musicVideosOutcome.value.items);
	if (generalVideosOutcome.status === "fulfilled" && Array.isArray(generalVideosOutcome.value?.items)) combinedItems.push(...generalVideosOutcome.value.items);
	const videos = [];
	const seen = /* @__PURE__ */ new Set();
	for (const item of combinedItems) {
		const rawUrl = item?.url || "";
		const idMatch = rawUrl.match(/[?&]v=([a-zA-Z0-9_-]{11})/) || rawUrl.match(/\/([a-zA-Z0-9_-]{11})$/);
		const videoId = item?.id || (idMatch ? idMatch[1] : "");
		if (!videoId || seen.has(videoId)) continue;
		seen.add(videoId);
		const durSec = typeof item.duration === "number" ? item.duration : 0;
		const views = typeof item.views === "number" && item.views > 0 ? item.views >= 1e6 ? `${(item.views / 1e6).toFixed(1)}M views` : item.views >= 1e3 ? `${Math.round(item.views / 1e3)}K views` : `${item.views} views` : void 0;
		videos.push({
			videoId,
			title: item.title || "Untitled Video",
			artist: item.uploaderName?.replace(/ - Topic$/i, "") || "YouTube Video",
			thumbnail: item.thumbnail?.trim() ? normalizeSquareThumbnail(item.thumbnail, videoId) : getHighResThumbnailUrl(videoId),
			durationText: formatDuration(durSec),
			durationSeconds: durSec,
			viewsText: views,
			mediaType: "video",
			catalogSource: "youtube_video"
		});
	}
	if (videos.length === 0) throw new Error(`No YouTube videos found on ${baseUrl}`);
	return videos;
}
async function resolveDirectVideoId(videoId, signal, mediaType = "song") {
	const res = await fetchWithTimeout(`https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=${videoId}&format=json`, signal, 3e3);
	if (!res.ok) throw new Error(`Invalid or unembeddable YouTube track ID (${videoId}): HTTP ${res.status}`);
	const info = await res.json();
	return {
		videoId,
		title: info?.title || `Track ${videoId}`,
		artist: info?.author_name?.replace(/ - Topic$/i, "") || "YouTube Artist",
		thumbnail: getHighResThumbnailUrl(videoId),
		durationText: "Direct",
		mediaType,
		catalogSource: mediaType === "video" ? "youtube_video" : "youtube_music"
	};
}
/**
* Searches the genuine YouTube Music Song Catalog (`WEB_REMIX` InnerTube / `filter=music_songs`).
*/
async function searchYouTubeSongs(rawQuery, signal, options) {
	const query = rawQuery.trim();
	if (!query) return [];
	const directId = extractYouTubeId(query);
	if (directId) return [await resolveDirectVideoId(directId, signal, "song")];
	const normalizedKey = query.toLowerCase();
	if (!options?.bypassCache) {
		const cached = memoryCache.get(normalizedKey);
		if (cached && cached.tracks.length > 0) return cached.tracks;
	}
	const existingInFlight = inFlightSearches.get(normalizedKey);
	if (existingInFlight && !signal?.aborted && !options?.bypassCache) return existingInFlight;
	const raceController = new AbortController();
	const onAbort = () => raceController.abort();
	if (signal) {
		if (signal.aborted) {
			raceController.abort();
			throw new DOMException("Aborted", "AbortError");
		}
		signal.addEventListener("abort", onAbort, { once: true });
	}
	const searchPromise = (async () => {
		try {
			const nativeBridgeSearch = async () => {
				const bridge = typeof window !== "undefined" ? window.AndroidApp : null;
				if (!bridge) throw new Error("Native bridge search unavailable");
				if (typeof bridge.searchYouTubeMusicAsync === "function") return (await searchNativeYouTubeMusicAsync(query, raceController.signal)).map((t) => ({
					...t,
					mediaType: "song",
					thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId)
				}));
				if (typeof bridge.searchYouTubeMusic !== "function") throw new Error("Native bridge search unavailable");
				const rawJson = bridge.searchYouTubeMusic(query);
				const parsed = JSON.parse(rawJson || "[]");
				if (!Array.isArray(parsed) || parsed.length === 0) throw new Error("Empty native YTMusic response");
				return parsed.map((t) => ({
					...t,
					mediaType: "song",
					thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId)
				}));
			};
			const isStaticHost = typeof window !== "undefined" && (window.location.hostname.endsWith(".web.app") || window.location.hostname.endsWith(".firebaseapp.com"));
			const fallbackDelayMs = typeof window !== "undefined" && Boolean(window.AndroidApp && (typeof window.AndroidApp.searchYouTubeMusicAsync === "function" || typeof window.AndroidApp.searchYouTubeMusic === "function")) || !isStaticHost ? 1600 : 0;
			const delayedPipedFallback = (baseUrl) => new Promise((resolve, reject) => {
				const timer = globalThis.setTimeout(() => {
					searchViaPipedMusicSongsOnly(baseUrl, query, raceController.signal).then(resolve, reject);
				}, fallbackDelayMs);
				raceController.signal.addEventListener("abort", () => {
					globalThis.clearTimeout(timer);
					reject(new DOMException("Aborted", "AbortError"));
				}, { once: true });
			});
			const catalogProviders = [
				nativeBridgeSearch(),
				...isStaticHost ? [] : [searchViaBackendYTMusicApi(query, Boolean(options?.bypassCache), raceController.signal)],
				delayedPipedFallback("https://pipedapi.ducks.party"),
				delayedPipedFallback("https://api.piped.private.coffee")
			];
			const isOfficialYtmArt = (url) => Boolean(url) && (url.includes("googleusercontent.com") || url.includes("ggpht.com"));
			const winner = (await Promise.any(catalogProviders)).filter((t) => isGenuineSongItem(t.title, t.durationSeconds)).map((t) => ({
				...t,
				title: sanitizeSongTitle(t.title),
				artist: sanitizeSongArtist(t.artist),
				mediaType: "song",
				catalogSource: "youtube_music",
				thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId)
			})).sort((a, b) => Number(isOfficialYtmArt(b.thumbnail)) - Number(isOfficialYtmArt(a.thumbnail)));
			raceController.abort();
			saveToCache(normalizedKey, winner);
			return winner;
		} catch (err) {
			if (signal?.aborted) throw new DOMException("Aborted", "AbortError");
			const subErrors = Array.isArray(err?.errors) ? err.errors.map((e) => e?.message || String(e)) : [err?.message || "Unknown YouTube Music search error"];
			throw new Error(`YouTube Music catalog search failed: ${subErrors[0]}`);
		} finally {
			inFlightSearches.delete(normalizedKey);
			if (signal) signal.removeEventListener("abort", onAbort);
		}
	})();
	inFlightSearches.set(normalizedKey, searchPromise);
	return searchPromise;
}
/**
* Searches YouTube Music Videos AND general YouTube Videos so any song that is missing
* from the YouTube Music audio catalog still appears in the Videos section.
*/
async function searchYouTubeVideos(rawQuery, signal, options) {
	const query = rawQuery.trim();
	if (!query) return [];
	const directId = extractYouTubeId(query);
	if (directId) return [await resolveDirectVideoId(directId, signal, "video")];
	const normalizedKey = query.toLowerCase();
	if (!options?.bypassCache) {
		const cached = videoMemoryCache.get(normalizedKey);
		if (cached && cached.tracks.length > 0) return cached.tracks;
	}
	const existingInFlight = inFlightVideoSearches.get(normalizedKey);
	if (existingInFlight && !signal?.aborted && !options?.bypassCache) return existingInFlight;
	const raceController = new AbortController();
	const onAbort = () => raceController.abort();
	if (signal) {
		if (signal.aborted) {
			raceController.abort();
			throw new DOMException("Aborted", "AbortError");
		}
		signal.addEventListener("abort", onAbort, { once: true });
	}
	const videoSearchPromise = (async () => {
		try {
			const isStaticHost = typeof window !== "undefined" && (window.location.hostname.endsWith(".web.app") || window.location.hostname.endsWith(".firebaseapp.com"));
			const fallbackDelayMs = isStaticHost ? 0 : 150;
			const delayedPipedVideoFallback = (baseUrl) => new Promise((resolve, reject) => {
				const timer = globalThis.setTimeout(() => {
					searchViaPipedVideos(baseUrl, query, raceController.signal).then(resolve, reject);
				}, fallbackDelayMs);
				raceController.signal.addEventListener("abort", () => {
					globalThis.clearTimeout(timer);
					reject(new DOMException("Aborted", "AbortError"));
				}, { once: true });
			});
			const nativeVideoSearch = async () => {
				return (await searchNativeYouTubeVideosAsync(query, raceController.signal)).map((t) => ({
					...t,
					mediaType: "video",
					thumbnail: getHighResThumbnailUrl(t.videoId)
				}));
			};
			const videoProviders = [
				nativeVideoSearch(),
				...isStaticHost ? [] : [searchVideosViaBackendApi(query, Boolean(options?.bypassCache), raceController.signal)],
				delayedPipedVideoFallback("https://pipedapi.ducks.party"),
				delayedPipedVideoFallback("https://api.piped.private.coffee")
			];
			const winner = (await Promise.any(videoProviders)).map((t) => ({
				...t,
				mediaType: "video",
				thumbnail: getHighResThumbnailUrl(t.videoId)
			}));
			raceController.abort();
			saveToVideoCache(normalizedKey, winner);
			return winner;
		} catch (err) {
			if (signal?.aborted) throw new DOMException("Aborted", "AbortError");
			const subErrors = Array.isArray(err?.errors) ? err.errors.map((e) => e?.message || String(e)) : [err?.message || "Unknown YouTube Video search error"];
			throw new Error(`YouTube Video search failed: ${subErrors[0]}`);
		} finally {
			inFlightVideoSearches.delete(normalizedKey);
			if (signal) signal.removeEventListener("abort", onAbort);
		}
	})();
	inFlightVideoSearches.set(normalizedKey, videoSearchPromise);
	return videoSearchPromise;
}
/**
* Revalidates a stale cached search query in the background without blocking UI.
*/
async function refreshSearchInBackground(rawQuery) {
	const [songsRes, videosRes] = await Promise.allSettled([searchYouTubeSongs(rawQuery, void 0, { bypassCache: true }), searchYouTubeVideos(rawQuery, void 0, { bypassCache: true })]);
	return {
		songs: songsRes.status === "fulfilled" ? songsRes.value : null,
		videos: videosRes.status === "fulfilled" ? videosRes.value : null
	};
}
var verifiedPlayableIdMap = /* @__PURE__ */ new Map();
function getKnownPlayableVideoId(videoId) {
	return verifiedPlayableIdMap.get(videoId) || videoId;
}
function rememberPlayableAlternative(originalVideoId, workingVideoId) {
	if (originalVideoId && workingVideoId) verifiedPlayableIdMap.set(originalVideoId, workingVideoId);
}
/**
* Finds an embeddable YouTube video or song alternative if the primary track has
* third-party embedding disabled by the uploader (YouTube Error 101 / 150 / 152).
* Prioritizes standard YouTube videos and lyrical/audio uploads because Topic Art Tracks frequently block embeds.
*/
async function findEmbeddableAlternative(track, triedVideoIds, signal) {
	try {
		const cleanTitle = (track.title || "").replace(/\(.*?\)|\[.*?\]/g, "").replace(/official\s*(music\s*)?video|full\s*video|music\s*video|lyric\s*video/gi, "").trim();
		const primaryArtist = (track.artist || "").replace(/ - Topic$/i, "").split(/[,&·|/]/)[0].trim();
		const altQuery = `${cleanTitle || track.title} ${primaryArtist}`.trim();
		const [videosRes, songsRes] = await Promise.allSettled([searchYouTubeVideos(altQuery, signal), searchYouTubeSongs(`${altQuery} song`, signal)]);
		const candidates = [];
		if (videosRes.status === "fulfilled") candidates.push(...videosRes.value);
		if (songsRes.status === "fulfilled") candidates.push(...songsRes.value);
		const normalizeWords = (str) => str.toLowerCase().replace(/[^a-z0-9\s]/g, " ").split(/\s+/).filter((w) => w.length >= 2);
		const targetWords = normalizeWords(cleanTitle || track.title);
		for (const candidate of candidates) {
			if (!candidate.videoId || triedVideoIds.has(candidate.videoId)) continue;
			const candTitleLower = candidate.title.toLowerCase();
			if (targetWords.length === 0 || targetWords.every((w) => candTitleLower.includes(w)) || targetWords.length >= 2 && targetWords.slice(0, 2).every((w) => candTitleLower.includes(w))) {
				rememberPlayableAlternative(track.videoId, candidate.videoId);
				return candidate;
			}
		}
		if (targetWords.length > 0) {
			const primaryWord = targetWords[0];
			for (const candidate of candidates) if (candidate.videoId && !triedVideoIds.has(candidate.videoId) && candidate.title.toLowerCase().includes(primaryWord)) {
				rememberPlayableAlternative(track.videoId, candidate.videoId);
				return candidate;
			}
		}
		for (const candidate of candidates) if (candidate.videoId && !triedVideoIds.has(candidate.videoId)) {
			rememberPlayableAlternative(track.videoId, candidate.videoId);
			return candidate;
		}
	} catch {}
	return null;
}
/**
* Proactively verifies whether `track.videoId` is embeddable and warms up its stream/artwork
* in the background so `Next` starts with near-zero delay.
*/
function prewarmTrackPlayback(videoId) {
	const cleanId = (videoId || "").trim();
	if (!cleanId) return;
	const playableId = getKnownPlayableVideoId(cleanId);
	try {
		if (typeof window !== "undefined" && typeof window.AndroidApp?.nativePreloadTrack === "function") window.AndroidApp.nativePreloadTrack(playableId);
	} catch {}
}
async function preloadNextTrackResources(track, isHighQuality, signal) {
	if (!track?.videoId) return "";
	const knownId = verifiedPlayableIdMap.get(track.videoId);
	if (knownId) {
		prewarmTrackPlayback(knownId);
		return knownId;
	}
	prewarmTrackPlayback(track.videoId);
	if (typeof window !== "undefined" && typeof Image !== "undefined") {
		const img = new Image();
		img.src = normalizeSquareThumbnail(track.thumbnail, track.videoId);
	}
	let playableId = track.videoId;
	try {
		const oembedRes = await fetchWithTimeout(`https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=${encodeURIComponent(track.videoId)}&format=json`, signal, 2800);
		if (oembedRes.ok) verifiedPlayableIdMap.set(track.videoId, track.videoId);
		else if (oembedRes.status === 401 || oembedRes.status === 403 || oembedRes.status === 404) {
			const alt = await findEmbeddableAlternative(track, /* @__PURE__ */ new Set([track.videoId]), signal);
			if (alt?.videoId) {
				playableId = alt.videoId;
				verifiedPlayableIdMap.set(track.videoId, playableId);
			}
		}
	} catch {}
	if (signal?.aborted) return playableId;
	try {
		if (typeof window !== "undefined" && typeof window.AndroidApp?.nativePreloadTrack === "function") window.AndroidApp.nativePreloadTrack(playableId);
		if (!(typeof window !== "undefined" && (window.location.hostname.endsWith(".web.app") || window.location.hostname.endsWith(".firebaseapp.com")))) {
			if ((await fetchWithTimeout(`/api/ytmusic/stream-info?videoId=${encodeURIComponent(playableId)}`, signal, 3200)).ok && !signal?.aborted) {
				const preloadBytes = isHighQuality ? 491520 : 196608;
				fetch(`/api/ytmusic/stream?videoId=${encodeURIComponent(playableId)}`, {
					headers: { Range: `bytes=0-${preloadBytes}` },
					signal
				}).catch(() => {});
			}
		}
	} catch {}
	return playableId;
}
var POPULAR_MUSIC_SUGGESTIONS = [
	"Tum Hi Ho Arijit Singh",
	"Kesariya Brahmastra",
	"Apna Bana Le Arijit Singh",
	"Pehle Bhi Main Vishal Mishra",
	"Satranga Animal",
	"O Maahi Dunki",
	"Chaleya Jawan",
	"Heeriye Jasleen Royal",
	"Raataan Lambiyan Shershaah",
	"Agar Tum Saath Ho",
	"Tere Hawaale Arijit Singh",
	"Sajni Laapataa Ladies",
	"Arijit Singh Romantic Hits",
	"Atif Aslam Best Songs",
	"Shreya Ghoshal Melodies",
	"KK Best Hindi Songs",
	"Zara Sa Jannat",
	"Tujh Mein Rab Dikhta Hai",
	"Kabira Yeh Jawaani Hai Deewani",
	"Ve Kamleya Rocky Aur Rani",
	"Phir Aur Kya Chahiye",
	"Husn Anuv Jain",
	"Diljit Dosanjh Hits",
	"Kishore Kumar Evergreen Songs",
	"90s Bollywood Romantic Songs",
	"Hindi Lo-Fi Chill Songs"
];
var suggestionMemoryCache = /* @__PURE__ */ new Map();
function sanitizeSuggestionQueryToSong(rawText) {
	return String(rawText || "").replace(/\b(?:full\s*video(?:\s*song)?|official\s*(?:music\s*)?video|video\s*song|music\s*video|hd\s*video|4k\s*video|lyrical\s*video|whatsapp\s*status|status\s*video|movie\s*trailer|official\s*trailer|teaser|#shorts|shorts)\b/gi, "").replace(/\s+/g, " ").trim();
}
function isVideoSuggestionNoise(rawText) {
	const lower = String(rawText || "").toLowerCase().trim();
	if (!lower) return true;
	if (/\b(trailer|teaser|full\s*movie|episode|interview|reaction|behind\s*the\s*scenes|making\s*of|whatsapp\s*status|status\s*video|shorts|vlog|gameplay)\b/i.test(lower)) return true;
	return false;
}
/**
* Returns instant 0ms search suggestions combining recent user searches,
* cached track titles/artists, and popular music queries — strictly filtered for Songs (no video noise).
*/
function getInstantSuggestions(rawQuery, recentSearches = [], limit = 6) {
	const q = rawQuery.replace(/\s+/g, " ").trim().toLowerCase();
	const seen = /* @__PURE__ */ new Set();
	const results = [];
	const normalizeKey = (str) => str.replace(/\s+/g, " ").replace(/\s*-\s*/g, " - ").trim().toLowerCase();
	const pushUnique = (text) => {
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
	for (const r of recentSearches) {
		const rKey = normalizeKey(r);
		if (rKey.includes(q) && (rKey !== q || q.length >= 4)) {
			pushUnique(r);
			if (results.length >= limit) return results;
		}
	}
	const cachedNet = suggestionMemoryCache.get(q);
	if (cachedNet) for (const item of cachedNet) {
		pushUnique(item);
		if (results.length >= limit) return results;
	}
	for (const p of POPULAR_MUSIC_SUGGESTIONS) if (p.toLowerCase().startsWith(q)) {
		pushUnique(p);
		if (results.length >= limit) return results;
	}
	for (const p of POPULAR_MUSIC_SUGGESTIONS) if (p.toLowerCase().includes(q)) {
		pushUnique(p);
		if (results.length >= limit) return results;
	}
	for (const [, entry] of memoryCache.entries()) for (const t of entry.tracks) {
		if (t.mediaType === "video") continue;
		if (t.title.toLowerCase().includes(q) || t.artist.toLowerCase().includes(q)) {
			pushUnique(`${sanitizeSongTitle(t.title)} - ${sanitizeSongArtist(t.artist)}`);
			if (results.length >= limit) return results;
		}
	}
	return results;
}
/**
* Fetches live YouTube Music song search autocomplete suggestions combined with instant local matches
* using pure fetch (never injecting cross-origin <script> tags) and stripping video clutter.
*/
async function fetchYouTubeSuggestions(rawQuery, recentSearches = [], signal, limit = 6) {
	const query = rawQuery.replace(/\s+/g, " ").trim();
	const instant = getInstantSuggestions(query, recentSearches, limit);
	if (!query) return instant;
	const key = query.toLowerCase();
	const cached = suggestionMemoryCache.get(key);
	if (cached && cached.length > 0) return getInstantSuggestions(query, recentSearches, limit);
	const fetchPipedSuggestions = async (baseUrl) => {
		const res = await fetchWithTimeout(`${baseUrl}/suggestions?query=${encodeURIComponent(query)}`, signal, 2e3);
		if (!res.ok) throw new Error("Piped suggestions failed");
		const data = await res.json();
		if (!Array.isArray(data) || data.length === 0) throw new Error("Empty suggestions");
		return data.map((s) => String(s || "").trim()).filter((s) => Boolean(s) && !isVideoSuggestionNoise(s)).map((s) => sanitizeSuggestionQueryToSong(s)).filter((s) => s.length >= 2);
	};
	const fetchNativeMusicSuggestions = async () => {
		const cleaned = (await fetchNativeSuggestionsAsync(query, signal)).filter((s) => Boolean(s) && !isVideoSuggestionNoise(s)).map((s) => sanitizeSuggestionQueryToSong(s)).filter((s) => s.length >= 2);
		if (cleaned.length === 0) throw new Error("Empty native music suggestions");
		return cleaned;
	};
	try {
		const liveList = await Promise.any([
			fetchNativeMusicSuggestions(),
			fetchPipedSuggestions("https://pipedapi.ducks.party"),
			fetchPipedSuggestions("https://api.piped.private.coffee")
		]);
		if (signal?.aborted) return instant;
		suggestionMemoryCache.set(key, liveList);
		const merged = [];
		const seen = /* @__PURE__ */ new Set();
		const normalizeKey = (str) => str.replace(/\s+/g, " ").replace(/\s*-\s*/g, " - ").trim().toLowerCase();
		const add = (val) => {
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
function createEmptyCategorizedResults() {
	return {
		songs: [],
		videos: [],
		albums: [],
		artists: [],
		community_playlists: [],
		featured_playlists: [],
		podcasts: [],
		episodes: []
	};
}
var categorizedMemoryCache = /* @__PURE__ */ new Map();
function extractYouTubeIdFromPipedUrl(url) {
	if (!url) return "";
	const match = url.match(/(?:v=|\/watch\?v=|youtu\.be\/)([a-zA-Z0-9_-]{11})/);
	return match ? match[1] : "";
}
async function fetchPipedCategoryFallback(query, filter, signal) {
	const pipedFilter = {
		albums: "music_albums",
		artists: "music_artists",
		community_playlists: "playlists",
		featured_playlists: "playlists",
		podcasts: "channels",
		episodes: "videos"
	}[filter];
	const searchQuery = filter === "podcasts" ? `${query} podcast` : filter === "episodes" ? `${query} podcast episode` : filter === "featured_playlists" ? `${query} official playlist` : query;
	for (const host of ["https://pipedapi.ducks.party", "https://api.piped.private.coffee"]) try {
		const res = await fetchWithTimeout(`${host}/search?q=${encodeURIComponent(searchQuery)}&filter=${encodeURIComponent(pipedFilter)}`, signal, 3200);
		if (!res.ok) continue;
		const data = await res.json();
		const rawItems = Array.isArray(data?.items) ? data.items : [];
		const mapped = [];
		const seen = /* @__PURE__ */ new Set();
		for (const item of rawItems) {
			const title = String(item?.name || item?.title || "").trim();
			if (!title) continue;
			const vid = extractYouTubeIdFromPipedUrl(item?.url);
			const browseId = String(item?.url || "").replace(/^\//, "");
			const id = vid || browseId || `${filter}_${title.toLowerCase()}`;
			if (seen.has(id)) continue;
			seen.add(id);
			const subParts = [];
			if (item?.uploaderName) subParts.push(String(item.uploaderName));
			if (typeof item?.subscribers === "number" && item.subscribers > 0) {
				const subs = item.subscribers >= 1e6 ? `${(item.subscribers / 1e6).toFixed(1)}M subscribers` : item.subscribers >= 1e3 ? `${Math.round(item.subscribers / 1e3)}K subscribers` : `${item.subscribers} subscribers`;
				subParts.push(subs);
			} else if (typeof item?.videos === "number" && item.videos > 0) subParts.push(`${item.videos} tracks`);
			mapped.push({
				id,
				category: filter,
				title,
				subtitle: subParts.join(" • ") || (filter === "artists" ? "Artist" : "Melodies"),
				thumbnail: String(item?.thumbnail || (vid ? `https://i.ytimg.com/vi/${vid}/hqdefault.jpg` : "")),
				videoId: vid || void 0,
				browseId: browseId || void 0,
				durationSeconds: typeof item?.duration === "number" && item.duration > 0 ? item.duration : void 0,
				artist: item?.uploaderName ? String(item.uploaderName) : void 0,
				mediaType: filter === "episodes" ? "song" : void 0
			});
			if (mapped.length >= 16) break;
		}
		if (mapped.length > 0) return mapped;
	} catch {}
	return [];
}
/**
* Fetches full YouTube Music categorized search results across all 9 filters:
* All, Songs, Videos, Albums, Artists, Community playlists, Featured playlists, Podcasts, Episodes.
* Uses local backend InnerTube endpoint first, then gracefully falls back to parallel
* native/Piped queries so both Web and offline/static APK builds populate every filter smoothly.
*/
async function searchYouTubeCategorized(rawQuery, filter = "all", signal) {
	const query = rawQuery.replace(/\s+/g, " ").trim();
	if (!query) return createEmptyCategorizedResults();
	const cacheKey = `${filter}::${query.toLowerCase()}`;
	const cached = categorizedMemoryCache.get(cacheKey);
	if (cached && Date.now() - cached.cachedAt < 3e5) return cached.data;
	try {
		const res = await fetchWithTimeout(`/api/ytmusic/search?q=${encodeURIComponent(query)}&type=categorized&filter=${encodeURIComponent(filter)}`, signal, 5800);
		if (res.ok) {
			if ((res.headers.get("content-type") || "").includes("application/json")) {
				const json = await res.json();
				if (json && (Array.isArray(json.songs) || Array.isArray(json.albums) || Array.isArray(json.artists))) {
					const parsed = {
						songs: Array.isArray(json.songs) ? json.songs : [],
						videos: Array.isArray(json.videos) ? json.videos : [],
						albums: Array.isArray(json.albums) ? json.albums : [],
						artists: Array.isArray(json.artists) ? json.artists : [],
						community_playlists: Array.isArray(json.community_playlists) ? json.community_playlists : [],
						featured_playlists: Array.isArray(json.featured_playlists) ? json.featured_playlists : [],
						podcasts: Array.isArray(json.podcasts) ? json.podcasts : [],
						episodes: Array.isArray(json.episodes) ? json.episodes : []
					};
					if (parsed.songs.length > 0 || parsed.videos.length > 0 || parsed.albums.length > 0 || parsed.artists.length > 0 || parsed.community_playlists.length > 0 || parsed.featured_playlists.length > 0 || parsed.podcasts.length > 0 || parsed.episodes.length > 0) {
						categorizedMemoryCache.set(cacheKey, {
							data: parsed,
							cachedAt: Date.now()
						});
						return parsed;
					}
				}
			}
		}
	} catch {}
	if (signal?.aborted) return createEmptyCategorizedResults();
	const fallback = createEmptyCategorizedResults();
	if (filter === "all") {
		const [songsRes, videosRes, albumsRes, artistsRes, playlistsRes] = await Promise.allSettled([
			searchYouTubeSongs(query, signal),
			searchYouTubeVideos(query, signal),
			fetchPipedCategoryFallback(query, "albums", signal),
			fetchPipedCategoryFallback(query, "artists", signal),
			fetchPipedCategoryFallback(query, "community_playlists", signal)
		]);
		if (songsRes.status === "fulfilled") fallback.songs = songsRes.value;
		if (videosRes.status === "fulfilled") fallback.videos = videosRes.value;
		if (albumsRes.status === "fulfilled") fallback.albums = albumsRes.value;
		if (artistsRes.status === "fulfilled") fallback.artists = artistsRes.value;
		if (playlistsRes.status === "fulfilled") fallback.community_playlists = playlistsRes.value;
	} else if (filter === "songs") fallback.songs = await searchYouTubeSongs(query, signal);
	else if (filter === "videos") fallback.videos = await searchYouTubeVideos(query, signal);
	else fallback[filter] = await fetchPipedCategoryFallback(query, filter, signal);
	if (filter === "all" || filter === "artists") {
		if (fallback.artists.length === 0 && fallback.songs.length > 0) {
			const seenArtists = /* @__PURE__ */ new Set();
			for (const s of fallback.songs) {
				const primaryArtist = (s.artist || "").split(/[,&]/)[0].trim();
				if (!primaryArtist || primaryArtist.toLowerCase().includes("youtube music") || seenArtists.has(primaryArtist.toLowerCase())) continue;
				seenArtists.add(primaryArtist.toLowerCase());
				fallback.artists.push({
					id: `artist_${primaryArtist.toLowerCase().replace(/[^a-z0-9]+/g, "_")}`,
					category: "artists",
					title: primaryArtist,
					subtitle: "Artist",
					thumbnail: s.thumbnail,
					artist: primaryArtist
				});
				if (fallback.artists.length >= 6) break;
			}
		}
	}
	if (filter === "all" || filter === "albums") {
		if (fallback.albums.length === 0 && fallback.songs.length > 0) {
			const seenAlbums = /* @__PURE__ */ new Set();
			for (const s of fallback.songs) {
				const albumName = (s.album || "").trim();
				if (!albumName || seenAlbums.has(albumName.toLowerCase())) continue;
				seenAlbums.add(albumName.toLowerCase());
				fallback.albums.push({
					id: `album_${albumName.toLowerCase().replace(/[^a-z0-9]+/g, "_")}`,
					category: "albums",
					title: albumName,
					subtitle: `Album • ${s.artist}`,
					thumbnail: s.thumbnail,
					artist: s.artist,
					album: albumName
				});
				if (fallback.albums.length >= 6) break;
			}
		}
	}
	categorizedMemoryCache.set(cacheKey, {
		data: fallback,
		cachedAt: Date.now()
	});
	return fallback;
}
//#endregion
//#region src/components/MusicSearchOverlay.tsx
var SEARCH_FILTERS = [
	{
		id: "all",
		label: "All"
	},
	{
		id: "songs",
		label: "Songs"
	},
	{
		id: "videos",
		label: "Videos"
	},
	{
		id: "albums",
		label: "Albums"
	},
	{
		id: "artists",
		label: "Artists"
	},
	{
		id: "community_playlists",
		label: "Community playlists"
	},
	{
		id: "featured_playlists",
		label: "Featured playlists"
	},
	{
		id: "podcasts",
		label: "Podcasts"
	},
	{
		id: "episodes",
		label: "Episodes"
	}
];
var QUICK_POPULAR_PICKS = [
	"Arijit Singh",
	"Apna Bana Le",
	"Diljit Dosanjh",
	"Anuv Jain",
	"Atif Aslam",
	"Pritam Romantic Hits"
];
var MusicSearchOverlay = ({ isOpen, initialQuery = "", recentSearches, currentTrackId, isPlaying, favoriteIds, coverAmbientRgb = "225, 29, 72", onClose, onAddRecentSearch, onRemoveRecentSearch, onClearRecentSearches, onPlaySong, onPlayVideo, onToggleFavorite }) => {
	const [query, setQuery] = (0, import_react.useState)(initialQuery);
	const [submittedQuery, setSubmittedQuery] = (0, import_react.useState)("");
	const [stage, setStage] = (0, import_react.useState)("history");
	const [activeFilter, setActiveFilter] = (0, import_react.useState)("all");
	const [suggestions, setSuggestions] = (0, import_react.useState)([]);
	const [results, setResults] = (0, import_react.useState)(createEmptyCategorizedResults);
	const [loadedFilters, setLoadedFilters] = (0, import_react.useState)(/* @__PURE__ */ new Set());
	const [isLoadingResults, setIsLoadingResults] = (0, import_react.useState)(false);
	const [isInputFocused, setIsInputFocused] = (0, import_react.useState)(false);
	const [viewportBox, setViewportBox] = (0, import_react.useState)(() => ({
		top: 0,
		height: typeof window !== "undefined" ? window.visualViewport?.height || window.innerHeight : 800,
		keyboardOpen: false
	}));
	const inputRef = (0, import_react.useRef)(null);
	const headerRef = (0, import_react.useRef)(null);
	const suggestAbortRef = (0, import_react.useRef)(null);
	const searchAbortRef = (0, import_react.useRef)(null);
	const baseHeightRef = (0, import_react.useRef)(typeof window !== "undefined" ? window.innerHeight : 800);
	const syncVisualViewport = (0, import_react.useCallback)(() => {
		if (typeof window === "undefined") return;
		const vv = window.visualViewport;
		const layoutHeight = window.innerHeight || document.documentElement.clientHeight || 800;
		if (layoutHeight > baseHeightRef.current) baseHeightRef.current = layoutHeight;
		if (vv) {
			const nextTop = Math.max(0, Math.round(vv.offsetTop));
			const nextHeight = Math.max(220, Math.round(vv.height));
			const keyboardOpen = Math.max(layoutHeight, baseHeightRef.current) - nextHeight > 110;
			setViewportBox((prev) => prev.top === nextTop && prev.height === nextHeight && prev.keyboardOpen === keyboardOpen ? prev : {
				top: nextTop,
				height: nextHeight,
				keyboardOpen
			});
		} else {
			const nextHeight = Math.max(220, Math.round(layoutHeight));
			setViewportBox((prev) => prev.top === 0 && prev.height === nextHeight && !prev.keyboardOpen ? prev : {
				top: 0,
				height: nextHeight,
				keyboardOpen: false
			});
		}
	}, []);
	(0, import_react.useEffect)(() => {
		if (!isOpen || typeof window === "undefined") return;
		baseHeightRef.current = window.innerHeight || 800;
		syncVisualViewport();
		const vv = window.visualViewport;
		const handleViewportChange = () => syncVisualViewport();
		vv?.addEventListener("resize", handleViewportChange);
		vv?.addEventListener("scroll", handleViewportChange);
		window.addEventListener("resize", handleViewportChange);
		window.addEventListener("orientationchange", handleViewportChange);
		const prevBodyOverflow = document.body.style.overflow;
		document.body.style.overflow = "hidden";
		return () => {
			vv?.removeEventListener("resize", handleViewportChange);
			vv?.removeEventListener("scroll", handleViewportChange);
			window.removeEventListener("resize", handleViewportChange);
			window.removeEventListener("orientationchange", handleViewportChange);
			document.body.style.overflow = prevBodyOverflow;
		};
	}, [isOpen, syncVisualViewport]);
	(0, import_react.useEffect)(() => {
		if (!isOpen) {
			setIsInputFocused(false);
			return;
		}
		if (initialQuery.trim()) setQuery(initialQuery);
		const raf = window.requestAnimationFrame(() => {
			syncVisualViewport();
			if (stage !== "results") inputRef.current?.focus({ preventScroll: true });
		});
		const settleTimer = window.setTimeout(syncVisualViewport, 250);
		return () => {
			window.cancelAnimationFrame(raf);
			window.clearTimeout(settleTimer);
		};
	}, [isOpen, syncVisualViewport]);
	(0, import_react.useEffect)(() => {
		if (!isOpen) {
			suggestAbortRef.current?.abort();
			searchAbortRef.current?.abort();
		}
	}, [isOpen]);
	(0, import_react.useEffect)(() => {
		if (!isOpen || stage !== "suggestions") return;
		const trimmed = query.trim();
		if (!trimmed) {
			setSuggestions([]);
			setStage("history");
			return;
		}
		setSuggestions(getInstantSuggestions(trimmed, recentSearches, 8));
		const timer = window.setTimeout(() => {
			suggestAbortRef.current?.abort();
			const controller = new AbortController();
			suggestAbortRef.current = controller;
			fetchYouTubeSuggestions(trimmed, recentSearches, controller.signal, 8).then((list) => {
				if (!controller.signal.aborted && list.length > 0) setSuggestions(list);
			}).catch(() => {});
		}, 110);
		return () => window.clearTimeout(timer);
	}, [
		isOpen,
		query,
		stage,
		recentSearches
	]);
	const executeCategorizedSearch = (0, import_react.useCallback)(async (rawTerm, filterToLoad = "all", isNewSearch = true) => {
		const cleanTerm = rawTerm.replace(/\s+/g, " ").trim();
		if (!cleanTerm) {
			setStage("history");
			return;
		}
		searchAbortRef.current?.abort();
		const controller = new AbortController();
		searchAbortRef.current = controller;
		setQuery(cleanTerm);
		setSubmittedQuery(cleanTerm);
		setActiveFilter(filterToLoad);
		setStage("results");
		inputRef.current?.blur();
		if (isNewSearch) {
			onAddRecentSearch(cleanTerm);
			setResults(createEmptyCategorizedResults());
			setLoadedFilters(/* @__PURE__ */ new Set());
		}
		setIsLoadingResults(true);
		try {
			const fetched = await searchYouTubeCategorized(cleanTerm, filterToLoad, controller.signal);
			if (controller.signal.aborted) return;
			setResults((prev) => {
				if (isNewSearch || filterToLoad === "all") return {
					songs: fetched.songs.length > 0 ? fetched.songs : prev.songs,
					videos: fetched.videos.length > 0 ? fetched.videos : prev.videos,
					albums: fetched.albums.length > 0 ? fetched.albums : prev.albums,
					artists: fetched.artists.length > 0 ? fetched.artists : prev.artists,
					community_playlists: fetched.community_playlists.length > 0 ? fetched.community_playlists : prev.community_playlists,
					featured_playlists: fetched.featured_playlists.length > 0 ? fetched.featured_playlists : prev.featured_playlists,
					podcasts: fetched.podcasts.length > 0 ? fetched.podcasts : prev.podcasts,
					episodes: fetched.episodes.length > 0 ? fetched.episodes : prev.episodes
				};
				return {
					...prev,
					[filterToLoad]: fetched[filterToLoad] || prev[filterToLoad]
				};
			});
			setLoadedFilters((prev) => new Set(prev).add(filterToLoad));
		} catch {} finally {
			if (!controller.signal.aborted) setIsLoadingResults(false);
		}
	}, [onAddRecentSearch]);
	const handleSelectFilter = (0, import_react.useCallback)((nextFilter) => {
		triggerHaptic(15);
		setActiveFilter(nextFilter);
		if (!submittedQuery) return;
		if (nextFilter === "all") return;
		const existingItems = results[nextFilter];
		if (!loadedFilters.has(nextFilter) || !existingItems || existingItems.length < 6) executeCategorizedSearch(submittedQuery, nextFilter, false);
	}, [
		submittedQuery,
		results,
		loadedFilters,
		executeCategorizedSearch
	]);
	const handleCatalogItemPress = (0, import_react.useCallback)((item) => {
		triggerHaptic(20);
		if (item.videoId) {
			const track = {
				videoId: item.videoId,
				title: item.title,
				artist: item.artist || item.subtitle || "YouTube Music",
				album: item.album,
				thumbnail: normalizeSquareThumbnail(item.thumbnail, item.videoId),
				durationText: item.durationText || "",
				durationSeconds: item.durationSeconds,
				viewsText: item.viewsText,
				mediaType: item.category === "videos" ? "video" : "song",
				catalogSource: item.category === "videos" ? "youtube_video" : "youtube_music"
			};
			if (item.category === "videos") onPlayVideo(track);
			else onPlaySong(track);
			return;
		}
		const scopedQuery = item.category === "artists" ? `${item.title} top songs` : item.category === "albums" ? `${item.title} ${item.artist || ""} album songs`.trim() : item.category === "podcasts" ? `${item.title} podcast episodes` : `${item.title} songs`;
		const targetFilter = item.category === "podcasts" ? "episodes" : "songs";
		executeCategorizedSearch(scopedQuery, targetFilter, true);
	}, [
		onPlaySong,
		onPlayVideo,
		executeCategorizedSearch
	]);
	const handleBackAction = (0, import_react.useCallback)(() => {
		triggerHaptic(15);
		if (stage === "results" && activeFilter !== "all") {
			setActiveFilter("all");
			return;
		}
		onClose();
	}, [
		stage,
		activeFilter,
		onClose
	]);
	(0, import_react.useEffect)(() => {
		if (!isOpen) return;
		const onKeyDown = (e) => {
			if (e.key === "Escape") {
				e.preventDefault();
				handleBackAction();
			}
		};
		window.addEventListener("keydown", onKeyDown);
		return () => window.removeEventListener("keydown", onKeyDown);
	}, [isOpen, handleBackAction]);
	if (!isOpen) return null;
	const renderSongRow = (song, idx) => {
		const isActive = currentTrackId === song.videoId;
		const isLiked = favoriteIds.has(song.videoId);
		const thumbUrl = normalizeSquareThumbnail(song.thumbnail, song.videoId);
		return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			onPointerDown: () => prewarmTrackPlayback(song.videoId),
			onClick: () => {
				triggerHaptic(20);
				onPlaySong({
					...song,
					mediaType: "song",
					catalogSource: "youtube_music"
				});
			},
			style: {
				backgroundColor: isActive ? "var(--ytm-accent-soft)" : "transparent",
				borderColor: isActive ? "var(--ytm-accent)" : "transparent"
			},
			className: "w-full flex items-center gap-3 px-2.5 py-2 rounded-xl border transition-colors cursor-pointer hover:opacity-95 active:scale-[0.99]",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: { backgroundColor: "var(--ytm-surface-elevated)" },
					className: "relative w-12 h-12 aspect-square rounded-lg overflow-hidden shrink-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
						src: thumbUrl,
						alt: song.title,
						loading: "lazy",
						decoding: "async",
						referrerPolicy: "no-referrer",
						onError: (e) => {
							const img = e.currentTarget;
							if (!img.dataset.fb) {
								img.dataset.fb = "1";
								img.src = `https://i.ytimg.com/vi/${song.videoId}/hqdefault.jpg`;
							}
						},
						className: "w-full h-full object-cover object-center"
					}), isActive && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "absolute inset-0 bg-black/50 flex items-center justify-center",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-end gap-[2px] h-3.5",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									style: { backgroundColor: "var(--ytm-accent)" },
									className: `w-[3px] rounded-full ${isPlaying ? "animate-bounce h-3" : "h-1.5"}`
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									style: { backgroundColor: "var(--ytm-accent)" },
									className: `w-[3px] rounded-full ${isPlaying ? "animate-pulse h-3.5" : "h-2.5"}`
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									style: { backgroundColor: "var(--ytm-accent)" },
									className: `w-[3px] rounded-full ${isPlaying ? "animate-bounce h-2" : "h-1.5"}`
								})
							]
						})
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "min-w-0 flex-1 text-left",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: isActive ? "var(--ytm-accent)" : "var(--ytm-text)" },
						className: "text-sm font-semibold truncate leading-snug",
						children: song.title
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						style: { color: "var(--ytm-text-muted)" },
						className: "text-xs truncate mt-0.5",
						children: [
							"Song • ",
							song.artist,
							song.durationText ? ` • ${song.durationText}` : ""
						]
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: (e) => {
						e.stopPropagation();
						triggerHaptic(15);
						onToggleFavorite(song);
					},
					"aria-label": isLiked ? "Unlike song" : "Like song",
					className: "w-10 h-10 rounded-full flex items-center justify-center shrink-0 cursor-pointer",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, {
						className: `w-4 h-4 ${isLiked ? "fill-current" : ""}`,
						style: { color: isLiked ? "var(--ytm-accent)" : "var(--ytm-text-muted)" }
					})
				})
			]
		}, `sr-song-${song.videoId}-${idx}`);
	};
	const renderVideoRow = (vid, idx) => {
		const isActive = currentTrackId === vid.videoId;
		const thumbUrl = normalizeSquareThumbnail(vid.thumbnail, vid.videoId);
		return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			onPointerDown: () => prewarmTrackPlayback(vid.videoId),
			onClick: () => {
				triggerHaptic(20);
				onPlayVideo({
					...vid,
					mediaType: "video",
					catalogSource: "youtube_video"
				});
			},
			style: {
				backgroundColor: isActive ? "var(--ytm-accent-soft)" : "transparent",
				borderColor: isActive ? "var(--ytm-accent)" : "transparent"
			},
			className: "w-full flex items-center gap-3 px-2.5 py-2 rounded-xl border transition-colors cursor-pointer active:scale-[0.99]",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: { backgroundColor: "var(--ytm-surface-elevated)" },
				className: "relative w-12 h-12 aspect-square rounded-lg overflow-hidden shrink-0",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
					src: thumbUrl,
					alt: vid.title,
					loading: "lazy",
					decoding: "async",
					referrerPolicy: "no-referrer",
					onError: (e) => {
						const img = e.currentTarget;
						if (!img.dataset.fb) {
							img.dataset.fb = "1";
							img.src = `https://i.ytimg.com/vi/${vid.videoId}/hqdefault.jpg`;
						}
					},
					className: "w-full h-full object-cover object-center"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "absolute inset-0 bg-black/30 flex items-center justify-center",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "w-6 h-6 rounded-full bg-black/75 text-white flex items-center justify-center",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-3 h-3 fill-current ml-0.5" })
					})
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "min-w-0 flex-1 text-left",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: isActive ? "var(--ytm-accent)" : "var(--ytm-text)" },
					className: "text-sm font-semibold line-clamp-2 leading-snug",
					children: vid.title
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: { color: "var(--ytm-text-muted)" },
					className: "text-xs truncate mt-0.5",
					children: [
						"Video • ",
						vid.artist,
						vid.viewsText ? ` • ${vid.viewsText}` : ""
					]
				})]
			})]
		}, `sr-vid-${vid.videoId}-${idx}`);
	};
	const renderCatalogRow = (item, idx) => {
		const isArtist = item.category === "artists";
		const IconFallback = item.category === "artists" ? User : item.category === "albums" ? Disc3 : item.category === "podcasts" || item.category === "episodes" ? Podcast : ListMusic;
		return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
			type: "button",
			onClick: () => handleCatalogItemPress(item),
			className: "w-full flex items-center gap-3 px-2.5 py-2 rounded-xl transition-colors cursor-pointer text-left active:scale-[0.99]",
			style: { backgroundColor: "transparent" },
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: {
					backgroundColor: "var(--ytm-surface-elevated)",
					borderColor: "var(--ytm-border)"
				},
				className: `w-12 h-12 aspect-square shrink-0 overflow-hidden border flex items-center justify-center ${isArtist ? "rounded-full" : "rounded-lg"}`,
				children: item.thumbnail ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
					src: item.thumbnail,
					alt: item.title,
					loading: "lazy",
					decoding: "async",
					referrerPolicy: "no-referrer",
					className: "w-full h-full object-cover object-center"
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(IconFallback, {
					className: "w-5 h-5",
					style: { color: "var(--ytm-text-muted)" }
				})
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "min-w-0 flex-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--ytm-text)" },
					className: "text-sm font-semibold truncate",
					children: item.title
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: { color: "var(--ytm-text-muted)" },
					className: "text-xs truncate mt-0.5",
					children: [item.subtitle, item.durationText ? ` • ${item.durationText}` : ""]
				})]
			})]
		}, `sr-cat-${item.category}-${item.id}-${idx}`);
	};
	const renderSectionHeader = (title, targetFilter, showViewAll) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "flex items-center justify-between px-2 pt-3 pb-1.5",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
			style: { color: "var(--ytm-text)" },
			className: "text-base font-bold tracking-tight",
			children: title
		}), showViewAll && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
			type: "button",
			onClick: () => handleSelectFilter(targetFilter),
			style: {
				color: "var(--ytm-accent)",
				borderColor: "var(--ytm-border)",
				backgroundColor: "var(--ytm-surface)"
			},
			className: "px-3 py-1 rounded-full border text-xs font-semibold whitespace-nowrap shrink-0 cursor-pointer active:scale-95",
			children: "View all"
		})]
	});
	const hasAnyResults = results.songs.length > 0 || results.videos.length > 0 || results.albums.length > 0 || results.artists.length > 0 || results.community_playlists.length > 0 || results.featured_playlists.length > 0 || results.podcasts.length > 0 || results.episodes.length > 0;
	const showKeyboardBar = viewportBox.keyboardOpen || isInputFocused;
	const dismissKeyboard = () => {
		triggerHaptic(12);
		inputRef.current?.blur();
		setIsInputFocused(false);
		window.setTimeout(syncVisualViewport, 120);
	};
	const overlayContent = /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		role: "dialog",
		"aria-modal": "true",
		"aria-label": "Music Search",
		style: {
			"--ytm-bg": "#08070d",
			"--ytm-surface": "rgba(20, 17, 30, 0.96)",
			"--ytm-surface-elevated": "#191526",
			"--ytm-border": "rgba(255, 255, 255, 0.12)",
			"--ytm-text": "#f8fafc",
			"--ytm-text-muted": "rgba(226, 232, 240, 0.74)",
			"--ytm-accent": "#ff3b6b",
			"--ytm-accent-soft": "rgba(255, 59, 107, 0.22)",
			"--ytm-accent-text": "#ffffff",
			"--ytm-chip-bg": "rgba(255, 255, 255, 0.1)",
			"--ytm-chip-text": "#f1f5f9",
			"--ytm-chip-active-bg": "#ffffff",
			"--ytm-chip-active-text": "#09080f",
			"--ytm-input-bg": "#1a1626",
			backgroundColor: "#08070d",
			backgroundImage: `radial-gradient(125% 65% at 50% -10%, rgba(${coverAmbientRgb}, 0.42) 0%, rgba(11, 9, 18, 0.97) 68%, #08070d 100%)`,
			color: "#f8fafc",
			top: `${viewportBox.top}px`,
			height: `${viewportBox.height}px`,
			paddingTop: viewportBox.top > 0 ? "0px" : "env(safe-area-inset-top, 0px)",
			paddingBottom: showKeyboardBar ? "0px" : "env(safe-area-inset-bottom, 0px)"
		},
		className: "ytm-opaque-dark fixed left-0 right-0 z-[200] w-full flex flex-col overflow-hidden transition-[height,top] duration-150 ease-out",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				ref: headerRef,
				style: {
					backgroundColor: "#0d0b16",
					borderColor: "var(--ytm-border)"
				},
				className: "shrink-0 border-b px-2.5 sm:px-4 py-2.5 z-10",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "max-w-3xl mx-auto flex items-center gap-1.5 sm:gap-2",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: handleBackAction,
							"aria-label": "Back",
							style: { color: "var(--ytm-text)" },
							className: "w-10 h-10 sm:w-11 sm:h-11 rounded-full flex items-center justify-center shrink-0 cursor-pointer active:scale-90",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowLeft, { className: "w-5 h-5" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
							onSubmit: (e) => {
								e.preventDefault();
								executeCategorizedSearch(query, "all", true);
							},
							style: {
								backgroundColor: "var(--ytm-input-bg)",
								borderColor: isInputFocused ? "var(--ytm-accent)" : "var(--ytm-border)"
							},
							className: "flex-1 flex items-center rounded-full border pl-3.5 pr-1.5 h-11 min-w-0 transition-colors",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									ref: inputRef,
									type: "search",
									inputMode: "search",
									enterKeyHint: "search",
									value: query,
									onFocus: () => {
										setIsInputFocused(true);
										syncVisualViewport();
										window.setTimeout(syncVisualViewport, 140);
										window.setTimeout(syncVisualViewport, 320);
										if (!query.trim()) setStage("history");
										else if (stage === "results") setStage("suggestions");
									},
									onBlur: () => {
										setIsInputFocused(false);
										window.setTimeout(syncVisualViewport, 140);
									},
									onChange: (e) => {
										const nextVal = e.target.value;
										setQuery(nextVal);
										if (!nextVal.trim()) setStage("history");
										else setStage("suggestions");
									},
									placeholder: "Search songs, artists, albums...",
									autoComplete: "off",
									autoCorrect: "off",
									spellCheck: false,
									style: {
										color: "var(--ytm-text)",
										WebkitTextFillColor: "var(--ytm-text)",
										caretColor: "var(--ytm-accent)",
										backgroundColor: "transparent"
									},
									className: "ytm-search-input flex-1 min-w-0 bg-transparent border-0 outline-none py-1.5"
								}),
								query && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onMouseDown: (e) => e.preventDefault(),
									onClick: () => {
										setQuery("");
										setStage("history");
										inputRef.current?.focus({ preventScroll: true });
									},
									"aria-label": "Clear search",
									style: { color: "var(--ytm-text-muted)" },
									className: "w-8 h-8 sm:w-9 sm:h-9 rounded-full flex items-center justify-center shrink-0 cursor-pointer",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "submit",
									"aria-label": "Search",
									style: {
										backgroundColor: query.trim() ? "var(--ytm-accent)" : "transparent",
										color: query.trim() ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)"
									},
									className: "w-8 h-8 sm:w-9 sm:h-9 rounded-full flex items-center justify-center shrink-0 cursor-pointer transition-colors",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: "w-4 h-4" })
								})
							]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onMouseDown: (e) => e.preventDefault(),
							onClick: () => {
								if (showKeyboardBar) dismissKeyboard();
								else onClose();
							},
							style: {
								backgroundColor: "var(--ytm-surface)",
								borderColor: "var(--ytm-border)",
								color: "var(--ytm-text)"
							},
							className: "h-9 px-3 rounded-full border text-xs font-bold shrink-0 cursor-pointer active:scale-95 transition-transform",
							children: showKeyboardBar ? "Done" : "Close"
						})
					]
				}), stage === "results" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "max-w-3xl mx-auto mt-2.5 flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5",
					children: SEARCH_FILTERS.map((f) => {
						const active = activeFilter === f.id;
						return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => handleSelectFilter(f.id),
							style: {
								backgroundColor: active ? "var(--ytm-chip-active-bg)" : "var(--ytm-chip-bg)",
								color: active ? "var(--ytm-chip-active-text)" : "var(--ytm-chip-text)",
								borderColor: active ? "var(--ytm-chip-active-bg)" : "var(--ytm-border)"
							},
							className: "px-3.5 py-1.5 rounded-xl border text-xs font-semibold whitespace-nowrap shrink-0 cursor-pointer transition-colors",
							children: f.label
						}, f.id);
					})
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "flex-1 overflow-y-auto overscroll-contain px-3 sm:px-5 pb-10",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "max-w-3xl mx-auto w-full pt-2",
					children: [
						stage === "history" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-4",
							children: [recentSearches.length > 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center justify-between px-2 py-1.5",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									style: { color: "var(--ytm-text-muted)" },
									className: "text-xs font-bold uppercase tracking-wider",
									children: "Recent Searches"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => {
										triggerHaptic(15);
										onClearRecentSearches();
									},
									style: { color: "var(--ytm-accent)" },
									className: "text-xs font-semibold cursor-pointer px-2 py-1",
									children: "Clear all"
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "space-y-0.5",
								children: recentSearches.map((item) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center gap-2 px-2 py-1.5 rounded-xl",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											onClick: () => void executeCategorizedSearch(item, "all", true),
											className: "flex-1 min-w-0 flex items-center gap-3 py-1.5 text-left cursor-pointer",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Clock, {
												className: "w-4 h-4 shrink-0",
												style: { color: "var(--ytm-text-muted)" }
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												style: { color: "var(--ytm-text)" },
												className: "text-sm font-medium truncate",
												children: item
											})]
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => {
												setQuery(item);
												setStage("suggestions");
												inputRef.current?.focus();
											},
											"aria-label": "Fill search",
											style: { color: "var(--ytm-text-muted)" },
											className: "w-9 h-9 rounded-full flex items-center justify-center shrink-0 cursor-pointer",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowUpLeft, { className: "w-4 h-4" })
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => onRemoveRecentSearch(item),
											"aria-label": "Remove history item",
											style: { color: "var(--ytm-text-muted)" },
											className: "w-9 h-9 rounded-full flex items-center justify-center shrink-0 cursor-pointer",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
										})
									]
								}, `hist-${item}`))
							})] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								style: {
									backgroundColor: "var(--ytm-surface)",
									borderColor: "var(--ytm-border)"
								},
								className: "rounded-2xl border p-5 text-center mt-2 space-y-2",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, {
										className: "w-7 h-7 mx-auto opacity-75",
										style: { color: "var(--ytm-accent)" }
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										style: { color: "var(--ytm-text)" },
										className: "text-sm font-semibold",
										children: "Search your favourite music"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-xs",
										children: "Your recent searches will appear right here for quick access."
									})
								]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "px-2 py-1.5 flex items-center gap-1.5",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, {
									className: "w-3.5 h-3.5",
									style: { color: "var(--ytm-accent)" }
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									style: { color: "var(--ytm-text-muted)" },
									className: "text-xs font-bold uppercase tracking-wider",
									children: "Popular Searches"
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "flex flex-wrap gap-2 px-1 pt-1",
								children: QUICK_POPULAR_PICKS.map((term) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => void executeCategorizedSearch(term, "all", true),
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)",
										color: "var(--ytm-text)"
									},
									className: "px-3.5 py-2 rounded-xl border text-xs font-semibold cursor-pointer active:scale-95",
									children: term
								}, term))
							})] })]
						}),
						stage === "suggestions" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-0.5",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => void executeCategorizedSearch(query, "all", true),
								style: {
									backgroundColor: "var(--ytm-accent-soft)",
									borderColor: "var(--ytm-border)"
								},
								className: "w-full flex items-center gap-3 px-3 py-3 rounded-xl border mb-2 text-left cursor-pointer",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, {
									className: "w-4 h-4 shrink-0",
									style: { color: "var(--ytm-accent)" }
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									style: { color: "var(--ytm-text)" },
									className: "text-sm font-semibold truncate",
									children: [
										"Search for “",
										query.trim(),
										"”"
									]
								})]
							}), suggestions.map((sug) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center gap-2 px-2 py-1 rounded-xl",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									onClick: () => void executeCategorizedSearch(sug, "all", true),
									className: "flex-1 min-w-0 flex items-center gap-3 py-2 text-left cursor-pointer",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, {
										className: "w-4 h-4 shrink-0",
										style: { color: "var(--ytm-text-muted)" }
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										style: { color: "var(--ytm-text)" },
										className: "text-sm font-medium truncate",
										children: sug
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => {
										setQuery(sug);
										inputRef.current?.focus();
									},
									"aria-label": "Fill suggestion",
									style: { color: "var(--ytm-text-muted)" },
									className: "w-9 h-9 rounded-full flex items-center justify-center shrink-0 cursor-pointer",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowUpLeft, { className: "w-4 h-4" })
								})]
							}, `sug-${sug}`))]
						}),
						stage === "results" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-4",
							children: [
								isLoadingResults && !hasAnyResults && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "py-12 flex flex-col items-center justify-center gap-3",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, {
										className: "w-7 h-7 animate-spin",
										style: { color: "var(--ytm-accent)" }
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-xs font-medium",
										children: [
											"Searching YouTube Music for “",
											submittedQuery,
											"”..."
										]
									})]
								}),
								activeFilter === "all" && hasAnyResults && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "space-y-4",
									children: [
										results.songs.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Songs", "songs", results.songs.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.songs.slice(0, 5).map((song, idx) => renderSongRow(song, idx))
											})]
										}),
										results.videos.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Videos", "videos", results.videos.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-1",
												children: results.videos.slice(0, 4).map((vid, idx) => renderVideoRow(vid, idx))
											})]
										}),
										results.albums.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Albums", "albums", results.albums.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.albums.slice(0, 4).map((item, idx) => renderCatalogRow(item, idx))
											})]
										}),
										results.artists.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Artists", "artists", results.artists.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.artists.slice(0, 4).map((item, idx) => renderCatalogRow(item, idx))
											})]
										}),
										results.community_playlists.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Community playlists", "community_playlists", results.community_playlists.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.community_playlists.slice(0, 4).map((item, idx) => renderCatalogRow(item, idx))
											})]
										}),
										results.featured_playlists.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Featured playlists", "featured_playlists", results.featured_playlists.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.featured_playlists.slice(0, 4).map((item, idx) => renderCatalogRow(item, idx))
											})]
										}),
										results.podcasts.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Podcasts", "podcasts", results.podcasts.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.podcasts.slice(0, 4).map((item, idx) => renderCatalogRow(item, idx))
											})]
										}),
										results.episodes.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "rounded-2xl border p-2 sm:p-3",
											children: [renderSectionHeader("Episodes", "episodes", results.episodes.length > 0), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-0.5",
												children: results.episodes.slice(0, 4).map((item, idx) => renderCatalogRow(item, idx))
											})]
										})
									]
								}),
								activeFilter !== "all" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "rounded-2xl border p-2 sm:p-3",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center justify-between px-2 py-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
												style: { color: "var(--ytm-text)" },
												className: "text-base font-bold",
												children: SEARCH_FILTERS.find((f) => f.id === activeFilter)?.label
											}), isLoadingResults && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, {
												className: "w-4 h-4 animate-spin",
												style: { color: "var(--ytm-accent)" }
											})]
										}),
										activeFilter === "songs" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "space-y-0.5",
											children: [results.songs.map((song, idx) => renderSongRow(song, idx)), !isLoadingResults && results.songs.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
												style: { color: "var(--ytm-text-muted)" },
												className: "text-xs text-center py-8",
												children: [
													"No songs found for “",
													submittedQuery,
													"”."
												]
											})]
										}),
										activeFilter === "videos" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "space-y-1",
											children: [results.videos.map((vid, idx) => renderVideoRow(vid, idx)), !isLoadingResults && results.videos.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
												style: { color: "var(--ytm-text-muted)" },
												className: "text-xs text-center py-8",
												children: [
													"No videos found for “",
													submittedQuery,
													"”."
												]
											})]
										}),
										activeFilter !== "songs" && activeFilter !== "videos" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "space-y-0.5",
											children: [results[activeFilter].map((item, idx) => renderCatalogRow(item, idx)), !isLoadingResults && results[activeFilter].length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
												style: { color: "var(--ytm-text-muted)" },
												className: "text-xs text-center py-8",
												children: [
													"No ",
													SEARCH_FILTERS.find((f) => f.id === activeFilter)?.label.toLowerCase(),
													" found for “",
													submittedQuery,
													"”."
												]
											})]
										})
									]
								}),
								!isLoadingResults && activeFilter === "all" && !hasAnyResults && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "rounded-2xl border p-6 text-center space-y-2",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Music, {
											className: "w-7 h-7 mx-auto opacity-70",
											style: { color: "var(--ytm-accent)" }
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
											style: { color: "var(--ytm-text)" },
											className: "text-sm font-semibold",
											children: [
												"No results found for “",
												submittedQuery,
												"”"
											]
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-xs",
											children: "Try another song title, artist name, or album."
										})
									]
								})
							]
						})
					]
				})
			}),
			showKeyboardBar && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: {
					backgroundColor: "var(--ytm-surface)",
					borderColor: "var(--ytm-border)"
				},
				className: "shrink-0 border-t px-3 sm:px-4 py-2 z-20",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "max-w-3xl mx-auto flex items-center justify-between gap-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: { color: "var(--ytm-text-muted)" },
						className: "text-xs font-medium truncate",
						children: query.trim() ? `Searching "${query.trim()}"` : "Type a song, artist, or album"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-2 shrink-0",
						children: [
							query.trim() && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onMouseDown: (e) => e.preventDefault(),
								onClick: () => void executeCategorizedSearch(query, "all", true),
								style: {
									backgroundColor: "var(--ytm-accent)",
									color: "var(--ytm-accent-text)"
								},
								className: "h-8 px-3.5 rounded-full text-xs font-bold flex items-center gap-1.5 cursor-pointer active:scale-95",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Search" })]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onMouseDown: (e) => e.preventDefault(),
								onClick: dismissKeyboard,
								style: {
									backgroundColor: "var(--ytm-surface-elevated)",
									borderColor: "var(--ytm-border)",
									color: "var(--ytm-text)"
								},
								className: "h-8 px-3.5 rounded-full border text-xs font-bold cursor-pointer active:scale-95",
								children: "Done"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onMouseDown: (e) => e.preventDefault(),
								onClick: onClose,
								style: { color: "var(--ytm-text-muted)" },
								className: "h-8 px-2.5 rounded-full text-xs font-semibold cursor-pointer active:scale-95",
								children: "Close"
							})
						]
					})]
				})
			})
		]
	});
	if (typeof document !== "undefined" && document.body) return (0, import_react_dom.createPortal)(overlayContent, document.body);
	return overlayContent;
};
//#endregion
//#region src/services/musicDiscoveryData.ts
var RELATED_MOOD_CHIPS = [
	{
		id: "context",
		name: "Match Current Song",
		emoji: "🎯",
		color: "#b8236d"
	},
	{
		id: "romantic",
		name: "Romantic",
		emoji: "💖",
		color: "#ec4899"
	},
	{
		id: "sad",
		name: "Sad",
		emoji: "🌧️",
		color: "#64748b"
	},
	{
		id: "happy",
		name: "Happy",
		emoji: "☀️",
		color: "#eab308"
	},
	{
		id: "chill",
		name: "Chill",
		emoji: "🌊",
		color: "#0ea5e9"
	},
	{
		id: "lofi",
		name: "Lo-Fi",
		emoji: "🌙",
		color: "#8b5cf6"
	},
	{
		id: "energetic",
		name: "Energetic",
		emoji: "🔥",
		color: "#ef4444"
	},
	{
		id: "workout",
		name: "Workout",
		emoji: "⚡",
		color: "#6366f1"
	},
	{
		id: "acoustic",
		name: "Acoustic",
		emoji: "☕",
		color: "#f97316"
	},
	{
		id: "sufi",
		name: "Sufi",
		emoji: "🕊️",
		color: "#10b981"
	}
];
/**
* Single Source of Truth — Canonical Verified Track Registry.
* Every track below has been verified against YouTube InnerTube + oEmbed for:
* 1) Exact videoId <-> Song Title & Artist match
* 2) High-resolution thumbnail availability at https://i.ytimg.com/vi/{videoId}/...
* 3) Embeddable playback support in YouTube IFrame Player
*/
var CANONICAL_DISCOVERY_CATALOG = {
	apnaBanaLe: {
		videoId: "UEvOsQBu1jY",
		title: "Apna Bana Le",
		artist: "Arijit Singh, Sachin-Jigar",
		album: "Bhediya",
		thumbnail: "https://i.ytimg.com/vi/UEvOsQBu1jY/maxresdefault.jpg",
		durationText: "3:25",
		durationSeconds: 205,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	kesariya: {
		videoId: "BddP6PYo2gs",
		title: "Kesariya",
		artist: "Arijit Singh, Pritam",
		album: "Brahmāstra",
		thumbnail: "https://i.ytimg.com/vi/BddP6PYo2gs/maxresdefault.jpg",
		durationText: "2:53",
		durationSeconds: 173,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	tumHiHo: {
		videoId: "Umqb9KENgmk",
		title: "Tum Hi Ho",
		artist: "Arijit Singh, Mithoon",
		album: "Aashiqui 2",
		thumbnail: "https://i.ytimg.com/vi/Umqb9KENgmk/maxresdefault.jpg",
		durationText: "4:28",
		durationSeconds: 268,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	lover: {
		videoId: "mH_LFkWxpI0",
		title: "Lover",
		artist: "Diljit Dosanjh",
		album: "MoonChild Era",
		thumbnail: "https://i.ytimg.com/vi/mH_LFkWxpI0/maxresdefault.jpg",
		durationText: "3:08",
		durationSeconds: 188,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	chaleya: {
		videoId: "VAdGW7QDJiU",
		title: "Chaleya",
		artist: "Arijit Singh, Shilpa Rao",
		album: "Jawan",
		thumbnail: "https://i.ytimg.com/vi/VAdGW7QDJiU/maxresdefault.jpg",
		durationText: "3:08",
		durationSeconds: 188,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	heeriye: {
		videoId: "RLzC55ai0eo",
		title: "Heeriye",
		artist: "Jasleen Royal, Arijit Singh",
		album: "Heeriye",
		thumbnail: "https://i.ytimg.com/vi/RLzC55ai0eo/maxresdefault.jpg",
		durationText: "3:19",
		durationSeconds: 199,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	raataanLambiyan: {
		videoId: "orYf6VDtj_k",
		title: "Raataan Lambiyan",
		artist: "Jubin Nautiyal, Asees Kaur",
		album: "Shershaah",
		thumbnail: "https://i.ytimg.com/vi/orYf6VDtj_k/maxresdefault.jpg",
		durationText: "3:54",
		durationSeconds: 234,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	pehleBhiMain: {
		videoId: "iAIBF2ngbWY",
		title: "Pehle Bhi Main",
		artist: "Vishal Mishra, Raj Shekhar",
		album: "Animal",
		thumbnail: "https://i.ytimg.com/vi/iAIBF2ngbWY/maxresdefault.jpg",
		durationText: "4:09",
		durationSeconds: 249,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	satranga: {
		videoId: "HrnrqYxYrbk",
		title: "Satranga",
		artist: "Arijit Singh, Shreyas Puranik",
		album: "Animal",
		thumbnail: "https://i.ytimg.com/vi/HrnrqYxYrbk/maxresdefault.jpg",
		durationText: "4:33",
		durationSeconds: 273,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	oMaahi: {
		videoId: "Etkd-07gnxM",
		title: "O Maahi",
		artist: "Arijit Singh, Pritam",
		album: "Dunki",
		thumbnail: "https://i.ytimg.com/vi/Etkd-07gnxM/maxresdefault.jpg",
		durationText: "4:06",
		durationSeconds: 246,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	agarTumSaathHo: {
		videoId: "sK7riqg2mr4",
		title: "Agar Tum Saath Ho",
		artist: "Alka Yagnik, Arijit Singh",
		album: "Tamasha",
		thumbnail: "https://i.ytimg.com/vi/sK7riqg2mr4/maxresdefault.jpg",
		durationText: "5:42",
		durationSeconds: 342,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	tereHawaale: {
		videoId: "KUpwupYj_tY",
		title: "Tere Hawaale",
		artist: "Arijit Singh, Shilpa Rao",
		album: "Laal Singh Chaddha",
		thumbnail: "https://i.ytimg.com/vi/KUpwupYj_tY/maxresdefault.jpg",
		durationText: "5:31",
		durationSeconds: 331,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	sajni: {
		videoId: "k3g_WjLCsXM",
		title: "Sajni",
		artist: "Arijit Singh, Ram Sampath",
		album: "Laapataa Ladies",
		thumbnail: "https://i.ytimg.com/vi/k3g_WjLCsXM/maxresdefault.jpg",
		durationText: "2:26",
		durationSeconds: 146,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	kabira: {
		videoId: "jHNNMj5bNQw",
		title: "Kabira",
		artist: "Tochi Raina, Rekha Bhardwaj",
		album: "Yeh Jawaani Hai Deewani",
		thumbnail: "https://i.ytimg.com/vi/jHNNMj5bNQw/maxresdefault.jpg",
		durationText: "4:12",
		durationSeconds: 252,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	shayad: {
		videoId: "MJyKN-8UncM",
		title: "Shayad",
		artist: "Arijit Singh, Pritam",
		album: "Love Aaj Kal",
		thumbnail: "https://i.ytimg.com/vi/MJyKN-8UncM/maxresdefault.jpg",
		durationText: "3:10",
		durationSeconds: 190,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	bornToShine: {
		videoId: "dCmp56tSSmA",
		title: "Born to Shine",
		artist: "Diljit Dosanjh",
		album: "G.O.A.T.",
		thumbnail: "https://i.ytimg.com/vi/dCmp56tSSmA/maxresdefault.jpg",
		durationText: "3:38",
		durationSeconds: 218,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	bars52: {
		videoId: "4DfVxVeqk2o",
		title: "52 Bars",
		artist: "Karan Aujla, Ikky",
		album: "Four You",
		thumbnail: "https://i.ytimg.com/vi/4DfVxVeqk2o/maxresdefault.jpg",
		durationText: "3:42",
		durationSeconds: 222,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	softly: {
		videoId: "cWMxCE2HTag",
		title: "Softly",
		artist: "Karan Aujla, Ikky",
		album: "Making Memories",
		thumbnail: "https://i.ytimg.com/vi/cWMxCE2HTag/maxresdefault.jpg",
		durationText: "2:51",
		durationSeconds: 171,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	husn: {
		videoId: "gJLVTKhTnog",
		title: "Husn",
		artist: "Anuv Jain",
		album: "Husn Single",
		thumbnail: "https://i.ytimg.com/vi/gJLVTKhTnog/maxresdefault.jpg",
		durationText: "4:00",
		durationSeconds: 240,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	baarishein: {
		videoId: "PJWemSzExXs",
		title: "Baarishein",
		artist: "Anuv Jain",
		album: "Baarishein Single",
		thumbnail: "https://i.ytimg.com/vi/PJWemSzExXs/maxresdefault.jpg",
		durationText: "3:28",
		durationSeconds: 208,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	alagAasmaan: {
		videoId: "vA86QFrXoho",
		title: "Alag Aasmaan",
		artist: "Anuv Jain",
		album: "Alag Aasmaan Single",
		thumbnail: "https://i.ytimg.com/vi/vA86QFrXoho/maxresdefault.jpg",
		durationText: "3:46",
		durationSeconds: 226,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	gul: {
		videoId: "SmaY7RfBgas",
		title: "Gul",
		artist: "Anuv Jain",
		album: "Gul Single",
		thumbnail: "https://i.ytimg.com/vi/SmaY7RfBgas/maxresdefault.jpg",
		durationText: "3:45",
		durationSeconds: 225,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	kasoor: {
		videoId: "BmUe3-sfr7E",
		title: "Kasoor",
		artist: "Prateek Kuhad",
		album: "Shehron Ke Raaz",
		thumbnail: "https://i.ytimg.com/vi/BmUe3-sfr7E/maxresdefault.jpg",
		durationText: "3:30",
		durationSeconds: 210,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	coldMess: {
		videoId: "Il7Nv270zNk",
		title: "cold/mess",
		artist: "Prateek Kuhad",
		album: "cold/mess",
		thumbnail: "https://i.ytimg.com/vi/Il7Nv270zNk/maxresdefault.jpg",
		durationText: "6:08",
		durationSeconds: 368,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	chooLo: {
		videoId: "sFMRqxCexDk",
		title: "Choo Lo",
		artist: "The Local Train",
		album: "Aalas Ka Pedh",
		thumbnail: "https://i.ytimg.com/vi/sFMRqxCexDk/maxresdefault.jpg",
		durationText: "3:54",
		durationSeconds: 234,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	aaogeTumKabhi: {
		videoId: "i96UO8-GFvw",
		title: "Aaoge Tum Kabhi",
		artist: "The Local Train",
		album: "Aalas Ka Pedh",
		thumbnail: "https://i.ytimg.com/vi/i96UO8-GFvw/maxresdefault.jpg",
		durationText: "4:25",
		durationSeconds: 265,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	kunFayaKun: {
		videoId: "T94PHkuydcw",
		title: "Kun Faya Kun",
		artist: "A.R. Rahman, Javed Ali, Mohit Chauhan",
		album: "Rockstar",
		thumbnail: "https://i.ytimg.com/vi/T94PHkuydcw/maxresdefault.jpg",
		durationText: "6:21",
		durationSeconds: 381,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	raanjhanaa: {
		videoId: "vgm1u2gPxzw",
		title: "Raanjhanaa",
		artist: "Jaswinder Singh, Shiraz Uppal, A.R. Rahman",
		album: "Raanjhanaa",
		thumbnail: "https://i.ytimg.com/vi/vgm1u2gPxzw/maxresdefault.jpg",
		durationText: "3:10",
		durationSeconds: 190,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	afreenAfreen: {
		videoId: "kw4tT7SCmaY",
		title: "Afreen Afreen",
		artist: "Rahat Fateh Ali Khan, Momina Mustehsan",
		album: "Coke Studio 9",
		thumbnail: "https://i.ytimg.com/vi/kw4tT7SCmaY/maxresdefault.jpg",
		durationText: "6:45",
		durationSeconds: 405,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	pasoori: {
		videoId: "5Eqb_-j3FDA",
		title: "Pasoori",
		artist: "Ali Sethi, Shae Gill",
		album: "Coke Studio 14",
		thumbnail: "https://i.ytimg.com/vi/5Eqb_-j3FDA/maxresdefault.jpg",
		durationText: "4:37",
		durationSeconds: 277,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	kahaniSuno: {
		videoId: "KgdBrGHviv4",
		title: "Kahani Suno 2.0",
		artist: "Kaifi Khalil",
		album: "Kahani Suno",
		thumbnail: "https://i.ytimg.com/vi/KgdBrGHviv4/maxresdefault.jpg",
		durationText: "2:52",
		durationSeconds: 172,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	faasle: {
		videoId: "EiiOYwqk3A0",
		title: "Faasle",
		artist: "Aditya Rikhari",
		album: "Faasle Single",
		thumbnail: "https://i.ytimg.com/vi/EiiOYwqk3A0/maxresdefault.jpg",
		durationText: "3:37",
		durationSeconds: 217,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	iraaday: {
		videoId: "Qwm6BSGrOq0",
		title: "Iraaday",
		artist: "Abdul Hannan, Rovalio",
		album: "Iraaday Single",
		thumbnail: "https://i.ytimg.com/vi/Qwm6BSGrOq0/maxresdefault.jpg",
		durationText: "2:14",
		durationSeconds: 134,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	nadaanParinde: {
		videoId: "6MgsHSAcI9k",
		title: "Nadaan Parinde",
		artist: "A.R. Rahman, Mohit Chauhan",
		album: "Rockstar",
		thumbnail: "https://i.ytimg.com/vi/6MgsHSAcI9k/maxresdefault.jpg",
		durationText: "6:42",
		durationSeconds: 402,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	zinda: {
		videoId: "Ax0G_P2dSBw",
		title: "Zinda",
		artist: "Siddharth Mahadevan, Shankar-Ehsaan-Loy",
		album: "Bhaag Milkha Bhaag",
		thumbnail: "https://i.ytimg.com/vi/Ax0G_P2dSBw/maxresdefault.jpg",
		durationText: "3:30",
		durationSeconds: 210,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	karHarMaidaanFateh: {
		videoId: "9iIX4PBplAY",
		title: "Kar Har Maidaan Fateh",
		artist: "Sukhwinder Singh, Shreya Ghoshal",
		album: "Sanju",
		thumbnail: "https://i.ytimg.com/vi/9iIX4PBplAY/maxresdefault.jpg",
		durationText: "3:32",
		durationSeconds: 212,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	veKamleya: {
		videoId: "QXJyMpxd210",
		title: "Ve Kamleya",
		artist: "Arijit Singh, Shreya Ghoshal, Pritam",
		album: "Rocky Aur Rani Kii Prem Kahaani",
		thumbnail: "https://i.ytimg.com/vi/QXJyMpxd210/maxresdefault.jpg",
		durationText: "4:07",
		durationSeconds: 247,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	phirAurKyaChahiye: {
		videoId: "8sLS2knUa6Y",
		title: "Phir Aur Kya Chahiye",
		artist: "Arijit Singh, Sachin-Jigar",
		album: "Zara Hatke Zara Bachke",
		thumbnail: "https://i.ytimg.com/vi/8sLS2knUa6Y/maxresdefault.jpg",
		durationText: "4:26",
		durationSeconds: 266,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	hawayein: {
		videoId: "cYOB941gyXI",
		title: "Hawayein",
		artist: "Arijit Singh, Pritam",
		album: "Jab Harry Met Sejal",
		thumbnail: "https://i.ytimg.com/vi/cYOB941gyXI/maxresdefault.jpg",
		durationText: "4:50",
		durationSeconds: 290,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	subhanallah: {
		videoId: "QYO6AlxiRE4",
		title: "Subhanallah",
		artist: "Sreerama Chandra, Shilpa Rao, Pritam",
		album: "Yeh Jawaani Hai Deewani",
		thumbnail: "https://i.ytimg.com/vi/QYO6AlxiRE4/maxresdefault.jpg",
		durationText: "4:09",
		durationSeconds: 249,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	dilDiyanGallan: {
		videoId: "SAcpESN_Fk4",
		title: "Dil Diyan Gallan",
		artist: "Atif Aslam, Vishal-Shekhar",
		album: "Tiger Zinda Hai",
		thumbnail: "https://i.ytimg.com/vi/SAcpESN_Fk4/maxresdefault.jpg",
		durationText: "4:20",
		durationSeconds: 260,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	zaraSa: {
		videoId: "5I2sD8l_B4E",
		title: "Zara Sa",
		artist: "KK, Pritam",
		album: "Jannat",
		thumbnail: "https://i.ytimg.com/vi/5I2sD8l_B4E/maxresdefault.jpg",
		durationText: "5:03",
		durationSeconds: 303,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	mastMagan: {
		videoId: "xitSoRb5jq0",
		title: "Mast Magan",
		artist: "Arijit Singh, Chinmayi Sripada",
		album: "2 States",
		thumbnail: "https://i.ytimg.com/vi/xitSoRb5jq0/maxresdefault.jpg",
		durationText: "4:40",
		durationSeconds: 280,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	zaalima: {
		videoId: "hhdSyBHuI88",
		title: "Zaalima",
		artist: "Arijit Singh, Harshdeep Kaur, JAM8",
		album: "Raees",
		thumbnail: "https://i.ytimg.com/vi/hhdSyBHuI88/maxresdefault.jpg",
		durationText: "4:59",
		durationSeconds: 299,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	channaMereya: {
		videoId: "284Ov7ysmfA",
		title: "Channa Mereya",
		artist: "Arijit Singh, Pritam",
		album: "Ae Dil Hai Mushkil",
		thumbnail: "https://i.ytimg.com/vi/284Ov7ysmfA/maxresdefault.jpg",
		durationText: "4:49",
		durationSeconds: 289,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	bekhayali: {
		videoId: "VOLKJJvfAbg",
		title: "Bekhayali",
		artist: "Sachet Tandon, Sachet-Parampara",
		album: "Kabir Singh",
		thumbnail: "https://i.ytimg.com/vi/VOLKJJvfAbg/maxresdefault.jpg",
		durationText: "6:11",
		durationSeconds: 371,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	withYou: {
		videoId: "n2dVFdqMYGA",
		title: "With You",
		artist: "AP Dhillon",
		album: "With You Single",
		thumbnail: "https://i.ytimg.com/vi/n2dVFdqMYGA/maxresdefault.jpg",
		durationText: "2:35",
		durationSeconds: 155,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	hassHass: {
		videoId: "jADTdg-o8i0",
		title: "Hass Hass",
		artist: "Diljit Dosanjh, Sia",
		album: "Hass Hass Single",
		thumbnail: "https://i.ytimg.com/vi/jADTdg-o8i0/maxresdefault.jpg",
		durationText: "2:33",
		durationSeconds: 153,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	taubaTauba: {
		videoId: "LK7-_dgAVQE",
		title: "Tauba Tauba",
		artist: "Karan Aujla",
		album: "Bad Newz",
		thumbnail: "https://i.ytimg.com/vi/LK7-_dgAVQE/maxresdefault.jpg",
		durationText: "3:27",
		durationSeconds: 207,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	badtameezDil: {
		videoId: "II2EO3Nw4m0",
		title: "Badtameez Dil",
		artist: "Benny Dayal, Shefali Alvares, Pritam",
		album: "Yeh Jawaani Hai Deewani",
		thumbnail: "https://i.ytimg.com/vi/II2EO3Nw4m0/maxresdefault.jpg",
		durationText: "4:12",
		durationSeconds: 252,
		mediaType: "song",
		catalogSource: "youtube_music"
	},
	ghungroo: {
		videoId: "qFkNATtc3mc",
		title: "Ghungroo",
		artist: "Arijit Singh, Shilpa Rao, Vishal-Shekhar",
		album: "War",
		thumbnail: "https://i.ytimg.com/vi/qFkNATtc3mc/maxresdefault.jpg",
		durationText: "5:02",
		durationSeconds: 302,
		mediaType: "song",
		catalogSource: "youtube_music"
	}
};
var CANONICAL_TRACKS_BY_ID = new Map(Object.values(CANONICAL_DISCOVERY_CATALOG).map((track) => [track.videoId, track]));
/**
* Ensures any track referencing a canonical videoId always carries its exact verified
* title, artist, album, duration, and thumbnail URL.
*/
function resolveCanonicalTrack(track) {
	const canonical = CANONICAL_TRACKS_BY_ID.get(track.videoId);
	if (!canonical) return track;
	const cleanThumb = (track.thumbnail || "").trim();
	const hasOriginalArtwork = Boolean(cleanThumb) && (cleanThumb.includes("googleusercontent.com") || cleanThumb.includes("ggpht.com") || !cleanThumb.includes("i.ytimg.com") && (cleanThumb.startsWith("https://") || cleanThumb.startsWith("http://")));
	return {
		...track,
		videoId: canonical.videoId,
		title: canonical.title,
		artist: canonical.artist,
		album: canonical.album,
		thumbnail: hasOriginalArtwork ? cleanThumb : canonical.thumbnail,
		durationText: canonical.durationText,
		durationSeconds: canonical.durationSeconds
	};
}
var QUICK_PICKS_TRACKS = [
	{
		...CANONICAL_DISCOVERY_CATALOG.apnaBanaLe,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"acoustic",
			"chill"
		],
		vibe: "Soulful & Melodic"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.kesariya,
		genreId: "romantic",
		secondaryGenres: ["bollywood", "happy"],
		vibe: "Pure Romance"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.satranga,
		genreId: "romantic",
		secondaryGenres: ["bollywood", "sad"],
		vibe: "Heartfelt Ballad"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.oMaahi,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"sufi",
			"happy"
		],
		vibe: "Eternal Love"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.pehleBhiMain,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"lofi",
			"sad"
		],
		vibe: "Midnight Emotion"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.chaleya,
		genreId: "bollywood",
		secondaryGenres: [
			"romantic",
			"happy",
			"energetic"
		],
		vibe: "Chartbuster Groove"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.heeriye,
		genreId: "romantic",
		secondaryGenres: [
			"indie",
			"lofi",
			"happy",
			"chill"
		],
		vibe: "Dreamy Pop Melody"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.raataanLambiyan,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"acoustic",
			"happy"
		],
		vibe: "Romantic Duet"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.tereHawaale,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"sufi",
			"chill"
		],
		vibe: "Soulful Devotion"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.sajni,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"acoustic",
			"chill"
		],
		vibe: "Tender Melody"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.veKamleya,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"sufi",
			"sad"
		],
		vibe: "Soulful Duet"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.phirAurKyaChahiye,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"happy",
			"chill"
		],
		vibe: "Warm Love Anthem"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.tumHiHo,
		genreId: "romantic",
		secondaryGenres: ["bollywood", "sad"],
		vibe: "Timeless Classic"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.shayad,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"lofi",
			"chill",
			"happy"
		],
		vibe: "Breezy Romance"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.hawayein,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"chill",
			"acoustic"
		],
		vibe: "Magical Breeze"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.subhanallah,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"happy",
			"chill"
		],
		vibe: "Feel-Good Love"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.dilDiyanGallan,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"punjabi",
			"acoustic"
		],
		vibe: "Velvet Romance"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.zaraSa,
		genreId: "romantic",
		secondaryGenres: ["bollywood", "happy"],
		vibe: "KK Evergreen Magic"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.husn,
		genreId: "indie",
		secondaryGenres: [
			"acoustic",
			"lofi",
			"sad",
			"chill",
			"romantic"
		],
		vibe: "Acoustic Poetry"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.lover,
		genreId: "punjabi",
		secondaryGenres: [
			"romantic",
			"energetic",
			"happy"
		],
		vibe: "Romantic Punjabi Vibe"
	}
];
var MADE_FOR_YOU_TRACKS = [
	{
		...CANONICAL_DISCOVERY_CATALOG.satranga,
		genreId: "romantic",
		secondaryGenres: ["bollywood", "sad"],
		reason: "Matches your romantic Bollywood favorites"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.oMaahi,
		genreId: "bollywood",
		secondaryGenres: [
			"romantic",
			"sufi",
			"happy"
		],
		reason: "Inspired by your recent Arijit Singh sessions"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.softly,
		genreId: "punjabi",
		secondaryGenres: [
			"energetic",
			"chill",
			"happy"
		],
		reason: "Trending Punjabi vibe in your queue"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.kasoor,
		genreId: "acoustic",
		secondaryGenres: [
			"indie",
			"lofi",
			"chill",
			"happy"
		],
		reason: "Warm acoustic storytelling for your mood"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.raanjhanaa,
		genreId: "sufi",
		secondaryGenres: ["bollywood", "romantic"],
		reason: "Soulful A.R. Rahman classic for your evening"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.coldMess,
		genreId: "indie",
		secondaryGenres: [
			"acoustic",
			"lofi",
			"sad",
			"chill"
		],
		reason: "Indie ballad loved by listeners like you"
	}
];
var DISCOVER_WEEKLY_TRACKS = [
	{
		...CANONICAL_DISCOVERY_CATALOG.pehleBhiMain,
		genreId: "bollywood",
		secondaryGenres: [
			"romantic",
			"lofi",
			"sad"
		],
		tag: "Weekly Feature"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.sajni,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"acoustic",
			"chill"
		],
		tag: "Fresh Melody"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.bars52,
		genreId: "punjabi",
		secondaryGenres: ["workout", "energetic"],
		tag: "Power Anthem"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.iraaday,
		genreId: "lofi",
		secondaryGenres: [
			"indie",
			"romantic",
			"chill"
		],
		tag: "Late Night Chill"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.afreenAfreen,
		genreId: "sufi",
		secondaryGenres: ["acoustic", "romantic"],
		tag: "Timeless Harmony"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.karHarMaidaanFateh,
		genreId: "workout",
		secondaryGenres: ["bollywood", "energetic"],
		tag: "Peak Motivation"
	}
];
var SIMILAR_TO_FAVORITES_TRACKS = [
	{
		...CANONICAL_DISCOVERY_CATALOG.tumHiHo,
		genreId: "romantic",
		secondaryGenres: ["bollywood", "sad"],
		referenceArtist: "Because you listened to Arijit Singh"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.shayad,
		genreId: "bollywood",
		secondaryGenres: [
			"romantic",
			"lofi",
			"chill",
			"happy"
		],
		referenceArtist: "Because you love Romantic Bollywood"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.bornToShine,
		genreId: "punjabi",
		secondaryGenres: [
			"workout",
			"energetic",
			"happy"
		],
		referenceArtist: "Because you played Diljit Dosanjh"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.raataanLambiyan,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"acoustic",
			"happy"
		],
		referenceArtist: "Because you enjoy soulful duets"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.agarTumSaathHo,
		genreId: "sad",
		secondaryGenres: [
			"bollywood",
			"romantic",
			"acoustic"
		],
		referenceArtist: "Because you love emotional classics"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.tereHawaale,
		genreId: "romantic",
		secondaryGenres: [
			"bollywood",
			"sufi",
			"chill"
		],
		referenceArtist: "Because you saved heartfelt melodies"
	}
];
var HIDDEN_GEMS_TRACKS = [
	{
		...CANONICAL_DISCOVERY_CATALOG.baarishein,
		genreId: "indie",
		secondaryGenres: [
			"acoustic",
			"lofi",
			"sad",
			"chill"
		],
		gemFact: "Indie gem with heartfelt acoustic vocals"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.alagAasmaan,
		genreId: "acoustic",
		secondaryGenres: [
			"indie",
			"lofi",
			"chill"
		],
		gemFact: "Intimate ukulele poetry for quiet evenings"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.kunFayaKun,
		genreId: "sufi",
		secondaryGenres: ["bollywood", "chill"],
		gemFact: "Timeless spiritual journey & divine tranquility"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.chooLo,
		genreId: "indie",
		secondaryGenres: ["acoustic", "sad"],
		gemFact: "India’s most celebrated indie rock anthem"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.kabira,
		genreId: "sufi",
		secondaryGenres: [
			"bollywood",
			"acoustic",
			"sad"
		],
		gemFact: "Rustic folk warmth & soulful nostalgia"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.nadaanParinde,
		genreId: "workout",
		secondaryGenres: [
			"sufi",
			"bollywood",
			"energetic"
		],
		gemFact: "Soaring rock crescendo by A.R. Rahman"
	}
];
var NEW_ARTISTS_TRACKS = [
	{
		...CANONICAL_DISCOVERY_CATALOG.gul,
		genreId: "indie",
		secondaryGenres: [
			"acoustic",
			"lofi",
			"chill"
		],
		spotlight: "Rising Singer-Songwriter"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.kahaniSuno,
		genreId: "sufi",
		secondaryGenres: [
			"romantic",
			"lofi",
			"sad"
		],
		spotlight: "Soulful Indie Sensation"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.faasle,
		genreId: "lofi",
		secondaryGenres: [
			"romantic",
			"indie",
			"acoustic",
			"sad",
			"chill"
		],
		spotlight: "New Melodic Voice"
	},
	{
		...CANONICAL_DISCOVERY_CATALOG.aaogeTumKabhi,
		genreId: "indie",
		secondaryGenres: ["acoustic", "energetic"],
		spotlight: "Indie Rock Pioneers"
	}
];
CANONICAL_DISCOVERY_CATALOG.apnaBanaLe, CANONICAL_DISCOVERY_CATALOG.kesariya, CANONICAL_DISCOVERY_CATALOG.satranga, CANONICAL_DISCOVERY_CATALOG.tumHiHo, CANONICAL_DISCOVERY_CATALOG.raataanLambiyan, CANONICAL_DISCOVERY_CATALOG.lover, CANONICAL_DISCOVERY_CATALOG.softly, CANONICAL_DISCOVERY_CATALOG.bornToShine, CANONICAL_DISCOVERY_CATALOG.bars52, CANONICAL_DISCOVERY_CATALOG.zinda, CANONICAL_DISCOVERY_CATALOG.kunFayaKun, CANONICAL_DISCOVERY_CATALOG.husn, CANONICAL_DISCOVERY_CATALOG.kasoor, CANONICAL_DISCOVERY_CATALOG.pasoori, CANONICAL_DISCOVERY_CATALOG.iraaday;
/**
* Deduplicated ordered list of all Discovery tracks for unified playback queue navigation.
*/
var ALL_DISCOVERY_TRACKS = (() => {
	const seen = /* @__PURE__ */ new Set();
	const list = [];
	const allPools = [
		...QUICK_PICKS_TRACKS,
		...MADE_FOR_YOU_TRACKS,
		...DISCOVER_WEEKLY_TRACKS,
		...SIMILAR_TO_FAVORITES_TRACKS,
		...HIDDEN_GEMS_TRACKS,
		...NEW_ARTISTS_TRACKS
	];
	for (const item of allPools) if (!seen.has(item.videoId)) {
		seen.add(item.videoId);
		list.push(resolveCanonicalTrack(item));
	}
	return list;
})();
function matchesDiscoveryGenre(item, selectedGenreId) {
	if (selectedGenreId === "all") return true;
	if (item.genreId === selectedGenreId) return true;
	return Boolean(item.secondaryGenres && item.secondaryGenres.includes(selectedGenreId));
}
var FAVORITES_KEY_PREFIX = "kashish_music_favorites_v2_";
var FAVORITE_TRACKS_KEY_PREFIX = "kashish_music_favorite_tracks_v1_";
function loadUserFavorites(userId) {
	if (typeof window === "undefined" || !window.localStorage) return /* @__PURE__ */ new Set();
	try {
		const raw = window.localStorage.getItem(`${FAVORITES_KEY_PREFIX}${userId}`);
		if (raw) {
			const arr = JSON.parse(raw);
			if (Array.isArray(arr)) return new Set(arr.filter((id) => typeof id === "string" && id.length > 0));
		}
	} catch {}
	return /* @__PURE__ */ new Set([
		"UEvOsQBu1jY",
		"BddP6PYo2gs",
		"Umqb9KENgmk"
	]);
}
function saveUserFavorites(userId, ids) {
	if (typeof window === "undefined" || !window.localStorage) return;
	try {
		window.localStorage.setItem(`${FAVORITES_KEY_PREFIX}${userId}`, JSON.stringify(Array.from(ids)));
	} catch {}
}
function loadUserFavoriteTracks(userId) {
	const favIds = loadUserFavorites(userId);
	const storedMap = /* @__PURE__ */ new Map();
	if (typeof window !== "undefined" && window.localStorage) try {
		const raw = window.localStorage.getItem(`${FAVORITE_TRACKS_KEY_PREFIX}${userId}`);
		if (raw) {
			const parsed = JSON.parse(raw);
			if (Array.isArray(parsed)) {
				for (const item of parsed) if (item && typeof item.videoId === "string" && item.videoId && item.title) storedMap.set(item.videoId, resolveCanonicalTrack(item));
			}
		}
	} catch {}
	for (const d of ALL_DISCOVERY_TRACKS) if (!storedMap.has(d.videoId)) storedMap.set(d.videoId, d);
	const result = [];
	for (const id of favIds) {
		const found = storedMap.get(id);
		if (found) result.push(resolveCanonicalTrack(found));
	}
	return result;
}
function saveUserFavoriteTracks(userId, tracks) {
	if (typeof window === "undefined" || !window.localStorage) return;
	try {
		const deduped = [];
		const seen = /* @__PURE__ */ new Set();
		for (const t of tracks) if (t && t.videoId && !seen.has(t.videoId)) {
			seen.add(t.videoId);
			deduped.push(resolveCanonicalTrack(t));
		}
		window.localStorage.setItem(`${FAVORITE_TRACKS_KEY_PREFIX}${userId}`, JSON.stringify(deduped.slice(0, 200)));
	} catch {}
}
var LISTENING_PROFILE_KEY_PREFIX = "kashish_music_taste_profile_v1_";
function loadUserListeningProfile(userId = "guest") {
	const empty = {
		artistPlayCounts: {},
		trackPlayCounts: {},
		skippedTrackCounts: {},
		genrePlayCounts: {},
		artistListenSeconds: {},
		updatedAt: Date.now()
	};
	if (typeof window === "undefined" || !window.localStorage) return empty;
	try {
		const raw = window.localStorage.getItem(`${LISTENING_PROFILE_KEY_PREFIX}${userId || "guest"}`);
		if (!raw) return empty;
		const parsed = JSON.parse(raw);
		return {
			artistPlayCounts: parsed?.artistPlayCounts || {},
			trackPlayCounts: parsed?.trackPlayCounts || {},
			skippedTrackCounts: parsed?.skippedTrackCounts || {},
			genrePlayCounts: parsed?.genrePlayCounts || {},
			artistListenSeconds: parsed?.artistListenSeconds || {},
			updatedAt: typeof parsed?.updatedAt === "number" ? parsed.updatedAt : Date.now()
		};
	} catch {
		return empty;
	}
}
function saveUserListeningProfile(userId, profile) {
	if (typeof window === "undefined" || !window.localStorage) return;
	try {
		profile.updatedAt = Date.now();
		window.localStorage.setItem(`${LISTENING_PROFILE_KEY_PREFIX}${userId || "guest"}`, JSON.stringify(profile));
	} catch {}
}
function recordTrackPlayEvent(userId, track) {
	if (!track?.videoId) return;
	const profile = loadUserListeningProfile(userId);
	profile.trackPlayCounts[track.videoId] = (profile.trackPlayCounts[track.videoId] || 0) + 1;
	const artists = parseArtistNames(track.artist);
	for (const artist of artists) {
		const key = artist.toLowerCase();
		profile.artistPlayCounts[key] = (profile.artistPlayCounts[key] || 0) + 1;
	}
	const context = inferTrackMusicalContext(track);
	profile.genrePlayCounts[context.primaryGenre] = (profile.genrePlayCounts[context.primaryGenre] || 0) + 1;
	for (const mood of context.moods) profile.genrePlayCounts[mood] = (profile.genrePlayCounts[mood] || 0) + 1;
	saveUserListeningProfile(userId, profile);
}
function recordTrackListenDuration(userId, track, listenedSeconds) {
	if (!track?.videoId || !Number.isFinite(listenedSeconds) || listenedSeconds <= 0) return;
	const profile = loadUserListeningProfile(userId);
	if (listenedSeconds < 10) profile.skippedTrackCounts[track.videoId] = (profile.skippedTrackCounts[track.videoId] || 0) + 1;
	else {
		if (profile.skippedTrackCounts[track.videoId]) profile.skippedTrackCounts[track.videoId] = Math.max(0, profile.skippedTrackCounts[track.videoId] - 1);
		const artists = parseArtistNames(track.artist);
		for (const artist of artists) {
			const key = artist.toLowerCase();
			profile.artistListenSeconds[key] = (profile.artistListenSeconds[key] || 0) + Math.min(300, Math.round(listenedSeconds));
		}
	}
	saveUserListeningProfile(userId, profile);
}
var DISCOVERY_ITEMS_BY_ID = (() => {
	const map = /* @__PURE__ */ new Map();
	const allItems = [
		...QUICK_PICKS_TRACKS,
		...MADE_FOR_YOU_TRACKS,
		...DISCOVER_WEEKLY_TRACKS,
		...SIMILAR_TO_FAVORITES_TRACKS,
		...HIDDEN_GEMS_TRACKS,
		...NEW_ARTISTS_TRACKS
	];
	for (const item of allItems) if (!map.has(item.videoId)) map.set(item.videoId, item);
	return map;
})();
var RELATED_ARTIST_CLUSTERS = {
	"arijit singh": [
		"Atif Aslam",
		"Jubin Nautiyal",
		"Vishal Mishra",
		"Pritam",
		"Shreya Ghoshal",
		"KK",
		"Sonu Nigam",
		"Darshan Raval",
		"Armaan Malik",
		"Sachin-Jigar",
		"Mithoon"
	],
	"diljit dosanjh": [
		"Karan Aujla",
		"AP Dhillon",
		"Amrinder Gill",
		"Shubh",
		"Guru Randhawa",
		"Sidhu Moose Wala",
		"Harrdy Sandhu",
		"B Praak"
	],
	"karan aujla": [
		"Diljit Dosanjh",
		"AP Dhillon",
		"Shubh",
		"Ikky",
		"Sidhu Moose Wala",
		"Prem Dhillon",
		"Amrinder Gill"
	],
	"ap dhillon": [
		"Shubh",
		"Karan Aujla",
		"Diljit Dosanjh",
		"Gurinder Gill",
		"Ikky",
		"Talwiinder"
	],
	"shubh": [
		"AP Dhillon",
		"Karan Aujla",
		"Diljit Dosanjh",
		"Sidhu Moose Wala",
		"Ikky"
	],
	"sidhu moose wala": [
		"Karan Aujla",
		"Shubh",
		"AP Dhillon",
		"Diljit Dosanjh",
		"Prem Dhillon",
		"Ammy Virk"
	],
	"amrinder gill": [
		"Diljit Dosanjh",
		"Sartaj",
		"Prabh Gill",
		"Ammy Virk",
		"Harrdy Sandhu",
		"B Praak"
	],
	"guru randhawa": [
		"Diljit Dosanjh",
		"Harrdy Sandhu",
		"Badshah",
		"B Praak",
		"Jass Manak"
	],
	"harrdy sandhu": [
		"B Praak",
		"Jaani",
		"Guru Randhawa",
		"Diljit Dosanjh",
		"Jass Manak"
	],
	"b praak": [
		"Jaani",
		"Jubin Nautiyal",
		"Vishal Mishra",
		"Arijit Singh",
		"Harrdy Sandhu",
		"Ammy Virk"
	],
	"anuv jain": [
		"Prateek Kuhad",
		"Aditya Rikhari",
		"The Local Train",
		"Abdul Hannan",
		"Kaifi Khalil",
		"When Chai Met Toast",
		"Ritviz",
		"Zaeden"
	],
	"prateek kuhad": [
		"Anuv Jain",
		"The Local Train",
		"Aditya Rikhari",
		"When Chai Met Toast",
		"Taba Chake",
		"Lifafa",
		"OAFF"
	],
	"the local train": [
		"Anuv Jain",
		"Prateek Kuhad",
		"Parvaaz",
		"Agnee",
		"Indian Ocean",
		"Aditya Rikhari"
	],
	"aditya rikhari": [
		"Anuv Jain",
		"Prateek Kuhad",
		"Abdul Hannan",
		"Kaifi Khalil",
		"Zaeden"
	],
	"abdul hannan": [
		"Kaifi Khalil",
		"Hasan Raheem",
		"Ali Sethi",
		"Anuv Jain",
		"Aditya Rikhari"
	],
	"a.r. rahman": [
		"Mohit Chauhan",
		"Javed Ali",
		"Rahat Fateh Ali Khan",
		"Shankar-Ehsaan-Loy",
		"Amit Trivedi",
		"Pritam",
		"Coke Studio"
	],
	"vishal mishra": [
		"Arijit Singh",
		"Jubin Nautiyal",
		"Sachet Tandon",
		"B Praak",
		"Darshan Raval",
		"Pritam"
	],
	"jubin nautiyal": [
		"Arijit Singh",
		"Atif Aslam",
		"Vishal Mishra",
		"B Praak",
		"Stebin Ben",
		"Darshan Raval"
	],
	"kaifi khalil": [
		"Abdul Hannan",
		"Ali Sethi",
		"Atif Aslam",
		"Anuv Jain",
		"Aditya Rikhari",
		"Hasan Raheem"
	],
	"ali sethi": [
		"Shae Gill",
		"Kaifi Khalil",
		"Rahat Fateh Ali Khan",
		"Abida Parveen",
		"Atif Aslam",
		"Coke Studio"
	],
	"rahat fateh ali khan": [
		"Atif Aslam",
		"Nusrat Fateh Ali Khan",
		"Ali Sethi",
		"A.R. Rahman",
		"Javed Ali",
		"Shafqat Amanat Ali"
	],
	"atif aslam": [
		"Arijit Singh",
		"KK",
		"Rahat Fateh Ali Khan",
		"Mohit Chauhan",
		"Jubin Nautiyal",
		"Mustafa Zahid"
	],
	"kk": [
		"Mohit Chauhan",
		"Atif Aslam",
		"Arijit Singh",
		"Pritam",
		"Sonu Nigam",
		"Shaan",
		"Emraan Hashmi Hits"
	],
	"mohit chauhan": [
		"KK",
		"Arijit Singh",
		"Atif Aslam",
		"Pritam",
		"A.R. Rahman",
		"Javed Ali"
	],
	"sonu nigam": [
		"Shreya Ghoshal",
		"KK",
		"Shaan",
		"Udit Narayan",
		"Arijit Singh",
		"Kumar Sanu"
	],
	"darshan raval": [
		"Armaan Malik",
		"Arijit Singh",
		"Jubin Nautiyal",
		"Vishal Mishra",
		"Anuv Jain"
	],
	"armaan malik": [
		"Darshan Raval",
		"Arijit Singh",
		"Amaal Mallik",
		"Jubin Nautiyal",
		"Atif Aslam"
	],
	"shreya ghoshal": [
		"Arijit Singh",
		"Sonu Nigam",
		"Sunidhi Chauhan",
		"Pritam",
		"A.R. Rahman",
		"Shilpa Rao"
	],
	"pritam": [
		"Arijit Singh",
		"KK",
		"Mohit Chauhan",
		"Atif Aslam",
		"Vishal-Shekhar",
		"Amit Trivedi"
	],
	"sachin-jigar": [
		"Arijit Singh",
		"Vishal Mishra",
		"Pritam",
		"Amit Trivedi",
		"Darshan Raval"
	],
	"amit trivedi": [
		"A.R. Rahman",
		"Pritam",
		"Sachin-Jigar",
		"Mohit Chauhan",
		"Tochi Raina"
	],
	"mithoon": [
		"Arijit Singh",
		"Atif Aslam",
		"KK",
		"Jubin Nautiyal",
		"Vishal Mishra"
	],
	"kishore kumar": [
		"Mohammed Rafi",
		"Lata Mangeshkar",
		"R.D. Burman",
		"Mukesh",
		"Kumar Sanu"
	],
	"kumar sanu": [
		"Udit Narayan",
		"Alka Yagnik",
		"Sonu Nigam",
		"Abhijeet",
		"90s Bollywood Hits"
	],
	"udit narayan": [
		"Alka Yagnik",
		"Kumar Sanu",
		"Sonu Nigam",
		"Shreya Ghoshal"
	]
};
function parseArtistNames(artistStr) {
	return (artistStr || "").replace(/ - Topic$/i, "").split(/[,&·|/]|(?:\bft\.?\b|\bfeat\.?\b)/i).map((s) => s.trim()).filter((s) => s.length >= 2 && s.toLowerCase() !== "various artists");
}
function normalizeTrackTitleKey(title) {
	return (title || "").toLowerCase().replace(/\(.*?\)|\[.*?\]/g, "").replace(/official\s*(music\s*)?video|full\s*video|lyric\s*video|audio\s*song|full\s*song/gi, "").replace(/[^a-z0-9]/g, "").slice(0, 28);
}
/**
* Analyzes any track (canonical or searched) to determine its genre, mood, and language context.
*/
function inferTrackMusicalContext(track) {
	const known = DISCOVERY_ITEMS_BY_ID.get(track.videoId);
	const combined = `${track.title || ""} ${track.artist || ""} ${track.album || ""}`.toLowerCase();
	let language = "hindi";
	if (/\b(diljit|karan aujla|ap dhillon|shubh|sidhu moose|guru randhawa|amrinder gill|harrdy sandhu|ikky|jass manak|ammy virk|arjan dhillon|prem dhillon|gurinder gill|talwiinder|gippy grewal|parmish verma|nimrat khaira|sunanda sharma|sartaj|prabh gill|garry sandhu|mankirt|jatt|punjabi|gabru|koka|nakhra|chobbar|velly|52 bars|softly|born to shine|goat|moonchild)\b/i.test(combined)) language = "punjabi";
	else if (/\b(rahat fateh|ali sethi|kaifi khalil|abdul hannan|coke studio|abida parveen|nusrat|shafqat amanat|atif aslam.*coke studio|pasoori|afreen|kahani suno|iraaday|sufi|qawwali|tajdar|kun faya)\b/i.test(combined)) language = "urdu_sufi";
	else if (/\b(ed sheeran|taylor swift|the weeknd|justin bieber|alan walker|imagine dragons|coldplay|billie eilish|ariana grande|post malone|shawn mendes|charlie puth|dua lipa|bruno mars|maroon 5|chainsmokers|eminem|drake|adele|lady gaga|harry styles|selena gomez|sia|lana del rey|linkin park|one direction)\b/i.test(combined)) language = "english";
	if (known) return {
		primaryGenre: known.genreId,
		moods: [known.genreId, ...known.secondaryGenres || []],
		language
	};
	const moods = [];
	let primaryGenre = language === "punjabi" ? "punjabi" : language === "urdu_sufi" ? "sufi" : language === "english" ? "chill" : "romantic";
	if (/\b(lofi|lo-fi|slowed|reverb|chill|midnight|sleep|rain)\b/i.test(combined)) {
		primaryGenre = "lofi";
		moods.push("lofi", "chill");
	}
	if (/\b(sad|broken|heartbreak|judai|bewafa|rona|tanhai|agar tum saath ho|channa mereya|pehle bhi main|faasle|kahani suno|cold\/mess|hamari adhuri|bekhayali|tujhe bhula diya|bhar do jholi)\b/i.test(combined)) {
		if (primaryGenre === "romantic") primaryGenre = "sad";
		moods.push("sad", "romantic");
	}
	if (/\b(workout|gym|motivational|pump|zinda|fateh|sultan|chak de|energetic|party|dance|bhangra|club|beast|brothers anthem|dangal)\b/i.test(combined)) {
		primaryGenre = "workout";
		moods.push("workout", "energetic", "happy");
	}
	if (/\b(acoustic|unplugged|guitar|ukulele|anuv jain|prateek kuhad|local train|husn|kasoor|baarishein|alag aasmaan|gul|choo lo)\b/i.test(combined)) {
		if (primaryGenre === "romantic") primaryGenre = "acoustic";
		moods.push("acoustic", "indie", "chill");
	}
	if (/\b(sufi|qawwali|kun faya|afreen|raanjhanaa|maula|allah|khuda|peer|ishq)\b/i.test(combined)) {
		if (language === "urdu_sufi") primaryGenre = "sufi";
		moods.push("sufi");
	}
	if (language === "punjabi") {
		primaryGenre = "punjabi";
		moods.push("punjabi", "energetic", "happy");
	}
	if (moods.length === 0) moods.push("romantic", "bollywood", "happy");
	return {
		primaryGenre,
		moods: Array.from(new Set(moods)),
		language
	};
}
/**
* Computes an instant (0ms) contextual list of related songs from the verified catalog
* based on same artist, related artists, same album/movie, genre, mood, and user taste profile.
*/
function getInstantRelatedTracks(seedTrack, limit = 10, moodFilter = "context", userId = "guest") {
	const seedArtists = parseArtistNames(seedTrack.artist).map((a) => a.toLowerCase());
	const seedContext = inferTrackMusicalContext(seedTrack);
	const seedGenre = moodFilter && moodFilter !== "context" && moodFilter !== "all" ? moodFilter : seedContext.primaryGenre;
	const seedMoods = new Set(seedContext.moods);
	const seedAlbum = (seedTrack.album || "").trim().toLowerCase();
	const profile = loadUserListeningProfile(userId);
	const favorites = loadUserFavorites(userId);
	const clusterArtists = /* @__PURE__ */ new Set();
	for (const a of seedArtists) {
		const cluster = RELATED_ARTIST_CLUSTERS[a];
		if (cluster) for (const rel of cluster) clusterArtists.add(rel.toLowerCase());
	}
	const scored = ALL_DISCOVERY_TRACKS.filter((t) => t.videoId !== seedTrack.videoId).map((cand) => {
		let score = 0;
		const candArtists = parseArtistNames(cand.artist).map((a) => a.toLowerCase());
		const candMeta = DISCOVERY_ITEMS_BY_ID.get(cand.videoId);
		const candContext = inferTrackMusicalContext(cand);
		if (moodFilter && moodFilter !== "context" && moodFilter !== "all") {
			if (candMeta && matchesDiscoveryGenre(candMeta, moodFilter)) score += 90;
			else if (candContext.moods.includes(moodFilter) || candContext.primaryGenre === moodFilter) score += 75;
			else score -= 40;
		}
		if (candContext.language === seedContext.language) score += 45;
		else if (seedContext.language === "punjabi" && moodFilter === "context") score -= 35;
		for (const ca of candArtists) {
			if (seedArtists.some((sa) => ca.includes(sa) || sa.includes(ca))) score += 60;
			else if (clusterArtists.has(ca)) score += 30;
			const artistPlays = profile.artistPlayCounts[ca] || 0;
			const artistListenSec = profile.artistListenSeconds[ca] || 0;
			if (artistPlays > 0) score += Math.min(25, artistPlays * 5);
			if (artistListenSec > 60) score += Math.min(20, Math.floor(artistListenSec / 60) * 4);
		}
		if (seedAlbum && cand.album && cand.album.toLowerCase() === seedAlbum) score += 45;
		if (candMeta) {
			if (candMeta.genreId === seedGenre) score += 32;
			if (seedMoods.has(candMeta.genreId)) score += 18;
			if (candMeta.secondaryGenres) for (const sg of candMeta.secondaryGenres) {
				if (sg === seedGenre) score += 22;
				if (seedMoods.has(sg)) score += 12;
			}
		}
		if (favorites.has(cand.videoId)) score += 15;
		const skips = profile.skippedTrackCounts[cand.videoId] || 0;
		if (skips > 0) score -= skips * 25;
		return {
			track: cand,
			score
		};
	});
	scored.sort((a, b) => b.score - a.score);
	return scored.slice(0, limit).map((item) => item.track);
}
var MAX_RELATED_CACHE_ENTRIES = 35;
var relatedRecommendationCache = /* @__PURE__ */ new Map();
var MOOD_QUERY_MAP = {
	romantic: [
		"Romantic Bollywood hit songs",
		"Arijit Singh romantic love songs",
		"Soulful Hindi romantic melodies",
		"Best Bollywood love songs Pritam",
		"Shreya Ghoshal Jubin Nautiyal romantic songs",
		"Atif Aslam romantic Hindi songs",
		"Heartfelt Hindi romantic songs"
	],
	sad: [
		"Sad emotional Bollywood songs",
		"Arijit Singh heartbreak sad songs",
		"Emotional Hindi breakup songs",
		"Soulful sad Hindi melodies",
		"B Praak Vishal Mishra emotional songs",
		"Late night sad Hindi songs"
	],
	happy: [
		"Feel good happy Bollywood songs",
		"Upbeat Hindi melody songs",
		"Happy romantic Bollywood songs",
		"Pritam feel good Hindi songs",
		"Vibrant Punjabi & Bollywood hits"
	],
	chill: [
		"Chill Hindi indie & Bollywood songs",
		"Relaxing soulful Hindi songs",
		"Evening chill Bollywood melodies",
		"Anuv Jain Prateek Kuhad chill songs",
		"Smooth Hindi vibe songs"
	],
	lofi: [
		"Lo-Fi chill Hindi songs",
		"Bollywood lofi remix songs",
		"Midnight lofi Hindi melodies",
		"Slowed reverb romantic Hindi songs",
		"Peaceful Hindi lofi beats songs"
	],
	energetic: [
		"High energy Bollywood dance & vibe songs",
		"Upbeat Punjabi chartbuster songs",
		"Energetic Hindi hit songs",
		"Diljit Dosanjh Karan Aujla upbeat songs",
		"Superhit Bollywood party anthems"
	],
	workout: [
		"High energy Bollywood workout songs",
		"Punjabi gym motivation songs",
		"Motivational Hindi rock & workout anthems",
		"Karan Aujla Diljit Dosanjh workout hits",
		"Power packed Hindi gym songs"
	],
	acoustic: [
		"Acoustic unplugged Hindi songs",
		"Peaceful acoustic Bollywood melodies",
		"Anuv Jain Prateek Kuhad acoustic songs",
		"Guitar unplugged romantic Hindi songs",
		"Indie acoustic Hindi songs"
	],
	sufi: [
		"Sufi soulful Hindi & Urdu songs",
		"A.R. Rahman Sufi classic songs",
		"Coke Studio Sufi & soulful hits",
		"Rahat Fateh Ali Khan Ali Sethi songs",
		"Spiritual Sufi rock Hindi songs"
	],
	bollywood: [
		"Latest Bollywood chartbuster songs",
		"Superhit Hindi movie songs",
		"Evergreen Bollywood melody hits"
	],
	punjabi: [
		"Punjabi superhit songs Diljit Dosanjh Karan Aujla",
		"Urban Punjabi vibe songs AP Dhillon Shubh",
		"Trending Punjabi hit songs",
		"Amrinder Gill B Praak Punjabi songs"
	],
	indie: [
		"Indian Indie pop songs Anuv Jain Prateek Kuhad",
		"Hindi Indie acoustic songs The Local Train",
		"Underrated Hindi indie songs Aditya Rikhari"
	]
};
function buildInitialRelatedQueries(seedTrack, moodFilter = "context", userId = "guest") {
	const cleanTitle = (seedTrack.title || "").replace(/\(.*?\)|\[.*?\]/g, "").replace(/official\s*(music\s*)?video|full\s*video|lyric\s*video/gi, "").trim();
	const artists = parseArtistNames(seedTrack.artist);
	const primaryArtist = artists[0] || "Arijit Singh";
	const secondaryArtist = artists[1] || "";
	const album = (seedTrack.album || "").replace(/Single$/i, "").trim();
	const context = inferTrackMusicalContext(seedTrack);
	const profile = loadUserListeningProfile(userId);
	const queries = [];
	const pushUnique = (q) => {
		const clean = q.replace(/\s+/g, " ").trim();
		if (clean && !queries.some((existing) => existing.toLowerCase() === clean.toLowerCase())) queries.push(clean);
	};
	if (moodFilter && moodFilter !== "context" && moodFilter !== "all") {
		const moodQueries = MOOD_QUERY_MAP[moodFilter] || [];
		pushUnique(`${primaryArtist} ${moodFilter} songs`);
		for (const mq of moodQueries) pushUnique(mq);
	}
	if (context.language === "punjabi") {
		pushUnique(`${cleanTitle} ${primaryArtist} Punjabi songs`);
		pushUnique(`${primaryArtist} top Punjabi hit songs`);
		pushUnique(`${primaryArtist} latest Punjabi songs`);
	} else if (context.language === "english") {
		pushUnique(`${cleanTitle} ${primaryArtist} songs`);
		pushUnique(`${primaryArtist} best hit songs`);
		pushUnique(`${primaryArtist} popular tracks`);
	} else {
		pushUnique(`${cleanTitle} ${primaryArtist} songs`);
		pushUnique(`${primaryArtist} top hit songs`);
		pushUnique(`${primaryArtist} best melody songs`);
	}
	if (album && album.toLowerCase() !== cleanTitle.toLowerCase()) pushUnique(`${album} songs ${primaryArtist}`);
	if (secondaryArtist) pushUnique(`${secondaryArtist} best hit songs`);
	const cluster = RELATED_ARTIST_CLUSTERS[primaryArtist.toLowerCase()] || (context.language === "punjabi" ? [
		"Diljit Dosanjh",
		"Karan Aujla",
		"AP Dhillon",
		"Shubh",
		"Amrinder Gill",
		"Guru Randhawa"
	] : context.language === "urdu_sufi" ? [
		"Atif Aslam",
		"Rahat Fateh Ali Khan",
		"Ali Sethi",
		"Kaifi Khalil",
		"A.R. Rahman"
	] : context.language === "english" ? [primaryArtist] : [
		"Arijit Singh",
		"Jubin Nautiyal",
		"Vishal Mishra",
		"Atif Aslam",
		"Pritam",
		"Shreya Ghoshal"
	]);
	for (const relArtist of cluster.slice(0, 5)) pushUnique(`${relArtist} top songs`);
	const topUserArtists = Object.entries(profile.artistPlayCounts).sort((a, b) => b[1] - a[1]).slice(0, 3).map(([artist]) => artist);
	for (const favArtist of topUserArtists) pushUnique(`${favArtist} best songs`);
	const effectiveGenre = context.primaryGenre;
	for (const gq of MOOD_QUERY_MAP[effectiveGenre] || MOOD_QUERY_MAP.romantic) pushUnique(gq);
	for (const relArtist of cluster.slice(5)) pushUnique(`${relArtist} hit songs`);
	return queries;
}
var REGIONAL_DUB_PATTERN = /\b(tamil|telugu|malayalam|kannada|bhojpuri|bengali|marathi|gujarati|odia|assamese|haryanvi|rajasthani)\b/i;
var IRRELEVANT_NON_SONG_PATTERN = /\b(making\s*of|trailer|teaser|jukebox|full\s*movie|dialogue\s*promo|interview|behind\s*the\s*scenes|karaoke|ringtone|whatsapp\s*status|status\s*video|reaction|review|mashup\s*20\d\d|nonstop\s*dj|dj\s*mix|podcast|speech|lecture|comedy|standup|shorts|reels|bgm\s*only|instrumental\s*ringtone|8d\s*audio|1\s*hour|2\s*hours|full\s*album\s*jukebox)\b/i;
/**
* Computes a calibrated similarity score between a candidate track and the currently playing seed track
* using artist affinity, artist cluster overlap, language match, primary genre match, and mood tag intersection.
*/
function computeMoreLikeThisAffinityScore(candidate, seedTrack, moodFilter = "context", userId = "guest") {
	let score = 0;
	const seedArtists = parseArtistNames(seedTrack.artist).map((a) => a.toLowerCase());
	const candArtists = parseArtistNames(candidate.artist).map((a) => a.toLowerCase());
	const seedContext = inferTrackMusicalContext(seedTrack);
	const candContext = inferTrackMusicalContext(candidate);
	const candMeta = DISCOVERY_ITEMS_BY_ID.get(candidate.videoId);
	const seedMoods = new Set(seedContext.moods);
	const seedGenre = moodFilter && moodFilter !== "context" && moodFilter !== "all" ? moodFilter : seedContext.primaryGenre;
	const profile = loadUserListeningProfile(userId);
	const favorites = loadUserFavorites(userId);
	const clusterArtists = /* @__PURE__ */ new Set();
	for (const sa of seedArtists) {
		const cluster = RELATED_ARTIST_CLUSTERS[sa];
		if (cluster) for (const rel of cluster) clusterArtists.add(rel.toLowerCase());
	}
	let matchedSameArtist = false;
	let matchedClusterArtist = false;
	for (const ca of candArtists) {
		if (seedArtists.some((sa) => ca.includes(sa) || sa.includes(ca))) matchedSameArtist = true;
		else if (clusterArtists.has(ca) || Array.from(clusterArtists).some((cl) => ca.includes(cl) || cl.includes(ca))) matchedClusterArtist = true;
		const artistPlays = profile.artistPlayCounts[ca] || 0;
		if (artistPlays > 0) score += Math.min(20, artistPlays * 4);
	}
	if (matchedSameArtist) score += 75;
	else if (matchedClusterArtist) score += 42;
	if (candContext.language === seedContext.language) score += 45;
	else if (!matchedSameArtist && !matchedClusterArtist) score -= 60;
	if (candContext.primaryGenre === seedGenre) score += 40;
	if (candMeta) {
		if (candMeta.genreId === seedGenre) score += 25;
		if (seedMoods.has(candMeta.genreId)) score += 18;
		for (const sg of candMeta.secondaryGenres || []) {
			if (sg === seedGenre) score += 20;
			if (seedMoods.has(sg)) score += 14;
		}
	}
	let sharedMoodCount = 0;
	for (const m of candContext.moods) if (seedMoods.has(m)) sharedMoodCount += 1;
	score += sharedMoodCount * 16;
	if ((seedGenre === "romantic" || seedGenre === "sad" || seedGenre === "acoustic" || seedGenre === "lofi" || seedGenre === "sufi" || seedGenre === "chill") && (candContext.primaryGenre === "workout" || candContext.primaryGenre === "energetic") && !matchedSameArtist) score -= 65;
	if (moodFilter && moodFilter !== "context" && moodFilter !== "all") {
		if (candMeta && matchesDiscoveryGenre(candMeta, moodFilter) || candContext.primaryGenre === moodFilter || candContext.moods.includes(moodFilter)) score += 80;
		else score -= 50;
	}
	const seedAlbum = (seedTrack.album || "").trim().toLowerCase();
	if (seedAlbum && candidate.album && candidate.album.trim().toLowerCase() === seedAlbum) score += 38;
	if (favorites.has(candidate.videoId)) score += 14;
	const skips = profile.skippedTrackCounts[candidate.videoId] || 0;
	if (skips > 0) score -= skips * 30;
	return score;
}
function isContentAwareRelatedTrack(candidate, seedTrack, moodFilter) {
	if (!candidate || !candidate.videoId || !candidate.title) return false;
	if (candidate.videoId === seedTrack.videoId) return false;
	if (!candidate.artist || candidate.artist.trim().length < 2) return false;
	if (typeof candidate.durationSeconds === "number" && candidate.durationSeconds > 0 && (candidate.durationSeconds < 60 || candidate.durationSeconds > 720)) return false;
	const seedCombined = `${seedTrack.title || ""} ${seedTrack.artist || ""} ${seedTrack.album || ""}`;
	if (`${candidate.title || ""} ${candidate.artist || ""} ${candidate.album || ""}`.match(REGIONAL_DUB_PATTERN) && !REGIONAL_DUB_PATTERN.test(seedCombined)) return false;
	const seedContext = inferTrackMusicalContext(seedTrack);
	const candContext = inferTrackMusicalContext(candidate);
	const seedArtists = parseArtistNames(seedTrack.artist).map((a) => a.toLowerCase());
	const candArtists = parseArtistNames(candidate.artist).map((a) => a.toLowerCase());
	const hasArtistOverlap = seedArtists.some((sa) => candArtists.some((ca) => ca.includes(sa) || sa.includes(ca)));
	if (moodFilter === "context" && !hasArtistOverlap) {
		if (seedContext.language === "punjabi" && candContext.language !== "punjabi") return false;
		if (seedContext.language === "english" && candContext.language !== "english") return false;
		if ((seedContext.language === "hindi" || seedContext.language === "urdu_sufi") && candContext.language === "english") return false;
	}
	if (moodFilter === "context" && !hasArtistOverlap && (seedContext.primaryGenre === "sad" || seedContext.primaryGenre === "lofi" || seedContext.primaryGenre === "acoustic" || seedContext.primaryGenre === "sufi") && candContext.primaryGenre === "workout") return false;
	return true;
}
function isGenuineYouTubeMusicSong(track) {
	if (!track || !track.videoId || !track.title) return false;
	if (track.mediaType === "video" || track.catalogSource === "youtube_video") return false;
	if (IRRELEVANT_NON_SONG_PATTERN.test(track.title) || IRRELEVANT_NON_SONG_PATTERN.test(track.artist || "")) return false;
	return true;
}
function getOrCreateRelatedEntry(seedTrack, moodFilter = "context", userId = "guest") {
	const normalizedMood = (moodFilter || "context").toLowerCase();
	const cacheKey = `${seedTrack.videoId}__${normalizedMood}`;
	const existing = relatedRecommendationCache.get(cacheKey);
	if (existing) {
		relatedRecommendationCache.delete(cacheKey);
		relatedRecommendationCache.set(cacheKey, existing);
		return existing;
	}
	const seenVideoIds = /* @__PURE__ */ new Set([seedTrack.videoId]);
	const seenTitleKeys = /* @__PURE__ */ new Set();
	const seedTitleKey = normalizeTrackTitleKey(seedTrack.title);
	if (seedTitleKey) seenTitleKeys.add(seedTitleKey);
	const instantSeeds = getInstantRelatedTracks(seedTrack, 12, normalizedMood, userId).filter((t) => isGenuineYouTubeMusicSong(t) && isContentAwareRelatedTrack(t, seedTrack, normalizedMood) && computeMoreLikeThisAffinityScore(t, seedTrack, normalizedMood, userId) >= 25);
	const initialTracks = [];
	for (const t of instantSeeds) if (!seenVideoIds.has(t.videoId)) {
		const tk = normalizeTrackTitleKey(t.title);
		seenVideoIds.add(t.videoId);
		if (tk) seenTitleKeys.add(tk);
		initialTracks.push({
			...t,
			thumbnail: normalizeSquareThumbnail(t.thumbnail, t.videoId),
			mediaType: "song",
			catalogSource: "youtube_music"
		});
	}
	const queries = buildInitialRelatedQueries(seedTrack, normalizedMood, userId);
	const entry = {
		cacheKey,
		seedVideoId: seedTrack.videoId,
		moodFilter: normalizedMood,
		tracks: initialTracks,
		seenVideoIds,
		seenTitleKeys,
		queries,
		queriedSet: new Set(queries.map((q) => q.toLowerCase())),
		cursorIndex: 0
	};
	if (relatedRecommendationCache.size >= MAX_RELATED_CACHE_ENTRIES) {
		const oldestKey = relatedRecommendationCache.keys().next().value;
		if (oldestKey) relatedRecommendationCache.delete(oldestKey);
	}
	relatedRecommendationCache.set(cacheKey, entry);
	return entry;
}
/**
* Returns the currently cached YouTube Music related songs for `seedTrack` synchronously.
*/
function getCachedRelatedTracks(seedTrack, moodFilter = "context", userId = "guest") {
	const entry = getOrCreateRelatedEntry(seedTrack, moodFilter, userId);
	return {
		tracks: entry.tracks,
		hasMore: entry.cursorIndex < entry.queries.length,
		cursorIndex: entry.cursorIndex
	};
}
/**
* Loads the next cursor page of related songs exclusively from YouTube Music (`searchYouTubeSongs`),
* ranking each candidate with `computeMoreLikeThisAffinityScore` based on the current playing artist's
* genre and mood tags, and filtering out irrelevant tracks.
*/
async function fetchNextRelatedTracksBatch(seedTrack, signal, moodFilter = "context", userId = "guest") {
	const entry = getOrCreateRelatedEntry(seedTrack, moodFilter, userId);
	const profile = loadUserListeningProfile(userId);
	let attempts = 0;
	const startCount = entry.tracks.length;
	while (entry.cursorIndex < entry.queries.length && attempts < 2) {
		if (signal?.aborted) throw new DOMException("Aborted", "AbortError");
		const batchQueries = entry.queries.slice(entry.cursorIndex, entry.cursorIndex + 3);
		entry.cursorIndex += batchQueries.length;
		attempts += 1;
		const outcomes = await Promise.allSettled(batchQueries.map((q) => searchYouTubeSongs(q, signal)));
		if (signal?.aborted) throw new DOMException("Aborted", "AbortError");
		const scoredBatch = [];
		for (const outcome of outcomes) {
			if (outcome.status !== "fulfilled") continue;
			for (const rawTrack of outcome.value) {
				const canonical = resolveCanonicalTrack(rawTrack);
				if (!isGenuineYouTubeMusicSong(canonical)) continue;
				if (!isContentAwareRelatedTrack(canonical, seedTrack, moodFilter)) continue;
				if (entry.seenVideoIds.has(canonical.videoId)) continue;
				if ((profile.skippedTrackCounts[canonical.videoId] || 0) > 2) continue;
				const titleKey = normalizeTrackTitleKey(canonical.title);
				if (titleKey && entry.seenTitleKeys.has(titleKey)) continue;
				const affinityScore = computeMoreLikeThisAffinityScore(canonical, seedTrack, moodFilter, userId);
				if (affinityScore < 20) continue;
				entry.seenVideoIds.add(canonical.videoId);
				if (titleKey) entry.seenTitleKeys.add(titleKey);
				const ytmSong = {
					...canonical,
					thumbnail: normalizeSquareThumbnail(canonical.thumbnail, canonical.videoId),
					mediaType: "song",
					catalogSource: "youtube_music"
				};
				scoredBatch.push({
					track: ytmSong,
					score: affinityScore
				});
				if (affinityScore >= 55) {
					const newArtists = parseArtistNames(ytmSong.artist);
					for (const artistName of newArtists) {
						const candidates = [`${artistName} best songs`, `${artistName} hit melody songs`];
						for (const cq of candidates) {
							const lower = cq.toLowerCase();
							if (!entry.queriedSet.has(lower) && entry.queries.length < 160) {
								entry.queriedSet.add(lower);
								entry.queries.push(cq);
							}
						}
					}
					if (ytmSong.album && ytmSong.album.length >= 3) {
						const albumQuery = `${ytmSong.album} movie songs`;
						const lowerAlbum = albumQuery.toLowerCase();
						if (!entry.queriedSet.has(lowerAlbum) && entry.queries.length < 160) {
							entry.queriedSet.add(lowerAlbum);
							entry.queries.push(albumQuery);
						}
					}
				}
			}
		}
		if (scoredBatch.length > 0) {
			scoredBatch.sort((a, b) => b.score - a.score);
			const newlyDiscovered = scoredBatch.map((s) => s.track);
			if (entry.cursorIndex <= 3 && startCount <= 12) {
				const combined = [...newlyDiscovered, ...entry.tracks];
				combined.sort((a, b) => computeMoreLikeThisAffinityScore(b, seedTrack, moodFilter, userId) - computeMoreLikeThisAffinityScore(a, seedTrack, moodFilter, userId));
				entry.tracks = combined;
			} else entry.tracks.push(...newlyDiscovered);
			break;
		}
	}
	return {
		tracks: [...entry.tracks],
		hasMore: entry.cursorIndex < entry.queries.length
	};
}
var VIBE_CURATED_POOLS = {
	Romantic: [
		CANONICAL_DISCOVERY_CATALOG.apnaBanaLe,
		CANONICAL_DISCOVERY_CATALOG.kesariya,
		CANONICAL_DISCOVERY_CATALOG.satranga,
		CANONICAL_DISCOVERY_CATALOG.oMaahi,
		CANONICAL_DISCOVERY_CATALOG.tumHiHo,
		CANONICAL_DISCOVERY_CATALOG.pehleBhiMain,
		CANONICAL_DISCOVERY_CATALOG.raataanLambiyan,
		CANONICAL_DISCOVERY_CATALOG.tereHawaale,
		CANONICAL_DISCOVERY_CATALOG.sajni,
		CANONICAL_DISCOVERY_CATALOG.veKamleya,
		CANONICAL_DISCOVERY_CATALOG.phirAurKyaChahiye,
		CANONICAL_DISCOVERY_CATALOG.chaleya,
		CANONICAL_DISCOVERY_CATALOG.heeriye,
		CANONICAL_DISCOVERY_CATALOG.shayad,
		CANONICAL_DISCOVERY_CATALOG.hawayein,
		CANONICAL_DISCOVERY_CATALOG.subhanallah,
		CANONICAL_DISCOVERY_CATALOG.dilDiyanGallan,
		CANONICAL_DISCOVERY_CATALOG.zaraSa,
		CANONICAL_DISCOVERY_CATALOG.mastMagan,
		CANONICAL_DISCOVERY_CATALOG.zaalima
	],
	Relax: [
		CANONICAL_DISCOVERY_CATALOG.sajni,
		CANONICAL_DISCOVERY_CATALOG.husn,
		CANONICAL_DISCOVERY_CATALOG.kasoor,
		CANONICAL_DISCOVERY_CATALOG.iraaday,
		CANONICAL_DISCOVERY_CATALOG.shayad,
		CANONICAL_DISCOVERY_CATALOG.tereHawaale,
		CANONICAL_DISCOVERY_CATALOG.hawayein,
		CANONICAL_DISCOVERY_CATALOG.heeriye,
		CANONICAL_DISCOVERY_CATALOG.baarishein,
		CANONICAL_DISCOVERY_CATALOG.alagAasmaan,
		CANONICAL_DISCOVERY_CATALOG.gul,
		CANONICAL_DISCOVERY_CATALOG.kunFayaKun,
		CANONICAL_DISCOVERY_CATALOG.afreenAfreen,
		CANONICAL_DISCOVERY_CATALOG.kabira,
		CANONICAL_DISCOVERY_CATALOG.subhanallah,
		CANONICAL_DISCOVERY_CATALOG.apnaBanaLe,
		CANONICAL_DISCOVERY_CATALOG.phirAurKyaChahiye,
		CANONICAL_DISCOVERY_CATALOG.raataanLambiyan
	],
	Sad: [
		CANONICAL_DISCOVERY_CATALOG.agarTumSaathHo,
		CANONICAL_DISCOVERY_CATALOG.channaMereya,
		CANONICAL_DISCOVERY_CATALOG.pehleBhiMain,
		CANONICAL_DISCOVERY_CATALOG.satranga,
		CANONICAL_DISCOVERY_CATALOG.tumHiHo,
		CANONICAL_DISCOVERY_CATALOG.bekhayali,
		CANONICAL_DISCOVERY_CATALOG.kahaniSuno,
		CANONICAL_DISCOVERY_CATALOG.faasle,
		CANONICAL_DISCOVERY_CATALOG.kabira,
		CANONICAL_DISCOVERY_CATALOG.veKamleya,
		CANONICAL_DISCOVERY_CATALOG.husn,
		CANONICAL_DISCOVERY_CATALOG.chooLo,
		CANONICAL_DISCOVERY_CATALOG.baarishein,
		CANONICAL_DISCOVERY_CATALOG.coldMess,
		CANONICAL_DISCOVERY_CATALOG.tereHawaale
	],
	"Lo-Fi": [
		CANONICAL_DISCOVERY_CATALOG.iraaday,
		CANONICAL_DISCOVERY_CATALOG.faasle,
		CANONICAL_DISCOVERY_CATALOG.husn,
		CANONICAL_DISCOVERY_CATALOG.kasoor,
		CANONICAL_DISCOVERY_CATALOG.baarishein,
		CANONICAL_DISCOVERY_CATALOG.alagAasmaan,
		CANONICAL_DISCOVERY_CATALOG.gul,
		CANONICAL_DISCOVERY_CATALOG.kahaniSuno,
		CANONICAL_DISCOVERY_CATALOG.shayad,
		CANONICAL_DISCOVERY_CATALOG.sajni,
		CANONICAL_DISCOVERY_CATALOG.pehleBhiMain,
		CANONICAL_DISCOVERY_CATALOG.heeriye,
		CANONICAL_DISCOVERY_CATALOG.hawayein,
		CANONICAL_DISCOVERY_CATALOG.apnaBanaLe
	],
	Punjabi: [
		CANONICAL_DISCOVERY_CATALOG.lover,
		CANONICAL_DISCOVERY_CATALOG.softly,
		CANONICAL_DISCOVERY_CATALOG.withYou,
		CANONICAL_DISCOVERY_CATALOG.hassHass,
		CANONICAL_DISCOVERY_CATALOG.taubaTauba,
		CANONICAL_DISCOVERY_CATALOG.bornToShine,
		CANONICAL_DISCOVERY_CATALOG.bars52,
		CANONICAL_DISCOVERY_CATALOG.pasoori,
		CANONICAL_DISCOVERY_CATALOG.dilDiyanGallan,
		CANONICAL_DISCOVERY_CATALOG.heeriye
	],
	Party: [
		CANONICAL_DISCOVERY_CATALOG.taubaTauba,
		CANONICAL_DISCOVERY_CATALOG.badtameezDil,
		CANONICAL_DISCOVERY_CATALOG.ghungroo,
		CANONICAL_DISCOVERY_CATALOG.chaleya,
		CANONICAL_DISCOVERY_CATALOG.lover,
		CANONICAL_DISCOVERY_CATALOG.hassHass,
		CANONICAL_DISCOVERY_CATALOG.softly,
		CANONICAL_DISCOVERY_CATALOG.bornToShine,
		CANONICAL_DISCOVERY_CATALOG.pasoori,
		CANONICAL_DISCOVERY_CATALOG.kesariya,
		CANONICAL_DISCOVERY_CATALOG.withYou,
		CANONICAL_DISCOVERY_CATALOG.bars52
	],
	Workout: [
		CANONICAL_DISCOVERY_CATALOG.zinda,
		CANONICAL_DISCOVERY_CATALOG.karHarMaidaanFateh,
		CANONICAL_DISCOVERY_CATALOG.bars52,
		CANONICAL_DISCOVERY_CATALOG.bornToShine,
		CANONICAL_DISCOVERY_CATALOG.taubaTauba,
		CANONICAL_DISCOVERY_CATALOG.nadaanParinde,
		CANONICAL_DISCOVERY_CATALOG.badtameezDil,
		CANONICAL_DISCOVERY_CATALOG.ghungroo,
		CANONICAL_DISCOVERY_CATALOG.chaleya,
		CANONICAL_DISCOVERY_CATALOG.lover
	],
	Focus: [
		CANONICAL_DISCOVERY_CATALOG.kunFayaKun,
		CANONICAL_DISCOVERY_CATALOG.afreenAfreen,
		CANONICAL_DISCOVERY_CATALOG.iraaday,
		CANONICAL_DISCOVERY_CATALOG.kasoor,
		CANONICAL_DISCOVERY_CATALOG.alagAasmaan,
		CANONICAL_DISCOVERY_CATALOG.gul,
		CANONICAL_DISCOVERY_CATALOG.baarishein,
		CANONICAL_DISCOVERY_CATALOG.husn,
		CANONICAL_DISCOVERY_CATALOG.tereHawaale,
		CANONICAL_DISCOVERY_CATALOG.sajni,
		CANONICAL_DISCOVERY_CATALOG.kabira,
		CANONICAL_DISCOVERY_CATALOG.raanjhanaa
	]
};
/**
* Returns a strictly vibe-matched Quick Picks song list:
* - When a specific mood chip (`Romantic`, `Relax`, `Sad`, `Lo-Fi`, `Punjabi`, `Party`, `Workout`, `Focus`) is selected,
*   ONLY songs belonging to that vibe are returned (live fetched songs + curated vibe pool), never polluted by mismatched fallback genres.
* - When `mood === 'All'`, dynamically adapts Quick Picks to the user's LAST PLAYED SONGS (`recentHistoryTracks` + `seedTrack`),
*   combining live YouTube Music recommendations seeded from recent plays with multi-seed instant related tracks and matching vibe pools.
*/
function getVibeMatchedQuickPicks(mood, seedTrack, fetchedMoodTracks = [], userId = "guest", recentHistoryTracks = []) {
	const QUICK_PICKS_TARGET = 36;
	const seen = /* @__PURE__ */ new Set();
	const seenTitles = /* @__PURE__ */ new Set();
	const result = [];
	const historySeeds = [];
	const seedIdSet = /* @__PURE__ */ new Set();
	const seedTitleSet = /* @__PURE__ */ new Set();
	const addSeed = (t) => {
		if (!t?.videoId || seedIdSet.has(t.videoId) || historySeeds.length >= 5) return;
		seedIdSet.add(t.videoId);
		const canonical = resolveCanonicalTrack(t);
		const tk = normalizeTrackTitleKey(canonical.title);
		if (tk) seedTitleSet.add(tk);
		historySeeds.push(canonical);
	};
	addSeed(seedTrack);
	for (const rt of recentHistoryTracks.slice(0, 6)) {
		addSeed(rt);
		if (historySeeds.length >= 5) break;
	}
	const isOfficialYtmArt = (thumb) => Boolean(thumb) && (thumb.includes("googleusercontent.com") || thumb.includes("ggpht.com"));
	const pushSong = (t, skipActiveSeed = false, skipAllHistorySeeds = false) => {
		if (!t || !t.videoId || !t.title) return;
		if (!isGenuineYouTubeMusicSong(t)) return;
		const canonical = resolveCanonicalTrack(t);
		if (skipActiveSeed && seedTrack?.videoId && canonical.videoId === seedTrack.videoId) return;
		if (skipAllHistorySeeds && seedIdSet.has(canonical.videoId)) return;
		if (seen.has(canonical.videoId)) return;
		const tk = normalizeTrackTitleKey(canonical.title);
		if (skipAllHistorySeeds && tk && seedTitleSet.has(tk)) return;
		if (tk && seenTitles.has(tk)) return;
		seen.add(canonical.videoId);
		if (tk) seenTitles.add(tk);
		result.push({
			...canonical,
			thumbnail: normalizeSquareThumbnail(canonical.thumbnail, canonical.videoId),
			mediaType: "song",
			catalogSource: "youtube_music"
		});
	};
	if (fetchedMoodTracks.length > 0) {
		const skipSeeds = mood === "All" && historySeeds.length > 0;
		const withOfficialArt = fetchedMoodTracks.filter((t) => isOfficialYtmArt(t.thumbnail));
		const withoutOfficialArt = fetchedMoodTracks.filter((t) => !isOfficialYtmArt(t.thumbnail));
		for (const song of withOfficialArt) {
			pushSong(song, skipSeeds, skipSeeds);
			if (result.length >= QUICK_PICKS_TARGET) return result.slice(0, QUICK_PICKS_TARGET);
		}
		for (const song of withoutOfficialArt) {
			pushSong(song, skipSeeds, skipSeeds);
			if (result.length >= QUICK_PICKS_TARGET) return result.slice(0, QUICK_PICKS_TARGET);
		}
		if (mood !== "All" && result.length >= QUICK_PICKS_TARGET) return result.slice(0, QUICK_PICKS_TARGET);
	}
	if (mood && mood !== "All") {
		const curatedForMood = VIBE_CURATED_POOLS[mood] || VIBE_CURATED_POOLS.Romantic;
		for (const song of curatedForMood) {
			pushSong(song);
			if (result.length >= QUICK_PICKS_TARGET) break;
		}
		for (const song of ALL_DISCOVERY_TRACKS) {
			if (result.length >= QUICK_PICKS_TARGET) break;
			pushSong(song);
		}
		return result.slice(0, QUICK_PICKS_TARGET);
	}
	if (historySeeds.length > 0) {
		const perSeedBuckets = historySeeds.slice(0, 5).map((seed, idx) => {
			const limit = idx === 0 ? 10 : 8;
			const ctx = inferTrackMusicalContext(seed);
			return getInstantRelatedTracks(seed, limit, "context", userId).filter((r) => {
				if (ctx.primaryGenre !== "workout") {
					if (inferTrackMusicalContext(r).primaryGenre === "workout") return false;
				}
				return true;
			});
		});
		const maxLen = Math.max(0, ...perSeedBuckets.map((b) => b.length));
		for (let i = 0; i < maxLen && result.length < QUICK_PICKS_TARGET; i++) for (let b = 0; b < perSeedBuckets.length && result.length < QUICK_PICKS_TARGET; b++) {
			const candidate = perSeedBuckets[b][i];
			if (candidate) pushSong(candidate, true, true);
		}
		for (const seed of historySeeds.slice(0, 5)) {
			if (result.length >= QUICK_PICKS_TARGET) break;
			const ctx = inferTrackMusicalContext(seed);
			let primaryPool = VIBE_CURATED_POOLS.Romantic;
			if (ctx.language === "punjabi" || ctx.primaryGenre === "punjabi") primaryPool = [
				...VIBE_CURATED_POOLS.Punjabi,
				...VIBE_CURATED_POOLS.Party,
				...VIBE_CURATED_POOLS.Romantic
			];
			else if (ctx.primaryGenre === "sad") primaryPool = [
				...VIBE_CURATED_POOLS.Sad,
				...VIBE_CURATED_POOLS.Romantic,
				...VIBE_CURATED_POOLS["Lo-Fi"]
			];
			else if (ctx.primaryGenre === "lofi" || ctx.primaryGenre === "acoustic") primaryPool = [
				...VIBE_CURATED_POOLS["Lo-Fi"],
				...VIBE_CURATED_POOLS.Relax,
				...VIBE_CURATED_POOLS.Romantic
			];
			else if (ctx.primaryGenre === "workout") primaryPool = [
				...VIBE_CURATED_POOLS.Workout,
				...VIBE_CURATED_POOLS.Party,
				...VIBE_CURATED_POOLS.Punjabi
			];
			else if (ctx.primaryGenre === "sufi") primaryPool = [
				...VIBE_CURATED_POOLS.Focus,
				...VIBE_CURATED_POOLS.Relax,
				...VIBE_CURATED_POOLS.Romantic
			];
			else primaryPool = [...VIBE_CURATED_POOLS.Romantic, ...VIBE_CURATED_POOLS.Relax];
			for (const p of primaryPool) {
				pushSong(p, true, true);
				if (result.length >= QUICK_PICKS_TARGET) break;
			}
		}
	}
	for (const qp of QUICK_PICKS_TRACKS) {
		pushSong(qp, false, historySeeds.length > 0);
		if (result.length >= QUICK_PICKS_TARGET) break;
	}
	for (const track of ALL_DISCOVERY_TRACKS) {
		if (result.length >= QUICK_PICKS_TARGET) break;
		pushSong(track, false, false);
	}
	return result.slice(0, QUICK_PICKS_TARGET);
}
//#endregion
//#region src/components/DarlingMusicPlayer.tsx
var EQ_PRESETS = {
	Flat: {
		bass: 0,
		mid: 0,
		treble: 0
	},
	"Bass Boost": {
		bass: 7,
		mid: 1,
		treble: 2
	},
	Vocal: {
		bass: -2,
		mid: 6,
		treble: 3
	},
	Acoustic: {
		bass: 3,
		mid: 2,
		treble: 5
	},
	Club: {
		bass: 6,
		mid: 3,
		treble: 4
	},
	"Lo-Fi Warm": {
		bass: 5,
		mid: -1,
		treble: -4
	}
};
function ensureMetricsStore() {
	if (typeof window === "undefined") return null;
	if (!window.__kashishMusicMetrics) window.__kashishMusicMetrics = {
		playerPrewarmedAtMs: null,
		searches: [],
		playbacks: []
	};
	return window.__kashishMusicMetrics;
}
function updateMediaSessionPosition(positionSec, durationSec, playbackRate = 1) {
	if (typeof navigator === "undefined" || !("mediaSession" in navigator) || typeof navigator.mediaSession.setPositionState !== "function") return;
	if (!Number.isFinite(durationSec) || durationSec <= 0) return;
	const safePos = Math.max(0, Math.min(durationSec, Number.isFinite(positionSec) ? positionSec : 0));
	try {
		navigator.mediaSession.setPositionState({
			duration: durationSec,
			playbackRate: playbackRate > 0 ? playbackRate : 1,
			position: safePos
		});
	} catch {}
}
var squareArtworkDataCache = /* @__PURE__ */ new Map();
var squareArtworkPendingSet = /* @__PURE__ */ new Set();
function cropImageElementToSquareDataUrl(img) {
	try {
		const w = img.naturalWidth || img.width;
		const h = img.naturalHeight || img.height;
		if (w <= 120 || h <= 90) return null;
		const activeH = w > h && Math.abs(w * 3 - h * 4) <= 12 ? Math.max(1, Math.floor(w * 9 / 16)) : h;
		const size = Math.max(1, Math.min(w, activeH));
		const sx = Math.max(0, Math.floor((w - size) / 2));
		const sy = Math.max(0, Math.floor((h - size) / 2));
		const canvas = document.createElement("canvas");
		canvas.width = 512;
		canvas.height = 512;
		const ctx = canvas.getContext("2d");
		if (!ctx) return null;
		ctx.drawImage(img, sx, sy, size, size, 0, 0, 512, 512);
		const dataUrl = canvas.toDataURL("image/jpeg", .9);
		return dataUrl && dataUrl.startsWith("data:image/") ? dataUrl : null;
	} catch {
		return null;
	}
}
function ensureSquareArtworkForTrack(videoId, rawThumbnail, onReady) {
	if (!videoId || typeof window === "undefined" || typeof document === "undefined") return;
	const existing = squareArtworkDataCache.get(videoId);
	if (existing) {
		onReady?.(existing);
		return;
	}
	if (squareArtworkPendingSet.has(videoId)) return;
	squareArtworkPendingSet.add(videoId);
	const candidates = [
		...rawThumbnail && (rawThumbnail.includes("googleusercontent.com") || rawThumbnail.includes("ggpht.com")) ? [rawThumbnail.replace(/=w\d+-h\d+[^&?]*/, "=w512-h512-l90-rj")] : [],
		`https://i.ytimg.com/vi/${videoId}/maxresdefault.jpg`,
		`https://i.ytimg.com/vi/${videoId}/hq720.jpg`,
		`https://i.ytimg.com/vi/${videoId}/mqdefault.jpg`,
		`https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`
	];
	let idx = 0;
	const tryNext = () => {
		if (idx >= candidates.length) {
			squareArtworkPendingSet.delete(videoId);
			return;
		}
		const url = candidates[idx++];
		const img = new Image();
		img.crossOrigin = "anonymous";
		img.referrerPolicy = "no-referrer";
		img.onload = () => {
			if (img.naturalWidth <= 120 || img.naturalHeight <= 90) {
				tryNext();
				return;
			}
			const dataUrl = cropImageElementToSquareDataUrl(img);
			squareArtworkPendingSet.delete(videoId);
			if (dataUrl) {
				squareArtworkDataCache.set(videoId, dataUrl);
				onReady?.(dataUrl);
			}
		};
		img.onerror = () => {
			tryNext();
		};
		img.src = url;
	};
	tryNext();
}
function buildMediaArtworkList(rawThumbnail, videoId) {
	const cachedSquareData = videoId ? squareArtworkDataCache.get(videoId) : void 0;
	const sizes = [
		96,
		128,
		192,
		256,
		384,
		512
	];
	if (cachedSquareData) return sizes.map((sz) => ({
		src: cachedSquareData,
		sizes: `${sz}x${sz}`,
		type: "image/jpeg"
	}));
	const primary = normalizeSquareThumbnail(rawThumbnail, videoId);
	const toAbsolute = (url) => {
		try {
			if (typeof window !== "undefined" && !url.startsWith("http://") && !url.startsWith("https://")) return new URL(url, window.location.href).href;
		} catch {}
		return url;
	};
	const absPrimary = toAbsolute(primary);
	if (absPrimary.includes("googleusercontent.com") || absPrimary.includes("ggpht.com")) return sizes.map((sz) => ({
		src: absPrimary.replace(/=w\d+-h\d+[^&?]*/i, `=w${sz}-h${sz}-l90-rj`),
		sizes: `${sz}x${sz}`,
		type: "image/jpeg"
	}));
	return sizes.map((sz) => ({
		src: absPrimary,
		sizes: `${sz}x${sz}`,
		type: "image/jpeg"
	}));
}
/**
* Top-level HTML5 carrier <audio> element.
* Playing continuous audible-frequency audio with micro-amplitude (~ -74 dBFS) in the top-level
* browsing context ensures Android OS AudioFlinger, MediaSessionCompat, and Chromium MediaSessionImpl
* register active playback and publish the media notification panel with lock-screen playback controls.
* CRITICAL: The audio element must have an active DOM layout geometry (not display: none),
* and must be unlocked synchronously within user touch/click gestures.
*/
var sharedCarrierAudio = null;
function getTopLevelAudioCarrier() {
	if (typeof window === "undefined" || typeof document === "undefined") return null;
	if (sharedCarrierAudio) return sharedCarrierAudio;
	try {
		const sampleRate = 8e3;
		const numSamples = sampleRate * 30;
		const buffer = /* @__PURE__ */ new ArrayBuffer(480044);
		const view = new DataView(buffer);
		const writeStr = (offset, str) => {
			for (let i = 0; i < str.length; i++) view.setUint8(offset + i, str.charCodeAt(i));
		};
		writeStr(0, "RIFF");
		view.setUint32(4, 480036, true);
		writeStr(8, "WAVE");
		writeStr(12, "fmt ");
		view.setUint32(16, 16, true);
		view.setUint16(20, 1, true);
		view.setUint16(22, 1, true);
		view.setUint32(24, sampleRate, true);
		view.setUint32(28, sampleRate * 2, true);
		view.setUint16(32, 2, true);
		view.setUint16(34, 16, true);
		writeStr(36, "data");
		view.setUint32(40, numSamples * 2, true);
		const twoPiF = 2 * Math.PI * 28 / sampleRate;
		for (let i = 0; i < numSamples; i++) {
			const sample = Math.round(Math.sin(i * twoPiF) * 80);
			view.setInt16(44 + i * 2, sample, true);
		}
		const blob = new Blob([buffer], { type: "audio/wav" });
		const url = URL.createObjectURL(blob);
		const audio = document.createElement("audio");
		audio.id = "kashish-media-session-carrier";
		audio.src = url;
		audio.loop = true;
		audio.preload = "auto";
		audio.volume = 1;
		audio.setAttribute("playsinline", "true");
		audio.setAttribute("aria-hidden", "true");
		audio.style.cssText = "position: fixed; left: 0px; bottom: 0px; width: 2px; height: 2px; opacity: 0.001; pointer-events: none; z-index: -9999;";
		document.body.appendChild(audio);
		sharedCarrierAudio = audio;
		return audio;
	} catch {
		return null;
	}
}
/**
* Synchronously triggers carrier audio playback during a user tap or gesture.
*/
function primeAndPlayAudioCarrier() {
	try {
		const carrier = getTopLevelAudioCarrier();
		if (carrier && carrier.paused) {
			const p = carrier.play();
			if (p && typeof p.catch === "function") p.catch(() => {});
		}
	} catch {}
}
/**
* Re-asserts top-level HTML5 <audio> carrier ownership of Chromium's MediaSessionService
* AFTER the cross-origin YouTube <iframe> begins playing so Android shows the top-level
* document's Previous / Play-Pause / Next / Seek controls in the system notification.
*/
function reclaimTopLevelAudioCarrier() {
	try {
		const carrier = getTopLevelAudioCarrier();
		if (!carrier) return;
		if (!carrier.paused) carrier.pause();
		const p = carrier.play();
		if (p && typeof p.catch === "function") p.catch(() => {});
	} catch {}
}
/**
* Singleton top-level HTML5 <audio> element for direct YouTube Music audio stream playback.
*/
var sharedNativeAudio = null;
function getTopLevelNativeAudioElement() {
	if (typeof window === "undefined" || typeof document === "undefined") return null;
	if (sharedNativeAudio) return sharedNativeAudio;
	try {
		const audio = document.createElement("audio");
		audio.id = "kashish-native-music-audio";
		audio.preload = "auto";
		audio.crossOrigin = "anonymous";
		audio.setAttribute("playsinline", "true");
		audio.setAttribute("referrerpolicy", "no-referrer");
		audio.setAttribute("aria-hidden", "true");
		audio.style.cssText = "position: fixed; left: 0px; bottom: 0px; width: 2px; height: 2px; opacity: 0.001; pointer-events: none; z-index: -9999;";
		document.body.appendChild(audio);
		sharedNativeAudio = audio;
		return audio;
	} catch {
		return null;
	}
}
var sharedEqGraph = null;
function ensureWebAudioEqGraph() {
	if (typeof window === "undefined") return null;
	if (sharedEqGraph) {
		if (sharedEqGraph.ctx.state === "suspended") sharedEqGraph.ctx.resume().catch(() => {});
		return sharedEqGraph;
	}
	const nativeAudio = getTopLevelNativeAudioElement();
	if (!nativeAudio) return null;
	try {
		const AudioCtx = window.AudioContext || window.webkitAudioContext;
		if (!AudioCtx) return null;
		const ctx = new AudioCtx();
		const source = ctx.createMediaElementSource(nativeAudio);
		const bassFilter = ctx.createBiquadFilter();
		bassFilter.type = "lowshelf";
		bassFilter.frequency.value = 100;
		const midFilter = ctx.createBiquadFilter();
		midFilter.type = "peaking";
		midFilter.Q.value = 1;
		midFilter.frequency.value = 1e3;
		const trebleFilter = ctx.createBiquadFilter();
		trebleFilter.type = "highshelf";
		trebleFilter.frequency.value = 8e3;
		const preampGain = ctx.createGain();
		preampGain.gain.value = 1;
		source.connect(bassFilter);
		bassFilter.connect(midFilter);
		midFilter.connect(trebleFilter);
		trebleFilter.connect(preampGain);
		preampGain.connect(ctx.destination);
		sharedEqGraph = {
			ctx,
			bassFilter,
			midFilter,
			trebleFilter,
			preampGain
		};
		return sharedEqGraph;
	} catch {
		return null;
	}
}
/**
* Computes a smooth, distortion-free preamp / loudness contour multiplier (0.45x to 1.00x,
* centered at 0.80x for Flat 0dB) from the 3-band EQ settings so that both Web Audio DSP
* and cross-origin YouTube IFrame playback respond audibly across the entire -12dB to +12dB
* range without clipping at default 90% master volume.
*/
function computeEqLoudnessMultiplier(bands) {
	const weightedDb = bands.bass * .44 + bands.mid * .34 + bands.treble * .22;
	if (weightedDb >= 0) return Math.min(1.05, .8 + weightedDb / 12 * .22);
	return Math.max(.45, .8 + weightedDb / 12 * .35);
}
var lastSentNativeEqSig = "";
function applyEqualizerToWebAudio(bands, presetName = "Custom") {
	const bass = Math.round(bands.bass);
	const mid = Math.round(bands.mid);
	const treble = Math.round(bands.treble);
	const eqSig = `${bass}|${mid}|${treble}|${presetName}`;
	const hasAndroidHardwareEq = typeof window !== "undefined" && typeof window.AndroidApp?.setEqualizerBands === "function";
	try {
		if (hasAndroidHardwareEq && eqSig !== lastSentNativeEqSig) {
			lastSentNativeEqSig = eqSig;
			window.AndroidApp.setEqualizerBands(bass, mid, treble, presetName);
		}
	} catch {}
	if ((hasAndroidHardwareEq || bass === 0 && mid === 0 && treble === 0) && !sharedEqGraph) return false;
	const graph = ensureWebAudioEqGraph();
	if (!graph) return false;
	try {
		if (graph.ctx.state === "suspended") graph.ctx.resume().catch(() => {});
		const now = graph.ctx.currentTime;
		graph.bassFilter.gain.setTargetAtTime(bands.bass, now, .015);
		graph.midFilter.gain.setTargetAtTime(bands.mid, now, .015);
		graph.trebleFilter.gain.setTargetAtTime(bands.treble, now, .015);
		const maxBoost = Math.max(0, bands.bass, bands.mid, bands.treble);
		const headroomGain = maxBoost > 6 ? Math.pow(10, -((maxBoost - 6) * .35) / 20) : 1;
		graph.preampGain.gain.setTargetAtTime(headroomGain, now, .015);
		return true;
	} catch {
		return false;
	}
}
/**
* Isolated progress scrubber component so 1-second time ticks never re-render
* the search results list or parent card, while keeping Media Session position synced.
* Includes seek-target lock protection so YouTube IFrame seek latency never causes
* the scrubber to snap back to the old position after dragging or clicking.
*/
var PlayerProgressBar = (0, import_react.memo)(({ getPlaybackMetrics, onSeekTo, isPlaying, trackId, fallbackDurationSec = 0, accentColor = "#ff0033", accentGradient, trackBg = "rgba(255,255,255,0.18)", textColor = "#a3a3a3", variant = "standard" }) => {
	const [currentTime, setCurrentTime] = (0, import_react.useState)(0);
	const [duration, setDuration] = (0, import_react.useState)(fallbackDurationSec);
	const [isSeeking, setIsSeeking] = (0, import_react.useState)(false);
	const barContainerRef = (0, import_react.useRef)(null);
	const isDraggingRef = (0, import_react.useRef)(false);
	const seekTargetRef = (0, import_react.useRef)(null);
	const seekCommitTimestampRef = (0, import_react.useRef)(0);
	const lastMediaSessionSyncRef = (0, import_react.useRef)(0);
	const lastSyncedPosRef = (0, import_react.useRef)(-1);
	const currentTimeRef = (0, import_react.useRef)(0);
	const durationRef = (0, import_react.useRef)(fallbackDurationSec);
	const fallbackDurationRef = (0, import_react.useRef)(fallbackDurationSec);
	const trackIdRef = (0, import_react.useRef)(trackId);
	const variantRef = (0, import_react.useRef)(variant);
	const onSeekToRef = (0, import_react.useRef)(onSeekTo);
	currentTimeRef.current = currentTime;
	durationRef.current = duration;
	fallbackDurationRef.current = fallbackDurationSec;
	trackIdRef.current = trackId;
	variantRef.current = variant;
	onSeekToRef.current = onSeekTo;
	(0, import_react.useEffect)(() => {
		isDraggingRef.current = false;
		seekTargetRef.current = null;
		seekCommitTimestampRef.current = 0;
		lastMediaSessionSyncRef.current = 0;
		lastSyncedPosRef.current = -1;
		setIsSeeking(false);
		setCurrentTime(0);
		setDuration(fallbackDurationSec || 0);
	}, [trackId, fallbackDurationSec]);
	(0, import_react.useEffect)(() => {
		const quantizeTime = (val) => {
			const step = variantRef.current === "top-edge" ? .5 : .25;
			return Math.round(val / step) * step;
		};
		const updateProgress = () => {
			if (isDraggingRef.current) return;
			if (typeof document !== "undefined" && document.hidden) return;
			if (typeof window !== "undefined" && window.__kashishAppInBackground === true) return;
			try {
				const { currentTime: cur, duration: dur } = getPlaybackMetrics();
				const effectiveDur = dur > 0 ? dur : fallbackDurationRef.current;
				let nextTimeToDisplay;
				if (seekTargetRef.current !== null) {
					const elapsedSinceSeek = performance.now() - seekCommitTimestampRef.current;
					if (Math.abs(cur - seekTargetRef.current) <= 1.8 || elapsedSinceSeek > 3e3) {
						seekTargetRef.current = null;
						nextTimeToDisplay = quantizeTime(cur);
					} else nextTimeToDisplay = seekTargetRef.current;
				} else nextTimeToDisplay = quantizeTime(cur);
				const minDelta = variantRef.current === "top-edge" ? .45 : .2;
				setCurrentTime((prev) => Math.abs(prev - nextTimeToDisplay) >= minDelta ? nextTimeToDisplay : prev);
				if (effectiveDur > 0) {
					setDuration((prev) => Math.abs(prev - effectiveDur) >= .5 ? effectiveDur : prev);
					const now = performance.now();
					const pos = seekTargetRef.current !== null ? seekTargetRef.current : cur;
					if (now - lastMediaSessionSyncRef.current > 4e3 || Math.abs(pos - lastSyncedPosRef.current) > 2.5) {
						lastMediaSessionSyncRef.current = now;
						lastSyncedPosRef.current = pos;
						updateMediaSessionPosition(pos, effectiveDur);
					}
				}
			} catch {}
		};
		updateProgress();
		if (!isPlaying) return;
		const intervalMs = variant === "top-edge" ? 500 : 400;
		const interval = window.setInterval(updateProgress, intervalMs);
		const onBgState = (e) => {
			const detail = e?.detail;
			if (detail && detail.backgrounded === false) updateProgress();
		};
		window.addEventListener("kashish-app-background-state", onBgState);
		return () => {
			window.clearInterval(interval);
			window.removeEventListener("kashish-app-background-state", onBgState);
		};
	}, [
		isPlaying,
		getPlaybackMetrics,
		variant
	]);
	const computeSecondsFromClientX = (0, import_react.useCallback)((clientX) => {
		const el = barContainerRef.current;
		const effectiveDur = durationRef.current > 0 ? durationRef.current : fallbackDurationRef.current;
		if (!el || effectiveDur <= 0) return 0;
		const rect = el.getBoundingClientRect();
		if (rect.width <= 0) return 0;
		const ratio = Math.max(0, Math.min(1, (clientX - rect.left) / rect.width));
		return Math.round(ratio * effectiveDur * 2) / 2;
	}, []);
	const handlePointerDown = (0, import_react.useCallback)((e) => {
		e.stopPropagation();
		const effectiveDur = durationRef.current > 0 ? durationRef.current : fallbackDurationRef.current;
		if (!trackIdRef.current || effectiveDur <= 0) return;
		try {
			e.currentTarget.setPointerCapture(e.pointerId);
		} catch {}
		isDraggingRef.current = true;
		setIsSeeking(true);
		const nextSec = computeSecondsFromClientX(e.clientX);
		seekTargetRef.current = nextSec;
		setCurrentTime(nextSec);
	}, [computeSecondsFromClientX]);
	const handlePointerMove = (0, import_react.useCallback)((e) => {
		if (!isDraggingRef.current) return;
		e.stopPropagation();
		const nextSec = computeSecondsFromClientX(e.clientX);
		seekTargetRef.current = nextSec;
		setCurrentTime(nextSec);
	}, [computeSecondsFromClientX]);
	const commitPointerSeek = (0, import_react.useCallback)((e) => {
		if (!isDraggingRef.current) return;
		e.stopPropagation();
		try {
			if (e.currentTarget.hasPointerCapture?.(e.pointerId)) e.currentTarget.releasePointerCapture(e.pointerId);
		} catch {}
		isDraggingRef.current = false;
		const seekToSec = computeSecondsFromClientX(e.clientX);
		seekTargetRef.current = seekToSec;
		seekCommitTimestampRef.current = performance.now();
		setCurrentTime(seekToSec);
		setIsSeeking(false);
		onSeekToRef.current(seekToSec);
		const effectiveDur = durationRef.current > 0 ? durationRef.current : fallbackDurationRef.current;
		if (effectiveDur > 0) updateMediaSessionPosition(seekToSec, effectiveDur);
	}, [computeSecondsFromClientX]);
	const handleKeyDown = (0, import_react.useCallback)((e) => {
		const effectiveDur = durationRef.current > 0 ? durationRef.current : fallbackDurationRef.current;
		if (!trackIdRef.current || effectiveDur <= 0) return;
		if (e.key === "ArrowRight" || e.key === "ArrowLeft") {
			e.preventDefault();
			const delta = e.key === "ArrowRight" ? 5 : -5;
			const seekToSec = Math.max(0, Math.min(effectiveDur, currentTimeRef.current + delta));
			seekTargetRef.current = seekToSec;
			seekCommitTimestampRef.current = performance.now();
			setCurrentTime(seekToSec);
			onSeekToRef.current(seekToSec);
			updateMediaSessionPosition(seekToSec, effectiveDur);
		}
	}, []);
	const effectiveDur = duration > 0 ? duration : fallbackDurationSec;
	const progressPercent = effectiveDur > 0 ? Math.min(100, currentTime / effectiveDur * 100) : 0;
	const progressRatio = Math.max(0, Math.min(1, progressPercent / 100));
	if (variant === "top-edge") return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		ref: barContainerRef,
		role: "slider",
		tabIndex: !trackId || effectiveDur <= 0 ? -1 : 0,
		"aria-label": "Seek song playback position",
		"aria-valuemin": 0,
		"aria-valuemax": Math.round(effectiveDur || 100),
		"aria-valuenow": Math.round(currentTime),
		onClick: (e) => e.stopPropagation(),
		onPointerDown: handlePointerDown,
		onPointerMove: handlePointerMove,
		onPointerUp: commitPointerSeek,
		onPointerCancel: commitPointerSeek,
		onKeyDown: handleKeyDown,
		className: `absolute left-0 right-0 -top-2 h-4 flex items-center z-30 select-none touch-none ${!trackId || effectiveDur <= 0 ? "cursor-default" : "cursor-pointer group"}`,
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			style: { backgroundColor: trackBg },
			className: "w-full h-[3px] group-hover:scale-y-150 origin-center transition-transform overflow-hidden relative",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: {
					transform: `scaleX(${progressRatio}) translateZ(0)`,
					transformOrigin: "left center",
					background: accentGradient || accentColor,
					willChange: "transform"
				},
				className: `w-full h-full ${isSeeking ? "" : "transition-transform duration-150 ease-linear"}`
			})
		}), trackId && effectiveDur > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			style: {
				transform: `translate3d(${progressPercent}%, 0, 0)`,
				willChange: "transform"
			},
			className: `absolute inset-x-0 top-1/2 -translate-y-1/2 pointer-events-none ${isSeeking ? "" : "transition-transform duration-150 ease-linear"}`,
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: { background: accentGradient || accentColor },
				className: `-ml-1.5 w-3 h-3 rounded-full shadow-md transition-[transform,opacity] ${isSeeking ? "scale-125 opacity-100" : "scale-0 opacity-0 group-hover:scale-100 group-hover:opacity-100"}`
			})
		})]
	});
	if (variant === "apple") {
		const remainingSec = Math.max(0, effectiveDur - currentTime);
		return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "w-full flex flex-col gap-1.5 select-none",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				ref: barContainerRef,
				role: "slider",
				tabIndex: !trackId || effectiveDur <= 0 ? -1 : 0,
				"aria-label": "Seek song playback position",
				"aria-valuemin": 0,
				"aria-valuemax": Math.round(effectiveDur || 100),
				"aria-valuenow": Math.round(currentTime),
				onPointerDown: handlePointerDown,
				onPointerMove: handlePointerMove,
				onPointerUp: commitPointerSeek,
				onPointerCancel: commitPointerSeek,
				onKeyDown: handleKeyDown,
				className: `relative w-full flex items-center h-5 select-none touch-none ${!trackId || effectiveDur <= 0 ? "cursor-default opacity-60" : "cursor-pointer group"}`,
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: { backgroundColor: trackBg },
					className: `w-full h-[6px] rounded-full overflow-hidden origin-center transition-transform duration-200 ${isSeeking ? "scale-y-[1.45]" : "group-hover:scale-y-[1.25]"}`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: {
							transform: `scaleX(${progressRatio}) translateZ(0)`,
							transformOrigin: "left center",
							background: accentGradient || accentColor,
							willChange: "transform"
						},
						className: `w-full h-full rounded-full ${isSeeking ? "" : "transition-transform duration-150 ease-linear"}`
					})
				})
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between text-[11px] font-semibold tracking-tight tabular-nums px-0.5",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: textColor },
					children: formatDuration(currentTime) || "0:00"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: textColor },
					children: effectiveDur > 0 ? `-${formatDuration(remainingSec) || "0:00"}` : "--:--"
				})]
			})]
		});
	}
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "flex items-center gap-2.5 w-full",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
				style: { color: textColor },
				className: "text-[11px] font-mono tabular-nums w-9 text-right shrink-0",
				children: formatDuration(currentTime) || "0:00"
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				ref: barContainerRef,
				role: "slider",
				tabIndex: !trackId || effectiveDur <= 0 ? -1 : 0,
				"aria-label": "Seek song playback position",
				"aria-valuemin": 0,
				"aria-valuemax": Math.round(effectiveDur || 100),
				"aria-valuenow": Math.round(currentTime),
				onPointerDown: handlePointerDown,
				onPointerMove: handlePointerMove,
				onPointerUp: commitPointerSeek,
				onPointerCancel: commitPointerSeek,
				onKeyDown: handleKeyDown,
				className: `relative flex-1 flex items-center h-6 select-none touch-none ${!trackId || effectiveDur <= 0 ? "cursor-default opacity-60" : "cursor-pointer group"}`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: { backgroundColor: trackBg },
					className: "w-full h-1 group-hover:scale-y-125 origin-center rounded-full overflow-hidden transition-transform",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: {
							transform: `scaleX(${progressRatio}) translateZ(0)`,
							transformOrigin: "left center",
							background: accentGradient || accentColor,
							willChange: "transform"
						},
						className: `w-full h-full rounded-full ${isSeeking ? "" : "transition-transform duration-150 ease-linear"}`
					})
				}), trackId && effectiveDur > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						transform: `translate3d(${progressPercent}%, 0, 0)`,
						willChange: "transform"
					},
					className: `absolute inset-x-0 top-1/2 -translate-y-1/2 pointer-events-none ${isSeeking ? "" : "transition-transform duration-150 ease-linear"}`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: { background: accentGradient || accentColor },
						className: `-ml-1.5 w-3 h-3 rounded-full shadow-md transition-transform ${isSeeking ? "scale-125" : "scale-90 group-hover:scale-110"}`
					})
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
				style: { color: textColor },
				className: "text-[11px] font-mono tabular-nums w-9 shrink-0",
				children: effectiveDur > 0 ? formatDuration(effectiveDur) : "--:--"
			})
		]
	});
});
(0, import_react.memo)(({ getPlaybackMetrics, isPlaying, trackId, fallbackDurationSec = 0 }) => {
	const [currentTime, setCurrentTime] = (0, import_react.useState)(0);
	const [duration, setDuration] = (0, import_react.useState)(fallbackDurationSec);
	(0, import_react.useEffect)(() => {
		setCurrentTime(0);
		setDuration(fallbackDurationSec || 0);
	}, [trackId, fallbackDurationSec]);
	(0, import_react.useEffect)(() => {
		const tick = () => {
			if (typeof document !== "undefined" && document.hidden) return;
			if (typeof window !== "undefined" && window.__kashishAppInBackground === true) return;
			try {
				const { currentTime: cur, duration: dur } = getPlaybackMetrics();
				setCurrentTime(cur);
				if (dur > 0) setDuration(dur);
			} catch {}
		};
		tick();
		if (!isPlaying) return;
		const id = window.setInterval(tick, 500);
		return () => window.clearInterval(id);
	}, [isPlaying, getPlaybackMetrics]);
	const effectiveDur = duration > 0 ? duration : fallbackDurationSec;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
		className: "hidden sm:inline-block text-xs font-mono tabular-nums text-neutral-400 whitespace-nowrap select-none",
		children: [
			formatDuration(currentTime) || "0:00",
			" /",
			" ",
			effectiveDur > 0 ? formatDuration(effectiveDur) : "--:--"
		]
	});
});
function loadUserPlaylists(userId) {
	if (typeof window === "undefined") return [];
	try {
		const raw = window.localStorage.getItem(`kashish_ytm_playlists_v1_${userId || "guest"}`) || window.localStorage.getItem("kashish_ytm_playlists_v1");
		if (!raw) return [];
		const parsed = JSON.parse(raw);
		if (!Array.isArray(parsed)) return [];
		return parsed.filter((p) => p && typeof p.id === "string" && typeof p.name === "string" && Array.isArray(p.tracks));
	} catch {
		return [];
	}
}
function saveUserPlaylists(userId, playlists) {
	if (typeof window === "undefined") return;
	try {
		const json = JSON.stringify(playlists);
		window.localStorage.setItem(`kashish_ytm_playlists_v1_${userId || "guest"}`, json);
		window.localStorage.setItem("kashish_ytm_playlists_v1", json);
	} catch {}
}
var lyricsCache = /* @__PURE__ */ new Map();
function parseLrcLyrics(lrc) {
	const lines = lrc.split(/\r?\n/);
	const parsed = [];
	const timeRegex = /\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?\]/;
	for (const rawLine of lines) {
		const match = rawLine.match(timeRegex);
		if (!match) continue;
		const mins = parseInt(match[1], 10) || 0;
		const secs = parseInt(match[2], 10) || 0;
		const msStr = match[3] || "0";
		const ms = parseInt(msStr.padEnd(3, "0").slice(0, 3), 10) || 0;
		const text = rawLine.replace(/\[.*?\]/g, "").trim();
		if (text) parsed.push({
			timeSec: mins * 60 + secs + ms / 1e3,
			text
		});
	}
	return parsed;
}
async function fetchTrackLyrics(track, signal) {
	const cached = lyricsCache.get(track.videoId);
	if (cached) return cached;
	const cleanTitle = track.title.replace(/\(.*?\)|\[.*?\]/g, "").replace(/official\s*(video|audio|music\s*video|lyric\s*video)/gi, "").replace(/full\s*video|lyrical\s*video/gi, "").split("|")[0].split("-")[0].trim();
	const primaryArtist = (track.artist || "").split(",")[0].split("&")[0].trim();
	try {
		const nativeHit = await fetchNativeLyricsAsync(cleanTitle || track.title, primaryArtist, signal);
		if (nativeHit && (nativeHit.syncedLyrics || nativeHit.plainLyrics)) {
			const syncedLines = nativeHit.syncedLyrics ? parseLrcLyrics(nativeHit.syncedLyrics) : [];
			const plainLyrics = nativeHit.plainLyrics || syncedLines.map((l) => l.text).join("\n") || null;
			const result = {
				videoId: track.videoId,
				syncedLines,
				plainLyrics,
				source: "LRCLIB (Cached)"
			};
			lyricsCache.set(track.videoId, result);
			return result;
		}
	} catch {}
	try {
		const searchUrl = `https://lrclib.net/api/search?track_name=${encodeURIComponent(cleanTitle || track.title)}&artist_name=${encodeURIComponent(primaryArtist)}`;
		const res = await fetch(searchUrl, { signal });
		if (res.ok) {
			const list = await res.json();
			if (Array.isArray(list) && list.length > 0) {
				const best = list.find((item) => item?.syncedLyrics || item?.plainLyrics) || list[0];
				if (best && (best.syncedLyrics || best.plainLyrics)) {
					const syncedLines = typeof best.syncedLyrics === "string" ? parseLrcLyrics(best.syncedLyrics) : [];
					const plainLyrics = typeof best.plainLyrics === "string" && best.plainLyrics.trim() ? best.plainLyrics.trim() : syncedLines.map((l) => l.text).join("\n");
					const result = {
						videoId: track.videoId,
						syncedLines,
						plainLyrics: plainLyrics || null,
						source: "LRCLIB Music Catalog"
					};
					lyricsCache.set(track.videoId, result);
					return result;
				}
			}
		}
		const fallbackRes = await fetch(`https://lrclib.net/api/search?q=${encodeURIComponent(`${cleanTitle} ${primaryArtist}`.trim())}`, { signal });
		if (fallbackRes.ok) {
			const list = await fallbackRes.json();
			if (Array.isArray(list) && list.length > 0) {
				const best = list.find((item) => item?.syncedLyrics || item?.plainLyrics) || list[0];
				if (best && (best.syncedLyrics || best.plainLyrics)) {
					const syncedLines = typeof best.syncedLyrics === "string" ? parseLrcLyrics(best.syncedLyrics) : [];
					const plainLyrics = typeof best.plainLyrics === "string" && best.plainLyrics.trim() ? best.plainLyrics.trim() : syncedLines.map((l) => l.text).join("\n");
					const result = {
						videoId: track.videoId,
						syncedLines,
						plainLyrics: plainLyrics || null,
						source: "LRCLIB Music Catalog"
					};
					lyricsCache.set(track.videoId, result);
					return result;
				}
			}
		}
	} catch {}
	const fallbackResult = {
		videoId: track.videoId,
		syncedLines: [],
		plainLyrics: [
			`♪ ${track.title} ♪`,
			`Artist: ${track.artist}`,
			track.album ? `Album: ${track.album}` : "",
			"",
			" Immerse in the melody — studio audio stream active.",
			"Synced word-by-word lyrics for this specific recording are not yet indexed,",
			"so enjoy the pure vocal & instrumental mix or switch to the Video view on the left."
		].filter(Boolean).join("\n"),
		source: "Melodies Studio Metadata"
	};
	lyricsCache.set(track.videoId, fallbackResult);
	return fallbackResult;
}
var coverColorCache = /* @__PURE__ */ new Map();
var FALLBACK_AMBIENT_COLORS = [
	"225, 29, 72",
	"190, 18, 60",
	"124, 58, 237",
	"37, 99, 235",
	"13, 148, 136",
	"217, 119, 6",
	"220, 38, 38",
	"147, 51, 234"
];
function getDeterministicRgbForTrack(videoId) {
	let hash = 0;
	for (let i = 0; i < videoId.length; i++) hash = hash * 31 + videoId.charCodeAt(i) | 0;
	return FALLBACK_AMBIENT_COLORS[Math.abs(hash) % FALLBACK_AMBIENT_COLORS.length];
}
function extractDominantCoverColor(videoId, thumbnailUrl, onColor) {
	if (!videoId) {
		onColor("225, 29, 72");
		return;
	}
	const cached = coverColorCache.get(videoId);
	if (cached) {
		onColor(cached);
		return;
	}
	const fallbackRgb = getDeterministicRgbForTrack(videoId);
	onColor(fallbackRgb);
	if (typeof window === "undefined" || typeof document === "undefined") return;
	try {
		const img = new Image();
		img.crossOrigin = "anonymous";
		img.referrerPolicy = "no-referrer";
		img.onload = () => {
			try {
				const canvas = document.createElement("canvas");
				canvas.width = 24;
				canvas.height = 24;
				const ctx = canvas.getContext("2d", { willReadFrequently: true });
				if (!ctx) return;
				ctx.drawImage(img, 0, 0, 24, 24);
				const data = ctx.getImageData(0, 0, 24, 24).data;
				let rWeighted = 0;
				let gWeighted = 0;
				let bWeighted = 0;
				let totalWeight = 0;
				for (let i = 0; i < data.length; i += 4) {
					const r = data[i];
					const g = data[i + 1];
					const b = data[i + 2];
					const maxC = Math.max(r, g, b);
					const minC = Math.min(r, g, b);
					const brightness = (r + g + b) / 3;
					const chroma = maxC - minC;
					if (brightness > 22 && brightness < 238) {
						const weight = 1 + chroma / 255 * 3.5;
						rWeighted += r * weight;
						gWeighted += g * weight;
						bWeighted += b * weight;
						totalWeight += weight;
					}
				}
				if (totalWeight > 8) {
					let rAvg = rWeighted / totalWeight;
					let gAvg = gWeighted / totalWeight;
					let bAvg = bWeighted / totalWeight;
					const avg = (rAvg + gAvg + bAvg) / 3;
					const satBoost = 1.28;
					rAvg = Math.max(24, Math.min(220, Math.round(avg + (rAvg - avg) * satBoost)));
					gAvg = Math.max(20, Math.min(220, Math.round(avg + (gAvg - avg) * satBoost)));
					bAvg = Math.max(28, Math.min(225, Math.round(avg + (bAvg - avg) * satBoost)));
					const rgb = `${rAvg}, ${gAvg}, ${bAvg}`;
					coverColorCache.set(videoId, rgb);
					onColor(rgb);
				}
			} catch {
				coverColorCache.set(videoId, fallbackRgb);
			}
		};
		img.onerror = () => {
			coverColorCache.set(videoId, fallbackRgb);
		};
		const cleanRaw = (thumbnailUrl || "").trim();
		if (cleanRaw.includes("googleusercontent.com") || cleanRaw.includes("ggpht.com")) img.src = cleanRaw.replace(/=w\d+-h\d+[^&?]*/, "=w64-h64-l80-rj");
		else img.src = `https://i.ytimg.com/vi/${videoId}/mqdefault.jpg`;
	} catch {
		coverColorCache.set(videoId, fallbackRgb);
	}
}
var MAX_THUMBNAIL_CACHE_ENTRIES = 350;
var thumbnailResolvedUrlCache = /* @__PURE__ */ new Map();
var decodedThumbnailUrls = /* @__PURE__ */ new Set();
var thumbnailInFlightDecodes = /* @__PURE__ */ new Map();
function touchThumbnailCache(cacheKey, url) {
	if (!cacheKey || !url) return;
	if (thumbnailResolvedUrlCache.has(cacheKey)) thumbnailResolvedUrlCache.delete(cacheKey);
	thumbnailResolvedUrlCache.set(cacheKey, url);
	if (thumbnailResolvedUrlCache.size > MAX_THUMBNAIL_CACHE_ENTRIES) {
		const oldestKey = thumbnailResolvedUrlCache.keys().next().value;
		if (oldestKey) thumbnailResolvedUrlCache.delete(oldestKey);
	}
}
function getThumbnailFastSrc(videoId, rawThumbnail, size) {
	const isGoogleCdn = Boolean(rawThumbnail) && (rawThumbnail.includes("googleusercontent.com") || rawThumbnail.includes("ggpht.com"));
	const cacheKey = `${size}:${videoId || rawThumbnail || ""}`;
	const cached = thumbnailResolvedUrlCache.get(cacheKey);
	if (cached) return {
		src: cached,
		isGoogleCdn,
		cacheKey
	};
	if (isGoogleCdn && rawThumbnail) {
		const targetDim = size === "lg" ? "=w544-h544-l90-rj" : "=w240-h240-l85-rj";
		return {
			src: rawThumbnail.replace(/=w\d+-h\d+[^&?]*/, targetDim),
			isGoogleCdn,
			cacheKey
		};
	}
	return {
		src: videoId ? `https://i.ytimg.com/vi/${videoId}/mqdefault.jpg` : rawThumbnail || "",
		isGoogleCdn,
		cacheKey
	};
}
function preloadAndDecodeThumbnail(url, minWidth = 100) {
	if (!url || typeof Image === "undefined") return Promise.resolve(null);
	if (decodedThumbnailUrls.has(url)) return Promise.resolve(url);
	const existing = thumbnailInFlightDecodes.get(url);
	if (existing) return existing;
	const task = new Promise((resolve) => {
		const img = new Image();
		img.referrerPolicy = "no-referrer";
		img.decoding = "async";
		const finalizeSuccess = () => {
			if (img.naturalWidth >= minWidth) {
				decodedThumbnailUrls.add(url);
				if (decodedThumbnailUrls.size > MAX_THUMBNAIL_CACHE_ENTRIES * 2) {
					const first = decodedThumbnailUrls.values().next().value;
					if (first) decodedThumbnailUrls.delete(first);
				}
				resolve(url);
			} else resolve(null);
			thumbnailInFlightDecodes.delete(url);
		};
		img.onload = () => {
			if (typeof img.decode === "function") img.decode().then(finalizeSuccess).catch(finalizeSuccess);
			else finalizeSuccess();
		};
		img.onerror = () => {
			thumbnailInFlightDecodes.delete(url);
			resolve(null);
		};
		img.src = url;
	});
	thumbnailInFlightDecodes.set(url, task);
	return task;
}
/**
* High-performance LRU-cached + pre-decoded thumbnail hook.
* Eliminates layout shift and paint flicker across track carousels, grids, and lists.
*/
function useThumbnailCache(videoId, rawThumbnail, size) {
	const initialMeta = getThumbnailFastSrc(videoId, rawThumbnail, size);
	const [src, setSrc] = (0, import_react.useState)(initialMeta.src);
	const [isReady, setIsReady] = (0, import_react.useState)(() => decodedThumbnailUrls.has(initialMeta.src));
	const fallbackUsedRef = (0, import_react.useRef)(false);
	(0, import_react.useEffect)(() => {
		fallbackUsedRef.current = false;
		const { src: immediateSrc, isGoogleCdn, cacheKey } = getThumbnailFastSrc(videoId, rawThumbnail, size);
		setSrc((prev) => prev === immediateSrc ? prev : immediateSrc);
		setIsReady(decodedThumbnailUrls.has(immediateSrc));
		let cancelled = false;
		if (immediateSrc && !decodedThumbnailUrls.has(immediateSrc)) preloadAndDecodeThumbnail(immediateSrc, 60).then((decodedUrl) => {
			if (cancelled) return;
			if (decodedUrl) {
				touchThumbnailCache(cacheKey, decodedUrl);
				setIsReady(true);
			}
		});
		else if (immediateSrc) touchThumbnailCache(cacheKey, immediateSrc);
		const hiUrl = videoId ? `https://i.ytimg.com/vi/${videoId}/hq720.jpg` : "";
		if (size === "lg" && !isGoogleCdn && videoId && immediateSrc !== hiUrl) preloadAndDecodeThumbnail(hiUrl, 321).then((verifiedHiUrl) => {
			if (!cancelled && verifiedHiUrl) {
				touchThumbnailCache(cacheKey, verifiedHiUrl);
				setSrc(verifiedHiUrl);
				setIsReady(true);
			}
		});
		return () => {
			cancelled = true;
		};
	}, [
		videoId,
		rawThumbnail,
		size
	]);
	return {
		src,
		isReady,
		markLoaded: (0, import_react.useCallback)(() => {
			if (src) {
				decodedThumbnailUrls.add(src);
				touchThumbnailCache(`${size}:${videoId || rawThumbnail || ""}`, src);
			}
			setIsReady(true);
		}, [
			src,
			size,
			videoId,
			rawThumbnail
		]),
		markError: (0, import_react.useCallback)(() => {
			if (fallbackUsedRef.current || !videoId) return;
			fallbackUsedRef.current = true;
			const fallbackUrl = `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`;
			touchThumbnailCache(`${size}:${videoId}`, fallbackUrl);
			setSrc(fallbackUrl);
		}, [videoId, size])
	};
}
var HighResThumbnail = (0, import_react.memo)(({ videoId, rawThumbnail, alt, size = "md", className = "", loading = "lazy" }) => {
	const { src, isReady, markLoaded, markError } = useThumbnailCache(videoId, rawThumbnail, size);
	const dim = size === "lg" ? 544 : 240;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "absolute inset-0 w-full h-full overflow-hidden bg-[#14111f]",
		style: { contain: "layout paint size" },
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
			src,
			alt,
			width: dim,
			height: dim,
			loading: size === "lg" ? "eager" : loading,
			decoding: "async",
			fetchPriority: size === "lg" ? "high" : "auto",
			referrerPolicy: "no-referrer",
			onLoad: markLoaded,
			onError: markError,
			className: `absolute inset-0 w-full h-full object-cover object-center block ${isReady ? "opacity-100" : "opacity-90"} transition-opacity duration-150 ${className}`,
			style: {
				position: "absolute",
				top: 0,
				left: 0,
				width: "100%",
				height: "100%",
				objectFit: "cover",
				objectPosition: "center"
			}
		})
	});
});
var MemoSongRow = (0, import_react.memo)(({ song, idx, isCurrent, isRowPlaying, isFav, queueContext, queueLabel, showPlaylistRemoveId, showQueueControls, totalInQueue, onPreCue, onSelect, onToggleFavorite, onOpenPlaylistModal, onAddToQueue, onRemoveFromPlaylist, onMoveQueueItem, onRemoveFromQueue }) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
	onMouseEnter: () => onPreCue(song),
	onPointerDown: () => onPreCue(song),
	onTouchStart: () => onPreCue(song),
	onClick: () => onSelect(song, queueContext, queueLabel, Boolean(showQueueControls)),
	style: {
		backgroundColor: isCurrent ? "var(--ytm-accent-soft)" : "transparent",
		borderColor: isCurrent ? "var(--ytm-accent)" : "transparent"
	},
	className: "cv-row-auto group flex items-center gap-3 px-2.5 sm:px-3 py-2 rounded-xl border transition-transform cursor-pointer select-none hover:opacity-95 active:scale-[0.97]",
	children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			style: { backgroundColor: "var(--ytm-surface-elevated)" },
			className: "relative w-11 h-11 sm:w-12 sm:h-12 aspect-square rounded-lg overflow-hidden shrink-0",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(HighResThumbnail, {
				videoId: song.videoId,
				rawThumbnail: song.thumbnail,
				alt: song.title,
				aspect: "square",
				size: "sm",
				loading: idx < 8 ? "eager" : "lazy",
				className: "w-full h-full object-cover"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: `absolute inset-0 bg-black/50 flex items-center justify-center transition-opacity ${isCurrent ? "opacity-100" : "opacity-0 group-hover:opacity-100"}`,
				children: isRowPlaying ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-end gap-0.5 h-3.5",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							style: { backgroundColor: "var(--ytm-accent)" },
							className: "w-0.5 h-2 rounded-full animate-pulse"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							style: { backgroundColor: "var(--ytm-accent)" },
							className: "w-0.5 h-3.5 rounded-full animate-bounce"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							style: { backgroundColor: "var(--ytm-accent)" },
							className: "w-0.5 h-2.5 rounded-full animate-pulse"
						})
					]
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-4 h-4 text-white fill-white ml-0.5" })
			})]
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "min-w-0 flex-1",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				style: { color: isCurrent ? "var(--ytm-accent)" : "var(--ytm-text)" },
				className: "text-xs sm:text-sm font-semibold truncate",
				children: song.title
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				style: { color: "var(--ytm-text-muted)" },
				className: "text-[11px] sm:text-xs truncate",
				children: [song.artist, song.album ? ` • ${song.album}` : ""]
			})]
		}),
		song.durationText && !showQueueControls && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
			style: { color: "var(--ytm-text-muted)" },
			className: "hidden sm:inline-block text-xs font-mono tabular-nums shrink-0",
			children: song.durationText
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex items-center gap-0.5 sm:gap-1 shrink-0",
			onClick: (e) => e.stopPropagation(),
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: () => onToggleFavorite(song),
					style: { color: isFav ? "var(--ytm-accent)" : "var(--ytm-text-muted)" },
					className: "w-10 h-10 rounded-full flex items-center justify-center transition-colors cursor-pointer active:scale-[0.97]",
					title: isFav ? "Remove from Liked songs" : "Add to Liked songs",
					"aria-label": "Like song",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: `w-4.5 h-4.5 ${isFav ? "fill-current" : ""}` })
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: () => onOpenPlaylistModal(song),
					style: { color: "var(--ytm-text-muted)" },
					className: "w-10 h-10 rounded-full flex items-center justify-center transition-colors cursor-pointer active:scale-[0.97]",
					title: "Save to playlist",
					"aria-label": "Save to playlist",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "w-4.5 h-4.5" })
				}),
				!showQueueControls && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: () => onAddToQueue(song),
					style: { color: "var(--ytm-text-muted)" },
					className: "hidden sm:inline-flex w-10 h-10 rounded-full items-center justify-center transition-colors cursor-pointer active:scale-[0.97]",
					title: "Add to Up Next queue",
					"aria-label": "Add to Up Next queue",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ListMusic, { className: "w-4.5 h-4.5" })
				}),
				showPlaylistRemoveId && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: () => onRemoveFromPlaylist(showPlaylistRemoveId, song.videoId),
					style: { color: "var(--ytm-text-muted)" },
					className: "w-10 h-10 rounded-full flex items-center justify-center transition-colors cursor-pointer active:scale-[0.97]",
					title: "Remove from playlist",
					"aria-label": "Remove from playlist",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-4.5 h-4.5" })
				}),
				showQueueControls && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						disabled: idx === 0,
						onClick: () => onMoveQueueItem(idx, "up"),
						style: { color: "var(--ytm-text-muted)" },
						className: "w-9 h-9 rounded-lg flex items-center justify-center disabled:opacity-25 cursor-pointer active:scale-[0.97]",
						title: "Move up",
						"aria-label": "Move track up",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronUp, { className: "w-4 h-4" })
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						disabled: idx === (totalInQueue || 1) - 1,
						onClick: () => onMoveQueueItem(idx, "down"),
						style: { color: "var(--ytm-text-muted)" },
						className: "w-9 h-9 rounded-lg flex items-center justify-center disabled:opacity-25 cursor-pointer active:scale-[0.97]",
						title: "Move down",
						"aria-label": "Move track down",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronDown, { className: "w-4 h-4" })
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						onClick: () => onRemoveFromQueue(song.videoId),
						style: { color: "var(--ytm-text-muted)" },
						className: "w-9 h-9 rounded-lg flex items-center justify-center cursor-pointer active:scale-[0.97]",
						title: "Remove from queue",
						"aria-label": "Remove track from queue",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
					})
				] })
			]
		})
	]
}));
var MemoTrackCard = (0, import_react.memo)(({ song, isCurrent, isRowPlaying, isFav, queueContext, queueLabel, forceSongCatalog = false, variant, onPreCue, onSelect, onToggleFavorite }) => {
	const isCarousel = variant === "carousel";
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		onMouseEnter: () => onPreCue(song),
		onPointerDown: () => onPreCue(song),
		onTouchStart: () => onPreCue(song),
		onClick: () => onSelect(forceSongCatalog ? {
			...song,
			mediaType: "song",
			catalogSource: "youtube_music"
		} : song, queueContext, queueLabel),
		style: {
			backgroundColor: "var(--ytm-surface)",
			borderColor: isCurrent ? "var(--ytm-accent)" : "var(--ytm-border)"
		},
		className: isCarousel ? "group w-[136px] min-w-[136px] max-w-[136px] sm:w-[164px] sm:min-w-[164px] sm:max-w-[164px] shrink-0 rounded-2xl p-2 sm:p-2.5 pb-2.5 sm:pb-3 border transition-transform cursor-pointer flex flex-col justify-between shadow-xs active:scale-[0.97]" : "cv-card-auto group min-w-0 w-full rounded-xl sm:rounded-2xl border p-1.5 sm:p-2.5 pb-2 sm:pb-3 transition-transform cursor-pointer flex flex-col shadow-xs active:scale-[0.97]",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			style: { backgroundColor: "var(--ytm-surface-elevated)" },
			className: `relative w-full aspect-square rounded-lg sm:rounded-xl overflow-hidden ${isCarousel ? "mb-2 shadow-sm" : "mb-1.5 sm:mb-2"} shrink-0`,
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(HighResThumbnail, {
					videoId: song.videoId,
					rawThumbnail: song.thumbnail,
					alt: song.title,
					aspect: "square",
					size: "md",
					loading: "lazy",
					className: "w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: `absolute inset-0 bg-black/40 flex items-center justify-center transition-opacity ${isCurrent ? "opacity-100" : "opacity-0 group-hover:opacity-100"}`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: { backgroundColor: "var(--ytm-accent)" },
						className: `${isCarousel ? "w-9 h-9 sm:w-10 sm:h-10" : "w-8 h-8 sm:w-10 sm:h-10"} rounded-full text-white flex items-center justify-center shadow-lg transform group-hover:scale-105 transition-transform`,
						children: isRowPlaying ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Pause, { className: `${isCarousel ? "w-4.5 h-4.5" : "w-4 h-4 sm:w-4.5 sm:h-4.5"} fill-white` }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: `${isCarousel ? "w-4.5 h-4.5" : "w-4 h-4 sm:w-4.5 sm:h-4.5"} fill-white ml-0.5` })
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: (e) => {
						e.stopPropagation();
						onToggleFavorite(song);
					},
					className: `absolute top-1.5 right-1.5 w-8 h-8 sm:w-9 sm:h-9 rounded-full text-white flex items-center justify-center transition-transform active:scale-[0.95] ${isCarousel ? "bg-black/65 opacity-0 group-hover:opacity-100 hover:scale-110" : "bg-black/60"}`,
					"aria-label": "Like track",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, {
						className: `w-3 h-3 sm:w-3.5 sm:h-3.5 ${isFav ? "fill-current" : ""}`,
						style: { color: isFav ? "var(--ytm-accent)" : "#ffffff" }
					})
				})
			]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "min-w-0 w-full px-1 pb-0.5 flex flex-col justify-start",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				style: { color: isCurrent ? "var(--ytm-accent)" : "var(--ytm-text)" },
				title: song.title,
				className: isCarousel ? "block text-xs sm:text-sm font-bold line-clamp-1 break-words leading-snug" : "block text-[11px] sm:text-xs font-bold line-clamp-1 break-words leading-snug",
				children: song.title
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				style: { color: "var(--ytm-text-muted)" },
				title: song.artist,
				className: isCarousel ? "block text-[11px] line-clamp-2 break-words leading-tight mt-0.5" : "block text-[10px] sm:text-[11px] line-clamp-2 break-words leading-tight mt-0.5",
				children: song.artist
			})]
		})]
	});
});
var MemoListenAgainRow = (0, import_react.memo)(({ tracks, currentTrackId, isPlaying, favoriteIds, queueLabel, onPreCue, onSelect, onToggleFavorite }) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
	className: "-mx-3 px-3 sm:mx-0 sm:px-0 flex items-stretch gap-3 sm:gap-4 overflow-x-auto overflow-y-hidden pb-2 no-scrollbar touch-pan-x",
	children: tracks.map((item) => {
		const isCurrent = currentTrackId === item.videoId;
		return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoTrackCard, {
			song: item,
			isCurrent,
			isRowPlaying: isCurrent && isPlaying,
			isFav: favoriteIds.has(item.videoId),
			queueContext: tracks,
			queueLabel,
			variant: "carousel",
			onPreCue,
			onSelect,
			onToggleFavorite
		}, `listen-again-${item.videoId}`);
	})
}));
var MemoQuickPicksGrid = (0, import_react.memo)(({ tracks, currentTrackId, isPlaying, favoriteIds, queueLabel, isLoadingSkeleton, onPreCue, onSelect, onToggleFavorite }) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
	className: "grid grid-cols-3 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-2 sm:gap-3",
	children: isLoadingSkeleton ? Array.from({ length: 12 }).map((_, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		style: {
			backgroundColor: "var(--ytm-surface)",
			borderColor: "var(--ytm-border)"
		},
		className: "rounded-xl sm:rounded-2xl border p-1.5 sm:p-2.5 animate-pulse flex flex-col",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: { backgroundColor: "var(--ytm-surface-elevated)" },
				className: "w-full aspect-square rounded-lg sm:rounded-xl mb-1.5 sm:mb-2"
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: { backgroundColor: "var(--ytm-surface-elevated)" },
				className: "h-3 w-3/4 rounded mb-1"
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: { backgroundColor: "var(--ytm-surface-elevated)" },
				className: "h-2.5 w-1/2 rounded"
			})
		]
	}, `qp-skel-${idx}`)) : tracks.map((song) => {
		const isCurrent = currentTrackId === song.videoId;
		return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoTrackCard, {
			song,
			isCurrent,
			isRowPlaying: isCurrent && isPlaying,
			isFav: favoriteIds.has(song.videoId),
			queueContext: tracks,
			queueLabel,
			forceSongCatalog: true,
			variant: "grid",
			onPreCue,
			onSelect,
			onToggleFavorite
		}, `quick-pick-grid-${song.videoId}`);
	})
}));
var MemoSongList = (0, import_react.memo)(({ tracks, queueContext, queueLabel, currentTrackId, isPlaying, favoriteIds, showPlaylistRemoveId, showQueueControls, onPreCue, onSelect, onToggleFavorite, onOpenPlaylistModal, onAddToQueue, onRemoveFromPlaylist, onMoveQueueItem, onRemoveFromQueue }) => {
	const resolvedContext = queueContext || tracks;
	const totalInQueue = tracks.length;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(import_jsx_runtime.Fragment, { children: tracks.map((song, idx) => {
		const isCurrent = currentTrackId === song.videoId;
		return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongRow, {
			song,
			idx,
			isCurrent,
			isRowPlaying: isCurrent && isPlaying,
			isFav: favoriteIds.has(song.videoId),
			queueContext: resolvedContext,
			queueLabel,
			showPlaylistRemoveId,
			showQueueControls,
			totalInQueue: showQueueControls ? totalInQueue : void 0,
			onPreCue,
			onSelect,
			onToggleFavorite,
			onOpenPlaylistModal,
			onAddToQueue,
			onRemoveFromPlaylist,
			onMoveQueueItem,
			onRemoveFromQueue
		}, `${queueLabel}-${song.videoId}-${idx}`);
	}) });
});
function computeActivePlaybackQueue(cur, explicitQueue, relatedTracksList, videos, activeResultSection) {
	if (cur && explicitQueue.length > 0 && explicitQueue.some((t) => t.videoId === cur.videoId)) return explicitQueue;
	if (cur && relatedTracksList.length > 0) return [cur, ...relatedTracksList.filter((t) => t.videoId !== cur.videoId)];
	if (cur) {
		if (cur.mediaType === "video" && videos.some((v) => v.videoId === cur.videoId)) return videos;
		if (ALL_DISCOVERY_TRACKS.some((d) => d.videoId === cur.videoId)) return ALL_DISCOVERY_TRACKS;
	}
	if (explicitQueue.length > 0) return explicitQueue;
	if (activeResultSection === "videos" && videos.length > 0) return videos;
	return ALL_DISCOVERY_TRACKS;
}
var DarlingMusicPlayer = (0, import_react.memo)(({ activeTab, recipientName = "Darling", userId = "guest", currentTheme = "default" }) => {
	const [slotElement, setSlotElement] = (0, import_react.useState)(null);
	const [isFullSearchOpen, setIsFullSearchOpen] = (0, import_react.useState)(false);
	const [searchQuery, setSearchQuery] = (0, import_react.useState)(() => loadUserLastSearch(userId)?.query || "");
	const [tracks, setTracks] = (0, import_react.useState)(() => loadUserLastSearch(userId)?.results || []);
	const [videoTracks, setVideoTracks] = (0, import_react.useState)(() => loadUserLastSearch(userId)?.videoResults || []);
	const [activeResultSection, setActiveResultSection] = (0, import_react.useState)("songs");
	const [recentSearches, setRecentSearches] = (0, import_react.useState)(() => loadUserRecentSearches(userId));
	const [favoriteIds, setFavoriteIds] = (0, import_react.useState)(() => loadUserFavorites(userId));
	const [favoriteTracks, setFavoriteTracks] = (0, import_react.useState)(() => loadUserFavoriteTracks(userId));
	const handleToggleFavorite = (0, import_react.useCallback)((track) => {
		triggerHaptic(20);
		const canonical = resolveCanonicalTrack(track);
		setFavoriteIds((prev) => {
			const next = new Set(prev);
			const isRemoving = next.has(canonical.videoId);
			if (isRemoving) {
				next.delete(canonical.videoId);
				setStatusNotice(`Removed "${canonical.title}" from favorites`);
			} else {
				next.add(canonical.videoId);
				setStatusNotice(`Added "${canonical.title}" to favorites ❤️`);
			}
			saveUserFavorites(userId, next);
			setFavoriteTracks((prevTracks) => {
				const filtered = prevTracks.filter((t) => t.videoId !== canonical.videoId);
				const nextTracks = isRemoving ? filtered : [canonical, ...filtered];
				saveUserFavoriteTracks(userId, nextTracks);
				return nextTracks;
			});
			return next;
		});
	}, [userId]);
	const [currentTrack, setCurrentTrack] = (0, import_react.useState)(() => {
		const saved = loadUserLastPlayedTrack(userId);
		return saved ? resolveCanonicalTrack(saved) : null;
	});
	const [recentPlayedTracks, setRecentPlayedTracks] = (0, import_react.useState)(() => loadUserRecentPlayedTracks(userId).map((t) => resolveCanonicalTrack(t)));
	const [isSearching, setIsSearching] = (0, import_react.useState)(false);
	const [isSearchingVideos, setIsSearchingVideos] = (0, import_react.useState)(false);
	const [searchError, setSearchError] = (0, import_react.useState)(null);
	const [isListExpanded, setIsListExpanded] = (0, import_react.useState)(false);
	const [isSearchFocused, setIsSearchFocused] = (0, import_react.useState)(false);
	const [searchSuggestions, setSearchSuggestions] = (0, import_react.useState)([]);
	const searchInputRef = (0, import_react.useRef)(null);
	const searchContainerRef = (0, import_react.useRef)(null);
	const suggestAbortRef = (0, import_react.useRef)(null);
	const [isPlaying, setIsPlaying] = (0, import_react.useState)(false);
	const [isBuffering, setIsBuffering] = (0, import_react.useState)(false);
	const [volume, setVolume] = (0, import_react.useState)(90);
	const [isMuted, setIsMuted] = (0, import_react.useState)(false);
	const [showVideoViewport, setShowVideoViewport] = (0, import_react.useState)(false);
	const [statusNotice, setStatusNotice] = (0, import_react.useState)(null);
	const [isMiniExpanded, setIsMiniExpanded] = (0, import_react.useState)(false);
	const [isMiniPlayerDismissed, setIsMiniPlayerDismissed] = (0, import_react.useState)(false);
	const [nowPlayingDragY, setNowPlayingDragY] = (0, import_react.useState)(0);
	const [isNowPlayingDragging, setIsNowPlayingDragging] = (0, import_react.useState)(false);
	const [miniDragY, setMiniDragY] = (0, import_react.useState)(0);
	const [isMiniDragging, setIsMiniDragging] = (0, import_react.useState)(false);
	const nowPlayingSwipeRef = (0, import_react.useRef)({
		active: false,
		startX: 0,
		startY: 0,
		lastY: 0,
		startT: 0,
		lastT: 0,
		vy: 0
	});
	const miniSwipeRef = (0, import_react.useRef)({
		active: false,
		startX: 0,
		startY: 0,
		lastY: 0,
		startT: 0,
		lastT: 0,
		vy: 0,
		moved: false
	});
	const miniSwipeSuppressClickUntilRef = (0, import_react.useRef)(0);
	const [repeatMode, setRepeatMode] = (0, import_react.useState)(() => {
		if (typeof window === "undefined") return "off";
		try {
			const saved = window.localStorage.getItem(`kashish_music_repeat_mode_v1_${userId || "guest"}`) ?? window.localStorage.getItem("kashish_music_repeat_mode_v1");
			if (saved === "off" || saved === "one" || saved === "all") return saved;
		} catch {}
		return "off";
	});
	const [isShuffle, setIsShuffle] = (0, import_react.useState)(false);
	const [sleepTimerMinutes, setSleepTimerMinutes] = (0, import_react.useState)(null);
	const [sleepRemainingSec, setSleepRemainingSec] = (0, import_react.useState)(null);
	const [isSleepMenuOpen, setIsSleepMenuOpen] = (0, import_react.useState)(false);
	const [isEqMenuOpen, setIsEqMenuOpen] = (0, import_react.useState)(false);
	const loadSavedEqSettings = (0, import_react.useCallback)((uid) => {
		const fallback = {
			preset: "Flat",
			bands: { ...EQ_PRESETS["Flat"] }
		};
		if (typeof window === "undefined") return fallback;
		try {
			const raw = window.localStorage.getItem(`kashish_music_eq_v3_${uid || "guest"}`) ?? window.localStorage.getItem("kashish_music_eq_v3_active");
			if (raw) {
				const parsed = JSON.parse(raw);
				if (parsed?.bands && typeof parsed.bands.bass === "number" && typeof parsed.bands.mid === "number" && typeof parsed.bands.treble === "number") {
					const bands = {
						bass: Math.max(-12, Math.min(12, Math.round(parsed.bands.bass))),
						mid: Math.max(-12, Math.min(12, Math.round(parsed.bands.mid))),
						treble: Math.max(-12, Math.min(12, Math.round(parsed.bands.treble)))
					};
					return {
						preset: bands.bass === 0 && bands.mid === 0 && bands.treble === 0 ? "Flat" : typeof parsed.preset === "string" && parsed.preset.trim() ? parsed.preset.trim() : "Custom",
						bands
					};
				}
			}
		} catch {}
		return fallback;
	}, []);
	const [activeEqPreset, setActiveEqPreset] = (0, import_react.useState)(() => loadSavedEqSettings(userId).preset);
	const [eqBands, setEqBands] = (0, import_react.useState)(() => loadSavedEqSettings(userId).bands);
	const activeEqPresetRef = (0, import_react.useRef)(activeEqPreset);
	const eqBandsRef = (0, import_react.useRef)(eqBands);
	const [isHighQuality, setIsHighQuality] = (0, import_react.useState)(() => {
		if (typeof window === "undefined") return false;
		try {
			return window.localStorage.getItem(`kashish_music_quality_hq_v1_${userId || "guest"}`) === "1";
		} catch {
			return false;
		}
	});
	const isHighQualityRef = (0, import_react.useRef)(isHighQuality);
	const [isLibraryQueueOpen, setIsLibraryQueueOpen] = (0, import_react.useState)(false);
	const [libraryTab, setLibraryTab] = (0, import_react.useState)("queue");
	const [customQueue, setCustomQueue] = (0, import_react.useState)([]);
	const customQueueRef = (0, import_react.useRef)([]);
	const [activeQueueLabel, setActiveQueueLabel] = (0, import_react.useState)("RELATED");
	const activeQueueLabelRef = (0, import_react.useRef)("RELATED");
	const relatedTracksRef = (0, import_react.useRef)([]);
	const relatedMoodFilterRef = (0, import_react.useRef)("context");
	const trackListenStartPerfRef = (0, import_react.useRef)(null);
	const playbackWatchdogTimerRef = (0, import_react.useRef)(null);
	const preFadeVolumeRef = (0, import_react.useRef)(90);
	const isSleepFadingRef = (0, import_react.useRef)(false);
	const handleToggleRepeat = () => {
		triggerHaptic(15);
		setRepeatMode((prev) => {
			const next = prev === "off" ? "all" : prev === "all" ? "one" : "off";
			if (typeof window !== "undefined") try {
				window.localStorage.setItem(`kashish_music_repeat_mode_v1_${userId || "guest"}`, next);
				window.localStorage.setItem("kashish_music_repeat_mode_v1", next);
			} catch {}
			return next;
		});
	};
	const handleToggleShuffle = () => {
		triggerHaptic(15);
		setIsShuffle((prev) => !prev);
	};
	const videoContainerRef = (0, import_react.useRef)(null);
	const [isVideoFullscreen, setIsVideoFullscreen] = (0, import_react.useState)(false);
	const [showVideoControls, setShowVideoControls] = (0, import_react.useState)(true);
	const [isVideoQualityOpen, setIsVideoQualityOpen] = (0, import_react.useState)(false);
	const [selectedQuality, setSelectedQuality] = (0, import_react.useState)("Auto (HD)");
	const videoControlsTimerRef = (0, import_react.useRef)(null);
	const resetVideoControlsTimer = (0, import_react.useCallback)(() => {
		setShowVideoControls(true);
		if (videoControlsTimerRef.current) window.clearTimeout(videoControlsTimerRef.current);
		videoControlsTimerRef.current = window.setTimeout(() => {
			setShowVideoControls((prev) => {
				if (!userWantPlayingRef.current) return true;
				return false;
			});
		}, 4500);
	}, []);
	const handleToggleFullscreen = (0, import_react.useCallback)(() => {
		triggerHaptic(15);
		const container = videoContainerRef.current;
		if (!container) return;
		if (!document.fullscreenElement && !document.webkitFullscreenElement) {
			if (container.requestFullscreen) container.requestFullscreen().then(() => {
				setIsVideoFullscreen(true);
			}).catch(() => {
				setIsVideoFullscreen((prev) => !prev);
			});
			else if (container.webkitRequestFullscreen) try {
				container.webkitRequestFullscreen();
				setIsVideoFullscreen(true);
			} catch {
				setIsVideoFullscreen((prev) => !prev);
			}
			else setIsVideoFullscreen((prev) => !prev);
		} else {
			if (document.exitFullscreen) document.exitFullscreen().catch(() => {});
			else if (document.webkitExitFullscreen) document.webkitExitFullscreen();
			setIsVideoFullscreen(false);
		}
	}, []);
	(0, import_react.useEffect)(() => {
		const handleFullscreenChange = () => {
			setIsVideoFullscreen(Boolean(document.fullscreenElement || document.webkitFullscreenElement));
		};
		document.addEventListener("fullscreenchange", handleFullscreenChange);
		document.addEventListener("webkitfullscreenchange", handleFullscreenChange);
		return () => {
			document.removeEventListener("fullscreenchange", handleFullscreenChange);
			document.removeEventListener("webkitfullscreenchange", handleFullscreenChange);
			if (videoControlsTimerRef.current) window.clearTimeout(videoControlsTimerRef.current);
		};
	}, []);
	const playbackBackendRef = (0, import_react.useRef)("yt");
	const loadedNativeVideoIdRef = (0, import_react.useRef)(null);
	const loadedExoVideoIdRef = (0, import_react.useRef)(null);
	const exoMetricsRef = (0, import_react.useRef)({
		videoId: "",
		currentTime: 0,
		duration: 0,
		state: "idle"
	});
	const playerRef = (0, import_react.useRef)(null);
	const isPlayerReadyRef = (0, import_react.useRef)(false);
	const isInitializingPlayerRef = (0, import_react.useRef)(false);
	const loadedVideoIdInPlayerRef = (0, import_react.useRef)(null);
	const userWantPlayingRef = (0, import_react.useRef)(false);
	const volumeRef = (0, import_react.useRef)(volume);
	const isMutedRef = (0, import_react.useRef)(isMuted);
	const showVideoViewportRef = (0, import_react.useRef)(showVideoViewport);
	const pendingTrackRef = (0, import_react.useRef)(null);
	const currentTrackRef = (0, import_react.useRef)(currentTrack);
	const tracksRef = (0, import_react.useRef)(tracks);
	const videoTracksRef = (0, import_react.useRef)(videoTracks);
	const activeResultSectionRef = (0, import_react.useRef)(activeResultSection);
	const userIdRef = (0, import_react.useRef)(userId);
	const triedEmbedIdsRef = (0, import_react.useRef)(/* @__PURE__ */ new Set());
	const searchAbortRef = (0, import_react.useRef)(null);
	const activeSearchQueryRef = (0, import_react.useRef)("");
	(0, import_react.useRef)(null);
	const hasCompletedNetworkSearchRef = (0, import_react.useRef)(false);
	const tapTimestampRef = (0, import_react.useRef)(null);
	const tapToReadyRecordedRef = (0, import_react.useRef)(null);
	const firstAudioReachedRef = (0, import_react.useRef)(false);
	const activeTelemetryEntryRef = (0, import_react.useRef)(null);
	const lastPlayInitiatedAtRef = (0, import_react.useRef)(0);
	const nativeNotifiedPlayingKeyRef = (0, import_react.useRef)(null);
	(0, import_react.useEffect)(() => {
		currentTrackRef.current = currentTrack;
	}, [currentTrack]);
	(0, import_react.useEffect)(() => {
		tracksRef.current = tracks;
	}, [tracks]);
	(0, import_react.useEffect)(() => {
		videoTracksRef.current = videoTracks;
	}, [videoTracks]);
	(0, import_react.useEffect)(() => {
		customQueueRef.current = customQueue;
	}, [customQueue]);
	(0, import_react.useEffect)(() => {
		activeQueueLabelRef.current = activeQueueLabel;
	}, [activeQueueLabel]);
	(0, import_react.useEffect)(() => {
		isHighQualityRef.current = isHighQuality;
	}, [isHighQuality]);
	(0, import_react.useEffect)(() => {
		const effectivePreset = eqBands.bass === 0 && eqBands.mid === 0 && eqBands.treble === 0 ? "Flat" : activeEqPreset;
		activeEqPresetRef.current = effectivePreset;
		eqBandsRef.current = eqBands;
		applyEqualizerToWebAudio(eqBands, effectivePreset);
		if (playerRef.current && isPlayerReadyRef.current && !isMutedRef.current) try {
			const eqMult = computeEqLoudnessMultiplier(eqBands);
			const scaledVol = Math.max(0, Math.min(100, Math.round(volumeRef.current * eqMult)));
			playerRef.current.setVolume(scaledVol);
		} catch {}
		if (typeof window !== "undefined") try {
			const serialized = JSON.stringify({
				preset: effectivePreset,
				bands: eqBands
			});
			window.localStorage.setItem(`kashish_music_eq_v3_${userIdRef.current || "guest"}`, serialized);
			window.localStorage.setItem("kashish_music_eq_v3_active", serialized);
		} catch {}
	}, [eqBands, activeEqPreset]);
	const switchActiveTrackToWebAudioEqRef = (0, import_react.useRef)(() => {});
	const handleSelectEqPreset = (0, import_react.useCallback)((presetName) => {
		triggerHaptic(15);
		const presetBands = EQ_PRESETS[presetName] || EQ_PRESETS.Flat;
		const isFlatPreset = presetName === "Flat" || presetBands.bass === 0 && presetBands.mid === 0 && presetBands.treble === 0;
		const resolvedPreset = isFlatPreset ? "Flat" : presetName;
		activeEqPresetRef.current = resolvedPreset;
		eqBandsRef.current = { ...presetBands };
		setActiveEqPreset(resolvedPreset);
		setEqBands({ ...presetBands });
		if (!isFlatPreset) switchActiveTrackToWebAudioEqRef.current();
		showNativeToast(`Equalizer: ${resolvedPreset} active 🎚️`);
	}, []);
	const handleEqBandChange = (0, import_react.useCallback)((band, dbValue) => {
		const clamped = Math.max(-12, Math.min(12, Math.round(dbValue)));
		const prev = eqBandsRef.current;
		if (prev[band] === clamped) return;
		const next = {
			...prev,
			[band]: clamped
		};
		const isAllZero = next.bass === 0 && next.mid === 0 && next.treble === 0;
		const nextPreset = isAllZero ? "Flat" : "Custom";
		eqBandsRef.current = next;
		activeEqPresetRef.current = nextPreset;
		setEqBands(next);
		setActiveEqPreset(nextPreset);
		if (!isAllZero) switchActiveTrackToWebAudioEqRef.current();
	}, []);
	const handleToggleHighQuality = (0, import_react.useCallback)(() => {
		triggerHaptic(15);
		setIsHighQuality((prev) => {
			const next = !prev;
			isHighQualityRef.current = next;
			if (typeof window !== "undefined") try {
				window.localStorage.setItem(`kashish_music_quality_hq_v1_${userIdRef.current || "guest"}`, next ? "1" : "0");
			} catch {}
			if (playerRef.current && isPlayerReadyRef.current) try {
				const targetQuality = next ? "hd720" : showVideoViewportRef.current ? "medium" : "small";
				playerRef.current.setPlaybackQuality?.(targetQuality);
				playerRef.current.setPlaybackQualityRange?.(targetQuality, next ? "hd1080" : targetQuality);
			} catch {}
			setStatusNotice(next ? "High Quality enabled ✨" : "Data Saver / Standard Quality active");
			return next;
		});
	}, []);
	(0, import_react.useEffect)(() => {
		for (const t of tracks) if (t.thumbnail) {
			const img = new Image();
			img.src = normalizeSquareThumbnail(t.thumbnail, t.videoId);
		}
		for (const v of videoTracks) if (v.videoId) {
			const img = new Image();
			img.src = `https://i.ytimg.com/vi/${v.videoId}/mqdefault.jpg`;
		}
	}, [tracks, videoTracks]);
	const preloadedNativeIdsRef = (0, import_react.useRef)(/* @__PURE__ */ new Map());
	const handlePreCueTrack = (0, import_react.useCallback)((track) => {
		if (!track?.videoId) return;
		const canonical = resolveCanonicalTrack(track);
		const playableId = getKnownPlayableVideoId(canonical.videoId);
		const now = Date.now();
		const lastWarmedAt = preloadedNativeIdsRef.current.get(playableId) || 0;
		if (typeof window !== "undefined" && typeof window.AndroidApp?.nativePreloadTrack === "function" && now - lastWarmedAt > 12e5) {
			preloadedNativeIdsRef.current.set(playableId, now);
			try {
				window.AndroidApp.nativePreloadTrack(playableId);
			} catch {}
		}
		const fastThumb = normalizeSquareThumbnail(canonical.thumbnail, canonical.videoId);
		if (fastThumb) {
			const img = new Image();
			img.referrerPolicy = "no-referrer";
			img.src = fastThumb;
		}
	}, []);
	(0, import_react.useEffect)(() => {
		activeResultSectionRef.current = activeResultSection;
	}, [activeResultSection]);
	(0, import_react.useEffect)(() => {
		volumeRef.current = volume;
	}, [volume]);
	(0, import_react.useEffect)(() => {
		isMutedRef.current = isMuted;
	}, [isMuted]);
	(0, import_react.useEffect)(() => {
		showVideoViewportRef.current = showVideoViewport;
	}, [showVideoViewport]);
	(0, import_react.useEffect)(() => {
		if (userIdRef.current === userId) return;
		userIdRef.current = userId;
		userWantPlayingRef.current = false;
		setIsPlaying(false);
		setIsBuffering(false);
		const nativeAudio = getTopLevelNativeAudioElement();
		if (nativeAudio) try {
			nativeAudio.pause();
			nativeAudio.removeAttribute("src");
			loadedNativeVideoIdRef.current = null;
		} catch {}
		if (hasNativeExoPlayer()) try {
			window.AndroidApp?.nativeStopTrack?.();
			loadedExoVideoIdRef.current = null;
			exoMetricsRef.current = {
				videoId: "",
				currentTime: 0,
				duration: 0,
				state: "idle"
			};
		} catch {}
		if (playerRef.current && isPlayerReadyRef.current) try {
			playerRef.current.stopVideo?.();
			loadedVideoIdInPlayerRef.current = null;
		} catch {}
		const savedPlayed = loadUserLastPlayedTrack(userId);
		const savedSearch = loadUserLastSearch(userId);
		const savedRecent = loadUserRecentSearches(userId);
		const savedRecentPlayed = loadUserRecentPlayedTracks(userId).map((t) => resolveCanonicalTrack(t));
		const canonicalPlayed = savedPlayed ? resolveCanonicalTrack(savedPlayed) : null;
		currentTrackRef.current = canonicalPlayed;
		setCurrentTrack(canonicalPlayed);
		setSearchQuery(savedSearch?.query || "");
		setTracks(savedSearch?.results || []);
		setVideoTracks(savedSearch?.videoResults || []);
		setRecentSearches(savedRecent);
		setRecentPlayedTracks(savedRecentPlayed);
		setFavoriteIds(loadUserFavorites(userId));
		setFavoriteTracks(loadUserFavoriteTracks(userId));
		setSearchError(null);
		setStatusNotice(null);
		if (typeof window !== "undefined") try {
			const savedRepeat = window.localStorage.getItem(`kashish_music_repeat_mode_v1_${userId || "guest"}`) ?? window.localStorage.getItem("kashish_music_repeat_mode_v1");
			if (savedRepeat === "off" || savedRepeat === "one" || savedRepeat === "all") setRepeatMode(savedRepeat);
			else setRepeatMode("off");
		} catch {
			setRepeatMode("off");
		}
		const savedEq = loadSavedEqSettings(userId);
		activeEqPresetRef.current = savedEq.preset;
		eqBandsRef.current = savedEq.bands;
		setActiveEqPreset(savedEq.preset);
		setEqBands(savedEq.bands);
	}, [loadSavedEqSettings, userId]);
	(0, import_react.useEffect)(() => {
		if (activeTab !== "melodies") {
			setSlotElement(null);
			return;
		}
		const findSlot = () => {
			const el = document.getElementById("darling-player-slot");
			if (el) {
				setSlotElement(el);
				return true;
			}
			return false;
		};
		if (!findSlot()) {
			const raf = window.requestAnimationFrame(() => {
				findSlot();
			});
			return () => window.cancelAnimationFrame(raf);
		}
	}, [activeTab]);
	const getPlaybackMetrics = (0, import_react.useCallback)(() => {
		if (playbackBackendRef.current === "exo") {
			const m = exoMetricsRef.current;
			return {
				currentTime: Number.isFinite(m.currentTime) ? m.currentTime : 0,
				duration: Number.isFinite(m.duration) && m.duration > 0 ? m.duration : currentTrackRef.current?.durationSeconds || 0
			};
		}
		if (playbackBackendRef.current === "native") {
			const nativeAudio = getTopLevelNativeAudioElement();
			if (nativeAudio && loadedNativeVideoIdRef.current) return {
				currentTime: Number.isFinite(nativeAudio.currentTime) ? nativeAudio.currentTime : 0,
				duration: Number.isFinite(nativeAudio.duration) && nativeAudio.duration > 0 ? nativeAudio.duration : currentTrackRef.current?.durationSeconds || 0
			};
		}
		const p = playerRef.current;
		if (p && isPlayerReadyRef.current && typeof p.getCurrentTime === "function") try {
			return {
				currentTime: p.getCurrentTime() || 0,
				duration: p.getDuration() || currentTrackRef.current?.durationSeconds || 0
			};
		} catch {}
		return {
			currentTime: 0,
			duration: currentTrackRef.current?.durationSeconds || 0
		};
	}, []);
	const handleSeekTo = (0, import_react.useCallback)((seconds) => {
		const safeSec = Math.max(0, seconds);
		let effectiveDur = currentTrackRef.current?.durationSeconds || 0;
		if (playbackBackendRef.current === "exo") try {
			window.AndroidApp?.nativeSeekTrack?.(safeSec);
			exoMetricsRef.current.currentTime = safeSec;
			if (exoMetricsRef.current.duration > 0) effectiveDur = exoMetricsRef.current.duration;
			if (effectiveDur > 0) updateMediaSessionPosition(safeSec, effectiveDur);
		} catch {}
		else if (playbackBackendRef.current === "native") {
			const nativeAudio = getTopLevelNativeAudioElement();
			if (nativeAudio && loadedNativeVideoIdRef.current) try {
				nativeAudio.currentTime = safeSec;
				if (Number.isFinite(nativeAudio.duration) && nativeAudio.duration > 0) effectiveDur = nativeAudio.duration;
				if (effectiveDur > 0) updateMediaSessionPosition(safeSec, effectiveDur);
			} catch {}
		} else {
			const p = playerRef.current;
			if (p && isPlayerReadyRef.current && typeof p.seekTo === "function") try {
				p.seekTo(safeSec, true);
				const dur = typeof p.getDuration === "function" ? p.getDuration() : 0;
				if (dur > 0) effectiveDur = dur;
				if (effectiveDur > 0) updateMediaSessionPosition(safeSec, effectiveDur);
			} catch {}
		}
		if (!userWantPlayingRef.current) {
			const track = currentTrackRef.current;
			if (track) try {
				const thumbUrl = normalizeSquareThumbnail(track.thumbnail, track.videoId);
				window.AndroidApp?.updateMusicNotificationWithPosition?.(track.title, track.artist, thumbUrl, false, Math.max(0, Math.floor(safeSec)), Math.max(0, Math.floor(effectiveDur)));
				window.AndroidApp?.abandonAudioFocus?.();
			} catch {}
		}
	}, []);
	const bindMediaSessionHandlersRef = (0, import_react.useRef)(() => {});
	const applyMediaMetadata = (0, import_react.useCallback)((track, playing) => {
		if (!track) {
			nativeNotifiedPlayingKeyRef.current = null;
			try {
				if (typeof navigator !== "undefined" && "mediaSession" in navigator) {
					navigator.mediaSession.metadata = null;
					navigator.mediaSession.playbackState = "none";
				}
				window.AndroidApp?.dismissMusicNotification?.();
				window.AndroidApp?.abandonAudioFocus?.();
			} catch {}
			return;
		}
		const toAbsolute = (url) => {
			try {
				if (typeof window !== "undefined" && !url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("data:")) return new URL(url, window.location.href).href;
			} catch {}
			return url;
		};
		const hasNativeAndroidBridge = typeof window !== "undefined" && Boolean(window.AndroidApp);
		const nativeHttpThumb = toAbsolute(thumbnailResolvedUrlCache.get(`lg:${track.videoId}`) || thumbnailResolvedUrlCache.get(`md:${track.videoId}`) || normalizeSquareThumbnail(track.thumbnail, track.videoId));
		const artworkList = buildMediaArtworkList(track.thumbnail, track.videoId);
		const { currentTime, duration } = getPlaybackMetrics();
		const effectiveDur = duration > 0 ? duration : track.durationSeconds && track.durationSeconds > 0 ? track.durationSeconds : 215;
		if (!hasNativeAndroidBridge && !squareArtworkDataCache.has(track.videoId)) ensureSquareArtworkForTrack(track.videoId, track.thumbnail, () => {
			if (currentTrackRef.current?.videoId === track.videoId) try {
				if (typeof navigator !== "undefined" && "mediaSession" in navigator && typeof window.MediaMetadata !== "undefined") navigator.mediaSession.metadata = new window.MediaMetadata({
					title: track.title,
					artist: track.artist,
					album: track.album || `Kashish's World · Melodies for ${recipientName}`,
					artwork: buildMediaArtworkList(track.thumbnail, track.videoId)
				});
			} catch {}
		});
		if (typeof navigator !== "undefined" && "mediaSession" in navigator && typeof window !== "undefined" && typeof window.MediaMetadata !== "undefined") try {
			bindMediaSessionHandlersRef.current();
			navigator.mediaSession.metadata = new window.MediaMetadata({
				title: track.title,
				artist: track.artist,
				album: track.album || `Kashish's World · Melodies for ${recipientName}`,
				artwork: artworkList
			});
			navigator.mediaSession.playbackState = playing ? "playing" : "paused";
			updateMediaSessionPosition(currentTime, effectiveDur);
		} catch {}
		try {
			if (!playing) {
				nativeNotifiedPlayingKeyRef.current = null;
				if (typeof window.AndroidApp?.updateMusicNotificationWithPosition === "function") window.AndroidApp.updateMusicNotificationWithPosition(track.title, track.artist, nativeHttpThumb, false, Math.max(0, Math.floor(currentTime || 0)), Math.max(1, Math.floor(effectiveDur)));
				else window.AndroidApp?.updateMusicNotification?.(track.title, track.artist, nativeHttpThumb, false);
				window.AndroidApp?.abandonAudioFocus?.();
			} else {
				nativeNotifiedPlayingKeyRef.current = track.videoId;
				if (typeof window.AndroidApp?.updateMusicNotificationWithPosition === "function") window.AndroidApp.updateMusicNotificationWithPosition(track.title, track.artist, nativeHttpThumb, true, Math.max(0, Math.floor(currentTime || 0)), Math.max(1, Math.floor(effectiveDur)));
				else window.AndroidApp?.updateMusicNotification?.(track.title, track.artist, nativeHttpThumb, true);
			}
		} catch {}
	}, [getPlaybackMetrics, recipientName]);
	(0, import_react.useEffect)(() => {
		applyMediaMetadata(currentTrack, isPlaying);
	}, [
		currentTrack,
		isPlaying,
		applyMediaMetadata
	]);
	(0, import_react.useEffect)(() => {
		if (typeof window === "undefined") return;
		const handleBgTransition = (e) => {
			const isBg = Boolean(e?.detail?.backgrounded);
			const p = playerRef.current;
			if (!p || !isPlayerReadyRef.current) return;
			try {
				if (isBg) {
					p.setPlaybackQuality?.("small");
					p.setPlaybackQualityRange?.("small", "small");
				} else {
					const restoredQuality = isHighQualityRef.current ? "hd720" : showVideoViewportRef.current ? "default" : "small";
					p.setPlaybackQuality?.(restoredQuality);
					p.setPlaybackQualityRange?.(restoredQuality, isHighQualityRef.current ? "hd1080" : restoredQuality);
				}
			} catch {}
		};
		window.addEventListener("kashish-app-background-state", handleBgTransition);
		return () => {
			window.removeEventListener("kashish-app-background-state", handleBgTransition);
		};
	}, []);
	(0, import_react.useEffect)(() => {
		if (!isPlaying || !currentTrack) return;
		let lastKnownDur = 0;
		const syncTick = () => {
			const tr = currentTrackRef.current;
			if (!tr || !userWantPlayingRef.current) return;
			const { currentTime, duration } = getPlaybackMetrics();
			updateMediaSessionPosition(currentTime, duration > 0 ? duration : tr.durationSeconds && tr.durationSeconds > 0 ? tr.durationSeconds : 215);
			if (duration > 0 && lastKnownDur === 0) {
				lastKnownDur = duration;
				applyMediaMetadata(tr, true);
			}
		};
		const timerId = window.setInterval(syncTick, 3e3);
		return () => window.clearInterval(timerId);
	}, [
		isPlaying,
		currentTrack,
		getPlaybackMetrics,
		applyMediaMetadata
	]);
	const pausePlayback = (0, import_react.useCallback)(() => {
		userWantPlayingRef.current = false;
		nativeNotifiedPlayingKeyRef.current = null;
		setIsPlaying(false);
		setIsBuffering(false);
		if (hasNativeExoPlayer()) try {
			window.AndroidApp?.nativePauseTrack?.();
		} catch {}
		const nativeAudio = getTopLevelNativeAudioElement();
		if (nativeAudio && !nativeAudio.paused) try {
			nativeAudio.pause();
		} catch {}
		const carrier = getTopLevelAudioCarrier();
		if (carrier && !carrier.paused) try {
			carrier.pause();
		} catch {}
		if (playerRef.current && isPlayerReadyRef.current) try {
			playerRef.current.pauseVideo?.();
		} catch {}
		try {
			window.AndroidApp?.abandonAudioFocus?.();
		} catch {}
		if (currentTrackRef.current) applyMediaMetadata(currentTrackRef.current, false);
	}, [applyMediaMetadata]);
	const stopPlaybackAndDismissMiniPlayer = (0, import_react.useCallback)(() => {
		pausePlayback();
		if (hasNativeExoPlayer()) try {
			window.AndroidApp?.nativeStopTrack?.();
		} catch {}
		const nativeAudio = getTopLevelNativeAudioElement();
		if (nativeAudio) try {
			nativeAudio.pause();
			nativeAudio.removeAttribute("src");
			nativeAudio.load();
		} catch {}
		if (playerRef.current && isPlayerReadyRef.current) try {
			playerRef.current.stopVideo?.();
		} catch {}
		if (typeof navigator !== "undefined" && "mediaSession" in navigator) try {
			navigator.mediaSession.playbackState = "none";
		} catch {}
		setIsNowPlayingOpen(false);
		setIsMiniPlayerDismissed(true);
		setMiniDragY(0);
		setIsMiniDragging(false);
		triggerHaptic(18);
	}, [pausePlayback]);
	(0, import_react.useEffect)(() => {
		const onExternalPauseRequest = () => {
			pausePlayback();
		};
		window.addEventListener("kashish-pause-darling-player", onExternalPauseRequest);
		return () => {
			window.removeEventListener("kashish-pause-darling-player", onExternalPauseRequest);
		};
	}, [pausePlayback]);
	const ensureYouTubePlayer = (0, import_react.useCallback)(() => {
		if (playerRef.current || isInitializingPlayerRef.current || typeof window === "undefined") return;
		const createPlayerInstance = () => {
			if (playerRef.current || isInitializingPlayerRef.current || !window.YT || !window.YT.Player) return;
			const wrapperEl = document.getElementById("kashish-yt-iframe-wrapper");
			if (!wrapperEl) return;
			let hostEl = document.getElementById("kashish-yt-iframe-target");
			if (!hostEl) {
				hostEl = document.createElement("div");
				hostEl.id = "kashish-yt-iframe-target";
				hostEl.className = "w-full h-full";
				wrapperEl.appendChild(hostEl);
			}
			isInitializingPlayerRef.current = true;
			const shouldAutoplayInitial = Boolean(pendingTrackRef.current && userWantPlayingRef.current);
			const initialVideoId = pendingTrackRef.current?.videoId || currentTrackRef.current?.videoId || tracksRef.current[0]?.videoId || "Umqb9KENgmk";
			const playerVars = {
				autoplay: shouldAutoplayInitial ? 1 : 0,
				controls: 0,
				playsinline: 1,
				rel: 0,
				modestbranding: 1,
				fs: 0,
				iv_load_policy: 3,
				disablekb: 1,
				enablejsapi: 1
			};
			if (typeof window !== "undefined" && window.location.origin.startsWith("http")) playerVars.origin = window.location.origin;
			const playerConfig = {
				height: "200",
				width: "200",
				videoId: initialVideoId,
				playerVars,
				events: {
					onReady: (event) => {
						isPlayerReadyRef.current = true;
						isInitializingPlayerRef.current = false;
						const store = ensureMetricsStore();
						if (store && store.playerPrewarmedAtMs === null) store.playerPrewarmedAtMs = Math.round(performance.now());
						try {
							const iframeEl = event?.target?.getIframe?.();
							if (iframeEl) {
								iframeEl.style.width = "100%";
								iframeEl.style.height = "100%";
								iframeEl.setAttribute("allow", "autoplay; encrypted-media; picture-in-picture");
							}
						} catch {}
						try {
							const eqMult = computeEqLoudnessMultiplier(eqBandsRef.current);
							const initialVol = Math.max(0, Math.min(100, Math.round(volumeRef.current * eqMult)));
							event.target.setVolume(initialVol);
							if (isMutedRef.current) event.target.mute();
							const targetQuality = isHighQualityRef.current ? "hd720" : showVideoViewportRef.current ? "default" : "small";
							if (pendingTrackRef.current && userWantPlayingRef.current) {
								const trackToPlay = pendingTrackRef.current;
								pendingTrackRef.current = null;
								if (tapTimestampRef.current !== null && tapToReadyRecordedRef.current === null) {
									const readyDelta = Math.round(performance.now() - tapTimestampRef.current);
									tapToReadyRecordedRef.current = readyDelta;
									if (activeTelemetryEntryRef.current) activeTelemetryEntryRef.current.tapToPlayerReadyMs = readyDelta;
								}
								const playableId = getKnownPlayableVideoId(trackToPlay.videoId);
								loadedVideoIdInPlayerRef.current = playableId;
								event.target.loadVideoById({
									videoId: playableId,
									suggestedQuality: targetQuality
								});
								event.target.playVideo();
							} else if (currentTrackRef.current && !userWantPlayingRef.current) {
								const playableId = getKnownPlayableVideoId(currentTrackRef.current.videoId);
								loadedVideoIdInPlayerRef.current = playableId;
								event.target.cueVideoById({
									videoId: playableId,
									suggestedQuality: "small"
								});
							} else if (!userWantPlayingRef.current) {
								loadedVideoIdInPlayerRef.current = initialVideoId;
								event.target.cueVideoById({
									videoId: initialVideoId,
									suggestedQuality: "small"
								});
							}
						} catch {}
					},
					onStateChange: (event) => {
						const state = event.data;
						if (state === 1) {
							if (playbackWatchdogTimerRef.current) {
								window.clearTimeout(playbackWatchdogTimerRef.current);
								playbackWatchdogTimerRef.current = null;
							}
							if (!firstAudioReachedRef.current) {
								firstAudioReachedRef.current = true;
								if (tapTimestampRef.current !== null) {
									const firstAudioMs = Math.round(performance.now() - tapTimestampRef.current);
									if (activeTelemetryEntryRef.current) activeTelemetryEntryRef.current.tapToFirstAudioMs = firstAudioMs;
								}
							}
							try {
								const targetQuality = typeof window !== "undefined" && window.__kashishAppInBackground === true ? "small" : isHighQualityRef.current ? "hd720" : showVideoViewportRef.current ? "default" : "small";
								event.target?.setPlaybackQuality?.(targetQuality);
							} catch {}
							const hasNativeBridge = typeof window !== "undefined" && Boolean(window.AndroidApp);
							if (!hasNativeBridge) reclaimTopLevelAudioCarrier();
							setIsPlaying(true);
							setIsBuffering(false);
							setStatusNotice(null);
							if (currentTrackRef.current) applyMediaMetadata(currentTrackRef.current, true);
							if (!hasNativeBridge) for (const delay of [
								150,
								550,
								1200
							]) window.setTimeout(() => {
								if (userWantPlayingRef.current && currentTrackRef.current) {
									reclaimTopLevelAudioCarrier();
									applyMediaMetadata(currentTrackRef.current, true);
								}
							}, delay);
						} else if (state === 2) {
							const isBackgrounded = typeof document !== "undefined" && (document.visibilityState === "hidden" || document.hidden || !document.hasFocus());
							if (userWantPlayingRef.current && (!showVideoViewportRef.current || isBackgrounded)) {
								try {
									event.target?.playVideo?.();
								} catch {}
								return;
							}
							userWantPlayingRef.current = false;
							const carrier = getTopLevelAudioCarrier();
							if (carrier && !carrier.paused) try {
								carrier.pause();
							} catch {}
							setIsPlaying(false);
							setIsBuffering(false);
							if (currentTrackRef.current) applyMediaMetadata(currentTrackRef.current, false);
						} else if (state === 3) {
							setIsBuffering(true);
							if (firstAudioReachedRef.current && activeTelemetryEntryRef.current) activeTelemetryEntryRef.current.bufferingInterruptions += 1;
						} else if (state === 0) {
							if (playbackWatchdogTimerRef.current) {
								window.clearTimeout(playbackWatchdogTimerRef.current);
								playbackWatchdogTimerRef.current = null;
							}
							setIsPlaying(false);
							setIsBuffering(false);
							playNextTrackRef.current();
						}
					},
					onError: async (event) => {
						if (playbackBackendRef.current !== "yt") return;
						if (playbackWatchdogTimerRef.current) {
							window.clearTimeout(playbackWatchdogTimerRef.current);
							playbackWatchdogTimerRef.current = null;
						}
						const errCode = event?.data;
						const failedTrack = currentTrackRef.current;
						if (failedTrack && errCode !== void 0) {
							if (loadedVideoIdInPlayerRef.current) triedEmbedIdsRef.current.add(loadedVideoIdInPlayerRef.current);
							triedEmbedIdsRef.current.add(failedTrack.videoId);
							setStatusNotice("Switching to playable version...");
							setIsBuffering(true);
							const altTrack = await findEmbeddableAlternative(failedTrack, triedEmbedIdsRef.current);
							if (currentTrackRef.current?.videoId !== failedTrack.videoId) return;
							if (altTrack && playerRef.current && isPlayerReadyRef.current) {
								triedEmbedIdsRef.current.add(altTrack.videoId);
								loadedVideoIdInPlayerRef.current = altTrack.videoId;
								lastPlayInitiatedAtRef.current = performance.now();
								try {
									playerRef.current.loadVideoById({
										videoId: altTrack.videoId,
										suggestedQuality: isHighQualityRef.current ? "hd720" : showVideoViewportRef.current ? "default" : "small"
									});
									playerRef.current.playVideo();
									setStatusNotice(null);
									return;
								} catch {}
							}
						}
						if (failedTrack?.videoId) setVerifiedVideoMap((prev) => ({
							...prev,
							[failedTrack.videoId]: false
						}));
						setIsBuffering(false);
						setIsPlaying(false);
						setStatusNotice("This track restricts embedded playback. Try another result from the Videos tab.");
					}
				}
			};
			loadedVideoIdInPlayerRef.current = initialVideoId;
			playerRef.current = new window.YT.Player("kashish-yt-iframe-target", playerConfig);
		};
		if (window.YT && window.YT.Player) {
			createPlayerInstance();
			return;
		}
		const existingScript = document.getElementById("youtube-iframe-api-script");
		const prevCallback = window.onYouTubeIframeAPIReady;
		window.onYouTubeIframeAPIReady = () => {
			if (typeof prevCallback === "function") prevCallback();
			createPlayerInstance();
		};
		if (!existingScript) {
			const tag = document.createElement("script");
			tag.id = "youtube-iframe-api-script";
			tag.src = "https://www.youtube.com/iframe_api";
			tag.async = true;
			document.head.appendChild(tag);
		}
	}, [applyMediaMetadata]);
	(0, import_react.useEffect)(() => {
		if (typeof window !== "undefined" && typeof window.AndroidApp?.hasNativeExoPlayer === "function" && window.AndroidApp.hasNativeExoPlayer()) return;
		ensureYouTubePlayer();
	}, [ensureYouTubePlayer]);
	const startYouTubeIframePlayback = (0, import_react.useCallback)((track, startSeconds = 0) => {
		playbackBackendRef.current = "yt";
		if (hasNativeExoPlayer()) try {
			window.AndroidApp?.nativePauseTrack?.();
		} catch {}
		const nativeAudio = getTopLevelNativeAudioElement();
		if (nativeAudio && !nativeAudio.paused) try {
			nativeAudio.pause();
		} catch {}
		const carrier = getTopLevelAudioCarrier();
		if (carrier && carrier.paused) carrier.play().catch(() => {});
		const playableVideoId = getKnownPlayableVideoId(track.videoId);
		const targetQuality = isHighQualityRef.current ? "hd720" : showVideoViewportRef.current ? "default" : "small";
		if (playerRef.current && isPlayerReadyRef.current) {
			loadedVideoIdInPlayerRef.current = playableVideoId;
			try {
				playerRef.current.loadVideoById({
					videoId: playableVideoId,
					startSeconds: startSeconds > 0 ? startSeconds : 0,
					suggestedQuality: targetQuality
				});
				playerRef.current.playVideo();
			} catch {
				pendingTrackRef.current = track;
			}
		} else {
			pendingTrackRef.current = track;
			ensureYouTubePlayer();
		}
		if (playbackWatchdogTimerRef.current) window.clearTimeout(playbackWatchdogTimerRef.current);
		playbackWatchdogTimerRef.current = window.setTimeout(async () => {
			if (!userWantPlayingRef.current || currentTrackRef.current?.videoId !== track.videoId || firstAudioReachedRef.current) return;
			try {
				const st = playerRef.current?.getPlayerState?.();
				if (st === -1 || st === 5 || st === void 0) {
					triedEmbedIdsRef.current.add(playableVideoId);
					triedEmbedIdsRef.current.add(track.videoId);
					const altTrack = await findEmbeddableAlternative(track, triedEmbedIdsRef.current);
					if (altTrack && userWantPlayingRef.current && currentTrackRef.current?.videoId === track.videoId && playerRef.current && isPlayerReadyRef.current) {
						triedEmbedIdsRef.current.add(altTrack.videoId);
						loadedVideoIdInPlayerRef.current = altTrack.videoId;
						playerRef.current.loadVideoById({
							videoId: altTrack.videoId,
							suggestedQuality: targetQuality
						});
						playerRef.current.playVideo();
					}
				}
			} catch {}
		}, 4500);
		for (const delayMs of [90, 320]) window.setTimeout(() => {
			if (!userWantPlayingRef.current || currentTrackRef.current?.videoId !== track.videoId) return;
			primeAndPlayAudioCarrier();
			if (playerRef.current && isPlayerReadyRef.current) try {
				const st = playerRef.current.getPlayerState?.();
				if (st !== 1 && st !== 3) playerRef.current.playVideo?.();
			} catch {}
		}, delayMs);
	}, [ensureYouTubePlayer]);
	const startNativeAudioStreamWithEqFallback = (0, import_react.useCallback)((track, startSeconds = 0) => {
		const bands = eqBandsRef.current;
		if (hasNativeExoPlayer() && !showVideoViewportRef.current) {
			const playableVideoId = getKnownPlayableVideoId(track.videoId);
			if (playerRef.current && isPlayerReadyRef.current) try {
				playerRef.current.pauseVideo?.();
			} catch {}
			const nativeAudio = getTopLevelNativeAudioElement();
			if (nativeAudio && !nativeAudio.paused) try {
				nativeAudio.pause();
			} catch {}
			const carrier = getTopLevelAudioCarrier();
			if (carrier && !carrier.paused) try {
				carrier.pause();
			} catch {}
			playbackBackendRef.current = "exo";
			loadedExoVideoIdRef.current = playableVideoId;
			exoMetricsRef.current = {
				videoId: playableVideoId,
				currentTime: startSeconds > 0 ? startSeconds : 0,
				duration: track.durationSeconds || 0,
				state: "buffering"
			};
			try {
				const targetVol = isMutedRef.current ? 0 : Math.max(0, Math.min(1, volumeRef.current / 100));
				window.AndroidApp?.nativeSetVolume?.(targetVol);
				window.AndroidApp?.setEqualizerBands?.(bands.bass, bands.mid, bands.treble, activeEqPresetRef.current || "Flat");
				const thumbUrl = normalizeSquareThumbnail(track.thumbnail, track.videoId);
				window.AndroidApp?.nativePlayTrack?.(playableVideoId, track.title, track.artist, thumbUrl, startSeconds > 0 ? startSeconds : 0);
			} catch {
				startYouTubeIframePlayback(track, startSeconds);
				return;
			}
			if (playbackWatchdogTimerRef.current) window.clearTimeout(playbackWatchdogTimerRef.current);
			playbackWatchdogTimerRef.current = window.setTimeout(() => {
				if (playbackBackendRef.current === "exo" && userWantPlayingRef.current && currentTrackRef.current?.videoId === track.videoId && !firstAudioReachedRef.current && exoMetricsRef.current.state !== "playing") {
					try {
						window.AndroidApp?.nativePauseTrack?.();
					} catch {}
					startYouTubeIframePlayback(track, startSeconds);
				}
			}, 7e3);
			return;
		}
		const hasAndroidHardwareEq = typeof window !== "undefined" && typeof window.AndroidApp?.setEqualizerBands === "function";
		const isStaticFirebaseHost = typeof window !== "undefined" && (window.location.hostname.endsWith(".web.app") || window.location.hostname.endsWith(".firebaseapp.com"));
		const isEqNonFlat = bands.bass !== 0 || bands.mid !== 0 || bands.treble !== 0;
		if (showVideoViewportRef.current || hasAndroidHardwareEq || !isEqNonFlat || isStaticFirebaseHost) {
			startYouTubeIframePlayback(track, startSeconds);
			return;
		}
		const nativeAudio = getTopLevelNativeAudioElement();
		if (!nativeAudio) {
			startYouTubeIframePlayback(track, startSeconds);
			return;
		}
		ensureWebAudioEqGraph();
		applyEqualizerToWebAudio(bands, activeEqPresetRef.current || "Flat");
		if (playerRef.current && isPlayerReadyRef.current) try {
			playerRef.current.pauseVideo?.();
		} catch {}
		const playableVideoId = getKnownPlayableVideoId(track.videoId);
		playbackBackendRef.current = "native";
		loadedNativeVideoIdRef.current = playableVideoId;
		nativeAudio.volume = isMutedRef.current ? 0 : Math.max(0, Math.min(1, volumeRef.current / 100));
		nativeAudio.muted = isMutedRef.current;
		const streamUrl = `/api/ytmusic/stream?videoId=${encodeURIComponent(playableVideoId)}`;
		if (nativeAudio.src !== new URL(streamUrl, window.location.origin).href) nativeAudio.src = streamUrl;
		const applyStartSeek = () => {
			if (startSeconds > 0) try {
				nativeAudio.currentTime = startSeconds;
			} catch {}
		};
		if (nativeAudio.readyState >= 1) applyStartSeek();
		else nativeAudio.addEventListener("loadedmetadata", applyStartSeek, { once: true });
		if (playbackWatchdogTimerRef.current) window.clearTimeout(playbackWatchdogTimerRef.current);
		playbackWatchdogTimerRef.current = window.setTimeout(() => {
			if (playbackBackendRef.current === "native" && userWantPlayingRef.current && currentTrackRef.current?.videoId === track.videoId && nativeAudio.paused) startYouTubeIframePlayback(track, startSeconds);
		}, 2800);
		nativeAudio.play().catch(() => {
			if (userWantPlayingRef.current && currentTrackRef.current?.videoId === track.videoId) startYouTubeIframePlayback(track, startSeconds);
		});
	}, [startYouTubeIframePlayback]);
	(0, import_react.useEffect)(() => {
		switchActiveTrackToWebAudioEqRef.current = () => {
			const cur = currentTrackRef.current;
			if (!cur || !userWantPlayingRef.current || showVideoViewportRef.current) return;
			if (playbackBackendRef.current === "yt") {
				const hasAndroidHardwareEq = typeof window !== "undefined" && typeof window.AndroidApp?.setEqualizerBands === "function";
				const isStaticFirebaseHost = typeof window !== "undefined" && (window.location.hostname.endsWith(".web.app") || window.location.hostname.endsWith(".firebaseapp.com"));
				if (!hasAndroidHardwareEq && !isStaticFirebaseHost) {
					const { currentTime } = getPlaybackMetrics();
					startNativeAudioStreamWithEqFallback(cur, currentTime);
				}
			}
		};
	}, [getPlaybackMetrics, startNativeAudioStreamWithEqFallback]);
	(0, import_react.useEffect)(() => {
		const nativeAudio = getTopLevelNativeAudioElement();
		if (!nativeAudio) return;
		const onPlaying = () => {
			if (playbackBackendRef.current !== "native") return;
			if (!firstAudioReachedRef.current) {
				firstAudioReachedRef.current = true;
				if (tapTimestampRef.current !== null) {
					const firstAudioMs = Math.round(performance.now() - tapTimestampRef.current);
					if (activeTelemetryEntryRef.current) activeTelemetryEntryRef.current.tapToFirstAudioMs = firstAudioMs;
				}
			}
			if (sharedCarrierAudio && !sharedCarrierAudio.paused) try {
				sharedCarrierAudio.pause();
			} catch {}
			setIsPlaying(true);
			setIsBuffering(false);
			setStatusNotice(null);
			if (currentTrackRef.current) applyMediaMetadata(currentTrackRef.current, true);
		};
		const onPause = () => {
			if (playbackBackendRef.current !== "native") return;
			if (nativeAudio.ended) return;
			setIsPlaying(false);
			setIsBuffering(false);
			if (currentTrackRef.current) applyMediaMetadata(currentTrackRef.current, false);
		};
		const onWaiting = () => {
			if (playbackBackendRef.current !== "native") return;
			if (userWantPlayingRef.current) setIsBuffering(true);
		};
		const onLoadedMetadata = () => {
			if (playbackBackendRef.current !== "native") return;
			if (currentTrackRef.current) applyMediaMetadata(currentTrackRef.current, !nativeAudio.paused);
		};
		const onEnded = () => {
			if (playbackBackendRef.current !== "native") return;
			setIsPlaying(false);
			setIsBuffering(false);
			playNextTrackRef.current();
		};
		const onError = () => {
			if (playbackBackendRef.current !== "native") return;
			const cur = currentTrackRef.current;
			if (cur && userWantPlayingRef.current) startYouTubeIframePlayback(cur, 0);
		};
		nativeAudio.addEventListener("playing", onPlaying);
		nativeAudio.addEventListener("pause", onPause);
		nativeAudio.addEventListener("waiting", onWaiting);
		nativeAudio.addEventListener("loadedmetadata", onLoadedMetadata);
		nativeAudio.addEventListener("ended", onEnded);
		nativeAudio.addEventListener("error", onError);
		return () => {
			nativeAudio.removeEventListener("playing", onPlaying);
			nativeAudio.removeEventListener("pause", onPause);
			nativeAudio.removeEventListener("waiting", onWaiting);
			nativeAudio.removeEventListener("loadedmetadata", onLoadedMetadata);
			nativeAudio.removeEventListener("ended", onEnded);
			nativeAudio.removeEventListener("error", onError);
		};
	}, [applyMediaMetadata, startYouTubeIframePlayback]);
	(0, import_react.useEffect)(() => {
		if (typeof window === "undefined") return;
		const onNativeAudioState = (e) => {
			if (playbackBackendRef.current !== "exo") return;
			const detail = e?.detail;
			if (!detail || typeof detail !== "object") return;
			const vid = String(detail.videoId || "");
			if (vid && loadedExoVideoIdRef.current && vid !== loadedExoVideoIdRef.current) return;
			const nextState = String(detail.state || "idle");
			const curSec = Number(detail.currentTime);
			const durSec = Number(detail.duration);
			exoMetricsRef.current = {
				videoId: vid || exoMetricsRef.current.videoId,
				currentTime: Number.isFinite(curSec) ? curSec : exoMetricsRef.current.currentTime,
				duration: Number.isFinite(durSec) && durSec > 0 ? durSec : exoMetricsRef.current.duration,
				state: nextState
			};
			if (nextState === "playing") {
				if (playbackWatchdogTimerRef.current) {
					window.clearTimeout(playbackWatchdogTimerRef.current);
					playbackWatchdogTimerRef.current = null;
				}
				if (!firstAudioReachedRef.current) {
					firstAudioReachedRef.current = true;
					if (tapTimestampRef.current !== null) {
						const firstAudioMs = Math.round(performance.now() - tapTimestampRef.current);
						if (activeTelemetryEntryRef.current) activeTelemetryEntryRef.current.tapToFirstAudioMs = firstAudioMs;
					}
				}
				if (sharedCarrierAudio && !sharedCarrierAudio.paused) try {
					sharedCarrierAudio.pause();
				} catch {}
				setIsPlaying(true);
				setIsBuffering(false);
				setStatusNotice(null);
			} else if (nextState === "buffering") {
				if (userWantPlayingRef.current) setIsBuffering(true);
			} else if (nextState === "paused") {
				setIsPlaying(false);
				setIsBuffering(false);
			} else if (nextState === "ended") {
				setIsPlaying(false);
				setIsBuffering(false);
				playNextTrackRef.current();
			} else if (nextState === "error") {
				const cur = currentTrackRef.current;
				if (cur && userWantPlayingRef.current) startYouTubeIframePlayback(cur, exoMetricsRef.current.currentTime || 0);
			}
		};
		window.addEventListener("kashish-native-audio-state", onNativeAudioState);
		return () => {
			window.removeEventListener("kashish-native-audio-state", onNativeAudioState);
		};
	}, [startYouTubeIframePlayback]);
	const handleSelectTrack = (0, import_react.useCallback)((incomingTrack, contextQueue, contextLabel, preserveQueueOrder = false) => {
		const tapStartPerf = performance.now();
		lastPlayInitiatedAtRef.current = tapStartPerf;
		triggerHaptic(25);
		userWantPlayingRef.current = true;
		primeAndPlayAudioCarrier();
		const canonicalTrack = resolveCanonicalTrack(incomingTrack);
		const unifiedTrack = {
			...canonicalTrack,
			thumbnail: normalizeSquareThumbnail(canonicalTrack.thumbnail, canonicalTrack.videoId),
			title: canonicalTrack.title || "Untitled Track",
			artist: canonicalTrack.artist || "Kashish Melodies"
		};
		if (Boolean(preserveQueueOrder || contextLabel && (contextLabel.startsWith("PLAYLIST_") || contextLabel === "LIKED_SONGS" || contextLabel === "HISTORY" || contextLabel === "VIDEOS")) && contextQueue && contextQueue.length > 0) {
			const nextQueue = contextQueue.some((t) => t.videoId === unifiedTrack.videoId) ? contextQueue : [unifiedTrack, ...contextQueue];
			customQueueRef.current = nextQueue;
			setCustomQueue(nextQueue);
			const label = contextLabel || activeQueueLabelRef.current || "RELATED";
			activeQueueLabelRef.current = label;
			setActiveQueueLabel(label);
		} else if (unifiedTrack.mediaType === "video" && videoTracksRef.current.some((v) => v.videoId === unifiedTrack.videoId)) {
			customQueueRef.current = videoTracksRef.current;
			setCustomQueue(videoTracksRef.current);
			activeQueueLabelRef.current = "VIDEOS";
			setActiveQueueLabel("VIDEOS");
		} else {
			const merged = [unifiedTrack, ...getCachedRelatedTracks(unifiedTrack, "context", userIdRef.current).tracks.filter((t) => t.videoId !== unifiedTrack.videoId)];
			customQueueRef.current = merged;
			setCustomQueue(merged);
			activeQueueLabelRef.current = "RELATED";
			setActiveQueueLabel("RELATED");
		}
		const resolvedPlayableId = getKnownPlayableVideoId(unifiedTrack.videoId);
		setIsMiniPlayerDismissed(false);
		if (playbackBackendRef.current === "exo" && hasNativeExoPlayer() && currentTrackRef.current?.videoId === unifiedTrack.videoId && (loadedExoVideoIdRef.current === unifiedTrack.videoId || loadedExoVideoIdRef.current === resolvedPlayableId) && (exoMetricsRef.current.state === "playing" || exoMetricsRef.current.state === "paused" || exoMetricsRef.current.state === "buffering")) {
			if (exoMetricsRef.current.state === "playing") pausePlayback();
			else try {
				window.AndroidApp?.nativeResumeTrack?.();
				setIsPlaying(true);
				setIsBuffering(false);
			} catch {}
			return;
		}
		if (playbackBackendRef.current === "yt" && currentTrackRef.current?.videoId === unifiedTrack.videoId && (loadedVideoIdInPlayerRef.current === unifiedTrack.videoId || loadedVideoIdInPlayerRef.current === resolvedPlayableId) && playerRef.current && isPlayerReadyRef.current) try {
			if (playerRef.current.getPlayerState?.() === 1) {
				pausePlayback();
				return;
			}
			nativeNotifiedPlayingKeyRef.current = null;
			applyMediaMetadata(unifiedTrack, true);
			const carrier = getTopLevelAudioCarrier();
			if (carrier && carrier.paused) carrier.play().catch(() => {});
			setIsBuffering(true);
			playerRef.current.playVideo();
			return;
		} catch {}
		const prevTrackForListen = currentTrackRef.current;
		tapTimestampRef.current = tapStartPerf;
		tapToReadyRecordedRef.current = null;
		firstAudioReachedRef.current = false;
		currentTrackRef.current = unifiedTrack;
		setCurrentTrack(unifiedTrack);
		setIsBuffering(true);
		setStatusNotice(null);
		triedEmbedIdsRef.current.clear();
		triedEmbedIdsRef.current.add(unifiedTrack.videoId);
		startNativeAudioStreamWithEqFallback(unifiedTrack, 0);
		nativeNotifiedPlayingKeyRef.current = null;
		applyMediaMetadata(unifiedTrack, true);
		const telemetryEntry = {
			videoId: unifiedTrack.videoId,
			title: unifiedTrack.title,
			artist: unifiedTrack.artist,
			tapToPlayerReadyMs: 0,
			tapToFirstAudioMs: null,
			bufferingInterruptions: 0,
			timestamp: Date.now()
		};
		activeTelemetryEntryRef.current = telemetryEntry;
		const store = ensureMetricsStore();
		if (store) store.playbacks.push(telemetryEntry);
		if (prevTrackForListen && trackListenStartPerfRef.current !== null) {
			const listenedSec = (tapStartPerf - trackListenStartPerfRef.current) / 1e3;
			recordTrackListenDuration(userIdRef.current, prevTrackForListen, listenedSec);
		}
		trackListenStartPerfRef.current = tapStartPerf;
		recordTrackPlayEvent(userIdRef.current, unifiedTrack);
		saveUserLastPlayedTrack(userIdRef.current, unifiedTrack);
		setRecentPlayedTracks(loadUserRecentPlayedTracks(userIdRef.current).map((t) => resolveCanonicalTrack(t)));
		logNativeActivity(`🎵 ${recipientName} played song: <b>${unifiedTrack.title}</b> (${unifiedTrack.artist})`);
	}, [
		applyMediaMetadata,
		pausePlayback,
		recipientName,
		startNativeAudioStreamWithEqFallback
	]);
	const resumePlayback = (0, import_react.useCallback)(() => {
		const cur = currentTrackRef.current;
		if (!cur) return;
		setIsMiniPlayerDismissed(false);
		lastPlayInitiatedAtRef.current = performance.now();
		userWantPlayingRef.current = true;
		nativeNotifiedPlayingKeyRef.current = null;
		applyMediaMetadata(cur, true);
		primeAndPlayAudioCarrier();
		const playableId = getKnownPlayableVideoId(cur.videoId);
		if (playbackBackendRef.current === "exo" && hasNativeExoPlayer()) {
			if (loadedExoVideoIdRef.current === cur.videoId || loadedExoVideoIdRef.current === playableId) try {
				window.AndroidApp?.nativeResumeTrack?.();
				setIsPlaying(true);
				return;
			} catch {}
		}
		if (playbackBackendRef.current === "native") {
			const nativeAudio = getTopLevelNativeAudioElement();
			if (nativeAudio && (loadedNativeVideoIdRef.current === cur.videoId || loadedNativeVideoIdRef.current === playableId)) {
				ensureWebAudioEqGraph();
				applyEqualizerToWebAudio(eqBandsRef.current, activeEqPresetRef.current || "Flat");
				nativeAudio.play().catch(() => {
					startYouTubeIframePlayback(cur, nativeAudio.currentTime || 0);
				});
				setIsPlaying(true);
				return;
			}
		}
		if (playerRef.current && isPlayerReadyRef.current && (loadedVideoIdInPlayerRef.current === cur.videoId || loadedVideoIdInPlayerRef.current === playableId)) try {
			playerRef.current.playVideo();
			setIsPlaying(true);
			return;
		} catch {}
		handleSelectTrack(cur);
	}, [
		applyMediaMetadata,
		handleSelectTrack,
		startYouTubeIframePlayback
	]);
	const getActivePlaybackQueue = (0, import_react.useCallback)(() => {
		return computeActivePlaybackQueue(currentTrackRef.current, customQueueRef.current, relatedTracksRef.current, videoTracksRef.current, activeResultSectionRef.current);
	}, []);
	const playNextTrack = (0, import_react.useCallback)(() => {
		const list = getActivePlaybackQueue();
		const cur = currentTrackRef.current;
		if (!list.length) {
			if (cur) handleSelectTrack(cur);
			return;
		}
		if (repeatMode === "one" && cur) {
			handleSelectTrack(cur, list, activeQueueLabelRef.current, true);
			return;
		}
		if (!cur) {
			handleSelectTrack(list[0], list, activeQueueLabelRef.current, true);
			return;
		}
		const idx = list.findIndex((t) => t.videoId === cur.videoId);
		let nextIdx = 0;
		if (isShuffle && list.length > 1) do
			nextIdx = Math.floor(Math.random() * list.length);
		while (nextIdx === idx && list.length > 1);
		else {
			nextIdx = idx >= 0 ? idx + 1 : 0;
			if (nextIdx >= list.length) {
				if (repeatMode === "off") {
					pausePlayback();
					return;
				}
				nextIdx = 0;
			}
		}
		handleSelectTrack(list[nextIdx], list, activeQueueLabelRef.current, true);
	}, [
		getActivePlaybackQueue,
		handleSelectTrack,
		repeatMode,
		isShuffle,
		pausePlayback
	]);
	const playPrevTrack = (0, import_react.useCallback)(() => {
		const list = getActivePlaybackQueue();
		const cur = currentTrackRef.current;
		if (!list.length) {
			if (cur) handleSelectTrack(cur);
			return;
		}
		if (!cur) {
			handleSelectTrack(list[0], list, activeQueueLabelRef.current, true);
			return;
		}
		const { currentTime } = getPlaybackMetrics();
		const idx = list.findIndex((t) => t.videoId === cur.videoId);
		if (currentTime > 4 && idx <= 0) {
			handleSeekTo(0);
			return;
		}
		const prevIdx = idx > 0 ? idx - 1 : list.length - 1;
		handleSelectTrack(list[prevIdx], list, activeQueueLabelRef.current, true);
	}, [
		getActivePlaybackQueue,
		getPlaybackMetrics,
		handleSeekTo,
		handleSelectTrack
	]);
	const playNextTrackRef = (0, import_react.useRef)(playNextTrack);
	(0, import_react.useEffect)(() => {
		playNextTrackRef.current = playNextTrack;
	}, [playNextTrack]);
	const bindMediaSessionHandlers = (0, import_react.useCallback)(() => {
		if (typeof navigator === "undefined" || !("mediaSession" in navigator)) return;
		const handlers = [
			["play", () => {
				resumePlayback();
			}],
			["pause", () => {
				pausePlayback();
			}],
			["previoustrack", () => {
				playPrevTrack();
			}],
			["nexttrack", () => {
				playNextTrack();
			}],
			["seekbackward", (details) => {
				const offset = details.seekOffset || 10;
				const { currentTime } = getPlaybackMetrics();
				handleSeekTo(Math.max(0, currentTime - offset));
			}],
			["seekforward", (details) => {
				const offset = details.seekOffset || 10;
				const { currentTime, duration } = getPlaybackMetrics();
				handleSeekTo(duration > 0 ? Math.min(duration, currentTime + offset) : currentTime + offset);
			}],
			["seekto", (details) => {
				if (typeof details.seekTime === "number") handleSeekTo(details.seekTime);
			}],
			["stop", () => {
				pausePlayback();
			}]
		];
		for (const [action, handler] of handlers) try {
			navigator.mediaSession.setActionHandler(action, handler);
		} catch {}
	}, [
		getPlaybackMetrics,
		handleSeekTo,
		pausePlayback,
		playNextTrack,
		playPrevTrack,
		resumePlayback
	]);
	(0, import_react.useEffect)(() => {
		bindMediaSessionHandlersRef.current = bindMediaSessionHandlers;
		bindMediaSessionHandlers();
	}, [bindMediaSessionHandlers]);
	(0, import_react.useEffect)(() => {
		const onNativeMediaAction = (e) => {
			const action = e.detail || "";
			if (action === "play") resumePlayback();
			else if (action === "pause") {
				if (performance.now() - lastPlayInitiatedAtRef.current < 1500) return;
				pausePlayback();
			} else if (action === "toggle") {
				if (userWantPlayingRef.current) pausePlayback();
				else resumePlayback();
			} else if (action === "next") playNextTrack();
			else if (action === "prev") playPrevTrack();
			else if (action.startsWith("seek:")) {
				const sec = Number(action.slice(5));
				if (Number.isFinite(sec)) handleSeekTo(sec);
			}
		};
		window.addEventListener("kashish-native-media-action", onNativeMediaAction);
		return () => window.removeEventListener("kashish-native-media-action", onNativeMediaAction);
	}, [
		handleSeekTo,
		pausePlayback,
		playNextTrack,
		playPrevTrack,
		resumePlayback
	]);
	(0, import_react.useEffect)(() => {
		const handleVisibilityChange = () => {
			if (!userWantPlayingRef.current || !currentTrackRef.current) return;
			if (playbackBackendRef.current === "exo") return;
			if (playbackBackendRef.current === "native") {
				const nativeAudio = getTopLevelNativeAudioElement();
				if (nativeAudio && nativeAudio.paused && !nativeAudio.ended) nativeAudio.play().catch(() => {});
				return;
			}
			primeAndPlayAudioCarrier();
			if (playerRef.current && isPlayerReadyRef.current) try {
				const state = playerRef.current.getPlayerState?.();
				if (state !== 1 && state !== 3 && userWantPlayingRef.current) playerRef.current.playVideo?.();
			} catch {}
		};
		document.addEventListener("visibilitychange", handleVisibilityChange);
		return () => document.removeEventListener("visibilitychange", handleVisibilityChange);
	}, []);
	(0, import_react.useEffect)(() => {
		const unlockOnGesture = () => {
			if (userWantPlayingRef.current) primeAndPlayAudioCarrier();
		};
		window.addEventListener("touchstart", unlockOnGesture, { passive: true });
		window.addEventListener("click", unlockOnGesture, { passive: true });
		return () => {
			window.removeEventListener("touchstart", unlockOnGesture);
			window.removeEventListener("click", unlockOnGesture);
		};
	}, []);
	const handleTogglePlayPause = (0, import_react.useCallback)(() => {
		triggerHaptic(20);
		if (!currentTrack) {
			const initialTrack = activeResultSection === "discover" ? QUICK_PICKS_TRACKS[0] : activeResultSection === "videos" && videoTracks.length > 0 ? videoTracks[0] : tracks.length > 0 ? tracks[0] : videoTracks.length > 0 ? videoTracks[0] : QUICK_PICKS_TRACKS[0];
			handleSelectTrack(initialTrack);
			return;
		}
		if (isPlaying) pausePlayback();
		else {
			primeAndPlayAudioCarrier();
			resumePlayback();
		}
	}, [
		activeResultSection,
		currentTrack,
		handleSelectTrack,
		isPlaying,
		pausePlayback,
		resumePlayback,
		tracks,
		videoTracks
	]);
	const applyDirectVolume = (0, import_react.useCallback)((nextVol) => {
		const clamped = Math.max(0, Math.min(100, Math.round(nextVol)));
		setVolume(clamped);
		volumeRef.current = clamped;
		setIsMuted(clamped === 0);
		if (hasNativeExoPlayer()) try {
			window.AndroidApp?.nativeSetVolume?.(clamped / 100);
		} catch {}
		const nativeAudio = getTopLevelNativeAudioElement();
		if (nativeAudio) {
			nativeAudio.volume = clamped / 100;
			if (clamped > 0 && nativeAudio.muted) nativeAudio.muted = false;
		}
		if (playerRef.current && isPlayerReadyRef.current) try {
			const eqMult = computeEqLoudnessMultiplier(eqBandsRef.current);
			const scaledVol = Math.max(0, Math.min(100, Math.round(clamped * eqMult)));
			playerRef.current.setVolume(scaledVol);
			if (clamped > 0 && playerRef.current.isMuted?.()) playerRef.current.unMute();
		} catch {}
	}, []);
	const handleSelectSleepTimer = (0, import_react.useCallback)((minutes) => {
		triggerHaptic(15);
		setIsSleepMenuOpen(false);
		if (minutes === null) {
			if (isSleepFadingRef.current) applyDirectVolume(preFadeVolumeRef.current);
			isSleepFadingRef.current = false;
			setSleepTimerMinutes(null);
			setSleepRemainingSec(null);
			setStatusNotice(null);
			showNativeToast("Sleep Timer turned off");
			return;
		}
		if (isSleepFadingRef.current) applyDirectVolume(preFadeVolumeRef.current);
		else if (volumeRef.current > 0) preFadeVolumeRef.current = volumeRef.current;
		isSleepFadingRef.current = false;
		const totalSec = minutes * 60;
		setSleepTimerMinutes(minutes);
		setSleepRemainingSec(totalSec);
		setStatusNotice(null);
		showNativeToast(`Sleep Timer set for ${minutes}m · Gradual fade-out active 🌙`);
	}, [applyDirectVolume]);
	const sleepEndTimeMsRef = (0, import_react.useRef)(null);
	(0, import_react.useEffect)(() => {
		if (sleepRemainingSec === null || sleepRemainingSec <= 0) {
			sleepEndTimeMsRef.current = null;
			return;
		}
		if (sleepEndTimeMsRef.current === null && sleepTimerMinutes) sleepEndTimeMsRef.current = Date.now() + sleepRemainingSec * 1e3;
		const timer = window.setInterval(() => {
			const targetMs = sleepEndTimeMsRef.current;
			const nextRemaining = targetMs ? Math.max(0, Math.round((targetMs - Date.now()) / 1e3)) : null;
			if (typeof window !== "undefined" && Boolean(window.__kashishAppInBackground) && nextRemaining !== null && nextRemaining > 35) return;
			setSleepRemainingSec((prev) => {
				if (nextRemaining !== null) return nextRemaining;
				return prev !== null && prev > 0 ? prev - 1 : null;
			});
		}, 1e3);
		return () => window.clearInterval(timer);
	}, [sleepRemainingSec !== null && sleepRemainingSec > 0, sleepTimerMinutes]);
	(0, import_react.useEffect)(() => {
		if (sleepRemainingSec === null) return;
		const totalConfiguredSec = (sleepTimerMinutes || 5) * 60;
		const fadeWindowSec = Math.min(30, Math.max(15, Math.floor(totalConfiguredSec * .25)));
		if (sleepRemainingSec > 0 && sleepRemainingSec <= fadeWindowSec) {
			if (!isSleepFadingRef.current) {
				isSleepFadingRef.current = true;
				if (volumeRef.current > 0) preFadeVolumeRef.current = volumeRef.current;
			}
			const startVol = preFadeVolumeRef.current > 0 ? preFadeVolumeRef.current : 80;
			const fadedVol = Math.max(1, Math.round(startVol * sleepRemainingSec / fadeWindowSec));
			applyDirectVolume(fadedVol);
			setStatusNotice(`Sleep Timer: Lowering volume (${sleepRemainingSec}s left)...`);
		} else if (sleepRemainingSec === 0) {
			pausePlayback();
			const restoreVol = preFadeVolumeRef.current > 0 ? preFadeVolumeRef.current : 80;
			applyDirectVolume(restoreVol);
			isSleepFadingRef.current = false;
			setSleepTimerMinutes(null);
			setSleepRemainingSec(null);
			setStatusNotice("Sleep Timer ended — playback paused 🌙");
			showNativeToast("Sleep Timer ended — playback paused 🌙");
		}
	}, [
		sleepRemainingSec,
		sleepTimerMinutes,
		applyDirectVolume,
		pausePlayback
	]);
	const handleToggleMute = () => {
		triggerHaptic(15);
		const nextMuted = !isMuted;
		setIsMuted(nextMuted);
		if (hasNativeExoPlayer()) try {
			const nextVol = nextMuted ? 0 : (volume === 0 ? 80 : volume) / 100;
			window.AndroidApp?.nativeSetVolume?.(nextVol);
		} catch {}
		const nativeAudio = getTopLevelNativeAudioElement();
		if (nativeAudio) {
			nativeAudio.muted = nextMuted;
			if (!nextMuted && volume === 0) nativeAudio.volume = .8;
		}
		if (playerRef.current && isPlayerReadyRef.current) try {
			if (nextMuted) playerRef.current.mute();
			else {
				playerRef.current.unMute();
				if (volume === 0) {
					setVolume(80);
					playerRef.current.setVolume(80);
				}
			}
		} catch {}
	};
	const handleToggleVideoViewport = () => {
		triggerHaptic(15);
		const nextShow = !showVideoViewport;
		setShowVideoViewport(nextShow);
		showVideoViewportRef.current = nextShow;
		if (nextShow && (playbackBackendRef.current === "native" || playbackBackendRef.current === "exo") && currentTrackRef.current) {
			const { currentTime } = getPlaybackMetrics();
			if (playbackBackendRef.current === "exo") try {
				window.AndroidApp?.nativePauseTrack?.();
			} catch {}
			startYouTubeIframePlayback(currentTrackRef.current, currentTime);
			return;
		}
		if (!nextShow && hasNativeExoPlayer() && playbackBackendRef.current === "yt" && currentTrackRef.current && userWantPlayingRef.current) {
			const { currentTime } = getPlaybackMetrics();
			startNativeAudioStreamWithEqFallback(currentTrackRef.current, currentTime);
			return;
		}
		if (playerRef.current && isPlayerReadyRef.current) try {
			playerRef.current.setPlaybackQuality?.(isHighQualityRef.current ? "hd720" : nextShow ? "default" : "small");
		} catch {}
	};
	const [ytmView, setYtmView] = (0, import_react.useState)("home");
	const [isSidebarCollapsed, setIsSidebarCollapsed] = (0, import_react.useState)(false);
	const [isNowPlayingOpen, setIsNowPlayingOpen] = (0, import_react.useState)(false);
	const [nowPlayingTab, setNowPlayingTab] = (0, import_react.useState)("upnext");
	const [isAppleSheetDrawerOpen, setIsAppleSheetDrawerOpen] = (0, import_react.useState)(false);
	const [isKashishHubOpen, setIsKashishHubOpen] = (0, import_react.useState)(false);
	const [kashishHubTab, setKashishHubTab] = (0, import_react.useState)("playlists");
	const [verifiedVideoMap, setVerifiedVideoMap] = (0, import_react.useState)({});
	const [homeMood, setHomeMood] = (0, import_react.useState)("All");
	const [moodTracksCache, setMoodTracksCache] = (0, import_react.useState)(() => {
		try {
			const raw = typeof window !== "undefined" ? window.sessionStorage?.getItem("kashish_mood_cache_v1") : null;
			if (raw) {
				const parsed = JSON.parse(raw);
				if (parsed && typeof parsed === "object") return parsed;
			}
		} catch {}
		return {};
	});
	const moodTracksCacheRef = (0, import_react.useRef)(moodTracksCache);
	moodTracksCacheRef.current = moodTracksCache;
	const attemptedMoodKeysRef = (0, import_react.useRef)(/* @__PURE__ */ new Set());
	const [isLoadingMood, setIsLoadingMood] = (0, import_react.useState)(false);
	const [playlists, setPlaylists] = (0, import_react.useState)(() => loadUserPlaylists(userId));
	const [selectedPlaylistId, setSelectedPlaylistId] = (0, import_react.useState)(null);
	const [isCreatePlaylistOpen, setIsCreatePlaylistOpen] = (0, import_react.useState)(false);
	const [newPlaylistName, setNewPlaylistName] = (0, import_react.useState)("");
	const [trackForPlaylistModal, setTrackForPlaylistModal] = (0, import_react.useState)(null);
	(0, import_react.useEffect)(() => {
		setPlaylists(loadUserPlaylists(userId));
	}, [userId]);
	const handleCreatePlaylist = (0, import_react.useCallback)((e) => {
		if (e) e.preventDefault();
		const trimmed = newPlaylistName.trim();
		if (!trimmed) return;
		triggerHaptic(20);
		const newPl = {
			id: `pl_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
			name: trimmed,
			createdAt: Date.now(),
			tracks: trackForPlaylistModal ? [resolveCanonicalTrack(trackForPlaylistModal)] : []
		};
		setPlaylists((prev) => {
			const next = [newPl, ...prev];
			saveUserPlaylists(userId, next);
			return next;
		});
		setNewPlaylistName("");
		setIsCreatePlaylistOpen(false);
		if (trackForPlaylistModal) {
			showNativeToast(`Added "${trackForPlaylistModal.title}" to "${trimmed}"`);
			setTrackForPlaylistModal(null);
		} else {
			showNativeToast(`Playlist "${trimmed}" created`);
			setSelectedPlaylistId(newPl.id);
			setYtmView("playlist");
		}
	}, [
		newPlaylistName,
		trackForPlaylistModal,
		userId
	]);
	const handleDeletePlaylist = (0, import_react.useCallback)((playlistId) => {
		triggerHaptic(20);
		setPlaylists((prev) => {
			const target = prev.find((p) => p.id === playlistId);
			const next = prev.filter((p) => p.id !== playlistId);
			saveUserPlaylists(userId, next);
			if (target) showNativeToast(`Deleted playlist "${target.name}"`);
			return next;
		});
		if (selectedPlaylistId === playlistId) {
			setSelectedPlaylistId(null);
			setYtmView("library");
		}
	}, [selectedPlaylistId, userId]);
	const handleAddTrackToPlaylist = (0, import_react.useCallback)((playlistId, track) => {
		triggerHaptic(15);
		const canonical = resolveCanonicalTrack(track);
		setPlaylists((prev) => {
			const next = prev.map((pl) => {
				if (pl.id !== playlistId) return pl;
				if (pl.tracks.some((t) => t.videoId === canonical.videoId)) {
					showNativeToast(`Already in "${pl.name}"`);
					return pl;
				}
				showNativeToast(`Added to "${pl.name}"`);
				return {
					...pl,
					tracks: [...pl.tracks, canonical]
				};
			});
			saveUserPlaylists(userId, next);
			return next;
		});
		setTrackForPlaylistModal(null);
	}, [userId]);
	const handleRemoveTrackFromPlaylist = (0, import_react.useCallback)((playlistId, videoId) => {
		triggerHaptic(15);
		setPlaylists((prev) => {
			const next = prev.map((pl) => {
				if (pl.id !== playlistId) return pl;
				return {
					...pl,
					tracks: pl.tracks.filter((t) => t.videoId !== videoId)
				};
			});
			saveUserPlaylists(userId, next);
			return next;
		});
	}, [userId]);
	const handleRemoveFromQueue = (0, import_react.useCallback)((videoIdToRemove) => {
		triggerHaptic(15);
		const nextList = getActivePlaybackQueue().filter((t) => t.videoId !== videoIdToRemove);
		customQueueRef.current = nextList;
		setCustomQueue(nextList);
		showNativeToast("Removed from queue");
	}, [getActivePlaybackQueue]);
	const handleMoveQueueItem = (0, import_react.useCallback)((index, direction) => {
		triggerHaptic(10);
		const currentList = [...getActivePlaybackQueue()];
		const targetIndex = direction === "up" ? index - 1 : index + 1;
		if (targetIndex < 0 || targetIndex >= currentList.length) return;
		const temp = currentList[index];
		currentList[index] = currentList[targetIndex];
		currentList[targetIndex] = temp;
		customQueueRef.current = currentList;
		setCustomQueue(currentList);
	}, [getActivePlaybackQueue]);
	const handleAddTrackToQueue = (0, import_react.useCallback)((track) => {
		triggerHaptic(15);
		const canonical = resolveCanonicalTrack(track);
		const currentList = getActivePlaybackQueue();
		if (currentList.some((t) => t.videoId === canonical.videoId)) {
			showNativeToast(`"${canonical.title}" is already in Up Next`);
			return;
		}
		const nextList = [...currentList, canonical];
		customQueueRef.current = nextList;
		setCustomQueue(nextList);
		showNativeToast(`Added "${canonical.title}" to Up Next`);
	}, [getActivePlaybackQueue]);
	(0, import_react.useEffect)(() => {
		const handleKeyDown = (e) => {
			const activeEl = document.activeElement;
			if (activeEl && (activeEl.tagName === "INPUT" || activeEl.tagName === "TEXTAREA" || activeEl.isContentEditable)) return;
			const key = e.key.toLowerCase();
			if (key === " " || key === "k") {
				e.preventDefault();
				if (userWantPlayingRef.current) pausePlayback();
				else {
					primeAndPlayAudioCarrier();
					resumePlayback();
				}
			} else if (key === "n") {
				e.preventDefault();
				playNextTrack();
			} else if (key === "p") {
				e.preventDefault();
				playPrevTrack();
			} else if (key === "m") {
				e.preventDefault();
				handleToggleMute();
			} else if (key === "l") {
				e.preventDefault();
				if (currentTrackRef.current) handleToggleFavorite(currentTrackRef.current);
			} else if (key === "escape") {
				if (trackForPlaylistModal) setTrackForPlaylistModal(null);
				else if (isCreatePlaylistOpen) setIsCreatePlaylistOpen(false);
				else if (isNowPlayingOpen) setIsNowPlayingOpen(false);
			} else if (key === "arrowright") {
				e.preventDefault();
				if (e.shiftKey) {
					const { currentTime, duration } = getPlaybackMetrics();
					handleSeekTo(duration > 0 ? Math.min(duration, currentTime + 5) : currentTime + 5);
				} else playNextTrack();
			} else if (key === "arrowleft") {
				e.preventDefault();
				if (e.shiftKey) {
					const { currentTime } = getPlaybackMetrics();
					handleSeekTo(Math.max(0, currentTime - 5));
				} else playPrevTrack();
			} else if (key === "arrowup") {
				e.preventDefault();
				setVolume((v) => {
					const next = Math.min(100, v + 10);
					volumeRef.current = next;
					if (playerRef.current && isPlayerReadyRef.current) try {
						const eqMult = computeEqLoudnessMultiplier(eqBandsRef.current);
						playerRef.current.setVolume(Math.min(100, Math.round(next * eqMult)));
					} catch {}
					return next;
				});
			} else if (key === "arrowdown") {
				e.preventDefault();
				setVolume((v) => {
					const next = Math.max(0, v - 10);
					volumeRef.current = next;
					if (playerRef.current && isPlayerReadyRef.current) try {
						const eqMult = computeEqLoudnessMultiplier(eqBandsRef.current);
						playerRef.current.setVolume(Math.max(0, Math.round(next * eqMult)));
					} catch {}
					return next;
				});
			}
		};
		window.addEventListener("keydown", handleKeyDown);
		return () => {
			window.removeEventListener("keydown", handleKeyDown);
		};
	}, [
		getActivePlaybackQueue,
		getPlaybackMetrics,
		handleSeekTo,
		handleToggleFavorite,
		isCreatePlaylistOpen,
		isNowPlayingOpen,
		pausePlayback,
		playNextTrack,
		playPrevTrack,
		resumePlayback,
		trackForPlaylistModal
	]);
	const runSearch = (0, import_react.useCallback)(async (queryText, saveToRecent = true) => {
		const trimmed = queryText.trim();
		if (!trimmed) {
			if (searchAbortRef.current) searchAbortRef.current.abort();
			activeSearchQueryRef.current = "";
			setIsSearching(false);
			setIsSearchingVideos(false);
			setSearchError(null);
			return;
		}
		const normalized = trimmed.toLowerCase();
		setYtmView("search");
		setIsNowPlayingOpen(false);
		setActiveResultSection("songs");
		activeResultSectionRef.current = "songs";
		setShowVideoViewport(false);
		showVideoViewportRef.current = false;
		setIsListExpanded(true);
		if (saveToRecent) {
			const updatedRecent = saveUserRecentSearch(userIdRef.current, trimmed);
			setRecentSearches(updatedRecent);
		}
		const cacheStartPerf = performance.now();
		const cachedSongsEntry = getCachedSearchEntry(trimmed);
		const cachedVideosEntry = getCachedVideoSearchEntry(trimmed);
		if (cachedSongsEntry && cachedSongsEntry.tracks.length > 0 && cachedVideosEntry && cachedVideosEntry.tracks.length > 0) {
			const cacheElapsedMs = Math.round(performance.now() - cacheStartPerf);
			if (searchAbortRef.current) searchAbortRef.current.abort();
			activeSearchQueryRef.current = "";
			setTracks(cachedSongsEntry.tracks);
			setVideoTracks(cachedVideosEntry.tracks);
			saveUserLastSearch(userIdRef.current, trimmed, cachedSongsEntry.tracks, cachedVideosEntry.tracks);
			setIsSearching(false);
			setIsSearchingVideos(false);
			setSearchError(null);
			setIsListExpanded(true);
			ensureMetricsStore()?.searches.push({
				query: trimmed,
				responseTimeMs: cacheElapsedMs,
				source: "cache",
				resultCount: cachedSongsEntry.tracks.length + cachedVideosEntry.tracks.length,
				timestamp: Date.now()
			});
			if (cachedSongsEntry.isStale || cachedVideosEntry.isStale) {
				const bgStart = performance.now();
				refreshSearchInBackground(trimmed).then(({ songs, videos }) => {
					const nextSongs = songs && songs.length > 0 ? songs : cachedSongsEntry.tracks;
					const nextVideos = videos && videos.length > 0 ? videos : cachedVideosEntry.tracks;
					setTracks(nextSongs);
					setVideoTracks(nextVideos);
					saveUserLastSearch(userIdRef.current, trimmed, nextSongs, nextVideos);
					ensureMetricsStore()?.searches.push({
						query: trimmed,
						responseTimeMs: Math.round(performance.now() - bgStart),
						source: "background_refresh",
						resultCount: nextSongs.length + nextVideos.length,
						timestamp: Date.now()
					});
				});
			}
			return;
		}
		if (activeSearchQueryRef.current === normalized && searchAbortRef.current) return;
		if (searchAbortRef.current) searchAbortRef.current.abort();
		const controller = new AbortController();
		searchAbortRef.current = controller;
		activeSearchQueryRef.current = normalized;
		setIsSearching(true);
		setIsSearchingVideos(true);
		setSearchError(null);
		setIsListExpanded(true);
		const isColdSearch = !hasCompletedNetworkSearchRef.current;
		const searchStartPerf = performance.now();
		let resolvedSongs = cachedSongsEntry?.tracks || [];
		let resolvedVideos = cachedVideosEntry?.tracks || [];
		let songsFailed = false;
		let videosFailed = false;
		let lastErrMessage = "";
		if (resolvedSongs.length > 0) {
			setTracks(resolvedSongs);
			setIsSearching(false);
		}
		if (resolvedVideos.length > 0) {
			setVideoTracks(resolvedVideos);
			setIsSearchingVideos(false);
		}
		const songsTask = resolvedSongs.length > 0 ? Promise.resolve(resolvedSongs) : searchYouTubeSongs(trimmed, controller.signal).then((res) => {
			if (!controller.signal.aborted) {
				resolvedSongs = res;
				setTracks(res);
				setIsSearching(false);
			}
			return res;
		}).catch((err) => {
			if (err?.name !== "AbortError" && !controller.signal.aborted) {
				songsFailed = true;
				lastErrMessage = err?.message || "";
				resolvedSongs = [];
				setTracks([]);
				setIsSearching(false);
			}
			return [];
		});
		const videosTask = resolvedVideos.length > 0 ? Promise.resolve(resolvedVideos) : searchYouTubeVideos(trimmed, controller.signal).then((res) => {
			if (!controller.signal.aborted) {
				resolvedVideos = res;
				setVideoTracks(res);
				setIsSearchingVideos(false);
			}
			return res;
		}).catch((err) => {
			if (err?.name !== "AbortError" && !controller.signal.aborted) {
				videosFailed = true;
				if (!lastErrMessage) lastErrMessage = err?.message || "";
				resolvedVideos = [];
				setVideoTracks([]);
				setIsSearchingVideos(false);
			}
			return [];
		});
		await Promise.all([songsTask, videosTask]);
		if (controller.signal.aborted) return;
		const elapsedMs = Math.round(performance.now() - searchStartPerf);
		hasCompletedNetworkSearchRef.current = true;
		activeSearchQueryRef.current = "";
		setIsSearching(false);
		setIsSearchingVideos(false);
		if (resolvedSongs.length === 0 && resolvedVideos.length === 0 && (songsFailed || videosFailed)) setSearchError(lastErrMessage || "No Songs or Videos found. Tap Retry or try another search.");
		else setSearchError(null);
		if (resolvedSongs.length > 0 || resolvedVideos.length > 0) saveUserLastSearch(userIdRef.current, trimmed, resolvedSongs, resolvedVideos);
		ensureMetricsStore()?.searches.push({
			query: trimmed,
			responseTimeMs: elapsedMs,
			source: isColdSearch ? "cold" : "warm",
			resultCount: resolvedSongs.length + resolvedVideos.length,
			timestamp: Date.now()
		});
	}, []);
	(0, import_react.useEffect)(() => {
		const instant = getInstantSuggestions(searchQuery, recentSearches, 6);
		setSearchSuggestions(instant);
		const trimmed = searchQuery.trim();
		if (!trimmed || !isSearchFocused) {
			if (suggestAbortRef.current) suggestAbortRef.current.abort();
			return;
		}
		if (suggestAbortRef.current) suggestAbortRef.current.abort();
		const controller = new AbortController();
		suggestAbortRef.current = controller;
		const timer = window.setTimeout(() => {
			fetchYouTubeSuggestions(trimmed, recentSearches, controller.signal, 6).then((list) => {
				if (!controller.signal.aborted && list.length > 0) setSearchSuggestions(list);
			});
		}, 90);
		return () => {
			window.clearTimeout(timer);
			controller.abort();
		};
	}, [
		searchQuery,
		recentSearches,
		isSearchFocused
	]);
	(0, import_react.useEffect)(() => {
		if (!isSearchFocused) return;
		const handlePointerDownOutside = (e) => {
			if (searchContainerRef.current && !searchContainerRef.current.contains(e.target)) setIsSearchFocused(false);
		};
		document.addEventListener("pointerdown", handlePointerDownOutside);
		return () => document.removeEventListener("pointerdown", handlePointerDownOutside);
	}, [isSearchFocused]);
	const HOME_MOOD_CHIPS = [
		{
			id: "All",
			label: "All",
			query: "Top Hindi Bollywood romantic hit songs Arijit Singh Pritam"
		},
		{
			id: "Romantic",
			label: "Romantic",
			query: "Romantic bollywood love songs Arijit Singh Pritam"
		},
		{
			id: "Relax",
			label: "Relax",
			query: "Relaxing soulful hindi acoustic melody songs"
		},
		{
			id: "Sad",
			label: "Sad",
			query: "Sad emotional hindi heartbreak songs Arijit Singh"
		},
		{
			id: "Lo-Fi",
			label: "Lo-Fi",
			query: "Bollywood lofi chill slowed reverb hindi songs"
		},
		{
			id: "Punjabi",
			label: "Punjabi",
			query: "Top punjabi hit songs Diljit Dosanjh Karan Aujla AP Dhillon"
		},
		{
			id: "Party",
			label: "Party",
			query: "Bollywood punjabi party dance chartbuster songs"
		},
		{
			id: "Workout",
			label: "Workout",
			query: "High energy bollywood punjabi workout motivation songs"
		},
		{
			id: "Focus",
			label: "Focus",
			query: "Peaceful sufi acoustic hindi focus songs"
		}
	];
	const recentHistorySeeds = import_react.useMemo(() => {
		const out = [];
		const seen = /* @__PURE__ */ new Set();
		const add = (t) => {
			if (!t?.videoId || seen.has(t.videoId) || out.length >= 5) return;
			seen.add(t.videoId);
			out.push(t);
		};
		add(currentTrack);
		for (const r of recentPlayedTracks.slice(0, 6)) {
			add(r);
			if (out.length >= 5) break;
		}
		return out;
	}, [currentTrack, recentPlayedTracks]);
	const recentHistorySeedsRef = (0, import_react.useRef)(recentHistorySeeds);
	recentHistorySeedsRef.current = recentHistorySeeds;
	const recentHistoryCacheKey = import_react.useMemo(() => {
		if (recentHistorySeeds.length === 0) return "All";
		return `All::${recentHistorySeeds.slice(0, 5).map((t) => t.videoId).join("_")}`;
	}, [recentHistorySeeds]);
	const mainScrollRef = (0, import_react.useRef)(null);
	const pullStartYRef = (0, import_react.useRef)(null);
	const isPullingRef = (0, import_react.useRef)(false);
	const pullResetTimerRef = (0, import_react.useRef)(null);
	const [pullDistance, setPullDistance] = (0, import_react.useState)(0);
	const [isPullRefreshing, setIsPullRefreshing] = (0, import_react.useState)(false);
	const [pullRefreshNonce, setPullRefreshNonce] = (0, import_react.useState)(0);
	(0, import_react.useEffect)(() => {
		return () => {
			if (pullResetTimerRef.current) {
				clearTimeout(pullResetTimerRef.current);
				pullResetTimerRef.current = null;
			}
		};
	}, []);
	const handlePullToRefresh = (0, import_react.useCallback)(() => {
		if (isPullRefreshing) return;
		triggerHaptic(25);
		setIsPullRefreshing(true);
		setPullDistance(52);
		const cacheKey = homeMood === "All" ? recentHistoryCacheKey : homeMood;
		attemptedMoodKeysRef.current.delete(cacheKey);
		const nextCache = { ...moodTracksCacheRef.current };
		delete nextCache[cacheKey];
		moodTracksCacheRef.current = nextCache;
		setMoodTracksCache(nextCache);
		setPullRefreshNonce((n) => n + 1);
		if (pullResetTimerRef.current) clearTimeout(pullResetTimerRef.current);
		pullResetTimerRef.current = setTimeout(() => {
			setIsPullRefreshing(false);
			setPullDistance(0);
			pullResetTimerRef.current = null;
		}, 3500);
	}, [
		homeMood,
		isPullRefreshing,
		recentHistoryCacheKey
	]);
	(0, import_react.useCallback)((e) => {
		if (isPullRefreshing || e.touches.length !== 1) return;
		if ((mainScrollRef.current?.scrollTop ?? 0) <= 2) {
			pullStartYRef.current = e.touches[0].clientY;
			isPullingRef.current = false;
		} else pullStartYRef.current = null;
	}, [isPullRefreshing]);
	(0, import_react.useCallback)((e) => {
		if (pullStartYRef.current === null || isPullRefreshing || e.touches.length !== 1) return;
		if ((mainScrollRef.current?.scrollTop ?? 0) > 2) {
			pullStartYRef.current = null;
			isPullingRef.current = false;
			setPullDistance(0);
			return;
		}
		const dy = e.touches[0].clientY - pullStartYRef.current;
		if (dy > 8) {
			isPullingRef.current = true;
			setPullDistance(Math.min(84, Math.round((dy - 8) * .45)));
		} else if (isPullingRef.current) setPullDistance(0);
	}, [isPullRefreshing]);
	(0, import_react.useCallback)(() => {
		if (isPullRefreshing) {
			pullStartYRef.current = null;
			isPullingRef.current = false;
			return;
		}
		if (isPullingRef.current && pullDistance >= 50) handlePullToRefresh();
		else setPullDistance(0);
		pullStartYRef.current = null;
		isPullingRef.current = false;
	}, [
		handlePullToRefresh,
		isPullRefreshing,
		pullDistance
	]);
	(0, import_react.useEffect)(() => {
		const cacheKey = homeMood === "All" ? recentHistoryCacheKey : homeMood;
		const existing = moodTracksCacheRef.current[cacheKey];
		if (existing && existing.length >= 30 || attemptedMoodKeysRef.current.has(cacheKey)) {
			setIsLoadingMood(false);
			return;
		}
		const chip = HOME_MOOD_CHIPS.find((c) => c.id === homeMood);
		if (!chip || !chip.query) return;
		const controller = new AbortController();
		let fetchStarted = false;
		let fetchCompleted = false;
		const timerId = window.setTimeout(() => {
			if (controller.signal.aborted) return;
			if (attemptedMoodKeysRef.current.has(cacheKey)) return;
			fetchStarted = true;
			attemptedMoodKeysRef.current.add(cacheKey);
			setIsLoadingMood(true);
			const queries = [];
			const seenQueries = /* @__PURE__ */ new Set();
			const pushQuery = (q) => {
				const clean = q.replace(/\s+/g, " ").trim();
				if (!clean) return;
				const lower = clean.toLowerCase();
				if (seenQueries.has(lower)) return;
				seenQueries.add(lower);
				queries.push(clean);
			};
			const seeds = recentHistorySeedsRef.current;
			if (homeMood === "All" && seeds.length > 0) seeds.slice(0, 5).forEach((seed, idx) => {
				const cleanTitle = (seed.title || "").replace(/\(.*?\)|\[.*?\]/g, "").replace(/official\s*(music\s*)?video|full\s*video|lyric\s*video/gi, "").trim();
				const primaryArtist = (seed.artist || "").split(/[,&•|]/)[0]?.trim() || "";
				const isValidArtist = primaryArtist.length >= 3 && !/youtube|music artist|official|topic/i.test(primaryArtist);
				if (isValidArtist && cleanTitle) {
					if (idx % 2 === 0) pushQuery(`${cleanTitle} ${primaryArtist} similar songs`);
					else pushQuery(`${primaryArtist} top hit songs ${cleanTitle}`);
				} else if (isValidArtist) pushQuery(`${primaryArtist} hit melody songs`);
				else if (cleanTitle) pushQuery(`${cleanTitle} similar songs`);
			});
			else {
				pushQuery(chip.query);
				pushQuery(`${chip.label} latest superhit hindi punjabi songs`);
			}
			if (queries.length === 0) pushQuery(chip.query);
			Promise.allSettled(queries.map((q) => searchYouTubeSongs(q, controller.signal))).then((outcomes) => {
				if (controller.signal.aborted) return;
				const buckets = [];
				for (const outcome of outcomes) if (outcome.status === "fulfilled" && outcome.value.length > 0) buckets.push(outcome.value);
				if (buckets.length === 0) return;
				const merged = [];
				const seenIds = /* @__PURE__ */ new Set();
				const maxBucketLen = Math.max(...buckets.map((b) => b.length));
				for (let i = 0; i < maxBucketLen && merged.length < 48; i++) for (let b = 0; b < buckets.length && merged.length < 48; b++) {
					const candidate = buckets[b][i];
					if (!candidate?.videoId || seenIds.has(candidate.videoId)) continue;
					seenIds.add(candidate.videoId);
					merged.push(candidate);
				}
				if (merged.length > 0) setMoodTracksCache((prev) => {
					const updated = {
						...prev,
						[cacheKey]: merged
					};
					try {
						const keys = Object.keys(updated);
						const trimmed = keys.length > 6 ? Object.fromEntries(keys.slice(-6).map((k) => [k, updated[k]])) : updated;
						window.sessionStorage?.setItem("kashish_mood_cache_v1", JSON.stringify(trimmed));
					} catch {}
					return updated;
				});
			}).catch(() => {}).finally(() => {
				fetchCompleted = true;
				if (!controller.signal.aborted) {
					setIsLoadingMood(false);
					setIsPullRefreshing(false);
					setPullDistance(0);
					if (pullResetTimerRef.current) {
						clearTimeout(pullResetTimerRef.current);
						pullResetTimerRef.current = null;
					}
				}
			});
		}, 1500);
		return () => {
			window.clearTimeout(timerId);
			controller.abort();
			if (fetchStarted && !fetchCompleted) attemptedMoodKeysRef.current.delete(cacheKey);
		};
	}, [
		homeMood,
		recentHistoryCacheKey,
		pullRefreshNonce
	]);
	const getFilteredHomePools = (0, import_react.useCallback)(() => {
		const activeSeedTrack = currentTrack || recentPlayedTracks[0] || QUICK_PICKS_TRACKS[0];
		const fetchedForMood = moodTracksCache[homeMood === "All" ? recentHistoryCacheKey : homeMood] || moodTracksCache[homeMood] || [];
		const vibeQuickPicks = getVibeMatchedQuickPicks(homeMood, activeSeedTrack, fetchedForMood, userId, recentPlayedTracks);
		if (homeMood === "All") return {
			listenAgain: recentPlayedTracks.length > 0 ? recentPlayedTracks : vibeQuickPicks.slice(0, 12),
			quickPicks: vibeQuickPicks
		};
		return {
			listenAgain: vibeQuickPicks.slice(0, 10),
			quickPicks: vibeQuickPicks
		};
	}, [
		currentTrack,
		homeMood,
		moodTracksCache,
		recentHistoryCacheKey,
		recentPlayedTracks,
		userId
	]);
	const isMelodiesPage = activeTab === "melodies";
	const hasVisitedMelodiesRef = (0, import_react.useRef)(isMelodiesPage);
	if (isMelodiesPage) hasVisitedMelodiesRef.current = true;
	const keepMelodiesUiMounted = hasVisitedMelodiesRef.current;
	const filteredPool = (0, import_react.useMemo)(() => activeResultSection === "discover" ? QUICK_PICKS_TRACKS : activeResultSection === "videos" ? videoTracks : tracks, [
		activeResultSection,
		videoTracks,
		tracks
	]);
	const displayTrack = (0, import_react.useMemo)(() => currentTrack || filteredPool[0] || QUICK_PICKS_TRACKS[0], [currentTrack, filteredPool]);
	const [coverAmbientRgb, setCoverAmbientRgb] = (0, import_react.useState)(() => getDeterministicRgbForTrack(displayTrack.videoId));
	(0, import_react.useEffect)(() => {
		extractDominantCoverColor(displayTrack.videoId, displayTrack.thumbnail, setCoverAmbientRgb);
	}, [displayTrack.videoId, displayTrack.thumbnail]);
	(0, import_react.useEffect)(() => {
		const vid = displayTrack?.videoId;
		if (!vid) return;
		if (displayTrack.mediaType === "video" || displayTrack.catalogSource === "youtube_video" || videoTracks.some((v) => v.videoId === vid)) {
			setVerifiedVideoMap((prev) => prev[vid] === true ? prev : {
				...prev,
				[vid]: true
			});
			return;
		}
		if (verifiedVideoMap[vid] !== void 0) return;
		let cancelled = false;
		const img = new Image();
		img.referrerPolicy = "no-referrer";
		img.onload = () => {
			if (cancelled) return;
			const hasValidVideoStream = img.naturalWidth > 120 && img.naturalHeight > 90;
			setVerifiedVideoMap((prev) => ({
				...prev,
				[vid]: hasValidVideoStream
			}));
		};
		img.onerror = () => {
			if (cancelled) return;
			setVerifiedVideoMap((prev) => ({
				...prev,
				[vid]: false
			}));
		};
		img.src = `https://i.ytimg.com/vi/${vid}/mqdefault.jpg`;
		return () => {
			cancelled = true;
		};
	}, [
		displayTrack.videoId,
		displayTrack.mediaType,
		displayTrack.catalogSource,
		videoTracks,
		verifiedVideoMap
	]);
	const isVideoAvailableForCurrentTrack = Boolean(displayTrack?.videoId && (displayTrack.mediaType === "video" || displayTrack.catalogSource === "youtube_video"));
	(0, import_react.useEffect)(() => {
		if (!isVideoAvailableForCurrentTrack && showVideoViewport) {
			setShowVideoViewport(false);
			showVideoViewportRef.current = false;
		}
	}, [isVideoAvailableForCurrentTrack, showVideoViewport]);
	const [lyricsData, setLyricsData] = (0, import_react.useState)(null);
	const [isLoadingLyrics, setIsLoadingLyrics] = (0, import_react.useState)(false);
	(0, import_react.useEffect)(() => {
		if (!displayTrack?.videoId) return;
		const cached = lyricsCache.get(displayTrack.videoId);
		if (cached) {
			setLyricsData(cached);
			setIsLoadingLyrics(false);
			return;
		}
		const controller = new AbortController();
		setIsLoadingLyrics(true);
		fetchTrackLyrics(displayTrack, controller.signal).then((res) => {
			if (!controller.signal.aborted) setLyricsData(res);
		}).finally(() => {
			if (!controller.signal.aborted) setIsLoadingLyrics(false);
		});
		return () => controller.abort();
	}, [
		displayTrack.videoId,
		displayTrack.title,
		displayTrack.artist
	]);
	const [relatedMoodFilter, setRelatedMoodFilter] = (0, import_react.useState)("context");
	(0, import_react.useEffect)(() => {
		relatedMoodFilterRef.current = relatedMoodFilter;
	}, [relatedMoodFilter]);
	const [relatedTracks, setRelatedTracks] = (0, import_react.useState)(() => getCachedRelatedTracks(displayTrack, "context", userId).tracks);
	(0, import_react.useEffect)(() => {
		relatedTracksRef.current = relatedTracks;
	}, [relatedTracks]);
	const [hasMoreRelated, setHasMoreRelated] = (0, import_react.useState)(true);
	const [isLoadingRelated, setIsLoadingRelated] = (0, import_react.useState)(false);
	const [isMoreLikeThisOpen, setIsMoreLikeThisOpen] = (0, import_react.useState)(false);
	const relatedAbortRef = (0, import_react.useRef)(null);
	const isLoadingMoreRelatedRef = (0, import_react.useRef)(false);
	const hasMoreRelatedRef = (0, import_react.useRef)(true);
	const displayTrackRef = (0, import_react.useRef)(displayTrack);
	const relatedScrollContainerRef = (0, import_react.useRef)(null);
	(0, import_react.useRef)(null);
	(0, import_react.useEffect)(() => {
		displayTrackRef.current = displayTrack;
	}, [displayTrack]);
	const syncRelatedTracksToActiveQueue = (0, import_react.useCallback)((seedTrack, incomingRelated) => {
		if (!incomingRelated.length) return;
		if (activeQueueLabelRef.current !== "RELATED" && customQueueRef.current.length > 1) return;
		const existing = customQueueRef.current;
		const existingContainsSeed = existing.some((t) => t.videoId === seedTrack.videoId);
		const seen = /* @__PURE__ */ new Set([seedTrack.videoId]);
		const prioritizedRelated = [];
		for (const rel of incomingRelated) if (rel?.videoId && !seen.has(rel.videoId)) {
			seen.add(rel.videoId);
			prioritizedRelated.push(rel);
		}
		if (existingContainsSeed && existing.length > 1) {
			for (const ext of existing) if (ext?.videoId && !seen.has(ext.videoId)) {
				seen.add(ext.videoId);
				prioritizedRelated.push(ext);
			}
		}
		const merged = [seedTrack, ...prioritizedRelated];
		customQueueRef.current = merged;
		setCustomQueue(merged);
		activeQueueLabelRef.current = "RELATED";
		setActiveQueueLabel("RELATED");
	}, []);
	(0, import_react.useEffect)(() => {
		const contextTrack = displayTrack;
		if (!contextTrack?.videoId) return;
		if (relatedAbortRef.current) relatedAbortRef.current.abort();
		isLoadingMoreRelatedRef.current = false;
		const cached = getCachedRelatedTracks(contextTrack, relatedMoodFilter, userId);
		setRelatedTracks(cached.tracks);
		setHasMoreRelated(cached.hasMore);
		hasMoreRelatedRef.current = cached.hasMore;
		if (cached.tracks.length > 0) syncRelatedTracksToActiveQueue(contextTrack, cached.tracks);
		if (cached.cursorIndex > 0 && cached.tracks.length >= 12) {
			setIsLoadingRelated(false);
			return;
		}
		const controller = new AbortController();
		relatedAbortRef.current = controller;
		isLoadingMoreRelatedRef.current = true;
		setIsLoadingRelated(true);
		fetchNextRelatedTracksBatch(contextTrack, controller.signal, relatedMoodFilter, userId).then((res) => {
			if (controller.signal.aborted || displayTrackRef.current.videoId !== contextTrack.videoId || relatedMoodFilterRef.current !== relatedMoodFilter) return;
			setRelatedTracks(res.tracks);
			setHasMoreRelated(res.hasMore);
			hasMoreRelatedRef.current = res.hasMore;
			if (res.tracks.length > 0) syncRelatedTracksToActiveQueue(contextTrack, res.tracks);
		}).catch(() => {}).finally(() => {
			if (!controller.signal.aborted && displayTrackRef.current.videoId === contextTrack.videoId && relatedMoodFilterRef.current === relatedMoodFilter) {
				isLoadingMoreRelatedRef.current = false;
				setIsLoadingRelated(false);
			}
		});
		return () => {
			controller.abort();
		};
	}, [
		displayTrack.videoId,
		relatedMoodFilter,
		userId,
		syncRelatedTracksToActiveQueue
	]);
	const loadMoreRelatedTracks = (0, import_react.useCallback)(async () => {
		if (isLoadingMoreRelatedRef.current || !hasMoreRelatedRef.current) return;
		const contextTrack = displayTrackRef.current;
		const activeMood = relatedMoodFilterRef.current;
		if (!contextTrack?.videoId) return;
		const controller = new AbortController();
		relatedAbortRef.current = controller;
		isLoadingMoreRelatedRef.current = true;
		setIsLoadingRelated(true);
		try {
			const res = await fetchNextRelatedTracksBatch(contextTrack, controller.signal, activeMood, userIdRef.current);
			if (!controller.signal.aborted && displayTrackRef.current.videoId === contextTrack.videoId && relatedMoodFilterRef.current === activeMood) {
				setRelatedTracks(res.tracks);
				setHasMoreRelated(res.hasMore);
				hasMoreRelatedRef.current = res.hasMore;
				if (res.tracks.length > 0) syncRelatedTracksToActiveQueue(contextTrack, res.tracks);
			}
		} catch {} finally {
			if (!controller.signal.aborted && displayTrackRef.current.videoId === contextTrack.videoId && relatedMoodFilterRef.current === activeMood) {
				isLoadingMoreRelatedRef.current = false;
				setIsLoadingRelated(false);
			}
		}
	}, []);
	const handleRelatedListScroll = (0, import_react.useCallback)((e) => {
		const el = e.currentTarget;
		if (el.scrollHeight - el.scrollTop - el.clientHeight < 320) loadMoreRelatedTracks();
	}, [loadMoreRelatedTracks]);
	(0, import_react.useEffect)(() => {
		if (!isPlaying || !currentTrack) return;
		const queue = getActivePlaybackQueue();
		if (queue.length < 2) return;
		const curIdx = queue.findIndex((t) => t.videoId === currentTrack.videoId);
		let nextIdx = curIdx >= 0 ? curIdx + 1 : 0;
		if (nextIdx >= queue.length) {
			if (repeatMode === "off") return;
			nextIdx = 0;
		}
		const nextTrack = queue[nextIdx];
		if (!nextTrack || nextTrack.videoId === currentTrack.videoId) return;
		const preloadController = new AbortController();
		const timer = window.setTimeout(() => {
			preloadNextTrackResources(nextTrack, isHighQuality, preloadController.signal);
		}, 2200);
		return () => {
			window.clearTimeout(timer);
			preloadController.abort();
		};
	}, [
		currentTrack,
		isPlaying,
		isHighQuality,
		repeatMode,
		isShuffle,
		customQueue,
		tracks,
		videoTracks,
		getActivePlaybackQueue
	]);
	(0, import_react.useCallback)((subViewName) => {
		if (typeof window === "undefined") return;
		try {
			window.history.pushState({
				tab: "melodies",
				isUnlocked: true,
				kashishMusicSubView: subViewName
			}, "", "#melodies");
		} catch {}
	}, []);
	(0, import_react.useEffect)(() => {
		if (typeof window === "undefined") return;
		window.__kashishConsumeMusicPlayerBack = () => {
			if (activeTab !== "melodies") return false;
			if (trackForPlaylistModal) {
				setTrackForPlaylistModal(null);
				return true;
			}
			if (isCreatePlaylistOpen) {
				setIsCreatePlaylistOpen(false);
				return true;
			}
			if (isEqMenuOpen) {
				setIsEqMenuOpen(false);
				return true;
			}
			if (isSleepMenuOpen) {
				setIsSleepMenuOpen(false);
				return true;
			}
			if (isKashishHubOpen) {
				setIsKashishHubOpen(false);
				return true;
			}
			if (isVideoFullscreen) {
				setIsVideoFullscreen(false);
				return true;
			}
			if (isNowPlayingOpen && isAppleSheetDrawerOpen) {
				setIsAppleSheetDrawerOpen(false);
				return true;
			}
			if (isNowPlayingOpen) {
				setIsNowPlayingOpen(false);
				return true;
			}
			if (isFullSearchOpen) {
				setIsFullSearchOpen(false);
				return true;
			}
			if (isMoreLikeThisOpen) {
				setIsMoreLikeThisOpen(false);
				return true;
			}
			if (isLibraryQueueOpen) {
				setIsLibraryQueueOpen(false);
				return true;
			}
			if (isSearchFocused) {
				setIsSearchFocused(false);
				searchInputRef.current?.blur();
				return true;
			}
			if (ytmView !== "home") {
				setYtmView("home");
				return true;
			}
			return false;
		};
		return () => {
			window.__kashishConsumeMusicPlayerBack = void 0;
		};
	}, [
		activeTab,
		isAppleSheetDrawerOpen,
		isCreatePlaylistOpen,
		isEqMenuOpen,
		isFullSearchOpen,
		isKashishHubOpen,
		isLibraryQueueOpen,
		isMoreLikeThisOpen,
		isNowPlayingOpen,
		isSearchFocused,
		isSleepMenuOpen,
		isVideoFullscreen,
		trackForPlaylistModal,
		ytmView
	]);
	const { listenAgain: homeListenAgain, quickPicks: homeQuickPicks } = (0, import_react.useMemo)(() => getFilteredHomePools(), [getFilteredHomePools]);
	const activeQueueList = (0, import_react.useMemo)(() => computeActivePlaybackQueue(currentTrack, customQueue, relatedTracks, videoTracks, activeResultSection), [
		currentTrack,
		customQueue,
		relatedTracks,
		videoTracks,
		activeResultSection
	]);
	(0, import_react.useMemo)(() => playlists.find((p) => p.id === selectedPlaylistId) || null, [playlists, selectedPlaylistId]);
	const relatedQueueContext = (0, import_react.useMemo)(() => [displayTrack, ...relatedTracks], [displayTrack, relatedTracks]);
	(0, import_react.useEffect)(() => {
		if (!isMelodiesPage || typeof window === "undefined") return;
		if (typeof window.AndroidApp?.nativePreloadTrack !== "function") return;
		const candidates = [];
		const curIdx = currentTrack ? activeQueueList.findIndex((t) => t.videoId === currentTrack.videoId) : -1;
		if (curIdx >= 0 && curIdx + 1 < activeQueueList.length) candidates.push(activeQueueList[curIdx + 1]);
		if (curIdx >= 0 && curIdx + 2 < activeQueueList.length) candidates.push(activeQueueList[curIdx + 2]);
		for (const qp of homeQuickPicks.slice(0, 3)) candidates.push(qp);
		const timers = [];
		let delay = 40;
		const now = Date.now();
		for (const track of candidates) {
			const playableId = getKnownPlayableVideoId(track.videoId);
			if (!playableId) continue;
			if (now - (preloadedNativeIdsRef.current.get(playableId) || 0) <= 12e5) continue;
			preloadedNativeIdsRef.current.set(playableId, now);
			const t = window.setTimeout(() => {
				try {
					window.AndroidApp?.nativePreloadTrack?.(playableId);
				} catch {}
			}, delay);
			timers.push(t);
			delay += 180;
		}
		return () => {
			timers.forEach((t) => window.clearTimeout(t));
		};
	}, [
		isMelodiesPage,
		currentTrack?.videoId,
		homeQuickPicks,
		activeQueueList
	]);
	const musicPlayerDarkThemeVars = (0, import_react.useMemo)(() => ({
		"--ytm-bg": "#08070d",
		"--ytm-surface": "rgba(20, 17, 30, 0.94)",
		"--ytm-surface-elevated": "#191526",
		"--ytm-surface-hover": "rgba(255, 255, 255, 0.1)",
		"--ytm-border": "rgba(255, 255, 255, 0.12)",
		"--ytm-text": "#f8fafc",
		"--ytm-text-muted": "rgba(226, 232, 240, 0.74)",
		"--ytm-accent": "#ff3b6b",
		"--ytm-accent-soft": "rgba(255, 59, 107, 0.22)",
		"--ytm-accent-text": "#ffffff",
		"--ytm-chip-bg": "rgba(255, 255, 255, 0.1)",
		"--ytm-chip-text": "#f1f5f9",
		"--ytm-chip-active-bg": "#ffffff",
		"--ytm-chip-active-text": "#09080f",
		"--ytm-input-bg": "rgba(26, 22, 38, 0.96)",
		"--ytm-sheet-bg": "#14111f",
		"--ytm-backdrop": "rgba(5, 4, 10, 0.86)"
	}), []);
	const dynamicShellDarkGradient = (0, import_react.useMemo)(() => `radial-gradient(130% 72% at 50% -8%, rgba(${coverAmbientRgb}, 0.52) 0%, rgba(${coverAmbientRgb}, 0.22) 38%, rgba(11, 9, 18, 0.96) 72%, #08070d 100%)`, [coverAmbientRgb]);
	const dynamicNowPlayingDarkGradient = (0, import_react.useMemo)(() => `radial-gradient(135% 88% at 50% 4%, rgba(${coverAmbientRgb}, 0.68) 0%, rgba(${coverAmbientRgb}, 0.30) 42%, rgba(10, 8, 16, 0.97) 78%, #07060b 100%)`, [coverAmbientRgb]);
	const dynamicMiniPlayerDarkGradient = (0, import_react.useMemo)(() => `linear-gradient(95deg, rgba(${coverAmbientRgb}, 0.44) 0%, rgba(20, 16, 30, 0.98) 58%, #120f1c 100%)`, [coverAmbientRgb]);
	const dynamicTopBarDarkGradient = (0, import_react.useMemo)(() => `linear-gradient(180deg, rgba(${coverAmbientRgb}, 0.28) 0%, rgba(11, 9, 18, 0.96) 100%)`, [coverAmbientRgb]);
	const handleOpenPlaylistModal = (0, import_react.useCallback)((song) => {
		triggerHaptic(10);
		setTrackForPlaylistModal(song);
	}, []);
	(0, import_react.useEffect)(() => {
		if (typeof window === "undefined") return;
		const paused = isMelodiesPage && (isNowPlayingOpen || isKashishHubOpen || isFullSearchOpen || isSearchFocused);
		window.dispatchEvent(new CustomEvent("kashish-overlay-pause", { detail: { paused } }));
	}, [
		isMelodiesPage,
		isNowPlayingOpen,
		isKashishHubOpen,
		isFullSearchOpen,
		isSearchFocused
	]);
	const [vvLayout, setVvLayout] = (0, import_react.useState)({
		offsetTop: 0,
		height: null
	});
	(0, import_react.useEffect)(() => {
		if (!isMelodiesPage || typeof window === "undefined") return;
		const vv = window.visualViewport;
		const syncVv = () => {
			if (!vv) return;
			const top = Math.max(0, Math.round(vv.offsetTop));
			const h = Math.round(vv.height);
			const isShrunk = (window.innerHeight || h) - h > 110;
			setVvLayout((prev) => {
				const nextHeight = isShrunk ? h : null;
				if (prev.offsetTop === top && prev.height === nextHeight) return prev;
				return {
					offsetTop: top,
					height: nextHeight
				};
			});
		};
		syncVv();
		vv?.addEventListener("resize", syncVv);
		vv?.addEventListener("scroll", syncVv);
		window.addEventListener("resize", syncVv);
		return () => {
			vv?.removeEventListener("resize", syncVv);
			vv?.removeEventListener("scroll", syncVv);
			window.removeEventListener("resize", syncVv);
		};
	}, [isMelodiesPage]);
	const isTopPinnedSheet = isNowPlayingOpen || isKashishHubOpen;
	const isElevatedModalOpen = isEqMenuOpen || isSleepMenuOpen || isCreatePlaylistOpen || isFullSearchOpen || Boolean(trackForPlaylistModal);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		style: isMelodiesPage ? {
			...musicPlayerDarkThemeVars,
			backgroundColor: "#08070d",
			backgroundImage: dynamicShellDarkGradient,
			color: "#f8fafc",
			...vvLayout.offsetTop > 0 ? { top: isTopPinnedSheet ? `${vvLayout.offsetTop}px` : `calc(3.5rem + ${vvLayout.offsetTop}px)` } : {},
			...vvLayout.height !== null ? { height: isTopPinnedSheet ? `${vvLayout.height}px` : `max(240px, calc(${vvLayout.height}px - 3.5rem))` } : {}
		} : void 0,
		className: isMelodiesPage ? isTopPinnedSheet ? "ytm-opaque-dark fixed inset-0 top-0 z-[130] w-screen h-[100dvh] pb-0 flex flex-col overflow-hidden select-none" : isElevatedModalOpen ? "ytm-opaque-dark fixed inset-0 top-[calc(3.5rem+env(safe-area-inset-top,0px))] z-[130] w-full h-[calc(var(--stable-vh,100dvh)-3.5rem-env(safe-area-inset-top,0px))] pb-[calc(3rem+env(safe-area-inset-bottom,0px))] flex flex-col overflow-hidden select-none" : "ytm-opaque-dark fixed inset-0 top-[calc(3.5rem+env(safe-area-inset-top,0px))] z-30 w-full h-[calc(var(--stable-vh,100dvh)-3.5rem-env(safe-area-inset-top,0px))] pb-[calc(3rem+env(safe-area-inset-bottom,0px))] flex flex-col overflow-hidden select-none" : "fixed -top-[9999px] -left-[9999px] w-px h-px overflow-hidden opacity-0 pointer-events-none",
		children: [
			keepMelodiesUiMounted && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				ref: searchContainerRef,
				style: {
					backgroundColor: "#0c0a14",
					backgroundImage: dynamicTopBarDarkGradient,
					borderColor: "var(--ytm-border)"
				},
				className: "shrink-0 z-40 border-b",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
					className: "ytm-header-bare h-14 sm:h-16 px-2.5 sm:px-5 flex items-center justify-between gap-2 sm:gap-3",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						style: {
							backgroundColor: "var(--ytm-input-bg)",
							borderColor: "var(--ytm-border)"
						},
						className: "flex-1 min-w-0 h-10 sm:h-11 pl-3.5 pr-1.5 rounded-full border flex items-center gap-2 transition-colors hover:opacity-95",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							type: "button",
							onClick: () => {
								triggerHaptic(15);
								setIsFullSearchOpen(true);
							},
							style: { color: searchQuery.trim() ? "var(--ytm-text)" : "var(--ytm-text-muted)" },
							className: "flex-1 min-w-0 h-full flex items-center gap-2.5 text-left cursor-pointer active:scale-[0.99]",
							"aria-label": "Open full-screen music search",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, {
								className: "w-4 h-4 shrink-0",
								style: { color: "var(--ytm-accent)" }
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								style: { color: searchQuery.trim() ? "var(--ytm-text)" : "var(--ytm-text-muted)" },
								className: "text-xs sm:text-sm font-medium truncate",
								children: searchQuery.trim() ? searchQuery.trim() : "Search songs, artists, albums..."
							})]
						}), searchQuery.trim() && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: (e) => {
								e.stopPropagation();
								triggerHaptic(12);
								setSearchQuery("");
							},
							"aria-label": "Clear search query",
							style: { color: "var(--ytm-text-muted)" },
							className: "w-10 h-10 rounded-full flex items-center justify-center shrink-0 cursor-pointer hover:opacity-80",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-1 sm:gap-2 shrink-0",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => {
									triggerHaptic(15);
									setIsEqMenuOpen((prev) => !prev);
									setIsSleepMenuOpen(false);
									setIsKashishHubOpen(false);
								},
								style: {
									backgroundColor: isEqMenuOpen || activeEqPreset !== "Flat" ? "var(--ytm-accent-soft)" : "transparent",
									color: isEqMenuOpen || activeEqPreset !== "Flat" ? "var(--ytm-accent)" : "var(--ytm-text-muted)"
								},
								className: "w-10 h-10 rounded-full flex items-center justify-center transition-colors cursor-pointer",
								title: `Equalizer (${activeEqPreset})`,
								"aria-label": "Equalizer",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SlidersVertical, { className: "w-4 h-4 sm:w-4.5 sm:h-4.5" })
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => {
									triggerHaptic(15);
									setIsSleepMenuOpen((prev) => !prev);
									setIsEqMenuOpen(false);
									setIsKashishHubOpen(false);
								},
								style: {
									backgroundColor: sleepRemainingSec !== null ? "var(--ytm-accent-soft)" : "transparent",
									color: sleepRemainingSec !== null ? "var(--ytm-accent)" : "var(--ytm-text-muted)"
								},
								className: "h-10 px-2.5 rounded-full transition-colors cursor-pointer flex items-center justify-center gap-1",
								title: "Sleep Timer",
								"aria-label": "Sleep Timer",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Moon, { className: "w-4 h-4 sm:w-4.5 sm:h-4.5" }), sleepRemainingSec !== null && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "hidden sm:inline text-[10px] font-mono font-bold",
									children: [Math.ceil(sleepRemainingSec / 60), "m"]
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => {
									triggerHaptic(20);
									setIsKashishHubOpen((prev) => !prev);
									setIsSleepMenuOpen(false);
									setIsEqMenuOpen(false);
								},
								style: {
									width: "38px",
									height: "38px",
									minWidth: "38px",
									minHeight: "38px",
									background: "linear-gradient(135deg, var(--ytm-accent), #ec4899, #fbbf24)"
								},
								className: `relative flex items-center justify-center rounded-full p-[1.5px] shadow-md cursor-pointer active:scale-90 transition-transform shrink-0 ${isKashishHubOpen ? "ring-2 ring-[var(--ytm-accent)] scale-105" : ""}`,
								title: `${recipientName}'s Music Library (Playlists, Liked Songs, History)`,
								"aria-label": `${recipientName}'s Music Library`,
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "relative w-full h-full rounded-full overflow-hidden bg-gradient-to-br from-[#2d0a1a] to-[#12040a] flex items-center justify-center",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-4 h-4 text-amber-300 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
										src: "/apple-touch-icon.png",
										alt: `${recipientName} Library`,
										width: 38,
										height: 38,
										style: {
											width: "100%",
											height: "100%",
											objectFit: "cover",
											display: "block",
											position: "absolute",
											inset: 0
										},
										className: "w-full h-full rounded-full object-cover",
										onError: (e) => {
											const target = e.currentTarget;
											if (!target.dataset.step) {
												target.dataset.step = "1";
												target.src = "/pwa-192x192.png";
											} else if (target.dataset.step === "1") {
												target.dataset.step = "2";
												target.src = "/app-icon.png";
											} else if (target.dataset.step === "2") {
												target.dataset.step = "3";
												target.src = "/assets/golden_gaze_logo.svg";
											} else target.style.display = "none";
										}
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									style: {
										backgroundColor: "var(--ytm-accent)",
										borderColor: "var(--ytm-bg)"
									},
									className: "absolute -bottom-0.5 -right-0.5 z-10 w-4 h-4 rounded-full border flex items-center justify-center shadow",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-2.5 h-2.5 text-white" })
								})]
							})
						]
					})]
				})
			}),
			isMelodiesPage && statusNotice && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					backgroundColor: "var(--ytm-surface)",
					borderColor: "var(--ytm-border)",
					color: "var(--ytm-text)"
				},
				className: "border-b px-4 py-1.5 flex items-center justify-between text-xs shrink-0 z-30",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "truncate",
					children: statusNotice
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: () => setStatusNotice(null),
					style: { color: "var(--ytm-text-muted)" },
					className: "ml-2 cursor-pointer",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-3.5 h-3.5" })
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "relative flex-1 min-h-0 flex overflow-hidden",
				children: [keepMelodiesUiMounted && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("main", {
					ref: mainScrollRef,
					style: {
						backgroundColor: "transparent",
						color: "var(--ytm-text)"
					},
					className: "flex-1 min-w-0 h-full overflow-y-auto overflow-x-hidden overscroll-none px-3 sm:px-6 lg:px-8 pt-3 sm:pt-5 pb-4 sm:pb-6 space-y-6",
					children: [ytmView !== "search" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "max-w-6xl mx-auto space-y-6 pb-2",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center gap-2 overflow-x-auto overflow-y-hidden no-scrollbar touch-pan-x pb-1",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											triggerHaptic(16);
											setIsKashishHubOpen(true);
										},
										style: {
											whiteSpace: "nowrap",
											backgroundColor: "var(--ytm-surface)",
											borderColor: "var(--ytm-accent)",
											color: "var(--ytm-text)"
										},
										className: "pl-1.5 pr-3 py-1 rounded-full text-xs sm:text-sm font-bold whitespace-nowrap transition-all cursor-pointer shrink-0 flex items-center gap-2 border shadow-xs",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
											style: {
												width: "22px",
												height: "22px",
												minWidth: "22px",
												minHeight: "22px"
											},
											className: "relative rounded-full overflow-hidden border border-amber-300/80 bg-[#1a0812] flex items-center justify-center shrink-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-3 h-3 text-amber-300" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
												src: "/apple-touch-icon.png",
												alt: "Library",
												width: 22,
												height: 22,
												style: {
													width: "100%",
													height: "100%",
													objectFit: "cover",
													display: "block",
													position: "absolute",
													inset: 0
												},
												onError: (e) => {
													const target = e.currentTarget;
													if (!target.dataset.step) {
														target.dataset.step = "1";
														target.src = "/pwa-192x192.png";
													} else if (target.dataset.step === "1") {
														target.dataset.step = "2";
														target.src = "/assets/golden_gaze_logo.svg";
													} else target.style.display = "none";
												}
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Library" })]
									}),
									HOME_MOOD_CHIPS.map((chip) => {
										const isActive = homeMood === chip.id;
										return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => {
												triggerHaptic(12);
												setHomeMood(chip.id);
											},
											style: {
												whiteSpace: "nowrap",
												backgroundColor: isActive ? "var(--ytm-chip-active-bg)" : "var(--ytm-chip-bg)",
												color: isActive ? "var(--ytm-chip-active-text)" : "var(--ytm-chip-text)",
												borderColor: isActive ? "var(--ytm-chip-active-bg)" : "var(--ytm-border)"
											},
											className: "px-3.5 py-1.5 rounded-xl border text-xs sm:text-sm font-semibold whitespace-nowrap transition-all cursor-pointer shrink-0",
											children: chip.label
										}, chip.id);
									}),
									isLoadingMood && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										style: { color: "var(--ytm-text-muted)" },
										className: "flex items-center gap-1.5 text-xs pl-2 shrink-0 whitespace-nowrap",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, {
											className: "w-3.5 h-3.5 animate-spin shrink-0",
											style: { color: "var(--ytm-accent)" }
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "whitespace-nowrap",
											children: "Updating..."
										})]
									})
								]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
								className: "space-y-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-end justify-between gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "min-w-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-[11px] font-semibold uppercase tracking-wider truncate",
											children: homeMood === "All" ? "Jump back in" : `${homeMood} mix`
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
											style: { color: "var(--ytm-text)" },
											className: "text-lg sm:text-2xl font-extrabold tracking-tight truncate",
											children: "Listen again"
										})]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										onClick: () => {
											if (homeListenAgain.length > 0) handleSelectTrack(homeListenAgain[0], homeListenAgain, `LISTEN_AGAIN_${homeMood.toUpperCase()}`, true);
										},
										style: {
											borderColor: "var(--ytm-border)",
											color: "var(--ytm-text)",
											backgroundColor: "var(--ytm-surface)"
										},
										className: "px-3 py-1 rounded-full border text-xs font-semibold whitespace-nowrap shrink-0 transition-colors cursor-pointer",
										children: "Play all"
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoListenAgainRow, {
									tracks: homeListenAgain,
									currentTrackId: displayTrack.videoId,
									isPlaying,
									favoriteIds,
									queueLabel: `LISTEN_AGAIN_${homeMood.toUpperCase()}`,
									onPreCue: handlePreCueTrack,
									onSelect: handleSelectTrack,
									onToggleFavorite: handleToggleFavorite
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
								className: "space-y-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-end justify-between gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "min-w-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-[11px] font-semibold uppercase tracking-wider truncate",
											children: homeMood === "All" && recentHistorySeeds.length > 0 ? recentHistorySeeds.length > 1 ? `Based on your last ${recentHistorySeeds.length} played songs` : `Based on "${recentHistorySeeds[0].title}" & recent plays` : "Start radio from a song"
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
											style: { color: "var(--ytm-text)" },
											className: "text-lg sm:text-2xl font-extrabold tracking-tight truncate",
											children: "Quick picks"
										})]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										onClick: () => {
											if (homeQuickPicks.length > 0) handleSelectTrack(homeQuickPicks[0], homeQuickPicks, `QUICK_PICKS_${homeMood.toUpperCase()}`, true);
										},
										style: {
											borderColor: "var(--ytm-border)",
											color: "var(--ytm-text)",
											backgroundColor: "var(--ytm-surface)"
										},
										className: "px-3 py-1 rounded-full border text-xs font-semibold whitespace-nowrap shrink-0 transition-colors cursor-pointer",
										children: "Play all"
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoQuickPicksGrid, {
									tracks: homeQuickPicks,
									currentTrackId: displayTrack.videoId,
									isPlaying,
									favoriteIds,
									queueLabel: `QUICK_PICKS_${homeMood.toUpperCase()}`,
									isLoadingSkeleton: isLoadingMood && !moodTracksCache[homeMood === "All" ? recentHistoryCacheKey : homeMood]?.length && homeQuickPicks.length === 0,
									onPreCue: handlePreCueTrack,
									onSelect: handleSelectTrack,
									onToggleFavorite: handleToggleFavorite
								})]
							})
						]
					}), ytmView === "search" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "max-w-6xl mx-auto space-y-5 pb-6",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex flex-wrap items-center justify-between gap-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center gap-2.5",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										onClick: () => setYtmView("home"),
										style: {
											backgroundColor: "var(--ytm-surface)",
											borderColor: "var(--ytm-border)",
											color: "var(--ytm-text)"
										},
										className: "px-3 py-1.5 rounded-full border text-xs font-bold cursor-pointer transition-colors",
										children: "← Back"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-[11px] font-semibold uppercase tracking-wider",
										children: "Music Catalog"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
										style: { color: "var(--ytm-text)" },
										className: "text-lg sm:text-xl font-extrabold",
										children: searchQuery.trim() ? `Results for "${searchQuery.trim()}"` : "Featured Search Results"
									})] })]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "flex items-center gap-2 p-1 rounded-full border",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											setActiveResultSection("songs");
											activeResultSectionRef.current = "songs";
										},
										style: {
											backgroundColor: activeResultSection !== "videos" ? "var(--ytm-accent)" : "transparent",
											color: activeResultSection !== "videos" ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)"
										},
										className: "px-3.5 py-1.5 rounded-full text-xs font-bold flex items-center gap-1.5 cursor-pointer transition-colors",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Music, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
											"Songs (",
											tracks.length,
											")"
										] })]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											setActiveResultSection("videos");
											activeResultSectionRef.current = "videos";
										},
										style: {
											backgroundColor: activeResultSection === "videos" ? "var(--ytm-accent)" : "transparent",
											color: activeResultSection === "videos" ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)"
										},
										className: "px-3.5 py-1.5 rounded-full text-xs font-bold flex items-center gap-1.5 cursor-pointer transition-colors",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Film, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
											"Videos (",
											videoTracks.length,
											")"
										] })]
									})]
								})]
							}),
							searchError && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								style: {
									backgroundColor: "var(--ytm-surface)",
									borderColor: "var(--ytm-accent)",
									color: "var(--ytm-text)"
								},
								className: "p-4 rounded-2xl border flex items-center justify-between gap-3 text-xs",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: searchError }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									onClick: () => void runSearch(searchQuery || "Bollywood hits", false),
									style: {
										backgroundColor: "var(--ytm-accent)",
										color: "var(--ytm-accent-text)"
									},
									className: "px-3 py-1.5 rounded-full font-bold flex items-center gap-1 cursor-pointer shrink-0",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RotateCcw, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Retry" })]
								})]
							}),
							activeResultSection === "videos" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4",
								children: videoTracks.map((vid) => {
									const isCurrent = displayTrack.videoId === vid.videoId;
									return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										onClick: () => {
											setShowVideoViewport(true);
											showVideoViewportRef.current = true;
											setIsNowPlayingOpen(true);
											handleSelectTrack({
												...vid,
												mediaType: "video",
												catalogSource: "youtube_video"
											}, videoTracks, "VIDEOS");
										},
										style: {
											backgroundColor: "var(--ytm-surface)",
											borderColor: isCurrent ? "var(--ytm-accent)" : "var(--ytm-border)"
										},
										className: "group rounded-2xl border p-2.5 transition-all cursor-pointer",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "relative w-full aspect-square rounded-xl overflow-hidden bg-[#120f1c] mb-2.5",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)(HighResThumbnail, {
													videoId: vid.videoId,
													rawThumbnail: vid.thumbnail,
													alt: vid.title,
													aspect: "square",
													size: "md",
													className: "w-full h-full object-cover group-hover:scale-105 transition-transform"
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: "absolute inset-0 bg-black/35 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity",
													children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														style: { backgroundColor: "var(--ytm-accent)" },
														className: "w-10 h-10 rounded-full text-white flex items-center justify-center shadow-lg",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-5 h-5 fill-white ml-0.5" })
													})
												}),
												vid.durationText && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
													className: "absolute bottom-2 right-2 px-1.5 py-0.5 rounded bg-black/80 text-[10px] font-mono text-white",
													children: vid.durationText
												})
											]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "px-1 pb-0.5 min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												style: { color: "var(--ytm-text)" },
												title: vid.title,
												className: "text-xs sm:text-sm font-bold line-clamp-1 break-words",
												children: vid.title
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												style: { color: "var(--ytm-text-muted)" },
												title: vid.artist,
												className: "text-[11px] line-clamp-2 break-words leading-tight mt-0.5",
												children: vid.artist
											})]
										})]
									}, `vid-${vid.videoId}`);
								})
							}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								style: {
									backgroundColor: "var(--ytm-surface)",
									borderColor: "var(--ytm-border)"
								},
								className: "border rounded-2xl p-2 sm:p-3 space-y-0.5",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
									tracks,
									queueLabel: "SEARCH_RESULTS",
									currentTrackId: displayTrack.videoId,
									isPlaying,
									favoriteIds,
									onPreCue: handlePreCueTrack,
									onSelect: handleSelectTrack,
									onToggleFavorite: handleToggleFavorite,
									onOpenPlaylistModal: handleOpenPlaylistModal,
									onAddToQueue: handleAddTrackToQueue,
									onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
									onMoveQueueItem: handleMoveQueueItem,
									onRemoveFromQueue: handleRemoveFromQueue
								})
							})
						]
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					onTouchStart: (e) => {
						if (!isMelodiesPage || !isNowPlayingOpen || e.touches.length !== 1) return;
						const target = e.target;
						if (target?.closest("input[type=\"range\"], [data-no-swipe-down]")) return;
						if (target?.closest(".overflow-y-auto, [data-vertical-scroll]")) return;
						const t = e.touches[0];
						const now = performance.now();
						nowPlayingSwipeRef.current = {
							active: true,
							startX: t.clientX,
							startY: t.clientY,
							lastY: t.clientY,
							startT: now,
							lastT: now,
							vy: 0
						};
					},
					onTouchMove: (e) => {
						const st = nowPlayingSwipeRef.current;
						if (!st.active || e.touches.length !== 1) return;
						const t = e.touches[0];
						const dy = t.clientY - st.startY;
						const dx = Math.abs(t.clientX - st.startX);
						if (!isNowPlayingDragging && (dy < -10 || dx > 22 && dx > Math.max(8, dy) * 1.15)) {
							st.active = false;
							setNowPlayingDragY(0);
							setIsNowPlayingDragging(false);
							return;
						}
						if (dy > 6 && dy > dx * 1.15) {
							const now = performance.now();
							const dt = Math.max(8, now - st.lastT);
							st.vy = (t.clientY - st.lastY) / dt;
							st.lastY = t.clientY;
							st.lastT = now;
							setIsNowPlayingDragging(true);
							setNowPlayingDragY(Math.min(260, dy * .85));
						}
					},
					onTouchEnd: () => {
						const st = nowPlayingSwipeRef.current;
						const finalDy = nowPlayingDragY;
						const finalVy = st.vy;
						st.active = false;
						setIsNowPlayingDragging(false);
						setNowPlayingDragY(0);
						if (finalDy >= 85 || finalDy >= 36 && finalVy >= .42) {
							triggerHaptic(14);
							setIsNowPlayingOpen(false);
						}
					},
					onTouchCancel: () => {
						nowPlayingSwipeRef.current.active = false;
						setIsNowPlayingDragging(false);
						setNowPlayingDragY(0);
					},
					style: isMelodiesPage && isNowPlayingOpen ? {
						...musicPlayerDarkThemeVars,
						backgroundColor: "#07060b",
						backgroundImage: dynamicNowPlayingDarkGradient,
						color: "#f8fafc",
						transform: nowPlayingDragY > 0 ? `translate3d(0, ${nowPlayingDragY}px, 0)` : void 0,
						transition: isNowPlayingDragging ? "none" : "transform 220ms cubic-bezier(0.22, 1, 0.36, 1)"
					} : void 0,
					className: isMelodiesPage && isNowPlayingOpen ? "ytm-opaque-dark fixed inset-0 z-[130] w-screen h-[var(--stable-vh,100dvh)] pt-[max(0.5rem,env(safe-area-inset-top,0px))] pb-[max(0.5rem,env(safe-area-inset-bottom,0px))] flex flex-col overflow-hidden opacity-100 pointer-events-auto liquid-sheet-in" : "fixed -top-[9999px] -left-[9999px] w-px h-px opacity-0 pointer-events-none overflow-hidden z-[-1]",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "w-full max-w-xl mx-auto flex-1 min-h-0 flex flex-col justify-between overflow-hidden px-4 sm:px-8 pt-1.5 pb-2",
						children: [
							isMelodiesPage && isNowPlayingOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full flex flex-col items-center shrink-0 pb-1 z-20",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => setIsNowPlayingOpen(false),
									"aria-label": "Minimize Now Playing",
									className: "py-1 px-6 cursor-pointer group focus:outline-none",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										style: {
											backgroundColor: "var(--ytm-text-muted)",
											opacity: .45
										},
										className: "w-10 h-1.5 rounded-full group-hover:opacity-80 transition-opacity"
									})
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "w-full flex items-center justify-between gap-2 mt-0.5",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => setIsNowPlayingOpen(false),
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)",
												color: "var(--ytm-text)"
											},
											className: "w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer transition-all active:scale-90 shrink-0",
											title: "Minimize player",
											"aria-label": "Minimize player",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronDown, { className: "w-5 h-5" })
										}),
										isVideoAvailableForCurrentTrack ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)"
											},
											className: "flex items-center border rounded-full p-1 shadow-lg",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: () => {
													if (showVideoViewport) handleToggleVideoViewport();
												},
												style: {
													backgroundColor: !showVideoViewport ? "var(--ytm-chip-active-bg)" : "transparent",
													color: !showVideoViewport ? "var(--ytm-chip-active-text)" : "var(--ytm-text-muted)"
												},
												className: "flex items-center gap-1.5 px-4 py-1.5 rounded-full text-xs font-bold transition-all cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Music, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Song" })]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: () => {
													if (!showVideoViewport) handleToggleVideoViewport();
												},
												style: {
													backgroundColor: showVideoViewport ? "var(--ytm-chip-active-bg)" : "transparent",
													color: showVideoViewport ? "var(--ytm-chip-active-text)" : "var(--ytm-text-muted)"
												},
												className: "flex items-center gap-1.5 px-4 py-1.5 rounded-full text-xs font-bold transition-all cursor-pointer",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Film, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Video" })]
											})]
										}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "flex-1" }),
										/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center gap-1.5 sm:gap-2 shrink-0",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													type: "button",
													onClick: () => {
														triggerHaptic(15);
														setIsEqMenuOpen(true);
													},
													style: activeEqPreset !== "Flat" ? {
														backgroundColor: "var(--ytm-accent-soft)",
														color: "var(--ytm-accent)",
														borderColor: "var(--ytm-accent)"
													} : {
														backgroundColor: "var(--ytm-surface)",
														color: "var(--ytm-text)",
														borderColor: "var(--ytm-border)"
													},
													className: "relative w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer transition-all active:scale-90 shrink-0",
													title: `Studio Equalizer (${activeEqPreset})`,
													"aria-label": "Studio Equalizer",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(SlidersVertical, { className: "w-4 h-4" }), activeEqPreset !== "Flat" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
														style: { backgroundColor: "var(--ytm-accent)" },
														className: "absolute -top-0.5 -right-0.5 w-2.5 h-2.5 rounded-full border border-white/60"
													})]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: () => setTrackForPlaylistModal(displayTrack),
													style: {
														backgroundColor: "var(--ytm-surface)",
														borderColor: "var(--ytm-border)",
														color: "var(--ytm-text)"
													},
													className: "w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer transition-all active:scale-90 shrink-0",
													title: "Add to playlist",
													"aria-label": "Add to playlist",
													children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "w-5 h-5" })
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													type: "button",
													onClick: () => {
														triggerHaptic(20);
														setIsKashishHubOpen(true);
													},
													style: {
														width: "36px",
														height: "36px",
														minWidth: "36px",
														minHeight: "36px"
													},
													className: "relative flex items-center justify-center rounded-full p-[1.5px] bg-gradient-to-tr from-[#ff0033] via-pink-500 to-amber-300 shadow-[0_0_12px_rgba(255,0,51,0.4)] cursor-pointer active:scale-90 transition-transform shrink-0",
													title: `${recipientName}'s Music Library`,
													"aria-label": `${recipientName}'s Music Library`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
														className: "relative w-full h-full rounded-full overflow-hidden bg-gradient-to-br from-[#2d0a1a] to-[#12040a] flex items-center justify-center",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-4 h-4 text-amber-300 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
															src: "/apple-touch-icon.png",
															alt: `${recipientName} Library`,
															width: 36,
															height: 36,
															style: {
																width: "100%",
																height: "100%",
																objectFit: "cover",
																display: "block",
																position: "absolute",
																inset: 0
															},
															className: "w-full h-full rounded-full object-cover",
															onError: (e) => {
																const target = e.currentTarget;
																if (!target.dataset.step) {
																	target.dataset.step = "1";
																	target.src = "/pwa-192x192.png";
																} else if (target.dataset.step === "1") {
																	target.dataset.step = "2";
																	target.src = "/app-icon.png";
																} else if (target.dataset.step === "2") {
																	target.dataset.step = "3";
																	target.src = "/assets/golden_gaze_logo.svg";
																} else target.style.display = "none";
															}
														})]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
														style: { backgroundColor: "var(--ytm-accent)" },
														className: "absolute -bottom-0.5 -right-0.5 z-10 w-3.5 h-3.5 rounded-full border border-black/40 flex items-center justify-center",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-2 h-2 text-white" })
													})]
												})
											]
										})
									]
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								ref: videoContainerRef,
								onMouseMove: resetVideoControlsTimer,
								onTouchStart: resetVideoControlsTimer,
								onClick: resetVideoControlsTimer,
								className: isMelodiesPage && isNowPlayingOpen && showVideoViewport && isVideoAvailableForCurrentTrack && displayTrack ? `relative w-full aspect-video ${isVideoFullscreen ? "fixed inset-0 z-50 w-screen h-screen max-h-none rounded-none" : isAppleSheetDrawerOpen ? "max-h-[18dvh] rounded-2xl shadow-xl my-1" : "max-h-[32dvh] sm:max-h-[36dvh] rounded-2xl shadow-[0_24px_50px_rgba(0,0,0,0.45)] my-1.5"} overflow-hidden bg-black shrink-0 mx-auto group select-none transition-all duration-300` : "fixed -top-[9999px] -left-[9999px] w-px h-px opacity-0 pointer-events-none overflow-hidden z-[-1]",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									id: "kashish-yt-iframe-wrapper",
									style: isMelodiesPage && isNowPlayingOpen && showVideoViewport && isVideoAvailableForCurrentTrack && displayTrack ? {
										position: "absolute",
										top: "-14%",
										left: "-2%",
										width: "104%",
										height: "128%"
									} : {
										position: "relative",
										width: "100%",
										height: "100%"
									},
									className: "overflow-hidden pointer-events-none"
								}), isMelodiesPage && isNowPlayingOpen && showVideoViewport && isVideoAvailableForCurrentTrack && displayTrack && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										onClick: (e) => {
											e.stopPropagation();
											resetVideoControlsTimer();
											setIsVideoQualityOpen(false);
											handleTogglePlayPause();
										},
										className: "absolute inset-0 z-10 cursor-pointer",
										"aria-label": "Toggle video playback"
									}),
									isBuffering && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "absolute inset-0 z-10 flex items-center justify-center bg-black/40 pointer-events-none",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-8 h-8 text-white animate-spin" })
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: `absolute bottom-3 right-3 z-20 flex items-center gap-2 transition-opacity ${showVideoControls ? "opacity-100" : "opacity-0 pointer-events-none"}`,
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: (e) => {
												e.stopPropagation();
												handleToggleFullscreen();
											},
											className: "p-2 rounded-full bg-black/75 text-white hover:bg-black cursor-pointer",
											title: "Toggle Fullscreen",
											children: isVideoFullscreen ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Minimize2, { className: "w-4 h-4" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Maximize2, { className: "w-4 h-4" })
										})
									})
								] })]
							}),
							isMelodiesPage && isNowPlayingOpen && !isAppleSheetDrawerOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex-1 min-h-0 flex flex-col justify-evenly py-1 overflow-hidden",
								children: [
									(!showVideoViewport || !isVideoAvailableForCurrentTrack) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "w-full flex items-center justify-center my-auto py-1",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											onClick: handleTogglePlayPause,
											style: { backgroundColor: "#14111f" },
											className: `relative w-[min(76vw,36dvh)] sm:w-[min(76vw,40dvh)] max-w-[320px] aspect-square rounded-[24px] overflow-hidden cursor-pointer transition-all duration-500 ease-[cubic-bezier(0.32,0.72,0,1)] ${isPlaying ? "scale-100 shadow-[0_24px_50px_rgba(0,0,0,0.72)] ring-1 ring-white/15" : "scale-[0.88] opacity-90 shadow-[0_12px_28px_rgba(0,0,0,0.45)] ring-1 ring-white/10"}`,
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HighResThumbnail, {
												videoId: displayTrack.videoId,
												rawThumbnail: displayTrack.thumbnail,
												alt: displayTrack.title,
												aspect: "square",
												size: "lg",
												loading: "eager",
												className: "w-full h-full object-cover"
											})
										})
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "w-full flex items-center justify-between gap-3 pt-1",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0 flex-1 overflow-hidden pr-1",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												style: { color: "var(--ytm-text)" },
												title: displayTrack.title,
												className: "block text-lg sm:text-2xl font-bold tracking-tight line-clamp-2 break-words leading-snug",
												children: displayTrack.title
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												style: { color: "var(--ytm-text-muted)" },
												title: displayTrack.artist,
												className: "block text-xs sm:text-base font-medium line-clamp-2 break-words leading-tight mt-0.5",
												children: displayTrack.artist
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center gap-2 shrink-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: () => handleToggleFavorite(displayTrack),
												style: {
													backgroundColor: "var(--ytm-surface)",
													borderColor: "var(--ytm-border)",
													color: "var(--ytm-text)"
												},
												className: "w-9 h-9 sm:w-10 sm:h-10 rounded-full border flex items-center justify-center cursor-pointer active:scale-90 transition-transform",
												title: "Favorite song",
												"aria-label": "Favorite song",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: `w-4.5 h-4.5 ${favoriteIds.has(displayTrack.videoId) ? "fill-[#fa2d48] text-[#fa2d48]" : ""}` })
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: () => setTrackForPlaylistModal(displayTrack),
												style: {
													backgroundColor: "var(--ytm-surface)",
													borderColor: "var(--ytm-border)",
													color: "var(--ytm-text)"
												},
												className: "w-9 h-9 sm:w-10 sm:h-10 rounded-full border flex items-center justify-center cursor-pointer active:scale-90 transition-transform",
												title: "Add to playlist",
												"aria-label": "Add to playlist",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FolderPlus, { className: "w-4.5 h-4.5" })
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "w-full pt-1",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(PlayerProgressBar, {
											variant: "apple",
											getPlaybackMetrics,
											onSeekTo: handleSeekTo,
											isPlaying,
											trackId: displayTrack.videoId,
											fallbackDurationSec: displayTrack.durationSeconds || 215,
											accentColor: "rgba(255,255,255,0.96)",
											trackBg: "rgba(255,255,255,0.22)",
											textColor: "rgba(255,255,255,0.72)"
										})
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "w-full flex items-center justify-between px-2 sm:px-6 py-1",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: handleToggleShuffle,
												style: {
													backgroundColor: isShuffle ? "var(--ytm-accent-soft)" : "transparent",
													color: isShuffle ? "var(--ytm-accent)" : "var(--ytm-text-muted)"
												},
												className: "p-2 rounded-full transition-all cursor-pointer active:scale-90",
												title: isShuffle ? "Shuffle On" : "Shuffle Off",
												"aria-label": "Toggle shuffle",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Shuffle, { className: "w-5 h-5" })
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: playPrevTrack,
												style: { color: "var(--ytm-text)" },
												className: "p-2.5 rounded-full active:scale-90 transition-all cursor-pointer",
												title: "Previous",
												"aria-label": "Previous track",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SkipBack, { className: "w-7 h-7 sm:w-8 sm:h-8 fill-current" })
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: handleTogglePlayPause,
												style: {
													backgroundColor: "rgba(255,255,255,0.16)",
													color: "#ffffff"
												},
												className: "w-14 h-14 sm:w-16 sm:h-16 rounded-full flex items-center justify-center shadow-lg ring-1 ring-white/20 active:scale-90 transition-all cursor-pointer",
												title: isPlaying ? "Pause" : "Play",
												"aria-label": isPlaying ? "Pause" : "Play",
												children: isBuffering ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-8 h-8 animate-spin" }) : isPlaying ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Pause, { className: "w-8 h-8 sm:w-9 sm:h-9 fill-current" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-8 h-8 sm:w-9 sm:h-9 fill-current ml-1" })
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: playNextTrack,
												style: { color: "var(--ytm-text)" },
												className: "p-2.5 rounded-full active:scale-90 transition-all cursor-pointer",
												title: "Next",
												"aria-label": "Next track",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SkipForward, { className: "w-7 h-7 sm:w-8 sm:h-8 fill-current" })
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: handleToggleRepeat,
												style: {
													backgroundColor: repeatMode !== "off" ? "var(--ytm-accent-soft)" : "transparent",
													color: repeatMode !== "off" ? "var(--ytm-accent)" : "var(--ytm-text-muted)"
												},
												className: "p-2 rounded-full transition-all cursor-pointer active:scale-90",
												title: `Repeat: ${repeatMode}`,
												"aria-label": "Toggle repeat mode",
												children: repeatMode === "one" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Repeat1, { className: "w-5 h-5" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Repeat, { className: "w-5 h-5" })
											})
										]
									})
								]
							}),
							isMelodiesPage && isNowPlayingOpen && isAppleSheetDrawerOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex-1 min-h-0 flex flex-col overflow-hidden pt-1",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: { borderColor: "var(--ytm-border)" },
									className: "w-full flex items-center justify-between gap-3 pb-2.5 border-b shrink-0",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => setIsAppleSheetDrawerOpen(false),
										className: "flex items-center gap-3 min-w-0 flex-1 text-left cursor-pointer group",
										title: "Return to full artwork player",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											style: { backgroundColor: "var(--ytm-surface)" },
											className: "relative w-11 h-11 aspect-square rounded-xl overflow-hidden shadow-md ring-1 ring-white/10 shrink-0 group-hover:scale-105 transition-transform",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HighResThumbnail, {
												videoId: displayTrack.videoId,
												rawThumbnail: displayTrack.thumbnail,
												alt: displayTrack.title,
												aspect: "square",
												size: "sm",
												className: "w-full h-full object-cover"
											})
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0 flex-1 overflow-hidden",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												style: { color: "var(--ytm-text)" },
												className: "block text-sm sm:text-base font-bold truncate whitespace-nowrap",
												children: displayTrack.title
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												style: { color: "var(--ytm-text-muted)" },
												className: "block text-xs truncate whitespace-nowrap",
												children: displayTrack.artist
											})]
										})]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center gap-1.5 shrink-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: handleTogglePlayPause,
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)",
												color: "var(--ytm-text)"
											},
											className: "w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer active:scale-90 transition-all",
											"aria-label": isPlaying ? "Pause" : "Play",
											children: isBuffering ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-4 h-4 animate-spin" }) : isPlaying ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Pause, { className: "w-4 h-4 fill-current" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-4 h-4 fill-current ml-0.5" })
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: playNextTrack,
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)",
												color: "var(--ytm-text)"
											},
											className: "w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer active:scale-90 transition-all",
											"aria-label": "Next track",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SkipForward, { className: "w-4 h-4 fill-current" })
										})]
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex-1 min-h-0 flex flex-col overflow-hidden pt-2",
									children: [
										nowPlayingTab === "upnext" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex-1 min-h-0 flex flex-col overflow-hidden",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "shrink-0 py-1.5 text-xs flex items-center justify-between",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
													style: { color: "var(--ytm-text)" },
													className: "font-bold tracking-tight",
													children: ["Up Next • ", activeQueueList.length]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex items-center gap-1.5",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
														type: "button",
														onClick: handleToggleShuffle,
														style: {
															backgroundColor: isShuffle ? "var(--ytm-chip-active-bg)" : "var(--ytm-surface)",
															color: isShuffle ? "var(--ytm-chip-active-text)" : "var(--ytm-text-muted)"
														},
														className: "px-2.5 py-1 rounded-lg text-[11px] font-semibold flex items-center gap-1 cursor-pointer transition-colors",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Shuffle, { className: "w-3 h-3" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Shuffle" })]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
														type: "button",
														onClick: handleToggleRepeat,
														style: {
															backgroundColor: repeatMode !== "off" ? "var(--ytm-chip-active-bg)" : "var(--ytm-surface)",
															color: repeatMode !== "off" ? "var(--ytm-chip-active-text)" : "var(--ytm-text-muted)"
														},
														className: "px-2.5 py-1 rounded-lg text-[11px] font-semibold flex items-center gap-1 cursor-pointer transition-colors",
														children: [repeatMode === "one" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Repeat1, { className: "w-3 h-3" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Repeat, { className: "w-3 h-3" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Repeat" })]
													})]
												})]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "flex-1 min-h-0 overflow-y-auto overscroll-contain touch-pan-y py-1.5 pb-4 space-y-1",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
													tracks: activeQueueList,
													queueLabel: activeQueueLabel,
													currentTrackId: displayTrack.videoId,
													isPlaying,
													favoriteIds,
													showQueueControls: true,
													onPreCue: handlePreCueTrack,
													onSelect: handleSelectTrack,
													onToggleFavorite: handleToggleFavorite,
													onOpenPlaylistModal: handleOpenPlaylistModal,
													onAddToQueue: handleAddTrackToQueue,
													onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
													onMoveQueueItem: handleMoveQueueItem,
													onRemoveFromQueue: handleRemoveFromQueue
												})
											})]
										}),
										nowPlayingTab === "lyrics" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "flex-1 min-h-0 overflow-y-auto overscroll-contain touch-pan-y py-3 pb-6 space-y-4",
											children: isLoadingLyrics ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												style: { color: "var(--ytm-text-muted)" },
												className: "h-40 flex flex-col items-center justify-center gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, {
													className: "w-6 h-6 animate-spin",
													style: { color: "var(--ytm-accent)" }
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
													className: "text-xs",
													children: [
														"Loading lyrics for ",
														displayTrack.title,
														"..."
													]
												})]
											}) : lyricsData?.plainLyrics ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "space-y-3",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													style: {
														color: "var(--ytm-text-muted)",
														borderColor: "var(--ytm-border)"
													},
													className: "flex items-center justify-between gap-2 text-[11px] border-b pb-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
														className: "truncate",
														children: displayTrack.title
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
														className: "whitespace-nowrap shrink-0",
														children: ["Source: ", lyricsData.source]
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("pre", {
													style: { color: "var(--ytm-text)" },
													className: "whitespace-pre-wrap font-sans text-lg sm:text-xl font-bold leading-relaxed tracking-tight",
													children: lyricsData.plainLyrics
												})]
											}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												style: { color: "var(--ytm-text-muted)" },
												className: "h-40 flex flex-col items-center justify-center text-center text-sm font-medium",
												children: "Lyrics unavailable for this track."
											})
										}),
										nowPlayingTab === "related" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex-1 min-h-0 flex flex-col overflow-hidden",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "shrink-0 py-1.5 flex items-center gap-1.5 overflow-x-auto overflow-y-hidden no-scrollbar touch-pan-x",
												children: RELATED_MOOD_CHIPS.map((chip) => {
													const active = relatedMoodFilter === chip.id;
													return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
														type: "button",
														onClick: () => setRelatedMoodFilter(chip.id),
														style: {
															whiteSpace: "nowrap",
															backgroundColor: active ? "var(--ytm-chip-active-bg)" : "var(--ytm-chip-bg)",
															color: active ? "var(--ytm-chip-active-text)" : "var(--ytm-chip-text)"
														},
														className: "px-3 py-1 rounded-full text-[11px] font-semibold whitespace-nowrap cursor-pointer transition-colors flex items-center gap-1 shrink-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: "shrink-0",
															children: chip.emoji
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: "whitespace-nowrap",
															children: chip.name
														})]
													}, chip.id);
												})
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												ref: relatedScrollContainerRef,
												onScroll: handleRelatedListScroll,
												className: "flex-1 min-h-0 overflow-y-auto overscroll-contain touch-pan-y py-1.5 pb-4 space-y-1",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
													tracks: relatedTracks,
													queueContext: relatedQueueContext,
													queueLabel: "RELATED",
													currentTrackId: displayTrack.videoId,
													isPlaying,
													favoriteIds,
													onPreCue: handlePreCueTrack,
													onSelect: handleSelectTrack,
													onToggleFavorite: handleToggleFavorite,
													onOpenPlaylistModal: handleOpenPlaylistModal,
													onAddToQueue: handleAddTrackToQueue,
													onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
													onMoveQueueItem: handleMoveQueueItem,
													onRemoveFromQueue: handleRemoveFromQueue
												}), isLoadingRelated && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													style: { color: "var(--ytm-text-muted)" },
													className: "py-3 flex items-center justify-center gap-2 text-xs",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, {
														className: "w-4 h-4 animate-spin",
														style: { color: "var(--ytm-accent)" }
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Finding more related songs..." })]
												})]
											})]
										})
									]
								})]
							}),
							isMelodiesPage && isNowPlayingOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								style: { borderColor: "var(--ytm-border)" },
								className: "w-full grid grid-cols-3 gap-2 pt-2 pb-1 shrink-0 border-t z-20",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											triggerHaptic(10);
											if (isAppleSheetDrawerOpen && nowPlayingTab === "upnext") setIsAppleSheetDrawerOpen(false);
											else {
												setNowPlayingTab("upnext");
												setIsAppleSheetDrawerOpen(true);
											}
										},
										style: {
											backgroundColor: isAppleSheetDrawerOpen && nowPlayingTab === "upnext" ? "var(--ytm-chip-active-bg)" : "var(--ytm-surface)",
											color: isAppleSheetDrawerOpen && nowPlayingTab === "upnext" ? "var(--ytm-chip-active-text)" : "var(--ytm-text)"
										},
										className: "flex items-center justify-center gap-1.5 py-2 px-3 rounded-xl text-xs font-bold uppercase tracking-wider transition-all cursor-pointer shadow-xs",
										title: "Up Next Queue",
										"aria-label": "Toggle Up Next Queue",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ListMusic, { className: "w-4 h-4 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Up Next" })]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											triggerHaptic(10);
											if (isAppleSheetDrawerOpen && nowPlayingTab === "lyrics") setIsAppleSheetDrawerOpen(false);
											else {
												setNowPlayingTab("lyrics");
												setIsAppleSheetDrawerOpen(true);
											}
										},
										style: {
											backgroundColor: isAppleSheetDrawerOpen && nowPlayingTab === "lyrics" ? "var(--ytm-chip-active-bg)" : "var(--ytm-surface)",
											color: isAppleSheetDrawerOpen && nowPlayingTab === "lyrics" ? "var(--ytm-chip-active-text)" : "var(--ytm-text)"
										},
										className: "flex items-center justify-center gap-1.5 py-2 px-3 rounded-xl text-xs font-bold uppercase tracking-wider transition-all cursor-pointer shadow-xs",
										title: "Lyrics",
										"aria-label": "Toggle Lyrics",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Lyrics" })]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											triggerHaptic(10);
											if (isAppleSheetDrawerOpen && nowPlayingTab === "related") setIsAppleSheetDrawerOpen(false);
											else {
												setNowPlayingTab("related");
												setIsAppleSheetDrawerOpen(true);
											}
										},
										style: {
											backgroundColor: isAppleSheetDrawerOpen && nowPlayingTab === "related" ? "var(--ytm-chip-active-bg)" : "var(--ytm-surface)",
											color: isAppleSheetDrawerOpen && nowPlayingTab === "related" ? "var(--ytm-chip-active-text)" : "var(--ytm-text)"
										},
										className: "flex items-center justify-center gap-1.5 py-2 px-3 rounded-xl text-xs font-bold uppercase tracking-wider transition-all cursor-pointer shadow-xs",
										title: "Related Songs",
										"aria-label": "Toggle Related Songs",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Compass, { className: "w-4 h-4 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Related" })]
									})
								]
							})
						]
					})
				})]
			}),
			isMelodiesPage && !isNowPlayingOpen && !isMiniPlayerDismissed && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("footer", {
				onTouchStart: (e) => {
					if (e.touches.length !== 1) return;
					if (e.target?.closest("input[type=\"range\"]")) return;
					const t = e.touches[0];
					const now = performance.now();
					miniSwipeRef.current = {
						active: true,
						startX: t.clientX,
						startY: t.clientY,
						lastY: t.clientY,
						startT: now,
						lastT: now,
						vy: 0,
						moved: false
					};
				},
				onTouchMove: (e) => {
					const st = miniSwipeRef.current;
					if (!st.active || e.touches.length !== 1) return;
					const t = e.touches[0];
					const dy = t.clientY - st.startY;
					const dx = Math.abs(t.clientX - st.startX);
					if (!st.moved && (dy < -8 || dx > 18 && dx > Math.max(6, dy))) {
						st.active = false;
						setIsMiniDragging(false);
						setMiniDragY(0);
						return;
					}
					if (dy > 5 && dy > dx) {
						const now = performance.now();
						const dt = Math.max(8, now - st.lastT);
						st.vy = (t.clientY - st.lastY) / dt;
						st.lastY = t.clientY;
						st.lastT = now;
						st.moved = true;
						setIsMiniDragging(true);
						setMiniDragY(Math.min(84, dy));
					}
				},
				onTouchEnd: () => {
					const st = miniSwipeRef.current;
					const finalDy = miniDragY;
					const finalVy = st.vy;
					const wasMoved = st.moved;
					st.active = false;
					setIsMiniDragging(false);
					setMiniDragY(0);
					if (wasMoved) miniSwipeSuppressClickUntilRef.current = performance.now() + 260;
					if (finalDy >= 26 || finalDy >= 14 && finalVy >= .28) stopPlaybackAndDismissMiniPlayer();
				},
				onTouchCancel: () => {
					miniSwipeRef.current.active = false;
					setIsMiniDragging(false);
					setMiniDragY(0);
				},
				onClick: () => {
					if (performance.now() < miniSwipeSuppressClickUntilRef.current) return;
					setIsNowPlayingOpen(true);
				},
				style: {
					backgroundColor: "#13101d",
					backgroundImage: dynamicMiniPlayerDarkGradient,
					borderColor: "rgba(255,255,255,0.14)",
					color: "#f8fafc",
					transform: miniDragY > 0 ? `translate3d(0, ${miniDragY}px, 0)` : void 0,
					opacity: miniDragY > 0 ? Math.max(.28, 1 - miniDragY / 72) : void 0,
					transition: isMiniDragging ? "none" : "transform 180ms ease-out, opacity 180ms ease-out"
				},
				className: "ytm-mini-opaque relative h-14 sm:h-16 mx-2 mb-1 sm:mx-3 sm:mb-1.5 rounded-2xl border shadow-lg px-3 sm:px-4 flex items-center justify-between gap-2.5 sm:gap-4 shrink-0 z-40 cursor-pointer overflow-hidden",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PlayerProgressBar, {
						variant: "top-edge",
						getPlaybackMetrics,
						onSeekTo: handleSeekTo,
						isPlaying,
						trackId: displayTrack.videoId,
						fallbackDurationSec: displayTrack.durationSeconds || 215,
						accentColor: "var(--ytm-accent)",
						trackBg: "rgba(255,255,255,0.14)"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-3 min-w-0 flex-1 overflow-hidden",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: { backgroundColor: "#1a1628" },
							className: "relative w-10 h-10 sm:w-11 sm:h-11 aspect-square rounded-xl overflow-hidden shadow-md ring-1 ring-white/15 shrink-0",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HighResThumbnail, {
								videoId: displayTrack.videoId,
								rawThumbnail: displayTrack.thumbnail,
								alt: displayTrack.title,
								aspect: "square",
								size: "sm",
								loading: "eager",
								className: "w-full h-full object-cover"
							})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "min-w-0 flex-1 overflow-hidden pr-1",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								style: { color: "var(--ytm-text)" },
								title: displayTrack.title,
								className: "block text-xs sm:text-sm font-bold truncate",
								children: displayTrack.title
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								style: { color: "var(--ytm-text-muted)" },
								title: displayTrack.artist,
								className: "block text-[11px] sm:text-xs truncate",
								children: displayTrack.artist
							})]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-1 sm:gap-2 shrink-0",
						onClick: (e) => e.stopPropagation(),
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => handleToggleFavorite(displayTrack),
								style: { color: "var(--ytm-text-muted)" },
								className: "w-10 h-10 sm:w-11 sm:h-11 rounded-full flex items-center justify-center transition-colors cursor-pointer",
								title: "Favorite song",
								"aria-label": "Like current song",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: `w-5 h-5 ${favoriteIds.has(displayTrack.videoId) ? "fill-[#fa2d48] text-[#fa2d48]" : ""}` })
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: handleTogglePlayPause,
								style: { color: "var(--ytm-text)" },
								className: "w-10 h-10 sm:w-11 sm:h-11 rounded-full flex items-center justify-center active:scale-90 transition-all cursor-pointer",
								title: isPlaying ? "Pause (Space)" : "Play (Space)",
								"aria-label": isPlaying ? "Pause" : "Play",
								children: isBuffering ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-5.5 h-5.5 sm:w-6 sm:h-6 animate-spin" }) : isPlaying ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Pause, { className: "w-5.5 h-5.5 sm:w-6 sm:h-6 fill-current" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-5.5 h-5.5 sm:w-6 sm:h-6 fill-current ml-0.5" })
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: playNextTrack,
								style: { color: "var(--ytm-text)" },
								className: "w-10 h-10 sm:w-11 sm:h-11 rounded-full flex items-center justify-center active:scale-90 transition-all cursor-pointer",
								title: "Next (Right Arrow)",
								"aria-label": "Next track",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SkipForward, { className: "w-5.5 h-5.5 sm:w-6 sm:h-6 fill-current" })
							})
						]
					})
				]
			}),
			isMelodiesPage && isCreatePlaylistOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				onClick: () => setIsCreatePlaylistOpen(false),
				style: { backgroundColor: "var(--ytm-backdrop)" },
				className: "fixed inset-0 z-[170] backdrop-blur-xs flex items-center justify-center p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					onClick: (e) => e.stopPropagation(),
					style: {
						backgroundColor: "var(--ytm-sheet-bg)",
						borderColor: "var(--ytm-border)",
						color: "var(--ytm-text)"
					},
					className: "w-full max-w-sm rounded-2xl border p-5 space-y-4 shadow-2xl liquid-sheet-in",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
							className: "text-base font-bold",
							children: "New playlist"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => setIsCreatePlaylistOpen(false),
							style: { color: "var(--ytm-text-muted)" },
							className: "cursor-pointer",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
						onSubmit: handleCreatePlaylist,
						className: "space-y-4",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "text",
							value: newPlaylistName,
							onChange: (e) => setNewPlaylistName(e.target.value),
							placeholder: "Playlist title (e.g. Late Night Vibes)",
							autoFocus: true,
							style: {
								backgroundColor: "var(--ytm-input-bg)",
								borderColor: "var(--ytm-border)",
								color: "var(--ytm-text)",
								WebkitTextFillColor: "var(--ytm-text)",
								caretColor: "var(--ytm-accent)"
							},
							className: "w-full px-3.5 py-2.5 rounded-xl border text-sm outline-none"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-end gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => setIsCreatePlaylistOpen(false),
								style: { color: "var(--ytm-text-muted)" },
								className: "px-4 py-2 rounded-full text-xs font-semibold cursor-pointer",
								children: "Cancel"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "submit",
								disabled: !newPlaylistName.trim(),
								style: {
									backgroundColor: "var(--ytm-accent)",
									color: "var(--ytm-accent-text)"
								},
								className: "px-5 py-2 rounded-full disabled:opacity-40 text-xs font-bold cursor-pointer",
								children: "Create"
							})]
						})]
					})]
				})
			}),
			isMelodiesPage && trackForPlaylistModal && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				onClick: () => setTrackForPlaylistModal(null),
				style: { backgroundColor: "var(--ytm-backdrop)" },
				className: "fixed inset-0 z-[170] backdrop-blur-xs flex items-center justify-center p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					onClick: (e) => e.stopPropagation(),
					style: {
						backgroundColor: "var(--ytm-sheet-bg)",
						borderColor: "var(--ytm-border)",
						color: "var(--ytm-text)"
					},
					className: "w-full max-w-sm rounded-2xl border p-5 space-y-4 shadow-2xl liquid-sheet-in",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-between",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "min-w-0",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
									className: "text-base font-bold",
									children: "Save to playlist"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									style: { color: "var(--ytm-text-muted)" },
									className: "text-xs truncate",
									children: trackForPlaylistModal.title
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => setTrackForPlaylistModal(null),
								style: { color: "var(--ytm-text-muted)" },
								className: "cursor-pointer",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "max-h-56 overflow-y-auto space-y-1.5",
							children: playlists.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								style: { color: "var(--ytm-text-muted)" },
								className: "text-xs py-3 text-center",
								children: "No custom playlists yet. Create one below!"
							}) : playlists.map((pl) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => handleAddTrackToPlaylist(pl.id, trackForPlaylistModal),
								style: {
									backgroundColor: "var(--ytm-surface)",
									borderColor: "var(--ytm-border)"
								},
								className: "w-full px-3.5 py-2.5 rounded-xl border flex items-center justify-between text-left transition-colors cursor-pointer",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center gap-2.5 min-w-0",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ListMusic, {
										className: "w-4 h-4 shrink-0",
										style: { color: "var(--ytm-accent)" }
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-xs sm:text-sm font-semibold truncate",
										children: pl.name
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									style: { color: "var(--ytm-text-muted)" },
									className: "text-[11px]",
									children: [pl.tracks.length, " songs"]
								})]
							}, pl.id))
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							type: "button",
							onClick: () => {
								setIsCreatePlaylistOpen(true);
							},
							style: {
								backgroundColor: "var(--ytm-accent)",
								color: "var(--ytm-accent-text)"
							},
							className: "w-full py-2.5 rounded-full text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "New playlist" })]
						})
					]
				})
			}),
			isMelodiesPage && isEqMenuOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				onClick: () => setIsEqMenuOpen(false),
				style: { backgroundColor: "var(--ytm-backdrop)" },
				className: "fixed inset-0 z-[170] backdrop-blur-xs flex items-center justify-center p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					onClick: (e) => e.stopPropagation(),
					style: {
						backgroundColor: "var(--ytm-sheet-bg)",
						borderColor: "var(--ytm-border)",
						color: "var(--ytm-text)"
					},
					className: "w-full max-w-md rounded-2xl border p-5 space-y-4 shadow-2xl liquid-sheet-in",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-between",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center gap-2",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(SlidersVertical, {
									className: "w-4 h-4",
									style: { color: "var(--ytm-accent)" }
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
									className: "text-base font-bold leading-tight",
									children: "Studio Equalizer"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
									style: { color: "var(--ytm-text-muted)" },
									className: "text-[11px]",
									children: [
										"Active:",
										" ",
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											style: { color: "var(--ytm-accent)" },
											className: "font-semibold",
											children: activeEqPreset
										})
									]
								})] })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center gap-2",
								children: [activeEqPreset !== "Flat" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => handleSelectEqPreset("Flat"),
									style: {
										backgroundColor: "var(--ytm-surface)",
										color: "var(--ytm-text)",
										borderColor: "var(--ytm-border)"
									},
									className: "px-2.5 py-1 rounded-full border text-[11px] font-semibold cursor-pointer",
									children: "Reset"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => setIsEqMenuOpen(false),
									style: { color: "var(--ytm-text-muted)" },
									className: "cursor-pointer",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
								})]
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "flex flex-wrap gap-1.5",
							children: Object.keys(EQ_PRESETS).map((preset) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => handleSelectEqPreset(preset),
								style: {
									backgroundColor: activeEqPreset === preset ? "var(--ytm-accent)" : "var(--ytm-surface)",
									color: activeEqPreset === preset ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)",
									borderColor: activeEqPreset === preset ? "var(--ytm-accent)" : "var(--ytm-border)"
								},
								className: "px-3 py-1 rounded-full border text-xs font-semibold cursor-pointer transition-colors",
								children: preset
							}, preset))
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "space-y-3 pt-1",
							children: [
								{
									key: "bass",
									label: "Bass (100 Hz)"
								},
								{
									key: "mid",
									label: "Mid (1 kHz)"
								},
								{
									key: "treble",
									label: "Treble (8 kHz)"
								}
							].map((b) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-1",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between text-xs",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										style: { color: "var(--ytm-text-muted)" },
										className: "font-medium",
										children: b.label
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										style: { color: "var(--ytm-accent)" },
										className: "font-mono font-bold",
										children: [eqBands[b.key] > 0 ? `+${eqBands[b.key]}` : eqBands[b.key], " dB"]
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "range",
									min: -12,
									max: 12,
									step: 1,
									value: eqBands[b.key],
									onChange: (e) => handleEqBandChange(b.key, Number(e.target.value)),
									style: { accentColor: "var(--ytm-accent)" },
									className: "w-full h-1.5 rounded-lg cursor-pointer"
								})]
							}, b.key))
						})
					]
				})
			}),
			isMelodiesPage && isSleepMenuOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				onClick: () => setIsSleepMenuOpen(false),
				style: { backgroundColor: "var(--ytm-backdrop)" },
				className: "fixed inset-0 z-[170] backdrop-blur-xs flex items-center justify-center p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					onClick: (e) => e.stopPropagation(),
					style: {
						backgroundColor: "var(--ytm-sheet-bg)",
						borderColor: "var(--ytm-border)",
						color: "var(--ytm-text)"
					},
					className: "w-full max-w-xs rounded-2xl border p-5 space-y-3 shadow-2xl liquid-sheet-in",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Moon, {
								className: "w-4 h-4",
								style: { color: "var(--ytm-accent)" }
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
								className: "text-base font-bold",
								children: "Sleep Timer"
							})]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => setIsSleepMenuOpen(false),
							style: { color: "var(--ytm-text-muted)" },
							className: "cursor-pointer",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "grid grid-cols-2 gap-2",
						children: [[
							5,
							15,
							30,
							45,
							60
						].map((mins) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							type: "button",
							onClick: () => handleSelectSleepTimer(mins),
							style: {
								backgroundColor: sleepTimerMinutes === mins ? "var(--ytm-accent)" : "var(--ytm-surface)",
								color: sleepTimerMinutes === mins ? "var(--ytm-accent-text)" : "var(--ytm-text)",
								borderColor: sleepTimerMinutes === mins ? "var(--ytm-accent)" : "var(--ytm-border)"
							},
							className: "py-2 rounded-xl text-xs font-bold border cursor-pointer transition-colors",
							children: [mins, " minutes"]
						}, mins)), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => handleSelectSleepTimer(null),
							style: {
								backgroundColor: "var(--ytm-surface)",
								color: "var(--ytm-text-muted)",
								borderColor: "var(--ytm-border)"
							},
							className: "py-2 rounded-xl text-xs font-bold border cursor-pointer",
							children: "Off"
						})]
					})]
				})
			}),
			isMelodiesPage && isKashishHubOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					...musicPlayerDarkThemeVars,
					backgroundColor: "#08070d",
					backgroundImage: dynamicShellDarkGradient,
					color: "#f8fafc",
					paddingTop: "max(0.5rem, env(safe-area-inset-top, 0px))",
					paddingBottom: "max(0.5rem, env(safe-area-inset-bottom, 0px))"
				},
				className: "ytm-opaque-dark fixed inset-0 z-[165] w-screen h-[var(--stable-vh,100dvh)] flex flex-col overflow-hidden liquid-overlay-in",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						backgroundColor: "#120f1c",
						borderColor: "var(--ytm-border)"
					},
					className: "w-full border-b shrink-0",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "max-w-3xl mx-auto px-3 sm:px-5 pt-2.5 pb-3",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-between gap-2.5",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center gap-2.5 min-w-0",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										onClick: () => {
											triggerHaptic(10);
											setIsKashishHubOpen(false);
										},
										style: {
											backgroundColor: "var(--ytm-surface)",
											borderColor: "var(--ytm-border)",
											color: "var(--ytm-text)"
										},
										className: "w-9 h-9 rounded-full border flex items-center justify-center cursor-pointer active:scale-90 transition-transform shrink-0",
										"aria-label": "Back from Library",
										title: "Back",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowLeft, { className: "w-4 h-4" })
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										style: {
											width: "40px",
											height: "40px",
											minWidth: "40px",
											minHeight: "40px"
										},
										className: "relative flex items-center justify-center rounded-full p-[1.5px] bg-gradient-to-tr from-[#ff0033] via-pink-500 to-amber-300 shadow-[0_0_14px_rgba(255,0,51,0.35)] shrink-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "relative w-full h-full rounded-full overflow-hidden bg-gradient-to-br from-[#2d0a1a] to-[#12040a] flex items-center justify-center",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-4 h-4 text-amber-300 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
												src: "/apple-touch-icon.png",
												alt: recipientName,
												width: 40,
												height: 40,
												style: {
													width: "100%",
													height: "100%",
													objectFit: "cover",
													display: "block",
													position: "absolute",
													inset: 0
												},
												className: "w-full h-full rounded-full object-cover",
												onError: (e) => {
													const target = e.currentTarget;
													if (!target.dataset.step) {
														target.dataset.step = "1";
														target.src = "/pwa-192x192.png";
													} else if (target.dataset.step === "1") {
														target.dataset.step = "2";
														target.src = "/app-icon.png";
													} else if (target.dataset.step === "2") {
														target.dataset.step = "3";
														target.src = "/assets/golden_gaze_logo.svg";
													} else target.style.display = "none";
												}
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											style: { backgroundColor: "var(--ytm-accent)" },
											className: "absolute -bottom-0.5 -right-0.5 z-10 w-4 h-4 rounded-full border border-black/40 flex items-center justify-center shadow",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Library, { className: "w-2.5 h-2.5 text-white" })
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "min-w-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
											style: { color: "var(--ytm-text)" },
											className: "text-sm sm:text-base font-extrabold truncate",
											children: [recipientName, "'s Music Library"]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-[11px] truncate",
											children: "Playlists • Liked Songs • History • Up Next"
										})]
									})
								]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center gap-1.5 shrink-0",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: handleToggleHighQuality,
									style: {
										backgroundColor: isHighQuality ? "var(--ytm-accent)" : "var(--ytm-surface)",
										color: isHighQuality ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)",
										borderColor: isHighQuality ? "var(--ytm-accent)" : "var(--ytm-border)"
									},
									className: "px-2.5 py-1 rounded-full text-[10px] font-extrabold uppercase tracking-wider border cursor-pointer transition-all",
									children: isHighQuality ? "HD ON" : "HD OFF"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									type: "button",
									onClick: () => setIsKashishHubOpen(false),
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)",
										color: "var(--ytm-text-muted)"
									},
									className: "w-8 h-8 rounded-full border flex items-center justify-center cursor-pointer",
									"aria-label": "Close Music Library",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
								})]
							})]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: {
								backgroundColor: "var(--ytm-surface)",
								borderColor: "var(--ytm-border)"
							},
							className: "grid grid-cols-4 gap-1 p-1 rounded-2xl mt-3 border",
							children: [
								{
									id: "playlists",
									label: "Playlists",
									count: playlists.length,
									icon: ListMusic
								},
								{
									id: "liked",
									label: "Liked",
									count: favoriteTracks.length,
									icon: Heart
								},
								{
									id: "history",
									label: "History",
									count: recentPlayedTracks.length,
									icon: Clock
								},
								{
									id: "queue",
									label: "Queue",
									count: activeQueueList.length,
									icon: Music
								}
							].map((tab) => {
								const Icon = tab.icon;
								const active = kashishHubTab === tab.id;
								return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									onClick: () => {
										triggerHaptic(10);
										setKashishHubTab(tab.id);
									},
									style: {
										backgroundColor: active ? "var(--ytm-accent)" : "transparent",
										color: active ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)"
									},
									className: "py-2 px-1.5 rounded-xl text-[11px] font-bold flex flex-col items-center justify-center gap-0.5 transition-all cursor-pointer",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center gap-1",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "w-3.5 h-3.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "truncate",
											children: tab.label
										})]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-[9px] font-mono opacity-85",
										children: tab.count
									})]
								}, tab.id);
							})
						})]
					})
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "flex-1 min-h-0 overflow-y-auto overscroll-contain",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "max-w-3xl mx-auto p-3.5 sm:p-5 space-y-3 pb-10",
						children: [
							kashishHubTab === "playlists" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center justify-between gap-2 flex-wrap",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-xs font-bold",
										children: [
											"Your Custom Playlists (",
											playlists.length,
											")"
										]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center gap-1.5",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											onClick: () => {
												setIsKashishHubOpen(false);
												setTrackForPlaylistModal(displayTrack);
											},
											style: {
												backgroundColor: "var(--ytm-surface)",
												borderColor: "var(--ytm-border)",
												color: "var(--ytm-text)"
											},
											className: "px-2.5 py-1.5 rounded-full border text-[11px] font-semibold flex items-center gap-1 cursor-pointer",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FolderPlus, {
												className: "w-3.5 h-3.5",
												style: { color: "var(--ytm-accent)" }
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Save Current Song" })]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											onClick: () => {
												setIsKashishHubOpen(false);
												setIsCreatePlaylistOpen(true);
											},
											style: {
												backgroundColor: "var(--ytm-accent)",
												color: "var(--ytm-accent-text)"
											},
											className: "px-3 py-1.5 rounded-full text-[11px] font-bold flex items-center gap-1 cursor-pointer",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "New Playlist" })]
										})]
									})]
								}), playlists.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "py-12 px-4 text-center rounded-2xl border space-y-2",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ListMusic, {
											className: "w-8 h-8 mx-auto opacity-80",
											style: { color: "var(--ytm-accent)" }
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text)" },
											className: "text-sm font-bold",
											children: "No playlists created yet"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-xs",
											children: "Create your own custom playlists to organize your favorite tracks."
										})
									]
								}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "space-y-2.5",
									children: playlists.map((pl) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										style: {
											backgroundColor: "var(--ytm-surface)",
											borderColor: "var(--ytm-border)"
										},
										className: "rounded-2xl border p-3 space-y-2",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center justify-between gap-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
													style: { color: "var(--ytm-text)" },
													className: "text-sm font-bold truncate",
													children: pl.name
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
													style: { color: "var(--ytm-text-muted)" },
													className: "text-[11px]",
													children: [
														pl.tracks.length,
														" ",
														pl.tracks.length === 1 ? "song" : "songs"
													]
												})]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex items-center gap-1.5 shrink-0",
												children: [pl.tracks.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													type: "button",
													onClick: () => {
														handleSelectTrack(pl.tracks[0], pl.tracks, `PLAYLIST_${pl.name}`);
														setIsKashishHubOpen(false);
													},
													style: {
														backgroundColor: "var(--ytm-accent)",
														color: "var(--ytm-accent-text)"
													},
													className: "px-3 py-1.5 rounded-full text-xs font-bold flex items-center gap-1 cursor-pointer",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-3 h-3 fill-current" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Play" })]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: () => handleDeletePlaylist(pl.id),
													style: { color: "var(--ytm-text-muted)" },
													className: "p-1.5 rounded-full cursor-pointer",
													title: "Delete playlist",
													children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-4 h-4" })
												})]
											})]
										}), pl.tracks.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "pt-1 space-y-0.5 max-h-60 overflow-y-auto",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
												tracks: pl.tracks,
												queueLabel: `PLAYLIST_${pl.name}`,
												currentTrackId: displayTrack.videoId,
												isPlaying,
												favoriteIds,
												showPlaylistRemoveId: pl.id,
												onPreCue: handlePreCueTrack,
												onSelect: handleSelectTrack,
												onToggleFavorite: handleToggleFavorite,
												onOpenPlaylistModal: handleOpenPlaylistModal,
												onAddToQueue: handleAddTrackToQueue,
												onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
												onMoveQueueItem: handleMoveQueueItem,
												onRemoveFromQueue: handleRemoveFromQueue
											})
										})]
									}, pl.id))
								})]
							}),
							kashishHubTab === "liked" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center justify-between gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-xs font-bold",
										children: [
											"Liked Songs (",
											favoriteTracks.length,
											")"
										]
									}), favoriteTracks.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											handleSelectTrack(favoriteTracks[0], favoriteTracks, "LIKED_SONGS");
											setIsKashishHubOpen(false);
										},
										style: {
											backgroundColor: "var(--ytm-accent)",
											color: "var(--ytm-accent-text)"
										},
										className: "px-3 py-1.5 rounded-full text-xs font-bold flex items-center gap-1 cursor-pointer",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-3 h-3 fill-current" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Play All" })]
									})]
								}), favoriteTracks.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "py-12 px-4 text-center rounded-2xl border space-y-2",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, {
											className: "w-8 h-8 mx-auto opacity-80",
											style: { color: "var(--ytm-accent)" }
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text)" },
											className: "text-sm font-bold",
											children: "No liked songs yet"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-xs",
											children: "Tap the heart icon on any song to save it to your Liked Songs."
										})
									]
								}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "rounded-2xl border p-1.5 space-y-0.5",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
										tracks: favoriteTracks,
										queueLabel: "LIKED_SONGS",
										currentTrackId: displayTrack.videoId,
										isPlaying,
										favoriteIds,
										onPreCue: handlePreCueTrack,
										onSelect: handleSelectTrack,
										onToggleFavorite: handleToggleFavorite,
										onOpenPlaylistModal: handleOpenPlaylistModal,
										onAddToQueue: handleAddTrackToQueue,
										onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
										onMoveQueueItem: handleMoveQueueItem,
										onRemoveFromQueue: handleRemoveFromQueue
									})
								})]
							}),
							kashishHubTab === "history" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center justify-between gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-xs font-bold",
										children: [
											"Recently Played History (",
											recentPlayedTracks.length,
											")"
										]
									}), recentPlayedTracks.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => {
											handleSelectTrack(recentPlayedTracks[0], recentPlayedTracks, "HISTORY");
											setIsKashishHubOpen(false);
										},
										style: {
											backgroundColor: "var(--ytm-accent)",
											color: "var(--ytm-accent-text)"
										},
										className: "px-3 py-1.5 rounded-full text-xs font-bold flex items-center gap-1 cursor-pointer",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Play, { className: "w-3 h-3 fill-current" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Play All" })]
									})]
								}), recentPlayedTracks.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "py-12 px-4 text-center rounded-2xl border space-y-2",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Clock, {
											className: "w-8 h-8 mx-auto opacity-80",
											style: { color: "var(--ytm-accent)" }
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text)" },
											className: "text-sm font-bold",
											children: "No listening history yet"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
											style: { color: "var(--ytm-text-muted)" },
											className: "text-xs",
											children: "Songs you play will automatically appear here in your listening history."
										})
									]
								}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "rounded-2xl border p-1.5 space-y-0.5",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
										tracks: recentPlayedTracks,
										queueLabel: "HISTORY",
										currentTrackId: displayTrack.videoId,
										isPlaying,
										favoriteIds,
										onPreCue: handlePreCueTrack,
										onSelect: handleSelectTrack,
										onToggleFavorite: handleToggleFavorite,
										onOpenPlaylistModal: handleOpenPlaylistModal,
										onAddToQueue: handleAddTrackToQueue,
										onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
										onMoveQueueItem: handleMoveQueueItem,
										onRemoveFromQueue: handleRemoveFromQueue
									})
								})]
							}),
							kashishHubTab === "queue" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center justify-between gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										style: { color: "var(--ytm-text-muted)" },
										className: "text-xs font-bold",
										children: [
											"Playing Next Queue (",
											activeQueueList.length,
											")"
										]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center gap-1.5",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											onClick: handleToggleShuffle,
											style: {
												backgroundColor: isShuffle ? "var(--ytm-accent)" : "var(--ytm-surface)",
												color: isShuffle ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)",
												borderColor: isShuffle ? "var(--ytm-accent)" : "var(--ytm-border)"
											},
											className: "px-2.5 py-1 rounded-full border text-[11px] font-semibold flex items-center gap-1 cursor-pointer",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Shuffle, { className: "w-3 h-3" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Shuffle" })]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
											type: "button",
											onClick: handleToggleRepeat,
											style: {
												backgroundColor: repeatMode !== "off" ? "var(--ytm-accent)" : "var(--ytm-surface)",
												color: repeatMode !== "off" ? "var(--ytm-accent-text)" : "var(--ytm-text-muted)",
												borderColor: repeatMode !== "off" ? "var(--ytm-accent)" : "var(--ytm-border)"
											},
											className: "px-2.5 py-1 rounded-full border text-[11px] font-semibold flex items-center gap-1 cursor-pointer",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Repeat, { className: "w-3 h-3" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: ["Repeat: ", repeatMode] })]
										})]
									})]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: "var(--ytm-surface)",
										borderColor: "var(--ytm-border)"
									},
									className: "rounded-2xl border p-1.5 space-y-0.5",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoSongList, {
										tracks: activeQueueList,
										queueLabel: activeQueueLabel,
										currentTrackId: displayTrack.videoId,
										isPlaying,
										favoriteIds,
										showQueueControls: true,
										onPreCue: handlePreCueTrack,
										onSelect: handleSelectTrack,
										onToggleFavorite: handleToggleFavorite,
										onOpenPlaylistModal: handleOpenPlaylistModal,
										onAddToQueue: handleAddTrackToQueue,
										onRemoveFromPlaylist: handleRemoveTrackFromPlaylist,
										onMoveQueueItem: handleMoveQueueItem,
										onRemoveFromQueue: handleRemoveFromQueue
									})
								})]
							})
						]
					})
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(MusicSearchOverlay, {
				isOpen: isMelodiesPage && isFullSearchOpen,
				initialQuery: searchQuery,
				recentSearches,
				currentTrackId: displayTrack.videoId,
				isPlaying,
				favoriteIds,
				coverAmbientRgb,
				onClose: () => setIsFullSearchOpen(false),
				onAddRecentSearch: (q) => {
					const trimmed = q.trim();
					if (!trimmed) return;
					setSearchQuery(trimmed);
					const next = saveUserRecentSearch(userIdRef.current, trimmed);
					setRecentSearches(next);
				},
				onRemoveRecentSearch: (q) => {
					const next = removeUserRecentSearch(userIdRef.current, q);
					setRecentSearches(next);
				},
				onClearRecentSearches: () => {
					recentSearches.forEach((item) => {
						removeUserRecentSearch(userIdRef.current, item);
					});
					setRecentSearches([]);
				},
				onPlaySong: (song) => {
					setIsFullSearchOpen(false);
					setShowVideoViewport(false);
					showVideoViewportRef.current = false;
					setIsNowPlayingOpen(true);
					handleSelectTrack({
						...song,
						mediaType: "song",
						catalogSource: "youtube_music"
					}, [], "SEARCH_RESULTS");
				},
				onPlayVideo: (video) => {
					setIsFullSearchOpen(false);
					setShowVideoViewport(true);
					showVideoViewportRef.current = true;
					setIsNowPlayingOpen(true);
					handleSelectTrack({
						...video,
						mediaType: "video",
						catalogSource: "youtube_video"
					}, [video], "VIDEOS");
				},
				onToggleFavorite: handleToggleFavorite
			})
		]
	});
});
//#endregion
//#region src/utils/themeUtils.ts
function getSavedTheme() {
	try {
		if (typeof window !== "undefined" && window.localStorage) {
			const saved = window.localStorage.getItem("kashishTheme");
			if (saved === "liquid-glass") return "liquid-glass";
			if (saved === "glass") return "glass";
			if (saved === "light") return "light";
			if (saved === "pastel") return "pastel";
			if (saved === "default" || saved === "dark") return "default";
		}
	} catch {}
	return "default";
}
function applyThemeToDocument(theme) {
	if (typeof document !== "undefined") {
		const root = document.documentElement;
		root.setAttribute("data-theme", theme);
		root.style.colorScheme = theme === "light" || theme === "pastel" ? "light" : "dark";
		const metaThemeColor = document.querySelector("meta[name=\"theme-color\"]");
		if (metaThemeColor) metaThemeColor.setAttribute("content", {
			default: "#140c1e",
			glass: "#070312",
			"liquid-glass": "#030d1e",
			light: "#fff5f8",
			pastel: "#F8F5FF"
		}[theme] || "#140c1e");
	}
	try {
		if (typeof window !== "undefined" && window.localStorage) window.localStorage.setItem("kashishTheme", theme);
		window.AndroidApp?.syncNativeTheme?.(theme);
	} catch {}
}
var activeViewTransition = null;
var fallbackSmoothTimer = null;
function resolveOriginCoordinates(origin) {
	if (typeof window === "undefined") return {
		x: 0,
		y: 0
	};
	if (origin && typeof origin === "object") {
		if ("clientX" in origin && typeof origin.clientX === "number") {
			if (origin.clientX === 0 && origin.clientY === 0 && origin.currentTarget) {
				const rect = origin.currentTarget.getBoundingClientRect();
				return {
					x: rect.left + rect.width / 2,
					y: rect.top + rect.height / 2
				};
			}
			return {
				x: origin.clientX,
				y: origin.clientY
			};
		}
		if ("getBoundingClientRect" in origin && typeof origin.getBoundingClientRect === "function") {
			const rect = origin.getBoundingClientRect();
			return {
				x: rect.left + rect.width / 2,
				y: rect.top + rect.height / 2
			};
		}
		if ("x" in origin && "y" in origin && typeof origin.x === "number" && typeof origin.y === "number") return {
			x: origin.x,
			y: origin.y
		};
	}
	const toggleBtn = document.getElementById("kashish-theme-toggle-btn");
	if (toggleBtn) {
		const rect = toggleBtn.getBoundingClientRect();
		if (rect.width > 0 && rect.height > 0) return {
			x: rect.left + rect.width / 2,
			y: rect.top + rect.height / 2
		};
	}
	return {
		x: Math.max(24, window.innerWidth - 48),
		y: 28
	};
}
/**
* Coordinates a Telegram-style circular reveal (when View Transitions API is supported)
* or a synchronized 280ms color crossfade fallback. Handles rapid repeated toggles cleanly
* and respects prefers-reduced-motion.
*/
function transitionThemeChange(nextTheme, onStateUpdate, origin) {
	if (typeof document === "undefined" || typeof window === "undefined") {
		applyThemeToDocument(nextTheme);
		onStateUpdate(nextTheme);
		return;
	}
	const root = document.documentElement;
	if (root.getAttribute("data-theme") === nextTheme) {
		applyThemeToDocument(nextTheme);
		onStateUpdate(nextTheme);
		return;
	}
	if (activeViewTransition) {
		try {
			activeViewTransition.skipTransition();
		} catch {}
		activeViewTransition = null;
	}
	if (fallbackSmoothTimer !== null) {
		window.clearTimeout(fallbackSmoothTimer);
		fallbackSmoothTimer = null;
	}
	if (typeof window.matchMedia === "function" && window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
		root.removeAttribute("data-theme-vt");
		root.removeAttribute("data-theme-transition");
		applyThemeToDocument(nextTheme);
		onStateUpdate(nextTheme);
		return;
	}
	const docWithVT = document;
	if (typeof docWithVT.startViewTransition === "function") {
		const { x, y } = resolveOriginCoordinates(origin);
		const maxRadius = Math.hypot(Math.max(x, window.innerWidth - x), Math.max(y, window.innerHeight - y));
		root.setAttribute("data-theme-vt", "active");
		root.removeAttribute("data-theme-transition");
		try {
			const vt = docWithVT.startViewTransition(() => {
				applyThemeToDocument(nextTheme);
				(0, import_react.startTransition)(() => {
					onStateUpdate(nextTheme);
				});
			});
			activeViewTransition = vt;
			vt.ready.then(() => {
				root.animate({ clipPath: [`circle(0px at ${x}px ${y}px)`, `circle(${Math.ceil(maxRadius)}px at ${x}px ${y}px)`] }, {
					duration: 360,
					easing: "cubic-bezier(0.22, 1, 0.36, 1)",
					fill: "forwards",
					pseudoElement: "::view-transition-new(root)"
				});
			}).catch(() => {});
			vt.finished.finally(() => {
				if (activeViewTransition === vt) {
					activeViewTransition = null;
					root.removeAttribute("data-theme-vt");
				}
			}).catch(() => {});
			return;
		} catch {
			root.removeAttribute("data-theme-vt");
		}
	}
	root.setAttribute("data-theme-transition", "smooth");
	applyThemeToDocument(nextTheme);
	onStateUpdate(nextTheme);
	fallbackSmoothTimer = window.setTimeout(() => {
		root.removeAttribute("data-theme-transition");
		fallbackSmoothTimer = null;
	}, 320);
}
//#endregion
//#region src/components/GamesSection.tsx
var GamesSection = ({ name, compliments, isDarkMode, onGameWin, onUpdateHighScore }) => {
	const [activeGame, setActiveGame] = (0, import_react.useState)("runaway");
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 animate-fade-in pb-12",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "text-center space-y-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					style: { color: "var(--text)" },
					className: "font-serif text-2xl sm:text-3xl font-bold",
					children: "Playful Moments"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text-soft)" },
					className: "text-xs sm:text-sm italic font-medium",
					children: "\"Laughter is the shortest distance between two hearts.\""
				})]
			}),
			"      ",
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "flex gap-2 overflow-x-auto pb-2 scrollbar-none",
				children: [
					{
						id: "runaway",
						label: "Be My Love? 💖"
					},
					{
						id: "quiz",
						label: "Heart Quiz"
					},
					{
						id: "catch",
						label: "Catch Hearts"
					},
					{
						id: "memory",
						label: "Memory Match"
					},
					{
						id: "spin",
						label: "Spin Wheel"
					},
					{
						id: "scratch",
						label: "Scratch Card"
					},
					{
						id: "meter",
						label: "Love Meter"
					},
					{
						id: "truth-dare",
						label: "Truth or Dare"
					}
				].map((g) => {
					const isActive = activeGame === g.id;
					return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => {
							setActiveGame(g.id);
							romanticAudio.playChime();
							if (g.id === "quiz") logNativeActivity("🎮 Kashish is playing the Quiz Game");
						},
						style: {
							backgroundColor: isActive ? "var(--accent)" : "var(--card)",
							color: isActive ? "var(--accent-text)" : "var(--text)",
							borderColor: "var(--card-border)",
							boxShadow: isActive ? "0 4px 12px rgba(214, 51, 108, 0.3)" : "none"
						},
						className: "min-h-[48px] px-4 py-2.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all shrink-0 border cursor-pointer active:scale-95 touch-manipulation",
						children: g.label
					}, g.id);
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					backgroundColor: "var(--card)",
					borderColor: "var(--card-border)",
					boxShadow: "0 6px 24px var(--shadow-color)"
				},
				className: "rounded-3xl p-4 sm:p-8 border shadow-sm transition-all min-h-[420px] flex flex-col justify-center overflow-hidden",
				children: [
					activeGame === "runaway" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RunawayButtonGame, {
						name,
						isDarkMode,
						onGameWin
					}),
					activeGame === "quiz" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoveQuizGame, {
						name,
						isDarkMode,
						onGameWin,
						onUpdateHighScore
					}),
					activeGame === "catch" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CatchHeartsGame, {
						isDarkMode,
						onGameWin,
						onUpdateHighScore
					}),
					activeGame === "memory" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MemoryMatchGame, {
						isDarkMode,
						onGameWin,
						onUpdateHighScore
					}),
					activeGame === "spin" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SpinWheelGame, {
						compliments,
						isDarkMode
					}),
					activeGame === "scratch" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ScratchCardGame, {
						name,
						isDarkMode
					}),
					activeGame === "meter" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoveMeterGame, {
						name,
						isDarkMode,
						onUpdateHighScore
					}),
					activeGame === "truth-dare" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(TruthOrDareGame, { isDarkMode })
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
				slotId: "games_bottom",
				isDarkMode
			})
		]
	});
};
var RunawayButtonGame = ({ name, onGameWin }) => {
	const MAX_ATTEMPTS = 12;
	const noHints = [
		"Take your time... but I think you already know the answer 😉",
		"Oops! Wrong button, cutie. Try the big one 😄",
		"Hey, what are you doing? Press YES please 🙈",
		"Oho! Just agree already, please? 🥺",
		"Come on, you're making me blush 😳",
		"Even the hearts are saying yes now 💗",
		"Be honest, your finger slipped, right? 😏",
		"See? The YES button is growing because it believes in us 💪",
		"I'll share my dessert with you if you press YES 🍰",
		"The No button is getting scared of you 😭",
		"Last warning: the YES button is about to take over 😤",
		"Okay okay... the No button is almost gone 🫣",
		"No more No. Destiny has spoken: it's YES 💖"
	];
	const [attemptCount, setAttemptCount] = (0, import_react.useState)(0);
	const [hasAgreed, setHasAgreed] = (0, import_react.useState)(false);
	const [noPos, setNoPos] = (0, import_react.useState)({
		x: 0,
		y: 0
	});
	const [hasMovedInitial, setHasMovedInitial] = (0, import_react.useState)(false);
	const [popHearts, setPopHearts] = (0, import_react.useState)([]);
	const [isShaking, setIsShaking] = (0, import_react.useState)(false);
	const arenaRef = (0, import_react.useRef)(null);
	const lastDodgeRef = (0, import_react.useRef)(0);
	const dodgeNo = (e) => {
		if (attemptCount >= MAX_ATTEMPTS || hasAgreed) return;
		const now = Date.now();
		if (now - lastDodgeRef.current < 400) return;
		lastDodgeRef.current = now;
		if (e) {
			if ("preventDefault" in e) e.preventDefault();
		}
		const nextCount = attemptCount + 1;
		setAttemptCount(nextCount);
		setIsShaking(true);
		romanticAudio.playChime();
		const arena = arenaRef.current;
		if (arena) {
			const arenaWidth = arena.clientWidth;
			const arenaHeight = arena.clientHeight;
			const padding = 20;
			const btnWidth = 80;
			const btnHeight = 44;
			const yesSafeZone = 150 * (1 + nextCount * .12) / 2 + 30;
			const centerX = arenaWidth / 2;
			const centerY = arenaHeight / 2;
			let newX = noPos.x;
			let newY = noPos.y;
			let attempts = 0;
			while (attempts < 15) {
				newX = padding + Math.random() * (arenaWidth - btnWidth - 40);
				newY = padding + Math.random() * (arenaHeight - btnHeight - 40);
				if (Math.sqrt(Math.pow(newX + btnWidth / 2 - centerX, 2) + Math.pow(newY + btnHeight / 2 - centerY, 2)) > yesSafeZone) break;
				attempts++;
			}
			setNoPos({
				x: newX,
				y: newY
			});
			setHasMovedInitial(true);
		}
		const newHeart = {
			id: Date.now(),
			left: Math.random() * 80 + 10
		};
		setPopHearts((prev) => [...prev, newHeart]);
		setTimeout(() => {
			setPopHearts((prev) => prev.filter((h) => h.id !== newHeart.id));
		}, 1e3);
		setTimeout(() => setIsShaking(false), 500);
	};
	const handleYes = () => {
		setHasAgreed(true);
		if (typeof window !== "undefined" && window.AndroidApp?.vibrate) window.AndroidApp.vibrate(50);
		else triggerHaptic(50);
		showNativeToast("Officially Mine! 💍💑💖");
		logNativeActivity("🎮 Kashish completed the Proposal Game with YES, I WILL! 💍💖");
		romanticAudio.playChime();
		onGameWin?.();
	};
	const resetGame = () => {
		setAttemptCount(0);
		setHasAgreed(false);
		setHasMovedInitial(false);
		setNoPos({
			x: 0,
			y: 0
		});
	};
	const isFinalState = attemptCount >= MAX_ATTEMPTS;
	const yesScale = 1 + attemptCount * .12;
	const noScale = Math.max(.2, 1 - attemptCount * .08);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "text-center space-y-6 relative py-4 w-full max-w-full overflow-hidden",
		children: !hasAgreed ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "space-y-3 px-2",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
					style: { color: "var(--accent)" },
					className: "text-xs uppercase tracking-widest font-bold inline-flex items-center gap-1.5",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3.5 h-3.5 fill-[var(--accent)]" }), "The Most Special Question"]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
					style: { color: "var(--text)" },
					className: "font-serif text-2xl sm:text-3xl font-bold leading-tight",
					children: [
						"Will you be mine, ",
						name,
						"? 💖"
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: `min-h-[44px] flex items-center justify-center transition-all duration-300 ${isShaking ? "animate-shake" : ""}`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-sm font-medium max-w-xs mx-auto leading-tight",
						children: noHints[Math.min(attemptCount, noHints.length - 1)]
					})
				})
			]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			ref: arenaRef,
			className: "relative w-full h-[280px] sm:h-[320px] bg-rose-50/10 dark:bg-rose-950/5 rounded-3xl overflow-hidden flex flex-col items-center justify-center",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				onClick: handleYes,
				style: {
					transform: `scale(${isFinalState ? 1 : yesScale})`,
					backgroundColor: "var(--accent)",
					color: "var(--accent-text)",
					width: isFinalState ? "calc(100% - 32px)" : "auto",
					height: isFinalState ? "calc(100% - 32px)" : "auto",
					maxWidth: isFinalState ? "100%" : "180px",
					zIndex: 10
				},
				className: `px-8 py-3 rounded-3xl font-bold text-base sm:text-lg transition-all duration-500 cursor-pointer shadow-lg active:scale-95 touch-manipulation flex items-center justify-center ${isFinalState ? "animate-pulse shadow-rose-500/50" : "hover:scale-105"}`,
				children: ["YES, I WILL! 🥰💍", popHearts.map((h) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, {
					className: "absolute top-0 w-6 h-6 fill-rose-400 text-rose-400 animate-float-up pointer-events-none",
					style: { left: `${h.left}%` }
				}, h.id))]
			}), !isFinalState && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				onPointerEnter: () => dodgeNo(),
				onTouchStart: (e) => dodgeNo(e),
				onClick: (e) => dodgeNo(e),
				onFocus: () => dodgeNo(),
				style: {
					position: hasMovedInitial ? "absolute" : "relative",
					left: hasMovedInitial ? `${noPos.x}px` : "auto",
					top: hasMovedInitial ? `${noPos.y}px` : "auto",
					transform: `scale(${noScale})`,
					marginTop: hasMovedInitial ? 0 : "16px",
					zIndex: 20,
					transition: "all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1)",
					opacity: attemptCount >= MAX_ATTEMPTS ? 0 : 1,
					pointerEvents: attemptCount >= MAX_ATTEMPTS ? "none" : "auto"
				},
				className: "min-h-[44px] min-w-[80px] px-5 py-2 rounded-full border border-[var(--card-border)] bg-[var(--card-solid)] font-bold text-xs text-[var(--text)] cursor-pointer shadow-sm touch-manipulation",
				children: "No 🙈"
			})]
		})] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "space-y-6 py-8 animate-fade-in text-center",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "relative inline-block",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "absolute inset-0 bg-rose-500 blur-3xl opacity-20 rounded-full animate-pulse" }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: {
								backgroundColor: "var(--card-subtle)",
								borderColor: "var(--card-border)"
							},
							className: "w-24 h-24 rounded-full border-2 text-[var(--accent)] flex items-center justify-center mx-auto animate-heartbeat shadow-2xl relative z-10",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-12 h-12 fill-[var(--accent)] text-[var(--accent)]" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PartyPopper, { className: "absolute -top-4 -left-4 w-8 h-8 text-amber-500 animate-bounce" }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "absolute -bottom-4 -right-4 w-8 h-8 text-rose-400 animate-pulse" })
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "space-y-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
						style: { color: "var(--accent)" },
						className: "font-serif text-3xl sm:text-4xl font-bold animate-slide-up",
						children: "Officially Mine! 💍💑💖"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						style: { color: "var(--text)" },
						className: "font-script text-2xl sm:text-3xl max-w-md mx-auto leading-relaxed font-bold",
						children: [
							"\"I knew it. You just made my whole world brighter. I promise to cherish you forever, ",
							name,
							".\""
						]
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "pt-4 flex flex-col items-center gap-4",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex gap-2",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Star, { className: "w-5 h-5 text-amber-400 fill-amber-400 animate-spin-slow" }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Star, { className: "w-5 h-5 text-amber-400 fill-amber-400 animate-spin-slow" }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Star, { className: "w-5 h-5 text-amber-400 fill-amber-400 animate-spin-slow" })
						]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: resetGame,
						style: {
							borderColor: "var(--card-border)",
							color: "var(--accent)",
							backgroundColor: "var(--card-subtle)"
						},
						className: "min-h-[48px] px-8 py-2.5 rounded-full border text-sm font-bold hover:bg-[var(--card-border)] transition-all cursor-pointer shadow-sm active:scale-95",
						children: "Play Again 💘"
					})]
				})
			]
		})
	});
};
var LoveQuizGame = ({ name, onGameWin, onUpdateHighScore }) => {
	const [currentQ, setCurrentQ] = (0, import_react.useState)(0);
	const [selectedAnswers, setSelectedAnswers] = (0, import_react.useState)([]);
	const [isFinished, setIsFinished] = (0, import_react.useState)(false);
	const questions = [
		{
			q: `What is the most charming thing about you, ${name}?`,
			options: [
				"Your bright laughter that lights up a room",
				"Your gentle kindness towards everyone",
				"The quiet warmth in your eyes",
				"Literally all of the above! 🌸"
			]
		},
		{
			q: "If we were spending a cozy quiet evening together, what would we do?",
			options: [
				"Listen to our favorite music and talk for hours",
				"Watch a comforting movie with warm treats",
				"Stargaze from a rooftop wrapped in blankets",
				"Share stories and laugh until our cheeks hurt"
			]
		},
		{
			q: "What secret superpower do you bring into my life?",
			options: [
				"Making a bad day turn sunny in one second",
				"Bringing calm whenever life feels chaotic",
				"Making my heart smile without saying a word",
				"Being genuinely unforgettable"
			]
		},
		{
			q: "Which dessert perfectly matches your personality?",
			options: [
				"Warm chocolate cake with strawberries",
				"Sweet honey glazed cinnamon roll",
				"Vanilla ice cream on a sunny afternoon",
				"Cotton candy in a pastel pink dream"
			]
		},
		{
			q: "How rare is someone like you in this big universe?",
			options: [
				"One in a million",
				"One in eight billion",
				"A once-in-a-lifetime shooting star",
				"Infinite and truly irreplaceable ✨"
			]
		}
	];
	const handleSelect = (idx) => {
		triggerHaptic(40);
		romanticAudio.playChime();
		const updated = [...selectedAnswers, idx];
		setSelectedAnswers(updated);
		if (currentQ < questions.length - 1) setCurrentQ(currentQ + 1);
		else {
			setIsFinished(true);
			const score = 100;
			showNativeToast("Quiz Complete! 💖✨");
			logNativeActivity("🎮 Kashish completed the Quiz Game with score: 100");
			onGameWin?.();
			onUpdateHighScore?.("quiz", score);
		}
	};
	const restart = () => {
		setCurrentQ(0);
		setSelectedAnswers([]);
		setIsFinished(false);
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "space-y-6 max-w-lg mx-auto py-2",
		children: !isFinished ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between text-xs font-bold",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
					style: { color: "var(--accent)" },
					children: [
						"Question ",
						currentQ + 1,
						" of ",
						questions.length
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: "var(--text-soft)" },
					children: "Heart Connection Quiz"
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: { backgroundColor: "var(--card-subtle)" },
				className: "w-full h-2 rounded-full overflow-hidden border border-[var(--card-border)]",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						backgroundColor: "var(--accent)",
						width: `${(currentQ + 1) / questions.length * 100}%`
					},
					className: "h-full transition-all duration-300"
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
				style: { color: "var(--text)" },
				className: "font-serif text-lg sm:text-xl font-bold",
				children: questions[currentQ].q
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "space-y-2.5",
				children: questions[currentQ].options.map((opt, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
					onClick: () => handleSelect(i),
					style: {
						backgroundColor: "var(--card-solid)",
						borderColor: "var(--card-border)",
						color: "var(--text)"
					},
					className: "w-full min-h-[48px] p-3 text-left rounded-2xl border text-xs sm:text-sm font-semibold transition-all active:scale-[0.99] flex items-center gap-3 cursor-pointer hover:border-[var(--accent)] hover:bg-[var(--card-subtle)] shadow-xs",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: {
							backgroundColor: "var(--card-subtle)",
							color: "var(--accent)",
							borderColor: "var(--card-border)"
						},
						className: "w-7 h-7 rounded-full border flex items-center justify-center text-xs font-bold shrink-0",
						children: String.fromCharCode(65 + i)
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: opt })]
				}, i))
			})
		] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "text-center space-y-4 py-4 animate-fade-in",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "w-14 h-14 rounded-full bg-emerald-500/15 text-emerald-600 dark:text-emerald-400 flex items-center justify-center mx-auto border border-emerald-500/30",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleCheck, { className: "w-8 h-8" })
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
					style: { color: "var(--text)" },
					className: "font-serif text-2xl font-bold",
					children: "Quiz Result: 100% Soul Match!"
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text)" },
					className: "font-script text-2xl leading-relaxed font-bold",
					children: "\"Every single answer pointed to the same truth: You are a rare blessing, and having you in my life makes everything brighter.\""
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: restart,
					className: "theme-btn-accent min-h-[44px] px-6 py-2.5 rounded-full text-xs font-bold active:scale-95 cursor-pointer",
					children: "Take It Again"
				})
			]
		})
	});
};
var CatchHeartsGame = ({ isDarkMode, onGameWin, onUpdateHighScore }) => {
	const [score, setScore] = (0, import_react.useState)(0);
	const [gameStarted, setGameStarted] = (0, import_react.useState)(false);
	const [unlocked, setUnlocked] = (0, import_react.useState)(false);
	const [hearts, setHearts] = (0, import_react.useState)([]);
	(0, import_react.useEffect)(() => {
		if (!gameStarted || unlocked) return;
		const interval = setInterval(() => {
			setHearts((prev) => {
				if (prev.length >= 6) return prev;
				return [...prev, {
					id: Math.random(),
					x: Math.random() * 85 + 5,
					y: 0,
					speed: Math.random() * 1.5 + 1.2,
					size: Math.random() * 12 + 24
				}];
			});
		}, 900);
		const fallTimer = setInterval(() => {
			setHearts((prev) => prev.map((h) => ({
				...h,
				y: h.y + h.speed
			})).filter((h) => h.y < 100));
		}, 40);
		return () => {
			clearInterval(interval);
			clearInterval(fallTimer);
		};
	}, [gameStarted, unlocked]);
	const catchHeart = (id) => {
		triggerHaptic(40);
		romanticAudio.playChime();
		setHearts((prev) => prev.filter((h) => h.id !== id));
		setScore((s) => {
			const newScore = s + 1;
			onUpdateHighScore?.("catchHearts", newScore);
			if (newScore >= 10) {
				setUnlocked(true);
				showNativeToast("Heart Catcher Master! 💖");
				logNativeActivity("🎮 Kashish completed the Catch Hearts Game with score: " + newScore);
				onGameWin?.();
			}
			return newScore;
		});
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "text-center space-y-4",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between text-xs font-bold",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
					style: { color: "var(--accent)" },
					children: [
						"Hearts Caught: ",
						score,
						" / 10"
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: "var(--text-soft)" },
					children: "Catch 10 to unlock the secret"
				})]
			}),
			!gameStarted && !unlocked && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "py-12 space-y-4",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-12 h-12 fill-[var(--accent)] text-[var(--accent)] mx-auto animate-heartbeat" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
						style: { color: "var(--text)" },
						className: "font-serif text-xl font-bold",
						children: "Catch The Falling Hearts"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-xs max-w-xs mx-auto font-medium",
						children: "Tap the hearts as they flutter down from the sky!"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => setGameStarted(true),
						className: "theme-btn-accent min-h-[48px] px-6 py-2.5 rounded-full text-xs font-bold cursor-pointer",
						children: "Start Game"
					})
				]
			}),
			gameStarted && !unlocked && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: {
					backgroundColor: "var(--card-subtle)",
					borderColor: "var(--card-border)"
				},
				className: "relative h-64 sm:h-72 w-full rounded-2xl border overflow-hidden select-none touch-none",
				children: hearts.map((h) => {
					const touchSize = Math.max(48, h.size);
					return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => catchHeart(h.id),
						onTouchStart: () => catchHeart(h.id),
						style: {
							left: `${h.x}%`,
							top: `${h.y}%`,
							width: `${touchSize}px`,
							height: `${touchSize}px`
						},
						className: "absolute -translate-x-1/2 -translate-y-1/2 flex items-center justify-center cursor-pointer active:scale-125 transition-transform touch-manipulation min-h-[48px] min-w-[48px]",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, {
							style: {
								width: `${h.size}px`,
								height: `${h.size}px`
							},
							className: "text-[var(--accent)] fill-[var(--accent)] drop-shadow-sm pointer-events-none"
						})
					}, h.id);
				})
			}),
			unlocked && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "space-y-4 py-8 animate-fade-in",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trophy, { className: "w-12 h-12 text-amber-500 mx-auto" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
						style: { color: "var(--accent)" },
						className: "font-serif text-2xl font-bold",
						children: "Surprise Unlocked! 🎉"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text)" },
						className: "font-script text-xl sm:text-2xl max-w-sm mx-auto leading-relaxed font-bold",
						children: "\"You caught 10 hearts in the sky... just like how you effortlessly captured my heart without even trying!\""
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => {
							setScore(0);
							setUnlocked(false);
							setGameStarted(true);
						},
						style: {
							borderColor: "var(--card-border)",
							color: "var(--accent)",
							backgroundColor: "var(--card-subtle)"
						},
						className: "min-h-[48px] px-6 py-2.5 rounded-full border text-xs font-bold cursor-pointer",
						children: "Play Again"
					})
				]
			})
		]
	});
};
var MemoryMatchGame = ({ isDarkMode, onGameWin, onUpdateHighScore }) => {
	const symbols = [
		"🌹",
		"💫",
		"💌",
		"🧸",
		"🍓",
		"🌙",
		"🎀",
		"🧁"
	];
	const [cards, setCards] = (0, import_react.useState)([]);
	const [flippedIndices, setFlippedIndices] = (0, import_react.useState)([]);
	const [moves, setMoves] = (0, import_react.useState)(0);
	const [won, setWon] = (0, import_react.useState)(false);
	const initGame = () => {
		const deck = [...symbols, ...symbols].sort(() => Math.random() - .5).map((sym, i) => ({
			id: i,
			symbol: sym,
			isFlipped: false,
			isMatched: false
		}));
		setCards(deck);
		setFlippedIndices([]);
		setMoves(0);
		setWon(false);
	};
	(0, import_react.useEffect)(() => {
		initGame();
	}, []);
	const handleCardClick = (idx) => {
		if (cards[idx].isFlipped || cards[idx].isMatched || flippedIndices.length === 2) return;
		romanticAudio.playChime();
		const newCards = [...cards];
		newCards[idx].isFlipped = true;
		setCards(newCards);
		const newFlipped = [...flippedIndices, idx];
		setFlippedIndices(newFlipped);
		if (newFlipped.length === 2) {
			setMoves((m) => m + 1);
			const [first, second] = newFlipped;
			if (newCards[first].symbol === newCards[second].symbol) {
				newCards[first].isMatched = true;
				newCards[second].isMatched = true;
				setCards(newCards);
				setFlippedIndices([]);
				triggerHaptic(40);
				if (newCards.every((c) => c.isMatched)) {
					setWon(true);
					showNativeToast("Memory Match Won! 🌸✨");
					logNativeActivity("🎮 Kashish completed the Memory Match Game in " + (moves + 1) + " moves");
					onGameWin?.();
					onUpdateHighScore?.("memoryMatch", 1);
				}
			} else setTimeout(() => {
				newCards[first].isFlipped = false;
				newCards[second].isFlipped = false;
				setCards([...newCards]);
				setFlippedIndices([]);
			}, 800);
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-4 text-center max-w-sm mx-auto",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex items-center justify-between text-xs font-bold",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
				style: { color: "var(--accent)" },
				children: ["Moves: ", moves]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				onClick: initGame,
				style: { color: "var(--text-soft)" },
				className: "flex items-center gap-1 hover:text-[var(--accent)] min-h-[48px] px-3 cursor-pointer font-bold touch-manipulation",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Reset" })]
			})]
		}), !won ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "grid grid-cols-4 gap-2",
			children: cards.map((card, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				onClick: () => handleCardClick(i),
				style: {
					backgroundColor: card.isFlipped || card.isMatched ? "var(--card-subtle)" : "var(--card-solid)",
					borderColor: card.isFlipped || card.isMatched ? "var(--accent)" : "var(--card-border)",
					color: "var(--text)"
				},
				className: "h-14 sm:h-20 rounded-2xl border text-xl sm:text-2xl flex items-center justify-center transition-all duration-300 min-h-[48px] min-w-[48px] cursor-pointer shadow-xs active:scale-95 touch-manipulation select-none",
				children: card.isFlipped || card.isMatched ? card.symbol : "💖"
			}, card.id))
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "space-y-3 py-6 animate-fade-in",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-10 h-10 text-amber-500 mx-auto" }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
					style: { color: "var(--text)" },
					className: "font-serif text-xl font-bold",
					children: [
						"You Won in ",
						moves,
						" moves!"
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text)" },
					className: "font-script text-xl font-bold",
					children: "\"Your memory is as brilliant as your pure heart!\""
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: initGame,
					className: "theme-btn-accent min-h-[48px] px-6 py-2 rounded-full text-xs font-bold cursor-pointer touch-manipulation",
					children: "Play Again"
				})
			]
		})]
	});
};
var SpinWheelGame = ({ isDarkMode }) => {
	const canvasRef = (0, import_react.useRef)(null);
	const [spinning, setSpinning] = (0, import_react.useState)(false);
	const [selectedResult, setSelectedResult] = (0, import_react.useState)(null);
	const items = [
		"Your smile melts hearts",
		"Late night stargazing",
		"Warmest cozy hug",
		"Ice cream date",
		"Your laugh is melody",
		"Handwritten letter",
		"Sunset beach walk",
		"Endless warm memories"
	];
	const colors = [
		"#d6336c",
		"#9c36b5",
		"#e64980",
		"#be4bdb",
		"#7950f2",
		"#f03e3e",
		"#e03131",
		"#ae3ec9"
	];
	const drawWheel = (angle) => {
		const canvas = canvasRef.current;
		if (!canvas) return;
		const ctx = canvas.getContext("2d");
		if (!ctx) return;
		const size = canvas.width;
		const center = size / 2;
		const radius = center - 8;
		const sliceAngle = 2 * Math.PI / items.length;
		ctx.clearRect(0, 0, size, size);
		items.forEach((item, i) => {
			const start = angle + i * sliceAngle;
			const end = start + sliceAngle;
			ctx.beginPath();
			ctx.moveTo(center, center);
			ctx.arc(center, center, radius, start, end);
			ctx.closePath();
			ctx.fillStyle = colors[i % colors.length];
			ctx.fill();
			ctx.strokeStyle = "#ffffff";
			ctx.lineWidth = 1.5;
			ctx.stroke();
			ctx.save();
			ctx.translate(center, center);
			ctx.rotate(start + sliceAngle / 2);
			ctx.textAlign = "right";
			ctx.fillStyle = "#ffffff";
			ctx.font = "bold 11px sans-serif";
			ctx.shadowColor = "rgba(0,0,0,0.7)";
			ctx.shadowBlur = 4;
			ctx.fillText(item.slice(0, 16), radius - 18, 4);
			ctx.restore();
		});
		ctx.beginPath();
		ctx.arc(center, center, 20, 0, 2 * Math.PI);
		ctx.fillStyle = "#ffffff";
		ctx.fill();
		ctx.strokeStyle = "#d6336c";
		ctx.lineWidth = 3;
		ctx.stroke();
	};
	(0, import_react.useEffect)(() => {
		drawWheel(0);
	}, []);
	const spin = () => {
		if (spinning) return;
		setSpinning(true);
		setSelectedResult(null);
		romanticAudio.playChime();
		let currentAngle = 0;
		const totalSpins = 4 + Math.random() * 4;
		const duration = 3e3;
		const startTime = performance.now();
		const animateSpin = (now) => {
			const elapsed = now - startTime;
			const progress = Math.min(elapsed / duration, 1);
			currentAngle = (1 - Math.pow(1 - progress, 3)) * (totalSpins * 2 * Math.PI);
			drawWheel(currentAngle);
			if (progress < 1) requestAnimationFrame(animateSpin);
			else {
				setSpinning(false);
				const normalized = (2 * Math.PI - currentAngle % (2 * Math.PI)) % (2 * Math.PI);
				const sliceAngle = 2 * Math.PI / items.length;
				const index = Math.floor(normalized / sliceAngle);
				setSelectedResult(items[index]);
			}
		};
		requestAnimationFrame(animateSpin);
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-4 text-center max-w-xs mx-auto",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "relative inline-block max-w-full",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("canvas", {
					ref: canvasRef,
					width: 280,
					height: 280,
					style: { borderColor: "var(--card-border)" },
					className: "rounded-full shadow-lg border-2 max-w-[250px] sm:max-w-[280px] w-full h-auto aspect-square"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "absolute top-1/2 -right-3 -translate-y-1/2 w-0 h-0 border-y-8 border-y-transparent border-r-14 border-r-[var(--accent)] z-10" })]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				onClick: spin,
				disabled: spinning,
				className: "theme-btn-accent min-h-[48px] px-6 py-3 rounded-full text-xs font-bold active:scale-95 disabled:opacity-50 cursor-pointer touch-manipulation",
				children: spinning ? "Spinning with Magic..." : "Spin the Wheel! ✨"
			}) }),
			selectedResult && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					backgroundColor: "var(--card-subtle)",
					borderColor: "var(--card-border)"
				},
				className: "p-4 rounded-2xl border animate-fade-in shadow-xs",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: "var(--accent)" },
					className: "text-[10px] uppercase tracking-widest font-bold block mb-1",
					children: "The Wheel Decided:"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: { color: "var(--text)" },
					className: "font-serif text-lg font-bold",
					children: [
						"\"",
						selectedResult,
						"\""
					]
				})]
			})
		]
	});
};
var ScratchCardGame = ({ name, isDarkMode }) => {
	const canvasRef = (0, import_react.useRef)(null);
	const [scratchedPercent, setScratchedPercent] = (0, import_react.useState)(0);
	const initCanvas = () => {
		const canvas = canvasRef.current;
		if (!canvas) return;
		const ctx = canvas.getContext("2d");
		if (!ctx) return;
		ctx.globalCompositeOperation = "source-over";
		const grad = ctx.createLinearGradient(0, 0, canvas.width, canvas.height);
		grad.addColorStop(0, "#d6336c");
		grad.addColorStop(.5, "#e64980");
		grad.addColorStop(1, "#be4bdb");
		ctx.fillStyle = grad;
		ctx.fillRect(0, 0, canvas.width, canvas.height);
		ctx.fillStyle = "#ffffff";
		ctx.font = "bold 14px sans-serif";
		ctx.textAlign = "center";
		ctx.shadowColor = "rgba(0,0,0,0.5)";
		ctx.shadowBlur = 3;
		ctx.fillText("✨ Scratch here with your finger ✨", canvas.width / 2, canvas.height / 2 + 5);
		setScratchedPercent(0);
	};
	(0, import_react.useEffect)(() => {
		initCanvas();
	}, []);
	const scratch = (clientX, clientY) => {
		const canvas = canvasRef.current;
		if (!canvas) return;
		const ctx = canvas.getContext("2d");
		if (!ctx) return;
		const rect = canvas.getBoundingClientRect();
		const x = clientX - rect.left;
		const y = clientY - rect.top;
		ctx.globalCompositeOperation = "destination-out";
		ctx.beginPath();
		ctx.arc(x, y, 22, 0, Math.PI * 2);
		ctx.fill();
		setScratchedPercent((p) => Math.min(p + 3, 100));
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-4 text-center max-w-xs mx-auto w-full",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				style: { color: "var(--text-soft)" },
				className: "text-xs font-medium",
				children: "Rub the card with your finger to reveal a secret note"
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: { borderColor: "var(--card-border)" },
				className: "relative w-full max-w-[280px] sm:max-w-xs h-40 sm:h-44 mx-auto rounded-2xl overflow-hidden shadow-md border-2",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: {
						backgroundColor: "var(--card-solid)",
						color: "var(--text)"
					},
					className: "absolute inset-0 p-4 flex flex-col items-center justify-center text-center",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-6 h-6 fill-[var(--accent)] text-[var(--accent)] mb-1 animate-heartbeat" }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
							style: { color: "var(--accent)" },
							className: "font-serif text-sm font-bold",
							children: ["For ", name]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							style: { color: "var(--text)" },
							className: "font-script text-lg leading-snug mt-1 font-bold",
							children: "\"Behind every mystery, you are the most wonderful thought on my mind.\""
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("canvas", {
					ref: canvasRef,
					width: 288,
					height: 176,
					onMouseMove: (e) => e.buttons === 1 && scratch(e.clientX, e.clientY),
					onTouchMove: (e) => scratch(e.touches[0].clientX, e.touches[0].clientY),
					className: "absolute inset-0 cursor-pointer touch-none w-full h-full"
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				onClick: initCanvas,
				style: {
					borderColor: "var(--card-border)",
					color: "var(--accent)",
					backgroundColor: "var(--card-subtle)"
				},
				className: "min-h-[48px] px-6 py-2.5 rounded-full border text-xs font-bold hover:bg-[var(--card-border)] cursor-pointer touch-manipulation",
				children: "Reset Foil"
			})
		]
	});
};
var LoveMeterGame = ({ name, onUpdateHighScore }) => {
	const [percent, setPercent] = (0, import_react.useState)(0);
	const [calculating, setCalculating] = (0, import_react.useState)(false);
	const calculate = () => {
		setCalculating(true);
		setPercent(0);
		romanticAudio.playChime();
		let p = 0;
		const timer = setInterval(() => {
			p += 4;
			if (p >= 100) {
				p = 100;
				clearInterval(timer);
				setCalculating(false);
				onUpdateHighScore?.("loveMeter", 100);
			}
			setPercent(p);
		}, 45);
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 text-center max-w-sm mx-auto py-4",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "space-y-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
					style: { color: "var(--text)" },
					className: "font-serif text-xl font-bold",
					children: "Cosmic Connection Meter"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text-soft)" },
					className: "text-xs font-medium",
					children: "Calculating the harmony between our souls..."
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "relative w-40 h-40 mx-auto flex items-center justify-center",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("svg", {
					className: "w-full h-full -rotate-90",
					viewBox: "0 0 100 100",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("circle", {
						cx: "50",
						cy: "50",
						r: "42",
						style: { stroke: "var(--card-subtle)" },
						className: "fill-none stroke-[8]"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("circle", {
						cx: "50",
						cy: "50",
						r: "42",
						style: { stroke: "var(--accent)" },
						className: "fill-none stroke-[8] transition-all duration-100",
						strokeDasharray: "264",
						strokeDashoffset: 264 - 264 * percent / 100,
						strokeLinecap: "round"
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "absolute inset-0 flex flex-col items-center justify-center",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
						style: { color: "var(--text)" },
						className: "font-serif text-3xl font-bold tabular-nums",
						children: [percent, "%"]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: { color: "var(--text-soft)" },
						className: "text-[10px] uppercase font-bold tracking-wider",
						children: "Harmony"
					})]
				})]
			}),
			percent === 100 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "animate-fade-in space-y-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--accent)" },
					className: "font-serif text-sm font-bold",
					children: "Celestial Match: 100% Unconditional!"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					style: { color: "var(--text)" },
					className: "text-xs italic font-medium",
					children: "\"Both mathematics and destiny agree: you are completely treasured.\""
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				onClick: calculate,
				disabled: calculating,
				className: "theme-btn-accent min-h-[44px] px-6 py-2.5 rounded-full text-xs font-bold active:scale-95 disabled:opacity-50 cursor-pointer",
				children: calculating ? "Analyzing Stars..." : "Calculate Connection 💕"
			})
		]
	});
};
var TruthOrDareGame = ({ isDarkMode }) => {
	const [current, setCurrent] = (0, import_react.useState)(null);
	const truths = [
		"What was your first impression of me?",
		"What is the one thing that always makes you smile?",
		"If we could go anywhere right now, where would it be?",
		"What is your favorite memory of us talking?",
		"What is a song that reminds you of me?",
		"What is your favorite quality in a person?"
	];
	const dares = [
		"Send me a voice note saying 'Good Morning'!",
		"Tell me a joke that will make me laugh.",
		"Choose a song for me to listen to right now.",
		"Describe me using only three emojis.",
		"Send me the last photo you took (if it's not too private!).",
		"Tell me one thing you've never told anyone else."
	];
	const pick = (type) => {
		const list = type === "Truth" ? truths : dares;
		const text = list[Math.floor(Math.random() * list.length)];
		setCurrent({
			type,
			text
		});
		romanticAudio.playChime();
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 text-center max-w-sm mx-auto py-4",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "space-y-1",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
				style: { color: "var(--text)" },
				className: "font-serif text-xl font-bold",
				children: "Truth or Dare"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				style: { color: "var(--text-soft)" },
				className: "text-xs font-medium",
				children: "Pick a side for a sweet surprise!"
			})]
		}), !current ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "grid grid-cols-2 gap-4",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				onClick: () => pick("Truth"),
				style: {
					backgroundColor: "var(--card-solid)",
					borderColor: "var(--card-border)"
				},
				className: "h-32 rounded-3xl border flex flex-col items-center justify-center gap-2 hover:border-rose-400 transition-colors cursor-pointer shadow-sm group",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleQuestionMark, { className: "w-8 h-8 text-rose-500 group-hover:scale-110 transition-transform" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: "var(--accent)" },
					className: "font-bold",
					children: "Truth"
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				onClick: () => pick("Dare"),
				style: {
					backgroundColor: "var(--card-solid)",
					borderColor: "var(--card-border)"
				},
				className: "h-32 rounded-3xl border flex flex-col items-center justify-center gap-2 hover:border-rose-400 transition-colors cursor-pointer shadow-sm group",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Flame, { className: "w-8 h-8 text-rose-500 group-hover:scale-110 transition-transform" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					style: { color: "var(--accent)" },
					className: "font-bold",
					children: "Dare"
				})]
			})]
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "space-y-4 animate-scale-up",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					backgroundColor: "var(--card-subtle)",
					borderColor: "var(--card-border)"
				},
				className: "p-6 rounded-3xl border-2 shadow-sm",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
					style: { color: "var(--accent)" },
					className: "text-[10px] uppercase tracking-widest font-bold block mb-2",
					children: [current.type, " Challenge:"]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: { color: "var(--text)" },
					className: "font-serif text-lg font-bold leading-relaxed",
					children: [
						"\"",
						current.text,
						"\""
					]
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex gap-2",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: () => setCurrent(null),
					className: "flex-1 theme-btn-accent min-h-[44px] rounded-full text-xs font-bold cursor-pointer",
					children: "Done! ✨"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: () => pick(current.type),
					className: "flex-1 min-h-[44px] rounded-full border border-[var(--card-border)] text-[var(--text)] text-xs font-bold hover:bg-[var(--card-subtle)] cursor-pointer",
					children: "New One"
				})]
			})]
		})]
	});
};
//#endregion
//#region src/components/GallerySection.tsx
function isVideoMedia(photo) {
	if (photo.resourceType === "video") return true;
	const target = (photo.url || photo.storagePath || "").toLowerCase().split("?")[0];
	return target.endsWith(".mp4") || target.endsWith(".webm") || target.endsWith(".mov");
}
var DEFAULT_CURATED_MEMORIES = [
	{
		id: "curated-1",
		url: "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791174014/Dreamy_Monochrome_Romance_with_Hearts_cie0p4.png",
		caption: "Dreamy romance bathed in infinite hearts ✨",
		likes: 12,
		isCurated: true,
		type: "curated"
	},
	{
		id: "curated-2",
		url: "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png",
		caption: "Golden gaze that lights up my whole universe 🌙",
		likes: 18,
		isCurated: true,
		type: "curated"
	},
	{
		id: "curated-3",
		url: "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791190420/Kashish_Silver_Calligraphy_with_Hearts_d0gbuz.png",
		caption: "Kashish — the most poetic name in the world 💖",
		likes: 24,
		isCurated: true,
		type: "curated"
	},
	{
		id: "curated-4",
		url: "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791191256/Royal_Purple_Eye_Portrait_Icon_vbflga.png",
		caption: "Eyes holding safe harbors and quiet grace 👑",
		likes: 9,
		isCurated: true,
		type: "curated"
	}
];
var GalleryPhotoCard = (0, import_react.memo)(({ photo, isLiked, isImgLoaded, onOpen, onLike, onMediaReady }) => {
	const isVideo = isVideoMedia(photo);
	const displaySquareUrl = isVideo ? photo.url : CloudinarySyncManager.getSquareImageUrl(photo.url, 800);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(motion.div, {
		initial: {
			opacity: 0,
			scale: .96
		},
		animate: {
			opacity: 1,
			scale: 1
		},
		transition: LIQUID_SPRING,
		onClick: () => onOpen(photo),
		style: {
			backgroundColor: "var(--card)",
			borderColor: "var(--card-border)",
			boxShadow: "0 4px 16px var(--shadow-color)"
		},
		className: "cv-card-auto group relative rounded-2xl overflow-hidden border cursor-pointer select-none transition-transform active:scale-[0.97]",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "aspect-square w-full overflow-hidden bg-zinc-900/10 dark:bg-black/40 relative",
			children: [
				!isImgLoaded && !isVideo && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "absolute inset-0 bg-rose-500/10 animate-pulse flex items-center justify-center pointer-events-none",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-5 h-5 text-[var(--accent)] animate-spin opacity-50" })
				}),
				isVideo ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
					src: photo.url || photo.storagePath,
					muted: true,
					playsInline: true,
					loop: true,
					preload: "metadata",
					onLoadedData: () => onMediaReady(photo.id),
					onMouseOver: (e) => e.currentTarget.play().catch(() => {}),
					onMouseOut: (e) => e.currentTarget.pause(),
					className: "w-full h-full object-cover aspect-square transition-transform duration-300 group-hover:scale-105"
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(PrivateStorageImage, {
					storagePath: photo.storagePath,
					fallbackUrl: displaySquareUrl,
					cloudinaryWidth: 800,
					alt: photo.caption,
					loading: "lazy",
					decoding: "async",
					onLoad: () => onMediaReady(photo.id),
					onError: () => onMediaReady(photo.id),
					className: "w-full h-full object-cover aspect-square transition-transform duration-300 group-hover:scale-105"
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "absolute top-2 left-2 flex items-center gap-1.5",
					children: photo.type === "surprise" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
						className: "px-2 py-0.5 rounded-full text-[9px] font-extrabold uppercase tracking-wider bg-rose-500/90 text-white backdrop-blur-md shadow-xs flex items-center gap-1",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-2.5 h-2.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Surprise" })]
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: (e) => onLike(photo, e),
					"aria-label": "Like photo",
					className: `absolute top-2 right-2 w-8 h-8 rounded-full flex items-center justify-center backdrop-blur-md transition-transform active:scale-[0.97] ${isLiked ? "bg-rose-500 text-white shadow-md" : "bg-black/40 text-white hover:bg-black/60"}`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: `w-4 h-4 ${isLiked ? "fill-white stroke-white" : "stroke-white"}` })
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/80 via-black/30 to-transparent p-3 pt-6 flex flex-col justify-end",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-white text-xs font-bold line-clamp-2 leading-tight drop-shadow-sm",
						children: photo.caption
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between text-[10px] text-white/80 font-medium pt-1",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
							className: "flex items-center gap-1",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: `w-3 h-3 ${isLiked ? "text-rose-400 fill-rose-400" : "text-white/70"}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: photo.likes })]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							className: "text-white/60 text-[9px] uppercase tracking-wider",
							children: "View"
						})]
					})]
				})
			]
		})
	});
});
var GallerySection = ({ name, isDarkMode }) => {
	const site = useSite();
	const hideDefaults = site.hideDefaultGallery;
	const targetFolder = site.cloudinaryGalleryFolder && site.cloudinaryGalleryFolder !== "memories_of_kashish" ? site.cloudinaryGalleryFolder : DEFAULT_CLOUDINARY_GALLERY_FOLDER;
	const [firestorePhotos, setFirestorePhotos] = (0, import_react.useState)([]);
	const [cloudinaryFolderPhotos, setCloudinaryFolderPhotos] = (0, import_react.useState)(() => CloudinarySyncManager.getCachedPhotos(DEFAULT_CLOUDINARY_GALLERY_FOLDER));
	const [isLoadingFolder, setIsLoadingFolder] = (0, import_react.useState)(true);
	const [isSyncingFolder, setIsSyncingFolder] = (0, import_react.useState)(false);
	const [loadedImageIds, setLoadedImageIds] = (0, import_react.useState)({});
	const [photos, setPhotos] = (0, import_react.useState)(() => {
		try {
			const cached = localStorage.getItem("kashish_cached_gallery");
			if (cached !== null) {
				const parsed = JSON.parse(cached);
				if (Array.isArray(parsed)) return hideDefaults ? parsed.filter((p) => !p?.isCurated) : parsed;
			}
		} catch {}
		return hideDefaults ? [] : DEFAULT_CURATED_MEMORIES;
	});
	const [filter, setFilter] = (0, import_react.useState)("all");
	const [selectedPhoto, setSelectedPhoto] = (0, import_react.useState)(null);
	const [isUploadModalOpen, setIsUploadModalOpen] = (0, import_react.useState)(false);
	const [isUploading, setIsUploading] = (0, import_react.useState)(false);
	const [uploadProgress, setUploadProgress] = (0, import_react.useState)(0);
	const [uploadError, setUploadError] = (0, import_react.useState)(null);
	const [isSuccess, setIsSuccess] = (0, import_react.useState)(false);
	const [previewImage, setPreviewImage] = (0, import_react.useState)(null);
	const [previewIsVideo, setPreviewIsVideo] = (0, import_react.useState)(false);
	const [selectedRawFile, setSelectedRawFile] = (0, import_react.useState)(null);
	const [captionInput, setCaptionInput] = (0, import_react.useState)("");
	const [userLikedPhotos, setUserLikedPhotos] = (0, import_react.useState)(() => {
		try {
			const saved = localStorage.getItem("kashish_liked_photos");
			return saved ? JSON.parse(saved) : {};
		} catch {
			return {};
		}
	});
	const fileInputRef = (0, import_react.useRef)(null);
	const cameraInputRef = (0, import_react.useRef)(null);
	(0, import_react.useEffect)(() => {
		let unsubMedia = null;
		const unsubAuth = onAuthStateChanged(auth, (user) => {
			if (unsubMedia) {
				unsubMedia();
				unsubMedia = null;
			}
			if (!user) return;
			const q = query(collection(db, "media"), orderBy("createdAt", "desc"), limit(120));
			unsubMedia = onSnapshot(q, (snap) => {
				const remoteItems = [];
				snap.forEach((docSnap) => {
					const d = docSnap.data();
					if (d.isChunk) return;
					if (d.category === "Gallery" || d.category === "Uploads From Her" || !d.category) remoteItems.push({
						id: docSnap.id,
						url: d.url || "",
						storagePath: d.storagePath || "",
						cloudinaryPublicId: d.cloudinaryPublicId || "",
						resourceType: d.type === "video" ? "video" : "image",
						caption: d.name || d.caption || "Memory",
						timestamp: d.createdAt || Date.now(),
						likes: d.likes || 1,
						views: d.views || 0,
						isCurated: d.uploadedBy !== "her",
						isFirestore: true,
						type: d.uploadedBy === "her" ? "surprise" : "curated"
					});
				});
				setFirestorePhotos(remoteItems);
			}, (err) => {
				console.error("[GallerySection] media sync error:", err?.message || err);
			});
		});
		return () => {
			if (unsubMedia) unsubMedia();
			unsubAuth();
		};
	}, []);
	const handleManualFolderSync = async (showFeedback = false) => {
		setIsSyncingFolder(true);
		try {
			const res = await CloudinarySyncManager.fetchPhotosFromFolder(targetFolder);
			if (res.items.length > 0) setCloudinaryFolderPhotos(res.items);
			if (showFeedback) showNativeToast(res.items.length > 0 ? `Synced ${res.items.length} memories from ${targetFolder} 💖` : `Checked ${targetFolder} folder ✨`);
		} catch {} finally {
			setIsLoadingFolder(false);
			setIsSyncingFolder(false);
		}
	};
	(0, import_react.useEffect)(() => {
		let cancelled = false;
		setIsLoadingFolder(true);
		const pullFolder = async () => {
			setIsSyncingFolder(true);
			try {
				const res = await CloudinarySyncManager.fetchPhotosFromFolder(targetFolder);
				if (!cancelled && res.items.length > 0) setCloudinaryFolderPhotos(res.items);
			} catch {} finally {
				if (!cancelled) {
					setIsLoadingFolder(false);
					setIsSyncingFolder(false);
				}
			}
		};
		pullFolder();
		const interval = window.setInterval(() => {
			pullFolder();
		}, 25e3);
		return () => {
			cancelled = true;
			window.clearInterval(interval);
		};
	}, [targetFolder]);
	(0, import_react.useEffect)(() => {
		const seenKeys = /* @__PURE__ */ new Set();
		const merged = [];
		const addUnique = (item) => {
			const key = item.cloudinaryPublicId || (item.storagePath?.startsWith("cloudinary:") ? item.storagePath.replace(/^cloudinary:/, "") : "") || item.url;
			if (!key || seenKeys.has(key)) return;
			seenKeys.add(key);
			if (item.url) seenKeys.add(item.url);
			merged.push(item);
		};
		firestorePhotos.forEach(addUnique);
		cloudinaryFolderPhotos.forEach(addUnique);
		if (!hideDefaults) DEFAULT_CURATED_MEMORIES.forEach(addUnique);
		setPhotos(merged);
	}, [
		firestorePhotos,
		cloudinaryFolderPhotos,
		hideDefaults
	]);
	(0, import_react.useEffect)(() => {
		try {
			localStorage.setItem("kashish_liked_photos", JSON.stringify(userLikedPhotos));
		} catch {}
	}, [userLikedPhotos]);
	(0, import_react.useEffect)(() => {
		if (!selectedPhoto && !isUploadModalOpen) return;
		const prevBodyOverflow = document.body.style.overflow;
		const prevHtmlOverflow = document.documentElement.style.overflow;
		document.body.style.overflow = "hidden";
		document.documentElement.style.overflow = "hidden";
		const handleKeyDown = (e) => {
			if (e.key === "Escape") {
				if (selectedPhoto) setSelectedPhoto(null);
				else if (isUploadModalOpen && !isUploading) {
					setIsUploadModalOpen(false);
					setPreviewImage(null);
				}
			}
		};
		window.addEventListener("keydown", handleKeyDown);
		return () => {
			document.body.style.overflow = prevBodyOverflow;
			document.documentElement.style.overflow = prevHtmlOverflow;
			window.removeEventListener("keydown", handleKeyDown);
		};
	}, [
		selectedPhoto,
		isUploadModalOpen,
		isUploading
	]);
	const handleFileChange = (e) => {
		const file = e.target.files?.[0];
		e.target.value = "";
		if (!file) return;
		const isImg = file.type.startsWith("image/");
		const isVid = file.type.startsWith("video/");
		if (!isImg && !isVid) {
			showNativeToast("Please select a valid image or video file");
			return;
		}
		setUploadError(null);
		setUploadProgress(0);
		if (isVid) {
			if (file.size > 26214400) {
				showNativeToast("Video size must be under 25 MB");
				return;
			}
			const videoObjectUrl = URL.createObjectURL(file);
			setSelectedRawFile(file);
			setPreviewIsVideo(true);
			setPreviewImage(videoObjectUrl);
			setIsUploadModalOpen(true);
			return;
		}
		if (file.size > 10485760) {
			showNativeToast("Image size must be under 10 MB");
			return;
		}
		setSelectedRawFile(file);
		setPreviewIsVideo(false);
		const reader = new FileReader();
		reader.onload = (event) => {
			const img = new Image();
			img.onload = () => {
				const canvas = document.createElement("canvas");
				const maxDim = 1400;
				let width = img.width;
				let height = img.height;
				if (width > height && width > maxDim) {
					height = Math.round(height * maxDim / width);
					width = maxDim;
				} else if (height > maxDim) {
					width = Math.round(width * maxDim / height);
					height = maxDim;
				}
				canvas.width = width;
				canvas.height = height;
				const ctx = canvas.getContext("2d");
				if (ctx) {
					ctx.drawImage(img, 0, 0, width, height);
					const compressedBase64 = canvas.toDataURL("image/jpeg", .85);
					setPreviewImage(compressedBase64);
					setIsUploadModalOpen(true);
				}
			};
			img.src = event.target?.result;
		};
		reader.readAsDataURL(file);
	};
	const handleUploadSubmit = async () => {
		if (!previewImage) return;
		setIsUploading(true);
		setUploadProgress(1);
		setUploadError(null);
		triggerHaptic(60);
		const caption = captionInput.trim() || "A sweet surprise memory for you 💕";
		try {
			const uploaded = await uploadMediaToCloudinary(previewIsVideo && selectedRawFile ? selectedRawFile : previewImage, "memories", (pct) => setUploadProgress(pct));
			const newPhoto = {
				id: `surprise-${Date.now()}`,
				url: uploaded.secureUrl,
				storagePath: uploaded.secureUrl,
				cloudinaryPublicId: uploaded.publicId,
				resourceType: uploaded.resourceType,
				caption,
				timestamp: Date.now(),
				likes: 1,
				type: "surprise"
			};
			setPhotos((prev) => {
				const next = [newPhoto, ...prev];
				try {
					localStorage.setItem("kashish_cached_gallery", JSON.stringify(next.slice(0, 30)));
				} catch {}
				return next;
			});
			incrementStat("selfies_sent");
			showNativeToast("Added to Gallery! 💖");
			logNativeActivity(`📸 ${name} uploaded a new photo to Gallery: "${caption}"`);
			setIsSuccess(true);
			setTimeout(() => {
				setIsSuccess(false);
				setIsUploadModalOpen(false);
				setPreviewImage(null);
				setSelectedRawFile(null);
				setPreviewIsVideo(false);
				setUploadProgress(0);
				setCaptionInput("");
			}, 1400);
		} catch (error) {
			console.error("Gallery upload error:", error);
			const msg = error?.message || "Upload failed.";
			setUploadError(msg);
			showNativeToast(msg);
		} finally {
			setIsUploading(false);
		}
	};
	const handleLike = (0, import_react.useCallback)((photo, e) => {
		if (e) e.stopPropagation();
		triggerHaptic(40);
		setUserLikedPhotos((prev) => {
			const newLikedStatus = !prev[photo.id];
			setPhotos((currPhotos) => {
				const next = currPhotos.map((p) => {
					if (p.id === photo.id) return {
						...p,
						likes: newLikedStatus ? p.likes + 1 : Math.max(0, p.likes - 1)
					};
					return p;
				});
				try {
					localStorage.setItem("kashish_cached_gallery", JSON.stringify(next.slice(0, 30)));
				} catch {}
				return next;
			});
			setSelectedPhoto((currSelected) => currSelected && currSelected.id === photo.id ? {
				...currSelected,
				likes: newLikedStatus ? currSelected.likes + 1 : Math.max(0, currSelected.likes - 1)
			} : currSelected);
			return {
				...prev,
				[photo.id]: newLikedStatus
			};
		});
	}, []);
	const handleOpenPhoto = (0, import_react.useCallback)((photo) => {
		triggerHaptic(30);
		setSelectedPhoto(photo);
		logNativeActivity(`🖼️ Viewed media: "${photo.caption}"`, false, "media_viewed");
		if (photo.isFirestore) updateDoc(doc(db, "media", photo.id), { views: increment(1) }).catch(() => {});
	}, []);
	const handleMediaReady = (0, import_react.useCallback)((photoId) => {
		setLoadedImageIds((prev) => prev[photoId] ? prev : {
			...prev,
			[photoId]: true
		});
	}, []);
	const filteredPhotos = photos.filter((p) => {
		if (filter === "surprise") return p.type === "surprise";
		if (filter === "curated") return p.isCurated;
		return true;
	});
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 animate-fade-in max-w-5xl mx-auto pb-16",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
				style: {
					backgroundColor: "var(--card)",
					borderColor: "var(--card-border)",
					boxShadow: "0 6px 24px var(--shadow-color)"
				},
				className: "relative overflow-hidden rounded-3xl p-6 sm:p-8 border text-center transition-all",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "max-w-2xl mx-auto space-y-3",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider bg-rose-500/10 border border-rose-500/20 text-[var(--accent)]",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Cherished Sanctuary" })]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h1", {
							className: "font-serif text-3xl sm:text-4xl font-bold flex items-center justify-center gap-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Images, { className: "w-8 h-8 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Memories of Kashish 💖" })]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-xs sm:text-sm text-[var(--text-soft)] font-medium leading-relaxed",
							children: "Every photo carries a gentle whisper of love. Add a new surprise picture anytime — it instantly pops up with love and sends a surprise notification! ✨"
						}),
						site.features?.galleryUpload !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "pt-3 flex flex-wrap items-center justify-center gap-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								onClick: () => {
									triggerHaptic(40);
									fileInputRef.current?.click();
								},
								style: {
									background: "linear-gradient(135deg, #ec4899 0%, #e11d48 50%, #be123c 100%)",
									boxShadow: "0 6px 20px rgba(225, 29, 72, 0.4)"
								},
								className: "px-5 py-3 rounded-2xl text-white font-bold text-xs sm:text-sm flex items-center gap-2 hover:scale-105 active:scale-95 transition-all cursor-pointer shadow-md",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "w-4 h-4 stroke-[3]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Add Surprise Photo" })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								onClick: () => {
									triggerHaptic(40);
									if (isNativeApp()) requestNativePermissions(["CAMERA"]);
									cameraInputRef.current?.click();
								},
								style: {
									backgroundColor: "var(--card-subtle)",
									borderColor: "var(--card-border)",
									color: "var(--text)"
								},
								className: "px-4 py-3 rounded-2xl border font-bold text-xs sm:text-sm flex items-center gap-2 hover:scale-105 active:scale-95 transition-all cursor-pointer shadow-xs",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Camera, { className: "w-4 h-4 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Take Live Pic" })]
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "file",
							ref: fileInputRef,
							onChange: handleFileChange,
							accept: "image/png,image/jpeg,image/webp,image/gif,video/mp4,video/webm,video/quicktime",
							className: "hidden"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "file",
							ref: cameraInputRef,
							onChange: handleFileChange,
							accept: "image/*",
							capture: "user",
							className: "hidden"
						})
					]
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
				slotId: "gallery_top",
				isDarkMode
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between gap-2 overflow-x-auto px-1 py-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							onClick: () => {
								triggerHaptic(20);
								setFilter("all");
							},
							className: `px-3.5 py-1.5 rounded-full text-xs font-bold transition-all ${filter === "all" ? "bg-rose-500 text-white shadow-sm" : "bg-[var(--card-subtle)] text-[var(--text-soft)] border border-[var(--card-border)] hover:text-[var(--text)]"}`,
							children: [
								"All Moments (",
								photos.length,
								")"
							]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							onClick: () => {
								triggerHaptic(20);
								setFilter("surprise");
							},
							className: `px-3.5 py-1.5 rounded-full text-xs font-bold transition-all ${filter === "surprise" ? "bg-rose-500 text-white shadow-sm" : "bg-[var(--card-subtle)] text-[var(--text-soft)] border border-[var(--card-border)] hover:text-[var(--text)]"}`,
							children: "✨ Surprises & Selfies"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							onClick: () => {
								triggerHaptic(20);
								setFilter("curated");
							},
							className: `px-3.5 py-1.5 rounded-full text-xs font-bold transition-all ${filter === "curated" ? "bg-rose-500 text-white shadow-sm" : "bg-[var(--card-subtle)] text-[var(--text-soft)] border border-[var(--card-border)] hover:text-[var(--text)]"}`,
							children: "💌 Cherished Moments"
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2 shrink-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
						type: "button",
						onClick: () => {
							triggerHaptic(25);
							handleManualFolderSync(true);
						},
						disabled: isSyncingFolder,
						title: `Sync photos from Cloudinary folder "${targetFolder}"`,
						className: "inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-[11px] font-bold bg-[var(--card-subtle)] text-[var(--text-soft)] border border-[var(--card-border)] hover:text-[var(--text)] transition-all cursor-pointer disabled:opacity-60",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: `w-3.5 h-3.5 text-[var(--accent)] ${isSyncingFolder ? "animate-spin" : ""}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: isSyncingFolder ? "Syncing..." : "Sync Memories" })]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-[11px] font-semibold text-[var(--text-soft)] hidden md:inline",
						children: "Tap any photo to view full size"
					})]
				})]
			}),
			isLoadingFolder && filteredPhotos.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3 sm:gap-4",
				"aria-busy": "true",
				children: Array.from({ length: 8 }).map((_, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						backgroundColor: "var(--card)",
						borderColor: "var(--card-border)"
					},
					className: "rounded-2xl overflow-hidden border",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "aspect-square w-full bg-rose-500/10 animate-pulse flex flex-col items-center justify-center gap-2 p-4",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-6 h-6 text-[var(--accent)] animate-spin opacity-60" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							className: "text-[10px] font-semibold text-[var(--text-soft)] opacity-75",
							children: "Loading memory..."
						})]
					})
				}, `skeleton-${idx}`))
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3 sm:gap-4",
				children: filteredPhotos.map((photo) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(GalleryPhotoCard, {
					photo,
					isLiked: !!userLikedPhotos[photo.id],
					isImgLoaded: !!loadedImageIds[photo.id],
					onOpen: handleOpenPhoto,
					onLike: handleLike,
					onMediaReady: handleMediaReady
				}, photo.id))
			}),
			!isLoadingFolder && filteredPhotos.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "py-16 text-center space-y-3",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "w-16 h-16 rounded-full bg-rose-500/10 text-rose-500 flex items-center justify-center mx-auto",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Images, { className: "w-8 h-8" })
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
						className: "text-base font-bold text-[var(--text)]",
						children: "No photos found in this tab"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs text-[var(--text-soft)]",
						children: "Tap the button above to add a sweet surprise photo!"
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
				slotId: "gallery_bottom",
				isDarkMode
			}),
			typeof document !== "undefined" && (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsx)(AnimatePresence, { children: isUploadModalOpen && previewImage && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 z-[1200] w-screen h-[100dvh] max-h-[100dvh] overflow-y-auto overscroll-contain flex items-center justify-center p-4 bg-black/75 backdrop-blur-sm animate-fade-in",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(motion.div, {
					initial: {
						scale: .94,
						opacity: 0,
						y: 12
					},
					animate: {
						scale: 1,
						opacity: 1,
						y: 0
					},
					exit: {
						scale: .94,
						opacity: 0,
						y: 12
					},
					transition: LIQUID_SPRING,
					style: {
						backgroundColor: "var(--card)",
						borderColor: "var(--card-border)",
						color: "var(--text)"
					},
					className: "relative w-full max-w-md rounded-3xl border shadow-2xl overflow-hidden p-5 space-y-4 my-auto",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							onClick: () => {
								if (!isUploading) {
									setIsUploadModalOpen(false);
									setPreviewImage(null);
								}
							},
							disabled: isUploading,
							className: "absolute top-4 right-4 p-2 rounded-full bg-black/10 dark:bg-white/10 hover:bg-black/20 text-[var(--text)] transition-colors cursor-pointer",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-5 h-5" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "text-center space-y-1 pt-1",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
								className: "font-serif text-lg font-bold flex items-center justify-center gap-2",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-5 h-5 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Add New Surprise Photo" })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] text-[var(--text-soft)]",
								children: "This photo will be visible in the room and will trigger a notification to the APK!"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "aspect-[4/3] rounded-2xl overflow-hidden bg-black/20 border border-white/10 relative",
							children: previewIsVideo ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
								src: previewImage,
								controls: true,
								playsInline: true,
								className: "w-full h-full object-cover"
							}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
								src: previewImage,
								alt: "Upload Preview",
								loading: "lazy",
								decoding: "async",
								className: "w-full h-full object-cover"
							})
						}),
						isUploading && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-1.5",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center justify-between text-[11px] font-bold text-[var(--accent)]",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Uploading to Cloudinary..." }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [uploadProgress, "%"] })]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "w-full h-2 rounded-full bg-black/10 dark:bg-white/10 overflow-hidden",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "w-full h-full bg-gradient-to-r from-pink-500 to-rose-600 origin-left transition-transform duration-200",
									style: { transform: `scaleX(${Math.max(0, Math.min(1, uploadProgress / 100))})` }
								})
							})]
						}),
						uploadError && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "p-3 rounded-xl bg-rose-500/15 border border-rose-500/30 text-rose-500 text-xs font-semibold leading-relaxed",
							children: uploadError
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-1.5",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-[11px] font-bold text-[var(--text-soft)] uppercase tracking-wider block",
								children: "Add a Sweet Note / Caption:"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "text",
								value: captionInput,
								onChange: (e) => setCaptionInput(e.target.value),
								placeholder: "e.g. A cute surprise smile for you 💕",
								maxLength: 100,
								disabled: isUploading,
								className: "w-full px-4 py-2.5 rounded-xl border text-sm outline-none transition-colors",
								style: {
									backgroundColor: "var(--card-subtle)",
									borderColor: "var(--card-border)",
									color: "var(--text)"
								}
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "pt-2 flex gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: () => {
									setIsUploadModalOpen(false);
									setPreviewImage(null);
									setSelectedRawFile(null);
									setPreviewIsVideo(false);
									setUploadError(null);
									setUploadProgress(0);
								},
								disabled: isUploading,
								className: "flex-1 py-3 rounded-xl border text-xs font-bold text-[var(--text-soft)] hover:text-[var(--text)] transition-colors cursor-pointer",
								style: { borderColor: "var(--card-border)" },
								children: "Cancel"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: handleUploadSubmit,
								disabled: isUploading,
								style: { background: "linear-gradient(135deg, #ec4899 0%, #e11d48 100%)" },
								className: "flex-[2] py-3 rounded-xl text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg active:scale-95 transition-all cursor-pointer disabled:opacity-50",
								children: isUploading ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-4 h-4 animate-spin" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
									"Uploading (",
									uploadProgress,
									"%)..."
								] })] }) : isSuccess ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Surprise Added! 💖" })] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Upload, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Publish & Notify APK 💌" })] })
							})]
						})
					]
				})
			}) }), document.body),
			typeof document !== "undefined" && (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsx)(AnimatePresence, { children: selectedPhoto && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				onClick: () => setSelectedPhoto(null),
				className: "fixed inset-0 z-[1400] w-screen h-[100dvh] max-h-[100dvh] overflow-hidden overscroll-none bg-black/92 backdrop-blur-md flex flex-col justify-between p-4 sm:p-6 animate-fade-in select-none",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between text-white z-10 shrink-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "flex items-center gap-2",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-serif text-sm sm:text-base font-bold",
								children: selectedPhoto.type === "surprise" ? "✨ Sweet Surprise" : "💌 Cherished Memory"
							})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: (e) => handleLike(selectedPhoto, e),
								className: `p-2.5 rounded-full backdrop-blur-md transition-transform active:scale-90 ${userLikedPhotos[selectedPhoto.id] ? "bg-rose-500 text-white" : "bg-white/20 text-white"}`,
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: `w-5 h-5 ${userLikedPhotos[selectedPhoto.id] ? "fill-white stroke-white" : "stroke-white"}` })
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: () => setSelectedPhoto(null),
								className: "p-2.5 rounded-full bg-white/20 hover:bg-white/30 text-white transition-colors cursor-pointer",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-5 h-5" })
							})]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						onClick: (e) => e.stopPropagation(),
						className: "flex-1 min-h-0 flex items-center justify-center p-2 overflow-hidden",
						children: isVideoMedia(selectedPhoto) ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
							src: selectedPhoto.url || selectedPhoto.storagePath,
							controls: true,
							autoPlay: true,
							playsInline: true,
							className: "max-h-full max-w-full rounded-2xl object-contain shadow-2xl border border-white/10"
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ZoomablePhotoViewer, {
							storagePath: selectedPhoto.storagePath,
							fallbackUrl: selectedPhoto.url,
							alt: selectedPhoto.caption
						})
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						onClick: (e) => e.stopPropagation(),
						className: "bg-zinc-950/80 backdrop-blur-md border border-white/10 p-4 rounded-2xl max-w-xl mx-auto w-full text-center space-y-1.5 shrink-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-white text-sm sm:text-base font-bold",
							children: selectedPhoto.caption
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-center gap-4 text-xs text-white/60 font-medium",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "flex items-center gap-1",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3.5 h-3.5 text-rose-500 fill-rose-500" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [selectedPhoto.likes, " loves"] })]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "•" }),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Pinch or double-tap to zoom • Tap outside to close" })
							]
						})]
					})
				]
			}) }), document.body)
		]
	});
};
//#endregion
//#region src/components/SecretLetterSection.tsx
/**
* Normalizes input by trimming, converting to lowercase, and stripping all spaces and hyphens.
* Allows "Kashish143", "kashish143", "KASHISH143", "Kashish 143", etc.
*/
var normalizeInput = (str) => {
	return str.trim().toLowerCase().replace(/[\s\-_]+/g, "");
};
/**
* Generates valid dynamic date passwords for the Secret Letter in MMYYDD format.
* Format: Month (2 digits) + Year (last 2 digits) + Day (2 digits)
* E.g., for 4 October 2026: Month: 10, Year: 26, Day: 04 => "102604"
* Changes every single day automatically.
* Supports local device date and IST (with adjacent timezone safety).
*/
var getValidDatePasswords = () => {
	const passwords = /* @__PURE__ */ new Set();
	const now = /* @__PURE__ */ new Date();
	let istDate = now;
	try {
		istDate = new Date((/* @__PURE__ */ new Date()).toLocaleString("en-US", { timeZone: "Asia/Kolkata" }));
	} catch {
		istDate = now;
	}
	const formatMMYYDD = (d) => {
		return `${String(d.getMonth() + 1).padStart(2, "0")}${String(d.getFullYear()).slice(-2)}${String(d.getDate()).padStart(2, "0")}`;
	};
	[now, istDate].forEach((base) => {
		[
			-1,
			0,
			1
		].forEach((dayOffset) => {
			const d = new Date(base.getTime() + dayOffset * 24 * 60 * 60 * 1e3);
			passwords.add(formatMMYYDD(d));
		});
	});
	return Array.from(passwords);
};
var SecretLetterSection = ({ name, passwordHash, passwordHint, personalMessage, isDarkMode: _isDarkMode, onUnlockLetter }) => {
	const site = useSite();
	const [inputVal, setInputVal] = (0, import_react.useState)("");
	const [isUnlocked, setIsUnlocked] = (0, import_react.useState)(false);
	const [isShaking, setIsShaking] = (0, import_react.useState)(false);
	const [isMelting, setIsMelting] = (0, import_react.useState)(false);
	const [isVerifying, setIsVerifying] = (0, import_react.useState)(false);
	const [errorMsg, setErrorMsg] = (0, import_react.useState)("");
	const [showHint, setShowHint] = (0, import_react.useState)(false);
	const { greeting, lines } = (0, import_react.useMemo)(() => {
		const rawParagraphs = (personalMessage && personalMessage.trim().length > 0 ? personalMessage : site.personalMessage || "").split(/\n\s*\n/).map((p) => p.trim()).filter(Boolean);
		let extractedGreeting = `Dear ${name},`;
		let bodyParagraphs = rawParagraphs;
		if (rawParagraphs.length > 0 && rawParagraphs[0].toLowerCase().startsWith("dear")) {
			extractedGreeting = rawParagraphs[0];
			bodyParagraphs = rawParagraphs.slice(1);
		}
		const parsedLines = [];
		bodyParagraphs.forEach((paragraph, pIdx) => {
			const explicitLines = paragraph.split("\n").map((l) => l.trim()).filter(Boolean);
			const pLines = [];
			explicitLines.forEach((lineSegment) => {
				(lineSegment.match(/[^.!?]+[.!?]+(?:\s+|$)|[^.!?]+$/g) || [lineSegment]).forEach((sentence) => {
					const trimmed = sentence.trim();
					if (!trimmed) return;
					pLines.push(trimmed);
				});
			});
			pLines.forEach((lineText, lIdx) => {
				parsedLines.push({
					id: `dyn-${pIdx}-${lIdx}`,
					text: lineText,
					paragraphIndex: pIdx,
					isParagraphStart: lIdx === 0,
					isParagraphEnd: lIdx === pLines.length - 1
				});
			});
		});
		return {
			greeting: extractedGreeting,
			lines: parsedLines
		};
	}, [
		personalMessage,
		site.personalMessage,
		name
	]);
	const lineRefs = (0, import_react.useRef)([]);
	(0, import_react.useEffect)(() => {
		if (!isUnlocked || typeof window === "undefined") return;
		let ticking = false;
		const updateLineTransitions = () => {
			ticking = false;
			const isReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
			const vh = window.innerHeight;
			const viewportCenter = vh * .48;
			const focalHalfWidth = Math.max(135, Math.min(220, vh * .22));
			const plateauHalfWidth = 30;
			lineRefs.current.forEach((el) => {
				if (!el) return;
				if (isReducedMotion) {
					el.style.opacity = "1";
					el.style.transform = "none";
					return;
				}
				const rect = el.getBoundingClientRect();
				const elCenter = rect.top + rect.height / 2;
				const distFromCenter = Math.abs(elCenter - viewportCenter);
				let factor = 0;
				if (distFromCenter <= plateauHalfWidth) factor = 1;
				else if (distFromCenter < focalHalfWidth) {
					const t = (focalHalfWidth - distFromCenter) / (focalHalfWidth - plateauHalfWidth);
					factor = t * t * (3 - 2 * t);
				}
				const opacity = factor;
				const translateY = elCenter > viewportCenter ? (1 - factor) * 20 : -(1 - factor) * 16;
				el.style.opacity = opacity.toFixed(3);
				el.style.transform = `translate3d(0, ${translateY.toFixed(1)}px, 0)`;
			});
		};
		const handleScroll = () => {
			if (!ticking) {
				window.requestAnimationFrame(updateLineTransitions);
				ticking = true;
			}
		};
		const timer1 = setTimeout(updateLineTransitions, 30);
		const timer2 = setTimeout(updateLineTransitions, 180);
		window.addEventListener("scroll", handleScroll, { passive: true });
		window.addEventListener("resize", handleScroll, { passive: true });
		return () => {
			clearTimeout(timer1);
			clearTimeout(timer2);
			window.removeEventListener("scroll", handleScroll);
			window.removeEventListener("resize", handleScroll);
		};
	}, [isUnlocked, lines]);
	const triggerLetterUnlock = () => {
		setIsMelting(true);
		setErrorMsg("");
		triggerHaptic(40);
		showNativeToast("Letter Unlocked! 💌");
		logNativeActivity("💌 Kashish opened Secret Letter: A Letter For You");
		if (typeof document !== "undefined" && document.activeElement instanceof HTMLElement) document.activeElement.blur();
		romanticAudio.playChime();
		setTimeout(() => {
			setIsUnlocked(true);
			setIsMelting(false);
			onUnlockLetter?.();
			window.scrollTo(0, 0);
		}, 700);
	};
	const checkAutoUnlock = (val) => {
		if (!val || isVerifying || isMelting || isUnlocked) return;
		const normalized = normalizeInput(val);
		if (!normalized) return;
		if (getValidDatePasswords().includes(normalized)) triggerLetterUnlock();
	};
	(0, import_react.useEffect)(() => {
		if (inputVal && !isUnlocked && !isMelting) checkAutoUnlock(inputVal);
	}, [
		inputVal,
		isUnlocked,
		isMelting
	]);
	const handleInputChange = (val) => {
		setInputVal(val);
		setErrorMsg("");
		checkAutoUnlock(val);
	};
	const handleSubmit = async (e) => {
		e.preventDefault();
		if (!inputVal.trim() || isVerifying || isMelting || isUnlocked) return;
		setIsVerifying(true);
		try {
			const normalized = normalizeInput(inputVal);
			if (getValidDatePasswords().includes(normalized)) triggerLetterUnlock();
			else {
				logNativeActivity(`⚠️ <b>Failed Unlock Attempt</b> on Secret Letter\nInput: <code>${inputVal}</code>`);
				setIsShaking(true);
				setErrorMsg("Incorrect password. Try again.");
				romanticAudio.playChime();
				setTimeout(() => setIsShaking(false), 500);
			}
		} catch {
			setIsShaking(true);
			setErrorMsg("Incorrect password. Try again.");
			setTimeout(() => setIsShaking(false), 500);
		} finally {
			setIsVerifying(false);
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: `space-y-6 animate-fade-in pb-20 mx-auto ${isUnlocked ? "max-w-3xl" : "max-w-xl"}`,
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "text-center space-y-1",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h2", {
				style: { color: "var(--text)" },
				className: "font-serif text-3xl sm:text-4xl font-bold flex items-center justify-center gap-2",
				children: [isUnlocked ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LockOpen, { className: "w-6 h-6 text-emerald-500" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Lock, { className: "w-6 h-6 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "The Secret Letter" })]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				style: { color: "var(--text-soft)" },
				className: "text-xs sm:text-sm italic font-medium",
				children: "\"Some letters are kept special so only the right soul can read them.\""
			})]
		}), !isUnlocked ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			style: {
				backgroundColor: "var(--card-solid)",
				borderColor: "var(--card-border)",
				boxShadow: "0 8px 30px var(--shadow-color)"
			},
			className: "p-6 sm:p-10 rounded-3xl border text-center space-y-6 transition-all",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					style: {
						backgroundColor: "var(--accent)",
						boxShadow: isMelting ? "0 0 40px 12px rgba(251, 191, 36, 0.85), 0 0 25px rgba(244, 63, 94, 0.9)" : "0 10px 25px rgba(214, 51, 108, 0.45)",
						transform: isMelting ? "scale(1.15)" : "scale(1)",
						transition: "all 0.5s ease"
					},
					className: `w-20 h-20 rounded-full mx-auto flex items-center justify-center border-4 border-white/70 ${isShaking ? "animate-shake" : isMelting ? "animate-pulse" : "animate-heartbeat"}`,
					children: isMelting ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-9 h-9 text-amber-200 animate-spin" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Lock, { className: "w-9 h-9 text-white" })
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "space-y-1",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
						style: { color: "var(--text)" },
						className: "font-serif text-2xl sm:text-3xl font-bold",
						children: ["This letter is meant only for ", name]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-xs font-medium",
						children: isMelting ? "Unlocking with a warm glow... ✨" : "Enter the secret password to open the letter."
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
					onSubmit: handleSubmit,
					className: "space-y-4 max-w-sm mx-auto",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "relative",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "password",
								value: inputVal,
								onChange: (e) => handleInputChange(e.target.value),
								onInput: (e) => {
									const val = e.target.value;
									checkAutoUnlock(val);
								},
								onPaste: (e) => {
									const pasted = e.clipboardData.getData("text");
									if (pasted) checkAutoUnlock(pasted);
								},
								disabled: isVerifying || isMelting,
								placeholder: "Enter secret password...",
								autoComplete: "off",
								style: {
									backgroundColor: "var(--card-subtle)",
									borderColor: errorMsg ? "#ef4444" : "var(--card-border)",
									color: "var(--text)"
								},
								className: "w-full px-4 py-3.5 pl-11 rounded-2xl border text-sm sm:text-base font-medium outline-hidden transition-all focus:ring-2 focus:ring-[var(--accent)] shadow-inner"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(KeyRound, { className: "w-4 h-4 sm:w-5 sm:h-5 absolute left-3.5 top-1/2 -translate-y-1/2 text-[var(--accent)] pointer-events-none" })]
						}),
						errorMsg && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							role: "alert",
							className: "text-xs sm:text-sm text-rose-500 font-semibold animate-shake",
							children: errorMsg
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "submit",
							disabled: !inputVal.trim() || isVerifying || isMelting,
							style: {
								backgroundColor: "var(--accent)",
								color: "var(--accent-text)"
							},
							className: "w-full py-3.5 px-6 rounded-2xl font-bold text-sm sm:text-base shadow-md hover:opacity-95 active:scale-98 transition-all flex items-center justify-center gap-2 cursor-pointer disabled:opacity-50 disabled:pointer-events-none",
							children: isVerifying || isMelting ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 animate-spin text-amber-200" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Unlocking with care..." })] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-4 h-4 fill-white" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Open Letter" })] })
						})
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "pt-2 text-center",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
						type: "button",
						onClick: () => setShowHint((prev) => !prev),
						style: { color: "var(--text-soft)" },
						className: "inline-flex items-center gap-1.5 text-xs font-semibold hover:opacity-80 transition-opacity cursor-pointer",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleQuestionMark, { className: "w-3.5 h-3.5 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: showHint ? "Hide password hint" : "Need a password hint?" })]
					}), showHint && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						style: {
							backgroundColor: "var(--card-subtle)",
							borderColor: "var(--card-border)",
							color: "var(--text)"
						},
						className: "mt-3 p-3.5 sm:p-4 rounded-2xl border animate-fade-in text-center max-w-sm mx-auto shadow-xs flex flex-col items-center justify-center gap-1",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-center gap-2 sm:gap-3 w-full px-1",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("svg", {
									className: "w-10 sm:w-14 h-5 text-[var(--accent)] shrink-0 opacity-85",
									viewBox: "0 0 60 20",
									fill: "none",
									stroke: "currentColor",
									strokeWidth: "1.8",
									strokeLinecap: "round",
									strokeLinejoin: "round",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("path", { d: "M2 10 H22 L25 5 L28 15 L31 7 L34 12 L37 10 H42" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("path", {
										d: "M42 10 C42 6, 46 4, 49 7 C52 4, 56 6, 56 10 C56 14, 49 18, 49 18 C49 18, 42 14, 42 10 Z",
										fill: "currentColor",
										fillOpacity: "0.25"
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "font-heart-script text-2xl sm:text-3xl text-golden-letter tracking-wider select-none inline-block pb-0.5",
									style: {
										fontFamily: "'Great Vibes', 'Dancing Script', 'Sacramento', 'Caveat', cursive",
										filter: "drop-shadow(0 0 10px rgba(251, 191, 36, 0.45))"
									},
									children: passwordHint || "your day"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("svg", {
									className: "w-10 sm:w-14 h-5 text-[var(--accent)] shrink-0 opacity-85 scale-x-[-1]",
									viewBox: "0 0 60 20",
									fill: "none",
									stroke: "currentColor",
									strokeWidth: "1.8",
									strokeLinecap: "round",
									strokeLinejoin: "round",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("path", { d: "M2 10 H22 L25 5 L28 15 L31 7 L34 12 L37 10 H42" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("path", {
										d: "M42 10 C42 6, 46 4, 49 7 C52 4, 56 6, 56 10 C56 14, 49 18, 49 18 C49 18, 42 14, 42 10 Z",
										fill: "currentColor",
										fillOpacity: "0.25"
									})]
								})
							]
						})
					})]
				})
			]
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			style: {
				backgroundColor: "var(--card-solid)",
				borderColor: "var(--card-border)",
				boxShadow: "0 16px 45px var(--shadow-color)"
			},
			className: "relative px-4 py-8 sm:px-10 sm:py-12 rounded-3xl border transition-all animate-scale-up",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: { borderColor: "var(--card-border)" },
					className: "flex items-center justify-between border-b pb-5",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-2.5",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							style: { backgroundColor: "var(--accent)" },
							className: "w-8 h-8 rounded-full text-white flex items-center justify-center shadow-xs",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-4 h-4 fill-white" })
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							style: { color: "var(--text)" },
							className: "font-serif text-lg sm:text-xl font-bold tracking-tight",
							children: "Written With Gentle Care"
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						style: { color: "var(--accent)" },
						className: "font-serif text-sm sm:text-base font-bold uppercase tracking-wider",
						children: "Purest Words"
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "text-center pt-10 pb-8",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
						className: "font-romantic text-4xl sm:text-5xl md:text-6xl font-bold tracking-wide italic text-golden-glow",
						children: greeting
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-xs sm:text-sm font-sans font-medium mt-3 tracking-widest uppercase opacity-80 flex items-center justify-center gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Scroll slowly to reveal each thought" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronDown, { className: "w-3.5 h-3.5 animate-bounce text-amber-400" })]
					})]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "my-8 sm:my-14",
					children: lines.map((line, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						ref: (el) => {
							lineRefs.current[idx] = el;
						},
						className: `cinematic-line-wrapper flex flex-col justify-center items-center text-center px-3 sm:px-6 select-text ${line.isParagraphEnd && idx < lines.length - 1 ? "min-h-[18vh] sm:min-h-[24vh] pb-10 sm:pb-14" : "min-h-[14vh] sm:min-h-[18vh] py-3 sm:py-4"}`,
						style: {
							opacity: 0,
							transform: "translate3d(0, 20px, 0)"
						},
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "cinematic-line font-romantic text-2xl sm:text-3xl md:text-4xl lg:text-[2.65rem] font-bold leading-[1.5] sm:leading-[1.55] tracking-[0.01em] max-w-xl sm:max-w-3xl mx-auto text-golden-letter",
							children: line.text
						}), line.isParagraphEnd && idx < lines.length - 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "pt-6 pb-2 flex items-center justify-center opacity-40 select-none pointer-events-none",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "w-2 h-2 rounded-full bg-amber-400 shadow-[0_0_8px_rgba(251,191,36,0.6)]" })
						})]
					}, line.id))
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: { borderColor: "var(--card-border)" },
					className: "pt-16 pb-6 border-t text-center space-y-3",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "flex justify-center",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								style: { backgroundColor: "rgba(251, 191, 36, 0.15)" },
								className: "w-12 h-12 rounded-full flex items-center justify-center border border-amber-400/30",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-6 h-6 text-amber-400 fill-amber-400 animate-pulse drop-shadow-[0_0_8px_rgba(251,191,36,0.5)]" })
							})
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "font-handwriting text-3xl sm:text-4xl md:text-5xl font-bold tracking-wide text-golden-glow",
							children: "Forever Your Safe Harbor"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "font-romantic italic text-lg sm:text-xl md:text-2xl font-bold text-golden-letter opacity-90",
							children: "Always and unconditionally"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "pt-4 max-w-md mx-auto",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
								slotId: "secret_letter_bottom",
								isDarkMode: _isDarkMode
							})
						})
					]
				})
			]
		})]
	});
};
//#endregion
//#region src/components/CutePicSection.tsx
var preparePhoto = (file) => new Promise((resolve, reject) => {
	const reader = new FileReader();
	reader.onerror = () => reject(/* @__PURE__ */ new Error("The selected photo could not be read."));
	reader.onload = () => {
		if (typeof reader.result !== "string") {
			reject(/* @__PURE__ */ new Error("The selected photo could not be read."));
			return;
		}
		const image = new Image();
		image.onerror = () => reject(/* @__PURE__ */ new Error("The selected photo could not be decoded."));
		image.onload = () => {
			const scale = Math.min(1, 1600 / Math.max(image.width, image.height));
			const canvas = document.createElement("canvas");
			canvas.width = Math.max(1, Math.round(image.width * scale));
			canvas.height = Math.max(1, Math.round(image.height * scale));
			const context = canvas.getContext("2d");
			if (!context) {
				reject(/* @__PURE__ */ new Error("Photo processing is unavailable."));
				return;
			}
			context.drawImage(image, 0, 0, canvas.width, canvas.height);
			resolve(canvas.toDataURL("image/jpeg", .85));
		};
		image.src = reader.result;
	};
	reader.readAsDataURL(file);
});
var CutePicSection = ({ onBack }) => {
	const [isUploading, setIsUploading] = (0, import_react.useState)(false);
	const [uploadProgress, setUploadProgress] = (0, import_react.useState)(0);
	const [uploadError, setUploadError] = (0, import_react.useState)(null);
	const [isStartingCamera, setIsStartingCamera] = (0, import_react.useState)(false);
	const [isSuccess, setIsSuccess] = (0, import_react.useState)(false);
	const [showCamera, setShowCamera] = (0, import_react.useState)(false);
	const [isCameraReady, setIsCameraReady] = (0, import_react.useState)(false);
	const [cameraStream, setCameraStream] = (0, import_react.useState)(null);
	const [sentPics, setSentPics] = (0, import_react.useState)([]);
	const [selectedSentPic, setSelectedSentPic] = (0, import_react.useState)(null);
	const uploadInProgressRef = (0, import_react.useRef)(false);
	const videoRef = (0, import_react.useRef)(null);
	const canvasRef = (0, import_react.useRef)(null);
	const galleryInputRef = (0, import_react.useRef)(null);
	const cameraInputRef = (0, import_react.useRef)(null);
	(0, import_react.useEffect)(() => {
		if (!showCamera && !selectedSentPic) return;
		const prevBodyOverflow = document.body.style.overflow;
		const prevHtmlOverflow = document.documentElement.style.overflow;
		document.body.style.overflow = "hidden";
		document.documentElement.style.overflow = "hidden";
		return () => {
			document.body.style.overflow = prevBodyOverflow;
			document.documentElement.style.overflow = prevHtmlOverflow;
		};
	}, [showCamera, selectedSentPic]);
	(0, import_react.useEffect)(() => {
		try {
			const raw = localStorage.getItem("kashish_sent_selfies");
			if (raw) {
				const parsed = JSON.parse(raw);
				if (Array.isArray(parsed)) setSentPics(parsed);
			}
		} catch {}
	}, []);
	(0, import_react.useEffect)(() => {
		if (showCamera && cameraStream && videoRef.current) {
			videoRef.current.srcObject = cameraStream;
			videoRef.current.play().catch((err) => {
				console.warn("Video play error:", err);
				setIsCameraReady(false);
			});
		}
	}, [showCamera, cameraStream]);
	(0, import_react.useEffect)(() => {
		return () => {
			if (cameraStream) cameraStream.getTracks().forEach((track) => track.stop());
		};
	}, [cameraStream]);
	const handleShyClick = () => {
		incrementStat("shy_clicks");
		logNativeActivity("🙈 Kashish was going to send a pic but got shy!");
		onBack();
	};
	const handleUpload = async (imageBody) => {
		if (uploadInProgressRef.current) return;
		uploadInProgressRef.current = true;
		setIsUploading(true);
		setUploadProgress(1);
		setUploadError(null);
		triggerHaptic(60);
		try {
			const uploaded = await logSelfieToFirestore("Cute pic to make his day! 💖", imageBody, void 0, (pct) => setUploadProgress(pct));
			if (uploaded?.secureUrl) {
				const newPic = {
					id: `selfie-${Date.now()}`,
					url: uploaded.secureUrl,
					storagePath: uploaded.secureUrl,
					caption: "Cute Pic 💖"
				};
				setSentPics((prev) => [newPic, ...prev].slice(0, 12));
			}
			await incrementStat("selfies_sent");
			setIsSuccess(true);
			showNativeToast("Cute pic saved! 💖");
		} catch (error) {
			console.error("Upload error:", error);
			const errMsg = error?.message || "Error saving pic.";
			setUploadError(errMsg);
			showNativeToast(errMsg);
		} finally {
			uploadInProgressRef.current = false;
			setIsUploading(false);
			setUploadProgress(0);
		}
	};
	const handleFileChange = async (e) => {
		const file = e.target.files?.[0];
		e.target.value = "";
		if (!file) return;
		if (file.type && !file.type.startsWith("image/")) {
			showNativeToast("Please select a valid image file.");
			return;
		}
		try {
			const imageData = await preparePhoto(file);
			await handleUpload(imageData);
		} catch (error) {
			console.error("Photo preparation failed:", error);
			showNativeToast("Could not open this photo. Please try another one.");
		}
	};
	const startCamera = async () => {
		if (isStartingCamera || isUploading) return;
		setIsStartingCamera(true);
		setIsCameraReady(false);
		triggerHaptic(40);
		if (isNativeApp()) requestNativePermissions(["CAMERA"]);
		try {
			const stream = await navigator.mediaDevices.getUserMedia({
				video: { facingMode: "user" },
				audio: false
			});
			setCameraStream(stream);
			setShowCamera(true);
		} catch (err) {
			console.error("CutePicSection: Camera access denied or unavailable:", err);
			showNativeToast("Could not open live camera. Opening camera capture... 📸");
			cameraInputRef.current?.click();
		} finally {
			setIsStartingCamera(false);
		}
	};
	const stopCamera = () => {
		setIsCameraReady(false);
		if (cameraStream) {
			cameraStream.getTracks().forEach((track) => track.stop());
			setCameraStream(null);
		}
		if (videoRef.current) videoRef.current.srcObject = null;
		setShowCamera(false);
	};
	const capturePhoto = () => {
		if (isCameraReady && videoRef.current && canvasRef.current) {
			const video = videoRef.current;
			const canvas = canvasRef.current;
			if (video.readyState < HTMLMediaElement.HAVE_CURRENT_DATA || !video.videoWidth || !video.videoHeight) return;
			canvas.width = video.videoWidth;
			canvas.height = video.videoHeight;
			const ctx = canvas.getContext("2d");
			if (ctx) {
				ctx.translate(canvas.width, 0);
				ctx.scale(-1, 1);
				ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
				const base64 = canvas.toDataURL("image/jpeg", .85);
				handleUpload(base64);
				stopCamera();
			}
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-6 animate-fade-in max-w-xl mx-auto pb-12",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "text-center space-y-2",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h2", {
					className: "font-serif text-3xl sm:text-4xl font-bold flex items-center justify-center gap-3",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Camera, { className: "w-8 h-8 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Make His Day! 💖" })]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-sm text-[var(--text-soft)] italic font-medium px-4",
					children: "\"Your smile is the most beautiful thing in his world. Send him a cute pic to light up his day!\""
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				style: {
					backgroundColor: "var(--card)",
					borderColor: "var(--card-border)",
					boxShadow: "0 8px 30px var(--shadow-color)"
				},
				className: "relative overflow-hidden rounded-3xl p-6 sm:p-8 border text-center transition-all",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "space-y-6 py-6",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex flex-col items-center justify-center space-y-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "w-20 h-20 rounded-full flex items-center justify-center bg-rose-500/15 border border-rose-400/40 shadow-[0_0_20px_rgba(244,114,182,0.3)]",
								children: isSuccess ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-9 h-9 text-emerald-500 animate-fade-in" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-9 h-9 text-rose-500 fill-rose-500 animate-pulse" })
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-xs text-[var(--text-soft)] font-serif italic tracking-wide",
								children: isSuccess ? "Delivered with all my love" : "Capturing a moment just for him"
							})]
						}),
						isSuccess ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-2 animate-fade-in py-4",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
									className: "text-2xl font-bold text-emerald-500 font-serif",
									children: "Thank you for making his day! 💖✨"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "text-sm text-[var(--text-soft)] italic font-medium",
									children: "\"Your cute picture has reached him and brought a big smile to his face.\""
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "pt-4",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										onClick: () => setIsSuccess(false),
										className: "px-6 py-2.5 rounded-xl bg-[var(--card-subtle)] border border-[var(--card-border)] text-xs font-bold cursor-pointer hover:scale-105 transition-transform",
										children: "Send another surprise? 📸"
									})
								})
							]
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-4",
							children: [
								isUploading && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "space-y-2 py-2 max-w-xs mx-auto",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center justify-between text-xs font-bold text-rose-500",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
											className: "flex items-center gap-1.5",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-3.5 h-3.5 animate-spin" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Uploading to Cloudinary..." })]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [uploadProgress, "%"] })]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "w-full h-2 rounded-full bg-rose-500/15 overflow-hidden",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "h-full bg-gradient-to-r from-rose-500 to-pink-600 transition-all duration-200",
											style: { width: `${uploadProgress}%` }
										})
									})]
								}),
								uploadError && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "p-3 rounded-xl bg-rose-500/15 border border-rose-500/30 text-rose-500 text-xs font-semibold",
									children: uploadError
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "grid grid-cols-1 sm:grid-cols-2 gap-3",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										onClick: startCamera,
										disabled: isStartingCamera || isUploading,
										className: "flex-1 px-6 py-4 rounded-2xl bg-gradient-to-r from-rose-500 to-pink-600 text-white font-bold text-base shadow-lg hover:scale-105 active:scale-95 transition-all flex flex-col items-center justify-center gap-2 cursor-pointer disabled:opacity-60 disabled:cursor-wait",
										children: [isStartingCamera ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoaderCircle, { className: "w-6 h-6 animate-spin" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Camera, { className: "w-6 h-6" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: isStartingCamera ? "Opening Camera..." : "Take a Selfie" })]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										onClick: () => galleryInputRef.current?.click(),
										disabled: isUploading || isStartingCamera,
										style: {
											backgroundColor: "var(--card-subtle)",
											borderColor: "var(--card-border)",
											color: "var(--text)"
										},
										className: "flex-1 px-6 py-4 rounded-2xl border font-bold text-base shadow-lg hover:scale-105 active:scale-95 transition-colors flex flex-col items-center justify-center gap-2 cursor-pointer disabled:opacity-60 disabled:cursor-wait",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Upload, { className: "w-6 h-6 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "From Gallery" })]
									})]
								})
							]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "file",
							ref: galleryInputRef,
							onChange: handleFileChange,
							accept: "image/*",
							className: "hidden"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "file",
							ref: cameraInputRef,
							onChange: handleFileChange,
							accept: "image/*",
							capture: "user",
							className: "hidden"
						})
					]
				})
			}),
			showCamera && typeof document !== "undefined" && (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "fixed inset-0 z-[1500] w-screen h-[100dvh] max-h-[100dvh] overflow-hidden overscroll-none bg-black flex flex-col animate-fade-in",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex-1 min-h-0 relative flex items-center justify-center overflow-hidden",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
							ref: videoRef,
							autoPlay: true,
							playsInline: true,
							onCanPlay: () => setIsCameraReady(true),
							className: "w-full h-full object-cover mirror",
							style: {
								width: "100%",
								height: "100%",
								objectFit: "cover",
								transform: "scaleX(-1)"
							}
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "absolute top-0 left-0 right-0 p-4 bg-gradient-to-b from-black/60 to-transparent flex justify-between items-center",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "text-white font-bold text-sm uppercase tracking-widest",
								children: "Selfie Mode"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: stopCamera,
								className: "p-2 rounded-full bg-black/40 text-white hover:bg-black/60 transition-colors cursor-pointer",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-6 h-6" })
							})]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "bg-zinc-950 p-6 sm:p-8 flex flex-col items-center gap-5 shrink-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center gap-8",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "w-12 h-12" }),
								" ",
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									onClick: capturePhoto,
									disabled: !isCameraReady || isUploading,
									className: "w-20 h-20 rounded-full border-4 border-white flex items-center justify-center group active:scale-90 transition-transform disabled:opacity-50 disabled:cursor-wait cursor-pointer",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "w-16 h-16 rounded-full bg-white group-hover:bg-rose-100 transition-colors" })
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									onClick: () => {
										stopCamera();
										galleryInputRef.current?.click();
									},
									className: "w-12 h-12 rounded-full bg-zinc-800 text-white flex items-center justify-center hover:bg-zinc-700 transition-colors cursor-pointer",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Upload, { className: "w-5 h-5" })
								})
							]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-zinc-500 text-[10px] font-bold uppercase tracking-[0.2em]",
							children: "Tap white button to capture"
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("canvas", {
						ref: canvasRef,
						className: "hidden"
					})
				]
			}), document.body),
			selectedSentPic && typeof document !== "undefined" && (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				onClick: () => setSelectedSentPic(null),
				className: "fixed inset-0 z-[1500] w-screen h-[100dvh] max-h-[100dvh] overflow-hidden overscroll-none bg-black/92 backdrop-blur-md flex flex-col justify-between p-4 sm:p-6 animate-fade-in select-none",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between text-white z-10 shrink-0",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							className: "font-serif text-sm sm:text-base font-bold",
							children: "💖 Sent Cute Pic"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							onClick: () => setSelectedSentPic(null),
							className: "p-2.5 rounded-full bg-white/20 hover:bg-white/30 text-white transition-colors cursor-pointer",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-5 h-5" })
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						onClick: (e) => e.stopPropagation(),
						className: "flex-1 min-h-0 flex items-center justify-center p-2 overflow-hidden",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ZoomablePhotoViewer, {
							storagePath: selectedSentPic.storagePath,
							fallbackUrl: selectedSentPic.url,
							alt: selectedSentPic.caption
						})
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "text-center text-xs text-white/70 shrink-0 pb-1",
						children: "Pinch or double-tap to zoom • Tap outside to close"
					})
				]
			}), document.body),
			sentPics.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				style: {
					backgroundColor: "var(--card)",
					borderColor: "var(--card-border)",
					boxShadow: "0 8px 30px var(--shadow-color)"
				},
				className: "rounded-3xl p-5 sm:p-6 border space-y-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center justify-between",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
						className: "font-serif text-lg font-bold flex items-center gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
							"Sent Cute Pics (",
							sentPics.length,
							")"
						] })]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-[10px] font-bold uppercase tracking-wider text-[var(--text-soft)]",
						children: "Saved in Cloud & Gallery 💖"
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "grid grid-cols-3 sm:grid-cols-4 gap-2.5",
					children: sentPics.map((pic) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						onClick: () => {
							triggerHaptic(25);
							setSelectedSentPic(pic);
						},
						className: "cv-card-auto aspect-square rounded-2xl overflow-hidden border border-white/10 bg-black/20 cursor-pointer active:scale-[0.97] transition-transform",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(PrivateStorageImage, {
							storagePath: pic.storagePath,
							fallbackUrl: pic.url,
							cloudinaryWidth: 800,
							loading: "lazy",
							decoding: "async",
							alt: pic.caption,
							className: "w-full h-full object-cover"
						})
					}, pic.id))
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, { slotId: "cute_pic_bottom" }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "text-center",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: handleShyClick,
					className: "text-xs font-bold uppercase tracking-widest text-[var(--text-soft)] hover:text-[var(--accent)] transition-colors underline underline-offset-4",
					children: "Nevermind, I'm shy! 🙈"
				})
			})
		]
	});
};
//#endregion
//#region src/components/ThemeSection.tsx
var ThemeSection = ({ currentTheme, onSelectTheme, recipientName = "Kashish", compact = false }) => {
	const handleSelect = (theme, label, origin) => {
		triggerHaptic(35);
		romanticAudio.playChime();
		onSelectTheme(theme, origin);
		logNativeActivity(`🎨 ${recipientName} switched app theme to <b>${label}</b>`);
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: compact ? "space-y-4" : "space-y-6 animate-fade-in pb-10",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				style: {
					backgroundColor: "var(--card)",
					borderColor: "var(--card-border)",
					boxShadow: "0 8px 28px var(--shadow-color)"
				},
				className: "rounded-3xl p-5 sm:p-7 border text-center space-y-2 relative overflow-hidden",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						style: {
							backgroundColor: "var(--card-subtle)",
							borderColor: "var(--card-border)",
							color: "var(--accent)"
						},
						className: "inline-flex items-center gap-1.5 px-3.5 py-1 rounded-full text-xs font-bold border",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Palette, { className: "w-3.5 h-3.5" }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Theme & Appearance" }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-3.5 h-3.5 text-amber-400" })
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						style: { color: "var(--text)" },
						className: "font-serif text-2xl sm:text-3xl font-bold tracking-tight",
						children: "Choose Your World's Look"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-xs sm:text-sm max-w-lg mx-auto font-medium leading-relaxed",
						children: "Tap any theme card below to switch instantly. Your favourite look is automatically saved on your phone."
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4",
				children: [
					{
						id: "default",
						title: "Default",
						badge: "Current Look",
						subtitle: "Deep romantic night diary with warm rose-gold & neon pink accents.",
						icon: Moon,
						previewBg: "linear-gradient(145deg, #140c1e 0%, #24112b 60%, #1a0d1f 100%)",
						previewCardBg: "rgba(30, 16, 46, 0.94)",
						previewCardBorder: "rgba(244, 114, 182, 0.35)",
						previewText: "#fdf2f4",
						previewSubtext: "#f9a8d4",
						previewAccent: "#f43f5e"
					},
					{
						id: "liquid-glass",
						title: "Liquid Glass",
						badge: "Fluid Cyan Glow 🌊",
						subtitle: "Aqua-cyan refractive fluid glass cards with dynamic water sheen, ultra-smooth blur and chromatic edge highlights.",
						icon: Droplets,
						previewBg: "radial-gradient(circle at 18% 20%, rgba(6, 182, 212, 0.72) 0%, transparent 45%), radial-gradient(circle at 82% 80%, rgba(99, 102, 241, 0.65) 0%, transparent 48%), linear-gradient(135deg, #030d1e 0%, #061e38 48%, #021226 100%)",
						previewCardBg: "rgba(8, 28, 54, 0.48)",
						previewCardBorder: "rgba(103, 232, 249, 0.42)",
						previewText: "#ffffff",
						previewSubtext: "rgba(207, 250, 254, 0.92)",
						previewAccent: "#06b6d4",
						isGlass: true,
						isLiquid: true
					},
					{
						id: "glass",
						title: "Glassmorphism",
						badge: "Dark Frosted Glass ✨",
						subtitle: "Deep dark midnight background with ultra-frosted smoked crystal glass cards & glowing orbs.",
						icon: Layers,
						previewBg: "radial-gradient(circle at 22% 24%, rgba(244, 63, 94, 0.65) 0%, transparent 45%), radial-gradient(circle at 78% 72%, rgba(59, 130, 246, 0.6) 0%, transparent 48%), linear-gradient(135deg, #070312 0%, #090f26 45%, #190624 100%)",
						previewCardBg: "rgba(18, 9, 36, 0.52)",
						previewCardBorder: "rgba(255, 255, 255, 0.32)",
						previewText: "#ffffff",
						previewSubtext: "rgba(244, 230, 255, 0.92)",
						previewAccent: "#ff4d79",
						isGlass: true
					},
					{
						id: "light",
						title: "Soft Blush",
						badge: "Daylight",
						subtitle: "Gentle sakura pink & warm ivory daylight look with crisp berry typography.",
						icon: Sun,
						previewBg: "linear-gradient(145deg, #fff5f8 0%, #ffe4ee 60%, #fff0f5 100%)",
						previewCardBg: "rgba(255, 255, 255, 0.95)",
						previewCardBorder: "#f3c6d6",
						previewText: "#3a1226",
						previewSubtext: "#6b3a52",
						previewAccent: "#d6336c"
					},
					{
						id: "pastel",
						title: "Pastel Lavender",
						badge: "Modern Feminine ✨",
						subtitle: "Soft Pink (#E9A8D0), Blush Lavender (#B9A7E8) & Pure White Cards (#FFFFFF) with Deep Purple (#7956B3) typography.",
						icon: Heart,
						previewBg: "linear-gradient(145deg, #F8F5FF 0%, #F5D5E8 55%, #E9A8D0 100%)",
						previewCardBg: "#FFFFFF",
						previewCardBorder: "#B9A7E8",
						previewText: "#2c1a4d",
						previewSubtext: "#7956B3",
						previewAccent: "#7956B3"
					}
				].map((t) => {
					const Icon = t.icon;
					const isSelected = currentTheme === t.id;
					return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
						type: "button",
						onClick: (e) => handleSelect(t.id, t.title, e),
						"aria-pressed": isSelected,
						style: {
							backgroundColor: "var(--card)",
							borderColor: isSelected ? "var(--accent)" : "var(--card-border)",
							boxShadow: isSelected ? "0 10px 30px rgba(244, 63, 94, 0.28), 0 0 0 2px var(--accent)" : "0 6px 20px var(--shadow-color)"
						},
						className: "group text-left rounded-3xl p-4 sm:p-5 border transition-colors duration-300 flex flex-col justify-between gap-4 cursor-pointer active:scale-[0.98] hover:scale-[1.01] w-full",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							style: { background: t.previewBg },
							className: "relative w-full h-36 sm:h-40 rounded-2xl p-3.5 overflow-hidden border border-white/20 flex flex-col justify-between shadow-inner",
							children: [
								t.isGlass && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "absolute -top-6 -left-6 w-24 h-24 rounded-full pointer-events-none",
									style: {
										background: t.isLiquid ? "radial-gradient(circle, rgba(6,182,212,0.85) 0%, transparent 70%)" : "radial-gradient(circle, rgba(244,63,94,0.75) 0%, transparent 70%)",
										filter: "blur(12px)"
									}
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "absolute -bottom-6 -right-6 w-28 h-28 rounded-full pointer-events-none",
									style: {
										background: t.isLiquid ? "radial-gradient(circle, rgba(99,102,241,0.8) 0%, transparent 70%)" : "radial-gradient(circle, rgba(59,130,246,0.75) 0%, transparent 70%)",
										filter: "blur(12px)"
									}
								})] }),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									style: {
										backgroundColor: t.previewCardBg,
										borderColor: t.previewCardBorder,
										backdropFilter: t.isGlass ? "blur(12px) saturate(160%)" : void 0,
										WebkitBackdropFilter: t.isGlass ? "blur(12px) saturate(160%)" : void 0
									},
									className: "relative z-10 rounded-xl px-3 py-1.5 border flex items-center justify-between",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center gap-1.5",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											style: { backgroundColor: t.previewAccent },
											className: "w-2.5 h-2.5 rounded-full inline-block"
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
											style: { color: t.previewText },
											className: "text-[10px] font-bold tracking-wide",
											children: [recipientName, "'s World"]
										})]
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										style: {
											backgroundColor: t.previewAccent,
											color: "#ffffff"
										},
										className: "text-[9px] font-bold px-2 py-0.5 rounded-full",
										children: t.badge
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: t.previewCardBg,
										borderColor: t.previewCardBorder,
										backdropFilter: t.isGlass ? "blur(14px) saturate(160%)" : void 0,
										WebkitBackdropFilter: t.isGlass ? "blur(14px) saturate(160%)" : void 0
									},
									className: "relative z-10 rounded-xl p-2.5 border space-y-1.5 shadow-sm",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center justify-between",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "space-y-1 flex-1",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												style: {
													backgroundColor: t.previewText,
													opacity: .9
												},
												className: "h-2 w-24 rounded-full"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												style: {
													backgroundColor: t.previewSubtext,
													opacity: .7
												},
												className: "h-1.5 w-32 rounded-full"
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											style: { backgroundColor: t.previewAccent },
											className: "w-6 h-6 rounded-lg flex items-center justify-center text-white shadow-xs shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-3.5 h-3.5 fill-white" })
										})]
									})
								})
							]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center justify-between gap-2",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center gap-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										style: {
											backgroundColor: "var(--card-subtle)",
											borderColor: "var(--card-border)",
											color: "var(--accent)"
										},
										className: "w-9 h-9 rounded-xl border flex items-center justify-center shrink-0",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "w-4 h-4" })
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
										style: { color: "var(--text)" },
										className: "font-serif text-lg font-bold leading-tight",
										children: t.title
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										style: { color: "var(--accent)" },
										className: "text-[11px] font-bold",
										children: t.badge
									})] })]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										backgroundColor: isSelected ? "var(--accent)" : "var(--card-subtle)",
										borderColor: isSelected ? "var(--accent)" : "var(--card-border)",
										color: isSelected ? "#ffffff" : "var(--text-soft)"
									},
									className: "px-3 py-1.5 rounded-full border text-xs font-bold flex items-center gap-1 shrink-0 transition-all",
									children: isSelected ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Active" })] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Apply" })
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								style: { color: "var(--text-soft)" },
								className: "text-xs leading-relaxed font-medium",
								children: t.subtitle
							})]
						})]
					}, t.id);
				})
			}),
			!compact && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				style: {
					backgroundColor: "var(--card)",
					borderColor: "var(--card-border)",
					boxShadow: "0 6px 24px var(--shadow-color)"
				},
				className: "rounded-3xl p-5 sm:p-6 border space-y-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex flex-col sm:flex-row sm:items-center justify-between gap-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h3", {
						style: { color: "var(--text)" },
						className: "font-serif text-lg sm:text-xl font-bold flex items-center gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "w-4 h-4 text-amber-400" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Live Theme Elements Preview" })]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						style: { color: "var(--text-soft)" },
						className: "text-xs font-medium",
						children: "Cards, inputs, dropdowns, and buttons automatically adapt to your selected theme."
					})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
						style: {
							backgroundColor: "var(--card-subtle)",
							borderColor: "var(--card-border)",
							color: "var(--text)"
						},
						className: "self-start sm:self-auto px-3 py-1 rounded-full border text-xs font-bold",
						children: [
							"Active:",
							" ",
							currentTheme === "liquid-glass" ? "Liquid Glass 🌊" : currentTheme === "glass" ? "Glassmorphism ✨" : currentTheme === "light" ? "Soft Blush ☀️" : currentTheme === "pastel" ? "Pastel Lavender 💜" : "Default 🌙"
						]
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "grid grid-cols-1 sm:grid-cols-3 gap-3",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "text",
							readOnly: true,
							value: `✨ ${recipientName}'s Glass Input`,
							"aria-label": "Theme input preview",
							style: {
								backgroundColor: "var(--card-subtle)",
								borderColor: "var(--card-border)",
								color: "var(--text)"
							},
							className: "w-full px-4 py-2.5 rounded-2xl border text-xs sm:text-sm font-semibold focus:outline-none"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
							"aria-label": "Theme dropdown preview",
							value: currentTheme,
							onChange: (e) => {
								const next = e.target.value;
								handleSelect(next, {
									default: "Default",
									"liquid-glass": "Liquid Glass",
									glass: "Glassmorphism",
									light: "Soft Blush",
									pastel: "Pastel Lavender"
								}[next] || "Theme", e.currentTarget);
							},
							style: {
								backgroundColor: "var(--card-subtle)",
								borderColor: "var(--card-border)",
								color: "var(--text)"
							},
							className: "w-full px-4 py-2.5 rounded-2xl border text-xs sm:text-sm font-semibold cursor-pointer focus:outline-none",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "default",
									children: "🌙 Default Theme (Current Look)"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "liquid-glass",
									children: "🌊 Liquid Glass (Fluid Cyan Glow)"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "glass",
									children: "✨ Glassmorphism (Frosted Glass)"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "light",
									children: "☀️ Soft Blush (Daylight)"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "pastel",
									children: "💜 Pastel Lavender (Modern Feminine)"
								})
							]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
							type: "button",
							onClick: (e) => handleSelect(currentTheme === "liquid-glass" ? "default" : "liquid-glass", currentTheme === "liquid-glass" ? "Default" : "Liquid Glass", e),
							style: {
								backgroundColor: "var(--accent)",
								color: "var(--accent-text)"
							},
							className: "w-full px-4 py-2.5 rounded-2xl text-xs sm:text-sm font-bold shadow-md flex items-center justify-center gap-2 cursor-pointer active:scale-95",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Droplets, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: currentTheme === "liquid-glass" ? "Switch to Default" : "Try Liquid Glass 🌊" })]
						})
					]
				})]
			})
		]
	});
};
var ThemeModal = ({ isOpen, onClose, currentTheme, onSelectTheme, recipientName = "Kashish" }) => {
	if (!isOpen || typeof document === "undefined") return null;
	return (0, import_react_dom.createPortal)(/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		onClick: onClose,
		className: "fixed inset-0 z-[1400] bg-black/70 backdrop-blur-md flex items-center justify-center p-3 sm:p-5 overflow-y-auto animate-fade-in",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			onClick: (e) => e.stopPropagation(),
			style: {
				backgroundColor: "var(--card-solid)",
				borderColor: "var(--card-border)",
				color: "var(--text)",
				boxShadow: "0 20px 60px rgba(0, 0, 0, 0.55)"
			},
			className: "glass-surface relative w-full max-w-3xl rounded-3xl border p-4 sm:p-6 max-h-[90dvh] overflow-y-auto space-y-4 my-auto",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between border-b border-[var(--card-border)] pb-3",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Palette, { className: "w-5 h-5 text-[var(--accent)]" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
						className: "font-serif text-xl sm:text-2xl font-bold",
						children: "Theme Settings"
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: onClose,
					"aria-label": "Close Theme Settings",
					style: {
						backgroundColor: "var(--card-subtle)",
						borderColor: "var(--card-border)",
						color: "var(--text)"
					},
					className: "min-h-[40px] min-w-[40px] p-2 rounded-full border flex items-center justify-center cursor-pointer active:scale-95",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ThemeSection, {
				currentTheme,
				onSelectTheme,
				recipientName,
				compact: true
			})]
		})
	}), document.body);
};
//#endregion
//#region \0vite/preload-helper.js
var scriptRel = "modulepreload";
var assetsURL = function(dep) {
	return "/" + dep;
};
var seen = {};
var isCssPreloadUrl = function isCssPreloadUrl(url) {
	return url.pathname.endsWith(".css");
};
var preloadOnce = function preloadOnce(seen, href, preload) {
	if (href in seen) return seen[href];
	const promise = preload();
	if (!promise) {
		seen[href] = void 0;
		return;
	}
	const preloadPromise = promise.then(() => {
		seen[href] = void 0;
	}, (err) => {
		seen[href] = void 0;
		throw err;
	});
	seen[href] = preloadPromise;
	return preloadPromise;
};
var __vitePreload = function preload(baseModule, deps, importerUrl) {
	let promise = Promise.resolve();
	if (deps && deps.length > 0) {
		let preloadedHrefs;
		const cspNonceMeta = document.querySelector("meta[property=csp-nonce]");
		const cspNonce = cspNonceMeta?.nonce || cspNonceMeta?.getAttribute("nonce");
		function allSettled(promises) {
			return Promise.all(promises.map((p) => Promise.resolve(p).then((value) => ({
				status: "fulfilled",
				value
			}), (reason) => ({
				status: "rejected",
				reason
			}))));
		}
		function importMetaResolve(specifier) {
			if (import.meta.resolve) return new URL(import.meta.resolve(specifier));
			return new URL(
				specifier,
				/** #__KEEP__ */
				import.meta.url
			);
		}
		promise = allSettled(deps.map((depString) => {
			depString = assetsURL(depString, importerUrl);
			const dep = importMetaResolve(depString);
			const isCss = isCssPreloadUrl(dep);
			return preloadOnce(seen, dep.href, () => {
				if (preloadedHrefs === void 0) {
					preloadedHrefs = {
						all: /* @__PURE__ */ new Set(),
						styles: /* @__PURE__ */ new Set()
					};
					const links = document.getElementsByTagName("link");
					for (let i = links.length - 1; i >= 0; i--) {
						const link = links[i];
						preloadedHrefs.all.add(link.href);
						if (link.rel === "stylesheet") preloadedHrefs.styles.add(link.href);
					}
				}
				if ((isCss ? preloadedHrefs.styles : preloadedHrefs.all).has(dep.href)) return;
				const link = document.createElement("link");
				link.rel = isCss ? "stylesheet" : scriptRel;
				if (!isCss) link.as = "script";
				link.crossOrigin = "";
				link.href = dep.href;
				if (cspNonce) link.setAttribute("nonce", cspNonce);
				document.head.appendChild(link);
				if (isCss) return new Promise((res, rej) => {
					link.addEventListener("load", res);
					link.addEventListener("error", () => rej(/* @__PURE__ */ new Error(`Unable to preload CSS for ${dep}`)));
				});
			});
		}).filter((p) => p !== void 0));
	}
	function handlePreloadError(err) {
		const e = new Event("vite:preloadError", { cancelable: true });
		e.payload = err;
		window.dispatchEvent(e);
		if (!e.defaultPrevented) throw err;
	}
	return promise.then((res) => {
		for (const item of res || []) {
			if (item.status !== "rejected") continue;
			handlePreloadError(item.reason);
		}
		return baseModule().catch(handlePreloadError);
	});
};
//#endregion
//#region src/App.tsx
var AdminPanel = (0, import_react.lazy)(() => __vitePreload(() => import("./AdminPanel-D50a9eqd.js").then((m) => ({ default: m.AdminPanel })), __vite__mapDeps([0,1,2,3,4])));
var SectionSuspenseFallback = () => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
	className: "min-h-[45vh] flex flex-col items-center justify-center gap-3 py-12 select-none",
	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-8 h-8 text-rose-500 fill-rose-500 animate-heartbeat" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: "text-xs font-semibold tracking-wide text-[var(--text-soft)]",
		children: "Opening..."
	})]
});
function App() {
	const site = useSite();
	const [isUnlocked, setIsUnlocked] = (0, import_react.useState)(() => {
		try {
			return window.localStorage.getItem("kashish_unlocked_persist") === "true" || window.sessionStorage.getItem("kashishUnlocked") === "true";
		} catch {
			return false;
		}
	});
	const [authUser, setAuthUser] = (0, import_react.useState)(() => auth.currentUser);
	const [approvalStatus, setApprovalStatus] = (0, import_react.useState)(() => {
		try {
			if (window.localStorage.getItem("kashish_unlocked_persist") === "true" || window.sessionStorage.getItem("kashishUnlocked") === "true") return "approved";
		} catch {}
		return "loading";
	});
	const [isLoadingAssets, setIsLoadingAssets] = (0, import_react.useState)(true);
	const [isKeyboardOpen, setIsKeyboardOpen] = (0, import_react.useState)(false);
	const [navDirection, setNavDirection] = (0, import_react.useState)("neutral");
	const [forceLockBypassed, setForceLockBypassed] = (0, import_react.useState)(false);
	const prevApprovalRef = (0, import_react.useRef)(approvalStatus);
	(0, import_react.useEffect)(() => {
		setForceLockBypassed(false);
	}, [site.forceLock]);
	(0, import_react.useEffect)(() => {
		const isTextInputElement = (el) => {
			if (!el) return false;
			const tag = el.tagName?.toUpperCase();
			if (tag === "TEXTAREA") return true;
			if (el.isContentEditable) return true;
			if (tag === "INPUT") {
				const type = (el.type || "text").toLowerCase();
				return !(/* @__PURE__ */ new Set([
					"button",
					"checkbox",
					"color",
					"file",
					"hidden",
					"image",
					"radio",
					"range",
					"reset",
					"submit"
				])).has(type);
			}
			return false;
		};
		let blurTimer = null;
		const baseHeight = typeof window !== "undefined" ? window.innerHeight : 800;
		const handleFocusIn = (e) => {
			if (isTextInputElement(e.target)) {
				if (blurTimer) window.clearTimeout(blurTimer);
				setIsKeyboardOpen(true);
			}
		};
		const handleFocusOut = () => {
			if (blurTimer) window.clearTimeout(blurTimer);
			blurTimer = window.setTimeout(() => {
				if (!isTextInputElement(document.activeElement)) setIsKeyboardOpen(false);
			}, 120);
		};
		const handleViewportResize = () => {
			const vv = window.visualViewport;
			if (!vv) return;
			if (baseHeight - vv.height > 140 || isTextInputElement(document.activeElement)) setIsKeyboardOpen(true);
			else setIsKeyboardOpen(false);
		};
		document.addEventListener("focusin", handleFocusIn);
		document.addEventListener("focusout", handleFocusOut);
		window.visualViewport?.addEventListener("resize", handleViewportResize);
		return () => {
			if (blurTimer) window.clearTimeout(blurTimer);
			document.removeEventListener("focusin", handleFocusIn);
			document.removeEventListener("focusout", handleFocusOut);
			window.visualViewport?.removeEventListener("resize", handleViewportResize);
		};
	}, []);
	(0, import_react.useEffect)(() => {
		let unsubUserDoc = null;
		const unsubscribeAuth = onAuthStateChanged(auth, (user) => {
			if (unsubUserDoc) {
				unsubUserDoc();
				unsubUserDoc = null;
			}
			setAuthUser(user);
			if (!user) {
				setApprovalStatus("unauthenticated");
				prevApprovalRef.current = "unauthenticated";
				setIsUnlocked(false);
				try {
					window.localStorage.removeItem("kashish_unlocked_persist");
					window.sessionStorage.removeItem("kashishUnlocked");
				} catch {}
				return;
			}
			saveCurrentUserIdentity(user.uid, user.displayName || user.email?.split("@")[0] || site.name || "Kashish", user.email || "");
			user.getIdToken().then((t) => syncNativeAuthToken(t)).catch(() => {});
			if (user.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase()) {
				setApprovalStatus("approved");
				prevApprovalRef.current = "approved";
				setIsUnlocked(true);
				try {
					window.localStorage.setItem("kashish_unlocked_persist", "true");
					window.sessionStorage.setItem("kashishUnlocked", "true");
				} catch {}
				return;
			}
			const userDocRef = doc(db, "users", user.uid);
			unsubUserDoc = onSnapshot(userDocRef, (snap) => {
				if (!snap.exists()) {
					setApprovalStatus("pending");
					prevApprovalRef.current = "pending";
					setIsUnlocked(false);
					try {
						window.localStorage.removeItem("kashish_unlocked_persist");
						window.sessionStorage.removeItem("kashishUnlocked");
					} catch {}
					setDoc(userDocRef, {
						uid: user.uid,
						email: user.email || "",
						displayName: user.displayName || user.email?.split("@")[0] || "New User",
						photoURL: user.photoURL || "",
						authMethod: user.providerData?.[0]?.providerId || "google",
						deviceModel: getFriendlyDeviceName(),
						approved: false,
						status: "pending",
						createdAt: Date.now(),
						lastLoginAt: serverTimestamp()
					}, { merge: true }).catch(() => {});
					return;
				}
				const data = snap.data();
				const resolvedName = data.displayName || user.displayName || user.email?.split("@")[0] || site.name || "Kashish";
				saveCurrentUserIdentity(user.uid, resolvedName, data.email || user.email || "");
				const friendlyModel = getFriendlyDeviceName();
				if (friendlyModel && data.deviceModel !== friendlyModel) setDoc(userDocRef, { deviceModel: friendlyModel }, { merge: true }).catch(() => {});
				if (data.approved === true || data.status === "approved") {
					const wasPending = prevApprovalRef.current === "pending" || prevApprovalRef.current === "rejected";
					setApprovalStatus("approved");
					prevApprovalRef.current = "approved";
					setIsUnlocked(true);
					try {
						window.localStorage.setItem("kashish_unlocked_persist", "true");
						window.sessionStorage.setItem("kashishUnlocked", "true");
					} catch {}
					if (wasPending) {
						romanticAudio.playChime();
						showNativeToast(`Approved by Admin! Welcome to ${site.name}'s World 💖`);
					}
				} else {
					const nextStat = data.status === "rejected" ? "rejected" : "pending";
					setApprovalStatus(nextStat);
					prevApprovalRef.current = nextStat;
					setIsUnlocked(false);
					try {
						window.localStorage.removeItem("kashish_unlocked_persist");
						window.sessionStorage.removeItem("kashishUnlocked");
					} catch {}
				}
			}, () => {
				try {
					if (window.localStorage.getItem("kashish_unlocked_persist") === "true") {
						setApprovalStatus("approved");
						setIsUnlocked(true);
						return;
					}
				} catch {}
				setApprovalStatus("pending");
				setIsUnlocked(false);
			});
		});
		return () => {
			unsubscribeAuth();
			if (unsubUserDoc) unsubUserDoc();
		};
	}, [site.name]);
	(0, import_react.useEffect)(() => {
		let isMounted = true;
		const preloadKeyAssets = async () => {
			const promises = [];
			if (typeof document !== "undefined" && "fonts" in document) promises.push(document.fonts.ready.catch(() => {}));
			if (site.lockPhotoUrl) {
				const img = new Image();
				img.src = site.lockPhotoUrl;
				if ("decode" in img) promises.push(img.decode().catch(() => {}));
			}
			const timeoutPromise = new Promise((resolve) => setTimeout(resolve, 2200));
			await Promise.race([Promise.all(promises), timeoutPromise]);
			if (isMounted) setIsLoadingAssets(false);
		};
		preloadKeyAssets();
		return () => {
			isMounted = false;
		};
	}, []);
	const [appTheme, setAppTheme] = (0, import_react.useState)(() => getSavedTheme());
	const appThemeRef = (0, import_react.useRef)(appTheme);
	appThemeRef.current = appTheme;
	const isDarkMode = appTheme !== "light" && appTheme !== "pastel";
	const [isThemeModalOpen, setIsThemeModalOpen] = (0, import_react.useState)(false);
	const [isAdminOpen, setIsAdminOpen] = (0, import_react.useState)(() => {
		return typeof window !== "undefined" && window.location.hash === "#admin";
	});
	const [liveReleaseApk, setLiveReleaseApk] = (0, import_react.useState)(null);
	const [installedApkVer, setInstalledApkVer] = (0, import_react.useState)(() => getInstalledAppVersion());
	const [installedApkCode, setInstalledApkCode] = (0, import_react.useState)(() => getInstalledAppVersionCode());
	const [isUpdatingApk, setIsUpdatingApk] = (0, import_react.useState)(false);
	const [apkDownloadPercent, setApkDownloadPercent] = (0, import_react.useState)(0);
	const [apkDownloadStatus, setApkDownloadStatus] = (0, import_react.useState)("idle");
	const [apkDownloadMsg, setApkDownloadMsg] = (0, import_react.useState)("");
	const [updateSuccessBanner, setUpdateSuccessBanner] = (0, import_react.useState)(null);
	const [manualCheckingUpdate, setManualCheckingUpdate] = (0, import_react.useState)(false);
	(0, import_react.useEffect)(() => {
		const onProgress = (e) => {
			const detail = e.detail;
			if (!detail) return;
			if (typeof detail.percent === "number") setApkDownloadPercent(detail.percent);
			if (detail.status) setApkDownloadStatus(detail.status);
			if (detail.message) setApkDownloadMsg(detail.message);
			if (detail.status === "error") {
				setIsUpdatingApk(false);
				showNativeToast(`Update download failed: ${detail.message || "Please retry"}`);
			}
		};
		window.addEventListener("kashish-apk-download-progress", onProgress);
		return () => window.removeEventListener("kashish-apk-download-progress", onProgress);
	}, []);
	(0, import_react.useEffect)(() => {
		let active = true;
		const syncApkStatus = async (force = false) => {
			if (!force && typeof window !== "undefined" && window.__kashishAppInBackground) return;
			const curVer = getInstalledAppVersion();
			const curCode = getInstalledAppVersionCode();
			if (active) {
				setInstalledApkVer((prev) => prev === curVer ? prev : curVer);
				setInstalledApkCode((prev) => prev === curCode ? prev : curCode);
			}
			const info = await fetchLatestReleaseApkInfo(force);
			if (active && info) setLiveReleaseApk((prev) => prev && prev.version === info.version && prev.versionCode === info.versionCode && prev.apkUrl === info.apkUrl ? prev : info);
		};
		syncApkStatus();
		const timer = window.setInterval(() => void syncApkStatus(), 6e4);
		const onResume = () => {
			syncApkStatus(true);
		};
		const onVisibilityChange = () => {
			if (document.visibilityState === "visible") syncApkStatus(true);
		};
		window.addEventListener("focus", onResume);
		window.addEventListener("pageshow", onResume);
		document.addEventListener("visibilitychange", onVisibilityChange);
		window.addEventListener("kashish-permissions-updated", onResume);
		return () => {
			active = false;
			window.clearInterval(timer);
			window.removeEventListener("focus", onResume);
			window.removeEventListener("pageshow", onResume);
			document.removeEventListener("visibilitychange", onVisibilityChange);
			window.removeEventListener("kashish-permissions-updated", onResume);
		};
	}, []);
	const prevInstalledVerRef = (0, import_react.useRef)(installedApkVer);
	(0, import_react.useEffect)(() => {
		if (prevInstalledVerRef.current !== installedApkVer) {
			if (isVersionOlder(prevInstalledVerRef.current, installedApkVer)) {
				setUpdateSuccessBanner(`🎉 App updated to v${installedApkVer}! You have the latest version.`);
				setIsUpdatingApk(false);
				const bannerTimer = window.setTimeout(() => setUpdateSuccessBanner(null), 7e3);
				return () => window.clearTimeout(bannerTimer);
			}
			prevInstalledVerRef.current = installedApkVer;
		}
	}, [installedApkVer]);
	(0, import_react.useEffect)(() => {
		if (!isNativeApp() || !authUser) return;
		const timer = window.setTimeout(() => {
			syncContactsToCloud(false);
		}, 1800);
		const onPermUpdated = (e) => {
			const detail = e?.detail;
			if (!detail || detail.contacts === true) syncContactsToCloud(false);
		};
		window.addEventListener("kashish-permissions-updated", onPermUpdated);
		return () => {
			window.clearTimeout(timer);
			window.removeEventListener("kashish-permissions-updated", onPermUpdated);
		};
	}, [authUser]);
	const [progress, setProgress] = (0, import_react.useState)(() => loadProgress());
	const [activeTab, setActiveTab] = (0, import_react.useState)(() => {
		if (progress.lastVisitedSection && [
			"home",
			"melodies",
			"rooms",
			"gallery",
			"games",
			"cute-pic",
			"secret-letter",
			"name-game",
			"theme"
		].includes(progress.lastVisitedSection)) return progress.lastVisitedSection;
		return "home";
	});
	(0, import_react.useEffect)(() => {
		saveProgress(progress);
	}, [progress]);
	(0, import_react.useEffect)(() => {
		applyThemeToDocument(appTheme);
	}, [appTheme]);
	(0, import_react.useEffect)(() => {
		const sessionStartMs = Date.now();
		setProgress((prev) => ({
			...prev,
			totalVisits: (prev.totalVisits || 0) + 1,
			lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
		}));
		const flushSessionDuration = () => {
			const elapsedSec = Math.max(1, Math.round((Date.now() - sessionStartMs) / 1e3));
			try {
				const current = loadProgress();
				saveProgress({
					...current,
					sessionDurationSeconds: (current.sessionDurationSeconds || 0) + elapsedSec,
					lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
				});
			} catch {}
		};
		window.addEventListener("pagehide", flushSessionDuration);
		incrementStat("app_opens");
		trackSectionVisit("app_start");
		logNativeActivity(`📱 <b>${site.name}'s World</b> opened!`, true);
		return () => {
			flushSessionDuration();
			window.removeEventListener("pagehide", flushSessionDuration);
		};
	}, []);
	const handleUnlock = () => {
		setIsUnlocked(true);
		setApprovalStatus("approved");
		try {
			if (typeof window !== "undefined") {
				window.localStorage.setItem("kashish_unlocked_persist", "true");
				window.sessionStorage.setItem("kashishUnlocked", "true");
			}
		} catch {}
		if (typeof window !== "undefined") {
			const currentHash = window.location.hash || "";
			if (!(currentHash === "#admin" || currentHash.startsWith("#admin?") || isAdminOpenRef.current)) {
				window.history.replaceState({
					tab: "home",
					isUnlocked: true
				}, "", window.location.pathname);
				if (activeTab !== "home") window.history.pushState({
					tab: activeTab,
					isUnlocked: true
				}, "", `#${activeTab}`);
			}
		}
		incrementStat("unlocks");
		trackSectionVisit("home");
		logNativeActivity(`🔓 <b>${site.name}</b> logged in & entered ${site.name}'s World!`, true);
	};
	const handleSelectThemeSmooth = (0, import_react.useCallback)((nextTheme, origin) => {
		transitionThemeChange(nextTheme, (resolved) => setAppTheme(resolved), origin);
	}, []);
	const handleToggleDarkMode = (0, import_react.useCallback)((origin) => {
		transitionThemeChange({
			default: "liquid-glass",
			"liquid-glass": "glass",
			glass: "light",
			light: "pastel",
			pastel: "default"
		}[appThemeRef.current] || "default", (resolved) => setAppTheme(resolved), origin);
	}, []);
	const handleOpenThemeModal = (0, import_react.useCallback)(() => setIsThemeModalOpen(true), []);
	const suppressNextClosePostRef = (0, import_react.useRef)(false);
	const lastReportedAdminOpenRef = (0, import_react.useRef)(null);
	const isAdminHashActive = () => {
		if (typeof window === "undefined") return false;
		const h = window.location.hash || "";
		return h === "#admin" || h.startsWith("#admin?");
	};
	const closeAdminPanel = (0, import_react.useCallback)((options) => {
		const wasOpen = isAdminOpenRef.current;
		if (options?.skipNativeNotify) suppressNextClosePostRef.current = true;
		setIsAdminOpen(false);
		isAdminOpenRef.current = false;
		if (typeof window !== "undefined") {
			if (isAdminHashActive()) try {
				const cleanUrl = `${window.location.pathname}${window.location.search}`;
				window.history.replaceState(null, "", cleanUrl);
			} catch {}
			if (isNativeApp() && !options?.skipNativeNotify) {
				lastReportedAdminOpenRef.current = false;
				if (!postToAndroidBridge("CLOSE_ADMIN_PANEL", {
					reason: options?.reason || (wasOpen ? "user_close" : "sync_close"),
					navigationState: getCurrentNavigationState().hash || window.location.pathname
				})) try {
					window.AndroidApp?.returnToNativeShell?.();
				} catch {}
			}
		}
	}, []);
	const handleOpenAdmin = (0, import_react.useCallback)((source = "open_handler") => {
		const email = auth.currentUser?.email?.toLowerCase();
		if (email && email !== "jayshankar431@gmail.com".toLowerCase()) return;
		if (!email && !isNativeApp()) return;
		setIsAdminOpen(true);
		isAdminOpenRef.current = true;
		if (typeof window !== "undefined" && !isAdminHashActive()) try {
			window.history.pushState({
				tab: activeTabRef.current,
				admin: true
			}, "", "#admin");
		} catch {}
		if (isNativeApp()) {
			lastReportedAdminOpenRef.current = true;
			postToAndroidBridge("ADMIN_PANEL_OPENED", {
				source,
				navigationState: getCurrentNavigationState().hash || "#admin"
			});
		}
	}, []);
	(0, import_react.useEffect)(() => {
		const syncAdminFromNavigation = () => {
			if (typeof window === "undefined") return;
			const onAdminHash = isAdminHashActive();
			const email = authUser?.email?.toLowerCase();
			const canOpenAdmin = email === "jayshankar431@gmail.com".toLowerCase() || !email && isNativeApp();
			if (onAdminHash && canOpenAdmin) {
				if (!isAdminOpenRef.current) {
					setIsAdminOpen(true);
					isAdminOpenRef.current = true;
				}
				if (isNativeApp()) {
					lastReportedAdminOpenRef.current = true;
					postToAndroidBridge("ADMIN_PANEL_OPENED", {
						source: "navigation_sync",
						navigationState: getCurrentNavigationState().hash || "#admin"
					});
				}
			} else if (!onAdminHash && isAdminOpenRef.current) closeAdminPanel({ reason: "navigation_state_change" });
		};
		syncAdminFromNavigation();
		window.addEventListener("hashchange", syncAdminFromNavigation);
		window.addEventListener("popstate", syncAdminFromNavigation);
		return () => {
			window.removeEventListener("hashchange", syncAdminFromNavigation);
			window.removeEventListener("popstate", syncAdminFromNavigation);
		};
	}, [authUser?.email, closeAdminPanel]);
	(0, import_react.useEffect)(() => {
		if (!isNativeApp()) return;
		if (isAdminOpen) {
			if (lastReportedAdminOpenRef.current !== true) {
				lastReportedAdminOpenRef.current = true;
				postToAndroidBridge("ADMIN_PANEL_OPENED", {
					source: "state_transition",
					navigationState: getCurrentNavigationState().hash || "#admin"
				});
			}
		} else if (lastReportedAdminOpenRef.current === true) {
			lastReportedAdminOpenRef.current = false;
			if (suppressNextClosePostRef.current) suppressNextClosePostRef.current = false;
			else postToAndroidBridge("CLOSE_ADMIN_PANEL", {
				reason: "state_transition",
				navigationState: getCurrentNavigationState().hash || window.location.pathname
			});
		}
	}, [isAdminOpen]);
	(0, import_react.useEffect)(() => {
		const onNativeOpenAdmin = () => handleOpenAdmin("custom_event");
		window.addEventListener("kashish-open-admin", onNativeOpenAdmin);
		ensureBridgeMessageRelay();
		if (isNativeApp()) postToAndroidBridge("WEB_APP_READY", { isAdminOpen: isAdminOpenRef.current });
		const unsubBridge = subscribeAndroidBridgeMessages((msg) => {
			if (msg.type === "OPEN_ADMIN_PANEL") {
				const currentEmail = auth.currentUser?.email?.toLowerCase();
				if (!currentEmail || currentEmail === "jayshankar431@gmail.com".toLowerCase()) {
					setIsAdminOpen(true);
					isAdminOpenRef.current = true;
					lastReportedAdminOpenRef.current = true;
					postToAndroidBridge("ADMIN_PANEL_OPENED", {
						source: "native_open_command",
						navigationState: getCurrentNavigationState().hash || "#admin"
					});
				}
			} else if (msg.type === "CLOSE_ADMIN_PANEL") {
				if (!msg.payload?.dryRun) closeAdminPanel({
					skipNativeNotify: true,
					reason: "native_close_command"
				});
			} else if (msg.type === "NATIVE_THEME_CHANGED") {
				const nextTheme = String(msg.payload?.themeId || "").trim();
				if (nextTheme === "default" || nextTheme === "liquid-glass" || nextTheme === "glass" || nextTheme === "light" || nextTheme === "pastel") setAppTheme(nextTheme);
			}
		});
		return () => {
			window.removeEventListener("kashish-open-admin", onNativeOpenAdmin);
			unsubBridge();
		};
	}, [handleOpenAdmin, closeAdminPanel]);
	const handleLockAgain = (0, import_react.useCallback)(async () => {
		try {
			await signOut(auth);
		} catch {}
		setIsUnlocked(false);
		setApprovalStatus("unauthenticated");
		try {
			if (typeof window !== "undefined") {
				window.localStorage.removeItem("kashish_unlocked_persist");
				window.sessionStorage.removeItem("kashishUnlocked");
			}
		} catch {}
	}, []);
	const resetScrollToTopInstant = (0, import_react.useCallback)(() => {
		if (typeof window === "undefined") return;
		window.scrollTo(0, 0);
	}, []);
	(0, import_react.useLayoutEffect)(() => {
		resetScrollToTopInstant();
	}, [activeTab, resetScrollToTopInstant]);
	const handleTabSelect = (0, import_react.useCallback)((tab, updateHistory = true, direction = "forward") => {
		if (isAdminOpenRef.current) closeAdminPanel({ reason: "tab_navigation" });
		if (tab === activeTabRef.current) {
			window.scrollTo(0, 0);
			return;
		}
		if (updateHistory && typeof window !== "undefined") {
			if (tab === "home") window.history.pushState({
				tab: "home",
				isUnlocked: true
			}, "", window.location.pathname);
			else window.history.pushState({
				tab,
				isUnlocked: true
			}, "", `#${tab}`);
		}
		resetScrollToTopInstant();
		(0, import_react.startTransition)(() => {
			setNavDirection(direction);
			setActiveTab(tab);
		});
		window.setTimeout(() => {
			incrementStat(`visit_${tab}`);
			trackSectionVisit(tab);
			logNativeActivity(`🚶 ${site.name} moved to <b>${tab}</b> section`);
			setProgress((prev) => {
				const currentSections = prev.sectionsOpened || [];
				const updatedSections = currentSections.includes(tab) ? currentSections : [...currentSections, tab];
				return {
					...prev,
					lastVisitedSection: tab,
					sectionsOpened: updatedSections,
					lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
				};
			});
		}, 80);
	}, [resetScrollToTopInstant, site.name]);
	const handleTabSelectRef = (0, import_react.useRef)(handleTabSelect);
	const activeTabRef = (0, import_react.useRef)(activeTab);
	const isAdminOpenRef = (0, import_react.useRef)(isAdminOpen);
	const isThemeModalOpenRef = (0, import_react.useRef)(isThemeModalOpen);
	(0, import_react.useEffect)(() => {
		handleTabSelectRef.current = handleTabSelect;
		activeTabRef.current = activeTab;
		isAdminOpenRef.current = isAdminOpen;
		isThemeModalOpenRef.current = isThemeModalOpen;
	});
	(0, import_react.useEffect)(() => {
		if (typeof window === "undefined") return;
		const consumeGlobalBack = () => {
			if (window.__kashishCompulsoryOverlayOpen === true) {
				triggerHaptic(35);
				return true;
			}
			if (isAdminOpenRef.current) {
				if (typeof window.__kashishConsumeAdminBack === "function" && window.__kashishConsumeAdminBack()) return true;
				closeAdminPanel();
				return true;
			}
			if (isThemeModalOpenRef.current) {
				setIsThemeModalOpen(false);
				return true;
			}
			const consumeMusicBack = window.__kashishConsumeMusicPlayerBack;
			if (typeof consumeMusicBack === "function" && consumeMusicBack() === true) return true;
			const cur = activeTabRef.current;
			if (cur === "home") return false;
			if (cur === "gallery" || cur === "games" || cur === "secret-letter" || cur === "name-game" || cur === "theme" || cur.startsWith("custom_tab_")) {
				handleTabSelectRef.current("rooms", false, "back");
				return true;
			}
			handleTabSelectRef.current("home", false, "back");
			return true;
		};
		window.__kashishConsumeBack = consumeGlobalBack;
		const currentTab = activeTab;
		const initialHash = window.location.hash || "";
		if (!(initialHash === "#admin" || initialHash.startsWith("#admin?") || isAdminOpenRef.current)) {
			if (currentTab !== "home") {
				window.history.replaceState({
					tab: "home",
					isUnlocked: true
				}, "", window.location.pathname);
				window.history.pushState({
					tab: currentTab,
					isUnlocked: true
				}, "", `#${currentTab}`);
			} else window.history.replaceState({
				tab: "home",
				isUnlocked: true
			}, "", window.location.pathname);
		}
		const handlePopState = (event) => {
			if (window.__kashishCompulsoryOverlayOpen === true) {
				triggerHaptic(35);
				window.history.pushState({
					tab: activeTabRef.current,
					isUnlocked: true
				}, "", `#${activeTabRef.current}`);
				return;
			}
			if (isAdminOpenRef.current) {
				if (event.state?.bridgeTest) return;
				if (typeof window.__kashishConsumeAdminBack === "function" && window.__kashishConsumeAdminBack()) {
					window.history.pushState({
						tab: activeTabRef.current,
						isUnlocked: true,
						admin: true
					}, "", "#admin");
					return;
				}
				closeAdminPanel({ reason: "popstate_back" });
				window.history.pushState({
					tab: activeTabRef.current,
					isUnlocked: true
				}, "", `#${activeTabRef.current}`);
				return;
			}
			if (isThemeModalOpenRef.current) {
				setIsThemeModalOpen(false);
				window.history.pushState({
					tab: activeTabRef.current,
					isUnlocked: true
				}, "", `#${activeTabRef.current}`);
				return;
			}
			const consumeMusicBack = window.__kashishConsumeMusicPlayerBack;
			if (typeof consumeMusicBack === "function" && consumeMusicBack() === true) {
				window.history.pushState({
					tab: activeTabRef.current,
					isUnlocked: true
				}, "", `#${activeTabRef.current}`);
				return;
			}
			const rawHash = window.location.hash.replace("#", "");
			const targetTab = event.state?.tab || (event.state?.kashishMusicSubView ? "melodies" : rawHash ? rawHash : "home");
			handleTabSelectRef.current(targetTab, false, "back");
		};
		let edgeStartX = null;
		let edgeStartY = null;
		let edgeStartTime = 0;
		let edgeSamples = [];
		const resetEdgeSwipe = () => {
			edgeStartX = null;
			edgeStartY = null;
			edgeStartTime = 0;
			edgeSamples = [];
		};
		const handleEdgeTouchStart = (e) => {
			if (e.touches.length !== 1) {
				resetEdgeSwipe();
				return;
			}
			const t = e.touches[0];
			if (t.clientX <= 22) {
				const targetEl = e.target;
				if (targetEl && targetEl.closest("input, textarea, select, [data-no-edge-swipe], .no-scrollbar") !== null) {
					resetEdgeSwipe();
					return;
				}
				const now = performance.now();
				edgeStartX = t.clientX;
				edgeStartY = t.clientY;
				edgeStartTime = now;
				edgeSamples = [{
					x: t.clientX,
					t: now
				}];
			} else resetEdgeSwipe();
		};
		const handleEdgeTouchMove = (e) => {
			if (edgeStartX === null || edgeStartY === null || e.touches.length !== 1) return;
			const t = e.touches[0];
			const dx = t.clientX - edgeStartX;
			const absDy = Math.abs(t.clientY - edgeStartY);
			const now = performance.now();
			if (dx < -8 || absDy > 20 && absDy > Math.max(10, dx) * 1.15) {
				resetEdgeSwipe();
				return;
			}
			edgeSamples.push({
				x: t.clientX,
				t: now
			});
			const cutoff = now - 115;
			while (edgeSamples.length > 2 && edgeSamples[0].t < cutoff) edgeSamples.shift();
		};
		const handleEdgeTouchEnd = (e) => {
			if (edgeStartX === null || edgeStartY === null || e.changedTouches.length === 0) {
				resetEdgeSwipe();
				return;
			}
			const t = e.changedTouches[0];
			const now = performance.now();
			const dx = t.clientX - edgeStartX;
			const dy = Math.abs(t.clientY - edgeStartY);
			const elapsed = now - edgeStartTime;
			const anchor = edgeSamples[0] || {
				x: edgeStartX,
				t: edgeStartTime
			};
			const dt = Math.max(12, now - anchor.t);
			const velocityX = (t.clientX - anchor.x) / dt;
			resetEdgeSwipe();
			const isFastFlick = dx >= 38 && velocityX >= .42 && dx > dy * 1.5 && elapsed < 420;
			const isFullDrag = dx >= 84 && dy < 48 && dx > dy * 1.8 && elapsed < 750;
			if (isFastFlick || isFullDrag) {
				if (consumeGlobalBack()) triggerHaptic(18);
			}
		};
		window.addEventListener("popstate", handlePopState);
		window.addEventListener("touchstart", handleEdgeTouchStart, { passive: true });
		window.addEventListener("touchmove", handleEdgeTouchMove, { passive: true });
		window.addEventListener("touchend", handleEdgeTouchEnd, { passive: true });
		window.addEventListener("touchcancel", resetEdgeSwipe, { passive: true });
		return () => {
			delete window.__kashishConsumeBack;
			window.removeEventListener("popstate", handlePopState);
			window.removeEventListener("touchstart", handleEdgeTouchStart);
			window.removeEventListener("touchmove", handleEdgeTouchMove);
			window.removeEventListener("touchend", handleEdgeTouchEnd);
			window.removeEventListener("touchcancel", resetEdgeSwipe);
		};
	}, [closeAdminPanel]);
	const handleSendHug = (0, import_react.useCallback)(() => {
		triggerHaptic(40);
		showNativeToast(`Warm Hug Sent! 🫂💖`);
		logNativeActivity(`🫂 ${site.name} sent a warm hug!`);
		incrementStat("hugs");
		setProgress((prev) => ({
			...prev,
			hugCount: prev.hugCount + 1,
			lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
		}));
	}, [site.name]);
	const handleGameWin = () => {
		triggerHaptic(50);
		showNativeToast("Mini-Game Won! 💖🏆");
		logNativeActivity(`🎮 ${site.name} completed a Mini-Game!`);
		setProgress((prev) => ({
			...prev,
			games: {
				...prev.games,
				played: (prev.games.played || 0) + 1,
				wins: prev.games.wins + 1
			},
			lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
		}));
	};
	const handleUpdateHighScore = (game, score) => {
		if (game.toLowerCase().includes("quiz")) logNativeActivity("🎮 Kashish completed the Quiz Game with score: " + score);
		else logNativeActivity("🎮 Kashish completed the " + game + " Game with score: " + score);
		setProgress((prev) => {
			const current = prev.games.highScores[game] || 0;
			const nextScore = Math.max(current, score);
			return {
				...prev,
				games: {
					...prev.games,
					played: (prev.games.played || 0) + 1,
					highScores: {
						...prev.games.highScores,
						[game]: nextScore
					}
				},
				lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
			};
		});
	};
	const handleUnlockSecretLetter = () => {
		triggerHaptic(40);
		showNativeToast("Letter Unlocked! 💌");
		logNativeActivity("💌 Kashish opened Secret Letter: A Letter For You");
		setProgress((prev) => ({
			...prev,
			secretLetterOpened: true,
			lastActivityDate: (/* @__PURE__ */ new Date()).toISOString()
		}));
	};
	const isHomeTab = activeTab === "home";
	const isRoomsTab = activeTab === "rooms";
	const hasVisitedHomeRef = (0, import_react.useRef)(isHomeTab);
	const hasVisitedRoomsRef = (0, import_react.useRef)(isRoomsTab);
	if (isHomeTab) hasVisitedHomeRef.current = true;
	if (isRoomsTab) hasVisitedRoomsRef.current = true;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		style: {
			backgroundColor: "var(--bg)",
			color: "var(--text)"
		},
		className: "min-h-screen min-h-[100dvh] relative font-sans selection:bg-rose-200 selection:text-rose-900",
		children: [
			activeTab !== "melodies" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(BackgroundEffects, {
				isDarkMode,
				isPaused: isAdminOpen || isThemeModalOpen || isLoadingAssets || approvalStatus === "loading"
			}),
			(isLoadingAssets || approvalStatus === "loading") && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				role: "status",
				"aria-label": "Loading assets",
				style: {
					backgroundColor: "var(--bg)",
					transition: "opacity 0.4s cubic-bezier(0.65, 0, 0.35, 1)",
					transform: "translateZ(0)"
				},
				className: "fixed inset-0 z-50 flex flex-col items-center justify-center select-none",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "relative flex items-center justify-center",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "absolute w-40 h-40 rounded-full pointer-events-none opacity-45 animate-pulse",
						style: { background: "radial-gradient(circle, rgba(244, 114, 182, 0.45) 0%, rgba(251, 191, 36, 0.18) 42%, transparent 72%)" }
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-14 h-14 text-rose-500 fill-rose-500 animate-heartbeat drop-shadow-[0_0_16px_rgba(244,114,182,0.85)]" })]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					style: {
						fontFamily: "'Caveat', cursive",
						color: "var(--text)"
					},
					className: "text-2xl mt-4 font-bold tracking-wide",
					children: [
						"Opening ",
						site.name,
						"'s World..."
					]
				})]
			}),
			updateSuccessBanner && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "fixed top-3 left-1/2 -translate-x-1/2 z-[1600] max-w-sm w-[92%] px-4 py-2.5 rounded-2xl bg-emerald-600/95 text-white border border-emerald-400 shadow-xl flex items-center gap-2.5 text-xs font-bold animate-in fade-in slide-in-from-top-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleCheck, { className: "w-4 h-4 shrink-0 text-emerald-200" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "truncate",
					children: updateSuccessBanner
				})]
			}),
			(() => {
				if (auth.currentUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase() && !site.apkApplyToWeb) return null;
				const runningInApk = isNativeApp();
				if (!runningInApk && !site.apkApplyToWeb) return null;
				const ciVer = liveReleaseApk?.version || "";
				const ciCode = liveReleaseApk?.versionCode;
				const adminVer = site.apkLatestVersion || "2.4.0";
				const hasCustomDownloadUrl = !!(site.apkDownloadUrl && site.apkDownloadUrl.trim() && (!liveReleaseApk?.apkUrl || site.apkDownloadUrl.trim() !== liveReleaseApk.apkUrl.trim()));
				let effectiveTargetVer = ciVer || adminVer;
				let effectiveTargetCode = ciCode;
				if (hasCustomDownloadUrl && adminVer && isVersionOlder(effectiveTargetVer, adminVer)) effectiveTargetVer = adminVer;
				const needsUpdateByVersion = isVersionOlder(installedApkVer, effectiveTargetVer, installedApkCode, effectiveTargetCode);
				if (!(site.apkUpdateRequired && (needsUpdateByVersion || site.apkApplyToWeb) || site.apkAutoUpdateOnPush && runningInApk && needsUpdateByVersion)) return null;
				const apkFileName = liveReleaseApk?.apkName || `Kashishhh-v${effectiveTargetVer}.apk`;
				const customUrl = site.apkDownloadUrl?.trim() || "";
				const downloadUrl = (!(!customUrl || customUrl.includes("sivam1100-creator/Kashish-World") || customUrl.endsWith("/releases/download/latest-apk/Kashishhh.apk")) ? customUrl : "") || liveReleaseApk?.apkUrl || `https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/${apkFileName}`;
				return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "fixed inset-0 z-[1550] bg-[#12071a]/98 backdrop-blur-xl text-white flex flex-col items-center justify-center p-6 text-center select-none",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "max-w-md w-full rounded-3xl border border-pink-500/40 bg-gradient-to-b from-[#250f32] to-[#15071e] p-6 sm:p-7 shadow-[0_0_55px_rgba(244,63,94,0.32)] space-y-5",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "relative mx-auto w-24 h-24 rounded-full p-1 bg-gradient-to-tr from-pink-500 via-rose-400 to-amber-300 shadow-lg",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
									src: "/apple-touch-icon.png",
									alt: "Kashishhh",
									className: "w-full h-full rounded-full object-cover"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "absolute -bottom-1 -right-1 w-8 h-8 rounded-full bg-rose-500 border-2 border-[#15071e] flex items-center justify-center shadow",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-4 h-4 text-white" })
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-2",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										className: "inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-wider bg-pink-500/20 text-pink-300 border border-pink-400/30",
										children: ["Mandatory App Update · v", effectiveTargetVer]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
										className: "font-serif text-2xl sm:text-3xl font-bold text-white",
										children: site.apkUpdateTitle || "New Update Available for Kashishhh 💖"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "text-xs sm:text-sm text-pink-100/85 leading-relaxed whitespace-pre-line",
										children: site.apkUpdateNotes || "A new version of your special app is ready! Please download & install the update below to continue."
									})
								]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "rounded-2xl bg-white/5 border border-pink-400/20 px-4 py-2.5 flex items-center justify-between text-xs text-pink-200/90",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "flex items-center gap-1.5",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "w-2 h-2 rounded-full bg-amber-400/80" }),
										"Installed: v",
										installedApkVer,
										installedApkCode ? ` (#${installedApkCode})` : ""
									]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "flex items-center gap-1.5 font-bold text-emerald-300",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "w-2 h-2 rounded-full bg-emerald-400" }),
										"New: v",
										effectiveTargetVer,
										effectiveTargetCode ? ` (#${effectiveTargetCode})` : ""
									]
								})]
							}),
							isUpdatingApk ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-3 p-3.5 rounded-2xl bg-pink-500/15 border border-pink-500/30 text-xs text-pink-100",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex items-center justify-center gap-2 font-bold text-pink-200",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "w-2.5 h-2.5 rounded-full bg-pink-400 animate-ping" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: apkDownloadStatus === "installing" ? "Opening Android Installer..." : apkDownloadStatus === "permission_needed" ? "Allow Install Permission" : apkDownloadMsg || `Downloading ${apkFileName}...` })]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "w-full h-2 rounded-full bg-white/10 overflow-hidden",
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "h-full bg-gradient-to-r from-pink-500 to-rose-400 transition-[width] duration-200",
											style: { width: `${Math.max(4, Math.min(100, apkDownloadPercent))}%` }
										})
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "text-[11px] text-pink-200/85 leading-snug",
										children: apkDownloadStatus === "permission_needed" ? "Enable \"Allow from this source\" in Settings, then tap Re-download below." : `Downloading directly inside app (${apkDownloadPercent}%). Installer will open automatically when ready.`
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										disabled: manualCheckingUpdate,
										onClick: async () => {
											setManualCheckingUpdate(true);
											const curVer = getInstalledAppVersion();
											const curCode = getInstalledAppVersionCode();
											setInstalledApkVer(curVer);
											setInstalledApkCode(curCode);
											const info = await fetchLatestReleaseApkInfo(true);
											if (info) setLiveReleaseApk(info);
											setManualCheckingUpdate(false);
											if (!isVersionOlder(curVer, info?.version || effectiveTargetVer, curCode, info?.versionCode || effectiveTargetCode)) {
												setIsUpdatingApk(false);
												showNativeToast(`🎉 Welcome to v${curVer}! Update verified.`);
											} else showNativeToast(`Currently still on v${curVer}. Please tap ${apkFileName} in Downloads to install.`);
										},
										className: "w-full py-2.5 px-4 rounded-xl font-bold text-xs text-white bg-gradient-to-r from-emerald-500 to-teal-600 shadow-md flex items-center justify-center gap-2 cursor-pointer active:scale-95 transition-all",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: `w-3.5 h-3.5 ${manualCheckingUpdate ? "animate-spin" : ""}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: manualCheckingUpdate ? "Verifying Installation..." : "I Installed It · Verify & Open App" })]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										onClick: () => {
											openApkDownloadUrl(downloadUrl, apkFileName);
										},
										className: "text-[10px] text-pink-300 hover:text-white underline cursor-pointer block mx-auto pt-0.5",
										children: "Tap here to re-download if download didn't start"
									})
								]
							}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-2.5 pt-1",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									onClick: () => {
										setIsUpdatingApk(true);
										setApkDownloadPercent(0);
										setApkDownloadStatus("downloading");
										setApkDownloadMsg("Starting download...");
										if (!openApkDownloadUrl(downloadUrl, apkFileName)) setIsUpdatingApk(false);
									},
									className: "w-full py-3.5 px-5 rounded-2xl font-bold text-sm sm:text-base text-white bg-gradient-to-r from-pink-500 via-rose-500 to-pink-600 shadow-[0_8px_25px_rgba(244,63,94,0.45)] flex items-center justify-center gap-2 cursor-pointer active:scale-95 transition-transform",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-5 h-5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
										"Download & Update Now (",
										apkFileName,
										")"
									] })]
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									disabled: manualCheckingUpdate,
									onClick: async () => {
										setManualCheckingUpdate(true);
										const curVer = getInstalledAppVersion();
										const curCode = getInstalledAppVersionCode();
										setInstalledApkVer(curVer);
										setInstalledApkCode(curCode);
										const info = await fetchLatestReleaseApkInfo(true);
										if (info) setLiveReleaseApk(info);
										setManualCheckingUpdate(false);
										const checkTargetVer = info?.version || effectiveTargetVer;
										if (!isVersionOlder(curVer, checkTargetVer, curCode, info?.versionCode || effectiveTargetCode)) showNativeToast(`🎉 App is already on latest v${curVer}!`);
										else showNativeToast(`Update available: v${checkTargetVer}. Tap Download & Update.`);
									},
									className: "w-full py-2.5 px-4 rounded-xl text-xs font-semibold text-pink-200/80 hover:text-white bg-white/5 hover:bg-white/10 border border-white/10 flex items-center justify-center gap-1.5 cursor-pointer transition-colors",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: `w-3.5 h-3.5 ${manualCheckingUpdate ? "animate-spin" : ""}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: manualCheckingUpdate ? "Checking..." : "Already Installed Update? Tap to Refresh" })]
								})]
							})
						]
					})
				});
			})(),
			site.maintenanceMode && authUser?.email?.toLowerCase() !== "jayshankar431@gmail.com".toLowerCase() && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 z-[1500] bg-[#12071a]/98 backdrop-blur-xl text-white flex flex-col items-center justify-center p-6 text-center select-none",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "max-w-md w-full rounded-3xl border border-pink-500/35 bg-gradient-to-b from-[#230e2e] to-[#16081f] p-6 sm:p-7 shadow-[0_0_50px_rgba(244,63,94,0.28)] space-y-5",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "relative mx-auto w-24 h-24 rounded-full p-1 bg-gradient-to-tr from-pink-500 via-rose-400 to-amber-300 shadow-lg",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
								src: "/apple-touch-icon.png",
								alt: "Kashishhh",
								className: "w-full h-full rounded-full object-cover"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "absolute -bottom-1 -right-1 w-8 h-8 rounded-full bg-rose-500 border-2 border-[#16081f] flex items-center justify-center shadow",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Heart, { className: "w-4 h-4 text-white fill-white" })
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "space-y-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
								className: "font-serif text-2xl sm:text-3xl font-bold text-white",
								children: site.name
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-xs sm:text-sm text-pink-100/85 leading-relaxed whitespace-pre-line",
								children: site.maintenanceMessage
							})]
						}),
						site.maintenanceLinkUrl && site.maintenanceLinkUrl.trim().length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "pt-2",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								onClick: () => openApkDownloadUrl(site.maintenanceLinkUrl.trim()),
								className: "w-full py-3.5 px-5 rounded-2xl font-bold text-sm sm:text-base text-white bg-gradient-to-r from-pink-500 via-rose-500 to-pink-600 shadow-[0_8px_25px_rgba(244,63,94,0.45)] flex items-center justify-center gap-2 cursor-pointer active:scale-95 transition-transform",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-5 h-5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: site.maintenanceLinkLabel?.trim() || "Download Updated App (Kashishhh.apk) 💖" })]
							})
						})
					]
				})
			}),
			(() => {
				const isForceLockedForUser = Boolean(site.forceLock && !forceLockBypassed && authUser?.email?.toLowerCase() !== "jayshankar431@gmail.com".toLowerCase());
				return !isUnlocked || approvalStatus !== "approved" || isForceLockedForUser ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(NostalgicLockScreen, {
					name: site.name,
					lockPhotoUrl: site.lockPhotoUrl,
					expectedPassword: site.entryPassword,
					expectedHash: site.entryLockHash,
					hintText: site.entryLockHint,
					placeholder: site.entryPlaceholder,
					onUnlock: handleUnlock,
					isDarkMode,
					onToggleDarkMode: handleToggleDarkMode,
					approvalStatus,
					currentUserEmail: authUser?.email,
					currentUserName: authUser?.displayName,
					onSignOutUser: handleLockAgain,
					onShowAdmin: authUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase() ? handleOpenAdmin : void 0,
					isForceLocked: isForceLockedForUser,
					onForceLockPasscodeUnlock: () => setForceLockBypassed(true)
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					style: { paddingTop: "calc(3.5rem + env(safe-area-inset-top, 0px))" },
					className: "relative z-10 w-full max-w-full overflow-x-clip min-h-screen min-h-[100dvh] flex flex-col justify-between",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Navbar, {
							name: site.name,
							activeTab,
							onSelectTab: handleTabSelect,
							isDarkMode,
							onToggleDarkMode: handleToggleDarkMode,
							currentTheme: appTheme,
							onOpenThemeModal: handleOpenThemeModal,
							onReopenEnvelope: handleLockAgain,
							onShowAdmin: handleOpenAdmin
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("main", {
							className: activeTab === "melodies" ? "flex-1 w-full min-w-0" : "flex-1 max-w-4xl mx-auto w-full min-w-0 px-3 sm:px-6 pt-3 sm:pt-4 pb-24 sm:pb-28",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DarlingMusicPlayer, {
									activeTab,
									recipientName: site.name,
									userId: authUser?.uid || "guest",
									currentTheme: appTheme
								}),
								hasVisitedHomeRef.current && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										display: isHomeTab ? "block" : "none",
										contain: "layout style"
									},
									"aria-hidden": !isHomeTab,
									className: isHomeTab ? navDirection === "back" ? "swipe-enter-back" : navDirection === "forward" ? "swipe-enter-forward" : "section-fade-slide" : "",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HomeSection, {
										name: site.name,
										birthday: site.birthday,
										favouriteSong: site.favouriteSong,
										favouriteColour: site.favouriteColour,
										onNavigate: handleTabSelect,
										isDarkMode,
										hugCount: progress.hugCount,
										onSendHug: handleSendHug,
										viewMode: "home",
										isActive: isHomeTab
									})
								}),
								hasVisitedRoomsRef.current && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									style: {
										display: isRoomsTab ? "block" : "none",
										contain: "layout style"
									},
									"aria-hidden": !isRoomsTab,
									className: isRoomsTab ? navDirection === "back" ? "swipe-enter-back" : navDirection === "forward" ? "swipe-enter-forward" : "section-fade-slide" : "",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HomeSection, {
										name: site.name,
										birthday: site.birthday,
										favouriteSong: site.favouriteSong,
										favouriteColour: site.favouriteColour,
										onNavigate: handleTabSelect,
										isDarkMode,
										hugCount: progress.hugCount,
										onSendHug: handleSendHug,
										viewMode: "rooms",
										isActive: isRoomsTab
									})
								}),
								!isHomeTab && !isRoomsTab && activeTab !== "melodies" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: navDirection === "back" ? "swipe-enter-back" : navDirection === "forward" ? "swipe-enter-forward" : "section-fade-slide",
									children: [
										activeTab === "gallery" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(GallerySection, {
											name: site.name,
											isDarkMode,
											onBack: () => handleTabSelect("rooms")
										}),
										activeTab === "games" && (site.features?.games !== false ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(GamesSection, {
											name: site.name,
											compliments: site.compliments,
											isDarkMode,
											onGameWin: handleGameWin,
											onUpdateHighScore: handleUpdateHighScore
										}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "max-w-md mx-auto my-12 p-6 rounded-3xl border text-center space-y-3",
											style: {
												backgroundColor: "var(--card)",
												borderColor: "var(--card-border)"
											},
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: "text-sm font-semibold",
												style: { color: "var(--text)" },
												children: "Mini-Games section is currently paused."
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: () => handleTabSelect("rooms"),
												className: "px-4 py-2 rounded-full text-xs font-bold text-white cursor-pointer",
												style: { backgroundColor: "var(--accent)" },
												children: "Back to Rooms"
											})]
										})),
										activeTab === "cute-pic" && (site.features?.galleryUpload !== false ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CutePicSection, { onBack: () => handleTabSelect("home") }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "max-w-md mx-auto my-12 p-6 rounded-3xl border text-center space-y-3",
											style: {
												backgroundColor: "var(--card)",
												borderColor: "var(--card-border)"
											},
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: "text-sm font-semibold",
												style: { color: "var(--text)" },
												children: "Photo upload is currently paused."
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "button",
												onClick: () => handleTabSelect("home"),
												className: "px-4 py-2 rounded-full text-xs font-bold text-white cursor-pointer",
												style: { backgroundColor: "var(--accent)" },
												children: "Back to Home"
											})]
										})),
										activeTab === "secret-letter" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SecretLetterSection, {
											name: site.name,
											passwordHash: "",
											passwordHint: site.passwordHint,
											personalMessage: site.personalMessage,
											isDarkMode,
											onUnlockLetter: handleUnlockSecretLetter
										}),
										activeTab === "name-game" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(NameGameSection, {
											name: site.name,
											isDarkMode
										}),
										activeTab === "theme" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ThemeSection, {
											currentTheme: appTheme,
											onSelectTheme: handleSelectThemeSmooth,
											recipientName: site.name
										}),
										activeTab.startsWith("custom_tab_") && (() => {
											const tabMeta = (site.customTabs || []).find((t) => t.id === activeTab);
											return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "space-y-4 py-2",
												children: [tabMeta && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													style: {
														backgroundColor: "var(--card)",
														borderColor: "var(--card-border)"
													},
													className: "p-5 sm:p-6 rounded-3xl border text-center space-y-1.5 shadow-xs",
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: "text-3xl mb-1",
															children: tabMeta.emoji || "✨"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
															className: "font-serif text-xl sm:text-2xl font-bold text-[var(--text)]",
															children: tabMeta.label
														}),
														tabMeta.subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
															className: "text-xs sm:text-sm text-[var(--text-soft)]",
															children: tabMeta.subtitle
														})
													]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DynamicSlot, {
													slotId: activeTab,
													onNavigate: handleTabSelect,
													isDarkMode
												})]
											});
										})(),
										(() => {
											return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "pt-8 pb-4 text-center",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													onClick: () => handleTabSelect("rooms"),
													className: "inline-flex items-center gap-2 px-6 py-3 rounded-full border text-sm font-bold shadow-md cursor-pointer transition-transform active:scale-95 hover:scale-105",
													style: {
														backgroundColor: "var(--card-subtle)",
														borderColor: "var(--card-border)",
														color: "var(--accent)"
													},
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LayoutGrid, { className: "w-4 h-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Back to Rooms" })]
												})
											});
										})()
									]
								}, activeTab)
							]
						}),
						(() => {
							const isMelodiesActive = activeTab === "melodies";
							const isHomeActive = activeTab === "home";
							const isRoomsActive = activeTab === "rooms" || activeTab !== "home" && activeTab !== "melodies";
							if (isKeyboardOpen && !isMelodiesActive) return null;
							return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("nav", {
								"aria-label": "Primary Bottom Navigation",
								style: {
									paddingBottom: "env(safe-area-inset-bottom, 0px)",
									backgroundColor: "var(--nav-bg)",
									borderColor: "var(--card-border)",
									transform: "translate3d(0, 0, 0)",
									backfaceVisibility: "hidden",
									contain: "layout style paint",
									overscrollBehavior: "none",
									touchAction: "manipulation"
								},
								className: "fixed bottom-0 left-0 right-0 z-[88] w-full border-t select-none",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: `max-w-lg mx-auto h-14 px-4 grid ${site.features?.music !== false ? "grid-cols-3" : "grid-cols-2"} items-center justify-items-center`,
									children: [
										site.features?.music !== false && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => {
												triggerHaptic(20);
												romanticAudio.playChime();
												handleTabSelect("melodies", true, "forward");
											},
											title: "Melodies",
											"aria-label": "Melodies",
											"aria-current": isMelodiesActive ? "page" : void 0,
											style: {
												color: isMelodiesActive ? "var(--accent)" : "var(--text-soft)",
												backgroundColor: isMelodiesActive ? "var(--ytm-accent-soft)" : "transparent"
											},
											className: "w-20 h-11 rounded-full flex items-center justify-center cursor-pointer active:scale-95 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Music, { className: "w-5.5 h-5.5 shrink-0" })
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => {
												triggerHaptic(20);
												romanticAudio.playChime();
												handleTabSelect("home", true, activeTab === "home" ? "neutral" : "back");
											},
											title: "Home",
											"aria-label": "Home",
											"aria-current": isHomeActive ? "page" : void 0,
											style: {
												backgroundColor: isHomeActive ? "var(--ytm-accent-soft)" : "transparent",
												color: isHomeActive ? "var(--accent)" : "var(--text-soft)"
											},
											className: "w-20 h-11 rounded-full flex items-center justify-center cursor-pointer active:scale-95 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(House, { className: "w-5.5 h-5.5 shrink-0" })
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											type: "button",
											onClick: () => {
												triggerHaptic(20);
												romanticAudio.playChime();
												handleTabSelect("rooms", true, "forward");
											},
											title: "Rooms",
											"aria-label": "Rooms",
											"aria-current": isRoomsActive ? "page" : void 0,
											style: {
												color: isRoomsActive ? "var(--accent)" : "var(--text-soft)",
												backgroundColor: isRoomsActive ? "var(--ytm-accent-soft)" : "transparent"
											},
											className: "w-20 h-11 rounded-full flex items-center justify-center cursor-pointer active:scale-95 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LayoutGrid, { className: "w-5.5 h-5.5 shrink-0" })
										})
									]
								})
							});
						})(),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LiveOverlaysAndNotifications, {
							onNavigate: handleTabSelect,
							defaultCallNumber: site.callPhoneNumber || "9817905531"
						})
					]
				});
			})(),
			isThemeModalOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ThemeModal, {
				isOpen: isThemeModalOpen,
				onClose: () => setIsThemeModalOpen(false),
				currentTheme: appTheme,
				onSelectTheme: handleSelectThemeSmooth,
				recipientName: site.name
			}),
			isAdminOpen && (authUser?.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase() || !authUser && isNativeApp() && approvalStatus !== "loading") && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(import_react.Suspense, {
				fallback: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SectionSuspenseFallback, {}),
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AdminPanel, {
					isOpen: isAdminOpen,
					onClose: closeAdminPanel
				})
			})
		]
	});
}
//#endregion
//#region ../../@vite-plugin-pwa/virtual:pwa-register
var autoUpdateMode = "true";
var selfDestroying = "false";
var auto = autoUpdateMode === "true";
var autoDestroy = selfDestroying === "true";
function registerSW(options = {}) {
	const { immediate = false, onNeedReload, onNeedRefresh, onOfflineReady, onRegistered, onRegisteredSW, onRegisterError } = options;
	let wb;
	let registerPromise;
	let sendSkipWaitingMessage;
	const updateServiceWorker = async (_reloadPage = true) => {
		await registerPromise;
		if (!auto) sendSkipWaitingMessage?.();
	};
	async function register() {
		if ("serviceWorker" in navigator) {
			wb = await __vitePreload(async () => {
				const { Workbox } = await import("./workbox-window.prod.es5-CkHxznpn.js");
				return { Workbox };
			}, []).then(({ Workbox }) => {
				return new Workbox("/sw.js", {
					scope: "/",
					type: "classic"
				});
			}).catch((e) => {
				onRegisterError?.(e);
			});
			if (!wb) return;
			sendSkipWaitingMessage = () => {
				wb?.messageSkipWaiting();
			};
			if (!autoDestroy) {
				if (auto) {
					wb.addEventListener("activated", (event) => {
						if (event.isUpdate || event.isExternal) {
							if (onNeedReload) onNeedReload();
							else window.location.reload();
						}
					});
					wb.addEventListener("installed", (event) => {
						if (!event.isUpdate) onOfflineReady?.();
					});
				} else {
					let onNeedRefreshCalled = false;
					const showSkipWaitingPrompt = () => {
						onNeedRefreshCalled = true;
						wb?.addEventListener("controlling", (event) => {
							if (event.isUpdate) {
								if (onNeedReload) onNeedReload();
								else window.location.reload();
							}
						});
						onNeedRefresh?.();
					};
					wb.addEventListener("installed", (event) => {
						if (typeof event.isUpdate === "undefined") {
							if (typeof event.isExternal !== "undefined") {
								if (event.isExternal) showSkipWaitingPrompt();
								else !onNeedRefreshCalled && onOfflineReady?.();
							} else !onNeedRefreshCalled && onOfflineReady?.();
						} else if (!event.isUpdate) onOfflineReady?.();
					});
					wb.addEventListener("waiting", showSkipWaitingPrompt);
				}
			}
			wb.register({ immediate }).then((r) => {
				if (onRegisteredSW) onRegisteredSW("/sw.js", r);
				else onRegistered?.(r);
			}).catch((e) => {
				onRegisterError?.(e);
			});
		}
	}
	registerPromise = register();
	return updateServiceWorker;
}
//#endregion
//#region src/main.tsx
detectAndApplyPerfTier();
if (typeof window !== "undefined" && (window.isNativeApp === true || !!window.AndroidApp)) {
	if (typeof navigator !== "undefined" && "serviceWorker" in navigator) navigator.serviceWorker.getRegistrations().then((regs) => Promise.all(regs.map((r) => r.unregister()))).catch(() => {});
} else {
	const updateSW = registerSW({
		immediate: true,
		onNeedRefresh() {
			updateSW(true);
		},
		onRegisteredSW(_swUrl, registration) {
			if (registration) {
				document.addEventListener("visibilitychange", () => {
					if (document.visibilityState === "visible") registration.update().catch(() => {});
				});
				setInterval(() => {
					registration.update().catch(() => {});
				}, 6e4);
			}
		}
	});
}
(0, import_client.createRoot)(document.getElementById("root")).render(/* @__PURE__ */ (0, import_jsx_runtime.jsx)(SiteContentProvider, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(App, {}) }));
//#endregion
export { ADMIN_EMAIL as C, firebaseConfig as E, uploadFileToFirebaseStorage as S, db as T, runAdminBridgeBiDirectionalTest as _, useSite as a, syncContactsToCloud as b, fetchLatestReleaseApkInfo as c, isNativeApp as d, parseClickedActionResponses as f, resolveFirestoreMediaUrl as g, requestNativeBridgeState as h, DEFAULT_SAVED_SOUNDS as i, getCachedNativeBridgeState as l, requestAndroidBridge as m, OVERLAY_THEMES as n, deleteFirestoreMediaChunks as o, postToAndroidBridge as p, DEFAULT_NAME_MEANINGS as r, ensureBridgeMessageRelay as s, OVERLAY_FONTS as t, getCurrentNavigationState as u, subscribeAndroidBridgeMessages as v, auth as w, testCloudinaryConnection as x, syncCloudinaryFolderToGallery as y };
