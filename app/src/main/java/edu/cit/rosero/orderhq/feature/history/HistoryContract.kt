package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.model.Order

interface HistoryContract {

    interface View {
        fun showOrders(orders: List<Order>)
        fun openOrderDetail(order: Order)
        fun openNotifications()
    }

    interface Presenter {
        fun loadHistory()
        fun onOrderClicked(order: Order)
        fun onNotificationClicked()
        fun detachView()
    }
}