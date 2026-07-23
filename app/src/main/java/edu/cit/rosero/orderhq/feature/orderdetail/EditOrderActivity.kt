package edu.cit.rosero.orderhq.feature.orderdetail

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditOrderActivity : AppCompatActivity(), EditOrderContract.View {

    companion object {
        const val RESULT_DELETED = 2
    }

    private lateinit var presenter: EditOrderPresenter

    private lateinit var etOrderName: EditText
    private lateinit var etClientName: EditText
    private lateinit var etDateOrdered: EditText
    private lateinit var etDateDeliver: EditText
    private lateinit var etAmount: EditText
    private lateinit var etNote: EditText
    private lateinit var etContactNumber: EditText
    private lateinit var etDeliveryAddress: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_order)

        etOrderName   = findViewById(R.id.etOrderName)
        etClientName  = findViewById(R.id.etClientName)
        etDateOrdered = findViewById(R.id.etDateOrdered)
        etDateDeliver = findViewById(R.id.etDateDeliver)
        etAmount      = findViewById(R.id.etAmount)
        etNote        = findViewById(R.id.etNote)
        etContactNumber = findViewById(R.id.etContactNumber)
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress)

        presenter = EditOrderPresenter(OrderHQApp.instance.database)
        presenter.attachView(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        etDateOrdered.setOnClickListener { showDatePicker(etDateOrdered) }
        etDateDeliver.setOnClickListener { showDatePicker(etDateDeliver) }

        findViewById<Button>(R.id.btnDelete).setOnClickListener { presenter.onDeleteClicked() }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            presenter.saveOrder(
                etOrderName.text.toString().trim(),
                etClientName.text.toString().trim(),
                etDateOrdered.text.toString().trim(),
                etDateDeliver.text.toString().trim(),
                etAmount.text.toString().trim(),
                etNote.text.toString().trim(),
                etContactNumber.text.toString().trim(),
                etDeliveryAddress.text.toString().trim()
            )
        }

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
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }

    // ── EditOrderContract.View ───────────────────────────────────────────────

    override fun populateForm(
        orderName: String,
        clientName: String,
        dateOrdered: String,
        dateDeliver: String,
        amount: Double,
        note: String,
        contactNumber: String,
        deliveryAddress: String
    ) {
        etOrderName.setText(orderName)
        etClientName.setText(clientName)
        etDateOrdered.setText(dateOrdered)
        etDateDeliver.setText(dateDeliver)
        etAmount.setText(if (amount == 0.0) "" else amount.toString())
        etNote.setText(note)
        etContactNumber.setText(contactNumber)
        etDeliveryAddress.setText(deliveryAddress)
    }

    override fun showValidationError(message: String) {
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

    override fun onOrderSaved() {
        showToast("Order updated!")
        val resultData = Intent().apply {
            putExtra("ORDER_ID",     intent.getIntExtra("ORDER_ID", -1))
            putExtra("ORDER_NAME",   etOrderName.text.toString().trim())
            putExtra("CLIENT_NAME",  etClientName.text.toString().trim())
            putExtra("DATE_ORDERED", etDateOrdered.text.toString().trim())
            putExtra("DATE_DELIVER", etDateDeliver.text.toString().trim())
            putExtra("AMOUNT",       etAmount.text.toString().trim().toDoubleOrNull() ?: 0.0)
            putExtra("STATUS",       intent.getStringExtra("STATUS") ?: "")
            putExtra("NOTE",         etNote.text.toString().trim())
            putExtra("CONTACT_NUMBER", etContactNumber.text.toString().trim())
            putExtra("DELIVERY_ADDRESS", etDeliveryAddress.text.toString().trim())
        }
        setResult(RESULT_OK, resultData)
        finish()
    }

    override fun onOrderDeleted() {
        showToast("Order deleted")
        setResult(RESULT_DELETED)
        finish()
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun showDatePicker(field: EditText) {
        val cal = Calendar.getInstance()
        val fmt = OrderHQApp.instance.preferencesManager.getDateFormat()
        DatePickerDialog(this, { _, y, m, d ->
            val selected = Calendar.getInstance().apply { set(y, m, d) }
            field.setText(SimpleDateFormat(fmt, Locale.getDefault()).format(selected.time))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
}
