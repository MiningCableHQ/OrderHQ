package edu.cit.rosero.orderhq

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseHelper(requireContext())
        val allOrders = db.getAllOrders()

        view.findViewById<TextView>(R.id.tvPending).text =
            allOrders.count { it.status == "Pending" }.toString()
        view.findViewById<TextView>(R.id.tvDelivery).text =
            allOrders.count { it.status == "For Delivery" }.toString()
        view.findViewById<TextView>(R.id.tvAccepted).text =
            allOrders.count { it.status == "Accepted" }.toString()
        view.findViewById<TextView>(R.id.tvPaid).text =
            allOrders.count { it.status == "Paid" }.toString()

        val sdf = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
        val today = Calendar.getInstance()
        val todayStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(today.time)

        val dailyRevenue = allOrders.filter {
            it.status == "Paid" && it.dateOrdered == sdf.format(today.time)
        }.sumOf { it.amount }

        view.findViewById<TextView>(R.id.tvDailyRevenue).text = "₱${String.format("%.2f", dailyRevenue)}"
        view.findViewById<TextView>(R.id.tvDailyDate).text = "Date: $todayStr"

        val weeklyRevenue = allOrders.filter { it.status == "Paid" }.sumOf { it.amount }
        view.findViewById<TextView>(R.id.tvWeeklyRevenue).text = "₱${String.format("%.2f", weeklyRevenue)}"
        view.findViewById<TextView>(R.id.tvWeeklyDate).text = "This Week"

        view.findViewById<TextView>(R.id.tvMonthlyRevenue).text = "₱${String.format("%.2f", weeklyRevenue)}"
        view.findViewById<TextView>(R.id.tvMonthlyDate).text = "This Month"

        view.findViewById<ImageButton>(R.id.btnNotification).setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }
    }
}