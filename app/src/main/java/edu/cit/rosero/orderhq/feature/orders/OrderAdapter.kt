package edu.cit.rosero.orderhq.feature.orders

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.core.model.Order
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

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

        // Parse the delivery date
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US) // Adjust format as needed
        val currentDate = Date()
        val deliveryDate = try {
            dateFormat.parse(order.dateToDeliver)
        } catch (e: ParseException) {
            // If parsing fails, use current date as fallback
            currentDate
        }

        // Calculate days difference
        val diffInMillis = deliveryDate.time - currentDate.time
        val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)

        val isHighlighted = position % 2 == 0
        val ctx = holder.itemView.context
        var backgroundColor: Int
        var textColor: Int

        // Check if delivery is late (beyond current date)
        if (diffInDays < 0 && !order.status.equals("Paid")) {
            // Late delivery - Red background
            backgroundColor = Color.parseColor("#E7947F")
        }
        // Check if delivery is within 2 days (0, 1, or 2 days from now)
        else if (diffInDays < 2 && !order.status.equals("Paid")) {
            // Within 2 days - Yellow/Orange warning background
            backgroundColor = Color.parseColor("#E9E976")
        }
        // Original alternating highlight logic
        else {
            val isHighlighted = position % 2 == 0
            backgroundColor = if (isHighlighted) Color.parseColor("#3EE594")
            else ContextCompat.getColor(ctx, R.color.colorSurface)
        }
        textColor = ContextCompat.getColor(ctx, R.color.colorTextPrimary)

        //Apply colors
        holder.cardBackground.setBackgroundColor(backgroundColor)
        holder.tvOrderName.setTextColor(textColor)
        holder.tvClientName.setTextColor(textColor)
        holder.tvAmount.setTextColor(textColor)
        holder.tvDateOrdered.setTextColor(textColor)
        holder.tvDateDeliver.setTextColor(textColor)
        holder.tvStatus.setTextColor(textColor)
        holder.tvRightButton.setColorFilter(textColor)

        holder.itemView.setOnClickListener { onItemClick(order) }
    }

    override fun getItemCount() = orders.size
}