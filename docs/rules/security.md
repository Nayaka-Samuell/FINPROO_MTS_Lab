# Security Rules

Target standar: **OWASP ASVS Level 2** buat web/API, **OWASP MASVS** buat mobile, **OWASP Top 10:2025** sebagai peta risiko.
Prinsip: secure by default, deny by default, least privilege, validasi di boundary, fail closed (error = tolak, bukan loloskan).

Kode keamanan ga boleh "nanti aja". Tiap slice yang nyentuh auth, data, atau API wajib lewat checklist di bagian akhir file ini.

---

## 1. Secrets dan config
- Semua secret lewat env var. `.env*` masuk `.gitignore`, yang di-commit cuma `.env.example` (isi dummy).
- Env divalidasi pas startup (Zod / `@nestjs/config` + schema / `pydantic-settings`). Env kurang = app gagal start, bukan jalan pake default.
- Secret beda tiap environment (dev, staging, prod). Secret prod ga pernah ada di laptop kalo bisa.
- Secret scanning: `gitleaks` di pre-commit dan CI.
- Secret yang pernah ke-commit = anggap bocor → rotate, jangan cuma dihapus dari history.
- Frontend dan mobile ga boleh nyimpen secret apa pun. Semua yang ada di bundle web/APK/IPA itu publik. Env yang diawali `NEXT_PUBLIC_` = publik.

## 2. Authentication
- Pake provider/library teruji (Better Auth, Auth.js, Supabase Auth, Firebase Auth, Clerk, Passport + strategi standar). Pilihan dicatat di ADR.
- Password: hash pake **argon2id** (atau bcrypt cost ≥ 12 kalo terpaksa). Minimal 8 karakter, cek ke daftar password bocor kalo memungkinkan, jangan batasin karakter spesial.
- Pesan error login generik: "Email atau password salah". Jangan bocorin email terdaftar atau ngga (berlaku juga di register dan reset password).
- Reset password: token random, sekali pakai, expire ≤ 30 menit, disimpen dalam bentuk hash.
- Dukung MFA (TOTP) kalo app nyimpen data sensitif atau punya role admin.
- Re-auth buat aksi sensitif (ganti email, ganti password, hapus akun).

## 3. Session dan token
- Web: session di cookie `HttpOnly`, `Secure`, `SameSite=Lax` (atau `Strict`), path dan expiry jelas. **Jangan simpen token di `localStorage`.**
- JWT: expiry pendek (access ≤ 15 menit), refresh token rotation + deteksi reuse, algoritma dikunci (tolak `none`), verifikasi `iss`/`aud`/`exp`.
- Logout = invalidasi session/refresh token di server.
- Session ID diganti abis login (cegah session fixation).

## 4. Authorization (A01 — risiko nomor 1)
- **Default semua endpoint butuh auth.** Endpoint publik harus ditandain eksplisit (contoh NestJS: global guard + decorator `@Public()`).
- Cek kepemilikan di setiap akses resource (cegah IDOR/BOLA): query pake `where id = :id AND owner_id = :userId`, bukan ambil dulu baru dicek di UI.
- Role/permission matrix ditulis di `docs/ARCHITECTURE.md` dan dicek di server, bukan cuma nyembunyiin tombol di UI.
- Cegah mass assignment: DTO/schema whitelist field yang boleh diubah user (`role`, `isAdmin`, `ownerId` ga boleh dari body).
- Tiap endpoint yang punya authz wajib punya test "user lain ga bisa akses".

## 5. Validasi input dan injection (A05)
- Semua input dari luar (body, query, params, header, file, webhook, response API pihak ketiga) divalidasi pake schema: **Zod** (TS), **class-validator** / Zod (NestJS), **Pydantic** (Python), validator di model (Dart).
- Database: ORM atau parameterized query. Ga ada string concat ke SQL. Raw query wajib pake binding.
- Ga ada `eval`, `new Function`, `exec`/`subprocess` dengan input user, atau `shell=True`.
- XSS: andelin auto-escaping framework. `dangerouslySetInnerHTML` / `v-html` / render HTML user cuma lewat sanitizer (DOMPurify) dan cuma kalo bener-bener butuh.
- Path traversal: jangan pernah bikin path file dari input user langsung.
- SSRF: fitur yang fetch URL dari user → allowlist domain, tolak IP private/loopback/metadata (`169.254.169.254`), batasi redirect.
- Batasi ukuran request body, panjang string, dan jumlah item per page (max page size).

## 6. Browser security headers (A02)
Set di semua response web:
- `Content-Security-Policy` ketat (nonce-based, tanpa `unsafe-inline`/`unsafe-eval` di script), `frame-ancestors 'none'`
- `Strict-Transport-Security: max-age=63072000; includeSubDomains; preload`
- `X-Content-Type-Options: nosniff`
- `Referrer-Policy: strict-origin-when-cross-origin`
- `Permissions-Policy` matiin fitur yang ga dipake (camera, mic, geolocation)
- CORS: allowlist origin eksplisit. **Ga boleh `*` kalo pake credentials.**
- Matiin header yang bocorin teknologi (`X-Powered-By`).
- Cek hasil pake securityheaders.com atau Mozilla Observatory sebelum rilis.

## 7. CSRF
- Auth berbasis cookie + aksi yang ngubah state → `SameSite` cookie + CSRF token atau cek `Origin`/`Referer` header.
- Request GET ga boleh ngubah data.

## 8. Rate limit dan abuse
- Rate limit wajib di: login, register, reset password, OTP/verifikasi, endpoint mahal (search, export, upload, AI call), dan API publik.
- Login gagal berulang → backoff atau lock sementara per akun + per IP.
- Pertimbangin CAPTCHA/Turnstile di form publik yang rawan spam.

