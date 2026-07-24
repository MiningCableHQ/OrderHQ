package edu.cit.rosero.orderhq.feature.createorder

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.model.Product
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class SelectCatalogPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager,
) : SelectCatalogContract.Presenter {

    private var view: SelectCatalogContract.View? = null

    override fun attachView(view: SelectCatalogContract.View) {
        this.view = view
    }

    override fun loadCatalog() {
        val userId = prefs.getLoggedInUserId()
        val products = database.getAllProducts(userId)
        view?.showCatalog(products)
    }

    override fun onSearch(query: String) {
        val userId = prefs.getLoggedInUserId()
        val products = if (query.isEmpty()) {
            database.getAllProducts(userId)
        } else {
            database.searchProducts(userId, query)
        }
        view?.showCatalog(products)
    }

    override fun onProductSelected(product: Product) {
        view?.openOrderForm(product)
    }

    override fun onCustomOrderClicked() {
        view?.openOrderForm(null)
    }

    override fun detachView() {
        view = null
    }
}
