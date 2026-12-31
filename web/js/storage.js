// Triple-backed durable persistence (localStorage + IndexedDB + 10-year Cookie for playerId)
// so refreshing Safari, closing tabs, or restarting an iPhone never wipes PB or player identity.

const STORAGE_KEY = "flappytron_web_v1";
const COOKIE_PID = "ft_pid";
const IDB_NAME = "FlappyTronDB";
const IDB_STORE = "kv";
const IDB_KEY = "state";
const DEFAULT_SKIN_ID = "classic";
const DEFAULT_DECK_ID = "default_science";

const DEFAULT_STATE = () => ({
  playerId: "",
  playerName: "",
  highScore: 0,
  hardHighScore: 0,
  eligibleNormalHighScore: 0,
  eligibleHardHighScore: 0,
  lastUploadedLeaderboardScore: 0,
  lastUploadedHardLeaderboardScore: 0,
  lastUploadTimestampMs: 0,
  hardModeEnabled: false,
  selectedBirdSkinId: DEFAULT_SKIN_ID,
  hatchedSkinIds: [DEFAULT_SKIN_ID],
  uiThemeId: "classic",
  graphicsQualityId: "normal",
  mirrorModeEnabled: false,
  sfxVolumeStateIndex: 3,
  musicVolumeStateIndex: 3,
  customFlashcardsJson: "[]",
  activeFlashcardDeckId: DEFAULT_DECK_ID,
  localLeaderboardJson: "{}",
  localHardLeaderboardJson: "{}",
});

let state = DEFAULT_STATE();
let idbHandle = null;

function generatePlayerId() {
  const bytes = new Uint8Array(16);
  if (globalThis.crypto && globalThis.crypto.getRandomValues) {
    globalThis.crypto.getRandomValues(bytes);
  } else {
    for (let i = 0; i < 16; i++) bytes[i] = Math.floor(Math.random() * 256);
  }
  return Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("");
}

function readCookie(name) {
  try {
    const parts = document.cookie.split(";");
    for (const part of parts) {
      const [k, ...rest] = part.trim().split("=");
      if (k === name) return decodeURIComponent(rest.join("="));
    }
  } catch {
    // Ignore cookie errors (e.g. file://)
  }
  return "";
}

function writeCookie(name, value) {
  try {
    const maxAge = 60 * 60 * 24 * 365 * 10;
    document.cookie = `${name}=${encodeURIComponent(value)}; max-age=${maxAge}; path=/; SameSite=Lax`;
  } catch {
    // Ignore cookie errors
  }
}

function openIdb() {
  return new Promise((resolve) => {
    try {
      if (!globalThis.indexedDB) return resolve(null);
      const req = indexedDB.open(IDB_NAME, 1);
      req.onupgradeneeded = () => {
        const db = req.result;
        if (!db.objectStoreNames.contains(IDB_STORE)) {
          db.createObjectStore(IDB_STORE);
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => resolve(null);
    } catch {
      resolve(null);
    }
  });
}

function idbGet(db, key) {
  return new Promise((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE, "readonly");
      const req = tx.objectStore(IDB_STORE).get(key);
      req.onsuccess = () => resolve(req.result || null);
      req.onerror = () => resolve(null);
    } catch {
      resolve(null);
    }
  });
}

function idbSet(db, key, val) {
  return new Promise((resolve) => {
    try {
      const tx = db.transaction(IDB_STORE, "readwrite");
      tx.objectStore(IDB_STORE).put(val, key);
      tx.oncomplete = () => resolve(true);
      tx.onerror = () => resolve(false);
    } catch {
      resolve(false);
    }
  });
}

function readLocalStorage() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function writeLocalStorage(data) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
  } catch {
    // Ignore quota errors
  }
}

function mergeState(primary, secondary) {
  const base = DEFAULT_STATE();
  const a = primary && typeof primary === "object" ? primary : {};
  const b = secondary && typeof secondary === "object" ? secondary : {};
  const merged = { ...base, ...b, ...a };
  // Never downgrade progress when merging recovered stores
  merged.highScore = Math.max(a.highScore || 0, b.highScore || 0);
  merged.hardHighScore = Math.max(a.hardHighScore || 0, b.hardHighScore || 0);
  merged.eligibleNormalHighScore = Math.max(a.eligibleNormalHighScore || 0, b.eligibleNormalHighScore || 0);
  merged.eligibleHardHighScore = Math.max(a.eligibleHardHighScore || 0, b.eligibleHardHighScore || 0);
  merged.lastUploadedLeaderboardScore = Math.max(a.lastUploadedLeaderboardScore || 0, b.lastUploadedLeaderboardScore || 0);
  merged.lastUploadedHardLeaderboardScore = Math.max(a.lastUploadedHardLeaderboardScore || 0, b.lastUploadedHardLeaderboardScore || 0);
  merged.lastUploadTimestampMs = Math.max(a.lastUploadTimestampMs || 0, b.lastUploadTimestampMs || 0);
  const hatchedSet = new Set([
    DEFAULT_SKIN_ID,
    ...(Array.isArray(a.hatchedSkinIds) ? a.hatchedSkinIds : []),
    ...(Array.isArray(b.hatchedSkinIds) ? b.hatchedSkinIds : []),
  ]);
  merged.hatchedSkinIds = Array.from(hatchedSet);
  merged.playerId = a.playerId || b.playerId || "";
  merged.playerName = a.playerName || b.playerName || "";
  return merged;
}

