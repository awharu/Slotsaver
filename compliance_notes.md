# SlotSaver — Compliance Notes (Personal)

## Gambling Act 2003 (NZ)

**Not applicable.**

The Gambling Act 2003 regulates *gambling* — defined as paying or staking
consideration (money) on the outcome of a game of chance or a sporting
event, with the prospect of winning a prize. SlotSaver is **not** a
gambling product:

- **No operator.** The user is the only participant. There is no
  commercial entity taking bets, no house, no rake, no margin.
- **No customer.** There is no second party on the other side of any
  transaction. The user pays themselves (their own weekly budget) and
  pays themselves (their own savings pot).
- **No prize.** The "win" shown on screen is a visual celebration only.
  No money returns to the user from any spin outcome. The amount
  already moved into the savings pot is not a prize — it is the user's
  own committed money, redirected.
- **No consideration changing hands.** The user does not stake anything
  with anyone else. The "stake" was already theirs.
- **No chance-based prize in the regulated sense.** The slot outcome
  is fully determined client-side; the user could predict it by reading
  the source code. The "win" celebration is a fixed function of the
  outcome, not a payout.

This is the same legal posture as a budgeting app that uses a die-roll
animation to gamify expense categorisation, or a fitness app that uses
a slot machine animation to reward a workout. The visual metaphor is
incidental; the underlying activity is self-directed financial
discipline.

If a regulator ever asked, the technical posture is:

- `SpinResult.celebrationMultiplier` is a **display value**, not a
  payout. There is no `payoutCents` field on `SpinRecord` because
  nothing is paid out.
- `commitAmountCents` (the only money field on `SpinRecord`) is
  *added to* the savings total, never *paid out from* it. The savings
  total cannot decrease as a result of any spin.
- The user can audit every cent by exporting the `spins` and
  `savings_payouts` tables from the local Room database.

## Google Play / App Store

**Not applicable — never distributed.**

## Stripe Restricted Businesses

**Not applicable** for the core savings loop (no Stripe processing of
slot outcomes or any gambling activity).

If the optional tip-jar Stripe flow is ever enabled, it must use the
`digital_goods` MCC / category — explicitly **not** the `gambling`
MCC. The current build has Stripe commented out in
`app/build.gradle.kts` and a `STRIPE_ENABLED` build-config flag for
gating the code paths.

## Privacy Act 2020 (NZ)

**Minimal data exposure:**

- All data stored locally in Room on the device. No cloud sync. No
  analytics SDK. No telemetry. No crash reporting. No third-party
  service receives any data from the app.
- The app does not access: location, contacts, microphone, camera,
  phone state, accounts, or any other permission beyond `INTERNET`
  (only used if Stripe is enabled) and `VIBRATE` (for haptics).
- No personally identifiable information is collected. Spin history
  contains only: timestamp, commit amount, reel symbol indices,
  win count, multiplier, and theme id. None of this is shareable with
  any third party because no third-party code is loaded.

## Data retention

User-controlled. The History screen shows the data. To wipe, the user
uninstalls the app, or clears app data in Android Settings. No
remote copies exist.

## Harm-minimisation (voluntary)

The Settings screen surfaces the NZ mental health line (1737) in case
the user ever feels the app is being used to feed rather than redirect
a gambling impulse. This is a soft safeguard, not a clinical one —
the user is an adult making their own decisions.

## Liability

The user is the developer, the distributor, and the end-user. No
warranties, no support commitments, no SLAs. The README and
business_strategy.md make the personal-use posture explicit.
