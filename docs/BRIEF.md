# Project Brief (Fase 0)

> Status: **DISETUJUI** (2026-12-07). Sumber utama: soal `O272-COSC6103-KF01-00` (COSC6103 Mobile Technology Solution).

## Nama project
KarFlex — aplikasi Android rental kendaraan.

## Masalah
KarFlex (perusahaan rental kendaraan) mau jangkau lebih banyak customer lewat aplikasi Android yang bisa di-download, biar customer bisa liat kendaraan, sewa, dan ngatur rental sendiri tanpa datang ke toko.

## Target user
| Persona | Siapa | Kebutuhan utama | Konteks pakai |
|---|---|---|---|
| Customer | Orang yang butuh sewa mobil/kendaraan harian | Liat kendaraan yang tersedia + harga, sewa cepat, atur durasi/batalin, cek lokasi toko | HP Android, portrait, sekali-sekali pas butuh sewa |
| Penilai (asisten lab) | Yang ngecek tugas | Semua kriteria soal kepenuhi dan app bisa di-build + dijalanin | Android Studio + emulator |

## Tujuan
1. Lulus semua kriteria soal per halaman (7 halaman).
2. Kode rapi dan aman sesuai vibe-kit, selama ga bentrok sama soal.
3. Dokumentasi .doc lengkap buat pengumpulan.

## Success metric
- 100% checklist kriteria soal di `docs/PRD.md` tercentang.
- Project bisa di-build bersih (0 error) di Android Studio Quail 1 / API 37 dari zip pengumpulan.
- Ga ada crash di flow utama: register → login → OTP → browse → rent → my rental (update/cancel) → history → location → logout.

## Scope
**Masuk (semua dari soal):**
- Login (username + password, validasi, OTP 4 digit via SMS)
- Register (username unik, password ≥ 6, phone ≥ 10 digit, UserID auto increment)
- OTP page
- Home + bottom navigation: Browse, My Rental, Profile
- Browse: fetch JSON pake Volley → simpan ke SQLite → RecyclerView; card merah kalo kendaraan lagi disewa
- Vehicle Detail + form rent (durasi hari)
- My Rental: list rental aktif user, auto Active → Completed, update durasi, cancel (dialog konfirmasi, hapus fisik)
- Profile: username + phone, tombol ke History, ke Location, Logout
- Rental History: search by nama kendaraan, urut terbaru, status Active hijau / Completed abu
- Location: Toolbar + back, Google Maps, marker "KarFlex" di (-6.201733, 106.781592)
- Dokumentasi .doc

**Masuk (tambahan dari user, di luar soal):**
- **Session persisten**: abis login + OTP sukses, buka app lagi langsung ke Home selama session masih valid. Batas waktu: **idle 3 hari, absolut 7 hari**; jam device mundur = session invalid. Expired → balik ke Login. Logout = hapus session.
- **Dark mode sebagai opsi**: user bisa pilih Light / Dark / ikut sistem, toggle di **Profile**. Prioritas **Should** (dikerjain abis semua kriteria soal beres).

**Ga masuk:**
- Backend/server, payment, admin panel, edit profil, lupa password, notifikasi, multi-bahasa.

## Batasan
- **Deadline:** 23 Desember 2026 (16 hari dari 7 Des)
- **Platform:** Android only
- **Stack wajib:** Kotlin + XML, Android Studio Quail 1 2026.1.1, SDK API 37, SQLite, Volley, Google Maps SDK
- **Budget:** 0 (Maps SDK Android free tier)
- **Tim:** dikerjain solo (kelompok 2 orang)
- **Lain-lain:** dinilai berdasarkan materi praktikum. Software lain di luar yang ditentuin bisa bikin ga dinilai. Repo GitHub public (keputusan user).

## Risiko awal
| Risiko | Dampak | Mitigasi |
|---|---|---|
| SMS OTP susah dites di emulator | Flow login macet | Tes pake 2 emulator (kirim SMS antar emulator) atau HP fisik. Detail di Fase 3 |
| API key Maps bocor (repo public) | Key disalahgunain | Key di `local.properties`, ga pernah di-commit |
| Link JSON gist mati / ga ada internet | Browse kosong | Data disimpen di SQLite abis fetch pertama, ada state error + retry |
| Waktu mepet (9 slice dalam ~9 hari) | Ada halaman ga kelar | Urutan slice ikut dependency, buffer 19–22 Des |
| Library yang ga diajarin di praktikum | Ga dinilai | Tetep di stack soal, tambahan library minimal + dicatat di ADR |

## Asumsi
- "Vehicle rented out" = ada rental berstatus **Active** buat kendaraan itu.
- Status rental disimpen di kolom `Status` (`Active` / `Completed`), diupdate otomatis tiap list rental dibuka.
- Data vehicle cuma di-fetch dari JSON kalo tabel `Vehicle` masih kosong (biar ga dobel).
- Harga = `PricePerDay`, ditampilin format IDR (`Rp 350.000`).
- Session baru dibikin **setelah OTP lolos**, bukan setelah password doang.
- Session ga nambah tabel baru (ERD soal tetep 3 tabel); disimpen di storage private app.
- Tambahan di luar soal ga boleh ngubah/ngilangin behavior yang diminta soal (Login, OTP, Logout tetep jalan persis kayak soal).
- OTP dites pake 2 emulator.

## Pertanyaan yang masih kebuka
- (ga ada, semua udah dijawab 2026-12-07)
