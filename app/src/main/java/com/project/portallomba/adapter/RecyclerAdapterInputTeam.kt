package com.project.portallomba.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.project.portallomba.R
import com.project.portallomba.RegisterLombaActivity
import com.project.portallomba.model.AnggotaTeam
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class RecyclerAdapterInputTeam(
    private var listData: MutableList<AnggotaTeam>,
    private val context: Context
) : RecyclerView.Adapter<RecyclerAdapterInputTeam.ViewHolder>() {

    private var onItemClickCallback: OnItemClickCallback? = null

    fun setOnClickCallback(onItemClickCallback: OnItemClickCallback?) {
        this.onItemClickCallback = onItemClickCallback
    }

    fun updateList(newList: List<AnggotaTeam>) {
        listData.clear()
        listData.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val view = layoutInflater.inflate(R.layout.row_item_input_anggota, parent, false)
        return ViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listData[position]

        val nameTitle = if (position == 0) {
            item.role = "ketua"
            "Ketua"
        } else {
            item.role = "anggota"
            "Anggota $position"
        }

        holder.title.text = nameTitle

        holder.name.text = item.name
        holder.nim.text = item.nim
        holder.phone_number.text = item.phone_number
        holder.email.text = item.email

        holder.name.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                item.name = holder.name.text.toString()
            }
        })

        holder.nim.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                item.nim = holder.nim.text.toString()
            }
        })

        holder.email.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                item.email = holder.email.text.toString()
            }
        })

        holder.phone_number.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                item.phone_number = holder.phone_number.text.toString()
            }
        })
    }

    override fun getItemCount(): Int = listData.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tv_title)
        val name: TextView = itemView.findViewById(R.id.et_name)
        val nim: TextView = itemView.findViewById(R.id.et_nim)
        val phone_number: TextView = itemView.findViewById(R.id.et_phone_number)
        val email: TextView = itemView.findViewById(R.id.et_email)
    }

    interface OnItemClickCallback {
        fun onItemClick(anggotaTeam: AnggotaTeam?)
    }
}
