# EcoLapor
**Lihat. Laporkan. Jaga.**

Aplikasi Android Kotlin + XML + ViewBinding untuk mencatat masalah lingkungan secara lokal.
Package tetap `com.ecolapor.app`; Android minimum API 29.

## Menjalankan
1. Buka folder proyek di Android Studio, lakukan Gradle Sync.
2. Pilih emulator/perangkat Android 10 atau lebih baru, lalu Run modul `app`.
3. Masuk menggunakan username `ecolapor` dan password `eco123`.
4. Siapkan foto di galeri perangkat untuk membuat laporan.

Tidak memerlukan API key atau backend. Gradle Sync mengunduh dependency Room dan KSP.
Font memakai sans-serif yang tersedia karena Plus Jakarta Sans belum ada di proyek.

## Fitur
- Splash dengan SharedPreferences `isLogin`, login lokal, dan konfirmasi keluar akun.
- Beranda: sapaan, jumlah laporan, laporan terbaru, panduan kategori, dan Buat Laporan.
- Form: judul, kategori, foto galeri, lokasi, deskripsi, validasi, serta konfirmasi penyimpanan.
- Detail: foto, kategori, lokasi, tanggal, deskripsi, status, dan tahapan perkembangan.
- Aktivitas: laporan milik pengguna dengan filter Semua, Diproses, Selesai.
- Jelajah: laporan di perangkat dengan pencarian dan filter kategori.
- Profil: nama tampilan yang bisa diubah, statistik, informasi penyimpanan, Tentang, dan Logout.
- Tentang EcoLapor: TabLayout dengan menu Informasi dan Panduan Laporan. Tab Informasi memuat penjelasan proyek; tab Panduan Laporan memakai RecyclerView, LinearLayoutManager, dan ViewHolder untuk 10 jenis masalah lingkungan. Tekan item untuk membuka form dengan kategori terpilih. Tab aktif dipertahankan saat rotasi layar.

## Penyimpanan dan status
Room mengelola database SQLite `ecolapor.db` untuk menyimpan laporan; salinan foto disimpan di folder internal aplikasi.
Menutup aplikasi, membuka ulang, dan keluar akun tidak menghapus laporan.
Menghapus data aplikasi atau mencopotnya menghapus penyimpanan lokal.
Laporan baru berstatus **Diterima** dan belum dikirim ke petugas.
Belum ada verifikasi admin atau perubahan status dari server.
Jelajah tidak mengambil laporan publik dari internet.

## Penerapan Room Database (tugas minimal 4 atribut)

Room diterapkan pada fitur **Buat Laporan**, lalu datanya dibaca oleh Beranda, Aktivitas,
Jelajah, Profil, dan Detail Laporan. Tabel `laporan` memiliki **9 atribut**:

| Atribut | Tipe Kotlin / SQLite | Kegunaan |
| --- | --- | --- |
| `id` | String / TEXT | Primary key, ID unik laporan |
| `pemilik` | String / TEXT | Username pembuat laporan |
| `judul` | String / TEXT | Judul masalah lingkungan |
| `kategori` | String / TEXT | Kategori masalah |
| `lokasi` | String / TEXT | Lokasi kejadian |
| `deskripsi` | String / TEXT | Penjelasan masalah |
| `foto` | String / TEXT | Nama berkas foto di penyimpanan internal |
| `dibuat_pada` | Long / INTEGER | Waktu dibuat dalam milidetik |
| `status` | String / TEXT | Status laporan, awalnya Diterima |

Kode utama berada di `app/src/main/java/com/ecolapor/app/laporan/`:

- `LaporanLingkungan.kt`: Entity dengan `@Entity`, `@PrimaryKey`, dan `@ColumnInfo`.
- `LaporanDao.kt`: DAO dengan `@Insert` dan `@Query` untuk simpan, baca, filter pemilik, cari ID, dan hapus.
- `EcoLaporDatabase.kt`: `@Database` versi 2, `Room.databaseBuilder`, dan migrasi versi 1 ke 2.
- `PenyimpananLaporan.kt`: penghubung fitur aplikasi dengan DAO Room.

Pembacaan berjalan pada `Dispatchers.IO` melalui coroutine yang mengikuti lifecycle layar;
penyimpanan beserta penyalinan foto tetap berjalan pada thread latar belakang.
Migrasi mempertahankan data tabel lama dan nama berkas foto. Tidak memakai migrasi destruktif.
Skema Room diekspor ke `app/schemas/` untuk dokumentasi dan pengembangan migrasi berikutnya.

Untuk demonstrasi: login, pilih **Buat Laporan**, isi judul, kategori, lokasi, deskripsi,
dan foto, lalu tekan **Kirim Laporan**. Buka **Aktivitas** dan detailnya, tutup lalu buka
ulang aplikasi untuk menunjukkan data tetap tersimpan. Di Android Studio, gunakan
**App Inspection > Database Inspector**, pilih proses `com.ecolapor.app`, lalu tabel
`laporan` pada `ecolapor.db`. Jalankan `SELECT * FROM laporan` untuk melihat 9 kolomnya.

`RoomLaporanTest.kt` menguji simpan/baca seluruh atribut, persistensi setelah database
dibuka ulang, urutan data, filter pemilik, penghapusan, serta migrasi database SQLite versi 1.
Pengujian ini menggunakan nama database terpisah dari database pengguna.

Verifikasi penerapan Room: build APK dan APK pengujian berhasil, lint tanpa error,
serta 6 pengujian emulator API 29 lulus (`RoomLaporanTest`, `LaporanFlowTest`,
`NavigationListTest`, dan `TentangEcoLaporTest`).

Referensi: [dokumentasi resmi Room](https://developer.android.com/jetpack/androidx/releases/room).

Lihat [panduan pengembangan dan pengujian](PANDUAN_PENGEMBANGAN.md),
[panduan video](PANDUAN_VIDEO.md), dan [pemetaan materi](PANDUAN_PERTEMUAN_7.md).

Video `deliverables/EcoLapor-demo.mp4` merupakan arsip versi sebelumnya (sebelum fitur laporan lokal).
