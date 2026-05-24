package edu.cit.rosero.orderhq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.feature.notification.NotificationActivity
import edu.cit.rosero.orderhq.feature.orderdetail.OrderDetailActivity
import edu.cit.rosero.orderhq.feature.orders.OrderAdapter

class HistoryFragment : Fragment(), HistoryContract.View {

    private lateinit var presenter: HistoryPresenter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_history, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presenter = HistoryPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)

        view.findViewById<ImageButton>(R.id.btnNotification).setOnClickListener {
            presenter.onNotificationClicked()
        }

        presenter.loadHistory()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadHistory()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── HistoryContract.View ─────────────────────────────────────────────────

    override fun showOrders(orders: List<Order>) {
        val rv = requireView().findViewById<RecyclerView>(R.id.rvHistory)
        rv.layoutManager = LinearLayoutManager(requireContext())
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()
        rv.adapter = OrderAdapter(orders, currency) { order ->
            presenter.onOrderClicked(order)
        }
    }

    override fun openOrderDetail(order: Order) {
        navigateTo<OrderDetailActivity> {
            putExtra("ORDER_ID",     order.id)
            putExtra("ORDER_NAME",   order.orderName)
            putExtra("CLIENT_NAME",  order.clientName)
            putExtra("DATE_ORDERED", order.dateOrdered)
            putExtra("DATE_DELIVER", order.dateToDeliver)
            putExtra("AMOUNT",       order.amount)
            putExtra("STATUS",       order.status)
            putExtra("NOTE",         order.note)
        }
    }

    override fun openNotifications() {
        navigateTo<NotificationActivity>()
    }
}
