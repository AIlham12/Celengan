# Panduan Menghubungkan Firebase ke Aplikasi Celengan

Ikuti langkah berikut untuk mengaktifkan **Login/Daftar (Email & Password)** dan **sinkronisasi Cloud Firestore**:

## 1. Buat Proyek Firebase
1. Buka https://console.firebase.google.com/ lalu masuk dengan akun Google Anda.
2. Klik **Add project / Buat project**, beri nama **Celengan**.
3. Google Analytics bersifat opsional (boleh dimatikan). Klik **Create project**.

## 2. Tambahkan Aplikasi Android
1. Di halaman utama proyek Firebase, klik ikon **Android**.
2. Isi **Android package name**: `com.celengan.app` (wajib sama persis).
3. Isi **App nickname** (opsional): `Celengan`.
4. Klik **Register app**.
5. Unduh file **`google-services.json`**.
6. Letakkan file tersebut di:
   ```text
   D:\Downloads\Celengan\app\google-services.json
   ```
   *(File ini sudah dikecualikan di `.gitignore`, sehingga tidak akan ter-commit ke Git.)*

## 3. Aktifkan Firebase Authentication (Email/Password)
1. Di menu kiri Firebase Console, buka **Build → Authentication**.
2. Klik **Get started**.
3. Pada tab **Sign-in method**, pilih **Email/Password**.
4. Aktifkan sakelar **Enable** pertama (*Email/Password*), lalu klik **Save**.

## 4. Buat Cloud Firestore & Pasang Security Rules
1. Di menu kiri, buka **Build → Firestore Database**.
2. Klik **Create database**.
3. Pilih lokasi terdekat (mis. `asia-southeast2` Jakarta atau `asia-southeast1` Singapore).
4. Pilih **Start in production mode**, lalu klik **Create**.
5. Buka tab **Rules**.
6. Salin seluruh isi file **`firestore.rules`** dari folder root proyek (`D:\Downloads\Celengan\firestore.rules`), tempel ke editor Rules di Firebase Console, lalu klik **Publish**.

## 5. Build Ulang Aplikasi
Setelah `app/google-services.json` terpasang, build ulang proyek:
```powershell
.\gradlew.bat assembleDebug --no-daemon
```
Plugin `com.google.gms.google-services` di `app/build.gradle.kts` akan **aktif otomatis** begitu mendeteksi file `app/google-services.json`.

## 6. Cara Menguji di HP
1. Install APK terbaru.
2. Buka **Beranda → ikon gerigi (Pengaturan) → Masuk / Daftar akun**.
3. Pilih **Daftar** → buat akun dengan email & password (minimal 6 karakter).
4. Catat 1–2 transaksi di akun tersebut.
5. Buka **Firebase Console → Firestore Database → Data** → pastikan muncul `users/{uid}/categories` dan `users/{uid}/transactions` (nominal tersimpan sebagai integer).
6. Coba **Keluar akun** dari Pengaturan, lalu **Daftar** dengan email anggota keluarga lain → pastikan datanya terpisah total dan tidak bercampur.
7. Masuk kembali ke akun pertama → data akun pertama kembali tersinkronisasi dari cloud.
