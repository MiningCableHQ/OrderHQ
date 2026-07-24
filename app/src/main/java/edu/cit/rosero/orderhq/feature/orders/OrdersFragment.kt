package edu.cit.rosero.orderhq.feature.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.navigateTo
import edu.cit.rosero.orderhq.core.model.Order
import edu.cit.rosero.orderhq.feature.history.HistoryActivity
import edu.cit.rosero.orderhq.feature.history.HistoryFragment
import edu.cit.rosero.orderhq.feature.notification.NotificationActivity
import edu.cit.rosero.orderhq.feature.orderdetail.OrderDetailActivity
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class OrdersFragment : Fragment(), OrdersContract.View {

    private lateinit var presenter: OrdersPresenter

    // ── Sort / Filter state ──────────────────────────────────────────────────
    private val allStatuses = listOf("Pending", "Accepted", "For Delivery")
    private var state = SortFilterState(
        activeStatuses = setOf("Pending", "Accepted", "For Delivery")
    )
    private var fullOrderList: List<Order> = emptyList()

    private lateinit var btnFilter: Button
    private lateinit var btnSort: Button
    private lateinit var swipeRefresh: SwipeRefreshLayout

    // ── Fragment lifecycle ───────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_orders, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presenter = OrdersPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)

        view.findViewById<ImageButton>(R.id.btnHistory).setOnClickListener {
            presenter.onNotificationClicked()
        }

        btnFilter = view.findViewById(R.id.btnFilter)
        btnSort   = view.findViewById(R.id.btnSort)
        btnFilter.setOnClickListener { showFilterDialog() }
        btnSort.setOnClickListener   { showSortDialog() }

        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeColors(android.graphics.Color.parseColor("#3EE594"))
        // SwipeRefreshLayout's direct child is a FrameLayout, which doesn't scroll.
        // Delegate the "can scroll up?" check to the actual RecyclerView so the pull
        // gesture only activates when the list is scrolled to the very top.
        swipeRefresh.setOnChildScrollUpCallback { _, _ ->
            view.findViewById<RecyclerView>(R.id.rvOrders).canScrollVertically(-1)
        }
        swipeRefresh.setOnRefreshListener {
            presenter.loadOrders()
        }

        presenter.loadOrders()
    }

    override fun onResume() {
        super.onResume()
        // Show the spinner as visual feedback for the automatic reload that fires
        // whenever the user returns from OrderDetailActivity or switches back to this tab.
        swipeRefresh.isRefreshing = true
        presenter.loadOrders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── OrdersContract.View ──────────────────────────────────────────────────

    override fun showOrders(orders: List<Order>) {
        fullOrderList = orders
        applyAndDisplay()
    }

    override fun openOrderDetail(order: Order) {
        navigateTo<OrderDetailActivity> {
            putExtra("ORDER_ID",      order.id)
            putExtra("ORDER_NAME",    order.orderName)
            putExtra("CLIENT_NAME",   order.clientName)
            putExtra("DATE_ORDERED",  order.dateOrdered)
            putExtra("DATE_DELIVER",  order.dateToDeliver)
            putExtra("AMOUNT",        order.amount)
            putExtra("STATUS",        order.status)
            putExtra("NOTE",          order.note)
            putExtra("CONTACT_NUMBER", order.contactNumber)
            putExtra("DELIVERY_ADDRESS", order.deliveryAddress)
        }
    }

    override fun openNotifications() {
        navigateTo<HistoryActivity>()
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
        val rv    = requireView().findViewById<RecyclerView>(R.id.rvOrders)
        val empty = requireView().findViewById<TextView>(R.id.tvEmptyOrders)
        rv.layoutManager = LinearLayoutManager(requireContext())
        val currency = OrderHQApp.instance.preferencesManager.getCurrencySymbol()

        if (sorted.isEmpty()) {
            rv.adapter = OrderAdapter(emptyList(), currency) {}
            empty.visibility = View.VISIBLE
        } else {
            empty.visibility = View.GONE
            rv.adapter = OrderAdapter(sorted, currency) { order ->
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

    private fun showFilterDialog() {
        val options      = allStatuses.toTypedArray()
        val checkedItems = BooleanArray(options.size) { options[it] in state.activeStatuses }

        MaterialAlertDialogBuilder(requireContext(), R.style.Theme_OrderHQ_Dialog)
            .setTitle("Filter by Status")
            .setMultiChoiceItems(options, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Apply") { _, _ ->
                if (!isAdded) return@setPositiveButton
                val selected = mutableSetOf<String>()
                checkedItems.forEachIndexed { i, checked ->
                    if (checked) selected.add(options[i])
                }
                // Guard: prevent permanently empty list
                state = state.copy(activeStatuses = if (selected.isEmpty()) allStatuses.toSet() else selected)
                applyAndDisplay()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSortDialog() {
        val themedContext = android.view.ContextThemeWrapper(requireContext(), R.style.Theme_OrderHQ_Dialog)
        val dialogView  = android.view.LayoutInflater.from(themedContext).inflate(R.layout.dialog_sort, null)
        val rgField     = dialogView.findViewById<RadioGroup>(R.id.rgSortField)
        val toggleDir   = dialogView.findViewById<MaterialButtonToggleGroup>(R.id.toggleDirection)
        val dirSection  = dialogView.findViewById<View>(R.id.directionSection)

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

        MaterialAlertDialogBuilder(requireContext(), R.style.Theme_OrderHQ_Dialog)
            .setTitle("Sort Orders")
            .setView(dialogView)
            .setPositiveButton("Apply") { _, _ ->
                if (!isAdded) return@setPositiveButton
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
