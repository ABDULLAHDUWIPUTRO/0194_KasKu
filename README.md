# KasKu — Aplikasi Pengelolaan Keuangan Pribadi (Android)

Aplikasi mobile **KasKu** dikembangkan sebagai **Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026**, Teknologi Informasi, Universitas Muhammadiyah Yogyakarta (UMY). Aplikasi ini dibangun menggunakan **Kotlin + Jetpack Compose (Material 3)** dengan arsitektur **MVVM** dan terhubung ke REST API Node.js + Express + MySQL.

## Identitas Mahasiswa
- **Nama:** Abdullah Duwiputro
- **NIM:** 20240140194
- **Kelas / Mata Kuliah:** Pengembangan Aplikasi Mobile (PAM) 2026
- **Repository Mobile:** `https://github.com/ABDULLAHDUWIPUTRO/0194_KasKu.git`
- **Repository Backend API:** `https://github.com/ABDULLAHDUWIPUTRO/0194_API_KasKu.git`

## Tech Stack
- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3
- **Arsitektur:** MVVM (Model–View–ViewModel) + Repository Pattern + Manual DI (`AppContainer`)
- **Navigasi:** Navigation Compose (role-based `admin` & `pengguna`)
- **Networking:** Retrofit 2, Gson Converter, OkHttp Logging Interceptor, `AuthInterceptor` & `TokenAuthenticator` (JWT auto-refresh)
- **Penyimpanan Lokal:** Preferences DataStore (sesi & JWT token) dan Java File API (`context.filesDir/laporan_csv`) untuk ekspor laporan `.csv` offline *(tanpa Room Database)*

## Fitur Utama
1. **Autentikasi & Otorisasi Berbasis Peran:** Register, Login, auto-refresh JWT token, dan Logout (`admin` & `pengguna`).
2. **CRUDS Kategori (Admin):** Tambah, lihat, ubah, cari (`?q=`), dan hapus kategori transaksi (dengan proteksi FK `RESTRICT`).
3. **CRUDS Dompet (Pengguna):** Kelola dompet & saldo manual, lengkap dengan pencarian dan validasi relasi.
4. **Beranda Ringkasan:** Menampilkan `total_pemasukan`, `total_pengeluaran`, dan `selisih` dari server (`GET /api/ringkasan`).
5. **CRUDS Transaksi (Pengguna):** Input transaksi dengan dropdown dompet/kategori & DatePicker, pencarian, detail, edit, dan hapus.
6. **CRUDS Anggaran (Pengguna):** Target anggaran per kategori dengan indikator progress bar.
7. **CRUDS Target Tabungan (Pengguna):** Kelola target tabungan per dompet dengan progress bar, status, dan DatePicker.
8. **Laporan CSV Offline:** Ekspor transaksi ke file `laporan_<yyyyMMdd_HHmmss>.csv`, baca daftar laporan tersimpan, dan hapus file secara offline.

## Akun Demo (Hasil Seed Backend)
| Peran | Email | Password |
| :--- | :--- | :--- |
| Admin | `admin@kasku.com` | `admin123` |
| Pengguna | `user@kasku.com` | `user123` |

## Cara Menjalankan Proyek
1. Jalankan **MySQL** di **Laragon** (port `3306`, database `kasku_db`).
2. Clone dan jalankan backend **`0194_API_KasKu`** (`npm install`, sesuaikan `.env`, jalankan seed, lalu `npm start`). Swagger UI tersedia di `http://localhost:3000/api-docs`.
3. Buka folder **`0194_KasKu`** di **Android Studio**.
4. Pastikan base URL di `ApiConfig.kt` mengarah ke backend (default emulator Android: `http://10.0.2.2:3000/api/`).
5. Sinkronkan Gradle dan jalankan aplikasi pada emulator atau perangkat fisik (Android API 24+).

## Laporan Progres Pengembangan (Commit Harian)

📅 **Hari 1 (23 Desember 2026) — Setup Proyek, Tema, Util, DataStore & Networking**
- `d6735d2` — chore: initial Android Studio Jetpack Compose project (0194_KasKu)
- `6914f25` — build: add retrofit, navigation, viewmodel, datastore deps and network manifest
- `4fd8400` — feat(res): add id-ID strings, dimens, and Material 3 KasKu theme
- `3053995` — feat(util): add Rupiah/date formatters and strict input validators
- `795a410` — feat(ui): add reusable Loading, EmptyState, SearchBar, and DeleteConfirmDialog
- `ed8a168` — feat(local): implement SessionManager with DataStore for JWT and role
- `655d27a` — feat(model): add API DTOs, Resource wrapper, and safeApiCall error parser
- `45d3bd1` — feat(network): setup RetrofitClient, AuthInterceptor, TokenAuthenticator, and AppContainer

📅 **Hari 2 (24 Desember 2026) — Autentikasi, Navigasi Role-Based & CRUDS Kategori**
- `b3a99e9` — feat(auth): add AuthRepository and wire into AppContainer
- `99682be` — feat(auth): implement AuthViewModel and AppViewModelProvider
- `8dacae8` — feat(auth): build LoginScreen and RegisterScreen with validation
- `fa182a8` — feat(nav): add Routes and role-based MainScaffold with BottomNavigationBar
- `2afe87b` — feat(nav): wire role-based AppNavHost into MainActivity
- `dd4c5ed` — feat(kategori): add KategoriRepository and register in AppContainer
- `67bd967` — feat(kategori): implement KategoriViewModel with search and CRUD states
- `106c686` — feat(kategori): build KategoriScreen with search, form dialog, and delete confirm

📅 **Hari 3 (25 Desember 2026) — CRUDS Dompet, Ringkasan Beranda & CRUDS Transaksi**
- `2a2a8b4` — feat(dompet): add DompetRepository and register in AppContainer
- `1536a53` — feat(dompet): implement DompetViewModel with search and CRUD states
- `282dc5c` — feat(dompet): build DompetScreen with search, form dialog, and delete confirm
- `b8974ca` — feat(transaksi): add TransaksiRepository with ringkasan endpoint
- `31d0261` — feat(beranda): implement BerandaViewModel and BerandaScreen with ringkasan
- `9f72c9a` — feat(transaksi): implement TransaksiViewModel with search and CRUD states
- `a94850b` — feat(transaksi): build TransaksiFormDialog with dropdowns and DatePicker
- `0e6a981` — feat(transaksi): build TransaksiScreen with search, detail, edit, and delete confirm

📅 **Hari 4 (28 Desember 2026) — CRUDS Anggaran, Target Tabungan, Laporan CSV Offline & Bugfix DI**
- `c2a452a` — feat(anggaran): add AnggaranRepository and register in AppContainer
- `0763892` — feat(anggaran): implement AnggaranViewModel with search and CRUD states
- `caeb022` — feat(anggaran): build AnggaranScreen with progress bar and CRUD dialogs
- `62a2f78` — feat(target): add TargetRepository and register in AppContainer
- `2fa9faf` — feat(target): implement TargetViewModel with search and CRUD states
- `b9c30f7` — feat(target): build TargetScreen with progress bar, DatePicker, and CRUD dialogs
- `e7a07bd` — feat(storage): implement CsvReportHelper using Java File API for offline CSV
- `00b22e5` — feat(laporan): add LaporanTersimpanScreen and CSV export actions on TransaksiScreen
- `5ea4a11` — fix(di): register all 7 ViewModel initializers in AppViewModelProvider
- `a21ff1b` — fix(di): register all 7 ViewModel initializers in AppViewModelProvider