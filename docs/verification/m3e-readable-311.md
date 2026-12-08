# M3E readability — Monica Steam 1.0.311

Follow-up to [Issue #17](https://github.com/JoyinJoester/Monica-Steam/issues/17), verified on 2026-12-08.

## Changes

Me uses concise grouped destinations, a compact signed-out card and one wallet entry. Repeated feature explanations, duplicate wallet wording and decorative title badges are removed. Account/profile and every existing destination remain reachable.

Wallet emphasizes the balance and transactions. Signed-out and failed states show their recovery actions without an empty balance card and disabled actions above them. Login and guide-failure copy is shorter in all five existing translations. “Open Steam Wallet” opens the wallet URL; purchase history retains its separate destination.

Guides use the available width for titles, inline authors and previews. Real covers appear when loaded. The reader starts with a compact heading and article content; its contents sheet opens on demand and jumps to chapters. Long introductions expand in place. Original text, translation controls, images and predictive back remain available. The floating M3E Dock contracts for two or three destinations.

Claude Code used the default model to design and implement the production pages. Codex reviewed integration, refined the short status copy and wallet URL, and verified actual pages. Backend account, wallet and guide services are unchanged.

## Validation

The final production build (`build04-final`) assembled the isolated arm64 Debug app and test package in 121.19 seconds. All 114 selected JVM tests passed with no failures or skipped tests, and the 20 frozen source/resource files stayed unchanged during the build. Later test-only builds update the signed-out-page selector and scroll offscreen lazy items into view for landscape assertions; the production APK stays unchanged.

Device results and source hashes are recorded in `m3e-readable-311-results.json`. Fixtures render the real production composables with `MonicaTheme`, full-page surfaces and edge-to-edge windows. Locale, dark mode and font size are scoped to the composition; orientation is scoped to the fixture Activity. Full-Activity tests separately exercise wallet predictive-back cancellation/completion and custom-Dock access to Settings. Data is synthetic and network responses for wallets/guides are intercepted locally.

All six accepted configurations passed: English light (17), English dark (15), Chinese light at 1.5× text (15), Chinese dark at normal text (15), English landscape/dark at 1.5× text (15), and Chinese dark at 1.5× text (15). This is 92 successful invocations covering 17 distinct methods on the same production APK. Three portrait runs used the preceding test package; the final test package also passed the full 17-method portrait batch and both large-text/landscape batches. The results identify each test build. Individual full-page screenshots were inspected for Me, wallet, guides, reader and contents, including normal and large text; 137 screenshots are retained locally.

The text-layout check validates rendered line bounds, height, ellipsis and the complete character range. Compose can retain a wider paragraph allocation inside a `FlowRow` than the final text node: a Chinese chapter measured 405 px, its paragraph allocation was 849 px, and its actual line ended at exactly 405 px. The former `hasVisualOverflow` check incorrectly rejected it. The replacement is also tested against a genuinely ellipsized long introduction: it must reject the collapsed text and accept the full expanded text.

## Retained failures and limits

- Initial visual runs exposed narrow guide cards, repetitive copy and paragraph-allocation false positives. These were not accepted as final verification.
- `build02` completed Gradle and 114 JVM tests successfully, but Windows PowerShell 5 treated a JVM stderr warning as a driver error after completion. The complete daemon log is retained. Later builds use PowerShell 7 and completed normally.
- The first final English batch passed 16/17 tests. The remaining navigation test waited for the balance label removed from the signed-out page; it now waits for the real session prompt, retaining all predictive-back assertions.
- A subsequent dark-English attempt lost its UiAutomation connection while another task used the same MuMu instance. Its crash/output and failed screenshot extraction are retained separately; it is not a passing run.
- The first final landscape batch passed 13/15 tests. Wallet history failure was outside the lazy viewport and the empty-guides message was below the visible area. Tests now scroll to those real nodes before asserting display, keeping the original assertions.
- The next landscape batch passed 14/15: one Dock test lost its Compose hierarchy between clicks. A complete rerun of the same APK and assertions passed all 15. Window logs show concurrent preview Activity/orientation changes on the shared device; the exact trigger of this single hierarchy loss was not independently isolated.

This verification covers synthetic MuMu API 35 runs, not real Steam accounts, purchases, sales, external translation availability, physical devices or Release/R8. Screenshots are kept only in ignored `docs/design/m3e-readable/`; no screenshot or APK is committed or delivered. Raw failures and recovery records remain in the parent workspace task directory `.codex-tasks/20261208-steam-m3e-readable`.
