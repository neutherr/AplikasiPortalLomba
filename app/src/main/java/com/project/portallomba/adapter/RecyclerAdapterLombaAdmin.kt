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
import com.project.portallomba.model.Lomba
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class RecyclerAdapterLombaAdmin(list: List<Lomba>, context: Context) :
    RecyclerView.Adapter<RecyclerAdapterLombaAdmin.ViewHolder>() {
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
            layoutInflater.inflate(R.layout.row_item_lomba_penyelia, parent, false)
        return ViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item: Lomba = listData[position]
        holder.title.text = item.name
        holder.instansi.text = item.instansi
        // Sesudah
        holder.participant.text = "${item.participant} teams"
        holder.btnSeeParticipant.setOnClickListener {
            onItemClickCallback!!.onItemClick(item)
        }
        holder.btnDelete.setOnClickListener {
            onItemClickCallback!!.onItemDelete(item)
        }
        holder.btnEdit.setOnClickListener {
            onItemClickCallback!!.onItemEdit(item)
        }
    }

    override fun getItemCount(): Int {
        return listData.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var btnSeeParticipant: Button
        var btnDelete: ImageView
        var btnEdit: ImageView
        var title: TextView
        var instansi: TextView
        var participant: TextView

        init {
            btnSeeParticipant = itemView.findViewById(R.id.btn_see_participant)
            btnDelete = itemView.findViewById(R.id.btn_delete)
            instansi = itemView.findViewById(R.id.tv_instansi)
            btnEdit = itemView.findViewById(R.id.btn_edit)
            title = itemView.findViewById(R.id.tv_title)
            participant = itemView.findViewById(R.id.tv_participant)
        }
    }

    interface OnItemClickCallback {
        fun onItemClick(lomba: Lomba?)
        fun onItemEdit(lomba: Lomba?)
        fun onItemDelete(lomba: Lomba?)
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
