package com.ecolapor.app.tentang

import com.ecolapor.app.R

import android.os.Bundle
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecolapor.app.databinding.ActivityTentangEcolaporBinding
import com.ecolapor.app.jelajah.PanduanKategori
import com.ecolapor.app.laporan.BuatLaporanActivity
import com.google.android.material.tabs.TabLayout

class TentangEcoLaporActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTentangEcolaporBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTentangEcolaporBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setTitle(R.string.detail_title)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.recyclerPanduan.layoutManager = LinearLayoutManager(this)
        binding.recyclerPanduan.adapter = PanduanLaporanAdapter(PanduanKategori.daftar) { panduan ->
            startActivity(Intent(this, BuatLaporanActivity::class.java)
                .putExtra("kategori", panduan.kategori))
        }
        binding.tabTentang.addTab(binding.tabTentang.newTab().setText(R.string.about_tab_info))
        binding.tabTentang.addTab(binding.tabTentang.newTab().setText(R.string.about_tab_guide))
        binding.tabTentang.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = tampilkanTab(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
        val tabTerpilih = (savedInstanceState?.getInt(KEY_TAB) ?: 0).coerceIn(0, 1)
        binding.tabTentang.getTabAt(tabTerpilih)?.select()
        tampilkanTab(tabTerpilih)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnKembali.setOnClickListener {
            finish()
        }
    }

    private fun tampilkanTab(position: Int) {
        binding.kontenInformasi.isVisible = position == 0
        binding.kontenPanduan.isVisible = position == 1
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_TAB, binding.tabTentang.selectedTabPosition)
        super.onSaveInstanceState(outState)
    }

    private companion object {
        const val KEY_TAB = "tentang_tab"
    }
}
