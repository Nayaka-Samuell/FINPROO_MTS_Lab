# Android Rules (khusus project KarFlex)

Project ini tugas kuliah COSC6103 (case `O272-COSC6103-KF01-00`), dinilai pake soal.
**Prioritas: kriteria soal > file ini > docs/rules/* lainnya.** Tiap kali soal ngalahin aturan kit, catat di `docs/DECISIONS.md`.

---

## 1. Stack wajib (dari soal, ga bisa diganti)
- Kotlin + XML layout (bukan Compose), Android Studio Quail 1 2026.1.1, SDK API 37
- Database: **SQLite** (`SQLiteOpenHelper`), skema ikut ERD: `Users`, `Vehicle`, `Rentals`
- Network: **Volley** buat fetch JSON vehicle
- Maps: Google Play Services Maps SDK
- Yang dikumpul: folder project Android lengkap + dokumen .doc (semua halaman, link referensi aset, cara pakai)

## 2. Override aturan kit
| Aturan kit | Diganti jadi | Alasan |
|---|---|---|
| ui.md §7 error inline di bawah field | **Toast** buat semua error validasi | Soal wajibin Toast |
| security.md §2 password min 8 | **Min 6 karakter** | Soal. Password tetep di-hash sebelum disimpen |
| security.md §2 pesan login generik | Field kosong dibedain; username/password ga cocok = satu pesan generik | Soal minta error "sesuai kegagalan", generik tetep valid |
| security.md §13 soft delete | Cancel rental = **hapus fisik** | Soal |
| security.md §3–8, §16 (server, cookie, header, CORS, rate limit, ZAP) | Ga berlaku, ga ada backend | Semua lokal di device |
| security.md §4 authz di server | Semua query rental **wajib filter `userId`** user yang login | Pengganti ownership check |
| code-quality.md §8 tooling | ktlint (format/lint) + Android Lint | Stack Kotlin |
| testing.md §5 tools | JUnit (unit, logic validasi + DB pake Robolectric kalo perlu) + Espresso (flow kritis, opsional) | Stack Kotlin |
| release.md §1–5 staging/prod/CI | "Rilis" = zip project + dokumen .doc | Tugas kuliah |
| AGENTS.md §5 step 6 Commit | Agent **ga boleh** `git add` / `commit` / `push`. Agent cuma kasih usulan commit message (conventional) + daftar file, user yang commit + push manual. Git read-only (status, diff, log) boleh | Keputusan user |
| ui.md §8 cek 360/768/1280px | Cek di HP kecil (≈360dp) + HP standar, portrait | Android native |

## 3. Security yang tetep wajib
- Repo **public** → API key Maps cuma di `local.properties` (di-ignore), dibaca lewat `BuildConfig`/manifest placeholder. Key cuma dimasukin pas bikin zip pengumpulan.
- OTP: 4 digit pake `SecureRandom`, ga pernah di-log, disimpen di memori aja (bukan SQLite / SharedPreferences plaintext).
- Semua SQL pake parameter binding (`?` + `selectionArgs`) atau `ContentValues`. Ga ada string concat.
- Permission minimal: `INTERNET`, `SEND_SMS` (runtime request), ga lebih kecuali perlu.
- Ga ada `Log.d` sisa debug, ga ada data user di log.
- Data dari JSON (pihak ketiga) divalidasi sebelum masuk DB (field wajib ada, harga angka ≥ 0).

## 4. Struktur default (difinalisasi di Fase 3)
Feature-based di `com.<pkg>.karflex`: `auth/`, `vehicle/`, `rental/`, `profile/`, `location/`, `data/` (DB helper, DAO/repository), `core/` (session, util, validator).

## 5. Kriteria soal = acceptance criteria
Tiap kriteria di soal jadi checklist di `docs/PRD.md`. Slice ga dianggep Done sebelum semua kriteria soal buat halaman itu dicentang.
