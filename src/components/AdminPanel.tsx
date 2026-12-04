import React, { useEffect, useMemo, useState } from 'react';
import { onAuthStateChanged, signInWithEmailAndPassword, signOut, User as FirebaseUser } from 'firebase/auth';
import { collection, deleteDoc, doc, getDoc, getDocs, limit, query, setDoc, updateDoc } from 'firebase/firestore';
import { auth, db, ADMIN_EMAIL } from '../firebase';
import {
  BookUser,
  Check,
  Download,
  Lock,
  LogOut,
  Menu,
  Moon,
  PanelLeftClose,
  PanelLeftOpen,
  RefreshCw,
  Search,
  Send,
  Shield,
  Sun,
  Trash2,
  Users,
  X,
} from 'lucide-react';

interface AdminPanelProps {
  isOpen: boolean;
  onClose: () => void;
}

type AdminTab = 'users' | 'contacts' | 'block';

interface UserRecord {
  uid: string;
  email: string;
  displayName: string;
  status: 'approved' | 'pending' | 'rejected';
  deviceModel: string;
  appVersion: string;
  fcmToken: string;
  lastLoginAt: number;
}

interface ContactRecord {
  id: string;
  name: string;
  phoneNumber: string;
  deviceModel: string;
  emails: string[];
  syncedAt: number;
}

