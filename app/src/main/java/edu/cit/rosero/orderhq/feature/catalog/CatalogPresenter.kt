package edu.cit.rosero.orderhq.feature.catalog

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Product
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class CatalogPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager,
) : CatalogContract.Presenter {

    private var view: CatalogContract.View? = null
    private var allProducts = emptyList<Product>()

    override fun attachView(view: CatalogContract.View) {
        this.view = view
    }

    override fun loadProducts() {
        val userId = prefs.getLoggedInUserId()
        allProducts = database.getAllProducts(userId)
        view?.showProducts(allProducts)
    }

    override fun onSearch(query: String) {
        val userId = prefs.getLoggedInUserId()
        allProducts = if (query.isEmpty()) {
            database.getAllProducts(userId)
        } else {
            database.searchProducts(userId, query)
        }
        view?.showProducts(allProducts)
    }

    override fun onProductClicked(product: Product) {
        view?.openProductDetails(product)
    }

    override fun onAddClicked() {
        view?.openAddItem()
    }

    override fun detachView() {
        view = null
    }
}
