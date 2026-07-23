package edu.cit.rosero.orderhq.feature.orderdetail

import edu.cit.rosero.orderhq.core.data.DatabaseHelper

class EditOrderPresenter(
    private val database: DatabaseHelper
) : EditOrderContract.Presenter {

    private var view: EditOrderContract.View? = null

    private var orderId: Int = -1
    private var currentStatus: String = "Pending"

    fun attachView(view: EditOrderContract.View) {
        this.view = view
    }

    override fun loadOrder(
        orderId: Int,
        orderName: String,
        clientName: String,
        dateOrdered: String,
        dateDeliver: String,
        amount: Double,
        status: String,
        note: String,
        contactNumber: String,
        deliveryAddress: String
    ) {
        this.orderId = orderId
        this.currentStatus = status
        view?.populateForm(orderName, clientName, dateOrdered, dateDeliver, amount, note, contactNumber, deliveryAddress)
    }

    override fun saveOrder(
        orderName: String,
        clientName: String,
        dateOrdered: String,
        dateDeliver: String,
        amountStr: String,
        note: String,
        contactNumber: String,
        deliveryAddress: String
    ) {
        if (orderName.isEmpty() || clientName.isEmpty() ||
            dateOrdered.isEmpty() || dateDeliver.isEmpty() || amountStr.isEmpty()) {
            view?.showValidationError("Please fill all required fields")
            return
        }

        val amount = amountStr.toDoubleOrNull() ?: 0.0
        val success = database.updateOrder(
            orderId, orderName, clientName, dateOrdered, dateDeliver, amount, note, contactNumber, deliveryAddress
        )

        if (success) {
            view?.onOrderSaved()
        } else {
            view?.showValidationError("Failed to update order")
        }
    }

    override fun onDeleteClicked() {
        view?.showDeleteConfirmation()
    }

    override fun onDeleteConfirmed() {
        database.deleteOrder(orderId)
        view?.onOrderDeleted()
    }

    override fun detachView() {
        view = null
    }
}
