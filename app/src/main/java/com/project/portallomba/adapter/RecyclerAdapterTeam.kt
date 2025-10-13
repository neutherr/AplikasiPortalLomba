package com.project.portallomba.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import com.project.portallomba.R
import com.project.portallomba.model.AnggotaTeam
import com.project.portallomba.model.Team
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


class RecyclerAdapterTeam(list: List<Team>, context: Context) :
    RecyclerView.Adapter<RecyclerAdapterTeam.ViewHolder>() {
    private val listData: List<Team>
    private var onItemClickCallback: OnItemClickCallback? = null
    var ctx: Context

    lateinit var adapter : RecyclerAdapterAnggota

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
            layoutInflater.inflate(R.layout.row_item_participant, parent, false)
        return ViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item: Team = listData[position]
        holder.title.text = "Team ${position+1}"
        adapter = RecyclerAdapterAnggota(item.anggota_team as List<AnggotaTeam>, ctx)
        holder.rvData.adapter = adapter

        holder.btnWhatsapp.setOnClickListener {
            if(item.anggota_team!!.size > 0){
                val number = item.anggota_team!![0].phone_number
                val url = "https://api.whatsapp.com/send?phone=$number"
                val i = Intent(Intent.ACTION_VIEW)
                i.data = Uri.parse(url)
                ctx.startActivity(i)
            }
        }
    }

    override fun getItemCount(): Int {
        return listData.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var title: TextView
        var btnWhatsapp : ImageView
        var rvData: RecyclerView

        init {
            title = itemView.findViewById(R.id.tv_title)
            rvData = itemView.findViewById(R.id.rv_data)
            btnWhatsapp = itemView.findViewById(R.id.imgv_whatsapp)
        }
    }

    interface OnItemClickCallback {
        fun onItemClick(Team: Team?)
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
