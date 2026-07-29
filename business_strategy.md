# SlotSaver — Business Strategy (Personal)

## What this is

A personal-use Android app that turns Kawharu's pokie-playing habit into
a savings habit. Every spin moves real money from a weekly spend budget
into a tracked savings pot, with a high-fidelity slot machine experience
that satisfies the urge to "have a punt" without the financial harm.

## Monetisation

**None.** This is a personal device app for one person (Kawharu). No
ads, no IAPs, no Stripe payments in the savings loop.

The "Stripe integration" discussed at project start is **not** part of
the savings loop. If it ever gets wired in (later, optional), it would
be only as a tip-jar — a way for Kawharu to record small donations to
himself for project-appreciation purposes. The slot machine never takes
or returns money via Stripe.

## Distribution

**None.** Single device, sideloaded APK. Never on the Play Store, never
on a third-party app store, never advertised. The app icon and any
launcher tile are only visible on Kawharu's phone.

## KPIs

The only "metric" that matters:

- **Lifetime saved** (cents) — the cumulative amount moved from spend
  budget → savings pot across all spins since the app was first
  installed. Visible at the top of the game screen.

- **Banked** (cents) — the amount of lifetime saved that has been
  transferred to the real bank account and marked as such. The
  difference (lifetime saved − banked) is the "available to bank"
  number on the History screen.

- **Streak** (days) — consecutive days with at least one spin. To be
  implemented in v0.2; a key engagement mechanic for the harm-reduction
  pattern.

If lifetime saved trends upward week-over-week and banked grows in step,
the app is doing its job.

## "ASO" — N/A

Not applicable. No store listing, no discoverability work, no keyword
research, no screenshots. The app doesn't compete for installs.

## Per-app eCPM — N/A

No ads served. No eCPM to track.

## Operating costs

- **Hosting:** zero. App runs entirely on-device; no backend, no API,
  no cloud storage, no analytics, no telemetry.
- **Build:** zero. Local dev machine only; no CI; no Play Console fees.
- **OpenRouter spend:** zero for this project. All code was generated
  by Bronson (the agent) at session time. The only ongoing cost is the
  occasional session when Kawharu asks for a tweak or new feature.
