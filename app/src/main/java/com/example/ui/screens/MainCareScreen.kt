package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.BabySound
import com.example.ui.components.BabySoundStudioDialog
import com.example.ui.components.CuteBabyAvatar
import com.example.ui.viewmodel.BabyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCareScreen(
    viewModel: BabyViewModel,
    onNavigateToShop: () -> Unit,
    onNavigateToHairdresser: () -> Unit,
    onNavigateToKinderzimmer: () -> Unit,
    onNavigateToSchool: () -> Unit,
    onNavigateToZoo: () -> Unit,
    onNavigateToCity: () -> Unit,
    onNavigateToLifeEvents: () -> Unit,
    onNavigateToPaymentHub: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    var showFeedDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showTalkDialog by remember { mutableStateOf(false) }
    var showSoundStudio by remember { mutableStateOf(false) }
    
    var renameInput by remember { mutableStateOf("") }
    var talkInput by remember { mutableStateOf("") }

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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                renameInput = state.name.replace("👶", "").trim()
                                showRenameDialog = true
                            }
                            .padding(4.dp)
                    ) {
                        Text(text = "👶 ${state.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Name bearbeiten",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${state.ageMonths} Mon.",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    // Sound Studio & Mute button in TopBar
                    IconButton(
                        onClick = { viewModel.toggleMute() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isSoundMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = "Audio stummschalten",
                            tint = if (state.isSoundMuted) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { showSoundStudio = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.MusicNote,
                            contentDescription = "Sound Studio",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { onNavigateToPaymentHub() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Euro, contentDescription = "Guthaben", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${String.format("%.2f", state.euroBalance)} €",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(Icons.Default.AddCircle, contentDescription = "Aufladen", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E1E2C), Color(0xFF2D2D44), Color(0xFF121218))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Stat Bars Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatBar(label = "Hunger 🍼", value = state.hunger, color = Color(0xFF4CAF50))
                        Spacer(modifier = Modifier.height(8.dp))
                        StatBar(label = "Glück 🧸", value = state.happiness, color = Color(0xFFFF9800))
                        Spacer(modifier = Modifier.height(8.dp))
                        StatBar(label = "Energie ⚡", value = state.energy, color = Color(0xFF2196F3))
                        Spacer(modifier = Modifier.height(8.dp))
                        StatBar(label = "Hygiene 🛁", value = state.hygiene, color = Color(0xFF00BCD4))
                    }
                }

                // Baby Visual Avatar Center Stage
                CuteBabyAvatar(
                    state = state,
                    onAvatarClick = { viewModel.tapBabyAvatar() },
                    onTickleClick = { viewModel.tickleBaby() }
                )

                // Quick Talk / Message input button
                Button(
                    onClick = {
                        talkInput = ""
                        showTalkDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B0FF)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Sprechen", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mit ${state.name} sprechen 💬 (Texteingabe)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                // Navigation Row: Kinderzimmer, Schule, Shop, Frisör, Zoo, City, Feste
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateToKinderzimmer,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = "Kinderzimmer", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kinderzimmer 🧸", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = onNavigateToSchool,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.School, contentDescription = "Schule", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kita & Schule 🏫", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateToShop,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Shop", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Euro Shop 🛒", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = onNavigateToHairdresser,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.ContentCut, contentDescription = "Frisör", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Frisör Salon ✂️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateToZoo,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Pets, contentDescription = "Zoo", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Zoo Ausflug 🦁", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = onNavigateToCity,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Store, contentDescription = "City", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("City Shopping 🛍️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = onNavigateToLifeEvents,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = "Feste", tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Geburtstag, Kommunion & Feste 🎉🎂⛪", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = onNavigateToPaymentHub,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Payment, contentDescription = "Zahlungssysteme", tint = Color(0xFFFFC439), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Zahlungssysteme: PayPal 🅿️ & Mollie 💳 • Aufladen", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }

                // Action Buttons Grid (Feed, Play, Sleep, Clean)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CareActionButton(
                        icon = "🍼",
                        label = "Füttern",
                        modifier = Modifier.weight(1f),
                        onClick = { showFeedDialog = true }
                    )
                    CareActionButton(
                        icon = "🧸",
                        label = "Spielen",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.playWithBaby() }
                    )
                    CareActionButton(
                        icon = if (state.isSleeping) "⏰" else "🌙",
                        label = if (state.isSleeping) "Wecken" else "Schlafen",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.toggleSleep() }
                    )
                    CareActionButton(
                        icon = "🛁",
                        label = "Baden",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.cleanBaby() }
                    )
                }
            }
        }
    }

    // Rename Dialog with rock-solid OutlinedTextField
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Name des Kindes anpassen 👶") },
            icon = { Icon(Icons.Default.Edit, contentDescription = "Name ändern", tint = MaterialTheme.colorScheme.primary) },
            confirmButton = {
                Button(
                    onClick = {
                        if (renameInput.isNotBlank()) {
                            viewModel.setBabyName(renameInput.trim())
                        }
                        showRenameDialog = false
                    }
                ) {
                    Text("Speichern")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Abbrechen")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gib den gewünschten Namen für dein Kind ein:")
                    OutlinedTextField(
                        value = renameInput,
                        onValueChange = { if (it.length <= 25) renameInput = it },
                        placeholder = { Text("z. B. Lennard") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (renameInput.isNotBlank()) {
                                    viewModel.setBabyName(renameInput.trim())
                                }
                                showRenameDialog = false
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }

    // Talk / Message Dialog with rock-solid OutlinedTextField
    if (showTalkDialog) {
        AlertDialog(
            onDismissRequest = { showTalkDialog = false },
            title = { Text("Mit ${state.name} sprechen 💬") },
            icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat", tint = Color(0xFF00B0FF)) },
            confirmButton = {
                Button(
                    onClick = {
                        if (talkInput.isNotBlank()) {
                            viewModel.talkToChild(talkInput.trim())
                        }
                        showTalkDialog = false
                    },
                    enabled = talkInput.isNotBlank()
                ) {
                    Text("Senden 💌")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTalkDialog = false }) {
                    Text("Schließen")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sprich mit deinem Kind oder hinterlasse eine liebevolle Nachricht:")
                    OutlinedTextField(
                        value = talkInput,
                        onValueChange = { if (it.length <= 100) talkInput = it },
                        placeholder = { Text("z. B. Ich hab dich lieb! ❤️") },
                        singleLine = false,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (talkInput.isNotBlank()) {
                                    viewModel.talkToChild(talkInput.trim())
                                }
                                showTalkDialog = false
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }

    // Feeding Dialog
    if (showFeedDialog) {
        AlertDialog(
            onDismissRequest = { showFeedDialog = false },
            title = { Text("Kind füttern & versorgen 🍼") },
            icon = { Text("🥣", fontSize = 32.sp) },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFeedDialog = false }) {
                    Text("Abbrechen")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Wähle die passende Mahlzeit:", fontWeight = FontWeight.Bold)
                    Button(onClick = { viewModel.feedBaby("milk"); showFeedDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("🍼 Bio Babymilch (+25 Hunger)")
                    }
                    Button(onClick = { viewModel.feedBaby("porridge"); showFeedDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("🥣 Karotten-Brei (+40 Hunger)")
                    }
                    Button(onClick = { viewModel.feedBaby("fruit_puree"); showFeedDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("🍎 Obstpüree (+30 Hunger)")
                    }
                    Button(onClick = { viewModel.feedBaby("school_snack"); showFeedDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("🥪 Pausenbrot & Saft (+35 Hunger)")
                    }
                }
            }
        )
    }

    // Baby Sound Studio & Soundboard Modal Dialog
    if (showSoundStudio) {
        BabySoundStudioDialog(
            viewModel = viewModel,
            onDismiss = { showSoundStudio = false }
        )
    }
}

@Composable
fun StatBar(label: String, value: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
            Text(text = "${value.toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun CareActionButton(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
