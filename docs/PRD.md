# Product Requirements (Fase 1)

> Status: **DISETUJUI** (2026-12-07). Acceptance criteria (AC) yang ditandain **[S]** = kriteria soal, wajib 100%. **[X]** = tambahan yang disepakatin di BRIEF. **[K]** = dari vibe-kit (kualitas/security), ga boleh bentrok sama [S].

## Ringkasan produk
KarFlex: app Android buat customer liat kendaraan, sewa, ngatur rental aktif, liat riwayat, dan cek lokasi toko. Semua data lokal di SQLite; data kendaraan diambil sekali dari JSON publik.

## Fitur (MoSCoW)
| ID | Fitur | Prioritas | Catatan |
|---|---|---|---|
| F-01 | Register | Must | |
| F-02 | Login | Must | |
| F-03 | OTP via SMS | Must | |
| F-04 | Home + bottom nav (Browse, My Rental, Profile) | Must | |
| F-05 | Browse: fetch JSON → SQLite → list | Must | |
| F-06 | Vehicle Detail + Rent | Must | |
| F-07 | My Rental: list, auto Completed, update, cancel | Must | |
| F-08 | Profile + Logout | Must | |
| F-09 | Rental History + search | Must | |
| F-10 | Location (Google Maps) | Must | |
| F-11 | Session persisten (idle 3 hari, absolut 7 hari) | Should | [X] |
| F-12 | Dark mode toggle (Light/Dark/System) di Profile | Should | [X], dikerjain abis semua Must |
| F-13 | Dokumentasi .doc | Must | Bukan kode, Fase 8 |

---

## User stories + acceptance criteria

### US-01 — Register (F-01)
Sebagai **customer baru**, gw mau **bikin akun**, biar **bisa login dan sewa kendaraan**.

- [ ] **[S]** EditText username, password (input type password), phone number (input type phone)
- [ ] **[S]** Button Register
- [ ] **[S]** Given ada field kosong, When klik Register, Then Toast error, data ga disimpen
- [ ] **[S]** Given username udah dipake, When klik Register, Then Toast "username already taken"
- [ ] **[S]** Given password < 6 karakter, When klik Register, Then Toast error
- [ ] **[S]** Given phone < 10 digit, When klik Register, Then Toast error
- [ ] **[S]** UserID integer auto increment
- [ ] **[S]** Given semua valid, When klik Register, Then user disimpen ke DB dan diarahin ke Login
- [ ] **[S]** TextView "Already has an account? Log in here" → ke Login
- [ ] **[K]** Password disimpen dalam bentuk hash (bukan plaintext)
- [ ] **[K]** Phone cuma boleh angka (opsional `+` di depan), username di-trim

- [ ] **[K]** Username unik **case-insensitive** (`Budi` = `budi`)

Edge case: spasi di awal/akhir; phone isi spasi/strip; teks sangat panjang.

### US-02 — Login (F-02)
Sebagai **customer terdaftar**, gw mau **login**, biar **bisa akses app**.

- [ ] **[S]** EditText username + password (input type password)
- [ ] **[S]** Given username kosong, When klik Login, Then Toast error
- [ ] **[S]** Given password kosong, When klik Login, Then Toast error
- [ ] **[S]** Given username/password ga terdaftar, When klik Login, Then Toast error (**[K]** satu pesan generik: "Invalid username or password")
- [ ] **[S]** Given valid, Then generate OTP 4 digit random, kirim via SMS ke phone user, pindah ke OTP page
- [ ] **[S]** TextView "Don't have an account? Register here!" → ke Register
- [ ] **[K]** OTP pake `SecureRandom`, ga di-log, ga disimpen ke DB
- [ ] **[K]** Izin `SEND_SMS` diminta runtime; kalo ditolak → Toast jelas, tetep di Login

Edge case: SMS gagal kirim; izin ditolak permanen; tekan Login berkali-kali cepet.

