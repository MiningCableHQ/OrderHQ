package edu.cit.rosero.orderhq

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateOrderFragment : Fragment(), CreateOrderContract.View {

    private lateinit var presenter: CreateOrderPresenter

    private lateinit var etOrderName: EditText
    private lateinit var etClientName: EditText
    private lateinit var etDateOrdered: EditText
    private lateinit var etDateDeliver: EditText
    private lateinit var etAmount: EditText
    private lateinit var etContactNumber: EditText
    private lateinit var etDeliveryAddress: EditText
    private lateinit var etNote: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_create_order, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etOrderName   = view.findViewById(R.id.etOrderName)
        etClientName  = view.findViewById(R.id.etClientName)
        etDateOrdered = view.findViewById(R.id.etDateOrdered)
        etDateDeliver = view.findViewById(R.id.etDateDeliver)
        etAmount      = view.findViewById(R.id.etAmount)
        etContactNumber = view.findViewById(R.id.etContactNumber)
        etDeliveryAddress = view.findViewById(R.id.etDeliveryAddress)
        etNote        = view.findViewById(R.id.etNote)

        presenter = CreateOrderPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)

        etDateOrdered.setOnClickListener { showDatePicker(etDateOrdered) }
        etDateDeliver.setOnClickListener { showDatePicker(etDateDeliver) }

        view.findViewById<Button>(R.id.btnClear).setOnClickListener { clearForm() }

        view.findViewById<Button>(R.id.btnSave).setOnClickListener {
            presenter.saveOrder(
                etClientName.text.toString().trim(),
                etContactNumber.text.toString().trim(),
                etDeliveryAddress.text.toString().trim(),
                etOrderName.text.toString().trim(),
                etAmount.text.toString().trim(),
                etDateOrdered.text.toString().trim(),
                etDateDeliver.text.toString().trim(),
                etNote.text.toString().trim()
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── CreateOrderContract.View ─────────────────────────────────────────────

    override fun showValidationError(message: String) { showToast(message) }
    override fun showSaveSuccess()  { showToast("Order saved!") }
    override fun showSaveFailure()  { showToast("Failed to save order") }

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
        DatePickerDialog(requireContext(), { _, y, m, d ->
            val selected = Calendar.getInstance().apply { set(y, m, d) }
            field.setText(SimpleDateFormat(fmt, Locale.getDefault()).format(selected.time))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
}
