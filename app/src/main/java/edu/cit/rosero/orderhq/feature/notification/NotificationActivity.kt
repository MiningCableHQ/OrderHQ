package edu.cit.rosero.orderhq.feature.notification

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.core.data.DatabaseHelper

class NotificationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val db = DatabaseHelper(this)
        val orders = db.getOrdersByStatus("For Delivery", "Accepted")

        val rv = findViewById<RecyclerView>(R.id.rvNotifications)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = NotificationAdapter(orders)
    }
}