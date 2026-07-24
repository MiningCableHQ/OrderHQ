package edu.cit.rosero.orderhq.feature.history

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import edu.cit.rosero.orderhq.HistoryContract
import edu.cit.rosero.orderhq.HistoryPresenter
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.feature.notification.NotificationActivity
import edu.cit.rosero.orderhq.feature.orderdetail.OrderDetailActivity
import edu.cit.rosero.orderhq.feature.orders.OrderAdapter
import edu.cit.rosero.orderhq.feature.orders.SortDirection
import edu.cit.rosero.orderhq.feature.orders.SortField
import edu.cit.rosero.orderhq.feature.orders.SortFilterState
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryActivity : AppCompatActivity(), HistoryContract.View {

    private lateinit var presenter: HistoryPresenter

    // ── Sort state ───────────────────────────────────────────────────────────
    private var state = SortFilterState(activeStatuses = setOf("Paid"))
    private var fullOrderList: List<Order> = emptyList()

    private lateinit var btnSort: Button
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var rvHistory: RecyclerView
    private lateinit var tvEmptyHistory: TextView

    // ── Activity lifecycle ───────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        presenter = HistoryPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)

        // Initialize views
        rvHistory = findViewById(R.id.rvHistory)
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory)

        // Setup back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnSort = findViewById(R.id.btnSort)
        btnSort.setOnClickListener { showSortDialog() }

        swipeRefresh = findViewById(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeColors(android.graphics.Color.parseColor("#3EE594"))

        // Delegate the "can scroll up?" check to the actual RecyclerView
        swipeRefresh.setOnChildScrollUpCallback { _, _ ->
            rvHistory.canScrollVertically(-1)
        }
        swipeRefresh.setOnRefreshListener {
            presenter.loadHistory()
        }

        presenter.loadHistory()
    }

    override fun onResume() {
        super.onResume()
        // Show the spinner as visual feedback for the automatic reload
        swipeRefresh.isRefreshing = true
        presenter.loadHistory()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }

    // ── HistoryContract.View ─────────────────────────────────────────────────

    override fun showOrders(orders: List<Order>) {
        fullOrderList = orders
        applyAndDisplay()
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
            putExtra("CONTACT_NUMBER", order.contactNumber)
            putExtra("DELIVERY_ADDRESS", order.deliveryAddress)
        }
    }

    override fun openNotifications() {
        navigateTo<NotificationActivity>()
    }

    // ── Sort / Filter logic ──────────────────────────────────────────────────

    private fun applyAndDisplay() {
        // 1. Filter by selected statuses
        val filtered = fullOrderList.filter { it.status in state.activeStatuses }

        // 2. Sort
        val dateFormat = OrderHQApp.instance.preferencesManager.getDateFormat()
        val sdf = SimpleDateFormat(dateFormat, Locale.getDefault())

        val sorted = when (state.sortField) {
            SortField.NONE            -> filtered
            SortField.DATE_ORDERED    -> filtered.sortedWith(compareBy { parseDate(it.dateOrdered, sdf) })
            SortField.DATE_TO_DELIVER -> filtered.sortedWith(compareBy { parseDate(it.dateToDeliver, sdf) })
            SortField.AMOUNT          -> filtered.sortedBy { it.amount }
        }.let { list ->
            if (state.sortField != SortField.NONE && state.sortDirection == SortDirection.DESC)
                list.reversed() else list
        }

        // 3. Render
        rvHistory.layoutManager = LinearLayoutManager(this)
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()

        if (sorted.isEmpty()) {
            rvHistory.adapter = OrderAdapter(emptyList(), currency) {}
            tvEmptyHistory.visibility = TextView.VISIBLE
        } else {
            tvEmptyHistory.visibility = TextView.GONE
            rvHistory.adapter = OrderAdapter(sorted, currency) { order ->
                presenter.onOrderClicked(order)
            }
        }

        // Dismiss the pull-to-refresh / auto-update spinner once the list is rendered.
        if (::swipeRefresh.isInitialized) swipeRefresh.isRefreshing = false
    }

    private fun parseDate(dateStr: String, sdf: SimpleDateFormat): Long {
        return try {
            sdf.parse(dateStr)?.time ?: Long.MAX_VALUE
        } catch (e: ParseException) {
            Long.MAX_VALUE
        }
    }

    // ── Dialogs ──────────────────────────────────────────────────────────────

    private fun showSortDialog() {
        val themedContext = android.view.ContextThemeWrapper(this, R.style.Theme_OrderHQ_Dialog)
        val dialogView = android.view.LayoutInflater.from(themedContext).inflate(R.layout.dialog_sort, null)
        val rgField = dialogView.findViewById<RadioGroup>(R.id.rgSortField)
        val toggleDir = dialogView.findViewById<MaterialButtonToggleGroup>(R.id.toggleDirection)
        val dirSection = dialogView.findViewById<View>(R.id.directionSection)

        // Restore current state into dialog
        rgField.check(
            when (state.sortField) {
                SortField.DATE_ORDERED    -> R.id.rbDateOrdered
                SortField.DATE_TO_DELIVER -> R.id.rbDateDeliver
                SortField.AMOUNT          -> R.id.rbAmount
                SortField.NONE            -> R.id.rbNone
            }
        )
        toggleDir.check(
            if (state.sortDirection == SortDirection.ASC) R.id.btnAsc else R.id.btnDesc
        )
        dirSection.visibility =
            if (state.sortField == SortField.NONE) View.GONE else View.VISIBLE

        rgField.setOnCheckedChangeListener { _, checkedId ->
            dirSection.visibility = if (checkedId == R.id.rbNone) View.GONE else View.VISIBLE
        }

        MaterialAlertDialogBuilder(this, R.style.Theme_OrderHQ_Dialog)
            .setTitle("Sort History")
            .setView(dialogView)
            .setPositiveButton("Apply") { _, _ ->
                val newField = when (rgField.checkedRadioButtonId) {
                    R.id.rbDateOrdered    -> SortField.DATE_ORDERED
                    R.id.rbDateDeliver    -> SortField.DATE_TO_DELIVER
                    R.id.rbAmount         -> SortField.AMOUNT
                    else                  -> SortField.NONE
                }
                val newDirection =
                    if (toggleDir.checkedButtonId == R.id.btnDesc) SortDirection.DESC
                    else SortDirection.ASC
                state = state.copy(sortField = newField, sortDirection = newDirection)
                applyAndDisplay()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}