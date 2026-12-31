// Connected to the SAME live Firebase Realtime Database as FlappyTron Mobile (Android)
// with triple-backed durable playerId, unique case-insensitive username reservation,
// monotonic score enforcement, and a 15s anti-spam upload cooldown.

export const FIREBASE_DB_URL = "https://flappytron-50ea1-default-rtdb.asia-southeast1.firebasedatabase.app";
export const MAX_NAME_LENGTH = 15;
const UPLOAD_COOLDOWN_MS = 15_000;

export function sanitizePlayerName(raw) {
  return String(raw || "")
    .replace(/[^A-Za-z0-9]/g, "")
    .slice(0, MAX_NAME_LENGTH);
}

export function isValidPlayerName(name) {
  return /^[A-Za-z0-9]{1,15}$/.test(name);
}

function parseSingleEntry(playerId, obj) {
  if (!obj || typeof obj !== "object") return null;
  const name = sanitizePlayerName(obj.name || "");
  const score = Number(obj.score) | 0;
  const updatedAt = Number(obj.updatedAt) || 0;
  if (!name || score <= 0) return null;
  return { playerId, name, score, updatedAt };
}

function parseEntriesObject(root) {
  if (!root || typeof root !== "object") return [];
  const list = [];
  for (const [playerId, obj] of Object.entries(root)) {
    const entry = parseSingleEntry(playerId, obj);
    if (entry) list.push(entry);
  }
  list.sort((a, b) => (b.score - a.score) || (a.updatedAt - b.updatedAt));
  return list;
}

async function httpGetJson(url) {
  const res = await fetch(url, { method: "GET", cache: "no-store" });
  if (!res.ok) {
    const err = new Error(`HTTP ${res.status}`);
    err.status = res.status;
    throw err;
  }
  return res.json();
}

async function httpPutJson(url, bodyObj) {
  const res = await fetch(url, {
    method: "PUT",
    headers: { "Content-Type": "application/json; charset=UTF-8" },
    body: JSON.stringify(bodyObj),
  });
  if (!res.ok) {
    const err = new Error(`HTTP ${res.status}`);
    err.status = res.status;
    throw err;
  }
  return res.json();
}

export class LeaderboardRepository {
  constructor(preferences) {
    this.prefs = preferences;
  }

  async syncCurrentPlayerFromCloud() {
    try {
      const playerId = this.prefs.playerId;
      const [normalObj, hardObj] = await Promise.all([
        httpGetJson(`${FIREBASE_DB_URL}/leaderboard/${playerId}.json`),
        httpGetJson(`${FIREBASE_DB_URL}/leaderboard_hard/${playerId}.json`),
      ]);
      const normalEntry = parseSingleEntry(playerId, normalObj);
      const hardEntry = parseSingleEntry(playerId, hardObj);

      const normalScore = normalEntry?.score || 0;
      const hardScore = hardEntry?.score || 0;
      this.prefs.lastUploadedLeaderboardScore = normalScore;
      this.prefs.lastUploadedHardLeaderboardScore = hardScore;
      if (normalScore > this.prefs.highScore) this.prefs.highScore = normalScore;
      if (hardScore > this.prefs.hardHighScore) this.prefs.hardHighScore = hardScore;
      if (normalScore > this.prefs.eligibleNormalHighScore) this.prefs.eligibleNormalHighScore = normalScore;
      if (hardScore > this.prefs.eligibleHardHighScore) this.prefs.eligibleHardHighScore = hardScore;

      const recoveredName = normalEntry?.name || hardEntry?.name || null;
      if (!this.prefs.playerName && recoveredName) {
        this.prefs.playerName = recoveredName;
      }
      return { normalScore, hardScore, playerName: recoveredName };
    } catch {
      return null;
    }
  }

