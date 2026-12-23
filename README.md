# LaporWarga — Aplikasi Android (Jetpack Compose)

Aplikasi Android native berbasis **Kotlin** dan **Jetpack Compose (Material Design 3)** untuk sistem **LaporWarga (Sistem Pelaporan dan Pemantauan Masalah Lingkungan Dusun)** sesuai dokumen spesifikasi `SRS-LAPORWARGA-v2.0` — Proyek Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM), Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

---

## 1. Arsitektur & Teknologi

- **Bahasa & UI:** Kotlin + Jetpack Compose (Material Design 3) + Font Inter
- **Arsitektur:** MVVM (*Model-View-ViewModel*) dengan pemisahan state dari UI
- **Navigasi:** Navigation Compose + Role-Based Bottom Navigation (`WARGA` 4 tab, `PAK_DUKUH` 3 tab)
- **Jaringan & Serialisasi:** Retrofit + OkHttp (`AuthInterceptor` & `Authenticator` auto-refresh JWT) + Kotlinx Serialization
- **Media & Sesi Lokal:** Coil (`AsyncImage`), Android Photo Picker (`PickVisualMedia`, tanpa kamera langsung), dan **Jetpack DataStore Preferences** (tanpa Room Database / SQLite)

---

## 2. Cara Menjalankan di Android Emulator

1. Pastikan layanan backend **LaporWarga** (`0163_API_LaporWarga`) sudah berjalan lokal di `http://localhost:3000`.
2. Buka folder proyek ini di **Android Studio**.
3. Lakukan **Gradle Sync** lalu jalankan pada **Android Emulator** (`minSdk 24` / Android 7.0+).
4. Aplikasi terhubung ke backend lokal melalui alamat emulator `http://10.0.2.2:3000/api/`.

---

## 3. Status Fitur (Checklist SRS v2.0)

- [x] Setup Proyek, Dependensi (Navigation, Retrofit, Coil, DataStore) & Izin Jaringan
- [x] Design System Material 3 (Color Palette, Status Badges, Tipografi Inter) & Lokalisasi Bahasa Indonesia
- [x] Penyimpanan Sesi Lokal Berbasis Jetpack DataStore Preferences (`REQ-AUTH-05`)
- [x] Integrasi REST API, JWT Access Token & Auto-Refresh Token (`REQ-AUTH-06`)
- [x] Halaman Masuk & Registrasi Warga dengan Validasi Inline Ketat (`REQ-AUTH-01..11`)
- [x] Navigasi Role-Based UI & Halaman Akun + Dialog Konfirmasi Logout (`REQ-AUTH-07`, `REQ-AUTH-09`)
- [x] Halaman Beranda, Pencarian, Filter 4 Kategori, Sort, Pull-to-Refresh & Upvote (`REQ-BRD-01..07`, `REQ-VOT-01..07`)
- [x] Halaman Detail Laporan, Banner Tindak Lanjut Resmi & Diskusi Chat Bubble (`REQ-LPR-05`, `REQ-TLJ-03`, `REQ-DSK-01..07`)
- [x] Halaman Tambah & Edit Laporan dengan Android Photo Picker (`REQ-LPR-01..04`, `REQ-LPR-10`)
- [x] Halaman Laporan Saya (Edit & Hapus khusus Status Menunggu) (`REQ-LPR-06`, `REQ-LPR-08`)
- [x] Menu Kelola Laporan Pak Dukuh & Detail Kelola Terpadu (`REQ-LPR-07`, `REQ-TLJ-01..06`)
- [x] Sinkronisasi Auto-Refresh Lintas Layar, Unit Test Validator & Panduan Pengguna (`docs/PANDUAN_PENGGUNA.md`)

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **LaporWarga** yang direkonstruksi secara riil berdasarkan riwayat git commit:

### Minggu 1 (16 Desember 2026 – 22 Desember 2026)

