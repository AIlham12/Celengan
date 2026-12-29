# Tahap 1 — Rencana, Struktur Data, dan Struktur Folder

Dokumen ini adalah hasil **Tahap 1** untuk aplikasi Android **Celengan** (`com.celengan.app`). Belum ada kode aplikasi yang ditulis.

---

## 1. Gambaran Arsitektur

Aplikasi memakai arsitektur **MVVM + Repository** dengan **Room sebagai sumber data utama (*single source of truth*)**.

```text
UI (Jetpack Compose + Material 3)
        │  collectAsStateWithLifecycle() / events
        ▼
ViewModel (StateFlow<UiState>)
        │
        ▼
Repository (Categories, Transactions, Budgets, Auth, Sync, Backup)
   ├── Local Data Source: Room (SQLite) — semua query difilter userId & isDeleted = 0
   ├── Preferences: DataStore (session userId, lastSyncAt, preferensi non-rahasia)
   ├── Remote Data Source: Firebase Auth + Cloud Firestore (Tahap 5)
   └── Background Sync: WorkManager (Tahap 5)
```

- Semua layar membaca data langsung dari **Room Flow**, sehingga aplikasi tetap cepat dan berfungsi penuh saat **offline**.
- Perubahan data selalu ditulis ke Room dulu dengan `updatedAt = System.currentTimeMillis()` dan `syncStatus = PENDING`, lalu dijadwalkan untuk sinkronisasi ke Firestore lewat **WorkManager**.
- Saat berganti akun, `userId` aktif berubah; query Room selalu menggunakan `WHERE userId = :activeUserId` sehingga data antar anggota keluarga tidak pernah tercampur.

---

## 2. Strategi Versi Library (Stabil & Saling Kompatibel)

Versi pasti akan diverifikasi ulang dari dokumentasi resmi saat konfigurasi Gradle pada **Tahap 2** menggunakan *Gradle Version Catalog* (`gradle/libs.versions.toml`):

- **Kotlin & KSP:** Kotlin 2.x stabil + KSP yang cocok dengan versi Kotlin
- **Android Gradle Plugin (AGP):** stabil terbaru yang didukung Android Studio
- **`compileSdk` / `targetSdk`:** 35 (atau 36 sesuai SDK terpasang di mesin pengguna)
- **`minSdk`:** 26 (Android 8.0 — mendukung `java.time` native, sudah dikonfirmasi)
- **Jetpack Compose:** via `compose-bom` stabil (Material 3, Navigation Compose, Lifecycle Runtime Compose)
- **Room:** stabil 2.6.x / 2.7.x (dengan `room-ktx` + `room-compiler` via KSP)
- **WorkManager:** `work-runtime-ktx` stabil
- **DataStore Preferences:** `datastore-preferences` stabil
- **Coroutines:** `kotlinx-coroutines-android` stabil
- **Serialization / JSON:** `kotlinx-serialization-json` (untuk backup/restore lokal yang konsisten & ringan)
- **Firebase (Tahap 5):** via `firebase-bom` stabil (`firebase-auth`, `firebase-firestore`)
- **Ikon & Font:** `material-icons-extended` (atau vector drawable seperlunya) + font **Plus Jakarta Sans** di `res/font/`

---

## 3. Struktur Data Lokal (Room)

Semua entitas memakai:
- `id: String` — **UUID v4** (`UUID.randomUUID().toString()`)
- `userId: String` — pemisah data per akun Firebase UID (atau `local_default` sebelum Tahap 5)
- `updatedAt: Long` — epoch milidetik UTC untuk penyelesaian konflik *last-write-wins*
- `isDeleted: Boolean` — *soft delete* (`true` saat dihapus, tidak dihapus fisik sampai sinkronisasi selesai atau pembersihan tertentu)
- `deletedAt: Long?` — waktu hapus (opsional untuk audit sinkronisasi)
- `syncStatus: String` — enum tersimpan sebagai teks: `PENDING`, `SYNCED` (untuk antrean unggah offline)

### 3.1 Tabel `categories`

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | `String` (PK) | UUID |
| `userId` | `String` (index) | ID pemilik data |
| `name` | `String` | Nama kategori (mis. *Makan*, *Gaji*) |
| `type` | `String` | `INCOME` atau `EXPENSE` |
| `iconName` | `String` | Nama ikon Material yang dipetakan di Compose |
| `colorHex` | `String` | Warna chip ikon (default dari palet Stitch) |
| `isArchived` | `Boolean` | `true` jika kategori dihapus pengguna (transaksi lama tetap aman) |
| `createdAt` | `Long` | Epoch ms |
| `updatedAt` | `Long` | Epoch ms (sinkronisasi) |
| `isDeleted` | `Boolean` | *Soft delete* untuk sinkronisasi |
| `deletedAt` | `Long?` | Epoch ms saat soft delete |
| `syncStatus` | `String` | `PENDING` / `SYNCED` |

