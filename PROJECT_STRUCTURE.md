# My Coffee Application - Project Structure & Documentation

## 1. Project Overview
My Coffee Application is a premium coffee beans ordering mobile application tailored for coffee lovers in Bangladesh.
It is built with modern Kotlin and Jetpack Compose, offering a smooth, responsive, and intuitive shopping experience.

---

## 2. Architecture (MVVM)
The project follows the clean **MVVM (Model-View-ViewModel)** architectural pattern:
- **UI (Screens / Composables):** Displays data and captures user interactions.
- **ViewModel:** Manages UI state, handles user actions, and communicates with repositories.
- **Repository:** Acts as a single source of truth, fetching and persisting data (local storage & static data sources).
- **Data & Models:** Plain data classes and local data managers representing coffee products, cart items, and user sessions.

---

## 3. Sections & Folders

| Section / Folder | Main Files | Description |
| :--- | :--- | :--- |
| **`navigation/`** | `AppNavGraph.kt`, `Screen.kt` | Defines navigation routes and connects all app screens. |
| **`ui/components/navbar/`** | `BottomNavBar.kt` | The bottom navigation bar for switching between main tabs. |
| **`ui/components/common/`** | `ProductCard.kt`, `CoffeeSearchBar.kt`, `CategoryChip.kt`, `PriceText.kt`, `PrimaryButton.kt`, `AuthField.kt`, `AuthScaffold.kt`, `TopBar.kt`, `ProductGrid.kt`, `OtpInput.kt`, `PasswordSuggestion.kt` | Reusable UI components shared across multiple screens. |
| **`ui/screens/auth/`** | `LoginScreen.kt`, `SignupScreen.kt`, `OtpScreen.kt`, `WelcomeScreen.kt`, `SignupVerifiedScreen.kt` | User authentication, welcome onboarding, and verification screens. |
| **`ui/screens/home/`** | `HomeScreen.kt`, `FilteredHomeScreen.kt`, `FilterBottomSheetScreen.kt`, `HomeCategoryList.kt` | Home screen featuring product browsing, search, categories, and filters. |
| **`ui/screens/details/`** | `DetailsScreen.kt`, `DetailsTopBar.kt`, `WeightSelector.kt`, `QuantitySelector.kt` | Detailed view of a coffee product with weight and quantity options. |
| **`ui/screens/cart/`** | `CartScreen.kt` | Shopping cart screen displaying selected items, totals, and checkout. |
| **`ui/screens/bookmark/`** | `BookmarkScreen.kt` | Screen displaying user's favorite/bookmarked coffee beans. |
| **`ui/screens/location/`** | `LocationScreen.kt` | Screen for selecting and updating delivery addresses. |
| **`ui/screens/profile/`** | `ProfileScreen.kt`, `OrdersScreen.kt` | User profile information, settings, and order history. |
| **`ui/screens/payment/`** | `PaymentScreen.kt` | Payment method selection and checkout options. |
| **`viewmodel/`** | `AuthViewModel.kt`, `HomeViewModel.kt`, `CartViewModel.kt`, `ProfileViewModel.kt`, `LocationViewModel.kt`, `PaymentViewModel.kt` | Feature-specific ViewModels managing state and business logic. |
| **`data/`** | `Product.kt`, `CartItem.kt`, `User.kt`, `ProductRepository.kt`, `UserRepository.kt`, `UserManager.kt`, `StaticDataSource.kt` | Data models, local storage management, and repositories. |
| **`utils/`** | `CurrencyFormatter.kt`, `CoffeePriceCalculator.kt`, `InputValidator.kt`, `PasswordSecurity.kt`, `AppConstants.kt` | Helper functions for formatting prices (৳), validation, and security. |
| **`ui/theme/`** | `Color.kt`, `Theme.kt`, `Type.kt` | App theme definition including color palette, typography, and Material 3 styling. |

---

## 4. App Flow

1. **Welcome:** App opens on the welcome onboarding screen (`WelcomeScreen.kt`).
2. **Signup / Login:** User navigates to sign up (`SignupScreen.kt`) or log in (`LoginScreen.kt`).
3. **OTP Verification:** After signing up, user verifies their email via OTP (`OtpScreen.kt`).
4. **Home:** Upon successful login/verification, user enters the main home screen (`HomeScreen.kt`).
5. **Details:** Tapping on a coffee product opens the product details screen (`DetailsScreen.kt`).
6. **Cart:** Adding items to cart navigates to the shopping cart (`CartScreen.kt`).
7. **Payment:** Proceeding to checkout opens the payment screen (`PaymentScreen.kt`).
8. **Profile:** Users can manage their account, address, and view past orders in (`ProfileScreen.kt` and `OrdersScreen.kt`).

---

## 5. Key Features
- **Bangladeshi Pricing (৳):** Prices formatted in Taka with dynamic pricing based on bean weights.
- **Shopping Cart:** Add, remove, and update quantities of coffee items.
- **Bookmarks / Favorites:** Save and view favorite coffee beans.
- **Location Selection:** Set and save delivery addresses.
- **Profile & Orders:** View user details and order history.
- **Secure Authentication:** Saved account credentials with PBKDF2 password hashing.
- **Email OTP Verification:** Secure sign-up verification flow.

---

## 6. Where to Change What

| What you want to change | Where to look / edit |
| :--- | :--- |
| **Product prices & weights** | `data/model/Product.kt`, `data/repository/ProductRepository.kt`, or `utils/CoffeePriceCalculator.kt` |
| **Colors, fonts & theme** | `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt` |
| **Delivery locations / addresses** | `ui/screens/location/LocationScreen.kt` or `data/repository/UserRepository.kt` |
| **Login & Auth logic** | `data/repository/UserRepository.kt`, `viewmodel/AuthViewModel.kt`, `ui/screens/auth/LoginScreen.kt` |
| **Bottom Navigation Bar** | `ui/components/navbar/BottomNavBar.kt` |

---

## 7. Technologies Used
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose & Material 3
- **Architecture:** MVVM (Model-View-ViewModel)
- **Concurrency:** Kotlin Coroutines & StateFlow
- **Navigation:** Custom state-based navigation controller (`AppNavGraph.kt`)
- **Local Storage:** Android SharedPreferences
