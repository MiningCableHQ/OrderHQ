package edu.cit.rosero.orderhq

interface CreateOrderContract {

    interface View {
        fun showValidationError(message: String)
        fun showSaveSuccess()
        fun showSaveFailure()
        fun clearForm()
    }

    interface Presenter {
        fun saveOrder(
            clientName: String,
            contactNumber: String,
            deliveryAddress: String,
            orderName: String,
            amountStr: String,
            dateOrdered: String,
            dateDeliver: String,
            note: String
        )
        fun detachView()
    }
}