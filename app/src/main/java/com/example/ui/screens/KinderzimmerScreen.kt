package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ShopCatalog
import com.example.data.ShopCategory
import com.example.ui.components.CuteBabyAvatar
import com.example.ui.viewmodel.BabyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KinderzimmerScreen(
    viewModel: BabyViewModel,
    onNavigateToMiniGames: () -> Unit = {},
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val furnitureItems = ShopCatalog.items.filter { it.category == ShopCategory.ROOM_FURNITURE }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mein Kinderzimmer 🧸", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Euro, contentDescription = "Guthaben", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${String.format("%.2f", state.euroBalance)} €",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE3F2FD), Color(0xFFF3E5F5), Color(0xFFFFF9C4))
                    )
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Room Preview Card with Furniture indicators
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🧸 Kinderzimmer Ausstattung 🛏️",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Active Furniture Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FurnitureBadge(icon = "🛏️", name = "Bett", active = state.equippedBed != "none")
                            FurnitureBadge(icon = "🧶", name = "Teppich", active = state.equippedCarpet != "none")
                            FurnitureBadge(icon = "🗄️", name = "Schrank", active = state.equippedWardrobe != "none")
                            FurnitureBadge(icon = "🧸", name = "Spielzeug", active = state.equippedToyBox != "none")
                            FurnitureBadge(icon = "🪑", name = "Schreibtisch", active = state.equippedDesk != "none")
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Status: ${state.currentActivity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onNavigateToMiniGames,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6F00)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("🎮 Spielzeugkiste & Minispiele", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Möbel & Einrichtung kaufen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Furniture Shop List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(furnitureItems) { item ->
                    val isOwned = state.unlockedFurniture.contains(item.id)
                    val isEquipped = when (item.id) {
                        "crib" -> state.equippedBed == item.id
                        "carpet" -> state.equippedCarpet == item.id
                        "wardrobe" -> state.equippedWardrobe == item.id
                        "toybox" -> state.equippedToyBox == item.id
                        "desk" -> state.equippedDesk == item.id
                        else -> false
                    }

                    ShopItemCard(
                        item = item,
                        isOwned = isOwned,
                        isEquipped = isEquipped,
                        onBuyOrEquip = {
                            viewModel.buyItem(item.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FurnitureBadge(icon: String, name: String, active: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.LightGray.copy(alpha = 0.4f),
        modifier = Modifier.size(60.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp)
        ) {
            Text(text = icon, fontSize = 24.sp)
            Text(text = name, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}
