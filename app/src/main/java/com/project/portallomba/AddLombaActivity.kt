package com.project.portallomba

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Pair
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.project.portallomba.databinding.ActivityAddLombaBinding
import com.project.portallomba.model.Lomba
import java.text.SimpleDateFormat
import java.util.*

class AddLombaActivity : AppCompatActivity() {
    var dateStart: String = ""
    var dateEnd:String = ""
    lateinit var binding : ActivityAddLombaBinding
    lateinit var context : Context
    lateinit var loading : ProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        context = this@AddLombaActivity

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
            finish()
        }

        binding.btnNo.setOnClickListener {
            binding.darksystem.visibility = View.GONE
            binding.dialogConfirmation.visibility = View.GONE
        }

        binding.btnYes.setOnClickListener {
            saveData()
        }

        binding.spSoloOrTeam.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItem = parent.getItemAtPosition(position).toString()
                if(selectedItem == "Solo"){
                    binding.etMaxTeam.visibility = View.GONE
                }else if(selectedItem == "Team"){
                    binding.etMaxTeam.visibility = View.VISIBLE
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Handle the case where no item is selected
            }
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

        var error = true

        val name: String = binding.etName.text.toString()
        val category: String = binding.spCategory.selectedItem.toString()
        val soloorteam : String = binding.spSoloOrTeam.selectedItem.toString()
        val location: String = binding.etLocation.text.toString()
        val date: String = binding.etDate.text.toString()
        val period: String = binding.etPeriod.text.toString()
        val instansi: String = binding.etInstansi.text.toString()
        val email: String = binding.etEmail.text.toString()
        val pricepool: String = binding.etPricepool.text.toString()
        var max_team : String = binding.etMaxTeam.text.toString()

        if(binding.spSoloOrTeam.selectedItemPosition == 1){
            max_team = "1"
        }

        if(name == ""){
            Toast.makeText(context, "Enter Name", Toast.LENGTH_SHORT).show()
        }else if(binding.spCategory.selectedItemPosition == 0){
            Toast.makeText(context, "Select Category", Toast.LENGTH_SHORT).show()
        }else if(binding.spSoloOrTeam.selectedItemPosition == 0){
            Toast.makeText(context, "Select Solo/Team", Toast.LENGTH_SHORT).show()
        }else if(binding.spSoloOrTeam.selectedItemPosition == 2 && binding.etMaxTeam.text.toString() == ""){
            Toast.makeText(context, "Masukkan maximal team", Toast.LENGTH_SHORT).show()
        } else if(binding.spSoloOrTeam.selectedItemPosition == 2 && binding.etMaxTeam.text.toString().toInt() < 2){
            Toast.makeText(context, "Team minimal 2", Toast.LENGTH_SHORT).show()
        } else if(location == ""){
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
        }
        else {
            error = false
            loading.show()
            // Get a reference to the "lomba" node in your Firebase database
            val uid = FirebaseAuth.getInstance().currentUser!!.uid
            val lombaRef: DatabaseReference =
                FirebaseDatabase.getInstance().reference.child("lomba")
            // Generate a unique key for the new data entry
            val newLombaKey: String? = lombaRef.push().key

            // Create a new data object with the provided values
            val lombaData = Lomba()
            lombaData.id = newLombaKey.toString()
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
            lombaData.tanggal_dibuat = ServerValue.TIMESTAMP

            // Save the data to the Firebase database under the generated key
            lombaRef.child(newLombaKey!!).setValue(lombaData)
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

        if(error){
            binding.darksystem.visibility = View.GONE
            binding.dialogConfirmation.visibility = View.GONE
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
}