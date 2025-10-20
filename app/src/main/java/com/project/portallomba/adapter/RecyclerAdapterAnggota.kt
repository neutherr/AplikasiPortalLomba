package com.project.portallomba.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.project.portallomba.R
import com.project.portallomba.model.AnggotaTeam

class RecyclerAdapterAnggota(list: List<AnggotaTeam>, context: Context) :
    RecyclerView.Adapter<RecyclerAdapterAnggota.ViewHolder>() {
    private val listData: List<AnggotaTeam>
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
            layoutInflater.inflate(R.layout.row_item_anggota, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val item: AnggotaTeam = listData[position]
        holder.role.text = item.role
        holder.name.text =  "Nama : ${item.name}"
        holder.email.text =  "Email : ${item.email}"
        holder.phone_number.text =  "Nomor HP : ${item.phone_number}"
        holder.institusi.text =  "Institusi : ${item.institusi}" // Perbaikan di sini
    }

    override fun getItemCount(): Int {
        return listData.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var role: TextView
        var name: TextView
        var institusi: TextView // Perbaikan di sini
        var phone_number: TextView
        var email: TextView

        init {
            role = itemView.findViewById(R.id.tv_role)
            name = itemView.findViewById(R.id.tv_name)
            institusi = itemView.findViewById(R.id.tv_institusi) // Perbaikan di sini
            phone_number = itemView.findViewById(R.id.tv_phone_number)
            email = itemView.findViewById(R.id.tv_email)
        }
    }

    interface OnItemClickCallback {
        fun onItemClick(AnggotaTeam: AnggotaTeam?)
    }
}