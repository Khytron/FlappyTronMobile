// Exact 1-to-1 JS port of FlappyGameEngine.kt (v1.3.0)
import { QuizRepository } from "./quiz.js";

export const GamePhase = Object.freeze({
  MENU: "MENU",
  PLAYING: "PLAYING",
  PAUSED: "PAUSED",
  QUIZ: "QUIZ",
  COUNTDOWN: "COUNTDOWN",
  GAME_OVER: "GAME_OVER",
});

export const GameModifier = Object.freeze({
  NONE: { id: "NONE", displayName: "", bannerText: "" },
  MOVING_PIPES: { id: "MOVING_PIPES", displayName: "MOVING PIPES", bannerText: "MOVING PIPES!" },
  VARIABLE_SPACING: { id: "VARIABLE_SPACING", displayName: "WILD SPACING", bannerText: "WILD SPACING!" },
  STRONG_GRAVITY: { id: "STRONG_GRAVITY", displayName: "HEAVY GRAVITY", bannerText: "HEAVY GRAVITY!" },
  LOW_GRAVITY: { id: "LOW_GRAVITY", displayName: "MOON GRAVITY", bannerText: "MOON GRAVITY!" },
  TINY_BIRD: { id: "TINY_BIRD", displayName: "TINY BIRD", bannerText: "TINY BIRD!" },
  GIANT_BIRD: { id: "GIANT_BIRD", displayName: "GIANT BIRD", bannerText: "GIANT BIRD!" },
  TURBO_RUSH: { id: "TURBO_RUSH", displayName: "TURBO RUSH", bannerText: "TURBO RUSH!" },
  WIND_GUST: { id: "WIND_GUST", displayName: "WIND GUST", bannerText: "WIND GUST!" },
  GHOST_PIPES: { id: "GHOST_PIPES", displayName: "GHOST PIPES", bannerText: "GHOST PIPES!" },
  DOUBLE_POINTS: { id: "DOUBLE_POINTS", displayName: "2X SCORE", bannerText: "DOUBLE SCORE!" },
  TIGHT_SQUEEZE: { id: "TIGHT_SQUEEZE", displayName: "TIGHT SQUEEZE", bannerText: "TIGHT SQUEEZE!" },
  HYPER_FLAP: { id: "HYPER_FLAP", displayName: "HYPER FLAP", bannerText: "HYPER FLAP!" },
  STAIRCASE: { id: "STAIRCASE", displayName: "STAIRCASE", bannerText: "STAIRCASE!" },
  PULSE_GAPS: { id: "PULSE_GAPS", displayName: "BREATHING PIPES", bannerText: "BREATHING PIPES!" },
  SLOW_MOTION: { id: "SLOW_MOTION", displayName: "TIME WARP", bannerText: "TIME WARP!" },
});

export const PLAYABLE_MODIFIERS = [
  GameModifier.MOVING_PIPES,
  GameModifier.VARIABLE_SPACING,
  GameModifier.STRONG_GRAVITY,
  GameModifier.LOW_GRAVITY,
  GameModifier.TINY_BIRD,
  GameModifier.GIANT_BIRD,
  GameModifier.TURBO_RUSH,
  GameModifier.WIND_GUST,
  GameModifier.GHOST_PIPES,
  GameModifier.DOUBLE_POINTS,
  GameModifier.TIGHT_SQUEEZE,
  GameModifier.HYPER_FLAP,
  GameModifier.STAIRCASE,
  GameModifier.PULSE_GAPS,
  GameModifier.SLOW_MOTION,
];

function clamp(v, lo, hi) {
  return v < lo ? lo : v > hi ? hi : v;
}

function circleIntersectsRect(cx, cy, r, left, bottom, right, top) {
  const closestX = clamp(cx, left, right);
  const closestY = clamp(cy, bottom, top);
  const dx = cx - closestX;
  const dy = cy - closestY;
  return dx * dx + dy * dy < r * r;
}

export class FlappyGameEngine {
  static PLAYABLE_WORLD_HEIGHT = 10;
  static MIN_WORLD_WIDTH = 6.0;
  static GROUND_TOP_Y = -3.5;
  static CEILING_DEATH_Y = 8.0;

  static BASE_GRAVITY = -12;
  static BASE_FLAP_VELOCITY = 5;
  static BIRD_WIDTH = 17 / 24;
  static BIRD_HEIGHT = 12 / 24;
  static BIRD_COLLIDER_RADIUS = 0.22;
  static TINY_BIRD_SCALE = 0.62;
  static GIANT_BIRD_SCALE = 1.40;
  static WING_FRAME_INTERVAL = 0.15;

  static PIPE_WIDTH = 26 / 24;
  static PIPE_SPRITE_HEIGHT = 160 / 24;
  static INITIAL_GAP_CLEARANCE = 2.3333;
  static PIPE_SPAWN_MIN_Y = -1.0;
  static PIPE_SPAWN_MAX_Y = 1.0;
  static MOVING_PIPE_BRAKE_MARGIN = 0.42;

  static PIPES_PER_SPEED_BUFF = 10;
  static SPEED_MULTIPLIER_STEP = 0.1;
  static MAX_SPEED_MULTIPLIER = 1.7;
  static PIPES_PER_MODIFIER = 15;
  static MODIFIER_MIN_DURATION_PIPES = 5;
  static MODIFIER_MAX_DURATION_PIPES = 10;

  static PIPES_PER_BIOME = 30;
  static BIOME_TRANSITION_START_OFFSET = 20;
  static BIOME_COUNT = 26;
  static MAX_BIOME_INDEX = 25;

