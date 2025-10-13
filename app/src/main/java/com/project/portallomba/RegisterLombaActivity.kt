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
import com.project.portallomba.model.Lomba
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
            Log.e("data-e", anggotaTeamSend[0].nim.toString())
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
        if (item.nim == "" && index == 0) {
            Toast.makeText(context, "Enter NIM Ketua", Toast.LENGTH_SHORT).show()
            return false
        }

        if (item.nim.toString() != "") {
            if (item.name.toString() == "") {
                Toast.makeText(context, "Enter Nama", Toast.LENGTH_SHORT).show()
                return false
            } else if (item.email.toString() == "") {
                Toast.makeText(context, "Enter Email", Toast.LENGTH_SHORT).show()
                return false
            }
            else if (item.phone_number.toString() == "") {
                Toast.makeText(context, "Enter Nomor HP", Toast.LENGTH_SHORT).show()
                return false
            } else if (!isValidEmail(item.email)) {
                Toast.makeText(context, "Enter Email", Toast.LENGTH_SHORT).show()
                return false
            } else if (item.phone_number.length < 11 || item.phone_number.length > 13) {
                Toast.makeText(context, "Nomor HP antara 11-13 digit", Toast.LENGTH_SHORT).show()
                return false
            }
            addToModelData(
                item.nim,
                item.name,
                item.email,
                item.phone_number,
                item.role
            )
        }

        return true
    }

    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun addToModelData(nim: String, name: String, email: String, phone_number: String, role:String) {
        val anggota = AnggotaTeam()
        anggota.nim = nim
        anggota.name = name
        anggota.email = email
        anggota.phone_number = phone_number
        anggota.role = role
        anggotaTeamAllValid.add(anggota)
    }

    fun saveData() {
        loading = ProgressDialog(this)
        loading.setMessage("Loading...")
        loading.setCancelable(false)
        loading.show()

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val teamLombaRef: DatabaseReference = FirebaseDatabase.getInstance().reference.child("team_lomba")
        val newLombaKey: String = "${uid}_$id_lomba"

        // Buat objek data tim
        val data = Team()
        data.id = newLombaKey
        data.id_lomba = id_lomba
        data.instansi = instansi
        data.name_lomba = name_lomba
        data.anggota_team = anggotaTeamAllValid as ArrayList<AnggotaTeam>
        data.id_user = uid

        // Cek dulu apakah user sudah terdaftar
        teamLombaRef.child(newLombaKey).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Jika sudah terdaftar, tampilkan pesan dan berhenti
                    loading.dismiss()
                    Toast.makeText(context, "Anda sudah terdaftar di event ini", Toast.LENGTH_SHORT).show()
                    binding.darksystem.visibility = View.GONE
                    binding.dialogConfirmation.visibility = View.GONE
                } else {
                    // Jika belum terdaftar, simpan data pendaftaran tim
                    teamLombaRef.child(newLombaKey).setValue(data)
                        .addOnSuccessListener {
                            // SETELAH PENDAFTARAN TIM BERHASIL, GUNAKAN SERVER-SIDE INCREMENT
                            Log.d("FirebaseSave", "Pendaftaran tim berhasil. Menambah jumlah partisipan...")

                            val lombaToUpdateRef = FirebaseDatabase.getInstance().reference.child("lomba").child(id_lomba)

                            // Kode baru yang lebih sederhana dan aman
                            lombaToUpdateRef.child("participant").setValue(ServerValue.increment(1))
                                .addOnSuccessListener {
                                    Log.d("FirebaseUpdate", "Jumlah partisipan berhasil ditambah.")
                                    loading.dismiss()
                                    binding.dialogConfirmation.visibility = View.GONE
                                    binding.dialogSuccess.visibility = View.VISIBLE
                                }
                                .addOnFailureListener { e ->
                                    Log.w("FirebaseUpdate", "Gagal menambah jumlah partisipan.", e)
                                    loading.dismiss()
                                    Toast.makeText(context, "Gagal memperbarui data lomba.", Toast.LENGTH_SHORT).show()
                                }
                        }
                        .addOnFailureListener { e ->
                            // Gagal saat menyimpan data pendaftaran tim
                            loading.dismiss()
                            Toast.makeText(applicationContext, "Gagal menyimpan data pendaftaran: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Gagal saat memeriksa data
                loading.dismiss()
                Log.w("FirebaseData", "Gagal memeriksa pendaftaran: ", databaseError.toException())
                Toast.makeText(context, "Terjadi kesalahan database.", Toast.LENGTH_SHORT).show()
            }
        })
    }
}