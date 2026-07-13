package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    // --- Inventory Items ---
    @Query("SELECT * FROM inventory_items ORDER BY name ASC")
    fun getAllInventoryItems(): Flow<List<InventoryItem>>

    @Query("SELECT * FROM inventory_items WHERE name = :name AND category = :category LIMIT 1")
    suspend fun getItemByNameAndCategory(name: String, category: String): InventoryItem?

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getItemById(id: Int): InventoryItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateItem(item: InventoryItem)

    @Update
    suspend fun updateItem(item: InventoryItem)

    @Delete
    suspend fun deleteItem(item: InventoryItem)

    // --- Inventory Entries ---
    @Query("SELECT * FROM inventory_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<InventoryEntry>>

    @Query("SELECT * FROM inventory_entries WHERE date >= :startOfDay AND date <= :endOfDay ORDER BY date DESC")
    suspend fun getEntriesForDay(startOfDay: Long, endOfDay: Long): List<InventoryEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: InventoryEntry)

    @Query("DELETE FROM inventory_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Int)

    // --- Inventory Dispatches ---
    @Query("SELECT * FROM inventory_dispatches ORDER BY date DESC")
    fun getAllDispatches(): Flow<List<InventoryDispatch>>

    @Query("SELECT * FROM inventory_dispatches WHERE date >= :startOfDay AND date <= :endOfDay ORDER BY date DESC")
    suspend fun getDispatchesForDay(startOfDay: Long, endOfDay: Long): List<InventoryDispatch>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDispatch(dispatch: InventoryDispatch)

    @Query("DELETE FROM inventory_dispatches WHERE id = :id")
    suspend fun deleteDispatchById(id: Int)

    // --- Daily Closures ---
    @Query("SELECT * FROM daily_closures ORDER BY dateStr DESC")
    fun getAllClosures(): Flow<List<DailyClosure>>

    @Query("SELECT * FROM daily_closures WHERE dateStr = :dateStr LIMIT 1")
    suspend fun getClosureByDate(dateStr: String): DailyClosure?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClosure(closure: DailyClosure)

    // --- Users & Volunteers ---
    @Query("SELECT * FROM app_users ORDER BY fullName ASC")
    fun getAllUsers(): Flow<List<AppUser>>

    @Query("SELECT * FROM app_users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): AppUser?

    @Query("SELECT * FROM app_users WHERE firebaseUid = :firebaseUid LIMIT 1")
    suspend fun getUserByFirebaseUid(firebaseUid: String): AppUser?

    @Query("SELECT * FROM app_users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): AppUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AppUser)

    @Delete
    suspend fun deleteUser(user: AppUser)

    // --- Admin Notifications ---
    @Query("SELECT * FROM admin_notifications ORDER BY date DESC")
    fun getAllNotifications(): Flow<List<AdminNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AdminNotification)

    @Query("UPDATE admin_notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM admin_notifications")
    suspend fun clearAllNotifications()
}
