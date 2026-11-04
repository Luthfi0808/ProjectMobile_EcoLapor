package com.ecolapor.app.laporan

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LaporanLingkungan(
    val id: String,
    val pemilik: String,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val foto: String,
    val dibuatPada: Long,
    val status: String = "Diterima"
) {
    fun tanggal(): String = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
        .format(Date(dibuatPada))
}
