package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentMethod
import com.example.data.ShopCategory
import com.example.data.ShopItem
import com.example.ui.viewmodel.BabyViewModel

data class CityStoreItem(val id: String, val title: String, val subtitle: String, val price: Double, val emoji: String, val category: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityShoppingScreen(
    viewModel: BabyViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val toastMessage by viewModel.toastMessage.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedItemForCheckout by remember { mutableStateOf<CityStoreItem?>(null) }
    var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.EURO_CREDIT) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    val storeItems = listOf(
        CityStoreItem("toy_set", "Spielwarenladen 🧸", "Bunter Holzbaukasten & Plüschtier", 4.99, "🧸", "Spielzeug"),
        CityStoreItem("ice_cream", "Eisdiele 🍦", "Großer Erdbeer-Schoko-Eisbecher", 2.50, "🍦", "Süßigkeit"),
        CityStoreItem("boutique", "Kinder-Boutique 👕", "Modischer Sommer-Pullover & Mütze", 7.50, "👕", "Kleidung"),
        CityStoreItem("book_store", "Buchhandlung 📚", "Buntes Bilder- und Vorlesebuch", 5.00, "📚", "Bücher"),
        CityStoreItem("bakery", "Bäckerei 🥨", "Frische Butterbrezel & Apfelsaft", 3.00, "🥨", "Snack"),
        CityStoreItem("gift_box", "Geschenkeladen 🎁", "Überraschungs-Geschenkbox für das Kind", 6.00, "🎁", "Geschenk")
    )

    val filteredItems = storeItems.filter {
        if (searchQuery.isBlank()) true
        else it.title.contains(searchQuery, ignoreCase = true) || it.subtitle.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Einkaufen in der City 🛍️", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF3A1E35))
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF2E1A2B), Color(0xFF4C2A47), Color(0xFF1B0F19))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Shopping-Meile in der City 🏙️🛍️",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Bummle durch die Geschäfte, kaufe Spielsachen, Eis oder Kleidung für dein Kind. Unterstützt Startguthaben, PayPal & Mollie!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search field for stores
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Geschäft oder Angebot suchen...", color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Suche", tint = Color.White) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Löschen", tint = Color.White)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF4081),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.25f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        cursorColor = Color(0xFFFF4081)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Geschäfte & Angebote:",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filteredItems.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("Kein Geschäft gefunden 🔍", color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    } else {
                        items(filteredItems) { storeItem ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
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
                                            color = Color(0xFFE91E63).copy(alpha = 0.25f),
                                            modifier = Modifier.size(52.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(text = storeItem.emoji, fontSize = 28.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column {
                                            Text(
                                                text = storeItem.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = storeItem.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${String.format("%.2f", storeItem.price)} €",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFD54F)
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            selectedItemForCheckout = storeItem
                                            selectedPaymentMethod = PaymentMethod.EURO_CREDIT
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFE91E63)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Icon(Icons.Default.ShoppingBag, contentDescription = "Kaufen", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Kaufen")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Checkout Modal with PayPal and Mollie
    selectedItemForCheckout?.let { item ->
        val dummyShopItem = ShopItem(
            id = item.id,
            name = item.title,
            category = ShopCategory.FOOD,
            priceEuro = item.price,
            iconResName = item.emoji,
            description = item.subtitle
        )
        AlertDialog(
            onDismissRequest = { selectedItemForCheckout = null },
            title = {
                Text(text = "City Shopping Checkout 🛍️", fontWeight = FontWeight.Bold)
            },
            icon = { Text(text = item.emoji, fontSize = 36.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.processPayment(dummyShopItem, selectedPaymentMethod)
                        selectedItemForCheckout = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (selectedPaymentMethod) {
                            PaymentMethod.PAYPAL -> Color(0xFF003087)
                            PaymentMethod.MOLLIE -> Color(0xFF0052FF)
                            PaymentMethod.EURO_CREDIT -> Color(0xFFE91E63)
                        }
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Jetzt zahlen (${String.format("%.2f", item.price)} €)", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItemForCheckout = null }) {
                    Text("Abbrechen")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Artikel: ${item.title}", fontWeight = FontWeight.Bold)
                    Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Wähle dein Zahlungs-Gateway:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    // Euro Wallet
                    PaymentGatewayOption(
                        method = PaymentMethod.EURO_CREDIT,
                        selected = selectedPaymentMethod == PaymentMethod.EURO_CREDIT,
                        subtitle = "Verfügbares Startguthaben: ${String.format("%.2f", state.euroBalance)} €",
                        onSelect = { selectedPaymentMethod = PaymentMethod.EURO_CREDIT }
                    )

                    // PayPal
                    PaymentGatewayOption(
                        method = PaymentMethod.PAYPAL,
                        selected = selectedPaymentMethod == PaymentMethod.PAYPAL,
                        subtitle = "PayPal One-Touch & Käuferschutz",
                        onSelect = { selectedPaymentMethod = PaymentMethod.PAYPAL }
                    )

                    // Mollie
                    PaymentGatewayOption(
                        method = PaymentMethod.MOLLIE,
                        selected = selectedPaymentMethod == PaymentMethod.MOLLIE,
                        subtitle = "Kreditkarte, iDEAL, Klarna, EPS",
                        onSelect = { selectedPaymentMethod = PaymentMethod.MOLLIE }
                    )
                }
            }
        )
    }
}
