# Design (Fase 2)

> Status: **DISETUJUI** (2026-12-07). Semua kode UI wajib ngikutin file ini. Ubah nilai = update file ini dulu.

## Arah visual
- **3 kata kunci vibe:** trustworthy, clean, quick
- **Arah yang dipilih:** **B — "Clean Journey"** (dari opsi A Garage / B Clean Journey / C Editorial Mono)
- **Referensi prinsip** (bukan copy tampilan): app travel/booking — foto barang jadi fokus, harga gampang dibaca, satu aksi utama per layar
- **Ciri khas biar ga generik:**
  - Harga selalu pake gaya yang sama: angka tebal + "/day" kecil di sebelahnya
  - Chip kecil buat info kendaraan (transmission, type) pake background `primary-container`
  - Card datar dengan border tipis, bukan shadow tebel
- **Dihindari:** gradient ungu-biru, glassmorphism, shadow tebel, emoji sebagai ikon, hero "Welcome to KarFlex" + 3 card identik

## User flow
```mermaid
flowchart TD
  Start([App dibuka]) --> S{Session valid?}
  S -- ya --> Home
  S -- ga --> Login
  Login -- "Register here!" --> Register
  Register -- sukses / "Log in here" --> Login
  Login -- valid, SMS terkirim --> OTP
  OTP -- cocok --> Home
  OTP -- back --> Login
  subgraph Home [Home - bottom nav]
    Browse
    MyRental[My Rental]
    Profile
  end
  Browse -- klik item --> Detail[Vehicle Detail]
  Detail -- rent sukses --> Detail
  Profile --> History[Rental History]
  Profile --> Location
  Profile -- Logout --> Login
```

Aturan back stack: Login/Register/OTP dihapus dari back stack begitu masuk Home. Logout bersihin back stack → Login.

## Daftar screen
| Screen | Tujuan | Primary action | State khusus |
|---|---|---|---|
| Login | Masuk akun | Log in | sending SMS (tombol loading), izin SMS ditolak |
| Register | Bikin akun | Create account | saving |
| OTP | Verifikasi kode | Verify | kode salah |
| Home › Browse | Liat semua kendaraan | Tap kendaraan | loading (skeleton card), error offline + Retry, empty, card rented (merah) |
| Home › My Rental | Atur rental aktif | Update / Cancel | empty ("No active rentals" + tombol Browse vehicles), dialog update, dialog konfirmasi cancel |
| Home › Profile | Info akun + navigasi | Rental history / Store location | — |
| Vehicle Detail | Detail + sewa | Rent now | rented out (form diganti notice), saving |
| Rental History | Riwayat rental | Search | empty ("No rentals yet"), no results ("No rentals match '…'") |
| Location | Lokasi toko | — | map loading, Play Services ga ada |

### Layout per screen (ringkas)
- **Login / Register / OTP:** logo wordmark di atas, judul (`text-2xl`), subjudul 1 baris, field, tombol primary full width, link teks di bawah. Konten mulai dari ~1/4 tinggi layar, bukan pas di tengah.
- **Browse:** top bar berisi logo + judul "KarFlex", subjudul "Find your ride". List 1 kolom. Card: foto 16:9 di atas, di bawahnya model name (`text-lg` bold), brand (`text-sm` secondary), chip transmission, harga di kanan bawah.
- **Card rented:** background `rented` (merah solid) + semua teks `on-rented` (putih) + label "Rented out" pake ikon. Ga cuma warna.
- **Vehicle Detail:** foto full width 16:9, toolbar back, nama + brand, chip type + transmission, harga, deskripsi, lalu form durasi + tombol "Rent now" nempel di bawah (sticky). Rented out: blok notice ganti form.
- **My Rental:** card horizontal: thumbnail kiri 96dp, kanan nama/brand/start date/durasi, baris tombol "Update duration" (secondary) + "Cancel" (destructive ghost).
- **Profile:** header avatar inisial + username + phone, lalu list item: Rental history, Store location, Theme (Light/Dark/System), terakhir Log out (destructive).
- **Rental History:** toolbar back, search field di atas, list card mirip My Rental + label status (teks + titik warna).
- **Location:** Toolbar "Store location" + back, map full sisa layar.

## Design tokens
Diimplementasi di `res/values/colors.xml` + `res/values-night/colors.xml`, `themes.xml` (Material 3), `dimens.xml`, `styles` text appearance. **Ga boleh hardcode** hex/dp/sp di layout.

