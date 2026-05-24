package edu.cit.rosero.orderhq.feature.notification

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp

class NotificationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val db = OrderHQApp.instance.database
        val prefs = OrderHQApp.instance.preferencesManager
        val userId = prefs.getLoggedInUserId()
        val orders = db.getOrdersByStatus(userId, "For Delivery", "Accepted")

        val rv = findViewById<RecyclerView>(R.id.rvNotifications)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = NotificationAdapter(orders)
    }
}
