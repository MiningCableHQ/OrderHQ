package edu.cit.rosero.orderhq.feature.notification

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.feature.orderdetail.OrderDetailActivity

class NotificationActivity : AppCompatActivity(), NotificationContract.View {

    private lateinit var presenter: NotificationPresenter
    private lateinit var rv: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var swipeRefresh: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        rv           = findViewById(R.id.rvNotifications)
        tvEmpty      = findViewById(R.id.tvEmptyNotifications)
        swipeRefresh = findViewById(R.id.swipeRefresh)

        rv.layoutManager = LinearLayoutManager(this)

        swipeRefresh.setColorSchemeColors(Color.parseColor("#3EE594"))
        swipeRefresh.setOnRefreshListener { presenter.loadFeed() }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        presenter = NotificationPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)
        // Initial load is handled by onResume
    }

    override fun onResume() {
        super.onResume()
        swipeRefresh.isRefreshing = true
        presenter.loadFeed()
    }

    override fun onDestroy() {
        presenter.detachView()
        super.onDestroy()
    }

    // ── NotificationContract.View ────────────────────────────────────────────

    override fun showOrders(orders: List<Order>) {
        tvEmpty.visibility = View.GONE
        rv.adapter = NotificationAdapter(orders) { presenter.onOrderClicked(it) }
    }

    override fun showEmpty() {
        tvEmpty.visibility = View.VISIBLE
        rv.adapter = NotificationAdapter(emptyList()) {}
    }

    override fun setRefreshing(isRefreshing: Boolean) {
        swipeRefresh.isRefreshing = isRefreshing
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
}
