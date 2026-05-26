package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper

class OrderDetailPresenter(
    private val database: DatabaseHelper
) : OrderDetailContract.Presenter {

    private var view: OrderDetailContract.View? = null
    private var orderId: Int = -1

    fun attachView(view: OrderDetailContract.View) {
        this.view = view
    }

    override fun loadOrder(
        orderId: Int, orderName: String, clientName: String,
        dateOrdered: String, dateDeliver: String,
        amount: Double, status: String, note: String
    ) {
        this.orderId = orderId
        view?.displayOrder(orderName, clientName, dateOrdered, dateDeliver, amount, status, note)
    }

    override fun onAcceptClicked() = updateStatus("Accepted", "Order Accepted")

    override fun onDeliverClicked() = updateStatus("For Delivery", "Marked For Delivery")

    override fun onPaidClicked() = updateStatus("Paid", "Marked as Paid")

    override fun onDeleteClicked() {
        view?.showDeleteConfirmation()
    }

    override fun onDeleteConfirmed() {
        database.deleteOrder(orderId)
        view?.showStatusUpdated("Order deleted")
        view?.close()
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