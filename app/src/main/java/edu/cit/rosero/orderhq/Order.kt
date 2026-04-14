package edu.cit.rosero.orderhq

data class Order(
    val id: Int = 0,
    val orderName: String,
    val clientName: String,
    val dateOrdered: String,
    val dateToDeliver: String,
    val amount: Double,
    val note: String = "",
    val status: String = "Pending"
)