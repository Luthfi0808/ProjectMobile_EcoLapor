# Komponen pembelajaran dalam EcoLapor

| Materi | Implementasi |
| --- | --- |
| ViewBinding | Seluruh Activity, Fragment, dan baris laporan |
| CardView | Halaman masuk dan kartu ringkasan |
| Toolbar | Halaman masuk, tab utama, form, detail laporan, informasi proyek |
| Splash + SharedPreferences | PembukaEcoLaporActivity membaca isLogin |
| Intent | Masuk, halaman utama, buat laporan, detail laporan, informasi proyek |
| AlertDialog | Keluar akun, batal mengisi form, pengaturan profil |
| BottomNavigationView + Fragment | Beranda, Jelajah, Aktivitas, Profil |
| ListView sederhana | PanduanKategori: SimpleAdapter + simple_list_item_2 |
| Custom ArrayAdapter | LaporanLingkunganAdapter: foto, judul, lokasi, tanggal, status |
| Model | LaporanLingkungan |
| Glide | Memuat salinan foto lokal pada baris dan detail |
| Penyimpanan lokal tambahan | PenyimpananLaporan memakai DAO Room; Entity LaporanLingkungan memiliki 9 atribut |

Panduan kategori dibuka dari Beranda. Sepuluh contoh kategori lama tetap dapat dilihat.
Ketukan kategori membuka form dengan kategori terpilih.
Ketukan baris laporan membuka detail melalui Intent.

Login tetap memakai if–else langsung: username ecolapor dan password eco123.
Sesi login terpisah dari database laporan; keluar akun tidak menghapus laporan.

Lihat PANDUAN_PENGEMBANGAN.md untuk penjelasan file dan langkah pengujian.
