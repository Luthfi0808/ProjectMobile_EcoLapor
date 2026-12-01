# Pengembangan fitur EcoLapor

## Struktur dan penamaan

Package, bahasa Kotlin, XML, dan pembagian fitur sebelumnya dipertahankan.
Nama halaman dalam spesifikasi dipetakan ke class yang sudah ada agar tidak muncul duplikat:

| Halaman | Class |
| --- | --- |
| Splash Screen | pembuka/PembukaEcoLaporActivity |
| LoginActivity | akun/MasukWargaActivity |
| MainActivity | utama/EcoLaporActivity |
| Beranda | beranda/BerandaLingkunganFragment |
| Buat Laporan | laporan/BuatLaporanActivity |
| Detail Laporan | laporan/DetailLaporanActivity |
| Aktivitas / Riwayat | laporan/PantauLaporanFragment |
| Profil | profil/ProfilWargaFragment |
| Jelajah Laporan | jelajah/JelajahLingkunganFragment |
| DetailActivity / informasi proyek | tentang/TentangEcoLaporActivity |

Sumber Kotlin berada di `app/src/main/java/com/ecolapor/app/`.

## File yang ditambahkan

- `laporan/PenyimpananLaporan.kt`: akses laporan melalui DAO Room dan lokasi foto.
- `laporan/LaporanDao.kt` dan `laporan/EcoLaporDatabase.kt`: query Room, database versi 2, dan migrasi dari SQLite versi 1.
- `laporan/BuatLaporanActivity.kt`: form, validasi, pemilih foto Android, dan penyimpanan.
- `laporan/DetailLaporanActivity.kt`: membaca laporan berdasarkan ID dari Intent.
- `profil/ProfilWargaFragment.kt`: profil, edit nama tampilan, statistik, informasi penyimpanan, dan logout.
- `jelajah/PanduanKategori.kt`: dialog ListView sederhana berisi sepuluh contoh permasalahan.
- Layout `activity_buat_laporan.xml`, `activity_detail_laporan.xml`, `fragment_profil_warga.xml`.
- `res/values/report_strings.xml`: teks dan pilihan kategori/status.
- `androidTest/.../LaporanFlowTest.kt`: pengujian form, pemilih foto nyata, dan penyimpanan.

## File yang diperbaiki

- `LaporanLingkungan.kt`: ID, pemilik, kategori, lokasi, deskripsi, foto, waktu, status.
- `LaporanLingkunganAdapter.kt`: menampilkan foto lokal/tanggal dan membuka detail; menggunakan kembali baris ListView.
- `BerandaLingkunganFragment.kt` dan layout: statistik, laporan terbaru, tombol buat, dan panduan kategori.
- `JelajahLingkunganFragment.kt` dan layout: pencarian teks dan filter kategori.
- `PantauLaporanFragment.kt` dan layout: riwayat pengguna serta filter status.
- `EcoLaporActivity.kt`, `menu_utama_ecolapor.xml`: empat menu bawah, termasuk Profil.
- `AndroidManifest.xml`: pendaftaran dua activity laporan yang tidak diekspor.
- `colors.xml`: palet grand design yang diberikan.
- Layout login: CardView putih bersudut membulat; tagline dibuat lebih mudah dibaca.
- Layout informasi proyek: latar belakang dan fitur utama.
- Layout lain: ukuran teks kecil diperbaiki dan XML dirapikan.
- `LoginFlowTest.kt`, `NavigationListTest.kt`: menyesuaikan alur baru dan menguji filter, profil, logout, serta pemulihan layar.

Pengecekan username/password dan kode splash tetap memakai cara sebelumnya.
Tidak ditambahkan LoginValidator, SessionManager, Compose, atau layanan eksternal.
Room dan KSP ditambahkan untuk tugas database. Model `LaporanLingkungan` menjadi Entity
dengan 9 atribut; rincian tabel dan langkah demonstrasi tersedia di README.

## Cara data disimpan

Database Room `ecolapor.db` mempunyai tabel `laporan`:
id, pemilik, judul, kategori, lokasi, deskripsi, foto, dibuat_pada, status.

ID memakai UUID. Tanggal dibuat ketika laporan dikirim. Status awal `Diterima`.
Pencarian database berdasarkan ID/pemilik memakai argumen query.
Jelajah memfilter data lokal berdasarkan kata kunci dan kategori; Aktivitas hanya data pemilik yang login.

Pemilih foto memakai OpenDocument. Akses URI dipertahankan selama mengisi formulir.
Saat mengirim, foto disalin ke `files/laporan_foto/` dengan nama unik.
Database menyimpan nama relatif berkas, sehingga foto tidak bergantung pada lokasi galeri asli.
Foto wajib berupa gambar yang dapat dibaca dan maksimal 20 MB.
Penyalinan dan penyimpanan dijalankan di thread terpisah; tombol kirim dinonaktifkan sementara.
Jika penyimpanan gagal, pengguna tetap di formulir dengan pesan kesalahan dan dapat mencoba lagi.
Izin URI dilepas setelah tidak diperlukan.

