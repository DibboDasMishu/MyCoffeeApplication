# Project Defense & Viva Study Report: My Coffee Application

This comprehensive study report provides a detailed breakdown of the codebase for **My Coffee Application**, tailored for project defense, viva voce examination, and architectural review.

---

## 1. Project Overview & Tech Stack (from `build.gradle`)

The application is built using modern native Android development standards with Jetpack libraries and Kotlin. Below is the list of major dependencies and their exact roles:

*   **Jetpack Compose (BOM `2026.02.01`, Material 3):** Declarative UI framework used to build all screens, components, animations, and themes without imperative XML layouts.
*   **Kotlin Coroutines & Flow (`kotlinx-coroutines-android` `1.11.0`):** Handles asynchronous programming, background operations, and reactive state streaming (`StateFlow`) across ViewModels and repositories.
*   **Jetpack Lifecycle & ViewModel (`lifecycle-viewmodel-compose` `2.11.0`):** Survives configuration changes and manages UI-related state reactively in lifecycle-aware coroutine scopes.
*   **Android Room (`2.8.5` with KSP):** Local SQLite relational database storing structured user data, orders, and order items with compile-time query verification.
*   **Jetpack DataStore Preferences (`1.1.1`):** Lightweight key-value persistence engine used for storing user session state (`is_logged_in`, email, name), shopping cart serialization strings, and bookmarks.
*   **Jetpack Security Crypto (`1.1.0`):** Provides encrypted shared preferences for secure credential handling.
*   **Firebase BOM (`33.9.0`), Auth KTX, & Firestore KTX:** Cloud backend services providing anonymous authentication for cloud database connectivity and Firestore document synchronization for user profiles and orders.

---

## 2. Folder & File Map

The codebase is organized into clean architectural layers under `com.example.mycoffeeapplication`:

*   **`MainActivity.kt`:** Root activity initializing edge-to-edge display, Firebase anonymous authentication, and the Compose navigation graph.
*   **`data/local/`:** Room database schema & preferences
    *   `AppDatabase.kt`: Room database singleton builder with version 2 and destructive migration fallback.
    *   `Order.kt` & `OrderItem.kt`: Room entities representing placed orders and their line items with foreign key cascading.
    *   `OrderDao.kt` & `UserDao.kt`: Data Access Objects defining SQL queries and transactions (`@Transaction`, `@Insert`, `@Query`).
    *   `User.kt`: Room entity for local user credentials (`email`, `name`, `passwordHash`).
    *   `UserPreferences.kt`: DataStore manager handling session flags, saved profile fields, bookmarks, and cart string persistence.
    *   `OtpManager.kt`: Generates and verifies OTP codes for registration/authentication.
*   **`data/model/`:** Plain Kotlin data classes representing UI state and domain models (`AuthUiState`, `CartItem`, `Product`, `PaymentMethod`, etc.).
*   **`data/remote/`:** Cloud connectivity (`FirestoreRepository.kt`) managing remote document writes to Firebase Firestore collections (`users`, `orders`).
*   **`data/repository/`:** Business logic & data mediation layers
    *   `CartRepository.kt`: Manages cart items, quantity adjustments, and DataStore string persistence.
    *   `OrderRepository.kt`: Coordinates Room database transactions for orders and triggers asynchronous Firestore synchronization.
    *   `UserRepository.kt`: Handles user registration, salted password hashing verification, login validation, and profile updates.
    *   `ProductRepository.kt` & `PaymentOtpRepository.kt`: Provide static product catalogs and payment verification flows.
