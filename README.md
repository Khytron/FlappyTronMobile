# FlappyTron Mobile

A native Android (Kotlin + Jetpack Compose + hardware-accelerated native game view) mobile recreation of [**Flappytron**](https://github.com/Khytron/Flappytron) ([itch.io](https://khytron.itch.io/flappytron)) — classic high-speed arcade flapping fused with a second-chance science & computer science quiz.

## Download

- **[Download Latest APK (GitHub Releases)](https://github.com/Khytron/FlappyTronMobile/releases/latest)** — signed Android release (`FlappyTron-v1.1.2.apk`, Android 7.0+ / API 24+).
- Also available on [**itch.io**](https://khytron.itch.io/flappytron-mobile).

## Features (v1.1.2)

- **In-App Auto-Updater**: Automatically checks GitHub Releases on launch, pops up a retro update dialog with release notes, downloads the APK right inside the app with a live progress bar, and launches Android's installer for a seamless in-place update (keeping PBs, Hard Mode unlock, username, and custom flashcards).

- **26 Bespoke Pixel-Art Biomes (`0 → 750+` pipes, every 30 pipes)**: Smooth 10-pipe transitions across unique skies, parallax props, pipes, and floors — from *Sunny Meadow*, *Amber Autumn*, and *Abyssal Magma* through *Cyberpunk Neon*, *Event Horizon*, and *Prismatic Infinity* — with animated birds, twinkling/shooting stars, rain, and floating atmospheric effects.
- **15 Active Game Modes (Pure Random & Unique VFX)**: Pure independent random selection across all 15 modes (yes, back-to-back **2X Score** streaks and cursed **Ghost Pipe** runs are real!), each with its own unique zero-allocation visual effects — distinct colored border glows plus mode-specific pipe, sky, trail, hologram afterimage, and flap-triggered effects — preceded by a 1-second flashing warning alert.
- **The Twist — Second-Chance Science & CS Quiz**: Collide with a pipe, ground, or ceiling to trigger **Quiz Time** powered by **400 fun science & computer science facts** with handcrafted non-spoiler hints and no-repeat per-run decks. Answer correctly to revive with a dead-center **3 → 2 → 1** countdown.
- **Custom Flashcards & Share Codes**: Read-only default 400-card deck plus up to **10 custom decks** with optional hints, multi-answer support, and compressed **`FTDECK1:`** clipboard/share codes. Using custom decks automatically locks PB/leaderboard submissions for fair play.
- **Normal & Hard Modes**: Clear **100** in Normal Mode to unlock **Hard Mode** (`1.0× → 2.4×` speed at `+0.2×` every 10 pipes, modes every 10 pipes, intensified Hard-Mode variants of all 15 game modes, tighter gaps, 1 hint) with completely separate PBs and leaderboards.
- **Global Leaderboards**: Live Firebase-backed **Normal** and **Hard** leaderboards with unique case-insensitive usernames, reinstall-persistent hashed player IDs, smart `UPLOAD TO LB` button for beating your submitted score, and automatic cheat-run disqualification (`"yaya"` easter egg remains playable for fun, but disqualifies leaderboard submission).
- **26 Seamless Biome BGM Tracks & Full SFX Overhaul**: Unique chill stereo music for every biome with equal-power dual-player seamless looping, split **Music** and **SFX** volume controls, flap feather puffs, collision sparks, screen-shake, ground-skid dust/squash, and subtle pixel floor cracking.
- **Mobile & Release Polish**: Zero-latency touch input, edge-to-edge safe-area padding, keyboard-aware quiz layout, R8 minification & resource shrinking (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`), custom adaptive launcher icon, and optional local release signing via gitignored `keystore.properties`.

## Building & Testing

Open this directory in **Android Studio**, or run via Gradle:

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK & AAB (signed when keystore.properties is present)
./gradlew assembleRelease bundleRelease
```

### Release Signing (Local Only)

Keep keystores and passwords out of Git. Create a gitignored `keystore.properties` in the project root:

```properties
storeFile=C:\\path\\to\\flappytron-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=flappytron
keyPassword=YOUR_KEY_PASSWORD
```

If `keystore.properties` is absent, Gradle still compiles cleanly for development and public clones.

## Project Structure

- `app/src/main/kotlin/com/khytron/flappytron/game/` — `FlappyGameEngine.kt` (physics, pure-random 15-mode rotation, biome progression, quiz/revive state machine) and trivia banks (`QuizRepository.kt`, `BonusScienceQuestionsA.kt`, `BonusScienceQuestionsB.kt`, `ExtraScienceQuestions.kt`).
- `app/src/main/kotlin/com/khytron/flappytron/ui/` — Hardware-accelerated `FlappyGameView.kt`, Compose HUD/overlays (`FlappyTronScreen.kt`, `FlashcardsOverlay.kt`, `LeaderboardOverlay.kt`), and pixel-art theming.
- `app/src/main/kotlin/com/khytron/flappytron/audio/SoundController.kt` — Low-latency `SoundPool` SFX and equal-power looping biome BGM with independent Music & SFX volume controls.
- `app/src/main/kotlin/com/khytron/flappytron/data/` — `GamePreferences.kt`, `FlashcardRepository.kt`, and `LeaderboardRepository.kt`.
- `app/src/main/kotlin/com/khytron/flappytron/MainActivity.kt` — Edge-to-edge Activity lifecycle, keep-screen-on, and back-button handling.
- `FIREBASE_SETUP.md` — Firebase Realtime Database setup and security rules for unique usernames and Normal/Hard leaderboards.
