# LaporWarga — Aplikasi Android (Jetpack Compose)

Aplikasi Android native berbasis **Kotlin** dan **Jetpack Compose (Material Design 3)** untuk sistem **LaporWarga (Sistem Pelaporan dan Pemantauan Masalah Lingkungan Dusun)** yang dikembangkan 100% selaras dengan dokumen spesifikasi **`SRS-LAPORWARGA-v2.0`** — Proyek Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM), Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

---

## 1. Arsitektur & Teknologi

- **Bahasa & UI:** Kotlin + Jetpack Compose (Material Design 3) + Font **Inter**
- **Arsitektur:** MVVM (*Model-View-ViewModel*) dengan pemisahan state dari UI (`ContainerApp` + `PenyediaViewModel`)
- **Navigasi:** Navigation Compose (`PetaNavigasi.kt`) + *Role-Based Bottom Navigation* (`WARGA` 4 tab, `PAK_DUKUH` 3 tab) dengan animasi *expanding pill*
- **Jaringan & Serialisasi:** Retrofit + OkHttp (`AuthInterceptor` & `TokenAuthenticator` auto-refresh JWT) + Kotlinx Serialization
- **Media & Sesi Lokal:** Coil (`AsyncImage`), **Android Photo Picker** (`PickVisualMedia`, JPG/PNG maks. 5 MB tanpa akses kamera langsung), dan **Jetpack DataStore Preferences** (tanpa Room Database / SQLite)
- **Panduan Pengguna:** [docs/PANDUAN_PENGGUNA_LAPORWARGA.pdf](docs/PANDUAN_PENGGUNA_LAPORWARGA.pdf) *(User Manual bergambar format PDF)* & [docs/PANDUAN_PENGGUNA.md](docs/PANDUAN_PENGGUNA.md)

---

## 2. Cara Menjalankan di Android Emulator

1. Pastikan layanan backend **LaporWarga** (`0163_API_LaporWarga`) sudah berjalan lokal di `http://localhost:3000` dengan PostgreSQL aktif dan seeder telah dijalankan (`npm run seed`).
2. Buka folder proyek ini di **Android Studio**.
3. Lakukan **Gradle Sync** lalu jalankan pada **Android Emulator** (`minSdk 24` / Android 7.0+).
4. Aplikasi terhubung ke backend lokal melalui alamat emulator `http://10.0.2.2:3000/api/`.
5. **Akun Pak Dukuh (Seeder):** `pakdukuh@gmail.com` / `12345678` · Akun **Warga** dapat didaftarkan langsung melalui halaman **Daftar Akun Warga**.

---

## 3. Checklist Kepatuhan SRS v2.0 & 20 Activity Diagram

### A. Kebutuhan Fungsional & Non-Fungsional (`SRS Bab 3–6`)
- [x] **Autentikasi & Penyesuaian Peran (`REQ-AUTH-01..11`):** Registrasi Warga 5 kolom, Login satu pintu JWT Access + Refresh Token, simpan sesi lokal Jetpack DataStore tanpa Room/SQLite, auto-refresh token & penanganan *session expired*, Role-Based UI (Warga 4 tab / Pak Dukuh 3 tab), Halaman Akun & dialog konfirmasi Logout.
- [x] **Manajemen Laporan Masalah (`REQ-LPR-01..11`):** Formulir Tambah Laporan dengan 4 kategori bawaan & 1 foto bukti via Android Photo Picker (JPG/PNG tanpa kamera), status awal otomatis `MENUNGGU` + timestamp server, Halaman Detail Laporan publik bersih, Laporan Saya (Edit & Hapus khusus `MENUNGGU`, terkunci pada status lain), Menu Kelola Pak Dukuh (antrean 4 tab status, identitas kontak pelapor privat, ubah status, hapus spam), dan pencarian terpusat di Beranda.
- [x] **Catatan Tindak Lanjut (`REQ-TLJ-01..07`):** Pengelolaan maks. 1 banner pengumuman resmi per laporan khusus Pak Dukuh (terbitkan, edit, hapus dengan dialog konfirmasi) dan penayangan menonjol di Detail Laporan.
- [x] **Beranda, Pencarian & Filter (`REQ-BRD-01..07`):** Sapaan username, kartu laporan prioritas & daftar horizontal asinkron, pencarian kata kunci, filter 4 kategori, urutan Terbaru / Voting Terbanyak, *pull-to-refresh*, serta *empty/error state*.
- [x] **Diskusi Laporan (`REQ-DSK-01..07`):** Ruang obrolan kronologis permanen (1–300 karakter, tanpa edit/hapus) dengan penanda peran khusus `PAK DUKUH` dan *empty state*.
- [x] **Voting Laporan (`REQ-VOT-01..07`):** Toggle upvote khusus Warga (maks. 1 suara per warga per laporan, proteksi anti *double-submit*) dan tampilan *read-only* bagi Pak Dukuh.
- [x] **Keamanan, Stabilitas & Lokalisasi (`SRS Bab 5–6`):** Validasi ketat 3 lapis, dialog konfirmasi aksi permanen, privasi nomor telepon & alamat pelapor, serta 100% antarmuka Bahasa Indonesia.

