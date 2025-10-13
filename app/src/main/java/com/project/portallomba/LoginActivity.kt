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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

            loading.show()

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this@LoginActivity, "Enter Email", Toast.LENGTH_SHORT).show()
            } else if (TextUtils.isEmpty(password)) {
                Toast.makeText(this@LoginActivity, "Enter Password", Toast.LENGTH_SHORT).show()
            } else {
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            loading.dismiss()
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
            val rootRef = FirebaseDatabase.getInstance().reference
            val usersRef = rootRef.child("users")

            // Query to find the user with the matching id
            val query = usersRef.orderByChild("id").equalTo(uid)

            query.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    if (dataSnapshot.exists()) {
                        for (userSnapshot in dataSnapshot.children) {
                            val user = userSnapshot.getValue(User::class.java)
                            if (user != null) {
                                saveUserData(user.nama, user.nim, user.email, user.role)
                                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                                startActivity(intent)
                                finish()
                            } else {
                                Log.d("FirebaseData", "No user data found for UID: $uid")
                            }
                        }
                    } else {
                        Log.d("FirebaseData", "No user with id: $uid found")
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    // Failed to read value
                    Log.w("FirebaseData", "Failed to read value.", databaseError.toException())
                }
            })
        } else {
            Log.w("FirebaseData", "User not logged in or UID is null")
        }
    }

    fun saveUserData(nama:String, nim: String, email :String, role: String) {
        val sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("nama", nama)
        editor.putString("nim", nim)
        editor.putString("email", email)
        editor.putString("role", role)
        editor.apply()
    }
}