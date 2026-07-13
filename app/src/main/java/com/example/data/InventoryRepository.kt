package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.TimeZone

class InventoryRepository(private val inventoryDao: InventoryDao) {

    val allItems: Flow<List<InventoryItem>> = inventoryDao.getAllInventoryItems()
    val allEntries: Flow<List<InventoryEntry>> = inventoryDao.getAllEntries()
    val allDispatches: Flow<List<InventoryDispatch>> = inventoryDao.getAllDispatches()
    val allClosures: Flow<List<DailyClosure>> = inventoryDao.getAllClosures()

    // --- Insert Entry (Updates Stock automatically) ---
    suspend fun registerEntry(entry: InventoryEntry) {
        // 1. Save entry log
        inventoryDao.insertEntry(entry)

        // 2. Update physical stock
        val existingItem = inventoryDao.getItemByNameAndCategory(entry.itemName, entry.category)
        if (existingItem != null) {
            val updatedItem = existingItem.copy(
                quantity = existingItem.quantity + entry.quantity,
                box = entry.box, // update to the latest box location
                unitType = entry.unitType // propagate the unitType to the item
            )
            inventoryDao.insertOrUpdateItem(updatedItem)
        } else {
            val newItem = InventoryItem(
                name = entry.itemName,
                category = entry.category,
                quantity = entry.quantity,
                box = entry.box,
                unitType = entry.unitType
            )
            inventoryDao.insertOrUpdateItem(newItem)
        }
    }

    // --- Insert Dispatch (Validates and updates Stock automatically) ---
    suspend fun registerDispatch(dispatch: InventoryDispatch): Boolean {
        val existingItem = inventoryDao.getItemByNameAndCategory(dispatch.itemName, dispatch.category)
        
        // Validation: Must exist and have enough stock
        if (existingItem == null || existingItem.quantity < dispatch.quantity) {
            return false
        }

        // 1. Save dispatch log
        inventoryDao.insertDispatch(dispatch)

        // 2. Decrement physical stock
        val updatedItem = existingItem.copy(
            quantity = existingItem.quantity - dispatch.quantity
        )
        inventoryDao.insertOrUpdateItem(updatedItem)
        return true
    }

    // --- Manual Inventory Adjustments (Audits) ---
    suspend fun updateInventoryItem(item: InventoryItem) {
        inventoryDao.insertOrUpdateItem(item)
    }

    suspend fun deleteInventoryItem(item: InventoryItem) {
        inventoryDao.deleteItem(item)
    }

    // --- Daily Closure Reporting Helpers ---
    suspend fun getDailyActivity(timestamp: Long): Pair<List<InventoryEntry>, List<InventoryDispatch>> {
        val calendar = Calendar.getInstance(TimeZone.getDefault())
        calendar.timeInMillis = timestamp
        
        // Set to start of the day
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        // Set to end of the day
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        val entries = inventoryDao.getEntriesForDay(startOfDay, endOfDay)
        val dispatches = inventoryDao.getDispatchesForDay(startOfDay, endOfDay)

        return Pair(entries, dispatches)
    }

    // --- Official Closures ---
    suspend fun getClosure(dateStr: String): DailyClosure? {
        return inventoryDao.getClosureByDate(dateStr)
    }

    suspend fun saveClosure(closure: DailyClosure) {
        inventoryDao.insertClosure(closure)
    }

    // --- Users & Volunteers ---
    val allUsers: Flow<List<AppUser>> = inventoryDao.getAllUsers()

    suspend fun getUserByUsername(username: String): AppUser? {
        return inventoryDao.getUserByUsername(username)
    }

    suspend fun getUserByFirebaseUid(firebaseUid: String): AppUser? {
        return inventoryDao.getUserByFirebaseUid(firebaseUid)
    }

    suspend fun getUserByEmail(email: String): AppUser? {
        return inventoryDao.getUserByEmail(email)
    }

    suspend fun registerUser(user: AppUser) {
        inventoryDao.insertUser(user)
    }

    suspend fun deleteUser(user: AppUser) {
        inventoryDao.deleteUser(user)
    }

    // --- Admin Notifications ---
    val allNotifications: Flow<List<AdminNotification>> = inventoryDao.getAllNotifications()

    suspend fun insertNotification(notification: AdminNotification) {
        inventoryDao.insertNotification(notification)
    }

    suspend fun markAllAsRead() {
        inventoryDao.markAllAsRead()
    }

    suspend fun clearAllNotifications() {
        inventoryDao.clearAllNotifications()
    }
}
