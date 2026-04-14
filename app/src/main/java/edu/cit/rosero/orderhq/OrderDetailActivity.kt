package edu.cit.rosero.orderhq

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OrderDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_detail)

        val orderId = intent.getIntExtra("ORDER_ID", -1)
        val orderName = intent.getStringExtra("ORDER_NAME") ?: ""
        val clientName = intent.getStringExtra("CLIENT_NAME") ?: ""
        val dateOrdered = intent.getStringExtra("DATE_ORDERED") ?: ""
        val dateDeliver = intent.getStringExtra("DATE_DELIVER") ?: ""
        val amount = intent.getDoubleExtra("AMOUNT", 0.0)
        val status = intent.getStringExtra("STATUS") ?: ""
        val note = intent.getStringExtra("NOTE") ?: ""

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvDetailOrderName).text = "Order: $orderName"
        findViewById<TextView>(R.id.tvDetailClient).text = "Client: $clientName"
        findViewById<TextView>(R.id.tvDetailDateOrdered).text = "Date Ordered: $dateOrdered"
        findViewById<TextView>(R.id.tvDetailDateDeliver).text = "Date To Deliver: $dateDeliver"
        findViewById<TextView>(R.id.tvDetailAmount).text = "Amount: ₱${String.format("%.2f", amount)}"
        findViewById<TextView>(R.id.tvDetailStatus).text = "Status: $status"
        findViewById<TextView>(R.id.tvDetailNote).text = if (note.isEmpty()) "Note: —" else "Note: $note"

        val db = DatabaseHelper(this)
        val btnAccept = findViewById<Button>(R.id.btnAccept)
        val btnDeliver = findViewById<Button>(R.id.btnDeliver)
        val btnPaid = findViewById<Button>(R.id.btnPaid)

        btnAccept.setOnClickListener {
            db.updateOrderStatus(orderId, "Accepted")
            Toast.makeText(this, "Order Accepted", Toast.LENGTH_SHORT).show()
            finish()
        }
        btnDeliver.setOnClickListener {
            db.updateOrderStatus(orderId, "For Delivery")
            Toast.makeText(this, "Marked For Delivery", Toast.LENGTH_SHORT).show()
            finish()
        }
        btnPaid.setOnClickListener {
            db.updateOrderStatus(orderId, "Paid")
            Toast.makeText(this, "Marked as Paid", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}