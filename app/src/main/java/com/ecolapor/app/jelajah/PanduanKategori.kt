package com.ecolapor.app.jelajah

import android.content.Context
import android.content.Intent
import android.widget.SimpleAdapter
import androidx.appcompat.app.AlertDialog
import com.ecolapor.app.R
import com.ecolapor.app.laporan.BuatLaporanActivity

// ListView bawaan dialog mempertahankan latihan SimpleAdapter dan simple_list_item_2.
object PanduanKategori {
    fun tampilkan(context: Context) {
        val data = listOf(
            mapOf("title" to "Sampah menumpuk", "desc" to "Tumpukan sampah di jalan atau fasilitas umum.", "kategori" to "Sampah"),
            mapOf("title" to "Drainase tersumbat", "desc" to "Saluran air tersumbat sampah atau endapan.", "kategori" to "Drainase"),
            mapOf("title" to "Pencemaran air", "desc" to "Air sungai atau selokan tercemar limbah.", "kategori" to "Air"),
            mapOf("title" to "Pohon tumbang", "desc" to "Pohon roboh yang menghalangi jalan warga.", "kategori" to "Pohon"),
            mapOf("title" to "Polusi udara", "desc" to "Asap dan debu yang mengganggu lingkungan.", "kategori" to "Polusi"),
            mapOf("title" to "Pembakaran sampah", "desc" to "Pembakaran terbuka yang menimbulkan asap.", "kategori" to "Polusi"),
            mapOf("title" to "Limbah sembarangan", "desc" to "Pembuangan sisa usaha ke tanah atau sungai.", "kategori" to "Lainnya"),
            mapOf("title" to "Genangan air", "desc" to "Air menggenang di jalan dan sekitar rumah.", "kategori" to "Drainase"),
            mapOf("title" to "Ruang hijau rusak", "desc" to "Tanaman dan taman umum yang rusak.", "kategori" to "Pohon"),
            mapOf("title" to "Sampah di sungai", "desc" to "Sampah hanyut yang menghambat aliran sungai.", "kategori" to "Sampah")
        )
        val adapter = SimpleAdapter(context, data, android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"), intArrayOf(android.R.id.text1, android.R.id.text2))
        AlertDialog.Builder(context).setTitle(R.string.category_guide)
            .setAdapter(adapter) { _, position ->
                context.startActivity(Intent(context, BuatLaporanActivity::class.java)
                    .putExtra("kategori", data[position]["kategori"]))
            }.setNegativeButton(R.string.back, null).show()
    }
}
