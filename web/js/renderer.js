// Exact 1-to-1 Canvas 2D port of FlappyGameView.kt (v1.3.0)
// Includes all 26 biomes, NORMAL & ADVANCED graphics (4x HD pipes & ground,
// 26 bespoke celestial landmarks & clouds, bird-shaped ground shadow), Mirror Mode,
// all 15 modifier VFX, bird juice, and the interactive pixelated Egg Hatch canvas.
import { FlappyGameEngine, GameModifier, GamePhase } from "./engine.js";
import { BirdSkinCatalog } from "./skins.js";

const BIOME_SPECS = [
  { sky: "#54C0C9", sand: "#DED798", bg: "bg_sky.png", pipe: "pipe.png", ground: "ground_tile.png", style: 5, colors: ["#275B68", "#E8F6F8"], stars: false, shoot: false },
  { sky: "#D66843", sand: "#B57B4C", bg: "bg_biome_1.png", pipe: "pipe_biome_1.png", ground: "ground_biome_1.png", style: 1, colors: ["#FFD24C", "#FF6B2B", "#D9381E"], stars: false, shoot: false },
  { sky: "#1A0810", sand: "#2C151B", bg: "bg_biome_2.png", pipe: "pipe_biome_2.png", ground: "ground_biome_2.png", style: 2, colors: ["#FF8C24", "#FFE066"], stars: false, shoot: false },
  { sky: "#090616", sand: "#D4C9A1", bg: "bg_biome_3.png", pipe: "pipe_biome_3.png", ground: "ground_biome_3.png", style: 3, colors: ["#E48CFF", "#FFFFFF"], stars: true, shoot: true },
  { sky: "#061326", sand: "#1B4157", bg: "bg_biome_4.png", pipe: "pipe_biome_4.png", ground: "ground_biome_4.png", style: 4, colors: ["#FFE57F", "#52FFBE", "#FFFFFF"], stars: true, shoot: true },
  { sky: "#F598B8", sand: "#D4B09B", bg: "bg_biome_5.png", pipe: "pipe_biome_5.png", ground: "ground_biome_5.png", style: 1, colors: ["#FFD1E3", "#FF9EC0", "#FFFFFF"], stars: false, shoot: false },
  { sky: "#0A3A52", sand: "#C2B280", bg: "bg_biome_6.png", pipe: "pipe_biome_6.png", ground: "ground_biome_6.png", style: 7, colors: ["#A6FFF5", "#FFFFFF"], stars: false, shoot: false },
  { sky: "#2C6BB0", sand: "#E0BC75", bg: "bg_biome_7.png", pipe: "pipe_biome_7.png", ground: "ground_biome_7.png", style: 3, colors: ["#FFF0B3", "#E8B65A"], stars: false, shoot: false },
  { sky: "#1C5C4A", sand: "#5C4028", bg: "bg_biome_8.png", pipe: "pipe_biome_8.png", ground: "ground_biome_8.png", style: 4, colors: ["#CCFF66", "#7AF2FF"], stars: false, shoot: false },
  { sky: "#245C8C", sand: "#D8F1FA", bg: "bg_biome_9.png", pipe: "pipe_biome_9.png", ground: "ground_biome_9.png", style: 1, colors: ["#FFFFFF", "#CCF5FF"], stars: true, shoot: false },
  { sky: "#090418", sand: "#18162E", bg: "bg_biome_10.png", pipe: "pipe_biome_10.png", ground: "ground_biome_10.png", style: 6, colors: ["#00F5FF", "#FF2E93"], stars: true, shoot: false },
  { sky: "#0A0C24", sand: "#1F2A4D", bg: "bg_biome_11.png", pipe: "pipe_biome_11.png", ground: "ground_biome_11.png", style: 2, colors: ["#45F5D8", "#FF70D9"], stars: true, shoot: false },
  { sky: "#7A5B47", sand: "#6E5442", bg: "bg_biome_12.png", pipe: "pipe_biome_12.png", ground: "ground_biome_12.png", style: 3, colors: ["#FFF2D4", "#FFE099"], stars: false, shoot: false },
  { sky: "#6ED8FF", sand: "#F2C48D", bg: "bg_biome_13.png", pipe: "pipe_biome_13.png", ground: "ground_biome_13.png", style: 1, colors: ["#FF5E9C", "#FFD24C", "#5CE1FF"], stars: false, shoot: false },
  { sky: "#0D0B1A", sand: "#353547", bg: "bg_biome_14.png", pipe: "pipe_biome_14.png", ground: "ground_biome_14.png", style: 3, colors: ["#82FF70", "#D6E8FF"], stars: true, shoot: false },
  { sky: "#2E3818", sand: "#424739", bg: "bg_biome_15.png", pipe: "pipe_biome_15.png", ground: "ground_biome_15.png", style: 2, colors: ["#A8FF2E", "#FFD82E"], stars: false, shoot: false },
  { sky: "#10183D", sand: "#2E3F73", bg: "bg_biome_16.png", pipe: "pipe_biome_16.png", ground: "ground_biome_16.png", style: 4, colors: ["#70E8FF", "#FF85DF", "#FFFFFF"], stars: true, shoot: false },
  { sky: "#6E281C", sand: "#9E4229", bg: "bg_biome_17.png", pipe: "pipe_biome_17.png", ground: "ground_biome_17.png", style: 3, colors: ["#FFB28A", "#E88F61"], stars: true, shoot: false },
  { sky: "#151D29", sand: "#323E4F", bg: "bg_biome_18.png", pipe: "pipe_biome_18.png", ground: "ground_biome_18.png", style: 6, colors: ["#A6D8FF", "#D4EAFF"], stars: false, shoot: false },
  { sky: "#12042B", sand: "#1A0838", bg: "bg_biome_19.png", pipe: "pipe_biome_19.png", ground: "ground_biome_19.png", style: 3, colors: ["#00F5FF", "#FF2E93", "#FFF066"], stars: true, shoot: true },
  { sky: "#1F75DB", sand: "#DCEAF7", bg: "bg_biome_20.png", pipe: "pipe_biome_20.png", ground: "ground_biome_20.png", style: 5, colors: ["#FFFFFF", "#FFE484"], stars: false, shoot: false },
  { sky: "#4B8F7C", sand: "#7A8C7D", bg: "bg_biome_21.png", pipe: "pipe_biome_21.png", ground: "ground_biome_21.png", style: 3, colors: ["#C8FFC2", "#FFFFFF"], stars: false, shoot: false },
  { sky: "#4D0E04", sand: "#B83E0E", bg: "bg_biome_22.png", pipe: "pipe_biome_22.png", ground: "ground_biome_22.png", style: 2, colors: ["#FFF275", "#FFFFFF", "#FF8C1A"], stars: false, shoot: false },
  { sky: "#020A05", sand: "#0A1F12", bg: "bg_biome_23.png", pipe: "pipe_biome_23.png", ground: "ground_biome_23.png", style: 6, colors: ["#38FF85", "#C8FFD8"], stars: true, shoot: false },
  { sky: "#04030A", sand: "#1A1429", bg: "bg_biome_24.png", pipe: "pipe_biome_24.png", ground: "ground_biome_24.png", style: 4, colors: ["#FFBE4F", "#FFFFFF", "#B8D8FF"], stars: true, shoot: true },
  { sky: "#0A0E2B", sand: "#1F2B54", bg: "bg_biome_25.png", pipe: "pipe_biome_25.png", ground: "ground_biome_25.png", style: 4, colors: ["#FFE882", "#52FFBE", "#FF75C3", "#5CE1FF"], stars: true, shoot: true },
];

const PRISM_COLORS = ["#FF75C3", "#FFE882", "#52FFBE", "#5CE1FF", "#A882FF", "#FF9152"];

function hexToRgb(hex) {
  const n = parseInt(hex.replace("#", ""), 16);
  return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
}
function rgba(hex, a) {
  const [r, g, b] = hexToRgb(hex);
  return `rgba(${r},${g},${b},${Math.min(1, Math.max(0, a))})`;
}
function lerpHex(c1, c2, t) {
  const [r1, g1, b1] = hexToRgb(c1);
  const [r2, g2, b2] = hexToRgb(c2);
  const r = Math.round(r1 + (r2 - r1) * t);
  const g = Math.round(g1 + (g2 - g1) * t);
  const b = Math.round(b1 + (b2 - b1) * t);
  return `rgb(${r},${g},${b})`;
}
function darkenHex(hex, factor) {
  const [r, g, b] = hexToRgb(hex);
  return `rgb(${Math.round(r * factor)},${Math.round(g * factor)},${Math.round(b * factor)})`;
}
function rgbIntToHex(n) {
  return "#" + (n & 0xFFFFFF).toString(16).padStart(6, "0");
}
function seededRand(seed) {
  let s = seed >>> 0;
  return () => {
    s = (s * 1664525 + 1013904223) >>> 0;
    return s / 4294967296;
  };
}
function loadImage(src) {
  return new Promise((resolve) => {
    const img = new Image();
    img.onload = () => resolve(img);
    img.onerror = () => resolve(null);
    img.src = src;
  });
}
function makeFlippedCanvas(img) {
  const c = document.createElement("canvas");
  c.width = img.width;
  c.height = img.height;
  const cx = c.getContext("2d");
  cx.imageSmoothingEnabled = false;
  cx.translate(0, c.height);
  cx.scale(1, -1);
  cx.drawImage(img, 0, 0);
  return c;
}
function makeSilhouetteCanvas(img) {
  const c = document.createElement("canvas");
  c.width = img.width;
  c.height = img.height;
  const cx = c.getContext("2d");
  cx.imageSmoothingEnabled = false;
  cx.drawImage(img, 0, 0);
  const data = cx.getImageData(0, 0, c.width, c.height);
  const px = data.data;
  for (let i = 0; i < px.length; i += 4) {
    if (px[i + 3] > 0) {
      px[i] = 12;
      px[i + 1] = 16;
      px[i + 2] = 28;
    }
  }
  cx.putImageData(data, 0, 0);
  return c;
}
function makeTintedCanvas(img, tintHex) {
  const c = document.createElement("canvas");
  c.width = img.width;
  c.height = img.height;
  const cx = c.getContext("2d");
  cx.imageSmoothingEnabled = false;
  cx.drawImage(img, 0, 0);
  cx.globalCompositeOperation = "source-atop";
  cx.fillStyle = tintHex;
  cx.fillRect(0, 0, c.width, c.height);
  return c;
}

export class FlappyRenderer {
  constructor(canvas, engine) {
    this.canvas = canvas;
    this.ctx = canvas.getContext("2d");
    this.engine = engine;
    this.width = 0;
    this.height = 0;
    this.dpr = 1;

    this.graphicsQuality = "normal";
    this.mirrorMode = false;
    this.activeSkinId = BirdSkinCatalog.DEFAULT_SKIN_ID;
    this.activeSkinSpec = BirdSkinCatalog.findById(this.activeSkinId);

    this.biomes = new Array(BIOME_SPECS.length).fill(null);
    this.biomeLoading = new Set();
    this.hdCache = new Map(); // Bounded 3-biome LRU cache
    this.skinCache = new Map();
    this.defaultBirdFrames = [null, null, null];
    this.defaultShadowFrames = [null, null, null];
    this.birdFrames = [null, null, null];
    this.cyanEchoFrames = [null, null, null];
    this.lastEchoSkinId = "";

    // Offscreen scratch canvas for true transparent crescent moon cutout (Autumn)
    this.moonCanvas = document.createElement("canvas");
    this.moonCanvas.width = 160;
    this.moonCanvas.height = 160;
    this.moonCtx = this.moonCanvas.getContext("2d");

    // Bird Juice state
    this.ambientClock = 0;
    this.birdTiltDeg = 0;
    this.shakeTimer = 0;
    this.groundSquashTimer = 0;
    this.groundCrackTimer = 0;
    this.groundCrackWorldX = 0;
    this.modeFlapPulseTimer = 0;
    this.lastFlapEventId = engine.flapEventId;
    this.lastHitEventId = engine.hitEventId;
    this.lastGroundHitEventId = engine.groundHitEventId;
    this.prismaticTimer = 0;
    this.prismaticIdx = 0;
    this.particles = Array.from({ length: 24 }, () => ({ x: 0, y: 0, vx: 0, vy: 0, age: 1, maxAge: 0.35, size: 7, color: "#FFFFFF" }));
    this.particleCursor = 0;
    this.echoes = [];
    this.echoSampleTimer = 0;

    this.initAssets();
    this.resize();
  }

