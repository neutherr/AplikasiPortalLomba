package com.project.portallomba

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.project.portallomba.adapter.RecyclerAdapterMyLomba
import com.project.portallomba.databinding.ActivityImyLombaBinding
import com.project.portallomba.model.Team
import java.util.*

class IMyLombaActivity : AppCompatActivity() {
    lateinit var binding : ActivityImyLombaBinding
    lateinit var context: Context
    lateinit var lombaList : ArrayList<Team>
    lateinit var adapter : RecyclerAdapterMyLomba

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImyLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        context = this@IMyLombaActivity

        getData()
    }

    fun getData() {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val rootRef = FirebaseDatabase.getInstance().reference
        val lombaRef = rootRef.child("team_lomba")
        val query = lombaRef.orderByChild("id_user").equalTo(uid)
        lombaList = ArrayList<Team>()
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                lombaList.clear()
                for (snapshot in dataSnapshot.children) {
                    val team = snapshot.getValue(Team::class.java) as Team
                    lombaList.add(team)
                }
                adapter = RecyclerAdapterMyLomba(lombaList, context)

                adapter.setOnclickCallback(object : RecyclerAdapterMyLomba.OnItemClickCallback {
                    override fun onItemClick(team: Team?) {
                        val intent = Intent(context, ParticipantLombaActivity::class.java)
                        intent.putExtra("id", team?.id_lomba)
                        intent.putExtra("name", team?.name_lomba)
                        startActivity(intent)
                    }

                })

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