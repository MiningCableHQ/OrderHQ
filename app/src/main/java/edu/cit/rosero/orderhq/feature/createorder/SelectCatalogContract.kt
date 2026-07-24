package edu.cit.rosero.orderhq.feature.createorder

import edu.cit.rosero.orderhq.core.model.Product

interface SelectCatalogContract {
    interface View {
        fun showCatalog(products: List<Product>)
        fun openOrderForm(product: Product?)
    }

    interface Presenter {
        fun attachView(view: View)
        fun loadCatalog()
        fun onSearch(query: String)
        fun onProductSelected(product: Product)
        fun onCustomOrderClicked()
        fun detachView()
    }
}
