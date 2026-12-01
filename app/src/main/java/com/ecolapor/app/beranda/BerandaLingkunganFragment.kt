package com.ecolapor.app.beranda

import android.content.Context
import android.content.Intent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ecolapor.app.R

import androidx.appcompat.app.AlertDialog
import com.ecolapor.app.akun.MasukWargaActivity
import com.ecolapor.app.databinding.FragmentBerandaLingkunganBinding
import com.ecolapor.app.jelajah.PanduanKategori
import com.ecolapor.app.laporan.BuatLaporanActivity
import com.ecolapor.app.laporan.LaporanLingkunganAdapter
import com.ecolapor.app.laporan.PenyimpananLaporan
import com.ecolapor.app.tentang.TentangEcoLaporActivity
import com.ecolapor.app.utama.EcoLaporActivity

class BerandaLingkunganFragment : Fragment() {
    private var _binding: FragmentBerandaLingkunganBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBerandaLingkunganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.btnBuatLaporan.setOnClickListener {
            startActivity(Intent(requireContext(), BuatLaporanActivity::class.java))
        }
        binding.btnDetail.setOnClickListener {
            startActivity(Intent(requireContext(), TentangEcoLaporActivity::class.java))
        }
        binding.btnLihatSemua.setOnClickListener { (requireActivity() as EcoLaporActivity).pilihMenu(R.id.nav_jelajah) }
        binding.btnKategori.setOnClickListener { PanduanKategori.tampilkan(requireContext()) }
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle(R.string.logout).setMessage(R.string.logout_confirmation)
                .setPositiveButton(R.string.yes) { _, _ ->
                    requireContext().getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE).edit()
                        .putBoolean("isLogin", false).remove("username").apply()
                    startActivity(Intent(requireContext(), MasukWargaActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                }.setNegativeButton(R.string.no, null).show()
        }
    }

    override fun onResume() {
        super.onResume()
        val username = requireContext().getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE)
            .getString("username", "ecolapor")!!
        val nama = requireContext().getSharedPreferences("ecolapor_profil", Context.MODE_PRIVATE)
            .getString("nama_tampilan", username)
        binding.tvWelcome.text = getString(R.string.home_username, nama)
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val (milik, terbaru) = withContext(Dispatchers.IO) {
                PenyimpananLaporan(appContext).use { db -> db.milik(username) to db.semua().take(3) }
            }
            binding.tvJumlah.text = getString(R.string.count_reports, milik.size)
            binding.tvSelesai.text = getString(R.string.count_completed, milik.count { it.status == "Selesai" })
            binding.tvKosong.visibility = if (terbaru.isEmpty()) View.VISIBLE else View.GONE
            binding.laporanTerbaru.removeAllViews()
            val adapter = LaporanLingkunganAdapter(requireContext(), terbaru)
            for (i in terbaru.indices) binding.laporanTerbaru.addView(adapter.getView(i, null, binding.laporanTerbaru))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
