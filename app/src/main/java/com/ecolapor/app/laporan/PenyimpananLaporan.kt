package com.ecolapor.app.laporan

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

// Database bawaan Android. Data laporan terpisah dari preferensi login.
class PenyimpananLaporan(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "ecolapor.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE laporan (
                id TEXT PRIMARY KEY,
                pemilik TEXT NOT NULL,
                judul TEXT NOT NULL,
                kategori TEXT NOT NULL,
                lokasi TEXT NOT NULL,
                deskripsi TEXT NOT NULL,
                foto TEXT NOT NULL,
                dibuat_pada INTEGER NOT NULL,
                status TEXT NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versi pertama; migrasi ditambahkan saat struktur database berubah.
    }

    fun simpan(laporan: LaporanLingkungan) {
        val values = ContentValues().apply {
            put("id", laporan.id)
            put("pemilik", laporan.pemilik)
            put("judul", laporan.judul)
            put("kategori", laporan.kategori)
            put("lokasi", laporan.lokasi)
            put("deskripsi", laporan.deskripsi)
            put("foto", laporan.foto)
            put("dibuat_pada", laporan.dibuatPada)
            put("status", laporan.status)
        }
        writableDatabase.insertOrThrow("laporan", null, values)
    }

    fun semua(): List<LaporanLingkungan> = baca(null, null)

    fun milik(username: String): List<LaporanLingkungan> = baca("pemilik = ?", arrayOf(username))

    fun cari(id: String): LaporanLingkungan? = baca("id = ?", arrayOf(id)).firstOrNull()

    private fun baca(selection: String?, args: Array<String>?): List<LaporanLingkungan> {
        val hasil = mutableListOf<LaporanLingkungan>()
        readableDatabase.query("laporan", null, selection, args, null, null, "dibuat_pada DESC, id DESC").use { cursor ->
            while (cursor.moveToNext()) {
                fun teks(kolom: String) = cursor.getString(cursor.getColumnIndexOrThrow(kolom))
                hasil.add(LaporanLingkungan(
                    teks("id"), teks("pemilik"), teks("judul"), teks("kategori"), teks("lokasi"),
                    teks("deskripsi"), teks("foto"),
                    cursor.getLong(cursor.getColumnIndexOrThrow("dibuat_pada")), teks("status")
                ))
            }
        }
        return hasil
    }

    companion object {
        fun foto(context: Context, nama: String): File = File(File(context.filesDir, "laporan_foto"), nama)
    }
}
