package com.example.mycoffeeapplication

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.domain.model.CartItem
import com.example.mycoffeeapplication.domain.model.Product
import com.example.mycoffeeapplication.presentation.components.MyBottomNavbar
import com.example.mycoffeeapplication.presentation.screens.cartscreen.CartScreen
import com.example.mycoffeeapplication.presentation.screens.detailsscreen.DetailsScreen
import com.example.mycoffeeapplication.presentation.screens.homescreen.*
import com.example.mycoffeeapplication.presentation.screens.welcomescreen.WelcomeScreen
import com.example.mycoffeeapplication.presentation.theme.IvoryWhite
import com.example.mycoffeeapplication.presentation.theme.LightBrown
import com.example.mycoffeeapplication.presentation.theme.MyCoffeeApplicationTheme

object ProductRepository {
    val allProducts = listOf(
        Product(
            id = 1,
            name = "Arabica",
            description = "Smooth and aromatic",
            price = 350,
            imageRes = R.drawable.bean_photo_arabica,
            longDescription = "High-altitude Arabica beans offering a smooth, aromatic cup with delicate acidity, sweet caramel undertones, and a refined finish.",
            rating = 4.9,
            reviewCount = 310
        ),
        Product(
            id = 2,
            name = "Robusta",
            description = "Strong and bold",
            price = 300,
            imageRes = R.drawable.bean_photo_robusta,
            longDescription = "Robust and bold beans with high caffeine content, deep earthy notes, and a thick, dark crema ideal for an energizing espresso.",
            rating = 4.7,
            reviewCount = 180
        ),
        Product(
            id = 3,
            name = "Liberica",
            description = "Rare with woody notes",
            price = 450,
            imageRes = R.drawable.bean_photo_liberica,
            longDescription = "A rare and distinctive bean featuring unique floral and woody aromas with a bold, smoky finish for adventurous coffee lovers.",
            rating = 4.6,
            reviewCount = 95
        ),
        Product(
            id = 4,
            name = "Ethiopian Yirgacheffe",
            description = "Floral and fruity",
            price = 450,
            imageRes = R.drawable.bean_photo_yirgacheffe,
            longDescription = "Renowned for its bright acidity, complex floral bouquet, and distinct jasmine and citrus tasting notes. A world-class single origin.",
            rating = 4.9,
            reviewCount = 420
        ),
        Product(
            id = 5,
            name = "Colombian Supremo",
            description = "Rich and well balanced",
            price = 400,
            imageRes = R.drawable.bean_photo_colombian,
            longDescription = "Well-balanced Colombian coffee boasting a rich body, medium acidity, and subtle nutty-chocolate sweetness in every sip.",
            rating = 4.8,
            reviewCount = 275
        ),
        Product(
            id = 6,
            name = "Brazilian Santos",
            description = "Nutty with chocolate notes",
            price = 350,
            imageRes = R.drawable.bean_photo_santos,
            longDescription = "Smooth, low-acidity Brazilian coffee with prominent nutty flavors and a sweet chocolate finish. Perfect for daily brewing.",
            rating = 4.7,
            reviewCount = 190
        ),
        Product(
            id = 7,
            name = "Sumatra Mandheling",
            description = "Earthy and full bodied",
            price = 400,
            imageRes = R.drawable.bean_photo_sumatra,
            longDescription = "Heavy-bodied Indonesian coffee known for its low acidity, earthy herbal notes, and syrupy texture that lingers delightfully.",
            rating = 4.8,
            reviewCount = 215
        )
    )
}

