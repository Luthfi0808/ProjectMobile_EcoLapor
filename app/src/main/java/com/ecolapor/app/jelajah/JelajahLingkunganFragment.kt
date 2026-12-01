package com.ecolapor.app.jelajah

import android.content.Context
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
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

import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import com.ecolapor.app.databinding.FragmentJelajahLingkunganBinding
import com.ecolapor.app.laporan.LaporanLingkunganAdapter
import com.ecolapor.app.laporan.LaporanLingkungan
import com.ecolapor.app.laporan.PenyimpananLaporan
import com.ecolapor.app.remote.EcoLaporRemoteRepository
import com.ecolapor.app.remote.toLaporanLingkungan

class JelajahLingkunganFragment : Fragment() {
    private var _binding: FragmentJelajahLingkunganBinding? = null
    private val binding get() = _binding!!
    private var muatData: Job? = null
    private var daftarLaporan: List<LaporanLingkungan> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentJelajahLingkunganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.spKategori.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.report_categories_filter))
        binding.listViewItems.emptyView = binding.tvKosong
        binding.inputCari.doAfterTextChanged { tampilkan() }
        binding.spKategori.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { tampilkan() }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    override fun onResume() {
        super.onResume()
        muatLaporan()
    }

    private fun muatLaporan() {
        val appContext = requireContext().applicationContext
        val username = appContext.getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE)
            .getString("username", "ecolapor") ?: "ecolapor"
        val namaTampilan = appContext.getSharedPreferences("ecolapor_profil", Context.MODE_PRIVATE)
            .getString("nama_tampilan", username) ?: username
        muatData?.cancel()
        muatData = viewLifecycleOwner.lifecycleScope.launch {
            binding.progressMemuat.visibility = View.VISIBLE
            binding.tvStatusJaringan.setText(R.string.remote_explore_loading)
            binding.tvStatusJaringan.visibility = View.VISIBLE
            binding.tvKosong.visibility = View.GONE
            val lokal = withContext(Dispatchers.IO) {
                PenyimpananLaporan(appContext).use { it.semua() }
            }
            try {
                val remote = EcoLaporRemoteRepository()
                remote.sinkronkanLaporan(lokal.filter { it.pemilik == username }, username, namaTampilan).getOrThrow()
                daftarLaporan = remote.laporanPublik().getOrThrow().map { it.toLaporanLingkungan() }
                binding.tvStatusJaringan.visibility = View.GONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("EcoLaporAPI", "Jelajah memakai laporan lokal", e)
                daftarLaporan = lokal
                binding.tvStatusJaringan.setText(R.string.remote_offline)
            }
            // Job yang dibatalkan tidak boleh menyembunyikan loading milik pemuatan baru.
            binding.progressMemuat.visibility = View.GONE
            tampilkan()
        }
    }

    // Pencarian/filter hanya mengolah daftar yang sudah dimuat, tanpa request per ketikan.
    private fun tampilkan() {
        if (_binding == null) return
        val kata = binding.inputCari.text.toString().trim()
        val kategori = binding.spKategori.selectedItem?.toString()
        val hasil = daftarLaporan.filter {
            (binding.spKategori.selectedItemPosition <= 0 || it.kategori == kategori) &&
                (it.judul.contains(kata, true) || it.lokasi.contains(kata, true) ||
                    it.deskripsi.contains(kata, true) || it.kategori.contains(kata, true))
        }
        binding.tvKosong.setText(if (daftarLaporan.isEmpty()) R.string.no_reports else R.string.no_search_results)
        binding.listViewItems.adapter = LaporanLingkunganAdapter(requireContext(), hasil)
        if (binding.progressMemuat.visibility == View.VISIBLE) binding.tvKosong.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
