package com.example.mycoffeeapplication.presentation.screens.homescreen

import android.content.Context
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width // ===== NEW =====
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.domain.model.CartItem
import com.example.mycoffeeapplication.domain.model.Product
import com.example.mycoffeeapplication.presentation.screens.cartscreen.CartScreen
import com.example.mycoffeeapplication.presentation.screens.detailsscreen.DetailsScreen
import com.example.mycoffeeapplication.presentation.screens.welcomescreen.WelcomeScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

private val Cream = Color(0xFFFFF8F3)
private val Espresso = Color(0xFF3E2723)
private val Mocha = Color(0xFF6F4E37)
private val Latte = Color(0xFFD7CCC8)

// ===== NEW: password suggestion colors + helpers =====
private val RuleRed = Color(0xFFD32F2F)
private val RuleGreen = Color(0xFF2E7D32)

private data class PasswordRule(val label: String, val isMet: Boolean)

private fun passwordRules(password: String): List<PasswordRule> = listOf(
    PasswordRule("At least 8 characters", password.length >= 8),
    PasswordRule("Uppercase letter (A-Z)", password.any { it.isUpperCase() }),
    PasswordRule("Lowercase letter (a-z)", password.any { it.isLowerCase() }),
    PasswordRule("Digit (0-9)", password.any { it.isDigit() }),
    PasswordRule(
        "Special character (! @ # $ % & *)",
        password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    )
)

private fun isPasswordValid(password: String): Boolean =
    passwordRules(password).all { it.isMet }

@Composable
fun PasswordSuggestion(password: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, start = 4.dp)
    ) {
        Text(
            text = "Strong password should have:",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        passwordRules(password).forEach { rule ->
            val color = if (rule.isMet) RuleGreen else RuleRed
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Text(
                    text = if (rule.isMet) "✓" else "✕",
                    color = color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = rule.label, color = color, fontSize = 13.sp)
            }
        }
    }
}
// ===== END NEW =====

object UserManager {
    private const val PREFS_NAME = "coffee_auth_prefs"
    private const val KEY_EMAIL = "email"
    private const val KEY_PASSWORD = "password"
    private const val KEY_NAME = "name"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"

    fun saveUser(context: Context, name: String, email: String, pass: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_PASSWORD, pass)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
    }

    fun getSavedName(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_NAME, "Coffee Lover") ?: "Coffee Lover"
    }

    fun getSavedPhone(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("phone", "+8801700000000") ?: "+8801700000000"
    }

    fun savePhone(context: Context, phone: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("phone", phone).apply()
    }

    fun getSavedAddress(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("address", "14 Shobuj Bagicha,Kalibari Road,Sylhet") ?: "14 Shobuj Bagicha,Kalibari Road,Sylhet"
    }

    fun saveAddress(context: Context, address: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("address", address).apply()
    }

    fun getSavedEmail(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_EMAIL, "") ?: ""
    }

    fun getSavedPassword(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PASSWORD, "") ?: ""
    }

    fun validateLogin(context: Context, emailInput: String, passInput: String): Boolean {
        val savedEmail = getSavedEmail(context)
        val savedPass = getSavedPassword(context)
        if (savedEmail.isBlank() || savedPass.isBlank()) return false
        return savedEmail.equals(emailInput.trim(), ignoreCase = true) && savedPass == passInput
    }

    fun isLoggedIn(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getSavedEmail(context).isNotBlank()
    }

    fun logout(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }
}

object OtpManager {

    // Configure your EmailJS credentials below for live email delivery:
    // 1. Create a free account at https://www.emailjs.com/
    // 2. Add Email Service (e.g., Gmail) -> Copy Service ID
    // 3. Create Email Template -> Copy Template ID (use params: {{to_email}}, {{to_name}}, {{otp}})
    // 4. Account Settings -> Security -> Copy Public Key
    private const val SERVICE_ID = "service_iv05cnn"
    private const val TEMPLATE_ID = "template_pr4wur2"
    private const val PUBLIC_KEY = "G8B45cHA7e2KRVJcR"
    private const val PRIVATE_KEY = "" // Copy from EmailJS Account -> API Keys -> Private Key if strict mode is on

