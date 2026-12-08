# Issue #17 completion — Monica Steam 1.0.311

Request: [#17 — 一些建议](https://github.com/JoyinJoester/Monica-Steam/issues/17).

Implementation is complete on `main`. Final evidence and limitations are recorded in [the validation report](issue17-311.md) and its accompanying results/coverage files.

## Behavior

- Me groups the wallet, inventory, market, trades, community, notifications, confirmations, profile and other account destinations. Dock configuration supports 2–5 destinations, persists separate orders by design style, and keeps a Settings route available.
- Wallet uses authenticated, read-only Steam account/history requests. Redirects do not forward credentials. Unknown or ambiguous currency stays unknown; unavailable history differs from an empty history. Account changes cancel old requests and clear displayed account data.
- Guides use public Steam pages, native list/reader views and explicit error/retry states. Translation is initiated by the user through the selected provider, preserves original text and category identifiers, and has bounded response/cache sizes. MyMemory supports English source text; providers are not silently substituted.
- Inventory uses Steam tag identities for filtering, and select-all covers loaded, filtered marketable items. Batch price refresh can target one or all selected items; missing chosen-mode data remains unavailable or requires a manual price. Refresh prevents sale submission.
- Page-specific display choices are stored separately from global defaults. M3E offers background blur and floating Dock controls. Predictive back supports progress/cancellation, image viewing supports downward dismissal, and account statistics use a scale transition.
- Additional fixes cover landscape secondary pages, long values, notification badges, avatar shapes/profile clicks, badge completion, points-item game links, self-only currency region, and Wallpaper Engine filters. Open-source references move to Settings.

## External service observations

Public unauthenticated host checks on 2026-12-08 obtained HTTP 200 from Google and MyMemory translation and HTTP 403 from Lingva. Steam app 730 guide lists returned HTTP 200 with the expected browse markup; a guide detail request returned HTTP 429. The application keeps these failures visible. These checks do not establish persistent service availability or successful live guide-detail rendering.

Wallet and sale tests use offline synthetic data. No real Steam wallet, inventory sale, confirmation or account mutation is part of this verification.

## Validation

Final main/test build and 108 targeted JVM tests passed. The final MuMu API 35 run passed all 31 device tests, including full-Activity predictive back, guides and inventory selection. The device fixture used a distinct `.issue17` package in pre-existing owner0 after guest instrumentation was denied; the unused task-created guest13 and both emulator installations were removed. Normal Release/R8, physical devices, other Android versions and real authenticated Steam account flows are outside the current test scope.

## Git and retained evidence

Work stays on the default `main` branch. Eleven local topic branches and two remote topic branches were retired: nine local heads were already ancestors of main; two divergent legacy heads were preserved in a verified Git bundle. Existing detached worktrees, dirty files and the original stash remain available. No obsolete divergent changes were blindly merged.

Detailed local recovery and failure records remain in `.codex-tasks/20261208-steam-issue17` in the parent workspace; the unique branch bundle is on D:. Screenshots remain local and are not committed.