*   **`navigation/`:** Routing infrastructure (`AppNavGraph.kt`, `Screen.kt`) defining all Compose navigation routes.
*   **`ui/components/`:** Reusable design system components (buttons, text fields, cards, top bars, bottom navigation bar, payment card previews).
*   **`ui/screens/`:** Feature screen composables (`auth`, `bookmark`, `cart`, `details`, `home`, `location`, `orders`, `payment`, `profile`).
*   **`utils/`:** Helper utilities for validation (`InputValidator.kt`, `CardValidators.kt`), price calculation (`CoffeePriceCalculator.kt`), currency formatting, and password security (`PasswordSecurity.kt`).
*   **`viewmodel/`:** Stateholders (`AuthViewModel`, `CartViewModel`, `PaymentViewModel`, `HomeViewModel`, `OrderViewModel`, etc.) exposing `StateFlow` to Compose UI.

---

## 3. Architecture & Data Flow

### Architecture Pattern
The project strictly follows the **MVVM (Model-View-ViewModel)** architecture combined with the **Repository Pattern**:
1. **View (Jetpack Compose UI):** Observes `StateFlow` from ViewModels and renders UI reactively. User interactions trigger ViewModel actions.
2. **ViewModel (`AndroidViewModel`):** Holds UI state, handles business logic, and invokes repositories. Survives configuration changes.
3. **Repository Layer:** Single source of truth abstracting data sources (Room SQLite, DataStore, Firebase Firestore).
4. **Data Sources:** Local Room database, DataStore preferences, and Firebase Firestore cloud store.

### Step-by-Step Data Flow Traces

#### a) User Login / Registration
1. User enters email and password in `LoginScreen` or `SignupScreen`.
2. `AuthViewModel` calls `UserRepository.validateLoginWithDetails()` or `saveUser()`.
3. `UserRepository` checks Room via `UserDao.getUserByEmail()`. For registration, `PasswordSecurity` generates a salted SHA hash stored as `salt:hash`.
4. Upon successful validation, `UserPreferences` saves `is_logged_in = true`, email, and name in DataStore.
5. `AuthViewModel` updates `AuthUiState`, and `AppNavGraph` automatically navigates the user to the Home screen.
6. In parallel, `FirestoreRepository.saveUser()` updates the user document in the remote Firestore `users` collection.

#### b) Loading Products onto the Screen
1. `HomeViewModel` initializes and requests product data from `ProductRepository` / `StaticDataSource`.
2. Products are mapped into `HomeUiState` and exposed via `StateFlow`.
3. `HomeScreen` and `ProductGrid` collect the flow and render `ProductCard` items lazily using Jetpack Compose `LazyVerticalGrid`.

#### c) Adding an Item to the Cart (Room & DataStore Cart Flow)
1. User selects options (e.g., Bean weight `250g`, quantity `2`) on `DetailsScreen` and taps "Add to Cart".
2. `CartViewModel` invokes `CartRepository.addToCart(...)`.
3. `CartRepository` updates an in-memory `MutableStateFlow<List<CartItem>>`.
4. It simultaneously serializes the cart items into a delimited string format (`productId:optionLabel:quantity;...`) and saves it persistently to Jetpack DataStore (`UserPreferences.CART_DATA`).

#### d) Placing an Order at Checkout (Room Database & Firebase Firestore Write Flow)
1. User completes payment steps in `PaymentViewModel` (e.g., bKash OTP/PIN verification or card payment).
2. `OrderRepository.saveOrder(...)` is invoked with order details and cart items.
3. **Room Database Transaction (`database.withTransaction`):**
   - Inserts an `Order` record into the `orders` table, returning the auto-generated primary key ID.
   - Maps `CartItem` list into `OrderItem` entities linked via `orderId`.
   - Inserts the `OrderItem` list into the `order_items` table using `orderDao.insertOrderItems()`.
4. **Cloud Firestore Sync (`Dispatchers.IO + NonCancellable`):**
   - `FirestoreRepository.saveOrder()` uploads the order record and nested items array to the Firestore `orders` collection with document ID `${order.id}_${order.transactionId}`.

---

## 4. Database Schemas (Room & Firestore)

### Local Room Database (`AppDatabase`, version 2)

