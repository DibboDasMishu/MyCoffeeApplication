// Represents user profile information.
package com.example.mycoffeeapplication.data.model

data class User(
    val name: String,
    val email: String,
    val phone: String = "",
    val address: String = ""
)