function persist() {
  writeLocalStorage(state);
  if (state.playerId) writeCookie(COOKIE_PID, state.playerId);
  if (idbHandle) idbSet(idbHandle, IDB_KEY, state);
}

export async function initStorage() {
  try {
    navigator.storage?.persist?.().catch(() => {});
  } catch {
    // Ignore
  }
  const lsData = readLocalStorage();
  const cookiePid = readCookie(COOKIE_PID);
  idbHandle = await openIdb();
  const idbData = idbHandle ? await idbGet(idbHandle, IDB_KEY) : null;

  state = mergeState(lsData, idbData);
  if (!state.playerId && cookiePid && /^[a-f0-9]{16,64}$/i.test(cookiePid)) {
    state.playerId = cookiePid;
  }
  if (!state.playerId) {
    state.playerId = generatePlayerId();
  }
  persist();
  return state;
}

export const GamePreferences = {
  DEFAULT_FLASHCARD_DECK_ID: DEFAULT_DECK_ID,
  DEFAULT_SKIN_ID,
  get playerId() {
    if (!state.playerId) {
      state.playerId = readCookie(COOKIE_PID) || generatePlayerId();
      persist();
    }
    return state.playerId;
  },
  get playerName() { return state.playerName || ""; },
  set playerName(v) { state.playerName = v || ""; persist(); },

  get highScore() { return state.highScore | 0; },
  set highScore(v) { state.highScore = Math.max(0, v | 0); persist(); },

  get hardHighScore() { return state.hardHighScore | 0; },
  set hardHighScore(v) { state.hardHighScore = Math.max(0, v | 0); persist(); },

  get eligibleNormalHighScore() { return state.eligibleNormalHighScore | 0; },
  set eligibleNormalHighScore(v) { state.eligibleNormalHighScore = Math.max(0, v | 0); persist(); },

  get eligibleHardHighScore() { return state.eligibleHardHighScore | 0; },
  set eligibleHardHighScore(v) { state.eligibleHardHighScore = Math.max(0, v | 0); persist(); },

  get lastUploadedLeaderboardScore() { return state.lastUploadedLeaderboardScore | 0; },
  set lastUploadedLeaderboardScore(v) { state.lastUploadedLeaderboardScore = Math.max(0, v | 0); persist(); },

  get lastUploadedHardLeaderboardScore() { return state.lastUploadedHardLeaderboardScore | 0; },
  set lastUploadedHardLeaderboardScore(v) { state.lastUploadedHardLeaderboardScore = Math.max(0, v | 0); persist(); },

  get lastUploadTimestampMs() { return Number(state.lastUploadTimestampMs) || 0; },
  set lastUploadTimestampMs(v) { state.lastUploadTimestampMs = Math.max(0, Number(v) || 0); persist(); },

  get hardModeEnabled() { return !!state.hardModeEnabled; },
  set hardModeEnabled(v) { state.hardModeEnabled = !!v; persist(); },

  get selectedBirdSkinId() { return state.selectedBirdSkinId || DEFAULT_SKIN_ID; },
  set selectedBirdSkinId(v) { state.selectedBirdSkinId = v || DEFAULT_SKIN_ID; persist(); },

  get hatchedSkinIds() { return new Set(state.hatchedSkinIds || [DEFAULT_SKIN_ID]); },
  set hatchedSkinIds(setOrArr) {
    const s = new Set([DEFAULT_SKIN_ID, ...(setOrArr || [])]);
    state.hatchedSkinIds = Array.from(s);
    persist();
  },

  get uiThemeId() { return state.uiThemeId || "classic"; },
  set uiThemeId(v) { state.uiThemeId = v || "classic"; persist(); },

  get graphicsQualityId() { return state.graphicsQualityId || "normal"; },
  set graphicsQualityId(v) { state.graphicsQualityId = v || "normal"; persist(); },

  get mirrorModeEnabled() { return !!state.mirrorModeEnabled; },
  set mirrorModeEnabled(v) { state.mirrorModeEnabled = !!v; persist(); },

  get sfxVolumeStateIndex() { return Math.min(3, Math.max(0, state.sfxVolumeStateIndex ?? 3)); },
  set sfxVolumeStateIndex(v) { state.sfxVolumeStateIndex = Math.min(3, Math.max(0, v | 0)); persist(); },

  get musicVolumeStateIndex() { return Math.min(3, Math.max(0, state.musicVolumeStateIndex ?? 3)); },
  set musicVolumeStateIndex(v) { state.musicVolumeStateIndex = Math.min(3, Math.max(0, v | 0)); persist(); },

  get customFlashcardsJson() { return state.customFlashcardsJson || "[]"; },
  set customFlashcardsJson(v) { state.customFlashcardsJson = v || "[]"; persist(); },

  get activeFlashcardDeckId() { return state.activeFlashcardDeckId || DEFAULT_DECK_ID; },
  set activeFlashcardDeckId(v) { state.activeFlashcardDeckId = v || DEFAULT_DECK_ID; persist(); },

  get localLeaderboardJson() { return state.localLeaderboardJson || "{}"; },
  set localLeaderboardJson(v) { state.localLeaderboardJson = v || "{}"; persist(); },

  get localHardLeaderboardJson() { return state.localHardLeaderboardJson || "{}"; },
  set localHardLeaderboardJson(v) { state.localHardLeaderboardJson = v || "{}"; },
};