val bangladeshLocations = listOf(
    // Sylhet
    "Zindabazar, Sylhet", "Ambarkhana, Sylhet", "Subid Bazar, Sylhet", "Kalibari Road, Sylhet",
    "Shibganj, Sylhet", "Mirabazar, Sylhet", "Uposhohor, Sylhet", "Tilagor, Sylhet",
    "Bondor Bazar, Sylhet", "Amberkhana Point, Sylhet", "Sylhet Sadar", "MC College Area, Sylhet",
    "Kumarpara, Sylhet", "Dargah Gate, Sylhet", "Laldighi, Sylhet", "Majumdari, Sylhet", "Mendibag, Sylhet",
    // Dhaka
    "Gulshan 1, Dhaka", "Gulshan 2, Dhaka", "Banani, Dhaka", "Dhanmondi, Dhaka", "Uttara, Dhaka",
    "Mirpur 10, Dhaka", "Mirpur 12, Dhaka", "Motijheel, Dhaka", "Tejgaon, Dhaka", "Mohammadpur, Dhaka",
    "Farmgate, Dhaka", "Bashundhara R/A, Dhaka", "Baridhara, Dhaka", "Badda, Dhaka", "Khilkhet, Dhaka",
    // Chattogram
    "GEC Circle, Chattogram", "Nasirabad, Chattogram", "Agrabad, Chattogram", "Khulshi, Chattogram",
    "Chawkbazar, Chattogram", "Panchlaish, Chattogram", "Kotwali, Chattogram",
    // Rajshahi
    "Shaheb Bazar, Rajshahi", "Boalia, Rajshahi", "Motihar, Rajshahi",
    // Khulna
    "Sonadanga, Khulna", "Boyra, Khulna", "KDA Avenue, Khulna",
    // Barishal
    "Sadar Road, Barishal", "Natun Bazar, Barishal",
    // Rangpur
    "Jahaj Company, Rangpur", "Station Road, Rangpur",
    // Mymensingh
    "Town Hall, Mymensingh", "Ganginar Par, Mymensingh",
    // Cox's Bazar
    "Kolatoli Road, Cox's Bazar", "Sugandha Beach Area, Cox's Bazar"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val isLoggedIn = UserManager.isLoggedIn(this)
        setContent {
            MyCoffeeApplicationTheme {
                CoffeeApp(initialScreen = if (isLoggedIn) "home" else "signup")
            }
        }
    }
}

