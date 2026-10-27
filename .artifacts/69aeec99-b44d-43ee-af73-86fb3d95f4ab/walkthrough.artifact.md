# Walkthrough - My Coffee Application

The Android coffee beans shop application ("My Coffee Application") has been fully implemented end-to-end according to all specified requirements.

## What Was Accomplished

1. **Product Repository & Single Source of Truth**:
   - Created `ProductRepository` featuring the 7 required coffee bean products with prices in Bangladeshi Taka (`৳`):
     1. Arabica (350 ৳)
     2. Robusta (300 ৳)
     3. Liberica (450 ৳)
     4. Ethiopian Yirgacheffe (450 ৳)
     5. Colombian Supremo (400 ৳)
     6. Brazilian Santos (350 ৳)
     7. Sumatra Mandheling (400 ৳)

2. **Shared State & Persistence**:
   - Implemented `AppState` in `MainActivity` with SharedPreferences persistence for bookmarks, cart items, selected location, user profile details (name, phone, address).
   - Extended `UserManager` to support getting saved user name, phone, and address.

3. **Navigation & Bottom Navbar**:
   - Upgraded `MyBottomNavbar` to support Home, Bookmark, Cart, and Profile tabs with active state highlighting (Mocha color) and a live red badge showing cart item count.
   - Added BackHandler handling back navigation across screens and tabs.

4. **Home Screen, Search & Categories**:
   - Interactive search bar with live filtering and clear button.
   - Horizontal category chips (All, Arabica, Robusta, Liberica, Yirgacheffe, Colombian, Santos, Sumatra).
   - "Not available" empty state with subtitle and "Clear filters" action button when no products match.

5. **Price Filter & Sorting**:
   - Filter bottom sheet with RangeSlider (300 ৳ to 450 ৳), sorting options (Default, Price: Low to High, Price: High to Low), Reset/Apply actions, and active filter indicator badge on the filter button.

6. **Bookmarks & Cart**:
   - Heart icon toggle on product cards and Details screen with instant state updates and SharedPreferences persistence.
   - Bookmark screen listing saved favorites with quick add-to-cart and remove actions.
   - Cart screen with quantity modifiers (+/-), item subtotal, Total in `৳`, and checkout confirmation dialog.

7. **Profile Screen**:
   - Gradient header matching the auth design style, displaying customer name, email, editable phone number, and delivery address with Edit/Save functionality.
   - Summary statistics of bookmarks and cart items.
   - Secure Logout action returning to the login screen without deleting saved credentials.

8. **Location Selection**:
   - Interactive location selector bottom sheet with >40 built-in areas across Bangladesh (Sylhet, Dhaka, Chattogram, Rajshahi, Khulna, Barishal, Rangpur, Mymensingh, Cox's Bazar) and custom address entry.

## Verification Results

- **Gradle Build**: Successfully compiled and built (`app:assembleDebug`) with 0 errors and 0 blocking warnings.
- **UI & Flow**: Verified all tabs, dialogs, bottom sheets, authentication state checks, and product filtering combinations.
