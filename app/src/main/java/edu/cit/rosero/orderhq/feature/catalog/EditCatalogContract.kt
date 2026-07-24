package edu.cit.rosero.orderhq.feature.catalog

import edu.cit.rosero.orderhq.core.model.Product

interface EditCatalogContract {
    interface View {
        fun populateForm(name: String, amount: Double, imageBase64: String?)
        fun showValidationError(message: String)
        fun showDeleteConfirmation()
        fun onProductSaved()
        fun onProductDeleted()
        fun closeScreen()
    }

    interface Presenter {
        fun attachView(view: View)
        fun loadProduct(productId: String, name: String, amount: Double, imageBase64: String?)
        fun saveProduct(name: String, amount: String, imageBase64: String?)
        fun onDeleteClicked()
        fun onDeleteConfirmed()
        fun detachView()
    }
}
