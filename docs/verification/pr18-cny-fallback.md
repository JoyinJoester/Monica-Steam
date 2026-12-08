# PR #18 — CNY exchange-rate fallback

[PR #18](https://github.com/JoyinJoester/Monica-Steam/pull/18) adds a secondary reference-rate provider only after the primary fails. Reviewed original head `207bb9c1c29b4c5969e77a9a0db013c463d7b1bf`; integrated directly on main with the author's commit retained as a merge parent. No topic branch was created.

The requests contain a fixed CNY base and public client headers, no Steam credentials or user prices. HTTPS and the explicit two-host allowlist remain required. A null fallback disables the second request. Both failures preserve the original error. The fallback supports fewer currencies; existing conversion behavior keeps unsupported original prices.

Review found that the proposed `runCatching` would treat cancellation/fatal errors as provider failures. The integration catches ordinary exceptions and rethrows cancellation from either provider, avoiding an unnecessary fallback request or masking cancellation.

Validation: production Kotlin compilation and **55 JVM tests passed**, zero failures/errors/skips, 88.56 seconds. Seven service tests cover primary success, fallback success, double failure, disabled fallback, HTTP429/malformed JSON, partial currencies, untrusted fallback host and cancellation at both stages. The 48 existing library-model tests include price conversion and preservation. Exact source hashes and test cases accompany this report. A requested valuation-suite filter matched no class and adds no claimed coverage.

Public unauthenticated host checks returned HTTP200 and valid CNY-base payloads: primary166 currencies, fallback30. The PR author discloses affiliation with allratestoday.com. These are third-party reference rates, not guaranteed availability or transaction quotes. No real account operation, new device test, Release/R8 build, app publication or APK delivery was performed for this service-only change. The preceding issue17 final device evidence remains separate and its tested package hashes are preserved.

Reused the existing build tree and cache with one Gradle worker after other builds exited. No duplicate repository, APK or mapping copy was made; logs and source recovery material remain protected. Local task records: parent workspace `.codex-tasks/20261208-steam-pr18/`.
