package edu.cit.rosero.orderhq

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.util.Calendar

class CreateOrderFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_create_order, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etOrderName = view.findViewById<EditText>(R.id.etOrderName)
        val etClientName = view.findViewById<EditText>(R.id.etClientName)
        val etDateOrdered = view.findViewById<EditText>(R.id.etDateOrdered)
        val etDateDeliver = view.findViewById<EditText>(R.id.etDateDeliver)
        val etAmount = view.findViewById<EditText>(R.id.etAmount)
        val etNote = view.findViewById<EditText>(R.id.etNote)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnClear = view.findViewById<Button>(R.id.btnClear)

        etDateOrdered.setOnClickListener { showDatePicker(etDateOrdered) }
        etDateDeliver.setOnClickListener { showDatePicker(etDateDeliver) }

        btnClear.setOnClickListener {
            etOrderName.text.clear(); etClientName.text.clear()
            etDateOrdered.text.clear(); etDateDeliver.text.clear()
            etAmount.text.clear(); etNote.text.clear()
        }

        btnSave.setOnClickListener {
            val orderName = etOrderName.text.toString().trim()
            val clientName = etClientName.text.toString().trim()
            val dateOrdered = etDateOrdered.text.toString().trim()
            val dateDeliver = etDateDeliver.text.toString().trim()
            val amountStr = etAmount.text.toString().trim()
            val note = etNote.text.toString().trim()

            if (orderName.isEmpty() || clientName.isEmpty() || dateOrdered.isEmpty()
                || dateDeliver.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val db = DatabaseHelper(requireContext())
            val success = db.insertOrder(orderName, clientName, dateOrdered, dateDeliver, amount, note, "Pending")

            if (success) {
                Toast.makeText(requireContext(), "Order saved!", Toast.LENGTH_SHORT).show()
                btnClear.performClick()
            } else {
                Toast.makeText(requireContext(), "Failed to save order", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDatePicker(field: EditText) {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            field.setText("${m + 1}/$d/$y")
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
}