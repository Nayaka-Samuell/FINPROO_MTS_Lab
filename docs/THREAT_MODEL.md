# Threat Model (Fase 3)

> Pake STRIDE. Update tiap ada fitur yang nambah entry point atau data sensitif baru.

## Aset yang dilindungi
| Aset | Kenapa penting | Dampak kalo bocor/rusak |
|---|---|---|
| Akun user | | |
| | | |

## Aktor
- User biasa
- Admin
- Attacker tanpa akun
- Attacker dengan akun valid (user jahat)
- Pihak ketiga (API, webhook)

## Entry point
| Entry point | Auth? | Input apa aja |
|---|---|---|
| | | |

## Ancaman (STRIDE)
| ID | Entry point | Kategori | Ancaman | Mitigasi | Status |
|---|---|---|---|---|---|
| T-01 | Login | Spoofing | Brute force password | Rate limit + backoff + MFA opsional | Rencana |
| T-02 | GET /items/:id | Information disclosure | IDOR, user baca item orang lain | Query pake owner_id + test authz | Rencana |

Kategori: **S**poofing, **T**ampering, **R**epudiation, **I**nformation disclosure, **D**enial of service, **E**levation of privilege.

## Sisa risiko yang diterima
-