  async initAssets() {
    const defUrls = BirdSkinCatalog.findById("classic").frames;
    const defImgs = await Promise.all(defUrls.map(loadImage));
    if (defImgs.every(Boolean)) {
      this.defaultBirdFrames = defImgs;
      this.defaultShadowFrames = defImgs.map(makeSilhouetteCanvas);
      this.skinCache.set("classic", defImgs);
      if (this.activeSkinId === "classic") {
        this.birdFrames = defImgs;
        this.cyanEchoFrames = defImgs.map((im) => makeTintedCanvas(im, "#5CE1FF"));
        this.lastEchoSkinId = "classic";
      }
    }
    await this.loadBiome(0);
    // Preload remaining 25 biomes silently in background
    for (let i = 1; i < BIOME_SPECS.length; i++) {
      this.loadBiome(i);
    }
  }

  async loadBiome(idx) {
    if (this.biomes[idx] || this.biomeLoading.has(idx)) return this.biomes[idx];
    this.biomeLoading.add(idx);
    const spec = BIOME_SPECS[idx];
    const [bg, pipe, ground] = await Promise.all([
      loadImage(`assets/img/${spec.bg}`),
      loadImage(`assets/img/${spec.pipe}`),
      loadImage(`assets/img/${spec.ground}`),
    ]);
    if (bg && pipe && ground) {
      this.biomes[idx] = {
        spec,
        bg,
        pipe,
        pipeTop: makeFlippedCanvas(pipe),
        ground,
      };
    }
    this.biomeLoading.delete(idx);
    return this.biomes[idx];
  }

  getHighResBiome(idx) {
    if (this.hdCache.has(idx)) {
      const val = this.hdCache.get(idx);
      this.hdCache.delete(idx);
      this.hdCache.set(idx, val);
      return val;
    }
    const base = this.biomes[idx];
    if (!base) return null;
    const built = this.buildHighResBiome(idx, base);
    this.hdCache.set(idx, built);
    if (this.hdCache.size > 3) {
      const oldestKey = this.hdCache.keys().next().value;
      this.hdCache.delete(oldestKey);
    }
    return built;
  }

  buildHighResBiome(biomeIndex, base) {
    const scale = 4;
    // 1. 4x HD Pipe with per-pixel cylindrical lighting preserving 100% outlines & alpha
    const pw = base.pipe.width * scale;
    const ph = base.pipe.height * scale;
    const pipeHd = document.createElement("canvas");
    pipeHd.width = pw;
    pipeHd.height = ph;
    const pc = pipeHd.getContext("2d");
    pc.imageSmoothingEnabled = false;
    pc.drawImage(base.pipe, 0, 0, pw, ph);
    const imgData = pc.getImageData(0, 0, pw, ph);
    const px = imgData.data;
    const invW = 1 / pw;
    for (let y = 0; y < ph; y++) {
      const lipShadow = y >= 48 && y <= 62 ? (1 - (y - 48) / 15) * 0.22 : 0;
      const topRim = y >= 4 && y <= 8 ? 0.11 : 0;
      const rowOff = y * pw * 4;
      for (let x = 0; x < pw; x++) {
        const i = rowOff + x * 4;
        if (px[i + 3] === 0) continue;
        const r = px[i], g = px[i + 1], b = px[i + 2];
        if (r < 68 && g < 68 && b < 68) continue;
        const nx = x * invW;
        const hl = Math.max(0, 1 - Math.abs(nx - 0.24) / 0.14) * 0.16;
        const sh = Math.max(0, Math.min(1, (nx - 0.56) / 0.38)) * 0.18;
        const boost = hl + topRim;
        const dark = Math.min(0.35, sh + lipShadow);
        let nr = r, ng = g, nb = b;
        if (boost > 0) {
          nr += (255 - nr) * boost;
          ng += (255 - ng) * boost;
          nb += (255 - nb) * boost;
        }
        if (dark > 0) {
          const mul = 1 - dark;
          nr *= mul; ng *= mul; nb *= mul;
        }
        px[i] = Math.min(255, Math.max(0, Math.round(nr)));
        px[i + 1] = Math.min(255, Math.max(0, Math.round(ng)));
        px[i + 2] = Math.min(255, Math.max(0, Math.round(nb)));
      }
    }
    pc.putImageData(imgData, 0, 0);
    const pipeTopHd = makeFlippedCanvas(pipeHd);

    // 2. 4x HD Ground with biome-matched flora/pebbles preserving top outline & bottom sand strip
    const gw = base.ground.width * scale;
    const gh = base.ground.height * scale;
    const groundHd = document.createElement("canvas");
    groundHd.width = gw;
    groundHd.height = gh;
    const gc = groundHd.getContext("2d");
    gc.imageSmoothingEnabled = false;
    gc.drawImage(base.ground, 0, 0, gw, gh);

    const sample = gc.getImageData(Math.floor(gw / 2), 12, 1, 1).data;
    const turfMid = `rgb(${sample[0]},${sample[1]},${sample[2]})`;
    const turfLight = `rgb(${Math.round(sample[0] + (255 - sample[0]) * 0.28)},${Math.round(sample[1] + (255 - sample[1]) * 0.28)},${Math.round(sample[2] + (255 - sample[2]) * 0.28)})`;
    const turfDark = `rgb(${Math.round(sample[0] * 0.68)},${Math.round(sample[1] * 0.68)},${Math.round(sample[2] * 0.68)})`;
    const accentA = base.spec.colors[0] || "#FFFFFF";
    const accentB = base.spec.colors[base.spec.colors.length - 1] || "#FFE57F";
    const isNatural = [0, 1, 5, 8, 13, 20, 21].includes(biomeIndex);
    const isCrystal = [3, 4, 6, 9, 16, 25].includes(biomeIndex);
    const isCyber = [10, 19, 23].includes(biomeIndex);
    const isVolcanic = [2, 15, 17, 22].includes(biomeIndex);

    const trimY = 12 * scale;
    gc.fillStyle = "rgba(18,12,8,0.28)";
    gc.fillRect(0, trimY, gw, 6);
    gc.fillStyle = "rgba(18,12,8,0.13)";
    gc.fillRect(0, trimY + 6, gw, 8);

    const rand = seededRand((biomeIndex + 1) * 9173);
    for (let x = 4; x < gw - 4; x += 8) {
      const hBlade = 4 + Math.floor(rand() * 9);
      const topY = 6 + Math.floor(rand() * 8);
      const botY = Math.min(44, topY + hBlade);
      if (isNatural) {
        gc.fillStyle = rand() < 0.5 ? turfLight : turfMid;
        gc.fillRect(x, topY, 4, botY - topY);
        gc.fillStyle = turfDark;
        gc.fillRect(x + 3, Math.min(botY, topY + 2), 2, Math.max(0, botY - Math.min(botY, topY + 2)));
        if (Math.floor(rand() * 7) === 0) {
          gc.fillStyle = biomeIndex === 0 ? (rand() < 0.5 ? "#FFFFFF" : "#FFE46B") : biomeIndex === 5 ? "#FFD1E3" : accentA;
          const fy = 8 + Math.floor(rand() * 14);
          gc.fillRect(x, fy, 6, 4);
          gc.fillStyle = "rgba(255,224,92,0.9)";
          gc.fillRect(x + 2, fy + 1, 2, 2);
        }
      } else if (isCrystal) {
        if (Math.floor(rand() * 3) === 0) {
          const fy = 6 + Math.floor(rand() * 14);
          const fh = Math.min(44 - fy, 6 + Math.floor(rand() * 8));
          gc.fillStyle = "rgba(255,255,255,0.7)";
          gc.fillRect(x, fy, 5, fh);
          gc.fillStyle = rgba(accentA, 0.65);
          gc.fillRect(x + 1, Math.min(44, fy + 2), 3, Math.max(0, fh - 2));
        }
      } else if (isCyber) {
        if (Math.floor(rand() * 4) === 0) {
          const len = Math.min(gw - x, 14 + Math.floor(rand() * 26));
          const ty = 18 + Math.floor(rand() * 20);
          gc.fillStyle = rgba(rand() < 0.5 ? accentA : accentB, 0.8);
          gc.fillRect(x, ty, len, 3);
          gc.fillRect(x, ty - 3, 5, Math.min(44, ty + 6) - (ty - 3));
        }
      } else if (isVolcanic) {
        if (Math.floor(rand() * 5) === 0) {
          const ty = 12 + Math.floor(rand() * 24);
          const len = Math.min(gw - x, 10 + Math.floor(rand() * 16));
          gc.fillStyle = rgba(accentA, 0.85);
          gc.fillRect(x, ty, len, 3);
          gc.fillStyle = rgba(accentB, 0.93);
          gc.fillRect(x + 2, ty + 1, 5, 1);
        }
      } else {
        const fy = 8 + Math.floor(rand() * 14);
        gc.fillStyle = "rgba(255,248,224,0.26)";
        gc.fillRect(x, fy, 6, 2);
      }
    }

    const pebbleMinY = 68;
    const pebbleMaxY = Math.max(pebbleMinY + 1, gh - 65);
    for (let i = 0; i < 42; i++) {
      const px = Math.floor(rand() * (gw - 14));
      const py = pebbleMinY + Math.floor(rand() * (pebbleMaxY - pebbleMinY));
      const pw2 = 6 + Math.floor(rand() * 12);
      const ph2 = 4 + Math.floor(rand() * 5);
      gc.fillStyle = "rgba(24,16,10,0.24)";
      gc.fillRect(px, py, pw2, ph2);
      gc.fillStyle = "rgba(255,248,232,0.22)";
      gc.fillRect(px, py, pw2 * 0.65, 2);
    }

    return { pipe: pipeHd, pipeTop: pipeTopHd, ground: groundHd };
  }

  async setBirdSkin(skinId) {
    const spec = BirdSkinCatalog.findById(skinId);
    if (spec.id === this.activeSkinId) return;
    this.activeSkinId = spec.id;
    this.activeSkinSpec = spec;
    let frames = this.skinCache.get(spec.id);
    if (!frames) {
      const loaded = await Promise.all(spec.frames.map(loadImage));
      if (loaded.every(Boolean)) {
        frames = loaded;
        this.skinCache.set(spec.id, frames);
      }
    }
    if (frames && this.activeSkinId === spec.id) {
      this.birdFrames = frames;
      if (this.lastEchoSkinId !== spec.id) {
        this.cyanEchoFrames = frames.map((im) => makeTintedCanvas(im, "#5CE1FF"));
        this.lastEchoSkinId = spec.id;
      }
    }
  }

  setGraphicsQuality(q) {
    this.graphicsQuality = q === "advanced" ? "advanced" : "normal";
  }

  setMirrorMode(enabled) {
    this.mirrorMode = !!enabled;
  }

  resize() {
    const rect = this.canvas.getBoundingClientRect();
    const w = Math.max(1, Math.round(rect.width || window.innerWidth));
    const h = Math.max(1, Math.round(rect.height || window.innerHeight));
    const dpr = Math.min(2, window.devicePixelRatio || 1);
    if (this.canvas.width !== Math.round(w * dpr) || this.canvas.height !== Math.round(h * dpr)) {
      this.canvas.width = Math.round(w * dpr);
      this.canvas.height = Math.round(h * dpr);
    }
    this.width = w;
    this.height = h;
    this.dpr = dpr;
    this.engine.updateViewport(w / h);
  }

