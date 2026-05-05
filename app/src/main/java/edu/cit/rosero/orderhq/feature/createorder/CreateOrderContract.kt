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
            orderName: String,
            clientName: String,
            dateOrdered: String,
            dateDeliver: String,
            amountStr: String,
            note: String
        )
        fun detachView()
    }
}