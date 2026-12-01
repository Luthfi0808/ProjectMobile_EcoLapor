package com.ecolapor.app.laporan

import android.content.Context
import java.io.Closeable
import java.io.File

/** Penghubung fitur laporan dengan Room. Buka dan tutup di dalam blok IO/use. */
class PenyimpananLaporan(context: Context) : Closeable {
    private val database = EcoLaporDatabase.buka(context)
    private val dao = database.laporanDao()

    fun simpan(laporan: LaporanLingkungan) = dao.simpan(laporan)
    fun semua(): List<LaporanLingkungan> = dao.semua()
    fun milik(username: String): List<LaporanLingkungan> = dao.milik(username)
    fun cari(id: String): LaporanLingkungan? = dao.cari(id)
    fun hapus(id: String) = dao.hapus(id)

    override fun close() = database.close()

    companion object {
        fun foto(context: Context, nama: String): File = File(File(context.filesDir, "laporan_foto"), nama)
    }
}
