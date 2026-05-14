package com.example.jatrenammapride.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.jatrenammapride.R
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

data class ParkingZone(
    val id: String = "",
    val zone: String = "",
    val location: String = "",
    val capacity: String = "",
    val available: Boolean = false,
    val security: String = ""
)

fun generateQRCode(text: String): Bitmap {
    val size = 500
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size)

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix.get(x, y))
                    android.graphics.Color.BLACK
                else
                    android.graphics.Color.WHITE
            )
        }
    }

    return bitmap
}

@Composable
fun ParkingScreen() {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var message by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    var parkingZones by remember { mutableStateOf<List<ParkingZone>>(emptyList()) }

    var pendingDestination by remember { mutableStateOf("") }

    fun openMapsWithOrigin(destination: String, latitude: Double, longitude: Double) {
        val uri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1" +
                    "&origin=" + latitude + "," + longitude +
                    "&destination=" + Uri.encode(destination) +
                    "&travelmode=driving"
        )

        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")

        try {
            context.startActivity(intent)
            message = "Opening Maps from current location"
        } catch (e: Exception) {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            message = "Opening Maps"
        }
    }

    fun getCurrentLocationAndNavigate(destination: String) {
        if (destination.isBlank()) {
            message = "Destination not available"
            return
        }

        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (finePermission != PackageManager.PERMISSION_GRANTED &&
            coarsePermission != PackageManager.PERMISSION_GRANTED
        ) {
            pendingDestination = destination
            message = "Please allow location permission"
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    openMapsWithOrigin(
                        destination,
                        location.latitude,
                        location.longitude
                    )
                } else {
                    val uri = Uri.parse(
                        "https://www.google.com/maps/dir/?api=1" +
                                "&destination=" + Uri.encode(destination) +
                                "&travelmode=driving"
                    )

                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    intent.setPackage("com.google.android.apps.maps")

                    try {
                        context.startActivity(intent)
                        message = "Location not found, opening Maps"
                    } catch (e: Exception) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                }
            }
            .addOnFailureListener {
                message = "Unable to get current location"
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            if (pendingDestination.isNotBlank()) {
                getCurrentLocationAndNavigate(pendingDestination)
            }
        } else {
            message = "Location permission denied"
        }
    }

    fun openNavigation(destination: String) {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (finePermission == PackageManager.PERMISSION_GRANTED ||
            coarsePermission == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocationAndNavigate(destination)
        } else {
            pendingDestination = destination
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    DisposableEffect(Unit) {
        val listener = db.collection("parking")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    message = "Firebase error"
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    parkingZones = snapshot.documents.map { doc ->
                        ParkingZone(
                            id = doc.id,
                            zone = doc.getString("zone") ?: "",
                            location = doc.getString("location") ?: "",
                            capacity = doc.getString("capacity") ?: "",
                            available = doc.getBoolean("available") ?: false,
                            security = doc.getString("security") ?: ""
                        )
                    }
                }
            }

        onDispose {
            listener.remove()
        }
    }

    val filteredParkingZones = parkingZones.filter { zone ->
        zone.zone.contains(searchText, ignoreCase = true) ||
                zone.location.contains(searchText, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Text(
                text = "Parking & Safety",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Image(
                painter = painterResource(id = R.drawable.jatre1),
                contentDescription = "Festival",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }

        item {
            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                },
                label = {
                    Text("Search parking name or location")
                },
                placeholder = {
                    Text("Example: Marathahalli, Hoskote")
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (message.isNotEmpty()) {
            item {
                Text(text = message)
            }
        }

        item {
            Text(
                text = "Live Parking Zones",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (filteredParkingZones.isEmpty()) {
            item {
                Text(text = "No parking location found")
            }
        }

        items(filteredParkingZones) { zone ->

            val mapsUrl = remember(zone.location) {
                "https://www.google.com/maps/dir/?api=1" +
                        "&destination=" + Uri.encode(zone.location) +
                        "&travelmode=driving"
            }

            val qrBitmap = remember(zone.location) {
                generateQRCode(mapsUrl)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (zone.available)
                        androidx.compose.ui.graphics.Color(0xFFC8E6C9)
                    else
                        androidx.compose.ui.graphics.Color(0xFFFFCDD2)
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = zone.zone,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = zone.location)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Capacity: " + zone.capacity,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Security: " + zone.security,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (zone.available)
                            "Parking Available"
                        else
                            "Parking Full",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "Tap QR Code to open navigation")

                    Spacer(modifier = Modifier.height(8.dp))

                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Code for " + zone.zone,
                        modifier = Modifier
                            .size(180.dp)
                            .clickable {
                                openNavigation(zone.location)
                            }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            openNavigation(zone.location)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Navigate to " + zone.zone)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row {
                        Icon(Icons.Default.LocalHospital, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "First Aid Available Near Temple")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row {
                        Icon(Icons.Default.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Emergency Help: 108")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row {
                        Icon(Icons.Default.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Police Help: 100")
                    }
                }
            }
        }
    }
}