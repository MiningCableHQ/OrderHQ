package edu.cit.rosero.orderhq.feature.orderdetail

interface EditOrderContract {

    interface View {
        fun populateForm(
            orderName: String,
            clientName: String,
            dateOrdered: String,
            dateDeliver: String,
            amount: Double,
            note: String
        )
        fun showValidationError(message: String)
        fun showDeleteConfirmation()
        fun onOrderSaved()
        fun onOrderDeleted()
    }

    interface Presenter {
        fun loadOrder(
            orderId: Int,
            orderName: String,
            clientName: String,
            dateOrdered: String,
            dateDeliver: String,
            amount: Double,
            status: String,
            note: String
        )
        fun saveOrder(
            orderName: String,
            clientName: String,
            dateOrdered: String,
            dateDeliver: String,
            amountStr: String,
            note: String
        )
        fun onDeleteClicked()
        fun onDeleteConfirmed()
        fun detachView()
    }
}
