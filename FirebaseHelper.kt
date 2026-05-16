package com.example.madhusiri

import com.google.firebase.database.FirebaseDatabase

class FirebaseHelper {
    private val database = FirebaseDatabase.getInstance().getReference("alerts")

    fun sendSprayAlert(latitude: Double, longitude: Double) {
        val alertId = database.push().key ?: return
        val alert = SprayAlert(id = alertId, farmerId = "farmer_1", latitude = latitude, longitude = longitude, timestamp = System.currentTimeMillis())
        
        database.child(alertId).setValue(alert)
    }
}
