package com.project.portallomba

import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.project.portallomba.adapter.RecyclerAdapterInputTeam
import com.project.portallomba.databinding.ActivityRegisterLombaBinding
import com.project.portallomba.model.AnggotaTeam
import com.project.portallomba.model.Team
import java.util.*

class RegisterLombaActivity : AppCompatActivity() {
    lateinit var binding: ActivityRegisterLombaBinding
    lateinit var context: Context
    lateinit var loading: ProgressDialog
    var id_lomba: String = "0"
    var name_lomba: String = "0"
    var instansi: String = "0"
    var typeLomba : String = "team"
    var max_team : Int = 1
    lateinit var adapter : RecyclerAdapterInputTeam
    lateinit var anggotaTeamSend : MutableList<AnggotaTeam>
    lateinit var anggotaTeamAllValid : MutableList<AnggotaTeam>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        context = this@RegisterLombaActivity

        id_lomba = intent.getStringExtra("id_lomba") as String
        name_lomba = intent.getStringExtra("name_lomba") as String
        instansi = intent.getStringExtra("instansi") as String
        typeLomba = intent.getStringExtra("type_lomba") as String
        max_team = intent.getIntExtra("max_team", 1)

        anggotaTeamSend = ArrayList()
        anggotaTeamAllValid = ArrayList()

        for(i in 0 until max_team){
            anggotaTeamSend.add(AnggotaTeam())
        }
        adapter = RecyclerAdapterInputTeam(anggotaTeamSend, context)
        binding.rvData.adapter = adapter

        binding.btnSubmit.setOnClickListener {
            anggotaTeamAllValid.clear()
            var error = false
            var index = 0
            for(dt in anggotaTeamSend){
                if(!check(dt, index)){
                    error = true
                    break
                }
                index++
            }
            if(!error){
                binding.darksystem.visibility = View.VISIBLE
                binding.dialogConfirmation.visibility = View.VISIBLE
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLombaSaya.setOnClickListener {
            val intent = Intent(context, IMyLombaActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnNo.setOnClickListener {
            binding.darksystem.visibility = View.GONE
            binding.dialogConfirmation.visibility = View.GONE
        }

        binding.btnYes.setOnClickListener {
            saveData()
        }
    }

    fun check(item : AnggotaTeam, index : Int): Boolean {
        val roleText = if (index == 0) "Ketua" else "Anggota ${index + 1}"

        if (item.institusi.isEmpty()) {
            Toast.makeText(context, "Masukkan Institusi untuk $roleText", Toast.LENGTH_SHORT).show()
            return false
        }
        if (item.name.isEmpty()) {
            Toast.makeText(context, "Masukkan Nama untuk $roleText", Toast.LENGTH_SHORT).show()
            return false
        }
        if (item.email.isEmpty() || !isValidEmail(item.email)) {
            Toast.makeText(context, "Masukkan Email yang valid untuk $roleText", Toast.LENGTH_SHORT).show()
            return false
        }
        if (item.phone_number.isEmpty() || item.phone_number.length < 10) {
            Toast.makeText(context, "Masukkan Nomor HP yang valid untuk $roleText", Toast.LENGTH_SHORT).show()
            return false
        }

        // Jika semua validasi lolos untuk item ini, tambahkan ke list
        anggotaTeamAllValid.add(item)
        return true
    }

    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun saveData() {
        loading = ProgressDialog(this)
        loading.setMessage("Loading...")
        loading.setCancelable(false)
        loading.show()

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val teamLombaRef: DatabaseReference = FirebaseDatabase.getInstance().reference.child("team_lomba")
        val newLombaKey: String = "${uid}_$id_lomba"

        val data = Team()
        data.id = newLombaKey
        data.id_lomba = id_lomba
        data.instansi = instansi
        data.name_lomba = name_lomba
        data.anggota_team = anggotaTeamAllValid as ArrayList<AnggotaTeam>
        data.id_user = uid

        teamLombaRef.child(newLombaKey).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                if (dataSnapshot.exists()) {
                    loading.dismiss()
                    Toast.makeText(context, "Anda sudah terdaftar di event ini", Toast.LENGTH_SHORT).show()
                    binding.darksystem.visibility = View.GONE
                    binding.dialogConfirmation.visibility = View.GONE
                } else {
                    teamLombaRef.child(newLombaKey).setValue(data)
                        .addOnSuccessListener {
                            val lombaToUpdateRef = FirebaseDatabase.getInstance().reference.child("lomba").child(id_lomba)
                            lombaToUpdateRef.child("participant").setValue(ServerValue.increment(1))
                                .addOnSuccessListener {
                                    loading.dismiss()
                                    binding.dialogConfirmation.visibility = View.GONE
                                    binding.dialogSuccess.visibility = View.VISIBLE
                                }
                                .addOnFailureListener { e ->
                                    loading.dismiss()
                                    Toast.makeText(context, "Gagal memperbarui data lomba.", Toast.LENGTH_SHORT).show()
                                }
                        }
                        .addOnFailureListener { e ->
                            loading.dismiss()
                            Toast.makeText(applicationContext, "Gagal menyimpan data pendaftaran: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                loading.dismiss()
                Toast.makeText(context, "Terjadi kesalahan database.", Toast.LENGTH_SHORT).show()
            }
        })
    }
}