# Release Rules

Rilis = proses yang bisa diulang, bukan deploy manual dari laptop.

---

## 1. Environment
- Minimal 3: **local/dev**, **staging**, **production**. Staging semirip mungkin sama prod.
- Database, secret, dan storage tiap environment terpisah.
- Deploy ke staging dan prod lewat CI/CD. Ga ada deploy manual dari laptop.

## 2. Versioning
- SemVer: `MAJOR.MINOR.PATCH`. Tag git tiap rilis (`v1.2.0`).
- `CHANGELOG.md` diupdate tiap rilis (format Keep a Changelog), ditulis buat manusia.

## 3. Checklist pre-release
Kode dan test
- [ ] Semua slice yang masuk rilis udah Done (AGENTS.md §6)
- [ ] CI hijau: lint, typecheck, test, build
- [ ] Manual QA (testing.md §7) beres

Security
- [ ] Audit dependency bersih dari vuln high/critical (atau ada alasan tertulis)
- [ ] gitleaks bersih di seluruh history
- [ ] Semgrep bersih atau temuan udah di-review
- [ ] ZAP baseline scan di staging udah dicek
- [ ] Header security dicek (securityheaders.com / Mozilla Observatory)
- [ ] Debug mode mati, stack trace ga keluar, source map ga publik (atau upload ke Sentry aja)
- [ ] CORS, cookie flag, rate limit aktif sesuai config prod
- [ ] RLS / security rules aktif (kalo pake Supabase/Firebase)

Data dan infra
- [ ] Env var prod lengkap dan tervalidasi
- [ ] Backup DB diambil, migration udah dites di staging
- [ ] Monitoring error (Sentry) dan uptime check aktif
- [ ] Logging jalan dan ga ada data sensitif
- [ ] Domain + HTTPS beres

Legal dan konten
- [ ] Privacy policy + terms ada kalo app ngumpulin data user
- [ ] Copy UI final, ga ada placeholder

## 4. Rollback plan
Ditulis sebelum deploy: cara balik ke versi sebelumnya (redeploy tag lama / instant rollback platform), cara nanganin migration yang udah jalan (migration harus backward compatible kalo bisa), siapa yang mutusin rollback dan kapan.

## 5. Deploy
1. Deploy ke staging → smoke test flow utama
2. Gw bilang "gas" → deploy ke prod
3. Smoke test prod
4. Pantau error dan performa minimal 24 jam pertama

## 6. Mobile (Flutter)
- [ ] Keystore/signing key aman, di luar repo, ada backup
- [ ] Build pake `--obfuscate --split-debug-info`, simbol debug disimpen buat crash report
- [ ] `versionCode`/build number naik
- [ ] Permission di manifest/Info.plist seminimal mungkin + deskripsi permission jelas
- [ ] Ikon, splash, nama app, screenshot store siap
- [ ] Privacy policy URL + data safety form (Play) / privacy nutrition label (App Store) diisi
- [ ] Rilis bertahap (internal testing → closed → production / TestFlight dulu)

## 7. Setelah rilis
- Catat rilis di `docs/PROGRESS.md`.
- Bug dari user → issue → slice baru (Fase 9).
- Update dependency rutin (mingguan/bulanan) lewat Renovate/Dependabot + test.
