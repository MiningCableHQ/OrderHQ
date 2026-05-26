package edu.cit.rosero.orderhq.feature.notification

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.core.model.Order

class NotificationAdapter(
    private val orders: List<Order>,
    private val onItemClick: (Order) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivNotifIcon: ImageView    = view.findViewById(R.id.ivNotifIcon)
        val tvTitle: TextView         = view.findViewById(R.id.tvNotifTitle)
        val tvSubtitle: TextView      = view.findViewById(R.id.tvNotifSubtitle)
        val tvNotifDate: TextView     = view.findViewById(R.id.tvNotifDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orders[position]

        holder.ivNotifIcon.setImageResource(when (order.status) {
            "Accepted"     -> R.drawable.ic_accepted
            "For Delivery" -> R.drawable.ic_delivery
            else           -> R.drawable.ic_pending
        })

        // ic_accepted is larger than the other PNGs — add padding to visually match them
        val density = holder.itemView.context.resources.displayMetrics.density
        val paddingPx = if (order.status == "Accepted") (4 * density).toInt() else 0
        holder.ivNotifIcon.setPadding(paddingPx, paddingPx, paddingPx, paddingPx)

        holder.tvTitle.text     = "${order.orderName} — ${order.status}"
        holder.tvSubtitle.text  = order.clientName
        holder.tvNotifDate.text = "Deliver by: ${order.dateToDeliver}"

        holder.itemView.setOnClickListener { onItemClick(order) }
    }

    override fun getItemCount() = orders.size
}
