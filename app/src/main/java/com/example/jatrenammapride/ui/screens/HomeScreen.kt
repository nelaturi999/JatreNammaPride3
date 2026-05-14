package com.example.jatrenammapride.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jatrenammapride.R

data class HomeMenuItem(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

@Composable
fun HomeScreen(navController: NavController) {

    val menuItems = listOf(
        HomeMenuItem(
            "Live Schedule",
            "schedule",
            Icons.Default.CalendarMonth,
            Color(0xFFFF6F00),
            Color(0xFFFFC107)
        ),
        HomeMenuItem(
            "Lost & Found",
            "lost",
            Icons.Default.Search,
            Color(0xFFD81B60),
            Color(0xFFFF80AB)
        ),
        HomeMenuItem(
            "Parking",
            "parking",
            Icons.Default.LocationOn,
            Color(0xFF00897B),
            Color(0xFF80CBC4)
        ),
        HomeMenuItem(
            "Stories",
            "stories",
            Icons.Default.Book,
            Color(0xFF5E35B1),
            Color(0xFFB39DDB)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF3E0),
                        Color(0xFFFFE0B2),
                        Color(0xFFFFF8E1)
                    )
                )
            )
            .padding(16.dp)
    ) {

        Text(
            text = "Jatre Namma Pride",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF7B1E1E)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "A Digital Guide for Village Fair",
            fontSize = 16.sp,
            color = Color(0xFF5D4037)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Box {
                Image(
                    painter = painterResource(id = R.drawable.banner),
                    contentDescription = "Jatre Banner",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xAA000000)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "🎉 Welcome to Jatre",
                        color = Color.White,
                        fontSize = 22.sp
                    )

                    Text(
                        text = "Schedule • Parking • Lost & Found • Stories",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Explore Services",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF6D1B1B)
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.height(350.dp)
        ) {
            items(menuItems) { item ->
                HomeAnimatedCard(
                    item = item,
                    onClick = {
                        navController.navigate(item.route)
                    }
                )
            }
        }
    }
}

@Composable
fun HomeAnimatedCard(
    item: HomeMenuItem,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(135.dp)
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            item.startColor,
                            item.endColor
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = Color.White,
                    modifier = Modifier.size(42.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    }
}