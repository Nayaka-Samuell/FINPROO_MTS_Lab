# Progress

> Dibaca agent tiap awal sesi, diupdate tiap akhir slice/sesi.

## Posisi sekarang
- **Fase:** 5 — Build per slice
- **Slice aktif:** S-07 Profile + Logout + Rental History (`feat/profile`) — kode beres, nunggu tes manual
- **Nunggu dari gw:** tes Profile/History/Logout di emulator, commit S-07; kabar aslab soal Maps "demo" (buat S-08)

## Status fase
| Fase | Status |
|---|---|
| 0 Discovery | ✅ |
| 1 Requirements | ✅ |
| 2 Design | ✅ |
| 3 Arsitektur | ✅ |
| 4 Fondasi | ✅ |
| 5 Build | ⏳ |
| 6 Hardening | ⬜ |
| 7 Testing | ⬜ |
| 8 Rilis | ⬜ |

⬜ belum · ⏳ jalan · ✅ beres

## Slice board
| ID | Slice | User story | Branch | Agent | Status |
|---|---|---|---|---|---|
| S-01 | Register (+ kerangka layar Login) | US-01 | feat/register | Claude | Done (`71d4509`) |
| S-02 | Login + kirim OTP (+ kerangka layar OTP) | US-02 | feat/login | Claude | Done (`1f17300`) |
| S-03 | OTP verify + session + splash | US-03, US-04, US-11 | feat/otp-session | Claude | Done (`f8ec1d3`) |
| S-04 | Browse (Volley → SQLite → list) | US-05 | feat/browse | Claude | Done (`eb192f2`) |
| S-05 | Vehicle Detail + Rent | US-06 | feat/vehicle-detail | Claude | Done (`a353e6b`) |
| S-06 | My Rental (list, update, cancel) | US-07 | feat/my-rental | Claude | Done (`d4aa67d`) |
| S-07 | Profile + Logout + Rental History | US-08, US-09 | feat/profile | Claude | Review |
| S-08 | Store Location (Maps) | US-10 | feat/location | | Todo (nunggu keputusan Maps) |
| S-09 | Dark mode toggle | US-12 | feat/theme | | Todo (Should) |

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
- Fase 4 di-commit (`1187b01` docs, `0a6c3b5` fondasi), Studio buka `KarFlex`, 3 tab jalan
- S-01: `Validators` (username 3–30 `[A-Za-z0-9_.]`, password 6–64 code point, phone 10–15 digit, spasi/strip dibuang), `PasswordHasher` (PBKDF2), `UserRepository.register`, `RegisterActivity`, kerangka `LoginActivity` (launcher)
- Cek S-01: ktlint ✅, lint No issues ✅, unit test 25/25 ✅, assembleDebug ✅
- S-01 di-commit + merge ke main lokal (`71d4509`)
- S-02: `findCredentials` (query `?`), `LoginAuthenticator` (hash dummy buat username ga dikenal, anti timing), `OtpGenerator` (SecureRandom 4 digit), `OtpChallenge` (3x salah, kadaluarsa 5 menit, jam mundur = expired, sekali pakai) + `PendingOtp` (memori doang), `SmsSender`, izin SEND_SMS runtime, kerangka `OtpActivity` (back = OTP hangus)
- Cek S-02: ktlint ✅, lint No issues ✅, unit test 42/42 ✅, assembleDebug ✅
- S-03: `OtpActivity` verify (format salah ga makan jatah, salah 3x/kadaluarsa → Login), `SessionPolicy` + `SessionManager` (prefs private, idle 3h, absolut 7h, jam mundur = invalid), `LaunchActivity` + splash core-splashscreen 1.2.0 (ADR-010), guard session di `HomeActivity.onResume`, `UserRepository.exists`
- Cek S-03: ktlint ✅, lint No issues ✅, unit test 48/48 ✅, assembleDebug ✅
- S-02 + S-03 di-commit dan merge ke main (`f8ec1d3`). Catatan: `1f17300` sendirian ga bisa di-build (ikut kebawa file S-03), aman lewat `f8ec1d3`
- S-04: `VolleyProvider` (1 queue + ImageLoader LruCache), `VehicleJsonParser` (validasi ketat, item invalid di-skip), `VehicleRemoteSource` (coroutine, cancel ikut lifecycle), `VehicleRepository` (insert 1 transaksi, flag rented lewat EXISTS), `RentalStatus` + `RentalRepository.completeExpired`, `Formatters.rupiah`, `BrowseFragment` + `VehicleAdapter` (card merah + label "Rented out"), state loading (skeleton) / error + Retry / empty
- Temuan: 2 dari 4 gambar di JSON soal rusak (Brio 404, Vario timeout). Ditangani pake placeholder ikon sesuai type. Perlu ditanyain ke aslab + ditulis di dokumen .doc
- Cek S-04: ktlint ✅, lint No issues ✅, unit test 61/61 ✅, assembleDebug ✅
- S-05: `VehicleDetailActivity` (foto, info, deskripsi, bar sewa sticky, notice rented, total harga real-time), `Validators.parseDuration` (1–365, anti overflow), `RentalRepository.rent` (cek + insert 1 transaksi, T-14), `VehicleRepository.findForDetail`, refactor guard session ke `AuthenticatedActivity` (userId cuma dari session, T-06), klik card Browse → Detail
- Cek S-05: ktlint ✅, lint No issues ✅, unit test 65/65 ✅, assembleDebug ✅
- S-04 (`eb192f2`) dan S-05 (`a353e6b`) di-merge ke main + push
- S-06: `RentalRepository.getActiveForUser/updateDuration/cancel` (semua `AND UserID = ?`, T-06; cancel = hapus fisik), `RentalWithVehicle` + `RentalStatus.lastDay`, `Formatters.date` ("7 Dec 2026"), `MyRentalFragment` + `MyRentalAdapter` (card horizontal, rentang tanggal, dialog update yang tetep kebuka kalau invalid, dialog konfirmasi cancel), empty state → tab Browse (`HomeActivity.selectTab`), pesan error durasi dipake bareng (`core/ui/DurationMessages.kt`)
- Cek S-06: ktlint ✅, lint No issues ✅, unit test 67/67 ✅, assembleDebug ✅
- S-06 di-merge ke main (`d4aa67d`)
- S-07: `ProfileFragment` (avatar inisial, username, HP, menu, logout + konfirmasi → session dihapus + Login clear task; user ga ada → logout otomatis), `RentalHistoryActivity` + `HistoryAdapter` (semua rental user terbaru dulu, status teks + titik hijau/abu, search nama kendaraan, state kosong/ga ketemu), `RentalSearch` (murni + test), `RentalRepository.getAllForUser`, `UserRepository.findById`; layout placeholder tab dihapus
- Cek S-07: ktlint ✅, lint No issues ✅, unit test 71/71 ✅, assembleDebug ✅

## Known issues / tech debt
- Rotasi layar pas dialog izin SMS kebuka: user harus klik Log in lagi (user yang udah diverifikasi ga disimpen lintas rotasi)
- SMS gagal "diam-diam" (misal ga ada sinyal) ga kedeteksi; cuma error langsung dari SmsManager yang ditangkep (keputusan S-02 no. 3)
- Rotasi layar pas Register lagi proses: akun tetep kebikin tapi hasilnya ga ditampilin (coroutine ke-cancel). Kalau user klik lagi → "Username already taken". Dipertimbangin ViewModel di Fase 6
- `KarFlexApp` (Application) belum dibikin, nunggu dibutuhin (theme mode / Volley di slice Browse)
- Lint `UnusedResources` di-ignore khusus file token (`app/lint.xml`)
- AGP 9.2.1 dikunci (Quail 1); lint `AndroidGradlePluginVersion` di-ignore
