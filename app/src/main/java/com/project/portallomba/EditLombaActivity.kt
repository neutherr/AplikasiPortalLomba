package com.project.portallomba

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.core.util.Pair
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.project.portallomba.databinding.ActivityAddLombaBinding
import com.project.portallomba.databinding.ActivityEditLombaBinding
import com.project.portallomba.model.Lomba
import com.project.portallomba.model.User
import java.text.SimpleDateFormat
import java.util.*

class EditLombaActivity : AppCompatActivity() {
    var dateStart: String = ""
    var dateEnd:String = ""
    lateinit var binding : ActivityEditLombaBinding
    lateinit var context : Context
    lateinit var loading : ProgressDialog
    lateinit var id : String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        context = this@EditLombaActivity

        id = intent.getStringExtra("id") as String

        getData(id)

        binding.btnApply.setOnClickListener {
            binding.darksystem.visibility = View.VISIBLE
            binding.dialogConfirmation.visibility = View.VISIBLE
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.etPeriod.setOnClickListener{
            onDateRangePicker(binding.etPeriod)
        }

        binding.btnHome.setOnClickListener{
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }

        binding.btnNo.setOnClickListener {
            binding.darksystem.visibility = View.GONE
            binding.dialogConfirmation.visibility = View.GONE
        }

        binding.btnYes.setOnClickListener {
            saveData()
        }

        binding.etDate.setOnClickListener{
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                    binding.etDate.setText(selectedDate)
                },
                year,
                month,
                day
            )
            datePickerDialog.show()
        }
    }

    fun saveData() {
        loading = ProgressDialog(this)
        loading.setMessage("Loading...")
        loading.setCancelable(false)

        val name: String = binding.etName.text.toString()
        val category: String = binding.spCategory.selectedItem.toString()
        val soloorteam : String = binding.spSoloOrTeam.text.toString()
        val max_team : String = binding.etMaxTeam.text.toString()
        val location: String = binding.etLocation.text.toString()
        val date: String = binding.etDate.text.toString()
        val period: String = binding.etPeriod.text.toString()
        val instansi: String = binding.etInstansi.text.toString()
        val email: String = binding.etEmail.text.toString()
        val pricepool: String = binding.etPricepool.text.toString()

        if(name == ""){
            Toast.makeText(context, "Enter Name", Toast.LENGTH_SHORT).show()
        }else if(binding.spCategory.selectedItemPosition == 0){
            Toast.makeText(context, "Select Category", Toast.LENGTH_SHORT).show()
        }else if(location == ""){
            Toast.makeText(context, "Enter Name", Toast.LENGTH_SHORT).show()
        }else if(date == ""){
            Toast.makeText(context, "Enter Date", Toast.LENGTH_SHORT).show()
        }else if(period == ""){
            Toast.makeText(context, "Enter Registration Period", Toast.LENGTH_SHORT).show()
        }else if(instansi == ""){
            Toast.makeText(context, "Enter Instansi", Toast.LENGTH_SHORT).show()
        }else if(email == ""){
            Toast.makeText(context, "Enter Email", Toast.LENGTH_SHORT).show()
        }else if(pricepool == ""){
            Toast.makeText(context, "Enter Pricepool", Toast.LENGTH_SHORT).show()
        }else {
            loading.show()
            // Get a reference to the "lomba" node in your Firebase database
            val uid = FirebaseAuth.getInstance().currentUser!!.uid
            val lombaRef: DatabaseReference =
                FirebaseDatabase.getInstance().reference.child("lomba")
            // Generate a unique key for the new data entry
            // Create a new data object with the provided values
            val lombaData = Lomba()
            lombaData.id = id
            lombaData.id_user = uid
            lombaData.name = name
            lombaData.category = category
            lombaData.soloorteam = soloorteam
            lombaData.max_team = max_team
            lombaData.location = location
            lombaData.date = date
            lombaData.period = period
            lombaData.startPeriod = dateStart
            lombaData.endPeriod = dateEnd
            lombaData.instansi = instansi
            lombaData.email = email
            lombaData.pricepool = pricepool
            lombaData.participant = 0

            // Save the data to the Firebase database under the generated key
            lombaRef.child(id).setValue(lombaData)
                .addOnSuccessListener(OnSuccessListener<Void?> { // Data saved successfully
                    binding.dialogConfirmation.visibility = View.GONE
                    binding.dialogSuccess.visibility = View.VISIBLE
                    loading.dismiss()
                })
                .addOnFailureListener(OnFailureListener { e -> // Failed to save data
                    loading.dismiss()
                    Toast.makeText(
                        applicationContext,
                        "Failed to save data: " + e.message,
                        Toast.LENGTH_SHORT
                    ).show()
                })
        }
    }

    fun onDateRangePicker(periode: EditText) {
        val materialDateBuilder = MaterialDatePicker.Builder.dateRangePicker()
        materialDateBuilder.setTitleText("SELECT A DATE")
        // picker
        val materialDatePicker: MaterialDatePicker<*> = materialDateBuilder.build()
        materialDatePicker.show(supportFragmentManager, "MATERIAL_DATE_PICKER")
        materialDatePicker.addOnPositiveButtonClickListener {
            val selectedDates = materialDatePicker.selection as Pair<*, *>?
            val rangeDate = Pair(
                Date(
                    (selectedDates!!.first as Long)
                ), Date((selectedDates.second as Long))
            )
            val startDate = rangeDate.first
            val endDate = rangeDate.second
            val simpleFormat = SimpleDateFormat("dd-MM-yyyy")
            periode.setText(simpleFormat.format(startDate) + " s/d " + simpleFormat.format(endDate))
            periode.clearFocus()
            val dbFormat = SimpleDateFormat("yyyy-MM-dd")
            dateStart = dbFormat.format(startDate)
            dateEnd = dbFormat.format(endDate)
        }
    }

    fun getData(id:String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            val rootRef = FirebaseDatabase.getInstance().reference
            val lombaRef = rootRef.child("lomba")
            // Query to find the user with the matching id
            val query = lombaRef.orderByChild("id").equalTo(id)
            query.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    if (dataSnapshot.exists()) {
                        for (lombaSnapshot in dataSnapshot.children) {
                            val lomba = lombaSnapshot.getValue(Lomba::class.java) as Lomba
                            if (lomba != null) {
                                binding.etDate.setText(lomba.date)
                                binding.etPeriod.setText(lomba.period)
                                binding.etPricepool.setText(lomba.pricepool)
                                binding.etEmail.setText(lomba.email)
                                binding.etName.setText(lomba.name)
                                binding.etInstansi.setText(lomba.instansi)
                                binding.etLocation.setText(lomba.location)

                                val categoryArray = resources.getStringArray(R.array.arr_category)
                                val categoryList = categoryArray.toList() as ArrayList<String>
                                val searchString = lomba.category
                                val index = categoryList.indexOf(searchString)
                                binding.spCategory.setSelection(index)
                                binding.spSoloOrTeam.setText(lomba.soloorteam)
                                binding.etMaxTeam.setText(lomba.max_team)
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
}