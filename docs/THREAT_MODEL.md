# Threat Model (Fase 3)

> STRIDE, versi app lokal (ga ada server). Update tiap ada fitur yang nambah entry point atau data sensitif baru.

## Aset yang dilindungi
| Aset | Kenapa penting | Dampak kalo bocor/rusak |
|---|---|---|
| Akun user (username + password) | Akses ke app | Orang lain sewa/cancel atas nama user |
| Password | Sering dipake ulang di tempat lain | Akun user di app lain kebobol |
| Nomor HP | Data pribadi + tujuan OTP | Privasi, spam |
| OTP | Faktor kedua login | Bypass verifikasi |
| Data rental | Riwayat user | Privasi, data dirusak |
| API key Maps | Kuota Google Cloud user | Tagihan / kuota habis |

## Aktor
- User biasa
- Orang lain yang megang HP user (HP dipinjem/hilang)
- Attacker tanpa akun di device yang sama (app lain)
- Pihak ketiga: Gist JSON (bisa berubah/dimodif), server gambar
- Orang yang liat repo public

## Entry point
| Entry point | Auth? | Input |
|---|---|---|
| Register form | ga | username, password, phone |
| Login form | ga | username, password |
| OTP form | sebagian (abis password) | kode 4 digit |
| Rent form / update durasi | ya (session) | durasi |
| Search history | ya | teks |
| JSON Gist (Volley) | — | data vehicle pihak ketiga |
| Image URL | — | gambar pihak ketiga |
| Intent ke Activity | — | extra (vehicleId) |
| SharedPreferences session | — | userId, timestamp |
| Repo GitHub public | — | kode + config |

## Ancaman (STRIDE)
| ID | Entry point | Kategori | Ancaman | Mitigasi | Status |
|---|---|---|---|---|---|
| T-01 | Login | Spoofing | Tebak password berkali-kali | Hash PBKDF2 (mahal), OTP SMS sebagai faktor kedua, pesan error generik | Rencana |
| T-02 | OTP | Spoofing | Brute force 4 digit (10.000 kemungkinan) | Maks **3x salah** → OTP hangus, balik ke Login | Rencana |
| T-03 | Register/Login | Info disclosure | Enumerasi username dari pesan error login | Login: satu pesan generik. Register: "username taken" tetep (wajib soal) — risiko diterima | Rencana |
| T-04 | DB | Info disclosure | Password kebaca kalo DB ke-dump (root/backup) | PBKDF2 + salt; `android:allowBackup="false"` | Rencana |
| T-05 | Semua query | Tampering | SQL injection lewat input | `?` binding / `ContentValues` doang, ga ada string concat | Rencana |
| T-06 | Intent extra | Elevation / IDOR | Activity dipanggil dengan id rental user lain | Activity `exported=false` (kecuali launcher); query rental selalu `AND UserID = session.userId` | Rencana |
| T-07 | Session prefs | Spoofing | Ubah `userId` di prefs (butuh root) | Prefs private; user di-cek masih ada; risiko root diterima | Diterima |
| T-08 | Session | Spoofing | HP dipinjem/hilang, session masih hidup | Idle 3 hari, absolut 7 hari, Logout hapus session | Rencana |
| T-09 | Session | Tampering | Mundurin jam device biar session awet | `now < lastActiveAt` → invalid | Rencana |
| T-10 | JSON Gist | Tampering | JSON dimodif / field aneh / harga negatif | Validasi schema per item, skip yang invalid, CHECK constraint DB | Rencana |
| T-11 | Network | Tampering | MITM | HTTPS only, `usesCleartextTraffic=false` | Rencana |
| T-12 | Log | Info disclosure | OTP/password/phone ke Logcat | Ga ada `Log` data sensitif; review tiap slice | Rencana |
| T-13 | Repo public | Info disclosure | API key Maps ke-commit | `local.properties` di-ignore, gitleaks sebelum push, key dibatesin ke Maps SDK Android | Rencana |
| T-14 | Rent | Tampering | Double rent kendaraan yang sama (klik cepet) | Cek rented-out + insert dalam satu transaksi; tombol disabled pas proses | Rencana |
| T-15 | SMS | Info disclosure | SMS OTP kebaca app lain / notifikasi lock screen | Di luar kontrol app (sifat SMS); risiko diterima, sesuai soal | Diterima |
| T-16 | Durasi | DoS / Tampering | Angka raksasa bikin overflow tanggal | Durasi 1–365 + CHECK constraint | Rencana |

Kategori: **S**poofing, **T**ampering, **R**epudiation, **I**nformation disclosure, **D**enial of service, **E**levation of privilege.

## Sisa risiko yang diterima
- Device yang di-root bisa baca/ubah DB dan prefs (app lokal tanpa server, ga bisa dicegah penuh).
- OTP lewat SMS lebih lemah dari TOTP (wajib dari soal).
- Pesan "username already taken" di Register bocorin username terdaftar (wajib dari soal).
- Repo public: kode bisa dibaca siapa aja (keputusan user).
