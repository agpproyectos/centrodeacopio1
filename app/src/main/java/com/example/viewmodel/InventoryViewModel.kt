package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: InventoryRepository
    private var firebaseAuth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null

    val isFirebaseAvailable: Boolean
        get() = firebaseAuth != null

    // Current logged-in user state
    private val _currentUser = MutableStateFlow<AppUser?>(null)
    val currentUser: StateFlow<AppUser?> = _currentUser.asStateFlow()

    // All registered users
    val allUsers: StateFlow<List<AppUser>>

    // Admin notifications
    val allNotifications: StateFlow<List<AdminNotification>>

    // Full database flows
    val allItems: StateFlow<List<InventoryItem>>
    val allEntries: StateFlow<List<InventoryEntry>>
    val allDispatches: StateFlow<List<InventoryDispatch>>
    val allClosures: StateFlow<List<DailyClosure>>

    // Search and filters for stock
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _showOnlyMissing = MutableStateFlow(false)
    val showOnlyMissing: StateFlow<Boolean> = _showOnlyMissing.asStateFlow()

    // Filtered Stock flow
    val filteredStock: StateFlow<List<InventoryItem>>

    // Selected Date for the Daily Report tab (Defaults to today)
    private val _reportDate = MutableStateFlow(System.currentTimeMillis())
    val reportDate: StateFlow<Long> = _reportDate.asStateFlow()

    // Daily activity states (updates dynamically when reportDate changes or entries/dispatches are saved)
    private val _dailyEntries = MutableStateFlow<List<InventoryEntry>>(emptyList())
    val dailyEntries: StateFlow<List<InventoryEntry>> = _dailyEntries.asStateFlow()

    private val _dailyDispatches = MutableStateFlow<List<InventoryDispatch>>(emptyList())
    val dailyDispatches: StateFlow<List<InventoryDispatch>> = _dailyDispatches.asStateFlow()

    private val _dailyClosure = MutableStateFlow<DailyClosure?>(null)
    val dailyClosure: StateFlow<DailyClosure?> = _dailyClosure.asStateFlow()

    // Operation status flags for UI notifications
    private val _dispatchSuccess = MutableSharedFlow<Boolean>()
    val dispatchSuccess = _dispatchSuccess.asSharedFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.inventoryDao()
        repository = InventoryRepository(dao)

        try {
            FirebaseApp.initializeApp(application)
        } catch (e: Exception) {
            android.util.Log.w("InventoryViewModel", "Automatic Firebase initialization failed: ${e.message}. Trying manual setup.")
            try {
                val options = FirebaseOptions.Builder()
                    .setApiKey("AIzaSyDummyKeyForInitializationOnly")
                    .setApplicationId("1:1234567890:android:abcdef012345")
                    .setProjectId("placeholder-project-id")
                    .build()
                FirebaseApp.initializeApp(application, options)
            } catch (ex: Exception) {
                android.util.Log.e("InventoryViewModel", "Manual Firebase initialization failed: ${ex.message}")
            }
        }

        try {
            firebaseAuth = FirebaseAuth.getInstance()
            firestore = FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            android.util.Log.e("InventoryViewModel", "Firebase services instantiation failed: ${e.message}")
        }

        // Real-time Firestore sync for insumos
        try {
            firestore?.collection("insumos")?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("InventoryViewModel", "Listen to insumos failed", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    viewModelScope.launch {
                        for (doc in snapshot.documents) {
                            val name = doc.getString("name") ?: continue
                            val category = doc.getString("category") ?: ""
                            val quantity = doc.getLong("quantity")?.toInt() ?: 0
                            val box = doc.getString("box") ?: ""
                            val unitType = doc.getString("unitType") ?: "unidades"
                            
                            val existing = allItems.value.firstOrNull { it.name == name && it.category == category }
                            if (existing == null) {
                                repository.updateInventoryItem(InventoryItem(
                                    name = name,
                                    category = category,
                                    quantity = quantity,
                                    box = box,
                                    unitType = unitType
                                ))
                            } else if (existing.quantity != quantity || existing.box != box || existing.unitType != unitType) {
                                repository.updateInventoryItem(existing.copy(
                                    quantity = quantity,
                                    box = box,
                                    unitType = unitType
                                ))
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("InventoryViewModel", "Firestore listen to insumos error: ${e.message}")
        }

        // Real-time Firestore sync for usuarios
        try {
            firestore?.collection("usuarios")?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("InventoryViewModel", "Listen to usuarios failed", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    viewModelScope.launch {
                        for (doc in snapshot.documents) {
                            val username = doc.getString("username") ?: continue
                            val fullName = doc.getString("fullName") ?: ""
                            val role = doc.getString("role") ?: "VOLUNTARIO"
                            val phoneNumber = doc.getString("phoneNumber") ?: ""
                            val churchGroup = doc.getString("churchGroup") ?: ""
                            val guardShift = doc.getString("guardShift") ?: ""
                            val email = doc.getString("email") ?: ""
                            val firebaseUid = doc.getString("firebaseUid") ?: ""
                            
                            val existing = repository.getUserByUsername(username)
                            if (existing == null) {
                                repository.registerUser(AppUser(
                                    username = username,
                                    fullName = fullName,
                                    role = role,
                                    phoneNumber = phoneNumber,
                                    churchGroup = churchGroup,
                                    guardShift = guardShift,
                                    email = email,
                                    firebaseUid = firebaseUid
                                ))
                            } else if (existing.fullName != fullName || existing.role != role || existing.phoneNumber != phoneNumber || existing.churchGroup != churchGroup || existing.guardShift != guardShift || existing.email != email || existing.firebaseUid != firebaseUid) {
                                repository.registerUser(existing.copy(
                                    fullName = fullName,
                                    role = role,
                                    phoneNumber = phoneNumber,
                                    churchGroup = churchGroup,
                                    guardShift = guardShift,
                                    email = email,
                                    firebaseUid = firebaseUid
                                ))
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("InventoryViewModel", "Firestore listen to usuarios error: ${e.message}")
        }

        allUsers = repository.allUsers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allNotifications = repository.allNotifications.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Pre-populate/Seed Admin accounts
        viewModelScope.launch {
            seedAdmins()
        }

        // Bind DB Flows to StateFlows
        allItems = repository.allItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allEntries = repository.allEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allDispatches = repository.allDispatches.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allClosures = repository.allClosures.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Filter logic combining allItems, searchQuery, selectedCategory, and showOnlyMissing
        filteredStock = combine(allItems, _searchQuery, _selectedCategory, _showOnlyMissing) { items, query, cat, showOnlyMissing ->
            items.filter { item ->
                val matchesQuery = item.name.contains(query, ignoreCase = true) ||
                        item.box.contains(query, ignoreCase = true)
                val matchesCategory = cat == null || item.category == cat
                val matchesMissing = !showOnlyMissing || item.quantity == 0
                matchesQuery && matchesCategory && matchesMissing
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Observe reportDate and DB updates to dynamically load daily stats
        viewModelScope.launch {
            combine(_reportDate, allEntries, allDispatches, allClosures) { date, _, _, _ -> date }
                .collect { timestamp ->
                    loadDailyActivity(timestamp)
                }
        }
    }

    // --- Search & Filter Actions ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun setShowOnlyMissing(onlyMissing: Boolean) {
        _showOnlyMissing.value = onlyMissing
    }

    // --- Date Change ---
    fun setReportDate(timestamp: Long) {
        _reportDate.value = timestamp
    }

    // --- Data Loaders ---
    private suspend fun loadDailyActivity(timestamp: Long) {
        val activity = repository.getDailyActivity(timestamp)
        _dailyEntries.value = activity.first
        _dailyDispatches.value = activity.second

        val dateKey = formatDateToKey(timestamp)
        _dailyClosure.value = repository.getClosure(dateKey)
    }

    // --- Database Writers ---
    fun registerEntry(name: String, category: String, quantity: Int, box: String, date: Long, notes: String = "", unitType: String = "unidades") {
        viewModelScope.launch {
            val entry = InventoryEntry(
                itemName = name.trim(),
                category = category,
                quantity = quantity,
                box = box.trim().uppercase(),
                date = date,
                notes = notes.trim(),
                unitType = unitType.trim()
            )
            repository.registerEntry(entry)
            
            // Sync to Firestore
            val existingItem = allItems.value.firstOrNull { it.name == entry.itemName && it.category == entry.category }
            val itemToSave = if (existingItem != null) {
                existingItem.copy(
                    quantity = existingItem.quantity + entry.quantity,
                    box = entry.box,
                    unitType = entry.unitType
                )
            } else {
                InventoryItem(
                    name = entry.itemName,
                    category = entry.category,
                    quantity = entry.quantity,
                    box = entry.box,
                    unitType = entry.unitType
                )
            }
            saveItemToFirestore(itemToSave)

            // Refresh daily report state in case date matches
            loadDailyActivity(_reportDate.value)
        }
    }

    fun registerDispatch(
        itemName: String,
        category: String,
        quantity: Int,
        recipient: String,
        beneficiaries: String,
        benefitZone: String,
        authorizer: String,
        date: Long,
        unitType: String = "unidades"
    ) {
        viewModelScope.launch {
            val dispatch = InventoryDispatch(
                itemName = itemName,
                category = category,
                quantity = quantity,
                recipient = recipient.trim(),
                beneficiaries = beneficiaries.trim(),
                benefitZone = benefitZone.trim(),
                authorizer = authorizer.trim(),
                date = date,
                unitType = unitType.trim()
            )
            val success = repository.registerDispatch(dispatch)
            _dispatchSuccess.emit(success)
            if (success) {
                // Sync to Firestore
                val existingItem = allItems.value.firstOrNull { it.name == dispatch.itemName && it.category == dispatch.category }
                if (existingItem != null) {
                    val itemToSave = existingItem.copy(
                        quantity = existingItem.quantity - dispatch.quantity
                    )
                    saveItemToFirestore(itemToSave)
                }

                // Refresh daily report state in case date matches
                loadDailyActivity(_reportDate.value)
            }
        }
    }

    // --- Manual Inventory Editing (Audits) ---
    fun updateInventoryItem(item: InventoryItem) {
        viewModelScope.launch {
            repository.updateInventoryItem(item)
            saveItemToFirestore(item)
        }
    }

    fun deleteInventoryItem(item: InventoryItem) {
        viewModelScope.launch {
            repository.deleteInventoryItem(item)
            deleteItemFromFirestore(item)
        }
    }

    // --- Official Daily Closure ---
    fun performDailyClosure(closedBy: String) {
        viewModelScope.launch {
            val timestamp = _reportDate.value
            val dateKey = formatDateToKey(timestamp)
            val entries = _dailyEntries.value
            val dispatches = _dailyDispatches.value

            val totalIn = entries.sumOf { it.quantity }
            val totalOut = dispatches.sumOf { it.quantity }

            val summaryBuilder = StringBuilder()
            summaryBuilder.append("INFORME DE CIERRE DIARIO - ${formatDate(timestamp)}\n")
            summaryBuilder.append("Responsable del cierre: $closedBy\n")
            summaryBuilder.append("=========================================\n\n")

            summaryBuilder.append("📥 INGRESO DE INSUMOS ($totalIn unidades):\n")
            if (entries.isEmpty()) {
                summaryBuilder.append("- No se registraron ingresos hoy.\n")
            } else {
                entries.forEach { entry ->
                    summaryBuilder.append("- ${entry.itemName} (${entry.category}): x${entry.quantity} en Caja ${entry.box}\n")
                }
            }

            summaryBuilder.append("\n📤 DESPACHOS ENVIADOS ($totalOut unidades):\n")
            if (dispatches.isEmpty()) {
                summaryBuilder.append("- No se registraron despachos hoy.\n")
            } else {
                dispatches.forEach { disp ->
                    summaryBuilder.append("- ${disp.itemName} (${disp.category}): x${disp.quantity} enviado a [${disp.benefitZone}] para [${disp.beneficiaries}]. Autorizado por: ${disp.authorizer}\n")
                }
            }

            val closure = DailyClosure(
                dateStr = dateKey,
                closedAt = System.currentTimeMillis(),
                closedBy = closedBy.trim(),
                summary = summaryBuilder.toString(),
                totalIncoming = totalIn,
                totalOutgoing = totalOut
            )

            repository.saveClosure(closure)
            _dailyClosure.value = closure
        }
    }

    // --- Formatting Utilities ---
    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDateToKey(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    // --- Authentication & User Seeding ---
    private suspend fun seedAdmins() {
        val admins = listOf(
            AppUser(username = "AGPGERENCIA", fullName = "AGPGERENCIA", role = "ADMIN"),
            AppUser(username = "DRA MAIR OLIVARES", fullName = "DRA MAIR OLIVARES", role = "ADMIN"),
            AppUser(username = "DRA. MAIR OLIVARES", fullName = "DRA MAIR OLIVARES", role = "ADMIN"),
            AppUser(username = "DR. ALBERTO MÁRQUEZ", fullName = "DR. ALBERTO MÁRQUEZ", role = "ADMIN"),
            AppUser(username = "DR. ALBERTO MARQUEZ", fullName = "DR. ALBERTO MÁRQUEZ", role = "ADMIN"),
            AppUser(username = "DR ALBERTO MÁRQUEZ", fullName = "DR. ALBERTO MÁRQUEZ", role = "ADMIN"),
            AppUser(username = "DR ALBERTO MARQUEZ", fullName = "DR. ALBERTO MÁRQUEZ", role = "ADMIN"),
            AppUser(username = "DRA. YOLI PEDRAZA", fullName = "DRA. YOLI PEDRAZA", role = "ADMIN"),
            AppUser(username = "DRA YOLI PEDRAZA", fullName = "DRA. YOLI PEDRAZA", role = "ADMIN")
        )
        for (admin in admins) {
            if (repository.getUserByUsername(admin.username) == null) {
                repository.registerUser(admin)
            }
        }
    }

    fun login(usernameOrEmail: String, passwordOrAdminCode: String = "", onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val input = usernameOrEmail.trim()
            if (input.isEmpty()) {
                onResult(false, "El usuario o correo electrónico no puede estar vacío")
                return@launch
            }

            seedAdmins()

            val auth = firebaseAuth
            if (isFirebaseAvailable && auth != null && input.contains("@")) {
                // Firebase Email & Password Login
                try {
                    auth.signInWithEmailAndPassword(input, passwordOrAdminCode)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val firebaseUser = auth.currentUser
                                if (firebaseUser != null) {
                                    viewModelScope.launch {
                                        var user = repository.getUserByFirebaseUid(firebaseUser.uid)
                                        if (user == null) {
                                            user = repository.getUserByEmail(firebaseUser.email ?: "")
                                        }
                                        if (user != null) {
                                            if (user.firebaseUid.isEmpty()) {
                                                val updatedUser = user.copy(firebaseUid = firebaseUser.uid)
                                                repository.registerUser(updatedUser)
                                                saveUserToFirestore(updatedUser)
                                                user = updatedUser
                                            }
                                            _currentUser.value = user
                                            onResult(true, null)
                                        } else {
                                            // Fallback automatic user creation with role separation
                                            val mail = firebaseUser.email ?: ""
                                            val isMailAdmin = mail.uppercase().contains("ADMIN") || 
                                                              mail.equals("agpgerencia@gmail.com", ignoreCase = true)
                                            val role = if (isMailAdmin) "ADMIN" else "VOLUNTARIO"
                                            val newUser = AppUser(
                                                username = mail.substringBefore("@").uppercase(),
                                                fullName = firebaseUser.displayName ?: mail.substringBefore("@"),
                                                role = role,
                                                email = mail,
                                                firebaseUid = firebaseUser.uid
                                            )
                                            repository.registerUser(newUser)
                                            saveUserToFirestore(newUser)
                                            _currentUser.value = newUser
                                            onResult(true, null)
                                        }
                                    }
                                } else {
                                    onResult(false, "Usuario Firebase no válido")
                                }
                            } else {
                                onResult(false, task.exception?.localizedMessage ?: "Error de autenticación Firebase")
                            }
                        }
                } catch (e: Exception) {
                    onResult(false, "Error de Firebase: ${e.message}")
                }
            } else {
                // Local fallback username login
                val key = input.uppercase()
                val user = repository.getUserByUsername(key)
                if (user != null) {
                    if (user.role == "ADMIN") {
                        if (passwordOrAdminCode.trim() != "Centro123") {
                            onResult(false, "Código de acceso de Administrador incorrecto")
                            return@launch
                        }
                    }
                    _currentUser.value = user
                    onResult(true, null)
                } else {
                    onResult(false, "Usuario no registrado. Regístrese como Voluntario, Lector o Administrador.")
                }
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        try {
            if (isFirebaseAvailable) {
                firebaseAuth?.signOut()
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    fun registerVolunteer(
        fullName: String,
        phoneNumber: String,
        churchGroup: String,
        guardShift: String,
        email: String = "",
        password: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val name = fullName.trim()
            val phone = phoneNumber.trim()
            val group = churchGroup.trim()
            val shift = guardShift.trim()
            val mail = email.trim()
            val pass = password.trim()

            if (name.isEmpty() || phone.isEmpty() || group.isEmpty() || shift.isEmpty()) {
                onResult(false, "Por favor complete todos los campos requeridos")
                return@launch
            }

            val auth = firebaseAuth
            if (isFirebaseAvailable && auth != null && mail.isNotEmpty() && pass.isNotEmpty()) {
                if (pass.length < 6) {
                    onResult(false, "La contraseña de Firebase debe tener al menos 6 caracteres")
                    return@launch
                }
                try {
                    auth.createUserWithEmailAndPassword(mail, pass)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val firebaseUser = auth.currentUser
                                if (firebaseUser != null) {
                                    viewModelScope.launch {
                                        val newUser = AppUser(
                                            username = name.uppercase(),
                                            fullName = name,
                                            role = "VOLUNTARIO",
                                            phoneNumber = phone,
                                            churchGroup = group,
                                            guardShift = shift,
                                            email = mail,
                                            firebaseUid = firebaseUser.uid
                                        )
                                        repository.registerUser(newUser)
                                        saveUserToFirestore(newUser)

                                        repository.insertNotification(
                                            AdminNotification(
                                                message = "Nuevo Voluntario registrado (Firebase): $name (Grupo: $group, Turno: $shift, Email: $mail)",
                                                date = System.currentTimeMillis()
                                            )
                                        )

                                        _currentUser.value = newUser
                                        onResult(true, null)
                                    }
                                } else {
                                    onResult(false, "Error al crear usuario en Firebase")
                                }
                            } else {
                                onResult(false, task.exception?.localizedMessage ?: "Error de registro en Firebase Auth")
                            }
                        }
                } catch (e: Exception) {
                    onResult(false, "Error al registrar: ${e.message}")
                }
            } else {
                // Local fallback registration
                val key = name.uppercase()
                val existing = repository.getUserByUsername(key)
                if (existing != null) {
                    onResult(false, "Ya existe un usuario registrado con este nombre")
                    return@launch
                }

                val newUser = AppUser(
                    username = key,
                    fullName = name,
                    role = "VOLUNTARIO",
                    phoneNumber = phone,
                    churchGroup = group,
                    guardShift = shift
                )
                repository.registerUser(newUser)
                saveUserToFirestore(newUser)

                repository.insertNotification(
                    AdminNotification(
                        message = "Nuevo Voluntario registrado: $name (Grupo: $group, Turno: $shift)",
                        date = System.currentTimeMillis()
                    )
                )

                _currentUser.value = newUser
                onResult(true, null)
            }
        }
    }

    fun registerReader(
        fullName: String,
        email: String = "",
        password: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val name = fullName.trim()
            val mail = email.trim()
            val pass = password.trim()

            if (name.isEmpty()) {
                onResult(false, "El nombre y apellido es obligatorio")
                return@launch
            }

            val auth = firebaseAuth
            if (isFirebaseAvailable && auth != null && mail.isNotEmpty() && pass.isNotEmpty()) {
                if (pass.length < 6) {
                    onResult(false, "La contraseña debe tener al menos 6 caracteres")
                    return@launch
                }
                try {
                    auth.createUserWithEmailAndPassword(mail, pass)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val firebaseUser = auth.currentUser
                                if (firebaseUser != null) {
                                    viewModelScope.launch {
                                        val newUser = AppUser(
                                            username = name.uppercase(),
                                            fullName = name,
                                            role = "LECTOR",
                                            email = mail,
                                            firebaseUid = firebaseUser.uid
                                        )
                                        repository.registerUser(newUser)
                                        saveUserToFirestore(newUser)

                                        repository.insertNotification(
                                            AdminNotification(
                                                message = "Nuevo Lector registrado (Firebase): $name (Email: $mail)",
                                                date = System.currentTimeMillis()
                                            )
                                        )

                                        _currentUser.value = newUser
                                        onResult(true, null)
                                    }
                                } else {
                                    onResult(false, "Error al crear Lector en Firebase")
                                }
                            } else {
                                onResult(false, task.exception?.localizedMessage ?: "Error de registro de Lector en Firebase Auth")
                            }
                        }
                } catch (e: Exception) {
                    onResult(false, "Error de Firebase: ${e.message}")
                }
            } else {
                // Local fallback registration
                val key = name.uppercase()
                val existing = repository.getUserByUsername(key)
                if (existing != null) {
                    onResult(false, "Ya existe un usuario registrado con este nombre")
                    return@launch
                }

                val newUser = AppUser(
                    username = key,
                    fullName = name,
                    role = "LECTOR"
                )
                repository.registerUser(newUser)
                saveUserToFirestore(newUser)

                repository.insertNotification(
                    AdminNotification(
                        message = "Nuevo Lector registrado: $name",
                        date = System.currentTimeMillis()
                    )
                )

                _currentUser.value = newUser
                onResult(true, null)
            }
        }
    }

    fun registerAdmin(
        fullName: String,
        email: String,
        password: String,
        adminCode: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val name = fullName.trim()
            val mail = email.trim()
            val pass = password.trim()
            val code = adminCode.trim()

            if (name.isEmpty() || mail.isEmpty() || pass.isEmpty() || code.isEmpty()) {
                onResult(false, "Por favor complete todos los campos")
                return@launch
            }

            if (code != "Centro123") {
                onResult(false, "Código de seguridad de Administrador incorrecto")
                return@launch
            }

            val auth = firebaseAuth
            if (isFirebaseAvailable && auth != null) {
                if (pass.length < 6) {
                    onResult(false, "La contraseña debe tener al menos 6 caracteres")
                    return@launch
                }
                try {
                    auth.createUserWithEmailAndPassword(mail, pass)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val firebaseUser = auth.currentUser
                                if (firebaseUser != null) {
                                    viewModelScope.launch {
                                        val newUser = AppUser(
                                            username = name.uppercase(),
                                            fullName = name,
                                            role = "ADMIN",
                                            email = mail,
                                            firebaseUid = firebaseUser.uid
                                        )
                                        repository.registerUser(newUser)
                                        saveUserToFirestore(newUser)

                                        repository.insertNotification(
                                            AdminNotification(
                                                message = "Nuevo Administrador registrado: $name (Email: $mail)",
                                                date = System.currentTimeMillis()
                                            )
                                        )

                                        _currentUser.value = newUser
                                        onResult(true, null)
                                    }
                                } else {
                                    onResult(false, "Error al crear Administrador en Firebase")
                                }
                            } else {
                                onResult(false, task.exception?.localizedMessage ?: "Error de registro en Firebase Auth")
                            }
                        }
                } catch (e: Exception) {
                    onResult(false, "Error de Firebase: ${e.message}")
                }
            } else {
                // Local fallback
                val key = name.uppercase()
                val existing = repository.getUserByUsername(key)
                if (existing != null) {
                    onResult(false, "Ya existe un usuario registrado con este nombre")
                    return@launch
                }

                val newUser = AppUser(
                    username = key,
                    fullName = name,
                    role = "ADMIN",
                    email = mail
                )
                repository.registerUser(newUser)
                saveUserToFirestore(newUser)

                repository.insertNotification(
                    AdminNotification(
                        message = "Nuevo Administrador registrado localmente: $name",
                        date = System.currentTimeMillis()
                    )
                )

                _currentUser.value = newUser
                onResult(true, null)
            }
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllAsRead()
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    private fun saveItemToFirestore(item: InventoryItem) {
        val fs = firestore ?: return
        val docId = "${item.name}_${item.category}".replace("/", "_").replace(".", "_")
        val data = hashMapOf(
            "name" to item.name,
            "category" to item.category,
            "quantity" to item.quantity,
            "box" to item.box,
            "unitType" to item.unitType
        )
        fs.collection("insumos").document(docId).set(data)
            .addOnSuccessListener {
                android.util.Log.d("InventoryViewModel", "Insumo guardado en Firestore: ${item.name}")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("InventoryViewModel", "Error al guardar insumo en Firestore", e)
            }
    }

    private fun deleteItemFromFirestore(item: InventoryItem) {
        val fs = firestore ?: return
        val docId = "${item.name}_${item.category}".replace("/", "_").replace(".", "_")
        fs.collection("insumos").document(docId).delete()
    }

    private fun saveUserToFirestore(user: AppUser) {
        val fs = firestore ?: return
        val docId = user.username.replace("/", "_").replace(".", "_")
        val data = hashMapOf(
            "username" to user.username,
            "fullName" to user.fullName,
            "role" to user.role,
            "phoneNumber" to user.phoneNumber,
            "churchGroup" to user.churchGroup,
            "guardShift" to user.guardShift,
            "email" to user.email,
            "firebaseUid" to user.firebaseUid
        )
        fs.collection("usuarios").document(docId).set(data)
            .addOnSuccessListener {
                android.util.Log.d("InventoryViewModel", "Usuario guardado en Firestore: ${user.username}")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("InventoryViewModel", "Error al guardar usuario en Firestore", e)
            }
    }
}
