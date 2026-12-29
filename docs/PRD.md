# PRD — Aplikasi Celengan

## Ringkasan
Aplikasi Android **"Celengan"** adalah pencatat keuangan bulanan untuk pengguna dan anggota keluarga. Setiap orang memiliki akun sendiri dan hanya bisa melihat serta mengelola datanya sendiri.

## Teknologi
- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3
- **Arsitektur:** MVVM + Repository
- **Penyimpanan Lokal:** Room (sumber data utama / *single source of truth*; aplikasi harus bisa dipakai offline)
- **Cloud & Autentikasi:** Firebase Authentication (email/password) dan Cloud Firestore
- **Sinkronisasi Latar Belakang:** WorkManager
- **Package name:** `com.celengan.app`
- **Versi Library:** Gunakan versi library stabil yang saling kompatibel; cek dokumentasi resmi

## Halaman & Navigasi
1. **Login / Daftar** (termasuk lupa password)
2. **Beranda:** sisa uang, total pemasukan/pengeluaran, peringatan anggaran, transaksi terakhir
3. **Tambah/Edit Transaksi:** jenis, nominal, kategori, tanggal, catatan
4. **Riwayat:** cari, filter bulan/kategori, hapus dengan konfirmasi
5. **Laporan:** grafik per kategori, perbandingan dengan bulan lalu
6. **Anggaran:** batas bulanan per kategori dan pemakaiannya
7. **Kategori:** tambah, ubah, hapus
8. **Pengaturan:** backup, restore, ekspor CSV, logout

### Struktur Navigasi
- **Navigasi bawah (Bottom Bar):** Beranda, Riwayat, Anggaran, Laporan; tombol `+` di tengah (untuk Tambah Transaksi)
- **Pengaturan:** dibuka dari ikon gerigi di Beranda
- **Kategori:** dibuka dari Pengaturan

## Aturan Bisnis & Teknis
- Bahasa Indonesia, format mata uang `Rp1.000.000`
- Nominal disimpan sebagai `Long`, bukan `Float`/`Double`
- Kategori yang dihapus diarsipkan; transaksinya tidak ikut terhapus
- **Sinkronisasi:**
  - ID berupa UUID (`String`)
  - Ada field `updatedAt` (timestamp epoch ms `Long`)
  - Hapus memakai penanda (*soft delete* via `isDeleted` / `deletedAt`)
  - Konflik diselesaikan dengan perubahan terbaru (*last-write-wins* berdasarkan `updatedAt`)
- Data lokal dipisahkan per `userId` agar tidak tercampur saat ganti akun
- **Firestore Security Rules:** pengguna hanya bisa mengakses datanya sendiri
- Hanya mendukung **mode terang** (*light mode* saja; tanpa opsi mode gelap)

## Keputusan yang Dikonfirmasi
- **Data lokal sebelum login (`local_default`):** Tidak dipindahkan ke akun Firebase saat login pertama; tiap akun tetap terpisah per `userId`.
- **Ambang peringatan anggaran:** ≥ 80% (peringatan kuning) dan ≥ 100% (melewati batas).
- **`minSdk`:** 26 (Android 8.0).
- **Tema:** Mode terang saja (tanpa mode gelap).

## Desain
- Ambil desain dari proyek Stitch **"Celengan"** lewat MCP dan terjemahkan ke Compose (bukan WebView)
- Buat `DESIGN.md` berisi warna, tipografi, dan komponen
- Jika Stitch tidak bisa diakses, beri tahu pengguna dan jangan mengarang desain

## Cara Kerja Bertahap
Di akhir tiap tahap: build proyek, perbaiki error, jelaskan cara mengetesnya di HP pengguna, lalu **TUNGGU** persetujuan pengguna.

1. Rencana, struktur data, dan struktur folder
2. Kerangka proyek, tema, navigasi
3. Room, transaksi, kategori
4. Beranda, riwayat, anggaran, laporan
5. Login dan sinkronisasi Firebase (pandu pengguna membuat proyek Firebase)
6. Backup, restore, CSV, pengujian akhir

### Prinsip
- Sejak awal, siapkan struktur data agar siap untuk `userId` dan sinkronisasi
- Jangan menambah fitur di luar daftar
- Jika ada yang ambigu, tanyakan
- Jangan commit atau push tanpa persetujuan pengguna
