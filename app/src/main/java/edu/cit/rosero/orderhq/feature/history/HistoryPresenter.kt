package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Order

class HistoryPresenter(
    private val database: DatabaseHelper
) : HistoryContract.Presenter {

    private var view: HistoryContract.View? = null

    fun attachView(view: HistoryContract.View) {
        this.view = view
    }

    override fun loadHistory() {
        val orders = database.getOrdersByStatus("Paid")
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