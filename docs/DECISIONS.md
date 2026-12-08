# Decision Log (ADR)

Catat tiap keputusan yang ngaruh ke arah project: stack, library besar, pola arsitektur, trade-off security.
ADR ga diedit kalo udah diterima. Mau ganti keputusan = bikin ADR baru yang "Menggantikan ADR-XXX".

---

## ADR-000 — Soal ngalahin aturan vibe-kit
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Konteks:** Project dinilai pake soal `O272-COSC6103-KF01-00`; beberapa aturan kit (web/Flutter, ada server) bentrok.
- **Keputusan:** Prioritas: kriteria soal > `docs/rules/android.md` > rules lain. Daftar override di `android.md` §2 (Toast, password min 6, hapus fisik, ga ada server, manual git, dll).
- **Konsekuensi:** Sebagian kontrol security kit (server authz, rate limit, header) ga berlaku; diganti filter `UserID` + kontrol lokal.

## ADR-001 — Kotlin + XML + Material Components
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Konteks:** Soal wajibin Kotlin, XML, Android Studio Quail 1, API 37.
- **Opsi:** 1. XML + Material Components (sesuai soal) 2. Jetpack Compose (ga sesuai "XML" di soal)
- **Keputusan:** XML + Material Components (theme Material 3) + ViewBinding.
- **Alasan:** Wajib dari soal; ViewBinding ngurangin `findViewById` + null risk.
- **Konsekuensi:** Token desain diimplementasi di `res/values*`.

## ADR-002 — Activity per halaman + Fragment buat tab Home
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Opsi:** 1. Activity per halaman + Fragment tab (+ pola praktikum, − back stack manual) 2. Single Activity + Navigation Component (+ modern, − library tambahan, kemungkinan ga diajarin) 3. Semua Activity (− bottom nav kedip)
- **Keputusan:** Opsi 1.
- **Alasan:** Paling deket materi praktikum, minim dependency.
- **Konsekuensi:** Back stack diatur pake intent flags; guard session di tiap Activity post-login.

## ADR-003 — SQLiteOpenHelper manual
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Opsi:** 1. SQLiteOpenHelper (+ persis "SQLite" di soal, − verbose) 2. Room (+ ringkas, − risiko dianggap software beda)
- **Keputusan:** Opsi 1, query wajib pake `?` binding / `ContentValues`.
- **Konsekuensi:** Repository ditulis manual; skema di `DbContract`.

## ADR-004 — Volley buat JSON + gambar
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Opsi:** 1. Volley `NetworkImageView`/`ImageLoader` (+ 0 dependency baru) 2. Glide (+ fitur lengkap, − library tambahan) 3. Coil (− library, lebih cocok Compose)
- **Keputusan:** Opsi 1. Satu `RequestQueue` + `ImageLoader` (LruCache memori; HTTP disk cache bawaan Volley).
- **Konsekuensi:** Placeholder/error image di-handle manual.

## ADR-005 — Hash password PBKDF2-HMAC-SHA256
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Opsi:** 1. PBKDF2 bawaan `javax.crypto` (+ standar, 0 dependency, − lebih lemah dari argon2) 2. argon2id (+ terkuat, − library native) 3. Plaintext (− melanggar kit)
- **Keputusan:** Opsi 1. Salt 16 byte `SecureRandom`, 120.000 iterasi, 32 byte, format `pbkdf2$iter$salt$hash` di kolom `Password`, verify constant-time (`MessageDigest.isEqual`).
- **Konsekuensi:** Kolom ERD ga berubah. Login sedikit lebih lambat (~ratusan ms) → hashing jalan di background thread.

## ADR-006 — Session persisten di SharedPreferences
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Konteks:** User mau ga login ulang tiap buka app, tapi dibatesin.
- **Opsi:** 1. SharedPreferences private, isi `userId` + timestamp (+ simpel, ERD tetep) 2. Tabel Sessions baru (− ngubah ERD soal) 3. EncryptedSharedPreferences (− library `security-crypto` yang (setahu gw) udah deprecated; dicek ulang kalo mau dipake)
- **Keputusan:** Opsi 1. Idle 3 hari, absolut 7 hari, jam mundur = invalid, dibikin cuma setelah OTP lolos.
- **Konsekuensi:** Ga ada secret di session; risiko sisa: device yang di-root bisa baca/ubah prefs (diterima, lihat threat model).

## ADR-007 — API key Maps di local.properties
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Konteks:** Repo public; penilai harus bisa jalanin Maps.
- **Opsi:** 1. `local.properties` + `manifestPlaceholders`, key dibatesin API "Maps SDK for Android" aja, ga dikunci SHA-1 (+ aman di repo, jalan di laptop penilai) 2. Key dikunci package + SHA-1 (− map blank di laptop penilai) 3. Commit key (− bocor di repo public)
- **Keputusan:** Opsi 1. Key cuma ikut di zip pengumpulan.
- **Konsekuensi:** User harus bikin project Google Cloud + billing account. Key dihapus/di-rotate abis nilai keluar.

## ADR-008 — Build & tooling
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Keputusan:** Gradle Kotlin DSL + version catalog, minSdk 26 (PBKDF2WithHmacSHA256 + `java.time`), compile/target SDK 37, ViewBinding, ktlint + Android Lint, JUnit 4 (+ Robolectric opsional). Versi library dicek terbaru stabil pas Fase 4.
- **Konsekuensi:** Device < Android 8.0 ga didukung (porsi sangat kecil).

## ADR-009 — Project dibikin lewat wizard Android Studio
- **Tanggal:** 2026-12-07
- **Status:** Diterima
- **Konteks:** Soal wajib Android Studio Quail 1 + API 37; "software beda" bisa ga dinilai.
- **Opsi:** 1. Wizard "Empty Views Activity" (+ versi Gradle/AGP/Kotlin pasti cocok sama Quail, wrapper jar ada; − ada file template yang dibuang) 2. Gradle ditulis manual (+ rapi dari awal; − versi AGP/Gradle ditebak, wrapper jar binary ga bisa ditulis)
- **Keputusan:** Opsi 1. Package `com.karflex.app`, minSdk 26, Kotlin DSL. Isi wizard dipindah ke root repo.
- **Konsekuensi:** Versi build tools ngikut Android Studio user; library tambahan (Volley, Maps) dicek versi stabil terbaru.

## ADR-010 — Splash screen pake core-splashscreen
- **Tanggal:** 2026-12-08
- **Status:** Diterima
- **Konteks:** User mau ada splash pas app dibuka. App butuh titik masuk yang ngecek session (US-11) sebelum milih Home atau Login.
- **Opsi:** 1. `androidx.core:core-splashscreen` + `LaunchActivity` tanpa layout (+ resmi AndroidX, tampilan sama dari API 26 sampai 37, nempel ke API splash Android 12+; − 1 library) 2. Activity splash bikinan sendiri pake layout + timer (− dilarang guideline Android 12+, bikin user nunggu, dobel splash di Android 12+) 3. Tanpa splash, routing tanpa tampilan (+ 0 library; − ga sesuai keinginan user)
- **Keputusan:** Opsi 1, versi 1.2.0. Splash cuma nongol selama ngecek session, ga ditahan timer. Ikon = logo mark, background token `background` (ikut dark mode).
- **Konsekuensi:** `LaunchActivity` jadi launcher; Login `exported=false`. Lint `CustomSplashScreen` di-suppress di class itu (heuristik nama, bukan splash bikinan sendiri).
