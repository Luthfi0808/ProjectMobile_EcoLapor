package com.ecolapor.app.laporan

import android.content.Intent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.ecolapor.app.R
import com.ecolapor.app.akun.MasukWargaActivity
import com.ecolapor.app.databinding.ActivityDetailLaporanBinding
import com.ecolapor.app.remote.EcoLaporRemoteRepository
import com.ecolapor.app.remote.toLaporanLingkungan

class DetailLaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailLaporanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!getSharedPreferences("ecolapor_session", MODE_PRIVATE).getBoolean("isLogin", false)) {
            startActivity(Intent(this, MasukWargaActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
            return
        }
        val id = intent.getStringExtra("laporan_id") ?: ""
        binding = ActivityDetailLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        lifecycleScope.launch {
            val lokal = withContext(Dispatchers.IO) {
                PenyimpananLaporan(applicationContext).use { it.cari(id) }
            }
            val laporan = if (lokal != null) lokal else {
                val hasil = EcoLaporRemoteRepository().laporanById(id)
                if (hasil.isFailure) {
                    Log.w("EcoLaporAPI", "Detail laporan gagal dimuat", hasil.exceptionOrNull())
                    Toast.makeText(this@DetailLaporanActivity, R.string.remote_detail_error, Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }
                hasil.getOrNull()?.toLaporanLingkungan()
            }
            if (laporan == null) {
                Toast.makeText(this@DetailLaporanActivity, R.string.report_not_found, Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }
            Glide.with(this@DetailLaporanActivity)
                .load(PenyimpananLaporan.foto(this@DetailLaporanActivity, laporan.foto).takeIf { it.isFile })
                .placeholder(R.drawable.ecolapor_environment)
                .fallback(R.drawable.ecolapor_environment)
                .error(R.drawable.ecolapor_environment).into(binding.imgFoto)
            binding.imgFoto.contentDescription = getString(R.string.report_photo_description, laporan.judul)
            binding.tvJudul.text = laporan.judul
            binding.tvKategori.text = laporan.kategori
            binding.tvLokasi.text = laporan.lokasi
            binding.tvTanggal.text = laporan.tanggal()
            binding.tvDeskripsi.text = laporan.deskripsi
            binding.tvStatus.text = laporan.status
            binding.tvTimeline.text = when (laporan.status) {
                "Selesai" -> getString(R.string.timeline_completed, laporan.tanggal())
                "Diproses" -> getString(R.string.timeline_processing, laporan.tanggal())
                else -> getString(R.string.timeline_received, laporan.tanggal())
            }
            binding.btnKembali.setOnClickListener { finish() }
        }
    }
}