  updateJuice(dt) {
    const e = this.engine;
    if (e.phase === GamePhase.PLAYING || e.phase === GamePhase.MENU) {
      this.ambientClock += dt;
    }
    if (e.phase === GamePhase.PAUSED) return;
    if (e.phase === GamePhase.MENU || e.phase === GamePhase.COUNTDOWN) {
      this.groundSquashTimer = 0;
      this.groundCrackTimer = 0;
      this.modeFlapPulseTimer = 0;
      this.echoes.length = 0;
      this.echoSampleTimer = 0;
    }

    if (e.flapEventId !== this.lastFlapEventId) {
      this.lastFlapEventId = e.flapEventId;
      if (e.activeModifier === GameModifier.GIANT_BIRD) this.modeFlapPulseTimer = 0.32;
      else if (e.activeModifier === GameModifier.HYPER_FLAP) this.modeFlapPulseTimer = 0.18;
      else if (e.activeModifier === GameModifier.LOW_GRAVITY) this.modeFlapPulseTimer = 0.44;
      const count = this.graphicsQuality === "advanced" ? 7 : 5;
      const pal = this.activeSkinSpec.featherPalette;
      for (let i = 0; i < count; i++) {
        const p = this.nextParticle();
        p.x = e.birdX - 0.18 - (i % 3) * 0.08;
        p.y = e.birdY - 0.06 + (i - 2) * 0.045;
        p.vx = -1.6 - (i % 3) * 0.55;
        p.vy = -0.8 - (i % 2) * 0.7;
        p.age = 0;
        p.maxAge = 0.28 + (i % 3) * 0.05;
        p.size = i % 2 === 0 ? 7 : 5;
        p.color = rgbIntToHex(pal[i % pal.length]);
      }
    }

    if (this.activeSkinSpec.hasPrismaticTrail && e.phase === GamePhase.PLAYING) {
      this.prismaticTimer += dt;
      if (this.prismaticTimer >= 0.055) {
        this.prismaticTimer = 0;
        const pal = this.activeSkinSpec.featherPalette;
        const p = this.nextParticle();
        p.x = e.birdX - 0.28;
        p.y = e.birdY + Math.sin(this.ambientClock * 9) * 0.12;
        p.vx = -2.2;
        p.vy = Math.sin(this.ambientClock * 13) * 0.45;
        p.age = 0;
        p.maxAge = 0.36;
        p.size = this.prismaticIdx % 2 === 0 ? 8 : 6;
        p.color = rgbIntToHex(pal[this.prismaticIdx % pal.length]);
        this.prismaticIdx = (this.prismaticIdx + 1) % pal.length;
      }
    }

    if (e.groundHitEventId !== this.lastGroundHitEventId) {
      this.lastGroundHitEventId = e.groundHitEventId;
      this.lastHitEventId = e.hitEventId;
      this.shakeTimer = 0.22;
      this.groundSquashTimer = 0.36;
      this.groundCrackTimer = 1.8;
      this.groundCrackWorldX = e.birdX;
      this.birdTiltDeg = 18;
      for (let i = 0; i < 10; i++) {
        const side = i % 2 === 0 ? -1 : 1;
        const p = this.nextParticle();
        p.x = e.birdX + side * (0.06 + Math.floor(i / 2) * 0.05);
        p.y = FlappyGameEngine.GROUND_TOP_Y + 0.08;
        p.vx = side * (1.4 + (i % 4) * 0.55);
        p.vy = 0.55 + (i % 3) * 0.42;
        p.age = 0;
        p.maxAge = 0.42 + (i % 3) * 0.07;
        p.size = i % 3 === 0 ? 9 : 6;
        p.color = i % 3 === 0 ? "#E8DFC0" : i % 3 === 1 ? "#CBB994" : "#FFFFFF";
      }
    } else if (e.hitEventId !== this.lastHitEventId) {
      this.lastHitEventId = e.hitEventId;
      this.shakeTimer = 0.22;
      for (let i = 0; i < 12; i++) {
        const ang = i * 0.5236 + 0.18;
        const spd = 1.9 + (i % 3) * 0.9;
        const p = this.nextParticle();
        p.x = e.birdX;
        p.y = e.birdY;
        p.vx = Math.cos(ang) * spd;
        p.vy = Math.sin(ang) * spd;
        p.age = 0;
        p.maxAge = 0.36 + (i % 3) * 0.06;
        p.size = i % 3 === 0 ? 9 : 6;
        p.color = i % 3 === 0 ? "#FFFFFF" : i % 3 === 1 ? "#FFD447" : "#FF784F";
      }
    }

    let targetTilt = 0;
    if (e.phase !== GamePhase.MENU && e.phase !== GamePhase.COUNTDOWN) {
      const vy = e.birdVelocityY;
      if (this.groundSquashTimer > 0) targetTilt = 18;
      else if (vy >= 0) targetTilt = -24 * Math.min(1, Math.max(0.35, vy / 5));
      else if (vy > -1.2) targetTilt = (vy / -1.2) * 8;
      else targetTilt = Math.min(1, Math.max(0, (vy + 1.2) / -6.5)) * 62 + 8;
    }
    const rate = targetTilt < this.birdTiltDeg ? 18 : 9;
    this.birdTiltDeg += (targetTilt - this.birdTiltDeg) * Math.min(1, dt * rate);

    if (this.shakeTimer > 0) this.shakeTimer = Math.max(0, this.shakeTimer - dt);
    if (this.groundSquashTimer > 0) this.groundSquashTimer = Math.max(0, this.groundSquashTimer - dt);
    if (this.groundCrackTimer > 0) this.groundCrackTimer = Math.max(0, this.groundCrackTimer - dt);
    if (this.modeFlapPulseTimer > 0) this.modeFlapPulseTimer = Math.max(0, this.modeFlapPulseTimer - dt);

    if (e.phase === GamePhase.PLAYING && e.activeModifier === GameModifier.SLOW_MOTION) {
      this.echoSampleTimer += dt;
      if (this.echoSampleTimer >= 0.045) {
        this.echoSampleTimer = 0;
        this.echoes.unshift({ x: e.birdX, y: e.birdY, tilt: this.birdTiltDeg });
        if (this.echoes.length > 3) this.echoes.length = 3;
      }
    } else {
      this.echoes.length = 0;
      this.echoSampleTimer = 0;
    }

    for (const p of this.particles) {
      if (p.age >= p.maxAge) continue;
      p.age += dt;
      p.x += p.vx * dt;
      p.y += p.vy * dt;
      p.vy -= 3.2 * dt;
    }
  }

  nextParticle() {
    const p = this.particles[this.particleCursor];
    this.particleCursor = (this.particleCursor + 1) % this.particles.length;
    return p;
  }