    private const val OTP_VALID_MS = 5 * 60 * 1000L

    private var currentOtp: String? = null
    private var expiresAt = 0L

    val isConfigured: Boolean
        get() = SERVICE_ID.isNotBlank() &&
                TEMPLATE_ID.isNotBlank() &&
                PUBLIC_KEY.isNotBlank()

    suspend fun sendOtp(email: String, name: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val otp = (SecureRandom().nextInt(900000) + 100000).toString()
            currentOtp = otp
            expiresAt = System.currentTimeMillis() + OTP_VALID_MS

            try {
                val body = JSONObject().apply {
                    put("service_id", SERVICE_ID)
                    put("template_id", TEMPLATE_ID)
                    put("user_id", PUBLIC_KEY)
                    if (PRIVATE_KEY.isNotBlank()) {
                        put("accessToken", PRIVATE_KEY)
                    }
                    put("template_params", JSONObject().apply {
                        put("to_email", email)
                        put("user_email", email)
                        put("email", email)
                        put("reply_to", email)
                        put("to_name", name)
                        put("otp", otp)
                    })
                }

                val conn = (URL("https://api.emailjs.com/api/v1.0/email/send")
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                    doOutput = true
                    doInput = true
                    connectTimeout = 15000
                    readTimeout = 15000
                }

                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                val responseCode = conn.responseCode

                if (responseCode == 200) {
                    val responseText = conn.inputStream?.bufferedReader()?.use { it.readText() } ?: "OK"
                    conn.disconnect()
                    android.util.Log.d("OtpManager", "EmailJS Success: $responseText")
                    Pair(true, "SUCCESS")
                } else {
                    val errorResponse = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
                    conn.disconnect()
                    android.util.Log.e("OtpManager", "EmailJS Error ($responseCode): $errorResponse")
                    Pair(false, "EmailJS HTTP $responseCode: $errorResponse")
                }
            } catch (e: Exception) {
                android.util.Log.e("OtpManager", "Failed to send OTP", e)
                Pair(false, e.localizedMessage ?: "Network Connection Error")
            }
        }

    fun verify(input: String): Boolean {
        val otp = currentOtp ?: return false
        if (System.currentTimeMillis() > expiresAt) return false
        return input == otp
    }

    fun clear() {
        currentOtp = null
        expiresAt = 0L
    }
}

@Composable
fun CoffeeApp(initialScreen: String = "signup") {

    var currentScreen by remember { mutableStateOf(initialScreen) }

    var pendingName by remember { mutableStateOf("") }
    var pendingEmail by remember { mutableStateOf("") }
    var pendingPassword by remember { mutableStateOf("") }
    var selectedProduct by remember {
        mutableStateOf(
            Product(
                id = 1,
                name = "Espresso",
                description = "Strong and rich",
                price = 350,
                imageRes = com.example.mycoffeeapplication.R.drawable.bean_photo_arabica
            )
        )
    }

    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }
    val context = LocalContext.current

    val onAddToCart: (Product, String, Int) -> Unit = { product, size, quantity ->
        val existingIndex = cartItems.indexOfFirst { it.product.id == product.id && it.size == size }
        if (existingIndex >= 0) {
            val updated = cartItems.toMutableList()
            val existing = updated[existingIndex]
            updated[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
            cartItems = updated
        } else {
            cartItems = cartItems + CartItem(product, size, quantity)
        }
        Toast.makeText(context, "Added ${product.name} to cart", Toast.LENGTH_SHORT).show()
    }

    when (currentScreen) {

        "welcome" -> WelcomeScreen(
            onGetStartedClick = { currentScreen = "signup" }
        )

        "login" -> LoginScreen(
            onSignupClick = { currentScreen = "signup" },
            onLoginSuccess = { currentScreen = "home" }
        )

        "signup" -> SignupScreen(
            onLoginClick = { currentScreen = "login" },
            onOtpSent = { name, email, password ->
                pendingName = name
                pendingEmail = email
                pendingPassword = password
                currentScreen = "otp"
            }
        )

        "otp" -> OtpScreen(
            name = pendingName,
            email = pendingEmail,
            password = pendingPassword,
            onBack = {
                OtpManager.clear()
                currentScreen = "signup"
            },
            onVerified = {
                OtpManager.clear()
                currentScreen = "home"
            }
        )

        "home" -> HomeScreen(
            onProductClick = { product ->
                selectedProduct = product
                currentScreen = "details"
            },
            onAddToCart = { product ->
                onAddToCart(product, "M", 1)
            },
            currentScreen = currentScreen,
            onTabSelected = { route ->
                currentScreen = route
            }
        )

        "cart" -> CartScreen(
            cartItems = cartItems,
            onBackClick = { currentScreen = "home" },
            onUpdateQuantity = { item, newQty ->
                cartItems = cartItems.map { if (it == item) it.copy(quantity = newQty) else it }
            },
            onRemoveItem = { item ->
                cartItems = cartItems - item
            },
            onCheckout = {
                Toast.makeText(context, "Order placed successfully!", Toast.LENGTH_LONG).show()
                cartItems = emptyList()
                currentScreen = "home"
            },
            currentTab = currentScreen,
            onTabSelected = { route ->
                currentScreen = route
            }
        )

        "favourites" -> HomeScreen(
            onProductClick = { product ->
                selectedProduct = product
                currentScreen = "details"
            },
            onAddToCart = { product ->
                onAddToCart(product, "M", 1)
            },
            currentScreen = currentScreen,
            onTabSelected = { route ->
                currentScreen = route
            }
        )

        "profile" -> LoginScreen(
            onSignupClick = { currentScreen = "signup" },
            onLoginSuccess = { currentScreen = "home" }
        )

        "details" -> DetailsScreen(
            product = selectedProduct,
            onBackClick = { currentScreen = "home" },
            onAddToCart = { prod, size, qty ->
                onAddToCart(prod, size, qty)
                currentScreen = "cart"
            }
        )
    }
}

