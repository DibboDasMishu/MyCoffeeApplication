# My Coffee Application ☕

A feature-rich, modern Android application built with **Jetpack Compose** and **Kotlin**, offering a premium coffee and cake ordering experience with secure authentication, dynamic cart pricing, and multiple simulated payment gateways (bKash, Card, and Cash on Delivery).

---

## ✨ Key Features

### 1. Authentication & Security
* **Secure Sign-up & Login:** Accounts are persisted locally using **Room Database**.
* **Password Hashing:** Passwords are hashed securely using **PBKDF2WithHmacSHA256** with 65,336 iterations and a 16-byte cryptographically secure random salt. Plaintext passwords are never stored or logged.
* **Email Normalization:** User emails are automatically normalized (`trim().lowercase()`) to prevent duplicate accounts and login mismatches.
* **Email OTP Verification:** Secure email verification powered by the **EmailJS API** during signup and card/payment flows.
* **Session Persistence:** Persistent user login state managed via **Jetpack DataStore Preferences**.

### 2. Product Catalog & Customization
* **Coffee Beans:** Available in multiple packaging sizes (**250 g**, **500 g**, **1 kg**) with dynamically calculated weights and pricing.
* **Gourmet Cakes:** Available in multiple weights/sizes (**1 lb**, **2 lb**, **3 lb**) with custom pricing options.
* **Product Details & Ratings:** Detailed descriptions, star ratings, review counts, and interactive quantity selectors.
* **Bookmarks:** Save and manage favorite coffee items and cakes.

### 3. Shopping Cart & Checkout
* **Dynamic Cart Management:** Add, update quantities, remove items, or clear the cart.
* **Transparent Pricing:** Real-time subtotal calculation, fixed ৳60 delivery charge, and Grand Total computation (`Subtotal + ৳60`).
* **Consistent Totals:** Grand totals match identically across the Cart, bKash, Card, and Payment Verification screens.

### 4. Comprehensive Payment Flow
* **bKash Mobile Banking:** 11-digit number validation, demo OTP generation, 5-digit PIN confirmation, and unique Transaction ID (`TXN...`) generation upon success.
* **Card Payment:** Debit/Credit card form with real-time validation (cardholder name, 16-digit card number with brand auto-detection for Visa/Mastercard, expiry date MM/YY formatting, secure CVC with visibility toggle), and email verification OTP flow.
* **Cash on Delivery (COD):** Order confirmation summary displaying delivery address, payment method, and total amount.

### 5. Modern UI / UX
* **Jetpack Compose & Material 3:** Built following modern Android UI guidelines.
* **Dark & Light Theme Support:** Adaptive color schemes across screens.
* **Edge-to-Edge Navigation:** Proper system inset handling (`navigationBarsPadding` and `imePadding`) ensuring navigation bars or buttons are never obscured behind phone navigation bars.

---

## 🛠️ Tech Stack & Architecture

* **Language:** Kotlin
* **UI Toolkit:** Jetpack Compose & Material 3
* **Architecture:** MVVM (Model-View-ViewModel) with unidirectional data flow (UDF) using `StateFlow` and `StateFlow` collection with lifecycle awareness.
* **Local Persistence:** 
  * **Room Database:** Relational storage for users (`UserDao`, `User`) and orders (`OrderDao`, `Order`, `OrderItem`).
  * **Jetpack DataStore:** Key-value storage for session flags, logged-in user details, cart items, and bookmarks.
* **Networking:** Native `HttpURLConnection` and `JSONObject` for communicating with the EmailJS REST API (`https://api.emailjs.com/api/v1.0/email/send`).

---

## 📂 Project Structure

```text
com.example.mycoffeeapplication/
├── data/
│   ├── local/         # Room Database, DAOs, Entities, UserManager, OtpManager, UserPreferences
│   ├── model/         # Data classes: CartItem, Product, ProductCategory, BeanWeight, PaymentMethod, User
│   ├── repository/    # CartRepository, OrderRepository, PaymentOtpRepository, UserRepository
│   └── source/        # StaticDataSource (delivery locations, cities)
├── navigation/        # AppNavGraph, Screen routing definitions
├── ui/
│   ├── components/    # Reusable UI components (TopBar, BottomNavBar, AuthField, PriceText, CreditCardPreview, etc.)
│   ├── screens/       # Feature screens:
│   │   ├── auth/      # LoginScreen, SignupScreen, OtpScreen, WelcomeScreen
│   │   ├── cart/      # CartScreen
│   │   ├── details/   # DetailsScreen, FilterBottomSheetScreen
│   │   ├── home/      # HomeScreen, FilteredHomeScreen, ProductGrid, CoffeeSearchBar
│   │   ├── location/  # LocationScreen
│   │   ├── orders/    # OrdersScreen
│   │   ├── payment/   # BkashNumberScreen, BkashOtpScreen, BkashPinScreen, CardDetailsScreen, PaymentMethodScreen, PaymentOtpScreen, PaymentSuccessScreen
│   │   └── profile/   # ProfileScreen
│   └── theme/         # Color, Theme, Type (Material 3)
└── utils/             # AppConstants, CardValidators, CoffeePriceCalculator, CurrencyFormatter, InputValidator, PasswordSecurity
```

---

## 🚀 Getting Started

1. **Clone the repository** or open the project folder in **Android Studio** (Koala or newer recommended).
2. **Sync Project with Gradle Files** to ensure all dependencies are downloaded and resolved.
3. **Run the App:** Connect an Android device or start an Android Emulator (API 24+) and click **Run** (`Shift + F10`) to launch the app.
