package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper

class CreateOrderPresenter(
    private val database: DatabaseHelper
) : CreateOrderContract.Presenter {

    private var view: CreateOrderContract.View? = null

    fun attachView(view: CreateOrderContract.View) {
        this.view = view
    }

    override fun saveOrder(
        orderName: String,
        clientName: String,
        dateOrdered: String,
        dateDeliver: String,
        amountStr: String,
        note: String
    ) {
        // Validation — Presenter owns this logic, not the Fragment
        if (orderName.isEmpty() || clientName.isEmpty() ||
            dateOrdered.isEmpty() || dateDeliver.isEmpty() || amountStr.isEmpty()) {
            view?.showValidationError("Please fill all required fields")
            return
        }

        val amount = amountStr.toDoubleOrNull() ?: 0.0
        val success = database.insertOrder(
            orderName, clientName, dateOrdered, dateDeliver, amount, note, "Pending"
        )

        if (success) {
            view?.showSaveSuccess()
            view?.clearForm()
        } else {
            view?.showSaveFailure()
        }
    }

    override fun detachView() {
        view = null
    }
}