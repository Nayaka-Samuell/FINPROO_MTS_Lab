# CLAUDE.md

Semua aturan main ada di AGENTS.md (dipake bareng pi dan agent lain). Jangan duplikat aturan di sini.

@AGENTS.md

## Khusus Claude Code

- Fase 0–3 (diskusi) dan step **Plan** di tiap slice: kerja kayak plan mode. Baca, nanya, dan nulis di `docs/` aja. Jangan bikin atau edit file kode.
- Pake task list buat nge-track step di slice yang lagi jalan.
- Buat slice yang nyentuh UI web: kalo ada browser/Playwright, buka halamannya dan screenshot di 3 ukuran (360px, 768px, 1280px) sebelum lapor done.
- Subagent boleh dipake buat review (peran reviewer di AGENTS.md §10) atau eksplorasi codebase, bukan buat ngerjain slice diam-diam.