@Composable
fun AuthScaffold(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .background(
                    brush = Brush.verticalGradient(listOf(Espresso, Mocha)),
                    shape = RoundedCornerShape(bottomStart = 64.dp, bottomEnd = 64.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "☕", fontSize = 44.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .offset(y = (-40).dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                content = content
            )
        }
    }
}

@Composable
fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Mocha) },
        trailingIcon = trailing,
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Mocha,
            focusedLabelColor = Mocha,
            cursorColor = Mocha,
            unfocusedBorderColor = Latte
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PrimaryButton(
    text: String,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !loading,
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Mocha)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun OtpInput(
    value: String,
    onValueChange: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    BasicTextField(
        value = value,
        onValueChange = {
            if (it.length <= 6 && it.all { c -> c.isDigit() }) onValueChange(it)
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.focusRequester(focusRequester),
        decorationBox = { innerTextField ->
            Box {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(6) { index ->
                        val char = value.getOrNull(index)?.toString() ?: ""
                        val isCurrent = index == value.length

                        Box(
                            modifier = Modifier
                                .size(width = 42.dp, height = 56.dp)
                                .background(Cream, RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) Mocha else Latte,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Espresso
                            )
                        }
                    }
                }
                Box(modifier = Modifier.matchParentSize().alpha(0f)) {
                    innerTextField()
                }
            }
        }
    )
}

@Composable
fun LoginScreen(
    onSignupClick: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current

    var email by remember { mutableStateOf(UserManager.getSavedEmail(context)) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AuthScaffold(
        title = "Welcome Back",
        subtitle = "Your coffee is waiting for you"
    ) {

        AuthField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address",
            icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            visualTransformation =
                if (showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailing = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "HIDE" else "SHOW", color = Mocha, fontSize = 12.sp)
                }
            }
        )

        Spacer(modifier = Modifier.height(26.dp))

        PrimaryButton(text = "LOGIN") {
            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(context, "Enter a valid email", Toast.LENGTH_SHORT).show()
            } else {
                if (UserManager.validateLogin(context, email, password)) {
                    Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                    onLoginSuccess()
                } else {
                    Toast.makeText(context, "Invalid email or password. Please sign up if you don't have an account.", Toast.LENGTH_LONG).show()
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onSignupClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Don't have an account? Sign Up", color = Mocha)
        }
    }
}

