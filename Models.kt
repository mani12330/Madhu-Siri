package com.example.madhusiri

// Model representing a Beekeeper's hive
data class Hive(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "Hive",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "Active" // Active or Closed
)

// Model representing a Farmer's spray alert
data class SprayAlert(
    val id: String = "",
    val farmerId: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = 0L
)

// Model for Honey Production and Health checks
data class HealthLog(
    val date: String,
    val status: String,
    val honeyYieldKg: Double
)
