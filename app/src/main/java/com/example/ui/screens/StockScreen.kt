package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.data.CategoryInfo
import com.example.data.CategoryPreset
import com.example.data.InventoryItem
import com.example.data.AdminNotification
import com.example.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    viewModel: InventoryViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isUserAdmin = currentUser?.role == "ADMIN"
    val isUserReader = currentUser?.role == "LECTOR"

    val items by viewModel.filteredStock.collectAsState()
    val allItemsFull by viewModel.allItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val showOnlyMissing by viewModel.showOnlyMissing.collectAsState()

    var editingItem by remember { mutableStateOf<InventoryItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    // Stats calculations
    val totalItems = allItemsFull.sumOf { it.quantity }
    val activeBoxes = allItemsFull.map { it.box }.distinct().filter { it.isNotEmpty() }.size
    val lowStockItems = allItemsFull.filter { it.quantity == 0 }.size

    val categoryQuantities = remember(allItemsFull) {
        CategoryPreset.categories.associate { cat ->
            cat.id to allItemsFull.filter { it.category == cat.id }.sumOf { it.quantity }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Bold Typography Theme Header ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CENTRO DE ACOPIO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Black
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CONTROL\nINVENTARIO",
                    style = MaterialTheme.typography.displayLarge,
                    lineHeight = 32.sp
                )
            }
            // User Avatar / Role representation next to it
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isUserAdmin) {
                    val notifications by viewModel.allNotifications.collectAsState()
                    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
                    var showNotificationDialog by remember { mutableStateOf(false) }

                    Box {
                        IconButton(
                            onClick = { 
                                showNotificationDialog = true
                                viewModel.markAllNotificationsAsRead()
                            },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(16.dp))
                                .size(48.dp)
                                .testTag("admin_notifications_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notificaciones de Administrador",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp)
                                    .background(Color(0xFFDC3545), CircleShape)
                                    .size(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (showNotificationDialog) {
                        AdminNotificationsDialog(
                            notifications = notifications,
                            onDismiss = { showNotificationDialog = false },
                            onClearAll = { viewModel.clearAllNotifications() }
                        )
                    }

                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                            .size(48.dp)
                            .testTag("add_custom_item_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Agregar Insumo Manualmente",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                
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

        Spacer(modifier = Modifier.height(8.dp))

        // --- Resumen de Cierre Card ---
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(32.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RESUMEN DE STOCK",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFDFF1FF), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "HOY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF001D35)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Stat 1: Total items
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = totalItems.toString(),
                            style = MaterialTheme.typography.displayLarge,
                            lineHeight = 32.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "UNIDADES",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    // Stat 2: Active boxes
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeBoxes.toString(),
                            style = MaterialTheme.typography.displayLarge,
                            lineHeight = 32.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "CAJAS",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    // Stat 3: Out of stock
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lowStockItems.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                color = if (lowStockItems > 0) Color(0xFFBF616A) else MaterialTheme.colorScheme.onSurface
                            ),
                            lineHeight = 32.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "SIN STOCK",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Category Summary Cards (Total by classified category) ---
        CategorySummaryCards(
            categories = CategoryPreset.categories,
            categoryQuantities = categoryQuantities,
            onCategoryClick = { viewModel.selectCategory(it) },
            selectedCategory = selectedCategory
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- Search bar ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Buscar por nombre o caja...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("stock_search_bar"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- Stock / Faltantes View Selector ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showOnlyMissing,
                onClick = { viewModel.setShowOnlyMissing(false) },
                label = { Text("📦 Todo el Stock", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = showOnlyMissing,
                onClick = { viewModel.setShowOnlyMissing(true) },
                label = { Text("⚠️ Solo Faltantes", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFDC3545).copy(alpha = 0.15f),
                    selectedLabelColor = Color(0xFFDC3545)
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // --- Category horizontal chips filter ---
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { viewModel.selectCategory(null) },
                    label = { Text("Todos") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.GridOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
            items(CategoryPreset.categories) { category ->
                FilterChip(
                    selected = selectedCategory == category.id,
                    onClick = { viewModel.selectCategory(category.id) },
                    label = { Text(category.name) },
                    leadingIcon = {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        // --- Items List ---
        if (items.isEmpty()) {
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
                        imageVector = Icons.Default.Inbox,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty() || selectedCategory != null) "Sin resultados para el filtro" else "Inventario vacío",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Registra una entrada en la pestaña 'Entradas' para poblar el inventario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            InventoryTable(
                items = items,
                isUserAdmin = isUserAdmin,
                onEditClick = { editingItem = it },
                onDeleteClick = { viewModel.deleteInventoryItem(it) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("stock_list")
            )
        }
    }

    // --- Dialog: Edit Stock/Audit ---
    editingItem?.let { item ->
        var quantityStr by remember { mutableStateOf(item.quantity.toString()) }
        var boxStr by remember { mutableStateOf(item.box) }
        var isError by remember { mutableStateOf(false) }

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
            onDismissRequest = { editingItem = null },
            title = { Text("Ajuste de Inventario (Auditoría)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Categoría: ${item.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = {
                            quantityStr = it
                            isError = it.toIntOrNull() == null
                        },
                        label = { Text("Cantidad Existente") },
                        isError = isError,
                        supportingText = { if (isError) Text("Debe ser un número válido", color = Color(0xFFDC3545)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_quantity_input"),
                        colors = textFieldColors
                    )

                    OutlinedTextField(
                        value = boxStr,
                        onValueChange = { boxStr = it },
                        label = { Text("Caja de Resguardo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_box_input"),
                        colors = textFieldColors
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = quantityStr.toIntOrNull()
                        if (qty != null) {
                            viewModel.updateInventoryItem(
                                item.copy(quantity = qty, box = boxStr.trim().uppercase())
                            )
                            editingItem = null
                        }
                    },
                    enabled = !isError && quantityStr.isNotEmpty()
                ) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // --- Dialog: Create Manual Item ---
    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(CategoryPreset.categories.first().id) }
        var quantityStr by remember { mutableStateOf("0") }
        var box by remember { mutableStateOf("") }
        var isQtyError by remember { mutableStateOf(false) }
        var showCatDropdown by remember { mutableStateOf(false) }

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

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = Color(0xFF1E1E24),
            title = { Text("Agregar Insumo Nuevo", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre del Insumo", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    // Category dropdown simulator
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría", color = Color.White) },
                            trailingIcon = {
                                IconButton(onClick = { showCatDropdown = !showCatDropdown }) {
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { showCatDropdown = !showCatDropdown },
                            colors = textFieldColors
                        )
                        DropdownMenu(
                            expanded = showCatDropdown,
                            onDismissRequest = { showCatDropdown = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(Color.Black)
                        ) {
                            CategoryPreset.categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name, color = Color.White, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        category = cat.id
                                        showCatDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = {
                            quantityStr = it
                            isQtyError = it.toIntOrNull() == null
                        },
                        label = { Text("Cantidad Inicial", color = Color.White) },
                        isError = isQtyError,
                        supportingText = { if (isQtyError) Text("Debe ser un número válido", color = Color(0xFFDC3545)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    OutlinedTextField(
                        value = box,
                        onValueChange = { box = it },
                        label = { Text("Caja de Resguardo", color = Color.White) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = quantityStr.toIntOrNull() ?: 0
                        viewModel.registerEntry(
                            name = name,
                            category = category,
                            quantity = qty,
                            box = box,
                            date = System.currentTimeMillis(),
                            notes = "Registro manual inicial"
                        )
                        showCreateDialog = false
                    },
                    enabled = name.isNotBlank() && !isQtyError && box.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        disabledContainerColor = Color.White.copy(alpha = 0.12f),
                        disabledContentColor = Color.White.copy(alpha = 0.38f)
                    )
                ) {
                    Text("Agregar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancelar", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun StockItemCard(
    item: InventoryItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val categoryIcon = remember(item.category) {
        CategoryPreset.categories.find { it.id == item.category }?.icon ?: Icons.Default.Category
    }

    val isLowStock = item.quantity == 0
    val isWarningStock = item.quantity in 1..5

    val badgeColor = when {
        isLowStock -> MaterialTheme.colorScheme.errorContainer
        isWarningStock -> Color(0xFFFFF3CD) // soft yellow
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    val badgeTextColor = when {
        isLowStock -> MaterialTheme.colorScheme.onErrorContainer
        isWarningStock -> Color(0xFF856404) // dark yellow text
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category rounded box icon
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "📦 Caja: ${item.box}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Quantity badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${item.quantity} ${item.unitType.lowercase()}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        )
                    )
                }

                // Action Menu (Edit / Delete)
                var showMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Acciones")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(Color.Black)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Ajustar Stock", color = Color.White, fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = Color.White) },
                            onClick = {
                                showMenu = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Eliminar", color = Color(0xFFDC3545), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color(0xFFDC3545)) },
                            onClick = {
                                showMenu = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySummaryCards(
    categories: List<CategoryInfo>,
    categoryQuantities: Map<String, Int>,
    onCategoryClick: (String?) -> Unit,
    selectedCategory: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "INSUMOS CLASIFICADOS",
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black
            ),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                val quantity = categoryQuantities[category.id] ?: 0
                val isSelected = selectedCategory == category.id
                
                Card(
                    modifier = Modifier
                        .width(155.dp)
                        .clickable { 
                            if (isSelected) {
                                onCategoryClick(null)
                            } else {
                                onCategoryClick(category.id)
                            }
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = category.name.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$quantity und",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryTable(
    items: List<InventoryItem>,
    isUserAdmin: Boolean,
    onEditClick: (InventoryItem) -> Unit,
    onDeleteClick: (InventoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Table Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INSUMO",
                    modifier = Modifier.weight(1.8f),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = "CAJA",
                    modifier = Modifier.weight(0.9f),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = "STOCK",
                    modifier = Modifier.weight(0.9f),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
                Spacer(modifier = Modifier.width(40.dp)) // space for actions menu
            }

            // Divider
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            // Table Body
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                    val categoryIcon = remember(item.category) {
                        CategoryPreset.categories.find { it.id == item.category }?.icon ?: Icons.Default.Category
                    }

                    val isLowStock = item.quantity == 0
                    val isWarningStock = item.quantity in 1..5

                    val badgeColor = when {
                        isLowStock -> Color(0xFFDC3545) // Screaming bold red background for missing items
                        isWarningStock -> Color(0xFFFFF3CD) // soft yellow
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }

                    val badgeTextColor = when {
                        isLowStock -> Color.White // high contrast white text
                        isWarningStock -> Color(0xFF856404) // dark yellow text
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isUserAdmin) Modifier.clickable { onEditClick(item) } else Modifier)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cell 1: Insumo & Categoría
                        Row(
                            modifier = Modifier.weight(1.8f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        if (isLowStock) Color(0xFFDC3545).copy(alpha = 0.12f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon,
                                    contentDescription = null,
                                    tint = if (isLowStock) Color(0xFFDC3545) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isLowStock) Color(0xFFDC3545) else MaterialTheme.colorScheme.onSurface
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        color = if (isLowStock) Color(0xFFDC3545).copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }

                        // Cell 2: Caja
                        Box(
                            modifier = Modifier
                                .weight(0.9f)
                                .padding(end = 4.dp)
                        ) {
                            Text(
                                text = item.box.ifBlank { "N/A" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isLowStock) Color(0xFFDC3545).copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Cell 3: Cantidad badge
                        Box(
                            modifier = Modifier.weight(0.9f),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeColor)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isLowStock) "FALTA" else "${item.quantity} ${item.unitType.lowercase()}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Black),
                                    color = badgeTextColor
                                )
                            }
                        }

                        // Cell 4: Actions menu (Only visible and interactable for Admin)
                        if (isUserAdmin) {
                            var showMenu by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier.width(40.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Acciones",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    modifier = Modifier.background(Color.Black)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Ajustar Stock", color = Color.White, fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = Color.White) },
                                        onClick = {
                                            showMenu = false
                                            onEditClick(item)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Eliminar", color = Color(0xFFDC3545), fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color(0xFFDC3545)) },
                                        onClick = {
                                            showMenu = false
                                            onDeleteClick(item)
                                        }
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(40.dp))
                        }
                    }

                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminNotificationsDialog(
    notifications: List<AdminNotification>,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E24),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notificaciones",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Limpiar", color = Color(0xFFDC3545), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        text = {
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay notificaciones de registro",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications) { notif ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.isRead) Color(0xFF2A2A32) else Color(0xFF32323E)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = notif.message,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (notif.isRead) FontWeight.Normal else FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val dateStr = remember(notif.date) {
                                    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                    sdf.format(Date(notif.date))
                                }
                                Text(
                                    text = dateStr,
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}