> **Aturan arsip kategori:** Saat pengguna menekan **Hapus** pada sebuah kategori, set `isArchived = true` (bukan menghapus baris dan bukan cascade delete transaksi). Kategori terarsip tidak tampil di pilihan transaksi baru, tetapi tetap dipakai untuk menampilkan nama/ikon transaksi lama di Riwayat dan Laporan.

### 3.2 Tabel `transactions`

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | `String` (PK) | UUID |
| `userId` | `String` (index) | ID pemilik data |
| `categoryId` | `String` (index) | Relasi ke `categories.id` (tanpa `CASCADE DELETE`) |
| `type` | `String` | `INCOME` atau `EXPENSE` |
| `amount` | `Long` | Nominal rupiah bilangan bulat (mis. `1000000L` = `Rp1.000.000`) |
| `dateEpochDay` | `Long` (index) | Tanggal transaksi (`LocalDate.toEpochDay()`) — mudah difilter per bulan & rentang tanggal tanpa isu zona waktu |
| `yearMonth` | `String` (index) | Format `"YYYY-MM"` (mis. `"2026-12"`) untuk filter bulanan & agregasi cepat |
| `note` | `String` | Catatan opsional (default `""`) |
| `createdAt` | `Long` | Epoch ms |
| `updatedAt` | `Long` | Epoch ms (sinkronisasi) |
| `isDeleted` | `Boolean` | *Soft delete* |
| `deletedAt` | `Long?` | Epoch ms saat soft delete |
| `syncStatus` | `String` | `PENDING` / `SYNCED` |

### 3.3 Tabel `budgets`

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | `String` (PK) | UUID |
| `userId` | `String` (index) | ID pemilik data |
| `categoryId` | `String` (index) | Kategori pengeluaran (`categories.id`) |
| `yearMonth` | `String` (index) | Format `"YYYY-MM"` |
| `limitAmount` | `Long` | Batas anggaran bulanan dalam rupiah |
| `createdAt` | `Long` | Epoch ms |
| `updatedAt` | `Long` | Epoch ms (sinkronisasi) |
| `isDeleted` | `Boolean` | *Soft delete* |
| `deletedAt` | `Long?` | Epoch ms saat soft delete |
| `syncStatus` | `String` | `PENDING` / `SYNCED` |

> Unique index disarankan pada `(userId, categoryId, yearMonth)` agar satu kategori tidak memiliki dua anggaran ganda di bulan yang sama.

### 3.4 Tabel `sync_metadata` (opsional ringan)
Menyimpan `lastSyncedAt: Long` per `userId` (atau cukup disimpan di **DataStore Preferences** dengan key `last_sync_<userId>`). Menggunakan DataStore lebih sederhana karena hanya 1 nilai per akun.

---

## 4. Struktur Data Cloud Firestore & Security Rules

Data di Firestore dipisahkan per dokumen pengguna:

```text
users/{uid}
  ├── categories/{categoryId}
  ├── transactions/{transactionId}
  └── budgets/{budgetId}
```

Field tiap dokumen identik dengan entitas Room (kecuali `syncStatus` yang hanya bersifat lokal).

### Rancangan Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{collection}/{docId} {
      allow read, write: if request.auth != null
                         && request.auth.uid == userId
                         && collection in ['categories', 'transactions', 'budgets'];
    }
    // Tolak semua akses lain secara default
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

### Strategi Sinkronisasi & Konflik (*Last-Write-Wins*)

1. **Push (lokal → Firestore):** Ambil semua baris dengan `userId = activeUserId` dan `syncStatus = PENDING`, kirim ke Firestore (termasuk yang `isDeleted = true`). Jika sukses, tandai `SYNCED`.
2. **Pull (Firestore → lokal):** Ambil dokumen yang memiliki `updatedAt > lastSyncedAt`.
3. **Resolusi konflik:**
   - Jika ID belum ada di Room → `INSERT` dengan `syncStatus = SYNCED`.
   - Jika ID sudah ada di Room:
     - Jika `remote.updatedAt > local.updatedAt` → timpa lokal dengan data remote, set `syncStatus = SYNCED`.
     - Jika `local.updatedAt >= remote.updatedAt` → pertahankan lokal (biarkan `PENDING` agar ter-push saat giliran berikutnya).
4. **Hapus:** tidak menghapus dokumen di Firestore; cukup kirim `isDeleted = true`, `deletedAt`, dan `updatedAt` terbaru agar perangkat lain ikut menandai terhapus.

---

## 5. Pemetaan Navigasi & Halaman

| Rute | Halaman | Akses |
| --- | --- | --- |
| `login` | Login / Daftar / Lupa Password | Layar awal jika belum login (Tahap 5) |
| `beranda` | Beranda | Bottom bar #1 |
| `riwayat` | Riwayat | Bottom bar #2 |
| `transaksi/form?id={id}` | Tambah / Edit Transaksi | Tombol `+` di tengah bottom bar / tap item transaksi |
| `anggaran` | Anggaran | Bottom bar #3 |
| `laporan` | Laporan | Bottom bar #4 |
| `pengaturan` | Pengaturan | Ikon gerigi di Beranda |
| `kategori` | Kategori | Menu di dalam Pengaturan |

