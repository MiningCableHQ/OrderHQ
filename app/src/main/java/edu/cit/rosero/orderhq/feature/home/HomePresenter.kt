package edu.cit.rosero.orderhq

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomePresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : HomeContract.Presenter {

    private var view: HomeContract.View? = null

    fun attachView(view: HomeContract.View) {
        this.view = view
    }

    override fun loadDashboard() {
        val userId = prefs.getLoggedInUserId()
        val orders = database.getAllOrders(userId)

        // Order counts by status
        val pending     = orders.count { it.status == "Pending" }
        val forDelivery = orders.count { it.status == "For Delivery" }
        val accepted    = orders.count { it.status == "Accepted" }
        val paid        = orders.count { it.status == "Paid" }
        view?.showOrderCounts(pending, forDelivery, accepted, paid)

        // Daily revenue using the configured date format
        val fmt = prefs.getDateFormat()
        val today = Calendar.getInstance()
        val todayStr = SimpleDateFormat(fmt, Locale.getDefault()).format(today.time)
        val dailyRevenue = orders.filter {
            it.status == "Paid" && it.dateOrdered == todayStr
        }.sumOf { it.amount }
        view?.showDailyRevenue(dailyRevenue, todayStr)

        // Weekly and monthly — all Paid orders (original logic preserved)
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