  static MAX_HINTS_PER_RUN = 3;

  static HARD_MODE_UNLOCK_PB = 100;
  static HARD_START_SPEED_MULTIPLIER = 1.0;
  static HARD_SPEED_MULTIPLIER_STEP = 0.2;
  static HARD_MAX_SPEED_MULTIPLIER = 2.4;
  static HARD_PIPES_PER_SPEED_BUFF = 10;
  static HARD_PIPES_PER_MODIFIER = 10;
  static HARD_MODIFIER_MIN_DURATION_PIPES = 6;
  static HARD_MODIFIER_MAX_DURATION_PIPES = 11;
  static HARD_GAP_PENALTY = 0.22;
  static HARD_MAX_HINTS_PER_RUN = 1;

  static IMMUNE_DURATION = 0.6;
  static COUNTDOWN_TOTAL_SECONDS = 3.0;
  static BACKGROUND_SCROLL_SPEED = 0.05;
  static STATUS_BANNER_DURATION = 1.15;
  static MODIFIER_WARNING_DURATION = 1.1;
  static MAX_DELTA_TIME = 0.033;

  static GHOST_SOLID_DURATION = 0.8;
  static GHOST_FADE_OUT_DURATION = 1.0;
  static GHOST_INVISIBLE_DURATION = 0.3;
  static GHOST_FADE_IN_DURATION = 0.7;
  static GHOST_CYCLE_DURATION = 2.8;

  static HARD_GHOST_SOLID_DURATION = 0.36;
  static HARD_GHOST_FADE_OUT_DURATION = 0.34;
  static HARD_GHOST_INVISIBLE_DURATION = 0.22;
  static HARD_GHOST_FADE_IN_DURATION = 0.28;
  static HARD_GHOST_CYCLE_DURATION = 1.2;

  static computeGhostPipeAlpha(clockSeconds, phaseOffset, hardMode = false) {
    const solid = hardMode ? this.HARD_GHOST_SOLID_DURATION : this.GHOST_SOLID_DURATION;
    const fadeOut = hardMode ? this.HARD_GHOST_FADE_OUT_DURATION : this.GHOST_FADE_OUT_DURATION;
    const invisible = hardMode ? this.HARD_GHOST_INVISIBLE_DURATION : this.GHOST_INVISIBLE_DURATION;
    const fadeIn = hardMode ? this.HARD_GHOST_FADE_IN_DURATION : this.GHOST_FADE_IN_DURATION;
    const cycle = hardMode ? this.HARD_GHOST_CYCLE_DURATION : this.GHOST_CYCLE_DURATION;

    const raw = (clockSeconds + phaseOffset) % cycle;
    const t = (raw + cycle) % cycle;
    const fadeInStart = solid + fadeOut + invisible;
    let norm;
    if (t < solid) norm = 1;
    else if (t < solid + fadeOut) norm = 1 - (t - solid) / fadeOut;
    else if (t < fadeInStart) norm = 0;
    else norm = (t - fadeInStart) / fadeIn;
    return Math.floor(clamp(norm, 0, 1) * 255);
  }

  static resolveBiomeRenderBlend(rawCurrentIndex, nextIndex, blendFraction) {
    if (rawCurrentIndex === nextIndex) {
      return { primaryBiomeIndex: rawCurrentIndex, secondaryBiomeIndex: rawCurrentIndex, blendAlpha: 0, isBlending: false };
    }
    const alpha = clamp(Math.round(blendFraction * 255), 0, 255);
    if (alpha <= 0) return { primaryBiomeIndex: rawCurrentIndex, secondaryBiomeIndex: nextIndex, blendAlpha: 0, isBlending: false };
    if (alpha >= 255) return { primaryBiomeIndex: nextIndex, secondaryBiomeIndex: nextIndex, blendAlpha: 0, isBlending: false };
    return { primaryBiomeIndex: rawCurrentIndex, secondaryBiomeIndex: nextIndex, blendAlpha: alpha, isBlending: true };
  }

  constructor({ initialHighScore = 0, initialHardHighScore = 0, onEvent = () => {} } = {}) {
    this.onEvent = onEvent;
    this.phase = GamePhase.MENU;
    this.worldWidth = FlappyGameEngine.MIN_WORLD_WIDTH;
    this.worldHeight = FlappyGameEngine.PLAYABLE_WORLD_HEIGHT;

    this.birdX = 0;
    this.birdY = 0;
    this.birdVelocityY = 0;
    this.wingFrameIndex = 0;
    this.wingAnimTimer = 0;
    this.flapEventId = 0;
    this.hitEventId = 0;
    this.groundHitEventId = 0;

    this.hardMode = false;
    this.score = 0;
    this.pipesCleared = 0;
    this.normalHighScore = initialHighScore | 0;
    this.hardHighScore = initialHardHighScore | 0;
    this.isNewHighScore = false;
    this.usedCheatThisRun = false;

    this.visualBiomePosition = 0;
    this.lastNotifiedBiomeIndex = 0;
    this.speedMultiplier = 1.0;

    this.activeModifier = GameModifier.NONE;
    this.pendingModifier = GameModifier.NONE;
    this.modifierWarningTimer = 0;
    this.pendingModifierDuration = 0;
    this.modifierEndPipes = 0;
    this.modeClockSeconds = 0;

    this.statusBannerText = null;
    this.statusBannerId = 0;
    this.statusBannerTimer = 0;

    this.immune = false;
    this.immuneTimer = 0;

    this.pipes = [];
    this.spawnTimer = 0;
    this.nextSpawnInterval = 1.32;
    this.nextPipeId = 1;
    this.lastMovingPipeDir = 1;
    this.lastMovingPipeFast = false;
    this.staircaseY = 0;
    this.staircaseDir = 1;

    this.backgroundScrollOffset = 0;
    this.groundScrollOffset = 0;

    this.activeQuizPool = QuizRepository.questions;
    this.isUsingDefaultDeck = true;
    this.runQuestionDeck = [];
    this.currentQuestion = null;
    this.hintsRemaining = FlappyGameEngine.MAX_HINTS_PER_RUN;
    this.isCurrentQuestionHintUnlocked = false;
    this.lastRevealedAnswer = "";
    this.countdownRemainingSeconds = FlappyGameEngine.COUNTDOWN_TOTAL_SECONDS;

    this.returnToMenu();
  }

