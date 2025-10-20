package com.project.portallomba

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.OnFailureListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.project.portallomba.databinding.ActivityRegisterBinding
import com.project.portallomba.model.User
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterActivity : AppCompatActivity() {
    lateinit var binding: ActivityRegisterBinding
    lateinit var firebaseAuth: FirebaseAuth
    lateinit var loading: ProgressDialog
    lateinit var context: Context
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        context = this@RegisterActivity
        firebaseAuth = FirebaseAuth.getInstance()

        binding.tvSignIn.setOnClickListener {
            finish()
        }

        // --- Fitur Date Picker untuk Tanggal Lahir ---
        val dateSetListener = DatePickerDialog.OnDateSetListener { view, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateInView()
        }

        binding.etTanggalLahir.setOnClickListener {
            DatePickerDialog(
                this@RegisterActivity,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        // --- Akhir Fitur Date Picker ---

        binding.btnLogin.setOnClickListener {
            val nama = binding.etNama.text.toString()
            val tanggalLahir = binding.etTanggalLahir.text.toString()
            val status = binding.spStatus.selectedItem.toString()
            val email = binding.etEmail.text.toString()
            val passworConfirm = binding.etPasswordConfirm.text.toString()
            val password = binding.etPassword.text.toString()

            loading = ProgressDialog(this)
            loading.setMessage("Loading...")
            loading.setCancelable(false)

            if (TextUtils.isEmpty(nama)) {
                Toast.makeText(context, "Enter Name", Toast.LENGTH_SHORT).show()
            } else if (TextUtils.isEmpty(tanggalLahir)) {
                Toast.makeText(context, "Enter Tanggal Lahir", Toast.LENGTH_SHORT).show()
            } else if (binding.spStatus.selectedItemPosition == 0) {
                Toast.makeText(context, "Pilih Status", Toast.LENGTH_SHORT).show()
            } else if (TextUtils.isEmpty(email)) {
                Toast.makeText(context, "Enter Email", Toast.LENGTH_SHORT).show()
            } else if (TextUtils.isEmpty(password)) {
                Toast.makeText(context, "Enter Password", Toast.LENGTH_SHORT).show()
            } else if (password != passworConfirm) {
                Toast.makeText(context, "Wrong password confirmation", Toast.LENGTH_SHORT).show()
            } else {
                loading.show()
                firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val userId = task.result?.user?.uid
                            val usersRef: DatabaseReference =
                                FirebaseDatabase.getInstance().reference.child("users")

                            // Menggunakan UID dari Auth sebagai key
                            val userData = User()
                            userData.id = userId.toString()
                            userData.nama = nama
                            userData.tanggal_lahir = tanggalLahir // Data baru
                            userData.status = status           // Data baru
                            userData.email = email
                            userData.role = "user"

                            // Simpan data ke Firebase
                            usersRef.child(userId!!).setValue(userData)
                                .addOnSuccessListener {
                                    loading.dismiss()

                                    // Simpan ke SharedPreferences
                                    saveUserData(nama, tanggalLahir, status, email, "user")

                                    Toast.makeText(
                                        context,
                                        "Registration Successfull",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    val intent = Intent(context, MainActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    startActivity(intent)
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    loading.dismiss()
                                    Toast.makeText(
                                        applicationContext,
                                        "Failed to save data: " + e.message,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        } else {
                            loading.dismiss()
                            Toast.makeText(
                                context,
                                "Authentication failed: ${task.exception?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }
        }
    }

    // Fungsi untuk memformat tanggal ke YYYY-MM-DD
    private fun updateDateInView() {
        val myFormat = "yyyy-MM-dd" // Format yang kita inginkan
        val sdf = SimpleDateFormat(myFormat, Locale.US)
        binding.etTanggalLahir.setText(sdf.format(calendar.time))
    }

    // Fungsi untuk menyimpan data ke SharedPreferences
    fun saveUserData(nama: String, tanggalLahir: String, status: String, email: String, role: String) {
        val sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("nama", nama)
        editor.putString("tanggal_lahir", tanggalLahir)
        editor.putString("status", status)
        editor.putString("email", email)
        editor.putString("role", role)
        // Hapus data lama
        editor.remove("nim")
        editor.apply()
    }
}