- **Inisialisasi & Setup Lingkungan** (`8adf1d3`, `bf90219`): Initial commit proyek Android Jetpack Compose, registrasi plugin Kotlin Serialization, konfigurasi dependensi (Navigation Compose, ViewModel Compose, Retrofit, OkHttp, Coil, DataStore Preferences, Material Icons Extended), serta izin jaringan (`INTERNET`, `ACCESS_NETWORK_STATE`, `usesCleartextTraffic`).
- **Pondasi Desain Sistem & Lokalisasi** (`12fdd95`, `f3a851d`): Implementasi Material 3 Theme (`Color.kt`, `Type.kt`, `Theme.kt`) dengan palet Primary Navy (`#1E3A8A`), Accent Teal (`#0D9488`), token status badge, integrasi font lokal **Inter** (`res/font/`), serta string resources Bahasa Indonesia lengkap (`SRS 6.2`).
- **Manajemen Sesi Lokal** (`cf372d2`): Implementasi `SessionManager` berbasis Jetpack DataStore Preferences untuk menyimpan `accessToken`, `refreshToken`, identitas pengguna, peran (`WARGA` / `PAK_DUKUH`), serta deteksi sesi berakhir (`REQ-AUTH-05`, `REQ-AUTH-06`).
- **Validasi Input & Lapisan Jaringan REST API** (`bf82c02`, `37a031b`, `043381d`, `d868299`, `e7155c2`, `4bdc182`, `bfb9542`): Penambahan `InputValidator` ketat (nomor HP Indonesia, simbol terlarang, minimal kata), DTO autentikasi, Retrofit `ServiceApiLaporWarga`, `AuthInterceptor`, `TokenAuthenticator` (auto-refresh JWT), `RepositoryLaporWarga`, dan `ContainerApp`.
- **Halaman Masuk, Registrasi Warga & Navigasi Awal** (`54b823b`, `7a36402`, `ec5c20e`, `b2687c8`, `383941f`, `f2bd18c`, `891cab9`, `3bbed72`, `0b6889c`, `67f86ff`, `9b5b4e6`, `00e2800`): Implementasi `AuthViewModel` + `PenyediaViewModel`, antarmuka Halaman Masuk satu pintu (`HalamanLogin.kt`), logo resmi & Adaptive Launcher Icon, Halaman Registrasi 5 kolom wajib (`HalamanRegister.kt`), serta `PetaNavigasi.kt` dengan deteksi sesi awal dan penanganan sesi kedaluwarsa.
- **Komponen UI Reusable, Navigasi Role-Based & Halaman Akun** (`3a9c021`, `be9d465`, `d695faa`, `031fedb`, `abdb36f`, `3574a6d`, `5ca0170`, `f4843aa`, `029e438`, `68c2628`, `465d4a5`): Pembuatan komponen global (`StatusLaporanBadge`, `PeranPillBadge`, `DialogKonfirmasiAksi`, `LoadingStateView`, `EmptyStateView`, `ErrorStateView`), rute navigasi lengkap, `BottomNavLaporWarga` adaptif peran (`WARGA` 4 tab & `PAK_DUKUH` 3 tab), serta `AkunViewModel` dan `HalamanAkun.kt` (Hero Profil Navy, Kartu Identitas, dan Dialog Konfirmasi Logout).
- **Halaman Beranda, Pencarian, Filter Kategori, Sort & Upvote** (`01da88b`, `2a57d08`, `9e9b218`, `98f463a`, `f014b13`, `4d0199f`, `e881de0`, `2934a87`, `23b3627`, `cd3d072`, `8fa1510`, `c18b925`, `488a004`): Penambahan DTO laporan lengkap (`DataLaporan.kt`), utilitas format waktu (`DateFormatter.kt`), endpoint & repositori Beranda + Voting, `BerandaViewModel` (debounce pencarian, filter 4 kategori, pengurutan Terbaru/Voting Terbanyak, pull-to-refresh, proteksi anti *double-submit* upvote), komponen `UpvoteChip` adaptif peran, serta `HalamanBeranda.kt` (Hero Card Prioritas kondisi default & kartu horizontal laporan).
- **Halaman Detail Laporan, Banner Resmi & Diskusi Gaya Chat** (`fec4d96`, `7183fbe`, `3d7446e`, `ad6eb8e`, `55ab52a`, `f6a2795`, `8826d1e`, `4291658`, `79136f7`, `26a3d3e`, `e87981b`, `2f07ef0`, `d3d8ddc`): Implementasi DTO & API detail + komentar, `DetailLaporanViewModel` (upvote & kirim komentar permanen), komponen `BannerTindakLanjutCard` dua-nada, `ChatBubbleKomentar` (Warga lain, Pak Dukuh dengan badge khusus, dan bubble kanan pengguna sendiri), serta `HalamanDetailLaporan.kt` (hero foto full-bleed, sheet putih overlapping, zona diskusi `#F3F4F6`, dan sticky input komentar).
- **Halaman Tambah & Edit Laporan dengan Android Photo Picker** (`f9c417e`, `cdce9fd`, `5ea4239`, `eacc34a`, `5123f21`, `8d73915`, `0751f5b`, `8146998`, `52127a3`, `a8bdf08`, `2a12d70`, `ea21f38`): Penambahan `MultipartHelper` validasi foto JPG/PNG maks 5 MB, state `FormLaporanState`, endpoint & repositori multipart buat/edit serta hapus laporan, `TambahLaporanViewModel`, `EditLaporanViewModel`, komponen reusable `AreaFotoBuktiPicker`, `GridPilihKategori`, `FormIsianLaporan`, `FormLaporanBody`, integrasi `ActivityResultContracts.PickVisualMedia` pada `HalamanTambahLaporan.kt`, serta layar `HalamanEditLaporan.kt`.
- **Halaman Laporan Saya & Penyambungan Navigasi Warga** (`3fd63a6`, `ed8442b`, `5b4893d`, `c2601cf`, `1db3efc`, `a31c1b2`, `1725391`): Pembuatan `LaporanSayaViewModel`, header ringkasan 4 status (`Menunggu`, `Diproses`, `Selesai`, `Ditolak`), `KartuLaporanPribadi` dengan tombol Edit & Hapus khusus status `MENUNGGU` serta indikator kunci untuk status lainnya, `LaporanSayaBody`, `HalamanLaporanSayaScreen` dengan *pull-to-refresh* & dialog konfirmasi hapus permanen, serta penyambungan penuh rute Tambah, Edit, dan Laporan Saya di `PetaNavigasi.kt`.
- **Menu Kelola Antrean & Detail Kelola Terpadu Pak Dukuh** (`d3c32fd`, `7cd3bda`, `c0e865f`, `330888e`, `f4024e9`, `a329c43`, `c07365e`, `ae08f8f`, `43f2356`, `94bd7a8`, `0878f9d`, `e691b62`, `9f525bd`, `e20669b`, `af1f2c3`, `9671afb`, `520e361`, `08269a5`): Penambahan DTO `DataKelola.kt`, 6 endpoint & repositori khusus Pak Dukuh, `KelolaViewModel` & `DetailKelolaViewModel`, `HalamanKelola.kt` (header badge Pak Dukuh, 4 tab filter status dengan jumlah antrean, kartu antrean dengan indikator dukungan *read-only* & aksi Tinjau), `HalamanDetailKelola.kt` (ringkasan laporan, kartu identitas pelapor privat, ubah status 4 pilihan, kelola banner tindak lanjut resmi 2 state tambah/edit/hapus, serta moderasi hapus laporan spam), dan penyambungan navigasi penuh tanpa placeholder di `PetaNavigasi.kt`.

### Minggu 2 (23 Desember 2026 — Code Freeze & Verifikasi)

- **Sinkronisasi Auto-Refresh Lintas Layar** (`35c7ed7`, `9ccdbad`, `7eb8d52`): Pembaruan pemicu muat ulang otomatis Beranda pada `DetailLaporanViewModel`, `LaporanSayaViewModel`, `HalamanBeranda.kt`, dan `PetaNavigasi.kt` setiap kali ada perubahan data (tambah, edit, hapus laporan, toggle upvote, ubah status, pengumuman resmi, dan hapus spam), serta reset state bersih saat logout/sesi berakhir.
- **Unit Test, Build APK & Panduan Pengguna** (`72d6f13`, `730a344`): Penambahan unit test `InputValidatorTest.kt` (validasi nomor telepon Indonesia, karakter aman, minimal kata, dan proteksi tag HTML), verifikasi penuh `:app:testDebugUnitTest` dan build `:app:assembleDebug` (`0 error`, `0 warning`), serta penyusunan dokumentasi panduan lengkap untuk Warga & Pak Dukuh pada [docs/PANDUAN_PENGGUNA.md](docs/PANDUAN_PENGGUNA.md).
