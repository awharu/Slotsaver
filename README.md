# SlotSaver — Personal Slot Game for a Savings Habit

**Type:** Personal project · single device · never shipped to Play Store
**Owner:** Kawharu (Māmā to Tama)
**Purpose:** Behavioural substitute for online pokie play. Every spin moves money from a configurable **spend budget** into a **savings pot**. The slot machine experience is high-fidelity (graphics, animation, sound, haptics) so the urge to "have a punt" is satisfied without the financial harm.

> **Money flow (one-way, no payout):**
> `spend_budget ──[spin]──> savings_pot`
> The "win" shown on screen is **visual celebration only** — particles, "BIG WIN" overlay, streak credit, goal progress. No money returns to the user from any spin outcome.

---

## Why this exists

Kawharu identified that a perfect substitute needs the **authentic** pokie reward profile (anticipation, reel spin, near-miss tension, small wins, visual celebration) to actually displace the urge to open an online operator. A cheap-feeling slot won't work. A real-feeling one that redirects money to savings will.

This app is a **harm-reduction tool**, not a gambling product. It will never be on the Play Store, never be marketed, never take money from a third party. The only money flows are:

- **In (manual, by user):** user tops up `spend_budget` with real cash they would otherwise have spent at an online operator.
- **Out (manual, by user):** when ready, user transfers the `savings_pot` total to their actual bank savings account (or term deposit) and presses "Mark as banked" in the app.

The app **records** both flows. It never touches real money.

---

## Core loop

1. User opens app. Sees savings goal progress, current spend budget, last spin time.
2. User taps **SPIN**. A configurable amount ($1 / $2 / $5 / $10 / custom) is debited from `spend_budget` and added to `savings_pot`.
3. The slot machine animates: 5 reels × 3 rows spin, stop one by one with bounce.
4. Win detection runs (purely cosmetic). Matching symbols on paylines trigger visual celebration, sound, haptics, "win" amount shown — **but no money moves**.
5. Streak counter ticks. Goal progress bar advances. Particles + coin-sound reinforce the action.
6. End state: user sees their `savings_pot` has grown. Dopamine loop satisfied. No cash lost.

---

## Tech stack (matches portfolio standard)

- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3
- **Architecture:** Clean Architecture · MVVM · unidirectional state
- **State:** Coroutines + StateFlow
- **Persistence:** Room (spins, goals, settings) + DataStore (preferences)
- **Navigation:** Navigation Compose
- **Animations:** Compose `animate*AsState` + `Animatable` for reel spin, custom Canvas for particles, Lottie for win celebrations
- **Haptics:** `HapticFeedbackConstants` + custom patterns
- **Audio:** `SoundPool` (low-latency) for spin/click/win cues
- **Payments (optional, behind feature flag):** Stripe Android SDK for "tip jar" / "premium theme unlock" if user ever wants to support the project — does **not** touch the savings loop

> No AdMob. No FCM. No Crashlytics. No store metadata. This is a personal device app.

---

## Roadmap

- **v0.1 (this scaffold):** Project structure, gradle, engine, one theme (Classic Gold), spin loop, savings tracking, history.
- **v0.2:** Sound design (spin loop, reel stop, win chimes, big win fanfare, coin save sound).
- **v0.3:** Haptic patterns (spin start, reel stop, win, big win).
- **v0.4:** Three themes (Classic Gold, Kiwi Pride, Cosmic).
- **v0.5:** Goals + streaks + daily limit enforcement.
- **v0.6:** Stripe tip-jar / premium theme unlock (optional, behind flag).
- **v0.7:** Export-to-CSV history for accountability / WINZ reporting if needed.
- **v0.8:** Near-miss detection tuning + variable reward schedule (psychology of pokie engagement, redirected to savings).
- **v1.0:** Polish pass — main app icon, splash, onboarding explaining the harm-reduction model.

---

## Compliance

- **NZ Gambling Act 2003:** not applicable — no operator, no customer, no commercial gambling relationship. The user is the only participant and the only beneficiary. No money flows to or from any third party as a result of play.
- **Google Play / App Store:** not applicable — never distributed.
- **Stripe (if used later for IAP):** category is `digital_goods` / `app_theme`, not `gambling`. No MCC 7995 exposure.
- **Data:** all stored locally on device. No analytics. No telemetry. Privacy-by-default.
