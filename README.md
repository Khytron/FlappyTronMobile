# FlappyTron Mobile

A native Android (Kotlin + Jetpack Compose) mobile recreation of [**Flappytron**](https://github.com/Khytron/Flappytron) ([itch.io](https://khytron.itch.io/flappytron)) built with Android Studio and engineered for Google Play release.

## Features

- **Faithful Pixel-Art Visuals & Audio**: Uses the original pixel sprites (`Bird_01..03`, pipes, sky/city parallax background, ground, UI buttons) rendered with nearest-neighbor pixel filtering (`FilterQuality.None`), the original `bit5x3.ttf` pixel font, all 5 original SFX (`SoundPool`), and looping background music (`MediaPlayer`, AAC-compressed for a lean Play Store bundle).
- **Classic Physics & Difficulty Curve**: Recreates the original gravity (`-12`), flap impulse (`+5`), oscillating pipe speed progression every 10 pipes, and moving vertical sine-wave pipes toggling every 15 pipes.
- **The Twist — Second-Chance Science Quiz**: Colliding with a pipe, ground, or ceiling triggers **Quiz Time** with all 50 original trivia questions, case-insensitive multi-answer matching, and the original `"yaya"` easter egg. Answer correctly to revive with a **3-2-1 countdown** and brief immunity; answer incorrectly to reveal the correct answer on the Game Over screen.
- **Mobile & Google Play Polish**:
  - Zero-latency finger-down touch input and automatic pause on app backgrounding or Back press.
  - Edge-to-edge display with safe-area cutout padding and keyboard-aware Quiz Time layout (`imePadding`).
  - Persistent High Score and 4-step Volume toggle (High / Mute / Low / Medium).
  - R8 full-mode minification and resource shrinking (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`, zero runtime permissions).
  - Custom pixel-art adaptive launcher icon.

## Building & Testing

Open this directory in **Android Studio**, or run via Gradle:

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build Play Store release AAB
./gradlew bundleRelease
```

## Project Structure

- `app/src/main/kotlin/com/khytron/flappytron/game/FlappyGameEngine.kt` — Deterministic physics, pipe spawner, difficulty curve, collision detection, quiz/revive state machine.
- `app/src/main/kotlin/com/khytron/flappytron/game/QuizRepository.kt` — All 50 science/trivia questions and answer validation.
- `app/src/main/kotlin/com/khytron/flappytron/ui/FlappyTronScreen.kt` — 60+ FPS Compose Canvas pixel-art renderer and HUD/Menu/Pause/Quiz/Countdown/Game Over overlays.
- `app/src/main/kotlin/com/khytron/flappytron/audio/SoundController.kt` — Low-latency `SoundPool` SFX and looping `MediaPlayer` BGM with 4-step volume control.
- `app/src/main/kotlin/com/khytron/flappytron/data/GamePreferences.kt` — Persistent high score and volume state.
- `app/src/main/kotlin/com/khytron/flappytron/MainActivity.kt` — Edge-to-edge Activity lifecycle, keep-screen-on, and back-button handling.
