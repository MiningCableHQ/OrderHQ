package edu.cit.rosero.orderhq.feature.catalog

import edu.cit.rosero.orderhq.core.data.DatabaseHelper

class EditCatalogPresenter(
    private val database: DatabaseHelper,
) : EditCatalogContract.Presenter {

    private var view: EditCatalogContract.View? = null
    private var productId: Int = -1

    override fun attachView(view: EditCatalogContract.View) {
        this.view = view
    }

    override fun loadProduct(productId: String, name: String, amount: Double, imageBase64: String?) {
        this.productId = productId.toIntOrNull() ?: -1
        view?.populateForm(name, amount, imageBase64)
    }

    override fun saveProduct(name: String, amount: String, imageBase64: String?) {
        if (name.isEmpty() || amount.isEmpty()) {
            view?.showValidationError("Item name and amount are required")
            return
        }

        val amountValue = amount.toDoubleOrNull()
        if (amountValue == null) {
            view?.showValidationError("Invalid amount")
            return
        }

        if (productId == -1) {
            view?.showValidationError("Invalid product ID")
            return
        }

        val success = database.updateProduct(productId, name, amountValue, imageBase64 ?: "")
        if (success) {
            view?.onProductSaved()
        } else {
            view?.showValidationError("Failed to update product")
        }
    }

    override fun onDeleteClicked() {
        view?.showDeleteConfirmation()
    }

    override fun onDeleteConfirmed() {
        if (productId == -1) return
        
        val success = database.deleteProduct(productId)
        if (success) {
            view?.onProductDeleted()
        } else {
            view?.showValidationError("Failed to delete product")
        }
    }

    override fun detachView() {
        view = null
    }
}
