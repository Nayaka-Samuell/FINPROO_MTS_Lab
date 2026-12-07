# UI/UX Rules

Target: UI yang punya karakter sendiri, konsisten, enak dipake, dan accessible. Bukan tampilan template AI.

---

## 1. Design dulu, baru kode
- Fase 2 wajib beres sebelum ada kode UI. Semua keputusan visual ada di `docs/DESIGN.md`.
- Arah visual ditentuin dari: 3 kata kunci vibe (contoh: "tegas, hangat, editorial"), 2–4 referensi app/web yang gw suka + bagian apa yang diambil, target user dan konteks pakai (HP sambil jalan? desktop kerja seharian?).
- Lu boleh dan harus ngasih 2–3 arah visual yang beda buat dipilih, bukan satu versi aman.

## 2. Design tokens
- Semua nilai visual lewat token: warna, tipografi, spacing, radius, shadow, durasi animasi, z-index.
- **Ga boleh hardcode** hex, px, atau durasi random di komponen. Butuh nilai baru = tambah token dulu + update `docs/DESIGN.md`.
- Web: CSS variables + Tailwind theme (atau `@theme` Tailwind v4). Flutter: `ThemeData` + `ThemeExtension` buat token custom.
- Dark mode diputusin di Fase 2. Kalo ada, semua token warna punya pasangan light/dark dari awal.

## 3. Warna
- Struktur: 1 brand/primary (skala 50–950), 1 accent opsional, skala neutral, warna semantic (success, warning, error, info).
- Kontras teks minimal **4.5:1** (teks besar 3:1), komponen UI dan focus ring 3:1.
- Informasi ga boleh cuma dibedain dari warna (tambahin ikon/teks).

## 4. Tipografi
- Maks 2 font family (display + body), atau 1 family dengan beberapa weight.
- Type scale konsisten (contoh rasio 1.2–1.25). Body web ≥ 16px, mobile ≥ 14sp.
- Line-height body 1.4–1.6, panjang baris teks 45–75 karakter.
- Pilih font yang nyambung sama vibe, bukan otomatis font default.

## 5. Layout dan spacing
- Spacing scale kelipatan 4 (4, 8, 12, 16, 24, 32, 48, 64…).
- Satu screen satu primary action yang paling menonjol.
- Hierarki jelas: ukuran, weight, warna, dan whitespace dipake buat nunjukin mana yang penting.
- Grid dan alignment konsisten antar screen.

## 6. Anti tampilan template
Hindari kecuali emang dipilih sadar di DESIGN.md:
- Gradient ungu-biru generik, glassmorphism di mana-mana, semua card pake shadow tebel
- Emoji sebagai pengganti ikon
- Hero section "Welcome to [App]" + tiga card fitur yang identik
- Lorem ipsum. Pake copy beneran yang sesuai konteks user
- Komponen library dipake mentah tanpa disesuaikan sama token (shadcn/ui wajib di-theme ulang)

## 7. State wajib di tiap screen/komponen data
- **Loading**: skeleton yang bentuknya mirip konten, bukan spinner di tengah layar kosong (kecuali aksi singkat)
- **Empty**: jelasin kenapa kosong + aksi yang bisa dilakuin
- **Error**: pesan manusiawi + cara recover (retry, balik). Jangan tampilin error mentah dari server
- **Success**: feedback jelas (toast, perubahan state, redirect)
- Komponen interaktif: default, hover, focus-visible, active, disabled, loading
- Form: validasi inline, pesan error di bawah field, tombol submit disabled + loading pas proses, data ga ilang kalo gagal submit

## 8. Responsive
- Mobile-first. Cek minimal di lebar **360px, 768px, 1280px**.
- Ga ada horizontal scroll ga sengaja, teks ga kepotong, gambar pake ukuran dan aspect ratio yang bener.
- Flutter: tes di HP kecil dan tablet, hormati safe area, dukung text scaling sistem.

## 9. Accessibility (target WCAG 2.2 AA)
- HTML semantic (`button` buat aksi, `a` buat navigasi, heading berurutan, landmark).
- Semua input punya label. Gambar informatif punya alt text, dekoratif `alt=""`.
- Bisa dipake full pake keyboard, focus ring keliatan, urutan fokus masuk akal, modal nge-trap fokus.
- Touch target minimal 44×44px (web/iOS) atau 48×48dp (Android).
- Flutter: pake `Semantics` buat widget custom.

## 10. Motion
- Animasi punya fungsi (nunjukin perubahan state, arah navigasi), bukan hiasan.
- Durasi 150–300ms buat micro-interaction, easing ease-out buat masuk.
- Hormati `prefers-reduced-motion` / setting reduce motion di HP.

## 11. Ikon dan gambar
- Satu icon set konsisten (contoh: Lucide, Phosphor, Material Symbols), ukuran dan stroke seragam.
- Gambar dioptimasi (WebP/AVIF, lazy load, ukuran sesuai tampilan).

## 12. Copywriting
- Bahasa UI konsisten (Indonesia atau English, ditentuin di Fase 2).
- Label tombol pake kata kerja spesifik ("Simpan perubahan", bukan "OK").
- Pesan error: apa yang salah + cara benerinnya.

## 13. Default stack UI
- Web: Tailwind CSS + shadcn/ui (di-theme ulang) + Radix primitives + Lucide. Animasi pake Motion kalo perlu.
- Flutter: Material 3 dengan `ThemeData` custom + `ThemeExtension`, atau design system sendiri kalo vibe-nya jauh dari Material.

## 14. Cek visual sebelum lapor done
- Web: buka di browser (atau Playwright) dan cek di 3 ukuran layar, light dan dark kalo ada.
- Flutter: jalanin di emulator/device, cek ukuran kecil dan besar. Golden test buat komponen inti kalo udah stabil.
- Bandingin sama `docs/DESIGN.md`: token, spacing, state, kontras.
