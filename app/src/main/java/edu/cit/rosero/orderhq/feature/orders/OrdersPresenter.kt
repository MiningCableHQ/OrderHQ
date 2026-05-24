package edu.cit.rosero.orderhq.feature.orders

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class OrdersPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : OrdersContract.Presenter {

    private var view: OrdersContract.View? = null

    fun attachView(view: OrdersContract.View) {
        this.view = view
    }

    override fun loadOrders() {
        val userId = prefs.getLoggedInUserId()
        val orders = database.getOrdersByStatus(userId, "Pending", "Accepted", "For Delivery")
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
