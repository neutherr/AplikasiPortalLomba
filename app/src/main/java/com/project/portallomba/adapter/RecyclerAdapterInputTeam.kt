package com.project.portallomba.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.project.portallomba.R
import com.project.portallomba.model.AnggotaTeam

class RecyclerAdapterInputTeam(
    private var listData: MutableList<AnggotaTeam>,
    private val context: Context
) : RecyclerView.Adapter<RecyclerAdapterInputTeam.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val view = layoutInflater.inflate(R.layout.row_item_input_anggota, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listData[position]

        holder.title.text = if (position == 0) {
            item.role = "ketua"
            "Ketua"
        } else {
            item.role = "anggota"
            "Anggota ${position + 1}"
        }

        // Menghapus listener lama agar tidak menumpuk
        holder.institusi.removeTextChangedListener(holder.institusiWatcher)
        holder.name.removeTextChangedListener(holder.nameWatcher)
        holder.email.removeTextChangedListener(holder.emailWatcher)
        holder.phone_number.removeTextChangedListener(holder.phoneWatcher)

        // Set text
        holder.institusi.setText(item.institusi)
        holder.name.setText(item.name)
        holder.email.setText(item.email)
        holder.phone_number.setText(item.phone_number)

        // Set listener baru
        holder.updatePosition(item)
        holder.institusi.addTextChangedListener(holder.institusiWatcher)
        holder.name.addTextChangedListener(holder.nameWatcher)
        holder.email.addTextChangedListener(holder.emailWatcher)
        holder.phone_number.addTextChangedListener(holder.phoneWatcher)
    }

    override fun getItemCount(): Int = listData.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tv_title)
        val institusi: EditText = itemView.findViewById(R.id.et_institusi)
        val name: EditText = itemView.findViewById(R.id.et_name)
        val email: EditText = itemView.findViewById(R.id.et_email)
        val phone_number: EditText = itemView.findViewById(R.id.et_phone_number)

        lateinit var institusiWatcher: TextWatcher
        lateinit var nameWatcher: TextWatcher
        lateinit var emailWatcher: TextWatcher
        lateinit var phoneWatcher: TextWatcher

        private lateinit var currentItem: AnggotaTeam

        fun updatePosition(item: AnggotaTeam) {
            this.currentItem = item
        }

        init {
            institusiWatcher = createTextWatcher { currentItem.institusi = it }
            nameWatcher = createTextWatcher { currentItem.name = it }
            emailWatcher = createTextWatcher { currentItem.email = it }
            phoneWatcher = createTextWatcher { currentItem.phone_number = it }
        }

        private fun createTextWatcher(onTextChanged: (String) -> Unit): TextWatcher {
            return object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    onTextChanged(s.toString())
                }
                override fun afterTextChanged(s: Editable?) {}
            }
        }
    }
}