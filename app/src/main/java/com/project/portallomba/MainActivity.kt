package com.project.portallomba

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.project.portallomba.databinding.ActivityMainBinding
import com.project.portallomba.fragment.HomeFragment
import com.project.portallomba.fragment.ProfileFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    lateinit var firebaseAuth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        val role = getUserPref("role")
        if(role == "admin"){
            startActivity(Intent(this, HomeAdminActivity::class.java))
            finish()
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkLogin()

        val homeFragment = HomeFragment()
        val profileFragment = ProfileFragment()

        val profile = intent.getStringExtra("profile")

        if (profile != null) {
            replaceFragment(profileFragment)
        } else {
            replaceFragment(homeFragment)
        }
        binding.navHome.setOnClickListener {
            replaceFragment(homeFragment)
        }
        binding.navProfile.setOnClickListener {
            replaceFragment(profileFragment)
        }
    }

    fun checkLogin() {
        firebaseAuth = FirebaseAuth.getInstance()
        if (firebaseAuth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun getUserPref(key : String):String {
        val sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getString(key, "") as String
    }

}