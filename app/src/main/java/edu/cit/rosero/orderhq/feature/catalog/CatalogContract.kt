package edu.cit.rosero.orderhq.feature.catalog

import edu.cit.rosero.orderhq.core.model.Product

interface CatalogContract {

    interface View {
        fun showProducts(products: List<Product>)
        fun openProductDetails(product: Product)
        fun openAddItem()
    }

    interface Presenter {
        fun attachView(view: View)
        fun loadProducts()
        fun onSearch(query: String)
        fun onProductClicked(product: Product)
        fun onAddClicked()
        fun detachView()
    }
}