  get isHardModeUnlocked() {
    return this.normalHighScore >= FlappyGameEngine.HARD_MODE_UNLOCK_PB;
  }
  get currentStartSpeedMultiplier() {
    return this.hardMode ? FlappyGameEngine.HARD_START_SPEED_MULTIPLIER : 1.0;
  }
  get currentMaxSpeedMultiplier() {
    return this.hardMode ? FlappyGameEngine.HARD_MAX_SPEED_MULTIPLIER : FlappyGameEngine.MAX_SPEED_MULTIPLIER;
  }
  get currentMaxHintsPerRun() {
    return this.hardMode ? FlappyGameEngine.HARD_MAX_HINTS_PER_RUN : FlappyGameEngine.MAX_HINTS_PER_RUN;
  }
  get highScore() {
    return this.hardMode ? this.hardHighScore : this.normalHighScore;
  }
  get targetBiomePosition() {
    const completed = Math.floor(this.pipesCleared / FlappyGameEngine.PIPES_PER_BIOME);
    if (completed >= FlappyGameEngine.MAX_BIOME_INDEX) return FlappyGameEngine.MAX_BIOME_INDEX;
    const pos = this.pipesCleared % FlappyGameEngine.PIPES_PER_BIOME;
    const frac = pos >= FlappyGameEngine.BIOME_TRANSITION_START_OFFSET
      ? (pos - FlappyGameEngine.BIOME_TRANSITION_START_OFFSET) /
        (FlappyGameEngine.PIPES_PER_BIOME - FlappyGameEngine.BIOME_TRANSITION_START_OFFSET)
      : 0;
    return Math.min(FlappyGameEngine.MAX_BIOME_INDEX, completed + frac);
  }
  get currentBiomeIndex() {
    return clamp(Math.floor(this.visualBiomePosition), 0, FlappyGameEngine.MAX_BIOME_INDEX);
  }
  get nextBiomeIndex() {
    return Math.min(FlappyGameEngine.MAX_BIOME_INDEX, this.currentBiomeIndex + 1);
  }
  get biomeBlendFraction() {
    if (this.currentBiomeIndex >= FlappyGameEngine.MAX_BIOME_INDEX) return 0;
    return clamp(this.visualBiomePosition - Math.floor(this.visualBiomePosition), 0, 1);
  }
  get basePipeSpeed() {
    return this.worldWidth >= 10 ? 5.0 : 3.8;
  }
  get effectiveSpeedMultiplier() {
    switch (this.activeModifier) {
      case GameModifier.TURBO_RUSH:
        return this.hardMode
          ? Math.min(2.75, this.speedMultiplier + 0.35)
          : Math.min(1.95, this.speedMultiplier + 0.25);
      case GameModifier.TIGHT_SQUEEZE:
        return this.hardMode ? this.speedMultiplier : Math.max(1.0, this.speedMultiplier * 0.90);
      case GameModifier.SLOW_MOTION:
        return this.hardMode ? Math.max(0.85, this.speedMultiplier * 0.80) : Math.max(0.75, this.speedMultiplier * 0.72);
      case GameModifier.DOUBLE_POINTS:
        return this.hardMode ? Math.min(2.60, this.speedMultiplier + 0.15) : this.speedMultiplier;
      default:
        return this.speedMultiplier;
    }
  }
  get currentPipeSpeed() {
    return this.basePipeSpeed * this.effectiveSpeedMultiplier;
  }
  get isWarningActive() {
    return this.pendingModifier !== GameModifier.NONE && this.modifierWarningTimer > 0;
  }
  get pulseGapFrequency() {
    return this.hardMode ? 3.1 : 2.3;
  }
  get currentWindForce() {
    if (this.activeModifier !== GameModifier.WIND_GUST) return 0;
    return this.hardMode
      ? Math.sin(this.modeClockSeconds * 2.5) * 5.6
      : Math.sin(this.modeClockSeconds * 1.9) * 3.8;
  }
  get countdownDigit() {
    return Math.max(1, Math.min(3, Math.ceil(this.countdownRemainingSeconds)));
  }
  get effectiveBirdScale() {
    if (this.activeModifier === GameModifier.TINY_BIRD) return this.hardMode ? 0.54 : FlappyGameEngine.TINY_BIRD_SCALE;
    if (this.activeModifier === GameModifier.GIANT_BIRD) return this.hardMode ? 1.54 : FlappyGameEngine.GIANT_BIRD_SCALE;
    return 1.0;
  }
  get effectiveBirdColliderRadius() {
    return FlappyGameEngine.BIRD_COLLIDER_RADIUS * this.effectiveBirdScale;
  }
  get effectiveGravity() {
    const g = FlappyGameEngine.BASE_GRAVITY;
    switch (this.activeModifier) {
      case GameModifier.STRONG_GRAVITY: return this.hardMode ? g * 1.92 : g * 1.60;
      case GameModifier.LOW_GRAVITY: return this.hardMode ? g * 0.48 : g * 0.65;
      case GameModifier.HYPER_FLAP: return this.hardMode ? g * 1.58 : g * 1.32;
      case GameModifier.SLOW_MOTION: return this.hardMode ? g * 0.84 : g * 0.78;
      default: return g;
    }
  }
  get effectiveFlapVelocity() {
    const v = FlappyGameEngine.BASE_FLAP_VELOCITY;
    switch (this.activeModifier) {
      case GameModifier.STRONG_GRAVITY: return this.hardMode ? v * 1.42 : v * 1.28;
      case GameModifier.LOW_GRAVITY: return this.hardMode ? v * 0.72 : v * 0.80;
      case GameModifier.HYPER_FLAP: return this.hardMode ? v * 1.52 : v * 1.34;
      case GameModifier.SLOW_MOTION: return this.hardMode ? v * 0.90 : v * 0.88;
      default: return v;
    }
  }