@Composable
fun SignupScreen(
    onLoginClick: () -> Unit,
    onOtpSent: (name: String, email: String, password: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    AuthScaffold(
        title = "Create Account",
        subtitle = "Join the coffee lovers club"
    ) {

        AuthField(
            value = name,
            onValueChange = { name = it },
            label = "Full Name",
            icon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address",
            icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthField(
            value = password,
            onValueChange = { password = it },
            label = "Password", // ===== CHANGED (was "Password (min 6 characters)") =====
            icon = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            visualTransformation =
                if (showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailing = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "HIDE" else "SHOW", color = Mocha, fontSize = 12.sp)
                }
            }
        )

        PasswordSuggestion(password) // ===== NEW: red/green password suggestion list =====

        Spacer(modifier = Modifier.height(26.dp))

        PrimaryButton(text = "SEND VERIFICATION CODE", loading = loading) {
            val cleanEmail = email.trim()

            when {
                name.isBlank() || cleanEmail.isBlank() || password.isBlank() ->
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()

                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                    Toast.makeText(context, "Enter a valid email", Toast.LENGTH_SHORT).show()

                !isPasswordValid(password) -> // ===== CHANGED (was password.length < 6) =====
                    Toast.makeText(context, "Please meet all password requirements", Toast.LENGTH_SHORT).show()

                else -> {
                    loading = true
                    scope.launch {
                        val (sent, resultMessage) = OtpManager.sendOtp(cleanEmail, name.trim())
                        loading = false
                        if (sent) {
                            Toast.makeText(
                                context,
                                "Verification code sent to $cleanEmail!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onOtpSent(name.trim(), cleanEmail, password)
                        } else {
                            Toast.makeText(
                                context,
                                "Email Failed:\n$resultMessage",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onLoginClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Already have an account? Login", color = Mocha)
        }
    }
}

@Composable
fun OtpScreen(
    name: String,
    email: String,
    password: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var otp by remember { mutableStateOf("") }
    var resending by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var timerKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(timerKey) {
        secondsLeft = 60
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    AuthScaffold(
        title = "Verify Email",
        subtitle = "Enter the 6 digit code we emailed you"
    ) {

        Text(
            text = "Code sent to",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = email,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OtpInput(value = otp, onValueChange = { otp = it })

        Spacer(modifier = Modifier.height(28.dp))

        PrimaryButton(text = "VERIFY") {
            if (otp.length < 6) {
                Toast.makeText(context, "Enter the 6 digit code", Toast.LENGTH_SHORT).show()
            } else if (OtpManager.verify(otp)) {
                UserManager.saveUser(context, name, email, password)
                Toast.makeText(context, "Email verified & account saved!", Toast.LENGTH_SHORT).show()
                onVerified()
            } else {
                Toast.makeText(context, "Wrong or expired code", Toast.LENGTH_SHORT).show()
                otp = ""
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            enabled = secondsLeft == 0 && !resending,
            onClick = {
                resending = true
                scope.launch {
                    val (sent, resultMessage) = OtpManager.sendOtp(email, name)
                    resending = false
                    if (sent) {
                        otp = ""
                        timerKey++
                        if (resultMessage.startsWith("DEV_OTP:")) {
                            val devOtp = resultMessage.removePrefix("DEV_OTP:").substringBefore(' ')
                            Toast.makeText(context, "New Verification Code: $devOtp", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "New code sent to $email", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Failed to send code:\n$resultMessage", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = if (secondsLeft > 0) "Resend code in ${secondsLeft}s" else "Resend code",
                color = Mocha
            )
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Wrong email? Go back", color = Color.Gray)
        }
    }
}

@Composable
fun VerifiedScreen(name: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🎉", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Welcome, $name!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Espresso
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your email is verified. Coffee menu coming next ☕",
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    MaterialTheme { LoginScreen(onSignupClick = {}, onLoginSuccess = {}) }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignupScreenPreview() {
    MaterialTheme { SignupScreen(onLoginClick = {}, onOtpSent = { _, _, _ -> }) }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OtpScreenPreview() {
    MaterialTheme {
        OtpScreen(name = "Sam", email = "sam@example.com", password = "password", onBack = {}, onVerified = {})
    }
}