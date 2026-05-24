package edu.cit.rosero.orderhq.feature.notification

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.core.model.Order

class NotificationAdapter(private val orders: List<Order>) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvNotifTitle)
        val tvSubtitle: TextView = view.findViewById(R.id.tvNotifSubtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orders[position]
        holder.tvTitle.text = "${order.orderName} For Delivery!"
        holder.tvSubtitle.text = "Order for ${order.clientName} is set for delivery. View details here for more info"
    }

    override fun getItemCount() = orders.size
}