// Bottom navigation bar component for app screens.
package com.example.mycoffeeapplication.ui.components.navbar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapplication.ui.theme.LightBrown

data class NavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun BottomNavBar(
    currentTab: String = "home",
    currentScreen: String? = null,
    cartCount: Int = 0,
    onTabSelected: (String) -> Unit = {}
) {
    val tab = currentScreen ?: currentTab
    val navItems = listOf(
        NavItem(title = "Home", route = "home", icon = Icons.Default.Home),
        NavItem(title = "Bookmark", route = "bookmark", icon = Icons.Default.Favorite),
        NavItem(title = "Cart", route = "cart", icon = Icons.Default.ShoppingCart),
        NavItem(title = "Profile", route = "profile", icon = Icons.Default.Person)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        navItems.forEach { item ->
            val isSelected = tab.equals(item.route, ignoreCase = true) ||
                    (tab.equals("favourites", ignoreCase = true) && item.route == "bookmark")

            NavigationBarItem(
                icon = {
                    if (item.route == "cart" && cartCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = Color.Red) {
                                    Text(text = "$cartCount", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = { Text(text = item.title) },
                onClick = { onTabSelected(item.route) },
                selected = isSelected,
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LightBrown,
                    selectedTextColor = LightBrown,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = LightBrown.copy(alpha = 0.15f)
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavBarPreview() {
    BottomNavBar(currentTab = "home", cartCount = 3)
}
