// Main navigation graph and NavHost controller connecting all app screens.
package com.example.mycoffeeapplication.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycoffeeapplication.data.model.BeanWeight
import com.example.mycoffeeapplication.data.model.PaymentMethod
import com.example.mycoffeeapplication.data.model.ProductCategory
import com.example.mycoffeeapplication.data.repository.UserRepository
import com.example.mycoffeeapplication.ui.screens.auth.LoginScreen
import com.example.mycoffeeapplication.ui.screens.auth.OtpScreen
import com.example.mycoffeeapplication.ui.screens.auth.SignupScreen
import com.example.mycoffeeapplication.ui.screens.auth.WelcomeScreen
import com.example.mycoffeeapplication.ui.screens.bookmark.BookmarkScreen
import com.example.mycoffeeapplication.ui.screens.cart.CartScreen
import com.example.mycoffeeapplication.ui.screens.details.DetailsScreen
import com.example.mycoffeeapplication.ui.screens.details.FilterBottomSheetScreen
import com.example.mycoffeeapplication.ui.screens.home.HomeScreen
import com.example.mycoffeeapplication.ui.screens.location.LocationScreen
import com.example.mycoffeeapplication.ui.screens.orders.OrdersScreen
import com.example.mycoffeeapplication.ui.screens.payment.BkashNumberScreen
import com.example.mycoffeeapplication.ui.screens.payment.BkashOtpScreen
import com.example.mycoffeeapplication.ui.screens.payment.BkashPinScreen
import com.example.mycoffeeapplication.ui.screens.payment.CardDetailsScreen
import com.example.mycoffeeapplication.ui.screens.payment.PaymentLoadingScreen
import com.example.mycoffeeapplication.ui.screens.payment.PaymentMethodScreen
import com.example.mycoffeeapplication.ui.screens.payment.PaymentOtpScreen
import com.example.mycoffeeapplication.ui.screens.payment.PaymentScreen
import com.example.mycoffeeapplication.ui.screens.payment.PaymentSuccessScreen
import com.example.mycoffeeapplication.ui.screens.profile.ProfileScreen
import com.example.mycoffeeapplication.viewmodel.AuthViewModel
import com.example.mycoffeeapplication.viewmodel.CardViewModel
import com.example.mycoffeeapplication.viewmodel.CartViewModel
import com.example.mycoffeeapplication.viewmodel.HomeViewModel
import com.example.mycoffeeapplication.viewmodel.OrderViewModel
import com.example.mycoffeeapplication.viewmodel.PaymentOtpViewModel
import com.example.mycoffeeapplication.viewmodel.PaymentViewModel

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    paymentViewModel: PaymentViewModel = viewModel(),
    paymentOtpViewModel: PaymentOtpViewModel = viewModel(),
    orderViewModel: OrderViewModel = viewModel(),
    cardViewModel: CardViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf(if (authState.isLoggedIn) Screen.Home.route else Screen.Welcome.route) }
    var previousScreen by remember { mutableStateOf(Screen.Home.route) }

    var signupName by remember { mutableStateOf("") }
    var signupEmail by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(authState.isLoggedIn) {
        if (authState.isLoggedIn && (currentScreen == Screen.Welcome.route || currentScreen == Screen.Login.route || currentScreen == Screen.Signup.route || currentScreen == Screen.Otp.route)) {
            currentScreen = Screen.Home.route
        }
    }

    var selectedProduct by remember { mutableStateOf(homeViewModel.allProducts[0]) }
    val userRepository = remember { UserRepository(context) }
    var selectedLocation by remember { mutableStateOf(userRepository.getSavedAddressSync()) }
    var sortOption by remember { mutableStateOf("Default") }

    val cartCount = cartItems.sumOf { it.quantity }

    val navigateTo: (String) -> Unit = { route ->
        previousScreen = currentScreen
        currentScreen = route
    }

    BackHandler(enabled = currentScreen != Screen.Home.route && currentScreen != Screen.Login.route && currentScreen != Screen.Signup.route) {
        when (currentScreen) {
            Screen.Details.route, Screen.Orders.route, Screen.PaymentMethod.route, Screen.CardDetails.route, Screen.PaymentOtp.route, Screen.BkashNumber.route -> currentScreen = previousScreen
            Screen.Bookmark.route, Screen.Cart.route, Screen.Profile.route -> currentScreen = Screen.Home.route
            else -> currentScreen = Screen.Home.route
        }
    }

    when (currentScreen) {
        Screen.Welcome.route -> WelcomeScreen(
            onGetStartedClick = { navigateTo(Screen.Signup.route) }
        )

        Screen.Login.route -> LoginScreen(
            onSignupClick = { navigateTo(Screen.Signup.route) },
            onLoginSuccess = { navigateTo(Screen.Home.route) }
        )

        Screen.Signup.route -> SignupScreen(
            onLoginClick = { navigateTo(Screen.Login.route) },
            onOtpSent = { name, email, password ->
                signupName = name
                signupEmail = email
                signupPassword = password
                navigateTo(Screen.Otp.route)
            }
        )

        Screen.Otp.route -> OtpScreen(
            name = signupName,
            email = signupEmail,
            password = signupPassword,
            onBack = { navigateTo(Screen.Signup.route) },
            onVerified = { navigateTo(Screen.Home.route) }
        )

        Screen.Home.route -> HomeScreen(
            location = selectedLocation,
            onLocationClick = { navigateTo(Screen.LocationPicker.route) },
            searchQuery = homeState.searchQuery,
            onQueryChange = { homeViewModel.setSearchQuery(it) },
            hasActiveFilter = homeState.priceRange != (0f..5000f) || sortOption != "Default",
            onFilterClick = { navigateTo(Screen.FilterSheet.route) },
            selectedCategory = homeState.selectedCategory,
            onCategorySelected = { homeViewModel.setSelectedCategory(it) },
            bookmarkedIds = homeState.bookmarks,
            onBookmarkClick = { homeViewModel.toggleBookmark(it) },
            onProductClick = { prod ->
                selectedProduct = prod
                navigateTo(Screen.Details.route)
            },
            onAddToCart = { prod ->
                homeViewModel.addToCart(prod)
                val label = if (prod.category == ProductCategory.CAKES) prod.options.firstOrNull()?.label ?: "1 lb" else "250 g"
                Toast.makeText(context, "Added ${prod.name} ($label) to cart", Toast.LENGTH_SHORT).show()
            },
            priceRange = homeState.priceRange,
            sortOption = sortOption,
            currentScreen = Screen.Home.route,
            onTabSelected = { navigateTo(it) },
            cartCount = cartCount,
            onClearFilters = {
                homeViewModel.setSearchQuery("")
                homeViewModel.setSelectedCategory("All")
                homeViewModel.setPriceRange(0f..5000f)
                sortOption = "Default"
            }
        )

        Screen.Bookmark.route -> BookmarkScreen(
            bookmarkedIds = homeState.bookmarks,
            onProductClick = { prod ->
                selectedProduct = prod
                navigateTo(Screen.Details.route)
            },
            onBookmarkClick = { homeViewModel.toggleBookmark(it) },
            onAddToCart = { prod ->
                homeViewModel.addToCart(prod)
                val label = if (prod.category == ProductCategory.CAKES) prod.options.firstOrNull()?.label ?: "1 lb" else "250 g"
                Toast.makeText(context, "Added ${prod.name} ($label) to cart", Toast.LENGTH_SHORT).show()
            },
            currentTab = Screen.Bookmark.route,
            onTabSelected = { navigateTo(it) },
            cartCount = cartCount
        )

        Screen.Cart.route -> CartScreen(
            cartItems = cartItems,
            onBackClick = { navigateTo(Screen.Home.route) },
            onUpdateQuantity = { item, newQty ->
                cartViewModel.updateQuantity(item.product.id, item.optionLabel, newQty)
            },
            onRemoveItem = { item ->
                cartViewModel.removeFromCart(item.product.id, item.optionLabel)
            },
            onCheckout = {
                if (cartItems.isNotEmpty()) {
                    paymentViewModel.setCartItems(cartItems)
                    navigateTo(Screen.PaymentMethod.route)
                } else {
                    Toast.makeText(context, "Your cart is empty", Toast.LENGTH_SHORT).show()
                }
            },
            currentTab = Screen.Cart.route,
            onTabSelected = { navigateTo(it) }
        )

        Screen.Profile.route -> ProfileScreen(
            currentTab = Screen.Profile.route,
            cartCount = cartCount,
            onTabSelected = { navigateTo(it) },
            onLogout = {
                authViewModel.logout()
                navigateTo(Screen.Login.route)
            },
            bookmarkedCount = homeState.bookmarks.size,
            cartItemCount = cartCount,
            location = selectedLocation,
            onLocationClick = { navigateTo(Screen.LocationPicker.route) },
            userName = authState.userName,
            userEmail = authState.userEmail,
            onUpdateName = { newName ->
                authViewModel.updateName(newName)
            },
            onNavigateToOrders = {
                previousScreen = Screen.Profile.route
                navigateTo(Screen.Orders.route)
            }
        )

        Screen.Orders.route -> OrdersScreen(
            orderViewModel = orderViewModel,
            onBack = { navigateTo(Screen.Profile.route) }
        )

        Screen.Details.route -> DetailsScreen(
            product = selectedProduct,
            isBookmarked = homeState.bookmarks.contains(selectedProduct.id),
            onBookmarkClick = { homeViewModel.toggleBookmark(selectedProduct.id) },
            onBackClick = { navigateTo(previousScreen) },
            onAddToCart = { prod, optionLabel, qty ->
                val beanWeight = if (prod.category == ProductCategory.BEANS) {
                    BeanWeight.entries.find { it.label == optionLabel } ?: BeanWeight.G250
                } else null
                val customPrice = if (prod.category == ProductCategory.CAKES) {
                    prod.options.find { it.label == optionLabel }?.price
                } else null
                cartViewModel.addToCart(prod, optionLabel, qty, beanWeight, customPrice)
                Toast.makeText(context, "Added ${prod.name} ($optionLabel) to cart", Toast.LENGTH_SHORT).show()
                navigateTo(Screen.Cart.route)
            }
        )

        Screen.PaymentMethod.route -> PaymentMethodScreen(
            paymentViewModel = paymentViewModel,
            cartItems = cartItems,
            deliveryAddress = selectedLocation,
            onBack = { navigateTo(Screen.Cart.route) },
            onProceedBkash = { navigateTo(Screen.BkashNumber.route) },
            onProceedCard = { navigateTo(Screen.CardDetails.route) },
            onOrderPlaced = { txId, method, amount ->
                val email = authState.userEmail.ifBlank { userRepository.getSavedEmailSync() }
                orderViewModel.saveOrder(
                    userEmail = email,
                    totalAmount = amount,
                    paymentMethod = method,
                    transactionId = txId,
                    status = method,
                    deliveryAddress = selectedLocation,
                    cartItems = cartItems
                ) {
                    paymentViewModel.completeSuccess()
                    cartViewModel.clearCart()
                    paymentOtpViewModel.clearState()
                    navigateTo(Screen.PaymentSuccess.route)
                }
            }
        )

        Screen.CardDetails.route -> CardDetailsScreen(
            paymentViewModel = paymentViewModel,
            orderTotal = paymentViewModel.orderTotal,
            onBack = { navigateTo(Screen.PaymentMethod.route) },
            onContinue = { last4, cardType ->
                paymentViewModel.setCardInfo(last4, cardType)
                navigateTo(Screen.PaymentOtp.route)
            }
        )

        Screen.BkashNumber.route -> BkashNumberScreen(
            paymentViewModel = paymentViewModel,
            onBack = { navigateTo(Screen.PaymentMethod.route) },
            onProceed = { navigateTo(Screen.PaymentOtp.route) }
        )

        Screen.PaymentOtp.route -> {
            val selectedMethod by paymentViewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
            val cardLast4 by paymentViewModel.cardLast4.collectAsStateWithLifecycle()

            PaymentOtpScreen(
                cartViewModel = cartViewModel,
                paymentOtpViewModel = paymentOtpViewModel,
                onBack = {
                    if (selectedMethod == PaymentMethod.CARD) {
                        navigateTo(Screen.CardDetails.route)
                    } else {
                        navigateTo(Screen.BkashNumber.route)
                    }
                },
                onVerified = {
                    val email = authState.userEmail.ifBlank { userRepository.getSavedEmailSync() }
                    val txId = "TXN" + kotlin.random.Random.nextBytes(4).joinToString("") { "%02X".format(it) }
                    val methodToSave = if (selectedMethod == PaymentMethod.CARD) "CARD" else "bKash"
                    orderViewModel.saveOrder(
                        userEmail = email,
                        totalAmount = paymentViewModel.orderTotal,
                        paymentMethod = methodToSave,
                        transactionId = txId,
                        status = "Paid",
                        deliveryAddress = selectedLocation,
                        cartItems = cartItems
                    ) {
                        if (selectedMethod == PaymentMethod.CARD) {
                            cardViewModel.clearCardData()
                        }
                        paymentViewModel.completeSuccess()
                        cartViewModel.clearCart()
                        paymentOtpViewModel.clearState()
                        navigateTo(Screen.PaymentSuccess.route)
                    }
                }
            )
        }

        Screen.PaymentSuccess.route -> {
            val txId by paymentViewModel.transactionId.collectAsStateWithLifecycle()
            val date by paymentViewModel.transactionDate.collectAsStateWithLifecycle()
            val selectedMethod by paymentViewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
            val cardLast4 by paymentViewModel.cardLast4.collectAsStateWithLifecycle()
            val method = when (selectedMethod) {
                PaymentMethod.BKASH -> "bKash"
                PaymentMethod.CARD -> "CARD"
                else -> "Cash on Delivery"
            }
            val masked = if (selectedMethod == PaymentMethod.CARD) "**** **** **** $cardLast4" else ""

            PaymentSuccessScreen(
                transactionId = txId.ifBlank { "TXN12345678" },
                amount = paymentViewModel.orderTotal,
                date = date.ifBlank { "Today" },
                paymentMethod = method,
                maskedCard = masked,
                onBackToHome = {
                    paymentViewModel.resetFlow()
                    paymentOtpViewModel.clearState()
                    navigateTo(Screen.Home.route)
                }
            )
        }

        Screen.FilterSheet.route -> FilterBottomSheetScreen(
            initialPriceRange = homeState.priceRange,
            initialSort = sortOption,
            onApply = { range, sort ->
                homeViewModel.setPriceRange(range)
                sortOption = sort
                navigateTo(Screen.Home.route)
            },
            onReset = {
                homeViewModel.setPriceRange(0f..5000f)
                sortOption = "Default"
                navigateTo(Screen.Home.route)
            },
            onDismiss = { navigateTo(Screen.Home.route) }
        )

        Screen.LocationPicker.route -> LocationScreen(
            initialAddress = selectedLocation,
            onBack = { navigateTo(previousScreen) },
            onLocationSelected = { loc ->
                scope.launch {
                    userRepository.saveAddress(loc)
                }
                selectedLocation = loc
                navigateTo(previousScreen)
            }
        )
    }
}
