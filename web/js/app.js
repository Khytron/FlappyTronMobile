// FlappyTron Mobile v1.3.0 — Web Edition Glue (iPhone Safari + Desktop)
import { initStorage, GamePreferences } from "./storage.js";
import { LeaderboardRepository, sanitizePlayerName, isValidPlayerName, MAX_NAME_LENGTH } from "./leaderboard.js";
import { FlashcardRepository, MAX_CUSTOM_DECKS } from "./flashcards.js";
import { BirdSkinCatalog, SKIN_RARITIES } from "./skins.js";
import { SoundController } from "./audio.js";
import { FlappyGameEngine, GameModifier, GamePhase } from "./engine.js";
import { FlappyRenderer, renderEggHatchCanvas } from "./renderer.js";

// Crisp pixel-art inline SVGs matching the Android Compose canvas icons
const ICONS = {
  pause: `<svg viewBox="0 0 10 10"><rect x="2" y="1.4" width="2.2" height="7.2" fill="#1F9D38"/><rect x="5.8" y="1.4" width="2.2" height="7.2" fill="#1F9D38"/></svg>`,
  play: `<svg viewBox="0 0 10 10"><rect x="2" y="1.2" width="1.6" height="7.6" fill="#1F9D38"/><rect x="3.6" y="2.2" width="1.6" height="5.6" fill="#1F9D38"/><rect x="5.2" y="3.2" width="1.6" height="3.6" fill="#1F9D38"/><rect x="6.8" y="4.2" width="1.6" height="1.6" fill="#1F9D38"/></svg>`,
  music: (lvl) => {
    const col = lvl === 0 ? "#E0533C" : "#7B4AC7";
    let bars = "";
    if (lvl === 0) {
      bars = `<rect x="6.4" y="3.2" width="1.2" height="1.2" fill="#E0533C"/><rect x="8.4" y="3.2" width="1.2" height="1.2" fill="#E0533C"/><rect x="7.4" y="4.4" width="1.2" height="1.2" fill="#E0533C"/><rect x="6.4" y="5.6" width="1.2" height="1.2" fill="#E0533C"/><rect x="8.4" y="5.6" width="1.2" height="1.2" fill="#E0533C"/>`;
    } else {
      if (lvl >= 1) bars += `<rect x="6.6" y="5.8" width="1" height="2.2" fill="#1F9D38"/>`;
      if (lvl >= 2) bars += `<rect x="7.9" y="4.2" width="1" height="3.8" fill="#1F9D38"/>`;
      if (lvl >= 3) bars += `<rect x="9.1" y="2.6" width="0.9" height="5.4" fill="#1F9D38"/>`;
    }
    return `<svg viewBox="0 0 10 10"><rect x="3.1" y="1.4" width="1.3" height="5.8" fill="${col}"/><rect x="3.1" y="1.4" width="3" height="1.3" fill="${col}"/><rect x="4.8" y="2.5" width="1.3" height="1.4" fill="${col}"/><rect x="1" y="6" width="3.4" height="2.6" fill="${col}"/>${bars}</svg>`;
  },
  sfx: (lvl) => {
    const col = lvl === 0 ? "#E0533C" : "#1F9D38";
    let waves = "";
    if (lvl === 0) {
      waves = `<rect x="6.4" y="3.2" width="1.2" height="1.2" fill="#E0533C"/><rect x="8.4" y="3.2" width="1.2" height="1.2" fill="#E0533C"/><rect x="7.4" y="4.4" width="1.2" height="1.2" fill="#E0533C"/><rect x="6.4" y="5.6" width="1.2" height="1.2" fill="#E0533C"/><rect x="8.4" y="5.6" width="1.2" height="1.2" fill="#E0533C"/>`;
    } else {
      if (lvl >= 1) waves += `<rect x="6.3" y="3.8" width="1" height="2.4" fill="#1F9D38"/>`;
      if (lvl >= 2) waves += `<rect x="7.7" y="2.7" width="1" height="4.6" fill="#1F9D38"/>`;
      if (lvl >= 3) waves += `<rect x="9.1" y="1.6" width="0.9" height="6.8" fill="#1F9D38"/>`;
    }
    return `<svg viewBox="0 0 10 10"><rect x="0.8" y="3.6" width="2" height="2.8" fill="${col}"/><rect x="2.8" y="2.5" width="1.3" height="5" fill="${col}"/><rect x="4.1" y="1.4" width="1.3" height="7.2" fill="${col}"/>${waves}</svg>`;
  },
  trophy: `<svg viewBox="0 0 10 10"><rect x="2.2" y="1" width="5.6" height="4.2" fill="#E59226"/><rect x="3" y="1.6" width="1.4" height="2.6" fill="#FFD447"/><rect x="0.8" y="1.8" width="1.4" height="2.4" fill="#E59226"/><rect x="7.8" y="1.8" width="1.4" height="2.4" fill="#E59226"/><rect x="3.4" y="5.2" width="3.2" height="1.2" fill="#E59226"/><rect x="4.3" y="6.4" width="1.4" height="1.4" fill="#E59226"/><rect x="2.4" y="7.8" width="5.2" height="1.4" fill="#3D2A1A"/></svg>`,
  cards: `<svg viewBox="0 0 10 10"><rect x="2.4" y="1.2" width="6.2" height="7.2" fill="#7B4AC7"/><rect x="1.2" y="2.2" width="6.2" height="7.2" fill="#FFFFFF" stroke="#3D2A1A" stroke-width="0.7"/><rect x="2.2" y="3.8" width="4.2" height="1" fill="#E59226"/><rect x="2.2" y="5.6" width="3.4" height="0.9" fill="#3D2A1A"/><rect x="2.2" y="7.1" width="2.6" height="0.9" fill="#1F9D38"/></svg>`,
  skins: `<svg viewBox="0 0 10 10"><rect x="2" y="2.2" width="6" height="5.4" fill="#FFD447"/><rect x="1.2" y="2.8" width="0.8" height="4.2" fill="#3D2A1A"/><rect x="8" y="2.8" width="0.8" height="4.2" fill="#3D2A1A"/><rect x="2.2" y="1.4" width="5.6" height="0.8" fill="#3D2A1A"/><rect x="2.2" y="7.6" width="5.6" height="0.8" fill="#3D2A1A"/><rect x="5.4" y="3" width="1.8" height="1.8" fill="#FFFFFF"/><rect x="6.2" y="3.6" width="0.8" height="1" fill="#3D2A1A"/><rect x="2.6" y="4.6" width="2.2" height="1.6" fill="#FFFFFF"/><rect x="6.6" y="5.2" width="2.4" height="1.6" fill="#E0533C"/></svg>`,
  gear: `<svg viewBox="0 0 10 10"><rect x="4" y="0.8" width="2" height="1.4" fill="#2F241C"/><rect x="4" y="7.8" width="2" height="1.4" fill="#2F241C"/><rect x="0.8" y="4" width="1.4" height="2" fill="#2F241C"/><rect x="7.8" y="4" width="1.4" height="2" fill="#2F241C"/><rect x="1.8" y="1.8" width="1.5" height="1.5" fill="#2F241C"/><rect x="6.7" y="1.8" width="1.5" height="1.5" fill="#2F241C"/><rect x="1.8" y="6.7" width="1.5" height="1.5" fill="#2F241C"/><rect x="6.7" y="6.7" width="1.5" height="1.5" fill="#2F241C"/><rect x="2.2" y="2.2" width="5.6" height="5.6" fill="#2F241C"/><rect x="3.8" y="3.8" width="2.4" height="2.4" fill="#F0EFEA"/></svg>`,
};

