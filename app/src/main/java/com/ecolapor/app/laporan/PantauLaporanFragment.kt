package com.ecolapor.app.laporan

import android.content.Context
import android.content.Intent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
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
import com.ecolapor.app.databinding.FragmentPantauLaporanBinding

class PantauLaporanFragment : Fragment() {
    private var _binding: FragmentPantauLaporanBinding? = null
    private val binding get() = _binding!!
    private var muatData: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPantauLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.spStatus.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            resources.getStringArray(R.array.report_status_filters))
        binding.listLaporanItems.emptyView = binding.tvKosong
        binding.spStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { tampilkan() }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        binding.btnBuatLaporan.setOnClickListener {
            startActivity(Intent(requireContext(), BuatLaporanActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkan()
    }

    private fun tampilkan() {
        if (_binding == null) return
        val username = requireContext().getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE)
            .getString("username", "ecolapor")!!
        val appContext = requireContext().applicationContext
        muatData?.cancel()
        muatData = viewLifecycleOwner.lifecycleScope.launch {
            val data = withContext(Dispatchers.IO) {
                PenyimpananLaporan(appContext).use { it.milik(username) }
            }
            val hasil = data.filter { binding.spStatus.selectedItemPosition <= 0 || it.status == binding.spStatus.selectedItem }
            binding.tvKosong.setText(if (data.isEmpty()) R.string.home_empty else R.string.no_history_results)
            binding.listLaporanItems.adapter = LaporanLingkunganAdapter(requireContext(), hasil)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