### Warna (kontras udah dicek WCAG)
| Token | Light | Dark | Dipake buat | Kontras |
|---|---|---|---|---|
| `primary` | `#0E5E63` | `#6CCBD0` | tombol utama, link, ikon aktif nav | 7.5 / 8.7 |
| `on-primary` | `#FFFFFF` | `#00292C` | teks di atas primary | 7.5 / 8.2 |
| `primary-container` | `#E3F1F2` | `#1F3A3C` | chip, highlight | teks 13.7 |
| `background` | `#FAF8F3` | `#0F1516` | latar layar | |
| `surface` | `#FFFFFF` | `#182022` | card, sheet, field | |
| `text-primary` | `#1A2426` | `#E6EDED` | teks utama | 14.9 / 15.5 |
| `text-secondary` | `#56676A` | `#A3B2B4` | teks pendukung | 5.9 / 7.6 |
| `outline` | `#7A8584` | `#6F8486` | border field input (komponen UI) | 3.8 / 4.2 |
| `divider` | `#E5E1D8` | `#2A3537` | border card, garis pemisah (dekoratif) | — |
| `rented` | `#B3261E` | `#9F2A22` | **background card kendaraan disewa** [S] | — |
| `on-rented` | `#FFFFFF` | `#FFFFFF` | teks di card rented | 6.5 / 7.4 |
| `status-active` | `#1B7A3A` | `#74D394` | teks status **Active** [S] | 5.4 / 9.1 |
| `status-completed` | `#6B7280` | `#9CA3AF` | teks status **Completed** [S] | 4.8 / 6.5 |
| `error` | `#B3261E` | `#F2B8B5` | tombol destructive, teks error | |
| `on-error` | `#FFFFFF` | `#601410` | teks di atas `error` (dibutuhin Material 3) | 6.5 / 7.7 |
| `on-primary-container` | `#1A2426` | `#E6EDED` | teks di atas chip/`primary-container` | 13.7 / 10.2 |

### Tipografi
- **Font:** Plus Jakarta Sans (OFL), bundel di `res/font/` (Regular 400, Medium 500, SemiBold 600, Bold 700). Sumber: Google Fonts — link masuk dokumentasi.
- Skala rasio ~1.2, satuan **sp** (dukung font scaling).

| Token | Size | Line height | Weight | Dipake |
|---|---|---|---|---|
| `text-xs` | 12sp | 16sp | 500 | chip, label status |
| `text-sm` | 14sp | 20sp | 400 | teks pendukung, brand |
| `text-base` | 16sp | 24sp | 400 | body, input |
| `text-lg` | 18sp | 26sp | 600 | nama kendaraan di card |
| `text-xl` | 22sp | 28sp | 700 | judul section, harga |
| `text-2xl` | 28sp | 34sp | 700 | judul screen auth |

### Spacing (dp)
`space-1`=4, `space-2`=8, `space-3`=12, `space-4`=16, `space-6`=24, `space-8`=32, `space-12`=48, `space-16`=64. Padding layar horizontal = 16dp (`space-4`).

### Radius
| Token | Nilai | Dipake |
|---|---|---|
| `radius-sm` | 8dp | chip, field |
| `radius-md` | 12dp | tombol |
| `radius-lg` | 16dp | card, dialog, gambar di card |
| `radius-full` | 999dp | avatar, titik status |

### Elevation
- Card: elevation 0 + stroke 1dp `divider`. Bottom nav: elevation 3dp. Tombol sticky di Detail: elevation 3dp. Ga ada shadow lain.

### Motion
| Token | Durasi | Easing | Dipake |
|---|---|---|---|
| `motion-fast` | 150ms | ease-out (`decelerate`) | press state, ganti status |
| `motion-base` | 220ms | ease-out | pindah screen, dialog muncul |
| `motion-pulse` | 900ms | linear, bolak-balik | skeleton loading (mati kalau animasi sistem dimatiin) |
- Pake transisi default Navigation/Activity. Hormati setting "Remove animations" sistem.

## Komponen inti
| Komponen | Varian | State |
|---|---|---|
| Button | primary (filled), secondary (outlined), destructive (filled `error` / text `error`) | default, pressed, focused, disabled, loading (teks diganti progress kecil, ga bisa diklik dobel) |
| TextField | outlined + label + leading icon opsional | default, focused (`primary`), error (Toast tetep [S]; field ditandain `error`), disabled |
| VehicleCard | normal, rented | pressed (ripple), image loading (placeholder `primary-container`), image error (ikon mobil/motor) |
| RentalCard | my-rental (dengan aksi), history (dengan status) | — |
| Chip | info | — |
| StatusLabel | active (titik + teks hijau), completed (titik + teks abu) | — |
| EmptyState | ikon + judul + 1 kalimat + tombol opsional | — |
| Skeleton | card placeholder abu bergerak pelan | — |
| Dialog | konfirmasi (destructive), input durasi | — |

Touch target minimal **48dp**. Semua gambar punya `contentDescription` (nama kendaraan); ikon dekoratif `null`.

## Icon set
**Material Symbols Rounded** (Vector Asset di Android Studio), ukuran 24dp, satu gaya. Contoh: `directions_car`, `two_wheeler`, `event`, `schedule`, `search`, `history`, `location_on`, `logout`, `dark_mode`.

## Logo
Wordmark "KarFlex" vector drawable buatan sendiri: huruf **K** di dalam kotak rounded `primary`, sisanya teks Plus Jakarta Sans Bold. Ga butuh lisensi aset luar.

## Bahasa dan tone copy UI
- **English**, singkat, ramah, ga kaku. Tombol pake kata kerja spesifik.
- Contoh: "Log in", "Create account", "Verify", "Rent now", "Update duration", "Cancel rental", "Yes, cancel it" / "Keep rental".
- Teks wajib dari soal dipake persis: "Don't have an account? Register here!", "Already has an account? Log in here".
- Pesan error: apa yang salah + cara benerin. Contoh: "Password must be at least 6 characters", "Phone number must be at least 10 digits", "Invalid username or password", "Duration must be a number greater than 0".
- Harga: `Rp 350.000` + "/day".
- Tanggal: `7 Dec 2026`.

## Dark mode
**Ya, opsional** (Should). Pilihan Light / Dark / System di Profile, default System. Semua token warna di atas udah punya pasangan dark.
