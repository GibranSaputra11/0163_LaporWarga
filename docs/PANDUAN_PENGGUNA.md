# Panduan Pengguna Aplikasi LaporWarga

**Sistem Pelaporan & Pemantauan Masalah Lingkungan Dusun**  
Versi Aplikasi: `1.0` (Selaras dengan `SRS-LAPORWARGA-v2.0`)  
Penyusun: Gibran Saputra (`20240140163`) — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta

---

## 1. Gambaran Umum

**LaporWarga** adalah aplikasi Android native (Kotlin + Jetpack Compose) yang mempermudah masyarakat dusun melaporkan masalah lingkungan secara transparan, mendukung laporan prioritas (*upvote*), berdiskusi secara kronologis, serta membantu **Pak Dukuh** memverifikasi dan menerbitkan catatan tindak lanjut resmi.

Aplikasi menggunakan **Navigasi Adaptif Berbasis Peran (*Role-Based UI*)**:
- **Warga (`WARGA`):** 4 menu utama — `Beranda`, `Tambah`, `Laporan Saya`, dan `Akun`.
- **Pak Dukuh (`PAK_DUKUH`):** 3 menu utama — `Beranda`, `Kelola`, dan `Akun`.

---

## 2. Akun & Masuk Aplikasi

### A. Masuk Satu Pintu (Warga & Pak Dukuh)
1. Buka aplikasi **LaporWarga** di perangkat atau Android Emulator.
2. Masukkan **Email Aktif** dan **Kata Sandi**, lalu tekan tombol **Masuk**.
3. Menu navigasi bawah otomatis menyesuaikan peran akun Anda.
4. Sesi login tersimpan secara lokal menggunakan **Jetpack DataStore** sehingga Anda tidak perlu login ulang setiap kali membuka aplikasi. Jika sesi berakhir, aplikasi otomatis mengarahkan kembali ke halaman Masuk dengan pemberitahuan.

> **Akun Pengujian Pak Dukuh (Seeder Bawaan):**  
> Email: `pakdukuh@gmail.com` · Kata Sandi: `12345678`

### B. Pendaftaran Akun Baru (Khusus Warga)
1. Pada halaman Masuk, tekan tautan **Daftar sekarang**.
2. Isi 5 kolom wajib:
   - **Username** (`3–30` karakter, tanpa simbol aneh)
   - **Email Aktif** (format email valid & unik)
   - **Nomor Telepon** (nomor HP Indonesia `10–15` digit diawali `08` atau `628`)
   - **Alamat / RT Lingkungan Dusun** (`5–100` karakter)
   - **Kata Sandi** (minimal `8` karakter)
3. Tekan **Daftar Akun**. Akun baru otomatis berperan sebagai **Warga**, lalu Anda akan diarahkan ke halaman Masuk.

---

## 3. Panduan Fitur Warga (`WARGA`)

### A. Memantau Laporan di Beranda
- **Laporan Prioritas:** Saat kondisi default (tanpa pencarian/filter, urutan *Terbaru*), kartu besar di bagian atas menampilkan laporan dengan dukungan (*upvote*) tertinggi.
- **Pencarian & Filter:** Gunakan kolom cari (*Cari laporan, lokasi...*), pilih 1 dari 4 kategori masalah (`Infrastruktur & Fasilitas Umum`, `Kebersihan & Lingkungan`, `Keamanan & Ketertiban Sosial`, `Bencana & Kondisi Darurat Lokal`), atau ubah urutan **Terbaru ↔ Voting Terbanyak**.
- **Muat Ulang (*Pull-to-Refresh*):** Tarik daftar ke bawah untuk memperbarui data terbaru dari server.
- **Dukungan (*Upvote*):** Tekan tombol dukungan pada kartu Beranda atau di dalam Detail Laporan untuk menambah atau membatalkan dukungan Anda (maksimal 1 dukungan per warga pada setiap laporan).

### B. Melihat Detail Laporan & Berdiskusi
1. Ketuk salah satu kartu laporan untuk membuka **Detail Laporan**.
2. Di bagian atas tersedia foto bukti, status laporan, identitas pelapor (hanya *username* demi privasi), dan **Banner Tindak Lanjut Resmi** dari Pak Dukuh (jika sudah diterbitkan).
3. Gulir ke zona **Diskusi Warga** untuk membaca komentar kronologis. Tulis pesan (`1–300` karakter) pada kolom bawah lalu tekan tombol kirim. Komentar bersifat permanen demi menjaga rekam jejak diskusi.

