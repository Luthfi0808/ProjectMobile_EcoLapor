# Panduan demonstrasi EcoLapor

Video lama di deliverables/EcoLapor-demo.mp4 merupakan arsip sebelum fitur laporan lokal.
Gunakan urutan berikut untuk merekam versi terbaru.

1. Tunjukkan package com.ecolapor.app dan folder pembuka, akun, utama, beranda, jelajah, laporan, profil, tentang.
2. Perlihatkan res/layout, res/menu, res/values/colors.xml, dan AndroidManifest.xml.
3. Buka aplikasi: splash, logo, nama, tagline, lalu login.
4. Jelaskan if username == "ecolapor" && password == "eco123" di MasukWargaActivity.
   Kedua input wajib benar; perbandingan membedakan huruf besar/kecil. Password tidak disimpan.
5. Perlihatkan SharedPreferences isLogin dan Intent menuju EcoLaporActivity.
6. Di Beranda, tunjukkan sapaan, jumlah laporan, dan tombol Buat Laporan.
7. Coba formulir kosong, lalu lengkapi judul, kategori, foto galeri, lokasi, dan deskripsi.
8. Kirim laporan. Tunjukkan pesan sukses, detail foto, tanggal, deskripsi, status, dan perkembangan.
9. Buka Aktivitas dan Jelajah: cari laporan, pilih kategori, gunakan filter status, buka detail.
10. Buka Profil: statistik, pengaturan nama, informasi penyimpanan, dan Tentang EcoLapor.
11. Buka panduan kategori untuk menunjukkan ListView sederhana dari materi praktikum.
12. Tutup paksa aplikasi, buka kembali: langsung masuk karena isLogin true, laporan tetap tersimpan.
13. Logout > Tidak, kemudian Logout > Ya. Tekan Back untuk menunjukkan halaman utama tidak terbuka.

Jelaskan bahwa Room mengelola database SQLite dan salinan foto menyimpan laporan di perangkat.
Tunjukkan `LaporanLingkungan` sebagai Entity dengan 9 atribut, `LaporanDao`, dan
`EcoLaporDatabase`, lalu demonstrasikan simpan laporan dan buka ulang dari Aktivitas.
Versi ini belum terhubung ke petugas, sehingga laporan baru berstatus Diterima.
Diproses/Selesai baru dapat berasal dari penanganan petugas pada pengembangan berikutnya.
Rincian kode dan pengujian terdapat di PANDUAN_PENGEMBANGAN.md.
