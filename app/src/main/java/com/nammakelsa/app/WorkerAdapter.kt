package com.nammakelsa.app

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.net.URLEncoder

class WorkerAdapter(
    private var workerList: ArrayList<Worker>
) : RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder>() {

    class WorkerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.itemWorkerName)
        val txtSkill: TextView = itemView.findViewById(R.id.itemWorkerSkill)
        val txtLocation: TextView = itemView.findViewById(R.id.itemWorkerLocation)
        val txtPhone: TextView = itemView.findViewById(R.id.itemWorkerPhoneText)
        val txtWage: TextView = itemView.findViewById(R.id.itemWorkerWage)
        val txtStatus: TextView = itemView.findViewById(R.id.itemWorkerStatus)
        val btnCall: MaterialButton = itemView.findViewById(R.id.btnCall)
        val btnWhatsapp: MaterialButton = itemView.findViewById(R.id.btnWhatsapp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_worker, parent, false)
        return WorkerViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) {
        val worker = workerList[position]
        val context = holder.itemView.context

        holder.txtName.text = worker.name
        holder.txtSkill.text = worker.skill
        holder.txtLocation.text = "Location: ${worker.location}"
        holder.txtPhone.text = "Phone: ${worker.phone}"
        holder.txtWage.text = "Wage: ₹${worker.wage}/day"

        if (worker.available) {
            holder.txtStatus.text = "Available"
            holder.txtStatus.setBackgroundResource(R.drawable.bg_status_available)
        } else {
            holder.txtStatus.text = "Busy"
            holder.txtStatus.setBackgroundResource(R.drawable.bg_status_unavailable)
        }

        holder.btnCall.setOnClickListener {
            if (worker.phone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:${worker.phone}")
                context.startActivity(intent)
            } else {
                Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show()
            }
        }

        holder.btnWhatsapp.setOnClickListener {
            if (worker.phone.isNotEmpty()) {
                try {
                    val message = "Hi, I found your profile on NammaKelsa."
                    val url = "https://api.whatsapp.com/send?phone=${worker.phone}&text=" + URLEncoder.encode(message, "UTF-8")
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = Uri.parse(url)
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "WhatsApp not installed or error occurred", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = workerList.size

    fun updateList(newList: ArrayList<Worker>) {
        workerList = newList
        notifyDataSetChanged()
    }
}
