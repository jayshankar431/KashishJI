import { n as __toESM } from "./rolldown-runtime-CuZPuSbt.js";
import { Bt as require_react, C as Settings, Ft as BookUser, H as MessageSquare, It as Bell, K as Mail, P as Phone, S as ShieldAlert, St as Copy, T as Search, W as Menu, _ as SlidersVertical, at as Inbox, bt as Download, c as UserCheck, d as Trash2, f as Sun, g as Smartphone, ht as FilePen, i as X, jt as Check, k as RefreshCw, nt as Layers, p as Star, q as LogOut, st as Image, tt as LayoutDashboard, z as Moon, zt as Activity } from "./vendor-icons-DvDqPPWX.js";
import { A as sendEmailVerification, M as signInWithEmailAndPassword, N as signOut, O as onAuthStateChanged, P as updatePassword, _ as collection, c as onSnapshot, f as query, g as writeBatch, i as deleteDoc, l as orderBy, m as updateDoc, o as getDocs, p as setDoc, r as addDoc, s as limit, v as deleteField, y as doc } from "./vendor-firebase-zQSCo761.js";
import { r as require_jsx_runtime } from "./vendor-motion-CzZNkbN0.js";
import { C as ADMIN_EMAIL, E as firebaseConfig, S as uploadFileToFirebaseStorage, T as db, _ as runAdminBridgeBiDirectionalTest, a as useSite, b as syncContactsToCloud, c as fetchLatestReleaseApkInfo, d as isNativeApp, f as parseClickedActionResponses, g as resolveFirestoreMediaUrl, h as requestNativeBridgeState, i as DEFAULT_SAVED_SOUNDS, l as getCachedNativeBridgeState, m as requestAndroidBridge, n as OVERLAY_THEMES, o as deleteFirestoreMediaChunks, p as postToAndroidBridge, r as DEFAULT_NAME_MEANINGS, s as ensureBridgeMessageRelay, t as OVERLAY_FONTS, u as getCurrentNavigationState, v as subscribeAndroidBridgeMessages, w as auth, x as testCloudinaryConnection, y as syncCloudinaryFolderToGallery } from "./index-BBebXCHd.js";
//#region src/services/audioCache.ts
var import_react = /* @__PURE__ */ __toESM(require_react(), 1);
/**
* High-Performance Audio Cache Vault
* Caches background music, uploaded MP3s, and notification sounds
* in Browser/WebView CacheStorage (persistent) and In-Memory Object URLs (0ms RAM cache).
*
* Guarantees ultra-fast audio switching (<20ms response time).
*/
var AudioCacheVault = class {
	constructor() {
		this.cacheName = "kashish-audio-vault-v1";
		this.maxMemoryBlobEntries = 16;
		this.maxPrewarmAudioElements = 6;
		this.maxCacheStorageEntries = 30;
		this.memoryBlobUrls = /* @__PURE__ */ new Map();
		this.pendingFetches = /* @__PURE__ */ new Map();
		this.prewarmedAudio = /* @__PURE__ */ new Map();
		this.isCacheStorageSupported = typeof window !== "undefined" && "caches" in window;
	}
	setMemoryBlobUrl(url, blobUrl) {
		if (this.memoryBlobUrls.has(url)) this.memoryBlobUrls.delete(url);
		this.memoryBlobUrls.set(url, blobUrl);
		while (this.memoryBlobUrls.size > this.maxMemoryBlobEntries) {
			const oldestKey = this.memoryBlobUrls.keys().next().value;
			if (oldestKey === void 0) break;
			const oldestVal = this.memoryBlobUrls.get(oldestKey);
			this.memoryBlobUrls.delete(oldestKey);
			if (oldestVal && oldestVal.startsWith("blob:")) URL.revokeObjectURL(oldestVal);
		}
	}
	async pruneCacheStorage(cache) {
		try {
			const keys = await cache.keys();
			if (keys.length <= this.maxCacheStorageEntries) return;
			const excess = keys.length - this.maxCacheStorageEntries;
			for (let i = 0; i < excess; i++) await cache.delete(keys[i]);
		} catch {}
	}
	/**
	* Proactively preloads an audio URL into CacheStorage and Memory RAM.
	* Resolves to a ready-to-play local Blob URL.
	*/
	async preloadAudio(rawUrl) {
		if (!rawUrl || rawUrl.trim().length === 0 || rawUrl === "silent") return "";
		const url = rawUrl.trim();
		const inMem = this.memoryBlobUrls.get(url);
		if (inMem) {
			this.prewarmElement(url, inMem);
			return inMem;
		}
		const pending = this.pendingFetches.get(url);
		if (pending) return pending;
		if (url.startsWith("data:audio/") || url.startsWith("blob:")) {
			this.setMemoryBlobUrl(url, url);
			this.prewarmElement(url, url);
			return url;
		}
		const fetchPromise = (async () => {
			try {
				let blob = null;
				if (this.isCacheStorageSupported) try {
					const cachedResponse = await (await caches.open(this.cacheName)).match(url);
					if (cachedResponse) blob = await cachedResponse.blob();
				} catch {}
				if (!blob) {
					const res = await fetch(url, {
						mode: "cors",
						credentials: "omit",
						cache: "force-cache"
					});
					if (!res.ok) return url;
					if (this.isCacheStorageSupported) try {
						const cache = await caches.open(this.cacheName);
						await cache.put(url, res.clone());
						this.pruneCacheStorage(cache);
					} catch {}
					blob = await res.blob();
				}
				const blobUrl = URL.createObjectURL(blob);
				this.setMemoryBlobUrl(url, blobUrl);
				this.prewarmElement(url, blobUrl);
				return blobUrl;
			} catch (err) {
				console.warn("[AudioCacheVault] Preload fallback to raw URL:", err);
				return url;
			} finally {
				this.pendingFetches.delete(url);
			}
		})();
		this.pendingFetches.set(url, fetchPromise);
		return fetchPromise;
	}
	/**
	* Pre-warm an HTML5 Audio element in memory with preload="auto"
	* so OS audio decoders decode the stream header in advance.
	*/
	prewarmElement(rawUrl, playableUrl) {
		if (typeof window === "undefined") return;
		if (this.prewarmedAudio.has(rawUrl)) {
			const existing = this.prewarmedAudio.get(rawUrl);
			this.prewarmedAudio.delete(rawUrl);
			this.prewarmedAudio.set(rawUrl, existing);
			return;
		}
		try {
			while (this.prewarmedAudio.size >= this.maxPrewarmAudioElements) {
				const oldestKey = this.prewarmedAudio.keys().next().value;
				if (oldestKey === void 0) break;
				const oldestEl = this.prewarmedAudio.get(oldestKey);
				this.prewarmedAudio.delete(oldestKey);
				if (oldestEl) {
					oldestEl.pause();
					oldestEl.src = "";
					oldestEl.load();
				}
			}
			const audio = new Audio();
			audio.preload = "auto";
			audio.src = playableUrl;
			audio.volume = .001;
			this.prewarmedAudio.set(rawUrl, audio);
		} catch {}
	}
	/**
	* Synchronously get playable URL from memory cache (0ms).
	* Returns blob URL if cached, or raw URL if not yet converted.
	* Proactively triggers background preload if not yet cached.
	*/
	getPlayableUrl(rawUrl) {
		if (!rawUrl || rawUrl.trim().length === 0 || rawUrl === "silent") return "";
		const cached = this.memoryBlobUrls.get(rawUrl.trim());
		if (cached) return cached;
		this.preloadAudio(rawUrl);
		return rawUrl;
	}
	/**
	* Batch preload all tracks (e.g. at app start or admin panel open).
	*/
	preloadBatch(urls) {
		const validUrls = urls.filter((u) => typeof u === "string" && u.trim().length > 0 && u !== "silent").map((u) => u.trim());
		const unique = Array.from(new Set(validUrls));
		const loadAll = async () => {
			for (const u of unique) try {
				await this.preloadAudio(u);
			} catch {}
		};
		if (typeof window !== "undefined" && "requestIdleCallback" in window) window.requestIdleCallback(() => {
			loadAll();
		});
		else setTimeout(() => {
			loadAll();
		}, 50);
	}
	/**
	* Check if a track is cached in RAM memory
	*/
	isMemoryCached(rawUrl) {
		return this.memoryBlobUrls.has(rawUrl.trim());
	}
	/**
	* Clear memory blob URLs if needed to free RAM
	*/
	clearMemoryCache() {
		for (const audio of this.prewarmedAudio.values()) try {
			audio.pause();
			audio.src = "";
			audio.load();
		} catch {}
		for (const blobUrl of this.memoryBlobUrls.values()) if (blobUrl.startsWith("blob:")) URL.revokeObjectURL(blobUrl);
		this.memoryBlobUrls.clear();
		this.prewarmedAudio.clear();
	}
};
var audioCache = new AudioCacheVault();
//#endregion
//#region src/components/AdminPanel.tsx
var import_jsx_runtime = require_jsx_runtime();
var SIDEBAR_ITEMS = [
	{
		id: "dashboard",
		label: "1. Dashboard",
		icon: LayoutDashboard
	},
	{
		id: "users",
		label: "User Approvals",
		icon: UserCheck
	},
	{
		id: "activity",
		label: "2. Activity Tracker",
		icon: Activity
	},
	{
		id: "media",
		label: "3. Media Manager",
		icon: Image
	},
	{
		id: "inbox",
		label: "4. Inbox (From Her)",
		icon: Inbox
	},
	{
		id: "notifications",
		label: "5. Notification Sender",
		icon: Bell
	},
	{
		id: "overlays",
		label: "6. Overlay Popup Sender",
		icon: Layers
	},
	{
		id: "content",
		label: "8. Content Editor",
		icon: FilePen
	},
	{
		id: "control",
		label: "9. App Control",
		icon: SlidersVertical
	},
	{
		id: "settings",
		label: "10. Settings & Rules",
		icon: Settings
	},
	{
		id: "contacts",
		label: "11. Contacts Cloud Vault",
		icon: BookUser
	}
];
var MEDIA_CATEGORIES = [
	"Gallery",
	"Secret Photos",
	"Open When",
	"Home photo",
	"Uploads From Her"
];
var FeatureControlCard = import_react.memo(({ label, description, checked, onChange, borderCol, textMuted }) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
	title: label,
	className: `admin-toggle-card rounded-[12px] border ${borderCol} bg-[var(--admin-bg)]/45 hover:border-[var(--admin-primary)] transition-colors cursor-pointer`,
	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "min-w-0",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
			className: "admin-toggle-label",
			children: label
		}), description && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: `text-[10.5px] ${textMuted} leading-snug mt-0.5`,
			children: description
		})]
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
		type: "checkbox",
		"aria-label": label,
		checked,
		onChange: (e) => onChange(e.target.checked)
	})]
}));
var AdminResolvedMediaThumb = import_react.memo(({ url, alt, isVideo, className }) => {
	const [resolved, setResolved] = (0, import_react.useState)(() => url && !url.startsWith("firestore-chunked://") ? url : "");
	(0, import_react.useEffect)(() => {
		let active = true;
		const raw = (url || "").trim();
		if (!raw) {
			setResolved("");
			return;
		}
		if (!raw.startsWith("firestore-chunked://")) {
			setResolved(raw);
			return;
		}
		setResolved("");
		resolveFirestoreMediaUrl(raw).then((res) => {
			if (active) setResolved(res || "");
		});
		return () => {
			active = false;
		};
	}, [url]);
	if (!resolved) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: "text-[10px] opacity-60 px-2 text-center select-none",
		children: "Loading..."
	});
	if (isVideo) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
		src: resolved,
		className: className || "w-full h-full object-cover rounded-[12px]"
	});
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
		src: resolved,
		alt: alt || "Media",
		className: className || "w-full h-full object-cover rounded-[12px]"
	});
});
var AdminPanel = ({ isOpen, onClose }) => {
	const site = useSite();
	const [dark, setDark] = (0, import_react.useState)(true);
	const [activeSection, setActiveSection] = (0, import_react.useState)(() => {
		try {
			return (typeof window !== "undefined" ? localStorage.getItem("kashish_admin_active_section") : null) || "dashboard";
		} catch {
			return "dashboard";
		}
	});
	const [sidebarOpen, setSidebarOpen] = (0, import_react.useState)(false);
	const [sidebarCollapsed, setSidebarCollapsed] = (0, import_react.useState)(false);
	const hasHydratedContentRef = (0, import_react.useRef)(false);
	const hasHydratedSettingsRef = (0, import_react.useRef)(false);
	const statusTimerRef = (0, import_react.useRef)(null);
	const sidebarOpenRef = (0, import_react.useRef)(sidebarOpen);
	sidebarOpenRef.current = sidebarOpen;
	(0, import_react.useEffect)(() => {
		if (!isOpen) {
			hasHydratedContentRef.current = false;
			hasHydratedSettingsRef.current = false;
		}
	}, [isOpen]);
	(0, import_react.useEffect)(() => {
		if (!isOpen) return;
		const prevOverflow = document.body.style.overflow;
		document.body.style.overflow = "hidden";
		const onKeyDown = (e) => {
			if (e.key === "Escape" && sidebarOpen) setSidebarOpen(false);
		};
		window.addEventListener("keydown", onKeyDown);
		return () => {
			document.body.style.overflow = prevOverflow;
			window.removeEventListener("keydown", onKeyDown);
		};
	}, [isOpen, sidebarOpen]);
	(0, import_react.useEffect)(() => {
		try {
			localStorage.setItem("kashish_admin_active_section", activeSection);
		} catch {}
	}, [activeSection]);
	const runningInAndroidApk = isNativeApp();
	const [nativeBridgeState, setNativeBridgeState] = (0, import_react.useState)(() => getCachedNativeBridgeState());
	const [nativeBridgeBusy, setNativeBridgeBusy] = (0, import_react.useState)(false);
	const [bridgeTestReport, setBridgeTestReport] = (0, import_react.useState)(null);
	const activeSectionRef = (0, import_react.useRef)(activeSection);
	activeSectionRef.current = activeSection;
	(0, import_react.useEffect)(() => {
		if (!isOpen || !runningInAndroidApk) return;
		let active = true;
		ensureBridgeMessageRelay();
		const currentNav = getCurrentNavigationState();
		postToAndroidBridge("ADMIN_PANEL_READY", {
			section: activeSectionRef.current,
			navigationState: currentNav.hash || "#admin"
		});
		postToAndroidBridge("ADMIN_PANEL_OPENED", {
			section: activeSectionRef.current,
			source: "admin_panel_mount",
			navigationState: currentNav.hash || "#admin"
		});
		requestNativeBridgeState().then((state) => {
			if (active && state) setNativeBridgeState(state);
		});
		const onNavSync = () => {
			if (!active) return;
			ensureBridgeMessageRelay();
			const nav = getCurrentNavigationState();
			if (!nav.hash || nav.hash === "#admin" || nav.hash.startsWith("#admin?")) postToAndroidBridge("ADMIN_PANEL_OPENED", {
				section: activeSectionRef.current,
				source: "admin_panel_navigation_sync",
				navigationState: `${nav.pathname}${nav.search}${nav.hash}`
			});
		};
		window.addEventListener("hashchange", onNavSync);
		window.addEventListener("popstate", onNavSync);
		const unsub = subscribeAndroidBridgeMessages((msg) => {
			if (!active) return;
			if (msg.type === "NATIVE_STATE" || msg.type === "OPEN_ADMIN_PANEL" || msg.type === "NATIVE_CACHES_CLEARED" || msg.type === "PERMISSIONS_UPDATED") {
				const next = getCachedNativeBridgeState();
				if (next) setNativeBridgeState({ ...next });
			} else if (msg.type === "NATIVE_CONFIG_SYNCED") notifyStatus("Native APK shell synced with your latest changes!");
		});
		return () => {
			active = false;
			window.removeEventListener("hashchange", onNavSync);
			window.removeEventListener("popstate", onNavSync);
			unsub();
		};
	}, [isOpen, runningInAndroidApk]);
	(0, import_react.useEffect)(() => {
		if (!isOpen || !runningInAndroidApk) return;
		const nav = getCurrentNavigationState();
		postToAndroidBridge("ADMIN_PANEL_OPENED", {
			section: activeSection,
			source: "admin_section_change",
			navigationState: `${nav.pathname}${nav.search}${nav.hash || "#admin"}`
		});
	}, [
		activeSection,
		isOpen,
		runningInAndroidApk
	]);
	const [currentUser, setCurrentUser] = (0, import_react.useState)(() => auth.currentUser);
	const [loginEmail, setLoginEmail] = (0, import_react.useState)(ADMIN_EMAIL);
	const [loginPass, setLoginPass] = (0, import_react.useState)("");
	const [authLoading, setAuthLoading] = (0, import_react.useState)(false);
	const [authError, setAuthError] = (0, import_react.useState)("");
	const [statusText, setStatusText] = (0, import_react.useState)("");
	const [errorText, setErrorText] = (0, import_react.useState)("");
	const [confirmDialog, setConfirmDialog] = (0, import_react.useState)(null);
	const [statsDoc, setStatsDoc] = (0, import_react.useState)({});
	const [activities, setActivities] = (0, import_react.useState)([]);
	const [mediaItems, setMediaItems] = (0, import_react.useState)([]);
	const [inboxItems, setInboxItems] = (0, import_react.useState)([]);
	const [notificationsList, setNotificationsList] = (0, import_react.useState)([]);
	const [overlaysList, setOverlaysList] = (0, import_react.useState)([]);
	const [usersList, setUsersList] = (0, import_react.useState)([]);
	const [contactsList, setContactsList] = (0, import_react.useState)([]);
	const [contactsSearch, setContactsSearch] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_contacts_search") || "";
		} catch {
			return "";
		}
	});
	const [contactsSort, setContactsSort] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_contacts_sort") || "name";
		} catch {
			return "name";
		}
	});
	const [copiedNumber, setCopiedNumber] = (0, import_react.useState)(null);
	const [syncingContacts, setSyncingContacts] = (0, import_react.useState)(false);
	const [contactsPermissionDenied, setContactsPermissionDenied] = (0, import_react.useState)(false);
	const [contactsRetryKey, setContactsRetryKey] = (0, import_react.useState)(0);
	const [userFilter, setUserFilter] = (0, import_react.useState)("all");
	const [userSearch, setUserSearch] = (0, import_react.useState)("");
	const [dataLoading, setDataLoading] = (0, import_react.useState)(true);
	const [actDateFilter, setActDateFilter] = (0, import_react.useState)("");
	const [actTypeFilter, setActTypeFilter] = (0, import_react.useState)("all");
	const [actSearch, setActSearch] = (0, import_react.useState)("");
	const [mediaViewMode, setMediaViewMode] = (0, import_react.useState)("grid");
	const [mediaCategoryFilter, setMediaCategoryFilter] = (0, import_react.useState)("all");
	const [uploadCategory, setUploadCategory] = (0, import_react.useState)("Gallery");
	const [uploadProgress, setUploadProgress] = (0, import_react.useState)(0);
	const [isUploadingMedia, setIsUploadingMedia] = (0, import_react.useState)(false);
	const [selectedMediaIds, setSelectedMediaIds] = (0, import_react.useState)([]);
	const [previewMedia, setPreviewMedia] = (0, import_react.useState)(null);
	const [resolvedPreviewUrl, setResolvedPreviewUrl] = (0, import_react.useState)("");
	(0, import_react.useEffect)(() => {
		let active = true;
		const raw = previewMedia?.url || "";
		if (!raw) {
			setResolvedPreviewUrl("");
			return;
		}
		if (!raw.startsWith("firestore-chunked://")) {
			setResolvedPreviewUrl(raw);
			return;
		}
		setResolvedPreviewUrl("");
		resolveFirestoreMediaUrl(raw).then((resolved) => {
			if (active) setResolvedPreviewUrl(resolved || raw);
		});
		return () => {
			active = false;
		};
	}, [previewMedia?.url]);
	const [renamingId, setRenamingId] = (0, import_react.useState)(null);
	const [renameValue, setRenameValue] = (0, import_react.useState)("");
	const [directMediaUrl, setDirectMediaUrl] = (0, import_react.useState)("");
	const [directMediaName, setDirectMediaName] = (0, import_react.useState)("");
	const [directMediaType, setDirectMediaType] = (0, import_react.useState)("image");
	const [replyTarget, setReplyTarget] = (0, import_react.useState)(null);
	const [replyTitle, setReplyTitle] = (0, import_react.useState)("Reply from Jay");
	const [replyMessage, setReplyMessage] = (0, import_react.useState)("");
	const [playingAudioId, setPlayingAudioId] = (0, import_react.useState)(null);
	const [audioEl] = (0, import_react.useState)(() => typeof Audio !== "undefined" ? new Audio() : null);
	const [notifTitle, setNotifTitle] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_notif_title") || "";
		} catch {
			return "";
		}
	});
	const [notifMessage, setNotifMessage] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_notif_msg") || "";
		} catch {
			return "";
		}
	});
	const [notifImage, setNotifImage] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_notif_img") || "";
		} catch {
			return "";
		}
	});
	const [notifSoundUrl, setNotifSoundUrl] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_notif_sound") || DEFAULT_SAVED_SOUNDS[0].url;
		} catch {
			return DEFAULT_SAVED_SOUNDS[0].url;
		}
	});
	const [notifScheduleTime, setNotifScheduleTime] = (0, import_react.useState)("");
	const [notifButtons, setNotifButtons] = (0, import_react.useState)(() => {
		try {
			const raw = localStorage.getItem("kashish_admin_notif_buttons");
			if (raw) return JSON.parse(raw);
		} catch {}
		return [{
			label: "Call Me Now 📞",
			action: "call_now",
			payload: "9817905531"
		}, {
			label: "Open Our Gallery ✨",
			action: "open_section",
			payload: "gallery"
		}];
	});
	const [notifTargetMode, setNotifTargetMode] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_notif_target_mode") || "ALL";
		} catch {
			return "ALL";
		}
	});
	const [notifTargetUser, setNotifTargetUser] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_notif_target_user") || "";
		} catch {
			return "";
		}
	});
	const [customSounds, setCustomSounds] = (0, import_react.useState)(() => {
		const saved = site.savedSounds || [];
		const defaultUrls = new Set(DEFAULT_SAVED_SOUNDS.map((d) => d.url));
		return saved.filter((s) => s.url && !defaultUrls.has(s.url));
	});
	const [uploadingSound, setUploadingSound] = (0, import_react.useState)(false);
	const [previewingSoundUrl, setPreviewingSoundUrl] = (0, import_react.useState)("");
	(0, import_react.useEffect)(() => {
		try {
			localStorage.setItem("kashish_admin_notif_title", notifTitle);
			localStorage.setItem("kashish_admin_notif_msg", notifMessage);
			localStorage.setItem("kashish_admin_notif_img", notifImage);
			localStorage.setItem("kashish_admin_notif_sound", notifSoundUrl);
			localStorage.setItem("kashish_admin_notif_buttons", JSON.stringify(notifButtons));
			localStorage.setItem("kashish_admin_notif_target_mode", notifTargetMode);
			localStorage.setItem("kashish_admin_notif_target_user", notifTargetUser);
		} catch {}
	}, [
		notifTitle,
		notifMessage,
		notifImage,
		notifSoundUrl,
		notifButtons,
		notifTargetMode,
		notifTargetUser
	]);
	const [ovTitle, setOvTitle] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_title") || "Thinking of You, Kashish";
		} catch {
			return "Thinking of You, Kashish";
		}
	});
	const [ovMessage, setOvMessage] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_msg") || "Just wanted to remind you how special you are to me. Tap below whenever you want to talk!";
		} catch {
			return "Just wanted to remind you how special you are to me. Tap below whenever you want to talk!";
		}
	});
	const [ovImage, setOvImage] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_img") || "";
		} catch {
			return "";
		}
	});
	const [ovTheme, setOvTheme] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_theme") || "velvet-rose";
		} catch {
			return "velvet-rose";
		}
	});
	const [ovFontStyle, setOvFontStyle] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_font") || "romantic-serif";
		} catch {
			return "romantic-serif";
		}
	});
	const [ovSoundUrl, setOvSoundUrl] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_sound") || DEFAULT_SAVED_SOUNDS[0].url;
		} catch {
			return DEFAULT_SAVED_SOUNDS[0].url;
		}
	});
	const [ovScheduleTime, setOvScheduleTime] = (0, import_react.useState)("");
	const [ovButtons, setOvButtons] = (0, import_react.useState)(() => {
		try {
			const raw = localStorage.getItem("kashish_admin_ov_buttons");
			if (raw) return JSON.parse(raw);
		} catch {}
		return [
			{
				label: "Call Me Now",
				action: "call_now",
				payload: "9817905531"
			},
			{
				label: "Open Our Gallery",
				action: "open_section",
				payload: "gallery"
			},
			{
				label: "Keep in My Heart",
				action: "dismiss",
				payload: ""
			}
		];
	});
	const [ovTargetMode, setOvTargetMode] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_target_mode") || "ALL";
		} catch {
			return "ALL";
		}
	});
	const [ovTargetUser, setOvTargetUser] = (0, import_react.useState)(() => {
		try {
			return localStorage.getItem("kashish_admin_ov_target_user") || "";
		} catch {
			return "";
		}
	});
	const [deviceStatusDoc, setDeviceStatusDoc] = (0, import_react.useState)({});
	(0, import_react.useEffect)(() => {
		try {
			localStorage.setItem("kashish_admin_ov_title", ovTitle);
			localStorage.setItem("kashish_admin_ov_msg", ovMessage);
			localStorage.setItem("kashish_admin_ov_img", ovImage);
			localStorage.setItem("kashish_admin_ov_theme", ovTheme);
			localStorage.setItem("kashish_admin_ov_font", ovFontStyle);
			localStorage.setItem("kashish_admin_ov_sound", ovSoundUrl);
			localStorage.setItem("kashish_admin_ov_buttons", JSON.stringify(ovButtons));
			localStorage.setItem("kashish_admin_ov_target_mode", ovTargetMode);
			localStorage.setItem("kashish_admin_ov_target_user", ovTargetUser);
		} catch {}
	}, [
		ovTitle,
		ovMessage,
		ovImage,
		ovTheme,
		ovFontStyle,
		ovSoundUrl,
		ovButtons,
		ovTargetMode,
		ovTargetUser
	]);
	(0, import_react.useEffect)(() => {
		try {
			localStorage.setItem("kashish_admin_contacts_search", contactsSearch);
			localStorage.setItem("kashish_admin_contacts_sort", contactsSort);
		} catch {}
	}, [contactsSearch, contactsSort]);
	const [editRecipientName, setEditRecipientName] = (0, import_react.useState)(site.name);
	const [editCountdownDate, setEditCountdownDate] = (0, import_react.useState)(site.birthday || "2026-12-17");
	const [editHomeMessage, setEditHomeMessage] = (0, import_react.useState)(site.homeMessage || "");
	const [editSecretLetter, setEditSecretLetter] = (0, import_react.useState)(site.personalMessage || "");
	const [editNameMeanings, setEditNameMeanings] = (0, import_react.useState)(site.nameMeanings?.length ? site.nameMeanings : DEFAULT_NAME_MEANINGS);
	const [editCompliments, setEditCompliments] = (0, import_react.useState)(site.compliments || []);
	const [newCompliment, setNewCompliment] = (0, import_react.useState)("");
	const [featGames, setFeatGames] = (0, import_react.useState)(site.features?.games !== false);
	const [featGallery, setFeatGallery] = (0, import_react.useState)(site.features?.gallery !== false && !site.hideDefaultGallery);
	const [featSecretLetter, setFeatSecretLetter] = (0, import_react.useState)(site.features?.secretLetter !== false);
	const [featNameGame, setFeatNameGame] = (0, import_react.useState)(site.features?.nameGame !== false);
	const [featTheme, setFeatTheme] = (0, import_react.useState)(site.features?.theme !== false);
	const [featMusic, setFeatMusic] = (0, import_react.useState)(site.features?.music !== false);
	const [featCountdown, setFeatCountdown] = (0, import_react.useState)(site.features?.countdown !== false);
	const [featGalleryUpload, setFeatGalleryUpload] = (0, import_react.useState)(site.features?.galleryUpload !== false);
	const [featHug, setFeatHug] = (0, import_react.useState)(site.features?.hug !== false);
	const [featCall, setFeatCall] = (0, import_react.useState)(site.features?.call !== false);
	const [featVoiceNote, setFeatVoiceNote] = (0, import_react.useState)(site.features?.voiceNote !== false);
	const [lockPasswordInput, setLockPasswordInput] = (0, import_react.useState)(site.entryPassword || "");
	const [callNumberInput, setCallNumberInput] = (0, import_react.useState)(site.callPhoneNumber || "9817905531");
	const [maintMode, setMaintMode] = (0, import_react.useState)(!!site.maintenanceMode);
	const [maintMessage, setMaintMessage] = (0, import_react.useState)(site.maintenanceMessage || "Currently updating your special world. Please download the latest update below to continue!");
	const [maintLinkUrl, setMaintLinkUrl] = (0, import_react.useState)(site.maintenanceLinkUrl || "");
	const [maintLinkLabel, setMaintLinkLabel] = (0, import_react.useState)(site.maintenanceLinkLabel || "Download Updated App (Kashishhh.apk) 💖");
	const [forceLockMode, setForceLockMode] = (0, import_react.useState)(!!site.forceLock);
	const [apkUpdateReq, setApkUpdateReq] = (0, import_react.useState)(!!site.apkUpdateRequired);
	const [apkAutoPush, setApkAutoPush] = (0, import_react.useState)(site.apkAutoUpdateOnPush !== false);
	const [apkLatestVer, setApkLatestVer] = (0, import_react.useState)(site.apkLatestVersion || "3.0.0");
	const [apkUrlInput, setApkUrlInput] = (0, import_react.useState)(site.apkDownloadUrl || "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk");
	const [apkTitleInput, setApkTitleInput] = (0, import_react.useState)(site.apkUpdateTitle || "New Update Available for Kashishhh 💖");
	const [apkNotesInput, setApkNotesInput] = (0, import_react.useState)(site.apkUpdateNotes || "A new version of your special app is ready! Please download & install the update below to continue.");
	const [apkApplyWeb, setApkApplyWeb] = (0, import_react.useState)(!!site.apkApplyToWeb);
	const [liveCiApkMeta, setLiveCiApkMeta] = (0, import_react.useState)(null);
	const [newAdminPassword, setNewAdminPassword] = (0, import_react.useState)("");
	const [cloudNameInput, setCloudNameInput] = (0, import_react.useState)(site.cloudinaryCloudName || "dsfcu9y1h");
	const [uploadPresetInput, setUploadPresetInput] = (0, import_react.useState)(site.cloudinaryUploadPreset && site.cloudinaryUploadPreset !== "Unsigned Upload Preset Name" ? site.cloudinaryUploadPreset : "");
	const [apiKeyInput, setApiKeyInput] = (0, import_react.useState)(site.cloudinaryApiKey || "");
	const [galleryFolderInput, setGalleryFolderInput] = (0, import_react.useState)(site.cloudinaryGalleryFolder || "kashish-memories");
	const [testingCloudinary, setTestingCloudinary] = (0, import_react.useState)(false);
	const [syncingCloudinaryFolder, setSyncingCloudinaryFolder] = (0, import_react.useState)(false);
	const [cloudinaryStatusMsg, setCloudinaryStatusMsg] = (0, import_react.useState)("");
	const [showCloudinaryBox, setShowCloudinaryBox] = (0, import_react.useState)(false);
	const [emailVerifiedState, setEmailVerifiedState] = (0, import_react.useState)(() => auth.currentUser?.emailVerified ?? true);
	const [authRefreshKey, setAuthRefreshKey] = (0, import_react.useState)(0);
	const [sendingVerifyEmail, setSendingVerifyEmail] = (0, import_react.useState)(false);
	(0, import_react.useEffect)(() => {
		const unsub = onAuthStateChanged(auth, (u) => {
			setCurrentUser(u);
			setEmailVerifiedState(u ? Boolean(u.emailVerified) : true);
		});
		return () => unsub();
	}, []);
	const handleSendAdminVerificationEmail = async () => {
		const user = auth.currentUser;
		if (!user) return;
		setSendingVerifyEmail(true);
		try {
			await sendEmailVerification(user);
			notifyStatus(`Verification link sent to ${user.email}. Verify it, then tap "Refresh Sync".`);
		} catch (err) {
			notifyStatus(`Verification email error: ${err?.message || "Failed"}`, true);
		} finally {
			setSendingVerifyEmail(false);
		}
	};
	const handleRefreshAdminAuth = async () => {
		const user = auth.currentUser;
		if (!user) return;
		try {
			await user.reload();
			await user.getIdToken(true);
			const isNowVerified = Boolean(auth.currentUser?.emailVerified);
			setEmailVerifiedState(isNowVerified);
			setAuthRefreshKey((k) => k + 1);
			if (isNowVerified) notifyStatus("Admin email verified & live Firestore sync refreshed!");
			else notifyStatus("Email still shows unverified. Open the link in your inbox, then tap Refresh Sync.", true);
		} catch (err) {
			notifyStatus(`Auth refresh error: ${err?.message || "Failed"}`, true);
		}
	};
	(0, import_react.useEffect)(() => {
		if (!isOpen) return;
		setEditRecipientName(site.name);
		setEditCountdownDate(site.birthday || "2026-12-17");
		setEditHomeMessage(site.homeMessage || "");
		setEditSecretLetter(site.personalMessage || "");
		if (site.nameMeanings?.length) setEditNameMeanings(site.nameMeanings);
		if (site.compliments?.length) setEditCompliments(site.compliments);
		setFeatGames(site.features?.games !== false);
		setFeatGallery(site.features?.gallery !== false && !site.hideDefaultGallery);
		setFeatSecretLetter(site.features?.secretLetter !== false);
		setFeatNameGame(site.features?.nameGame !== false);
		setFeatTheme(site.features?.theme !== false);
		setFeatMusic(site.features?.music !== false);
		setFeatCountdown(site.features?.countdown !== false);
		setFeatGalleryUpload(site.features?.galleryUpload !== false);
		setFeatHug(site.features?.hug !== false);
		setFeatCall(site.features?.call !== false);
		setFeatVoiceNote(site.features?.voiceNote !== false);
		setLockPasswordInput(site.entryPassword || "");
		setCallNumberInput(site.callPhoneNumber || "9817905531");
		setMaintMode(!!site.maintenanceMode);
		if (site.maintenanceMessage) setMaintMessage(site.maintenanceMessage);
		setMaintLinkUrl(site.maintenanceLinkUrl || "");
		setMaintLinkLabel(site.maintenanceLinkLabel || "Download Updated App (Kashishhh.apk) 💖");
		setForceLockMode(!!site.forceLock);
		setApkUpdateReq(!!site.apkUpdateRequired);
		setApkAutoPush(site.apkAutoUpdateOnPush !== false);
		if (site.apkLatestVersion) setApkLatestVer(site.apkLatestVersion);
		if (site.apkDownloadUrl) setApkUrlInput(site.apkDownloadUrl);
		if (site.apkUpdateTitle) setApkTitleInput(site.apkUpdateTitle);
		if (site.apkUpdateNotes) setApkNotesInput(site.apkUpdateNotes);
		setApkApplyWeb(!!site.apkApplyToWeb);
		fetchLatestReleaseApkInfo().then((info) => {
			if (info) setLiveCiApkMeta(info);
		});
		if (site.cloudinaryCloudName) setCloudNameInput(site.cloudinaryCloudName);
		if (site.cloudinaryUploadPreset !== void 0) setUploadPresetInput(site.cloudinaryUploadPreset);
		if (site.cloudinaryApiKey !== void 0) setApiKeyInput(site.cloudinaryApiKey);
		if (site.cloudinaryGalleryFolder) setGalleryFolderInput(site.cloudinaryGalleryFolder);
		if (Array.isArray(site.savedSounds) && site.savedSounds.length > 0) {
			const defaultUrls = new Set(DEFAULT_SAVED_SOUNDS.map((d) => d.url));
			setCustomSounds(site.savedSounds.filter((s) => s.url && !defaultUrls.has(s.url)));
		}
	}, [isOpen]);
	const isAdminAuthenticated = !!currentUser && currentUser.email?.toLowerCase() === "jayshankar431@gmail.com".toLowerCase();
	(0, import_react.useEffect)(() => {
		if (!isOpen || !isAdminAuthenticated || !currentUser || currentUser.emailVerified) return;
		let cancelled = false;
		currentUser.reload().then(() => currentUser.getIdToken(true)).then(() => {
			if (!cancelled && auth.currentUser?.emailVerified) {
				setEmailVerifiedState(true);
				setAuthRefreshKey((k) => k + 1);
			}
		}).catch(() => {});
		return () => {
			cancelled = true;
		};
	}, [
		isOpen,
		isAdminAuthenticated,
		currentUser
	]);
	(0, import_react.useEffect)(() => {
		if (!isOpen || !isAdminAuthenticated) return;
		if (!emailVerifiedState) {
			setDataLoading(false);
			return;
		}
		setDataLoading(true);
		const unsubStats = onSnapshot(doc(db, "settings", "stats"), (snap) => {
			if (snap.exists()) setStatsDoc(snap.data());
			setDataLoading(false);
		}, (err) => {
			setErrorText(`Stats sync notice: ${err.message}`);
			setDataLoading(false);
		});
		const unsubActivity = onSnapshot(query(collection(db, "activity"), orderBy("timestamp", "desc"), limit(100)), (snap) => {
			const list = [];
			snap.forEach((d) => list.push({
				id: d.id,
				...d.data()
			}));
			setActivities(list);
		}, (err) => {
			console.error("[AdminPanel] activity sync error:", err?.message || err);
			setErrorText(`Activity sync error: ${err.message}`);
		});
		const unsubMedia = onSnapshot(query(collection(db, "media"), orderBy("createdAt", "desc"), limit(80)), (snap) => {
			const list = [];
			snap.forEach((d) => {
				const data = d.data();
				if (data.isChunk) {
					if (data.createdAt !== void 0) updateDoc(doc(db, "media", d.id), {
						createdAt: deleteField(),
						chunkCreatedAt: data.createdAt
					}).catch(() => {});
					return;
				}
				list.push({
					id: d.id,
					...data
				});
			});
			setMediaItems(list);
		}, (err) => {
			console.error("[AdminPanel] media sync error:", err?.message || err);
			setErrorText(`Media sync error: ${err.message}`);
		});
		const unsubInbox = onSnapshot(query(collection(db, "inbox"), orderBy("createdAt", "desc"), limit(80)), (snap) => {
			const list = [];
			snap.forEach((d) => list.push({
				id: d.id,
				...d.data()
			}));
			setInboxItems(list);
		}, (err) => {
			console.error("[AdminPanel] inbox sync error:", err?.message || err);
			setErrorText(`Inbox sync error: ${err.message}`);
		});
		const unsubNotifs = onSnapshot(query(collection(db, "notifications"), orderBy("createdAt", "desc"), limit(60)), (snap) => {
			const list = [];
			snap.forEach((d) => list.push({
				id: d.id,
				...d.data()
			}));
			setNotificationsList(list);
		}, (err) => {
			console.error("[AdminPanel] notifications sync error:", err?.message || err);
			setErrorText(`Notifications sync error: ${err.message}`);
		});
		const unsubOverlays = onSnapshot(query(collection(db, "overlays"), orderBy("createdAt", "desc"), limit(60)), (snap) => {
			const list = [];
			snap.forEach((d) => list.push({
				id: d.id,
				...d.data()
			}));
			setOverlaysList(list);
		}, (err) => {
			console.error("[AdminPanel] overlays sync error:", err?.message || err);
			setErrorText(`Overlays sync error: ${err.message}`);
		});
		const unsubUsers = onSnapshot(collection(db, "users"), (snap) => {
			const list = [];
			snap.forEach((d) => list.push({
				id: d.id,
				...d.data()
			}));
			list.sort((a, b) => (b.createdAt || 0) - (a.createdAt || 0));
			setUsersList(list);
		}, (err) => {
			console.error("[AdminPanel] users sync error:", err?.message || err);
			setErrorText(`Users sync error: ${err.message}`);
		});
		const unsubDeviceStatus = onSnapshot(doc(db, "settings", "device_status"), (snap) => {
			if (snap.exists()) setDeviceStatusDoc(snap.data());
		}, (err) => {
			console.error("[AdminPanel] device_status sync error:", err?.message || err);
		});
		const unsubContentDoc = onSnapshot(doc(db, "content", "main"), (snap) => {
			if (!snap.exists() || hasHydratedContentRef.current) return;
			hasHydratedContentRef.current = true;
			const d = snap.data();
			if (d.name !== void 0) setEditRecipientName(d.name);
			if (d.birthday !== void 0) setEditCountdownDate(d.birthday);
			if (d.homeMessage !== void 0) setEditHomeMessage(d.homeMessage);
			if (d.personalMessage !== void 0) setEditSecretLetter(d.personalMessage);
			if (Array.isArray(d.nameMeanings) && d.nameMeanings.length > 0) setEditNameMeanings(d.nameMeanings);
			if (Array.isArray(d.compliments)) setEditCompliments(d.compliments);
		}, (err) => {
			console.error("[AdminPanel] content/main sync error:", err?.message || err);
			setErrorText(`Content sync error: ${err.message}`);
		});
		const unsubSettingsConfig = onSnapshot(doc(db, "settings", "config"), (snap) => {
			if (!snap.exists()) return;
			const d = snap.data();
			if (Array.isArray(d.savedSounds)) {
				const defaultUrls = new Set(DEFAULT_SAVED_SOUNDS.map((s) => s.url));
				setCustomSounds(d.savedSounds.filter((s) => s.url && !defaultUrls.has(s.url)));
			}
			if (hasHydratedSettingsRef.current) return;
			hasHydratedSettingsRef.current = true;
			if (d.features) {
				if (d.features.games !== void 0) setFeatGames(d.features.games);
				if (d.features.galleryUpload !== void 0) setFeatGalleryUpload(d.features.galleryUpload);
				if (d.features.hug !== void 0) setFeatHug(d.features.hug);
				if (d.features.call !== void 0) setFeatCall(d.features.call);
				if (d.features.voiceNote !== void 0) setFeatVoiceNote(d.features.voiceNote);
			}
			if (d.callPhoneNumber !== void 0) setCallNumberInput(d.callPhoneNumber);
			if (d.entryPassword !== void 0) setLockPasswordInput(d.entryPassword);
			if (d.maintenanceMode !== void 0) setMaintMode(d.maintenanceMode);
			if (d.maintenanceMessage !== void 0) setMaintMessage(d.maintenanceMessage);
			if (d.maintenanceLinkUrl !== void 0) setMaintLinkUrl(d.maintenanceLinkUrl);
			if (d.maintenanceLinkLabel !== void 0) setMaintLinkLabel(d.maintenanceLinkLabel);
			if (d.forceLock !== void 0) setForceLockMode(d.forceLock);
			if (d.apkUpdateRequired !== void 0) setApkUpdateReq(d.apkUpdateRequired);
			if (d.apkAutoUpdateOnPush !== void 0) setApkAutoPush(d.apkAutoUpdateOnPush);
			if (d.apkLatestVersion !== void 0) setApkLatestVer(d.apkLatestVersion);
			if (d.apkDownloadUrl !== void 0) setApkUrlInput(d.apkDownloadUrl);
			if (d.apkUpdateTitle !== void 0) setApkTitleInput(d.apkUpdateTitle);
			if (d.apkUpdateNotes !== void 0) setApkNotesInput(d.apkUpdateNotes);
			if (d.apkApplyToWeb !== void 0) setApkApplyWeb(d.apkApplyToWeb);
			if (d.cloudinaryCloudName !== void 0) setCloudNameInput(d.cloudinaryCloudName);
			if (d.cloudinaryUploadPreset !== void 0) setUploadPresetInput(d.cloudinaryUploadPreset);
			if (d.cloudinaryApiKey !== void 0) setApiKeyInput(d.cloudinaryApiKey);
			if (d.cloudinaryGalleryFolder !== void 0) setGalleryFolderInput(d.cloudinaryGalleryFolder);
		}, (err) => {
			console.error("[AdminPanel] settings/config sync error:", err?.message || err);
			setErrorText(`Settings sync error: ${err.message}`);
		});
		return () => {
			unsubStats();
			unsubActivity();
			unsubMedia();
			unsubInbox();
			unsubNotifs();
			unsubOverlays();
			unsubUsers();
			unsubDeviceStatus();
			unsubContentDoc();
			unsubSettingsConfig();
		};
	}, [
		isOpen,
		isAdminAuthenticated,
		emailVerifiedState,
		authRefreshKey
	]);
	(0, import_react.useEffect)(() => {
		if (!isOpen || !isAdminAuthenticated || !emailVerifiedState || activeSection !== "contacts") return;
		const unsubContacts = onSnapshot(query(collection(db, "contacts"), limit(500)), (snap) => {
			const list = [];
			snap.forEach((d) => list.push({
				id: d.id,
				...d.data()
			}));
			setContactsList(list);
			setContactsPermissionDenied(false);
		}, (err) => {
			if (err?.code === "permission-denied") {
				setContactsPermissionDenied(true);
				console.warn("[AdminPanel] contacts collection requires deploying match /contacts/{contactId} in Firebase Firestore Rules.");
			} else setErrorText(`Contacts sync error: ${err.message}`);
		});
		return () => unsubContacts();
	}, [
		isOpen,
		isAdminAuthenticated,
		emailVerifiedState,
		activeSection,
		authRefreshKey,
		contactsRetryKey
	]);
	const isUserAdminAccount = (u) => String(u?.email || "").toLowerCase() === ADMIN_EMAIL.toLowerCase();
	const getUserStatus = (u) => {
		if (isUserAdminAccount(u) || u?.approved === true || u?.status === "approved") return "approved";
		if (u?.status === "rejected") return "rejected";
		return "pending";
	};
	const pendingUsersList = (0, import_react.useMemo)(() => usersList.filter((u) => !isUserAdminAccount(u) && getUserStatus(u) === "pending"), [usersList]);
	const filteredUsersList = (0, import_react.useMemo)(() => {
		return usersList.filter((u) => {
			const st = getUserStatus(u);
			if (userFilter !== "all" && st !== userFilter) return false;
			if (userSearch.trim()) {
				const q = userSearch.toLowerCase();
				const emailStr = String(u.email || "").toLowerCase();
				const nameStr = String(u.displayName || "").toLowerCase();
				if (!emailStr.includes(q) && !nameStr.includes(q)) return false;
			}
			return true;
		});
	}, [
		usersList,
		userFilter,
		userSearch
	]);
	const selectableTargetUsers = (0, import_react.useMemo)(() => {
		const map = /* @__PURE__ */ new Map();
		usersList.forEach((u) => {
			if (isUserAdminAccount(u)) return;
			const email = String(u.email || "").trim();
			const username = String(u.displayName || email.split("@")[0] || "User").trim();
			const key = (email || username || u.id).toLowerCase();
			if (!key) return;
			map.set(key, {
				id: u.uid || u.id || username,
				username,
				email,
				status: getUserStatus(u)
			});
		});
		activities.forEach((a) => {
			const email = String(a.userEmail || "").trim();
			if (!email || email === "guest" || email.toLowerCase() === "jayshankar431@gmail.com".toLowerCase()) return;
			const key = email.toLowerCase();
			if (!map.has(key)) {
				const username = email.split("@")[0] || email;
				map.set(key, {
					id: username,
					username,
					email,
					status: "approved"
				});
			}
		});
		return Array.from(map.values());
	}, [usersList, activities]);
	const resolveTargetMetadata = (mode, rawInput) => {
		if (mode === "ALL") return {
			targetUser: "ALL",
			targetUserName: "All Users",
			targetUserEmail: "",
			targetUserUid: ""
		};
		const fallbackUser = selectableTargetUsers[0]?.username || editRecipientName.trim() || "Kashish";
		const clean = (rawInput || fallbackUser).trim();
		const matched = selectableTargetUsers.find((u) => u.username.toLowerCase() === clean.toLowerCase() || u.email.toLowerCase() === clean.toLowerCase() || u.id.toLowerCase() === clean.toLowerCase());
		if (matched) return {
			targetUser: matched.username || matched.email || matched.id,
			targetUserName: matched.username,
			targetUserEmail: matched.email,
			targetUserUid: matched.id
		};
		return {
			targetUser: clean,
			targetUserName: clean,
			targetUserEmail: clean.includes("@") ? clean : "",
			targetUserUid: ""
		};
	};
	const handleApproveUser = async (userItem) => {
		const uid = userItem.id;
		try {
			await setDoc(doc(db, "users", uid), {
				approved: true,
				status: "approved",
				approvedAt: Date.now(),
				approvedBy: ADMIN_EMAIL
			}, { merge: true });
			setUsersList((prev) => prev.map((u) => u.id === uid ? {
				...u,
				approved: true,
				status: "approved",
				approvedAt: Date.now()
			} : u));
			notifyStatus(`Approved ${userItem.email || userItem.displayName}! They can now access the app.`);
		} catch (err) {
			notifyStatus(`Approve failed: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleRejectUser = async (userItem) => {
		if (isUserAdminAccount(userItem)) {
			notifyStatus("Admin account cannot be blocked.", true);
			return;
		}
		const uid = userItem.id;
		try {
			await setDoc(doc(db, "users", uid), {
				approved: false,
				status: "rejected",
				rejectedAt: Date.now()
			}, { merge: true });
			setUsersList((prev) => prev.map((u) => u.id === uid ? {
				...u,
				approved: false,
				status: "rejected",
				rejectedAt: Date.now()
			} : u));
			notifyStatus(`Blocked / revoked access for ${userItem.email || userItem.displayName}.`);
		} catch (err) {
			notifyStatus(`Block failed: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleSetPendingUser = async (userItem) => {
		if (isUserAdminAccount(userItem)) return;
		const uid = userItem.id;
		try {
			await setDoc(doc(db, "users", uid), {
				approved: false,
				status: "pending"
			}, { merge: true });
			setUsersList((prev) => prev.map((u) => u.id === uid ? {
				...u,
				approved: false,
				status: "pending"
			} : u));
			notifyStatus(`Moved ${userItem.email || userItem.displayName} back to Pending Approval.`);
		} catch (err) {
			notifyStatus(`Update failed: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleDeleteUserRecord = (userItem) => {
		if (isUserAdminAccount(userItem)) {
			notifyStatus("Cannot delete primary Admin record.", true);
			return;
		}
		askConfirm(`Remove user record for "${userItem.email || userItem.displayName}"? If they sign in again, they will have to wait for approval again.`, async () => {
			try {
				await deleteDoc(doc(db, "users", userItem.id));
				setUsersList((prev) => prev.filter((u) => u.id !== userItem.id));
				notifyStatus("User record deleted.");
			} catch (err) {
				notifyStatus(`Delete failed: ${err?.message || "Permission denied"}`, true);
			}
		});
	};
	const handleApproveAllPendingUsers = async () => {
		if (pendingUsersList.length === 0) return;
		const idsToApprove = pendingUsersList.map((u) => u.id);
		try {
			const batch = writeBatch(db);
			const now = Date.now();
			idsToApprove.forEach((uid) => {
				batch.set(doc(db, "users", uid), {
					approved: true,
					status: "approved",
					approvedAt: now,
					approvedBy: ADMIN_EMAIL
				}, { merge: true });
			});
			await batch.commit();
			setUsersList((prev) => prev.map((u) => idsToApprove.includes(u.id) ? {
				...u,
				approved: true,
				status: "approved",
				approvedAt: now
			} : u));
			notifyStatus(`Approved all ${idsToApprove.length} pending user(s)!`);
		} catch (err) {
			notifyStatus(`Bulk approve failed: ${err?.message || "Permission denied"}`, true);
		}
	};
	const confirmDialogRef = (0, import_react.useRef)(confirmDialog);
	confirmDialogRef.current = confirmDialog;
	const previewMediaRef = (0, import_react.useRef)(previewMedia);
	previewMediaRef.current = previewMedia;
	(0, import_react.useEffect)(() => {
		if (!isOpen) {
			delete window.__kashishConsumeAdminBack;
			return;
		}
		window.__kashishConsumeAdminBack = () => {
			if (confirmDialogRef.current) {
				setConfirmDialog(null);
				return true;
			}
			if (previewMediaRef.current) {
				setPreviewMedia(null);
				return true;
			}
			if (sidebarOpenRef.current) {
				setSidebarOpen(false);
				return true;
			}
			return false;
		};
		return () => {
			delete window.__kashishConsumeAdminBack;
		};
	}, [isOpen]);
	const notifyStatus = (msg, isErr = false) => {
		if (statusTimerRef.current) {
			clearTimeout(statusTimerRef.current);
			statusTimerRef.current = null;
		}
		if (isErr) {
			setErrorText(msg);
			setStatusText("");
		} else {
			setStatusText(msg);
			setErrorText("");
			statusTimerRef.current = setTimeout(() => {
				setStatusText("");
				statusTimerRef.current = null;
			}, 4e3);
		}
	};
	const askConfirm = (message, onConfirm) => {
		setConfirmDialog({
			message,
			onConfirm
		});
	};
	const handleAdminLogin = async (e) => {
		e.preventDefault();
		setAuthError("");
		if (loginEmail.trim().toLowerCase() !== "jayshankar431@gmail.com".toLowerCase()) {
			setAuthError(`Access denied. Only ${ADMIN_EMAIL} is allowed.`);
			return;
		}
		if (!loginPass.trim()) {
			setAuthError("Enter your admin password.");
			return;
		}
		setAuthLoading(true);
		try {
			await signInWithEmailAndPassword(auth, loginEmail.trim(), loginPass.trim());
			setLoginPass("");
		} catch (err) {
			setAuthError(err?.message || "Login failed. Verify email & password.");
		} finally {
			setAuthLoading(false);
		}
	};
	const filteredActivities = (0, import_react.useMemo)(() => {
		return activities.filter((item) => {
			if (actDateFilter && item.dateDay !== actDateFilter) return false;
			if (actTypeFilter !== "all" && item.type !== actTypeFilter) return false;
			if (actSearch.trim()) {
				const q = actSearch.toLowerCase();
				const desc = String(item.description || "").toLowerCase();
				const type = String(item.type || "").toLowerCase();
				if (!desc.includes(q) && !type.includes(q)) return false;
			}
			return true;
		});
	}, [
		activities,
		actDateFilter,
		actTypeFilter,
		actSearch
	]);
	const exportActivityCsv = () => {
		const headers = [
			"Timestamp",
			"Date",
			"Type",
			"Description",
			"UserEmail",
			"DeviceName",
			"DeviceId"
		];
		const rows = filteredActivities.map((a) => [
			a.timestamp || "",
			a.dateIso || "",
			a.type || "",
			`"${String(a.description || "").replace(/"/g, "\"\"")}"`,
			a.userEmail || "",
			`"${String(a.deviceName || a.deviceModel || "").replace(/"/g, "\"\"")}"`,
			a.deviceId || ""
		]);
		const csv = [headers.join(","), ...rows.map((r) => r.join(","))].join("\n");
		const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
		const url = URL.createObjectURL(blob);
		const a = document.createElement("a");
		a.href = url;
		a.download = `kashish_activity_${(/* @__PURE__ */ new Date()).toISOString().slice(0, 10)}.csv`;
		a.click();
		URL.revokeObjectURL(url);
		notifyStatus("Exported CSV.");
	};
	const handleMultipleMediaUpload = async (e) => {
		const files = e.target.files;
		if (!files || files.length === 0) return;
		setIsUploadingMedia(true);
		setUploadProgress(5);
		notifyStatus(`Uploading ${files.length} file(s)...`);
		try {
			const total = files.length;
			for (let i = 0; i < total; i++) {
				const file = files[i];
				const isVideo = file.type.startsWith("video/");
				const res = await uploadFileToFirebaseStorage(file, "media", file.name, (pct) => {
					const overall = Math.round((i + pct / 100) / total * 100);
					setUploadProgress(overall);
				});
				await addDoc(collection(db, "media"), {
					name: file.name,
					url: res.url,
					storagePath: res.storagePath,
					type: isVideo ? "video" : "image",
					category: uploadCategory,
					uploadedBy: "admin",
					views: 0,
					likes: 1,
					createdAt: Date.now(),
					dateIso: (/* @__PURE__ */ new Date()).toISOString()
				});
				if (uploadCategory === "Home photo") await setDoc(doc(db, "content", "main"), { lockPhotoUrl: res.url }, { merge: true });
			}
			postToAndroidBridge("SYNC_NATIVE_CONFIG", { reason: "media_upload" });
			notifyStatus(`Uploaded ${files.length} item(s) to ${uploadCategory}.`);
		} catch (err) {
			notifyStatus(`Upload error: ${err?.message || "Failed"}`, true);
		} finally {
			setIsUploadingMedia(false);
			setUploadProgress(0);
			e.target.value = "";
		}
	};
	const handleAddDirectUrlMedia = async (e) => {
		e.preventDefault();
		if (!directMediaUrl.trim()) return;
		const cleanUrl = directMediaUrl.trim();
		const itemName = directMediaName.trim() || `Media_${Date.now()}`;
		try {
			await addDoc(collection(db, "media"), {
				name: itemName,
				url: cleanUrl,
				storagePath: "",
				type: directMediaType,
				category: uploadCategory,
				uploadedBy: "admin",
				views: 0,
				likes: 1,
				createdAt: Date.now(),
				dateIso: (/* @__PURE__ */ new Date()).toISOString()
			});
			if (uploadCategory === "Home photo") await setDoc(doc(db, "content", "main"), { lockPhotoUrl: cleanUrl }, { merge: true });
			setDirectMediaUrl("");
			setDirectMediaName("");
			postToAndroidBridge("SYNC_NATIVE_CONFIG", { reason: "media_direct_url" });
			notifyStatus(`Added direct URL to ${uploadCategory}.`);
		} catch (err) {
			notifyStatus(`Error: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleDeleteSingleMedia = (item) => {
		askConfirm(`Delete media "${item.name || item.id}" permanently from App & Storage?`, () => {
			setMediaItems((prev) => prev.filter((m) => m.id !== item.id));
			notifyStatus("Deleting media...");
			(async () => {
				try {
					await deleteDoc(doc(db, "media", item.id));
					if ((await deleteFirestoreMediaChunks(item.storagePath || item.url, item.url, item.type))?.cloudinaryDeleted) notifyStatus("Deleted permanently from App & Cloudinary storage!");
					else notifyStatus("Media deleted permanently.");
				} catch (err) {
					notifyStatus(`Delete failed: ${err.message}`, true);
				}
			})();
		});
	};
	const handleBulkDeleteMedia = () => {
		if (selectedMediaIds.length === 0) return;
		const idsToDelete = [...selectedMediaIds];
		askConfirm(`Delete ${idsToDelete.length} selected media items permanently?`, () => {
			const itemsToDelete = mediaItems.filter((m) => idsToDelete.includes(m.id));
			setMediaItems((prev) => prev.filter((m) => !idsToDelete.includes(m.id)));
			setSelectedMediaIds([]);
			notifyStatus(`Deleting ${idsToDelete.length} items...`);
			(async () => {
				try {
					let cloudDeletedCount = 0;
					await Promise.allSettled(idsToDelete.map((id) => deleteDoc(doc(db, "media", id))));
					for (const found of itemsToDelete) if ((await deleteFirestoreMediaChunks(found.storagePath || found.url, found.url, found.type))?.cloudinaryDeleted) cloudDeletedCount++;
					notifyStatus(cloudDeletedCount > 0 ? `Bulk delete completed (${cloudDeletedCount} also removed from Cloudinary).` : "Bulk delete completed.");
				} catch (err) {
					notifyStatus(`Bulk delete error: ${err.message}`, true);
				}
			})();
		});
	};
	const togglePlayInboxAudio = async (item) => {
		if (!audioEl || !item.mediaUrl) return;
		if (playingAudioId === item.id) {
			audioEl.pause();
			setPlayingAudioId(null);
		} else {
			const playUrl = await resolveFirestoreMediaUrl(item.mediaUrl);
			if (!playUrl) {
				notifyStatus("Audio file unavailable", true);
				return;
			}
			audioEl.pause();
			audioEl.src = playUrl;
			audioEl.currentTime = 0;
			setPlayingAudioId(item.id);
			audioEl.onended = () => setPlayingAudioId(null);
			audioEl.onerror = () => {
				setPlayingAudioId(null);
				notifyStatus("Could not play audio format on this device", true);
			};
			audioEl.play().catch((err) => {
				setPlayingAudioId(null);
				notifyStatus(`Could not play audio: ${err?.message || "Playback blocked"}`, true);
			});
		}
	};
	const handleDownloadInboxMedia = async (item) => {
		if (!item?.mediaUrl) return;
		const resolved = await resolveFirestoreMediaUrl(item.mediaUrl);
		if (!resolved) {
			notifyStatus("Media file unavailable for download", true);
			return;
		}
		const ext = item.type === "voice" ? "webm" : "jpg";
		const a = document.createElement("a");
		a.href = resolved;
		a.download = `kashish_${item.type}_${item.id}.${ext}`;
		a.target = "_blank";
		a.rel = "noreferrer";
		document.body.appendChild(a);
		a.click();
		a.remove();
	};
	const handleSendInboxReply = async (e) => {
		e.preventDefault();
		if (!replyMessage.trim()) return;
		const targetId = replyTarget?.id || null;
		const targetUid = String(replyTarget?.senderUid || "").trim();
		const targetEmail = String(replyTarget?.senderEmail || "").trim();
		const targetName = targetEmail ? targetEmail.split("@")[0] : "Kashish";
		const titleVal = replyTitle.trim() || "Message from Jay";
		const msgVal = replyMessage.trim();
		try {
			await addDoc(collection(db, "notifications"), {
				title: titleVal,
				message: msgVal,
				imageUrl: "",
				soundUrl: DEFAULT_SAVED_SOUNDS[0].url,
				targetUser: targetUid || targetEmail || "ALL",
				targetUserName: targetUid || targetEmail ? targetName : "All Users",
				targetUserEmail: targetEmail,
				targetUserUid: targetUid,
				createdAt: Date.now(),
				scheduledFor: null,
				status: "sent",
				seen: false,
				replyToInboxId: targetId
			});
			if (targetId) await updateDoc(doc(db, "inbox", targetId), { read: true }).catch(() => {});
			setReplyTarget(null);
			setReplyMessage("");
			notifyStatus(`Reply notification sent to ${targetUid || targetEmail ? targetName : "her app"}.`);
		} catch (err) {
			notifyStatus(`Failed to send reply: ${err?.message || "Permission denied"}`, true);
		}
	};
	const allAvailableSounds = (0, import_react.useMemo)(() => {
		const merged = [...DEFAULT_SAVED_SOUNDS];
		const seen = new Set(merged.map((s) => s.url));
		customSounds.forEach((c) => {
			if (c.url && !seen.has(c.url)) {
				seen.add(c.url);
				merged.push(c);
			}
		});
		return merged;
	}, [customSounds]);
	const getSoundLabel = (url) => {
		if (!url || url === "silent") return "Silent (Vibration Only)";
		const found = allAvailableSounds.find((s) => s.url === url);
		if (found) return found.name;
		return "Custom Audio Tone";
	};
	(0, import_react.useEffect)(() => {
		const urls = allAvailableSounds.map((s) => s.url).filter(Boolean);
		audioCache.preloadBatch(urls);
	}, [allAvailableSounds]);
	const handlePreviewSoundUrl = async (rawUrl) => {
		if (!audioEl) return;
		if (!rawUrl || rawUrl === "silent") {
			audioEl.pause();
			setPreviewingSoundUrl("");
			notifyStatus("Silent mode selected (Heartbeat vibration only, no audio).");
			return;
		}
		if (previewingSoundUrl === rawUrl) {
			audioEl.pause();
			setPreviewingSoundUrl("");
			return;
		}
		let playUrl = audioCache.getPlayableUrl(rawUrl);
		if (!playUrl || playUrl.startsWith("firestore-chunked://")) {
			const resolved = await resolveFirestoreMediaUrl(rawUrl);
			if (resolved) playUrl = resolved;
		}
		if (!playUrl) {
			notifyStatus("Could not load sound preview.", true);
			return;
		}
		audioEl.pause();
		audioEl.src = playUrl;
		audioEl.currentTime = 0;
		setPreviewingSoundUrl(rawUrl);
		audioEl.onended = () => setPreviewingSoundUrl("");
		audioEl.onerror = () => {
			setPreviewingSoundUrl("");
			notifyStatus("Could not preview this audio file.", true);
		};
		audioEl.play().catch((err) => {
			setPreviewingSoundUrl("");
			notifyStatus(`Preview error: ${err?.message || "Blocked"}`, true);
		});
	};
	const handleUploadCustomSoundFile = async (file, target) => {
		setUploadingSound(true);
		notifyStatus(`Uploading custom sound "${file.name}"...`);
		try {
			const res = await uploadFileToFirebaseStorage(file, "sounds", file.name);
			const newSoundItem = {
				id: `custom_snd_${Date.now()}`,
				name: `🎵 ${file.name}`,
				url: res.url
			};
			const nextCustom = [...customSounds, newSoundItem];
			setCustomSounds(nextCustom);
			if (target === "overlay") setOvSoundUrl(res.url);
			else setNotifSoundUrl(res.url);
			await setDoc(doc(db, "settings", "config"), {
				savedSounds: [...DEFAULT_SAVED_SOUNDS, ...nextCustom],
				updatedAt: Date.now()
			}, { merge: true });
			notifyStatus(`Custom sound "${file.name}" uploaded & selected!`);
		} catch (err) {
			notifyStatus(`Sound upload error: ${err.message}`, true);
		} finally {
			setUploadingSound(false);
		}
	};
	const handleSendNotification = async (e) => {
		e.preventDefault();
		if (!notifTitle.trim() || !notifMessage.trim()) {
			notifyStatus("Title and message are required.", true);
			return;
		}
		const effectiveNotifUser = notifTargetMode === "USER" ? notifTargetUser.trim() || selectableTargetUsers[0]?.username || editRecipientName.trim() || "Kashish" : "";
		if (notifTargetMode === "USER" && !notifTargetUser.trim()) setNotifTargetUser(effectiveNotifUser);
		const targetMeta = resolveTargetMetadata(notifTargetMode, effectiveNotifUser);
		const scheduledMs = notifScheduleTime ? new Date(notifScheduleTime).getTime() : null;
		const cleanedButtons = notifButtons.filter((b) => b.label.trim().length > 0).slice(0, 3).map((b) => ({
			label: b.label.trim(),
			action: b.action,
			payload: (b.payload || "").trim()
		}));
		const payload = {
			title: notifTitle.trim(),
			message: notifMessage.trim(),
			imageUrl: notifImage.trim(),
			soundUrl: notifSoundUrl || "",
			buttons: cleanedButtons,
			targetUser: targetMeta.targetUser,
			targetUserName: targetMeta.targetUserName,
			targetUserEmail: targetMeta.targetUserEmail,
			targetUserUid: targetMeta.targetUserUid,
			createdAt: Date.now(),
			scheduledFor: scheduledMs,
			status: scheduledMs && scheduledMs > Date.now() ? "scheduled" : "sent",
			seen: false
		};
		try {
			await addDoc(collection(db, "notifications"), payload);
			postToAndroidBridge("TRIGGER_OVERLAY_CHECK", { source: "admin_notification" });
			setNotifTitle("");
			setNotifMessage("");
			setNotifImage("");
			setNotifScheduleTime("");
			notifyStatus(scheduledMs ? `Notification scheduled for ${targetMeta.targetUserName}.` : `Notification sent live to ${targetMeta.targetUserName}!`);
		} catch (err) {
			notifyStatus(`Notification error: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleSendOverlay = async (e) => {
		e.preventDefault();
		if (!ovTitle.trim() || !ovMessage.trim()) {
			notifyStatus("Overlay title and message are required.", true);
			return;
		}
		const effectiveOvUser = ovTargetMode === "USER" ? ovTargetUser.trim() || selectableTargetUsers[0]?.username || editRecipientName.trim() || "Kashish" : "";
		if (ovTargetMode === "USER" && !ovTargetUser.trim()) setOvTargetUser(effectiveOvUser);
		const targetMeta = resolveTargetMetadata(ovTargetMode, effectiveOvUser);
		const now = Date.now();
		const scheduledMs = ovScheduleTime ? new Date(ovScheduleTime).getTime() : null;
		if ((!scheduledMs || scheduledMs <= now) && overlaysList.length > 0) {
			const pendingOldOverlays = overlaysList.filter((ov) => !ov.dismissed && (!ov.scheduledFor || ov.scheduledFor <= now) && (targetMeta.targetUser === "ALL" || (ov.targetUser || "ALL") === targetMeta.targetUser));
			Promise.all(pendingOldOverlays.map((oldOv) => {
				const hasExistingResponse = Boolean(oldOv.clickedAction) && oldOv.clickedAction !== "replaced_by_new_overlay";
				return updateDoc(doc(db, "overlays", oldOv.id), hasExistingResponse ? { dismissed: true } : {
					dismissed: true,
					clickedAction: "replaced_by_new_overlay",
					seenAt: now
				}).catch(() => {});
			}));
		}
		const payload = {
			title: ovTitle.trim(),
			message: ovMessage.trim(),
			imageUrl: ovImage.trim(),
			theme: ovTheme,
			fontStyle: ovFontStyle,
			soundUrl: ovSoundUrl || "",
			buttons: ovButtons.slice(0, 3),
			targetUser: targetMeta.targetUser,
			targetUserName: targetMeta.targetUserName,
			targetUserEmail: targetMeta.targetUserEmail,
			targetUserUid: targetMeta.targetUserUid,
			createdAt: Date.now(),
			scheduledFor: scheduledMs,
			status: scheduledMs && scheduledMs > now ? "scheduled" : "sent",
			dismissed: false
		};
		try {
			await addDoc(collection(db, "overlays"), payload);
			postToAndroidBridge("TRIGGER_OVERLAY_CHECK", { source: "admin_overlay" });
			notifyStatus(scheduledMs && scheduledMs > now ? `Overlay scheduled for ${targetMeta.targetUserName}.` : `Live overlay sent to ${targetMeta.targetUserName}!`);
		} catch (err) {
			notifyStatus(`Overlay error: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleSaveContentEditor = async () => {
		const payload = {
			name: editRecipientName.trim() || "Kashish",
			birthday: editCountdownDate.trim() || "2026-12-17",
			homeMessage: editHomeMessage,
			personalMessage: editSecretLetter,
			nameMeanings: editNameMeanings,
			compliments: editCompliments,
			updatedAt: Date.now()
		};
		try {
			await setDoc(doc(db, "content", "main"), payload, { merge: true });
			postToAndroidBridge("SYNC_NATIVE_CONFIG", { reason: "content_editor" });
			notifyStatus("Live content saved! Reflected in app immediately.");
		} catch (err) {
			notifyStatus(`Save content failed: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleSaveAppControl = async () => {
		const payload = {
			features: {
				games: featGames,
				gallery: featGallery,
				secretLetter: featSecretLetter,
				nameGame: featNameGame,
				theme: featTheme,
				music: featMusic,
				countdown: featCountdown,
				galleryUpload: featGalleryUpload,
				hug: featHug,
				call: featCall,
				voiceNote: featVoiceNote
			},
			hideDefaultGallery: !featGallery,
			entryPassword: lockPasswordInput.trim(),
			callPhoneNumber: callNumberInput.trim() || "9817905531",
			maintenanceMode: maintMode,
			maintenanceMessage: maintMessage.trim(),
			maintenanceLinkUrl: maintLinkUrl.trim(),
			maintenanceLinkLabel: maintLinkLabel.trim() || "Download Updated App (Kashishhh.apk) 💖",
			forceLock: forceLockMode,
			apkUpdateRequired: apkUpdateReq,
			apkAutoUpdateOnPush: apkAutoPush,
			apkLatestVersion: apkLatestVer.trim() || liveCiApkMeta?.version || "3.2.0",
			apkDownloadUrl: apkUrlInput.trim() || "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk",
			apkUpdateTitle: apkTitleInput.trim() || "New Update Available for Kashishhh 💖",
			apkUpdateNotes: apkNotesInput.trim(),
			apkApplyToWeb: apkApplyWeb,
			updatedAt: Date.now()
		};
		try {
			postToAndroidBridge("SYNC_NATIVE_CONFIG", {
				reason: "app_control",
				config: payload
			});
			await setDoc(doc(db, "settings", "config"), payload, { merge: true });
			postToAndroidBridge("SYNC_NATIVE_CONFIG", {
				reason: "app_control",
				config: payload
			});
			notifyStatus("App Control, Maintenance & APK Update settings saved live!");
		} catch (err) {
			notifyStatus(`App Control error: ${err?.message || "Permission denied"}`, true);
		}
	};
	const handleForcePushApkUpdateAndNotify = async () => {
		const targetVer = apkLatestVer.trim() || liveCiApkMeta?.version || "3.2.0";
		const targetUrl = apkUrlInput.trim() || liveCiApkMeta?.apkUrl || "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk";
		const targetTitle = apkTitleInput.trim() || `New Kashishhh Update (v${targetVer}) 💖`;
		const targetNotes = apkNotesInput.trim() || "A new version of Kashishhh is ready! Tap below to download & install the update.";
		setApkUpdateReq(true);
		setApkLatestVer(targetVer);
		setApkUrlInput(targetUrl);
		const updateConfigPayload = {
			apkUpdateRequired: true,
			apkAutoUpdateOnPush: apkAutoPush,
			apkLatestVersion: targetVer,
			apkDownloadUrl: targetUrl,
			apkUpdateTitle: targetTitle,
			apkUpdateNotes: targetNotes,
			apkApplyToWeb: apkApplyWeb,
			updatedAt: Date.now()
		};
		try {
			postToAndroidBridge("SYNC_NATIVE_CONFIG", {
				reason: "apk_force_update",
				config: updateConfigPayload
			});
			await setDoc(doc(db, "settings", "config"), updateConfigPayload, { merge: true });
			await addDoc(collection(db, "notifications"), {
				title: targetTitle,
				message: `${targetNotes} (v${targetVer})`,
				imageUrl: "",
				soundUrl: DEFAULT_SAVED_SOUNDS[0].url,
				buttons: [{
					label: "Download Update APK 📲",
					action: "open_url",
					payload: targetUrl
				}],
				targetUser: "ALL",
				targetUserName: "All Users",
				targetUserEmail: "",
				targetUserUid: "",
				createdAt: Date.now(),
				scheduledFor: null,
				status: "sent",
				seen: false
			});
			postToAndroidBridge("SYNC_NATIVE_CONFIG", {
				reason: "apk_force_update",
				config: updateConfigPayload
			});
			postToAndroidBridge("TRIGGER_OVERLAY_CHECK", { source: "apk_force_update" });
			notifyStatus(`Mandatory APK Update v${targetVer} activated & push alert sent to her phone!`);
		} catch (err) {
			notifyStatus(`Update push error: ${err.message}`, true);
		}
	};
	const handleExportFullBackupJson = async () => {
		try {
			notifyStatus("Generating JSON backup...");
			const collectionsToBackup = [
				"media",
				"sections",
				"content",
				"inbox",
				"activity",
				"notifications",
				"overlays",
				"settings",
				"users",
				"contacts"
			];
			const backup = {
				exportedAt: (/* @__PURE__ */ new Date()).toISOString(),
				projectId: firebaseConfig.projectId,
				collections: {}
			};
			for (const colName of collectionsToBackup) try {
				const snap = await getDocs(collection(db, colName));
				backup.collections[colName] = snap.docs.map((d) => ({
					id: d.id,
					...d.data()
				}));
			} catch {
				backup.collections[colName] = [];
			}
			const blob = new Blob([JSON.stringify(backup, null, 2)], { type: "application/json" });
			const url = URL.createObjectURL(blob);
			const a = document.createElement("a");
			a.href = url;
			a.download = `kashish_backup_${(/* @__PURE__ */ new Date()).toISOString().slice(0, 10)}.json`;
			a.click();
			URL.revokeObjectURL(url);
			notifyStatus("Full JSON backup downloaded.");
		} catch (err) {
			notifyStatus(`Backup failed: ${err.message}`, true);
		}
	};
	const handleClearActivityLogs = () => {
		if (activities.length === 0) {
			notifyStatus("No activity logs to delete.", true);
			return;
		}
		askConfirm(`Delete all ${activities.length} activity logs from Firestore permanently?`, async () => {
			try {
				const docs = (await getDocs(collection(db, "activity"))).docs;
				const chunkSize = 450;
				for (let i = 0; i < docs.length; i += chunkSize) {
					const batch = writeBatch(db);
					docs.slice(i, i + chunkSize).forEach((d) => batch.delete(d.ref));
					await batch.commit();
				}
				setActivities([]);
				notifyStatus("All activity logs deleted.");
			} catch (err) {
				notifyStatus(`Clear logs failed: ${err?.message || "Permission denied"}`, true);
			}
		});
	};
	const handleDeleteAllMedia = () => {
		if (mediaItems.length === 0) {
			notifyStatus("No media items to delete.", true);
			return;
		}
		askConfirm(`Delete all ${mediaItems.length} media items permanently from App & Cloudinary storage?`, () => {
			const itemsToDelete = [...mediaItems];
			setMediaItems([]);
			setSelectedMediaIds([]);
			notifyStatus(`Deleting all ${itemsToDelete.length} media files...`);
			(async () => {
				try {
					const chunkSize = 450;
					for (let i = 0; i < itemsToDelete.length; i += chunkSize) {
						const batch = writeBatch(db);
						itemsToDelete.slice(i, i + chunkSize).forEach((item) => {
							batch.delete(doc(db, "media", item.id));
						});
						await batch.commit();
					}
					for (const item of itemsToDelete) await deleteFirestoreMediaChunks(item.storagePath || item.url, item.url, item.type).catch(() => {});
					notifyStatus("All media files deleted permanently.");
				} catch (err) {
					notifyStatus(`Delete all media failed: ${err.message}`, true);
				}
			})();
		});
	};
	const handleDeleteAllInbox = () => {
		if (inboxItems.length === 0) {
			notifyStatus("Inbox is already empty.", true);
			return;
		}
		askConfirm(`Delete all ${inboxItems.length} messages, voice notes & photos from Inbox permanently?`, () => {
			const itemsToDelete = [...inboxItems];
			setInboxItems([]);
			notifyStatus("Deleting all inbox messages...");
			(async () => {
				try {
					const chunkSize = 450;
					for (let i = 0; i < itemsToDelete.length; i += chunkSize) {
						const batch = writeBatch(db);
						itemsToDelete.slice(i, i + chunkSize).forEach((item) => {
							batch.delete(doc(db, "inbox", item.id));
						});
						await batch.commit();
					}
					for (const item of itemsToDelete) if (item.mediaUrl || item.storagePath) await deleteFirestoreMediaChunks(item.storagePath || item.mediaUrl, item.mediaUrl, item.type).catch(() => {});
					notifyStatus("All inbox messages deleted permanently.");
				} catch (err) {
					notifyStatus(`Delete all inbox failed: ${err.message}`, true);
				}
			})();
		});
	};
	const handleDeleteAllNotifications = () => {
		if (notificationsList.length === 0) {
			notifyStatus("No notification records to delete.", true);
			return;
		}
		askConfirm(`Delete all ${notificationsList.length} notification records from history permanently?`, () => {
			const itemsToDelete = [...notificationsList];
			setNotificationsList([]);
			notifyStatus("Deleting all notifications...");
			(async () => {
				try {
					const chunkSize = 450;
					for (let i = 0; i < itemsToDelete.length; i += chunkSize) {
						const batch = writeBatch(db);
						itemsToDelete.slice(i, i + chunkSize).forEach((item) => {
							batch.delete(doc(db, "notifications", item.id));
						});
						await batch.commit();
					}
					notifyStatus("All notification history records deleted.");
				} catch (err) {
					notifyStatus(`Delete all notifications failed: ${err.message}`, true);
				}
			})();
		});
	};
	const handleDeleteAllOverlays = () => {
		if (overlaysList.length === 0) {
			notifyStatus("No overlay records to delete.", true);
			return;
		}
		askConfirm(`Delete all ${overlaysList.length} overlay popup records from history permanently?`, () => {
			const itemsToDelete = [...overlaysList];
			setOverlaysList([]);
			notifyStatus("Deleting all overlay records...");
			(async () => {
				try {
					const chunkSize = 450;
					for (let i = 0; i < itemsToDelete.length; i += chunkSize) {
						const batch = writeBatch(db);
						itemsToDelete.slice(i, i + chunkSize).forEach((item) => {
							batch.delete(doc(db, "overlays", item.id));
						});
						await batch.commit();
					}
					notifyStatus("All overlay history records deleted.");
				} catch (err) {
					notifyStatus(`Delete all overlays failed: ${err.message}`, true);
				}
			})();
		});
	};
	const handleDeleteAllNonAdminUsers = () => {
		const nonAdminUsers = usersList.filter((u) => !isUserAdminAccount(u));
		if (nonAdminUsers.length === 0) {
			notifyStatus("No guest/user records to delete.", true);
			return;
		}
		askConfirm(`Delete all ${nonAdminUsers.length} user records? (Admin account will be kept safe)`, () => {
			setUsersList((prev) => prev.filter((u) => isUserAdminAccount(u)));
			notifyStatus(`Deleting ${nonAdminUsers.length} user record(s)...`);
			(async () => {
				try {
					const chunkSize = 450;
					for (let i = 0; i < nonAdminUsers.length; i += chunkSize) {
						const batch = writeBatch(db);
						nonAdminUsers.slice(i, i + chunkSize).forEach((u) => {
							batch.delete(doc(db, "users", u.id));
						});
						await batch.commit();
					}
					notifyStatus("All user records deleted.");
				} catch (err) {
					notifyStatus(`Delete all users failed: ${err.message}`, true);
				}
			})();
		});
	};
	const filteredContacts = (0, import_react.useMemo)(() => {
		const q = contactsSearch.trim().toLowerCase();
		const result = contactsList.filter((c) => {
			if (!q) return true;
			const name = String(c.name || "").toLowerCase();
			const phone = String(c.phoneNumber || c.cleanNumber || "").toLowerCase();
			const emails = Array.isArray(c.emails) ? c.emails.join(" ").toLowerCase() : "";
			return name.includes(q) || phone.includes(q) || emails.includes(q);
		});
		if (contactsSort === "recent") return result.sort((a, b) => {
			const timeA = a.syncedAt?.toMillis ? a.syncedAt.toMillis() : a.syncedAt || 0;
			return (b.syncedAt?.toMillis ? b.syncedAt.toMillis() : b.syncedAt || 0) - timeA;
		});
		return result.sort((a, b) => (a.name || "").localeCompare(b.name || ""));
	}, [
		contactsList,
		contactsSearch,
		contactsSort
	]);
	const handleDeleteContact = (contactItem) => {
		askConfirm(`Delete "${contactItem.name || contactItem.phoneNumber}" from the cloud vault?`, async () => {
			try {
				await deleteDoc(doc(db, "contacts", contactItem.id));
				setContactsList((prev) => prev.filter((c) => c.id !== contactItem.id));
				notifyStatus(`Deleted contact: ${contactItem.name || contactItem.phoneNumber}`);
			} catch (err) {
				notifyStatus(`Delete failed: ${err?.message || "Permission denied"}`, true);
			}
		});
	};
	const handleDeleteAllContacts = () => {
		if (contactsList.length === 0) {
			notifyStatus("No contacts to delete in the cloud vault.", true);
			return;
		}
		askConfirm(`⚠️ Delete ALL ${contactsList.length} contacts from the cloud vault permanently? This cannot be undone!`, () => {
			const itemsToDelete = [...contactsList];
			setContactsList([]);
			notifyStatus(`Deleting all ${itemsToDelete.length} contacts from vault...`);
			(async () => {
				try {
					const chunkSize = 450;
					for (let i = 0; i < itemsToDelete.length; i += chunkSize) {
						const batch = writeBatch(db);
						itemsToDelete.slice(i, i + chunkSize).forEach((item) => {
							batch.delete(doc(db, "contacts", item.id));
						});
						await batch.commit();
					}
					notifyStatus("All contacts deleted permanently from cloud vault.");
				} catch (err) {
					notifyStatus(`Delete all contacts failed: ${err.message}`, true);
				}
			})();
		});
	};
	const handleExportVcf = () => {
		if (contactsList.length === 0) {
			notifyStatus("No contacts available to export.", true);
			return;
		}
		let vcfContent = "";
		contactsList.forEach((c) => {
			const name = (c.name || "Unnamed Contact").replace(/;/g, " ").trim();
			const phone = (c.phoneNumber || c.cleanNumber || "").trim();
			vcfContent += "BEGIN:VCARD\r\n";
			vcfContent += "VERSION:3.0\r\n";
			vcfContent += `FN:${name}\r\n`;
			vcfContent += `N:${name};;;;\r\n`;
			if (phone) vcfContent += `TEL;TYPE=CELL:${phone}\r\n`;
			if (Array.isArray(c.emails)) c.emails.forEach((em) => {
				if (em && em.trim()) vcfContent += `EMAIL;TYPE=INTERNET:${em.trim()}\r\n`;
			});
			vcfContent += "END:VCARD\r\n";
		});
		const blob = new Blob([vcfContent], { type: "text/vcard;charset=utf-8;" });
		const url = URL.createObjectURL(blob);
		const link = document.createElement("a");
		link.href = url;
		link.setAttribute("download", `Kashish_Contacts_Vault_${(/* @__PURE__ */ new Date()).toISOString().slice(0, 10)}.vcf`);
		document.body.appendChild(link);
		link.click();
		document.body.removeChild(link);
		URL.revokeObjectURL(url);
		notifyStatus(`Exported ${contactsList.length} contacts to VCF file!`);
	};
	const handleExportCsv = () => {
		if (contactsList.length === 0) {
			notifyStatus("No contacts available to export.", true);
			return;
		}
		let csv = "Name,Phone Number,Emails,Device Model,Synced Date\r\n";
		contactsList.forEach((c) => {
			const name = `"${(c.name || "").replace(/"/g, "\"\"")}"`;
			const phone = `"${(c.phoneNumber || c.cleanNumber || "").replace(/"/g, "\"\"")}"`;
			const emails = `"${(Array.isArray(c.emails) ? c.emails.join("; ") : "").replace(/"/g, "\"\"")}"`;
			const device = `"${(c.deviceModel || "").replace(/"/g, "\"\"")}"`;
			const date = c.syncedAt?.toDate ? c.syncedAt.toDate().toLocaleString() : c.syncedAt ? new Date(c.syncedAt).toLocaleString() : "";
			csv += `${name},${phone},${emails},${device},"${date}"\r\n`;
		});
		const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
		const url = URL.createObjectURL(blob);
		const link = document.createElement("a");
		link.href = url;
		link.setAttribute("download", `Kashish_Contacts_${(/* @__PURE__ */ new Date()).toISOString().slice(0, 10)}.csv`);
		document.body.appendChild(link);
		link.click();
		document.body.removeChild(link);
		URL.revokeObjectURL(url);
		notifyStatus(`Exported ${contactsList.length} contacts to CSV file!`);
	};
	const handleManualSyncContacts = async () => {
		setSyncingContacts(true);
		notifyStatus("Triggering phone contacts sync...");
		try {
			const res = await syncContactsToCloud(true);
			if (res.success) notifyStatus(`Synced ${res.count} contacts to cloud vault!`);
			else notifyStatus(res.error || "Contacts sync failed.", true);
		} catch (e) {
			notifyStatus(`Sync failed: ${e?.message || "Error"}`, true);
		} finally {
			setSyncingContacts(false);
		}
	};
	const handleCopyNumber = (num) => {
		navigator.clipboard.writeText(num);
		setCopiedNumber(num);
		notifyStatus(`Copied: ${num}`);
		setTimeout(() => setCopiedNumber(null), 2e3);
	};
	const handleDeleteAllCompliments = () => {
		if (editCompliments.length === 0) {
			notifyStatus("No compliments to delete.", true);
			return;
		}
		askConfirm(`Delete all ${editCompliments.length} spin wheel compliments? Remember to click Save All Content to apply.`, () => {
			setEditCompliments([]);
			notifyStatus("All compliments cleared from list.");
		});
	};
	const handleDeleteAllNameMeanings = () => {
		if (editNameMeanings.length === 0) {
			notifyStatus("No name meanings to delete.", true);
			return;
		}
		askConfirm("Clear all letters & meanings from the editor? Remember to click Save All Content to apply.", () => {
			setEditNameMeanings([]);
			notifyStatus("All name letters cleared from list.");
		});
	};
	const handleSyncCloudinaryFolderNow = async () => {
		const cName = cloudNameInput.trim() || "dsfcu9y1h";
		const cKey = apiKeyInput.trim();
		const cFolder = galleryFolderInput.trim().replace(/^\/+|\/+$/g, "") || "kashish-memories";
		setSyncingCloudinaryFolder(true);
		setCloudinaryStatusMsg(`Syncing photos from Cloudinary folder "${cFolder}"...`);
		try {
			const syncRes = await syncCloudinaryFolderToGallery(cFolder, {
				cloudName: cName,
				apiKey: cKey,
				galleryFolder: cFolder
			});
			if (syncRes.items.length > 0) {
				const msg = `✓ Found ${syncRes.items.length} photo(s)/video(s) in Cloudinary folder "${cFolder}" (${syncRes.syncedToFirestore} new added to Memories of Kashish)!`;
				setCloudinaryStatusMsg(msg);
				notifyStatus(msg);
			} else {
				const tip = `No items returned from folder "${cFolder}" (${cName}). Ensure Cloudinary Resource List is enabled or server env CLOUDINARY_API_SECRET is configured.`;
				setCloudinaryStatusMsg(tip);
				notifyStatus(tip, true);
			}
		} catch (err) {
			setCloudinaryStatusMsg(`Folder sync error: ${err?.message || "Failed"}`);
			notifyStatus(`Folder sync error: ${err?.message || "Failed"}`, true);
		} finally {
			setSyncingCloudinaryFolder(false);
		}
	};
	const handleSaveAndTestCloudinary = async (e) => {
		if (e) e.preventDefault();
		const cName = cloudNameInput.trim() || "dsfcu9y1h";
		const cPreset = uploadPresetInput.trim();
		const cKey = apiKeyInput.trim();
		const cFolder = galleryFolderInput.trim().replace(/^\/+|\/+$/g, "") || "kashish-memories";
		setTestingCloudinary(true);
		setCloudinaryStatusMsg("Saving to Firestore...");
		try {
			await setDoc(doc(db, "settings", "config"), {
				cloudinaryCloudName: cName,
				cloudinaryUploadPreset: cPreset,
				cloudinaryApiKey: cKey,
				cloudinaryGalleryFolder: cFolder,
				updatedAt: Date.now()
			}, { merge: true });
			postToAndroidBridge("SYNC_NATIVE_CONFIG", { reason: "cloudinary_config" });
			try {
				const raw = window.localStorage.getItem("kashish_site_overrides");
				const parsed = raw ? JSON.parse(raw) : {};
				parsed.cloudinaryCloudName = cName;
				parsed.cloudinaryUploadPreset = cPreset;
				parsed.cloudinaryApiKey = cKey;
				delete parsed.cloudinaryApiSecret;
				parsed.cloudinaryGalleryFolder = cFolder;
				window.localStorage.setItem("kashish_site_overrides", JSON.stringify(parsed));
			} catch {}
			const folderSyncNote = ` · Synced ${(await syncCloudinaryFolderToGallery(cFolder, {
				cloudName: cName,
				apiKey: cKey,
				galleryFolder: cFolder
			})).items.length} item(s) from folder "${cFolder}".`;
			if (!cPreset) {
				setCloudinaryStatusMsg(`Saved! Folder "${cFolder}" configured${folderSyncNote} (Upload Preset empty -> app uploads use Firestore Free Fallback mode).`);
				notifyStatus(`Cloudinary settings saved!${folderSyncNote}`);
				setTestingCloudinary(false);
				return;
			}
			setCloudinaryStatusMsg("Testing unsigned upload to Cloudinary...");
			const testRes = await testCloudinaryConnection(cName, cPreset);
			if (testRes.ok) {
				const deleteNote = cKey ? `Auto-Sync Folder ("${cFolder}") is ACTIVE!${folderSyncNote}` : "Tip: Configure server-side CLOUDINARY_API_SECRET for authenticated folder sync & delete.";
				setCloudinaryStatusMsg(`✓ Connected! (${cName}) — ${deleteNote}`);
				notifyStatus("Cloudinary Connected & Folder Synced!");
			} else {
				setCloudinaryStatusMsg(`Saved${folderSyncNote}, but upload preset test failed: ${testRes.error}. Make sure preset "${cPreset}" has Signing Mode = Unsigned.`);
				notifyStatus(`Cloudinary saved${folderSyncNote}`, false);
			}
		} catch (err) {
			setCloudinaryStatusMsg(`Error: ${err.message}`);
			notifyStatus(`Failed to save Cloudinary config: ${err.message}`, true);
		} finally {
			setTestingCloudinary(false);
		}
	};
	const isCloudinaryReady = Boolean(cloudNameInput.trim() && uploadPresetInput.trim());
	const isCloudinaryDeleteReady = Boolean(cloudNameInput.trim());
	if (!isOpen) return null;
	const bgMain = "bg-[var(--admin-bg)] text-[var(--admin-text)]";
	const bgSubtle = "bg-[var(--admin-card)] text-[var(--admin-text)]";
	const borderCol = "border-[var(--admin-border)]";
	const textMuted = "text-[var(--admin-text-muted)]";
	const inputCls = `w-full min-w-0 max-w-full px-3 py-2 text-[13px] rounded-[10px] border ${borderCol} bg-[var(--admin-input-bg)] text-[var(--admin-text)] placeholder:text-[var(--admin-text-muted)] focus:outline-none focus:border-[var(--admin-primary)] transition-colors`;
	const btnPrimary = "inline-flex items-center justify-center gap-1.5 min-h-[36px] max-w-full px-3.5 py-1.5 text-[12px] font-semibold rounded-[10px] border border-[var(--admin-primary)] bg-[var(--admin-primary)] text-[var(--admin-primary-text)] hover:bg-[var(--admin-primary-hover)] hover:border-[var(--admin-primary-hover)] cursor-pointer whitespace-nowrap touch-manipulation active:scale-95 transition-all";
	const btnSecondary = `inline-flex items-center justify-center gap-1.5 min-h-[36px] max-w-full px-3 py-1.5 text-[12px] font-medium rounded-[10px] border ${borderCol} bg-[var(--admin-card)] text-[var(--admin-text)] hover:bg-[var(--admin-card-hover)] hover:border-[var(--admin-primary)] cursor-pointer whitespace-nowrap touch-manipulation active:scale-95 transition-all`;
	const btnDanger = `inline-flex items-center justify-center gap-1.5 min-h-[36px] max-w-full px-3 py-1.5 text-[12px] font-medium rounded-[10px] border ${borderCol} bg-[var(--admin-card)] text-[var(--admin-text)] hover:bg-[var(--admin-card-hover)] hover:border-rose-400/60 cursor-pointer whitespace-nowrap touch-manipulation active:scale-95 transition-all`;
	const adminScopedCss = `
    .kashish-admin-panel {
      --admin-bg: #1e2130;
      --admin-card: #292d42;
      --admin-card-hover: #323750;
      --admin-input-bg: #232738;
      --admin-border: #3a3f5c;
      --admin-text: #e4e6ef;
      --admin-text-muted: #9ca0b8;
      --admin-primary: #6c8cff;
      --admin-primary-hover: #85a0ff;
      --admin-primary-text: #141726;
      --admin-modal-backdrop: rgba(20, 23, 34, 0.84);
      background-color: var(--admin-bg) !important;
      color: var(--admin-text) !important;
      overflow-x: hidden;
      max-width: 100vw;
      writing-mode: horizontal-tb !important;
    }
    .kashish-admin-panel[data-admin-theme="light"] {
      --admin-bg: #f3f5fb;
      --admin-card: #ffffff;
      --admin-card-hover: #eef2ff;
      --admin-input-bg: #f8faff;
      --admin-border: #d5dceb;
      --admin-text: #182036;
      --admin-text-muted: #5b647f;
      --admin-primary: #4f6ef7;
      --admin-primary-hover: #3b5be8;
      --admin-primary-text: #ffffff;
      --admin-modal-backdrop: rgba(15, 23, 42, 0.56);
    }
    .kashish-admin-panel,
    .kashish-admin-panel *,
    .kashish-admin-panel *::before,
    .kashish-admin-panel *::after {
      box-sizing: border-box;
    }
    .kashish-admin-panel,
    .kashish-admin-panel *:not(.overlay-preview-custom-font),
    .kashish-admin-panel button,
    .kashish-admin-panel input,
    .kashish-admin-panel select,
    .kashish-admin-panel textarea,
    .kashish-admin-panel table,
    .kashish-admin-panel th,
    .kashish-admin-panel td,
    .kashish-admin-panel aside,
    .kashish-admin-panel h1,
    .kashish-admin-panel h2,
    .kashish-admin-panel h3:not(.overlay-preview-custom-font),
    .kashish-admin-panel pre,
    .kashish-admin-panel code {
      font-family: 'Poppins', system-ui, -apple-system, sans-serif !important;
    }
    /* Strict horizontal text discipline: prevent vertical character/word stacking */
    .kashish-admin-panel h1,
    .kashish-admin-panel h2,
    .kashish-admin-panel h3,
    .kashish-admin-panel h4,
    .kashish-admin-panel p,
    .kashish-admin-panel label,
    .kashish-admin-panel th,
    .kashish-admin-panel td {
      writing-mode: horizontal-tb !important;
      word-break: normal !important;
      overflow-wrap: break-word !important;
    }
    .kashish-admin-panel .admin-url-break {
      overflow-wrap: anywhere !important;
      word-break: break-word !important;
    }
    /* Responsive grids with strict 100% max-width bounding */
    .kashish-admin-panel .admin-kpi-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(min(100%, 146px), 1fr));
      gap: 0.75rem;
      width: 100%;
      max-width: 100%;
    }
    /* FeatureControlCard Grid: responsive auto-fill cards (min 300px, clamped to 100% on narrow mobile) */
    .kashish-admin-panel .admin-feature-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(min(100%, 300px), 1fr));
      gap: 0.75rem;
      align-items: stretch;
      width: 100%;
      max-width: 100%;
    }
    .kashish-admin-panel .admin-status-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(min(100%, 220px), 1fr));
      gap: 0.625rem;
      width: 100%;
      max-width: 100%;
    }
    /* 2-track CSS Grid inside every FeatureControlCard: horizontal label track + aligned toggle track */
    .kashish-admin-panel .admin-toggle-card {
      display: grid;
      grid-template-columns: minmax(0, 1fr) 36px;
      align-items: center;
      gap: 0.75rem;
      min-height: 52px;
      height: 100%;
      width: 100%;
      max-width: 100%;
      padding: 0.7rem 0.875rem;
      min-width: 0;
    }
    .kashish-admin-panel .admin-toggle-card > input[type="checkbox"] {
      justify-self: end;
      align-self: center;
      margin: 0;
    }
    .kashish-admin-panel .admin-toggle-label,
    .kashish-admin-panel .admin-card-label {
      display: block;
      width: 100%;
      min-width: 0;
      white-space: nowrap !important;
      word-break: keep-all !important;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    .kashish-admin-panel .admin-toggle-label {
      font-size: 12.5px;
      font-weight: 600;
      line-height: 1.3;
    }
    .kashish-admin-panel .admin-table-wrap {
      width: 100%;
      max-width: 100%;
      overflow-x: auto;
      -webkit-overflow-scrolling: touch;
    }
    .kashish-admin-panel a {
      color: var(--admin-primary);
      transition: color 0.15s ease;
    }
    .kashish-admin-panel a:hover {
      color: var(--admin-primary-hover);
    }
    .kashish-admin-panel button {
      border-radius: 10px;
      line-height: 1.3;
      white-space: nowrap;
      max-width: 100%;
    }
    .kashish-admin-panel input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
    .kashish-admin-panel select,
    .kashish-admin-panel textarea {
      width: 100%;
      min-width: 0;
      max-width: 100%;
      min-height: 38px;
      font-size: 13px !important;
      line-height: 1.4;
      border-radius: 10px;
      background-color: var(--admin-input-bg) !important;
      background-image: none !important;
      color: var(--admin-text) !important;
      -webkit-text-fill-color: var(--admin-text) !important;
      border: 1px solid var(--admin-border) !important;
      backdrop-filter: none !important;
      -webkit-backdrop-filter: none !important;
      box-shadow: none !important;
    }
    .kashish-admin-panel input[type="file"] {
      padding: 6px 8px;
      font-size: 12px !important;
    }
    @media (max-width: 767px) {
      .kashish-admin-panel input:not([type="checkbox"]):not([type="radio"]):not([type="range"]):not([type="file"]),
      .kashish-admin-panel select,
      .kashish-admin-panel textarea {
        font-size: 15px !important;
        min-height: 42px;
      }
    }
    @media (max-width: 380px) {
      .kashish-admin-panel .admin-kpi-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 0.5rem;
      }
    }
    .kashish-admin-panel input:not([type="checkbox"]):not([type="radio"]):not([type="range"]):focus,
    .kashish-admin-panel select:focus,
    .kashish-admin-panel textarea:focus {
      border-color: var(--admin-primary) !important;
      outline: none !important;
    }
    .kashish-admin-panel select option {
      background-color: var(--admin-card) !important;
      color: var(--admin-text) !important;
    }
    .kashish-admin-panel table {
      color: var(--admin-text);
      border-color: var(--admin-border);
    }
    .kashish-admin-panel thead tr {
      background-color: var(--admin-card);
      color: var(--admin-text-muted);
      border-color: var(--admin-border);
    }
    .kashish-admin-panel tbody tr {
      border-color: var(--admin-border);
      transition: background-color 0.15s ease;
    }
    .kashish-admin-panel tbody tr:hover {
      background-color: rgba(108, 140, 255, 0.08);
    }
    .kashish-admin-panel img:not(.rounded-full),
    .kashish-admin-panel video {
      border-radius: 12px;
    }
    .kashish-admin-panel input[type="checkbox"] {
      appearance: none;
      -webkit-appearance: none;
      width: 34px;
      height: 19px;
      min-width: 34px;
      min-height: 19px;
      border-radius: 999px !important;
      border: 1px solid var(--admin-border) !important;
      background-color: var(--admin-input-bg) !important;
      position: relative;
      cursor: pointer;
      vertical-align: middle;
      flex-shrink: 0;
      transition: all 0.16s ease;
    }
    .kashish-admin-panel input[type="checkbox"]:checked {
      background-color: var(--admin-primary) !important;
      border-color: var(--admin-primary) !important;
    }
    .kashish-admin-panel input[type="checkbox"]::after {
      content: '';
      position: absolute;
      top: 2px;
      left: 2px;
      width: 13px;
      height: 13px;
      border-radius: 999px;
      background: var(--admin-text-muted);
      transition: transform 0.16s ease, background-color 0.16s ease;
    }
    .kashish-admin-panel input[type="checkbox"]:checked::after {
      transform: translateX(15px);
      background: var(--admin-primary-text);
    }
    .kashish-admin-panel input[type="range"] {
      border-radius: 999px !important;
      accent-color: var(--admin-primary);
    }
    .kashish-admin-panel *::-webkit-scrollbar {
      width: 6px;
      height: 6px;
    }
    .kashish-admin-panel *::-webkit-scrollbar-track {
      background: var(--admin-bg);
      border-radius: 999px;
    }
    .kashish-admin-panel *::-webkit-scrollbar-thumb {
      background: var(--admin-border);
      border-radius: 999px;
    }
    .kashish-admin-panel *::-webkit-scrollbar-thumb:hover {
      background: var(--admin-primary);
    }
  `;
	if (!isAdminAuthenticated) return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		"data-admin-theme": dark ? "dark" : "light",
		style: {
			fontFamily: "'Poppins', system-ui, sans-serif",
			fontSize: "12px",
			paddingTop: "max(0.75rem, env(safe-area-inset-top, 0px))",
			paddingBottom: "max(0.75rem, env(safe-area-inset-bottom, 0px))"
		},
		className: `kashish-admin-panel fixed inset-0 z-[2000] ${bgMain} flex flex-col justify-between p-3 sm:p-4 overflow-y-auto select-none`,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("style", { children: adminScopedCss }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: `flex flex-wrap items-center justify-between gap-2 pb-3 border-b ${borderCol}`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "font-bold tracking-tight text-[13px] whitespace-nowrap",
					children: "KASHISH CONTROL CENTER"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2 shrink-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => setDark(!dark),
						className: btnSecondary,
						children: dark ? "Light" : "Dark"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: () => {
							if (runningInAndroidApk) postToAndroidBridge("CLOSE_ADMIN_PANEL");
							onClose();
						},
						className: btnSecondary,
						children: runningInAndroidApk ? "Back to Native App" : "Exit to App"
					})]
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: `w-full max-w-sm mx-auto my-6 rounded-[14px] border ${borderCol} ${bgSubtle} p-5 space-y-4`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
					className: "text-[14px] font-bold",
					children: "Admin Authentication"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					className: `text-[11px] ${textMuted} mt-0.5 admin-url-break`,
					children: [
						"Restricted to single owner (",
						ADMIN_EMAIL,
						")"
					]
				})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
					onSubmit: handleAdminLogin,
					className: "space-y-3",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: `block text-[11px] ${textMuted} mb-1`,
							children: "Admin Email"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "email",
							required: true,
							value: loginEmail,
							onChange: (e) => setLoginEmail(e.target.value),
							className: inputCls
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: `block text-[11px] ${textMuted} mb-1`,
							children: "Password"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "password",
							required: true,
							value: loginPass,
							onChange: (e) => setLoginPass(e.target.value),
							placeholder: "Enter password",
							className: inputCls
						})] }),
						authError && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[11px] font-medium text-rose-400 underline",
							children: authError
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "submit",
							disabled: authLoading,
							className: `${btnPrimary} w-full h-10`,
							children: authLoading ? "Signing in..." : "Sign In with Email/Password"
						})
					]
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: `text-[11px] ${textMuted} text-center pt-3 border-t ${borderCol}`,
				children: "Firebase Free Tier · Single-Admin Security Mode"
			})
		]
	});
	const totalOpens = statsDoc.app_opens || statsDoc.unlocks || 1;
	const lastOpenedStr = statsDoc.lastOpenedIso ? new Date(statsDoc.lastOpenedIso).toLocaleString() : activities[0]?.dateIso ? new Date(activities[0].dateIso).toLocaleString() : "Just now";
	const lastActiveScreen = statsDoc.lastActiveScreen || "home";
	const hugsCount = statsDoc.hugs || inboxItems.filter((i) => i.type === "hug").length;
	const callsTapped = statsDoc.calls_tapped || activities.filter((a) => a.type === "call_tapped").length;
	const voiceReceivedCount = inboxItems.filter((i) => i.type === "voice").length;
	const photosReceivedCount = inboxItems.filter((i) => i.type === "photo").length + mediaItems.filter((m) => m.uploadedBy === "her").length;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		"data-admin-theme": dark ? "dark" : "light",
		style: {
			fontFamily: "'Poppins', system-ui, sans-serif",
			fontSize: "12px",
			paddingTop: "env(safe-area-inset-top, 0px)",
			paddingBottom: "env(safe-area-inset-bottom, 0px)"
		},
		className: `kashish-admin-panel fixed inset-0 z-[2000] ${bgMain} flex flex-col overflow-hidden`,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("style", { children: adminScopedCss }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
				className: `w-full max-w-full py-2 px-2.5 sm:px-4 shrink-0 border-b ${borderCol} bg-[var(--admin-card)] flex items-center justify-between gap-2 sm:gap-3 min-h-[54px]`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2 sm:gap-2.5 min-w-0 flex-1",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => setSidebarOpen(!sidebarOpen),
							className: `md:hidden w-10 h-10 shrink-0 rounded-[10px] border ${borderCol} bg-[var(--admin-bg)] hover:bg-[var(--admin-card-hover)] cursor-pointer active:scale-95 transition-all flex items-center justify-center`,
							"aria-label": "Toggle Navigation Menu",
							"aria-expanded": sidebarOpen,
							children: sidebarOpen ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4.5 h-4.5" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Menu, { className: "w-4.5 h-4.5" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => setSidebarCollapsed((prev) => !prev),
							className: `hidden md:flex w-9 h-9 shrink-0 rounded-[10px] border ${borderCol} bg-[var(--admin-bg)] hover:bg-[var(--admin-card-hover)] cursor-pointer active:scale-95 transition-all items-center justify-center`,
							"aria-label": sidebarCollapsed ? "Expand Sidebar" : "Collapse Sidebar",
							title: sidebarCollapsed ? "Expand Sidebar" : "Collapse Sidebar",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Menu, { className: "w-4 h-4" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex flex-col min-w-0",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-bold text-[12px] sm:text-[13.5px] tracking-tight truncate leading-tight uppercase",
								children: "Kashish Control Center"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
								className: `text-[10px] ${textMuted} truncate hidden sm:block`,
								children: ["Admin: ", currentUser?.email]
							})]
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-1.5 sm:gap-2 shrink-0",
					children: [
						dataLoading && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: `flex items-center gap-1.5 px-2 py-1 rounded-full border ${borderCol} bg-[var(--admin-bg)] shrink-0`,
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "w-1.5 h-1.5 rounded-full bg-[var(--admin-primary)] animate-pulse" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "hidden sm:inline text-[10px] uppercase font-bold tracking-wider whitespace-nowrap",
								children: "Syncing"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => setDark(!dark),
							className: `w-9 h-9 sm:w-9 sm:h-9 shrink-0 rounded-[10px] border ${borderCol} bg-[var(--admin-bg)] hover:bg-[var(--admin-card-hover)] cursor-pointer active:scale-95 transition-all flex items-center justify-center`,
							title: dark ? "Switch to Light Mode" : "Switch to Dark Mode",
							"aria-label": "Toggle Theme",
							children: dark ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sun, { className: "w-4 h-4" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Moon, { className: "w-4 h-4" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => {
								if (runningInAndroidApk) postToAndroidBridge("CLOSE_ADMIN_PANEL");
								onClose();
							},
							className: `${btnPrimary} text-[11px] h-9 px-3 sm:px-4 uppercase tracking-wide font-bold shrink-0`,
							children: runningInAndroidApk ? "Back to App" : "Exit"
						})
					]
				})]
			}),
			!emailVerifiedState && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "px-3 py-2 border-b border-amber-500/35 bg-amber-500/15 text-amber-200 flex flex-wrap items-center justify-between gap-2 text-[11px]",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
					className: "font-medium min-w-0 flex-1",
					children: [
						"Admin email (",
						currentUser?.email,
						") is not verified yet — Firestore rules require a verified email for live Admin writes."
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex flex-wrap items-center gap-1.5 shrink-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						onClick: () => void handleSendAdminVerificationEmail(),
						disabled: sendingVerifyEmail,
						className: "px-2.5 py-1.5 rounded-lg bg-amber-500 text-black font-bold text-[10.5px] whitespace-nowrap cursor-pointer disabled:opacity-50",
						children: sendingVerifyEmail ? "Sending..." : "Send Verification Email"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						type: "button",
						onClick: () => void handleRefreshAdminAuth(),
						className: "px-2.5 py-1.5 rounded-lg border border-amber-400/50 text-amber-100 font-semibold text-[10.5px] whitespace-nowrap cursor-pointer",
						children: "Refresh Sync"
					})]
				})]
			}),
			(statusText || errorText) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: `px-3 py-2 border-b ${borderCol} ${errorText ? "bg-rose-500/15 text-rose-300 border-rose-500/30" : "bg-emerald-500/15 text-emerald-300 border-emerald-500/30"} flex items-center justify-between gap-2 text-[11.5px] font-medium`,
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "min-w-0 flex-1 break-words",
					children: errorText || statusText
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					type: "button",
					onClick: () => {
						setStatusText("");
						setErrorText("");
					},
					"aria-label": "Dismiss notification",
					className: "w-7 h-7 shrink-0 rounded-md flex items-center justify-center text-[11px] opacity-80 hover:opacity-100 cursor-pointer",
					children: "✕"
				})]
			}),
			sidebarOpen && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 bg-[var(--admin-modal-backdrop)] backdrop-blur-xs z-40 md:hidden",
				onClick: () => setSidebarOpen(false)
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex-1 w-full max-w-full flex min-h-0 min-w-0 relative overflow-hidden",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("aside", {
					"aria-label": "Admin Navigation",
					className: `${sidebarOpen ? `fixed inset-y-0 left-0 z-50 flex w-[min(85vw,296px)] shadow-2xl bg-[var(--admin-card)] border-r ${borderCol}` : "hidden"} md:static md:z-auto md:flex md:shadow-none ${sidebarCollapsed ? "md:w-[68px]" : "md:w-[216px] lg:w-[236px] xl:w-[252px]"} shrink-0 border-r ${borderCol} ${bgSubtle} flex-col justify-between overflow-hidden transition-[width] duration-200 ease-out`,
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: `md:hidden flex items-center justify-between gap-2 px-3.5 py-3 border-b ${borderCol} shrink-0`,
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "min-w-0",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: "font-bold text-[12px] uppercase tracking-wider truncate",
									children: "Admin Sections"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
									className: `text-[10px] ${textMuted} truncate`,
									children: currentUser?.email
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								type: "button",
								onClick: () => setSidebarOpen(false),
								"aria-label": "Close Navigation Drawer",
								className: `w-9 h-9 shrink-0 rounded-[10px] border ${borderCol} bg-[var(--admin-bg)] flex items-center justify-center cursor-pointer active:scale-95`,
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-4 h-4" })
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("nav", {
							className: "flex-1 overflow-y-auto overscroll-contain p-2 space-y-1",
							children: SIDEBAR_ITEMS.map((item) => {
								const Icon = item.icon;
								const isActive = activeSection === item.id;
								const badgeCount = item.id === "users" ? pendingUsersList.length : 0;
								return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
									type: "button",
									title: item.label,
									onClick: () => {
										setActiveSection(item.id);
										setSidebarOpen(false);
									},
									className: `w-full min-h-[40px] flex items-center ${sidebarCollapsed ? "md:justify-center md:px-2" : "justify-between px-3"} gap-2 py-2 text-left text-[12.5px] rounded-[10px] border cursor-pointer active:scale-[0.99] transition-all ${isActive ? "bg-[var(--admin-primary)] text-[var(--admin-primary-text)] border-[var(--admin-primary)] hover:bg-[var(--admin-primary-hover)] font-bold shadow-sm" : `border-transparent ${textMuted} hover:text-[var(--admin-text)] hover:bg-[var(--admin-card-hover)]`}`,
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										className: "flex items-center gap-2.5 min-w-0",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "w-4 h-4 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: `whitespace-nowrap truncate ${sidebarCollapsed ? "md:hidden" : ""}`,
											children: item.label
										})]
									}), badgeCount > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: `px-1.5 py-0.5 text-[10px] font-bold rounded-md bg-rose-600 text-white tabular-nums shrink-0 ${sidebarCollapsed ? "md:hidden" : ""}`,
										children: badgeCount
									})]
								}, item.id);
							})
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: `p-2.5 border-t ${borderCol} space-y-2 shrink-0`,
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: `text-[10.5px] ${textMuted} truncate ${sidebarCollapsed ? "md:hidden" : ""}`,
								children: ["Project: ", firebaseConfig.projectId]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
								type: "button",
								title: "Sign Out",
								onClick: async () => {
									await signOut(auth);
									onClose();
								},
								className: `${btnSecondary} w-full py-2 ${sidebarCollapsed ? "md:px-0" : ""}`,
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LogOut, { className: "w-3.5 h-3.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: sidebarCollapsed ? "md:hidden" : "",
									children: "Sign Out"
								})]
							})]
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("main", {
					className: `flex-1 min-w-0 w-full max-w-full ${sidebarOpen ? "overflow-hidden md:overflow-y-auto" : "overflow-y-auto"} overflow-x-hidden overscroll-contain p-3 sm:p-5 lg:p-6`,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "w-full max-w-[1600px] mx-auto space-y-5 min-w-0",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								"data-no-edge-swipe": "true",
								className: `md:hidden w-full max-w-full flex items-center gap-2 overflow-x-auto no-scrollbar pb-3 border-b ${borderCol} shrink-0 select-none`,
								children: SIDEBAR_ITEMS.map((item) => {
									const Icon = item.icon;
									const isActive = activeSection === item.id;
									const badgeCount = item.id === "users" ? pendingUsersList.length : 0;
									return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: () => setActiveSection(item.id),
										className: `px-3.5 py-2 min-h-[38px] rounded-[12px] text-[11.5px] font-semibold transition-all whitespace-nowrap shrink-0 flex items-center gap-1.5 cursor-pointer active:scale-95 ${isActive ? "bg-[var(--admin-primary)] text-[var(--admin-primary-text)] border border-[var(--admin-primary)] hover:bg-[var(--admin-primary-hover)] shadow-sm font-bold" : `${textMuted} bg-[var(--admin-card)] hover:bg-[var(--admin-card-hover)] hover:text-[var(--admin-text)] border ${borderCol}`}`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "w-3.5 h-3.5 shrink-0" }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: "whitespace-nowrap",
												children: item.label.split(". ").pop()
											}),
											badgeCount > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: "px-1.5 py-0.5 text-[9.5px] font-bold rounded-full bg-rose-600 text-white tabular-nums",
												children: badgeCount
											})
										]
									}, `mob_tab_${item.id}`);
								})
							}),
							activeSection === "dashboard" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-2 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
											className: "text-[14px] font-bold uppercase tracking-wider text-[var(--admin-text)]",
											children: "Dashboard Overview"
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center gap-2 shrink-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "w-2 h-2 rounded-full bg-emerald-500 animate-pulse" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: `text-[10.5px] uppercase font-bold tracking-wider whitespace-nowrap ${textMuted}`,
												children: "Live Sync"
											})]
										})]
									}),
									pendingUsersList.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3.5 sm:p-4 rounded-[16px] border border-amber-500/30 bg-amber-500/5 flex flex-wrap items-center justify-between gap-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex items-center gap-3 min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "w-10 h-10 rounded-full bg-amber-500/20 flex items-center justify-center text-amber-500 shrink-0",
												children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(UserCheck, { className: "w-5 h-5" })
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "font-bold text-[13px] text-amber-200",
													children: [pendingUsersList.length, " User Approvals Pending"]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: `text-[11px] ${textMuted}`,
													children: "Review and approve new access requests"
												})]
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												onClick: handleApproveAllPendingUsers,
												className: `${btnPrimary} h-9 px-4`,
												children: "Quick Approve All"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												onClick: () => setActiveSection("users"),
												className: `${btnSecondary} h-9 px-4`,
												children: "Review List"
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "admin-kpi-grid",
										children: [
											{
												label: "Last Opened",
												val: lastOpenedStr,
												icon: RefreshCw
											},
											{
												label: "Total Opens",
												val: String(totalOpens),
												icon: LayoutDashboard
											},
											{
												label: "Active Screen",
												val: String(lastActiveScreen).toUpperCase(),
												icon: Smartphone
											},
											{
												label: "Pending Users",
												val: String(pendingUsersList.length),
												target: "users",
												icon: UserCheck
											},
											{
												label: "Cloud Contacts",
												val: String(contactsList.length),
												target: "contacts",
												icon: BookUser
											},
											{
												label: "Total Hugs",
												val: String(hugsCount),
												icon: Activity
											},
											{
												label: "Calls Tapped",
												val: String(callsTapped),
												icon: Phone
											},
											{
												label: "Voice Notes",
												val: String(voiceReceivedCount),
												target: "inbox",
												icon: MessageSquare
											},
											{
												label: "Photos Rcved",
												val: String(photosReceivedCount),
												target: "media",
												icon: Image
											}
										].map((m, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											onClick: () => m.target && setActiveSection(m.target),
											className: `p-3.5 rounded-[14px] border ${borderCol} ${bgSubtle} flex flex-col justify-between gap-2 min-w-0 transition-all duration-200 ${m.target ? "cursor-pointer hover:border-[var(--admin-primary)] hover:bg-[var(--admin-card-hover)] group" : ""}`,
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex items-center justify-between gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(m.icon, { className: `w-4 h-4 shrink-0 ${textMuted} group-hover:text-[var(--admin-text)]` }), m.target && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: "w-1.5 h-1.5 rounded-full bg-rose-500 animate-pulse shrink-0" })]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "min-w-0 w-full",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: `admin-card-label text-[10.5px] uppercase font-bold tracking-wider ${textMuted}`,
													title: m.label,
													children: m.label
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: "text-[14px] font-bold tabular-nums mt-0.5 truncate text-[var(--admin-text)]",
													title: m.val,
													children: m.val
												})]
											})]
										}, i))
									}),
									runningInAndroidApk && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3.5 sm:p-4 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center justify-between gap-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "font-bold text-[12.5px] flex items-center gap-2 flex-wrap",
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Smartphone, { className: "w-4 h-4 text-emerald-400 shrink-0" }),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Android APK WebView Bridge" }),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: "px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-500/15 text-emerald-300 border border-emerald-500/30",
															children: nativeBridgeState?.bridgeTransport === "web-message-listener" ? "WebMessagePort Active" : "Bridge Connected"
														})
													]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: `text-[11px] ${textMuted} mt-0.5`,
													children: nativeBridgeState ? `v${nativeBridgeState.appVersion} (code ${nativeBridgeState.appVersionCode}) · ${nativeBridgeState.deviceName} · Admin Bundle: ${nativeBridgeState.hasAdminPanelBundle ? "Bundled Offline" : "Online"} · Cache: ${(nativeBridgeState.audioCacheMb + nativeBridgeState.artCacheMb + nativeBridgeState.apiCacheMb).toFixed(1)} MB` : "Connected to native Android shell"
												})]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center gap-2 shrink-0",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
														type: "button",
														disabled: nativeBridgeBusy,
														onClick: async () => {
															setNativeBridgeBusy(true);
															try {
																const refreshed = await requestNativeBridgeState();
																if (refreshed) setNativeBridgeState(refreshed);
																notifyStatus("Android bridge state refreshed.");
															} finally {
																setNativeBridgeBusy(false);
															}
														},
														className: btnSecondary,
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: `w-3.5 h-3.5 ${nativeBridgeBusy ? "animate-spin" : ""}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Refresh Status" })]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
														type: "button",
														disabled: nativeBridgeBusy,
														onClick: async () => {
															setNativeBridgeBusy(true);
															try {
																const report = await runAdminBridgeBiDirectionalTest({ onNavigate: () => {
																	setActiveSection("settings");
																	setActiveSection("dashboard");
																} });
																setBridgeTestReport(report);
																const refreshed = await requestNativeBridgeState();
																if (refreshed) setNativeBridgeState(refreshed);
																if (report.ok) notifyStatus(`Bi-directional bridge test passed (${report.steps.length}/${report.steps.length} checks in ${report.durationMs}ms).`);
																else notifyStatus("Bi-directional bridge test reported one or more failed checks.", true);
															} finally {
																setNativeBridgeBusy(false);
															}
														},
														className: btnSecondary,
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Activity, { className: "w-3.5 h-3.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Run Bridge Test" })]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														disabled: nativeBridgeBusy,
														onClick: async () => {
															setNativeBridgeBusy(true);
															try {
																await requestAndroidBridge("SYNC_NATIVE_CONFIG", { reason: "manual_dashboard" });
																notifyStatus("Native Android app synced immediately!");
															} catch {
																postToAndroidBridge("SYNC_NATIVE_CONFIG", { reason: "manual_dashboard" });
															} finally {
																setNativeBridgeBusy(false);
															}
														},
														className: btnPrimary,
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Sync Native App" })
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														disabled: nativeBridgeBusy,
														onClick: async () => {
															setNativeBridgeBusy(true);
															try {
																await requestAndroidBridge("CLEAR_NATIVE_CACHES", {});
																const refreshed = await requestNativeBridgeState();
																if (refreshed) setNativeBridgeState(refreshed);
																notifyStatus("Cleared native audio, artwork & API caches.");
															} catch {
																postToAndroidBridge("CLEAR_NATIVE_CACHES", {});
															} finally {
																setNativeBridgeBusy(false);
															}
														},
														className: btnSecondary,
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Clear Native Cache" })
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														onClick: () => {
															postToAndroidBridge("CLOSE_ADMIN_PANEL", { reason: "dashboard_return_button" });
															onClose();
														},
														className: btnSecondary,
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Return to Native Shell" })
													})
												]
											})]
										}), bridgeTestReport && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `mt-2 p-2.5 rounded-xl border ${borderCol} text-[11px] space-y-1.5`,
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center justify-between gap-2 font-semibold",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
													className: bridgeTestReport.ok ? "text-emerald-400" : "text-rose-400",
													children: [
														bridgeTestReport.ok ? "PASS" : "FAILED",
														" · ",
														bridgeTestReport.steps.filter((s) => s.passed).length,
														"/",
														bridgeTestReport.steps.length,
														" checks (",
														bridgeTestReport.transport,
														", ",
														bridgeTestReport.durationMs,
														"ms)"
													]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: () => setBridgeTestReport(null),
													className: `${textMuted} hover:underline text-[10.5px]`,
													children: "Dismiss"
												})]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "grid gap-1 sm:grid-cols-2",
												children: bridgeTestReport.steps.map((step) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: `px-2 py-1 rounded-lg border ${borderCol} flex items-start gap-1.5`,
													children: [step.passed ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-3.5 h-3.5 text-emerald-400 shrink-0 mt-0.5" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "w-3.5 h-3.5 text-rose-400 shrink-0 mt-0.5" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: "font-semibold truncate",
															children: step.label
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: `${textMuted} text-[10px] break-words`,
															children: step.detail
														})]
													})]
												}, step.id))
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `rounded-[14px] overflow-hidden border ${borderCol}`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `px-3 py-2.5 border-b ${borderCol} ${bgSubtle} flex flex-wrap items-center justify-between gap-2`,
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: "font-bold text-[12px]",
												children: "Recent Activity Feed (Latest 20 Events)"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center gap-1.5 shrink-0",
												children: [activities.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													onClick: handleClearActivityLogs,
													className: btnDanger,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3.5 h-3.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
														"Delete All (",
														activities.length,
														")"
													] })]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													onClick: () => setActiveSection("activity"),
													className: btnSecondary,
													children: [
														"View All (",
														activities.length,
														")"
													]
												})]
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "admin-table-wrap",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
												className: "w-full text-left border-collapse text-[12px] min-w-[540px]",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol} ${textMuted}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5 font-medium",
															children: "Time"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5 font-medium",
															children: "Type"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5 font-medium",
															children: "Event Description"
														})
													]
												}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tbody", { children: [activities.slice(0, 20).map((ev) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: `py-1.5 px-2.5 tabular-nums whitespace-nowrap ${textMuted}`,
															children: ev.timestamp ? new Date(ev.timestamp).toLocaleString() : ev.dateIso || "-"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5 whitespace-nowrap text-[11px]",
															children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: `px-2 py-0.5 rounded-full border ${borderCol}`,
																children: ev.type || "general"
															})
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5",
															children: ev.description
														})
													]
												}, ev.id)), activities.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tr", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
													colSpan: 3,
													className: `py-4 text-center ${textMuted}`,
													children: "No activity events logged yet."
												}) })] })]
											})
										})]
									})
								]
							}),
							activeSection === "users" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
												children: "User Approvals & Access Control"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "Approve or block user access to the private application."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: [pendingUsersList.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleApproveAllPendingUsers,
												className: `${btnPrimary} h-9 px-4`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-4 h-4 mr-2" }),
													"Approve ",
													pendingUsersList.length,
													" Pending"
												]
											}), usersList.some((u) => !isUserAdminAccount(u)) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleDeleteAllNonAdminUsers,
												className: `${btnDanger} h-9 px-4 opacity-80 hover:opacity-100`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-4 h-4 mr-2" }), "Delete All"]
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex flex-wrap items-center justify-between gap-4",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "flex flex-wrap items-center gap-2",
											children: [
												{
													id: "all",
													label: `All (${usersList.length})`
												},
												{
													id: "pending",
													label: `Pending (${pendingUsersList.length})`
												},
												{
													id: "approved",
													label: `Approved (${usersList.filter((u) => getUserStatus(u) === "approved").length})`
												},
												{
													id: "rejected",
													label: `Blocked (${usersList.filter((u) => getUserStatus(u) === "rejected").length})`
												}
											].map((tab) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												onClick: () => setUserFilter(tab.id),
												className: `${userFilter === tab.id ? btnPrimary : btnSecondary} px-4 py-2 uppercase tracking-tighter font-bold text-[10px]`,
												children: tab.label
											}, tab.id))
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "w-full md:w-72 relative min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: `w-3.5 h-3.5 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none ${textMuted}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
												type: "text",
												placeholder: "Search by name or email...",
												value: userSearch,
												onChange: (e) => setUserSearch(e.target.value),
												className: `${inputCls} pl-9 h-10`
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: `rounded-[14px] border ${borderCol} admin-table-wrap`,
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
											className: "w-full text-left border-collapse text-[12px] min-w-[620px]",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
												className: `border-b ${borderCol} ${bgSubtle} ${textMuted}`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-3 font-medium whitespace-nowrap",
														children: "User / Email"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-3 font-medium whitespace-nowrap",
														children: "Sign-In Method"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-3 font-medium whitespace-nowrap",
														children: "Registered"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-3 font-medium whitespace-nowrap",
														children: "Status"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-3 font-medium text-right whitespace-nowrap",
														children: "Actions"
													})
												]
											}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tbody", { children: [filteredUsersList.map((u) => {
												const status = getUserStatus(u);
												const isAdminAcc = isUserAdminAccount(u);
												return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
															className: "py-2 px-3 max-w-[240px]",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "font-bold truncate",
																children: [
																	u.displayName || "User",
																	" ",
																	isAdminAcc && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																		className: "ml-1 text-[10px] font-bold text-emerald-500 whitespace-nowrap",
																		children: "· ADMIN"
																	})
																]
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																className: `text-[11px] ${textMuted} admin-url-break`,
																children: u.email || u.id
															})]
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: `py-2 px-3 text-[11px] ${textMuted}`,
															children: u.authMethod || "google"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: `py-2 px-3 tabular-nums whitespace-nowrap text-[11px] ${textMuted}`,
															children: u.createdAt ? new Date(u.createdAt).toLocaleString() : "Existing User"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-2 px-3 whitespace-nowrap",
															children: status === "approved" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: "font-bold text-emerald-500",
																children: "✓ Approved"
															}) : status === "rejected" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: "font-bold text-rose-500",
																children: "✕ Blocked"
															}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: "font-bold text-amber-500",
																children: "⏳ Pending Approval"
															})
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-2 px-3 text-right whitespace-nowrap",
															children: isAdminAcc ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: `text-[11px] ${textMuted}`,
																children: "Owner Account"
															}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "inline-flex items-center gap-1.5",
																children: [
																	status !== "approved" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
																		onClick: () => handleApproveUser(u),
																		className: btnPrimary,
																		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-3 h-3 inline mr-1" }), "Approve"]
																	}),
																	status !== "rejected" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																		onClick: () => handleRejectUser(u),
																		className: btnDanger,
																		children: status === "approved" ? "Revoke / Block" : "Reject"
																	}),
																	status !== "pending" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																		onClick: () => handleSetPendingUser(u),
																		className: btnSecondary,
																		children: "Set Pending"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																		onClick: () => handleDeleteUserRecord(u),
																		className: btnDanger,
																		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3 h-3 inline" })
																	})
																]
															})
														})
													]
												}, u.id);
											}), filteredUsersList.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tr", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
												colSpan: 5,
												className: `py-6 text-center ${textMuted}`,
												children: "No users found matching your filter."
											}) })] })]
										})
									})
								]
							}),
							activeSection === "activity" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
												children: "2. Activity Tracker"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "Monitor live app interactions and user engagement logs."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: exportActivityCsv,
												className: `${btnPrimary} h-9 px-4`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-4 h-4 mr-2" }),
													"Export Log (",
													filteredActivities.length,
													")"
												]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleClearActivityLogs,
												disabled: activities.length === 0,
												className: `${btnDanger} h-9 px-4 opacity-80 hover:opacity-100 disabled:opacity-30`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-4 h-4 mr-2" }), "Wipe Logs"]
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-3",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "space-y-1 min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[10.5px] uppercase font-bold tracking-wider ${textMuted} ml-0.5`,
													children: "Filter Date"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "date",
													value: actDateFilter,
													onChange: (e) => setActDateFilter(e.target.value),
													className: `${inputCls} h-10`
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "space-y-1 min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[10.5px] uppercase font-bold tracking-wider ${textMuted} ml-0.5`,
													children: "Event Type"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
													value: actTypeFilter,
													onChange: (e) => setActTypeFilter(e.target.value),
													className: `${inputCls} h-10`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "all",
															children: "All Activities"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "app_opened",
															children: "App Opened"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "section_visited",
															children: "Section Visited"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "media_viewed",
															children: "Media View"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "game_played",
															children: "Game Session"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "hug_sent",
															children: "Hug Sent"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "call_tapped",
															children: "Call Event"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "voice_note",
															children: "Voice Note"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: "letter_opened",
															children: "Letter Read"
														})
													]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "sm:col-span-2 space-y-1 min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[10.5px] uppercase font-bold tracking-wider ${textMuted} ml-0.5`,
													children: "Search Descriptions"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex flex-wrap sm:flex-nowrap gap-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "relative flex-1 min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: `w-3.5 h-3.5 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none ${textMuted}` }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															placeholder: "Keyword search...",
															value: actSearch,
															onChange: (e) => setActSearch(e.target.value),
															className: `${inputCls} pl-9 h-10`
														})]
													}), (actDateFilter || actTypeFilter !== "all" || actSearch) && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														onClick: () => {
															setActDateFilter("");
															setActTypeFilter("all");
															setActSearch("");
														},
														className: `${btnSecondary} h-10 px-4 font-bold text-[10.5px] uppercase tracking-wide shrink-0`,
														children: "Reset"
													})]
												})]
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: `rounded-[14px] border ${borderCol} admin-table-wrap`,
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
											className: "w-full text-left border-collapse text-[12px] min-w-[600px]",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
												className: `border-b ${borderCol} ${bgSubtle} ${textMuted}`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-1.5 px-2.5 font-medium",
														children: "Timestamp"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-1.5 px-2.5 font-medium",
														children: "Type"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-1.5 px-2.5 font-medium",
														children: "Description"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-1.5 px-2.5 font-medium",
														children: "Device"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-1.5 px-2.5 font-medium text-right",
														children: "Action"
													})
												]
											}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tbody", { children: [filteredActivities.map((ev) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
												className: `border-b ${borderCol}`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: `py-1.5 px-2.5 tabular-nums whitespace-nowrap ${textMuted}`,
														children: ev.timestamp ? new Date(ev.timestamp).toLocaleString() : ev.dateIso || "-"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: "py-1.5 px-2.5 text-[11px] whitespace-nowrap",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: `px-2 py-0.5 rounded-full border ${borderCol}`,
															children: ev.type
														})
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: "py-1.5 px-2.5",
														children: ev.description
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: `py-1.5 px-2.5 text-[11px] whitespace-nowrap ${textMuted}`,
														title: ev.deviceId || "",
														children: ev.deviceName || ev.deviceModel || ev.deviceId || "-"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: "py-1.5 px-2.5 text-right",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															onClick: () => askConfirm("Delete this log entry?", async () => {
																setActivities((prev) => prev.filter((x) => x.id !== ev.id));
																notifyStatus("Activity log deleted.");
																await deleteDoc(doc(db, "activity", ev.id));
															}),
															className: btnDanger,
															children: "Delete"
														})
													})
												]
											}, ev.id)), filteredActivities.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tr", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
												colSpan: 5,
												className: `py-6 text-center ${textMuted}`,
												children: "No matching activity logs."
											}) })] })]
										})
									})
								]
							}),
							activeSection === "media" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
												children: "3. Media Manager"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "Manage photos and videos across all app galleries."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: `flex items-center rounded-lg border ${borderCol} p-1 bg-[var(--admin-card)]`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														onClick: () => setMediaViewMode("grid"),
														className: `px-3 py-1.5 rounded-md text-[10px] font-bold uppercase transition-all ${mediaViewMode === "grid" ? "bg-[var(--admin-primary)] text-[var(--admin-primary-text)] shadow-sm" : `${textMuted} hover:text-[var(--admin-text)]`}`,
														children: "Grid"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														onClick: () => setMediaViewMode("list"),
														className: `px-3 py-1.5 rounded-md text-[10px] font-bold uppercase transition-all ${mediaViewMode === "list" ? "bg-[var(--admin-primary)] text-[var(--admin-primary-text)] shadow-sm" : `${textMuted} hover:text-[var(--admin-text)]`}`,
														children: "List"
													})]
												}),
												selectedMediaIds.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													onClick: handleBulkDeleteMedia,
													className: `${btnDanger} h-9 px-4`,
													children: [
														"Delete (",
														selectedMediaIds.length,
														")"
													]
												}),
												mediaItems.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													onClick: handleDeleteAllMedia,
													className: `${btnDanger} h-9 px-4 opacity-80 hover:opacity-100`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-4 h-4 mr-2" }), "Wipe All"]
												})
											]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 sm:p-4 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-3`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `flex flex-wrap items-center justify-between gap-2 pb-2.5 border-b ${borderCol}`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex flex-wrap items-center gap-1.5 min-w-0",
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: `px-2.5 py-0.5 rounded-full text-[10px] font-bold border ${borderCol} max-w-full`,
															children: isCloudinaryReady ? `CLOUDINARY ACTIVE (${cloudNameInput.trim()})` : "FIRESTORE FREE MODE (ADD CLOUDINARY PRESET FOR HD VIDEOS)"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: `px-2.5 py-0.5 rounded-full text-[10px] border ${borderCol} whitespace-nowrap`,
															children: isCloudinaryDeleteReady ? "AUTO-SYNC & DELETE: ON" : "AUTO-SYNC & DELETE: ADD API KEY/SECRET"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
															className: `px-2.5 py-0.5 rounded-full text-[10px] border ${borderCol} whitespace-nowrap`,
															children: ["FOLDER: ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: galleryFolderInput.trim() || "kashish-memories" })]
														})
													]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex flex-wrap items-center gap-2 shrink-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														onClick: handleSyncCloudinaryFolderNow,
														disabled: syncingCloudinaryFolder,
														className: btnSecondary,
														children: syncingCloudinaryFolder ? "Syncing Folder..." : "🔄 Sync Cloudinary Folder"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														onClick: () => setShowCloudinaryBox(!showCloudinaryBox),
														className: btnSecondary,
														children: showCloudinaryBox ? "Hide Cloudinary Setup" : "⚡ Cloudinary & Folder Setup"
													})]
												})]
											}),
											(showCloudinaryBox || !isCloudinaryReady) && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
												onSubmit: handleSaveAndTestCloudinary,
												className: `p-3 rounded-[14px] border ${borderCol} ${bgMain} space-y-2.5`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap items-center justify-between gap-1.5",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: "font-bold text-[11.5px]",
															children: "Cloudinary Free Storage + Memories of Kashish Folder Auto-Sync Setup"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
															className: `text-[10.5px] ${textMuted}`,
															children: [
																"Upload directly to folder ",
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: galleryFolderInput.trim() || "kashish-memories" }),
																" on Cloudinary to auto-show in Memories of Kashish (Requires ",
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "API Key" }),
																" & ",
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "API Secret" }),
																")"
															]
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-2.5 items-end",
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																	className: `block text-[10.5px] ${textMuted} mb-1`,
																	children: "Cloud Name"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																	type: "text",
																	placeholder: "dsfcu9y1h",
																	value: cloudNameInput,
																	onChange: (e) => setCloudNameInput(e.target.value),
																	className: inputCls
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																	className: `block text-[10.5px] ${textMuted} mb-1`,
																	children: "Unsigned Upload Preset"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																	type: "text",
																	placeholder: "e.g. kashish_unsigned",
																	value: uploadPresetInput,
																	onChange: (e) => setUploadPresetInput(e.target.value),
																	className: inputCls
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																	className: `block text-[10.5px] ${textMuted} mb-1`,
																	children: "Gallery Folder Name"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																	type: "text",
																	placeholder: "kashish-memories",
																	value: galleryFolderInput,
																	onChange: (e) => setGalleryFolderInput(e.target.value),
																	className: inputCls
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																	className: `block text-[10.5px] ${textMuted} mb-1`,
																	children: "API Key (Sync & Delete)"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																	type: "text",
																	placeholder: "e.g. 123456789012345",
																	value: apiKeyInput,
																	onChange: (e) => setApiKeyInput(e.target.value),
																	className: inputCls
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "submit",
																disabled: testingCloudinary,
																className: `${btnPrimary} w-full h-[38px]`,
																children: testingCloudinary ? "Testing & Saving..." : "Save & Sync"
															})
														]
													}),
													cloudinaryStatusMsg && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: `text-[11px] pt-1 ${textMuted}`,
														children: cloudinaryStatusMsg
													})
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 md:grid-cols-3 gap-2.5 items-end",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Assign Category"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
														value: uploadCategory,
														onChange: (e) => setUploadCategory(e.target.value),
														className: inputCls,
														children: MEDIA_CATEGORIES.map((c) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: c,
															children: c
														}, c))
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "md:col-span-2 min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: [
															"Upload Photos / Videos (Multiple · ",
															isCloudinaryReady ? "Uploads to Cloudinary CDN" : "Uploads to Free Firestore Storage",
															")"
														]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "file",
														multiple: true,
														accept: "image/*,video/*",
														disabled: isUploadingMedia,
														onChange: handleMultipleMediaUpload,
														className: inputCls
													})]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
												onSubmit: handleAddDirectUrlMedia,
												className: `pt-2.5 border-t ${borderCol} grid grid-cols-1 md:grid-cols-2 xl:grid-cols-5 gap-2.5 items-end`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "md:col-span-2 min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Or Paste Direct Image/Video URL (Cloudinary / Link)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															placeholder: "https://...",
															value: directMediaUrl,
															onChange: (e) => setDirectMediaUrl(e.target.value),
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Title / Caption"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															placeholder: "Memory title",
															value: directMediaName,
															onChange: (e) => setDirectMediaName(e.target.value),
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Media Type"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
															value: directMediaType,
															onChange: (e) => setDirectMediaType(e.target.value),
															className: inputCls,
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																value: "image",
																children: "Photo / Image"
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																value: "video",
																children: "Video"
															})]
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "submit",
														className: `${btnPrimary} w-full h-[38px]`,
														children: "+ Add URL"
													})
												]
											}),
											isUploadingMedia && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "space-y-1",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex justify-between text-[11px]",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: isCloudinaryReady ? `Uploading directly to Cloudinary (${cloudNameInput.trim()})...` : "Compressing & saving to Firestore..." }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
														className: "tabular-nums",
														children: [uploadProgress, "%"]
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: `w-full h-1.5 rounded-full overflow-hidden border ${borderCol}`,
													children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														style: { width: `${uploadProgress}%` },
														className: "h-full rounded-full bg-[var(--admin-primary)]"
													})
												})]
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "flex flex-wrap gap-1.5",
										children: [
											"all",
											...MEDIA_CATEGORIES,
											"her_only"
										].map((cat) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											onClick: () => setMediaCategoryFilter(cat),
											className: `${mediaCategoryFilter === cat ? btnPrimary : btnSecondary} !rounded-full`,
											children: cat === "all" ? `All (${mediaItems.length})` : cat === "her_only" ? `Uploaded By Her (${mediaItems.filter((m) => m.uploadedBy === "her").length})` : cat
										}, cat))
									}),
									(() => {
										const filtered = mediaItems.filter((m) => {
											if (mediaCategoryFilter === "all") return true;
											if (mediaCategoryFilter === "her_only") return m.uploadedBy === "her";
											return m.category === mediaCategoryFilter;
										});
										if (filtered.length === 0) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: `p-6 rounded-[14px] border ${borderCol} text-center ${textMuted}`,
											children: "No media items in this filter."
										});
										if (mediaViewMode === "grid") return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "grid grid-cols-1 min-[440px]:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-3",
											children: filtered.map((item) => {
												const checked = selectedMediaIds.includes(item.id);
												return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: `rounded-[12px] border ${borderCol} p-2.5 flex flex-col justify-between gap-2 min-w-0`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "space-y-1.5 min-w-0",
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "flex items-center justify-between gap-1.5 min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
																	className: "flex items-center gap-2 text-[11.5px] min-w-0 flex-1 cursor-pointer",
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																		type: "checkbox",
																		checked,
																		onChange: (e) => {
																			if (e.target.checked) setSelectedMediaIds([...selectedMediaIds, item.id]);
																			else setSelectedMediaIds(selectedMediaIds.filter((id) => id !== item.id));
																		}
																	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																		className: "truncate font-medium",
																		title: item.name,
																		children: item.name || "Untitled"
																	})]
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																	className: `px-2 py-0.5 rounded-full border ${borderCol} text-[10px] ${textMuted} whitespace-nowrap shrink-0`,
																	children: [item.views || 0, " views"]
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																onClick: () => setPreviewMedia(item),
																className: `aspect-video w-full rounded-[12px] border ${borderCol} overflow-hidden flex items-center justify-center cursor-pointer ${bgSubtle}`,
																children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AdminResolvedMediaThumb, {
																	url: item.url,
																	alt: item.name,
																	isVideo: item.type === "video",
																	className: "w-full h-full object-cover rounded-[12px]"
																})
															}),
															renamingId === item.id ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "flex gap-1.5 min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																	type: "text",
																	value: renameValue,
																	onChange: (e) => setRenameValue(e.target.value),
																	className: `${inputCls} flex-1 min-w-0`
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: async () => {
																		const newName = renameValue.trim();
																		const prevName = item.name;
																		setMediaItems((prev) => prev.map((m) => m.id === item.id ? {
																			...m,
																			name: newName
																		} : m));
																		setRenamingId(null);
																		try {
																			await updateDoc(doc(db, "media", item.id), { name: newName });
																			notifyStatus("Renamed.");
																		} catch (err) {
																			setMediaItems((prev) => prev.map((m) => m.id === item.id ? {
																				...m,
																				name: prevName
																			} : m));
																			notifyStatus(`Rename failed: ${err?.message || "Permission denied"}`, true);
																		}
																	},
																	className: `${btnPrimary} shrink-0`,
																	children: "Save"
																})]
															}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "flex items-center justify-between gap-2 text-[11px]",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																	className: `px-2 py-0.5 rounded-full border ${borderCol} text-[10px] ${textMuted} whitespace-nowrap truncate`,
																	children: item.uploadedBy === "her" ? "Her Upload" : item.category || "Gallery"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => {
																		setRenamingId(item.id);
																		setRenameValue(item.name || "");
																	},
																	className: "underline cursor-pointer whitespace-nowrap shrink-0",
																	children: "Rename"
																})]
															})
														]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: `flex flex-wrap items-center justify-between gap-1.5 pt-2 border-t ${borderCol}`,
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
															value: item.category || "Gallery",
															onChange: async (e) => {
																const newCat = e.target.value;
																const prevCat = item.category;
																setMediaItems((prev) => prev.map((m) => m.id === item.id ? {
																	...m,
																	category: newCat
																} : m));
																try {
																	await updateDoc(doc(db, "media", item.id), { category: newCat });
																	if (newCat === "Home photo") await setDoc(doc(db, "content", "main"), { lockPhotoUrl: item.url }, { merge: true });
																	notifyStatus(`Moved to ${newCat}`);
																} catch (err) {
																	setMediaItems((prev) => prev.map((m) => m.id === item.id ? {
																		...m,
																		category: prevCat
																	} : m));
																	notifyStatus(`Category update failed: ${err?.message || "Permission denied"}`, true);
																}
															},
															className: `!w-auto flex-1 min-w-[110px] max-w-full text-[11px] px-2 py-1 rounded-[10px] border ${borderCol} bg-[var(--admin-input-bg)] text-[var(--admin-text)]`,
															children: MEDIA_CATEGORIES.map((c) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																value: c,
																className: "bg-[var(--admin-card)] text-[var(--admin-text)]",
																children: c
															}, c))
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															onClick: () => handleDeleteSingleMedia(item),
															className: `${btnDanger} shrink-0`,
															children: "Delete"
														})]
													})]
												}, item.id);
											})
										});
										return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: `rounded-[14px] border ${borderCol} admin-table-wrap`,
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
												className: "w-full text-left border-collapse text-[12px] min-w-[580px]",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol} ${bgSubtle} ${textMuted}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5",
															children: "Sel"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5",
															children: "Name"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5",
															children: "Category"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5",
															children: "Source"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5",
															children: "Views"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-1.5 px-2.5 text-right",
															children: "Actions"
														})
													]
												}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: filtered.map((item) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5",
															children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																type: "checkbox",
																checked: selectedMediaIds.includes(item.id),
																onChange: (e) => {
																	if (e.target.checked) setSelectedMediaIds([...selectedMediaIds, item.id]);
																	else setSelectedMediaIds(selectedMediaIds.filter((id) => id !== item.id));
																}
															})
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5 font-medium",
															children: item.name
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5",
															children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: `px-2 py-0.5 rounded-full border ${borderCol} text-[10px]`,
																children: item.category
															})
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5",
															children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																className: `px-2 py-0.5 rounded-full border ${borderCol} text-[10px]`,
																children: item.uploadedBy === "her" ? "Her" : "Admin"
															})
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
															className: "py-1.5 px-2.5 tabular-nums",
															children: item.views || 0
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
															className: "py-1.5 px-2.5 text-right space-x-1",
															children: [
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => setPreviewMedia(item),
																	className: btnSecondary,
																	children: "Preview"
																}),
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => {
																		setRenamingId(item.id);
																		setRenameValue(item.name || "");
																		setMediaViewMode("grid");
																	},
																	className: btnSecondary,
																	children: "Rename"
																}),
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => handleDeleteSingleMedia(item),
																	className: btnDanger,
																	children: "Delete"
																})
															]
														})
													]
												}, item.id)) })]
											})
										});
									})()
								]
							}),
							activeSection === "inbox" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
												children: "4. Inbox From Her"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "View voice notes, photos, and hugs received from her app."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `px-3 py-1.5 rounded-full border ${borderCol} bg-[var(--admin-card)] text-[10px] font-bold uppercase tracking-widest ${textMuted}`,
												children: [inboxItems.length, " Total Items"]
											}), inboxItems.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleDeleteAllInbox,
												className: `${btnDanger} h-9 px-4 opacity-80 hover:opacity-100`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-4 h-4 mr-2" }), "Wipe Inbox"]
											})]
										})]
									}),
									replyTarget && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
										onSubmit: handleSendInboxReply,
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-2.5`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center justify-between gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
													className: "font-bold text-[12px] min-w-0",
													children: [
														"Reply to ",
														replyTarget.type,
														" (",
														new Date(replyTarget.createdAt).toLocaleString(),
														")"
													]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: () => setReplyTarget(null),
													className: `${btnSecondary} shrink-0`,
													children: "Cancel"
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
												type: "text",
												placeholder: "Notification Title",
												value: replyTitle,
												onChange: (e) => setReplyTitle(e.target.value),
												className: inputCls
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
												rows: 2,
												placeholder: "Write your reply notification message...",
												value: replyMessage,
												onChange: (e) => setReplyMessage(e.target.value),
												className: inputCls
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "submit",
												className: btnPrimary,
												children: "Send Reply Notification"
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: `rounded-[14px] border ${borderCol} admin-table-wrap`,
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
											className: "w-full text-left border-collapse text-[12px] min-w-[620px]",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
												className: `border-b ${borderCol} ${bgSubtle} ${textMuted}`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-2.5 whitespace-nowrap",
														children: "Status"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-2.5 whitespace-nowrap",
														children: "Type"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-2.5 whitespace-nowrap",
														children: "Time"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-2.5 whitespace-nowrap",
														children: "Content / Media"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
														className: "py-2 px-2.5 text-right whitespace-nowrap",
														children: "Actions"
													})
												]
											}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tbody", { children: [inboxItems.map((item) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
												className: `border-b ${borderCol}`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: "py-2 px-2.5 text-[11px] whitespace-nowrap",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: `inline-block px-2 py-0.5 rounded-full border ${borderCol} whitespace-nowrap`,
															children: item.read ? "READ" : "UNREAD"
														})
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: "py-2 px-2.5 font-bold uppercase text-[11px] whitespace-nowrap",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: `inline-block px-2 py-0.5 rounded-full border ${borderCol} whitespace-nowrap`,
															children: item.type
														})
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: `py-2 px-2.5 tabular-nums whitespace-nowrap ${textMuted}`,
														children: item.createdAt ? new Date(item.createdAt).toLocaleString() : "-"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
														className: "py-2 px-2.5",
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "flex flex-wrap items-center gap-2 min-w-0 max-w-full",
															children: [
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																	className: "min-w-0",
																	children: item.caption
																}),
																item.type === "voice" && item.mediaUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => togglePlayInboxAudio(item),
																	className: `${btnSecondary} shrink-0`,
																	children: playingAudioId === item.id ? "Pause Audio" : "Play Voice"
																}),
																item.type === "photo" && item.mediaUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																	className: "flex items-center gap-2 shrink-0",
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																		type: "button",
																		onClick: () => setPreviewMedia({
																			url: item.mediaUrl,
																			name: item.caption,
																			type: "image"
																		}),
																		className: `w-11 h-11 rounded-[10px] border ${borderCol} overflow-hidden flex items-center justify-center ${bgSubtle} cursor-pointer shrink-0`,
																		title: "Tap to view photo",
																		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AdminResolvedMediaThumb, {
																			url: item.mediaUrl,
																			alt: item.caption || "Sent photo",
																			className: "w-full h-full object-cover"
																		})
																	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																		onClick: () => setPreviewMedia({
																			url: item.mediaUrl,
																			name: item.caption,
																			type: "image"
																		}),
																		className: `${btnSecondary} shrink-0`,
																		children: "View Photo"
																	})]
																})
															]
														})
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
														className: "py-1.5 px-2.5 text-right whitespace-nowrap space-x-1",
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																onClick: async () => {
																	const nextRead = !item.read;
																	setInboxItems((prev) => prev.map((x) => x.id === item.id ? {
																		...x,
																		read: nextRead
																	} : x));
																	try {
																		await updateDoc(doc(db, "inbox", item.id), { read: nextRead });
																	} catch (err) {
																		setInboxItems((prev) => prev.map((x) => x.id === item.id ? {
																			...x,
																			read: !nextRead
																		} : x));
																		notifyStatus(`Inbox status update failed: ${err?.message || "Permission denied"}`, true);
																	}
																},
																className: btnSecondary,
																children: item.read ? "Mark Unread" : "Mark Read"
															}),
															item.mediaUrl && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => void handleDownloadInboxMedia(item),
																className: btnSecondary,
																children: "Download"
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																onClick: () => setReplyTarget(item),
																className: btnPrimary,
																children: "Reply"
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																onClick: () => askConfirm("Delete this inbox item permanently from App & Storage?", async () => {
																	try {
																		await deleteDoc(doc(db, "inbox", item.id));
																		setInboxItems((prev) => prev.filter((x) => x.id !== item.id));
																		if (item.mediaUrl || item.storagePath) {
																			if ((await deleteFirestoreMediaChunks(item.storagePath || item.mediaUrl, item.mediaUrl, item.type))?.cloudinaryDeleted) {
																				notifyStatus("Inbox item deleted from App & Cloudinary!");
																				return;
																			}
																		}
																		notifyStatus("Inbox item deleted.");
																	} catch (err) {
																		notifyStatus(`Delete error: ${err?.message || "Permission denied"}`, true);
																	}
																}),
																className: btnDanger,
																children: "Delete"
															})
														]
													})
												]
											}, item.id)), inboxItems.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tr", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
												colSpan: 5,
												className: `py-6 text-center ${textMuted}`,
												children: "Inbox is empty. Voice notes, photos, and hugs from her appear here live."
											}) })] })]
										})
									})
								]
							}),
							activeSection === "notifications" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
												children: "5. Notification Sender"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "Push live alerts and reminders directly to her Android phone."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `px-3 py-1.5 rounded-full border ${borderCol} bg-[var(--admin-card)] text-[10px] font-bold uppercase tracking-widest ${textMuted}`,
												children: [notificationsList.length, " History"]
											})
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
										onSubmit: handleSendNotification,
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-3`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 sm:grid-cols-2 gap-2.5",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[11px] ${textMuted} mb-1`,
													children: "Title *"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "text",
													required: true,
													placeholder: "e.g. Thinking of you",
													value: notifTitle,
													onChange: (e) => setNotifTitle(e.target.value),
													className: inputCls
												})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[11px] ${textMuted} mb-1`,
													children: "Optional Image URL"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "text",
													placeholder: "https://...",
													value: notifImage,
													onChange: (e) => setNotifImage(e.target.value),
													className: inputCls
												})] })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
												className: `block text-[11px] ${textMuted} mb-1`,
												children: "Message *"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
												rows: 2,
												required: true,
												placeholder: "Notification body text...",
												value: notifMessage,
												onChange: (e) => setNotifMessage(e.target.value),
												className: inputCls
											})] }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-2.5 items-end",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Notification Sound"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "flex items-center gap-1.5 min-w-0",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
																value: notifSoundUrl,
																onChange: (e) => setNotifSoundUrl(e.target.value),
																className: `${inputCls} flex-1 min-w-0`,
																children: [allAvailableSounds.map((s, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																	value: s.url,
																	children: s.name
																}, i)), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																	value: "silent",
																	children: "Silent (Vibration Only)"
																})]
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => void handlePreviewSoundUrl(notifSoundUrl),
																className: `${btnSecondary} shrink-0`,
																children: previewingSoundUrl === notifSoundUrl && notifSoundUrl !== "silent" ? "⏸ Stop" : "▶ Test"
															})]
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Upload Custom Sound (MP3 / Audio)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "file",
															accept: "audio/*",
															disabled: uploadingSound,
															onChange: async (e) => {
																const file = e.target.files?.[0];
																if (!file) return;
																await handleUploadCustomSoundFile(file, "notif");
																e.target.value = "";
															},
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0 md:col-span-2 xl:col-span-1",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Schedule (Leave blank to Send Now)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "datetime-local",
															value: notifScheduleTime,
															onChange: (e) => setNotifScheduleTime(e.target.value),
															className: inputCls
														})]
													})
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `p-2.5 rounded-[12px] border ${borderCol} space-y-2`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex flex-wrap items-center justify-between gap-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: "text-[11px] font-bold",
														children: "Notification Action Buttons (Optional · Up to 3)"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: `text-[10px] ${textMuted}`,
														children: "Appears both in the in-app notification banner and in Android system notifications."
													})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap gap-1",
														children: [notifButtons.length < 3 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => setNotifButtons([...notifButtons, {
																	label: "Call Me Now 📞",
																	action: "call_now",
																	payload: callNumberInput || "9817905531"
																}]),
																className: btnSecondary,
																children: "+ Call Button"
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => setNotifButtons([...notifButtons, {
																	label: "Open Gallery ✨",
																	action: "open_section",
																	payload: "gallery"
																}]),
																className: btnSecondary,
																children: "+ Section Button"
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => setNotifButtons([...notifButtons, {
																	label: "Keep in Heart 💖",
																	action: "dismiss",
																	payload: ""
																}]),
																className: btnSecondary,
																children: "+ Custom Button"
															})
														] }), notifButtons.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															type: "button",
															onClick: () => setNotifButtons([]),
															className: btnDanger,
															children: "Clear All Buttons"
														})]
													})]
												}), notifButtons.map((btn, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "grid grid-cols-1 md:grid-cols-3 gap-2 items-center",
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															placeholder: "Button Label (e.g. Call Me Now 📞)",
															value: btn.label,
															onChange: (e) => {
																const next = [...notifButtons];
																next[idx] = {
																	...next[idx],
																	label: e.target.value
																};
																setNotifButtons(next);
															},
															className: inputCls
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
															value: btn.action,
															onChange: (e) => {
																const next = [...notifButtons];
																const newAction = e.target.value;
																next[idx] = {
																	...next[idx],
																	action: newAction,
																	payload: newAction === "call_now" ? callNumberInput || "9817905531" : newAction === "open_section" ? "gallery" : ""
																};
																setNotifButtons(next);
															},
															className: inputCls,
															children: [
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																	value: "call_now",
																	children: "Call Now (Direct Phone Call)"
																}),
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																	value: "open_section",
																	children: "Open App Section"
																}),
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																	value: "open_url",
																	children: "Open External Link"
																}),
																/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																	value: "dismiss",
																	children: "Dismiss Notification"
																})
															]
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "flex items-center gap-1.5 min-w-0",
															children: [btn.action === "open_section" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
																value: btn.payload || "home",
																onChange: (e) => {
																	const next = [...notifButtons];
																	next[idx] = {
																		...next[idx],
																		payload: e.target.value
																	};
																	setNotifButtons(next);
																},
																className: `${inputCls} flex-1 min-w-0`,
																children: [
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "home",
																		children: "Home"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "gallery",
																		children: "Gallery"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "secret-letter",
																		children: "Secret Letter"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "games",
																		children: "Games"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "cute-pic",
																		children: "Cute Pic"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "name-game",
																		children: "Name Game"
																	})
																]
															}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																type: "text",
																placeholder: btn.action === "call_now" ? "Phone number (e.g. 9817905531)" : btn.action === "open_url" ? "https://..." : "No payload needed",
																value: btn.payload || "",
																onChange: (e) => {
																	const next = [...notifButtons];
																	next[idx] = {
																		...next[idx],
																		payload: e.target.value
																	};
																	setNotifButtons(next);
																},
																className: `${inputCls} flex-1 min-w-0`
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => setNotifButtons(notifButtons.filter((_, i) => i !== idx)),
																className: `${btnDanger} shrink-0`,
																children: "✕"
															})]
														})
													]
												}, idx))]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `p-3 rounded-[12px] border ${borderCol} space-y-2.5`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex flex-wrap items-center justify-between gap-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: "text-[11px] font-bold",
														children: "🎯 Send Notification To (Target Recipient)"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: `text-[10px] ${textMuted}`,
														children: "Choose whether to send to all users or a particular username. Each user's response will appear with their name."
													})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap gap-1.5",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															type: "button",
															onClick: () => setNotifTargetMode("ALL"),
															className: notifTargetMode === "ALL" ? `${btnPrimary} ring-1 ring-pink-400/50` : btnSecondary,
															children: "🌍 Send to All Users"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															type: "button",
															onClick: () => {
																setNotifTargetMode("USER");
																if (!notifTargetUser && selectableTargetUsers.length > 0) setNotifTargetUser(selectableTargetUsers[0].username);
															},
															className: notifTargetMode === "USER" ? `${btnPrimary} ring-1 ring-pink-400/50` : btnSecondary,
															children: "👤 Particular User (Username)"
														})]
													})]
												}), notifTargetMode === "USER" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "space-y-2 pt-1",
													children: [selectableTargetUsers.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: `text-[10px] ${textMuted} mb-1`,
														children: "Select from Registered / Active Users:"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: "flex flex-wrap gap-1.5",
														children: selectableTargetUsers.map((u) => {
															const isSelected = notifTargetUser.trim().toLowerCase() === u.username.toLowerCase() || u.email && notifTargetUser.trim().toLowerCase() === u.email.toLowerCase();
															return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
																type: "button",
																onClick: () => setNotifTargetUser(u.username),
																className: `max-w-full px-2.5 py-1.5 rounded-lg text-[11px] font-semibold border transition-all cursor-pointer flex items-center gap-1.5 min-w-0 ${isSelected ? "bg-[var(--admin-primary)]/20 border-[var(--admin-primary)] text-[var(--admin-text)] shadow-sm" : `${borderCol} ${textMuted} hover:text-[var(--admin-text)]`}`,
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																	className: "shrink-0",
																	children: ["👤 ", u.username]
																}), u.email && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																	className: "text-[9.5px] opacity-70 truncate",
																	children: [
																		"(",
																		u.email,
																		")"
																	]
																})]
															}, u.id + u.email);
														})
													})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[10px] ${textMuted} mb-1`,
														children: "Or Enter Particular Username / Email Directly:"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														placeholder: "Enter username or email (e.g. Kashish)",
														value: notifTargetUser,
														onChange: (e) => setNotifTargetUser(e.target.value),
														className: inputCls
													})] })]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												type: "submit",
												className: `${btnPrimary} w-full sm:w-auto !whitespace-normal sm:!whitespace-nowrap text-center`,
												children: notifScheduleTime ? `Schedule Notification (${notifTargetMode === "ALL" ? "To: All Users" : `To: ${notifTargetUser.trim() || "Select User"}`})` : `Send Notification Now (${notifTargetMode === "ALL" ? "To: All Users" : `To: ${notifTargetUser.trim() || "Select User"}`})`
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `rounded-[14px] overflow-hidden border ${borderCol}`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `px-3 py-2 border-b ${borderCol} ${bgSubtle} flex flex-wrap items-center justify-between gap-2`,
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
												className: "font-bold text-[12px]",
												children: [
													"Notification History & User Responses (",
													notificationsList.length,
													")"
												]
											}), notificationsList.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleDeleteAllNotifications,
												className: `${btnDanger} text-rose-400`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3.5 h-3.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
													"Delete All (",
													notificationsList.length,
													")"
												] })]
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "admin-table-wrap",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
												className: "w-full text-left border-collapse text-[12px] min-w-[660px]",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol} ${textMuted}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 whitespace-nowrap",
															children: "Time & Target"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 whitespace-nowrap",
															children: "Title, Message & Buttons"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 whitespace-nowrap",
															children: "User Responses (Who Selected What)"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 text-right whitespace-nowrap",
															children: "Actions"
														})
													]
												}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: notificationsList.map((n) => {
													const isBroadcast = !n.targetUser || String(n.targetUser).toUpperCase() === "ALL";
													const targetDisplay = isBroadcast ? "All Users" : n.targetUserName || n.targetUser;
													const parsedResponses = parseClickedActionResponses(n.clickedAction, n.clickedLabel, n.seenAt, targetDisplay);
													return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
														className: `border-b ${borderCol}`,
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: `py-2 px-2.5 tabular-nums whitespace-nowrap align-top ${textMuted}`,
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: n.createdAt ? new Date(n.createdAt).toLocaleString() : "-" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																	className: "mt-1",
																	children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																		className: `inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold border ${isBroadcast ? "bg-sky-500/15 border-sky-400/40 text-sky-300" : "bg-pink-500/20 border-pink-400/50 text-pink-300"}`,
																		children: isBroadcast ? "🌍 Sent to: All Users" : `👤 Sent to: ${targetDisplay}`
																	})
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: "py-2 px-2.5 align-top",
																children: [
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: "font-bold",
																		children: n.title
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: textMuted,
																		children: n.message
																	}),
																	Array.isArray(n.buttons) && n.buttons.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: "flex flex-wrap gap-1 mt-1",
																		children: n.buttons.map((b, bi) => {
																			const chosenByUsers = parsedResponses.filter((r) => r.label === b.label || r.action === b.action);
																			return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																				className: `px-1.5 py-0.5 rounded text-[10px] border ${chosenByUsers.length > 0 ? "bg-emerald-500/20 border-emerald-400 text-emerald-300 font-bold" : borderCol}`,
																				children: [
																					b.label,
																					" (",
																					b.action,
																					")",
																					chosenByUsers.length > 0 && ` ✓ (${chosenByUsers.map((u) => u.userName).join(", ")})`
																				]
																			}, bi);
																		})
																	})
																]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: "py-2 px-2.5 text-[11px] align-top space-y-1.5",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																	className: `px-2 py-0.5 rounded-full text-[10px] border ${borderCol}`,
																	children: n.seen ? "SEEN / DELIVERED" : n.status?.toUpperCase() || "SENT"
																}) }), parsedResponses.length > 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																	className: "space-y-1",
																	children: parsedResponses.map((resp, ri) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																		className: "px-2 py-1 rounded-lg bg-emerald-500/15 border border-emerald-400/40 text-emerald-300 text-[10.5px]",
																		children: [
																			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																				className: "font-extrabold text-[var(--admin-text)]",
																				children: [
																					"👤 ",
																					resp.userName,
																					":"
																				]
																			}),
																			" ",
																			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																				className: "font-bold",
																				children: [
																					"✅ Chose \"",
																					resp.label,
																					"\""
																				]
																			}),
																			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																				className: "opacity-75",
																				children: [
																					" (",
																					resp.action,
																					")"
																				]
																			}),
																			resp.timestamp && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																				className: "block text-[9.5px] text-emerald-200/70",
																				children: new Date(resp.timestamp).toLocaleTimeString()
																			})
																		]
																	}, ri))
																}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																	className: `text-[10px] ${textMuted}`,
																	children: "No button clicked yet"
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: "py-2 px-2.5 text-right space-x-1 align-top whitespace-nowrap",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: async () => {
																		try {
																			await addDoc(collection(db, "notifications"), {
																				title: n.title,
																				message: n.message,
																				imageUrl: n.imageUrl || "",
																				soundUrl: n.soundUrl || "",
																				buttons: Array.isArray(n.buttons) ? n.buttons : [],
																				targetUser: n.targetUser || "ALL",
																				targetUserName: n.targetUserName || "All Users",
																				targetUserEmail: n.targetUserEmail || "",
																				targetUserUid: n.targetUserUid || "",
																				createdAt: Date.now(),
																				status: "sent",
																				seen: false
																			});
																			notifyStatus(`Notification resent to ${targetDisplay}.`);
																		} catch (err) {
																			notifyStatus(`Resend error: ${err?.message || "Permission denied"}`, true);
																		}
																	},
																	className: btnSecondary,
																	children: "Resend"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => askConfirm("Delete notification from history?", async () => {
																		try {
																			await deleteDoc(doc(db, "notifications", n.id));
																			setNotificationsList((prev) => prev.filter((x) => x.id !== n.id));
																			notifyStatus("Notification deleted.");
																		} catch (err) {
																			notifyStatus(`Delete failed: ${err?.message || "Permission denied"}`, true);
																		}
																	}),
																	className: btnDanger,
																	children: "Delete"
																})]
															})
														]
													}, n.id);
												}) })]
											})
										})]
									})
								]
							}),
							activeSection === "overlays" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)] leading-tight",
												children: "6. Overlay Popup Sender"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[10px] ${textMuted} mt-1 uppercase tracking-tighter`,
												children: "SYSTEM_ALERT_WINDOW + WakeLock (Truecaller Style)"
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `px-3 py-1.5 rounded-full border ${borderCol} bg-[var(--admin-card)] text-[10px] font-bold uppercase tracking-widest ${textMuted}`,
												children: [overlaysList.length, " History"]
											})
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
										type: "button",
										onClick: async () => {
											const effectiveUser = ovTargetMode === "USER" ? ovTargetUser.trim() || selectableTargetUsers[0]?.username || editRecipientName.trim() || "Kashish" : "";
											if (ovTargetMode === "USER" && !ovTargetUser.trim()) setOvTargetUser(effectiveUser);
											const targetMeta = resolveTargetMetadata(ovTargetMode, effectiveUser);
											const now = Date.now();
											const pendingOld = overlaysList.filter((ov) => !ov.dismissed && (!ov.scheduledFor || ov.scheduledFor <= now) && (targetMeta.targetUser === "ALL" || (ov.targetUser || "ALL") === targetMeta.targetUser));
											try {
												await Promise.all(pendingOld.map((oldOv) => {
													const hasExistingResponse = Boolean(oldOv.clickedAction) && oldOv.clickedAction !== "replaced_by_new_overlay";
													return updateDoc(doc(db, "overlays", oldOv.id), hasExistingResponse ? { dismissed: true } : {
														dismissed: true,
														clickedAction: "replaced_by_new_overlay",
														seenAt: now
													}).catch(() => {});
												}));
												await addDoc(collection(db, "overlays"), {
													title: ovTitle.trim() || "Thinking of You, Kashish 💖",
													message: ovMessage.trim() || "Just wanted to remind you how special you are to me right now!",
													imageUrl: ovImage.trim(),
													theme: ovTheme,
													fontStyle: ovFontStyle,
													soundUrl: ovSoundUrl || "",
													buttons: ovButtons.slice(0, 3),
													targetUser: targetMeta.targetUser,
													targetUserName: targetMeta.targetUserName,
													targetUserEmail: targetMeta.targetUserEmail,
													targetUserUid: targetMeta.targetUserUid,
													createdAt: Date.now(),
													scheduledFor: null,
													status: "sent",
													dismissed: false
												});
												notifyStatus(`Instant Truecaller Wakeup + Overlay popup sent to ${targetMeta.targetUserName}!`);
											} catch (err) {
												notifyStatus(`Overlay error: ${err?.message || "Permission denied"}`, true);
											}
										},
										className: `${btnPrimary} w-full sm:w-auto !whitespace-normal sm:!whitespace-nowrap text-center`,
										children: [
											"⚡ Send Instant Truecaller Wakeup Popup (",
											ovTargetMode === "ALL" ? "To: All Users" : `To: ${ovTargetUser.trim() || selectableTargetUsers[0]?.username || "Kashish"}`,
											")"
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-2.5`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center justify-between gap-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "font-bold text-[12px]",
												children: "Android APK Truecaller Overlay & Lockscreen Wakeup Status"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: `text-[11px] ${textMuted}`,
												children: deviceStatusDoc.deviceModel ? `Phone: ${deviceStatusDoc.deviceModel} · Synced ${deviceStatusDoc.updatedAt ? new Date(Number(deviceStatusDoc.updatedAt)).toLocaleTimeString() : "Live"}` : "Waiting for Android APK first launch (Located in /android-app)"
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "admin-status-grid",
											children: [
												{
													label: "1. Display Over Other Apps",
													sub: "SYSTEM_ALERT_WINDOW (Instagram/WhatsApp)",
													ok: Boolean(deviceStatusDoc.overlay)
												},
												{
													label: "2. Lockscreen Light-Up",
													sub: "USE_FULL_SCREEN_INTENT + WakeLock",
													ok: deviceStatusDoc.fullScreenIntent !== false && Boolean(deviceStatusDoc.deviceModel)
												},
												{
													label: "3. 24/7 Background Service",
													sub: "Firestore overlays Watcher",
													ok: Boolean(deviceStatusDoc.backgroundServiceRunning)
												},
												{
													label: "4. Battery Unrestricted",
													sub: "No background kill on lock",
													ok: Boolean(deviceStatusDoc.batteryUnrestricted)
												}
											].map((item, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `w-full max-w-full p-2.5 rounded-[10px] border ${borderCol} ${bgMain} min-w-0`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "grid grid-cols-[minmax(0,1fr)_auto] items-center gap-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
														className: "admin-card-label font-bold text-[11px] leading-snug",
														title: item.label,
														children: item.label
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
														className: "text-[10px] font-bold whitespace-nowrap shrink-0",
														children: item.ok ? "✅ ACTIVE" : "⏳ PENDING"
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: `text-[10px] ${textMuted} mt-1 leading-snug`,
													children: item.sub
												})]
											}, idx))
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "grid grid-cols-1 xl:grid-cols-3 gap-4 items-start",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
											onSubmit: handleSendOverlay,
											className: `xl:col-span-2 p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-3 min-w-0`,
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "grid grid-cols-1 sm:grid-cols-2 gap-2.5",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Popup Title *"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														required: true,
														value: ovTitle,
														onChange: (e) => setOvTitle(e.target.value),
														className: inputCls
													})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Optional Image / Avatar URL"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														placeholder: "https://...",
														value: ovImage,
														onChange: (e) => setOvImage(e.target.value),
														className: inputCls
													})] })]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[11px] ${textMuted} mb-1`,
													children: "Message Text *"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
													rows: 2,
													required: true,
													value: ovMessage,
													onChange: (e) => setOvMessage(e.target.value),
													className: inputCls
												})] }),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "grid grid-cols-1 sm:grid-cols-2 gap-2.5",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Popup Theme"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
														value: ovTheme,
														onChange: (e) => setOvTheme(e.target.value),
														className: inputCls,
														children: Object.keys(OVERLAY_THEMES).map((tKey) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: tKey,
															children: OVERLAY_THEMES[tKey].name
														}, tKey))
													})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Typography / Font Style"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
														value: ovFontStyle,
														onChange: (e) => setOvFontStyle(e.target.value),
														className: inputCls,
														children: Object.keys(OVERLAY_FONTS).map((fKey) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
															value: fKey,
															children: OVERLAY_FONTS[fKey].name
														}, fKey))
													})] })]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: `p-2.5 rounded-[12px] border ${borderCol} space-y-2`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap items-center justify-between gap-1",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: "text-[11px] font-bold",
															children: "🔊 Custom Overlay Popup Sound (Plays on Her Screen When Popup Appears)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
															className: `text-[10px] ${textMuted}`,
															children: "Automatically stops as soon as she taps any button or closes the popup"
														})]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "grid grid-cols-1 md:grid-cols-2 gap-2.5 items-end",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "min-w-0",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																className: `block text-[11px] ${textMuted} mb-1`,
																children: "Select Popup Sound"
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "flex items-center gap-1.5 min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
																	value: ovSoundUrl,
																	onChange: (e) => setOvSoundUrl(e.target.value),
																	className: `${inputCls} flex-1 min-w-0`,
																	children: [allAvailableSounds.map((s, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: s.url,
																		children: s.name
																	}, i)), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "silent",
																		children: "🔇 Silent (Heartbeat Vibration Only · No Sound)"
																	})]
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	type: "button",
																	onClick: () => void handlePreviewSoundUrl(ovSoundUrl),
																	className: `${btnSecondary} shrink-0`,
																	children: previewingSoundUrl === ovSoundUrl && ovSoundUrl !== "silent" ? "⏸ Stop" : "▶ Test"
																})]
															})]
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "min-w-0",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																className: `block text-[11px] ${textMuted} mb-1`,
																children: "Upload Custom Sound / Voice / Song Clip (MP3, WAV, M4A)"
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																type: "file",
																accept: "audio/*",
																disabled: uploadingSound,
																onChange: async (e) => {
																	const file = e.target.files?.[0];
																	if (!file) return;
																	await handleUploadCustomSoundFile(file, "overlay");
																	e.target.value = "";
																},
																className: inputCls
															})]
														})]
													})]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "space-y-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap items-center justify-between gap-2",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `text-[11px] font-bold ${textMuted}`,
															children: "Configurable Buttons (Up to 3)"
														}), ovButtons.length < 3 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															type: "button",
															onClick: () => setOvButtons([...ovButtons, {
																label: "Dismiss",
																action: "dismiss",
																payload: ""
															}]),
															className: btnSecondary,
															children: "+ Add Button"
														})]
													}), ovButtons.map((btn, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "grid grid-cols-1 md:grid-cols-3 gap-2 items-center",
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																type: "text",
																placeholder: "Button Label",
																value: btn.label,
																onChange: (e) => {
																	const next = [...ovButtons];
																	next[idx] = {
																		...next[idx],
																		label: e.target.value
																	};
																	setOvButtons(next);
																},
																className: inputCls
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
																value: btn.action,
																onChange: (e) => {
																	const next = [...ovButtons];
																	next[idx] = {
																		...next[idx],
																		action: e.target.value
																	};
																	setOvButtons(next);
																},
																className: inputCls,
																children: [
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "call_now",
																		children: "Call Now"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "dismiss",
																		children: "Dismiss"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "open_section",
																		children: "Open Section"
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
																		value: "open_url",
																		children: "Open Link"
																	})
																]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "flex items-center gap-1.5 min-w-0",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																	type: "text",
																	placeholder: btn.action === "call_now" ? "Phone number" : btn.action === "open_section" ? "gallery / games" : btn.action === "open_url" ? "https://..." : "No payload needed",
																	value: btn.payload || "",
																	onChange: (e) => {
																		const next = [...ovButtons];
																		next[idx] = {
																			...next[idx],
																			payload: e.target.value
																		};
																		setOvButtons(next);
																	},
																	className: `${inputCls} flex-1 min-w-0`
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	type: "button",
																	onClick: () => setOvButtons(ovButtons.filter((_, i) => i !== idx)),
																	className: `${btnDanger} shrink-0`,
																	children: "✕"
																})]
															})
														]
													}, idx))]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: `p-3 rounded-[12px] border ${borderCol} space-y-2.5`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap items-center justify-between gap-2",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: "text-[11px] font-bold",
															children: "🎯 Send Overlay Popup To (Target Recipient)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: `text-[10px] ${textMuted}`,
															children: "Choose All Users or a Particular Username. Responses show each user's name and selected option immediately!"
														})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "flex flex-wrap gap-1.5",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => setOvTargetMode("ALL"),
																className: ovTargetMode === "ALL" ? `${btnPrimary} ring-1 ring-pink-400/50` : btnSecondary,
																children: "🌍 Send to All Users"
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																type: "button",
																onClick: () => {
																	setOvTargetMode("USER");
																	if (!ovTargetUser && selectableTargetUsers.length > 0) setOvTargetUser(selectableTargetUsers[0].username);
																},
																className: ovTargetMode === "USER" ? `${btnPrimary} ring-1 ring-pink-400/50` : btnSecondary,
																children: "👤 Particular User (Username)"
															})]
														})]
													}), ovTargetMode === "USER" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "space-y-2 pt-1",
														children: [selectableTargetUsers.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: `text-[10px] ${textMuted} mb-1`,
															children: "Select from Registered / Active Users:"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: "flex flex-wrap gap-1.5",
															children: selectableTargetUsers.map((u) => {
																const isSelected = ovTargetUser.trim().toLowerCase() === u.username.toLowerCase() || u.email && ovTargetUser.trim().toLowerCase() === u.email.toLowerCase();
																return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
																	type: "button",
																	onClick: () => setOvTargetUser(u.username),
																	className: `max-w-full px-2.5 py-1.5 rounded-lg text-[11px] font-semibold border transition-all cursor-pointer flex items-center gap-1.5 min-w-0 ${isSelected ? "bg-[var(--admin-primary)]/20 border-[var(--admin-primary)] text-[var(--admin-text)] shadow-sm" : `${borderCol} ${textMuted} hover:text-[var(--admin-text)]`}`,
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																		className: "shrink-0",
																		children: ["👤 ", u.username]
																	}), u.email && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																		className: "text-[9.5px] opacity-70 truncate",
																		children: [
																			"(",
																			u.email,
																			")"
																		]
																	})]
																}, u.id + u.email);
															})
														})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[10px] ${textMuted} mb-1`,
															children: "Or Enter Particular Username / Email Directly:"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															placeholder: "Enter username or email (e.g. Kashish)",
															value: ovTargetUser,
															onChange: (e) => setOvTargetUser(e.target.value),
															className: inputCls
														})] })]
													})]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "grid grid-cols-1 md:grid-cols-2 gap-2.5 items-end",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Schedule (Optional)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "datetime-local",
															value: ovScheduleTime,
															onChange: (e) => setOvScheduleTime(e.target.value),
															className: inputCls
														})]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "submit",
														className: `${btnPrimary} w-full !whitespace-normal sm:!whitespace-nowrap text-center`,
														children: ovScheduleTime ? `Schedule Overlay (${ovTargetMode === "ALL" ? "To: All Users" : `To: ${ovTargetUser.trim() || "Select User"}`})` : `Send Live Overlay Now (${ovTargetMode === "ALL" ? "To: All Users" : `To: ${ovTargetUser.trim() || "Select User"}`})`
													})]
												})
											]
										}), (() => {
											const pTheme = OVERLAY_THEMES[ovTheme] || OVERLAY_THEMES["velvet-rose"];
											const pFont = OVERLAY_FONTS[ovFontStyle] || OVERLAY_FONTS["romantic-serif"];
											const isLight = ovTheme === "soft-blush";
											return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `w-full max-w-full min-w-0 p-3 rounded-[14px] border ${borderCol} flex flex-col justify-between`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: `text-[11px] font-bold uppercase ${textMuted} mb-2`,
														children: [
															"Live Romantic Overlay Preview (",
															pTheme.name,
															")"
														]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														style: {
															background: pTheme.cardBg,
															borderColor: pTheme.border
														},
														className: "w-full max-w-full min-w-0 rounded-[20px] border p-4 space-y-3 my-auto text-center",
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																style: { color: pTheme.kickerText },
																className: "text-[10px] uppercase tracking-widest font-semibold",
																children: "♥ A Special Note For Kashish ♥"
															}),
															ovImage ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
																src: ovImage,
																alt: "",
																style: { borderColor: pTheme.border },
																className: "w-16 h-16 rounded-full object-cover mx-auto border-2"
															}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																style: {
																	background: pTheme.iconBadge,
																	borderColor: pTheme.border,
																	color: pTheme.kickerText
																},
																className: "w-12 h-12 rounded-full border mx-auto flex items-center justify-center text-base",
																children: "♥"
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
																style: {
																	fontFamily: pFont.titleFont,
																	fontSize: "21px",
																	color: pTheme.titleText
																},
																className: "overlay-preview-custom-font font-bold leading-tight",
																children: ovTitle || "Title"
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																style: {
																	background: pTheme.quoteBg,
																	borderColor: pTheme.border
																},
																className: "rounded-[14px] border px-3 py-2.5",
																children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																	style: {
																		fontFamily: pFont.bodyFont,
																		fontSize: ovFontStyle === "handwriting" ? "17px" : "12.5px",
																		color: pTheme.bodyText
																	},
																	className: "overlay-preview-custom-font whitespace-pre-wrap leading-relaxed",
																	children: ovMessage || "Message"
																})
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																className: "space-y-1.5 pt-1",
																children: ovButtons.map((b, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																	style: i === 0 ? {
																		background: pTheme.primaryBtn,
																		color: "var(--admin-text)"
																	} : {
																		background: pTheme.secondaryBtn,
																		color: isLight ? "#4a0e27" : "#fce7f3",
																		borderColor: pTheme.border
																	},
																	className: `py-2 px-3 text-center text-[11px] font-semibold rounded-[12px] ${i === 0 ? "" : "border"}`,
																	children: [
																		b.label,
																		" (",
																		b.action,
																		")"
																	]
																}, i))
															})
														]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: `text-[10px] ${textMuted} mt-2 flex flex-wrap items-center justify-between gap-2`,
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Triggers immediately on her screen with this exact theme & font." }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
															className: "font-semibold",
															children: ["🔊 ", getSoundLabel(ovSoundUrl)]
														})]
													})
												]
											});
										})()]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `rounded-[14px] overflow-hidden border ${borderCol}`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `px-3 py-2 border-b ${borderCol} ${bgSubtle} flex flex-wrap items-center justify-between gap-2`,
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
												className: "font-bold text-[12px]",
												children: [
													"Overlay History & Her Chosen Options (",
													overlaysList.length,
													")"
												]
											}), overlaysList.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleDeleteAllOverlays,
												className: `${btnDanger} text-rose-400`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3.5 h-3.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
													"Delete All Overlays (",
													overlaysList.length,
													")"
												] })]
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "admin-table-wrap",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
												className: "w-full text-left border-collapse text-[12px] min-w-[700px]",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
													className: `border-b ${borderCol} ${textMuted}`,
													children: [
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 whitespace-nowrap",
															children: "Created & Target"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 whitespace-nowrap",
															children: "Title, Message & Options Given"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 whitespace-nowrap",
															children: "User Responses (Who Selected What)"
														}),
														/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
															className: "py-2 px-2.5 text-right whitespace-nowrap",
															children: "Actions"
														})
													]
												}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: overlaysList.map((o) => {
													const btns = Array.isArray(o.buttons) && o.buttons.length > 0 ? o.buttons : [{
														label: "Call Jay Now 📞",
														action: "call_now"
													}, {
														label: "Keep in My Heart 💖",
														action: "dismiss"
													}];
													const isBroadcast = !o.targetUser || String(o.targetUser).toUpperCase() === "ALL";
													const targetDisplay = isBroadcast ? "All Users" : o.targetUserName || o.targetUser;
													const isReplaced = String(o.clickedAction || "").trim() === "replaced_by_new_overlay";
													const parsedResponses = parseClickedActionResponses(o.clickedAction, o.clickedLabel, o.seenAt, targetDisplay);
													return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
														className: `border-b ${borderCol}`,
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: `py-2 px-2.5 tabular-nums whitespace-nowrap align-top ${textMuted}`,
																children: [
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: o.createdAt ? new Date(o.createdAt).toLocaleString() : "-" }),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: "mt-1",
																		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																			className: `inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold border ${isBroadcast ? "bg-sky-500/15 border-sky-400/40 text-sky-300" : "bg-pink-500/20 border-pink-400/50 text-pink-300"}`,
																			children: isBroadcast ? "🌍 Sent to: All Users" : `👤 Sent to: ${targetDisplay}`
																		})
																	}),
																	o.seenAt && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																		className: "text-[10px] text-pink-400 mt-1",
																		children: ["Last Response: ", new Date(Number(o.seenAt)).toLocaleTimeString()]
																	})
																]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: "py-2 px-2.5 align-top space-y-1.5",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: "font-bold",
																		children: o.title
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: textMuted,
																		children: o.message
																	}),
																	/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																		className: `text-[10px] ${textMuted} mt-0.5`,
																		children: ["🔊 Sound: ", getSoundLabel(o.soundUrl)]
																	})
																] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																	className: "pt-0.5",
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: `text-[10px] font-semibold ${textMuted} mb-1`,
																		children: "Options Given on Overlay:"
																	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																		className: "flex flex-wrap gap-1.5",
																		children: btns.map((b, bi) => {
																			const usersWhoChoseThis = parsedResponses.filter((r) => r.action !== "closed_x" && (r.label === b.label || !r.label && r.action === b.action || r.label === r.action && r.action === b.action));
																			const isThisChosen = usersWhoChoseThis.length > 0;
																			return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																				className: `px-2 py-0.5 rounded-lg text-[10px] font-medium border flex items-center gap-1 ${isThisChosen ? "bg-emerald-500/20 border-emerald-400 text-emerald-300 font-bold shadow-sm" : `${borderCol} ${textMuted}`}`,
																				children: [
																					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
																						bi + 1,
																						". ",
																						b.label
																					] }),
																					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																						className: "opacity-70",
																						children: [
																							"(",
																							b.action,
																							")"
																						]
																					}),
																					isThisChosen && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																						className: "ml-0.5 px-1.5 py-0.2 rounded bg-emerald-500 text-[var(--admin-primary-text)] text-[9px] font-extrabold",
																						children: ["✓ ", usersWhoChoseThis.map((u) => u.userName).join(", ")]
																					})
																				]
																			}, bi);
																		})
																	})]
																})]
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
																className: "py-2 px-2.5 text-[11px] align-top",
																children: parsedResponses.length > 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																	className: "space-y-1.5",
																	children: parsedResponses.map((resp, ri) => {
																		const isClosed = resp.action === "closed_x";
																		const matchedBtn = !isClosed ? btns.find((b) => b.label === resp.label || b.action === resp.action) : null;
																		const displayChoice = resp.label && resp.label !== resp.action ? resp.label : matchedBtn?.label || resp.label || resp.action;
																		return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																			className: `p-2 rounded-xl border ${isClosed ? "bg-amber-500/15 border-amber-400/40 text-amber-200" : "bg-emerald-500/20 border-emerald-400/50 text-emerald-200"}`,
																			children: [
																				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																					className: "flex flex-wrap items-center justify-between gap-1",
																					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																						className: "font-extrabold text-[var(--admin-text)] text-[11.5px]",
																						children: ["👤 ", resp.userName]
																					}), resp.timestamp && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																						className: "text-[9.5px] opacity-80",
																						children: new Date(resp.timestamp).toLocaleTimeString()
																					})]
																				}),
																				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
																					className: "font-bold text-[11px] mt-0.5",
																					children: isClosed ? "✕ Closed Popup (No option selected)" : `💖 Selected: "${displayChoice}"`
																				}),
																				!isClosed && resp.action && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																					className: "text-[9.5px] opacity-80 mt-0.5",
																					children: ["Action Triggered: ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																						className: "font-semibold",
																						children: resp.action
																					})]
																				})
																			]
																		}, ri);
																	})
																}) : isReplaced ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																	className: `inline-flex items-center gap-1 px-2.5 py-1 rounded-xl border ${borderCol} ${textMuted}`,
																	children: "⏭️ Auto-Dismissed (Replaced by New Overlay)"
																}) : o.dismissed ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																	className: `px-2 py-0.5 rounded-full border ${borderCol}`,
																	children: "DISMISSED"
																}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
																	className: "inline-flex items-center gap-1 px-2.5 py-1 rounded-xl bg-pink-500/15 border border-pink-400/40 text-pink-300 font-semibold",
																	children: [
																		"⏳ Pending (Waiting for ",
																		isBroadcast ? "user response" : `${targetDisplay}'s choice`,
																		")"
																	]
																})
															}),
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
																className: "py-2 px-2.5 text-right space-x-1 align-top whitespace-nowrap",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: async () => {
																		const now = Date.now();
																		const resendTarget = o.targetUser || "ALL";
																		const pendingOld = overlaysList.filter((ov) => !ov.dismissed && (!ov.scheduledFor || ov.scheduledFor <= now) && (resendTarget === "ALL" || (ov.targetUser || "ALL") === resendTarget));
																		Promise.all(pendingOld.map((oldOv) => {
																			const hasExistingResponse = Boolean(oldOv.clickedAction) && oldOv.clickedAction !== "replaced_by_new_overlay";
																			return updateDoc(doc(db, "overlays", oldOv.id), hasExistingResponse ? { dismissed: true } : {
																				dismissed: true,
																				clickedAction: "replaced_by_new_overlay",
																				seenAt: now
																			}).catch(() => {});
																		}));
																		try {
																			await addDoc(collection(db, "overlays"), {
																				title: o.title,
																				message: o.message,
																				imageUrl: o.imageUrl || "",
																				theme: o.theme || ovTheme,
																				fontStyle: o.fontStyle || ovFontStyle,
																				soundUrl: o.soundUrl !== void 0 ? o.soundUrl : ovSoundUrl === "silent" ? "" : ovSoundUrl,
																				buttons: o.buttons || [],
																				targetUser: o.targetUser || "ALL",
																				targetUserName: o.targetUserName || "All Users",
																				targetUserEmail: o.targetUserEmail || "",
																				targetUserUid: o.targetUserUid || "",
																				createdAt: Date.now(),
																				status: "sent",
																				dismissed: false
																			});
																			notifyStatus(`Overlay resent to ${targetDisplay}.`);
																		} catch (err) {
																			notifyStatus(`Resend error: ${err?.message || "Permission denied"}`, true);
																		}
																	},
																	className: btnSecondary,
																	children: "Resend"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	onClick: () => askConfirm("Delete this overlay record?", async () => {
																		try {
																			await deleteDoc(doc(db, "overlays", o.id));
																			setOverlaysList((prev) => prev.filter((x) => x.id !== o.id));
																			notifyStatus("Overlay record deleted.");
																		} catch (err) {
																			notifyStatus(`Delete failed: ${err?.message || "Permission denied"}`, true);
																		}
																	}),
																	className: btnDanger,
																	children: "Delete"
																})]
															})
														]
													}, o.id);
												}) })]
											})
										})]
									})
								]
							}),
							activeSection === "content" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-4",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
											className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
											children: "8. Live Content Editor"
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
											onClick: handleSaveContentEditor,
											className: btnPrimary,
											children: "Save All Content Live"
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} grid grid-cols-1 md:grid-cols-3 gap-2.5`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `block text-[11px] ${textMuted} mb-1`,
													children: "Recipient Name"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "text",
													value: editRecipientName,
													onChange: (e) => setEditRecipientName(e.target.value),
													className: inputCls
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
												className: `block text-[11px] ${textMuted} mb-1`,
												children: "Countdown Date (17 December · YYYY-MM-DD)"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
												type: "date",
												value: editCountdownDate,
												onChange: (e) => setEditCountdownDate(e.target.value),
												className: inputCls
											})] }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
												className: `block text-[11px] ${textMuted} mb-1`,
												children: "Home Welcome Message"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
												type: "text",
												value: editHomeMessage,
												onChange: (e) => setEditHomeMessage(e.target.value),
												className: inputCls
											})] })
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-1.5`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
											className: "block font-bold text-[12px]",
											children: "Secret Letter Content"
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
											rows: 4,
											value: editSecretLetter,
											onChange: (e) => setEditSecretLetter(e.target.value),
											placeholder: "Write her secret letter message...",
											className: inputCls
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} space-y-2.5`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center justify-between gap-2",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "font-bold text-[12px]",
												children: "Name Meanings (K-A-S-H-I-S-H)"
											}), editNameMeanings.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												type: "button",
												onClick: handleDeleteAllNameMeanings,
												className: `${btnDanger} text-[11px] text-rose-400`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3 h-3 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Clear All Letters" })]
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "space-y-2",
											children: editNameMeanings.map((nm, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-12 gap-2 items-center",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: nm.char,
														onChange: (e) => {
															const next = [...editNameMeanings];
															next[idx] = {
																...next[idx],
																char: e.target.value
															};
															setEditNameMeanings(next);
														},
														className: `${inputCls} col-span-3 sm:col-span-1 text-center font-bold`
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: nm.title,
														onChange: (e) => {
															const next = [...editNameMeanings];
															next[idx] = {
																...next[idx],
																title: e.target.value
															};
															setEditNameMeanings(next);
														},
														className: `${inputCls} col-span-9 sm:col-span-3`
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: nm.desc,
														onChange: (e) => {
															const next = [...editNameMeanings];
															next[idx] = {
																...next[idx],
																desc: e.target.value
															};
															setEditNameMeanings(next);
														},
														className: `${inputCls} col-span-12 sm:col-span-8`
													})
												]
											}, idx))
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} space-y-2.5`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center justify-between gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "font-bold text-[12px]",
													children: [
														"Game Content / Spin Wheel Compliments (",
														editCompliments.length,
														")"
													]
												}), editCompliments.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													type: "button",
													onClick: handleDeleteAllCompliments,
													className: `${btnDanger} text-[11px] text-rose-400`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3 h-3 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: [
														"Delete All (",
														editCompliments.length,
														")"
													] })]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "space-y-1.5",
												children: editCompliments.map((c, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex items-center gap-1.5 min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: c,
														onChange: (e) => {
															const next = [...editCompliments];
															next[idx] = e.target.value;
															setEditCompliments(next);
														},
														className: `${inputCls} flex-1 min-w-0`
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														onClick: () => setEditCompliments(editCompliments.filter((_, i) => i !== idx)),
														className: `${btnDanger} shrink-0`,
														children: "✕"
													})]
												}, idx))
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex items-center gap-1.5 pt-1 min-w-0",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "text",
													placeholder: "Add new game compliment / prompt...",
													value: newCompliment,
													onChange: (e) => setNewCompliment(e.target.value),
													className: `${inputCls} flex-1 min-w-0`
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: () => {
														if (!newCompliment.trim()) return;
														setEditCompliments([...editCompliments, newCompliment.trim()]);
														setNewCompliment("");
													},
													className: `${btnSecondary} shrink-0`,
													children: "+ Add"
												})]
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										onClick: handleSaveContentEditor,
										className: btnPrimary,
										children: "Save All Content Changes"
									})
								]
							}),
							activeSection === "control" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)]",
												children: "9. Remote App Control"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "Toggle features and manage remote lock/maintenance modes."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: `px-3 py-1.5 rounded-full border ${maintMode ? "border-amber-500/50 bg-amber-500/10 text-amber-400" : `${borderCol} bg-[var(--admin-card)] ${textMuted}`} text-[10px] font-bold uppercase tracking-widest`,
												children: maintMode ? "⚠️ Maintenance On" : "✅ App Online"
											})
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3.5 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-3.5`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "font-bold text-[12px]",
												children: "Toggle App Sections & Features On / Off Remotely"
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "admin-feature-grid",
												children: [
													{
														label: "Games Section",
														val: featGames,
														set: setFeatGames
													},
													{
														label: "Gallery / Memories Room",
														val: featGallery,
														set: setFeatGallery
													},
													{
														label: "Secret Letter Room",
														val: featSecretLetter,
														set: setFeatSecretLetter
													},
													{
														label: "The Name Game Room",
														val: featNameGame,
														set: setFeatNameGame
													},
													{
														label: "Theme & Appearance Room",
														val: featTheme,
														set: setFeatTheme
													},
													{
														label: "Music / Melodies Tab",
														val: featMusic,
														set: setFeatMusic
													},
													{
														label: "Birthday Countdown Card",
														val: featCountdown,
														set: setFeatCountdown
													},
													{
														label: "Gallery / Send Pic Upload",
														val: featGalleryUpload,
														set: setFeatGalleryUpload
													},
													{
														label: "Send Hug Button",
														val: featHug,
														set: setFeatHug
													},
													{
														label: "Direct Call Button",
														val: featCall,
														set: setFeatCall
													},
													{
														label: "Voice Note Button",
														val: featVoiceNote,
														set: setFeatVoiceNote
													}
												].map((f, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FeatureControlCard, {
													label: f.label,
													checked: f.val,
													onChange: f.set,
													borderCol,
													textMuted
												}, i))
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 md:grid-cols-2 gap-3 pt-1",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Direct Call Phone Number"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: callNumberInput,
														onChange: (e) => setCallNumberInput(e.target.value),
														className: inputCls
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Entry Lock Password (Optional Override)"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: lockPasswordInput,
														onChange: (e) => setLockPasswordInput(e.target.value),
														placeholder: "Leave empty for Firebase Auth",
														className: inputCls
													})]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `pt-3 border-t ${borderCol} space-y-3`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "admin-feature-grid",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FeatureControlCard, {
															label: "Maintenance Mode",
															description: "Shows maintenance / update screen to her",
															checked: maintMode,
															onChange: setMaintMode,
															borderCol,
															textMuted
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FeatureControlCard, {
															label: "Force Lock Screen",
															description: "Locks her app session immediately",
															checked: forceLockMode,
															onChange: setForceLockMode,
															borderCol,
															textMuted
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Maintenance Message"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															value: maintMessage,
															onChange: (e) => setMaintMessage(e.target.value),
															placeholder: "e.g. New update available! Please download the updated app below to continue.",
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "grid grid-cols-1 md:grid-cols-2 gap-3",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "min-w-0",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																className: "flex flex-wrap items-center justify-between gap-1.5 mb-1",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																	className: `block text-[11px] ${textMuted}`,
																	children: "Maintenance Screen Link (Updated APK Link — Optional)"
																}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
																	type: "button",
																	onClick: () => setMaintLinkUrl(liveCiApkMeta?.apkUrl || "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk"),
																	className: "text-[10.5px] text-pink-400 hover:underline font-bold cursor-pointer whitespace-nowrap shrink-0",
																	children: "+ Fill GitHub Release APK Link"
																})]
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																type: "text",
																value: maintLinkUrl,
																onChange: (e) => setMaintLinkUrl(e.target.value),
																placeholder: "https://github.com/.../releases/download/latest-apk/Kashishhh.apk",
																className: inputCls
															})]
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "min-w-0",
															children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
																className: `block text-[11px] ${textMuted} mb-1`,
																children: "Link Button Text (Shown when link is added)"
															}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
																type: "text",
																value: maintLinkLabel,
																onChange: (e) => setMaintLinkLabel(e.target.value),
																placeholder: "Download Updated App (Kashishhh.apk) 💖",
																className: inputCls
															})]
														})]
													})
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
												onClick: handleSaveAppControl,
												className: `${btnPrimary} w-full sm:w-auto`,
												children: "Save App Control Settings"
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3.5 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-3.5`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center justify-between gap-2.5",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: "font-bold text-[12px] text-pink-400",
														children: "📲 Mandatory APK Update & GitHub Release Gate"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: `text-[11px] ${textMuted} mt-0.5`,
														children: "Whenever a new release is published or Force Update is enabled, the app displays a mandatory update prompt until the latest APK is installed."
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex flex-wrap items-center gap-2 text-[11px]",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
														className: "px-2.5 py-1 rounded-lg bg-pink-500/15 border border-pink-500/30 font-semibold whitespace-nowrap",
														children: [
															"Her Installed APK: v",
															deviceStatusDoc?.appVersion || "3.0.0",
															deviceStatusDoc?.appVersionCode ? ` (#${deviceStatusDoc.appVersionCode})` : ""
														]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
														className: "px-2.5 py-1 rounded-lg bg-emerald-500/15 border border-emerald-500/30 text-emerald-300 font-semibold whitespace-nowrap",
														children: [
															"Latest Release: v",
															liveCiApkMeta?.version || apkLatestVer,
															liveCiApkMeta?.versionCode ? ` (#${liveCiApkMeta.versionCode})` : ""
														]
													})]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "admin-feature-grid",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FeatureControlCard, {
														label: "Force Update Required",
														description: "Blocks app if version is older",
														checked: apkUpdateReq,
														onChange: setApkUpdateReq,
														borderCol,
														textMuted
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FeatureControlCard, {
														label: "Auto-Update on GitHub Release",
														description: "Auto-prompts on new CI APK",
														checked: apkAutoPush,
														onChange: setApkAutoPush,
														borderCol,
														textMuted
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FeatureControlCard, {
														label: "Test / Show on Website Too",
														description: "Preview update gate on web",
														checked: apkApplyWeb,
														onChange: setApkApplyWeb,
														borderCol,
														textMuted
													})
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 md:grid-cols-2 gap-3",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap items-center justify-between gap-1.5 mb-1",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted}`,
															children: "Required Latest APK Version"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
															type: "button",
															onClick: async () => {
																const info = await fetchLatestReleaseApkInfo(true);
																if (info) {
																	setLiveCiApkMeta(info);
																	setApkLatestVer(info.version);
																	setApkUrlInput(info.apkUrl);
																	notifyStatus(`Synced version v${info.version} from GitHub Releases!`);
																} else notifyStatus("Could not fetch GitHub Release version right now.", true);
															},
															className: "text-[10.5px] text-pink-400 hover:underline font-bold cursor-pointer whitespace-nowrap shrink-0",
															children: "↻ Sync from GitHub Release"
														})]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: apkLatestVer,
														onChange: (e) => setApkLatestVer(e.target.value),
														placeholder: "3.0.45",
														className: inputCls
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Direct APK Download URL (GitHub Release Kashishhh.apk)"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: apkUrlInput,
														onChange: (e) => setApkUrlInput(e.target.value),
														placeholder: "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk",
														className: inputCls
													})]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 md:grid-cols-2 gap-3",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Update Screen Title"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: apkTitleInput,
														onChange: (e) => setApkTitleInput(e.target.value),
														placeholder: "New Update Available for Kashishhh 💖",
														className: inputCls
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "min-w-0",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
														className: `block text-[11px] ${textMuted} mb-1`,
														children: "Update Message / What's New"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
														type: "text",
														value: apkNotesInput,
														onChange: (e) => setApkNotesInput(e.target.value),
														placeholder: "A new version of your special app is ready! Please download & install the update below.",
														className: inputCls
													})]
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap gap-2 pt-1",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													onClick: handleSaveAppControl,
													className: `${btnPrimary} w-full sm:w-auto`,
													children: "Save Update Gate Settings"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													type: "button",
													onClick: handleForcePushApkUpdateAndNotify,
													className: `${btnSecondary} w-full sm:w-auto !whitespace-normal sm:!whitespace-nowrap text-center`,
													children: "🚀 Force Push Update & Send Push Alert to Her Phone"
												})]
											})
										]
									})
								]
							}),
							activeSection === "settings" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-4",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: `border-b ${borderCol} pb-2`,
										children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
											className: "text-[13px] font-bold uppercase tracking-wider",
											children: "11. Settings, Backup & Firebase Rules"
										})
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "grid grid-cols-1 md:grid-cols-2 gap-3",
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-2`,
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: "font-bold text-[12px]",
													children: "Change Admin Password"
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "password",
													placeholder: "New password (min 6 chars)",
													value: newAdminPassword,
													onChange: (e) => setNewAdminPassword(e.target.value),
													className: inputCls
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													onClick: async () => {
														if (!auth.currentUser || newAdminPassword.length < 6) {
															notifyStatus("Password must be at least 6 characters.", true);
															return;
														}
														try {
															await updatePassword(auth.currentUser, newAdminPassword);
															setNewAdminPassword("");
															notifyStatus("Admin password updated.");
														} catch (err) {
															notifyStatus(`Password error: ${err.message}`, true);
														}
													},
													className: btnPrimary,
													children: "Update Password"
												})
											]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-2`,
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "font-bold text-[12px]",
												children: "Backup & Maintenance"
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap gap-2 pt-1",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
													onClick: handleExportFullBackupJson,
													className: btnPrimary,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-3 h-3 inline mr-1" }), "Backup All Data (JSON Export)"]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													onClick: handleClearActivityLogs,
													className: btnDanger,
													children: "Clear All Activity Logs"
												})]
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
										onSubmit: handleSaveAndTestCloudinary,
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} space-y-2.5`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center justify-between gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
													className: "font-bold text-[12px]",
													children: "Cloudinary Free Storage (25 GB Free Tier · Upload + Permanent Delete)"
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
													className: `px-2.5 py-0.5 rounded-full text-[10px] font-bold border ${borderCol} max-w-full truncate`,
													children: isCloudinaryReady ? `CONNECTED: ${cloudNameInput.trim()} (${isCloudinaryDeleteReady ? "UPLOAD + DELETE" : "UPLOAD ONLY"})` : "FIRESTORE FALLBACK MODE"
												})]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
												className: `text-[11px] ${textMuted}`,
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "Upload" }),
													" uses your Cloudinary Unsigned Upload Preset (create one in ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "Cloudinary Dashboard → Settings ⚙️ → Upload → Upload Presets" }),
													"). To also ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "permanently delete files from Cloudinary" }),
													" when you click Delete in the Admin Panel, paste your ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "API Key" }),
													" and ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "API Secret" }),
													" (found in ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "Cloudinary Dashboard → Settings ⚙️ → API Keys" }),
													")."
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 gap-2.5 items-end",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Cloudinary Cloud Name"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															value: cloudNameInput,
															onChange: (e) => setCloudNameInput(e.target.value),
															placeholder: "dsfcu9y1h",
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "Unsigned Upload Preset"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															value: uploadPresetInput,
															onChange: (e) => setUploadPresetInput(e.target.value),
															placeholder: "e.g. kashish_unsigned",
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
															className: `block text-[11px] ${textMuted} mb-1`,
															children: "API Key (For Delete)"
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
															type: "text",
															value: apiKeyInput,
															onChange: (e) => setApiKeyInput(e.target.value),
															placeholder: "e.g. 123456789012345",
															className: inputCls
														})]
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "submit",
														disabled: testingCloudinary,
														className: `${btnPrimary} w-full`,
														children: testingCloudinary ? "Testing & Saving..." : "Save & Test"
													})
												]
											}),
											cloudinaryStatusMsg && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: `text-[11px] ${textMuted}`,
												children: cloudinaryStatusMsg
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} space-y-2`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "font-bold text-[12px]",
												children: "Firebase Configuration & 100% Free-Tier (Firestore + Cloudinary) Setup"
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
												className: `text-[11px] ${textMuted}`,
												children: [
													"Config keys are located in ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("code", { children: "src/firebase.ts" }),
													" (Project: ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: firebaseConfig.projectId }),
													", Admin: ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "jayshankar431@gmail.com" }),
													"). Firebase Storage is ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "NOT required" }),
													" — all photos, voice notes, and sounds are automatically compressed/chunked and stored 100% free inside Firestore!"
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("pre", {
												className: `p-2.5 rounded-[14px] border ${borderCol} ${bgSubtle} text-[11px] max-w-full overflow-x-auto whitespace-pre`,
												children: `// firestore.rules (Paste in Firebase Console -> Firestore -> Rules)
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isAdmin() {
      return request.auth != null &&
        request.auth.token.email == 'jayshankar431@gmail.com' &&
        request.auth.token.email_verified == true;
    }
    function isSignedIn() { return request.auth != null; }

    match /media/{id} {
      allow read: if isSignedIn();
      allow create: if isAdmin() || (isSignedIn() && request.resource.data.uploadedBy == 'her');
      allow update: if isAdmin() || (isSignedIn() && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['views', 'likes']));
      allow delete: if isAdmin();
    }
    match /sections/{id} { allow read: if isSignedIn(); allow write: if isAdmin(); }
    match /content/{id} { allow read: if isSignedIn(); allow write: if isAdmin(); }
    match /inbox/{id} {
      allow read: if isAdmin() || (isSignedIn() && resource.data.senderUid == request.auth.uid);
      allow create: if isSignedIn();
      allow update, delete: if isAdmin();
    }
    match /activity/{id} { allow read, update, delete: if isAdmin(); allow create: if isSignedIn(); }
    match /notifications/{id} {
      allow read: if isSignedIn();
      allow update: if isAdmin() || (isSignedIn() && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['seen', 'seenAt', 'clickedAction', 'clickedLabel']));
      allow create, delete: if isAdmin();
    }
    match /overlays/{id} {
      allow read: if isSignedIn();
      allow update: if isAdmin() || (isSignedIn() && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['dismissed', 'clickedAction', 'clickedLabel', 'seenAt']));
      allow create, delete: if isAdmin();
    }
    match /settings/{id} {
      allow read: if isSignedIn();
      allow create, update: if isAdmin() || (isSignedIn() && (id == 'device_status' || id == 'stats'));
      allow delete: if isAdmin();
    }
    match /users/{userId} {
      allow read: if isAdmin() || (isSignedIn() && request.auth.uid == userId);
      allow create: if isAdmin() || (isSignedIn() && request.auth.uid == userId && request.resource.data.get('approved', false) == false);
      allow update: if isAdmin() || (isSignedIn() && request.auth.uid == userId && !request.resource.data.diff(resource.data).affectedKeys().hasAny(['approved', 'status', 'role']));
      allow delete: if isAdmin();
    }
    match /contacts/{contactId} {
      allow read: if isAdmin();
      allow create, update: if isAdmin() || isSignedIn();
      allow delete: if isAdmin();
    }
  }
}`
											})
										]
									})
								]
							}),
							activeSection === "contacts" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "w-full max-w-full min-w-0 space-y-5 animate-in fade-in slide-in-from-bottom-2 duration-300",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `flex flex-wrap items-center justify-between gap-3 border-b ${borderCol} pb-3`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "min-w-0",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("h2", {
												className: "text-[14px] font-bold uppercase tracking-widest text-[var(--admin-text)] flex items-center gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(BookUser, { className: `w-5 h-5 ${textMuted}` }), "12. Contacts Cloud Vault"]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} mt-1`,
												children: "Safely back up her phone contacts to your private cloud."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
											className: "flex flex-wrap items-center gap-2 shrink-0",
											children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `px-3 py-1.5 rounded-full border ${borderCol} bg-[var(--admin-card)] text-[10px] font-bold uppercase tracking-widest ${textMuted}`,
												children: [contactsList.length, " Contacts Synced"]
											})
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "flex flex-wrap items-center gap-1.5",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleManualSyncContacts,
												disabled: syncingContacts,
												className: btnPrimary,
												title: "Read contacts from Kashish's Android phone and sync to cloud",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: `w-3 h-3 inline mr-1 ${syncingContacts ? "animate-spin" : ""}` }), syncingContacts ? "Syncing..." : "Sync Device Contacts"]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleExportVcf,
												disabled: contactsList.length === 0,
												className: btnSecondary,
												title: "Download contacts as standard vCard 3.0 file",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-3 h-3 inline mr-1" }), "Export VCF (.vcf)"]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleExportCsv,
												disabled: contactsList.length === 0,
												className: btnSecondary,
												title: "Download contacts as CSV spreadsheet",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Download, { className: "w-3 h-3 inline mr-1" }), "Export CSV (.csv)"]
											}),
											contactsList.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleDeleteAllContacts,
												className: btnDanger,
												title: "Permanently wipe all contacts from cloud vault",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3 h-3 inline mr-1" }),
													"Delete All (",
													contactsList.length,
													")"
												]
											})
										]
									}),
									contactsPermissionDenied && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "p-3.5 rounded-[14px] border border-amber-500/40 bg-amber-500/10 space-y-2.5",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "text-[12px] font-bold text-[var(--admin-text)] flex items-center gap-1.5",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ShieldAlert, { className: "w-4 h-4 shrink-0 text-amber-500" }),
													"Firestore Rules Update Needed for ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("code", { children: "contacts" }),
													" Collection"
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
												className: `text-[11px] ${textMuted}`,
												children: [
													"Your live Firebase project (",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: firebaseConfig.projectId }),
													") denied reading ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("code", { children: "contacts" }),
													" because the ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("code", { children: "match /contacts/{contactId}" }),
													" rule from ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("code", { children: "firestore.rules" }),
													" hasn't been published in Firebase Console yet. Paste the updated rules into ",
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "Firebase Console → Firestore Database → Rules → Publish" }),
													", then tap Retry."
												]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "flex flex-wrap items-center gap-2",
												children: [
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														onClick: async () => {
															const snippet = `match /contacts/{contactId} {\n  allow read: if isAdmin();\n  allow create, update: if isAdmin() || isSignedIn();\n  allow delete: if isAdmin();\n}`;
															try {
																await navigator.clipboard.writeText(snippet);
																notifyStatus("Copied contacts Firestore rule! Paste it in Firebase Console → Firestore → Rules.");
															} catch {
																notifyStatus("Open Settings tab to view and copy the full firestore.rules block.");
															}
														},
														className: btnPrimary,
														children: "Copy Contacts Rule"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														type: "button",
														onClick: () => setActiveSection("settings"),
														className: btnSecondary,
														children: "Open Full Rules (Settings)"
													}),
													/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
														type: "button",
														onClick: async () => {
															try {
																await auth.currentUser?.getIdToken(true);
															} catch {}
															setContactsPermissionDenied(false);
															setContactsRetryKey((k) => k + 1);
														},
														className: btnSecondary,
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: "w-3 h-3 inline mr-1" }), "Retry Contacts Sync"]
													})
												]
											})
										]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} flex flex-wrap items-center justify-between gap-2`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "space-y-0.5",
											children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: "text-[12px] font-semibold flex items-center gap-1.5",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Smartphone, { className: "w-3.5 h-3.5" }), "Automatic Background Cloud Sync Enabled"]
											}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted}`,
												children: "Whenever Kashish opens her Android app, her phone contacts are automatically read and safely backed up to this private Firestore vault. You can also trigger a manual sync or export them anytime."
											})]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: `text-[11px] ${textMuted} font-mono shrink-0`,
											children: ["Collection: ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
												className: "underline",
												children: "contacts"
											})]
										})]
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-2.5 rounded-[14px] border ${borderCol} ${bgSubtle} flex flex-wrap items-center justify-between gap-2.5`,
										children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "w-full sm:flex-1 sm:min-w-[220px] min-w-0 relative",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: `w-3.5 h-3.5 absolute left-2.5 top-1/2 -translate-y-1/2 ${textMuted}` }),
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "text",
													value: contactsSearch,
													onChange: (e) => {
														setContactsSearch(e.target.value);
														try {
															localStorage.setItem("kashish_admin_contacts_search", e.target.value);
														} catch {}
													},
													placeholder: "Search contacts by name, number, or email...",
													className: `${inputCls} pl-8 pr-14`
												}),
												contactsSearch && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
													onClick: () => {
														setContactsSearch("");
														try {
															localStorage.removeItem("kashish_admin_contacts_search");
														} catch {}
													},
													className: `absolute right-2.5 top-1/2 -translate-y-1/2 text-[10px] font-semibold ${textMuted} hover:text-[var(--admin-text)] cursor-pointer`,
													children: "Clear"
												})
											]
										}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
											className: "flex flex-wrap items-center gap-2 w-full sm:w-auto",
											children: [
												/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
													className: `text-[11px] ${textMuted} whitespace-nowrap`,
													children: "Sort by:"
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
													value: contactsSort,
													onChange: (e) => {
														const val = e.target.value;
														setContactsSort(val);
														try {
															localStorage.setItem("kashish_admin_contacts_sort", val);
														} catch {}
													},
													className: `!w-auto min-w-[140px] max-w-full px-2.5 py-1.5 text-[12px] rounded-[10px] border ${borderCol} bg-[var(--admin-input-bg)] text-[var(--admin-text)]`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
														value: "name",
														children: "Name (A → Z)"
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
														value: "recent",
														children: "Recently Synced"
													})]
												}),
												/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
													className: `text-[11px] ${textMuted} whitespace-nowrap`,
													children: [
														"Showing ",
														filteredContacts.length,
														" of ",
														contactsList.length
													]
												})
											]
										})]
									}),
									filteredContacts.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: `p-8 rounded-[14px] border ${borderCol} ${bgSubtle} text-center space-y-2`,
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)(BookUser, { className: `w-8 h-8 mx-auto ${textMuted}` }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
												className: "text-[13px] font-bold",
												children: contactsList.length === 0 ? "No Phone Contacts Synced Yet" : "No Matching Contacts Found"
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
												className: `text-[11px] ${textMuted} max-w-md mx-auto`,
												children: contactsList.length === 0 ? "When Kashish opens the app on her phone with contacts permission granted, her contacts will automatically appear here. You can also tap \"Sync Device Contacts\" above." : "Try adjusting your search query or sorting method."
											}),
											contactsList.length === 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
												onClick: handleManualSyncContacts,
												disabled: syncingContacts,
												className: `${btnPrimary} mt-2`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RefreshCw, { className: `w-3 h-3 inline mr-1 ${syncingContacts ? "animate-spin" : ""}` }), "Trigger Sync Now"]
											})
										]
									}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
										className: "grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-3",
										children: filteredContacts.map((c) => {
											const initials = (c.name || "U").split(" ").filter(Boolean).slice(0, 2).map((p) => p[0]?.toUpperCase()).join("") || "#";
											const isCopied = copiedNumber === (c.cleanNumber || c.phoneNumber);
											const cleanPhone = (c.cleanNumber || c.phoneNumber || "").replace(/[^\d+]/g, "");
											return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
												className: `p-3 rounded-[14px] border ${borderCol} ${bgSubtle} flex flex-col justify-between gap-2.5 transition-colors hover:border-[var(--admin-primary)] min-w-0`,
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: "flex items-start justify-between gap-2",
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex items-start gap-2.5 min-w-0",
														children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
															className: `w-9 h-9 shrink-0 rounded-full border ${borderCol} bg-[var(--admin-bg)] text-[var(--admin-text)] flex items-center justify-center font-bold text-[12px] tracking-tight`,
															children: initials
														}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
															className: "min-w-0",
															children: [
																/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																	className: "font-bold text-[12px] flex items-center gap-1.5 truncate",
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																		className: "truncate",
																		children: c.name || "Unnamed Contact"
																	}), c.starred && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Star, { className: "w-3 h-3 fill-amber-400 text-amber-400 shrink-0" })]
																}),
																/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																	className: "text-[12px] font-mono tabular-nums text-[var(--admin-text)] mt-0.5 flex items-center gap-1.5",
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Phone, { className: "w-3 h-3 shrink-0 text-emerald-400" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																		className: "truncate",
																		children: c.phoneNumber || c.cleanNumber || "No number"
																	})]
																}),
																Array.isArray(c.emails) && c.emails.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
																	className: `text-[11px] ${textMuted} flex items-center gap-1 truncate mt-0.5`,
																	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Mail, { className: "w-3 h-3 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
																		className: "truncate",
																		children: c.emails.join(", ")
																	})]
																})
															]
														})]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
														onClick: () => handleDeleteContact(c),
														title: "Delete this contact",
														className: `p-1.5 rounded-[8px] border ${borderCol} bg-[var(--admin-bg)] hover:bg-[var(--admin-card-hover)] text-[var(--admin-text-muted)] hover:text-red-400`,
														children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "w-3 h-3" })
													})]
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
													className: `pt-2 border-t ${borderCol} flex flex-wrap items-center justify-between gap-1.5 text-[11px]`,
													children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
														className: "flex flex-wrap items-center gap-1.5",
														children: [
															/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
																onClick: () => handleCopyNumber(c.phoneNumber || c.cleanNumber || ""),
																className: `px-2.5 py-1 rounded-[8px] border ${borderCol} text-[11px] inline-flex items-center gap-1 whitespace-nowrap cursor-pointer ${isCopied ? "bg-emerald-500/20 text-emerald-300 border-emerald-500/40" : btnSecondary}`,
																title: "Copy phone number",
																children: [isCopied ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "w-3 h-3 shrink-0" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Copy, { className: "w-3 h-3 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: isCopied ? "Copied!" : "Copy" })]
															}),
															cleanPhone && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("a", {
																href: `tel:${cleanPhone}`,
																className: `px-2.5 py-1 rounded-[8px] border ${borderCol} ${btnSecondary} inline-flex items-center gap-1 whitespace-nowrap`,
																title: "Call directly",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Phone, { className: "w-3 h-3 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Call" })]
															}),
															cleanPhone && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("a", {
																href: `https://wa.me/${cleanPhone.replace("+", "")}`,
																target: "_blank",
																rel: "noopener noreferrer",
																className: `px-2.5 py-1 rounded-[8px] border ${borderCol} ${btnSecondary} inline-flex items-center gap-1 whitespace-nowrap`,
																title: "Chat on WhatsApp",
																children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(MessageSquare, { className: "w-3 h-3 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "WA" })]
															})
														]
													}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
														className: `text-[10px] ${textMuted} truncate font-mono max-w-[130px]`,
														title: c.deviceModel || "Android",
														children: c.deviceModel || "Device"
													})]
												})]
											}, c.id);
										})
									})
								]
							})
						]
					})
				})]
			}),
			previewMedia && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 z-[2100] bg-[var(--admin-modal-backdrop)] backdrop-blur-xs flex items-center justify-center p-3 sm:p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: `max-w-lg w-full max-h-[90dvh] overflow-y-auto rounded-[14px] border ${borderCol} bg-[var(--admin-card)] text-[var(--admin-text)] p-3 sm:p-4 space-y-2.5 shadow-2xl`,
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center justify-between gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
							className: "font-bold truncate min-w-0",
							children: previewMedia.name || "Preview"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							onClick: () => setPreviewMedia(null),
							className: `${btnSecondary} shrink-0`,
							children: "Close"
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: `max-h-[70dvh] rounded-[12px] overflow-hidden flex items-center justify-center bg-[var(--admin-bg)] border ${borderCol}`,
						children: !resolvedPreviewUrl ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: `py-10 text-[12px] ${textMuted}`,
							children: "Loading photo..."
						}) : previewMedia.type === "video" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("video", {
							src: resolvedPreviewUrl,
							controls: true,
							autoPlay: true,
							className: "max-h-[68dvh] max-w-full w-auto rounded-[12px]"
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("img", {
							src: resolvedPreviewUrl,
							alt: previewMedia.name || "Preview",
							className: "max-h-[68dvh] max-w-full w-auto object-contain rounded-[12px]"
						})
					})]
				})
			}),
			confirmDialog && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 z-[2200] bg-[var(--admin-modal-backdrop)] backdrop-blur-xs flex items-center justify-center p-3 sm:p-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: `max-w-sm w-full max-h-[90dvh] overflow-y-auto rounded-[14px] border ${borderCol} bg-[var(--admin-card)] text-[var(--admin-text)] p-4 space-y-3 shadow-2xl`,
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "font-bold text-[13px]",
							children: "Confirm Action"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: `text-[12px] leading-relaxed ${textMuted}`,
							children: confirmDialog.message
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex flex-wrap justify-end gap-2 pt-1",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: () => setConfirmDialog(null),
								className: btnSecondary,
								children: "Cancel"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: async () => {
									const fn = confirmDialog.onConfirm;
									setConfirmDialog(null);
									await fn();
								},
								className: btnPrimary,
								children: "Confirm Delete"
							})]
						})
					]
				})
			})
		]
	});
};
//#endregion
export { AdminPanel };
