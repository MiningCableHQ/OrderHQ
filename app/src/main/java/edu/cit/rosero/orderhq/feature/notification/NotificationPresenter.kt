package edu.cit.rosero.orderhq.feature.notification

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NotificationPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : NotificationContract.Presenter {

    private var view: NotificationContract.View? = null

    fun attachView(view: NotificationContract.View) {
        this.view = view
    }

    override fun loadFeed() {
        if (!prefs.isNotificationsEnabled()) {
            view?.showEmpty()
            view?.setRefreshing(false)
            return
        }

        val fmt = prefs.getDateFormat()
        val sdf = SimpleDateFormat(fmt, Locale.getDefault())

        // Today at midnight
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
        }
        // 3 days from today at midnight (inclusive upper bound)
        val limitCal = (todayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 3)
        }
        val todayMs = todayCal.timeInMillis
        val limitMs = limitCal.timeInMillis

        val orders = database.getAllOrders(prefs.getLoggedInUserId()).filter { order ->
            if (order.status == "Paid") return@filter false
            val deliverMs = try {
                val parsed = sdf.parse(order.dateToDeliver) ?: return@filter false
                Calendar.getInstance().apply {
                    time = parsed
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            } catch (e: Exception) {
                return@filter false
            }
            deliverMs in todayMs..limitMs
        }

        if (orders.isEmpty()) view?.showEmpty() else view?.showOrders(orders)
        view?.setRefreshing(false)
    }

    override fun onOrderClicked(order: Order) {
        view?.openOrderDetail(order)
    }

    override fun detachView() {
        view = null
    }
}
