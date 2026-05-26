package edu.cit.rosero.orderhq.feature.notification

import edu.cit.rosero.orderhq.core.model.Order

interface NotificationContract {

    interface View {
        fun showOrders(orders: List<Order>)
        fun showEmpty()
        fun openOrderDetail(order: Order)
        fun setRefreshing(isRefreshing: Boolean)
    }

    interface Presenter {
        fun loadFeed()
        fun onOrderClicked(order: Order)
        fun detachView()
    }
}
