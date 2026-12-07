# Cara Pakai Vibe Kit

## Isi kit
```
AGENTS.md            aturan main inti (dibaca pi, Claude Code via CLAUDE.md, agent lain)
CLAUDE.md            import AGENTS.md + catatan khusus Claude Code
docs/
  rules/             aturan detail: security, ui, code-quality, testing, release, plugins
  BRIEF.md           Fase 0
  PRD.md             Fase 1
  DESIGN.md          Fase 2
  ARCHITECTURE.md    Fase 3
  THREAT_MODEL.md    Fase 3
  DECISIONS.md       log keputusan (ADR)
  PROGRESS.md        posisi project, dibaca tiap awal sesi
```

## Setup sekali di laptop
Pasang plugin sesuai urutan di `docs/rules/plugins.md` §3: SkillSpector dulu, scan, baru Superpowers (dan Ponytail kalo mau).

## Mulai project baru
1. Bikin folder project, `git init`.
2. Copy semua isi kit ke root folder itu. Hapus `CARA_PAKAI.md` kalo mau.
3. Buka Claude Code (`claude`) atau pi (`pi`) di folder itu. Di herdr: buka satu pane agent di folder itu.
4. Ketik: `kickoff` + ide project lu 1–3 kalimat.
5. Jawab pertanyaan agent, review draft dokumen tiap fase, ketik `gas` kalo oke.

## Kata kunci
`kickoff` · `gas` / `lanjut` · `stop` · `status` · `review` · `rilis` · `revisi <fase>`

## Jalan paralel pake herdr (mulai Fase 5)
1. Bikin worktree per slice: `git worktree add ../<project>-s03 -b feat/s03-<slug>`
2. Satu pane = satu agent = satu worktree. Kasih tau perannya: "lu builder slice S-03".
3. Satu pane reviewer: "lu reviewer, review diff branch feat/s03-<slug> pake AGENTS.md §7 + docs/rules/security.md, jangan edit kode".
4. Merge ke `main` abis reviewer oke dan lu bilang `gas`.

## Ngubah aturan
Aturan ini punya lu. Edit langsung file-nya. Aturan yang berlaku buat semua project, ubah di kit master. Aturan khusus satu project, ubah di repo project itu aja.
