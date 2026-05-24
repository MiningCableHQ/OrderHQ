package edu.cit.rosero.orderhq.core.model

data class User(
    val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val email: String,
    val mobileNumber: String,
    val businessName: String,
    val password: String
)