  setHardMode(enabled) {
    if (enabled && !this.isHardModeUnlocked) {
      this.hardMode = false;
      return false;
    }
    this.hardMode = !!enabled;
    if (this.phase === GamePhase.MENU) {
      this.speedMultiplier = this.currentStartSpeedMultiplier;
      this.hintsRemaining = this.currentMaxHintsPerRun;
    }
    return true;
  }

  syncCloudHighScores(normalPb, hardPb) {
    if (normalPb > this.normalHighScore) this.normalHighScore = normalPb;
    if (hardPb > this.hardHighScore) this.hardHighScore = hardPb;
  }

  setQuizQuestions(questions, isDefaultDeck = true) {
    this.activeQuizPool = Array.isArray(questions) && questions.length ? questions.slice() : QuizRepository.questions;
    this.isUsingDefaultDeck = !!isDefaultDeck;
    this.runQuestionDeck = [];
  }

  computeBaseSpawnInterval() {
    const baseInterval = this.worldWidth >= 10 ? 1.0 : 1.32;
    const minInterval = this.worldWidth >= 10 ? 0.74 : 0.92;
    return Math.max(minInterval, baseInterval / (1 + (this.effectiveSpeedMultiplier - 1) * 0.55));
  }

  rollNextSpawnInterval() {
    const base = this.computeBaseSpawnInterval();
    if (this.activeModifier === GameModifier.VARIABLE_SPACING) {
      if (this.hardMode) {
        return Math.max(0.62, base * (0.64 + Math.random() * 0.88));
      }
      return base * (0.78 + Math.random() * 0.68);
    }
    return base;
  }

  updateViewport(aspectWOverH) {
    if (aspectWOverH <= 0) return;
    let newW, newH;
    if (aspectWOverH < FlappyGameEngine.MIN_WORLD_WIDTH / FlappyGameEngine.PLAYABLE_WORLD_HEIGHT) {
      newW = FlappyGameEngine.MIN_WORLD_WIDTH;
      newH = newW / aspectWOverH;
    } else {
      newH = FlappyGameEngine.PLAYABLE_WORLD_HEIGHT;
      newW = newH * aspectWOverH;
    }
    if (Math.abs(newW - this.worldWidth) > 0.001 || Math.abs(newH - this.worldHeight) > 0.001) {
      this.worldWidth = newW;
      this.worldHeight = newH;
      this.birdX = this.phase === GamePhase.MENU ? 0 : this.targetPlayingBirdX();
    }
  }

  targetPlayingBirdX() {
    return this.worldWidth < 9 ? -this.worldWidth * 0.16 : 0;
  }

  returnToMenu() {
    this.phase = GamePhase.MENU;
    this.birdX = 0;
    this.birdY = 0;
    this.birdVelocityY = 0;
    this.score = 0;
    this.pipesCleared = 0;
    this.visualBiomePosition = 0;
    this.notifyBiomeIfChanged(0);
    this.isNewHighScore = false;
    this.usedCheatThisRun = false;
    this.runQuestionDeck = [];
    this.hintsRemaining = this.currentMaxHintsPerRun;
    this.isCurrentQuestionHintUnlocked = false;
    this.immune = false;
    this.immuneTimer = 0;
    this.lastRevealedAnswer = "";
    this.resetDifficulty();
    this.pipes = [{
      id: this.nextPipeId++,
      x: 0,
      y: 0,
      gapClearance: FlappyGameEngine.INITIAL_GAP_CLEARANCE,
      baseGapClearance: FlappyGameEngine.INITIAL_GAP_CLEARANCE,
      scored: true,
      verticalVelocity: 0,
      targetVerticalDir: 0,
      maxVerticalSpeed: 0,
      verticalAccel: 2.8,
      minBounceY: -1.2,
      maxBounceY: 1.2,
      ghostPhase: 0,
    }];
  }

  resetDifficulty() {
    this.speedMultiplier = this.currentStartSpeedMultiplier;
    this.activeModifier = GameModifier.NONE;
    this.pendingModifier = GameModifier.NONE;
    this.modifierWarningTimer = 0;
    this.pendingModifierDuration = 0;
    this.modifierEndPipes = 0;
    this.modeClockSeconds = 0;
    this.staircaseY = 0;
    this.staircaseDir = 1;
    this.spawnTimer = 0;
    this.nextSpawnInterval = this.computeBaseSpawnInterval();
    this.statusBannerText = null;
    this.statusBannerTimer = 0;
  }

