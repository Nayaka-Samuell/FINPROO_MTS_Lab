# Plugin, Skill, dan MCP

Plugin/skill jalan pake akses yang sama kayak agent lu: baca file, jalanin shell, liat env. Perlakuin kayak dependency produksi.
Prinsip: satu fungsi = satu plugin. Dua plugin yang ngurusin hal sama = instruksi tabrakan + boros token.

---

## 1. Yang dipake

| Plugin | Fungsi | Dipake di | Status | Repo resmi |
|---|---|---|---|---|
| SkillSpector (NVIDIA) | Scanner keamanan skill/plugin | Sebelum install apa pun | **Wajib, pasang pertama** | `github.com/NVIDIA/SkillSpector` |
| Superpowers | Workflow brainstorm → plan → TDD → debug → review | Semua fase | **Dipake** | `github.com/obra/superpowers` |
| Impeccable | Design language anti tampilan AI generik: shape, critique, audit, polish | Fase 2, slice UI, Fase 6 | **Dipake** | `github.com/pbakaus/impeccable` |
| Archify | Diagram arsitektur interaktif (HTML) dari deskripsi atau codebase | Fase 3, presentasi | **Opsional** | `github.com/tt-a1i/archify` |
| Ponytail | Rem anti over-engineering | Fase 5 | **Opsional**, coba abis Superpowers stabil | `github.com/DietrichGebert/ponytail` |
| Addy Osmani agent-skills | Ambil **satu skill aja**: `api-and-interface-design` | Fase 3 (API contract) | **Opsional** | `github.com/addyosmani/agent-skills` |

## 2. Yang ga dipasang default

| Plugin | Alasan | Kapan boleh |
|---|---|---|
| UI UX Pro Max | Fungsinya dobel sama Impeccable. Isinya katalog style (glassmorphism, claymorphism, dll) yang gampang bikin tampilan template | Kalo Impeccable dicopot. Repo: `github.com/nextlevelbuilder/ui-ux-pro-max-skill` |
| Addy Osmani agent-skills (full) | Workflow lengkapnya (spec, plan, build, test, review, ship) dobel sama Superpowers | Cuma cherry-pick skill yang Superpowers ga punya |
| Caveman | Bikin output agent super pendek. Tabrakan sama diskusi mendalam Fase 0–3 dan format laporan. Skill compress-nya juga bisa ngubah CLAUDE.md/AGENTS.md | Ga dipake |
| Graphify | Knowledge graph codebase. Ga guna buat project yang mulai dari nol. Masang hook sebelum tiap Glob/Grep dan nambahin bagian ke CLAUDE.md. Banyak fork, nama package PyPI-nya `graphifyy` (y dobel) | Pas masuk codebase gede yang udah jadi. Pilih **salah satu** sama Understand Anything |
| Understand Anything | Sama kayak Graphify. Analisis awal makan token banyak. Repo sempet pindah-pindah owner, banyak copy | Sama kayak Graphify |
| Awesome Claude Skills | Bukan plugin, cuma daftar link. Banyak repo pake nama ini | Buat cari referensi. Tiap skill di dalemnya tetep lewat checklist §4 |
| Lemo-Opuscar | Toolbox bikin film/animasi dari kode, bukan buat ngoding app. Download ±60 MB ke `~/lemo-opuscar` | Fase 8 kalo butuh video promo/demo. Repo: `github.com/lemomo-ai/lemo-opuscar` |
| Agent-Reach | Akses baca X, Reddit, YouTube, dll. Ga kepake buat bangun app, nambah celah prompt injection, sebagian platform butuh cookie akun | Project riset/scraping, pake akun tumbal. Repo: `github.com/Panniantong/Agent-Reach` |
| FreeLLMAPI | Bukan plugin Claude. Proxy OpenAI-compatible yang ngegabungin free tier banyak provider | Buat pi, fitur AI di app pas development, atau backend LLM SkillSpector. **Jangan kirim kode private** |

Angka star di infografis/konten sosmed jangan dijadiin patokan. Cek langsung di repo resminya.

## 3. Install (Claude Code)

Urutan wajib: SkillSpector dulu, scan, baru install yang lain.

### SkillSpector (butuh Python 3.12+ dan uv)
```bash
git clone https://github.com/NVIDIA/SkillSpector.git
cd SkillSpector
uv venv .venv && source .venv/bin/activate
make install

# set provider LLM buat analisis semantik (pilih satu)
export SKILLSPECTOR_PROVIDER=anthropic
export ANTHROPIC_API_KEY=...        # atau provider lain / endpoint lokal OpenAI-compatible
```
Skill pendamping:
```bash
npx skills add https://github.com/nvidia/skillspector --skill skill-inspector
```

### Scan sebelum install
```bash
skillspector scan https://github.com/obra/superpowers
skillspector scan https://github.com/pbakaus/impeccable
skillspector scan https://github.com/tt-a1i/archify
skillspector scan https://github.com/DietrichGebert/ponytail
```
Temuan high/critical = jangan install sampe lu baca sendiri dan paham.

### Superpowers
```
/plugin install superpowers@claude-plugins-official
```

### Impeccable
Ikutin cara install Claude Code di `impeccable.style` atau README `pbakaus/impeccable`. Jangan dari repo lain.

### Archify (opsional, butuh Node 18+)
```bash
npx -y skills add tt-a1i/archify --skill archify --agent claude-code
```

### Ponytail (opsional)
Dua prompt terpisah, abis itu buka sesi baru:
```
/plugin marketplace add DietrichGebert/ponytail
```
```
/plugin install ponytail@ponytail
```

### Addy Osmani, satu skill (opsional)
```bash
npx skills add addyosmani/agent-skills --skill api-and-interface-design
```

### pi
Superpowers, Ponytail, Graphify, dan beberapa lainnya support pi, tapi cara install-nya beda. Ikutin README resmi bagian pi.

## 4. Checklist sebelum nambah plugin/skill/MCP baru
- [ ] Repo resmi, bukan fork/copy. Cek owner, aktivitas commit, dan link dari website/README resmi
- [ ] Discan SkillSpector, temuan udah dibaca
- [ ] Cek hook yang dipasang (SessionStart, PreToolUse, dll) dan command yang dijalanin
- [ ] Cek apakah dia ngubah CLAUDE.md/AGENTS.md. Kalo iya, review perubahannya
- [ ] Ga dobel fungsi sama plugin yang udah ada di §1
- [ ] Ga minta akses ke secret atau env yang ga relevan
- [ ] Dicatat di tabel §1 atau §2 file ini

## 5. Rawat
- Update plugin sebulan sekali, scan ulang abis update.
- Plugin yang ga kepake 1 bulan, uninstall.
