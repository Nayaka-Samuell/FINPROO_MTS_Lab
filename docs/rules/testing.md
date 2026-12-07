# Testing Rules

Target: test yang bikin gw berani ngubah kode tanpa takut ada yang rusak diem-diem.

---

## 1. Kapan nulis test
- Test plan ditulis di step **Plan** tiap slice (apa aja yang dites, levelnya apa).
- Test ditulis bareng kodenya di slice yang sama, bukan ditunda.
- **Bug fix = tulis test yang gagal dulu** (reproduce bug), baru benerin.

## 2. Piramida
- **Unit (paling banyak)**: logic bisnis, validasi, util, state management.
- **Integration (cukup)**: endpoint API + DB beneran (test DB / container), repository, interaksi antar layer.
- **E2E (sedikit tapi wajib)**: flow kritis aja (register, login, checkout, flow utama app).

## 3. Yang wajib dites
- Happy path tiap acceptance criteria di PRD
- **Authorization**: user ga login ditolak, user A ga bisa baca/ubah/hapus data user B, role biasa ga bisa akses fitur admin
- Validasi: input kosong, kepanjangan, format salah, tipe salah
- Error path: dependency gagal (DB down, API pihak ketiga error/timeout)
- Edge case: list kosong, angka 0/negatif, unicode/emoji, tanggal di batas (akhir bulan, timezone)

## 4. Aturan
- **Jangan skip, hapus, atau ubah assertion test yang gagal biar lolos.** Kalo test-nya emang salah, jelasin kenapa sebelum diubah.
- Test harus deterministic: ga ada network beneran ke pihak ketiga (mock/stub di boundary), waktu di-mock, data seed jelas, urutan test ga saling ngaruh.
- Tes behavior, bukan implementasi. Hindari mock berlebihan sampe test cuma ngetes mock-nya.
- Nama test jelasin skenario: `should reject order update when user is not the owner`.
- Pola Arrange–Act–Assert.
- Coverage: logic inti (domain/service) ≥ 80%. Coverage total ga dipaksa, kualitas test lebih penting.

## 5. Default tools
| Stack | Unit/Integration | E2E / UI |
|---|---|---|
| Next.js / React | Vitest + Testing Library + MSW | Playwright |
| NestJS | Jest + Supertest (+ Testcontainers buat DB) | Playwright (via frontend) |
| FastAPI | pytest + httpx + pytest-asyncio | Playwright |
| Flutter | flutter_test + mocktail, bloc_test kalo pake Bloc | integration_test (atau Patrol) |

## 6. CI
- Semua test jalan di tiap push dan PR. Merge cuma kalo hijau.
- Test lambat (E2E) boleh jalan di PR ke `main` aja.

## 7. Manual QA (Fase 7)
Sebelum rilis, jalanin manual:
- [ ] Semua flow utama dari awal sampe akhir sebagai user baru
- [ ] Flow sebagai tiap role
- [ ] Di HP beneran dan desktop, browser utama (Chrome, Safari, Firefox)
- [ ] Koneksi lambat / offline (kalo relevan)
- [ ] Semua state: loading, empty, error
- [ ] Keyboard only + screen reader singkat di flow utama
- [ ] Hasil dan bug dicatat di `docs/PROGRESS.md`
