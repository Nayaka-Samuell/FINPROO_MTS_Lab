# Code Quality Rules

Target: kode yang gampang dibaca, gampang diubah, dan gampang di-maintain sama orang (atau agent) lain 6 bulan lagi.

---

## 1. Struktur
- **Feature-based**: kode dikelompokin per fitur/modul (`auth/`, `orders/`, `profile/`), bukan per tipe file doang.
- Layer di dalam fitur: presentation (UI/controller) → application (use case/service) → domain (entity, aturan bisnis) → data/infrastructure (repository, API client, DB).
- Arah dependency ke dalam: domain ga boleh import framework, DB, atau UI.
- Struktur folder final ditulis di `docs/ARCHITECTURE.md` dan diikutin. Mau ubah = diskusi + ADR.

Default per stack (bisa diubah di Fase 3):
- **Next.js**: App Router, `src/features/<fitur>/` (components, actions, queries, schemas), `src/lib/` buat util lintas fitur, server-only code dipisah (`import "server-only"`).
- **NestJS**: satu module per fitur (controller, service, repository, dto, entity), global guard + pipe + exception filter.
- **Flutter**: `lib/features/<fitur>/` (presentation, application, domain, data), state management Riverpod atau Bloc (pilih satu di ADR), routing go_router.
- **FastAPI**: `app/<fitur>/` (router, service, repository, schemas, models), dependency injection via `Depends`.

## 2. Ukuran (soft limit)
- File ≤ ~300 baris, fungsi ≤ ~40 baris, nesting ≤ 3 level, parameter ≤ 4 (lebih dari itu pake object).
- Lewat batas = tanda perlu dipecah. Kalo ga dipecah, jelasin alasannya.

## 3. Naming
- English, deskriptif, konsisten. Ga ada singkatan aneh (`usrDt`, `tmp2`).
- Boolean: `is`, `has`, `can`, `should`. Fungsi: kata kerja (`createOrder`, `fetchProfile`).
- Ikutin konvensi bahasa: camelCase (TS/Dart), snake_case (Python), PascalCase buat class/type/widget.

## 4. Type safety
- TypeScript `strict: true` + `noUncheckedIndexedAccess`. Ga ada `any` (pake `unknown` + narrowing).
- Python: type hints di semua fungsi, Pyright/mypy mode strict, Ruff buat lint + format.
- Dart: `very_good_analysis` atau `flutter_lints` + `strict-casts`, `strict-inference`, `strict-raw-types`.
- Tipe data dari luar (API, DB, form) di-derive dari schema validasi (contoh: `z.infer<typeof schema>`) biar ga dobel definisi.

## 5. Prinsip
- SOLID secukupnya, terutama single responsibility dan dependency inversion di batas layer.
- **YAGNI**: jangan bikin abstraksi buat kebutuhan yang belum ada.
- **Rule of three**: duplikasi baru diabstraksi pas muncul ketiga kalinya.
- Fungsi murni buat logic bisnis biar gampang dites. Side effect (DB, network, waktu) di pinggir.
- Config, angka ajaib, dan string penting jadi konstanta bernama.

## 6. Error handling
- Error ga boleh ditelen diem-diem (`catch {}` kosong dilarang).
- Pake error type yang jelas (custom error class / Result type). Bedain error yang bisa dipulihin vs bug.
- Semua error ditangani terpusat di boundary (exception filter, error middleware, error boundary).
- Pesan error buat user ramah dan aman, detail teknis ke log.

## 7. Komentar dan dokumentasi
- Komentar jelasin **kenapa**, bukan **apa**. Kode yang butuh komentar "apa" = kodenya perlu diperjelas.
- Fungsi/class publik dan logic bisnis yang ga obvious dikasih docstring.
- Ga ada kode yang di-comment-out. Hapus aja, ada git.
- `TODO` wajib ada konteks: `// TODO(auth): handle token refresh race — see PROGRESS.md`.
- `README.md` project wajib ada: cara setup, cara run, cara test, env yang dibutuhin.

## 8. Tooling wajib (dipasang di Fase 4)
| Stack | Lint | Format | Typecheck |
|---|---|---|---|
| TS/JS | ESLint (atau Biome) | Prettier (atau Biome) | `tsc --noEmit` |
| Python | Ruff | Ruff format | Pyright / mypy |
| Dart | `dart analyze` | `dart format` | (built-in) |

- Pre-commit hook (Lefthook / Husky + lint-staged / pre-commit): format, lint, gitleaks.
- CI jalanin: install terkunci → lint → typecheck → test → audit dependency → build.
- Package manager: pnpm (JS/TS), uv (Python), pub (Dart).

## 9. Dependency
- Seminimal mungkin. Tiap dependency baru disebutin alasannya, dan yang gede (framework, ORM, state management, auth) dicatat di ADR.
- Cek legit sebelum install (lihat `security.md` §12).

## 10. Refactor
- Boy scout rule boleh (rapihin dikit pas lewat), tapi di commit terpisah dari fitur.
- Refactor gede = slice sendiri, ada test dulu sebelum mulai.

## 11. API
- Kontrak API ditulis di `docs/ARCHITECTURE.md` (atau OpenAPI) sebelum implementasi.
- Format response dan error konsisten di semua endpoint.
- Pagination di semua endpoint list, ada batas max.
- Versioning (`/api/v1`) kalo API dipake client eksternal atau mobile.
