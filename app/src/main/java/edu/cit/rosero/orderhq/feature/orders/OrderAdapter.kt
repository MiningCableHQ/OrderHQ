package edu.cit.rosero.orderhq.feature.orders

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.core.model.Order

class OrderAdapter(
    private val orders: List<Order>,
    private val currencySymbol: String = "₱",
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderName: TextView = view.findViewById(R.id.tvOrderName)
        val tvClientName: TextView = view.findViewById(R.id.tvClientName)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvDateOrdered: TextView = view.findViewById(R.id.tvDateOrdered)
        val tvDateDeliver: TextView = view.findViewById(R.id.tvDateDeliver)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvRightButton: ImageView = view.findViewById(R.id.tvRightButton)
        val cardBackground: LinearLayout = view.findViewById(R.id.cardBackground)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderName.text = "Order: ${order.orderName}"
        holder.tvClientName.text = "Client: ${order.clientName}"
        holder.tvAmount.text = "Amount: $currencySymbol${String.format("%.2f", order.amount)}"
        holder.tvDateOrdered.text = "Date Ordered: ${order.dateOrdered}"
        holder.tvDateDeliver.text = "Date To Be Delivered: ${order.dateToDeliver}"
        holder.tvStatus.text = "Status: ${order.status}"

        val isHighlighted = position % 2 == 0
        holder.cardBackground.setBackgroundColor(
            if (isHighlighted) Color.parseColor("#3EE594") else Color.WHITE
        )
        val textColor = if (isHighlighted) Color.WHITE else Color.parseColor("#454545")
        holder.tvOrderName.setTextColor(textColor)
        holder.tvClientName.setTextColor(textColor)
        holder.tvAmount.setTextColor(textColor)
        holder.tvDateOrdered.setTextColor(if (isHighlighted) Color.WHITE else Color.parseColor("#454545"))
        holder.tvDateDeliver.setTextColor(if (isHighlighted) Color.WHITE else Color.parseColor("#454545"))
        holder.tvStatus.setTextColor(if (isHighlighted) Color.WHITE else Color.parseColor("#454545"))
        holder.tvRightButton.setColorFilter(if (isHighlighted) Color.WHITE else Color.parseColor("#454545"))

        holder.itemView.setOnClickListener { onItemClick(order) }
    }

    override fun getItemCount() = orders.size
}