### B. Verifikasi 20 Activity Diagram (`Appendix E & F`, Gambar 4–23)
| Peran | Daftar Activity Diagram SRS | Status |
|---|---|---|
| **Warga (10 Alur)** | Register (`Gbr. 4`), Login (`Gbr. 5`), Lihat Profil & Logout (`Gbr. 6`), Beranda (`Gbr. 7`), Tambah Laporan (`Gbr. 8`), Detail Laporan (`Gbr. 9`), Edit Laporan (`Gbr. 10`), Hapus Laporan (`Gbr. 11`), Komentar (`Gbr. 12`), Voting Laporan (`Gbr. 13`) | 10/10 Sesuai |
| **Pak Dukuh (10 Alur)** | Login (`Gbr. 14`), Lihat Profil & Logout (`Gbr. 15`), Beranda (`Gbr. 16`), Detail Laporan (`Gbr. 17`), Ubah Status Laporan (`Gbr. 18`), Hapus Laporan Spam (`Gbr. 19`), Terbitkan Banner Tindak Lanjut (`Gbr. 20`), Edit Banner (`Gbr. 21`), Hapus Banner (`Gbr. 22`), Komentar Pak Dukuh (`Gbr. 23`) | 10/10 Sesuai |

### C. Arsitektur & Pemenuhan Persyaratan Proyek
| No | Kategori Pedoman | Implementasi di LaporWarga |
|---|---|---|
| 1 | **Authentication** | Register Warga (5 kolom wajib), Login satu pintu Warga & Pak Dukuh, Access Token (JWT) + Refresh Token otomatis (`TokenAuthenticator` & `AuthInterceptor`), deteksi sesi kedaluwarsa, serta Logout dengan dialog konfirmasi. |
| 2 | **Authorization** | *Role-Based UI* untuk 2 peran (`WARGA` 4 tab & `PAK_DUKUH` 3 tab), pembatasan Edit/Hapus laporan pribadi khusus status `MENUNGGU`, akses identitas kontak pelapor privat & kelola status/banner/hapus spam khusus Pak Dukuh, serta validasi RBAC di server. |
| 3 | **Navigasi & Routing** | Multi-page app 100% menggunakan **Navigation Compose** (`PetaNavigasi.kt`, `NavHost`, `BottomNavLaporWarga` berbasis peran, 11 rute `DestinasiNavigasi` dengan argumen dinamis `laporanId`, serta isolasi state antar-akun). |
| 4 | **State Management** | Arsitektur **MVVM** (`ViewModel` + Compose State / `StateFlow`, terdiri atas **9 ViewModel**, `PenyediaViewModel`, `RepositoryLaporWarga`, dan `ContainerApp` yang terpisah dari lapisan UI). |
| 5 | **Tabel / Entitas Data** | **6 entitas inti berelasi** (`user`, `kategori`, `laporan`, `tindak_lanjut`, `komentar`, `voting`) pada PostgreSQL (dengan `ON DELETE CASCADE` saat laporan dihapus) yang seluruh datanya dimuat dinamis dari REST API ke UI. |
| 6 | **Fitur CRUDS Penuh** | **6 modul fitur SRS** mencakup CRUDS penuh: Autentikasi & Profil, Manajemen Laporan (Create, Read, Update, Delete, Search terpusat di Beranda), Catatan Tindak Lanjut Resmi (CRUD 1 banner), Beranda (Search, Filter 4 kategori, Sort, Pull-to-Refresh), Diskusi Kronologis, dan Voting Upvote Toggle. |
| 7 | **REST API Integration** | **Retrofit + OkHttp + Kotlinx Serialization** (`JSON` dan `multipart/form-data` untuk unggah 1 foto bukti JPG/PNG melalui `MultipartHelper`) serta **Coil** (`AsyncImage`) untuk pemuatan gambar asinkron. |
| 8 | **Database** | **PostgreSQL** + Sequelize ORM pada repositori backend (`0163_API_LaporWarga` / `0163_LaporWarga_PWS`), **tanpa Room Database / SQLite** di sisi Android. |
| 9 | **Media & Penyimpanan Lokal** | Pemilihan 1 foto bukti lokal (JPG/PNG maks. 5 MB) melalui **Android Photo Picker** (`PickVisualMedia`, tanpa akses kamera langsung) serta penyimpanan sesi token lokal menggunakan **Jetpack DataStore Preferences**. |
| 10 | **UI / UX** | 100% **Jetpack Compose + Material Design 3** dengan font lokal **Inter**, palet Navy/Teal (`Color.kt`, `Type.kt`, `Theme.kt`), lokalisasi penuh Bahasa Indonesia (`strings.xml`), validasi input inline ketat (`InputValidator`), *loading/empty/error state*, serta dialog konfirmasi blur/dim untuk aksi permanen. |

