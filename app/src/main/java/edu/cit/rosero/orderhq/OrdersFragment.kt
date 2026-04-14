package edu.cit.rosero.orderhq

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class OrdersFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = DatabaseHelper(requireContext())
        val orders = db.getOrdersByStatus("Pending", "Accepted", "For Delivery")

        val rv = view.findViewById<RecyclerView>(R.id.rvOrders)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = OrderAdapter(orders) { order ->
            val intent = Intent(requireContext(), OrderDetailActivity::class.java)
            intent.putExtra("ORDER_ID", order.id)
            intent.putExtra("ORDER_NAME", order.orderName)
            intent.putExtra("CLIENT_NAME", order.clientName)
            intent.putExtra("DATE_ORDERED", order.dateOrdered)
            intent.putExtra("DATE_DELIVER", order.dateToDeliver)
            intent.putExtra("AMOUNT", order.amount)
            intent.putExtra("STATUS", order.status)
            intent.putExtra("NOTE", order.note)
            startActivity(intent)
        }

        view.findViewById<ImageButton>(R.id.btnNotification).setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }
    }
}