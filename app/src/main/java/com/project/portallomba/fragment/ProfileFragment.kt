package com.project.portallomba.fragment

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.project.portallomba.HomeAdminActivity
import com.project.portallomba.IMyLombaActivity
import com.project.portallomba.LoginActivity
import com.project.portallomba.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {
    lateinit var binding : FragmentProfileBinding
    lateinit var ctx : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(layoutInflater)
        ctx = requireContext()

        binding.btnLogout.setOnClickListener {
            val builder = AlertDialog.Builder(ctx)
            builder.setTitle("Konfirmasi")
                .setMessage("Yakin ingin keluar?")
            builder.setPositiveButton("Ya") { _: DialogInterface?, _: Int -> signout() }
            builder.setNegativeButton("Tidak", null)
            val dialog = builder.create()
            dialog.show()
        }

        binding.btnDaftar.setOnClickListener {
            val intent = Intent(ctx, HomeAdminActivity::class.java)
            startActivity(intent)
        }

        binding.btnLombaSaya.setOnClickListener {
            val intent = Intent(ctx, IMyLombaActivity::class.java)
            startActivity(intent)
        }

        // --- Memuat dan Menampilkan Data Pengguna yang Baru ---
        binding.tvNama.text = getUserPref("nama")
        binding.tvTanggalLahir.text = getUserPref("tanggal_lahir") // Data baru
        binding.tvStatus.text = getUserPref("status")             // Data baru
        binding.tvEmail.text = getUserPref("email")

        // Menghapus referensi ke tv_nim yang sudah tidak ada
        // binding.tvNim.text = getUserPref("nim") // Baris ini tidak diperlukan lagi

        return binding.root
    }

    fun signout() {
        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.signOut()

        // Membersihkan SharedPreferences saat logout
        val sharedPreferences = ctx.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().clear().apply()

        val intent = Intent(ctx, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
    }

    fun getUserPref(key : String): String {
        val sharedPreferences = ctx.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getString(key, "") ?: ""
    }
}