  startGame(withInitialFlap = true) {
    this.onEvent({ type: "Swoosh" });
    this.score = 0;
    this.pipesCleared = 0;
    this.visualBiomePosition = 0;
    this.notifyBiomeIfChanged(0);
    this.isNewHighScore = false;
    this.usedCheatThisRun = false;
    this.runQuestionDeck = [];
    this.hintsRemaining = this.currentMaxHintsPerRun;
    this.isCurrentQuestionHintUnlocked = false;
    this.birdX = this.targetPlayingBirdX();
    this.birdY = 0;
    this.birdVelocityY = withInitialFlap ? this.effectiveFlapVelocity : 0;
    if (withInitialFlap) this.flapEventId++;
    this.immune = false;
    this.immuneTimer = 0;
    this.lastRevealedAnswer = "";
    this.resetDifficulty();
    this.pipes = [];
    this.nextSpawnInterval = this.rollNextSpawnInterval();
    this.spawnTimer = this.nextSpawnInterval * 0.65;
    this.phase = GamePhase.PLAYING;
  }

  flap() {
    if (this.phase !== GamePhase.PLAYING) return;
    this.birdVelocityY = this.effectiveFlapVelocity;
    this.flapEventId++;
    this.onEvent({ type: "Flap" });
  }

  pauseGame() {
    if (this.phase === GamePhase.PLAYING) this.phase = GamePhase.PAUSED;
  }

  resumeGame() {
    if (this.phase === GamePhase.PAUSED) this.phase = GamePhase.PLAYING;
  }

  useOrOpenHint() {
    const q = this.currentQuestion;
    if (!q || this.phase !== GamePhase.QUIZ || !q.hint || !q.hint.trim()) return false;
    if (this.isCurrentQuestionHintUnlocked) return true;
    if (this.hintsRemaining <= 0) return false;
    this.hintsRemaining--;
    this.isCurrentQuestionHintUnlocked = true;
    return true;
  }

  submitQuizAnswer(userAnswer) {
    if (this.phase !== GamePhase.QUIZ || !this.currentQuestion) return false;
    const q = this.currentQuestion;
    const isCorrect = QuizRepository.isAnswerCorrect(userAnswer, q);
    if (isCorrect) {
      if (QuizRepository.isCheatAnswer(userAnswer)) {
        this.usedCheatThisRun = true;
      }
      this.onEvent({ type: "QuizCorrect" });
      this.countdownRemainingSeconds = FlappyGameEngine.COUNTDOWN_TOTAL_SECONDS;
      this.phase = GamePhase.COUNTDOWN;
    } else {
      this.updateHighScoreIfNeeded();
      if (this.isUsingDefaultDeck && !this.usedCheatThisRun && this.score > 0) {
        this.onEvent({ type: "EligibleScoreRecorded", score: this.score, isHardMode: this.hardMode });
      }
      this.resetDifficulty();
      this.lastRevealedAnswer = QuizRepository.primaryAnswer(q);
      this.phase = GamePhase.GAME_OVER;
      this.onEvent({ type: "Death" });
    }
    return isCorrect;
  }

  updateHighScoreIfNeeded() {
    if (!this.isUsingDefaultDeck || this.usedCheatThisRun) return;
    if (this.hardMode) {
      if (this.score > this.hardHighScore) {
        this.hardHighScore = this.score;
        this.isNewHighScore = true;
        this.onEvent({ type: "HighScoreUpdated", highScore: this.hardHighScore, isHardMode: true });
      }
    } else {
      if (this.score > this.normalHighScore) {
        this.normalHighScore = this.score;
        this.isNewHighScore = true;
        this.onEvent({ type: "HighScoreUpdated", highScore: this.normalHighScore, isHardMode: false });
      }
    }
  }

  showStatusBanner(msg) {
    this.statusBannerText = msg;
    this.statusBannerId++;
    this.statusBannerTimer = FlappyGameEngine.STATUS_BANNER_DURATION;
  }

  update(rawDt) {
    const dt = clamp(rawDt, 0, FlappyGameEngine.MAX_DELTA_TIME);
    if (dt <= 0) return;

    if (this.phase === GamePhase.MENU) {
      this.advanceWingAnimation(dt);
    } else if (this.phase === GamePhase.PLAYING) {
      this.modeClockSeconds += dt;
      this.updateBiomeTransition(dt);
      this.advanceWingAnimation(dt);
      this.updateImmunity(dt);
      this.updateModifierWarning(dt);
      this.updateStatusBanner(dt);
      this.updateParallax(dt);
      this.updateBirdPhysics(dt);
      this.updatePipes(dt);
      this.checkCollisions();
    } else if (this.phase === GamePhase.COUNTDOWN) {
      this.advanceWingAnimation(dt);
      this.countdownRemainingSeconds -= dt;
      if (this.countdownRemainingSeconds <= 0) {
        this.countdownRemainingSeconds = FlappyGameEngine.COUNTDOWN_TOTAL_SECONDS;
        this.birdY = 0;
        this.birdVelocityY = 0;
        this.immune = true;
        this.immuneTimer = FlappyGameEngine.IMMUNE_DURATION;
        this.phase = GamePhase.PLAYING;
      }
    }
  }

  advanceWingAnimation(dt) {
    this.wingAnimTimer += dt;
    while (this.wingAnimTimer >= FlappyGameEngine.WING_FRAME_INTERVAL) {
      this.wingAnimTimer -= FlappyGameEngine.WING_FRAME_INTERVAL;
      this.wingFrameIndex = (this.wingFrameIndex + 1) % 3;
    }
  }

