package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.DispatchesScreen
import com.example.ui.screens.EntriesScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.InventoryViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: InventoryViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainScreen(viewModel)
      }
    }
  }
}

@Composable
fun MainScreen(viewModel: InventoryViewModel) {
  val currentUser by viewModel.currentUser.collectAsState()

  if (currentUser == null) {
    LoginScreen(viewModel = viewModel)
  } else {
    val role = currentUser?.role ?: "LECTOR"
    val tabs = remember(role) {
      if (role == "LECTOR") {
        listOf(
          TabItem("Stock", Icons.Filled.Inventory, Icons.Outlined.Inventory, "Existencias")
        )
      } else {
        listOf(
          TabItem("Stock", Icons.Filled.Inventory, Icons.Outlined.Inventory, "Existencias"),
          TabItem("Entradas", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "Entradas"),
          TabItem("Salidas", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping, "Salidas"),
          TabItem("Reporte", Icons.Filled.Assignment, Icons.Outlined.Assignment, "Reporte")
        )
      }
    }

    var selectedTab by remember(role) { mutableStateOf(0) }
    val activeTab = remember(selectedTab, tabs) {
      tabs.getOrNull(selectedTab) ?: tabs.firstOrNull() ?: TabItem("Stock", Icons.Filled.Inventory, Icons.Outlined.Inventory, "Existencias")
    }

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      bottomBar = {
        if (tabs.size > 1) {
          NavigationBar(
            modifier = Modifier.testTag("main_navigation_bar"),
            containerColor = Color(0xFF1E1E24)
          ) {
            tabs.forEachIndexed { index, tab ->
              NavigationBarItem(
                selected = selectedTab == index,
                onClick = { selectedTab = index },
                icon = {
                  Icon(
                    imageVector = if (selectedTab == index) tab.activeIcon else tab.inactiveIcon,
                    contentDescription = tab.label
                  )
                },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color.Black,
                  selectedTextColor = Color.White,
                  indicatorColor = Color.White,
                  unselectedIconColor = Color.White.copy(alpha = 0.5f),
                  unselectedTextColor = Color.White.copy(alpha = 0.5f)
                ),
                modifier = Modifier.testTag("nav_tab_${tab.label.lowercase()}")
              )
            }
          }
        }
      }
    ) { innerPadding ->
      val screenModifier = Modifier.padding(innerPadding)
      when (activeTab.label) {
        "Stock" -> StockScreen(viewModel = viewModel, modifier = screenModifier)
        "Entradas" -> EntriesScreen(viewModel = viewModel, modifier = screenModifier)
        "Salidas" -> DispatchesScreen(viewModel = viewModel, modifier = screenModifier)
        "Reporte" -> ReportScreen(viewModel = viewModel, modifier = screenModifier)
        else -> StockScreen(viewModel = viewModel, modifier = screenModifier)
      }
    }
  }
}

data class TabItem(
  val label: String,
  val activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
  val inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector,
  val contentDescription: String
)

