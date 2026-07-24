package edu.cit.rosero.orderhq.feature.createorder

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.core.model.Product
import edu.cit.rosero.orderhq.feature.catalog.ProductAdapter

class CreateOrderFragment : Fragment(), SelectCatalogContract.View {

    private lateinit var presenter: SelectCatalogPresenter
    private lateinit var rvCatalog: RecyclerView
    private lateinit var tvEmptyCatalog: TextView
    private lateinit var etSearchCatalog: EditText
    private lateinit var btnSearchCatalog: ImageButton
    private lateinit var fabCustomOrder: FloatingActionButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_select_catalog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCatalog = view.findViewById(R.id.rvCatalog)
        tvEmptyCatalog = view.findViewById(R.id.tvEmptyCatalog)
        etSearchCatalog = view.findViewById(R.id.etSearchCatalog)
        btnSearchCatalog = view.findViewById(R.id.btnSearchCatalog)
        fabCustomOrder = view.findViewById(R.id.fabCustomOrder)

        rvCatalog.layoutManager = GridLayoutManager(requireContext(), 2)

        etSearchCatalog.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    presenter.onSearch(s.toString().trim())
                }
                override fun afterTextChanged(s: Editable?) {}
            }
        )

        btnSearchCatalog.setOnClickListener {
            presenter.onSearch(etSearchCatalog.text.toString().trim())
        }

        fabCustomOrder.setOnClickListener {
            presenter.onCustomOrderClicked()
        }

        presenter = SelectCatalogPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)
        presenter.loadCatalog()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadCatalog()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── SelectCatalogContract.View ───────────────────────────────────────────

    override fun showCatalog(products: List<Product>) {
        if (products.isEmpty()) {
            tvEmptyCatalog.visibility = View.VISIBLE
            rvCatalog.adapter = ProductAdapter(emptyList()) {}
        } else {
            tvEmptyCatalog.visibility = View.GONE
            rvCatalog.adapter = ProductAdapter(products) { product ->
                presenter.onProductSelected(product)
            }
        }
    }

    override fun openOrderForm(product: Product?) {
        val intent = Intent(requireContext(), CreateOrderActivity::class.java).apply {
            if (product != null) {
                putExtra("PRODUCT_NAME",   product.name)
                putExtra("PRODUCT_AMOUNT", product.price)
            }
        }
        startActivity(intent)
    }
}
