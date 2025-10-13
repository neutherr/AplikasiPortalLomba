package com.project.portallomba

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.project.portallomba.adapter.RecyclerAdapterTeam
import com.project.portallomba.databinding.ActivityParticipantLombaBinding
import com.project.portallomba.model.Team
import java.util.*

class ParticipantLombaActivity : AppCompatActivity() {
    lateinit var binding : ActivityParticipantLombaBinding
    lateinit var context: Context
    lateinit var teamList : ArrayList<Team>
    lateinit var adapter : RecyclerAdapterTeam
    var id_lomba :String = ""
    var name_lomba :String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityParticipantLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        context = this@ParticipantLombaActivity

        id_lomba = intent.getStringExtra("id") as String
        name_lomba = intent.getStringExtra("name") as String

        binding.tvTitle.text = "Participant - ${name_lomba}"

        binding.btnBack.setOnClickListener {
            finish()
        }

        getData()
    }

    fun getData() {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val rootRef = FirebaseDatabase.getInstance().reference
        val lombaRef = rootRef.child("team_lomba")
        val query = lombaRef.orderByChild("id_lomba").equalTo(id_lomba)
        teamList = ArrayList<Team>()
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                teamList.clear()
                for (snapshot in dataSnapshot.children) {
                    val lomba = snapshot.getValue(Team::class.java) as Team
                    teamList.add(lomba)
                }
                adapter = RecyclerAdapterTeam(teamList, context)

                adapter.setOnclickCallback(object : RecyclerAdapterTeam.OnItemClickCallback {
                    override fun onItemClick(lomba: Team?) {
                        val intent = Intent(context, ParticipantLombaActivity::class.java)
                        intent.putExtra("id", lomba?.id)
                        startActivity(intent)
                    }

                })

                binding.rvData.adapter = adapter
                if (teamList.size == 0) {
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