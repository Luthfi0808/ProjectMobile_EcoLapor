package com.ecolapor.app.jelajah

import android.content.Context
import android.content.Intent
import android.widget.SimpleAdapter
import androidx.appcompat.app.AlertDialog
import com.ecolapor.app.R
import com.ecolapor.app.laporan.BuatLaporanActivity

data class PanduanLingkungan(val judul: String, val deskripsi: String, val kategori: String)

// Data yang sama dipakai oleh dialog Beranda dan RecyclerView pada halaman Tentang.
object PanduanKategori {
    val daftar = listOf(
        PanduanLingkungan("Sampah menumpuk", "Tumpukan sampah di jalan atau fasilitas umum.", "Sampah"),
        PanduanLingkungan("Drainase tersumbat", "Saluran air tersumbat sampah atau endapan.", "Drainase"),
        PanduanLingkungan("Pencemaran air", "Air sungai atau selokan tercemar limbah.", "Air"),
        PanduanLingkungan("Pohon tumbang", "Pohon roboh yang menghalangi jalan warga.", "Pohon"),
        PanduanLingkungan("Polusi udara", "Asap dan debu yang mengganggu lingkungan.", "Polusi"),
        PanduanLingkungan("Pembakaran sampah", "Pembakaran terbuka yang menimbulkan asap.", "Polusi"),
        PanduanLingkungan("Limbah sembarangan", "Pembuangan sisa usaha ke tanah atau sungai.", "Lainnya"),
        PanduanLingkungan("Genangan air", "Air menggenang di jalan dan sekitar rumah.", "Drainase"),
        PanduanLingkungan("Ruang hijau rusak", "Tanaman dan taman umum yang rusak.", "Pohon"),
        PanduanLingkungan("Sampah di sungai", "Sampah hanyut yang menghambat aliran sungai.", "Sampah")
    )

    // ListView bawaan dialog mempertahankan latihan SimpleAdapter dan simple_list_item_2.
    fun tampilkan(context: Context) {
        val data = daftar.map { mapOf("title" to it.judul, "desc" to it.deskripsi) }
        val adapter = SimpleAdapter(context, data, android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"), intArrayOf(android.R.id.text1, android.R.id.text2))
        AlertDialog.Builder(context).setTitle(R.string.category_guide)
            .setAdapter(adapter) { _, position ->
                context.startActivity(Intent(context, BuatLaporanActivity::class.java)
                    .putExtra("kategori", daftar[position].kategori))
            }.setNegativeButton(R.string.back, null).show()
    }
}
