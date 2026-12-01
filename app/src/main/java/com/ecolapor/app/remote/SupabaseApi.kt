package com.ecolapor.app.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Endpoint REST API Supabase (PostgREST) untuk EcoLapor.
 * Pola URL : https://<project>.supabase.co/rest/v1/<nama_tabel>
 * Filter   : ?kolom=operator.nilai   contoh: ?id=eq.<uuid>
 *
 * GET = baca, POST = tambah, PATCH = ubah, DELETE = hapus
 */
interface SupabaseApi {

    // ======================= PENGGUNA =======================

    @GET("pengguna")
    suspend fun getPengguna(
        @Query("username") usernameFilter: String // "eq.<username>"
    ): Response<List<PenggunaRemote>>

    // Tambah pengguna; kalau username sudah ada, diabaikan (tidak menimpa data lama)
    @Headers("Prefer: resolution=ignore-duplicates,return=representation")
    @POST("pengguna")
    suspend fun daftarkanPengguna(
        @Body body: PenggunaRequest,
        @Query("on_conflict") onConflict: String = "username"
    ): Response<List<PenggunaRemote>>

    @Headers("Prefer: return=representation")
    @PATCH("pengguna")
    suspend fun ubahNamaTampilan(
        @Query("username") usernameFilter: String,
        @Body body: UbahNamaRequest
    ): Response<List<PenggunaRemote>>

    // ======================= LAPORAN =======================

    // Semua laporan publik + nama pelapor (join lewat foreign key laporan.pemilik -> pengguna.username)
    @GET("laporan")
    suspend fun getLaporan(
        @Query("select") select: String = "*,pengguna(nama_tampilan)",
        @Query("order") order: String = "dibuat_pada.desc,id.desc"
    ): Response<List<LaporanRemote>>

    @GET("laporan")
    suspend fun getLaporanById(
        @Query("id") idFilter: String, // "eq.<uuid>"
        @Query("select") select: String = "*,pengguna(nama_tampilan)"
    ): Response<List<LaporanRemote>>

    // Kirim satu atau banyak laporan. id yang sudah ada di server diabaikan,
    // jadi aman dipanggil ulang (misalnya untuk mengirim laporan yang tadinya gagal terkirim).
    @Headers("Prefer: resolution=ignore-duplicates,return=minimal")
    @POST("laporan")
    suspend fun kirimLaporan(
        @Body body: List<LaporanRequest>,
        @Query("on_conflict") onConflict: String = "id"
    ): Response<Unit>

    @Headers("Prefer: return=representation")
    @PATCH("laporan")
    suspend fun ubahStatusLaporan(
        @Query("id") idFilter: String,
        @Body body: UbahStatusRequest
    ): Response<List<LaporanRemote>>

    @DELETE("laporan")
    suspend fun hapusLaporan(
        @Query("id") idFilter: String
    ): Response<Unit>
}
