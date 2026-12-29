# DESIGN.md — Celengan Design System

> **Sumber:** Proyek Stitch **"Celengan"** (`projects/1869749758990516278`)
> **Catatan:** Desain ini akan diterjemahkan ke **Jetpack Compose + Material 3** (bukan WebView). Sesuai keputusan produk, aplikasi hanya menggunakan **mode terang** (*light mode* saja; tanpa mode gelap atau opsi tema gelap).

## Overview

Pencatat keuangan bulanan pribadi untuk Android yang terasa hangat, ramah, modern, dan mudah dipindai: *hero card* marun yang menonjol, *chip* ikon bulat, hierarki visual tegas, latar krem hangat, dan kartu putih bersih dengan bayangan lembut. Semua teks menggunakan bahasa Indonesia natural dengan format mata uang `Rp1.000.000`.

## Warna (Mode Terang — dari Stitch)

| Token Stitch | Hex | Peran Material 3 / Compose |
| --- | --- | --- |
| `primary` | `#800020` | `primary` (Maroon utama, hero card, CTA) |
| `on-primary` | `#FFFFFF` | `onPrimary` |
| `primary-container` | `#F9E5E9` | `primaryContainer` (chip ikon bulat, highlight lembut) |
| `on-primary-container` | `#800020` | `onPrimaryContainer` |
| `accent` | `#F2B441` | `secondary` / token kustom `Accent` (Warm Gold) |
| `on-accent` | `#231A1C` | `onSecondary` / `onAccent` |
| `surface` | `#FFFBF8` | `background` & `surface` (latar krem hangat) |
| `on-surface` | `#231A1C` | `onBackground` & `onSurface` |
| `surface-container` | `#FFFFFF` | `surfaceContainerLowest` / latar kartu |
| `surface-container-low` | `#F6EFEA` | `surfaceContainerLow` / input & section lembut |
| `on-surface-variant` | `#6E6164` | `onSurfaceVariant` (teks sekunder) |
| `outline-variant` | `#EAE0DC` | `outlineVariant` (divider tipis) |
| `income` | `#157F4F` | Token semantik `Income` (pemasukan) |
| `income-container` | `#E6F4ED` | Token semantik `IncomeContainer` |
| `on-income-container` | `#0E5A37` | Token semantik `OnIncomeContainer` |
| `warning` | `#B45309` | Token semantik `Warning` (peringatan anggaran) |
| `warning-container` | `#FEF3C7` | Token semantik `WarningContainer` |
| `on-warning-container` | `#78350F` | Token semantik `OnWarningContainer` |
| `error` | `#BA1A1A` | `error` |
| `on-error` | `#FFFFFF` | `onError` |
| `error-container` | `#FFDAD6` | `errorContainer` |
| `on-error-container` | `#410002` | `onErrorContainer` |

## Tipografi

- **Font Family:** `Plus Jakarta Sans` (bundled sebagai resource font `res/font/` pada Tahap 2 agar berfungsi offline)
- **Angka:** selalu gunakan `fontFeatureSettings = "tnum"` (`tabular-nums`) untuk nominal, saldo, dan persentase agar sejajar.
- **Ikon:** Material Symbols Rounded / `androidx.compose.material.icons.rounded`

| Peran | Ukuran | Berat | Line Height | Letter Spacing |
| --- | --- | --- | --- | --- |
| `displayLarge` | `34.sp` | ExtraBold (800) | `40.sp` | `-0.5.sp` |
| `displayLarge` (mobile) | `28.sp` | ExtraBold (800) | `34.sp` | `-0.5.sp` |
| `headlineLarge` | `24.sp` | Bold (700) | `32.sp` | `-0.25.sp` |
| `headlineMedium` | `20.sp` | Bold (700) | `28.sp` | `-0.2.sp` |
| `titleLarge` | `18.sp` | Bold (700) | `24.sp` | `0.sp` |
| `titleMedium` | `16.sp` | SemiBold (600) | `22.sp` | `0.sp` |
| `titleSmall` | `14.sp` | SemiBold (600) | `20.sp` | `0.sp` |
| `bodyLarge` | `16.sp` | Regular (400) | `24.sp` | `0.sp` |
| `bodyMedium` | `14.sp` | Regular (400) | `20.sp` | `0.sp` |
| `bodySmall` | `12.sp` | Regular (400) | `16.sp` | `0.sp` |
| `labelLarge` | `14.sp` | Bold (700) | `20.sp` | `0.sp` |
| `labelMedium` | `12.sp` | SemiBold (600) | `16.sp` | `0.sp` |
| `labelSmall` | `12.sp` | SemiBold (600) | `14.sp` | `0.sp` |

## Layout, Spacing & Bentuk

- **Margin horizontal halaman:** `20.dp`
- **Spasi antar section:** `24.dp`
- **Gutter:** `xs = 4.dp`, `sm = 8.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 20.dp`
- **Target sentuh minimum:** `48.dp` untuk semua tombol, ikon aksi, item navigasi, dan baris daftar
- **Corner radius:**
  - `sm`: `8.dp`
  - `input` / default: `14.dp`
  - `md`: `16.dp`
  - `card`: `20.dp`
  - `xl`: `24.dp`
  - `full` (pill / chip / tombol / badge ikon bulat): `RoundedCornerShape(50)` (`9999.dp`)

## Elevasi & Gerak

- **Hierarki:** kontras tonal kartu putih (`#FFFFFF`) di atas latar krem (`#FFFBF8`) + bayangan lembut (`shadowElevation` rendah, tanpa border tebal). Hero saldo menggunakan marun `#800020`.
- **Durasi gerak:** perubahan state `120ms` (`EaseOut`), masuk sheet/modal `240ms`, keluar `160ms`.

## Komponen Kanonis (Referensi Stitch)

- **Alert** (`components/alert.html`): banner peringatan anggaran / informasi dengan sudut membulat dan ikon
- **Button** (`components/button.html`): tombol pill utama (`primary`), tombol ikon bulat (`48.dp`), tombol dengan ikon
- **Card** (`components/card.html`): hero balance card marun, kartu elevated putih, kartu aksi/interaktif
- **List** (`components/list.html`): baris transaksi & pengaturan 1–2 baris dengan *leading icon chip* bulat dan *trailing amount/action*
- **Typography** (`components/typography.html`): skala display, body, dan label dengan `tabular-nums`

## Daftar Layar di Proyek Stitch

1. **Beranda** — `screens/beranda/Beranda.html`
2. **Tambah Transaksi** — `screens/tambah-transaksi/TambahTransaksi.html`
3. **Riwayat** — `screens/riwayat/Riwayat.html`
4. **Anggaran** — `screens/anggaran/Anggaran.html`
5. **Laporan** — `screens/laporan/Laporan.html`
6. **Login** — `screens/login/Login.html`
7. **Kategori** — `screens/kategori/Kategori.html`
8. **Pengaturan** — `screens/pengaturan/Pengaturan.html`

## Aturan Konten & Format

- Bahasa Indonesia hangat dan jelas, *sentence case*
- Format mata uang: `Rp1.000.000` (tanpa spasi setelah `Rp`, pemisah ribuan titik, tanpa `,00`)
- Tanggal natural: *Hari ini*, *Kemarin*, *28 Des*
