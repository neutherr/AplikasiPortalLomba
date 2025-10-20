package com.project.portallomba

import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.project.portallomba.databinding.ActivityLoginBinding
import com.project.portallomba.model.User
import java.util.*

class LoginActivity : AppCompatActivity() {
    lateinit var binding: ActivityLoginBinding
    lateinit var firebaseAuth: FirebaseAuth
    lateinit var loading : ProgressDialog
    lateinit var context: Context

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // --- PERBAIKAN TYPO DI SINI ---
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        context = this@LoginActivity

        firebaseAuth = FirebaseAuth.getInstance()

        binding.tvSignUp.setOnClickListener{
            val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()

            loading = ProgressDialog(this)
            loading.setMessage("Loading...")
            loading.setCancelable(false)

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this@LoginActivity, "Enter Email", Toast.LENGTH_SHORT).show()
            } else if (TextUtils.isEmpty(password)) {
                Toast.makeText(this@LoginActivity, "Enter Password", Toast.LENGTH_SHORT).show()
            } else {
                loading.show()
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(
                                this@LoginActivity,
                                "Login Successfull",
                                Toast.LENGTH_SHORT
                            ).show()
                            getData()
                        } else {
                            loading.dismiss()
                            Toast.makeText(
                                this@LoginActivity,
                                "Authentication Failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            }
        }
    }

    fun getData() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            val usersRef = FirebaseDatabase.getInstance().reference.child("users").child(uid)

            usersRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    loading.dismiss()
                    if (dataSnapshot.exists()) {
                        val user = dataSnapshot.getValue(User::class.java)
                        if (user != null) {
                            saveUserData(user.nama, user.tanggal_lahir, user.status, user.email, user.role)
                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            finish()
                        } else {
                            Log.d("FirebaseData", "User data is null for UID: $uid")
                            Toast.makeText(context, "Gagal memuat data pengguna.", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.d("FirebaseData", "No user with id: $uid found")
                        Toast.makeText(context, "Data pengguna tidak ditemukan.", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    loading.dismiss()
                    Log.w("FirebaseData", "Failed to read value.", databaseError.toException())
                    Toast.makeText(context, "Gagal terhubung ke database.", Toast.LENGTH_SHORT).show()
                }
            })
        } else {
            loading.dismiss()
            Log.w("FirebaseData", "User not logged in or UID is null")
        }
    }

    fun saveUserData(nama: String, tanggalLahir: String, status: String, email: String, role: String) {
        val sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("nama", nama)
        editor.putString("tanggal_lahir", tanggalLahir)
        editor.putString("status", status)
        editor.putString("email", email)
        editor.putString("role", role)
        editor.remove("nim")
        editor.apply()
    }
}