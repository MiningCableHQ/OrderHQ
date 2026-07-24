package edu.cit.rosero.orderhq.feature.createorder

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateOrderActivity : AppCompatActivity(), CreateOrderContract.View {

    private lateinit var presenter: CreateOrderPresenter

    private lateinit var etOrderName: EditText
    private lateinit var etClientName: EditText
    private lateinit var etDateOrdered: EditText
    private lateinit var etDateDeliver: EditText
    private lateinit var etAmount: EditText
    private lateinit var etContactNumber: EditText
    private lateinit var etDeliveryAddress: EditText
    private lateinit var etNote: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_order)

        etOrderName   = findViewById(R.id.etOrderName)
        etClientName  = findViewById(R.id.etClientName)
        etDateOrdered = findViewById(R.id.etDateOrdered)
        etDateDeliver = findViewById(R.id.etDateDeliver)
        etAmount      = findViewById(R.id.etAmount)
        etContactNumber = findViewById(R.id.etContactNumber)
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress)
        etNote        = findViewById(R.id.etNote)

        presenter = CreateOrderPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager,
        )
        presenter.attachView(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        etDateOrdered.setOnClickListener { showDatePicker(etDateOrdered) }
        etDateDeliver.setOnClickListener { showDatePicker(etDateDeliver) }

        findViewById<Button>(R.id.btnClear).setOnClickListener { clearForm() }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            presenter.saveOrder(
                etClientName.text.toString().trim(),
                etContactNumber.text.toString().trim(),
                etDeliveryAddress.text.toString().trim(),
                etOrderName.text.toString().trim(),
                etAmount.text.toString().trim(),
                etDateOrdered.text.toString().trim(),
                etDateDeliver.text.toString().trim(),
                etNote.text.toString().trim(),
            )
        }

        // Pre-fill from Intent if coming from Catalog
        val preName = intent.getStringExtra("PRODUCT_NAME")
        val preAmount = intent.getDoubleExtra("PRODUCT_AMOUNT", -1.0)
        
        preName?.let { etOrderName.setText(it) }
        if (preAmount >= 0) etAmount.setText(preAmount.toString())
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }

    // ── CreateOrderContract.View ─────────────────────────────────────────────

    override fun showValidationError(message: String) { showToast(message) }
    override fun showSaveSuccess() { 
        showToast("Order saved!")
        setResult(RESULT_OK)
        finish()
    }
    override fun showSaveFailure() { showToast("Failed to save order") }

    override fun clearForm() {
        etOrderName.text.clear()
        etClientName.text.clear()
        etDateOrdered.text.clear()
        etDateDeliver.text.clear()
        etAmount.text.clear()
        etNote.text.clear()
        etContactNumber.text.clear()
        etDeliveryAddress.text.clear()
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun showDatePicker(field: EditText) {
        val cal = Calendar.getInstance()
        val fmt = OrderHQApp.instance.preferencesManager.getDateFormat()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                val selected = Calendar.getInstance().apply { set(y, m, d) }
                field.setText(SimpleDateFormat(fmt, Locale.getDefault()).format(selected.time))
            },
            cal[Calendar.YEAR],
            cal[Calendar.MONTH],
            cal[Calendar.DAY_OF_MONTH]
        ).show()
    }
}
