package com.ecolapor.app.laporan

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "laporan")
data class LaporanLingkungan(
    @PrimaryKey
    val id: String,
    val pemilik: String,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val foto: String,
    @ColumnInfo(name = "dibuat_pada") val dibuatPada: Long,
    val status: String = "Diterima"
) {
    fun tanggal(): String = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
        .format(Date(dibuatPada))
}