### US-03 — OTP (F-03)
Sebagai **customer yang baru login**, gw mau **verifikasi OTP**, biar **akun gw ga bisa dipake orang lain yang cuma tau password**.

- [ ] **[S]** Given OTP kosong, When submit, Then Toast error
- [ ] **[S]** Given OTP ga sama, When submit, Then Toast error
- [ ] **[S]** Given OTP sama, Then ke Home
- [ ] **[X]** Session dibikin di titik ini (bukan di Login)
- [ ] **[K]** EditText OTP input type number, max 4 digit
- [ ] **[K]** Back dari OTP → balik ke Login, OTP lama hangus
- [ ] **[K]** Salah 3x → Toast "Too many attempts, please log in again", OTP hangus, balik ke Login

Edge case: app di-kill pas di OTP page → OTP hangus, harus login ulang.

### US-04 — Home & navigasi (F-04)
- [ ] **[S]** Bottom navigation dengan 3 section: Browse, My Rental, Profile
- [ ] **[K]** Back di Home ga balik ke OTP/Login

### US-05 — Browse (F-05)
Sebagai **customer**, gw mau **liat semua kendaraan**, biar **bisa milih mau sewa apa**.

- [ ] **[S]** Tampilin logo + judul app
- [ ] **[S]** Data diambil dari JSON pake **Volley**, disimpen ke tabel `Vehicle`, list dibaca dari DB
- [ ] **[S]** RecyclerView, tiap item: gambar, model name, brand, transmission, harga (IDR)
- [ ] **[S]** Given kendaraan punya rental Active, Then background card **merah**
- [ ] **[S]** Klik item → Vehicle Detail kendaraan itu
- [ ] **[K]** Fetch cuma kalo tabel `Vehicle` kosong (ga dobel)
- [ ] **[K]** Data JSON divalidasi (field wajib ada, harga ≥ 0); item invalid di-skip
- [ ] **[K]** State: loading, error (ga ada internet + tombol retry), empty

Edge case: internet mati pas pertama buka; gambar gagal load (placeholder); JSON berubah format.

### US-06 — Vehicle Detail + Rent (F-06)
Sebagai **customer**, gw mau **liat detail dan sewa kendaraan**.

- [ ] **[S]** Tampilin gambar, model name, brand, transmission, type, harga, description
- [ ] **[S]** Given kendaraan lagi disewa (rental Active), Then input + tombol rent disembunyiin, tampil notice "rented out"
- [ ] **[S]** EditText durasi (hari), input type number
- [ ] **[S]** Given durasi kosong, When klik Rent, Then Toast error
- [ ] **[S]** Given durasi bukan angka atau ≤ 0, When klik Rent, Then Toast error
- [ ] **[S]** Given valid, Then insert rental: vehicle, user login, durasi, start date = hari ini, status Active
- [ ] **[K]** Abis sukses: Toast sukses + tampilan langsung berubah jadi "rented out" (ga bisa double rent)
- [ ] **[K]** Durasi maksimal **365 hari**, lebih dari itu → Toast error

### US-07 — My Rental (F-07)
Sebagai **customer**, gw mau **ngatur rental gw yang aktif**.

- [ ] **[S]** List rental Active **milik user yang login** aja
- [ ] **[S]** Auto ubah Active → Completed kalo **hari ini > start date + durasi** (contoh: mulai 7 Des, 1 hari → Completed mulai 9 Des)
- [ ] **[S]** RecyclerView, tiap item: gambar, nama, brand, start date, durasi
- [ ] **[S]** Tiap item ada tombol Update dan Cancel
- [ ] **[S]** Update → muncul input durasi; durasi harus angka > 0, gagal → Toast; sukses → update di DB
- [ ] **[K]** Durasi update juga maksimal 365 hari
- [ ] **[S]** Cancel → dialog konfirmasi; konfirmasi → **hapus fisik** dari DB
- [ ] **[K]** Semua query filter `UserID` user login
- [ ] **[K]** State empty: "No active rentals" + arahan ke Browse
- [ ] **[K]** Abis update durasi, cek ulang auto-Completed

