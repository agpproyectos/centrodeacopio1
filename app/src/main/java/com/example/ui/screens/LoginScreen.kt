package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: InventoryViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Login, 1: Register Volunteer, 2: Register Reader, 3: Register Admin
    
    // Login inputs
    var loginUsername by remember { mutableStateOf("") } // Can be username or email
    var loginAdminCode by remember { mutableStateOf("") } // Can be admin code or Firebase password
    var showAdminPassword by remember { mutableStateOf(false) }
    
    // Volunteer Registration inputs
    var volName by remember { mutableStateOf("") }
    var volPhone by remember { mutableStateOf("") }
    var volGroup by remember { mutableStateOf("") }
    var volShift by remember { mutableStateOf("") }
    var volEmail by remember { mutableStateOf("") }
    var volPassword by remember { mutableStateOf("") }
    var showVolPassword by remember { mutableStateOf(false) }
    
    // Reader Registration inputs
    var readerName by remember { mutableStateOf("") }
    var readerEmail by remember { mutableStateOf("") }
    var readerPassword by remember { mutableStateOf("") }
    var showReaderPassword by remember { mutableStateOf(false) }

    // Admin Registration inputs
    var adminRegName by remember { mutableStateOf("") }
    var adminRegEmail by remember { mutableStateOf("") }
    var adminRegPassword by remember { mutableStateOf("") }
    var adminRegCode by remember { mutableStateOf("") }
    var showAdminRegPassword by remember { mutableStateOf(false) }

    // Dropdown/Selector states
    var showGroupDropdown by remember { mutableStateOf(false) }
    var showShiftDropdown by remember { mutableStateOf(false) }

    val churchGroups = listOf(
        "Carismático",
        "Legión de María",
        "Coro",
        "Pastoral Juvenil",
        "Pastoral de Salud",
        "Vecino"
    )

    val shiftOptions = listOf(
        "Lunes en la mañana",
        "Lunes en la tarde",
        "Martes en la mañana",
        "Martes en la tarde",
        "Miércoles en la mañana",
        "Miércoles en la tarde",
        "Jueves en la mañana",
        "Jueves en la tarde",
        "Viernes en la mañana",
        "Viernes en la tarde",
        "Sábado en la mañana",
        "Sábado en la tarde",
        "Domingo en la mañana"
    )

    // Feedback message states
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // --- Elegant Church Header (Bold & High Contrast) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(28.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Church,
                            contentDescription = "Church Icon",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Text(
                        text = "CENTRO DE ACOPIO",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                    )

                    Text(
                        text = "NUESTRA SEÑORA DE LA CONSOLACIÓN",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            lineHeight = 24.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "CARACAS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Firebase Auth Status Badge ---
            val isFirebaseReady = viewModel.isFirebaseAvailable
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isFirebaseReady) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                ),
                border = BorderStroke(
                    1.dp,
                    if (isFirebaseReady) Color(0xFF2E7D32) else Color(0xFFEF6C00)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isFirebaseReady) Icons.Default.Wifi else Icons.Default.WifiOff,
                        contentDescription = "Status",
                        tint = if (isFirebaseReady) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFirebaseReady) "Firebase Auth Conectado" else "Servidor Local (Firebase Desconectado)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isFirebaseReady) Color(0xFF2E7D32) else Color(0xFFEF6C00)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Custom Segmented Tabs with High Visibility ---
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    val tabs = listOf("Ingresar", "Voluntario", "Lector", "Admin")
                    tabs.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { 
                                    selectedTab = index
                                    errorMessage = null
                                    successMessage = null
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Alert Messages ---
            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        )
                    }
                }
            }

            if (successMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Exito",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = successMessage!!,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // --- Dynamic Form Section based on Tabs ---
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                when (selectedTab) {
                    0 -> { // LOGIN TAB
                        item {
                            Text(
                                text = "ACCESO AL SISTEMA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ingrese su nombre registrado o una cuenta de administrador para continuar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = loginUsername,
                                onValueChange = { loginUsername = it },
                                label = { Text(if (loginUsername.trim().contains("@")) "Correo Electrónico (Firebase)" else "Nombre y Apellido / Usuario / Correo", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_username_input"),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Helpful instructions detailing administrators
                            Text(
                                text = "Administradores autorizados:\n• DRA MAIR OLIVARES\n• DRA YOLI PEDRAZA\n• DR ALBERTO MÁRQUEZ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier.padding(start = 4.dp)
                            )

                            val isAdminUser = loginUsername.trim().uppercase() in listOf(
                                "AGPGERENCIA", "DRA MAIR OLIVARES", "DRA. MAIR OLIVARES",
                                "DR. ALBERTO MÁRQUEZ", "DR. ALBERTO MARQUEZ", "DR ALBERTO MÁRQUEZ",
                                "DR ALBERTO MARQUEZ", "DRA. YOLI PEDRAZA", "DRA YOLI PEDRAZA"
                            )
                            val isEmailLogin = loginUsername.trim().contains("@")

                            AnimatedVisibility(visible = isAdminUser || isEmailLogin) {
                                Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                                    OutlinedTextField(
                                        value = loginAdminCode,
                                        onValueChange = { loginAdminCode = it },
                                        label = { Text(if (isEmailLogin) "Contraseña" else "Código de Seguridad", fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(onClick = { showAdminPassword = !showAdminPassword }) {
                                                Icon(
                                                    imageVector = if (showAdminPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = "Mostrar/Ocultar"
                                                )
                                            }
                                        },
                                        visualTransformation = if (showAdminPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_admin_code_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isEmailLogin) "Ingrese su contraseña de Firebase Auth." else "Para administradores se requiere el código de acceso de seguridad.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = {
                                    viewModel.login(loginUsername, loginAdminCode) { success, err ->
                                        if (success) {
                                            successMessage = "¡Sesión iniciada correctamente!"
                                            errorMessage = null
                                        } else {
                                            errorMessage = err
                                            successMessage = null
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("login_submit_btn"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Login, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "INICIAR SESIÓN",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }

                    1 -> { // REGISTER VOLUNTEER TAB
                        item {
                            Text(
                                text = "REGISTRO DE NUEVO VOLUNTARIO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Los voluntarios autorizados pueden ingresar insumos y registrar salidas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = volName,
                                onValueChange = { volName = it },
                                label = { Text("Nombres y Apellidos", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Badge, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = volPhone,
                                onValueChange = { volPhone = it },
                                label = { Text("Número de Teléfono", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        // Church Group Selection
                        item {
                            ExposedDropdownMenuBox(
                                expanded = showGroupDropdown,
                                onExpandedChange = { showGroupDropdown = !showGroupDropdown }
                            ) {
                                OutlinedTextField(
                                    value = volGroup,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Grupo dentro de la Iglesia", fontWeight = FontWeight.Bold) },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Group, contentDescription = null) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGroupDropdown) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                ExposedDropdownMenu(
                                    expanded = showGroupDropdown,
                                    onDismissRequest = { showGroupDropdown = false },
                                    modifier = Modifier.background(Color.Black)
                                ) {
                                    churchGroups.forEach { group ->
                                        DropdownMenuItem(
                                            text = { Text(group, color = Color.White, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                volGroup = group
                                                showGroupDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Guard Shift Selection
                        item {
                            ExposedDropdownMenuBox(
                                expanded = showShiftDropdown,
                                onExpandedChange = { showShiftDropdown = !showShiftDropdown }
                            ) {
                                OutlinedTextField(
                                    value = volShift,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Turno de Guardia", fontWeight = FontWeight.Bold) },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Schedule, contentDescription = null) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showShiftDropdown) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                ExposedDropdownMenu(
                                    expanded = showShiftDropdown,
                                    onDismissRequest = { showShiftDropdown = false },
                                    modifier = Modifier.background(Color.Black)
                                ) {
                                    shiftOptions.forEach { shift ->
                                        DropdownMenuItem(
                                            text = { Text(shift, color = Color.White, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                volShift = shift
                                                showShiftDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = volEmail,
                                onValueChange = { volEmail = it },
                                label = { Text("Correo Electrónico (Firebase Auth)", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = volPassword,
                                onValueChange = { volPassword = it },
                                label = { Text("Contraseña de Firebase", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showVolPassword = !showVolPassword }) {
                                        Icon(
                                            imageVector = if (showVolPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Mostrar/Ocultar"
                                        )
                                    }
                                },
                                visualTransformation = if (showVolPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            Button(
                                onClick = {
                                    viewModel.registerVolunteer(
                                        fullName = volName,
                                        phoneNumber = volPhone,
                                        churchGroup = volGroup,
                                        guardShift = volShift,
                                        email = volEmail,
                                        password = volPassword
                                    ) { success, err ->
                                        if (success) {
                                            successMessage = "¡Voluntario registrado y conectado exitosamente!"
                                            errorMessage = null
                                            volName = ""
                                            volPhone = ""
                                            volGroup = ""
                                            volShift = ""
                                            volEmail = ""
                                            volPassword = ""
                                        } else {
                                            errorMessage = err
                                            successMessage = null
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(imageVector = Icons.Default.HowToReg, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "REGISTRAR VOLUNTARIO",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }

                    2 -> { // REGISTER READER TAB
                        item {
                            Text(
                                text = "REGISTRO DE USUARIO LECTOR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Los usuarios lectores sólo pueden ver el inventario y qué insumos faltan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = readerName,
                                onValueChange = { readerName = it },
                                label = { Text("Nombres y Apellidos", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = readerEmail,
                                onValueChange = { readerEmail = it },
                                label = { Text("Correo Electrónico (Firebase Auth)", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = readerPassword,
                                onValueChange = { readerPassword = it },
                                label = { Text("Contraseña de Firebase", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showReaderPassword = !showReaderPassword }) {
                                        Icon(
                                            imageVector = if (showReaderPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Mostrar/Ocultar"
                                        )
                                    }
                                },
                                visualTransformation = if (showReaderPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            Button(
                                onClick = {
                                    viewModel.registerReader(
                                        fullName = readerName,
                                        email = readerEmail,
                                        password = readerPassword
                                    ) { success, err ->
                                        if (success) {
                                            successMessage = "¡Usuario Lector registrado e ingresado!"
                                            errorMessage = null
                                            readerName = ""
                                            readerEmail = ""
                                            readerPassword = ""
                                        } else {
                                            errorMessage = err
                                            successMessage = null
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Visibility, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "REGISTRAR COMO LECTOR",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }

                    3 -> { // REGISTER ADMIN TAB
                        item {
                            Text(
                                text = "REGISTRO DE NUEVO ADMINISTRADOR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Registre una cuenta de administrador con credenciales de Firebase Auth.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = adminRegName,
                                onValueChange = { adminRegName = it },
                                label = { Text("Nombres y Apellidos", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = adminRegEmail,
                                onValueChange = { adminRegEmail = it },
                                label = { Text("Correo Electrónico (Firebase Auth)", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = adminRegPassword,
                                onValueChange = { adminRegPassword = it },
                                label = { Text("Contraseña de Firebase", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showAdminRegPassword = !showAdminRegPassword }) {
                                        Icon(
                                            imageVector = if (showAdminRegPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Mostrar/Ocultar"
                                        )
                                    }
                                },
                                visualTransformation = if (showAdminRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = adminRegCode,
                                onValueChange = { adminRegCode = it },
                                label = { Text("Código de Seguridad", fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }

                        item {
                            Button(
                                onClick = {
                                    viewModel.registerAdmin(
                                        fullName = adminRegName,
                                        email = adminRegEmail,
                                        password = adminRegPassword,
                                        adminCode = adminRegCode
                                    ) { success, err ->
                                        if (success) {
                                            successMessage = "¡Administrador registrado e ingresado!"
                                            errorMessage = null
                                            adminRegName = ""
                                            adminRegEmail = ""
                                            adminRegPassword = ""
                                            adminRegCode = ""
                                        } else {
                                            errorMessage = err
                                            successMessage = null
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Security, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "REGISTRAR ADMINISTRADOR",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
