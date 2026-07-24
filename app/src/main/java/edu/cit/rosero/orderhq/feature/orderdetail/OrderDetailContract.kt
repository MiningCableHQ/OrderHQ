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
            note: String,
            contactNumber: String,
            deliveryAddress: String
        )
        fun showStatusUpdated(message: String)
        fun navigateToEditOrder(
            orderId: Int,
            orderName: String,
            clientName: String,
            dateOrdered: String,
            dateDeliver: String,
            amount: Double,
            status: String,
            note: String,
            contactNumber: String,
            deliveryAddress: String
        )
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
            note: String,
            contactNumber: String,
            deliveryAddress: String
        )
        fun onAcceptClicked()
        fun onDeliverClicked()
        fun onPaidClicked()
        fun onEditClicked()
        fun detachView()
    }
}