  updateImmunity(dt) {
    if (this.immuneTimer > 0) {
      this.immuneTimer -= dt;
      if (this.immuneTimer <= 0) {
        this.immuneTimer = 0;
        this.immune = false;
      }
    }
  }

  updateStatusBanner(dt) {
    if (this.statusBannerTimer > 0) {
      this.statusBannerTimer -= dt;
      if (this.statusBannerTimer <= 0) {
        this.statusBannerTimer = 0;
        this.statusBannerText = null;
      }
    }
  }

  notifyBiomeIfChanged(biomeIndex) {
    if (biomeIndex !== this.lastNotifiedBiomeIndex) {
      this.lastNotifiedBiomeIndex = biomeIndex;
      this.onEvent({ type: "BiomeChanged", biomeIndex });
    }
  }

  updateBiomeTransition(dt) {
    const target = this.targetBiomePosition;
    if (Math.abs(target - this.visualBiomePosition) > 0.0005) {
      this.visualBiomePosition += (target - this.visualBiomePosition) * Math.min(1, dt * 3.5);
    } else {
      this.visualBiomePosition = target;
    }
    this.notifyBiomeIfChanged(this.currentBiomeIndex);
  }

  updateModifierWarning(dt) {
    if (this.modifierWarningTimer > 0 && this.pendingModifier !== GameModifier.NONE) {
      this.modifierWarningTimer -= dt;
      if (this.modifierWarningTimer <= 0) {
        this.modifierWarningTimer = 0;
        this.activeModifier = this.pendingModifier;
        this.modifierEndPipes = this.pipesCleared + this.pendingModifierDuration;
        if (this.activeModifier === GameModifier.STAIRCASE) {
          this.staircaseY = 0;
          this.staircaseDir = Math.random() < 0.5 ? 1 : -1;
        }
        this.pendingModifier = GameModifier.NONE;
        this.pendingModifierDuration = 0;
        this.showStatusBanner(this.activeModifier.bannerText);
      }
    }
  }

  updateParallax(dt) {
    this.backgroundScrollOffset = (this.backgroundScrollOffset + FlappyGameEngine.BACKGROUND_SCROLL_SPEED * dt) % 1;
    const groundTileWorldWidth = 168 / 24;
    this.groundScrollOffset = (this.groundScrollOffset + (this.currentPipeSpeed / groundTileWorldWidth) * dt) % 1;
  }

  updateBirdPhysics(dt) {
    this.birdVelocityY += (this.effectiveGravity + this.currentWindForce) * dt;
    this.birdY += this.birdVelocityY * dt;
  }

  updatePipes(dt) {
    this.spawnTimer += dt;
    if (this.spawnTimer >= this.nextSpawnInterval) {
      this.spawnTimer -= this.nextSpawnInterval;
      this.spawnPipe();
      this.nextSpawnInterval = this.rollNextSpawnInterval();
    }

    const despawnLeftX = -(this.worldWidth / 2) - FlappyGameEngine.PIPE_WIDTH * 1.5;
    const movePipes = this.activeModifier === GameModifier.MOVING_PIPES;
    const pulseGaps = this.activeModifier === GameModifier.PULSE_GAPS;

    for (let i = this.pipes.length - 1; i >= 0; i--) {
      const pipe = this.pipes[i];
      pipe.x -= this.currentPipeSpeed * dt;

      if (movePipes && pipe.maxVerticalSpeed > 0) {
        if (pipe.targetVerticalDir > 0 && pipe.y >= pipe.maxBounceY - FlappyGameEngine.MOVING_PIPE_BRAKE_MARGIN) {
          pipe.targetVerticalDir = -1;
        } else if (pipe.targetVerticalDir < 0 && pipe.y <= pipe.minBounceY + FlappyGameEngine.MOVING_PIPE_BRAKE_MARGIN) {
          pipe.targetVerticalDir = 1;
        }
        const desired = pipe.targetVerticalDir * pipe.maxVerticalSpeed;
        const maxDelta = pipe.verticalAccel * dt;
        pipe.verticalVelocity += clamp(desired - pipe.verticalVelocity, -maxDelta, maxDelta);
        pipe.y += pipe.verticalVelocity * dt;
        const hardMin = pipe.minBounceY - 0.15;
        const hardMax = pipe.maxBounceY + 0.15;
        if (pipe.y < hardMin) {
          pipe.y = hardMin;
          if (pipe.verticalVelocity < 0) pipe.verticalVelocity = 0;
          pipe.targetVerticalDir = 1;
        } else if (pipe.y > hardMax) {
          pipe.y = hardMax;
          if (pipe.verticalVelocity > 0) pipe.verticalVelocity = 0;
          pipe.targetVerticalDir = -1;
        }
      }

      if (pulseGaps) {
        const breath = Math.sin(this.modeClockSeconds * this.pulseGapFrequency + pipe.ghostPhase);
        pipe.gapClearance = this.hardMode
          ? clamp(pipe.baseGapClearance + breath * 0.56, 1.78, 2.90)
          : clamp(pipe.baseGapClearance + breath * 0.42, 2.05, 3.05);
      }

      if (!pipe.scored && pipe.x <= this.birdX) {
        pipe.scored = true;
        this.pipesCleared++;
        this.score += this.activeModifier === GameModifier.DOUBLE_POINTS ? 2 : 1;
        this.onEvent({ type: "Score" });
        this.onPipeClearedMilestone(this.pipesCleared);
      }

      if (pipe.x < despawnLeftX) {
        this.pipes.splice(i, 1);
      }
    }
  }

