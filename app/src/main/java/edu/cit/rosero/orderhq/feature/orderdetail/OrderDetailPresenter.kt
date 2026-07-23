package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper

class OrderDetailPresenter(
    private val database: DatabaseHelper
) : OrderDetailContract.Presenter {

    private var view: OrderDetailContract.View? = null

    private var orderId: Int = -1
    private var orderName: String = ""
    private var clientName: String = ""
    private var dateOrdered: String = ""
    private var dateDeliver: String = ""
    private var amount: Double = 0.0
    private var status: String = ""
    private var note: String = ""
    private var contactNumber: String = ""
    private var deliveryAddress: String = ""

    fun attachView(view: OrderDetailContract.View) {
        this.view = view
    }

    override fun loadOrder(
        orderId: Int, orderName: String, clientName: String,
        dateOrdered: String, dateDeliver: String,
        amount: Double, status: String, note: String, contactNumber: String, deliveryAddress: String
    ) {
        this.orderId = orderId
        this.orderName = orderName
        this.clientName = clientName
        this.dateOrdered = dateOrdered
        this.dateDeliver = dateDeliver
        this.amount = amount
        this.status = status
        this.note = note
        this.contactNumber = contactNumber
        this.deliveryAddress = deliveryAddress
        view?.displayOrder(orderName, clientName, dateOrdered, dateDeliver, amount, status, note, contactNumber, deliveryAddress)
    }

    override fun onAcceptClicked() = updateStatus("Accepted", "Order Accepted")

    override fun onDeliverClicked() = updateStatus("For Delivery", "Marked For Delivery")

    override fun onPaidClicked() = updateStatus("Paid", "Marked as Paid")

    override fun onEditClicked() {
        view?.navigateToEditOrder(
            orderId, orderName, clientName, dateOrdered, dateDeliver, amount, status, note, contactNumber, deliveryAddress
        )
    }

    private fun updateStatus(newStatus: String, message: String) {
        database.updateOrderStatus(orderId, newStatus)
        view?.showStatusUpdated(message)
        view?.close()
    }

    override fun detachView() {
        view = null
    }
}