---

## 4. Progress Pengerjaan Harian (Berdasarkan Riwayat Git Commit)

Berikut adalah linimasa pengerjaan proyek **LaporWarga Mobile** yang direkonstruksi secara kronologis dari riwayat git commit:

### Minggu 1 (16 Desember 2026 – 22 Desember 2026)

- **Hari 1 — 16 Des 2026 | Inisialisasi, Design System & Sesi Lokal** (`8adf1d3`, `bf90219`, `12fdd95`, `f3a851d`, `cf372d2`, `02b8705`): Setup proyek Android Jetpack Compose, konfigurasi dependensi (Navigation Compose, ViewModel, Retrofit, OkHttp, Coil, DataStore Preferences, Material Icons Extended) & izin jaringan, penerapan Material 3 Theme (`Color.kt`, `Type.kt`, `Theme.kt`) + font lokal **Inter**, kelengkapan `strings.xml` Bahasa Indonesia, serta `SessionManager` berbasis Jetpack DataStore Preferences.
- **Hari 2 — 17 Des 2026 | Validasi Input, Lapisan Jaringan JWT & Autentikasi** (`bf82c02`, `37a031b`, `043381d`, `d868299`, `e7155c2`, `4bdc182`, `bfb9542`, `54b823b`, `7a36402`, `ec5c20e`, `b2687c8`, `383941f`, `f2bd18c`, `891cab9`, `3bbed72`, `0b6889c`, `67f86ff`, `d6aceb7`, `9b5b4e6`, `00e2800`): Pembuatan `InputValidator`, DTO autentikasi, Retrofit `ServiceApiLaporWarga`, `AuthInterceptor`, `TokenAuthenticator` (auto-refresh JWT), `RepositoryLaporWarga`, `ContainerApp`, `AuthViewModel`, `PenyediaViewModel`, antarmuka `HalamanLogin.kt` & `HalamanRegister.kt`, pemasangan logo resmi & Adaptive Launcher Icon, serta navigasi awal `PetaNavigasi.kt`.
- **Hari 3 — 18 Des 2026 | Komponen Global, Navigasi Peran & Halaman Akun** (`3a9c021`, `be9d465`, `d695faa`, `031fedb`, `abdb36f`, `3574a6d`, `5ca0170`, `f4843aa`, `029e438`, `68c2628`, `465d4a5`, `dbe8762`): Pembuatan komponen global (`StatusBadge`, `DialogKonfirmasi`, `StateViews`), definisi seluruh rute navigasi, `BottomNavLaporWarga` adaptif peran (`WARGA` 4 tab & `PAK_DUKUH` 3 tab), serta `AkunViewModel` dan `HalamanAkun.kt` (Hero Profil Navy, Kartu Identitas, dan Dialog Konfirmasi Logout).
- **Hari 4 — 19 Des 2026 | Halaman Beranda, Pencarian, Filter, Sort & Upvote** (`01da88b`, `2a57d08`, `9e9b218`, `98f463a`, `f014b13`, `4d0199f`, `e881de0`, `2934a87`, `23b3627`, `cd3d072`, `8fa1510`, `c18b925`, `488a004`, `c70ee4b`): Penambahan DTO `DataLaporan.kt`, utilitas `DateFormatter.kt`, endpoint & repositori Beranda + Voting, `BerandaViewModel` (debounce pencarian 350 ms, filter 4 kategori, pengurutan Terbaru/Voting Terbanyak, pull-to-refresh, anti *double-submit*), `UpvoteChip`, serta `HalamanBeranda.kt` (Hero Card Prioritas & daftar kartu horizontal).
- **Hari 5 — 20 Des 2026 | Halaman Detail Laporan, Banner Resmi & Diskusi Chat** (`fec4d96`, `7183fbe`, `3d7446e`, `ad6eb8e`, `55ab52a`, `f6a2795`, `8826d1e`, `4291658`, `79136f7`, `26a3d3e`, `e87981b`, `2f07ef0`, `d3d8ddc`): Penambahan API & repositori detail + komentar, `DetailLaporanViewModel`, komponen `BannerTindakLanjutCard` dua-nada, `ChatBubbleKomentar` (Warga lain, Pak Dukuh dengan badge khusus, dan bubble kanan pengguna sendiri), serta `HalamanDetailLaporan.kt` (hero foto, sheet putih, zona diskusi, dan sticky input komentar).
- **Hari 6 — 21 Des 2026 | Tambah, Edit Laporan & Laporan Saya (Warga)** (`f9c417e`, `cdce9fd`, `5ea4239`, `eacc34a`, `5123f21`, `8d73915`, `3fd63a6`, `0751f5b`, `8146998`, `52127a3`, `a8bdf08`, `2a12d70`, `ea21f38`, `ed8442b`, `5b4893d`, `c2601cf`, `1db3efc`, `a31c1b2`, `1725391`): Penambahan `MultipartHelper` validasi foto JPG/PNG maks. 5 MB via Android Photo Picker, `DataFormLaporan`, endpoint multipart buat/edit & hapus, `TambahLaporanViewModel`, `EditLaporanViewModel`, `LaporanSayaViewModel`, `HalamanTambahLaporan.kt`, `HalamanEditLaporan.kt`, `HalamanLaporanSaya.kt` (4 kotak ringkasan status, kontrol Edit & Hapus khusus `MENUNGGU`, indikator kunci status lain), serta penyambungan rute Warga di `PetaNavigasi.kt`.
- **Hari 7 — 22 Des 2026 | Menu Kelola Antrean & Detail Kelola Terpadu (Pak Dukuh)** (`d3c32fd`, `7cd3bda`, `c0e865f`, `330888e`, `f4024e9`, `a329c43`, `c07365e`, `ae08f8f`, `43f2356`, `94bd7a8`, `0878f9d`, `e691b62`, `9f525bd`, `e20669b`, `af1f2c3`, `9671afb`, `520e361`, `08269a5`): Penambahan `DataKelola.kt`, 6 endpoint & repositori Pak Dukuh, `KelolaViewModel` & `DetailKelolaViewModel`, `HalamanKelola.kt` (4 tab filter status & kartu antrean dengan prioritas dukungan), `HalamanDetailKelola.kt` (ringkasan laporan, kartu identitas pelapor privat, ubah status 4 pilihan, kelola banner tindak lanjut tambah/edit/hapus, serta moderasi hapus laporan spam), dan penyambungan penuh di `PetaNavigasi.kt` tanpa placeholder.