  onPipeClearedMilestone(totalPipes) {
    let speedIncreased = false;
    const speedStepPipes = this.hardMode ? FlappyGameEngine.HARD_PIPES_PER_SPEED_BUFF : FlappyGameEngine.PIPES_PER_SPEED_BUFF;
    const maxSpeed = this.currentMaxSpeedMultiplier;
    const speedStep = this.hardMode ? FlappyGameEngine.HARD_SPEED_MULTIPLIER_STEP : FlappyGameEngine.SPEED_MULTIPLIER_STEP;
    const modEvery = this.hardMode ? FlappyGameEngine.HARD_PIPES_PER_MODIFIER : FlappyGameEngine.PIPES_PER_MODIFIER;
    const modMin = this.hardMode ? FlappyGameEngine.HARD_MODIFIER_MIN_DURATION_PIPES : FlappyGameEngine.MODIFIER_MIN_DURATION_PIPES;
    const modMax = this.hardMode ? FlappyGameEngine.HARD_MODIFIER_MAX_DURATION_PIPES : FlappyGameEngine.MODIFIER_MAX_DURATION_PIPES;

    if (totalPipes % speedStepPipes === 0 && this.speedMultiplier < maxSpeed - 0.001) {
      this.speedMultiplier = Math.min(maxSpeed, Math.round((this.speedMultiplier + speedStep) * 10) / 10);
      speedIncreased = true;
    }

    if (this.activeModifier !== GameModifier.NONE && totalPipes >= this.modifierEndPipes) {
      this.activeModifier = GameModifier.NONE;
      this.modifierEndPipes = 0;
      if (totalPipes % modEvery !== 0) {
        this.showStatusBanner(speedIncreased ? "SPEED UP!" : "NORMAL MODE!");
        return;
      }
    }

    if (totalPipes % modEvery === 0) {
      const chosen = PLAYABLE_MODIFIERS[Math.floor(Math.random() * PLAYABLE_MODIFIERS.length)];
      const duration = modMin + Math.floor(Math.random() * (modMax - modMin + 1));
      this.pendingModifier = chosen;
      this.pendingModifierDuration = duration;
      this.modifierWarningTimer = FlappyGameEngine.MODIFIER_WARNING_DURATION;
      this.onEvent({ type: "Warning" });
      return;
    }

    if (speedIncreased) {
      this.showStatusBanner("SPEED UP!");
    }
  }

  spawnPipe() {
    const spawnX = this.worldWidth / 2 + FlappyGameEngine.PIPE_WIDTH * 1.2;
    const initGap = FlappyGameEngine.INITIAL_GAP_CLEARANCE;
    let baseGap = initGap;
    switch (this.activeModifier) {
      case GameModifier.MOVING_PIPES: baseGap = initGap + (this.hardMode ? 0.12 : 0.24); break;
      case GameModifier.GIANT_BIRD: baseGap = initGap + (this.hardMode ? 0.30 : 0.38); break;
      case GameModifier.TINY_BIRD: baseGap = initGap + (this.hardMode ? -0.28 : 0); break;
      case GameModifier.TURBO_RUSH: baseGap = initGap + (this.hardMode ? 0.10 : 0.22); break;
      case GameModifier.WIND_GUST: baseGap = initGap + (this.hardMode ? 0.08 : 0.16); break;
      case GameModifier.HYPER_FLAP: baseGap = initGap + (this.hardMode ? 0.10 : 0.20); break;
      case GameModifier.PULSE_GAPS: baseGap = initGap + (this.hardMode ? 0.14 : 0.22); break;
      case GameModifier.TIGHT_SQUEEZE: baseGap = initGap + (this.hardMode ? -0.34 : -0.26); break;
      case GameModifier.DOUBLE_POINTS: baseGap = initGap + (this.hardMode ? -0.12 : 0); break;
      case GameModifier.SLOW_MOTION: baseGap = initGap + (this.hardMode ? -0.18 : 0); break;
      default: break;
    }
    const minHardGap =
      this.activeModifier === GameModifier.TINY_BIRD ? 1.62
        : this.activeModifier === GameModifier.TIGHT_SQUEEZE ? 1.72
          : this.activeModifier === GameModifier.SLOW_MOTION ? 1.78
            : this.activeModifier === GameModifier.GIANT_BIRD ? 2.15 : 1.88;
    const gap = this.hardMode ? Math.max(minHardGap, baseGap - FlappyGameEngine.HARD_GAP_PENALTY) : baseGap;
    const safeMinY = FlappyGameEngine.GROUND_TOP_Y + gap / 2 + 0.65;
    const safeMaxY = 2.75;

    let startY = 0;
    let initVel = 0;
    let targetDir = 0;
    let maxSpd = 0;
    let accel = 2.8;
    let minBounce = 0;
    let maxBounce = 0;

    if (this.activeModifier === GameModifier.MOVING_PIPES) {
      const dir = -this.lastMovingPipeDir;
      this.lastMovingPipeDir = dir;
      const fastBand = !this.lastMovingPipeFast;
      this.lastMovingPipeFast = fastBand;
      maxSpd = this.hardMode
        ? (fastBand ? 1.90 + Math.random() * 0.65 : 1.15 + Math.random() * 0.50)
        : (fastBand ? 1.50 + Math.random() * 0.55 : 0.85 + Math.random() * 0.45);
      accel = maxSpd * ((this.hardMode ? 2.7 : 2.2) + Math.random() * 0.6);
      const span = this.hardMode ? 1.45 + Math.random() * 1.20 : 1.2 + Math.random() * 1.3;
      const center = -0.7 + Math.random() * 1.6;
      minBounce = clamp(center - span / 2, safeMinY, safeMaxY - 0.9);
      maxBounce = clamp(minBounce + span, minBounce + 0.9, safeMaxY);
      startY = minBounce + Math.random() * (maxBounce - minBounce);
      targetDir = dir;
      initVel = maxSpd * dir * 0.6;
    } else if (this.activeModifier === GameModifier.STAIRCASE) {
      const step = this.hardMode ? 0.95 : 0.68;
      const upper = this.hardMode ? 1.95 : 1.55;
      const lower = this.hardMode ? -1.55 : -1.25;
      this.staircaseY += step * this.staircaseDir;
      if (this.staircaseY >= upper) {
        this.staircaseY = upper;
        this.staircaseDir = -1;
      } else if (this.staircaseY <= lower) {
        this.staircaseY = lower;
        this.staircaseDir = 1;
      }
      startY = clamp(this.staircaseY, safeMinY, safeMaxY);
      minBounce = maxBounce = startY;
    } else if (this.activeModifier === GameModifier.VARIABLE_SPACING) {
      const minY = this.hardMode ? -1.35 : FlappyGameEngine.PIPE_SPAWN_MIN_Y;
      const maxY = this.hardMode ? 1.45 : FlappyGameEngine.PIPE_SPAWN_MAX_Y;
      startY = clamp(minY + Math.random() * (maxY - minY), safeMinY, safeMaxY);
      minBounce = maxBounce = startY;
    } else {
      startY = clamp(
        FlappyGameEngine.PIPE_SPAWN_MIN_Y + Math.random() * (FlappyGameEngine.PIPE_SPAWN_MAX_Y - FlappyGameEngine.PIPE_SPAWN_MIN_Y),
        safeMinY,
        safeMaxY,
      );
      minBounce = maxBounce = startY;
    }

    this.pipes.push({
      id: this.nextPipeId++,
      x: spawnX,
      y: startY,
      gapClearance: gap,
      baseGapClearance: gap,
      scored: false,
      verticalVelocity: initVel,
      targetVerticalDir: targetDir,
      maxVerticalSpeed: maxSpd,
      verticalAccel: accel,
      minBounceY: minBounce,
      maxBounceY: maxBounce,
      ghostPhase: this.activeModifier === GameModifier.GHOST_PIPES
        ? (0.35 + Math.random() * 0.95) - this.modeClockSeconds
        : Math.random() * 6.283,
    });
  }

