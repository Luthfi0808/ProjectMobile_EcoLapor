package com.ecolapor.app.profil

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ecolapor.app.R

import android.text.InputFilter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ecolapor.app.akun.MasukWargaActivity
import com.ecolapor.app.databinding.FragmentProfilWargaBinding
import com.ecolapor.app.laporan.PenyimpananLaporan
import com.ecolapor.app.tentang.TentangEcoLaporActivity

class ProfilWargaFragment : Fragment() {
    private var _binding: FragmentProfilWargaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfilWargaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.btnTentang.setOnClickListener { startActivity(Intent(requireContext(), TentangEcoLaporActivity::class.java)) }
        binding.btnInformasi.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle(R.string.storage_info)
                .setMessage(R.string.storage_description).setPositiveButton(R.string.back, null).show()
        }
        binding.btnPengaturan.setOnClickListener {
            val prefs = requireContext().getSharedPreferences("ecolapor_profil", Context.MODE_PRIVATE)
            val input = EditText(requireContext()).apply {
                setText(binding.tvNama.text)
                setHint(R.string.display_name)
                contentDescription = getString(R.string.display_name)
                filters = arrayOf(InputFilter.LengthFilter(50))
                setSingleLine(true)
                setPadding(48, 24, 48, 24)
            }
            val dialog = AlertDialog.Builder(requireContext()).setTitle(R.string.profile_settings).setView(input)
                .setPositiveButton(R.string.save, null).setNegativeButton(R.string.cancel, null).create()
            dialog.setOnShowListener {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val nama = input.text.toString().trim()
                    if (nama.isEmpty()) input.error = getString(R.string.required_field)
                    else {
                        prefs.edit().putString("nama_tampilan", nama).apply()
                        tampilkan()
                        Toast.makeText(requireContext(), R.string.profile_saved, Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
            }
            dialog.show()
        }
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
        tampilkan()
    }

    private fun tampilkan() {
        val username = requireContext().getSharedPreferences("ecolapor_session", Context.MODE_PRIVATE)
            .getString("username", "ecolapor")!!
        binding.tvNama.text = requireContext().getSharedPreferences("ecolapor_profil", Context.MODE_PRIVATE)
            .getString("nama_tampilan", username)
        binding.tvUsername.text = getString(R.string.profile_username, username)
        PenyimpananLaporan(requireContext()).use { db ->
            val laporan = db.milik(username)
            binding.tvJumlah.text = getString(R.string.count_reports, laporan.size)
            binding.tvSelesai.text = getString(R.string.count_completed, laporan.count { it.status == "Selesai" })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
