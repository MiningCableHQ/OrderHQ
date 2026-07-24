package edu.cit.rosero.orderhq.core.model

data class Order(
    val id: Int = 0,
    val clientName: String,
    val contactNumber: String? = null,
    val deliveryAddress: String? = null,
    val orderName: String,
    val amount: Double,
    val dateOrdered: String,
    val dateToDeliver: String,
    val note: String = "",
    val status: String = "Pending"
)