package com.ecolapor.app.remote

import com.ecolapor.app.laporan.LaporanLingkungan
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/**
 * Penghubung antara Activity/Fragment EcoLapor dan REST API Supabase.
 * Room (PenyimpananLaporan) tetap menjadi penyimpanan lokal; kelas ini hanya mengurus server.
 * Semua fungsi suspend dan mengembalikan Result: sukses berisi data, gagal berisi pesan error.
 */
class EcoLaporRemoteRepository(private val api: SupabaseApi = SupabaseClient.api) {

    // ======================= PENGGUNA =======================

    /** Memastikan username ada di tabel pengguna. Aman dipanggil berulang kali. */
    suspend fun daftarkanPengguna(username: String, namaTampilan: String): Result<Unit> =
        request { api.daftarkanPengguna(PenggunaRequest(username, namaTampilan.ifBlank { username })) }
            .map { }

    suspend fun ambilPengguna(username: String): Result<PenggunaRemote?> =
        request { api.getPengguna("eq.$username") }.map { it.firstOrNull() }

    suspend fun ubahNamaTampilan(username: String, namaBaru: String): Result<Unit> {
        // Login pertama mungkin offline, sehingga pengguna belum terdaftar di server.
        daftarkanPengguna(username, namaBaru).onFailure { return Result.failure(it) }
        return request { api.ubahNamaTampilan("eq.$username", UbahNamaRequest(namaBaru)) }
            .mapCatching { check(it.isNotEmpty()) { "Pengguna tidak ditemukan di server" } }
    }

    // ======================= LAPORAN =======================

    /**
     * Mengirim laporan yang BARU SAJA disimpan ke Room.
     * Pengguna didaftarkan dulu karena laporan.pemilik wajib ada di tabel pengguna.
     */
    suspend fun kirimLaporan(laporan: LaporanLingkungan, namaTampilan: String): Result<Unit> =
        kirimBanyak(listOf(laporan), laporan.pemilik, namaTampilan)

    /** Mengirim ulang semua laporan lokal milik pengguna; yang sudah ada di server diabaikan. */
    suspend fun sinkronkanLaporan(
        laporanLokal: List<LaporanLingkungan>,
        username: String,
        namaTampilan: String
    ): Result<Unit> =
        if (laporanLokal.isEmpty()) Result.success(Unit)
        else kirimBanyak(laporanLokal, username, namaTampilan)

    /** Semua laporan publik dari server, terbaru lebih dulu. */
    suspend fun laporanPublik(): Result<List<LaporanRemote>> = request { api.getLaporan() }

    suspend fun laporanById(id: String): Result<LaporanRemote?> =
        request { api.getLaporanById("eq.$id") }.map { it.firstOrNull() }

    suspend fun ubahStatus(id: String, statusBaru: String): Result<LaporanRemote?> =
        request { api.ubahStatusLaporan("eq.$id", UbahStatusRequest(statusBaru)) }.map { it.firstOrNull() }

    suspend fun hapusLaporan(id: String): Result<Unit> = requestTanpaBody { api.hapusLaporan("eq.$id") }

    // ======================= Helper =======================

    private suspend fun kirimBanyak(
        daftar: List<LaporanLingkungan>,
        username: String,
        namaTampilan: String
    ): Result<Unit> {
        daftarkanPengguna(username, namaTampilan).onFailure { return Result.failure(it) }
        return requestTanpaBody { api.kirimLaporan(daftar.map { it.toRequest() }) }
    }

    private suspend fun <T> request(call: suspend () -> Response<T>): Result<T> = try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(Exception("HTTP ${response.code()}: ${response.errorBody()?.string()}"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e) // contoh: tidak ada internet
    }

    private suspend fun requestTanpaBody(call: suspend () -> Response<Unit>): Result<Unit> = try {
        val response = call()
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("HTTP ${response.code()}: ${response.errorBody()?.string()}"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
