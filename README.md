# EcoLapor
**Lihat. Laporkan. Jaga.**

Aplikasi Android Kotlin + XML + ViewBinding untuk mencatat masalah lingkungan secara lokal.
Package tetap `com.ecolapor.app`; Android minimum API 29.

## Menjalankan
1. Buka folder proyek di Android Studio, lakukan Gradle Sync.
2. Pilih emulator/perangkat Android 10 atau lebih baru, lalu Run modul `app`.
3. Masuk menggunakan username `ecolapor` dan password `eco123`.
4. Siapkan foto di galeri perangkat untuk membuat laporan.

Tidak ada API key, backend, atau dependency aplikasi baru yang perlu dikonfigurasi.
Font memakai sans-serif yang tersedia karena Plus Jakarta Sans belum ada di proyek.

## Fitur
- Splash dengan SharedPreferences `isLogin`, login lokal, dan konfirmasi keluar akun.
- Beranda: sapaan, jumlah laporan, laporan terbaru, panduan kategori, dan Buat Laporan.
- Form: judul, kategori, foto galeri, lokasi, deskripsi, validasi, serta konfirmasi penyimpanan.
- Detail: foto, kategori, lokasi, tanggal, deskripsi, status, dan tahapan perkembangan.
- Aktivitas: laporan milik pengguna dengan filter Semua, Diproses, Selesai.
- Jelajah: laporan di perangkat dengan pencarian dan filter kategori.
- Profil: nama tampilan yang bisa diubah, statistik, informasi penyimpanan, Tentang, dan Logout.
- Tentang EcoLapor: informasi proyek dan ketentuan halaman detail praktikum tetap tersedia.

## Penyimpanan dan status
SQLite menyimpan data laporan; salinan foto disimpan di folder internal aplikasi.
Menutup aplikasi, membuka ulang, dan keluar akun tidak menghapus laporan.
Menghapus data aplikasi atau mencopotnya menghapus penyimpanan lokal.
Laporan baru berstatus **Diterima** dan belum dikirim ke petugas.
Belum ada verifikasi admin atau perubahan status dari server.
Jelajah tidak mengambil laporan publik dari internet.

Lihat [panduan pengembangan dan pengujian](PANDUAN_PENGEMBANGAN.md),
[panduan video](PANDUAN_VIDEO.md), dan [pemetaan materi](PANDUAN_PERTEMUAN_7.md).

Video `deliverables/EcoLapor-demo.mp4` merupakan arsip versi sebelumnya (sebelum fitur laporan lokal).
