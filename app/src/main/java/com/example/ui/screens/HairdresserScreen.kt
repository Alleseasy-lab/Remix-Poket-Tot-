package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentMethod
import com.example.data.ShopCatalog
import com.example.data.ShopCategory
import com.example.data.ShopItem
import com.example.ui.components.CuteBabyAvatar
import com.example.ui.viewmodel.BabyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HairdresserScreen(viewModel: BabyViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()

    val hairItems = ShopCatalog.items.filter { it.category == ShopCategory.HAIR_STYLE || it.category == ShopCategory.HAIR_COLOR }

    var itemToCheckout by remember { mutableStateOf<ShopItem?>(null) }
    var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.EURO_CREDIT) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Baby Frisör Salon ✂️", fontWeight = FontWeight.Bold) },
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
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header banner
            Card(
                shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCut,
                        contentDescription = "Frisör",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Willkommen im Baby-Salon!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Frische Haarschnitte & strahlende Farben für ${state.name}!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Live Avatar Mirror Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                CuteBabyAvatar(
                    state = state,
                    onAvatarClick = { viewModel.tapBabyAvatar() },
                    onTickleClick = { viewModel.tickleBaby() }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hair options list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(hairItems) { item ->
                    val isOwned = when (item.category) {
                        ShopCategory.HAIR_STYLE -> state.unlockedHairStyles.contains(item.id)
                        ShopCategory.HAIR_COLOR -> state.unlockedHairColors.contains(item.id)
                        else -> false
                    }

                    val isEquipped = when (item.category) {
                        ShopCategory.HAIR_STYLE -> state.hairStyle == item.id
                        ShopCategory.HAIR_COLOR -> state.hairColor == item.id
                        else -> false
                    }

                    ShopItemCard(
                        item = item,
                        isOwned = isOwned,
                        isEquipped = isEquipped,
                        onBuyOrEquip = {
                            if (isOwned) {
                                viewModel.equipItem(item.id, item.category)
                            } else {
                                itemToCheckout = item
                                selectedPaymentMethod = PaymentMethod.EURO_CREDIT
                            }
                        }
                    )
                }
            }
        }
    }

    // Interactive Payment Gateway Modal (PayPal, Mollie, Euro Credit)
    itemToCheckout?.let { item ->
        com.example.ui.components.PaymentGatewayCheckoutDialog(
            itemTitle = item.name,
            itemDescription = item.description,
            priceEuro = item.priceEuro,
            itemEmoji = item.iconResName,
            userBalance = state.euroBalance,
            onDismiss = { itemToCheckout = null },
            onPaymentSuccess = { paymentMethod, detail ->
                viewModel.processPayment(item, paymentMethod, detail)
                itemToCheckout = null
            }
        )
    }
}
