package com.ecolapor.app.tentang

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ecolapor.app.databinding.ItemPanduanLaporanBinding
import com.ecolapor.app.jelajah.PanduanLingkungan

class PanduanLaporanAdapter(
    private val daftar: List<PanduanLingkungan>,
    private val onPilih: (PanduanLingkungan) -> Unit
) : RecyclerView.Adapter<PanduanLaporanAdapter.PanduanViewHolder>() {

    class PanduanViewHolder(val binding: ItemPanduanLaporanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanduanViewHolder =
        PanduanViewHolder(ItemPanduanLaporanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: PanduanViewHolder, position: Int) {
        val panduan = daftar[position]
        with(holder.binding) {
            textKategori.text = panduan.kategori
            textJudul.text = panduan.judul
            textDeskripsi.text = panduan.deskripsi
            root.setOnClickListener { onPilih(panduan) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}