Edge case: rental yang durasinya diupdate jadi lebih pendek dan langsung lewat → jadi Completed.

### US-08 — Profile + Logout (F-08)
- [ ] **[S]** Tampilin username + phone user login
- [ ] **[S]** Tombol ke Rental History
- [ ] **[S]** Tombol ke Store Location
- [ ] **[S]** Tombol Logout → keluar, ke Login
- [ ] **[X]** Logout hapus session; back setelah logout ga bisa balik ke Home

### US-09 — Rental History (F-09)
- [ ] **[S]** EditText search, filter list berdasarkan nama kendaraan
- [ ] **[S]** RecyclerView rental user (Active + Completed), urut **terbaru → terlama**
- [ ] **[S]** Item: gambar, nama, brand, durasi, start date, status
- [ ] **[S]** Status "Active" teks **hijau**, "Completed" teks **abu-abu**
- [ ] **[K]** Filter user login aja; search case-insensitive; state empty + "no results"
- [ ] **[K]** Status ga cuma dibedain warna (teksnya tetep ditulis)

Catatan: rental yang di-cancel udah dihapus fisik (soal), jadi ga muncul di history.

### US-10 — Location (F-10)
- [ ] **[S]** Toolbar sebagai header + tombol back
- [ ] **[S]** Google Maps (Play Services Maps SDK)
- [ ] **[S]** Marker di lat **-6.201733**, long **106.781592**, judul **"KarFlex"**
- [ ] **[K]** API key ga di-commit (lihat `docs/rules/android.md` §3)

### US-11 — Session persisten (F-11) [X]
- [ ] Given session valid, When app dibuka, Then langsung ke Home
- [ ] Given ga buka app > 3 hari, Then session mati → Login
- [ ] Given session umur > 7 hari, Then session mati → Login
- [ ] Given jam device dimundurin dari waktu terakhir aktif, Then session mati
- [ ] Given user yang punya session udah ga ada di DB, Then session mati
- [ ] Session ga nyimpen password/OTP

### US-12 — Dark mode (F-12) [X]
- [ ] Pilihan Light / Dark / System di Profile, default System
- [ ] Pilihan diinget abis app ditutup
- [ ] Semua screen kebaca di dua mode (kontras ≥ 4.5:1); merah card rented & hijau/abu status tetep jelas

---

## Non-functional requirements
| Area | Requirement |
|---|---|
| Security | OWASP MASVS (yang relevan buat app lokal): password hash, SQL parameterized, ga ada secret di repo, OTP CSPRNG, data user lain ga keakses, permission minimal |
| Performance | List 4–100 kendaraan scroll mulus; gambar di-cache; DB query ga di main thread kalo berat |
| Accessibility | contentDescription di gambar, touch target ≥ 48dp, kontras ≥ 4.5:1, dukung font scaling |
| Skala | Data kecil (4 kendaraan di JSON, user lokal di device) |
| Availability | Browse tetep jalan offline abis fetch pertama (gambar butuh internet/cache) |
| Bahasa UI | English |
| Privasi | Data yang dikumpulin: username, password (hash), phone (buat OTP). Disimpen lokal aja |
| Kompatibilitas | Target SDK 37; minSdk diputusin di Fase 3 |

## Roles
| Role | Bisa ngapain |
|---|---|
| Guest | Register, Login, OTP |
| User (login) | Semua fitur, cuma data rental miliknya sendiri |
| Admin | — (ga ada) |

## Out of scope
Backend/server, payment, admin, edit profil, lupa password, notifikasi, multi-bahasa, cancel rental yang udah Completed.

## Keputusan Fase 1 (2026-12-07)
- Completed = hari ini **lewat** dari start date + durasi (strict `>`).
- Username unik case-insensitive.
- Durasi rent/update: 1–365 hari.
- Rental yang di-cancel dihapus fisik → ga muncul di History (konsekuensi soal, diterima).

## Pertanyaan yang masih kebuka
- (ga ada)
