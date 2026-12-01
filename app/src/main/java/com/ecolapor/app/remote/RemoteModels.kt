package com.ecolapor.app.remote

import com.ecolapor.app.laporan.LaporanLingkungan
import com.google.gson.annotations.SerializedName

// ======================= Tabel: pengguna =======================

/** Data pengguna yang DITERIMA dari Supabase. */
data class PenggunaRemote(
    @SerializedName("id") val id: Long,
    @SerializedName("username") val username: String,
    @SerializedName("nama_tampilan") val namaTampilan: String,
    @SerializedName("email") val email: String?,
    @SerializedName("no_hp") val noHp: String?,
    @SerializedName("kota") val kota: String?
)

/** Data pengguna yang DIKIRIM ke Supabase. id & created_at dibuat otomatis oleh database. */
data class PenggunaRequest(
    @SerializedName("username") val username: String,
    @SerializedName("nama_tampilan") val namaTampilan: String,
    @SerializedName("email") val email: String? = null,
    @SerializedName("no_hp") val noHp: String? = null,
    @SerializedName("kota") val kota: String? = null
)

data class UbahNamaRequest(
    @SerializedName("nama_tampilan") val namaTampilan: String
)

// ======================= Tabel: laporan =======================

/** Hanya kolom pengguna yang ikut diambil saat GET laporan (select=*,pengguna(nama_tampilan)). */
data class PelaporRingkas(
    @SerializedName("nama_tampilan") val namaTampilan: String?
)

/** Data laporan yang DITERIMA dari Supabase. */
data class LaporanRemote(
    @SerializedName("id") val id: String,
    @SerializedName("pemilik") val pemilik: String,
    @SerializedName("judul") val judul: String,
    @SerializedName("kategori") val kategori: String,
    @SerializedName("lokasi") val lokasi: String,
    @SerializedName("deskripsi") val deskripsi: String,
    @SerializedName("foto") val foto: String?,
    @SerializedName("status") val status: String,
    @SerializedName("dibuat_pada") val dibuatPada: Long,
    @SerializedName("pengguna") val pelapor: PelaporRingkas?
)

/** Data laporan yang DIKIRIM ke Supabase. id memakai UUID yang sama dengan Room. */
data class LaporanRequest(
    @SerializedName("id") val id: String,
    @SerializedName("pemilik") val pemilik: String,
    @SerializedName("judul") val judul: String,
    @SerializedName("kategori") val kategori: String,
    @SerializedName("lokasi") val lokasi: String,
    @SerializedName("deskripsi") val deskripsi: String,
    @SerializedName("foto") val foto: String?,
    @SerializedName("status") val status: String,
    @SerializedName("dibuat_pada") val dibuatPada: Long
)

data class UbahStatusRequest(
    @SerializedName("status") val status: String // "Diterima" | "Diproses" | "Selesai"
)

// ======================= Konversi Room <-> Supabase =======================

fun LaporanLingkungan.toRequest(): LaporanRequest = LaporanRequest(
    id = id,
    pemilik = pemilik,
    judul = judul,
    kategori = kategori,
    lokasi = lokasi,
    deskripsi = deskripsi,
    foto = foto.ifBlank { null },
    status = status,
    dibuatPada = dibuatPada
)

/** Supaya adapter & tampilan yang sudah ada (berbasis LaporanLingkungan) bisa dipakai ulang. */
fun LaporanRemote.toLaporanLingkungan(): LaporanLingkungan = LaporanLingkungan(
    id = id,
    pemilik = pemilik,
    judul = judul,
    kategori = kategori,
    lokasi = lokasi,
    deskripsi = deskripsi,
    foto = foto.orEmpty(),
    dibuatPada = dibuatPada,
    status = status
)