### Minggu 2 (23 Desember 2026 – 26 Desember 2026)

- **Hari 8 — 23 Des 2026 | Sinkronisasi Lintas Layar, Unit Test & Panduan Pengguna** (`35c7ed7`, `9ccdbad`, `7eb8d52`, `72d6f13`, `730a344`, `cfd9bc7`): Sinkronisasi auto-refresh Beranda setelah aksi lintas layar (tambah, edit, hapus, upvote, ubah status, banner, hapus spam), penambahan `InputValidatorTest.kt`, verifikasi `:app:testDebugUnitTest` & build `:app:assembleDebug` (`0 error`, `0 warning`), serta penyusunan panduan pengguna di [docs/PANDUAN_PENGGUNA.md](docs/PANDUAN_PENGGUNA.md).
- **Hari 9 — 26 Des 2026 | Pengujian Multi-Akun, Perbaikan Bug, Poles UI & Buku Panduan PDF** (`85c16b7`, `7955e6c`, `e6b2d77`, `e30985f`, `9a72a82`, `27f98b5`, `270f208`, `80a7ab9`): Perbaikan bug sisa state `ViewModel` saat berpindah antar-akun (`clearBackStack` + isolasi `sessionEpoch`), peningkatan visibilitas `DialogKonfirmasiAksi` (scrim gelap + blur Android 12+ & tombol sejajar), penyeragaman ikon dukungan jempol (`ThumbUp`) di seluruh layar, perapian label kartu `Identitas Pelapor`, animasi *expanding pill* Navy solid pada `BottomNavLaporWarga`, serta penyusunan **Buku Panduan Pengguna PDF bergambar 9 halaman** ([docs/PANDUAN_PENGGUNA_LAPORWARGA.pdf](docs/PANDUAN_PENGGUNA_LAPORWARGA.pdf)).
