package edu.cit.rosero.orderhq.feature.orders

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Order

class OrdersPresenter(
    private val database: DatabaseHelper
) : OrdersContract.Presenter {

    private var view: OrdersContract.View? = null

    fun attachView(view: OrdersContract.View) {
        this.view = view
    }

    override fun loadOrders() {
        val orders = database.getOrdersByStatus("Pending", "Accepted", "For Delivery")
        view?.showOrders(orders)
    }

    override fun onOrderClicked(order: Order) {
        view?.openOrderDetail(order)
    }

    override fun onNotificationClicked() {
        view?.openNotifications()
    }

    override fun detachView() {
        view = null
    }
}