  render() {
    const ctx = this.ctx;
    const w = this.width;
    const h = this.height;
    if (w <= 0 || h <= 0) return;

    ctx.save();
    ctx.setTransform(this.dpr, 0, 0, this.dpr, 0, 0);
    ctx.imageSmoothingEnabled = false;

    const e = this.engine;
    const ppu = w / e.worldWidth;
    const centerX = w * 0.5;
    const centerY = h * 0.5;
    const isHigh = this.graphicsQuality === "advanced";

    const rb = FlappyGameEngine.resolveBiomeRenderBlend(e.currentBiomeIndex, e.nextBiomeIndex, e.biomeBlendFraction);
    const curIdx = rb.primaryBiomeIndex;
    const nextIdx = rb.secondaryBiomeIndex;
    const isBlending = rb.isBlending;
    const blend = isBlending ? e.biomeBlendFraction : 0;

    const curBiome = this.biomes[curIdx] || this.biomes[0];
    if (!curBiome) {
      ctx.fillStyle = BIOME_SPECS[0].sky;
      ctx.fillRect(0, 0, w, h);
      ctx.restore();
      return;
    }
    const nextBiome = (isBlending && this.biomes[nextIdx]) || curBiome;
    const curHd = isHigh ? this.getHighResBiome(curIdx) : null;
    const nextHd = isHigh && isBlending ? this.getHighResBiome(nextIdx) : null;
    if (isHigh && curIdx < BIOME_SPECS.length - 1 && this.biomes[curIdx + 1]) {
      this.getHighResBiome(curIdx + 1);
    }

    const curPipe = curHd?.pipe || curBiome.pipe;
    const nextPipe = nextHd?.pipe || nextBiome.pipe;
    const curPipeTop = curHd?.pipeTop || curBiome.pipeTop;
    const nextPipeTop = nextHd?.pipeTop || nextBiome.pipeTop;
    const curGround = curHd?.ground || curBiome.ground;
    const nextGround = nextHd?.ground || nextBiome.ground;

    // 1. Sky fill
    const skyColor = isBlending ? lerpHex(curBiome.spec.sky, nextBiome.spec.sky, blend) : curBiome.spec.sky;
    ctx.fillStyle = skyColor;
    ctx.fillRect(0, 0, w, h);

    if (this.mirrorMode) {
      ctx.save();
      ctx.translate(centerX, centerY);
      ctx.scale(-1, 1);
      ctx.translate(-centerX, -centerY);
    }

    const isShaking = this.shakeTimer > 0;
    if (isShaking) {
      const ratio = Math.min(1, this.shakeTimer / 0.22);
      const amp = 6 * ratio;
      ctx.save();
      ctx.translate(
        Math.sin(this.ambientClock * 95 + this.shakeTimer * 180) * amp,
        Math.sin(this.ambientClock * 118 + this.shakeTimer * 145) * amp * 0.7,
      );
    }

    const groundTopY = centerY - FlappyGameEngine.GROUND_TOP_Y * ppu;

    // 2. Seamless parallax background
    const bgWorldH = 10.6667;
    const bgWorldW = bgWorldH * (curBiome.bg.width / curBiome.bg.height);
    const bgW = Math.max(1, Math.round(bgWorldW * ppu));
    const bgH = Math.max(1, Math.round(bgWorldH * ppu));
    const bgTopY = Math.round(centerY - bgWorldH * 0.5 * ppu);
    const bgScroll = Math.round((e.backgroundScrollOffset * bgW) % bgW);

    for (let bx = -bgScroll; bx < w; bx += bgW) {
      ctx.globalAlpha = 1;
      ctx.drawImage(curBiome.bg, bx, bgTopY, bgW + 1, bgH);
      if (isBlending) {
        ctx.globalAlpha = blend;
        ctx.drawImage(nextBiome.bg, bx, bgTopY, bgW + 1, bgH);
      }
    }
    ctx.globalAlpha = 1;

    // 2a. ADVANCED Graphics: Upper-sky depth glaze + 26 unique celestials + matched clouds
    if (isHigh) {
      const atmoH = Math.max(1, groundTopY * 0.42);
      const gTop = ctx.createLinearGradient(0, 0, 0, atmoH);
      const topDark = isBlending
        ? lerpHex(curBiome.spec.sky, nextBiome.spec.sky, blend)
        : curBiome.spec.sky;
      const [dr, dg, db] = this.parseColorToRgb(darkenHex(topDark, 0.45));
      gTop.addColorStop(0, `rgba(${dr},${dg},${db},0.16)`);
      gTop.addColorStop(1, `rgba(${dr},${dg},${db},0)`);
      ctx.fillStyle = gTop;
      ctx.fillRect(0, 0, w, atmoH);

      const activeIdx = isBlending && blend >= 0.5 ? nextIdx : curIdx;
      const aScale = !isBlending ? 1 : blend >= 0.5 ? (blend - 0.5) * 2 : (0.5 - blend) * 2;
      if (aScale > 0.02) {
        this.drawBiomeCelestial(ctx, w, groundTopY, activeIdx, aScale);
        this.drawBiomeSkyClouds(ctx, w, groundTopY, activeIdx, aScale);
      }
    }

    // 2b. Biome atmosphere particles
    this.drawBiomeAtmosphere(ctx, w, groundTopY, curBiome.spec, nextBiome.spec, blend, isHigh);

    // 2c. Sky modifier accents
    const clock = e.modeClockSeconds;
    if (e.activeModifier !== GameModifier.NONE) {
      this.drawModifierWorldEffect(ctx, e.activeModifier, w, groundTopY, clock, e.hardMode);
    }

    // 3. Pipes
    const pipeW = Math.max(1, Math.round(FlappyGameEngine.PIPE_WIDTH * ppu));
    const pipeH = Math.max(1, Math.round(FlappyGameEngine.PIPE_SPRITE_HEIGHT * ppu));
    const isGhost = e.activeModifier === GameModifier.GHOST_PIPES;

    ctx.save();
    ctx.beginPath();
    ctx.rect(0, 0, w, groundTopY);
    ctx.clip();

    for (const pipe of e.pipes) {
      const pipeAlpha = isGhost
        ? FlappyGameEngine.computeGhostPipeAlpha(clock, pipe.ghostPhase, e.hardMode) / 255
        : 1;
      if (pipeAlpha <= 0) continue;

      const left = Math.round(centerX + pipe.x * ppu - pipeW * 0.5);
      const right = left + pipeW;
      const halfGap = pipe.gapClearance / 2;
      const botTop = Math.round(centerY - (pipe.y - halfGap) * ppu);
      const botEnd = botTop + pipeH;
      const topBot = Math.round(centerY - (pipe.y + halfGap) * ppu);
      const topTop = topBot - pipeH;

      // Bottom pipe
      ctx.globalAlpha = pipeAlpha;
      ctx.drawImage(curPipe, left, botTop, pipeW, pipeH);
      if (isBlending) {
        ctx.globalAlpha = pipeAlpha * blend;
        ctx.drawImage(nextPipe, left, botTop, pipeW, pipeH);
      }
      if (botEnd < groundTopY) {
        const extraH = Math.ceil(groundTopY) - botEnd + 4;
        ctx.globalAlpha = pipeAlpha;
        ctx.drawImage(curPipe, 0, curPipe.height * 0.2, curPipe.width, curPipe.height * 0.7, left, botEnd - 2, pipeW, extraH);
        if (isBlending) {
          ctx.globalAlpha = pipeAlpha * blend;
          ctx.drawImage(nextPipe, 0, nextPipe.height * 0.2, nextPipe.width, nextPipe.height * 0.7, left, botEnd - 2, pipeW, extraH);
        }
      }

      // Top pipe
      ctx.globalAlpha = pipeAlpha;
      ctx.drawImage(curPipeTop, left, topTop, pipeW, pipeH);
      if (isBlending) {
        ctx.globalAlpha = pipeAlpha * blend;
        ctx.drawImage(nextPipeTop, left, topTop, pipeW, pipeH);
      }
      if (topTop > 0) {
        ctx.globalAlpha = pipeAlpha;
        ctx.drawImage(curPipe, 0, curPipe.height * 0.2, curPipe.width, curPipe.height * 0.7, left, 0, pipeW, topTop + 2);
        if (isBlending) {
          ctx.globalAlpha = pipeAlpha * blend;
          ctx.drawImage(nextPipe, 0, nextPipe.height * 0.2, nextPipe.width, nextPipe.height * 0.7, left, 0, pipeW, topTop + 2);
        }
      }
      ctx.globalAlpha = 1;

      if (e.activeModifier !== GameModifier.NONE) {
        this.drawModifierPipeEffect(ctx, e.activeModifier, pipe, left, right, botTop, topBot, groundTopY, pipeAlpha, clock, e.hardMode);
      }
    }
    ctx.restore();

    // 3b. Wind gust streaks
    if (e.activeModifier === GameModifier.WIND_GUST) {
      const tiltY = -e.currentWindForce * 3.2;
      const len = w * 0.16;
      ctx.strokeStyle = "rgba(255,255,255,0.4)";
      ctx.lineWidth = 2;
      ctx.beginPath();
      for (let i = 0; i < 9; i++) {
        const sx = w - ((clock * (180 + i * 18) + i * 110) % (w + len));
        const sy = h * (0.10 + i * 0.085);
        ctx.moveTo(sx, sy);
        ctx.lineTo(sx + len, sy + tiltY);
      }
      ctx.stroke();
    }

    // 4. Ground + sand extension
    const gWorldH = 2.0;
    const gWorldW = gWorldH * (curGround.width / curGround.height);
    const gW = Math.max(1, Math.round(gWorldW * ppu));
    const gH = Math.max(1, Math.round(gWorldH * ppu));
    const gTopInt = Math.floor(groundTopY);

    ctx.fillStyle = isBlending ? lerpHex(curBiome.spec.sand, nextBiome.spec.sand, blend) : curBiome.spec.sand;
    ctx.fillRect(0, groundTopY + gH * 0.5, w, h - groundTopY);

    const gScroll = Math.round((e.groundScrollOffset * gW) % gW);
    for (let gx = -gScroll; gx < w; gx += gW) {
      ctx.globalAlpha = 1;
      ctx.drawImage(curGround, gx, gTopInt, gW + 1, gH);
      if (isBlending) {
        ctx.globalAlpha = blend;
        ctx.drawImage(nextGround, gx, gTopInt, gW + 1, gH);
      }
    }
    ctx.globalAlpha = 1;

    if (isHigh) {
      const depthTop = groundTopY + gH * 0.45;
      const gd = ctx.createLinearGradient(0, depthTop, 0, h);
      gd.addColorStop(0, "rgba(12,8,6,0)");
      gd.addColorStop(1, "rgba(12,8,6,0.165)");
      ctx.fillStyle = gd;
      ctx.fillRect(0, depthTop, w, h - depthTop);
    }

    // 4b. Ground crack
    this.drawGroundCrack(ctx, centerX, groundTopY, ppu);

    // 4c. Particles
    for (const p of this.particles) {
      if (p.age >= p.maxAge) continue;
      const life = 1 - Math.min(1, p.age / p.maxAge);
      ctx.globalAlpha = life * 0.92;
      ctx.fillStyle = p.color;
      const px = centerX + p.x * ppu;
      const py = centerY - p.y * ppu;
      const hs = p.size * 0.35 * (0.55 + 0.45 * life);
      ctx.fillRect(px - hs, py - hs, hs * 2, hs * 2);
    }
    ctx.globalAlpha = 1;

    // 5. Bird silhouette ground shadow (ADVANCED) + Bird sprite
    const birdCX = centerX + e.birdX * ppu;
    const birdCY = centerY - e.birdY * ppu;
    const birdScale = e.effectiveBirdScale;
    const birdW = Math.max(1, Math.round(FlappyGameEngine.BIRD_WIDTH * birdScale * ppu));
    const birdH = Math.max(1, Math.round(FlappyGameEngine.BIRD_HEIGHT * birdScale * ppu));
    const fi = Math.min(2, Math.max(0, e.wingFrameIndex));

    if (isHigh && this.defaultShadowFrames[fi]) {
      const alt = Math.min(8, Math.max(0, e.birdY - FlappyGameEngine.GROUND_TOP_Y));
      const norm = 1 - alt / 8;
      const shAlpha = (28 + norm * 82) / 255;
      const altScale = 0.68 + 0.36 * norm;
      const shW = Math.max(1, birdW * altScale);
      const shH = Math.max(1, birdH * 0.42 * altScale);
      ctx.globalAlpha = shAlpha;
      ctx.drawImage(this.defaultShadowFrames[fi], birdCX + 2 - shW * 0.5, groundTopY + shH * 0.38 - shH * 0.5, shW, shH);
      ctx.globalAlpha = 1;
    }

    const frame = this.birdFrames[fi] || this.defaultBirdFrames[fi];
    if (frame) {
      const drawW = birdW * (frame.width / 17);
      const drawH = birdH * (frame.height / 12);

      if (e.activeModifier !== GameModifier.NONE) {
        this.drawModifierBirdEffect(ctx, e.activeModifier, birdCX, birdCY, birdW, birdH, drawW, drawH, centerX, centerY, ppu, fi, clock, e.hardMode);
      }

      ctx.save();
      ctx.translate(birdCX, birdCY);
      if (this.groundSquashTimer > 0) {
        const sq = Math.min(1, this.groundSquashTimer / 0.36);
        ctx.scale(1 + 0.28 * sq, 1 - 0.28 * sq);
      }
      ctx.rotate((this.birdTiltDeg * Math.PI) / 180);
      ctx.globalAlpha = e.immune ? (Math.floor(performance.now() / 80) % 2 === 0 ? 0.45 : 1) : 1;
      ctx.drawImage(frame, -drawW * 0.5, -drawH * 0.5, drawW, drawH);
      ctx.restore();
      ctx.globalAlpha = 1;
    }

    if (isShaking) ctx.restore();

    if (e.activeModifier !== GameModifier.NONE) {
      this.drawModifierBorder(ctx, e.activeModifier, w, h, clock, e.hardMode);
    }

    if (this.mirrorMode) ctx.restore();

    if (isHigh) {
      const vg = ctx.createRadialGradient(w * 0.5, h * 0.48, 0, w * 0.5, h * 0.48, Math.max(w, h) * 0.78);
      vg.addColorStop(0, "rgba(0,0,0,0)");
      vg.addColorStop(0.65, "rgba(0,0,0,0)");
      vg.addColorStop(1, "rgba(6,10,22,0.13)");
      ctx.fillStyle = vg;
      ctx.fillRect(0, 0, w, h);
    }

    ctx.restore();
  }

  parseColorToRgb(str) {
    const m = str.match(/(\d+),\s*(\d+),\s*(\d+)/);
    return m ? [+m[1], +m[2], +m[3]] : [20, 20, 30];
  }

  drawCelestialShafts(ctx, w, groundY, cx, cy, hex, baseAlpha, scale, count = 2) {
    const endY = groundY * 0.62;
    const g = ctx.createLinearGradient(cx, cy, cx - w * 0.24, endY);
    g.addColorStop(0, rgba(hex, (baseAlpha / 255) * scale));
    g.addColorStop(1, rgba(hex, 0));
    ctx.fillStyle = g;
    for (let i = 0; i < count; i++) {
      const drift = Math.sin(this.ambientClock * 0.26 + i * 1.6) * w * 0.03;
      const bx0 = cx - 10 + i * 28 + drift;
      ctx.beginPath();
      ctx.moveTo(bx0, cy);
      ctx.lineTo(bx0 + 18, cy);
      ctx.lineTo(bx0 - w * 0.24, endY);
      ctx.lineTo(bx0 - w * 0.34, endY);
      ctx.closePath();
      ctx.fill();
    }
  }

  drawStarGlint(ctx, cx, cy, arm, th, col) {
    ctx.fillStyle = col;
    ctx.fillRect(cx - arm, cy - th * 0.5, arm * 2, th);
    ctx.fillRect(cx - th * 0.5, cy - arm, th, arm * 2);
  }

