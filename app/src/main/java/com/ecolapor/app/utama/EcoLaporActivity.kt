package com.ecolapor.app.utama

import com.ecolapor.app.R
import com.ecolapor.app.akun.MasukWargaActivity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.ecolapor.app.remote.EcoLaporRemoteRepository
import com.ecolapor.app.beranda.BerandaLingkunganFragment
import com.ecolapor.app.jelajah.JelajahLingkunganFragment
import com.ecolapor.app.profil.ProfilWargaFragment
import com.ecolapor.app.laporan.PantauLaporanFragment
import com.ecolapor.app.databinding.ActivityEcolaporBinding

class EcoLaporActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEcolaporBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedPreferences = getSharedPreferences("ecolapor_session", MODE_PRIVATE)
        if (!sharedPreferences.getBoolean("isLogin", false)) {
            val intent = Intent(this, MasukWargaActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        binding = ActivityEcolaporBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = sharedPreferences.getString("username", "ecolapor") ?: "ecolapor"
        val namaTampilan = getSharedPreferences("ecolapor_profil", MODE_PRIVATE)
            .getString("nama_tampilan", username) ?: username
        lifecycleScope.launch {
            EcoLaporRemoteRepository().daftarkanPengguna(username, namaTampilan)
                .onFailure { Log.w("EcoLaporAPI", "Pendaftaran pengguna belum berhasil", it) }
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // BottomNavigationView menangani inset bawah, sesuai modul halaman 6.
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Saat rotasi, Fragment yang aktif dipulihkan oleh Android.
        if (savedInstanceState == null) {
            replaceFragment(BerandaLingkunganFragment())
        }

        binding.bottomNavView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    replaceFragment(BerandaLingkunganFragment())
                    true
                }
                R.id.nav_jelajah -> {
                    replaceFragment(JelajahLingkunganFragment())
                    true
                }
                R.id.nav_aktivitas -> {
                    replaceFragment(PantauLaporanFragment())
                    true
                }
                R.id.nav_profil -> {
                    replaceFragment(ProfilWargaFragment())
                    true
                }
                else -> false
            }
        }
    }

    fun pilihMenu(menuId: Int) {
        binding.bottomNavView.selectedItemId = menuId
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}
