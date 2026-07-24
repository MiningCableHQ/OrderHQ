    package edu.cit.rosero.orderhq.feature.orderdetail

    import android.content.Intent
    import android.os.Bundle
    import android.widget.Button
    import android.widget.ImageButton
    import android.widget.TextView
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.appcompat.app.AppCompatActivity
    import edu.cit.rosero.orderhq.OrderDetailContract
    import edu.cit.rosero.orderhq.OrderDetailPresenter
    import edu.cit.rosero.orderhq.R
    import edu.cit.rosero.orderhq.app.OrderHQApp
    import edu.cit.rosero.orderhq.app.showToast

    class OrderDetailActivity : AppCompatActivity(), OrderDetailContract.View {

        private lateinit var presenter: OrderDetailPresenter

        private val editOrderLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            when (result.resultCode) {
                RESULT_OK -> {
                    // Order was updated — refresh the display with the new data
                    result.data?.let { data ->
                        presenter.loadOrder(
                            orderId     = data.getIntExtra("ORDER_ID", -1),
                            orderName   = data.getStringExtra("ORDER_NAME")   ?: "",
                            clientName  = data.getStringExtra("CLIENT_NAME")  ?: "",
                            dateOrdered = data.getStringExtra("DATE_ORDERED") ?: "",
                            dateDeliver = data.getStringExtra("DATE_DELIVER") ?: "",
                            amount      = data.getDoubleExtra("AMOUNT", 0.0),
                            status      = data.getStringExtra("STATUS")       ?: "",
                            note        = data.getStringExtra("NOTE")         ?: "",
                            contactNumber = data.getStringExtra("CONTACT_NUMBER") ?: "",
                            deliveryAddress = data.getStringExtra("DELIVERY_ADDRESS") ?: ""
                        )
                    }
                }
                EditOrderActivity.RESULT_DELETED -> {
                    // Order was deleted — close this screen too
                    finish()
                }
            }
        }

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
                note        = intent.getStringExtra("NOTE")         ?: "",
                contactNumber = intent.getStringExtra("CONTACT_NUMBER") ?: "",
                deliveryAddress = intent.getStringExtra("DELIVERY_ADDRESS") ?: ""
            )

            findViewById<Button>(R.id.btnAccept).setOnClickListener  { presenter.onAcceptClicked()  }
            findViewById<Button>(R.id.btnDeliver).setOnClickListener { presenter.onDeliverClicked() }
            findViewById<Button>(R.id.btnPaid).setOnClickListener    { presenter.onPaidClicked()    }
            findViewById<ImageButton>(R.id.btnEdit).setOnClickListener { presenter.onEditClicked() }
        }

        override fun onDestroy() {
            super.onDestroy()
            presenter.detachView()
        }

        // ── OrderDetailContract.View ─────────────────────────────────────────────

        override fun displayOrder(
            orderName: String, clientName: String, dateOrdered: String,
            dateDeliver: String, amount: Double, status: String, note: String, contactNumber: String, deliveryAddress: String
        ) {
            val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()

            findViewById<TextView>(R.id.tvDetailClient).text      = "Client: $clientName"
            findViewById<TextView>(R.id.tvDetailContactNumber).text = "Contact No: $contactNumber"
            findViewById<TextView>(R.id.tvDetailDeliveryAddress).text = "Delivery Address: $deliveryAddress"
            findViewById<TextView>(R.id.tvDetailOrderName).text   = "Order: $orderName"
            findViewById<TextView>(R.id.tvDetailAmount).text      = "Amount: $currency${String.format("%.2f", amount)}"
            findViewById<TextView>(R.id.tvDetailDateOrdered).text = "Date Ordered: $dateOrdered"
            findViewById<TextView>(R.id.tvDetailDateDeliver).text = "Date To Deliver: $dateDeliver"
            findViewById<TextView>(R.id.tvDetailStatus).text      = "Status: $status"
            findViewById<TextView>(R.id.tvDetailNote).text        = if (note.isEmpty()) "Note: —" else "Note: $note"
        }

        override fun showStatusUpdated(message: String) {
            showToast(message)
        }

        override fun navigateToEditOrder(
            orderId: Int, orderName: String, clientName: String,
            dateOrdered: String, dateDeliver: String,
            amount: Double, status: String, note: String,
            contactNumber: String, deliveryAddress: String
        ) {
            val intent = Intent(this, EditOrderActivity::class.java).apply {
                putExtra("ORDER_ID",     orderId)
                putExtra("ORDER_NAME",   orderName)
                putExtra("CLIENT_NAME",  clientName)
                putExtra("DATE_ORDERED", dateOrdered)
                putExtra("DATE_DELIVER", dateDeliver)
                putExtra("AMOUNT",       amount)
                putExtra("STATUS",       status)
                putExtra("NOTE",         note)
                putExtra("CONTACT_NUMBER", contactNumber)
                putExtra("DELIVERY_ADDRESS", deliveryAddress)
            }
            editOrderLauncher.launch(intent)
        }

        override fun close() {
            finish()
        }
    }
