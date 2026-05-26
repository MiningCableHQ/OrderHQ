package edu.cit.rosero.orderhq

interface OrderDetailContract {

    interface View {
        fun displayOrder(
            orderName: String,
            clientName: String,
            dateOrdered: String,
            dateDeliver: String,
            amount: Double,
            status: String,
            note: String
        )
        fun showStatusUpdated(message: String)
        fun showDeleteConfirmation()
        fun close()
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
        fun onAcceptClicked()
        fun onDeliverClicked()
        fun onPaidClicked()
        fun onDeleteClicked()
        fun onDeleteConfirmed()
        fun detachView()
    }
}