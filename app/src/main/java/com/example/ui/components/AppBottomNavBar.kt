package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMadrasaColors
import com.example.ui.theme.LuxuryBrightGold
import com.example.ui.theme.LuxuryCreamWhite
import com.example.ui.theme.LuxuryForestGreen
import com.example.ui.theme.LuxuryGold

enum class AppScreen(
    val titleBengali: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("হোম", Icons.Filled.Home, Icons.Outlined.Home),
    MEMBERS("সদস্য", Icons.Filled.People, Icons.Outlined.People),
    DUES("চাঁদা", Icons.Filled.Payments, Icons.Outlined.Payments),
    EXPENSES("ব্যয় ও রিপোর্ট", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NOTICES("নোটিশ ও প্রকল্প", Icons.Filled.Campaign, Icons.Outlined.Campaign)
}

@Composable
fun AppBottomNavBar(
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val madrasaColors = LocalMadrasaColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = madrasaColors.navBarBg,
        shadowElevation = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle top golden glow hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                LuxuryGold.copy(alpha = 0.65f),
                                LuxuryBrightGold.copy(alpha = 0.9f),
                                LuxuryGold.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = Color.Transparent,
                contentColor = LuxuryCreamWhite,
                tonalElevation = 0.dp
            ) {
                AppScreen.values().forEach { screen ->
                    val isSelected = currentScreen == screen
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onScreenSelected(screen) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.titleBengali,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = screen.titleBengali,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = LuxuryForestGreen,
                            selectedTextColor = LuxuryBrightGold,
                            indicatorColor = LuxuryBrightGold,
                            unselectedIconColor = LuxuryCreamWhite.copy(alpha = 0.78f),
                            unselectedTextColor = LuxuryCreamWhite.copy(alpha = 0.78f)
                        )
                    )
                }
            }
        }
    }
}