Tidak perlu izin akses seluruh galeri. Implementasi mengikuti
[dokumentasi pemilih dokumen Android](https://developer.android.com/training/data-storage/shared/documents-files).

Login tetap memakai SharedPreferences `ecolapor_session`:
`isLogin` dan `username`. Nama tampilan berada di `ecolapor_profil`.
Logout hanya menghapus sesi; data laporan tetap ada.
Intent memakai NEW_TASK dan CLEAR_TASK saat keluar agar tombol Back tidak membuka beranda lama.

## Cara menjalankan

1. Buka proyek di Android Studio dan Sync Gradle.
2. Jalankan modul app di Android API 29 atau lebih baru.
3. Masuk dengan `ecolapor` / `eco123`.
4. Pilih Buat Laporan, isi seluruh kolom, pilih kategori dan foto, lalu Kirim Laporan.
5. Buka Aktivitas atau Jelajah untuk melihat kembali laporan.

Contoh perintah PowerShell pada komputer ini:

```powershell
$env:JAVA_HOME = 'D:/Android Studio/jbr'
.\gradlew.bat :app:assembleDebug :app:lintDebug --offline --no-configuration-cache
.\gradlew.bat :app:connectedDebugAndroidTest --offline --no-configuration-cache
```

Hilangkan `--offline` jika dependency belum tersedia di cache pada komputer lain.
APK debug: `app/build/outputs/apk/debug/app-debug.apk`.
Laporan pengujian: `app/build/reports/androidTests/connected/debug/index.html`.
Laporan lint: `app/build/reports/lint-results-debug.html`.

## Skenario pengujian manual

1. Login kosong/salah: pesan kesalahan; akun benar: masuk ke Beranda.
2. Form kosong: ditolak. Isi teks tanpa kategori: ditolak. Tanpa foto: ditolak.
3. Pilih foto, batalkan pemilih, lalu pilih kembali. Isian tidak boleh hilang.
4. Isi data, putar layar sebelum mengirim: teks, kategori, dan foto tetap terisi.
5. Kirim: muncul pesan sukses dan detail dengan foto, tanggal, deskripsi, serta Diterima.
6. Kembali: jumlah di Beranda/Profil bertambah; laporan tampil di Aktivitas dan Jelajah.
7. Cari berdasarkan judul/lokasi, gabungkan dengan kategori, dan coba hasil kosong.
8. Aktivitas filter Semua menampilkan laporan baru. Diproses/Selesai kosong jika belum ada status tersebut.
9. Tutup paksa aplikasi dari pengaturan atau recent apps, lalu buka ulang. Sesi login dan data laporan tetap ada.
10. Hapus foto asli dari galeri setelah laporan tersimpan: salinan pada detail tetap dapat dibuka.
11. Profil > Pengaturan: nama kosong ditolak; nama valid tersimpan dan dipakai dalam sapaan.
12. Logout > Tidak: tetap di halaman. Logout > Ya: kembali ke Login. Back tidak membuka Beranda.
13. Login lagi: laporan yang sama tetap ada.
14. Buka panduan kategori dan Tentang EcoLapor, lalu kembali.

## Batas fungsi yang disengaja

Versi ini bekerja lokal. Tombol Kirim menyimpan laporan di perangkat, bukan mengirim ke instansi.
Tidak ada backend/admin sehingga status baru tidak otomatis berubah menjadi Diproses/Selesai.
Filter dan detail mendukung ketiga status; pengujian memakai data uji terpisah untuk memeriksanya.
Timeline tidak mengarang tanggal verifikasi atau penyelesaian.
Tidak ada Google Maps API, API key, maupun layanan berbayar.

Cadangan sumber sebelum perubahan tersedia di `build/pengembangan-ecolapor/sebelum-fitur-laporan.zip`.

## Hasil verifikasi pada emulator Android 10 (API 29)

- assembleDebug: berhasil.
- testDebugUnitTest: berhasil.
- connectedDebugAndroidTest: 6 pengujian, 0 gagal.
- lintDebug: 0 error; 62 peringatan nonfatal (termasuk resource lama yang tidak terpakai dan saran gaya/layout).
- Uji manual: membuat laporan dengan foto, force-stop aplikasi, membuka ulang melalui splash,
  lalu membuka riwayat/detail; data dan foto tetap tersedia.
- Emulator berisi satu laporan berjudul "Uji pemantauan ruang hijau", dengan deskripsi yang
  menyatakan bahwa ini data pengujian. Data tersebut tidak ditanamkan ke kode atau APK.

Screenshot pemeriksaan tersedia di build/pengembangan-ecolapor/.
