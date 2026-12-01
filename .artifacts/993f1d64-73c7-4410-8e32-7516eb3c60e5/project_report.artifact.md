# Project Report: My Coffee Application

## Overview
**My Coffee Application** (`com.example.mycoffeeapplication`) is a feature-rich, modern Android mobile application built with Jetpack Compose, Material 3, and Kotlin Coroutines following MVVM (Model-View-ViewModel) architecture. It offers coffee ordering, user authentication, payment processing (including bKash and credit cards with OTP validation), location tracking, bookmarks, order history management, and local/remote synchronization.

---

## Technical Stack & Dependencies

- **Language:** Kotlin 2.0.21
- **Build System:** Gradle with Kotlin DSL (`build.gradle.kts`) & Version Catalogs (`libs.versions.toml`)
- **Android Gradle Plugin (AGP):** 9.3.3
- **Min SDK:** 24 | **Compile/Target SDK:** 37
- **UI Framework:** Jetpack Compose (BOM `2026.02.01`, Material 3, Material Icons Extended)
- **Local Persistence & Caching:** Room Database (`2.8.5`) with KSP (`2.0.21-1.0.28`), DataStore Preferences (`1.1.1`)
- **Backend & Auth:** Firebase BoM (`33.9.0`) (Firebase Auth, Firestore), Kotlinx Coroutines Play Services (`1.11.0`)
- **Security & Utilities:** AndroidX Security Crypto (`1.1.0`), Coroutines Test (`1.11.0`)

---

## Architecture & Project Structure

The project follows a clean MVVM structure categorized into data, domain/models, UI screens, viewmodels, navigation, and utilities:

### 1. Data Layer (`data/`)
- **Local (`data/local/`):**
  - Room Database (`AppDatabase.kt`), DAOs (`OrderDao.kt`, `UserDao.kt`), Entities (`Order.kt`, `OrderItem.kt`, `User.kt`, `OrderWithItems.kt`)
  - Managers & Preferences (`UserManager.kt`, `OtpManager.kt`, `UserPreferences.kt`)
- **Models (`data/model/`):**
  - Data classes for UI states (`AuthUiState`, `HomeUiState`), Coffee products (`Product`, `BeanWeight`, `CartItem`, `PaymentMethod`)
- **Remote (`data/remote/`):**
  - `FirestoreRepository.kt` for cloud Firestore integration
- **Repositories (`data/repository/`):**
  - `CartRepository.kt`, `OrderRepository.kt`, `PaymentOtpRepository.kt`, `PaymentRepository.kt`, `ProductRepository.kt`, `UserRepository.kt`
- **Source (`data/source/`):**
  - `StaticDataSource.kt` for mock/default coffee products and catalog data.

### 2. ViewModels (`viewmodel/`)
- `AuthViewModel`: Handles sign in, sign up, and session lifecycle.
- `HomeViewModel`: Manages coffee catalog, search, categories, and filtering.
- `CartViewModel`: Manages shopping cart items, quantities, and pricing calculations.
- `CardViewModel` & `PaymentViewModel` & `PaymentOtpViewModel`: Manages credit/debit cards, bKash payments, OTP flows, and checkout confirmation.
- `OrderViewModel` & `LocationViewModel` & `BookmarkViewModel` & `ProfileViewModel`: Manages user orders, store locations, bookmarked items, and profile settings.

### 3. UI & Design System (`ui/`)
- **Theme (`ui/theme/`):** Material 3 Color scheme (`Color.kt`), Typography (`Type.kt`), and Application Theme (`Theme.kt`).
- **Components (`ui/components/`):** Reusable design components (buttons, text fields, product cards, quantity selectors, top bars, bottom navigation bar, OTP inputs, credit card previews/helpers).
- **Screens (`ui/screens/`):**
  - **Auth:** Login, Signup, Welcome, OTP verification, Signup success (`WelcomeScreen`, `LoginScreen`, `SignupScreen`, `OtpScreen`, `SignupVerifiedScreen`).
  - **Home:** Home feed, search bar, category chips, filtered views (`HomeScreen`, `FilteredHomeScreen`, `CoffeeSearchBar`, `CategoryChip`, `ProductGrid`).
  - **Details:** Coffee detail view, filter bottom sheets (`DetailsScreen`, `FilterBottomSheetScreen`).
  - **Cart:** Full-featured cart management (`CartScreen`).
  - **Payment:** Comprehensive payment flows (Credit card entry, bKash number/PIN/OTP screens, method selector, payment loading, success screens).
  - **Orders & Profile & Location & Bookmark:** `OrdersScreen`, `ProfileScreen`, `LocationScreen`, `BookmarkScreen`.

### 4. Navigation (`navigation/`)
- `AppNavGraph.kt`: Centralized navigation graph defining routes (`Screen.kt`) and transitions between authentication, home, catalog, cart, payment, orders, and profile screens.

### 5. Utilities (`utils/`)
- Validators, formatters, currency calculators (`CardValidators.kt`, `CoffeePriceCalculator.kt`, `CurrencyFormatter.kt`, `InputValidator.kt`, `PasswordSecurity.kt`, `AppConstants.kt`).

---

## Summary of Key Features
1. **User Authentication:** Email/password sign-in and sign-up with OTP verification support.
2. **Coffee Catalog & Search:** Browse coffee products by category, filter by bean weight, search, and view detailed product info.
3. **Cart & Checkout:** Add items to cart, adjust quantities, calculate prices, and manage preferences.
4. **Secure Payment Gateways:** Support for multiple payment methods including credit/debit cards and bKash with multi-step OTP and PIN verification.
5. **Order Tracking & History:** View past orders and order items.
6. **Local Persistence & Cloud Sync:** Room DB + DataStore combined with Firebase Firestore repository support.
