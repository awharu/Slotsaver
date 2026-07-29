# SlotSaver — Active Projects

**Repo:** *not pushed* · local-only personal project (per `MEMORY.md` Git Push Policy 2026-07-28: no push without explicit per-push sign-off)
**Stack:** Kotlin 2.0 + Jetpack Compose · MVVM · Room · DataStore · Compose Canvas vector art · (optional) Stripe
**Target device:** Kawharu's Android (phone)
**Distribution:** none — personal device only, never on a store

---

## Purpose

High-fidelity slot machine experience where every spin moves a configurable
amount from `spend_budget` → `savings_pot`. No payout ever. Behavioural
substitute for online pokie play. See `README.md` for full rationale.

## v0.1 — current state ✅

Project scaffolded and ready to build locally. No code has been compiled
on the VPS (no Android SDK installed, per `MEMORY.md`); build + install
will happen on Kawharu's dev machine per `BUILD.md`.

**What's in this scaffold:**

| Layer        | Status | Files |
| ------------ | ------ | ----- |
| Gradle / build config | ✅ | `build.gradle.kts`, `settings.gradle.kts`, `app/build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, `gradlew` |
| Manifest + resources | ✅ | `AndroidManifest.xml`, `themes.xml`, `colors.xml`, `strings.xml`, app icon (vector) |
| App + DI container | ✅ | `SlotSaverApp.kt`, `MainActivity.kt`, manual DI via `AppContainer` |
| Domain model | ✅ | `SlotSymbol.kt`, `Payline.kt` (20 paylines), `SlotTheme.kt`, `SpinResult.kt` |
| Slot engine | ✅ | `SlotEngine.kt` (5×3 grid, wild substitution, scatter bonus, 20 paylines), `ReelStripBuilder.kt` (balanced strip), `ThemeRegistry.kt` (4 themes declared) |
| Persistence | ✅ | Room: `spins`, `savings_goals`, `savings_payouts`, `weekly_budgets` tables; DAOs; `SlotSaverDatabase` |
| DataStore prefs | ✅ | commit amount, daily limit, theme, sound/haptics, last spin day |
| ViewModels | ✅ | `GameViewModel`, `GoalsViewModel`, `HistoryViewModel`, `SettingsViewModel` + factory |
| UI components | ✅ | `SymbolRenderer` (10 vector symbols: cherry, lemon, orange, plum, bell, BAR, 7, diamond, WILD, SCATTER), `SlotReel` (animated vertical scroll + bounce), `SlotMachine` (5×3 grid + cabinet frame + payline overlay), `SavingsMeter` (lifetime/goal/weekly), `SpinButton` (pulsing red+gold), `CommitAmountPicker` ($1/$2/$5/$10 chips), `WinCelebration` (tiered "NICE/WIN/BIG WIN/MEGA WIN" overlay), `ParticleSystem` (gold coin burst) |
| Screens | ✅ | `GameScreen`, `GoalsScreen`, `HistoryScreen`, `SettingsScreen` |
| Navigation | ✅ | `SlotSaverNavGraph` with 4-tab bottom bar (Play / Goals / History / Settings) |
| Theme | ✅ | Casino-felt dark + gold palette; `CasinoBackground` gradient; `NumericDisplay*` monospace text styles for stable coin columns |
| Money flow | ✅ | One-way only: `spend_budget` → `savings_pot`. No payout field anywhere. |

**Known TODO before first local build:**

1. **Confirm Kotlin combine inference for 7-flow `combine` in `GameViewModel`**
   and 6-flow `combine` in `SettingsViewModel`. If the Kotlin compiler
   refuses to infer the vararg type, replace with chained typed combines
   (2-3 at a time, then combine the results). Likely a 5-minute fix if
   needed.

2. **Drop in `gradle-wrapper.jar`.** The properties file is in place but
   the binary wrapper jar (~60 KB) needs to be downloaded once. Run
   `gradle wrapper --gradle-version 8.6` on a machine that has Gradle
   already, or open the project in Android Studio and let it sync (it
   downloads the wrapper automatically).

3. **First-launch UX:** the app opens straight into the Game screen with
   no onboarding. A "this is a savings tool, not gambling" intro is on
   the v0.5 roadmap, not v0.1.

## v0.2 — back-burner

- Sound design (reel spin loop, click, win chimes, big win fanfare,
  coin save sound). `SoundPool` + `.ogg` files in `res/raw/`.
- Haptic patterns beyond the basic `performHapticFeedback` calls.
  `Vibrator.vibrate(VibrationEffect.createWaveform(...))` for custom
  patterns (e.g. celebration = 3 short pulses, mega win = long sustained).
- Streak tracking (consecutive days with ≥1 spin).
- Daily-limit enforcement (currently only weekly is enforced).
- Themed symbol art — the infrastructure supports 4 themes (Classic
  Gold, Kiwi Pride, Cosmic, Vegas Neon) but only Classic Gold is
  implemented. The other themes share the symbol *math* but need
  distinct visual treatments.

## v0.5 — back-burner

- Onboarding screen explaining the harm-reduction model on first launch.
- "Banked" amount surfaced in the meter (currently buried in History).
- "What's the equivalent in real terms?" widget — "$1 in the pot = 1
  less spin at the pub."
- Daily / weekly habit log with streak fire emojis.

## v1.0 — back-burner

- Themes 2-4 visual art (Kiwi Pride, Cosmic, Vegas Neon).
- Polished app icon with custom monogram (current is a "7" + coin
  stack — functional, not bespoke).
- Splash screen.
- Optional Stripe tip-jar behind feature flag (gated by `STRIPE_ENABLED`
  build config; not connected to the savings loop).

## v2+ — out of scope by design

- Multi-user / cloud sync.
- Bank API integration (Akahu or similar) to actually move real money
  to a savings account on each spin. Out of scope: requires a licensed
  deposit-taker relationship and the existing money flow already works
  with the user manually transferring weekly.
- Social / leaderboard features (no audience, no social value).
- Play Store distribution.

## Build & install

See `BUILD.md` for full instructions. Short version:

```bash
cd projects/slotsaver
./gradlew :app:assembleDebug
./gradlew :app:installDebug
adb shell am start -n nz.co.slotsaver.debug/nz.co.slotsaver.MainActivity
```

## Out of scope (by design)

- Play Store distribution
- AdMob / monetisation
- Multi-user / cloud sync
- Real-money payout
- Third-party payment for spins
- Public marketing / landing page
- Auto-push to git (per `MEMORY.md` 2026-07-28)
