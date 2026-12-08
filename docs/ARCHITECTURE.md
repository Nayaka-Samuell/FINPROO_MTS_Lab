# Architecture (Fase 3)

> Status: **DISETUJUI** (2026-12-07). Perubahan besar wajib lewat ADR di `DECISIONS.md`.

## Stack
| Layer | Pilihan | ADR |
|---|---|---|
| Bahasa / UI | Kotlin + XML layout, Material Components (Material 3 theme), ViewBinding | ADR-001 |
| Struktur layar | Activity per halaman, Fragment buat 3 tab Home | ADR-002 |
| Database | SQLite via `SQLiteOpenHelper`, query parameterized | ADR-003 |
| Network | Volley (JSON + `NetworkImageView` buat gambar) | ADR-004 |
| Auth | Lokal: PBKDF2-HMAC-SHA256 (password) + OTP SMS (`SmsManager`) | ADR-005 |
| Session | SharedPreferences private, idle 3 hari / absolut 7 hari | ADR-006 |
| Maps | Google Play Services Maps SDK, key di `local.properties` | ADR-007 |
| Build | Gradle Kotlin DSL + version catalog, minSdk 26, target/compile SDK 37 | ADR-008 |
| Test | JUnit 4 (unit), Robolectric opsional buat DB | ADR-008 |
| Lint/format | ktlint + Android Lint | ADR-008 |
| Backend / hosting / CI / monitoring | — (ga ada, app lokal) | — |

## Diagram sistem
```mermaid
flowchart LR
  subgraph Device[Android device]
    UI[Activities / Fragments] --> Repo[Repositories]
    UI --> Session[SessionManager<br/>SharedPreferences]
    UI --> Otp[OtpService<br/>SecureRandom + SmsManager]
    Repo --> DB[(SQLite<br/>karflex.db)]
    Repo --> Net[VehicleRemoteSource<br/>Volley]
  end
  Net -- HTTPS GET --> Gist[(karflex.json<br/>GitHub Gist)]
  UI -- NetworkImageView HTTPS --> Img[(Image URLs)]
  UI -- Maps SDK --> GMaps[(Google Maps)]
  Otp -- SMS --> Phone[(Phone user)]
```

## Struktur folder
Package: `com.karflex.app`
```
app/src/main/java/com/karflex/app/
  KarFlexApp.kt                 Application: init theme mode, Volley queue
  core/
    session/SessionManager.kt   create / validate / clear session (idle + absolute)
    security/PasswordHasher.kt  PBKDF2 hash + verify (constant-time compare)
    otp/OtpService.kt           generate 4-digit OTP (SecureRandom), send SMS
    validation/Validators.kt    pure functions: username, password, phone, duration
    network/VolleyProvider.kt   single RequestQueue + ImageLoader
    util/Formatters.kt          IDR price, date format
    ui/Toasts.kt                helper Toast
  data/
    db/KarFlexDbHelper.kt       SQLiteOpenHelper: schema + version
    db/DbContract.kt            table + column names
    user/UserRepository.kt
    vehicle/VehicleRepository.kt
    vehicle/VehicleRemoteSource.kt   Volley fetch + JSON parse/validate
    rental/RentalRepository.kt
    model/ (User, Vehicle, Rental, RentalWithVehicle)
  auth/
    AuthenticatedActivity.kt    base class: session guard di onResume + userId dari session
    LaunchActivity.kt           launcher: splash + session check → Home / Login (ADR-010)
    LoginActivity.kt, RegisterActivity.kt, OtpActivity.kt
  home/
    HomeActivity.kt             bottom nav host
    browse/BrowseFragment.kt, VehicleAdapter.kt
    myrental/MyRentalFragment.kt, MyRentalAdapter.kt
    profile/ProfileFragment.kt
  vehicle/
    VehicleDetailActivity.kt
  history/
    RentalHistoryActivity.kt, HistoryAdapter.kt
  location/
    LocationActivity.kt
app/src/main/res/
  layout/  values/ (colors, dimens, themes, strings, type)  values-night/  font/  drawable/
app/src/test/java/com/karflex/app/   unit tests (validators, hasher, session, rental status logic)
```
Aturan dependency: `auth/home/vehicle/history/location` → `data/*` + `core/*`. `core/validation`, `core/security`, logic status rental = Kotlin murni (ga import Android) biar bisa di-unit test.

