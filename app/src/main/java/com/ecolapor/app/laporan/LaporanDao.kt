package com.ecolapor.app.laporan

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Operasi database dijalankan dari thread IO, bukan thread tampilan. */
@Dao
interface LaporanDao {
    @Insert
    fun simpan(laporan: LaporanLingkungan)

    @Query("SELECT * FROM laporan ORDER BY dibuat_pada DESC, id DESC")
    fun semua(): List<LaporanLingkungan>

    @Query("SELECT * FROM laporan WHERE pemilik = :username ORDER BY dibuat_pada DESC, id DESC")
    fun milik(username: String): List<LaporanLingkungan>

    @Query("SELECT * FROM laporan WHERE id = :id LIMIT 1")
    fun cari(id: String): LaporanLingkungan?

    @Query("DELETE FROM laporan WHERE id = :id")
    fun hapus(id: String)
}
