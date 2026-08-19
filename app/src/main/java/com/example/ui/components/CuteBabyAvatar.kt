package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BabyState
import com.example.data.ShopCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun CuteBabyAvatar(
    state: BabyState,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Map BabyState to DiceBear Avataaars parameters
    val topParam = when (state.equippedHat) {
        "beanie" -> "winterHat2"
        "bow" -> "hijab"
        else -> when (state.hairStyle) {
            "spiky" -> "shortHairTheCaesar"
            "curly" -> "curly"
            "pigtails" -> "longHairCurvy"
            "afro" -> "fro"
            else -> "shortHairShortFlat"
        }
    }

    val hairColorParam = when (state.hairColor) {
        "brown" -> "brown"
        "blonde" -> "blonde"
        "pink" -> "pastelPink"
        "blue" -> "black"
        "rainbow" -> "blondeGolden"
        else -> "brown"
    }

    val clothingParam = when (state.equippedOutfit) {
        "dino" -> "overall"
        "unicorn" -> "hoodie"
        "superhero" -> "shirtCrewNeck"
        "astronaut" -> "shirtCrewNeck"
        "school_uniform" -> "blazerAndShirt"
        else -> "shirtScoopNeck"
    }

    val clothingColorParam = when (state.equippedOutfit) {
        "dino" -> "pastelGreen"
        "unicorn" -> "pastelPink"
        "superhero" -> "red"
        "astronaut" -> "white"
        "school_uniform" -> "black"
        else -> "pastelBlue"
    }

    val accessoriesParam = when (state.equippedGlasses) {
        "sunglasses" -> "sunglasses"
        "nerd" -> "round"
        else -> "blank"
    }

    // Age progression logic for facial features
    val mouthParam = when {
        state.ageMonths <= 12 -> "smile"
        state.ageMonths <= 36 -> "twinkle"
        state.ageMonths <= 72 -> "default"
        else -> "serious"
    }

    val eyesParam = when {
        state.isSleeping -> "close"
        state.ageMonths <= 12 -> "happy"
        else -> "default"
    }

    val encodedSeed = java.net.URLEncoder.encode(state.name.replace(" ", ""), "UTF-8")
    val avatarUrl = "https://api.dicebear.com/9.x/avataaars/png?seed=$encodedSeed&top=$topParam&hairColor=$hairColorParam&clothing=$clothingParam&clothingColor=$clothingColorParam&accessories=$accessoriesParam&mouth=$mouthParam&eyes=$eyesParam&backgroundColor=b6e3f4"

    // Gentle continuous breathing animation
    val infiniteTransition = rememberInfiniteTransition(label = "baby_breath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val auraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_rot"
    )

    // Dedicated Change / Transform Transition State
    val changeScaleAnim = remember { Animatable(1f) }
    val flashGlowAnim = remember { Animatable(0f) }
    var lastEquippedCombo by remember {
        mutableStateOf("${state.equippedOutfit}-${state.hairStyle}-${state.hairColor}-${state.equippedHat}-${state.equippedGlasses}")
    }
    var showSparkleBadge by remember { mutableStateOf(false) }
    var changeLabel by remember { mutableStateOf("") }

    val currentCombo = "${state.equippedOutfit}-${state.hairStyle}-${state.hairColor}-${state.equippedHat}-${state.equippedGlasses}"

    LaunchedEffect(currentCombo) {
        if (currentCombo != lastEquippedCombo) {
            lastEquippedCombo = currentCombo
            showSparkleBadge = true
            
            // Determine what changed for the badge
            val outfit = ShopCatalog.items.find { it.id == state.equippedOutfit }
            val hair = ShopCatalog.items.find { it.id == state.hairStyle }
            changeLabel = "✨ Neuer Style: ${outfit?.name ?: hair?.name ?: "Frisch gestylt"}! ✨"

            // Trigger Pop & Flash Animation Sequence
            coroutineScope.launch {
                // Flash glow up
                launch {
                    flashGlowAnim.animateTo(1f, animationSpec = tween(150, easing = FastOutSlowInEasing))
                    flashGlowAnim.animateTo(0f, animationSpec = tween(450, easing = LinearOutSlowInEasing))
                }
                // Spring Scale bounce
                changeScaleAnim.animateTo(1.18f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                changeScaleAnim.animateTo(0.96f, animationSpec = tween(150))
                changeScaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy))
            }

            delay(1800)
            showSparkleBadge = false
        }
    }

    // Resolve human-readable names for equipped items
    val outfitItem = ShopCatalog.items.find { it.id == state.equippedOutfit }
    val hatItem = ShopCatalog.items.find { it.id == state.equippedHat }
    val glassesItem = ShopCatalog.items.find { it.id == state.equippedGlasses }
    val hairStyleItem = ShopCatalog.items.find { it.id == state.hairStyle }
    val hairColorItem = ShopCatalog.items.find { it.id == state.hairColor }

    val ageYears = state.ageMonths / 12
    val lifeStageText = when {
        state.ageMonths <= 12 -> "Baby 👶"
        state.ageMonths <= 36 -> "Kleinkind 🧒"
        state.ageMonths <= 72 -> "Kindergarten 🎒"
        else -> "Schulkind 📚 ($ageYears J.)"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circular Avatar Container with dynamic neon aura & scale transition
        Box(
            modifier = Modifier
                .size(240.dp)
                .scale(if (state.isSleeping) 0.95f else (breathScale * changeScaleAnim.value)),
            contentAlignment = Alignment.Center
        ) {
            // Dynamic Rotating Neon Aura with change-flash
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .rotate(auraRotation)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (flashGlowAnim.value > 0.05f) Color(0xFFFFD700).copy(alpha = 0.8f * flashGlowAnim.value + 0.4f) else Color(0xFF00E5FF).copy(alpha = 0.45f),
                                if (flashGlowAnim.value > 0.05f) Color(0xFFFF4081).copy(alpha = 0.7f * flashGlowAnim.value + 0.3f) else Color(0xFFD500F9).copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Main 3D Baby Image Circle with dynamic glowing border
            Surface(
                shape = CircleShape,
                color = Color(0xFF121218),
                modifier = Modifier
                    .size(190.dp)
                    .border(
                        width = if (flashGlowAnim.value > 0.05f) 5.dp else 4.dp,
                        brush = Brush.sweepGradient(
                            if (flashGlowAnim.value > 0.05f) listOf(Color(0xFFFFEA00), Color(0xFFFF007F), Color(0xFF00E5FF), Color(0xFFFFEA00))
                            else listOf(Color(0xFF00E5FF), Color(0xFFD500F9), Color(0xFFFFEA00), Color(0xFF00E5FF))
                        ),
                        shape = CircleShape
                    ),
                shadowElevation = if (flashGlowAnim.value > 0.05f) 24.dp else 16.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val isDefaultLuis = state.equippedOutfit == "default" && 
                                        state.equippedHat == "none" && 
                                        state.equippedGlasses == "none" &&
                                        state.hairStyle == "normal" &&
                                        state.hairColor == "brown"

                    if (isDefaultLuis) {
                        Image(
                            painter = painterResource(id = R.drawable.img_baby_avatar),
                            contentDescription = "Default Luis",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val imageRequest = remember(avatarUrl) {
                            ImageRequest.Builder(context)
                                .data(avatarUrl)
                                .crossfade(true)
                                .build()
                        }
                        AsyncImage(
                            model = imageRequest,
                            placeholder = painterResource(id = R.drawable.img_baby_avatar),
                            error = painterResource(id = R.drawable.img_baby_avatar),
                            contentDescription = "Dynamic Baby Avatar",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Transformation Sparkle Overlay during changes
                    if (flashGlowAnim.value > 0.05f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.4f * flashGlowAnim.value),
                                            Color(0xFFFFD54F).copy(alpha = 0.25f * flashGlowAnim.value),
                                            Color.Transparent
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✨", fontSize = 48.sp, modifier = Modifier.scale(flashGlowAnim.value * 1.3f))
                        }
                    }

                    // Sleeping overlay
                    if (state.isSleeping) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "💤", fontSize = 42.sp)
                        }
                    }
                }
            }

            // Equipped Hat overlay badge with transition
            if (state.equippedHat != "none" && hatItem != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 2.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF222233).copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${hatItem.iconResName} ${hatItem.name}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Equipped Glasses overlay badge with transition
            if (state.equippedGlasses != "none" && glassesItem != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-10).dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF222233).copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${glassesItem.iconResName} ${glassesItem.name}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Pop-up Feedback Pill when Look changes
        AnimatedVisibility(
            visible = showSparkleBadge,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }) + scaleIn(),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 }) + scaleOut()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF311B92),
                border = BorderStroke(1.5.dp, Color(0xFFFFD54F)),
                shadowElevation = 8.dp,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = changeLabel,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFEA00)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Changes & Current Appearance Card (Kleidung, Frisur, etc.)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aktueller Look & Entwicklung 🎨",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD54F)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF00E5FF).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = lifeStageText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Outfit info with subtle change pulse
                    AppearanceBadgeItem(
                        icon = outfitItem?.iconResName ?: "👕",
                        label = "Kleidung",
                        value = outfitItem?.name ?: "Standard-Kleidung"
                    )
                    // Hair style & color info
                    AppearanceBadgeItem(
                        icon = hairStyleItem?.iconResName ?: (if (hairColorItem != null) hairColorItem.iconResName else "💇"),
                        label = "Frisur & Farbe",
                        value = "${hairStyleItem?.name ?: "Normal"}, ${hairColorItem?.name ?: "Braun"}"
                    )
                }
            }
        }
    }
}

@Composable
fun AppearanceBadgeItem(icon: String, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
