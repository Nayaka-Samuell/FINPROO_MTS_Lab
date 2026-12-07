# Architecture (Fase 3)

> Status: DRAFT / DISETUJUI. Perubahan besar wajib lewat ADR di `DECISIONS.md`.

## Stack
| Layer | Pilihan | ADR |
|---|---|---|
| Frontend | | |
| Mobile | | |
| Backend | | |
| Database | | |
| ORM | | |
| Auth | | |
| Storage file | | |
| Hosting | | |
| CI/CD | | |
| Monitoring | | |

## Diagram sistem
```mermaid
flowchart LR
  Client --> API
  API --> DB[(Database)]
```

## Struktur folder
```
```

## Data model
```mermaid
erDiagram
  USER ||--o{ ITEM : owns
```

| Entity | Field penting | Data sensitif? |
|---|---|---|
| | | |

## API contract
| Method | Path | Auth | Role | Request | Response |
|---|---|---|---|---|---|
| POST | /api/v1/auth/register | publik | - | | |

Format error standar:
```json
{ "error": { "code": "VALIDATION_ERROR", "message": "...", "requestId": "..." } }
```

## Auth
- Metode:
- Session/token:
- MFA:

## Role & permission matrix
| Resource / aksi | Guest | User | Admin |
|---|---|---|---|
| | | | |

## Environment variables
| Nama | Wajib | Contoh | Keterangan |
|---|---|---|---|
| `DATABASE_URL` | ya | | |

## Deployment
- Staging:
- Production:
- Rollback:
