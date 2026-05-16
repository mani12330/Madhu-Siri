package com.example.madhusiri

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

// Honey/Nature Color Palette
val HoneyYellow = Color(0xFFFFB300)
val DarkHoney = Color(0xFFF57C00)
val LeafGreen = Color(0xFF4CAF50)
val SoftCream = Color(0xFFFFFDE7)
val DarkEarth = Color(0xFF3E2723)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MadhuSiriApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MadhuSiriApp() {
    val navController = rememberNavController()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Madhu-Siri 🐝", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkHoney)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SoftCream) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "Map") },
                    label = { Text("Hive Map") },
                    selected = true,
                    onClick = { navController.navigate("map") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Warning, contentDescription = "Alerts") },
                    label = { Text("Spray Alert") },
                    selected = false,
                    onClick = { navController.navigate("alerts") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Health") },
                    label = { Text("Health Logs") },
                    selected = false,
                    onClick = { navController.navigate("health") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "map",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("map") { HiveMapScreen() }
            composable("alerts") { SprayAlertScreen() }
            composable("health") { HealthDashboardScreen() }
        }
    }
}

// 1. Hive Map Screen Component (with Editable markers capability)
@Composable
fun HiveMapScreen() {
    val context = LocalContext.current
    val villageCenter = LatLng(13.0, 77.5)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(villageCenter, 14f)
    }

    var hives by remember {
        mutableStateOf(
            listOf(
                Hive("1", "user1", "North Yard Hive", 13.002, 77.501, "Active"),
                Hive("2", "user1", "Mango Orchard Hive", 12.998, 77.495, "Closed")
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapLongClick = { latLng ->
                hives = hives + Hive(
                    id = (hives.size + 1).toString(),
                    ownerId = "user1",
                    name = "New Dynamic Hive",
                    latitude = latLng.latitude,
                    longitude = latLng.longitude
                )
                Toast.makeText(context, "New Hive Pinned Successfully!", Toast.LENGTH_SHORT).show()
            }
        ) {
            hives.forEach { hive ->
                Marker(
                    state = MarkerState(position = LatLng(hive.latitude, hive.longitude)),
                    title = hive.name,
                    snippet = "Status: ${hive.status} (Long-press map to add new)"
                )
            }
        }
        
        Text(
            text = "Tip: Long-press anywhere on the map to pin/edit a new Hive location.",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                .padding(8.dp),
            fontSize = 12.sp,
            color = DarkEarth
        )
    }
}

// 2. Farmer Spray Alert Broadcast System
@Composable
fun SprayAlertScreen() {
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Warning,
            contentDescription = "Alert",
            tint = DarkHoney,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Are you spraying pesticides today?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkEarth
        )
        Text(
            "Pressing 'Ping' alerts all beekeepers inside a 2km radius to secure their hives for 4 hours.",
            color = Color.Gray,
            modifier = Modifier.padding(16.dp),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {
                Toast.makeText(context, "⚠️ ALERT SENT: Nearby Beekeepers Notified!", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = DarkHoney),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("SPRAYING TODAY (PING APP)", fontSize = 16.0.sp, color = Color.White)
        }
    }
}

// 3. UI Dashboard for Bee Health Monitoring
@Composable
fun HealthDashboardScreen() {
    val logs = listOf(
        HealthLog("May 16", "Healthy - Normal Activity", 4.5),
        HealthLog("May 12", "Safe - Hives Secured During Spray", 0.0),
        HealthLog("May 05", "Excellent - High Foraging Activity", 6.2)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = LeafGreen)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Bee Friendly Advice 💡", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "Try using selective organic biological agents instead of synthetic pyrethroids to enhance your 20-30% crop yield pollination bonus safely.",
                    color = Color.White, fontSize = 13.sp
                )
            }
        }

        Text(
            text = "Hive Health & Honey Records",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = DarkEarth,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(log.date, fontWeight = FontWeight.Bold, color = DarkEarth)
                            Text(log.status, fontSize = 14.sp, color = Color.Gray)
                        }
                        Text("+${log.honeyYieldKg} kg", fontWeight = FontWeight.Bold, color = HoneyYellow, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}
