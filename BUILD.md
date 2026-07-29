# Building & installing SlotSaver

SlotSaver is a personal Android app — never on the Play Store. Build it on
your local dev machine and sideload the APK onto your phone.

## Prerequisites

- **JDK 17** (matches the project's `compileOptions` / `kotlinOptions`)
- **Android SDK 34** (or higher; `compileSdk = 34`, `minSdk = 26`)
- **Android Studio Hedgehog (2023.1.1)** or later — recommended for IDE work
- Or just **command-line tools** (`sdkmanager`, `adb`) for CLI builds

## First-time setup

1. Clone or copy the project to your dev machine.
2. From the project root, run:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   The first build downloads Gradle 8.6, all Compose / Room / DataStore
   dependencies, and the Android Gradle Plugin. Expect 5–10 minutes on a
   fresh machine; faster on subsequent builds.

3. Connect your phone over USB with USB debugging enabled, then:
   ```bash
   ./gradlew :app:installDebug
   adb shell am start -n nz.co.slotsaver.debug/nz.co.slotsaver.MainActivity
   ```
   Or copy `app/build/outputs/apk/debug/app-debug.apk` to your phone and
   tap to install (you'll need to allow "install from this source" for
   your file manager).

## Daily build loop

```bash
./gradlew :app:installDebug && adb shell am start -n nz.co.slotsaver.debug/nz.co.slotsaver.MainActivity
```

## Open the project in Android Studio

```bash
studio .
```

Android Studio will sync the project, index the source, and let you
run the app on an emulator or connected device with one click.

## Troubleshooting

### "SDK location not found"
Create `local.properties` in the project root with:
```properties
sdk.dir=/path/to/Android/Sdk
```

### "Minimum supported Gradle version is X"
Run the included wrapper (`./gradlew`) — it pins Gradle 8.6. If you have
a system Gradle, ignore it; the wrapper is authoritative.

### "Manifest merger failed" on `allowBackup` placeholder
The manifest uses `${allowBackup}` which is set in `app/build.gradle.kts`
via `manifestPlaceholders["allowBackup"] = "true"`. If you change
buildTypes, ensure the placeholder is still set for both `debug` and
`release`.

### Reel animation feels off / clips
The visible window is `(cellSize + cellSpacing) * 3 - cellSpacing` tall.
If you tweak `cellSize` or `cellSpacing` in `GameScreen`, keep the 5
reels horizontally inside the screen width minus padding (16dp horizontal
on the SlotMachine container).

## What this scaffold does NOT include yet

These are the next pieces of the v0.1 → v1.0 roadmap:

- [ ] Sound effects (reel spin, click, win chime, coin save). Drop `.ogg`
      files in `app/src/main/res/raw/` and wire via `SoundPool` in a
      `SoundManager.kt` helper.
- [ ] Haptic patterns beyond the basic `performHapticFeedback` calls.
      Implement a `HapticManager` with custom amplitude/duration via
      `Vibrator.vibrate(VibrationEffect.createWaveform(...))`.
- [ ] Themes beyond Classic Gold (Kiwi Pride, Cosmic, Vegas Neon) — the
      theme infrastructure is in place; just need to author the symbol
      art in `SymbolRenderer.kt` (e.g. via a `theme` parameter on the
      renderer) and the visual treatments in the SlotMachine.
- [ ] Streak tracking (consecutive days with at least one spin).
- [ ] Onboarding screen explaining the harm-reduction model.
- [ ] Stripe tip-jar (optional, behind flag — see `app/build.gradle.kts`
      comment for how to enable).

## Local-only — no remote anywhere

This project is intentionally not pushed to any Git remote. The git
directory exists for local version control only. Per the standing
policy in `MEMORY.md` (2026-07-28): no git push of any kind without
explicit per-push sign-off.