### C. Membuat Laporan Baru (Tab `Tambah`)
1. Ketuk area unggah foto di bagian atas untuk memilih **1 foto bukti (JPG/PNG, maks. 5 MB)** melalui **Android Photo Picker** (galeri perangkat).
2. Isi **Judul Laporan** (`5–100` karakter, minimal 2 kata), pilih **Kategori Masalah**, isi **Patokan Lokasi Dusun** (`5–100` karakter), dan tulis **Deskripsi Masalah** (`5–300` karakter).
3. Tekan **Kirim Laporan**. Laporan baru otomatis berstatus **Menunggu** dan tampil di **Laporan Saya** serta **Beranda**.

### D. Mengelola Laporan Pribadi (Tab `Laporan Saya`)
- Bagian atas menampilkan total laporan serta 4 kotak ringkasan status: **Menunggu**, **Diproses**, **Selesai**, dan **Ditolak**.
- **Status `Menunggu`:** Tombol **Edit Laporan** dan **Hapus** aktif. Anda dapat memperbarui teks atau mengganti foto bukti, maupun menghapus laporan (didahului dialog konfirmasi **Ya, Hapus**).
- **Status `Diproses` / `Selesai` / `Ditolak`:** Laporan terkunci (ditandai ikon gembok) dan tidak dapat diubah atau dihapus lagi.

---

## 4. Panduan Fitur Pak Dukuh (`PAK_DUKUH`)

### A. Mengelola Antrean Laporan (Tab `Kelola`)
1. Pilih tab status di bagian atas (**Menunggu** secara default, **Diproses**, **Selesai**, atau **Ditolak**).
2. Setiap kartu antrean menampilkan prioritas jumlah dukungan warga (*read-only*), nama pelapor, lokasi, serta indikator **Ada Pengumuman** jika banner tindak lanjut sudah diterbitkan.
3. Ketuk kartu atau tombol **Tinjau →** untuk membuka **Detail Kelola Laporan**.

### B. Verifikasi, Ubah Status, Banner Resmi & Moderasi Spam (`Detail Kelola Laporan`)
1. **Identitas Pelapor (Khusus Pak Dukuh):** Kartu biru muda menampilkan **Username**, **Nomor Telepon**, dan **Alamat / RT** pelapor untuk keperluan verifikasi lapangan.
2. **Perbarui Status Laporan:** Pilih status tujuan (`Menunggu`, `Diproses`, `Selesai`, atau `Ditolak`) lalu tekan **Simpan Status**.
3. **Catatan Tindak Lanjut Resmi (Maks. 1 Banner per Laporan):**
   - Jika belum ada pengumuman: tulis catatan (`5–300` karakter, minimal 2 kata) lalu tekan **Terbitkan Pengumuman**.
   - Jika sudah ada pengumuman: pratinjau banner tampil dengan tombol **Edit Pengumuman** dan **Hapus** (disertai dialog konfirmasi).
4. **Moderasi Laporan Spam:** Jika laporan terbukti palsu/spam, tekan **Hapus Laporan Spam / Tidak Valid** di bagian bawah dan konfirmasi pada dialog **Ya, Hapus**.

---

## 5. Halaman Akun & Keluar (*Logout*)

1. Buka tab **Akun** untuk melihat identitas lengkap akun (`Username`, `Email`, `Nomor Telepon`, `Alamat / RT`, dan `Peran Akun`).
2. Tekan tombol **Keluar (Logout)** lalu konfirmasi **Ya, Keluar** untuk menghapus sesi lokal dan kembali ke halaman Masuk.

---

## 6. Petunjuk Teknis Pengujian Lokal (Emulator + Backend)

1. Jalankan backend `0163_API_LaporWarga` di komputer lokal (`npm run dev` pada port `3000`) dengan PostgreSQL aktif.
2. Pastikan database telah terisi data awal kategori & akun Pak Dukuh (`npm run seed`).
3. Jalankan aplikasi `LaporWarga_Mobile` pada **Android Emulator** (`minSdk 24+`); aplikasi otomatis terhubung ke `http://10.0.2.2:3000/api/`.
4. Untuk pengujian REST API mandiri (PWS), dokumentasi interaktif tersedia online di **Swagger UI**: `https://0163-lapor-warga-pws.vercel.app/api-docs`.
