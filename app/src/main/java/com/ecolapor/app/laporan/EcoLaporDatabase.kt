package com.ecolapor.app.laporan

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [LaporanLingkungan::class], version = 2, exportSchema = true)
abstract class EcoLaporDatabase : RoomDatabase() {
    abstract fun laporanDao(): LaporanDao

    companion object {
        // Versi 1 dibuat oleh SQLiteOpenHelper. Room membutuhkan primary key NOT NULL.
        val MIGRASI_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE laporan_room (
                        id TEXT NOT NULL PRIMARY KEY,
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
                db.execSQL("""
                    INSERT INTO laporan_room
                    (id, pemilik, judul, kategori, lokasi, deskripsi, foto, dibuat_pada, status)
                    SELECT id, pemilik, judul, kategori, lokasi, deskripsi, foto, dibuat_pada, status
                    FROM laporan
                """.trimIndent())
                db.execSQL("DROP TABLE laporan")
                db.execSQL("ALTER TABLE laporan_room RENAME TO laporan")
            }
        }

        fun buka(context: Context, nama: String = "ecolapor.db"): EcoLaporDatabase =
            Room.databaseBuilder(context.applicationContext, EcoLaporDatabase::class.java, nama)
                .addMigrations(MIGRASI_1_2)
                .build()
    }
}
