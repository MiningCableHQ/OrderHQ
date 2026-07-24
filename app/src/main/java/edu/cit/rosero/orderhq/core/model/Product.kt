package edu.cit.rosero.orderhq.core.model

data class Product @JvmOverloads constructor(
    val id: String,
    val name: String,
    val price: Double,
    val image: String? = null,
    val description: String = ""
)