  drawBiomeCelestial(ctx, w, groundY, idx, a) {
    const cx = w * 0.77;
    const cy = groundY * 0.19;
    const r = w * 0.056;
    const t = this.ambientClock;
    const fillCircle = (x, y, rad, col) => {
      ctx.fillStyle = col;
      ctx.beginPath();
      ctx.arc(x, y, rad, 0, Math.PI * 2);
      ctx.fill();
    };
    const strokeCircle = (x, y, rad, lw, col) => {
      ctx.strokeStyle = col;
      ctx.lineWidth = lw;
      ctx.beginPath();
      ctx.arc(x, y, rad, 0, Math.PI * 2);
      ctx.stroke();
    };

    switch (idx) {
      case 0: // Sunny Meadow — Golden Sun + sunbeams
        this.drawCelestialShafts(ctx, w, groundY, cx, cy, "#FFF4C4", 28, a);
        fillCircle(cx, cy, r * 2.7, rgba("#FFF4C4", 0.14 * a));
        fillCircle(cx, cy, r * 1.65, rgba("#FFF4C4", 0.27 * a));
        fillCircle(cx, cy, r * 0.96, rgba("#FFFFF5", 0.76 * a));
        break;
      case 1: { // Amber Autumn — True transparent Dusk Harvest Crescent Moon
        fillCircle(cx, cy, r * 2.15, rgba("#FFF2D6", 0.14 * a));
        fillCircle(cx, cy, r * 1.42, rgba("#FFE6C2", 0.24 * a));
        const mc = this.moonCtx;
        const ms = 160;
        const mid = ms / 2;
        const mr = 40;
        mc.clearRect(0, 0, ms, ms);
        mc.globalCompositeOperation = "source-over";
        mc.fillStyle = rgba("#FFF6E3", 0.92 * a);
        mc.beginPath(); mc.arc(mid, mid, mr, 0, Math.PI * 2); mc.fill();
        mc.globalCompositeOperation = "destination-out";
        mc.beginPath(); mc.arc(mid + mr * 0.44, mid - mr * 0.16, mr * 0.88, 0, Math.PI * 2); mc.fill();
        mc.globalCompositeOperation = "source-over";
        const drawSz = (r * 1.04 / mr) * ms;
        ctx.drawImage(this.moonCanvas, cx - drawSz * 0.5, cy - drawSz * 0.5, drawSz, drawSz);
        this.drawStarGlint(ctx, cx - r * 1.35, cy - r * 0.55, r * 0.28, 2, rgba("#FFF8E6", 0.76 * a));
        break;
      }
      case 2: { // Abyssal Magma — Cracked Volcanic Blood Moon
        const p = 0.9 + 0.1 * Math.sin(t * 2.4);
        fillCircle(cx, cy, r * 2.5 * p, rgba("#CC2218", 0.20 * a));
        fillCircle(cx, cy, r * 1.48, rgba("#FF5A1F", 0.37 * a));
        fillCircle(cx, cy, r * 1.06, rgba("#FF7B24", 0.90 * a));
        fillCircle(cx - r * 0.18, cy - r * 0.18, r * 0.42, rgba("#FFE066", 0.84 * a));
        ctx.fillStyle = rgba("#2B0C10", 0.82 * a);
        ctx.fillRect(cx - r * 0.85, cy + r * 0.08, r * 1.57, r * 0.14);
        ctx.fillRect(cx - r * 0.35, cy - r * 0.65, r * 0.90, r * 0.17);
        ctx.fillRect(cx - r * 0.15, cy + r * 0.44, r * 0.80, r * 0.14);
        break;
      }
      case 3: // Astral Void — Ringed Violet Exoplanet
        fillCircle(cx, cy, r * 2.3, rgba("#A855F7", 0.19 * a));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(-22 * Math.PI / 180);
        ctx.strokeStyle = rgba("#E0B3FF", 0.6 * a); ctx.lineWidth = r * 0.22;
        ctx.beginPath(); ctx.ellipse(0, 0, r * 2.0, r * 0.48, 0, Math.PI, Math.PI * 2); ctx.stroke();
        ctx.restore();
        fillCircle(cx, cy, r * 1.02, rgba("#7C3AED", 0.92 * a));
        fillCircle(cx - r * 0.26, cy - r * 0.24, r * 0.56, rgba("#D8B4FE", 0.68 * a));
        fillCircle(cx + r * 0.30, cy + r * 0.22, r * 0.80, rgba("#1E1038", 0.65 * a));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(-22 * Math.PI / 180);
        ctx.strokeStyle = rgba("#93E5FF", 0.78 * a); ctx.lineWidth = r * 0.20;
        ctx.beginPath(); ctx.ellipse(0, 0, r * 2.0, r * 0.48, 0, 0, Math.PI); ctx.stroke();
        ctx.restore();
        break;
      case 4: { // Aurora — Emerald Crescent Moon
        const p = 0.85 + 0.15 * Math.sin(t * 1.8);
        fillCircle(cx, cy, r * 2.4 * p, rgba("#52FFBE", 0.17 * a));
        fillCircle(cx, cy, r * 1.5, rgba("#7CF7FF", 0.29 * a));
        fillCircle(cx, cy, r * 1.0, rgba("#D6FFF5", 0.90 * a));
        fillCircle(cx + r * 0.42, cy - r * 0.14, r * 0.86, rgba("#061326", a));
        this.drawStarGlint(ctx, cx - r * 1.35, cy - r * 0.7, r * 0.32, 2, rgba("#FFE57F", 0.82 * a));
        break;
      }
      case 5: // Sakura Spring
        fillCircle(cx, cy, r * 2.6, rgba("#FFC2DA", 0.21 * a));
        fillCircle(cx, cy, r * 1.6, rgba("#FFE4EE", 0.34 * a));
        fillCircle(cx, cy, r * 0.96, rgba("#FFF5F8", 0.86 * a));
        break;
      case 6: { // Atlantis
        const rip = 0.92 + 0.08 * Math.sin(t * 3.0);
        this.drawCelestialShafts(ctx, w, groundY, cx, cy, "#64F4E8", 34, a);
        strokeCircle(cx, cy, r * 1.85 * rip, 2.5, rgba("#A6FFF5", 0.41 * a));
        strokeCircle(cx, cy, r * 1.32, 2.0, rgba("#64F4E8", 0.56 * a));
        fillCircle(cx, cy, r * 0.90, rgba("#D8FFF9", 0.68 * a));
        break;
      }
      case 7: // Golden Pharaoh
        this.drawCelestialShafts(ctx, w, groundY, cx, cy, "#FFD447", 30, a);
        fillCircle(cx, cy, r * 2.8, rgba("#FFB82E", 0.18 * a));
        strokeCircle(cx, cy, r * 1.72, 2.2, rgba("#FFF0B3", 0.57 * a));
        fillCircle(cx, cy, r * 1.08, rgba("#FFE98A", 0.88 * a));
        break;
      case 8: // Rainforest
        this.drawCelestialShafts(ctx, w, groundY, cx, cy, "#D9FF8C", 28, a);
        fillCircle(cx, cy, r * 2.6, rgba("#9DFF70", 0.16 * a));
        fillCircle(cx, cy, r * 1.5, rgba("#E5FFB8", 0.32 * a));
        fillCircle(cx, cy, r * 0.90, rgba("#F5FFE0", 0.76 * a));
        break;
      case 9: // Glacier
        fillCircle(cx, cy, r * 2.3, rgba("#9BE8FF", 0.17 * a));
        strokeCircle(cx, cy, r * 1.62, 2.2, rgba("#D8F6FF", 0.57 * a));
        fillCircle(cx, cy, r * 0.96, rgba("#EBFBFF", 0.88 * a));
        this.drawStarGlint(ctx, cx, cy, r * 2.15, 2, rgba("#FFFFFF", 0.45 * a));
        break;
      case 10: // Cyberpunk Holo-Moon
        fillCircle(cx, cy, r * 2.3, rgba("#FF2E93", 0.19 * a));
        fillCircle(cx, cy, r * 1.06, rgba("#00F5FF", 0.86 * a));
        fillCircle(cx, cy + r * 0.25, r * 0.78, rgba("#FF2E93", 0.70 * a));
        ctx.fillStyle = rgba("#090418", 0.92 * a);
        for (let i = 0; i < 4; i++) ctx.fillRect(cx - r * 1.15, cy - r * 0.45 + i * r * 0.34, r * 2.3, r * 0.11);
        strokeCircle(cx, cy, r * 1.42, 2.2, rgba("#00F5FF", 0.68 * a));
        break;
      case 11: { // Mushroom Spore Lantern
        const p = 0.85 + 0.15 * Math.sin(t * 2.5);
        fillCircle(cx, cy, r * 2.1 * p, rgba("#45F5D8", 0.19 * a));
        fillCircle(cx - r * 0.22, cy, r * 0.65, rgba("#45F5D8", 0.80 * a));
        fillCircle(cx + r * 0.38, cy - r * 0.28, r * 0.46, rgba("#FF70D9", 0.76 * a));
        for (let i = 0; i < 3; i++) {
          const ang = t * (1.1 + i * 0.35) + i * 2.094;
          fillCircle(cx + Math.cos(ang) * r * (1.35 + (i % 2) * 0.28), cy + Math.sin(ang) * r * 0.95, r * 0.16, rgba(i % 2 === 0 ? "#A6FFF5" : "#FFB8EC", 0.82 * a));
        }
        break;
      }
      case 12: // Steampunk Brass Gear-Sun
        fillCircle(cx, cy, r * 2.2, rgba("#E0A04B", 0.16 * a));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(t * 0.24);
        ctx.fillStyle = rgba("#C6863E", 0.86 * a);
        for (let i = 0; i < 8; i++) {
          ctx.rotate(Math.PI / 4);
          ctx.fillRect(-r * 0.18, -r * 1.38, r * 0.36, r * 0.53);
        }
        ctx.restore();
        fillCircle(cx, cy, r * 1.0, rgba("#E8B464", 0.92 * a));
        strokeCircle(cx, cy, r * 0.66, r * 0.16, rgba("#6E4521", 0.78 * a));
        fillCircle(cx, cy, r * 0.34, rgba("#FFF2C8", 0.92 * a));
        break;
      case 13: // Candy Lollipop
        fillCircle(cx, cy, r * 2.2, rgba("#FF9EC7", 0.20 * a));
        fillCircle(cx, cy, r * 1.08, rgba("#FF78B8", 0.90 * a));
        fillCircle(cx, cy, r * 0.78, rgba("#FFF08A", 0.90 * a));
        fillCircle(cx, cy, r * 0.50, rgba("#FF78B8", 0.90 * a));
        fillCircle(cx, cy, r * 0.24, rgba("#FFFFFF", 0.94 * a));
        this.drawStarGlint(ctx, cx - r * 1.35, cy - r * 0.68, r * 0.34, 2.5, rgba("#FFFFFF", 0.88 * a));
        break;
      case 14: // Haunted Cratered Moon
        fillCircle(cx, cy, r * 2.3, rgba("#9EFFA6", 0.15 * a));
        fillCircle(cx, cy, r * 1.12, rgba("#DCEFD8", 0.88 * a));
        fillCircle(cx - r * 0.38, cy - r * 0.22, r * 0.26, rgba("#6B8570", 0.37 * a));
        fillCircle(cx + r * 0.32, cy + r * 0.28, r * 0.32, rgba("#6B8570", 0.37 * a));
        fillCircle(cx + r * 0.16, cy - r * 0.45, r * 0.16, rgba("#6B8570", 0.37 * a));
        break;
      case 15: { // Toxic Acid Sun
        const p = 0.88 + 0.12 * Math.sin(t * 3.1);
        fillCircle(cx, cy, r * 2.4 * p, rgba("#A8FF2E", 0.18 * a));
        strokeCircle(cx, cy, r * 1.56 * p, 2.5, rgba("#FFD82E", 0.59 * a));
        fillCircle(cx, cy, r * 0.98, rgba("#D2FF4D", 0.88 * a));
        fillCircle(cx, cy, r * 0.48, rgba("#F7FF9E", 0.78 * a));
        break;
      }
      case 16: { // Geode Prism Crystal
        const by = cy + Math.sin(t * 1.9) * r * 0.18;
        fillCircle(cx, by, r * 2.0, rgba("#70E8FF", 0.18 * a));
        ctx.fillStyle = rgba("#70E8FF", 0.86 * a);
        ctx.beginPath(); ctx.moveTo(cx, by - r * 1.45); ctx.lineTo(cx + r * 0.95, by); ctx.lineTo(cx, by + r * 1.45); ctx.lineTo(cx - r * 0.95, by); ctx.closePath(); ctx.fill();
        ctx.fillStyle = rgba("#FF85DF", 0.76 * a);
        ctx.beginPath(); ctx.moveTo(cx, by - r * 1.05); ctx.lineTo(cx + r * 0.46, by); ctx.lineTo(cx, by + r * 1.05); ctx.lineTo(cx - r * 0.46, by); ctx.closePath(); ctx.fill();
        this.drawStarGlint(ctx, cx - r * 0.25, by - r * 0.65, r * 0.36, 2, rgba("#FFFFFF", 0.92 * a));
        break;
      }
      case 17: { // Mars + Asteroid
        fillCircle(cx, cy, r * 2.1, rgba("#E87A4A", 0.19 * a));
        fillCircle(cx, cy, r * 0.72, rgba("#FFD0B2", 0.82 * a));
        const ax = cx - r * 1.95 + Math.sin(t * 0.6) * r * 0.38;
        const ay = cy + r * 0.85 + Math.cos(t * 0.6) * r * 0.14;
        ctx.fillStyle = rgba("#5C2C20", 0.9 * a);
        ctx.beginPath();
        ctx.moveTo(ax - r * 0.52, ay - r * 0.10); ctx.lineTo(ax - r * 0.18, ay - r * 0.42);
        ctx.lineTo(ax + r * 0.38, ay - r * 0.30); ctx.lineTo(ax + r * 0.58, ay + r * 0.12);
        ctx.lineTo(ax + r * 0.15, ay + r * 0.40); ctx.lineTo(ax - r * 0.42, ay + r * 0.28);
        ctx.closePath(); ctx.fill();
        fillCircle(ax - r * 0.1, ay + r * 0.04, r * 0.14, rgba("#3D1B14", 0.75 * a));
        break;
      }
      case 18: { // Storm Vortex + Lightning
        const fp = t % 4.6;
        const flash = fp < 0.14 || (fp >= 0.22 && fp <= 0.30);
        fillCircle(cx, cy, r * 2.4, rgba(flash ? "#D4F0FF" : "#4A6382", (flash ? 0.37 : 0.19) * a));
        strokeCircle(cx, cy, r * 1.18, 2.5, rgba(flash ? "#FFFFFF" : "#7DA1C4", (flash ? 0.82 : 0.43) * a));
        fillCircle(cx, cy, r * 0.85, rgba(flash ? "#E6F7FF" : "#263242", 0.82 * a));
        if (flash) {
          ctx.fillStyle = rgba("#E0F7FF", 0.94 * a);
          ctx.beginPath();
          ctx.moveTo(cx + r * 0.08, cy + r * 0.2); ctx.lineTo(cx - r * 0.42, cy + r * 1.45);
          ctx.lineTo(cx + r * 0.05, cy + r * 1.45); ctx.lineTo(cx - r * 0.32, cy + r * 2.8);
          ctx.lineTo(cx + r * 0.45, cy + r * 1.18); ctx.lineTo(cx + r * 0.02, cy + r * 1.18);
          ctx.closePath(); ctx.fill();
        }
        break;
      }
      case 19: { // Synthwave Outrun Sunset
        const sy = cy + groundY * 0.04;
        const sr = r * 1.42;
        fillCircle(cx, sy, sr * 1.85, rgba("#FF2E93", 0.20 * a));
        fillCircle(cx, sy, sr, rgba("#FFE066", 0.92 * a));
        ctx.fillStyle = rgba("#FF2E93", 0.84 * a);
        ctx.beginPath(); ctx.arc(cx, sy, sr, 0, Math.PI); ctx.fill();
        ctx.fillStyle = rgba("#12042B", a);
        for (let i = 0; i < 4; i++) ctx.fillRect(cx - sr - 4, sy + sr * (0.14 + i * 0.21), sr * 2 + 8, sr * (0.045 + i * 0.028));
        break;
      }
      case 20: // Sky Citadel
        this.drawCelestialShafts(ctx, w, groundY, cx, cy, "#FFFFFF", 34, a);
        fillCircle(cx, cy, r * 2.8, rgba("#FFFFFF", 0.19 * a));
        strokeCircle(cx, cy, r * 1.9, 2.2, rgba("#FFE484", 0.61 * a));
        strokeCircle(cx, cy, r * 1.42, 1.8, rgba("#FFFFFF", 0.70 * a));
        fillCircle(cx, cy, r * 1.0, rgba("#FFFFFA", 0.92 * a));
        break;
      case 21: // Bamboo Mist
        fillCircle(cx, cy, r * 2.5, rgba("#C8FFC2", 0.14 * a));
        fillCircle(cx, cy, r * 1.55, rgba("#E6FFE8", 0.27 * a));
        fillCircle(cx, cy, r * 0.92, rgba("#F5FFF6", 0.82 * a));
        break;
      case 22: { // Solar Corona
        const p = 0.9 + 0.1 * Math.sin(t * 4.2);
        this.drawCelestialShafts(ctx, w, groundY, cx, cy, "#FF8C1A", 38, a);
        fillCircle(cx, cy, r * 2.8 * p, rgba("#FF4500", 0.24 * a));
        ctx.strokeStyle = rgba("#FF9E2C", 0.76 * a); ctx.lineWidth = r * 0.16;
        ctx.beginPath(); ctx.ellipse(cx - r * 1.1, cy - r * 0.2, r * 0.65, r * 0.65, 0, 1.9, 5.0); ctx.stroke();
        ctx.beginPath(); ctx.ellipse(cx + r * 1.1, cy + r * 0.1, r * 0.65, r * 0.65, 0, 5.0, 8.1); ctx.stroke();
        fillCircle(cx, cy, r * 1.12, rgba("#FFF275", 0.92 * a));
        fillCircle(cx, cy, r * 0.62, rgba("#FFFFFF", 0.94 * a));
        break;
      }
      case 23: // Quantum Matrix
        fillCircle(cx, cy, r * 2.1, rgba("#38FF85", 0.16 * a));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(t * 0.38);
        ctx.strokeStyle = rgba("#38FF85", 0.76 * a); ctx.lineWidth = 2.2;
        ctx.strokeRect(-r * 1.05, -r * 1.05, r * 2.1, r * 2.1); ctx.restore();
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(-t * 0.56 + Math.PI / 4);
        ctx.strokeStyle = rgba("#C8FFD8", 0.86 * a); ctx.lineWidth = 2.2;
        ctx.strokeRect(-r * 0.78, -r * 0.78, r * 1.56, r * 1.56); ctx.restore();
        ctx.fillStyle = rgba("#38FF85", 0.92 * a);
        ctx.fillRect(cx - r * 0.3, cy - r * 0.3, r * 0.6, r * 0.6);
        break;
      case 24: // Event Horizon Black Hole
        fillCircle(cx, cy, r * 2.4, rgba("#FF9F2E", 0.19 * a));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(-18 * Math.PI / 180);
        ctx.strokeStyle = rgba("#FF7B1F", 0.7 * a); ctx.lineWidth = r * 0.36;
        ctx.beginPath(); ctx.ellipse(0, 0, r * 2.2, r * 0.44, 0, Math.PI, Math.PI * 2); ctx.stroke();
        ctx.restore();
        fillCircle(cx, cy, r * 1.04, rgba("#FFEBAA", 0.92 * a));
        fillCircle(cx, cy, r * 0.88, rgba("#04030A", a));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate(-18 * Math.PI / 180);
        ctx.strokeStyle = rgba("#FFC85C", 0.86 * a); ctx.lineWidth = r * 0.28;
        ctx.beginPath(); ctx.ellipse(0, 0, r * 2.2, r * 0.44, 0, 0, Math.PI); ctx.stroke();
        ctx.restore();
        break;
      default: { // 25: Prismatic Infinity
        const hp = (t * 0.45) % PRISM_COLORS.length;
        const i0 = Math.floor(hp) % PRISM_COLORS.length;
        const i1 = (i0 + 1) % PRISM_COLORS.length;
        const f = hp - Math.floor(hp);
        const colA = lerpHex(PRISM_COLORS[i0], PRISM_COLORS[i1], f);
        const colB = lerpHex(PRISM_COLORS[(i0 + 2) % PRISM_COLORS.length], PRISM_COLORS[(i1 + 2) % PRISM_COLORS.length], f);
        fillCircle(cx, cy, r * 2.7, colA.replace("rgb(", "rgba(").replace(")", `,${0.2 * a})`));
        ctx.save(); ctx.translate(cx, cy); ctx.rotate((Math.sin(t * 0.7) * 18 - 16) * Math.PI / 180);
        ctx.strokeStyle = colB.replace("rgb(", "rgba(").replace(")", `,${0.76 * a})`); ctx.lineWidth = r * 0.16;
        ctx.beginPath(); ctx.ellipse(0, 0, r * 2.0, r * 0.52, 0, 0, Math.PI * 2); ctx.stroke();
        ctx.restore();
        this.drawStarGlint(ctx, cx, cy, r * 2.0, r * 0.22, colA.replace("rgb(", "rgba(").replace(")", `,${0.78 * a})`));
        fillCircle(cx, cy, r * 0.76, rgba("#FFFFFF", 0.94 * a));
        break;
      }
    }
  }

