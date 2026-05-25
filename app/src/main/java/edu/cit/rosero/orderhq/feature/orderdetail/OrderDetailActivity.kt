package edu.cit.rosero.orderhq.feature.orderdetail

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import edu.cit.rosero.orderhq.OrderDetailContract
import edu.cit.rosero.orderhq.OrderDetailPresenter
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast

class OrderDetailActivity : AppCompatActivity(), OrderDetailContract.View {

    private lateinit var presenter: OrderDetailPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_detail)

        presenter = OrderDetailPresenter(OrderHQApp.instance.database)
        presenter.attachView(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        presenter.loadOrder(
            orderId     = intent.getIntExtra("ORDER_ID", -1),
            orderName   = intent.getStringExtra("ORDER_NAME")   ?: "",
            clientName  = intent.getStringExtra("CLIENT_NAME")  ?: "",
            dateOrdered = intent.getStringExtra("DATE_ORDERED") ?: "",
            dateDeliver = intent.getStringExtra("DATE_DELIVER") ?: "",
            amount      = intent.getDoubleExtra("AMOUNT", 0.0),
            status      = intent.getStringExtra("STATUS")       ?: "",
            note        = intent.getStringExtra("NOTE")         ?: ""
        )

        findViewById<Button>(R.id.btnAccept).setOnClickListener  { presenter.onAcceptClicked()  }
        findViewById<Button>(R.id.btnDeliver).setOnClickListener { presenter.onDeliverClicked() }
        findViewById<Button>(R.id.btnPaid).setOnClickListener    { presenter.onPaidClicked()    }
        findViewById<ImageButton>(R.id.btnDelete).setOnClickListener { presenter.onDeleteClicked() }
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }

    // ── OrderDetailContract.View ─────────────────────────────────────────────

    override fun displayOrder(
        orderName: String, clientName: String, dateOrdered: String,
        dateDeliver: String, amount: Double, status: String, note: String
    ) {
        findViewById<TextView>(R.id.tvDetailOrderName).text   = "Order: $orderName"
        findViewById<TextView>(R.id.tvDetailClient).text      = "Client: $clientName"
        findViewById<TextView>(R.id.tvDetailDateOrdered).text = "Date Ordered: $dateOrdered"
        findViewById<TextView>(R.id.tvDetailDateDeliver).text = "Date To Deliver: $dateDeliver"
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()
        findViewById<TextView>(R.id.tvDetailAmount).text      = "Amount: $currency${String.format("%.2f", amount)}"
        findViewById<TextView>(R.id.tvDetailStatus).text      = "Status: $status"
        findViewById<TextView>(R.id.tvDetailNote).text        = if (note.isEmpty()) "Note: —" else "Note: $note"
    }

    override fun showStatusUpdated(message: String) {
        showToast(message)
    }

    override fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Order")
            .setMessage("Are you sure you want to delete this order? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> presenter.onDeleteConfirmed() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun close() {
        finish()
    }
}