@Composable
fun CoffeeApp(initialScreen: String = "signup") {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(initialScreen) }
    var previousScreen by remember { mutableStateOf("home") }

    val prefs = remember { context.getSharedPreferences("coffee_app_prefs", Context.MODE_PRIVATE) }

    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var priceRange by remember { mutableStateOf(300f..450f) }
    var sortOption by remember { mutableStateOf("Default") }
    var selectedLocation by remember {
        mutableStateOf(UserManager.getSavedAddress(context))
    }

    var bookmarkedIds by remember {
        val saved = prefs.getStringSet("bookmarks", emptySet()) ?: emptySet()
        mutableStateOf(saved.mapNotNull { it.toIntOrNull() }.toSet())
    }

    var cartItems by remember {
        mutableStateOf(listOf<CartItem>())
    }

    var selectedProduct by remember { mutableStateOf(ProductRepository.allProducts[0]) }

    val cartCount = cartItems.sumOf { it.quantity }
    val hasActiveFilter = selectedCategory != "All" || searchQuery.isNotBlank() || priceRange != (300f..450f) || sortOption != "Default"

    val navigateTo: (String) -> Unit = { route ->
        previousScreen = currentScreen
        currentScreen = route
    }

    BackHandler(enabled = currentScreen != "home" && currentScreen != "login" && currentScreen != "signup") {
        when (currentScreen) {
            "details" -> currentScreen = previousScreen
            "bookmark", "cart", "profile" -> currentScreen = "home"
            else -> currentScreen = "home"
        }
    }

    val onAddToCart: (Product, String, Int) -> Unit = { product, size, qty ->
        val idx = cartItems.indexOfFirst { it.product.id == product.id && it.size == size }
        if (idx >= 0) {
            val list = cartItems.toMutableList()
            val existing = list[idx]
            list[idx] = existing.copy(quantity = existing.quantity + qty)
            cartItems = list
        } else {
            cartItems = cartItems + CartItem(product, size, qty)
        }
        Toast.makeText(context, "Added ${product.name} to cart", Toast.LENGTH_SHORT).show()
    }

    val toggleBookmark: (Int) -> Unit = { productId ->
        val newSet = if (bookmarkedIds.contains(productId)) {
            Toast.makeText(context, "Removed from bookmarks", Toast.LENGTH_SHORT).show()
            bookmarkedIds - productId
        } else {
            Toast.makeText(context, "Added to bookmarks", Toast.LENGTH_SHORT).show()
            bookmarkedIds + productId
        }
        bookmarkedIds = newSet
        prefs.edit().putStringSet("bookmarks", newSet.map { it.toString() }.toSet()).apply()
    }

    when (currentScreen) {
        "welcome" -> WelcomeScreen(
            onGetStartedClick = { navigateTo("signup") }
        )

        "login" -> LoginScreen(
            onSignupClick = { navigateTo("signup") },
            onLoginSuccess = { navigateTo("home") }
        )

        "signup" -> SignupScreen(
            onLoginClick = { navigateTo("login") },
            onOtpSent = { _, _, _ ->
                navigateTo("otp")
            }
        )

        "otp" -> OtpScreen(
            name = UserManager.getSavedName(context),
            email = UserManager.getSavedEmail(context),
            password = UserManager.getSavedPassword(context),
            onBack = { navigateTo("signup") },
            onVerified = { navigateTo("home") }
        )

        "home" -> HomeScreenCombined(
            location = selectedLocation,
            onLocationClick = { navigateTo("location_picker") },
            searchQuery = searchQuery,
            onQueryChange = { searchQuery = it },
            hasActiveFilter = hasActiveFilter,
            onFilterClick = { navigateTo("filter_sheet") },
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it },
            bookmarkedIds = bookmarkedIds,
            onBookmarkClick = { toggleBookmark(it) },
            onProductClick = { prod ->
                selectedProduct = prod
                navigateTo("details")
            },
            onAddToCart = { prod ->
                onAddToCart(prod, "M", 1)
            },
            priceRange = priceRange,
            sortOption = sortOption,
            currentTab = "home",
            onTabSelected = { navigateTo(it) },
            cartCount = cartCount,
            onClearFilters = {
                selectedCategory = "All"
                searchQuery = ""
                priceRange = 300f..450f
                sortOption = "Default"
            }
        )

        "bookmark" -> BookmarkScreen(
            bookmarkedIds = bookmarkedIds,
            onProductClick = { prod ->
                selectedProduct = prod
                navigateTo("details")
            },
            onBookmarkClick = { toggleBookmark(it) },
            onAddToCart = { prod ->
                onAddToCart(prod, "M", 1)
            },
            currentTab = "bookmark",
            onTabSelected = { navigateTo(it) },
            cartCount = cartCount
        )

        "cart" -> CartScreen(
            cartItems = cartItems,
            onBackClick = { navigateTo("home") },
            onUpdateQuantity = { item, newQty ->
                cartItems = cartItems.map { if (it == item) it.copy(quantity = newQty) else it }
            },
            onRemoveItem = { item ->
                cartItems = cartItems - item
            },
            onCheckout = {
                Toast.makeText(context, "Order placed successfully!", Toast.LENGTH_LONG).show()
                cartItems = emptyList()
                navigateTo("home")
            },
            currentTab = "cart",
            onTabSelected = { navigateTo(it) }
        )

        "profile" -> ProfileScreen(
            currentTab = "profile",
            cartCount = cartCount,
            onTabSelected = { navigateTo(it) },
            onLogout = {
                UserManager.logout(context)
                navigateTo("login")
            },
            bookmarkedCount = bookmarkedIds.size,
            cartItemCount = cartCount
        )

        "details" -> DetailsScreenCombined(
            product = selectedProduct,
            isBookmarked = bookmarkedIds.contains(selectedProduct.id),
            onBookmarkClick = { toggleBookmark(selectedProduct.id) },
            onBackClick = { navigateTo(previousScreen) },
            onAddToCart = { prod, size, qty ->
                onAddToCart(prod, size, qty)
                navigateTo("cart")
            }
        )

        "filter_sheet" -> FilterBottomSheetScreen(
            initialPriceRange = priceRange,
            initialSort = sortOption,
            onApply = { range, sort ->
                priceRange = range
                sortOption = sort
                navigateTo("home")
            },
            onReset = {
                priceRange = 300f..450f
                sortOption = "Default"
                navigateTo("home")
            },
            onDismiss = { navigateTo("home") }
        )

        "location_picker" -> LocationBottomSheetScreen(
            onLocationSelected = { loc ->
                selectedLocation = loc
                UserManager.saveAddress(context, loc)
                navigateTo("home")
            },
            onDismiss = { navigateTo("home") }
        )
    }
}

