package com.example.jatrenammapride.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.jatrenammapride.R

@Composable
fun StoriesScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "Cultural Stories",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        StoryCard(
            image = R.drawable.jatre2,
            title = "Festival Fair",
            info = "This picture shows the colorful Jatre fair with stalls, lights, and visitors. It represents the festive atmosphere where people gather for shopping, food, and celebration."
        )

        StoryCard(
            image = R.drawable.jatre3,
            title = "Temple Celebration",
            info = "This image represents the temple side of the Jatre. Devotees visit the temple to offer prayers and take blessings from the village deity."
        )

        StoryCard(
            image = R.drawable.jatre4,
            title = "Rathotsava Tradition",
            info = "Rathotsava is one of the main events of the Jatre. People come together to pull the decorated chariot as a symbol of devotion and unity."
        )

        StoryCard(
            image = R.drawable.jatre5,
            title = "Poleramma Jatre",
            info = "Poleramma Jatre is celebrated in many villages to honor Goddess Poleramma. Devotees participate in traditional rituals, cultural activities, and prayers seeking protection and prosperity."
        )

        StoryCard(
            image = R.drawable.jatre6,
            title = "Village Gathering",
            info = "The Jatre brings people from nearby villages together. It strengthens social bonding and creates a joyful community environment."
        )

        StoryCard(
            image = R.drawable.jatre7,
            title = "Tirupati Jatre",
            info = "This picture represents the grand Tirupati Jatre celebration filled with lights, decorations, and huge crowds of devotees. The festival reflects devotion, spirituality, and South Indian cultural traditions."
        )
    }
}

@Composable
fun StoryCard(
    image: Int,
    title: String,
    info: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Image(
                painter = painterResource(id = image),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = info)
        }
    }
}