package com.example.jatrenammapride.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.*
import com.example.jatrenammapride.ui.screens.*

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Schedule,
        BottomNavItem.Lost,
        BottomNavItem.Stories
    )

    Scaffold(

        bottomBar = {

            NavigationBar(
                containerColor = Color.White
            ) {

                val navBackStackEntry by navController.currentBackStackEntryAsState()

                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->

                    NavigationBarItem(

                        selected = currentRoute == item.route,

                        onClick = {
                            navController.navigate(item.route)
                        },

                        icon = {

                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )

                        },

                        label = {
                            Text(text = item.title)
                        }

                    )

                }

            }

        }

    ) { paddingValues ->

        NavHost(

            navController = navController,
            startDestination = "splash",

            modifier = Modifier.padding(paddingValues)

        ) {

            composable("splash") {
                SplashScreen(navController)
            }

            composable("home") {
                HomeScreen(navController)
            }

            composable("schedule") {
                LiveScheduleScreen()
            }

            composable("lost") {
                LostFoundScreen()
            }

            composable("parking") {
                ParkingScreen()
            }

            composable("stories") {
                StoriesScreen()
            }

        }

    }

}