## Data model
Ikut ERD soal persis (nama tabel + kolom sama).
```mermaid
erDiagram
  Users ||--o{ Rentals : has
  Vehicle ||--o{ Rentals : rented_in
  Users { int UserID PK; varchar Username UK; varchar Password; varchar PhoneNumber }
  Vehicle { int VehicleID PK; varchar ModelName; varchar Type; varchar Brand; int PricePerDay; varchar Transmission; varchar Image; varchar Description }
  Rentals { int RentalID PK; int VehicleID FK; int UserID FK; int Duration; varchar StartDate; varchar Status }
```

```sql
CREATE TABLE Users (
  UserID INTEGER PRIMARY KEY AUTOINCREMENT,
  Username VARCHAR(255) NOT NULL UNIQUE COLLATE NOCASE,
  Password VARCHAR(255) NOT NULL,          -- "pbkdf2$<iter>$<saltB64>$<hashB64>"
  PhoneNumber VARCHAR(255) NOT NULL
);
CREATE TABLE Vehicle (
  VehicleID INTEGER PRIMARY KEY,           -- id dari JSON
  ModelName VARCHAR(255) NOT NULL, Type VARCHAR(255) NOT NULL, Brand VARCHAR(255) NOT NULL,
  PricePerDay INTEGER NOT NULL CHECK (PricePerDay >= 0),
  Transmission VARCHAR(255) NOT NULL, Image VARCHAR(255) NOT NULL, Description VARCHAR(255) NOT NULL
);
CREATE TABLE Rentals (
  RentalID INTEGER PRIMARY KEY AUTOINCREMENT,
  VehicleID INTEGER NOT NULL REFERENCES Vehicle(VehicleID),
  UserID INTEGER NOT NULL REFERENCES Users(UserID),
  Duration INTEGER NOT NULL CHECK (Duration BETWEEN 1 AND 365),
  StartDate VARCHAR(255) NOT NULL,         -- ISO "yyyy-MM-dd"
  Status VARCHAR(255) NOT NULL CHECK (Status IN ('Active','Completed'))
);
CREATE INDEX idx_rentals_user ON Rentals(UserID);
CREATE INDEX idx_rentals_vehicle_status ON Rentals(VehicleID, Status);
```
- `PRAGMA foreign_keys = ON` di `onConfigure`.
- `Description` dari JSON bisa > 255 char di masa depan → SQLite ga enforce panjang VARCHAR; tetep disimpen utuh.

| Entity | Field penting | Data sensitif? |
|---|---|---|
| Users | Username, Password (hash), PhoneNumber | Ya: password hash, nomor HP |
| Vehicle | semua | Ga (data publik) |
| Rentals | UserID, Duration, StartDate, Status | Rendah (riwayat sewa user) |

## Logic inti
- **Rented out:** `EXISTS (SELECT 1 FROM Rentals WHERE VehicleID = ? AND Status = 'Active')`.
- **Auto Completed:** dijalanin sebelum baca list (Browse, My Rental, History, Detail):
  rental Active dengan `today > StartDate + Duration hari` → `Completed`. Dihitung di Kotlin (`LocalDate`), fungsi murni `isCompleted(startDate, duration, today)`; di-update pake `UPDATE ... WHERE RentalID = ?`.
- **Rent:** cek ulang rented out di transaksi yang sama sebelum insert (cegah double rent).
- **Seed vehicle:** kalo `Vehicle` kosong → Volley GET JSON → validasi tiap item → insert dalam satu transaksi. Gagal → state error + Retry.
- **Semua query rental pake `UserID` dari session**, bukan dari Intent extra.