#### Table `users`
*   `email` (TEXT, `@PrimaryKey`): User's normalized email address.
*   `name` (TEXT): User's display name.
*   `passwordHash` (TEXT): Combined cryptographic salt and hash (`salt:hash`).

#### Table `orders`
*   `id` (INTEGER, `@PrimaryKey(autoGenerate = true)`): Unique local order ID.
*   `userEmail` (TEXT): Email of the customer who placed the order.
*   `totalAmount` (REAL): Total calculated price including delivery.
*   `paymentMethod` (TEXT): Payment mode used (e.g., "bKash", "Credit Card").
*   `transactionId` (TEXT): Unique transaction reference string.
*   `status` (TEXT): Order status (e.g., "Paid", "Cash on Delivery").
*   `deliveryAddress` (TEXT): Shipping address.
*   `createdAt` (INTEGER): Timestamp in milliseconds (`System.currentTimeMillis()`).

#### Table `order_items`
*   `id` (INTEGER, `@PrimaryKey(autoGenerate = true)`): Item identifier.
*   `orderId` (INTEGER): Foreign key referencing `orders(id)` with `CASCADE` deletion.
*   `productName` (TEXT): Name of the coffee product.
*   `weight` (TEXT): Selected weight or option label.
*   `quantity` (INTEGER): Number of units ordered.
*   `unitPrice` (REAL): Price per unit.
*   `totalPrice` (REAL): Line total (`unitPrice * quantity`).

> **Relation (`OrderWithItems`):** Combines `Order` with `List<OrderItem>` using `@Relation(parentColumn = "id", entityColumn = "orderId")` and `@Transaction`.

---

### Firebase Firestore Collections

#### Collection `users`
*   **Document ID:** Normalized user email (e.g., `john@example.com`)
*   **Fields:**
    *   `email` (String)
    *   `name` (String)
    *   `address` (String)
    *   `updatedAt` (ServerTimestamp)

#### Collection `orders`
*   **Document ID:** `${order.id}_${order.transactionId}` (e.g., `12_TXN8F3A`)
*   **Fields:**
    *   `orderId` (String)
    *   `roomOrderId` (Long)
    *   `userEmail` (String)
    *   `totalAmount` (Double)
    *   `paymentMethod` (String)
    *   `transactionId` (String)
    *   `status` (String)
    *   `deliveryAddress` (String)
    *   `createdAt` (Long)
    *   `items` (Array of Maps):
        *   `productName` (String)
        *   `weight` (String)
        *   `quantity` (Int)
        *   `unitPrice` (Double)
        *   `totalPrice` (Double)

---

## 5. Key Functions & Logic to Memorize

### 1. `UserRepository#saveUser` (`UserRepository.kt`)
*   **What it does:** Registers a new user by checking for duplicates, hashing their password with a secure salt, inserting the user record into Room, initializing DataStore session state, and syncing user details to Firestore.
*   **Line-by-line explanation:**
    1. Normalizes the email (`trim().lowercase()`).
    2. Checks `userDao.getUserByEmail(normEmail)` to prevent duplicate registrations.
    3. Calls `hashPassword(trimmedPass)` from `PasswordSecurity` to generate a cryptographic salt and hash.
    4. Constructs a `User` entity and inserts it via `userDao.insertUser()`.
    5. Updates session preferences via `userPreferences.setLoggedIn()`.
    6. Triggers a background sync call to `FirestoreRepository.saveUser()`.

### 2. `OrderRepository#saveOrder` (`OrderRepository.kt`)
*   **What it does:** Atomically saves a new order and its line items to the local Room database inside a transaction, then uploads the order to Firestore.
*   **Line-by-line explanation:**
    1. Enters a Room transaction block (`database.withTransaction`).
    2. Instantiates an `Order` object and inserts it via `orderDao.insertOrder(order)`, yielding the auto-generated row ID.
    3. Maps each `CartItem` to an `OrderItem` entity populated with the generated `orderId`.
    4. Inserts all order items in bulk via `orderDao.insertOrderItems()`.
    5. Launches a coroutine on `Dispatchers.IO + NonCancellable` to execute `FirestoreRepository.saveOrder()`, ensuring cloud upload isn't cancelled if the user navigates away.

