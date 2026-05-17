package com.nammakelsa.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class AdminWorkerAdapter(
    private val workerList: MutableList<Worker>,
    private val onAction: (Worker, String) -> Unit
) : RecyclerView.Adapter<AdminWorkerAdapter.AdminViewHolder>() {

    class AdminViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.itemWorkerName)
        val txtSkill: TextView = itemView.findViewById(R.id.itemWorkerSkill)
        val txtStatus: TextView = itemView.findViewById(R.id.itemWorkerStatus)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDeleteWorker)
        val btnDisable: MaterialButton = itemView.findViewById(R.id.btnDisableWorker)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_worker_admin, parent, false)
        return AdminViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val worker = workerList[position]

        holder.txtName.text = worker.name
        holder.txtSkill.text = worker.skill
        
        if (worker.available) {
            holder.txtStatus.text = "Status: Available"
            holder.txtStatus.setTextColor(0xFF4CAF50.toInt())
            holder.btnDisable.text = "Disable"
        } else {
            holder.txtStatus.text = "Status: Busy/Disabled"
            holder.txtStatus.setTextColor(0xFFFF5252.toInt())
            holder.btnDisable.text = "Enable"
        }

        holder.btnDelete.setOnClickListener { onAction(worker, "DELETE") }
        holder.btnDisable.setOnClickListener { onAction(worker, "TOGGLE_AVAILABILITY") }
    }

    override fun getItemCount(): Int = workerList.size
}
