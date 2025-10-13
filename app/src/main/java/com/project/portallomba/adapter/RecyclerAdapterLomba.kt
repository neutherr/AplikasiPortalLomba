package com.project.portallomba.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.project.portallomba.R
import com.project.portallomba.RegisterLombaActivity
import com.project.portallomba.model.Lomba
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class RecyclerAdapterLomba(list: List<Lomba>, context: Context) :
    RecyclerView.Adapter<RecyclerAdapterLomba.ViewHolder>() {
    private val listData: List<Lomba>
    private var onItemClickCallback: OnItemClickCallback? = null
    var ctx: Context
    fun setOnclickCallback(onItemClickCallback: OnItemClickCallback?) {
        this.onItemClickCallback = onItemClickCallback
    }

    init {
        listData = list
        ctx = context
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val view: View =
            layoutInflater.inflate(R.layout.row_item_lomba, parent, false)
        return ViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item: Lomba = listData[position]
        holder.title.text = item.name
        holder.team.text = item.soloorteam
        holder.instansi.text = item.instansi

        if(item.soloorteam == "Team"){
            holder.team.text = "${item.soloorteam} (${item.max_team} orang)"
        }

        holder.location.text = item.location
        holder.prize.text = "IDR : " + item.pricepool
        holder.period.text = item.period
        holder.registrationDeadline.text = getTimeDifferenceMessage(item.endPeriod)

        if(checkDateNow(item.startPeriod)){
            holder.btnOpen.text = "Not Open Yet"
        }else if(isDateBeforeCurrent(item.endPeriod)){
            holder.btnOpen.text = "Closed"
        } else {
            holder.btnOpen.text = "Open"
            var max_item = 1
            if(item.max_team == "" || item.max_team == null){
                max_item = 1
            }else {
                max_item = item.max_team.toString().toInt()
            }

            val uid = FirebaseAuth.getInstance().currentUser!!.uid

            if(uid != item.id_user){
                holder.itemView.setOnClickListener {
                    val intent = Intent(ctx, RegisterLombaActivity::class.java)
                    intent.putExtra("id_lomba", item.id)
                    intent.putExtra("name_lomba", item.name)
                    intent.putExtra("instansi", item.instansi)
                    intent.putExtra("type_lomba", item.soloorteam)
                    intent.putExtra("max_team", max_item)
                    ctx.startActivity(intent)
                }
            }
        }

    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun checkDateNow(startPeriod: String, pattern: String = "yyyy-MM-dd"): Boolean {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        val startDate = LocalDate.parse(startPeriod, formatter)
        val currentDate = LocalDate.now()
        return currentDate.isBefore(startDate)
    }

    override fun getItemCount(): Int {
        return listData.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var btnOpen: Button
        var title: TextView
        var team: TextView
        var instansi: TextView
        var period: TextView
        var location: TextView
        var prize: TextView
        var registrationDeadline: TextView

        init {
            btnOpen = itemView.findViewById(R.id.btn_open)
            title = itemView.findViewById(R.id.tv_title)
            instansi = itemView.findViewById(R.id.tv_instansi)
            team = itemView.findViewById(R.id.tv_team)
            period = itemView.findViewById(R.id.tv_period)
            location = itemView.findViewById(R.id.tv_location)
            prize = itemView.findViewById(R.id.tv_prize)
            registrationDeadline = itemView.findViewById(R.id.tv_registration_deadline)
        }
    }

    interface OnItemClickCallback {
        fun onItemClick(Lomba: Lomba?)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun isDateBeforeCurrent(dateString: String): Boolean {
        // Define the date format that matches the input string
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        // Parse the input date string into a LocalDate object
        val givenDate = LocalDate.parse(dateString, formatter)
        // Get the current date
        val currentDate = LocalDate.now()
        // Compare the given date with the current date
        return givenDate.isBefore(currentDate)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getTimeDifferenceMessage(dateString: String): String {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

        // Parse the input date string into a LocalDate object
        val givenDate = LocalDate.parse(dateString, dateFormatter).atStartOfDay()


        // Get the current date and time
        val currentDate = LocalDateTime.now()

        // Calculate the duration between the given date and the current date
        val duration = ChronoUnit.SECONDS.between(currentDate, givenDate)

        if (duration <= 0) {
            return "Registration Ends"
        }

        val days = duration / (24 * 3600)
        val hours = (duration % (24 * 3600)) / 3600
        val minutes = (duration % 3600) / 60
        val seconds = duration % 60

        val dayPart = if (days > 0) "$days Days " else ""
        val hourPart = if (hours > 0) "$hours Hours " else ""
        val minutePart = if (minutes > 0) "$minutes Minutes " else ""

        return "Registration Ends in $dayPart$hourPart$minutePart"
    }
}
