package com.example.jatrenammapride.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {

    object Home : BottomNavItem(
        "home",
        "Home",
        Icons.Default.Home
    )

    object Schedule : BottomNavItem(
        "schedule",
        "Schedule",
        Icons.Default.CalendarMonth
    )

    object Lost : BottomNavItem(
        "lost",
        "Lost",
        Icons.Default.Search
    )

    object Stories : BottomNavItem(
        "stories",
        "Stories",
        Icons.Default.Book
    )

}