const $ = (id) => document.getElementById(id);

function show(el, on) {
  if (!el) return;
  el.classList.toggle("hidden", !on);
}

function escapeHtml(str) {
  return String(str || "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

async function boot() {
  await initStorage();

  const sound = new SoundController(GamePreferences.sfxVolumeStateIndex, GamePreferences.musicVolumeStateIndex);
  const lbRepo = new LeaderboardRepository(GamePreferences);
  const fcRepo = new FlashcardRepository(GamePreferences);

  const engine = new FlappyGameEngine({
    initialHighScore: GamePreferences.highScore,
    initialHardHighScore: GamePreferences.hardHighScore,
    onEvent: (ev) => {
      switch (ev.type) {
        case "Flap": sound.playFlap(); break;
        case "Hit": sound.playHit(); break;
        case "GroundHit": sound.playGroundHit(); break;
        case "Death": sound.playDeath(); break;
        case "QuizCorrect": sound.playQuizCorrect(); break;
        case "Swoosh": sound.playSwoosh(); break;
        case "Warning": sound.playWarning(); break;
        case "BiomeChanged": sound.setBiome(ev.biomeIndex); break;
        case "HighScoreUpdated":
          if (ev.isHardMode) GamePreferences.hardHighScore = ev.highScore;
          else GamePreferences.highScore = ev.highScore;
          break;
        case "EligibleScoreRecorded":
          if (ev.isHardMode) {
            if (ev.score > GamePreferences.eligibleHardHighScore) GamePreferences.eligibleHardHighScore = ev.score;
          } else {
            if (ev.score > GamePreferences.eligibleNormalHighScore) GamePreferences.eligibleNormalHighScore = ev.score;
          }
          break;
        default: break;
      }
    },
  });

  // Restore saved Hard Mode, active deck, theme, graphics, mirror, skin
  let hardModeEnabled = GamePreferences.hardModeEnabled && engine.isHardModeUnlocked;
  engine.setHardMode(hardModeEnabled);
  const applyActiveDeck = () => {
    const active = fcRepo.getActiveDeck();
    engine.setQuizQuestions(active.questions, active.isDefault);
    const pill = $("active-deck-pill");
    if (!active.isDefault) {
      pill.textContent = `DECK: ${active.title.toUpperCase()}`;
      show(pill, true);
    } else {
      show(pill, false);
    }
  };
  applyActiveDeck();

  const canvas = $("game-canvas");
  const renderer = new FlappyRenderer(canvas, engine);
  renderer.setBirdSkin(GamePreferences.selectedBirdSkinId);
  renderer.setGraphicsQuality(GamePreferences.graphicsQualityId);
  renderer.setMirrorMode(GamePreferences.mirrorModeEnabled);
  document.documentElement.dataset.theme = GamePreferences.uiThemeId;

  // Populate static button icons
  $("btn-pause").innerHTML = ICONS.pause;
  $("btn-resume-hud").innerHTML = ICONS.play;
  $("btn-pause-resume").innerHTML = ICONS.play;
  document.querySelectorAll("[data-icon='trophy']").forEach((el) => { el.innerHTML = ICONS.trophy; });
  document.querySelectorAll("[data-icon='cards']").forEach((el) => { el.innerHTML = ICONS.cards; });
  document.querySelectorAll("[data-icon='skins']").forEach((el) => {
    const badge = el.querySelector("#egg-count-badge");
    el.innerHTML = ICONS.skins;
    if (badge) el.appendChild(badge);
  });
  document.querySelectorAll("[data-icon='gear']").forEach((el) => { el.innerHTML = ICONS.gear; });

  function updateAudioIcons() {
    $("btn-music-vol").innerHTML = ICONS.music(sound.musicVolumeStateIndex);
    $("btn-sfx-vol").innerHTML = ICONS.sfx(sound.sfxVolumeStateIndex);
  }
  updateAudioIcons();

  // Position TAP ANYWHERE TO PLAY squarely over the middle of the decorative bottom pipe
  function positionTapPrompt() {
    const rect = $("game-shell").getBoundingClientRect();
    const w = rect.width || window.innerWidth;
    const h = rect.height || window.innerHeight;
    if (w <= 0 || h <= 0) return;
    const ppu = w / engine.worldWidth;
    const bottomPipeTopY = -FlappyGameEngine.INITIAL_GAP_CLEARANCE * 0.5;
    const bottomPipeMidY = (bottomPipeTopY + FlappyGameEngine.GROUND_TOP_Y) * 0.5;
    const midPx = h * 0.5 - bottomPipeMidY * ppu;
    const wrap = $("tap-prompt-wrap");
    wrap.style.top = `${midPx}px`;
    wrap.style.transform = "translateY(-50%)";
  }

  window.addEventListener("resize", () => {
    renderer.resize();
    positionTapPrompt();
  });
  positionTapPrompt();

  // State tracking for HUD/modal sync
  let lastPhase = null;
  let lastScore = -1;
  let lastBannerId = -1;
  let hasUploadedCurrentRun = false;
  let gameOverNavReady = true;
  let lbTabHard = false;
  let skinsTabHard = false;
  let uploadTargetScore = 0;
  let uploadTargetHard = false;
  let uploadFromGameOver = true;
  let uploadSubmitting = false;

  // Egg hatch queue state
  let eggQueue = [];
  let activeEgg = null;
  let eggStage = 0;
  let eggShakeT = 0;
  let eggBurstT = 0;
  let eggBirdImg = null;
  let eggAnimFrame = null;

  // Flashcard UI sub-state
  let fcView = "decks"; // decks | cards | addDeck | addCard
  let fcSelectedDeckId = null;
  let fcSearch = "";

  function isAnyModalOpen() {
    return [
      "modal-leaderboard", "modal-upload", "modal-flashcards", "modal-skins",
      "modal-egg", "modal-hard-locked", "modal-settings",
    ].some((id) => !$(id).classList.contains("hidden"));
  }

  function updatePendingEggBadge() {
    const count = BirdSkinCatalog.pendingEggsToHatch(
      engine.normalHighScore, engine.hardHighScore, GamePreferences.hatchedSkinIds,
    ).length;
    const badge = $("egg-count-badge");
    badge.textContent = String(count);
    show(badge, count > 0);
  }

  function updateHardModeButton() {
    const btn = $("btn-hard-toggle");
    const unlocked = engine.isHardModeUnlocked;
    btn.classList.toggle("locked", !unlocked);
    btn.classList.toggle("active", unlocked && hardModeEnabled);
    btn.textContent = unlocked && hardModeEnabled ? "HARD: ON" : "HARD: OFF";
    $("best-label").textContent = unlocked && hardModeEnabled ? "HARD BEST" : "BEST";
    $("best-label").classList.toggle("hard", unlocked && hardModeEnabled);
  }

  function syncHud() {
    const p = engine.phase;
    updateHardModeButton();
    updatePendingEggBadge();

    show($("btn-pause"), p === GamePhase.PLAYING);
    show($("btn-resume-hud"), p === GamePhase.PAUSED);
    show($("btn-hard-toggle"), p === GamePhase.MENU);
    show($("menu-overlay"), p === GamePhase.MENU);
    show($("score-badge"), p !== GamePhase.MENU);

    if (engine.score !== lastScore) {
      $("score-value").textContent = String(engine.score);
      if (engine.score > 0 && lastScore >= 0) {
        const b = $("score-badge");
        b.classList.remove("pop");
        void b.offsetWidth;
        b.classList.add("pop");
        setTimeout(() => b.classList.remove("pop"), 120);
      }
      lastScore = engine.score;
    }
    $("best-value").textContent = String(engine.highScore);

    const showSpeed = p === GamePhase.PLAYING && engine.speedMultiplier > 1.05;
    show($("pill-hard"), p === GamePhase.PLAYING && engine.hardMode);
    show($("pill-mirror"), p === GamePhase.PLAYING && GamePreferences.mirrorModeEnabled);
    show($("pill-speed"), showSpeed);
    if (showSpeed) {
      const isMax = engine.speedMultiplier >= engine.currentMaxSpeedMultiplier - 0.01;
      $("pill-speed").textContent = isMax
        ? `SPD ${engine.currentMaxSpeedMultiplier.toFixed(1)}X MAX`
        : `SPD ${engine.speedMultiplier.toFixed(1)}X`;
    }
    const showMod = p === GamePhase.PLAYING && engine.activeModifier !== GameModifier.NONE;
    show($("pill-modifier"), showMod);
    if (showMod) $("pill-modifier").textContent = engine.activeModifier.displayName;

    show($("warning-overlay"), p === GamePhase.PLAYING && engine.isWarningActive);
    if (engine.isWarningActive) $("warning-label").textContent = engine.pendingModifier.displayName;

    const showBanner = p === GamePhase.PLAYING && !engine.isWarningActive && !!engine.statusBannerText;
    show($("effect-banner-wrap"), showBanner);
    if (showBanner && engine.statusBannerId !== lastBannerId) {
      lastBannerId = engine.statusBannerId;
      const b = $("effect-banner");
      b.textContent = engine.statusBannerText;
      b.classList.toggle("normal-mode", engine.statusBannerText.includes("NORMAL"));
      b.style.animation = "none";
      void b.offsetWidth;
      b.style.animation = "";
    }

    // Countdown
    show($("countdown-overlay"), p === GamePhase.COUNTDOWN);
    if (p === GamePhase.COUNTDOWN) {
      $("countdown-digit").textContent = String(engine.countdownDigit);
    }

    // Phase transitions
    if (p !== lastPhase) {
      lastPhase = p;
      show($("modal-paused"), p === GamePhase.PAUSED);
      if (p === GamePhase.PAUSED) {
        $("pause-score").textContent = String(engine.score);
        $("pause-best").textContent = String(engine.highScore);
      }
      if (p === GamePhase.PLAYING) {
        hasUploadedCurrentRun = false;
      }
      if (p === GamePhase.QUIZ && engine.currentQuestion) {
        $("quiz-question-text").textContent = engine.currentQuestion.prompt;
        $("quiz-answer-input").value = "";
        updateHintButton();
        show($("modal-hint"), false);
        show($("modal-quiz"), true);
        setTimeout(() => $("quiz-answer-input").focus(), 60);
      } else {
        show($("modal-quiz"), false);
        show($("modal-hint"), false);
      }

      if (p === GamePhase.GAME_OVER) {
        const pendingEggs = BirdSkinCatalog.pendingEggsToHatch(
          engine.normalHighScore, engine.hardHighScore, GamePreferences.hatchedSkinIds,
        );
        if (pendingEggs.length && !activeEgg) {
          eggQueue = pendingEggs;
          openNextEgg();
          show($("modal-gameover"), false);
        } else {
          renderGameOver();
          show($("modal-gameover"), true);
        }
      } else {
        show($("modal-gameover"), false);
      }
    }
  }

  function updateHintButton() {
    const q = engine.currentQuestion;
    const btn = $("btn-quiz-hint");
    const hasHint = !!q?.hint?.trim();
    const canOpen = hasHint && (engine.isCurrentQuestionHintUnlocked || engine.hintsRemaining > 0);
    btn.classList.remove("bg-amber", "bg-purple", "bg-muted", "disabled");
    if (!hasHint) {
      btn.textContent = "NO HINT";
      btn.classList.add("bg-muted", "disabled");
    } else if (engine.isCurrentQuestionHintUnlocked) {
      btn.textContent = "VIEW HINT";
      btn.classList.add("bg-purple");
    } else if (engine.hintsRemaining > 0) {
      btn.textContent = `HINT (${engine.hintsRemaining})`;
      btn.classList.add("bg-amber");
    } else {
      btn.textContent = "NO HINTS";
      btn.classList.add("bg-muted", "disabled");
    }
    btn.disabled = !canOpen;
  }

  function renderGameOver() {
    $("go-score").textContent = String(engine.score);
    $("go-best").textContent = String(engine.highScore);
    show($("go-new-badge"), engine.isNewHighScore);
    $("go-answer-text").textContent = engine.lastRevealedAnswer;

    const uploaded = hardModeEnabled
      ? GamePreferences.lastUploadedHardLeaderboardScore
      : GamePreferences.lastUploadedLeaderboardScore;
    const notice = $("go-notice-box");
    const upBtn = $("btn-go-upload");
    const onBtn = $("btn-go-on-lb");
    show(notice, false);
    show(upBtn, false);
    show(onBtn, false);
    notice.classList.remove("purple");

    if (!engine.isUsingDefaultDeck) {
      notice.textContent = "Custom Deck active — switch to Default deck to set a PB & upload to Leaderboard.";
      notice.classList.add("purple");
      show(notice, true);
    } else if (engine.usedCheatThisRun) {
      notice.textContent = "Cheat code used this run — PB & Leaderboard disabled.";
      show(notice, true);
    } else if (engine.score > 0 && engine.score > uploaded) {
      upBtn.textContent = `UPLOAD TO LB (${engine.score})`;
      show(upBtn, true);
    } else if (hasUploadedCurrentRun) {
      show(onBtn, true);
    }
  }

  // Silently sync cloud scores & reserved name on boot
  lbRepo.syncCurrentPlayerFromCloud().then((synced) => {
    if (!synced) return;
    engine.syncCloudHighScores(GamePreferences.highScore, GamePreferences.hardHighScore);
    syncHud();
  });

  // --- Gameplay input (iOS zero-latency touch + mouse + keyboard) ---
  function handlePlayTap(ev) {
    if (ev && ev.target !== canvas) return;
    if (isAnyModalOpen()) return;
    sound.unlock();
    if (engine.phase === GamePhase.MENU) {
      engine.startGame(true);
      syncHud();
    } else if (engine.phase === GamePhase.PLAYING) {
      engine.flap();
    }
  }
  canvas.addEventListener("pointerdown", (ev) => {
    if (ev.button !== undefined && ev.button !== 0 && ev.pointerType === "mouse") return;
    ev.preventDefault();
    handlePlayTap(ev);
  }, { passive: false });

  window.addEventListener("keydown", (ev) => {
    const tag = (ev.target && ev.target.tagName) || "";
    if (tag === "INPUT" || tag === "TEXTAREA") return;
    if (ev.code === "Space" || ev.code === "ArrowUp") {
      ev.preventDefault();
      if (!isAnyModalOpen()) {
        sound.unlock();
        if (engine.phase === GamePhase.MENU) {
          engine.startGame(true);
          syncHud();
        } else if (engine.phase === GamePhase.PLAYING) {
          engine.flap();
        }
      }
    } else if (ev.code === "Escape" || ev.code === "KeyP") {
      if (engine.phase === GamePhase.PLAYING && !isAnyModalOpen()) {
        engine.pauseGame();
        syncHud();
      } else if (engine.phase === GamePhase.PAUSED && !isAnyModalOpen()) {
        engine.resumeGame();
        syncHud();
      }
    }
  });

  // --- HUD Buttons ---
  $("btn-pause").addEventListener("click", () => { sound.unlock(); engine.pauseGame(); syncHud(); });
  $("btn-resume-hud").addEventListener("click", () => { sound.unlock(); engine.resumeGame(); syncHud(); });
  $("btn-pause-resume").addEventListener("click", () => { sound.unlock(); engine.resumeGame(); syncHud(); });
  $("btn-music-vol").addEventListener("click", () => {
    sound.unlock();
    GamePreferences.musicVolumeStateIndex = sound.cycleMusicVolume();
    updateAudioIcons();
  });
  $("btn-sfx-vol").addEventListener("click", () => {
    sound.unlock();
    GamePreferences.sfxVolumeStateIndex = sound.cycleSfxVolume();
    updateAudioIcons();
  });
  $("btn-hard-toggle").addEventListener("click", () => {
    sound.unlock();
    if (!engine.isHardModeUnlocked) {
      $("hard-locked-pb").textContent = `CURRENT PB: ${engine.normalHighScore} / ${FlappyGameEngine.HARD_MODE_UNLOCK_PB}`;
      show($("modal-hard-locked"), true);
      return;
    }
    hardModeEnabled = !hardModeEnabled;
    if (engine.setHardMode(hardModeEnabled)) {
      GamePreferences.hardModeEnabled = hardModeEnabled;
      syncHud();
    }
  });
  $("btn-hard-locked-ok").addEventListener("click", () => show($("modal-hard-locked"), false));

  // --- Quiz & Hint ---
  function submitQuiz() {
    const val = $("quiz-answer-input").value;
    show($("modal-hint"), false);
    $("quiz-answer-input").blur();
    engine.submitQuizAnswer(val);
    syncHud();
  }
  $("btn-quiz-submit").addEventListener("click", submitQuiz);
  $("quiz-answer-input").addEventListener("keydown", (ev) => {
    if (ev.key === "Enter") { ev.preventDefault(); submitQuiz(); }
  });
  $("btn-quiz-hint").addEventListener("click", () => {
    if (engine.useOrOpenHint() && engine.currentQuestion) {
      $("hint-text").textContent = engine.currentQuestion.hint;
      $("hint-meta").textContent = `Re-open anytime on this question • ${engine.hintsRemaining} hint${engine.hintsRemaining === 1 ? "" : "s"} left this run`;
      updateHintButton();
      show($("modal-hint"), true);
    }
  });
  $("btn-hint-close").addEventListener("click", () => show($("modal-hint"), false));

  // --- Game Over ---
  $("btn-go-menu").addEventListener("click", () => {
    if (!gameOverNavReady) return;
    sound.unlock();
    engine.returnToMenu();
    syncHud();
  });
  $("btn-go-lb").addEventListener("click", () => {
    if (!gameOverNavReady) return;
    openLeaderboard(hardModeEnabled);
  });
  $("btn-go-on-lb").addEventListener("click", () => openLeaderboard(hardModeEnabled));
  $("btn-go-upload").addEventListener("click", () => {
    openUploadModal(engine.score, hardModeEnabled, true);
  });

  // --- Upload Score Modal ---
  function openUploadModal(score, isHard, fromGameOver) {
    uploadTargetScore = score;
    uploadTargetHard = isHard;
    uploadFromGameOver = fromGameOver;
    uploadSubmitting = false;
    $("upload-header").textContent = isHard ? "HARD MODE UPLOAD" : "LEADERBOARD UPLOAD";
    $("upload-header").className = `badge-header pixel ${isHard ? "bg-coral" : "bg-amber"}`;
    $("upload-score-lbl").textContent = `SCORE: ${score}`;
    const inp = $("upload-name-input");
    inp.value = sanitizePlayerName(GamePreferences.playerName);
    $("upload-char-count").textContent = `${inp.value.length}/${MAX_NAME_LENGTH}`;
    $("upload-error").textContent = "";
    $("btn-upload-submit").textContent = "UPLOAD";
    show($("modal-upload"), true);
    setTimeout(() => inp.focus(), 60);
  }
  $("upload-name-input").addEventListener("input", (ev) => {
    const clean = sanitizePlayerName(ev.target.value);
    if (ev.target.value !== clean) ev.target.value = clean;
    $("upload-char-count").textContent = `${clean.length}/${MAX_NAME_LENGTH}`;
    $("upload-error").textContent = "";
  });
  async function submitUpload() {
    if (uploadSubmitting) return;
    const name = sanitizePlayerName($("upload-name-input").value);
    if (uploadFromGameOver && !engine.isUsingDefaultDeck) {
      $("upload-error").textContent = "Switch to Default deck to upload score.";
      return;
    }
    if (uploadFromGameOver && engine.usedCheatThisRun) {
      $("upload-error").textContent = "Cheated runs cannot be uploaded.";
      return;
    }
    if (!isValidPlayerName(name)) {
      $("upload-error").textContent = "Use 1–15 letters or numbers only.";
      return;
    }
    uploadSubmitting = true;
    $("btn-upload-submit").textContent = "SAVING...";
    $("upload-error").textContent = "";
    try {
      const fetched = await lbRepo.uploadPersonalBest(name, uploadTargetScore, uploadTargetHard);
      if (uploadFromGameOver) hasUploadedCurrentRun = true;
      show($("modal-upload"), false);
      lbTabHard = uploadTargetHard;
      show($("modal-leaderboard"), true);
      renderLeaderboardData(fetched, false);
      if (engine.phase === GamePhase.GAME_OVER) renderGameOver();
    } catch (err) {
      $("upload-error").textContent = err.message || "Upload failed.";
    } finally {
      uploadSubmitting = false;
      $("btn-upload-submit").textContent = "UPLOAD";
    }
  }
  $("btn-upload-submit").addEventListener("click", submitUpload);
  $("upload-name-input").addEventListener("keydown", (ev) => {
    if (ev.key === "Enter") { ev.preventDefault(); submitUpload(); }
  });
  $("btn-upload-cancel").addEventListener("click", () => {
    if (!uploadSubmitting) show($("modal-upload"), false);
  });

  // --- Leaderboard Modal ---
  function openLeaderboard(isHard) {
    lbTabHard = !!isHard;
    show($("modal-leaderboard"), true);
    refreshLeaderboard();
  }
  async function refreshLeaderboard() {
    $("lb-header").textContent = lbTabHard ? "HARD LEADERBOARD" : "NORMAL LEADERBOARD";
    $("lb-header").className = `badge-header pixel ${lbTabHard ? "bg-coral" : "bg-amber"}`;
    const nt = $("btn-lb-tab-normal");
    const ht = $("btn-lb-tab-hard");
    nt.className = `accent-btn pixel tab-btn flex-1 ${!lbTabHard ? "bg-amber" : "tab-off"}`;
    ht.className = `accent-btn pixel tab-btn flex-1 ${lbTabHard ? "bg-coral" : "tab-off"}`;
    $("lb-subtitle").textContent = "Loading scores...";
    $("lb-list").innerHTML = `<div class="lb-empty pixel" style="font-size:22px;">LOADING...</div>`;
    show($("lb-my-rank"), false);
    show($("btn-lb-upload-pb"), false);
    const res = await lbRepo.fetchTopScores(lbTabHard);
    renderLeaderboardData(res, false);
  }
  function renderLeaderboardData(res) {
    $("lb-subtitle").textContent = res.errorMessage
      ? res.errorMessage
      : res.isGlobalCloud ? "Top players worldwide" : "Offline cached preview";
    const list = $("lb-list");
    const entries = res.entries || [];
    const myIdx = entries.findIndex((e) => e.playerId === GamePreferences.playerId);
    if (myIdx >= 0) {
      const me = entries[myIdx];
      $("lb-my-rank").textContent = `YOUR RANK: #${myIdx + 1}  •  BEST ${me.score}`;
      show($("lb-my-rank"), true);
    } else {
      show($("lb-my-rank"), false);
    }
    if (!entries.length) {
      list.innerHTML = `<div class="lb-empty mono">No scores uploaded yet.<br/>Set a Personal Best to claim #1!</div>`;
    } else {
      list.innerHTML = entries.map((e, i) => {
        const rank = i + 1;
        const rCls = rank === 1 ? "r1" : rank === 2 ? "r2" : rank === 3 ? "r3" : "";
        const selfCls = e.playerId === GamePreferences.playerId ? "self" : "";
        return `<div class="lb-row ${selfCls}"><span class="lb-rank pixel ${rCls}">#${rank}</span><span class="lb-name mono">${escapeHtml(e.name)}</span><span class="lb-score pixel">${e.score}</span></div>`;
      }).join("");
    }
    const eligPb = lbTabHard ? GamePreferences.eligibleHardHighScore : GamePreferences.eligibleNormalHighScore;
    const upScore = lbTabHard ? GamePreferences.lastUploadedHardLeaderboardScore : GamePreferences.lastUploadedLeaderboardScore;
    const upBtn = $("btn-lb-upload-pb");
    if (eligPb > 0 && eligPb > upScore) {
      upBtn.textContent = `UPLOAD MY PB (${eligPb})`;
      show(upBtn, true);
      upBtn.onclick = () => {
        show($("modal-leaderboard"), false);
        openUploadModal(eligPb, lbTabHard, false);
      };
    } else {
      show(upBtn, false);
    }
  }
  $("dock-ranks").addEventListener("click", () => { sound.unlock(); openLeaderboard(hardModeEnabled); });
  $("btn-lb-tab-normal").addEventListener("click", () => { if (lbTabHard) { lbTabHard = false; refreshLeaderboard(); } });
  $("btn-lb-tab-hard").addEventListener("click", () => { if (!lbTabHard) { lbTabHard = true; refreshLeaderboard(); } });
  $("btn-lb-refresh").addEventListener("click", refreshLeaderboard);
  $("btn-lb-close").addEventListener("click", () => show($("modal-leaderboard"), false));

  // --- Settings Modal ---
  function syncSettingsUi() {
    const theme = GamePreferences.uiThemeId;
    document.documentElement.dataset.theme = theme;
    document.querySelectorAll("[data-theme-pick]").forEach((btn) => {
      btn.classList.toggle("selected", btn.dataset.themePick === theme);
    });
    const gfx = GamePreferences.graphicsQualityId;
    document.querySelectorAll("[data-gfx-pick]").forEach((btn) => {
      btn.classList.toggle("selected", btn.dataset.gfxPick === gfx);
    });
    const mir = GamePreferences.mirrorModeEnabled;
    $("mirror-pill").textContent = mir ? "ON" : "OFF";
    $("mirror-pill").classList.toggle("on", mir);
  }
  $("dock-config").addEventListener("click", () => {
    sound.unlock();
    syncSettingsUi();
    show($("modal-settings"), true);
  });
  document.querySelectorAll("[data-theme-pick]").forEach((btn) => {
    btn.addEventListener("click", () => {
      GamePreferences.uiThemeId = btn.dataset.themePick;
      syncSettingsUi();
    });
  });
  document.querySelectorAll("[data-gfx-pick]").forEach((btn) => {
    btn.addEventListener("click", () => {
      GamePreferences.graphicsQualityId = btn.dataset.gfxPick;
      renderer.setGraphicsQuality(btn.dataset.gfxPick);
      syncSettingsUi();
    });
  });
  $("btn-toggle-mirror").addEventListener("click", () => {
    const next = !GamePreferences.mirrorModeEnabled;
    GamePreferences.mirrorModeEnabled = next;
    renderer.setMirrorMode(next);
    syncSettingsUi();
  });
  $("btn-settings-close").addEventListener("click", () => show($("modal-settings"), false));

  // --- Bird Skins Wardrobe Modal ---
  function renderSkinsGrid() {
    const nt = $("btn-skins-tab-normal");
    const ht = $("btn-skins-tab-hard");
    nt.className = `accent-btn pixel tab-btn flex-1 ${!skinsTabHard ? "bg-amber" : "tab-off"}`;
    ht.className = `accent-btn pixel tab-btn flex-1 ${skinsTabHard ? "bg-coral" : "tab-off"}`;
    const list = skinsTabHard ? BirdSkinCatalog.hardSkins : BirdSkinCatalog.normalSkins;
    const pb = skinsTabHard ? engine.hardHighScore : engine.normalHighScore;
    $("skins-pb-note").textContent = skinsTabHard ? `Hard Mode PB: ${pb}` : `Normal Mode PB: ${pb}`;
    const hatched = GamePreferences.hatchedSkinIds;
    const selectedId = GamePreferences.selectedBirdSkinId;

    $("skins-grid").innerHTML = list.map((s) => {
      const unlocked = pb >= s.requiredPb;
      const isHatched = s.requiredPb === 0 || hatched.has(s.id);
      const isSelected = selectedId === s.id;
      let cls = "skin-card";
      let statusHtml = "";
      if (isSelected) {
        cls += " selected";
        statusHtml = `<span class="skin-status equipped pixel">EQUIPPED</span>`;
      } else if (unlocked && isHatched) {
        statusHtml = `<span class="skin-status pixel">EQUIP</span>`;
      } else if (unlocked && !isHatched) {
        statusHtml = `<span class="skin-status hatch pixel">HATCH!</span>`;
      } else {
        cls += " locked";
        statusHtml = `<span class="skin-status pixel">PB ${s.requiredPb}</span>`;
      }
      const imgCls = unlocked && isHatched ? "" : "silhouette";
      return `<button class="${cls}" data-skin-id="${s.id}" ${unlocked ? "" : "disabled"}>
        <img src="${s.frames[0]}" class="${imgCls}" alt="${escapeHtml(s.name)}" />
        <span class="skin-name pixel">${escapeHtml(unlocked && isHatched ? s.name : unlocked ? "MYSTERY EGG" : "LOCKED")}</span>
        ${statusHtml}
      </button>`;
    }).join("");

    document.querySelectorAll("[data-skin-id]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const spec = BirdSkinCatalog.findById(btn.dataset.skinId);
        const relPb = spec.isHardMode ? engine.hardHighScore : engine.normalHighScore;
        if (relPb < spec.requiredPb) return;
        if (spec.requiredPb > 0 && !GamePreferences.hatchedSkinIds.has(spec.id)) {
          show($("modal-skins"), false);
          eggQueue = [spec];
          openNextEgg();
        } else {
          GamePreferences.selectedBirdSkinId = spec.id;
          renderer.setBirdSkin(spec.id);
          renderSkinsGrid();
        }
      });
    });
  }
  $("dock-skins").addEventListener("click", () => {
    sound.unlock();
    skinsTabHard = hardModeEnabled;
    renderSkinsGrid();
    show($("modal-skins"), true);
  });
  $("btn-skins-tab-normal").addEventListener("click", () => { skinsTabHard = false; renderSkinsGrid(); });
  $("btn-skins-tab-hard").addEventListener("click", () => { skinsTabHard = true; renderSkinsGrid(); });
  $("btn-skins-close").addEventListener("click", () => show($("modal-skins"), false));

  // --- Interactive Egg Hatch Modal ---
  function openNextEgg() {
    activeEgg = eggQueue[0] || null;
    if (!activeEgg) {
      if (eggAnimFrame) cancelAnimationFrame(eggAnimFrame);
      eggAnimFrame = null;
      show($("modal-egg"), false);
      updatePendingEggBadge();
      if (engine.phase === GamePhase.GAME_OVER) {
        gameOverNavReady = false;
        renderGameOver();
        show($("modal-gameover"), true);
        setTimeout(() => { gameOverNavReady = true; }, 650);
      }
      return;
    }
    eggStage = 0;
    eggShakeT = 0;
    eggBurstT = 0;
    const rar = SKIN_RARITIES[activeEgg.rarity] || SKIN_RARITIES.RARE;
    $("egg-rarity").textContent = rar.label;
    $("egg-rarity").style.background = rar.accentColor;
    $("egg-title").textContent = `${activeEgg.isHardMode ? "HARD " : ""}PB ${activeEgg.requiredPb} EGG!`;
    $("egg-instruction").textContent = "Tap the egg to crack it!";
    show($("egg-actions"), false);
    show($("modal-egg"), true);

    eggBirdImg = new Image();
    eggBirdImg.src = activeEgg.frames[0];

    let lastTs = performance.now();
    const tick = (now) => {
      if (!activeEgg) return;
      const dt = Math.min(0.05, (now - lastTs) / 1000);
      lastTs = now;
      if (eggShakeT > 0) eggShakeT = Math.max(0, eggShakeT - dt);
      if (eggStage >= 4) eggBurstT += dt;
      renderEggHatchCanvas($("egg-canvas"), activeEgg, eggStage, eggShakeT, eggBurstT, eggBirdImg?.complete ? eggBirdImg : null);
      eggAnimFrame = requestAnimationFrame(tick);
    };
    if (eggAnimFrame) cancelAnimationFrame(eggAnimFrame);
    eggAnimFrame = requestAnimationFrame(tick);
  }
  $("egg-canvas").addEventListener("click", () => {
    if (!activeEgg || eggStage >= 4) return;
    sound.unlock();
    eggStage++;
    eggShakeT = 0.55;
    if (eggStage < 4) {
      sound.playEggCrack(0.95 + eggStage * 0.14);
      $("egg-instruction").textContent = `${4 - eggStage} more tap${4 - eggStage === 1 ? "" : "s"}!`;
    } else {
      sound.playEggHatch();
      $("egg-title").textContent = activeEgg.name;
      $("egg-instruction").textContent = eggQueue.length > 1 ? `Hatched! (${eggQueue.length - 1} more waiting)` : "Unlocked permanently!";
      show($("egg-actions"), true);
    }
  });
  function finishEgg(equip) {
    if (!activeEgg) return;
    const hatched = GamePreferences.hatchedSkinIds;
    hatched.add(activeEgg.id);
    GamePreferences.hatchedSkinIds = hatched;
    if (equip) {
      GamePreferences.selectedBirdSkinId = activeEgg.id;
      renderer.setBirdSkin(activeEgg.id);
    }
    eggQueue = eggQueue.slice(1);
    openNextEgg();
  }
  $("btn-egg-keep").addEventListener("click", () => finishEgg(false));
  $("btn-egg-equip").addEventListener("click", () => finishEgg(true));

  // --- Flashcards Modal ---
  function renderFlashcards() {
    const body = $("fc-body");
    const activeId = fcRepo.getActiveDeck().id;

    if (fcView === "decks") {
      const decks = fcRepo.getAllDecks();
      const customCount = decks.length - 1;
      body.innerHTML = `
        <div class="btn-row">
          <button id="fc-new-deck-btn" class="accent-btn bg-purple pixel full-w" ${customCount >= MAX_CUSTOM_DECKS ? "disabled" : ""}>+ NEW DECK (${customCount}/${MAX_CUSTOM_DECKS})</button>
        </div>
        ${decks.map((d) => {
          const isAct = d.id === activeId;
          return `<div class="fc-deck-card ${isAct ? "active" : ""}">
            <div class="fc-deck-head">
              <span class="fc-deck-title pixel">${escapeHtml(d.title)}</span>
              <span class="fc-deck-meta mono">${d.questions.length} cards</span>
            </div>
            <div class="btn-row tight-gap" style="justify-content:flex-start;">
              <button class="fc-mini-btn bg-amber pixel" data-fc-view="${d.id}">VIEW</button>
              <button class="fc-mini-btn ${isAct ? "bg-green" : "bg-muted"} pixel" data-fc-use="${d.id}" ${d.questions.length ? "" : "disabled"}>${isAct ? "ACTIVE" : "USE"}</button>
              ${d.isDefault ? "" : `<button class="fc-mini-btn bg-coral pixel" data-fc-del="${d.id}">DEL</button>`}
            </div>
          </div>`;
        }).join("")}
      `;
      $("fc-new-deck-btn")?.addEventListener("click", () => { fcView = "addDeck"; renderFlashcards(); });
      body.querySelectorAll("[data-fc-view]").forEach((b) => b.addEventListener("click", () => {
        fcSelectedDeckId = b.dataset.fcView;
        fcSearch = "";
        fcView = "cards";
        renderFlashcards();
      }));
      body.querySelectorAll("[data-fc-use]").forEach((b) => b.addEventListener("click", () => {
        fcRepo.setActiveDeckId(b.dataset.fcUse);
        applyActiveDeck();
        renderFlashcards();
      }));
      body.querySelectorAll("[data-fc-del]").forEach((b) => b.addEventListener("click", () => {
        fcRepo.deleteDeck(b.dataset.fcDel);
        applyActiveDeck();
        renderFlashcards();
      }));
    } else if (fcView === "addDeck") {
      body.innerHTML = `
        <div class="fc-deck-card">
          <span class="fc-field-label pixel">DECK NAME</span>
          <input id="fc-new-deck-name" class="retro-input fc-input-sm mono" maxlength="28" placeholder="e.g. Biology Exam" />
          <div id="fc-err" class="mono err-text"></div>
          <div class="btn-row tight-gap">
            <button id="fc-cancel" class="accent-btn bg-muted pixel flex-1" style="height:38px;">BACK</button>
            <button id="fc-save-deck" class="accent-btn bg-green pixel flex-1" style="height:38px;">CREATE</button>
          </div>
        </div>
      `;
      $("fc-cancel").addEventListener("click", () => { fcView = "decks"; renderFlashcards(); });
      $("fc-save-deck").addEventListener("click", () => {
        try {
          const d = fcRepo.createDeck($("fc-new-deck-name").value);
          fcSelectedDeckId = d.id;
          fcView = "addCard";
          renderFlashcards();
        } catch (err) {
          $("fc-err").textContent = err.message;
        }
      });
    } else if (fcView === "cards") {
      const deck = fcRepo.getAllDecks().find((d) => d.id === fcSelectedDeckId) || fcRepo.getDefaultDeck();
      const q = fcSearch.trim().toLowerCase();
      const filtered = q
        ? deck.questions.filter((item) => item.prompt.toLowerCase().includes(q) || item.acceptedAnswers.join(" ").toLowerCase().includes(q))
        : deck.questions;
      const shown = filtered.slice(0, 60);
      body.innerHTML = `
        <div class="btn-row tight-gap">
          <button id="fc-back" class="accent-btn bg-muted pixel" style="height:36px;font-size:14px;">BACK</button>
          <span class="fc-deck-title pixel flex-1" style="text-align:center;">${escapeHtml(deck.title)}</span>
          ${deck.isDefault ? "" : `<button id="fc-add-card-btn" class="accent-btn bg-amber pixel" style="height:36px;font-size:14px;">+ CARD</button>`}
        </div>
        ${deck.isDefault ? "" : `<div class="muted-note mono accent-purple">Practice mode: PB & Leaderboard require the Default deck</div>`}
        <input id="fc-search-input" class="retro-input fc-input-sm mono" placeholder="Search cards..." value="${escapeHtml(fcSearch)}" />
        ${shown.map((item, idx) => `
          <div class="fc-card-item">
            <div class="fc-q mono">${escapeHtml(item.prompt)}</div>
            <div class="fc-a mono">A: ${escapeHtml(item.acceptedAnswers.join(" / "))}</div>
            ${item.hint ? `<div class="fc-h mono">Hint: ${escapeHtml(item.hint)}</div>` : ""}
            ${deck.isDefault ? "" : `<button class="fc-mini-btn bg-coral pixel" data-fc-del-card="${idx}" style="align-self:flex-end;margin-top:4px;">REMOVE</button>`}
          </div>
        `).join("")}
        ${filtered.length > shown.length ? `<div class="muted-note mono">Showing ${shown.length} of ${filtered.length} — use search to filter!</div>` : ""}
      `;
      $("fc-back").addEventListener("click", () => { fcView = "decks"; renderFlashcards(); });
      $("fc-add-card-btn")?.addEventListener("click", () => { fcView = "addCard"; renderFlashcards(); });
      $("fc-search-input").addEventListener("input", (ev) => {
        fcSearch = ev.target.value;
        const pos = ev.target.selectionStart;
        renderFlashcards();
        const inp = $("fc-search-input");
        inp.focus();
        inp.setSelectionRange(pos, pos);
      });
      body.querySelectorAll("[data-fc-del-card]").forEach((b) => b.addEventListener("click", () => {
        fcRepo.deleteCard(deck.id, Number(b.dataset.fcDelCard));
        applyActiveDeck();
        renderFlashcards();
      }));
    } else if (fcView === "addCard") {
      const deck = fcRepo.getCustomDecks().find((d) => d.id === fcSelectedDeckId);
      if (!deck) { fcView = "decks"; renderFlashcards(); return; }
      body.innerHTML = `
        <div class="fc-deck-card">
          <span class="fc-deck-meta mono">${escapeHtml(deck.title)}</span>
          <span class="fc-field-label pixel">QUESTION *</span>
          <input id="fc-q-in" class="retro-input fc-input-sm mono" placeholder="Enter question..." />
          <span class="fc-field-label pixel">ANSWER(S) * (separate with /)</span>
          <input id="fc-a-in" class="retro-input fc-input-sm mono" placeholder="e.g. Mars / Red Planet" />
          <span class="fc-field-label pixel">HINT (OPTIONAL)</span>
          <input id="fc-h-in" class="retro-input fc-input-sm mono" placeholder="Optional clue..." />
          <div id="fc-err" class="mono err-text"></div>
          <div class="btn-row tight-gap">
            <button id="fc-cancel" class="accent-btn bg-muted pixel flex-1" style="height:38px;">BACK</button>
            <button id="fc-save-card" class="accent-btn bg-green pixel flex-1" style="height:38px;">ADD CARD</button>
          </div>
        </div>
      `;
      $("fc-cancel").addEventListener("click", () => { fcView = "cards"; renderFlashcards(); });
      $("fc-save-card").addEventListener("click", () => {
        try {
          fcRepo.addCard(deck.id, $("fc-q-in").value, $("fc-a-in").value, $("fc-h-in").value);
          applyActiveDeck();
          fcView = "cards";
          renderFlashcards();
        } catch (err) {
          $("fc-err").textContent = err.message;
        }
      });
    }
  }
  $("dock-decks").addEventListener("click", () => {
    sound.unlock();
    fcView = "decks";
    renderFlashcards();
    show($("modal-flashcards"), true);
  });
  $("btn-fc-close").addEventListener("click", () => show($("modal-flashcards"), false));

  // --- Main Animation Loop ---
  syncHud();
  let lastTs = performance.now();
  function frame(now) {
    const dt = Math.min(0.033, Math.max(0, (now - lastTs) / 1000));
    lastTs = now;
    engine.update(dt);
    renderer.updateJuice(dt);
    renderer.render();
    syncHud();
    requestAnimationFrame(frame);
  }
  requestAnimationFrame(frame);
}

boot();
