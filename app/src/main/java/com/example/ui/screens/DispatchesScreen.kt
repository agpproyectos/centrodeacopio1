package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryPreset
import com.example.data.InventoryDispatch
import com.example.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DispatchesScreen(
    viewModel: InventoryViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val dispatches by viewModel.allDispatches.collectAsState()
    val stockItems by viewModel.allItems.collectAsState() // only items in stock

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    // Filtered dispatches log
    val filteredDispatches = remember(dispatches, searchQuery) {
        if (searchQuery.isBlank()) {
            dispatches
        } else {
            dispatches.filter {
                it.itemName.contains(searchQuery, ignoreCase = true) ||
                        it.recipient.contains(searchQuery, ignoreCase = true) ||
                        it.beneficiaries.contains(searchQuery, ignoreCase = true) ||
                        it.benefitZone.contains(searchQuery, ignoreCase = true) ||
                        it.authorizer.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Handle toast notification on dispatch register status
    LaunchedEffect(key1 = true) {
        viewModel.dispatchSuccess.collect { success ->
            if (success) {
                Toast.makeText(context, "Despacho registrado con éxito", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Error: Stock insuficiente para procesar el despacho", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (stockItems.none { it.quantity > 0 }) {
                        Toast.makeText(context, "No hay productos en existencia para despachar", Toast.LENGTH_LONG).show()
                    } else {
                        showAddDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_dispatch_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar Salida", fontWeight = FontWeight.Bold)
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // --- Screen Title ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DESPACHO DE INSUMOS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Black
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SALIDAS\nDESPACHOS",
                        style = MaterialTheme.typography.displayLarge,
                        lineHeight = 32.sp
                    )
                }
            // Dynamic User Avatar / Role representation next to it
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val initials = remember(currentUser) {
                    val name = currentUser?.fullName ?: "INV"
                    if (name.length >= 2) name.take(2).uppercase() else name.uppercase()
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentUser?.fullName ?: "Invitado",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = when (currentUser?.role) {
                            "ADMIN" -> "ADMINISTRADOR"
                            "VOLUNTARIO" -> "VOLUNTARIO"
                            else -> "LECTOR"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = when (currentUser?.role) {
                                "ADMIN" -> Color(0xFFDC3545)
                                "VOLUNTARIO" -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.secondary
                            }
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = when (currentUser?.role) {
                                "ADMIN" -> Color(0xFFDC3545).copy(alpha = 0.15f)
                                "VOLUNTARIO" -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = when (currentUser?.role) {
                                "ADMIN" -> Color(0xFFDC3545)
                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            fontWeight = FontWeight.Black
                        )
                    )
                }

                IconButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f), CircleShape)
                        .testTag("logout_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Cerrar Sesión",
                        tint = Color(0xFFDC3545)
                    )
                }
            }
            }

            // --- Search Bar ---
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar por destino, beneficiario, chofer, autorizador...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- Historical Logs List ---
            if (filteredDispatches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No se encontraron despachos" else "Sin despachos registrados",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Presiona 'Registrar Salida' para enviar ayuda a los beneficiarios de la zona de desastre.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("dispatches_list"),
                    contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredDispatches, key = { it.id }) { dispatch ->
                        DispatchLogCard(dispatch = dispatch, viewModel = viewModel)
                    }
                }
            }
        }
    }

    // --- Dialog: Register New Dispatch ---
    if (showAddDialog) {
        // Only items that have a positive quantity
        val availableStockItems = remember(stockItems) { stockItems.filter { it.quantity > 0 } }

        var selectedStockItem by remember { mutableStateOf(availableStockItems.firstOrNull()) }
        var showStockDropdown by remember { mutableStateOf(false) }

        var quantityStr by remember { mutableStateOf("") }
        var isQtyError by remember { mutableStateOf(false) }
        var qtyErrorMessage by remember { mutableStateOf("") }

        var recipient by remember { mutableStateOf("") }      // Conductor / receptor
        var beneficiaries by remember { mutableStateOf("") }  // Familias afectadas / personas
        var benefitZone by remember { mutableStateOf("") }    // Sector o comunidad
        var authorizer by remember { mutableStateOf(currentUser?.fullName ?: "") }     // Quién autoriza

        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = Color.White,
            unfocusedLabelColor = Color.LightGray,
            focusedPlaceholderColor = Color.LightGray,
            unfocusedPlaceholderColor = Color.LightGray,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = Color.Black,
            unfocusedContainerColor = Color.Black
        )

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registrar Salida / Despacho") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 1. Select Item from Stock (Dropdown)
                        item {
                            selectedStockItem?.let { item ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = "${item.name} (${item.category}) - Disp: ${item.quantity} ${item.unitType.lowercase()}",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Insumo de Existencias") },
                                        trailingIcon = {
                                            IconButton(onClick = { showStockDropdown = !showStockDropdown }) {
                                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showStockDropdown = !showStockDropdown }
                                            .testTag("dispatch_item_selector"),
                                        colors = textFieldColors
                                    )
                                    DropdownMenu(
                                        expanded = showStockDropdown,
                                        onDismissRequest = { showStockDropdown = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.8f)
                                            .background(Color.Black)
                                    ) {
                                        availableStockItems.forEach { stockItem ->
                                            DropdownMenuItem(
                                                text = { Text("${stockItem.name} [Disp: ${stockItem.quantity}]", color = Color.White, fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    selectedStockItem = stockItem
                                                    quantityStr = ""
                                                    isQtyError = false
                                                    showStockDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Quantity to Dispatch (Validated against stock!)
                        item {
                            selectedStockItem?.let { item ->
                                OutlinedTextField(
                                    value = quantityStr,
                                    onValueChange = {
                                        quantityStr = it
                                        val qty = it.toIntOrNull()
                                        if (qty == null) {
                                            isQtyError = true
                                            qtyErrorMessage = "Debe ser un número válido"
                                        } else if (qty <= 0) {
                                            isQtyError = true
                                            qtyErrorMessage = "Debe ser mayor a cero"
                                        } else if (qty > item.quantity) {
                                            isQtyError = true
                                            qtyErrorMessage = "Insuficiente: Solo hay ${item.quantity} disponibles"
                                        } else {
                                            isQtyError = false
                                        }
                                    },
                                    label = { Text("Cantidad a Despachar") },
                                    isError = isQtyError,
                                    supportingText = { 
                                        if (isQtyError) {
                                            Text(qtyErrorMessage, color = Color(0xFFDC3545))
                                        } else {
                                            Text("Máximo disponible: ${item.quantity}", color = Color.LightGray)
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dispatch_quantity_input"),
                                    colors = textFieldColors
                                )
                            }
                        }

                        // 3. Recipient / Carrier ("A quién se entrega")
                        item {
                            OutlinedTextField(
                                value = recipient,
                                onValueChange = { recipient = it },
                                label = { Text("Entregado a (Cédula/Vehículo/Nombre)") },
                                placeholder = { Text("Ej: Pedro Pérez - Camión PC-05") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dispatch_recipient_input"),
                                colors = textFieldColors
                            )
                        }

                        // 4. Beneficiaries ("Beneficiarios")
                        item {
                            OutlinedTextField(
                                value = beneficiaries,
                                onValueChange = { beneficiaries = it },
                                label = { Text("Beneficiarios") },
                                placeholder = { Text("Ej: 12 Familias damnificadas") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dispatch_beneficiaries_input"),
                                colors = textFieldColors
                            )
                        }

                        // 5. Zone ("Zonas de beneficios")
                        item {
                            OutlinedTextField(
                                value = benefitZone,
                                onValueChange = { benefitZone = it },
                                label = { Text("Zonas de Beneficio") },
                                placeholder = { Text("Ej: Sector El Castaño, Maracay") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dispatch_zone_input"),
                                colors = textFieldColors
                            )
                        }

                        // 6. Authorizer ("Quién autoriza")
                        item {
                            OutlinedTextField(
                                value = authorizer,
                                onValueChange = { authorizer = it },
                                label = { Text("Autorizado por") },
                                placeholder = { Text("Ej: Gral. Martínez (Protección Civil)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dispatch_authorizer_input"),
                                colors = textFieldColors
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val isFormValid = selectedStockItem != null &&
                        !isQtyError &&
                        quantityStr.isNotBlank() &&
                        recipient.isNotBlank() &&
                        beneficiaries.isNotBlank() &&
                        benefitZone.isNotBlank() &&
                        authorizer.isNotBlank()

                Button(
                    onClick = {
                        val qty = quantityStr.toIntOrNull() ?: 0
                        selectedStockItem?.let { item ->
                            viewModel.registerDispatch(
                                itemName = item.name,
                                category = item.category,
                                quantity = qty,
                                recipient = recipient,
                                beneficiaries = beneficiaries,
                                benefitZone = benefitZone,
                                authorizer = authorizer,
                                date = System.currentTimeMillis(),
                                unitType = item.unitType
                            )
                        }
                        showAddDialog = false
                    },
                    enabled = isFormValid,
                    modifier = Modifier.testTag("dispatch_submit_btn")
                ) {
                    Text("Despachar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun DispatchLogCard(
    dispatch: InventoryDispatch,
    viewModel: InventoryViewModel
) {
    val categoryIcon = remember(dispatch.category) {
        CategoryPreset.categories.find { it.id == dispatch.category }?.icon ?: Icons.Default.Category
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.08f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = dispatch.itemName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = viewModel.formatDate(dispatch.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ship Details Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row {
                        Text("📍 Destino: ", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Text(dispatch.benefitZone, style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        Text("👥 Beneficiarios: ", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Text(dispatch.beneficiaries, style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        Text("🚚 Transporta: ", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Text(dispatch.recipient, style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        Text("✍️ Autoriza: ", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Text(dispatch.authorizer, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quantity and Category Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity Badge (Negative to show subtraction)
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "- ${dispatch.quantity} ${dispatch.unitType.lowercase()}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }

                Text(
                    text = "Categoría: ${dispatch.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}
