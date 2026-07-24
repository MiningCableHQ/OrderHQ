package edu.cit.rosero.orderhq.feature.catalog

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.core.model.Product

class CatalogFragment : Fragment(), CatalogContract.View {

    private lateinit var presenter: CatalogPresenter
    private lateinit var rvProducts: RecyclerView
    private lateinit var tvEmptyCatalog: android.widget.TextView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: ImageButton
    private lateinit var fabAddProduct: FloatingActionButton

    private val createCatalogLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            presenter.loadProducts()
        }
    }

    private val editCatalogLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK || 
            result.resultCode == EditCatalogActivity.RESULT_DELETED) {
            presenter.loadProducts()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_catalog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvProducts = view.findViewById(R.id.rvProducts)
        tvEmptyCatalog = view.findViewById(R.id.tvEmptyCatalog)
        etSearch = view.findViewById(R.id.etSearch)
        btnSearch = view.findViewById(R.id.btnSearch)
        fabAddProduct = view.findViewById(R.id.fabAddProduct)

        rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                presenter.onSearch(s.toString().trim())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnSearch.setOnClickListener {
            presenter.onSearch(etSearch.text.toString())
        }

        fabAddProduct.setOnClickListener {
            presenter.onAddClicked()
        }

        presenter = CatalogPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager
        )
        presenter.attachView(this)
        presenter.loadProducts()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.detachView()
    }

    // ── CatalogContract.View ────────────────────────────────────────────────

    override fun showProducts(products: List<Product>) {
        if (products.isEmpty()) {
            tvEmptyCatalog.visibility = View.VISIBLE
            rvProducts.adapter = ProductAdapter(emptyList()) {}
        } else {
            tvEmptyCatalog.visibility = View.GONE
            rvProducts.adapter = ProductAdapter(products) { product ->
                presenter.onProductClicked(product)
            }
        }
    }

    override fun openProductDetails(product: Product) {
        val intent = android.content.Intent(requireContext(), EditCatalogActivity::class.java).apply {
            putExtra("PRODUCT_ID",     product.id)
            putExtra("PRODUCT_NAME",   product.name)
            putExtra("PRODUCT_AMOUNT", product.price)
            putExtra("PRODUCT_IMAGE",  product.image)
        }
        editCatalogLauncher.launch(intent)
    }

    override fun openAddItem() {
        val intent = android.content.Intent(requireContext(), CreateCatalogActivity::class.java)
        createCatalogLauncher.launch(intent)
    }
}
