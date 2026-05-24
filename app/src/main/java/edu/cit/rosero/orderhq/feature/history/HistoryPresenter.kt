package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class HistoryPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : HistoryContract.Presenter {

    private var view: HistoryContract.View? = null

    fun attachView(view: HistoryContract.View) {
        this.view = view
    }

    override fun loadHistory() {
        val userId = prefs.getLoggedInUserId()
        val orders = database.getOrdersByStatus(userId, "Paid")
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