  drawBiomeSkyClouds(ctx, w, groundY, idx, a) {
    const colors = [
      "#FFFFFF", "#FFD2A6", "#4A181D", "#9B6BFF", "#52FFBE", "#FFE6EE",
      "#6EF5E8", "#FFE29E", "#B8FFCC", "#E6F8FF", "#00F5FF", "#5CFFD6",
      "#E8D2B5", "#FFD6EA", "#A8C4B8", "#9EBD42", "#9EC8FF", "#E89B76",
      "#3C4B61", "#FF2E93", "#FFFFFF", "#DDFCE0", "#FF7B24", "#38FF85",
      "#FFB86B", "#B5E8FF",
    ];
    const colHex = colors[idx] || "#FFFFFF";
    const baseA = [0, 5, 13, 20].includes(idx) ? 0.23 : [2, 18].includes(idx) ? 0.19 : [3, 4, 10, 11, 16, 19, 23, 24, 25].includes(idx) ? 0.095 : 0.14;
    const wispy = [3, 4, 6, 7, 9, 10, 17, 19, 21, 22, 23, 24, 25].includes(idx);
    ctx.fillStyle = rgba(colHex, baseA * a);
    for (let i = 0; i < 3; i++) {
      const cw = w * (wispy ? 0.30 : 0.23 + (i % 2) * 0.07);
      const ch = cw * (wispy ? 0.11 : 0.23);
      const speed = 13 + i * 4.5;
      const cx = w + cw - ((this.ambientClock * speed + i * w * 0.48) % (w + cw * 2));
      const cy = groundY * (0.14 + i * 0.08);
      ctx.beginPath();
      ctx.roundRect(cx - cw * 0.5, cy - ch * 0.5, cw, ch, ch * 0.5);
      if (!wispy) {
        ctx.roundRect(cx - cw * 0.28, cy - ch * 0.85, cw * 0.52, ch * 1.03, ch * 0.5);
      }
      ctx.fill();
    }
  }

