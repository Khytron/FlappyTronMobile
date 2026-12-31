// iOS Safari-safe Web Audio API controller:
// - 9 preloaded .wav SFX with separate SFX volume (0..3)
// - 26 lazy-loaded .m4a biome BGM tracks with equal-power overlap looping
//   and smooth equal-power biome crossfades matching SoundController.kt

const VOLUME_LEVELS = [0.0, 0.33, 0.66, 1.0];
const BGM_VOLUME_SCALE = 0.55;
const BIOME_LOOP_MS = [
  21818, 13333, 14545, 15000, 14118, 13714, 14545, 13333,
  12308, 15484, 11707, 15000, 8571, 11707, 10909, 14118,
  15000, 13714, 14118, 11429, 13333, 14545, 12973, 12308,
  16000, 20571,
];

const SFX_FILES = {
  flap: "assets/audio/sfx_flap.wav",
  hit: "assets/audio/sfx_hit.wav",
  groundHit: "assets/audio/sfx_ground_hit.wav",
  death: "assets/audio/sfx_death.wav",
  quizCorrect: "assets/audio/sfx_quiz_correct.wav",
  swoosh: "assets/audio/sfx_swooshing.wav",
  warning: "assets/audio/sfx_warning.wav",
  eggCrack: "assets/audio/sfx_egg_crack.wav",
  eggHatch: "assets/audio/sfx_egg_hatch.wav",
};

export class SoundController {
  constructor(initialSfxIdx = 3, initialMusicIdx = 3) {
    this.sfxVolumeStateIndex = Math.min(3, Math.max(0, initialSfxIdx | 0));
    this.musicVolumeStateIndex = Math.min(3, Math.max(0, initialMusicIdx | 0));
    this.ctx = null;
    this.sfxGain = null;
    this.musicGain = null;
    this.sfxBuffers = new Map();
    this.bgmBuffers = new Map();
    this.bgmLoading = new Map();
    this.unlocked = false;
    this.inForeground = true;

    this.currentBiomeIndex = 0;
    this.activeSource = null;
    this.activeNodeGain = null;
    this.activeStartCtxTime = 0;
    this.loopTimer = null;
    this.fadeGen = 0;

    document.addEventListener("visibilitychange", () => {
      if (document.hidden) this.onBackground();
      else this.onForeground();
    });
  }

  get sfxLevel() { return VOLUME_LEVELS[this.sfxVolumeStateIndex]; }
  get musicLevel() { return VOLUME_LEVELS[this.musicVolumeStateIndex]; }

  unlock() {
    if (!this.ctx) {
      const AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return;
      this.ctx = new AC();
      this.sfxGain = this.ctx.createGain();
      this.musicGain = this.ctx.createGain();
      this.sfxGain.gain.value = this.sfxLevel;
      this.musicGain.gain.value = this.musicLevel * BGM_VOLUME_SCALE;
      this.sfxGain.connect(this.ctx.destination);
      this.musicGain.connect(this.ctx.destination);
      this.preloadSfx();
      this.startBiomeMusic(this.currentBiomeIndex);
    }
    if (this.ctx.state === "suspended") {
      this.ctx.resume().catch(() => {});
    }
    if (!this.unlocked) {
      this.unlocked = true;
      // Silent 1-sample ping unlocks iOS Safari immediately
      try {
        const b = this.ctx.createBuffer(1, 1, 22050);
        const s = this.ctx.createBufferSource();
        s.buffer = b;
        s.connect(this.ctx.destination);
        s.start(0);
      } catch {}
    }
  }

  async preloadSfx() {
    if (!this.ctx) return;
    await Promise.all(
      Object.entries(SFX_FILES).map(async ([key, url]) => {
        try {
          const res = await fetch(url);
          const arr = await res.arrayBuffer();
          const decoded = await this.ctx.decodeAudioData(arr);
          this.sfxBuffers.set(key, decoded);
        } catch {
          // Non-fatal
        }
      }),
    );
  }

  async loadBiomeBuffer(idx) {
    if (this.bgmBuffers.has(idx)) return this.bgmBuffers.get(idx);
    if (this.bgmLoading.has(idx)) return this.bgmLoading.get(idx);
    const promise = (async () => {
      try {
        const res = await fetch(`assets/audio/bgm_biome_${idx}.m4a`);
        const arr = await res.arrayBuffer();
        const decoded = await this.ctx.decodeAudioData(arr);
        this.bgmBuffers.set(idx, decoded);
        return decoded;
      } catch {
        return null;
      } finally {
        this.bgmLoading.delete(idx);
      }
    })();
    this.bgmLoading.set(idx, promise);
    return promise;
  }

  async startBiomeMusic(biomeIdx, crossfadeSec = 1.2) {
    if (!this.ctx || !this.musicGain) return;
    const gen = ++this.fadeGen;
    const buf = await this.loadBiomeBuffer(biomeIdx);
    if (!buf || gen !== this.fadeGen || !this.inForeground || this.musicLevel <= 0) return;

    this.playBufferWithCrossfade(buf, biomeIdx, crossfadeSec, gen);
    // Pre-warm next biome BGM silently in background
    if (biomeIdx + 1 < BIOME_LOOP_MS.length) {
      this.loadBiomeBuffer(biomeIdx + 1);
    }
  }

