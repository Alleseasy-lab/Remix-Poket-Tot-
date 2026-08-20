package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PaymentGatewayCheckoutDialog(
    itemTitle: String,
    itemDescription: String,
    priceEuro: Double,
    itemEmoji: String,
    userBalance: Double,
    isTopUp: Boolean = false,
    onDismiss: () -> Unit,
    onPaymentSuccess: (paymentMethod: PaymentMethod, detail: String) -> Unit
) {
    var selectedGateway by remember {
        mutableStateOf(if (isTopUp) PaymentMethod.PAYPAL else if (userBalance >= priceEuro) PaymentMethod.EURO_CREDIT else PaymentMethod.PAYPAL)
    }
    
    // PayPal specific options
    var selectedPayPalOption by remember { mutableStateOf(PayPalOption.EXPRESS) }
    var paypalEmail by remember { mutableStateOf("svegre2@gmail.com") }

    // Mollie specific options
    var selectedMollieSubMethod by remember { mutableStateOf(MollieSubMethod.CREDIT_CARD) }
    var cardNumber by remember { mutableStateOf("4532 •••• •••• 8821") }
    var cardExpiry by remember { mutableStateOf("08/28") }
    var cardCvc by remember { mutableStateOf("742") }
    var ibanInput by remember { mutableStateOf("DE89 3704 0044 0532 0130 00") }

    // Processing animation states
    var isProcessing by remember { mutableStateOf(false) }
    var processingStepText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF131722),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 20.dp)
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
        ) {
            if (isProcessing) {
                // Realistic Gateway Processing Screen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (selectedGateway) {
                        PaymentMethod.PAYPAL -> {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF003087),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🅿️", fontSize = 32.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "PayPal Express Checkout",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        PaymentMethod.MOLLIE -> {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF004488),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("💳", fontSize = 32.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Mollie Payment Gateway",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        PaymentMethod.EURO_CREDIT -> {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("💶", fontSize = 32.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "In-App Euro Wallet",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(
                        color = if (selectedGateway == PaymentMethod.PAYPAL) Color(0xFFFFC439) else Color(0xFF38BDF8),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = processingStepText,
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🔒 256-Bit SSL Verschlüsselung",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Sicher",
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sicheres Payment Gateway",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4ADE80)
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Schließen", tint = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Purchase Target Summary Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1E2433),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.1f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(itemEmoji, fontSize = 26.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = itemTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = itemDescription,
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${String.format("%.2f", priceEuro)} €",
                                color = Color(0xFFFDE047),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "WÄHLE DEIN ZAHLUNGSSYSTEM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Gateway Selection Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // PayPal Tab
                        GatewayTabButton(
                            title = "PayPal",
                            icon = "🅿️",
                            isSelected = selectedGateway == PaymentMethod.PAYPAL,
                            accentColor = Color(0xFFFFC439),
                            modifier = Modifier.weight(1f),
                            onClick = { selectedGateway = PaymentMethod.PAYPAL }
                        )

                        // Mollie Tab
                        GatewayTabButton(
                            title = "Mollie",
                            icon = "💳",
                            isSelected = selectedGateway == PaymentMethod.MOLLIE,
                            accentColor = Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f),
                            onClick = { selectedGateway = PaymentMethod.MOLLIE }
                        )

                        // Euro Wallet Tab (if not a top-up)
                        if (!isTopUp) {
                            GatewayTabButton(
                                title = "Guthaben",
                                icon = "💶",
                                isSelected = selectedGateway == PaymentMethod.EURO_CREDIT,
                                accentColor = Color(0xFF4ADE80),
                                modifier = Modifier.weight(1f),
                                onClick = { selectedGateway = PaymentMethod.EURO_CREDIT }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic Sub-View depending on selected Gateway
                    when (selectedGateway) {
                        PaymentMethod.PAYPAL -> {
                            PayPalGatewaySection(
                                selectedOption = selectedPayPalOption,
                                onSelectOption = { selectedPayPalOption = it },
                                email = paypalEmail,
                                onEmailChange = { paypalEmail = it }
                            )
                        }
                        PaymentMethod.MOLLIE -> {
                            MollieGatewaySection(
                                selectedSubMethod = selectedMollieSubMethod,
                                onSelectSubMethod = { selectedMollieSubMethod = it },
                                cardNumber = cardNumber,
                                onCardNumberChange = { cardNumber = it },
                                cardExpiry = cardExpiry,
                                onCardExpiryChange = { cardExpiry = it },
                                cardCvc = cardCvc,
                                onCardCvcChange = { cardCvc = it },
                                iban = ibanInput,
                                onIbanChange = { ibanInput = it }
                            )
                        }
                        PaymentMethod.EURO_CREDIT -> {
                            EuroWalletSection(
                                userBalance = userBalance,
                                requiredAmount = priceEuro,
                                onTopUpClick = { selectedGateway = PaymentMethod.PAYPAL }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Final Action Button
                    val isActionEnabled = when (selectedGateway) {
                        PaymentMethod.EURO_CREDIT -> userBalance >= priceEuro
                        else -> true
                    }

                    Button(
                        onClick = {
                            isProcessing = true
                            coroutineScope.launch {
                                when (selectedGateway) {
                                    PaymentMethod.PAYPAL -> {
                                        processingStepText = "Verbindung zu PayPal herstellen..."
                                        delay(700)
                                        processingStepText = "PayPal Express Autorisierung läuft..."
                                        delay(800)
                                        processingStepText = "Käuferschutz-Prüfung & Freigabe..."
                                        delay(600)
                                        val detail = "${selectedPayPalOption.title} ($paypalEmail)"
                                        isProcessing = false
                                        onPaymentSuccess(PaymentMethod.PAYPAL, detail)
                                        onDismiss()
                                    }
                                    PaymentMethod.MOLLIE -> {
                                        processingStepText = "Verbindung zum Mollie B.V. Gateway..."
                                        delay(600)
                                        processingStepText = "3D-Secure 2.0 Authentifizierung..."
                                        delay(800)
                                        processingStepText = "Zahlungsbestätigung (${selectedMollieSubMethod.title})..."
                                        delay(600)
                                        val detail = selectedMollieSubMethod.title
                                        isProcessing = false
                                        onPaymentSuccess(PaymentMethod.MOLLIE, detail)
                                        onDismiss()
                                    }
                                    PaymentMethod.EURO_CREDIT -> {
                                        processingStepText = "Guthaben-Abbuchung wird verbucht..."
                                        delay(500)
                                        isProcessing = false
                                        onPaymentSuccess(PaymentMethod.EURO_CREDIT, "In-App Wallet")
                                        onDismiss()
                                    }
                                }
                            }
                        },
                        enabled = isActionEnabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (selectedGateway) {
                                PaymentMethod.PAYPAL -> Color(0xFFFFC439)
                                PaymentMethod.MOLLIE -> Color(0xFF0284C7)
                                PaymentMethod.EURO_CREDIT -> Color(0xFF16A34A)
                            },
                            contentColor = when (selectedGateway) {
                                PaymentMethod.PAYPAL -> Color(0xFF003087)
                                else -> Color.White
                            }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        when (selectedGateway) {
                            PaymentMethod.PAYPAL -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🅿️", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Mit PayPal zahlen (${String.format("%.2f", priceEuro)} €)",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                            PaymentMethod.MOLLIE -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("💳", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Mit Mollie zahlen (${String.format("%.2f", priceEuro)} €)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                            PaymentMethod.EURO_CREDIT -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("💶", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Vom Guthaben zahlen (${String.format("%.2f", priceEuro)} €)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "SSL verschlüsselt • Geprüfte Sicherheit • Sofortige Freischaltung",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun GatewayTabButton(
    title: String,
    icon: String,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.18f) else Color(0xFF1E2433),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accentColor else Color.White.copy(alpha = 0.08f)
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) accentColor else Color.LightGray
            )
        }
    }
}

@Composable
fun PayPalGatewaySection(
    selectedOption: PayPalOption,
    onSelectOption: (PayPalOption) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF003087).copy(alpha = 0.2f),
            border = BorderStroke(1.dp, Color(0xFF003087).copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🅿️", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PayPal Checkout & Käuferschutz",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFC439),
                            fontSize = 13.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF003087)
                    ) {
                        Text(
                            text = "Verified",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // PayPal Account Email Display / Edit
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("PayPal E-Mail-Konto", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFFFFC439), modifier = Modifier.size(16.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFC439),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFFFC439)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "PayPal Zahlungsart wählen:",
            fontSize = 11.sp,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        PayPalOption.values().forEach { opt ->
            val isSelected = selectedOption == opt
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) Color(0xFFFFC439).copy(alpha = 0.15f) else Color(0xFF1A2234),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) Color(0xFFFFC439) else Color.White.copy(alpha = 0.06f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onSelectOption(opt) }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelectOption(opt) },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFFFC439))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(opt.icon, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = opt.title,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = opt.subtitle,
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MollieGatewaySection(
    selectedSubMethod: MollieSubMethod,
    onSelectSubMethod: (MollieSubMethod) -> Unit,
    cardNumber: String,
    onCardNumberChange: (String) -> Unit,
    cardExpiry: String,
    onCardExpiryChange: (String) -> Unit,
    cardCvc: String,
    onCardCvcChange: (String) -> Unit,
    iban: String,
    onIbanChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F2942),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💳", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Mollie Payments B.V.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8),
                            fontSize = 13.sp
                        )
                        Text(
                            text = "PCI-DSS Level 1 zertifiziertes Payment Gateway",
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF0284C7)
                ) {
                    Text(
                        text = "3D-Secure 2.0",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Mollie Zahlungsmethode:",
            fontSize = 11.sp,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        MollieSubMethod.values().forEach { method ->
            val isSelected = selectedSubMethod == method
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) Color(0xFF38BDF8).copy(alpha = 0.15f) else Color(0xFF1A2234),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.06f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onSelectSubMethod(method) }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelectSubMethod(method) },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF38BDF8))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(method.icon, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = method.title,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = method.subtitle,
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Expanded Fields if Credit Card or SEPA is selected
        if (selectedSubMethod == MollieSubMethod.CREDIT_CARD) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF131C2D),
                border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Kreditkarten-Daten (Mollie)", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = onCardNumberChange,
                        label = { Text("Kartennummer", fontSize = 10.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = cardExpiry,
                            onValueChange = onCardExpiryChange,
                            label = { Text("MM/YY", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cardCvc,
                            onValueChange = onCardCvcChange,
                            label = { Text("CVC", fontSize = 10.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else if (selectedSubMethod == MollieSubMethod.SEPA) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = iban,
                onValueChange = onIbanChange,
                label = { Text("IBAN für SEPA-Lastschrift", fontSize = 10.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun EuroWalletSection(
    userBalance: Double,
    requiredAmount: Double,
    onTopUpClick: () -> Unit
) {
    val isEnough = userBalance >= requiredAmount
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isEnough) Color(0xFF0F2E1B) else Color(0xFF331515),
        border = BorderStroke(1.dp, if (isEnough) Color(0xFF4ADE80).copy(alpha = 0.4f) else Color(0xFFEF4444).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💶", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "In-App Euro Guthaben",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Aktueller Stand: ${String.format("%.2f", userBalance)} €",
                            color = if (isEnough) Color(0xFF4ADE80) else Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (!isEnough) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Dein Guthaben reicht leider nicht aus (Fehlbetrag: ${String.format("%.2f", requiredAmount - userBalance)} €). Wähle oben PayPal oder Mollie für die Direktzahlung oder lade dein Guthaben auf!",
                    color = Color(0xFFFCA5A5),
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onTopUpClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC439), contentColor = Color(0xFF003087)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guthaben mit PayPal / Mollie aufladen 💳", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "✓ Ausreichend Guthaben vorhanden. Betrag wird direkt von deinem Wallet abgezogen.",
                    color = Color(0xFF86EFAC),
                    fontSize = 11.sp
                )
            }
        }
    }
}
