package edu.cit.rosero.orderhq.feature.createorder

import edu.cit.rosero.orderhq.core.data.DatabaseHelper
import edu.cit.rosero.orderhq.core.preferences.PreferencesManager

class CreateOrderPresenter(
    private val database: DatabaseHelper,
    private val prefs: PreferencesManager
) : CreateOrderContract.Presenter {

    private var view: CreateOrderContract.View? = null

    override fun attachView(view: CreateOrderContract.View) {
        this.view = view
    }

    override fun saveOrder(
        clientName: String,
        contactNumber: String,
        deliveryAddress: String,
        orderName: String,
        amountStr: String,
        dateOrdered: String,
        dateDeliver: String,
        note: String
    ) {
        if (orderName.isEmpty() || clientName.isEmpty() ||
            dateOrdered.isEmpty() || dateDeliver.isEmpty() || amountStr.isEmpty() || contactNumber.isEmpty() || deliveryAddress.isEmpty()) {
            view?.showValidationError("Please fill all required fields")
            return
        }

        val amount = amountStr.toDoubleOrNull() ?: 0.0
        val userId = prefs.getLoggedInUserId()
        val success = database.insertOrder(
            userId, orderName, clientName, dateOrdered, dateDeliver, amount, note, "Pending", contactNumber, deliveryAddress
        )

        if (success) {
            view?.showSaveSuccess()
        } else {
            view?.showSaveFailure()
        }
    }

    override fun detachView() {
        view = null
    }
}
