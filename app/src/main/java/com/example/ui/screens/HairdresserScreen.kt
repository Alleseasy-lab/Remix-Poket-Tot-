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
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCut,
                        contentDescription = "Frisör",
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Willkommen im Baby-Salon!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Gib deinem Baby einen frischen Haarschnitt oder eine tolle neue Haarfarbe für ein paar Euro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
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

    // Payment Gateway Checkout Dialog (PayPal, Mollie, Euro Credit)
    itemToCheckout?.let { item ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { itemToCheckout = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E293B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = item.iconResName, fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sicheres Bezahlen 🔒",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Article Info Box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(text = item.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text(text = item.description, color = Color.Gray, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Betrag: ${String.format("%.2f", item.priceEuro)} €",
                                color = Color(0xFFFDE047),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Wähle dein bevorzugtes Zahlungs-Gateway:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Payment Methods Selection
                    if (item.category != ShopCategory.EURO_TOPUP) {
                        PaymentGatewayOption(
                            method = PaymentMethod.EURO_CREDIT,
                            selected = selectedPaymentMethod == PaymentMethod.EURO_CREDIT,
                            subtitle = "In-App Wallet (Verfügbar: ${String.format("%.2f", state.euroBalance)} €)",
                            onSelect = { selectedPaymentMethod = PaymentMethod.EURO_CREDIT }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    PaymentGatewayOption(
                        method = PaymentMethod.PAYPAL,
                        selected = selectedPaymentMethod == PaymentMethod.PAYPAL,
                        subtitle = "1-Klick PayPal Express & Käuferschutz",
                        onSelect = { selectedPaymentMethod = PaymentMethod.PAYPAL }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PaymentGatewayOption(
                        method = PaymentMethod.MOLLIE,
                        selected = selectedPaymentMethod == PaymentMethod.MOLLIE,
                        subtitle = "Kreditkarte, iDEAL, Klarna, Bancontact",
                        onSelect = { selectedPaymentMethod = PaymentMethod.MOLLIE }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.processPayment(item, selectedPaymentMethod)
                            itemToCheckout = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3B82F6)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Jetzt zahlen (${String.format("%.2f", item.priceEuro)} €)",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { itemToCheckout = null }) {
                        Text("Abbrechen", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
