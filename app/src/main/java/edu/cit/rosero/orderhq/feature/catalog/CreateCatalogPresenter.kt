package edu.cit.rosero.orderhq.feature.catalog

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class CreateCatalogPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager,
) : CreateCatalogContract.Presenter {

    private var view: CreateCatalogContract.View? = null

    override fun attachView(view: CreateCatalogContract.View) {
        this.view = view
    }

    override fun saveProduct(name: String, amount: String, imageBase64: String?) {
        if (name.isEmpty() || amount.isEmpty()) {
            view?.showValidationError("Product name and amount are required")
            return
        }

        val amountValue = amount.toDoubleOrNull()
        if (amountValue == null) {
            view?.showValidationError("Invalid amount")
            return
        }

        val userId = prefs.getLoggedInUserId()
        val success = database.insertProduct(userId, name, amountValue, imageBase64 ?: "")
        
        if (success) {
            view?.showSaveSuccess()
            view?.closeScreen()
        } else {
            view?.showSaveFailure()
        }
    }

    override fun onClearClicked() {
        view?.clearForm()
    }

    override fun detachView() {
        view = null
    }
}