@Composable
fun HomeScreenCombined(
    location: String,
    onLocationClick: () -> Unit,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    hasActiveFilter: Boolean,
    onFilterClick: () -> Unit,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    bookmarkedIds: Set<Int>,
    onBookmarkClick: (Int) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    priceRange: ClosedFloatingPointRange<Float>,
    sortOption: String,
    currentTab: String,
    onTabSelected: (String) -> Unit,
    cartCount: Int,
    onClearFilters: () -> Unit
) {
    val filteredProducts = remember(selectedCategory, searchQuery, priceRange, sortOption) {
        var list = ProductRepository.allProducts.filter { product ->
            val matchesCategory = selectedCategory.equals("All", ignoreCase = true) ||
                    product.name.equals(selectedCategory, ignoreCase = true) ||
                    product.description.contains(selectedCategory, ignoreCase = true) ||
                    product.longDescription.contains(selectedCategory, ignoreCase = true)

            val matchesSearch = searchQuery.isBlank() ||
                    product.name.contains(searchQuery.trim(), ignoreCase = true) ||
                    product.description.contains(searchQuery.trim(), ignoreCase = true) ||
                    product.longDescription.contains(searchQuery.trim(), ignoreCase = true)

            val matchesPrice = product.price.toFloat() in priceRange

            matchesCategory && matchesSearch && matchesPrice
        }

        list = when (sortOption) {
            "Price: Low to High" -> list.sortedBy { it.price }
            "Price: High to Low" -> list.sortedByDescending { it.price }
            else -> list
        }
        list
    }

    Scaffold(
        bottomBar = {
            MyBottomNavbar(
                currentTab = currentTab,
                cartCount = cartCount,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = 0.35f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF303030),
                                Color(0xFF1F1F1F),
                                Color(0xFF121212)
                            )
                        )
                    )
            )

            if (filteredProducts.isEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            Text(text = "Location", color = IvoryWhite, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onLocationClick() }
                            ) {
                                Text(
                                    text = location,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Change Location",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            MySearchBar(
                                query = searchQuery,
                                onQueryChange = onQueryChange,
                                hasActiveFilter = hasActiveFilter,
                                onFilterClick = onFilterClick
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Image(
                                painter = painterResource(id = R.drawable.banner_1),
                                contentDescription = "Promo banner",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1308f / 560f)
                            )

                            HomeScreenCategories(
                                selectedCategory = selectedCategory,
                                onCategorySelected = onCategorySelected
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "☕", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Not available",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "“$searchQuery” is not available" else "No coffee beans match your search or filter",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onClearFilters,
                                colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Clear filters", color = IvoryWhite)
                            }
                        }
                    }
                }
            } else {
                ProductGrid(
                    products = filteredProducts,
                    modifier = Modifier.fillMaxSize(),
                    bookmarkedIds = bookmarkedIds,
                    onProductClick = onProductClick,
                    onBookmarkClick = onBookmarkClick,
                    onAddToCart = onAddToCart,
                    topContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 16.dp)
                        ) {
                            Text(text = "Location", color = IvoryWhite, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onLocationClick() }
                            ) {
                                Text(
                                    text = location,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Change Location",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            MySearchBar(
                                query = searchQuery,
                                onQueryChange = onQueryChange,
                                hasActiveFilter = hasActiveFilter,
                                onFilterClick = onFilterClick
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Image(
                                painter = painterResource(id = R.drawable.banner_1),
                                contentDescription = "Promo banner",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1308f / 560f)
                            )

                            HomeScreenCategories(
                                selectedCategory = selectedCategory,
                                onCategorySelected = onCategorySelected
                            )
                        }
                    },
                    bottomContent = {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkScreen(
    bookmarkedIds: Set<Int>,
    onProductClick: (Product) -> Unit,
    onBookmarkClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    currentTab: String,
    onTabSelected: (String) -> Unit,
    cartCount: Int
) {
    val bookmarkedProducts = ProductRepository.allProducts.filter { bookmarkedIds.contains(it.id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorite Coffee Beans", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            MyBottomNavbar(
                currentTab = currentTab,
                cartCount = cartCount,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        if (bookmarkedProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No bookmarks yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap the heart icon on any coffee to save it here",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookmarkedProducts) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(product) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = product.imageRes),
                                contentDescription = product.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = product.description,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "৳ ${product.price}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LightBrown
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.height(72.dp)
                            ) {
                                IconButton(
                                    onClick = { onBookmarkClick(product.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Remove bookmark",
                                        tint = Color.Red
                                    )
                                }
                                IconButton(
                                    onClick = { onAddToCart(product) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(LightBrown, RoundedCornerShape(8.dp))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add to Cart",
                                        tint = IvoryWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    currentTab: String,
    cartCount: Int,
    onTabSelected: (String) -> Unit,
    onLogout: () -> Unit,
    bookmarkedCount: Int,
    cartItemCount: Int
) {
    val context = LocalContext.current
    val name = remember { UserManager.getSavedName(context) }
    val email = remember { UserManager.getSavedEmail(context) }
    var phone by remember { mutableStateOf(UserManager.getSavedPhone(context)) }
    var address by remember { mutableStateOf(UserManager.getSavedAddress(context)) }
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            MyBottomNavbar(
                currentTab = currentTab,
                cartCount = cartCount,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF8F3))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        brush = Brush.verticalGradient(listOf(Color(0xFF3E2723), Color(0xFF6F4E37))),
                        shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = email,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-30).dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "$bookmarkedCount", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LightBrown)
                            Text(text = "Bookmarks", fontSize = 12.sp, color = Color.Gray)
                        }
                        HorizontalDivider(modifier = Modifier.height(36.dp).width(1.dp), color = Color.LightGray)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "$cartItemCount", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LightBrown)
                            Text(text = "Cart Items", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Personal Information",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = {
                                if (isEditing) {
                                    UserManager.savePhone(context, phone)
                                    UserManager.saveAddress(context, address)
                                    Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                                }
                                isEditing = !isEditing
                            }) {
                                Text(if (isEditing) "Save" else "Edit", color = LightBrown, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            enabled = isEditing,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Delivery Address") },
                            enabled = isEditing,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Logout", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreenCombined(
    product: Product,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onBackClick: () -> Unit,
    onAddToCart: (Product, String, Int) -> Unit
) {
    var selectedSize by remember { mutableStateOf("M") }
    var quantity by remember { mutableStateOf(1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) Color.Red else Color.Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Price", fontSize = 14.sp, color = Color.Gray)
                        Text(
                            text = "৳ ${product.price * quantity}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = LightBrown
                        )
                    }

                    Button(
                        onClick = { onAddToCart(product, selectedSize, quantity) },
                        modifier = Modifier
                            .width(200.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LightBrown)
                    ) {
                        Text(
                            text = "Add to Cart",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IvoryWhite
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = product.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = product.description, fontSize = 14.sp, color = Color.Gray)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }, modifier = Modifier.size(32.dp)) {
                        Text(text = "-", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Text(text = "$quantity", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 4.dp))
                    IconButton(onClick = { quantity++ }, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFBBE21), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "${product.rating}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = " (${product.reviewCount})", fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "Description", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = product.longDescription, fontSize = 14.sp, color = Color.Gray, lineHeight = 20.sp)

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "Size", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("S", "M", "L").forEach { size ->
                    val isSelected = selectedSize == size
                    Button(
                        onClick = { selectedSize = size },
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) LightBrown.copy(alpha = 0.15f) else Color.Transparent,
                            contentColor = if (isSelected) LightBrown else Color.Black
                        ),
                        border = BorderStroke(1.dp, if (isSelected) LightBrown else Color.LightGray)
                    ) {
                        Text(text = size, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheetScreen(
    initialPriceRange: ClosedFloatingPointRange<Float>,
    initialSort: String,
    onApply: (ClosedFloatingPointRange<Float>, String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var priceRange by remember { mutableStateOf(initialPriceRange) }
    var selectedSort by remember { mutableStateOf(initialSort) }
    val sortOptions = listOf("Default", "Price: Low to High", "Price: High to Low")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter & Sort", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(text = "Reset", color = LightBrown)
                }
                Button(
                    onClick = { onApply(priceRange, selectedSort) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(text = "Apply", color = IvoryWhite)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = "Price Range (৳ 300 - ৳ 450)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "৳ ${priceRange.start.toInt()} - ৳ ${priceRange.endInclusive.toInt()}", color = LightBrown, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            RangeSlider(
                value = priceRange,
                onValueChange = { priceRange = it },
                valueRange = 300f..450f,
                steps = 2
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Sort By", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            sortOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedSort = option }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedSort == option,
                        onClick = { selectedSort = option }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = option, fontSize = 16.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationBottomSheetScreen(
    onLocationSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var customAddress by remember { mutableStateOf("") }

    val filteredLocations = remember(searchQuery) {
        if (searchQuery.isBlank()) bangladeshLocations
        else bangladeshLocations.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Delivery Location", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search area or city in Bangladesh") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customAddress,
                    onValueChange = { customAddress = it },
                    label = { Text("Or enter custom address") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = {
                        if (customAddress.isNotBlank()) {
                            onLocationSelected(customAddress.trim())
                        } else {
                            Toast.makeText(context, "Please enter address", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(text = "Set", color = IvoryWhite)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Suggestions (${filteredLocations.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filteredLocations) { loc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLocationSelected(loc) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = LightBrown)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = loc, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
