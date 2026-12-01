package com.ecolapor.app.laporan

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.ecolapor.app.R
import com.ecolapor.app.akun.MasukWargaActivity
import com.ecolapor.app.databinding.ActivityBuatLaporanBinding
import com.ecolapor.app.remote.EcoLaporRemoteRepository
import java.io.IOException
import java.util.UUID

class BuatLaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBuatLaporanBinding
    private var fotoUri: Uri? = null
    private var sedangMenyimpan = false
    private var idLaporan = UUID.randomUUID().toString()

    private val pilihFoto = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                fotoUri?.takeIf { it != uri }?.let { lama ->
                    try { contentResolver.releasePersistableUriPermission(lama, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                    catch (_: SecurityException) { }
                }
                fotoUri = uri
                tampilkanFoto()
            } catch (_: SecurityException) {
                Toast.makeText(this, R.string.photo_access_error, Toast.LENGTH_LONG).show()
            }
        }
    }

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
        binding = ActivityBuatLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        val kategori = resources.getStringArray(R.array.report_categories_prompt)
        binding.spKategori.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, kategori)
        if (savedInstanceState == null) {
            val awal = kategori.indexOf(intent.getStringExtra("kategori"))
            if (awal > 0) binding.spKategori.setSelection(awal)
        }
        idLaporan = savedInstanceState?.getString("id_laporan") ?: idLaporan
        // Cek laporan setelah pemulihan layar agar tidak terkirim dua kali.
        binding.btnKirim.isEnabled = false
        lifecycleScope.launch {
            val sudahTersimpan = withContext(Dispatchers.IO) {
                PenyimpananLaporan(applicationContext).use { it.cari(idLaporan) != null }
            }
            if (sudahTersimpan) {
                startActivity(Intent(this@BuatLaporanActivity, DetailLaporanActivity::class.java)
                    .putExtra("laporan_id", idLaporan))
                finish()
            } else {
                binding.btnKirim.isEnabled = true
            }
        }
        fotoUri = savedInstanceState?.getString("foto_uri")?.let { Uri.parse(it) }
        if (fotoUri != null) tampilkanFoto()
        binding.btnPilihFoto.setOnClickListener { pilihFoto.launch(arrayOf("image/*")) }
        binding.btnKirim.setOnClickListener { simpan() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (sedangMenyimpan) {
                    Toast.makeText(this@BuatLaporanActivity, R.string.saving_report, Toast.LENGTH_SHORT).show()
                } else if (fotoUri != null || binding.inputJudul.text.isNotBlank() ||
                    binding.inputLokasi.text.isNotBlank() || binding.inputDeskripsi.text.isNotBlank() ||
                    binding.spKategori.selectedItemPosition > 0) {
                    AlertDialog.Builder(this@BuatLaporanActivity)
                        .setTitle(R.string.discard_title).setMessage(R.string.discard_message)
                        .setPositiveButton(R.string.discard_yes) { _, _ -> finish() }
                        .setNegativeButton(R.string.continue_editing, null).show()
                } else finish()
            }
        })
    }

    private fun tampilkanFoto() {
        Glide.with(this).load(fotoUri).error(R.drawable.ecolapor_environment).into(binding.imgFoto)
        binding.tvFotoInfo.setText(R.string.photo_selected)
    }

    private fun simpan() {
        if (sedangMenyimpan) return
        val judul = binding.inputJudul.text.toString().trim()
        val lokasi = binding.inputLokasi.text.toString().trim()
        val deskripsi = binding.inputDeskripsi.text.toString().trim()
        val fields = listOf(binding.inputJudul to judul, binding.inputLokasi to lokasi, binding.inputDeskripsi to deskripsi)
        fields.forEach { (field, _) -> field.error = null }
        val kosong = fields.firstOrNull { it.second.isEmpty() }
        if (kosong != null) {
            kosong.first.error = getString(R.string.required_field)
            kosong.first.requestFocus()
            return
        }
        if (binding.spKategori.selectedItemPosition == 0) {
            binding.tvPesan.setText(R.string.category_required)
            Toast.makeText(this, R.string.category_required, Toast.LENGTH_SHORT).show()
            return
        }
        val uri = fotoUri
        if (uri == null) {
            binding.tvPesan.setText(R.string.photo_required)
            Toast.makeText(this, R.string.photo_required, Toast.LENGTH_SHORT).show()
            return
        }
        val username = getSharedPreferences("ecolapor_session", MODE_PRIVATE).getString("username", "ecolapor")!!
        val namaTampilan = getSharedPreferences("ecolapor_profil", MODE_PRIVATE)
            .getString("nama_tampilan", username) ?: username
        val laporan = LaporanLingkungan(idLaporan, username, judul, binding.spKategori.selectedItem.toString(),
            lokasi, deskripsi, "$idLaporan.img", System.currentTimeMillis())
        sedangMenyimpan = true
        binding.btnKirim.isEnabled = false
        binding.btnKirim.setText(R.string.saving_report)
        binding.btnPilihFoto.isEnabled = false
        binding.tvPesan.setText(R.string.saving_report)
        // Rotasi ditahan selama penyimpanan lokal dan pengiriman ke server.
        val orientasi = requestedOrientation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
        val appContext = applicationContext
        Thread {
            val file = PenyimpananLaporan.foto(appContext, laporan.foto)
            var sukses = false
            try {
                file.parentFile?.mkdirs()
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            total += count
                            if (total > 20 * 1024 * 1024) throw IOException("Foto melebihi 20 MB")
                            output.write(buffer, 0, count)
                        }
                    }
                } ?: throw IOException("Foto tidak dapat dibaca")
                val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, ukuran)
                if (ukuran.outWidth <= 0 || ukuran.outHeight <= 0) throw IOException("Bukan gambar")
                PenyimpananLaporan(appContext).use { it.simpan(laporan) }
                sukses = true
            } catch (_: Exception) {
                file.delete()
            }
            runOnUiThread {
                if (!isDestroyed && !isFinishing) {
                    lifecycleScope.launch {
                        try {
                            if (sukses) {
                                binding.btnKirim.setText(R.string.remote_sending)
                                binding.tvPesan.setText(R.string.remote_sending)
                                // Kegagalan API tidak membatalkan laporan/foto yang sudah tersimpan.
                                val hasil = EcoLaporRemoteRepository().kirimLaporan(laporan, namaTampilan)
                                hasil.onFailure { Log.w("EcoLaporAPI", "Laporan menunggu sinkronisasi", it) }
                                Toast.makeText(this@BuatLaporanActivity,
                                    if (hasil.isSuccess) R.string.remote_report_sent else R.string.remote_report_pending,
                                    Toast.LENGTH_LONG).show()
                                startActivity(Intent(this@BuatLaporanActivity, DetailLaporanActivity::class.java)
                                    .putExtra("laporan_id", laporan.id))
                                finish()
                            } else {
                                binding.tvPesan.setText(R.string.report_save_error)
                                Toast.makeText(this@BuatLaporanActivity, R.string.report_save_error, Toast.LENGTH_LONG).show()
                            }
                        } finally {
                            sedangMenyimpan = false
                            if (!isDestroyed) {
                                requestedOrientation = orientasi
                                binding.btnKirim.isEnabled = true
                                binding.btnKirim.setText(R.string.submit_report)
                                binding.btnPilihFoto.isEnabled = true
                            }
                        }
                    }
                }
            }
        }.start()
    }

    override fun onDestroy() {
        if (isFinishing && !sedangMenyimpan) {
            fotoUri?.let {
                try { contentResolver.releasePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                catch (_: SecurityException) { }
            }
        }
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("foto_uri", fotoUri?.toString())
        outState.putString("id_laporan", idLaporan)
        super.onSaveInstanceState(outState)
    }
}
