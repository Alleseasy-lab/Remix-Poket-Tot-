package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
fun ShopScreen(viewModel: BabyViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var selectedCategory by remember { mutableStateOf<ShopCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var itemToCheckout by remember { mutableStateOf<ShopItem?>(null) }
    var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.EURO_CREDIT) }
    var showTransactionHistory by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val categories = listOf(
        null to "Alles",
        ShopCategory.FOOD to "Essen & Brei 🍼",
        ShopCategory.ROOM_FURNITURE to "Möbel 🛏️",
        ShopCategory.SCHOOL_ITEM to "Kita & Schule 🎒",
        ShopCategory.OUTFIT to "Kleidung 👕",
        ShopCategory.HAT to "Mützen 👑",
        ShopCategory.HAIR_STYLE to "Frisuren 💇",
        ShopCategory.HAIR_COLOR to "Haarfarbe 🎨",
        ShopCategory.EURO_TOPUP to "Euro Guthaben 💶"
    )

    val baseItems = if (selectedCategory == null) {
        ShopCatalog.items
    } else {
        ShopCatalog.items.filter { it.category == selectedCategory }
    }

    val filteredItems = baseItems.filter { item ->
        if (searchQuery.isBlank()) true
        else item.name.contains(searchQuery, ignoreCase = true) || item.description.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Euro Shop & Payment 🛒", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                actions = {
                    IconButton(onClick = { showTransactionHistory = true }) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Transaktionen", tint = MaterialTheme.colorScheme.primary)
                    }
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
            // Search Input with rock-solid OutlinedTextField
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Artikel suchen...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Suche") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Löschen")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Category Filter Chips
            ScrollableTabRow(
                selectedTabIndex = categories.indexOfFirst { it.first == selectedCategory }.coerceAtLeast(0),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                categories.forEach { (cat, title) ->
                    Tab(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        text = { Text(title, fontWeight = FontWeight.Medium) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Item List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                if (filteredItems.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Keine passenden Artikel gefunden 🔍", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(filteredItems) { item ->
                        val isOwned = when (item.category) {
                            ShopCategory.OUTFIT -> state.unlockedOutfits.contains(item.id)
                            ShopCategory.HAT -> state.unlockedHats.contains(item.id)
                            ShopCategory.GLASSES -> state.unlockedGlasses.contains(item.id)
                            ShopCategory.HAIR_STYLE -> state.unlockedHairStyles.contains(item.id)
                            ShopCategory.HAIR_COLOR -> state.unlockedHairColors.contains(item.id)
                            ShopCategory.ROOM_FURNITURE -> state.unlockedFurniture.contains(item.id)
                            else -> false
                        }

                        val isEquipped = when (item.category) {
                            ShopCategory.OUTFIT -> state.equippedOutfit == item.id
                            ShopCategory.HAT -> state.equippedHat == item.id
                            ShopCategory.GLASSES -> state.equippedGlasses == item.id
                            ShopCategory.HAIR_STYLE -> state.hairStyle == item.id
                            ShopCategory.HAIR_COLOR -> state.hairColor == item.id
                            ShopCategory.ROOM_FURNITURE -> state.equippedBed == item.id || state.equippedCarpet == item.id || state.equippedWardrobe == item.id || state.equippedToyBox == item.id || state.equippedDesk == item.id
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
                                    // Open Payment Gateway Modal
                                    itemToCheckout = item
                                    selectedPaymentMethod = if (item.category == ShopCategory.EURO_TOPUP) PaymentMethod.PAYPAL else PaymentMethod.EURO_CREDIT
                                }
                            }
                        )
                    }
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

    // Transaction History Dialog
    if (showTransactionHistory) {
        AlertDialog(
            onDismissRequest = { showTransactionHistory = false },
            title = { Text("Transaktions-Belege 🧾", fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            confirmButton = {
                Button(onClick = { showTransactionHistory = false }) {
                    Text("Schließen")
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp)
                ) {
                    if (state.transactions.isEmpty()) {
                        Text(
                            text = "Noch keine Transaktionen durchgeführt.\nDein 10,00 € Euro-Startguthaben ist voll einsatzbereit! 💶",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.transactions) { tx ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = tx.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(text = "${String.format("%.2f", tx.amount)} €", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(text = "Gateway: ${tx.paymentMethod.displayName} (${tx.paymentMethod.provider})", fontSize = 11.sp)
                                        Text(text = "Ref: ${tx.referenceId} • ${tx.status}", fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun PaymentGatewayOption(
    method: PaymentMethod,
    selected: Boolean,
    subtitle: String,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onSelect
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "${method.icon} ${method.displayName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = method.provider,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ShopItemCard(
    item: ShopItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    onBuyOrEquip: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = item.iconResName, fontSize = 28.sp)
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (item.category == ShopCategory.EURO_TOPUP) "+${String.format("%.2f", item.priceEuro)} € Guthaben" else "${String.format("%.2f", item.priceEuro)} €",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                item.category == ShopCategory.EURO_TOPUP -> {
                    Button(
                        onClick = onBuyOrEquip,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("Aufladen 💳")
                    }
                }
                isEquipped -> {
                    FilledTonalButton(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Aktiv ✨")
                    }
                }
                isOwned -> {
                    Button(
                        onClick = onBuyOrEquip,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Anziehen")
                    }
                }
                else -> {
                    Button(
                        onClick = onBuyOrEquip,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Kaufen")
                    }
                }
            }
        }
    }
}