### 3. `CartRepository#parseCartString` & `addToCart` (`CartRepository.kt`)
*   **What it does:** Parses serialized cart strings from DataStore into structured `CartItem` objects upon app startup, and updates the cart state reactively when items are added.
*   **Line-by-line explanation:**
    1. Reads saved cart string from DataStore `userPreferences.cartData` during `init`.
    2. Splits the string by `;` and `:` to extract product ID, option/weight token, and quantity.
    3. Matches product IDs against `ProductRepository` catalog and instantiates `CartItem` objects into `_cartItems`.
    4. `addToCart` checks if an item with the same product ID and option label already exists; if so, increments quantity, otherwise appends a new item.
    5. Calls `persistCart()` to serialize the updated list back into DataStore preferences.

### 4. `PaymentViewModel#generateAndSendOtp` & `verifyOtpAndProceed` (`PaymentViewModel.kt`)
*   **What it does:** Simulates a secure mobile banking payment (bKash) flow with number validation, 6-digit OTP generation, 3-attempt failure protection, and PIN confirmation.
*   **Line-by-line explanation:**
    1. Validates that the bKash number is 11 digits and starts with `01`.
    2. Generates a random 6-digit OTP code (`%06d`.format(Random.nextInt(0, 1000000))) and updates UI state to `PaymentStep.BKASH_OTP`.
    3. `verifyOtpAndProceed()` compares user input against the generated OTP.
    4. If incorrect, increments `_otpAttempts`. If attempts reach 3, resets the flow; otherwise, shows remaining attempts.
    5. If correct, transitions step to `PaymentStep.BKASH_PIN`.

### 5. `AppNavGraph` (`AppNavGraph.kt`)
*   **What it does:** The central Jetpack Compose navigation controller defining all navigation routes, screen transitions, and argument passing between Auth, Home, Details, Cart, Payment, and Orders.
*   **Line-by-line explanation:**
    1. Initializes `rememberNavController()` and sets up the root `NavHost`.
    2. Defines routes corresponding to `Screen` constants (e.g., `Screen.Login.route`, `Screen.Home.route`, `Screen.Cart.route`).
    3. Attaches ViewModels (`AuthViewModel`, `CartViewModel`, `PaymentViewModel`, etc.) to respective screen composables.
    4. Handles deep linking and argument passing (such as product ID passed to `DetailsScreen`).

---

## 6. 10 Likely Teacher Viva Questions & Answers (Tailored to My Code)

### Q1: Why did you use Room Database instead of just keeping everything in Firebase Firestore?
**Answer:** Room provides robust local relational persistence (`AppDatabase`, `orders`, `order_items`) that allows the app to function offline, execute ACID-compliant database transactions (`database.withTransaction`), and query user orders instantly via reactive `Flow<List<OrderWithItems>>` without network latency. Firestore is used as a cloud backup and synchronization layer (`FirestoreRepository`), ensuring data persistence across devices while Room powers the core local experience.

### Q2: Explain how password security is implemented during user signup and login.
**Answer:** In `UserRepository.kt` and `PasswordSecurity.kt`, passwords are never stored in plaintext. When a user registers (`saveUser`), `PasswordSecurity` generates a cryptographically secure random salt and combines it with the password using hashing. The stored string in the Room `users` table has the format `salt:hash`. During login (`validateLoginWithDetails`), the entered password is re-hashed using the stored salt and compared securely against the stored hash to prevent rainbow table attacks.