  playBufferWithCrossfade(buf, biomeIdx, fadeSec, gen) {
    if (!this.ctx || !this.musicGain) return;
    const now = this.ctx.currentTime;
    const newGain = this.ctx.createGain();
    newGain.gain.setValueAtTime(0.0001, now);
    newGain.gain.linearRampToValueAtTime(1.0, now + Math.max(0.05, fadeSec));
    newGain.connect(this.musicGain);

    const src = this.ctx.createBufferSource();
    src.buffer = buf;
    src.connect(newGain);
    src.start(now);

    const oldSrc = this.activeSource;
    const oldGain = this.activeNodeGain;
    if (oldSrc && oldGain) {
      try {
        oldGain.gain.cancelScheduledValues(now);
        oldGain.gain.setValueAtTime(oldGain.gain.value, now);
        oldGain.gain.linearRampToValueAtTime(0.0001, now + Math.max(0.05, fadeSec));
        oldSrc.stop(now + Math.max(0.08, fadeSec + 0.05));
      } catch {}
    }

    this.activeSource = src;
    this.activeNodeGain = newGain;
    this.activeStartCtxTime = now;

    if (this.loopTimer) clearTimeout(this.loopTimer);
    const loopMs = BIOME_LOOP_MS[biomeIdx] || Math.max(4000, buf.duration * 1000 - 1400);
    const waitMs = Math.max(500, loopMs - 450);
    this.loopTimer = setTimeout(() => {
      if (gen !== this.fadeGen || !this.inForeground || this.musicLevel <= 0) return;
      this.playBufferWithCrossfade(buf, biomeIdx, 0.45, gen);
    }, waitMs);
  }

  setBiome(biomeIdx) {
    const clamped = Math.max(0, Math.min(BIOME_LOOP_MS.length - 1, biomeIdx | 0));
    if (clamped === this.currentBiomeIndex) return;
    this.currentBiomeIndex = clamped;
    if (this.ctx && this.inForeground && this.musicLevel > 0) {
      this.startBiomeMusic(clamped, 1.35);
    }
  }

  cycleSfxVolume() {
    this.sfxVolumeStateIndex = (this.sfxVolumeStateIndex + 1) % VOLUME_LEVELS.length;
    if (this.sfxGain) this.sfxGain.gain.value = this.sfxLevel;
    return this.sfxVolumeStateIndex;
  }

  cycleMusicVolume() {
    this.musicVolumeStateIndex = (this.musicVolumeStateIndex + 1) % VOLUME_LEVELS.length;
    if (this.musicGain) this.musicGain.gain.value = this.musicLevel * BGM_VOLUME_SCALE;
    if (this.musicLevel <= 0) {
      this.stopMusic();
    } else if (this.ctx && this.inForeground && !this.activeSource) {
      this.startBiomeMusic(this.currentBiomeIndex, 0.4);
    }
    return this.musicVolumeStateIndex;
  }

  stopMusic() {
    this.fadeGen++;
    if (this.loopTimer) {
      clearTimeout(this.loopTimer);
      this.loopTimer = null;
    }
    if (this.activeSource) {
      try { this.activeSource.stop(); } catch {}
      this.activeSource = null;
      this.activeNodeGain = null;
    }
  }

  onBackground() {
    this.inForeground = false;
    this.stopMusic();
  }

  onForeground() {
    this.inForeground = true;
    if (this.ctx && this.ctx.state === "suspended") {
      this.ctx.resume().catch(() => {});
    }
    if (this.ctx && this.musicLevel > 0 && !this.activeSource) {
      this.startBiomeMusic(this.currentBiomeIndex, 0.5);
    }
  }

  playSfx(key, gainScale = 1.0, playbackRate = 1.0) {
    if (!this.ctx || !this.sfxGain || this.sfxLevel <= 0) return;
    const buf = this.sfxBuffers.get(key);
    if (!buf) return;
    try {
      const src = this.ctx.createBufferSource();
      src.buffer = buf;
      src.playbackRate.value = playbackRate;
      const g = this.ctx.createGain();
      g.gain.value = gainScale;
      src.connect(g);
      g.connect(this.sfxGain);
      src.start(0);
    } catch {}
  }

  playFlap() { this.playSfx("flap", 0.85); }
  playHit() { this.playSfx("hit", 1.0); }
  playGroundHit() { this.playSfx("groundHit", 0.78); }
  playDeath() { this.playSfx("death", 1.0); }
  playQuizCorrect() { this.playSfx("quizCorrect", 0.95); }
  playSwoosh() { this.playSfx("swoosh", 0.9); }
  playWarning() { this.playSfx("warning", 0.95); }
  playEggCrack(pitch = 1.0) { this.playSfx("eggCrack", 0.95, Math.min(1.5, Math.max(0.75, pitch))); }
  playEggHatch() { this.playSfx("eggHatch", 1.0); }
}
