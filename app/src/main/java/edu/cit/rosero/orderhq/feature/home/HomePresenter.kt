package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomePresenter(
    private val database: DatabaseHelper
) : HomeContract.Presenter {

    private var view: HomeContract.View? = null

    fun attachView(view: HomeContract.View) {
        this.view = view
    }

    override fun loadDashboard() {
        val orders = database.getAllOrders()

        // Order counts by status
        val pending     = orders.count { it.status == "Pending" }
        val forDelivery = orders.count { it.status == "For Delivery" }
        val accepted    = orders.count { it.status == "Accepted" }
        val paid        = orders.count { it.status == "Paid" }
        view?.showOrderCounts(pending, forDelivery, accepted, paid)

        // Daily revenue — only Paid orders matching today's date
        val sdf = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
        val today = Calendar.getInstance()
        val todayStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(today.time)
        val dailyRevenue = orders.filter {
            it.status == "Paid" && it.dateOrdered == sdf.format(today.time)
        }.sumOf { it.amount }
        view?.showDailyRevenue(dailyRevenue, todayStr)

        // Weekly and monthly — currently all Paid orders (matches original logic)
        val totalPaidRevenue = orders.filter { it.status == "Paid" }.sumOf { it.amount }
        view?.showWeeklyRevenue(totalPaidRevenue)
        view?.showMonthlyRevenue(totalPaidRevenue)
    }

    override fun onNotificationClicked() {
        view?.openNotifications()
    }

    override fun detachView() {
        view = null
    }
}