## API contract (eksternal, read-only)
| Method | URL | Auth | Response |
|---|---|---|---|
| GET | `https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/08489b2ff76e1356a6df38d09948716628024195/karflex.json` | publik | Array `{id:int, model_name, type, brand, price_per_day:int, transmission, image_url, description}` |

Mapping: `id→VehicleID, model_name→ModelName, type→Type, brand→Brand, price_per_day→PricePerDay, transmission→Transmission, image_url→Image, description→Description`.
Validasi: `id > 0`, string wajib non-blank, `price_per_day >= 0`, `image_url` diawali `https://`. Item invalid di-skip.

## Auth
- **Register:** validasi → `PasswordHasher.hash()` (PBKDF2-HMAC-SHA256, salt 16 byte `SecureRandom`, 120.000 iterasi, output 32 byte) → insert.
- **Login:** cari user by username (NOCASE) → `PasswordHasher.verify()` (constant-time) → gagal: satu pesan generik. Sukses: `OtpService` bikin OTP 4 digit, kirim SMS ke PhoneNumber user, OTP + userId dioper ke `OtpActivity` lewat memori (bukan disimpen).
- **OTP:** cocok → `SessionManager.create(userId)` → Home (clear task). Salah 3x → OTP hangus, balik ke Login. Back → Login, OTP hangus.
- **Session:** SharedPreferences `karflex_session` (MODE_PRIVATE): `userId`, `createdAt`, `lastActiveAt` (epoch ms). Valid kalo: user masih ada, `now - createdAt ≤ 7 hari`, `now - lastActiveAt ≤ 3 hari`, `now ≥ lastActiveAt` (jam ga mundur). Tiap app ke foreground → validasi, terus update `lastActiveAt`. Invalid → clear + Login.
- **Logout:** `SessionManager.clear()` → Login dengan `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`.
- **Guard:** semua Activity setelah login extend `AuthenticatedActivity` (cek session di `onResume`; invalid → Login).
- MFA: OTP SMS (dari soal).

## Role & permission matrix
| Resource / aksi | Guest | User |
|---|---|---|
| Register, Login, OTP | ✓ | — |
| Lihat vehicle (Browse, Detail) | ✗ | ✓ |
| Rent vehicle | ✗ | ✓ |
| Lihat / update / cancel rental | ✗ | ✓ milik sendiri aja |
| Rental history | ✗ | ✓ milik sendiri aja |
| Profile, Location, Logout | ✗ | ✓ |

## Manifest
- `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, semua Activity `exported="false"` kecuali launcher (`LaunchActivity`).

## Permissions (manifest)
| Permission | Kenapa |
|---|---|
| `INTERNET` | Volley + gambar + Maps |
| `SEND_SMS` | OTP (soal). Runtime request pas klik Login |
| `ACCESS_NETWORK_STATE` | Opsional, cek offline buat pesan error yang jelas |
Ga minta lokasi user (soal cuma minta marker toko).

## Config / secrets
| Nama | Wajib | Lokasi | Keterangan |
|---|---|---|---|
| `MAPS_API_KEY` | ya | `local.properties` (ga di-commit) | Disuntik ke manifest lewat `manifestPlaceholders`. Build gagal dengan pesan jelas kalo kosong |

`local.properties.example` di-commit (isi dummy) sebagai pengganti `.env.example`.

## Deliverable (pengganti Deployment)
- Zip folder project bersih (tanpa `build/`, `.gradle/`, `.idea/`) + `local.properties` berisi `MAPS_API_KEY` (cuma di zip, bukan di repo).
- Dokumen .doc: screenshot semua halaman, cara pakai, link referensi aset (font, JSON, gambar kendaraan dari JSON, ikon).
- Rollback: tag git tiap milestone; zip dibikin dari tag final.
