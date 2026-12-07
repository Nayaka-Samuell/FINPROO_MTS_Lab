# Design (Fase 2)

> Status: DRAFT / DISETUJUI. Semua kode UI wajib ngikutin file ini.

## Arah visual
- 3 kata kunci vibe:
- Referensi (app/web + bagian yang diambil):
  -
- Yang mau dihindari:
- Arah yang dipilih (dari opsi yang diajuin):

## User flow
```mermaid
flowchart LR
  A[Landing] --> B[Register]
  B --> C[Home]
```

## Daftar screen
| Screen | Tujuan | Primary action | State khusus |
|---|---|---|---|
| | | | loading / empty / error |

## Design tokens

### Warna
| Token | Light | Dark | Dipake buat |
|---|---|---|---|
| `color-primary-500` | | | |
| `color-neutral-0` | | | background |
| `color-neutral-900` | | | teks utama |
| `color-success` | | | |
| `color-warning` | | | |
| `color-error` | | | |

### Tipografi
- Font display:
- Font body:
| Token | Size | Line height | Weight |
|---|---|---|---|
| `text-xs` | | | |
| `text-sm` | | | |
| `text-base` | 16px | 1.5 | 400 |
| `text-lg` | | | |
| `text-xl` | | | |
| `text-2xl` | | | |

### Spacing
`4, 8, 12, 16, 24, 32, 48, 64`

### Radius
| Token | Nilai |
|---|---|
| `radius-sm` | |
| `radius-md` | |
| `radius-lg` | |
| `radius-full` | 9999px |

### Shadow / elevation
-

### Motion
| Token | Durasi | Easing |
|---|---|---|
| `motion-fast` | 150ms | ease-out |
| `motion-base` | 220ms | ease-out |

## Komponen inti
| Komponen | Varian | State |
|---|---|---|
| Button | primary, secondary, ghost, destructive | default, hover, focus, active, disabled, loading |
| Input | | |
| Card | | |

## Icon set
-

## Bahasa dan tone copy UI
-

## Dark mode
Ya / Tidak
