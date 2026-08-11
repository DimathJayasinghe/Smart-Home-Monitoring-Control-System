# Contribution History

This document summarizes all commits reachable from the repository's `main` branch.

## Summary

- **Contributors:**
  - dimathjayasinghe (`dimathjayasinghe@gmail.com`) — 33 commits
  - Dilma Jayatissa (`dthisara25@gmail.com`) — 12 commits
  - senurinethmini (`nsenuri23@gmail.com`) — 9 commits
- **Total commits:** 54
- **Lines added:** 29,830
- **Lines deleted:** 1,822
- **Contribution period:** 2026-07-17 to 2026-08-11

## Commits

Commits 1 and 44–54 are authored by **Dilma Jayatissa**. Commits 34–42 are authored and committed by **senurinethmini**. Commits 2–33 and 43 are authored by **dimathjayasinghe**.

| # | Date | Commit ID | Contribution |
|---:|:---:|---|---|
| 1 | 2026-08-11 | `484378ba069ca9788919151e4f0484ae14244ed1` | readme updated |
| 2 | 2026-07-29 | `f8bd8feac7b2e96e354c9fae887b52870ffdfb09` | refactor: remove auth entirely — no login/signup anywhere |
| 3 | 2026-07-29 | `f416060989ba0a93417dfedf34e03e93780fbc6a` | fix: live device sync in control sheet, camera feed sync, and shadow bugs |
| 4 | 2026-07-29 | `fe0b035ea3edc802fe45baf3dcf9121af1bfebaa` | feat: match web simulator styling to mobile app, auto-cycle camera feed |
| 5 | 2026-07-29 | `9b1d405e27fca1ba386533403ce13dfb7159a42c` | fix: dev.sh boots an Android emulator when none is connected |
| 6 | 2026-07-29 | `6dc9b83125532aff05d31ff4e2d1f9c3a50548c7` | feat: neo-brutalist UI — blueprint grid, hard-shadow tiles, rocker toggles |
| 7 | 2026-07-29 | `301357d88931188ead3e7a051250a10593a112e3` | refactor: remove login screen, sign in anonymously on app start |
| 8 | 2026-07-29 | `95cbe58784a38d1ca2c2d375d5cc2fa192c54fac` | feat: add dev.sh to run backend, web sim, and mobile app together |
| 9 | 2026-07-22 | `6f47e27f1c37307ef37270c56de25df3135fdc8e` | docs: add mobile app README; fix: pin androidx.fragment to unblock release build |
| 10 | 2026-07-21 | `3a608fdefe02243cfe84857ff0d82a26764584d7` | fix: gate FCM notification display correctly on pre-API-33 devices |
| 11 | 2026-07-21 | `5f85b1b3df81f41b7df1aa0b1b834bd8d1cceb05` | feat: add FCM foreground notification handling for household alerts |
| 12 | 2026-07-21 | `1c6d34dda02793cd5906387920f2c95c057b65c5` | feat: add reports screen with usage-log aggregation and bar chart |
| 13 | 2026-07-21 | `e1007449b26ef31bb4e8b92897aad485308d0dbd` | feat: add camera snapshot cycling control |
| 14 | 2026-07-21 | `5d9c0e1f17c2fcbfed5044775726cb34f84a3fa9` | fix: track safety switch local state to prevent repeat-tap timer reset |
| 15 | 2026-07-21 | `7a1e015b00b5f0d7cad6f93c3978d0d12055d754` | feat: add safety-critical device control with elapsed-time display |
| 16 | 2026-07-21 | `1feb460e0e4043b0d2cd95401aaa8bb84cbea2ba` | fix: track multi-switch local state to prevent stale-snapshot Firestore overwrite |
| 17 | 2026-07-21 | `fcf36d7d89d6b91e290c5f96dd76f82098129921` | feat: add multi-switch device control |
| 18 | 2026-07-21 | `0bd3e46282e96350a47768eb57a256d41c77f932` | feat: add device control sheet and outlet toggle |
| 19 | 2026-07-21 | `a49a7c581f2e9f24563677507c2232fa0373d6f0` | feat: add dashboard floor tabs and device grid overlay |
| 20 | 2026-07-20 | `536bcdd615a774371c9bb6e2f2ef979f9e223106` | feat: add login screen, auth viewmodel, and nav skeleton |
| 21 | 2026-07-20 | `f17be4575e440280847072fb37cb2ed864ea25d4` | feat: add FirebaseModule and FirestoreRepository with emulator-verified sync |
| 22 | 2026-07-19 | `1297b928bd09ce2408864dfda6cede82b0b5b674` | feat: add DTOs with hand-written Firestore mapping |
| 23 | 2026-07-19 | `05e31ca56aa1740f11a5900def8ef162bf047a2b` | feat: scaffold Kotlin Compose mobile app shell |
| 24 | 2026-07-19 | `6bdcdd69b3aa122aed11fdad0702d130b386e1d9` | chore: dedupe demo-user test helper, add cleanup + integration test docs |
| 25 | 2026-07-19 | `9bc69f2103e938d6aa243be062a7b10edc8e80bb` | feat: add Firebase Hosting config for the simulator |
| 26 | 2026-07-19 | `57041f3befed8f6c230b1ddfe11a43c008a6b11e` | test: add end-to-end write-path integration test |
| 27 | 2026-07-19 | `3ae9edeba999141de6c39fc4fb810637eb8fce74` | feat: assemble full simulator app with floor tabs and device list |
| 28 | 2026-07-19 | `5ff993bb3bd19bdaeb4a77991d842767029e0445` | feat: add multi-switch and camera type-specific controls |
| 29 | 2026-07-19 | `3b262d5a2507d6cde0fe25094c0dc70976d89fda` | feat: add DeviceCard generic status controls |
| 30 | 2026-07-19 | `7916347c82aae3ecfec5b07221bc3ad81d4a6b13` | feat: add LoginScreen auth gate |
| 31 | 2026-07-18 | `b365b2737b91ded65333e99f71e5920daae42e4d` | fix: make useFloors test robust to shared-collection cross-file state |
| 32 | 2026-07-18 | `82e6319f7f08752d6d559c0757f3de8b66b91d44` | feat: add FirestoreProvider context |
| 33 | 2026-07-18 | `16dbc00fadde215d5bda3c3cbfc83bdfeff904c6` | feat: add useDevices hook |
| 34 | 2026-07-18 | `40d3975926b5247dcf13a54d0d5748bbe4858025` | fix: serialize integration test files, dedupe test auth helper |
| 35 | 2026-07-18 | `894442b1f1c183436ad9817a36ccf697e2562593` | feat: add useFloors hook |
| 36 | 2026-07-18 | `9bc4140799e6d8fa4160794b9995023489c1523c` | fix: use a real glob config for integration tests, pin firebase-tools |
| 37 | 2026-07-18 | `8645e6a7b24790186febd985b2ccd348549859c2` | fix: correct npm test scripts and tsconfig types in simulator scaffold |
| 38 | 2026-07-18 | `2763384a6d45889601e602354c3bbabcc3444771` | feat: add Firestore device write helpers |
| 39 | 2026-07-18 | `b9252c3e3ffbc8df9c0e0ae33d4de5bdddc7724b` | chore: scaffold React simulator app with Vite, TS, and Vitest |
| 40 | 2026-07-18 | `1962670835e1118a4721d431a634861ddbd09d05` | test: serialize rules-config jest suites, add household-doc rule test |
| 41 | 2026-07-18 | `f470de0f69de6c132138f9d1a76cb6a1626a95d2` | chore: add root .gitignore and commit root package-lock.json |
| 42 | 2026-07-18 | `05cded34a5894507a7e01541abc168c4b42498f6` | feat: add demo data seed script and end-to-end emulator smoke test |
| 43 | 2026-07-18 | `41a862e24b114cba1f1371220b732965bff03708` | feat: add Firestore security rules gated on authentication |
| 44 | 2026-07-17 | `6ce9e5d19ae6e7072cce5e809096afce588dc3c6` | feat: wire light-bulb schedule sweep to Firestore |
| 45 | 2026-07-17 | `30f94f95b13b2cb5e548a28c37e3882d166cd8f7` | feat: add pure light-bulb schedule detection logic |
| 46 | 2026-07-17 | `0082a607323feb4d61ffe7df9530e8b14664ba02` | fix: scope safety cutoff sweep to demo household to prevent cross-tenant reads/writes |
| 47 | 2026-07-17 | `24644109da6f20209ccf28ef7c54735528b746e9` | fix: pair breached devices by id, not array index, in cutoff sweep |
| 48 | 2026-07-17 | `2535eb64edc057ec0a7143c8ad0ce9235f8f1260` | feat: wire safety cutoff sweep to Firestore, alerts, and FCM push |
| 49 | 2026-07-17 | `a1ed1b7c7374c84f7a2a52d96630771b3ae24a9d` | feat: add pure safety cutoff detection logic |
| 50 | 2026-07-17 | `2f9b96308fd8a90b672bda6f0dd33fe8abc5c219` | feat: add shared Firestore document types |
| 51 | 2026-07-17 | `558c1cc2817b789e7cb14c0b9a679949022d2e40` | chore: scaffold firebase project and functions TypeScript setup |
| 52 | 2026-07-17 | `71021d688e46ebafac2508f73e4e16a8c63b0046` | Merge branch `main` of the Smart Home Monitoring and Control System repository |
| 53 | 2026-07-17 | `19d0ed2905d19a4df18aa8c31c246a41e8e8484e` | first commit |
| 54 | 2026-07-17 | `7810522bfce16d0634202b5d43d79e2d9b526982` | first commit |

> Commit IDs, authorship, dates, and descriptions are derived from the local Git history. Line totals are aggregate Git `numstat` values across all commits and include generated and dependency files tracked by the repository.