  checkCollisions() {
    if (this.immune) return;
    const radius = this.effectiveBirdColliderRadius;

    if (this.birdY > FlappyGameEngine.CEILING_DEATH_Y) {
      this.triggerCollision(false);
      return;
    }
    if (this.birdY - radius <= FlappyGameEngine.GROUND_TOP_Y) {
      this.birdY = FlappyGameEngine.GROUND_TOP_Y + radius;
      this.triggerCollision(true);
      return;
    }

    const halfW = FlappyGameEngine.PIPE_WIDTH / 2;
    for (let i = 0; i < this.pipes.length; i++) {
      const pipe = this.pipes[i];
      if (Math.abs(this.birdX - pipe.x) > halfW + radius) continue;
      const pipeLeft = pipe.x - halfW;
      const pipeRight = pipe.x + halfW;
      const halfGap = pipe.gapClearance / 2;
      const hitsTop = circleIntersectsRect(
        this.birdX, this.birdY, radius,
        pipeLeft, pipe.y + halfGap, pipeRight, FlappyGameEngine.CEILING_DEATH_Y + 5,
      );
      const hitsBot = circleIntersectsRect(
        this.birdX, this.birdY, radius,
        pipeLeft, FlappyGameEngine.GROUND_TOP_Y - 5, pipeRight, pipe.y - halfGap,
      );
      if (hitsTop || hitsBot) {
        this.triggerCollision(false);
        return;
      }
    }
  }

  drawNextRunQuestion() {
    if (this.runQuestionDeck.length === 0) {
      const pool = this.activeQuizPool.length ? this.activeQuizPool : QuizRepository.questions;
      this.runQuestionDeck = pool.slice();
      for (let i = this.runQuestionDeck.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        const tmp = this.runQuestionDeck[i];
        this.runQuestionDeck[i] = this.runQuestionDeck[j];
        this.runQuestionDeck[j] = tmp;
      }
      if (
        this.currentQuestion &&
        this.runQuestionDeck.length > 1 &&
        this.runQuestionDeck[this.runQuestionDeck.length - 1].prompt === this.currentQuestion.prompt
      ) {
        const last = this.runQuestionDeck.length - 1;
        const tmp = this.runQuestionDeck[0];
        this.runQuestionDeck[0] = this.runQuestionDeck[last];
        this.runQuestionDeck[last] = tmp;
      }
    }
    return this.runQuestionDeck.pop();
  }

  triggerCollision(isGroundImpact) {
    this.hitEventId++;
    if (isGroundImpact) {
      this.groundHitEventId++;
      this.onEvent({ type: "GroundHit" });
    } else {
      this.onEvent({ type: "Hit" });
    }
    this.currentQuestion = this.drawNextRunQuestion();
    this.isCurrentQuestionHintUnlocked = false;
    this.phase = GamePhase.QUIZ;
  }
}
