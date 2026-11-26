// Card payment details screen with simple form, clean layout, and validation.
package com.example.mycoffeeapplication.ui.screens.payment

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycoffeeapplication.ui.theme.IvoryWhite
import com.example.mycoffeeapplication.ui.theme.LightBrown
import com.example.mycoffeeapplication.utils.CardValidators
import com.example.mycoffeeapplication.utils.formatTaka
import com.example.mycoffeeapplication.viewmodel.PaymentOtpViewModel
import com.example.mycoffeeapplication.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailsScreen(
    paymentViewModel: PaymentViewModel,
    orderTotal: Double,
    onBack: () -> Unit,
    onContinue: (last4: String, cardType: String) -> Unit,
    paymentOtpViewModel: PaymentOtpViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }

    var nameTouched by remember { mutableStateOf(false) }
    var numberTouched by remember { mutableStateOf(false) }
    var expiryTouched by remember { mutableStateOf(false) }
    var cvcTouched by remember { mutableStateOf(false) }

    var showCvc by remember { mutableStateOf(false) }

    val isSending by paymentOtpViewModel.isSending.collectAsStateWithLifecycle()

    val problem = CardValidators.firstProblem(name, cardNumber, expiry, cvc)
    val formValid = problem == null

    val isNameValid = CardValidators.isNameValid(name)
    val isNumberValid = CardValidators.isCardNumberValid(cardNumber)
    val isExpiryValid = CardValidators.isExpiryValid(expiry)
    val isCvcValid = CardValidators.isCvcValid(cvc)

    val showNameError = nameTouched && !isNameValid
    val showNumberError = numberTouched && !isNumberValid
    val showExpiryError = expiryTouched && !isExpiryValid
    val showCvcError = cvcTouched && !isCvcValid

    val cardType = CardValidators.cardType(cardNumber)
    val last4 = if (cardNumber.filter { it.isDigit() }.length >= 4) {
        cardNumber.filter { it.isDigit() }.takeLast(4)
    } else {
        "4242"
    }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()

    val containerColor = if (isDark) Color(0xFF2B1A12) else Color.White
    val textColor = if (isDark) Color.White else Color.DarkGray
    val labelColor = if (isDark) Color.LightGray else Color.Gray
    val placeholderColor = if (isDark) Color.Gray.copy(alpha = 0.7f) else Color.Gray

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = textColor,
        unfocusedTextColor = textColor,
        focusedContainerColor = containerColor,
        unfocusedContainerColor = containerColor,
        focusedBorderColor = LightBrown,
        unfocusedBorderColor = if (isDark) Color.Gray.copy(alpha = 0.5f) else Color.LightGray,
        cursorColor = LightBrown,
        focusedLabelColor = LightBrown,
        unfocusedLabelColor = labelColor,
        focusedPlaceholderColor = placeholderColor,
        unfocusedPlaceholderColor = placeholderColor
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Card Payment", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = textColor) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = if (isDark) Color(0xFF1E1E1E) else Color.White)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (isDark) Color(0xFF1E1E1E) else Color.White,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (formValid && !isSending) {
                                paymentViewModel.setCardInfo(last4, cardType)
                                paymentOtpViewModel.sendCode(formatTaka(orderTotal.toInt()))
                                onContinue(last4, cardType)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightBrown,
                            disabledContainerColor = Color.Gray.copy(alpha = 0.4f),
                            contentColor = IvoryWhite,
                            disabledContentColor = Color.White
                        ),
                        enabled = formValid && !isSending
                    ) {
                        Text(
                            text = if (isSending) "Sending..." else "Continue",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (problem != null) {
                        Text(
                            text = problem,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = "A verification code will be sent to your email",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        },
        containerColor = if (isDark) Color(0xFF121212) else Color(0xFFFAFAFA)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Demo payment - no real money is charged",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E1E1E) else Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Total Order Amount", fontSize = 14.sp, color = labelColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTaka(orderTotal.toInt()),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 1. Cardholder Name
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Cardholder Name") },
                    placeholder = { Text("John Doe") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = LightBrown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (!it.isFocused) nameTouched = true },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        autoCorrectEnabled = false,
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    isError = showNameError,
                    colors = textFieldColors
                )
                if (showNameError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter valid name",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // 2. Card Number
            Column {
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { input ->
                        cardNumber = CardValidators.formatCardNumber(input)
                    },
                    label = { Text("Card Number") },
                    placeholder = { Text("4242 4242 4242 4242") },
                    leadingIcon = { Icon(imageVector = Icons.Default.CreditCard, contentDescription = null, tint = LightBrown) },
                    trailingIcon = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            if (cardType == "Visa" || cardType == "Mastercard") {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LightBrown.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = cardType,
                                        color = LightBrown,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (isNumberValid) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = "Valid", tint = Color(0xFF4CAF50))
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (!it.isFocused) numberTouched = true },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    isError = showNumberError,
                    colors = textFieldColors
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Test card: 4242 4242 4242 4242",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(start = 4.dp)
                )
                if (showNumberError) {
                    Spacer(modifier = Modifier.height(2.dp))
                    val digits = cardNumber.filter { it.isDigit() }
                    val numErrorText = if (digits.length < 16) "Enter 16 digits" else "Card number is not valid"
                    Text(
                        text = numErrorText,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // 3. Expiry Date and CVC (Side by Side)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = expiry,
                        onValueChange = { input ->
                            expiry = CardValidators.formatExpiry(input)
                        },
                        label = { Text("Expiry (MM/YY)") },
                        placeholder = { Text("MM/YY") },
                        leadingIcon = { Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = LightBrown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (!it.isFocused) expiryTouched = true },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        isError = showExpiryError,
                        colors = textFieldColors
                    )
                    if (showExpiryError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Invalid expiry date",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = cvc,
                        onValueChange = { input ->
                            cvc = input.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("CVC") },
                        placeholder = { Text("123") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = LightBrown) },
                        trailingIcon = {
                            IconButton(onClick = { showCvc = !showCvc }) {
                                Icon(
                                    imageVector = if (showCvc) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle CVC",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (!it.isFocused) cvcTouched = true },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        visualTransformation = if (showCvc) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        isError = showCvcError,
                        colors = textFieldColors
                    )
                    if (showCvcError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "3 digits",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
