package com.project.portallomba.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.project.portallomba.LombaByCategoryActivity
import com.project.portallomba.adapter.RecyclerAdapterLomba
import com.project.portallomba.databinding.FragmentHomeBinding
import com.project.portallomba.model.Lomba
import java.util.*

class HomeFragment : Fragment() {
    lateinit var binding : FragmentHomeBinding
    lateinit var ctx:Context
    lateinit var lombaList : ArrayList<Lomba>
    lateinit var adapter : RecyclerAdapterLomba
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(layoutInflater)
        ctx = requireContext()

        binding.cardCaptureTheFlag.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "Capture The Flag")
            startActivity(intent)
        }
        binding.cardUiUx.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "UI/UX")
            startActivity(intent)
        }
        binding.cardDataMining.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "Data Mining")
            startActivity(intent)
        }
        binding.cardBusinessIt.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "Business IT Innovation")
            startActivity(intent)
        }
        binding.cardESports.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "E-Sports")
            startActivity(intent)
        }
        binding.cardInternetOfThings.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "Internet of Things")
            startActivity(intent)
        }
        binding.cardSoftwareDevelopment.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "Software Development")
            startActivity(intent)
        }
        binding.cardBugHunter.setOnClickListener {
            val intent = Intent(context, LombaByCategoryActivity::class.java)
            intent.putExtra("category", "Bug Hunter")
            startActivity(intent)
        }
        getData()

        return binding.root
    }

    fun getData() {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val rootRef = FirebaseDatabase.getInstance().reference
        val lombaRef = rootRef.child("lomba")
        lombaList = ArrayList<Lomba>()
        lombaRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                lombaList.clear()
                for (snapshot in dataSnapshot.children) {
                    val lomba = snapshot.getValue(Lomba::class.java) as Lomba
                    lombaList.add(lomba)
                }
                adapter = RecyclerAdapterLomba(lombaList, ctx)
                binding.rvData.adapter = adapter
                if (lombaList.size == 0) {
                    Toast.makeText(context, "Data Tidak Tersedia", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Failed to read value
                Log.w("FirebaseData", "Failed to read value.", databaseError.toException())
            }
        })
    }
}