package edu.cit.rosero.orderhq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.feature.notification.NotificationActivity

class HomeFragment : Fragment(), HomeContract.View {

    private lateinit var presenter: HomePresenter

    private lateinit var tvPending: TextView
    private lateinit var tvDelivery: TextView
    private lateinit var tvAccepted: TextView
    private lateinit var tvPaid: TextView
    private lateinit var tvDailyRevenue: TextView
    private lateinit var tvDailyDate: TextView
    private lateinit var tvWeeklyRevenue: TextView
    private lateinit var tvMonthlyRevenue: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvPending        = view.findViewById(R.id.tvPending)
        tvDelivery       = view.findViewById(R.id.tvDelivery)
        tvAccepted       = view.findViewById(R.id.tvAccepted)
        tvPaid           = view.findViewById(R.id.tvPaid)
        tvDailyRevenue   = view.findViewById(R.id.tvDailyRevenue)
        tvDailyDate      = view.findViewById(R.id.tvDailyDate)
        tvWeeklyRevenue  = view.findViewById(R.id.tvWeeklyRevenue)
        tvMonthlyRevenue = view.findViewById(R.id.tvMonthlyRevenue)

        presenter = HomePresenter(OrderHQApp.instance.database, OrderHQApp.instance.preferencesManager)
        presenter.attachView(this)

        view.findViewById<ImageButton>(R.id.btnNotification).setOnClickListener {
            presenter.onNotificationClicked()
        }

        presenter.loadDashboard()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadDashboard()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── HomeContract.View ────────────────────────────────────────────────────

    override fun showOrderCounts(pending: Int, forDelivery: Int, accepted: Int, paid: Int) {
        tvPending.text  = pending.toString()
        tvDelivery.text = forDelivery.toString()
        tvAccepted.text = accepted.toString()
        tvPaid.text     = paid.toString()
    }

    override fun showDailyRevenue(amount: Double, dateLabel: String) {
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()
        tvDailyRevenue.text = "$currency${String.format("%.2f", amount)}"
        tvDailyDate.text    = "Date: $dateLabel"
    }

    override fun showWeeklyRevenue(amount: Double) {
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()
        tvWeeklyRevenue.text = "$currency${String.format("%.2f", amount)}"
    }

    override fun showMonthlyRevenue(amount: Double) {
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()
        tvMonthlyRevenue.text = "$currency${String.format("%.2f", amount)}"
    }

    override fun openNotifications() {
        navigateTo<NotificationActivity>()
    }
}
