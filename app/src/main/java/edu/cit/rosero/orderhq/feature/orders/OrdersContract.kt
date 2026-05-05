package edu.cit.rosero.orderhq.feature.orders

import edu.cit.rosero.orderhq.core.model.Order

interface OrdersContract {

    interface View {
        fun showOrders(orders: List<Order>)

        fun openOrderDetail(order: Order)

        fun openNotifications()
    }

    interface Presenter {
        fun loadOrders()

        fun onOrderClicked(order: Order)

        fun onNotificationClicked()

        fun detachView()
    }
}