---

## 6. Struktur Folder Proyek

```text
Celengan/
├── docs/
│   ├── PRD.md
│   └── TAHAP_1_RENCANA.md
├── DESIGN.md
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── font/                  # Plus Jakarta Sans
        │   ├── values/                # strings.xml (Bahasa Indonesia), themes.xml
        │   └── drawable/
        └── java/com/celengan/app/
            ├── CelenganApp.kt         # Application class & manual DI container
            ├── MainActivity.kt
            ├── core/
            │   ├── di/                # AppContainer (tanpa kompleksitas Hilt berlebih)
            │   ├── format/            # CurrencyFormatter (Rp1.000.000), DateFormatter
            │   ├── designsystem/
            │   │   ├── Color.kt       # Token mode terang dari DESIGN.md
            │   │   ├── Type.kt        # Plus Jakarta Sans + tabular-nums
            │   │   ├── Shape.kt       # 14dp input, 20dp card, pill
            │   │   ├── Theme.kt       # CelenganTheme (mode terang saja)
            │   │   └── components/    # Komponen Compose dari Stitch (Card, Button, Alert, List)
            │   └── navigation/        # Screen routes, NavHost, BottomBar + tombol +
            ├── data/
            │   ├── local/
            │   │   ├── CelenganDatabase.kt
            │   │   ├── dao/
            │   │   │   ├── CategoryDao.kt
            │   │   │   ├── TransactionDao.kt
            │   │   │   └── BudgetDao.kt
            │   │   ├── entity/
            │   │   │   ├── CategoryEntity.kt
            │   │   │   ├── TransactionEntity.kt
            │   │   │   └── BudgetEntity.kt
            │   │   └── SeedData.kt    # Kategori default untuk user baru
            │   ├── preferences/
            │   │   └── SessionPreferences.kt
            │   ├── remote/            # (Tahap 5) FirebaseAuthDataSource, FirestoreDataSource
            │   ├── sync/              # (Tahap 5) SyncWorker, SyncManager
            │   ├── backup/            # (Tahap 6) BackupManager (JSON), CsvExporter
            │   └── repository/
            │       ├── CategoryRepository.kt
            │       ├── TransactionRepository.kt
            │       ├── BudgetRepository.kt
            │       ├── AuthRepository.kt      # (Tahap 5)
            │       └── SyncRepository.kt      # (Tahap 5)
            ├── model/
            │   ├── Category.kt
            │   ├── Transaction.kt
            │   ├── Budget.kt
            │   ├── TransactionType.kt
            │   └── MonthlySummary.kt
            └── ui/
                ├── auth/              # Login / Daftar / Lupa Password
                ├── beranda/           # BerandaScreen & ViewModel
                ├── transaksi/         # AddEditTransactionScreen & ViewModel
                ├── riwayat/           # RiwayatScreen & ViewModel
                ├── anggaran/          # AnggaranScreen & ViewModel
                ├── laporan/           # LaporanScreen & ViewModel
                ├── kategori/          # KategoriScreen & ViewModel
                └── pengaturan/        # PengaturanScreen & ViewModel
```

---

## 7. Keputusan Produk yang Dikonfirmasi

- **Data lokal sebelum login (`local_default`):** Tidak dipindahkan ke akun Firebase saat login pertama di Tahap 5; tiap akun dimulai terpisah sesuai `userId`.
- **Ambang peringatan anggaran:** ≥ 80% untuk peringatan kuning (*Warning*) dan ≥ 100% untuk melewati batas (*Error*).
- **`minSdk`:** 26 (Android 8.0).
- **Tema:** Hanya mode terang (*light mode* saja, tanpa mode gelap dan tanpa opsi toggle tema).

---

## 8. Checklist Tahap Selanjutnya

1. **Tahap 1 (selesai):** PRD, `.gitignore`, `DESIGN.md` dari Stitch, rencana, struktur data, struktur folder.
2. **Tahap 2:** Kerangka proyek Android + Compose + Material 3, font & tema **mode terang** saja sesuai `DESIGN.md`, navigasi bawah + tombol `+`, ikon gerigi → Pengaturan → Kategori.
3. **Tahap 3:** Database Room (lengkap dengan `userId`, UUID, `updatedAt`, *soft delete*), kategori default, CRUD kategori (arsip) & transaksi.
4. **Tahap 4:** Layar Beranda, Riwayat (cari, filter bulan/kategori, hapus konfirmasi), Anggaran, dan Laporan (grafik per kategori + perbandingan bulan lalu).
5. **Tahap 5:** Panduan setup proyek Firebase, Login/Daftar/Lupa Password, Firestore Security Rules, sinkronisasi WorkManager.
6. **Tahap 6:** Backup/restore JSON, ekspor CSV, pengujian akhir & checklist rilis.