## 9. Kriptografi dan data (A04)
- HTTPS di mana-mana, termasuk antar service kalo lewat network publik.
- Random buat token pake CSPRNG (`crypto.randomBytes`, `crypto.randomUUID`, `secrets` di Python, `Random.secure()` di Dart).
- Ga pake MD5/SHA1 buat keamanan. Ga bikin algoritma enkripsi sendiri.
- Data minimization: simpen data pribadi seperlunya aja. Data sensitif (NIK, data kesehatan, data finansial) dienkripsi at rest dan aksesnya di-log.
- Response API cuma balikin field yang dibutuhin. Password hash, token, internal ID sensitif ga boleh ikut.

## 10. Upload file
- Validasi tipe dari magic bytes (bukan cuma ekstensi/MIME dari client), batas ukuran, rename pake ID random.
- Simpen di object storage private (S3/R2/Supabase Storage), akses lewat signed URL yang expire.
- Gambar diproses ulang (re-encode) buat buang metadata/payload. SVG dari user jangan dirender inline.

## 11. Error handling dan logging (A09, A10)
- User dapet pesan error generik + request ID. Detail (stack trace) cuma di log server. Stack trace ga boleh keluar di prod.
- Semua exception ditangkep di satu tempat (global exception filter / error middleware / error boundary). Error yang ga kehandle = tolak request (fail closed), bukan lanjut setengah jalan.
- Structured logging (JSON) dengan level yang jelas.
- **Ga boleh nge-log:** password, token, cookie, API key, isi `Authorization` header, data kartu, NIK, OTP.
- Audit log buat aksi sensitif: login sukses/gagal, ganti password/email, ganti role, hapus data, aksi admin.
- Error monitoring (Sentry atau sejenisnya) + alert buat lonjakan error 5xx dan login gagal.

## 12. Supply chain (A03)
- Lockfile di-commit. Install di CI pake `npm ci` / `pnpm install --frozen-lockfile` / `uv sync --locked`.
- Sebelum install package baru, cek: nama persis bener, repo dan maintainer jelas, aktif di-maintain, jumlah download wajar, ga ada vuln kritis. Package yang ga jelas = jangan.
- Audit dependency di CI: `npm audit` / `pnpm audit`, `pip-audit`, `osv-scanner` (bisa buat semua bahasa termasuk Dart).
- Aktifin Dependabot atau Renovate.
- GitHub Actions: pin ke commit SHA, `permissions:` minimal di tiap workflow.
- Dependency seminimal mungkin. Fungsi 10 baris ga usah pake package.
- Plugin, skill, dan MCP server buat AI agent juga dependency, malah lebih bahaya karena jalan pake akses shell lu. Wajib discan SkillSpector dan cuma dari repo resmi (`docs/rules/plugins.md`).

## 13. Database
- User DB aplikasi punya privilege minimal (ga pake superuser/owner).
- **Supabase/Firebase: Row Level Security / Security Rules wajib aktif dan dites.** Tabel tanpa RLS = data publik.
- Migration di-review sebelum jalan, ada backup sebelum migration di prod.
- Soft delete atau backup buat data penting. Ga ada hard delete massal tanpa konfirmasi.

## 14. Mobile (Flutter)
- Token disimpen di `flutter_secure_storage`. Jangan di `SharedPreferences`.
- Ga ada API key rahasia di app. Panggil API pihak ketiga lewat backend sendiri.
- Build rilis pake `--obfuscate --split-debug-info`.
- HTTPS only, cleartext traffic dimatiin.
- Permission seminimal mungkin dan diminta pas dibutuhin.
- Validasi deep link / app link sebelum diproses.
- Certificate pinning dan root/jailbreak detection buat app berisiko tinggi (finansial, kesehatan).
- Backend ga boleh percaya apa pun dari client: harga, role, status bayar, semuanya dihitung/dicek di server.

## 15. Fitur AI / LLM (kalo app pake)
- Anggap output LLM itu input ga terpercaya: validasi sebelum dieksekusi/disimpen/dirender.
- Waspada prompt injection dari konten user/dokumen/web. LLM ga boleh pegang secret atau akses tool yang bisa ngerusak tanpa konfirmasi user.
- Rate limit + batas biaya per user.

## 16. Tooling keamanan
| Tool | Fungsi | Kapan |
|---|---|---|
| gitleaks | Secret scanning | pre-commit + CI |
| Semgrep | SAST | CI |
| osv-scanner / npm audit / pip-audit | Vuln dependency | CI + mingguan |
| OWASP ZAP baseline | DAST | staging sebelum rilis |
| securityheaders.com / Mozilla Observatory | Cek header | sebelum rilis |

## 17. Threat model (Fase 3)
Isi `docs/THREAT_MODEL.md` pake STRIDE: aset apa yang dilindungi, siapa aktornya, entry point mana aja, ancaman per entry point, mitigasi, sisa risiko. Update tiap ada fitur yang nambah entry point baru.

---

## Checklist per slice
- [ ] Endpoint baru defaultnya butuh auth
- [ ] Ownership/role dicek di server + ada test-nya
- [ ] Semua input divalidasi pake schema
- [ ] Ga ada raw query tanpa binding, ga ada eval/exec dari input
- [ ] Response ga bocorin field sensitif
- [ ] Ga ada secret/PII di kode atau log
- [ ] Rate limit kalo endpoint rawan abuse
- [ ] Dependency baru udah dicek legit + di-audit
- [ ] Error ditangani, pesan ke user generik

## Audit Fase 6
Jalanin semua tool di §16, review authz semua endpoint pake role matrix, cek header, coba manual: akses data user lain, kirim input aneh (panjang banget, script tag, SQL, unicode), replay token lama, brute force login. Hasil dan fix-nya dicatat.
