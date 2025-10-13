package com.project.portallomba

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

class RegisterActivity : AppCompatActivity() {
    lateinit var binding: ActivityRegisterBinding
    lateinit var firebaseAuth: FirebaseAuth
    lateinit var loading: ProgressDialog
    lateinit var context: Context
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        context = this@RegisterActivity
        firebaseAuth = FirebaseAuth.getInstance()

        binding.tvSignIn.setOnClickListener {
            finish()
        }

        binding.btnLogin.setOnClickListener {
            val nama = binding.etNama.text.toString()
            val nim = binding.etNim.text.toString()
            val email = binding.etEmail.text.toString()
            val passworConfirm = binding.etPasswordConfirm.text.toString()
            val password = binding.etPassword.text.toString()

            loading = ProgressDialog(this)
            loading.setMessage("Loading...")
            loading.setCancelable(false)

            if (TextUtils.isEmpty(nama)) {
                Toast.makeText(context, "Enter Name", Toast.LENGTH_SHORT).show()
            }else if (TextUtils.isEmpty(email)) {
                Toast.makeText(context, "Enter NIM", Toast.LENGTH_SHORT).show()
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
                            val lombaRef: DatabaseReference =
                                FirebaseDatabase.getInstance().reference.child("users")
                            // Generate a unique key for the new data entry
                            val newLombaKey: String? = lombaRef.push().key
                            val userData = User()
                            userData.id = userId.toString()
                            userData.nim = nim
                            userData.nama = nama
                            userData.email = email
                            userData.role = "user"

                            // Save the data to the Firebase database under the generated key
                            lombaRef.child(newLombaKey!!).setValue(userData)
                                .addOnSuccessListener {
                                    loading.dismiss()

                                    saveUserData(nama, nim, email, "user")

                                    Toast.makeText(
                                        context,
                                        "Registration Successfull",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    val intent = Intent(context, MainActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    startActivity(intent)
                                    finish()
                                }
                                .addOnFailureListener(OnFailureListener { e -> // Failed to save data
                                    loading.dismiss()
                                    Toast.makeText(
                                        applicationContext,
                                        "Failed to save data: " + e.message,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                })
                        } else {
                            loading.dismiss()
                            Toast.makeText(
                                context,
                                "Authentication failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            }
        }
    }

    fun saveUserData(nama: String, nim: String, email :String, role: String) {
        val sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("nama", nama)
        editor.putString("nim", nim)
        editor.putString("email", email)
        editor.putString("role", role)
        editor.apply()
    }
}