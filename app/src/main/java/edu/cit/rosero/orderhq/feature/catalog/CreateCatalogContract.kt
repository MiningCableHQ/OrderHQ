package edu.cit.rosero.orderhq.feature.catalog

interface CreateCatalogContract {
    interface View {
        fun showValidationError(message: String)
        fun showSaveSuccess()
        fun showSaveFailure()
        fun clearForm()
        fun closeScreen()
    }

    interface Presenter {
        fun attachView(view: View)
        fun saveProduct(name: String, amount: String, imageBase64: String?)
        fun onClearClicked()
        fun detachView()
    }
}
