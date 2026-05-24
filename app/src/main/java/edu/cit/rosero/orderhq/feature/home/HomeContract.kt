package edu.cit.rosero.orderhq

interface HomeContract {

    interface View {
        fun showOrderCounts(pending: Int, forDelivery: Int, accepted: Int, paid: Int)
        fun showDailyRevenue(amount: Double, dateLabel: String)
        fun showWeeklyRevenue(amount: Double)
        fun showMonthlyRevenue(amount: Double)
        fun openNotifications()
    }

    interface Presenter {
        fun loadDashboard()
        fun onNotificationClicked()
        fun detachView()
    }
}