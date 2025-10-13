package com.project.portallomba.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.project.portallomba.R
import com.project.portallomba.model.Team
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class RecyclerAdapterMyLomba(list: List<Team>, context: Context) :
    RecyclerView.Adapter<RecyclerAdapterMyLomba.ViewHolder>() {
    private val listData: List<Team>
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
            layoutInflater.inflate(R.layout.row_item_lomba_my_lomba, parent, false)
        return ViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item: Team = listData[position]
        holder.title.text = item.name_lomba
        holder.instansi.text = item.instansi
    }

    override fun getItemCount(): Int {
        return listData.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var title: TextView
        var instansi: TextView
        init {
            title = itemView.findViewById(R.id.tv_title)
            instansi = itemView.findViewById(R.id.tv_instansi)
        }
    }

    interface OnItemClickCallback {
        fun onItemClick(lomba: Team?)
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
