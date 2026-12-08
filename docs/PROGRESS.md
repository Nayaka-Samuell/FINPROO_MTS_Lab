# Progress

> Dibaca agent tiap awal sesi, diupdate tiap akhir slice/sesi.

## Posisi sekarang
- **Fase:** 4 — Fondasi
- **Slice aktif:** -
- **Nunggu dari gw:** buka folder `KarFlex` di Studio, Run (cek 3 tab), hapus `KarflexWizzard`, commit Fase 4

## Status fase
| Fase | Status |
|---|---|
| 0 Discovery | ✅ |
| 1 Requirements | ✅ |
| 2 Design | ✅ |
| 3 Arsitektur | ✅ |
| 4 Fondasi | ⏳ (kode beres, nunggu cek di emulator) |
| 5 Build | ⬜ |
| 6 Hardening | ⬜ |
| 7 Testing | ⬜ |
| 8 Rilis | ⬜ |

⬜ belum · ⏳ jalan · ✅ beres

## Slice board
| ID | Slice | User story | Branch | Agent | Status |
|---|---|---|---|---|---|
| S-01 | | US-01 | feat/ | | Todo |

## Log sesi
### 2026-12-07
- Udah: bootstrap repo (vibe-kit + `docs/rules/android.md`), push ke GitHub, draft BRIEF
- Keputusan: deadline 23 Des, solo, repo public, UI English, soal > aturan kit
- BRIEF disetujui: session persisten (idle 3h/absolut 7h), dark mode toggle di Profile (Should)
- Draft PRD (12 user story, AC per kriteria soal)
- PRD disetujui: Completed strict >, username case-insensitive, durasi 1–365, cancel = hapus fisik
- Fase 2: pilih arah B "Clean Journey" (teal + Plus Jakarta Sans), logo wordmark sendiri, Material Symbols; draft DESIGN.md
- DESIGN disetujui
- Fase 3: stack disetujui (Activity+Fragment, SQLiteOpenHelper, Volley image, PBKDF2, session prefs, minSdk 26); draft ARCHITECTURE, ADR-000..008, THREAT_MODEL
- Fase 3 disetujui: OTP maks 3x salah, package com.karflex.app, allowBackup=false, project via wizard (ADR-009)
- Next: Fase 4 Fondasi
- Blocker: API key Maps belum ada (butuh Google Cloud + billing) — dibutuhin paling lambat slice Location

### 2026-12-08
- Studio: pindah ke Quail 1 Patch 2 (AGP 9.2.1, Gradle 9.4.1); platform API 37 diinstall; wizard dibikin ulang
- Fix "Add Configuration": cache Gradle nyimpen gagal-download plugin foojay → `--refresh-dependencies`
- Fase 4: isi wizard dipindah ke root repo; compile/target SDK 37; ViewBinding; Material 1.14.0, Volley 1.2.1, Fragment 1.9.1, RecyclerView 1.4.0; ktlint-gradle 15.0.0
- Design tokens (colors light/dark, dimens, type, motion), font Plus Jakarta Sans 400/500/600/700 + lisensi OFL di `licenses/`, ikon Material Symbols Rounded, logo mark "K"
- `DbContract` + `KarFlexDbHelper` (skema ERD + CHECK + FK + index), 4 unit test skema
- `HomeActivity` + bottom nav + 3 fragment placeholder (launcher sementara)
- Manifest: allowBackup=false, fullBackupContent=false, data extraction exclude semua, cleartext off, INTERNET aja
- Cek: assembleDebug ✅, ktlintCheck ✅, lintDebug 0 error/0 warning ✅, testDebugUnitTest 4/4 ✅
- Maps: aslab bilang boleh "demo" atau OpenStreetMap → nunggu klarifikasi, keputusan di slice Location

## Known issues / tech debt
- Launcher sementara = HomeActivity (dipindah di slice Login)
- `KarFlexApp` (Application) belum dibikin, nunggu dibutuhin (theme mode / Volley di slice Browse)
- Lint `UnusedResources` di-ignore khusus file token (`app/lint.xml`)
- AGP 9.2.1 dikunci (Quail 1); lint `AndroidGradlePluginVersion` di-ignore