### Q3: How does the shopping cart persist when the app is closed or restarted?
**Answer:** The shopping cart is managed by `CartRepository.kt` and backed by Jetpack DataStore Preferences (`UserPreferences.kt`). Whenever items are added, updated, or removed, `CartRepository` serializes the cart items into a compact delimited string format (`productId:optionLabel:quantity;...`) and stores it asynchronously in DataStore (`CART_DATA`). When the app restarts, the repository's `init` block reads this string and parses it back into structured `CartItem` objects.

### Q4: What happens if a user loses internet connection while placing an order at checkout?
**Answer:** The order placement is designed to be locally first and robust. In `OrderRepository.kt`, the local Room database transaction (`database.withTransaction`) executes first to save the order and order items securely on the device. Once successful, the app attempts to sync the order to Firebase Firestore inside a `Dispatchers.IO + NonCancellable` block. If the network is down, the local order is preserved, and the user's purchase is safely recorded locally.

### Q5: How do you prevent memory leaks when synchronizing data with Firebase Firestore in ViewModels or Repositories?
**Answer:** Firestore operations in `FirestoreRepository.kt` and `OrderRepository.kt` are executed using `Dispatchers.IO` combined with `NonCancellable` where appropriate to ensure critical persistence tasks finish. Furthermore, coroutines launched in ViewModels use `viewModelScope`, which automatically cancels all running coroutines when the ViewModel is cleared (i.e., when the associated screen or activity is destroyed).

### Q6: How does Jetpack Compose handle UI state reactivity in your screens, such as `HomeViewModel` or `PaymentViewModel`?
**Answer:** The app follows Unidirectional Data Flow (UDF) using Kotlin `StateFlow` and `MutableStateFlow`. ViewModels expose read-only `StateFlow` properties (e.g., `val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()`). Compose screens collect these flows using `.collectAsStateWithLifecycle()`, which ensures that the UI recomposes automatically whenever state updates and pauses collection when the app goes into the background, saving CPU and battery.

### Q7: Explain the foreign key relationship between `Order` and `OrderItem` in your Room database.
**Answer:** In `OrderItem.kt`, a foreign key constraint is defined linking `orderId` to the `id` column of the `Order` entity (`orders` table) with `onDelete = ForeignKey.CASCADE`. This guarantees relational integrity: if an order is deleted, all associated order items are automatically deleted by SQLite, preventing orphaned records. The relationship is queried cleanly using Room's `@Relation` annotation in `OrderWithItems.kt`.

### Q8: How is the simulated bKash payment flow structured in `PaymentViewModel`?
**Answer:** The payment flow is modeled as a state machine using `PaymentStep` enum in `PaymentViewModel.kt` (`METHOD_SELECTION`, `BKASH_NUMBER`, `BKASH_OTP`, `BKASH_PIN`, `LOADING`, `SUCCESS`). The user enters an 11-digit number, triggers a generated 6-digit OTP (`generateAndSendOtp`), validates input with a 3-attempt lockout security check (`_otpAttempts`), enters a 5-digit PIN, and finally generates a unique transaction ID (`TXN...`) upon success before saving the order.

### Q9: Why did you choose Jetpack DataStore over traditional SharedPreferences?
**Answer:** Jetpack DataStore uses Kotlin Coroutines and `Flow` (`UserPreferences.kt`) to store data asynchronously with transactional consistency. Unlike traditional `SharedPreferences`, which can block the UI thread during disk I/O and lack exception safety, DataStore is safe against data corruption and integrates seamlessly with modern reactive Android architecture.

### Q10: How are configuration changes (like screen rotation) handled across your ViewModels and screens?
**Answer:** All business logic and UI state are stored inside `AndroidViewModel` or `ViewModel` instances (e.g., `AuthViewModel`, `CartViewModel`, `PaymentViewModel`). Because ViewModels survive configuration changes (such as device rotation), the UI state is preserved automatically without needing manual `onSaveInstanceState()` boilerplate, and composables simply re-collect the current `StateFlow` values upon recreation.
