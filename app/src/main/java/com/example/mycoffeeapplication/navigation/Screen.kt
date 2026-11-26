// Defines navigation screen routes and destinations.
package com.example.mycoffeeapplication.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Otp : Screen("otp")
    object Home : Screen("home")
    object Bookmark : Screen("bookmark")
    object Cart : Screen("cart")
    object Profile : Screen("profile")
    object Orders : Screen("orders")
    object Details : Screen("details")
    object FilterSheet : Screen("filter_sheet")
    object LocationPicker : Screen("location_picker")
    object PaymentOtp : Screen("payment_otp")
    object PaymentMethod : Screen("payment_method")
    object CardDetails : Screen("card_details")
    object Payment : Screen("payment")
    object BkashNumber : Screen("bkash_number")
    object BkashOtp : Screen("bkash_otp")
    object BkashPin : Screen("bkash_pin")
    object PaymentLoading : Screen("payment_loading")
    object PaymentSuccess : Screen("payment_success")
}
