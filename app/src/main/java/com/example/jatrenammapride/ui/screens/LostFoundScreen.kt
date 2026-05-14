package com.example.jatrenammapride.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

data class LostItem(
    val id: String = "",
    val item: String = "",
    val status: String = "Lost"
)

@Composable
fun LostFoundScreen() {

    val db = FirebaseFirestore.getInstance()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var itemName by remember { mutableStateOf("") }
    var lostItems by remember { mutableStateOf<List<LostItem>>(emptyList()) }

    DisposableEffect(Unit) {

        val listener = db.collection("lostfound")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Error loading lost items")
                    }
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    lostItems = snapshot.documents.map { doc ->
                        LostItem(
                            id = doc.id,
                            item = doc.getString("item") ?: "",
                            status = doc.getString("status") ?: "Lost"
                        )
                    }
                }
            }

        onDispose {
            listener.remove()
        }
    }

    val uniqueLostItems = lostItems.distinctBy {
        it.item.trim().lowercase()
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
                .padding(16.dp)
        ) {

            Text(
                text = "Lost & Found",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Enter lost item name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    val newItem = itemName.trim()

                    if (newItem.isEmpty()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please enter item name")
                        }
                        return@Button
                    }

                    val alreadyExists = lostItems.any {
                        it.item.trim().equals(newItem, ignoreCase = true)
                    }

                    if (alreadyExists) {
                        scope.launch {
                            snackbarHostState.showSnackbar("This item already exists")
                        }
                    } else {
                        val data = hashMapOf(
                            "item" to newItem,
                            "status" to "Lost"
                        )

                        db.collection("lostfound")
                            .add(data)
                            .addOnSuccessListener {
                                itemName = ""
                                scope.launch {
                                    snackbarHostState.showSnackbar("Lost item uploaded successfully")
                                }
                            }
                            .addOnFailureListener {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Failed to upload lost item")
                                }
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Upload Lost Item")
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(uniqueLostItems) { item ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = item.item,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(text = "Status: ${item.status}")

                            Spacer(modifier = Modifier.height(10.dp))

                            if (item.status != "Resolved") {

                                Button(
                                    onClick = {
                                        db.collection("lostfound")
                                            .document(item.id)
                                            .update("status", "Resolved")
                                            .addOnSuccessListener {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Item marked as resolved")
                                                }
                                            }
                                            .addOnFailureListener {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Failed to update item")
                                                }
                                            }
                                    }
                                ) {
                                    Text("Mark as Resolved")
                                }

                            } else {
                                Text("Resolved")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    db.collection("lostfound")
                                        .document(item.id)
                                        .delete()
                                        .addOnSuccessListener {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Lost item deleted")
                                            }
                                        }
                                        .addOnFailureListener {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Failed to delete item")
                                            }
                                        }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Delete Item")
                            }
                        }
                    }
                }
            }
        }
    }
}