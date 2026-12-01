package com.ecolapor.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ecolapor.app.laporan.EcoLaporDatabase
import com.ecolapor.app.laporan.LaporanLingkungan
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoomLaporanTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    // Database uji terpisah agar tidak mengubah laporan milik pengguna.
    private val nama = "room-test-${UUID.randomUUID()}.db"

    private fun <T> denganDatabase(block: (EcoLaporDatabase) -> T): T {
        val db = EcoLaporDatabase.buka(context, nama)
        return try { block(db) } finally { db.close() }
    }

    @After fun bersihkan() {
        context.deleteDatabase(nama)
    }

    private fun contoh(id: String, pemilik: String = "ecolapor", waktu: Long = 1000L) =
        LaporanLingkungan(id, pemilik, "Sampah di sungai", "Sampah", "Jalan Merdeka",
            "Sampah menghambat aliran air", "$id.img", waktu, "Diterima")

    @Test fun simpanSembilanAtributBukaUlangFilterUrutDanHapus() {
        val pertama = contoh("a")
        val kedua = contoh("b", waktu = 2000L)
        val wargaLain = contoh("c", "warga_lain", 2000L)
        denganDatabase { db ->
            listOf(pertama, kedua, wargaLain).forEach { db.laporanDao().simpan(it) }
        }
        denganDatabase { db ->
            val dao = db.laporanDao()
            assertEquals(pertama, dao.cari("a")) // Memeriksa seluruh 9 atribut.
            assertEquals(listOf(wargaLain, kedua, pertama), dao.semua())
            assertEquals(listOf(kedua, pertama), dao.milik("ecolapor"))
            assertTrue(dao.milik("belum_ada").isEmpty())
            assertNull(dao.cari("tidak_ada"))
            assertNull(dao.cari("' OR 1=1 --"))
            dao.hapus("b")
            assertNull(dao.cari("b"))
            assertEquals(listOf(wargaLain, pertama), dao.semua())
        }
    }

    @Test fun migrasiSqliteVersiSatuMempertahankanSemuaAtribut() {
        val lama = contoh("laporan-lama").copy(status = "Diproses")
        // Skema persis database sebelum Room, termasuk primary key yang nullable.
        context.openOrCreateDatabase(nama, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("""
                CREATE TABLE laporan (
                    id TEXT PRIMARY KEY, pemilik TEXT NOT NULL, judul TEXT NOT NULL,
                    kategori TEXT NOT NULL, lokasi TEXT NOT NULL, deskripsi TEXT NOT NULL,
                    foto TEXT NOT NULL, dibuat_pada INTEGER NOT NULL, status TEXT NOT NULL
                )
            """.trimIndent())
            db.execSQL("INSERT INTO laporan VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(lama.id, lama.pemilik, lama.judul, lama.kategori, lama.lokasi,
                    lama.deskripsi, lama.foto, lama.dibuatPada, lama.status))
            db.version = 1
        }
        val baru = contoh("laporan-baru", waktu = 3000L)
        denganDatabase { db ->
            assertEquals(lama, db.laporanDao().cari(lama.id))
            db.laporanDao().simpan(baru)
            assertEquals(listOf(baru, lama), db.laporanDao().semua())
        }
        denganDatabase { db ->
            assertEquals(listOf(baru, lama), db.laporanDao().semua())
        }
        SQLiteDatabase.openDatabase(context.getDatabasePath(nama).path, null,
            SQLiteDatabase.OPEN_READONLY).use { db ->
            assertEquals(2, db.version)
            db.rawQuery("PRAGMA table_info(laporan)", null).use { cursor ->
                assertEquals(9, cursor.count)
            }
            db.rawQuery("SELECT identity_hash FROM room_master_table WHERE id = 42", null).use {
                assertTrue("Database harus memiliki identitas skema Room", it.moveToFirst())
            }
        }
    }
}
