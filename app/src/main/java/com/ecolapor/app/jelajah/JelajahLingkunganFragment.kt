package com.ecolapor.app.jelajah

import android.content.Context
import android.content.Intent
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
import com.ecolapor.app.laporan.PenyimpananLaporan

class JelajahLingkunganFragment : Fragment() {
    private var _binding: FragmentJelajahLingkunganBinding? = null
    private val binding get() = _binding!!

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
        tampilkan()
    }

    private fun tampilkan() {
        if (_binding == null) return
        val kata = binding.inputCari.text.toString().trim()
        val kategori = binding.spKategori.selectedItem?.toString()
        val data = PenyimpananLaporan(requireContext()).use { it.semua() }
        val hasil = data.filter {
            (binding.spKategori.selectedItemPosition <= 0 || it.kategori == kategori) &&
                (it.judul.contains(kata, true) || it.lokasi.contains(kata, true) ||
                    it.deskripsi.contains(kata, true) || it.kategori.contains(kata, true))
        }
        binding.tvKosong.setText(if (data.isEmpty()) R.string.no_reports else R.string.no_search_results)
        binding.listViewItems.adapter = LaporanLingkunganAdapter(requireContext(), hasil)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
