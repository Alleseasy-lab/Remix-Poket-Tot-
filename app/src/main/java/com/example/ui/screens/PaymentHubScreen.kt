package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.PaymentGatewayCheckoutDialog
import com.example.ui.viewmodel.BabyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHubScreen(
    viewModel: BabyViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val toastMessage by viewModel.toastMessage.collectAsState()

    var showTopUpDialog by remember { mutableStateOf(false) }
    var topUpAmount by remember { mutableStateOf(10.00) }
    var customAmountText by remember { mutableStateOf("") }
    var showCustomInput by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Wallet & TopUp, 1: Gateways & Info, 2: Belege & History

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Zahlungssysteme & Wallet 💳", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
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
                .background(Color(0xFF0F172A))
        ) {
            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF1E293B),
                contentColor = Color(0xFF38BDF8)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Wallet & Aufladen", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("PayPal & Mollie", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Belege (${state.transactions.size})", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // TAB 0: WALLET & TOP UP
                        item {
                            // Premium Wallet Card
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFF0F766E))
                                            )
                                        )
                                        .padding(20.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color.White.copy(alpha = 0.2f),
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("💶", fontSize = 20.sp)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "In-App Euro Wallet",
                                                    color = Color.White.copy(alpha = 0.9f),
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = Color.White.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = "Aktiv & Gesichert",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(20.dp))

                                        Text(
                                            text = "VERFÜGBARES GUTHABEN",
                                            color = Color.White.copy(alpha = 0.7f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${String.format("%.2f", state.euroBalance)} €",
                                            color = Color.White,
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.Black.copy(alpha = 0.3f),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("🅿️", fontSize = 12.sp)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("PayPal Express", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.Black.copy(alpha = 0.3f),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("💳", fontSize = 12.sp)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Mollie Payments", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "GUTHABEN AUFLADEN ⚡",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        item {
                            // Top up packages
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                val topUpPacks = listOf(
                                    Triple(5.00, "Starter-Paket", "Ideal für Snacks & Spielsachen"),
                                    Triple(10.00, "Beliebtes Paket", "Für neue Kleidung & Frisuren"),
                                    Triple(25.00, "Familien-Paket", "Große Auswahl & Möbelstücke"),
                                    Triple(50.00, "Deluxe Mega-Paket", "Komplette Ausstattung & Sonder-Items")
                                )

                                topUpPacks.forEach { (amt, title, desc) ->
                                    TopUpPackageCard(
                                        amount = amt,
                                        title = title,
                                        description = desc,
                                        onPayClick = {
                                            topUpAmount = amt
                                            showTopUpDialog = true
                                        }
                                    )
                                }

                                // Custom Amount Box
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("✨", fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Individueller Wunschbetrag", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                            }
                                            TextButton(onClick = { showCustomInput = !showCustomInput }) {
                                                Text(if (showCustomInput) "Schließen" else "Eingeben", color = Color(0xFF38BDF8))
                                            }
                                        }

                                        if (showCustomInput) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = customAmountText,
                                                    onValueChange = { customAmountText = it.filter { char -> char.isDigit() || char == '.' } },
                                                    label = { Text("Betrag in €") },
                                                    placeholder = { Text("z.B. 15.00") },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Button(
                                                    onClick = {
                                                        val parsed = customAmountText.toDoubleOrNull()
                                                        if (parsed != null && parsed > 0.5) {
                                                            topUpAmount = parsed
                                                            showTopUpDialog = true
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Aufladen")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // TAB 1: INTEGRATED PAYMENT SYSTEMS (PAYPAL & MOLLIE)
                        item {
                            // PayPal Showcase Card
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF003087).copy(alpha = 0.25f)),
                                border = BorderStroke(1.5.dp, Color(0xFFFFC439)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("🅿️", fontSize = 28.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("PayPal Gateway", fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFC439), fontSize = 16.sp)
                                                Text("PayPal Europe S.à r.l. et Cie, S.C.A.", color = Color.LightGray, fontSize = 11.sp)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFFFC439)
                                        ) {
                                            Text(
                                                "1-Klick Aktiv",
                                                color = Color(0xFF003087),
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Funktionen des PayPal-Systems:",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    PaymentFeatureBullet("⚡ PayPal Express", "Sofortiger Checkout ohne manuelle Passworteingabe")
                                    PaymentFeatureBullet("🛡️ PayPal Käuferschutz", "Vollständige Absicherung jeder Transaktion")
                                    PaymentFeatureBullet("📅 Später Bezahlen", "In 30 Tagen oder bequemen Raten zahlen")
                                    PaymentFeatureBullet("🏦 Bank & Guthaben", "Direkte Abbuchung von hinterlegten Konten")

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            topUpAmount = 10.00
                                            showTopUpDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFC439),
                                            contentColor = Color(0xFF003087)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("10,00 € via PayPal aufladen 🅿️", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

                        item {
                            // Mollie Showcase Card
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C4A6E).copy(alpha = 0.25f)),
                                border = BorderStroke(1.5.dp, Color(0xFF38BDF8)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("💳", fontSize = 28.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("Mollie Gateway", fontWeight = FontWeight.ExtraBold, color = Color(0xFF38BDF8), fontSize = 16.sp)
                                                Text("Mollie B.V. • Amsterdam / Europe", color = Color.LightGray, fontSize = 11.sp)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF0284C7)
                                        ) {
                                            Text(
                                                "Multi-Payment",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Unterstützte Mollie Zahlungsmethoden:",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    PaymentFeatureBullet("💳 Kredit- & Debitkarten", "Visa, Mastercard, American Express (3D-Secure 2.0)")
                                    PaymentFeatureBullet("🛍️ Klarna Sofort & Rechnung", "Kauf auf Rechnung & flexible Raten")
                                    PaymentFeatureBullet("🏦 iDEAL & Giropay", "Echtzeit-Überweisung über deine Hausbank")
                                    PaymentFeatureBullet("🇧🇪 Bancontact & Payconiq", "Belgischer Standard für sichere Sofortzahlung")
                                    PaymentFeatureBullet("💶 SEPA Lastschrift", "Bequemer Lastschrifteinzug per IBAN")
                                    PaymentFeatureBullet("📱 Google Pay / Apple Pay", "Biometrische 1-Touch Zahlung")

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            topUpAmount = 10.00
                                            showTopUpDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0284C7),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("10,00 € via Mollie aufladen 💳", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // TAB 2: BELEGE & TRANSAKTIONSHISTORIE
                        if (state.transactions.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF1E293B),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("🧾", fontSize = 42.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Noch keine Transaktions-Belege", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Kaufe etwas im Shop oder lade dein Guthaben via PayPal/Mollie auf, um hier die Belege zu sehen.",
                                            color = Color.Gray,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            items(state.transactions) { tx ->
                                TransactionReceiptCard(tx = tx)
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Checkout Dialog for Top-Up
    if (showTopUpDialog) {
        PaymentGatewayCheckoutDialog(
            itemTitle = "Guthaben-Aufladung (${String.format("%.2f", topUpAmount)} €)",
            itemDescription = "Aufladung deines In-App Euro Wallets",
            priceEuro = topUpAmount,
            itemEmoji = "💶",
            userBalance = state.euroBalance,
            isTopUp = true,
            onDismiss = { showTopUpDialog = false },
            onPaymentSuccess = { paymentMethod, detail ->
                viewModel.topUpEuroBalance(topUpAmount, paymentMethod, detail)
            }
        )
    }
}

@Composable
fun TopUpPackageCard(
    amount: Double,
    title: String,
    description: String,
    onPayClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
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
                    color = Color(0xFF0284C7).copy(alpha = 0.2f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (amount >= 25.0) "💰" else "💶", fontSize = 24.sp)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "+${String.format("%.2f", amount)} € $title",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        text = description,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }

            Button(
                onClick = onPayClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "${String.format("%.2f", amount)} € 💳",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun PaymentFeatureBullet(title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("• ", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            Text(desc, color = Color.LightGray, fontSize = 10.sp)
        }
    }
}

@Composable
fun TransactionReceiptCard(tx: TransactionRecord) {
    val dateStr = remember(tx.timestamp) {
        val sdf = SimpleDateFormat("dd.MM.yyyy • HH:mm:ss", Locale.GERMAN)
        sdf.format(Date(tx.timestamp))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tx.paymentMethod.icon, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tx.title,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = "${String.format("%.2f", tx.amount)} €",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (tx.title.contains("Guthaben-Aufladung")) Color(0xFF4ADE80) else Color(0xFFFDE047),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Divider(color = Color.White.copy(alpha = 0.06f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Gateway: ${tx.paymentMethod.displayName}",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
                Text(
                    text = dateStr,
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            if (tx.subMethodDetail.isNotEmpty()) {
                Text(
                    text = "Detail: ${tx.subMethodDetail}",
                    color = Color(0xFF38BDF8),
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ref: ${tx.referenceId}",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF16A34A).copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "✓ ${tx.status}",
                        color = Color(0xFF4ADE80),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
