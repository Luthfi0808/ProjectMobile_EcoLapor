package com.ecolapor.app.remote

import com.ecolapor.app.laporan.LaporanLingkungan
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Server HTTP lokal: tidak menulis data uji ke Supabase milik pengguna. */
class EcoLaporRemoteRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: EcoLaporRemoteRepository
    private val laporan = LaporanLingkungan(
        "laporan-uji", "ecolapor", "Sampah", "Sampah", "Jalan Melati",
        "Perlu dibersihkan", "laporan-uji.img", 1700000000000L
    )

    @Before fun siapkan() {
        server = MockWebServer()
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/rest/v1/"))
            .client(OkHttpClient.Builder().callTimeout(2, TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(SupabaseApi::class.java)
        repository = EcoLaporRemoteRepository(api)
    }

    @After fun tutup() { server.shutdown() }

    private fun json(body: String) = MockResponse()
        .setHeader("Content-Type", "application/json").setBody(body)

    @Test fun kirimUlangMendaftarkanPemilikDahuluDanTidakMenimpaStatusServer() = runBlocking {
        repeat(2) {
            server.enqueue(json("[]"))
            server.enqueue(MockResponse().setResponseCode(201))
            assertTrue(repository.kirimLaporan(laporan, "Warga Eco").isSuccess)
            val pengguna = server.takeRequest(1, TimeUnit.SECONDS)!!
            assertEquals("POST", pengguna.method)
            assertEquals("/rest/v1/pengguna?on_conflict=username", pengguna.path)
            val laporanRequest = server.takeRequest(1, TimeUnit.SECONDS)!!
            assertEquals("/rest/v1/laporan?on_conflict=id", laporanRequest.path)
            assertEquals("resolution=ignore-duplicates,return=minimal", laporanRequest.getHeader("Prefer"))
            val body = JsonParser.parseString(laporanRequest.body.readUtf8()).asJsonArray[0].asJsonObject
            assertEquals(laporan.id, body["id"].asString)
            assertEquals(laporan.pemilik, body["pemilik"].asString)
            assertEquals(laporan.dibuatPada, body["dibuat_pada"].asLong)
            assertFalse(body.has("dibuatPada"))
        }
    }

    @Test fun gagalMendaftarkanPenggunaTidakMengirimLaporanTanpaPemilik() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(403).setBody("RLS denied"))
        val hasil = repository.kirimLaporan(laporan, "Warga")
        assertTrue(hasil.isFailure)
        assertTrue(hasil.exceptionOrNull()!!.message!!.contains("403"))
        assertEquals(1, server.requestCount)
    }

    @Test fun laporanPublikTanpaFotoTetapBisaDipakaiAdapter() = runBlocking {
        server.enqueue(json("""[{
            "id":"publik", "pemilik":"warga_lain", "judul":"Air keruh", "kategori":"Air",
            "lokasi":"Sungai", "deskripsi":"Keruh", "foto":null, "status":"Diproses",
            "dibuat_pada":1700000000000, "pengguna":{"nama_tampilan":"Warga lain"}
        }]"""))
        val hasil = repository.laporanPublik().getOrThrow().single()
        assertEquals("Warga lain", hasil.pelapor?.namaTampilan)
        val lokal = hasil.toLaporanLingkungan()
        assertEquals("", lokal.foto)
        assertEquals("Diproses", lokal.status)
        assertEquals("warga_lain", lokal.pemilik)
        val request = server.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("*,pengguna(nama_tampilan)", request.requestUrl!!.queryParameter("select"))
        assertEquals("dibuat_pada.desc,id.desc", request.requestUrl!!.queryParameter("order"))
    }

    @Test fun detailTidakAdaMengembalikanNullDenganFilterId() = runBlocking {
        server.enqueue(json("[]"))
        assertNull(repository.laporanById("tidak-ada").getOrThrow())
        assertEquals("eq.tidak-ada", server.takeRequest(1, TimeUnit.SECONDS)!!.requestUrl!!.queryParameter("id"))
    }

    @Test fun ubahNamaMemastikanPenggunaAdaDanMendeteksiPatchKosong() = runBlocking {
        server.enqueue(json("[]"))
        server.enqueue(json("[]"))
        assertTrue(repository.ubahNamaTampilan("ecolapor", "Nama Baru").isFailure)
        assertEquals("POST", server.takeRequest(1, TimeUnit.SECONDS)!!.method)
        val patch = server.takeRequest(1, TimeUnit.SECONDS)!!
        assertEquals("PATCH", patch.method)
        assertEquals("eq.ecolapor", patch.requestUrl!!.queryParameter("username"))
        assertEquals("Nama Baru", JsonParser.parseString(patch.body.readUtf8()).asJsonObject["nama_tampilan"].asString)
    }

    @Test fun koneksiTerputusMenghasilkanFailureUntukFallbackLokal() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        assertTrue(repository.laporanPublik().isFailure)
    }

    @Test fun pembatalanLifecycleTetapDiteruskan() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        val request = async { repository.laporanPublik() }
        yield()
        request.cancel()
        try {
            request.await()
            fail("Pembatalan tidak boleh diubah menjadi hasil offline")
        } catch (_: CancellationException) {
            assertTrue(request.isCancelled)
        }
    }
}