  async fetchTopScores(isHardMode = false, limit = 50) {
    const node = isHardMode ? "leaderboard_hard" : "leaderboard";
    const localRaw = isHardMode ? this.prefs.localHardLeaderboardJson : this.prefs.localLeaderboardJson;

    try {
      const url = `${FIREBASE_DB_URL}/${node}.json?orderBy=%22score%22&limitToLast=${limit}`;
      const data = await httpGetJson(url);
      const entries = parseEntriesObject(data).slice(0, limit);
      const myEntry = entries.find((e) => e.playerId === this.prefs.playerId);
      if (isHardMode) {
        if (myEntry) this.prefs.lastUploadedHardLeaderboardScore = myEntry.score;
        else if (entries.length < limit) this.prefs.lastUploadedHardLeaderboardScore = 0;
      } else {
        if (myEntry) this.prefs.lastUploadedLeaderboardScore = myEntry.score;
        else if (entries.length < limit) this.prefs.lastUploadedLeaderboardScore = 0;
      }
      // Cache locally for offline viewing
      if (data && typeof data === "object") {
        if (isHardMode) this.prefs.localHardLeaderboardJson = JSON.stringify(data);
        else this.prefs.localLeaderboardJson = JSON.stringify(data);
      }
      return { entries, isGlobalCloud: true, errorMessage: null };
    } catch {
      let cached = {};
      try { cached = JSON.parse(localRaw || "{}"); } catch {}
      return {
        entries: parseEntriesObject(cached).slice(0, limit),
        isGlobalCloud: false,
        errorMessage: "Offline — showing cached scores",
      };
    }
  }

  async uploadPersonalBest(rawName, score, isHardMode = false) {
    const cleanName = sanitizePlayerName(rawName);
    if (!isValidPlayerName(cleanName)) {
      throw new Error("Name must be 1–15 letters or numbers only.");
    }
    if ((score | 0) <= 0) {
      throw new Error("Score must be greater than 0 to upload.");
    }

    const lastUploaded = isHardMode
      ? this.prefs.lastUploadedHardLeaderboardScore
      : this.prefs.lastUploadedLeaderboardScore;
    if (score <= lastUploaded) {
      throw new Error(`Your leaderboard score (${lastUploaded}) is already higher!`);
    }

    const now = Date.now();
    const waitMs = UPLOAD_COOLDOWN_MS - (now - this.prefs.lastUploadTimestampMs);
    if (waitMs > 0) {
      throw new Error(`Please wait ${Math.ceil(waitMs / 1000)}s before uploading again.`);
    }

    const playerId = this.prefs.playerId;
    const nameKey = cleanName.toLowerCase();
    const node = isHardMode ? "leaderboard_hard" : "leaderboard";

    // Step 1: Reserve / verify unique case-insensitive username at /usernames/<lowercaseName>
    try {
      const existingOwner = await httpGetJson(`${FIREBASE_DB_URL}/usernames/${nameKey}.json`);
      if (existingOwner && existingOwner !== playerId) {
        throw new Error(`Name "${cleanName}" is already taken! Try another.`);
      }
      if (!existingOwner) {
        await httpPutJson(`${FIREBASE_DB_URL}/usernames/${nameKey}.json`, playerId);
      }
    } catch (err) {
      if (err.status === 401 || err.status === 403 || /already taken/i.test(err.message)) {
        throw new Error(`Name "${cleanName}" is already taken! Try another.`);
      }
      throw new Error("Upload failed. Check your internet connection.");
    }

    // Step 2: Write/replace player's score entry on the chosen mode leaderboard
    try {
      await httpPutJson(`${FIREBASE_DB_URL}/${node}/${playerId}.json`, {
        name: cleanName,
        score: score | 0,
        updatedAt: now,
      });
      this.prefs.playerName = cleanName;
      this.prefs.lastUploadTimestampMs = now;
      if (isHardMode) {
        if (score > this.prefs.lastUploadedHardLeaderboardScore) {
          this.prefs.lastUploadedHardLeaderboardScore = score;
        }
      } else {
        if (score > this.prefs.lastUploadedLeaderboardScore) {
          this.prefs.lastUploadedLeaderboardScore = score;
        }
      }
      return await this.fetchTopScores(isHardMode);
    } catch (err) {
      if (err.status === 401 || err.status === 403) {
        try {
          const existing = parseSingleEntry(
            playerId,
            await httpGetJson(`${FIREBASE_DB_URL}/${node}/${playerId}.json`),
          );
          if (existing && existing.score >= score) {
            if (isHardMode) this.prefs.lastUploadedHardLeaderboardScore = existing.score;
            else this.prefs.lastUploadedLeaderboardScore = existing.score;
            throw new Error(`Your leaderboard score (${existing.score}) is already higher!`);
          }
        } catch (inner) {
          if (/already higher/i.test(inner.message)) throw inner;
        }
        throw new Error("Upload rejected by server rules. Pick a unique name.");
      }
      throw new Error("Upload failed. Check your internet connection.");
    }
  }
}
