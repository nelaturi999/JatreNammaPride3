package com.example.jatrenammapride.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

data class ScheduleEvent(
    val id: String = "",
    val title: String = "",
    val time: String = "",
    val live: Boolean = false,
    val location: String = "",
    val date: String = ""
)

@Composable
fun LiveScheduleScreen() {

    val db = FirebaseFirestore.getInstance()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var events by remember { mutableStateOf<List<ScheduleEvent>>(emptyList()) }
    var statusMessage by remember { mutableStateOf("Loading schedule...") }

    var eventTitle by remember { mutableStateOf("") }
    var eventTime by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }
    var eventLocation by remember { mutableStateOf("") }
    var isLive by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = db.collection("schedule")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    statusMessage = "Firebase Error: ${error.message}"
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    events = snapshot.documents.mapNotNull { doc ->

                        val title = doc.getString("title") ?: return@mapNotNull null

                        if (title.isBlank()) return@mapNotNull null

                        ScheduleEvent(
                            id = doc.id,
                            title = title,
                            time = doc.getString("time") ?: "",
                            live = doc.getBoolean("live") ?: false,
                            location = doc.getString("location") ?: "",
                            date = doc.getString("date") ?: ""
                        )
                    }

                    statusMessage = "Loaded ${events.size} events"
                }
            }

        onDispose {
            listener.remove()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF3E0),
                            Color(0xFFFFF8E7)
                        )
                    )
                )
                .padding(16.dp)
        ) {

            Text(
                text = "🎉 Live Schedule",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF8B1E3F)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = statusMessage)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFE0B2)
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Add New Event",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = eventTitle,
                        onValueChange = { eventTitle = it },
                        label = { Text("Event title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = eventTime,
                        onValueChange = { eventTime = it },
                        label = { Text("Event time") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = eventDate,
                        onValueChange = { eventDate = it },
                        label = { Text("Event date") },
                        placeholder = { Text("Example: 11-05-2026") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = eventLocation,
                        onValueChange = { eventLocation = it },
                        label = { Text("Event location") },
                        placeholder = { Text("Example: Main Temple Road") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isLive,
                            onCheckedChange = { isLive = it }
                        )

                        Text(text = "Mark as Live Event")
                    }

                    Button(
                        onClick = {
                            if (eventTitle.isBlank() || eventTime.isBlank()) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Please enter event title and time")
                                }
                            } else {
                                db.collection("schedule").add(
                                    hashMapOf(
                                        "title" to eventTitle.trim(),
                                        "time" to eventTime.trim(),
                                        "date" to eventDate.trim(),
                                        "location" to eventLocation.trim(),
                                        "live" to isLive
                                    )
                                ).addOnSuccessListener {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Event uploaded successfully")
                                    }

                                    eventTitle = ""
                                    eventTime = ""
                                    eventDate = ""
                                    eventLocation = ""
                                    isLive = false
                                }.addOnFailureListener {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Failed to upload event")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE76F00)
                        )
                    ) {
                        Text("Upload Event")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(visible = events.isEmpty()) {
                Text(text = "No events found. Upload event or add documents in Firebase.")
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(events) { event ->

                    val scale by animateFloatAsState(
                        targetValue = if (event.live) 1.03f else 1f,
                        label = "eventScale"
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (event.live)
                                Color(0xFFFFD54F)
                            else
                                Color.White
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            if (event.live) {
                                Text(
                                    text = "🔴 LIVE NOW",
                                    color = Color.Red
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            Text(
                                text = "\uD83D\uDCE3 ${event.title}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (event.time.isNotBlank()) {
                                Text(text = "⏰ Time: ${event.time}")
                            }

                            if (event.date.isNotBlank()) {
                                Text(text = "📅 Date: ${event.date}")
                            }

                            if (event.location.isNotBlank()) {
                                Text(text = "📍 Location: ${event.location}")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = {
                                    db.collection("schedule")
                                        .document(event.id)
                                        .delete()
                                        .addOnSuccessListener {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Event deleted successfully")
                                            }
                                        }
                                        .addOnFailureListener {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Failed to delete event")
                                            }
                                        }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Delete Event")
                            }
                        }
                    }
                }
            }
        }
    }
}