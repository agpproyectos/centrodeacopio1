package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val quantity: Int,
    val box: String,
    val unitType: String = "unidades"
)

@Entity(tableName = "inventory_entries")
data class InventoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemName: String,
    val category: String,
    val quantity: Int,
    val box: String,
    val date: Long, // timestamp
    val notes: String = "",
    val unitType: String = "unidades"
)

@Entity(tableName = "inventory_dispatches")
data class InventoryDispatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemName: String,
    val category: String,
    val quantity: Int,
    val recipient: String,      // A quién se entrega
    val beneficiaries: String,  // Beneficiario(s)
    val benefitZone: String,    // Zona de beneficio
    val authorizer: String,     // Quién autoriza
    val date: Long,             // timestamp
    val unitType: String = "unidades"
)

@Entity(tableName = "daily_closures")
data class DailyClosure(
    @PrimaryKey val dateStr: String, // format YYYY-MM-DD
    val closedAt: Long,              // timestamp
    val closedBy: String,
    val summary: String,
    val totalIncoming: Int,
    val totalOutgoing: Int
)

@Entity(tableName = "app_users")
data class AppUser(
    @PrimaryKey val username: String, // Uppercased, trimmed string used as login key
    val fullName: String,
    val role: String, // "ADMIN", "VOLUNTARIO", "LECTOR"
    val phoneNumber: String = "",
    val churchGroup: String = "", // e.g., Carismático, Legión de María, etc.
    val guardShift: String = "", // e.g., Lunes en la mañana
    val email: String = "",
    val firebaseUid: String = ""
)

@Entity(tableName = "admin_notifications")
data class AdminNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String,
    val date: Long,
    val isRead: Boolean = false
)

