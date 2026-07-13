package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryPreset
import com.example.data.InventoryEntry
import com.example.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntriesScreen(
    viewModel: InventoryViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isUserAdmin = currentUser?.role == "ADMIN"

    val entries by viewModel.allEntries.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredEntries = remember(entries, searchQuery) {
        if (searchQuery.isBlank()) {
            entries
        } else {
            entries.filter {
                it.itemName.contains(searchQuery, ignoreCase = true) ||
                        it.box.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_entry_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar Entrada", fontWeight = FontWeight.Bold)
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
                        text = "REGISTRO DE INGRESOS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Black
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "HISTORIAL\nENTRADAS",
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
                placeholder = { Text("Buscar ingresos por insumo, caja o categoría...") },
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
            if (filteredEntries.isEmpty()) {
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
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No se encontraron coincidencias" else "Sin registros de entrada",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Presiona 'Registrar Entrada' para reportar el ingreso de nuevos insumos humanitarios.",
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
                        .testTag("entries_list"),
                    contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredEntries, key = { it.id }) { entry ->
                        EntryLogCard(entry = entry, viewModel = viewModel)
                    }
                }
            }
        }
    }

    // --- Bottom Sheet or Full Screen Dialog: Register New Entry ---
    if (showAddDialog) {
        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.White,
            focusedLabelColor = Color.White,
            unfocusedLabelColor = Color.LightGray,
            disabledLabelColor = Color.LightGray,
            focusedPlaceholderColor = Color.LightGray,
            unfocusedPlaceholderColor = Color.LightGray,
            disabledPlaceholderColor = Color.LightGray,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
            disabledBorderColor = Color.White.copy(alpha = 0.3f),
            focusedContainerColor = Color.Black,
            unfocusedContainerColor = Color.Black,
            disabledContainerColor = Color.Black
        )

        var selectedCatId by remember { mutableStateOf(CategoryPreset.categories.first().id) }
        var showCatDropdown by remember { mutableStateOf(false) }

        val presetList = remember(selectedCatId) {
            CategoryPreset.categories.find { it.id == selectedCatId }?.presets ?: emptyList()
        }

        var customItemName by remember { mutableStateOf("") }
        var selectedPresetName by remember { mutableStateOf("") }
        var isCustomItem by remember { mutableStateOf(false) }
        var showPresetDropdown by remember { mutableStateOf(false) }

        var quantityStr by remember { mutableStateOf("") }
        var isQtyError by remember { mutableStateOf(false) }

        var selectedUnitType by remember { mutableStateOf("Unidades") }
        var showUnitDropdown by remember { mutableStateOf(false) }

        var boxNumber by remember { mutableStateOf("") }
        var notesStr by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF1E1E24),
            title = { Text("Registrar Nueva Entrada", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp) // Keep size constrained on layout
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 1. Category Selection
                        item {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedCatId,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Categoría de Insumo", color = Color.White) },
                                    trailingIcon = {
                                        IconButton(onClick = { showCatDropdown = !showCatDropdown }) {
                                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showCatDropdown = !showCatDropdown }
                                        .testTag("entry_category_selector"),
                                    colors = textFieldColors
                                )
                                DropdownMenu(
                                    expanded = showCatDropdown,
                                    onDismissRequest = { showCatDropdown = false },
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)
                                        .background(Color.Black)
                                ) {
                                    CategoryPreset.categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat.name, color = Color.White, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                selectedCatId = cat.id
                                                selectedPresetName = ""
                                                customItemName = ""
                                                showCatDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Selector mode (Preset vs Custom item)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = !isCustomItem,
                                        onClick = { isCustomItem = false },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color.White,
                                            unselectedColor = Color.LightGray
                                        )
                                    )
                                    Text("Usar Predefinido", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = isCustomItem,
                                        onClick = { isCustomItem = true },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color.White,
                                            unselectedColor = Color.LightGray
                                        )
                                    )
                                    Text("Escribir Manual", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                                }
                            }
                        }

                        // 2. Item Name Input
                        item {
                            if (!isCustomItem) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = if (selectedPresetName.isEmpty()) "Seleccionar del catálogo..." else selectedPresetName,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Seleccionar Insumo", color = Color.White) },
                                        trailingIcon = {
                                            IconButton(onClick = { showPresetDropdown = !showPresetDropdown }) {
                                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showPresetDropdown = !showPresetDropdown }
                                            .testTag("entry_preset_selector"),
                                        colors = textFieldColors
                                    )
                                    DropdownMenu(
                                        expanded = showPresetDropdown,
                                        onDismissRequest = { showPresetDropdown = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.8f)
                                            .background(Color.Black)
                                    ) {
                                        presetList.forEach { preset ->
                                            DropdownMenuItem(
                                                text = { Text(preset, color = Color.White, fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    selectedPresetName = preset
                                                    showPresetDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = customItemName,
                                    onValueChange = { customItemName = it },
                                    label = { Text("Escribir Insumo Personalizado", color = Color.White) },
                                    placeholder = { Text("Ej: Ibuprofeno Jarabe Infantil", color = Color.LightGray) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("entry_custom_name_input"),
                                    colors = textFieldColors
                                )
                            }
                        }

                        // 3. Quantity and Unit Type Input (Side by side)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = quantityStr,
                                        onValueChange = {
                                            quantityStr = it
                                            isQtyError = it.toIntOrNull() == null || (it.toIntOrNull() ?: 0) <= 0
                                        },
                                        label = { Text("Cantidad", color = Color.White) },
                                        isError = isQtyError,
                                        supportingText = { if (isQtyError) Text("Mayor a 0", color = Color(0xFFDC3545)) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("entry_quantity_input"),
                                        colors = textFieldColors
                                    )
                                }

                                Box(modifier = Modifier.weight(1.1f)) {
                                    OutlinedTextField(
                                        value = selectedUnitType,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Tipo", color = Color.White) },
                                        trailingIcon = {
                                            IconButton(onClick = { showUnitDropdown = !showUnitDropdown }) {
                                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showUnitDropdown = !showUnitDropdown }
                                            .testTag("entry_unit_type_selector"),
                                        colors = textFieldColors
                                    )
                                    DropdownMenu(
                                        expanded = showUnitDropdown,
                                        onDismissRequest = { showUnitDropdown = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.8f)
                                            .background(Color.Black)
                                    ) {
                                        val options = listOf("Cajas", "Unidades", "Pastillas", "Otros")
                                        options.forEach { opt ->
                                            DropdownMenuItem(
                                                text = { Text(opt, color = Color.White, fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    selectedUnitType = opt
                                                    showUnitDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Box / Resguardo Code
                        item {
                            OutlinedTextField(
                                value = boxNumber,
                                onValueChange = { boxNumber = it },
                                label = { Text("Ubicación: Código de Caja", color = Color.White) },
                                placeholder = { Text("Ej: CAJA-B2, ESTANTE-C", color = Color.LightGray) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("entry_box_input"),
                                colors = textFieldColors
                            )
                        }

                        // 5. Notes / Donor / Condition
                        item {
                            OutlinedTextField(
                                value = notesStr,
                                onValueChange = { notesStr = it },
                                label = { Text("Notas / Donante / Estado (Opcional)", color = Color.White) },
                                placeholder = { Text("Ej: Donación de Farmatodo, vence 2028", color = Color.LightGray) },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth(),
                                colors = textFieldColors
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val finalItemName = if (isCustomItem) customItemName else selectedPresetName
                val isFormValid = finalItemName.isNotBlank() &&
                        finalItemName != "Seleccionar del catálogo..." &&
                        boxNumber.isNotBlank() &&
                        !isQtyError &&
                        quantityStr.isNotBlank()

                Button(
                    onClick = {
                        val qty = quantityStr.toIntOrNull() ?: 0
                        viewModel.registerEntry(
                            name = finalItemName,
                            category = selectedCatId,
                            quantity = qty,
                            box = boxNumber,
                            date = System.currentTimeMillis(),
                            notes = notesStr,
                            unitType = selectedUnitType
                        )
                        showAddDialog = false
                    },
                    enabled = isFormValid,
                    modifier = Modifier.testTag("entry_submit_btn")
                ) {
                    Text("Registrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun EntryLogCard(
    entry: InventoryEntry,
    viewModel: InventoryViewModel
) {
    val categoryIcon = remember(entry.category) {
        CategoryPreset.categories.find { it.id == entry.category }?.icon ?: Icons.Default.Category
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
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
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = entry.itemName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = viewModel.formatDate(entry.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quantity Badge
                    SuggestionChip(
                        onClick = {},
                        label = { Text("+ ${entry.quantity} ${entry.unitType.lowercase()}", fontWeight = FontWeight.Bold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            labelColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    // Box Badge
                    SuggestionChip(
                        onClick = {},
                        label = { Text("📦 Caja: ${entry.box}") }
                    )
                }

                Text(
                    text = "Categoría: ${entry.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (entry.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Notes,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = entry.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
