package com.ecolapor.app.laporan

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.ecolapor.app.R
import com.ecolapor.app.databinding.ItemLaporanLingkunganBinding

class LaporanLingkunganAdapter(context: Context, private val laporan: List<LaporanLingkungan>) :
    ArrayAdapter<LaporanLingkungan>(context, 0, laporan) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = if (convertView == null) {
            ItemLaporanLingkunganBinding.inflate(LayoutInflater.from(context), parent, false)
        } else ItemLaporanLingkunganBinding.bind(convertView)
        val data = laporan[position]
        Glide.with(binding.imgLaporan)
            .load(PenyimpananLaporan.foto(context, data.foto).takeIf { it.isFile })
            .placeholder(R.drawable.ecolapor_environment)
            .fallback(R.drawable.ecolapor_environment)
            .error(R.drawable.ecolapor_environment)
            .centerCrop().into(binding.imgLaporan)
        binding.textJudul.text = data.judul
        binding.textKeterangan.text = context.getString(R.string.report_row_info, data.kategori, data.lokasi, data.tanggal())
        binding.textStatus.text = data.status
        binding.textStatus.setTextColor(context.getColor(
            if (data.status == "Diproses") R.color.eco_terracotta_text else R.color.eco_primary
        ))
        binding.imgLaporan.contentDescription = context.getString(R.string.report_photo_description, data.judul)
        binding.root.setOnClickListener {
            context.startActivity(Intent(context, DetailLaporanActivity::class.java).putExtra("laporan_id", data.id))
        }
        return binding.root
    }
}
