package com.project.portallomba

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.project.portallomba.adapter.RecyclerAdapterLomba
import com.project.portallomba.databinding.ActivityLombaByCategoryBinding
import com.project.portallomba.model.Lomba
import java.util.*

class LombaByCategoryActivity : AppCompatActivity() {
    lateinit var binding : ActivityLombaByCategoryBinding
    lateinit var context : Context
    lateinit var lombaList : ArrayList<Lomba>
    lateinit var adapter : RecyclerAdapterLomba
    lateinit var category :String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLombaByCategoryBinding.inflate(layoutInflater)
        context = this@LombaByCategoryActivity

        category = intent.getStringExtra("category") as String

        getData(category)

        binding.tvTitle.text = category

        setContentView(binding.root)
    }

    fun getData(key : String) {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val rootRef = FirebaseDatabase.getInstance().reference
        val lombaRef = rootRef.child("lomba")
        val query = lombaRef.orderByChild("category").equalTo(key)
        lombaList = ArrayList<Lomba>()
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                lombaList.clear()
                for (snapshot in dataSnapshot.children) {
                    val lomba = snapshot.getValue(Lomba::class.java) as Lomba
                    lombaList.add(lomba)
                }
                adapter = RecyclerAdapterLomba(lombaList, context)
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