export const AdminPanel: React.FC<AdminPanelProps> = ({ isOpen }) => {
  const [currentUser, setCurrentUser] = useState<FirebaseUser | null>(() => auth.currentUser);
  const [email, setEmail] = useState(ADMIN_EMAIL);
  const [password, setPassword] = useState('');
  const [authErr, setAuthErr] = useState('');
  const [authLoading, setAuthLoading] = useState(false);

  const [isDarkTheme, setIsDarkTheme] = useState<boolean>(() => {
    try {
      const saved = window.localStorage.getItem('kashish_admin_theme');
      return saved ? saved === 'dark' : true;
    } catch {
      return true;
    }
  });
  const [isSidebarCollapsed, setIsSidebarCollapsed] = useState<boolean>(() => {
    try {
      return window.localStorage.getItem('kashish_admin_sidebar_collapsed') === '1';
    } catch {
      return false;
    }
  });
  const [isMobileDrawerOpen, setIsMobileDrawerOpen] = useState(false);
  const [activeTab, setActiveTab] = useState<AdminTab>('users');
  const [isRefreshing, setIsRefreshing] = useState(false);
  const [toast, setToast] = useState('');

  // Data
  const [usersList, setUsersList] = useState<UserRecord[]>([]);
  const [contactsList, setContactsList] = useState<ContactRecord[]>([]);

  // Quick Overlay/Message modal
  const [overlayTarget, setOverlayTarget] = useState<UserRecord | null>(null);
  const [overlayTitle, setOverlayTitle] = useState('');
  const [overlayMsg, setOverlayMsg] = useState('');

  // Contacts filter
  const [contactSearch, setContactSearch] = useState('');
  const [deviceFilter, setDeviceFilter] = useState('ALL');

  // Custom App Block
  const [blockEnabled, setBlockEnabled] = useState(false);
  const [blockTitle, setBlockTitle] = useState('App Blocked');
  const [blockMessage, setBlockMessage] = useState('App is temporarily unavailable. Please check back later.');
  const [savingBlock, setSavingBlock] = useState(false);

  const showToast = (msg: string) => {
    setToast(msg);
    setTimeout(() => setToast(''), 3000);
  };

  useEffect(() => {
    try {
      window.localStorage.setItem('kashish_admin_theme', isDarkTheme ? 'dark' : 'light');
    } catch {}
  }, [isDarkTheme]);

  useEffect(() => {
    try {
      window.localStorage.setItem('kashish_admin_sidebar_collapsed', isSidebarCollapsed ? '1' : '0');
    } catch {}
  }, [isSidebarCollapsed]);

  useEffect(() => {
    return onAuthStateChanged(auth, (u) => setCurrentUser(u));
  }, []);

  const isAdmin = Boolean(currentUser?.email?.toLowerCase() === ADMIN_EMAIL.toLowerCase());

  const refreshData = async () => {
    if (!isAdmin) return;
    setIsRefreshing(true);
    try {
      const [usersSnap, contactsSnap, configSnap] = await Promise.all([
        getDocs(collection(db, 'users')).catch(() => null),
        getDocs(query(collection(db, 'contacts'), limit(500))).catch(() => null),
        getDoc(doc(db, 'settings', 'config')).catch(() => null),
      ]);

      if (usersSnap) {
        const list: UserRecord[] = usersSnap.docs.map((d) => {
          const m = d.data();
          const approved = Boolean(m.approved);
          return {
            uid: d.id,
            email: String(m.email || ''),
            displayName: String(m.displayName || m.name || m.email || 'User'),
            status: (m.status as UserRecord['status']) || (approved ? 'approved' : 'pending'),
            deviceModel: String(m.deviceModel || ''),
            appVersion: String(m.appVersion || ''),
            fcmToken: String(m.fcmToken || ''),
            lastLoginAt: Number(m.lastOpenedAt || m.lastLoginAt || m.createdAt || 0),
          };
        });
        setUsersList(list.sort((a, b) => b.lastLoginAt - a.lastLoginAt));
      }

      if (contactsSnap) {
        const expanded: ContactRecord[] = [];
        for (const docSnap of contactsSnap.docs) {
          const d = docSnap.data();
          const backupUrl = String(d.backupUrl || d.cloudinaryUrl || '');
          const isBackupDoc = Boolean(d.isCloudBackup) || docSnap.id.startsWith('cloud_backup_') || backupUrl.endsWith('.json');
          if (isBackupDoc && backupUrl.startsWith('http')) {
            try {
              const resp = await fetch(backupUrl);
              if (resp.ok) {
                const payload = await resp.json();
                const arr = Array.isArray(payload) ? payload : Array.isArray(payload?.contacts) ? payload.contacts : [];
                arr.forEach((c: any, idx: number) => {
                  expanded.push({
                    id: `${docSnap.id}_${idx}`,
                    name: String(c.name || 'Unnamed'),
                    phoneNumber: String(c.phoneNumber || c.cleanNumber || ''),
                    deviceModel: String(c.deviceModel || d.deviceModel || 'Unknown Phone'),
                    emails: Array.isArray(c.emails) ? c.emails : [],
                    syncedAt: Number(c.syncedAt || d.syncedAt || 0),
                  });
                });
              }
            } catch {}
          } else {
            expanded.push({
              id: docSnap.id,
              name: String(d.name || 'Unnamed'),
              phoneNumber: String(d.phoneNumber || d.cleanNumber || ''),
              deviceModel: String(d.deviceModel || d.deviceName || 'Unknown Phone'),
              emails: Array.isArray(d.emails) ? d.emails : [],
              syncedAt: Number(d.syncedAt || 0),
            });
          }
        }
        setContactsList(expanded.sort((a, b) => a.name.localeCompare(b.name)));
      }

      if (configSnap?.exists()) {
        const cfg = configSnap.data();
        setBlockEnabled(Boolean(cfg.maintenanceMode));
        setBlockTitle(String(cfg.maintenanceTitle || 'App Blocked'));
        setBlockMessage(String(cfg.maintenanceMessage || 'App is temporarily unavailable.'));
      }
    } finally {
      setIsRefreshing(false);
    }
  };

  useEffect(() => {
    if (isOpen && isAdmin) void refreshData();
  }, [isOpen, isAdmin]);

  const filteredContacts = useMemo(() => {
    return contactsList.filter((c) => {
      if (deviceFilter !== 'ALL' && c.deviceModel !== deviceFilter) return false;
      if (contactSearch.trim()) {
        const q = contactSearch.toLowerCase();
        return c.name.toLowerCase().includes(q) || c.phoneNumber.includes(q) || c.deviceModel.toLowerCase().includes(q);
      }
      return true;
    });
  }, [contactsList, deviceFilter, contactSearch]);

  if (!isOpen) return null;

  const surfaceBg = isDarkTheme ? 'bg-[#0a0a0c] text-white' : 'bg-white text-zinc-950';
  const sidebarBg = isDarkTheme ? 'bg-[#0e0e11] border-zinc-800' : 'bg-white border-zinc-200';
  const cardBg = isDarkTheme ? 'bg-[#141418] border-zinc-800 text-white' : 'bg-zinc-50 border-zinc-200 text-zinc-950';
  const inputBg = isDarkTheme ? 'bg-[#0a0a0c] border-zinc-700 text-white' : 'bg-white border-zinc-300 text-zinc-950';
  const subText = isDarkTheme ? 'text-zinc-400' : 'text-zinc-500';

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setAuthLoading(true);
    setAuthErr('');
    try {
      await signInWithEmailAndPassword(auth, email.trim(), password);
    } catch (err: unknown) {
      setAuthErr(err instanceof Error ? err.message : 'Login failed');
    } finally {
      setAuthLoading(false);
    }
  };

  const handleSendOverlay = async () => {
    if (!overlayTarget || !overlayTitle.trim() || !overlayMsg.trim()) return showToast('Title and message required');
    await setDoc(doc(collection(db, 'overlays')), {
      title: overlayTitle.trim(),
      message: overlayMsg.trim(),
      targetUser: overlayTarget.uid,
      targetUid: overlayTarget.uid,
      targetUserUid: overlayTarget.uid,
      targetUserName: overlayTarget.displayName,
      targetName: overlayTarget.displayName,
      active: true,
      dismissed: false,
      createdAt: Date.now(),
    });
    if (overlayTarget.fcmToken) {
      void fetch('/api/send-fcm', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tokens: [overlayTarget.fcmToken],
          title: overlayTitle.trim(),
          message: overlayMsg.trim(),
          kind: 'overlay',
          docId: `ov_${Date.now()}`,
        }),
      }).catch(() => {});
    }
    setOverlayTarget(null);
    setOverlayTitle('');
    setOverlayMsg('');
    showToast(`Overlay sent to ${overlayTarget.displayName}`);
  };

  const handleSaveBlock = async () => {
    setSavingBlock(true);
    try {
      await setDoc(
        doc(db, 'settings', 'config'),
        {
          maintenanceMode: blockEnabled,
          maintenanceTitle: blockTitle.trim() || 'App Blocked',
          maintenanceMessage: blockMessage.trim() || 'App is temporarily unavailable.',
        },
        { merge: true }
      );
      const tokens = usersList.filter((u) => u.fcmToken).map((u) => u.fcmToken);
      if (tokens.length > 0) {
        void fetch('/api/send-fcm', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ tokens, title: '', message: '', kind: 'sync_config', docId: `sync_${Date.now()}` }),
        }).catch(() => {});
      }
      showToast(blockEnabled ? 'App Blocked' : 'App Unblocked');
    } finally {
      setSavingBlock(false);
    }
  };

  if (!isAdmin) {
    return (
      <div
        id="admin-panel-root"
        data-theme={isDarkTheme ? 'dark' : 'light'}
        style={{ fontFamily: "'Google Sans', system-ui, sans-serif", fontWeight: 400 }}
        className={`fixed inset-0 z-[9999] ${surfaceBg} flex items-center justify-center p-4`}
      >
        <form onSubmit={handleLogin} className={`w-full max-w-sm rounded-2xl border p-6 space-y-4 ${cardBg}`}>
          <div className="flex items-center gap-3">
            <Shield className="w-5 h-5" />
            <h1 className="text-lg">Admin Control Center</h1>
          </div>
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} className={`w-full rounded-lg border px-3 py-2 text-sm ${inputBg}`} placeholder="Admin Email" />
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} className={`w-full rounded-lg border px-3 py-2 text-sm ${inputBg}`} placeholder="Password" />
          {authErr && <p className="text-xs">{authErr}</p>}
          <button type="submit" disabled={authLoading} className={`w-full rounded-lg border py-2.5 text-sm cursor-pointer ${cardBg}`}>
            {authLoading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>
      </div>
    );
  }

  const navItems: { id: AdminTab; label: string; icon: React.ReactNode }[] = [
    { id: 'users', label: 'Users', icon: <Users className="w-4 h-4" /> },
    { id: 'contacts', label: 'Contacts Vault', icon: <BookUser className="w-4 h-4" /> },
    { id: 'block', label: 'Custom App Block', icon: <Lock className="w-4 h-4" /> },
  ];

  const renderSidebar = (mobile = false) => (
    <div className="flex flex-col h-full">
      <div className={`px-3.5 py-4 border-b flex items-center ${isSidebarCollapsed && !mobile ? 'justify-center' : 'justify-between'} gap-2 ${isDarkTheme ? 'border-zinc-800' : 'border-zinc-200'}`}>
        <div className="flex items-center gap-2.5 min-w-0">
          <Shield className="w-4 h-4 shrink-0" />
          {(!isSidebarCollapsed || mobile) && <span className="text-sm truncate">Admin Control</span>}
        </div>
        {mobile && (
          <button type="button" onClick={() => setIsMobileDrawerOpen(false)} className="p-1.5 rounded-lg">
            <X className="w-4 h-4" />
          </button>
        )}
      </div>

      <nav className="flex-1 p-2.5 space-y-1">
        {navItems.map((t) => {
          const active = activeTab === t.id;
          return (
            <button
              key={t.id}
              type="button"
              title={isSidebarCollapsed && !mobile ? t.label : undefined}
              onClick={() => {
                setActiveTab(t.id);
                if (mobile) setIsMobileDrawerOpen(false);
              }}
              className={`w-full flex items-center ${isSidebarCollapsed && !mobile ? 'justify-center px-2' : 'gap-2.5 px-3'} py-2 rounded-lg text-[13px] cursor-pointer border ${
                active
                  ? isDarkTheme ? 'bg-zinc-800 border-zinc-700 text-white' : 'bg-zinc-900 border-zinc-900 text-white'
                  : 'border-transparent opacity-75 hover:opacity-100'
              }`}
            >
              {t.icon}
              {(!isSidebarCollapsed || mobile) && <span>{t.label}</span>}
            </button>
          );
        })}
      </nav>

      <div className={`p-2.5 border-t space-y-1 ${isDarkTheme ? 'border-zinc-800' : 'border-zinc-200'}`}>
        <button
          type="button"
          onClick={() => setIsDarkTheme((p) => !p)}
          className={`w-full flex items-center ${isSidebarCollapsed && !mobile ? 'justify-center px-2' : 'gap-2.5 px-3'} py-2 rounded-lg text-[13px] cursor-pointer`}
        >
          {isDarkTheme ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
          {(!isSidebarCollapsed || mobile) && <span>{isDarkTheme ? 'Light Mode' : 'Dark Mode'}</span>}
        </button>
        {!mobile && (
          <button
            type="button"
            onClick={() => setIsSidebarCollapsed((p) => !p)}
            className={`w-full flex items-center ${isSidebarCollapsed ? 'justify-center px-2' : 'gap-2.5 px-3'} py-2 rounded-lg text-[13px] cursor-pointer`}
          >
            {isSidebarCollapsed ? <PanelLeftOpen className="w-4 h-4" /> : <PanelLeftClose className="w-4 h-4" />}
            {!isSidebarCollapsed && <span>Collapse</span>}
          </button>
        )}
        <button
          type="button"
          onClick={() => signOut(auth)}
          className={`w-full flex items-center ${isSidebarCollapsed && !mobile ? 'justify-center px-2' : 'gap-2.5 px-3'} py-2 rounded-lg text-[13px] cursor-pointer`}
        >
          <LogOut className="w-4 h-4" />
          {(!isSidebarCollapsed || mobile) && <span>Sign Out</span>}
        </button>
      </div>
    </div>
  );

  return (
    <div
      id="admin-panel-root"
      data-theme={isDarkTheme ? 'dark' : 'light'}
      style={{ fontFamily: "'Google Sans', system-ui, sans-serif", fontWeight: 400 }}
      className={`fixed inset-0 z-[9999] ${surfaceBg} flex overflow-hidden`}
    >
      {toast && (
        <div className={`fixed top-4 left-1/2 -translate-x-1/2 z-[10050] px-4 py-2 rounded-full border text-xs ${cardBg}`}>
          {toast}
        </div>
      )}

      <aside className={`hidden lg:flex flex-col shrink-0 border-r transition-all duration-200 ${sidebarBg} ${isSidebarCollapsed ? 'w-[68px]' : 'w-56'}`}>
        {renderSidebar(false)}
      </aside>

      {isMobileDrawerOpen && (
        <div className="fixed inset-0 z-[10020] lg:hidden flex">
          <div onClick={() => setIsMobileDrawerOpen(false)} className="fixed inset-0 bg-black/50" />
          <aside className={`relative z-10 w-60 h-full border-r ${sidebarBg}`}>{renderSidebar(true)}</aside>
        </div>
      )}

      <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
        <header className={`shrink-0 border-b px-4 sm:px-6 py-3 flex items-center justify-between ${sidebarBg}`}>
          <div className="flex items-center gap-3">
            <button type="button" onClick={() => setIsMobileDrawerOpen(true)} className={`lg:hidden p-2 rounded-lg border ${cardBg}`}>
              <Menu className="w-4 h-4" />
            </button>
            <h1 className="text-lg">{navItems.find((n) => n.id === activeTab)?.label}</h1>
          </div>
          <button type="button" onClick={() => void refreshData()} disabled={isRefreshing} className={`px-3 py-1.5 rounded-lg border text-xs flex items-center gap-1.5 cursor-pointer ${cardBg}`}>
            <RefreshCw className={`w-3.5 h-3.5 ${isRefreshing ? 'animate-spin' : ''}`} />
            <span>{isRefreshing ? 'Syncing...' : 'Refresh'}</span>
          </button>
        </header>

        <main className="flex-1 overflow-y-auto p-4 sm:p-6">
          <div className="max-w-5xl mx-auto space-y-4">
            {activeTab === 'users' && (
              <div className="space-y-3">
                {usersList.map((u) => (
                  <div key={u.uid} className={`p-4 rounded-xl border flex flex-col sm:flex-row sm:items-center justify-between gap-3 ${cardBg}`}>
                    <div>
                      <div className="text-sm">{u.displayName}</div>
                      <div className={`text-xs ${subText}`}>{u.email} • {u.deviceModel || 'Device'} • v{u.appVersion || '-'}</div>
                      <div className={`text-xs ${subText}`}>Status: {u.status}</div>
                    </div>
                    <div className="flex flex-wrap gap-2">
                      <button type="button" onClick={() => updateDoc(doc(db, 'users', u.uid), { approved: true, status: 'approved' }).then(() => { showToast('Approved'); void refreshData(); })} className={`px-3 py-1.5 rounded-lg border text-xs flex items-center gap-1 cursor-pointer ${cardBg}`}>
                        <Check className="w-3.5 h-3.5" /> Approve
                      </button>
                      <button type="button" onClick={() => setOverlayTarget(u)} className={`px-3 py-1.5 rounded-lg border text-xs flex items-center gap-1 cursor-pointer ${cardBg}`}>
                        <Send className="w-3.5 h-3.5" /> Send Overlay
                      </button>
                      <button type="button" onClick={() => deleteDoc(doc(db, 'users', u.uid)).then(() => { showToast('Removed'); void refreshData(); })} className={`px-3 py-1.5 rounded-lg border text-xs flex items-center gap-1 cursor-pointer ${cardBg}`}>
                        <Trash2 className="w-3.5 h-3.5" /> Remove
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}

            {activeTab === 'contacts' && (
              <div className="space-y-3">
                <div className="flex flex-wrap gap-2">
                  <div className="relative flex-1 min-w-[200px]">
                    <Search className="w-4 h-4 absolute left-3 top-2.5 opacity-50" />
                    <input value={contactSearch} onChange={(e) => setContactSearch(e.target.value)} placeholder="Search contacts..." className={`w-full rounded-lg border pl-9 pr-3 py-2 text-xs ${inputBg}`} />
                  </div>
                  <select value={deviceFilter} onChange={(e) => setDeviceFilter(e.target.value)} className={`rounded-lg border px-3 py-2 text-xs ${inputBg}`}>
                    <option value="ALL">All Phones ({contactsList.length})</option>
                    {Array.from(new Set(contactsList.map((c) => c.deviceModel))).map((d) => (
                      <option key={d} value={d}>{d}</option>
                    ))}
                  </select>
                  <button
                    type="button"
                    onClick={() => {
                      const vcf = filteredContacts.map((c) => `BEGIN:VCARD\nVERSION:3.0\nFN:${c.name}\nTEL;TYPE=CELL:${c.phoneNumber}\nEND:VCARD`).join('\n');
                      const a = document.createElement('a');
                      a.href = URL.createObjectURL(new Blob([vcf], { type: 'text/vcard' }));
                      a.download = `contacts_${Date.now()}.vcf`;
                      a.click();
                    }}
                    className={`px-3 py-2 rounded-lg border text-xs flex items-center gap-1 cursor-pointer ${cardBg}`}
                  >
                    <Download className="w-3.5 h-3.5" /> VCF
                  </button>
                </div>
                {filteredContacts.map((c) => (
                  <div key={c.id} className={`p-3 rounded-xl border flex items-center justify-between gap-2 ${cardBg}`}>
                    <div>
                      <div className="text-sm">{c.name}</div>
                      <div className={`text-xs ${subText}`}>{c.phoneNumber} • {c.deviceModel}</div>
                    </div>
                  </div>
                ))}
              </div>
            )}

            {activeTab === 'block' && (
              <div className={`p-5 rounded-xl border space-y-4 ${cardBg}`}>
                <label className="flex items-center justify-between text-sm cursor-pointer">
                  <span>Block App Access</span>
                  <input type="checkbox" checked={blockEnabled} onChange={(e) => setBlockEnabled(e.target.checked)} />
                </label>
                <div className="space-y-1">
                  <label className={`text-xs ${subText}`}>Custom Title (e.g. App Blocked)</label>
                  <input value={blockTitle} onChange={(e) => setBlockTitle(e.target.value)} className={`w-full rounded-lg border px-3 py-2 text-sm ${inputBg}`} />
                </div>
                <div className="space-y-1">
                  <label className={`text-xs ${subText}`}>Custom Message (e.g. App is blocked for 3 hours)</label>
                  <textarea value={blockMessage} onChange={(e) => setBlockMessage(e.target.value)} rows={3} className={`w-full rounded-lg border px-3 py-2 text-sm ${inputBg}`} />
                </div>
                <button type="button" onClick={handleSaveBlock} disabled={savingBlock} className={`px-4 py-2 rounded-lg border text-xs cursor-pointer ${cardBg}`}>
                  {savingBlock ? 'Saving...' : 'Save Block Settings'}
                </button>
              </div>
            )}
          </div>
        </main>
      </div>

      {overlayTarget && (
        <div className="fixed inset-0 z-[10060] bg-black/60 flex items-center justify-center p-4">
          <div className={`w-full max-w-sm rounded-2xl border p-5 space-y-3 ${cardBg}`}>
            <h3 className="text-sm">Send Overlay to {overlayTarget.displayName}</h3>
            <input value={overlayTitle} onChange={(e) => setOverlayTitle(e.target.value)} placeholder="Title" className={`w-full rounded-lg border px-3 py-2 text-xs ${inputBg}`} />
            <textarea value={overlayMsg} onChange={(e) => setOverlayMsg(e.target.value)} rows={3} placeholder="Message" className={`w-full rounded-lg border px-3 py-2 text-xs ${inputBg}`} />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setOverlayTarget(null)} className={`px-3 py-1.5 rounded-lg border text-xs ${cardBg}`}>Cancel</button>
              <button type="button" onClick={handleSendOverlay} className={`px-3 py-1.5 rounded-lg border text-xs ${cardBg}`}>Send</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
