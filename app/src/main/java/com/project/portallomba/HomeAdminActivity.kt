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
import com.project.portallomba.adapter.RecyclerAdapterLombaAdmin
import com.project.portallomba.databinding.ActivityHomeAdminBinding
import com.project.portallomba.model.Lomba
import java.util.*

class HomeAdminActivity : AppCompatActivity() {
    lateinit var binding : ActivityHomeAdminBinding
    lateinit var context: Context
    lateinit var lombaList : ArrayList<Lomba>
    lateinit var adapter : RecyclerAdapterLombaAdmin

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)
        context = this@HomeAdminActivity

        binding.btnAdd.setOnClickListener {
            val intent = Intent(context, AddLombaActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            val builder = AlertDialog.Builder(
                context
            )
            builder.setTitle("Konfirmasi")
                .setMessage("Yakin ingin keluar?")
            builder.setPositiveButton(
                "Ya"
            ) { _: DialogInterface?, _: Int -> signout() }
            builder.setNegativeButton(
                "Tidak"
            ) { _: DialogInterface?, _: Int -> }
            val dialog = builder.create()
            dialog.show()
        }

        getData()
    }

    fun deleteData(id :String){
        val rootRef = FirebaseDatabase.getInstance().reference
        val lombaRef = rootRef.child("lomba")
        val deleted = lombaRef.child(id)
        deleted.removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show()
                Log.d("Firebase", "User deleted successfully")
            } else {
                Log.w("Firebase", "Failed to delete user", task.exception)
            }
        }
    }

    fun signout() {
        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.signOut()
        val intent = Intent(context, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }


    fun getData() {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val rootRef = FirebaseDatabase.getInstance().reference
        val lombaRef = rootRef.child("lomba")
        val query = lombaRef.orderByChild("id_user").equalTo(uid)
        lombaList = ArrayList<Lomba>()
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                lombaList.clear()
                for (snapshot in dataSnapshot.children) {
                    val lomba = snapshot.getValue(Lomba::class.java) as Lomba
                    lombaList.add(lomba)
                }
                adapter = RecyclerAdapterLombaAdmin(lombaList, context)

                adapter.setOnclickCallback(object : RecyclerAdapterLombaAdmin.OnItemClickCallback {
                    override fun onItemClick(lomba: Lomba?) {
                        val intent = Intent(context, ParticipantLombaActivity::class.java)
                        intent.putExtra("id", lomba?.id)
                        intent.putExtra("name", lomba?.name)
                        startActivity(intent)
                    }

                    override fun onItemEdit(lomba: Lomba?) {
                        val intent = Intent(context, EditLombaActivity::class.java)
                        intent.putExtra("id", lomba?.id)
                        startActivity(intent)
                    }

                    override fun onItemDelete(lomba: Lomba?) {
                        val builder = AlertDialog.Builder(context)
                        builder.setTitle("Delete Confirmation")
                        builder.setMessage("Are you sure you want to delete this item?")
                        builder.setPositiveButton("Yes") { _, _ ->
                            deleteData(lomba!!.id)
                        }
                        builder.setNegativeButton("No") { dialog, _ ->
                            dialog.dismiss()
                        }
                        val dialog: AlertDialog = builder.create()
                        dialog.show()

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