  drawBiomeAtmosphere(ctx, w, groundY, curSpec, nextSpec, blend, isHigh) {
    const spec = blend > 0.5 ? nextSpec : curSpec;
    const aScale = curSpec === nextSpec ? 1 : blend > 0.5 ? (blend - 0.5) * 2 : (0.5 - blend) * 2;
    if (aScale <= 0.04) return;
    const clock = this.ambientClock;

    if (spec.stars) {
      const skyLimit = groundY * 0.62;
      const starCount = isHigh ? 18 : 10;
      for (let i = 0; i < starCount; i++) {
        const px = w - ((clock * (10 + (i % 4) * 4.5) + i * 131) % (w + 16));
        const py = (((i * 59 + 13) % 88) / 100) * skyLimit + 8;
        const tw = 0.3 + 0.7 * (0.5 + 0.5 * Math.sin(clock * (1.8 + (i % 3) * 0.8) + i * 1.9));
        ctx.fillStyle = `rgba(255,255,255,${aScale * 0.7 * tw})`;
        if (i % 3 === 0) {
          ctx.fillRect(px - 2, py, 5, 1.5);
          ctx.fillRect(px, py - 2, 1.5, 5);
        } else {
          ctx.fillRect(px, py, 2.5, 2.5);
        }
      }
      if (spec.shoot) {
        const local = clock % 6.5;
        if (local < 0.85) {
          const p = local / 0.85;
          const sx = w * (0.88 - p * 0.55);
          const sy = skyLimit * (0.10 + p * 0.38);
          ctx.fillStyle = `rgba(255,245,212,${(1 - p) * aScale * 0.7})`;
          ctx.fillRect(sx, sy, 4, 2.5);
          ctx.fillRect(sx + 4, sy - 2, 7, 2);
          ctx.fillRect(sx + 11, sy - 4, 9, 1.5);
        }
      }
    }

    if (!spec.style || !spec.colors.length) return;
    const count = isHigh ? 17 : 11;
    const cols = spec.colors;
    if (spec.style === 1) {
      for (let i = 0; i < count; i++) {
        const px = w - ((clock * (36 + i * 5) + i * 97) % (w + 16));
        const py = (clock * (30 + i * 4.5) + i * 71) % groundY;
        const wob = Math.sin(clock * 2.8 + i) * 6;
        ctx.fillStyle = rgba(cols[i % cols.length], 0.86 * aScale);
        ctx.fillRect(px, py + wob, 5.5, 3.5);
      }
    } else if (spec.style === 2) {
      for (let i = 0; i < count; i++) {
        const px = (((i * 89 + 19) % 100) / 100) * w + Math.sin(clock * 2.3 + i) * 10;
        const py = groundY - ((clock * (38 + i * 6) + i * 81) % groundY);
        ctx.fillStyle = rgba(cols[i % cols.length], 0.86 * aScale);
        ctx.fillRect(px, py, 4.5, 4.5);
      }
    } else if (spec.style === 3) {
      for (let i = 0; i < count; i++) {
        const px = w - ((clock * (28 + i * 4) + i * 93) % (w + 14));
        const py = (((i * 73 + 15) % 90) / 100) * groundY + Math.sin(clock * 1.8 + i) * 10;
        ctx.fillStyle = rgba(cols[i % cols.length], 0.8 * aScale);
        ctx.fillRect(px, py, 4.5, 3.5);
      }
    } else if (spec.style === 4) {
      for (let i = 0; i < count + 2; i++) {
        const px = w - ((clock * (24 + i * 3.5) + i * 101) % (w + 14));
        const py = (((i * 67 + 11) % 88) / 100) * groundY + Math.sin(clock * 2.0 + i * 1.3) * 8;
        const tw = 0.45 + 0.55 * Math.sin(clock * 3.4 + i * 1.7);
        ctx.fillStyle = rgba(cols[i % cols.length], 0.86 * aScale * tw);
        ctx.fillRect(px, py, 4.5, 4.5);
      }
    } else if (spec.style === 5) {
      for (let i = 0; i < 5; i++) {
        const px = w - ((clock * (16 + (i % 3) * 6) + i * 133) % (w + 32)) + 12;
        const py = groundY * (0.11 + i * 0.08) + Math.sin(clock * 1.1 + i * 1.7) * 4;
        const up = Math.sin(clock * 5.2 + i * 1.9) > 0;
        ctx.fillStyle = rgba(cols[i % cols.length], 0.5 * aScale);
        ctx.fillRect(px, py, 3, 2);
        if (up) {
          ctx.fillRect(px - 3.5, py - 2, 3.5, 2);
          ctx.fillRect(px + 3, py - 2, 3.5, 2);
        } else {
          ctx.fillRect(px - 3.5, py + 1, 3.5, 2);
          ctx.fillRect(px + 3, py + 1, 3.5, 2);
        }
      }
    } else if (spec.style === 6) {
      for (let i = 0; i < count + 4; i++) {
        const px = w - ((clock * (22 + i * 3.5) + i * 89) % (w + 10));
        const py = ((clock * (120 + (i % 4) * 20) + i * 67) % (groundY + 12)) - 12;
        ctx.fillStyle = rgba(cols[i % cols.length], 0.66 * aScale);
        ctx.fillRect(px, py, 2, 9);
      }
    } else if (spec.style === 7) {
      for (let i = 0; i < count; i++) {
        const sz = i % 3 === 0 ? 6.5 : 4.5;
        const px = (((i * 83 + 17) % 100) / 100) * w + Math.sin(clock * 1.9 + i * 1.1) * 9;
        const py = groundY - ((clock * (26 + i * 4) + i * 79) % groundY);
        ctx.fillStyle = rgba(cols[0], 0.55 * aScale);
        ctx.fillRect(px, py, sz, sz);
        ctx.fillStyle = rgba(cols[cols.length - 1], 0.85 * aScale);
        ctx.fillRect(px + 1, py + 1, 1.8, 1.8);
      }
    }
  }

  drawModifierWorldEffect(ctx, mod, w, groundY, clock, hard) {
    const sm = hard ? 1.32 : 1.0;
    if (mod === GameModifier.VARIABLE_SPACING) {
      for (let i = 0; i < 5; i++) {
        const ph = (clock * (0.9 + i * 0.25) * sm + i * 0.37) % 1;
        const y = groundY * (0.14 + i * 0.17) + Math.sin(clock * 7 + i * 2.1) * 9;
        const sw = 32 + (i % 3) * 22;
        ctx.fillStyle = i % 2 === 0 ? "rgba(255,61,245,0.24)" : "rgba(0,245,255,0.24)";
        ctx.fillRect((w + sw) * ph - sw, y, sw, 2.5);
      }
    } else if (mod === GameModifier.STRONG_GRAVITY) {
      ctx.fillStyle = "rgba(255,77,66,0.24)";
      for (let i = 0; i < 9; i++) {
        const px = (((i * 79 + 23) % 94 + 3) / 100) * w;
        const py = ((clock * (200 + (i % 3) * 55) * sm + i * 95) % (groundY + 30)) - 30;
        ctx.fillRect(px, py, 2.2, 18 + (i % 3) * 10);
      }
    } else if (mod === GameModifier.LOW_GRAVITY) {
      for (let i = 0; i < 10; i++) {
        const px = (((i * 91 + 17) % 92 + 4) / 100) * w + Math.sin(clock * 1.6 + i * 1.3) * 10;
        const py = groundY - ((clock * (26 + (i % 4) * 8) * sm + i * 77) % groundY);
        const tw = 0.45 + 0.55 * Math.sin(clock * 2.5 + i * 1.7);
        ctx.fillStyle = `rgba(228,220,255,${tw * 0.5})`;
        const sz = i % 3 === 0 ? 4.5 : 3;
        ctx.fillRect(px, py, sz, sz);
      }
    } else if (mod === GameModifier.GHOST_PIPES) {
      for (let i = 0; i < 8; i++) {
        const px = w - ((clock * (18 + (i % 3) * 9) * sm + i * 107) % (w + 18));
        const py = groundY * (0.16 + (i % 5) * 0.16) + Math.sin(clock * 1.7 + i * 2) * 12;
        const tw = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(clock * 2.4 + i * 1.5));
        ctx.fillStyle = `rgba(192,132,252,${tw * 0.45})`;
        ctx.fillRect(px, py, 5, 5);
      }
    }
  }

  drawModifierPipeEffect(ctx, mod, pipe, left, right, botTop, topBot, groundTop, alpha, clock, hard) {
    const midX = (left + right) * 0.5;
    if (mod === GameModifier.MOVING_PIPES && Math.abs(pipe.verticalVelocity) > 0.12) {
      const bob = Math.sin(clock * 9) * 2;
      ctx.fillStyle = "rgba(255,190,66,0.9)";
      if (pipe.verticalVelocity > 0) {
        const ay = botTop + 10 - bob;
        ctx.fillRect(midX - 2, ay - 4, 4, 3);
        ctx.fillRect(midX - 5, ay - 1, 10, 3);
        ctx.fillRect(midX - 8, ay + 2, 16, 2.5);
      } else {
        const ay = topBot - 10 + bob;
        ctx.fillRect(midX - 8, ay - 4, 16, 2.5);
        ctx.fillRect(midX - 5, ay - 1, 10, 3);
        ctx.fillRect(midX - 2, ay + 2, 4, 3);
      }
    } else if (mod === GameModifier.TIGHT_SQUEEZE) {
      const p = 0.65 + 0.35 * Math.sin(clock * (hard ? 11 : 8));
      ctx.fillStyle = `rgba(255,46,99,${p * 0.88})`;
      ctx.fillRect(left - 1, topBot - 3.5, right - left + 2, 4.5);
      ctx.fillRect(left - 1, botTop - 1, right - left + 2, 4.5);
    } else if (mod === GameModifier.PULSE_GAPS) {
      const br = 0.5 + 0.5 * Math.sin(clock * this.engine.pulseGapFrequency + pipe.ghostPhase);
      const th = 2 + br * 3.5;
      ctx.fillStyle = `rgba(20,241,149,${0.37 + br * 0.55})`;
      ctx.fillRect(left - 1, topBot - th, right - left + 2, th + 1);
      ctx.fillRect(left - 1, botTop - 1, right - left + 2, th + 1);
    } else if (mod === GameModifier.GHOST_PIPES && alpha > 0.08 && alpha < 0.78) {
      ctx.fillStyle = `rgba(192,132,252,${alpha * 0.55})`;
      ctx.fillRect(left - 1, topBot - 3, right - left + 2, 4);
      ctx.fillRect(left - 1, botTop - 1, right - left + 2, 4);
    } else if (mod === GameModifier.STAIRCASE) {
      ctx.fillStyle = "rgba(59,130,246,0.65)";
      ctx.fillRect(left - 1, topBot - 2, right - left + 2, 3);
      ctx.fillRect(left - 1, botTop - 1, right - left + 2, 3);
      const sw = 6;
      const ex = midX - sw * 1.5;
      const by = groundTop - botTop >= 46 ? botTop + 38 : topBot - 16;
      ctx.fillStyle = "rgba(37,99,235,0.82)";
      ctx.fillRect(ex, by - 5, sw, 5);
      ctx.fillRect(ex + sw, by - 10, sw, 10);
      ctx.fillRect(ex + sw * 2, by - 15, sw, 15);
      ctx.fillStyle = "rgba(191,219,254,0.9)";
      ctx.fillRect(ex, by - 5, sw, 2);
      ctx.fillRect(ex + sw, by - 10, sw, 2);
      ctx.fillRect(ex + sw * 2, by - 15, sw, 2);
    }
  }

  drawModifierBirdEffect(ctx, mod, cx, cy, birdW, birdH, drawW, drawH, centerX, centerY, ppu, fi, clock, hard) {
    const sm = hard ? 1.32 : 1.0;
    if (mod === GameModifier.DOUBLE_POINTS) {
      const r = birdW * 0.72 * (1 + 0.14 * Math.sin(clock * 7 * sm));
      ctx.fillStyle = "rgba(255,212,71,0.35)";
      ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.fill();
      ctx.strokeStyle = "rgba(255,243,168,0.72)"; ctx.lineWidth = 2;
      ctx.beginPath(); ctx.arc(cx, cy, r * 0.86, 0, Math.PI * 2); ctx.stroke();
      for (let i = 0; i < 3; i++) {
        const ang = clock * 3.4 * sm + i * 2.0944;
        this.drawStarGlint(ctx, cx + Math.cos(ang) * (r + 4), cy + Math.sin(ang) * (r + 4), 3, 1.5, "rgba(255,245,184,0.94)");
      }
    } else if (mod === GameModifier.TURBO_RUSH) {
      const sx = cx - birdW * 0.42;
      for (let i = 0; i < 4; i++) {
        const fl = 0.62 + 0.38 * Math.sin(clock * 24 + i * 1.9);
        const len = birdW * (0.55 + (i % 3) * 0.28) * fl;
        const sy = cy + (i - 1.5) * (birdH * 0.26);
        ctx.fillStyle = i === 1 || i === 2 ? "rgba(255,242,166,0.9)" : "rgba(255,136,0,0.8)";
        ctx.fillRect(sx - len, sy - 1.8, len, 3.6);
      }
    } else if (mod === GameModifier.SLOW_MOTION) {
      const ef = this.cyanEchoFrames[fi];
      if (ef) {
        for (let i = this.echoes.length - 1; i >= 0; i--) {
          const ec = this.echoes[i];
          const ex = centerX + ec.x * ppu;
          const ey = centerY - ec.y * ppu;
          ctx.save();
          ctx.translate(ex, ey);
          ctx.rotate((ec.tilt * Math.PI) / 180);
          ctx.globalAlpha = i === 0 ? 0.45 : i === 1 ? 0.29 : 0.16;
          ctx.drawImage(ef, -drawW * 0.5, -drawH * 0.5, drawW, drawH);
          ctx.restore();
        }
        ctx.globalAlpha = 1;
      }
    } else if (mod === GameModifier.TINY_BIRD) {
      const pad = Math.max(12, birdW * 0.72);
      const arm = 6, th = 2;
      ctx.fillStyle = "rgba(59,255,156,0.9)";
      ctx.fillRect(cx - pad, cy - pad, arm, th); ctx.fillRect(cx - pad, cy - pad, th, arm);
      ctx.fillRect(cx + pad - arm, cy - pad, arm, th); ctx.fillRect(cx + pad - th, cy - pad, th, arm);
      ctx.fillRect(cx - pad, cy + pad - th, arm, th); ctx.fillRect(cx - pad, cy + pad - arm, th, arm);
      ctx.fillRect(cx + pad - arm, cy + pad - th, arm, th); ctx.fillRect(cx + pad - th, cy + pad - arm, th, arm);
    } else if (mod === GameModifier.GIANT_BIRD && this.modeFlapPulseTimer > 0) {
      const t = 1 - Math.min(1, this.modeFlapPulseTimer / 0.32);
      ctx.strokeStyle = `rgba(255,159,67,${(1 - t) * 0.8})`; ctx.lineWidth = 3 * (1 - t * 0.4);
      ctx.beginPath(); ctx.arc(cx, cy, birdW * (0.48 + t * 0.62), 0, Math.PI * 2); ctx.stroke();
    } else if (mod === GameModifier.HYPER_FLAP && this.modeFlapPulseTimer > 0) {
      const t = 1 - Math.min(1, this.modeFlapPulseTimer / 0.18);
      const dist = birdW * (0.46 + t * 0.48);
      ctx.fillStyle = `rgba(226,255,77,${(1 - t) * 0.94})`;
      for (let i = 0; i < 4; i++) {
        const ang = i * Math.PI * 0.5 + Math.PI * 0.25;
        ctx.fillRect(cx + Math.cos(ang) * dist - 2.5, cy + Math.sin(ang) * dist - 2.5, 5, 5);
      }
    } else if (mod === GameModifier.STRONG_GRAVITY) {
      const fall = this.engine.birdVelocityY < 0 ? Math.min(1, -this.engine.birdVelocityY / 6.5) : 0;
      const ay = cy + birdH * 0.72;
      ctx.fillStyle = `rgba(255,77,66,${0.48 + fall * 0.4})`;
      ctx.fillRect(cx - 8, ay, 16, 2.5);
      ctx.fillRect(cx - 5, ay + 2.5, 10, 2.5);
      ctx.fillRect(cx - 2.5, ay + 5, 5, 2.5);
    } else if (mod === GameModifier.LOW_GRAVITY && this.modeFlapPulseTimer > 0) {
      const t = 1 - Math.min(1, this.modeFlapPulseTimer / 0.44);
      ctx.strokeStyle = `rgba(228,220,255,${(1 - t) * 0.8})`; ctx.lineWidth = 2.5;
      ctx.beginPath(); ctx.ellipse(cx, cy + birdH * (0.4 + t * 0.8), birdW * (0.45 + t * 0.65), birdH * 0.24, 0, 0, Math.PI * 2); ctx.stroke();
    }
  }

  drawModifierBorder(ctx, mod, w, h, clock, hard) {
    const sm = hard ? 1.32 : 1.0;
    const map = {
      MOVING_PIPES: ["#FFBE42", 0.52 + 0.16 * Math.sin(clock * 5 * sm)],
      VARIABLE_SPACING: ["#FF3DF5", 0.46 + 0.2 * Math.sin(clock * 7 * sm)],
      STRONG_GRAVITY: ["#FF4D42", 0.52 + 0.2 * Math.sin(clock * 6 * sm)],
      LOW_GRAVITY: ["#C4B5FD", 0.42 + 0.2 * Math.sin(clock * 3 * sm)],
      TINY_BIRD: ["#3BFF9C", 0.45 + 0.2 * Math.sin(clock * 5.2 * sm)],
      GIANT_BIRD: ["#FF6B2B", 0.48 + 0.2 * Math.sin(clock * 4.8 * sm)],
      TURBO_RUSH: ["#FFAE00", 0.50 + 0.24 * Math.sin(clock * 9.5 * sm)],
      WIND_GUST: ["#7CF7FF", 0.36 + 0.34 * Math.min(1, Math.abs(this.engine.currentWindForce) / 5.6)],
      GHOST_PIPES: ["#A855F7", 0.36 + 0.24 * Math.sin(clock * 2.5 * sm)],
      DOUBLE_POINTS: ["#FFD447", 0.44 + 0.24 * Math.sin(clock * 5 * sm)],
      TIGHT_SQUEEZE: ["#FF2E63", 0.44 + 0.24 * Math.sin(clock * 6.2 * sm)],
      HYPER_FLAP: ["#C8FF00", 0.48 + 0.25 * Math.sin(clock * 10.5 * sm)],
      STAIRCASE: ["#3B82F6", 0.42 + 0.2 * Math.sin(clock * 4.2 * sm)],
      PULSE_GAPS: ["#14F195", 0.36 + 0.32 * (0.5 + 0.5 * Math.sin(clock * this.engine.pulseGapFrequency))],
      SLOW_MOTION: ["#5CE1FF", 0.40 + 0.24 * Math.sin(clock * 4 * sm)],
    };
    const spec = map[mod.id];
    if (!spec) return;
    const [hex, a] = spec;
    const clamped = Math.min(0.86, a + (hard ? 0.08 : 0));
    ctx.strokeStyle = rgba(hex, clamped * 0.38);
    ctx.lineWidth = 11;
    ctx.strokeRect(5.5, 5.5, w - 11, h - 11);
    ctx.strokeStyle = rgba(hex, clamped);
    ctx.lineWidth = 4;
    ctx.strokeRect(2, 2, w - 4, h - 4);
  }

  drawGroundCrack(ctx, centerX, groundTopY, ppu) {
    if (this.groundCrackTimer <= 0) return;
    const a = Math.min(1, this.groundCrackTimer / 0.5) * 0.84;
    const cx = centerX + this.groundCrackWorldX * ppu;
    ctx.fillStyle = `rgba(47,36,28,${a})`;
    ctx.fillRect(cx - 18, groundTopY - 1, 36, 4);
    ctx.fillRect(cx - 12, groundTopY + 3, 6, 5);
    ctx.fillRect(cx - 7, groundTopY + 8, 4, 5);
    ctx.fillRect(cx + 5, groundTopY + 3, 6, 5);
    ctx.fillRect(cx + 10, groundTopY + 8, 4, 5);
    ctx.fillRect(cx - 2, groundTopY + 3, 4, 8);
  }
}

// Pixelated Clash-of-Clans-style Egg Hatch canvas renderer
export function renderEggHatchCanvas(canvas, skin, stage, shakeT, burstT, birdImg) {
  const ctx = canvas.getContext("2d");
  const w = canvas.width;
  const h = canvas.height;
  ctx.clearRect(0, 0, w, h);
  ctx.imageSmoothingEnabled = false;

  const cx = w * 0.5;
  const cy = h * 0.52;

  // Radial glow
  const glowR = w * (stage >= 4 ? 0.56 : 0.38);
  const rg = ctx.createRadialGradient(cx, cy, 4, cx, cy, glowR);
  rg.addColorStop(0, rgba(skin.eggSpotColor, stage >= 4 ? 0.72 : 0.42));
  rg.addColorStop(1, "rgba(0,0,0,0)");
  ctx.fillStyle = rg;
  ctx.fillRect(0, 0, w, h);

  if (stage >= 4) {
    // Rotating sunburst rays behind hatched bird
    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(burstT * 0.9);
    ctx.fillStyle = rgba(skin.eggShellPrimary, 0.25);
    for (let i = 0; i < 10; i++) {
      ctx.rotate((Math.PI * 2) / 10);
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.lineTo(-14, -w * 0.55);
      ctx.lineTo(14, -w * 0.55);
      ctx.closePath();
      ctx.fill();
    }
    ctx.restore();

    if (birdImg) {
      const pop = 1 - Math.exp(-burstT * 8) * Math.cos(burstT * 12);
      const scale = Math.max(0.1, pop);
      const drawW = 112 * scale * (birdImg.width / 17);
      const drawH = 80 * scale * (birdImg.height / 12);
      const bob = Math.sin(burstT * 6) * 5;
      ctx.drawImage(birdImg, cx - drawW * 0.5, cy - drawH * 0.5 + bob, drawW, drawH);
    }
    return;
  }

  // Pixel egg grid (13x15 blocks)
  const u = Math.floor(Math.min(w, h) / 20);
  const ox = cx - 6.5 * u;
  const oy = cy - 7.5 * u;
  const wobble = shakeT > 0 ? Math.sin(shakeT * 52) * 0.16 * shakeT : 0;

  ctx.save();
  ctx.translate(cx, cy + 4 * u);
  ctx.rotate(wobble);
  ctx.translate(-cx, -(cy + 4 * u));

  const rows = [
    "     OOO     ",
    "   OOPPPOO   ",
    "  OPPPPPPOO  ",
    "  OPPPSSPPO  ",
    " OPPPPSSPPPO ",
    " OPPPSSPPPPO ",
    "OPPPPPPPPPPPO",
    "OPPPPPPPSPPPO",
    "OPPPPPPSSPPPO",
    "OPPPPPPPPPPPO",
    " OSSSSPPSSSO ",
    " OSSSSSSSSSO ",
    "  OSSSSSSSO  ",
    "   OOOOOOO   ",
  ];
  for (let r = 0; r < rows.length; r++) {
    for (let c = 0; c < rows[r].length; c++) {
      const ch = rows[r][c];
      if (ch === " ") continue;
      ctx.fillStyle = ch === "O" ? "#2F241C" : ch === "P" ? skin.eggShellPrimary : ch === "S" ? skin.eggShellSecondary : skin.eggSpotColor;
      ctx.fillRect(ox + c * u, oy + r * u, u + 0.5, u + 0.5);
    }
  }

  // Progressive realistic branching pixel cracks per tap stage (1..3)
  if (stage >= 1) {
    ctx.fillStyle = "#1F160E";
    ctx.fillRect(ox + 6 * u, oy + 5 * u, u, u);
    ctx.fillRect(ox + 5 * u, oy + 6 * u, u, u);
    ctx.fillRect(ox + 6 * u, oy + 7 * u, u, u);
  }
  if (stage >= 2) {
    ctx.fillStyle = "#1F160E";
    ctx.fillRect(ox + 4 * u, oy + 7 * u, u, u);
    ctx.fillRect(ox + 3 * u, oy + 8 * u, u, u);
    ctx.fillRect(ox + 7 * u, oy + 6 * u, u, u);
    ctx.fillRect(ox + 8 * u, oy + 7 * u, u, u);
    // Warm light leaking out
    ctx.fillStyle = "#FFF8CC";
    ctx.fillRect(ox + 6 * u + 2, oy + 6 * u + 2, u - 4, u - 4);
  }
  if (stage >= 3) {
    ctx.fillStyle = "#1F160E";
    ctx.fillRect(ox + 2 * u, oy + 7 * u, u, u);
    ctx.fillRect(ox + 9 * u, oy + 6 * u, u, u);
    ctx.fillRect(ox + 10 * u, oy + 7 * u, u, u);
    ctx.fillStyle = "#FFFFFF";
    ctx.fillRect(ox + 5 * u + 1, oy + 6 * u + 1, 3 * u - 2, u - 2);
  }
  ctx.restore();
}
