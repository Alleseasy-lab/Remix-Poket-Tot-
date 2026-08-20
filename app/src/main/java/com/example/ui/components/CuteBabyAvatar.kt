package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CuteBabyAvatar(
    state: BabyState,
    modifier: Modifier = Modifier,
    onAvatarClick: () -> Unit = {},
    onTickleClick: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()

    // Breathing and idle movement animations
    val infiniteTransition = rememberInfiniteTransition(label = "baby_breath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val eyeBlink by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3500
                1f at 0
                1f at 3100
                0.05f at 3200
                1f at 3300
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val tearAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tears"
    )

    val auraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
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
            
            val outfit = ShopCatalog.items.find { it.id == state.equippedOutfit }
            val hair = ShopCatalog.items.find { it.id == state.hairStyle }
            val color = ShopCatalog.items.find { it.id == state.hairColor }
            val hat = ShopCatalog.items.find { it.id == state.equippedHat }
            
            changeLabel = when {
                outfit != null && state.equippedOutfit != "default" -> "✨ Neues Outfit: ${outfit.name}! ✨"
                hat != null && state.equippedHat != "none" -> "✨ Neue Mütze: ${hat.name}! ✨"
                hair != null && state.hairStyle != "normal" -> "✨ Neue Frisur: ${hair.name}! ✨"
                color != null && state.hairColor != "brown" -> "✨ Neue Haarfarbe: ${color.name}! ✨"
                else -> "✨ Look angepasst! ✨"
            }

            coroutineScope.launch {
                launch {
                    flashGlowAnim.animateTo(1f, animationSpec = tween(150, easing = FastOutSlowInEasing))
                    flashGlowAnim.animateTo(0f, animationSpec = tween(450, easing = LinearOutSlowInEasing))
                }
                changeScaleAnim.animateTo(1.15f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                changeScaleAnim.animateTo(0.96f, animationSpec = tween(150))
                changeScaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy))
            }

            delay(2000)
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

            // Main Baby Character Rendering Surface
            Surface(
                shape = CircleShape,
                color = Color(0xFF161622),
                onClick = onAvatarClick,
                modifier = Modifier
                    .size(200.dp)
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
                    // Check if default signature Luis look or customized look
                    val isDefaultLuisLook = state.equippedOutfit == "default" && 
                                            state.equippedHat == "none" && 
                                            state.equippedGlasses == "none" && 
                                            state.hairStyle == "normal" && 
                                            state.hairColor == "brown"

                    if (isDefaultLuisLook) {
                        // High-res authentic 3D Luis Portrait from uploaded image
                        Image(
                            painter = painterResource(id = R.drawable.img_luis_character),
                            contentDescription = "Luis 👦",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        // Custom Full Vector Baby Canvas: clothes, hair, face, eyes, hats, glasses
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawBabyCharacter(
                                state = state,
                                blinkFactor = if (state.isSleeping) 0f else eyeBlink,
                                tearOffset = tearAnim
                            )
                        }
                    }

                    // Transformation Sparkle Overlay during changes
                    if (flashGlowAnim.value > 0.05f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.45f * flashGlowAnim.value),
                                            Color(0xFFFFD54F).copy(alpha = 0.3f * flashGlowAnim.value),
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
                                .background(Color(0xFF0B0E23).copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "💤",
                                fontSize = 38.sp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 24.dp, end = 28.dp)
                            )
                        }
                    }
                }
            }

            // Equipped Hat overlay indicator badge
            if (state.equippedHat != "none" && hatItem != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 2.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E1E2E).copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                        shadowElevation = 6.dp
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

            // Equipped Glasses overlay indicator badge
            if (state.equippedGlasses != "none" && glassesItem != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-4).dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E1E2E).copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                        shadowElevation = 6.dp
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

        // Animated Sound Bubble when Baby is producing sound
        AnimatedVisibility(
            visible = state.lastTriggeredSound != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 20 }) + scaleIn(),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -20 }) + scaleOut()
        ) {
            state.lastTriggeredSound?.let { sound ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF4F46E5),
                    border = BorderStroke(1.5.dp, Color(0xFFFDE047)),
                    shadowElevation = 10.dp,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = sound.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${sound.title} 🎵",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 13.sp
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

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Avatar Interaction Bar (Tippen & Kitzeln)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onAvatarClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1).copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("👶 Antippen & Hören", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onTickleClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899).copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("🤭 Kitzeln", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
                        text = "Aktueller Look & Kleidung 🎨",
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
                    // Outfit info
                    AppearanceBadgeItem(
                        icon = outfitItem?.iconResName ?: "👕",
                        label = "Kleidung",
                        value = if (state.equippedOutfit == "default") "Luis Shirt & Jeans" else (outfitItem?.name ?: "Klassischer Body")
                    )
                    // Hair style & color info
                    AppearanceBadgeItem(
                        icon = hairStyleItem?.iconResName ?: "💇",
                        label = "Frisur & Farbe",
                        value = if (state.hairStyle == "normal" && state.hairColor == "brown") "Luis Locken, Braun" else "${hairStyleItem?.name ?: "Frisur"}, ${hairColorItem?.name ?: "Braun"}"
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

/**
 * High-quality vector rendering function that draws the entire baby,
 * dynamically adapting to outfits, hairstyles, hair colors, hats, glasses,
 * mood, age, and sleeping state.
 */
private fun DrawScope.drawBabyCharacter(
    state: BabyState,
    blinkFactor: Float,
    tearOffset: Float
) {
    val w = size.width
    val h = size.height
    val centerX = w / 2f
    val centerY = h / 2f

    // 1. Background Ambience gradient
    val bgColors = when (state.equippedOutfit) {
        "dino" -> listOf(Color(0xFF1E3A2F), Color(0xFF0F172A))
        "unicorn" -> listOf(Color(0xFF3B1E4A), Color(0xFF1E1035))
        "superhero" -> listOf(Color(0xFF3B1E1E), Color(0xFF1E1B4B))
        "astronaut" -> listOf(Color(0xFF172554), Color(0xFF020617))
        "school_uniform" -> listOf(Color(0xFF1E293B), Color(0xFF0F172A))
        else -> listOf(Color(0xFF1E293B), Color(0xFF111827))
    }
    drawRect(
        brush = Brush.radialGradient(
            colors = bgColors,
            center = Offset(centerX, centerY * 0.9f),
            radius = w * 0.7f
        )
    )

    // Superhero Cape (Behind body)
    if (state.equippedOutfit == "superhero") {
        val capePath = Path().apply {
            moveTo(centerX - w * 0.28f, h * 0.68f)
            lineTo(centerX + w * 0.28f, h * 0.68f)
            lineTo(centerX + w * 0.38f, h * 1.05f)
            quadraticBezierTo(centerX, h * 0.98f, centerX - w * 0.38f, h * 1.05f)
            close()
        }
        drawPath(capePath, color = Color(0xFFDC2626))
        drawPath(capePath, color = Color(0xFF991B1B), style = Stroke(width = 3.dp.toPx()))
    }

    // 2. Body & Clothing
    drawBodyAndClothing(
        state = state,
        centerX = centerX,
        h = h,
        w = w
    )

    // 3. Head & Skin Base
    val headRadius = w * 0.27f
    val headCenterY = h * 0.44f
    val skinColor = Color(0xFFFFDFD3)
    val shadowSkin = Color(0xFFF6C8BA)

    // Neck
    drawRoundRect(
        color = shadowSkin,
        topLeft = Offset(centerX - w * 0.08f, headCenterY + headRadius * 0.7f),
        size = Size(w * 0.16f, h * 0.14f),
        cornerRadius = CornerRadius(12.dp.toPx())
    )

    // Chubby Ears
    drawCircle(
        color = skinColor,
        radius = headRadius * 0.26f,
        center = Offset(centerX - headRadius * 0.98f, headCenterY + headRadius * 0.05f)
    )
    drawCircle(
        color = shadowSkin,
        radius = headRadius * 0.14f,
        center = Offset(centerX - headRadius * 0.98f, headCenterY + headRadius * 0.05f)
    )
    drawCircle(
        color = skinColor,
        radius = headRadius * 0.26f,
        center = Offset(centerX + headRadius * 0.98f, headCenterY + headRadius * 0.05f)
    )
    drawCircle(
        color = shadowSkin,
        radius = headRadius * 0.14f,
        center = Offset(centerX + headRadius * 0.98f, headCenterY + headRadius * 0.05f)
    )

    // Head base circle with subtle shading
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF0E8), skinColor, shadowSkin),
            center = Offset(centerX, headCenterY - headRadius * 0.2f),
            radius = headRadius * 1.1f
        ),
        radius = headRadius,
        center = Offset(centerX, headCenterY)
    )

    // Rosy Blushing Cheeks
    val blushColor = Color(0xFFFF8DA1).copy(alpha = 0.45f)
    drawCircle(
        color = blushColor,
        radius = headRadius * 0.22f,
        center = Offset(centerX - headRadius * 0.52f, headCenterY + headRadius * 0.24f)
    )
    drawCircle(
        color = blushColor,
        radius = headRadius * 0.22f,
        center = Offset(centerX + headRadius * 0.52f, headCenterY + headRadius * 0.24f)
    )

    // 4. Hairstyles & Colors (Drawn on head before hat & glasses)
    drawHair(
        state = state,
        centerX = centerX,
        headCenterY = headCenterY,
        headRadius = headRadius,
        w = w
    )

    // 5. Facial Features (Eyes, Mouth, Eyebrows)
    drawFaceFeatures(
        state = state,
        centerX = centerX,
        headCenterY = headCenterY,
        headRadius = headRadius,
        blinkFactor = blinkFactor,
        tearOffset = tearOffset
    )

    // 6. Hats & Head Accessories (Drawn above hair)
    drawHats(
        state = state,
        centerX = centerX,
        headCenterY = headCenterY,
        headRadius = headRadius,
        w = w
    )

    // 7. Glasses & Eyewear
    drawGlasses(
        state = state,
        centerX = centerX,
        headCenterY = headCenterY,
        headRadius = headRadius,
        w = w
    )
}

/**
 * Draws the character's clothing and torso based on equipped outfit
 */
private fun DrawScope.drawBodyAndClothing(
    state: BabyState,
    centerX: Float,
    h: Float,
    w: Float
) {
    val bodyTopY = h * 0.62f
    val bodyWidth = w * 0.58f
    val bodyHeight = h * 0.45f

    when (state.equippedOutfit) {
        "dino" -> {
            // Dinosaur Onesie in bright dino green with spikes & belly
            val suitGreen = Color(0xFF22C55E)
            val darkGreen = Color(0xFF15803D)
            val bellyYellow = Color(0xFFFEF08A)

            // Dinosaur hood back spikes on shoulders
            val leftSpike = Path().apply {
                moveTo(centerX - bodyWidth * 0.45f, bodyTopY + 10f)
                lineTo(centerX - bodyWidth * 0.6f, bodyTopY + 25f)
                lineTo(centerX - bodyWidth * 0.42f, bodyTopY + 45f)
                close()
            }
            drawPath(leftSpike, color = Color(0xFFF97316))
            val rightSpike = Path().apply {
                moveTo(centerX + bodyWidth * 0.45f, bodyTopY + 10f)
                lineTo(centerX + bodyWidth * 0.6f, bodyTopY + 25f)
                lineTo(centerX + bodyWidth * 0.42f, bodyTopY + 45f)
                close()
            }
            drawPath(rightSpike, color = Color(0xFFF97316))

            // Body oval
            drawRoundRect(
                color = suitGreen,
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(36.dp.toPx())
            )

            // Cute yellow dino belly patch
            drawOval(
                color = bellyYellow,
                topLeft = Offset(centerX - bodyWidth * 0.28f, bodyTopY + 15f),
                size = Size(bodyWidth * 0.56f, bodyHeight * 0.7f)
            )

            // Dino spots
            drawCircle(color = darkGreen.copy(alpha = 0.5f), radius = 8f, center = Offset(centerX - bodyWidth * 0.35f, bodyTopY + 30f))
            drawCircle(color = darkGreen.copy(alpha = 0.5f), radius = 6f, center = Offset(centerX + bodyWidth * 0.35f, bodyTopY + 40f))
            drawCircle(color = darkGreen.copy(alpha = 0.5f), radius = 7f, center = Offset(centerX - bodyWidth * 0.3f, bodyTopY + 70f))
        }
        "unicorn" -> {
            // Magical Pastel Unicorn Jumpsuit (Pink & Lavender with Rainbow & Stars)
            val pinkColor = Color(0xFFF472B6)
            val purpleColor = Color(0xFFC084FC)

            drawRoundRect(
                brush = Brush.verticalGradient(listOf(pinkColor, purpleColor)),
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(36.dp.toPx())
            )

            // Starry White Belly Patch
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(centerX - bodyWidth * 0.26f, bodyTopY + 15f),
                size = Size(bodyWidth * 0.52f, bodyHeight * 0.65f)
            )

            // Rainbow chest emblem
            val rainbowColors = listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF69F0AE), Color(0xFF40C4FF))
            for (i in rainbowColors.indices) {
                drawArc(
                    color = rainbowColors[i],
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(centerX - 24f + i * 4f, bodyTopY + 30f + i * 4f),
                    size = Size(48f - i * 8f, 32f - i * 8f),
                    style = Stroke(width = 4f)
                )
            }
        }
        "superhero" -> {
            // Superhero Suit: Royal Blue & Red with Yellow Star Shield
            val blueSuit = Color(0xFF2563EB)
            val redCollar = Color(0xFFDC2626)
            val goldShield = Color(0xFFFBBF24)

            drawRoundRect(
                color = blueSuit,
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(36.dp.toPx())
            )

            // Red chest V-stripe
            val vPath = Path().apply {
                moveTo(centerX - bodyWidth * 0.4f, bodyTopY)
                lineTo(centerX, bodyTopY + 40f)
                lineTo(centerX + bodyWidth * 0.4f, bodyTopY)
                lineTo(centerX + bodyWidth * 0.3f, bodyTopY)
                lineTo(centerX, bodyTopY + 30f)
                lineTo(centerX - bodyWidth * 0.3f, bodyTopY)
                close()
            }
            drawPath(vPath, color = redCollar)

            // Golden Superhero Shield / Star Emblem on chest
            val shieldPath = Path().apply {
                moveTo(centerX, bodyTopY + 30f)
                lineTo(centerX + 24f, bodyTopY + 42f)
                lineTo(centerX + 18f, bodyTopY + 70f)
                lineTo(centerX, bodyTopY + 84f)
                lineTo(centerX - 18f, bodyTopY + 70f)
                lineTo(centerX - 24f, bodyTopY + 42f)
                close()
            }
            drawPath(shieldPath, color = goldShield)
            drawPath(shieldPath, color = Color(0xFFD97706), style = Stroke(width = 2.dp.toPx()))

            // Little Star in shield
            drawCircle(color = Color.White, radius = 6f, center = Offset(centerX, bodyTopY + 54f))
        }
        "astronaut" -> {
            // Space White Astronaut Suit with tech collar, straps and mission badge
            val spaceWhite = Color(0xFFF8FAFC)
            val darkNavy = Color(0xFF1E293B)
            val orangeAccent = Color(0xFFF97316)

            drawRoundRect(
                color = spaceWhite,
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(36.dp.toPx())
            )

            // Tech collar
            drawRoundRect(
                color = darkNavy,
                topLeft = Offset(centerX - bodyWidth * 0.35f, bodyTopY - 4f),
                size = Size(bodyWidth * 0.7f, 18.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx())
            )

            // Orange utility harness straps
            drawLine(
                color = orangeAccent,
                start = Offset(centerX - bodyWidth * 0.25f, bodyTopY + 16f),
                end = Offset(centerX - bodyWidth * 0.25f, bodyTopY + bodyHeight),
                strokeWidth = 10f
            )
            drawLine(
                color = orangeAccent,
                start = Offset(centerX + bodyWidth * 0.25f, bodyTopY + 16f),
                end = Offset(centerX + bodyWidth * 0.25f, bodyTopY + bodyHeight),
                strokeWidth = 10f
            )

            // Mission patch on chest
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(centerX - 18f, bodyTopY + 36f),
                size = Size(36f, 26f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            drawCircle(color = Color(0xFFEF4444), radius = 5f, center = Offset(centerX, bodyTopY + 49f))
        }
        "school_uniform" -> {
            // Smart Navy School Blazer with White Shirt & Striped Tie
            val blazerNavy = Color(0xFF1E3A8A)
            val shirtWhite = Color(0xFFFFFFFF)
            val tieRed = Color(0xFFB91C1C)

            // Base navy jacket
            drawRoundRect(
                color = blazerNavy,
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(36.dp.toPx())
            )

            // White shirt V-neck area
            val shirtPath = Path().apply {
                moveTo(centerX - bodyWidth * 0.22f, bodyTopY)
                lineTo(centerX + bodyWidth * 0.22f, bodyTopY)
                lineTo(centerX, bodyTopY + 65f)
                close()
            }
            drawPath(shirtPath, color = shirtWhite)

            // Red school tie
            val tiePath = Path().apply {
                moveTo(centerX - 10f, bodyTopY + 8f)
                lineTo(centerX + 10f, bodyTopY + 8f)
                lineTo(centerX + 12f, bodyTopY + 55f)
                lineTo(centerX, bodyTopY + 72f)
                lineTo(centerX - 12f, bodyTopY + 55f)
                close()
            }
            drawPath(tiePath, color = tieRed)

            // Golden jacket buttons
            drawCircle(color = Color(0xFFFBBF24), radius = 5f, center = Offset(centerX - 18f, bodyTopY + 80f))
            drawCircle(color = Color(0xFFFBBF24), radius = 5f, center = Offset(centerX + 18f, bodyTopY + 80f))
        }
        else -> {
            // Default Luis Signature Style: White T-Shirt with blue "LUIS" print & Gold Chain necklace
            val shirtWhite = Color(0xFFFFFFFF)
            val collarBlue = Color(0xFF2563EB)
            val printBlue = Color(0xFF1E40AF)
            val goldColor = Color(0xFFF59E0B)
            val shortsDenim = Color(0xFF1D4ED8)

            // White T-Shirt Body
            drawRoundRect(
                color = shirtWhite,
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(24.dp.toPx())
            )

            // Soft shadow under sleeves / hem
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(centerX - bodyWidth / 2f, bodyTopY + bodyHeight * 0.85f),
                size = Size(bodyWidth, bodyHeight * 0.15f),
                cornerRadius = CornerRadius(12.dp.toPx())
            )

            // Gold chain necklace around neck
            drawArc(
                color = goldColor,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(centerX - bodyWidth * 0.22f, bodyTopY - 4f),
                size = Size(bodyWidth * 0.44f, 28f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
            // Golden pendant on chain
            drawCircle(
                color = goldColor,
                radius = 6f,
                center = Offset(centerX, bodyTopY + 24f)
            )
            drawCircle(
                color = Color(0xFFFEF08A),
                radius = 2.5f,
                center = Offset(centerX - 1f, bodyTopY + 23f)
            )

            // Shirt collar detail
            drawArc(
                color = collarBlue.copy(alpha = 0.35f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - bodyWidth * 0.24f, bodyTopY - 6f),
                size = Size(bodyWidth * 0.48f, 22f),
                style = Stroke(width = 3.5f)
            )

            // Stylish "LUIS" letter logo badge on white shirt
            val logoWidth = bodyWidth * 0.42f
            val logoHeight = 22.dp.toPx()
            val logoY = bodyTopY + 34f
            
            drawRoundRect(
                color = Color(0xFFEFF6FF),
                topLeft = Offset(centerX - logoWidth / 2f, logoY),
                size = Size(logoWidth, logoHeight),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
            drawRoundRect(
                color = printBlue.copy(alpha = 0.4f),
                topLeft = Offset(centerX - logoWidth / 2f, logoY),
                size = Size(logoWidth, logoHeight),
                cornerRadius = CornerRadius(8.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Draw clean geometric stylized "LUIS" letters
            val letterY = logoY + 5f
            val letterH = logoHeight - 10f
            val startX = centerX - logoWidth * 0.38f

            // 'L'
            drawLine(printBlue, Offset(startX, letterY), Offset(startX, letterY + letterH), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(printBlue, Offset(startX, letterY + letterH), Offset(startX + 8f, letterY + letterH), strokeWidth = 3.5f, cap = StrokeCap.Round)

            // 'U'
            val uX = startX + 13f
            drawLine(printBlue, Offset(uX, letterY), Offset(uX, letterY + letterH - 3f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawArc(printBlue, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(uX, letterY + letterH - 6f), size = Size(8f, 6f), style = Stroke(width = 3.5f))
            drawLine(printBlue, Offset(uX + 8f, letterY), Offset(uX + 8f, letterY + letterH - 3f), strokeWidth = 3.5f, cap = StrokeCap.Round)

            // 'I'
            val iX = uX + 14f
            drawLine(printBlue, Offset(iX, letterY), Offset(iX, letterY + letterH), strokeWidth = 3.5f, cap = StrokeCap.Round)

            // 'S'
            val sX = iX + 9f
            drawLine(printBlue, Offset(sX + 8f, letterY), Offset(sX + 2f, letterY), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(printBlue, Offset(sX + 1f, letterY), Offset(sX + 1f, letterY + letterH * 0.5f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(printBlue, Offset(sX + 1f, letterY + letterH * 0.5f), Offset(sX + 8f, letterY + letterH * 0.5f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(printBlue, Offset(sX + 8f, letterY + letterH * 0.5f), Offset(sX + 8f, letterY + letterH), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(printBlue, Offset(sX + 8f, letterY + letterH), Offset(sX, letterY + letterH), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
    }
}

/**
 * Draws the customized hairstyle and hair color
 */
private fun DrawScope.drawHair(
    state: BabyState,
    centerX: Float,
    headCenterY: Float,
    headRadius: Float,
    w: Float
) {
    // Determine Hair Color
    val hairColor = when (state.hairColor) {
        "blonde" -> Color(0xFFFBBF24)
        "pink" -> Color(0xFFF472B6)
        "blue" -> Color(0xFF38BDF8)
        "red" -> Color(0xFFEA580C)
        "black" -> Color(0xFF1E293B)
        "rainbow" -> Color(0xFFEC4899)
        else -> Color(0xFF78350F) // brown default
    }

    val hairHighlight = when (state.hairColor) {
        "blonde" -> Color(0xFFFEF08A)
        "pink" -> Color(0xFFFBCFE8)
        "blue" -> Color(0xFFBAE6FD)
        "red" -> Color(0xFFFDBA74)
        "black" -> Color(0xFF475569)
        "rainbow" -> Color(0xFF67E8F9)
        else -> Color(0xFFA16207)
    }

    when (state.hairStyle) {
        "spiky" -> {
            // Wild Spiky Hair Style (energetic sharp spikes)
            val spikyPath = Path().apply {
                moveTo(centerX - headRadius * 0.9f, headCenterY - headRadius * 0.2f)
                lineTo(centerX - headRadius * 1.1f, headCenterY - headRadius * 0.6f)
                lineTo(centerX - headRadius * 0.7f, headCenterY - headRadius * 0.7f)
                lineTo(centerX - headRadius * 0.8f, headCenterY - headRadius * 1.15f)
                lineTo(centerX - headRadius * 0.4f, headCenterY - headRadius * 0.95f)
                lineTo(centerX - headRadius * 0.2f, headCenterY - headRadius * 1.35f)
                lineTo(centerX + headRadius * 0.1f, headCenterY - headRadius * 1.0f)
                lineTo(centerX + headRadius * 0.4f, headCenterY - headRadius * 1.3f)
                lineTo(centerX + headRadius * 0.6f, headCenterY - headRadius * 0.9f)
                lineTo(centerX + headRadius * 0.95f, headCenterY - headRadius * 1.1f)
                lineTo(centerX + headRadius * 0.85f, headCenterY - headRadius * 0.5f)
                lineTo(centerX + headRadius * 1.05f, headCenterY - headRadius * 0.1f)
                quadraticBezierTo(centerX, headCenterY - headRadius * 0.3f, centerX - headRadius * 0.9f, headCenterY - headRadius * 0.2f)
                close()
            }
            drawPath(spikyPath, color = hairColor)
            drawPath(spikyPath, color = hairHighlight, style = Stroke(width = 3f))
        }
        "curly" -> {
            // Rich Curly Locks (Multiple overlapping round curls framing forehead and crown)
            val curlPositions = listOf(
                Offset(centerX - headRadius * 0.8f, headCenterY - headRadius * 0.4f),
                Offset(centerX - headRadius * 0.7f, headCenterY - headRadius * 0.8f),
                Offset(centerX - headRadius * 0.4f, headCenterY - headRadius * 1.05f),
                Offset(centerX, headCenterY - headRadius * 1.15f),
                Offset(centerX + headRadius * 0.4f, headCenterY - headRadius * 1.05f),
                Offset(centerX + headRadius * 0.7f, headCenterY - headRadius * 0.8f),
                Offset(centerX + headRadius * 0.8f, headCenterY - headRadius * 0.4f),
                Offset(centerX - headRadius * 0.35f, headCenterY - headRadius * 0.7f),
                Offset(centerX + headRadius * 0.35f, headCenterY - headRadius * 0.7f),
                Offset(centerX, headCenterY - headRadius * 0.8f)
            )
            for (pos in curlPositions) {
                drawCircle(color = hairColor, radius = headRadius * 0.32f, center = pos)
                drawCircle(color = hairHighlight, radius = headRadius * 0.16f, center = Offset(pos.x - 4f, pos.y - 4f))
            }
        }
        "pigtails" -> {
            // Cute Twin Pigtails with ribbons & front fringe
            // Left Pigtail
            drawCircle(color = hairColor, radius = headRadius * 0.42f, center = Offset(centerX - headRadius * 1.1f, headCenterY - headRadius * 0.4f))
            drawCircle(color = Color(0xFFF43F5E), radius = headRadius * 0.16f, center = Offset(centerX - headRadius * 0.95f, headCenterY - headRadius * 0.3f))
            // Right Pigtail
            drawCircle(color = hairColor, radius = headRadius * 0.42f, center = Offset(centerX + headRadius * 1.1f, headCenterY - headRadius * 0.4f))
            drawCircle(color = Color(0xFFF43F5E), radius = headRadius * 0.16f, center = Offset(centerX + headRadius * 0.95f, headCenterY - headRadius * 0.3f))

            // Front Bangs/Fringe
            val bangsPath = Path().apply {
                moveTo(centerX - headRadius * 0.9f, headCenterY - headRadius * 0.3f)
                quadraticBezierTo(centerX, headCenterY - headRadius * 1.25f, centerX + headRadius * 0.9f, headCenterY - headRadius * 0.3f)
                lineTo(centerX + headRadius * 0.6f, headCenterY - headRadius * 0.5f)
                lineTo(centerX + headRadius * 0.2f, headCenterY - headRadius * 0.45f)
                lineTo(centerX, headCenterY - headRadius * 0.55f)
                lineTo(centerX - headRadius * 0.3f, headCenterY - headRadius * 0.45f)
                lineTo(centerX - headRadius * 0.6f, headCenterY - headRadius * 0.5f)
                close()
            }
            drawPath(bangsPath, color = hairColor)
        }
        "afro" -> {
            // Big Voluminous Afro Cloud
            val afroCenter = Offset(centerX, headCenterY - headRadius * 0.3f)
            drawCircle(color = hairColor, radius = headRadius * 1.25f, center = afroCenter)
            // Texture curls around perimeter
            for (i in 0 until 12) {
                val angle = (i * 30f) * (Math.PI.toFloat() / 180f)
                val cx = centerX + cos(angle) * (headRadius * 1.15f)
                val cy = (headCenterY - headRadius * 0.3f) + sin(angle) * (headRadius * 1.15f)
                drawCircle(color = hairHighlight, radius = headRadius * 0.28f, center = Offset(cx, cy))
            }
        }
        else -> {
            // Luis Charming Boy Haircut: soft layered brown hair with cute wavy side bangs
            val hairPath = Path().apply {
                moveTo(centerX - headRadius * 0.95f, headCenterY - headRadius * 0.25f)
                quadraticBezierTo(centerX - headRadius * 1.05f, headCenterY - headRadius * 0.75f, centerX - headRadius * 0.6f, headCenterY - headRadius * 1.15f)
                quadraticBezierTo(centerX, headCenterY - headRadius * 1.35f, centerX + headRadius * 0.65f, headCenterY - headRadius * 1.15f)
                quadraticBezierTo(centerX + headRadius * 1.05f, headCenterY - headRadius * 0.75f, centerX + headRadius * 0.95f, headCenterY - headRadius * 0.25f)
                // Right side tuft
                lineTo(centerX + headRadius * 0.75f, headCenterY - headRadius * 0.4f)
                lineTo(centerX + headRadius * 0.45f, headCenterY - headRadius * 0.35f)
                // Center soft fringe
                lineTo(centerX + headRadius * 0.15f, headCenterY - headRadius * 0.5f)
                lineTo(centerX - headRadius * 0.2f, headCenterY - headRadius * 0.4f)
                lineTo(centerX - headRadius * 0.6f, headCenterY - headRadius * 0.45f)
                close()
            }
            drawPath(hairPath, color = hairColor)
            // Hair strand highlights for texture
            drawArc(
                color = hairHighlight,
                startAngle = 200f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(centerX - headRadius * 0.75f, headCenterY - headRadius * 1.2f),
                size = Size(headRadius * 1.5f, headRadius * 0.8f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            // Left lock
            drawArc(
                color = hairHighlight,
                startAngle = 180f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(centerX - headRadius * 0.85f, headCenterY - headRadius * 0.9f),
                size = Size(headRadius * 0.8f, headRadius * 0.8f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Draws eyes, mouth, eyelashes, blush, tears based on state
 */
private fun DrawScope.drawFaceFeatures(
    state: BabyState,
    centerX: Float,
    headCenterY: Float,
    headRadius: Float,
    blinkFactor: Float,
    tearOffset: Float
) {
    val eyeOffsetX = headRadius * 0.38f
    val eyeOffsetY = headCenterY + headRadius * 0.04f
    val eyeRadius = headRadius * 0.16f

    val isCrying = state.hunger < 25 || state.happiness < 25
    val isHappy = state.happiness >= 60 && !state.isSleeping

    // 1. Eyebrows
    val browColor = Color(0xFF78350F)
    val browY = eyeOffsetY - eyeRadius * 1.5f
    if (isCrying) {
        // Sad / Crying brows (curved upwards)
        drawLine(browColor, Offset(centerX - eyeOffsetX - 16f, browY - 6f), Offset(centerX - eyeOffsetX + 16f, browY + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(browColor, Offset(centerX + eyeOffsetX - 16f, browY + 4f), Offset(centerX + eyeOffsetX + 16f, browY - 6f), strokeWidth = 4f, cap = StrokeCap.Round)
    } else {
        // Happy relaxed brows
        drawArc(browColor, startAngle = 190f, sweepAngle = 160f, useCenter = false, topLeft = Offset(centerX - eyeOffsetX - 16f, browY - 4f), size = Size(32f, 16f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawArc(browColor, startAngle = 190f, sweepAngle = 160f, useCenter = false, topLeft = Offset(centerX + eyeOffsetX - 16f, browY - 4f), size = Size(32f, 16f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
    }

    // 2. Eyes
    if (state.isSleeping || blinkFactor < 0.2f) {
        // Sleeping / Closed Eyes with eyelashes (◡ ◡)
        val eyeClosedWidth = eyeRadius * 2.2f
        drawArc(
            color = Color(0xFF1E293B),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(centerX - eyeOffsetX - eyeClosedWidth / 2f, eyeOffsetY - 6f),
            size = Size(eyeClosedWidth, 18f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFF1E293B),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(centerX + eyeOffsetX - eyeClosedWidth / 2f, eyeOffsetY - 6f),
            size = Size(eyeClosedWidth, 18f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    } else {
        // Big Sparkling Anime/Baby Eyes
        // Sclera
        drawCircle(color = Color.White, radius = eyeRadius, center = Offset(centerX - eyeOffsetX, eyeOffsetY))
        drawCircle(color = Color.White, radius = eyeRadius, center = Offset(centerX + eyeOffsetX, eyeOffsetY))

        // Iris (Deep dark brown / sapphire)
        val irisColor = Color(0xFF1E1B4B)
        drawCircle(color = irisColor, radius = eyeRadius * 0.85f, center = Offset(centerX - eyeOffsetX, eyeOffsetY))
        drawCircle(color = irisColor, radius = eyeRadius * 0.85f, center = Offset(centerX + eyeOffsetX, eyeOffsetY))

        // Specular Catchlights (twinkle reflection dots)
        drawCircle(color = Color.White, radius = eyeRadius * 0.35f, center = Offset(centerX - eyeOffsetX - 4f, eyeOffsetY - 4f))
        drawCircle(color = Color.White, radius = eyeRadius * 0.18f, center = Offset(centerX - eyeOffsetX + 5f, eyeOffsetY + 5f))
        drawCircle(color = Color.White, radius = eyeRadius * 0.35f, center = Offset(centerX + eyeOffsetX - 4f, eyeOffsetY - 4f))
        drawCircle(color = Color.White, radius = eyeRadius * 0.18f, center = Offset(centerX + eyeOffsetX + 5f, eyeOffsetY + 5f))

        // Eyelashes
        drawLine(Color(0xFF1E1B4B), Offset(centerX - eyeOffsetX - eyeRadius, eyeOffsetY - 4f), Offset(centerX - eyeOffsetX - eyeRadius - 6f, eyeOffsetY - 10f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(Color(0xFF1E1B4B), Offset(centerX + eyeOffsetX + eyeRadius, eyeOffsetY - 4f), Offset(centerX + eyeOffsetX + eyeRadius + 6f, eyeOffsetY - 10f), strokeWidth = 3f, cap = StrokeCap.Round)
    }

    // Animated Tears if crying
    if (isCrying && !state.isSleeping) {
        val tearY = eyeOffsetY + eyeRadius + tearOffset
        drawCircle(color = Color(0xFF38BDF8), radius = 5f, center = Offset(centerX - eyeOffsetX, tearY))
        drawCircle(color = Color(0xFF38BDF8), radius = 5f, center = Offset(centerX + eyeOffsetX, tearY))
    }

    // 3. Cute Little Nose
    drawCircle(color = Color(0xFFE5A99B), radius = 3.5f, center = Offset(centerX, headCenterY + headRadius * 0.22f))

    // 4. Mouth
    val mouthY = headCenterY + headRadius * 0.42f
    if (isCrying) {
        // Open crying / wailing mouth
        drawOval(
            color = Color(0xFF881337),
            topLeft = Offset(centerX - 16f, mouthY - 4f),
            size = Size(32f, 22f)
        )
        drawCircle(color = Color(0xFFFB7185), radius = 6f, center = Offset(centerX, mouthY + 8f))
    } else if (isHappy) {
        // Big Happy Smile with tiny tongue
        val smilePath = Path().apply {
            moveTo(centerX - 20f, mouthY)
            quadraticBezierTo(centerX, mouthY + 22f, centerX + 20f, mouthY)
            close()
        }
        drawPath(smilePath, color = Color(0xFF881337))
        drawCircle(color = Color(0xFFFB7185), radius = 8f, center = Offset(centerX, mouthY + 12f))
    } else {
        // Gentle smiling arc
        drawArc(
            color = Color(0xFF9F1239),
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(centerX - 14f, mouthY - 6f),
            size = Size(28f, 16f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Draws equipped hats (Crown, Beanie, Bow)
 */
private fun DrawScope.drawHats(
    state: BabyState,
    centerX: Float,
    headCenterY: Float,
    headRadius: Float,
    w: Float
) {
    when (state.equippedHat) {
        "crown" -> {
            // Majestic 3D Golden Crown with Gems
            val crownY = headCenterY - headRadius * 1.05f
            val crownWidth = headRadius * 1.4f
            val crownHeight = headRadius * 0.75f

            val crownPath = Path().apply {
                moveTo(centerX - crownWidth / 2f, crownY + crownHeight * 0.6f)
                lineTo(centerX - crownWidth * 0.45f, crownY - crownHeight * 0.4f) // Left peak
                lineTo(centerX - crownWidth * 0.2f, crownY + crownHeight * 0.2f)
                lineTo(centerX, crownY - crownHeight * 0.6f) // Center peak
                lineTo(centerX + crownWidth * 0.2f, crownY + crownHeight * 0.2f)
                lineTo(centerX + crownWidth * 0.45f, crownY - crownHeight * 0.4f) // Right peak
                lineTo(centerX + crownWidth / 2f, crownY + crownHeight * 0.6f)
                close()
            }
            drawPath(crownPath, color = Color(0xFFFBBF24))
            drawPath(crownPath, color = Color(0xFFD97706), style = Stroke(width = 3f))

            // Crown Base Band
            drawRoundRect(
                color = Color(0xFFB45309),
                topLeft = Offset(centerX - crownWidth / 2f, crownY + crownHeight * 0.55f),
                size = Size(crownWidth, 12f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            // Sparkling Crown Gems (Ruby, Emerald, Sapphire)
            drawCircle(color = Color(0xFFEF4444), radius = 6f, center = Offset(centerX, crownY + crownHeight * 0.6f))
            drawCircle(color = Color(0xFF3B82F6), radius = 5f, center = Offset(centerX - crownWidth * 0.3f, crownY + crownHeight * 0.6f))
            drawCircle(color = Color(0xFF10B981), radius = 5f, center = Offset(centerX + crownWidth * 0.3f, crownY + crownHeight * 0.6f))
        }
        "beanie" -> {
            // Warm Ribbed Winter Beanie with Fluffy Pompom
            val beanieY = headCenterY - headRadius * 0.9f
            val beanieWidth = headRadius * 1.9f
            val beanieHeight = headRadius * 0.95f

            // Beanie dome
            drawArc(
                color = Color(0xFF0D9488),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - beanieWidth / 2f, beanieY - beanieHeight * 0.5f),
                size = Size(beanieWidth, beanieHeight * 1.5f)
            )

            // Beanie folded brim
            drawRoundRect(
                color = Color(0xFF115E59),
                topLeft = Offset(centerX - beanieWidth * 0.52f, beanieY + beanieHeight * 0.1f),
                size = Size(beanieWidth * 1.04f, 22.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx())
            )

            // Fluffy Pompom on top
            drawCircle(
                color = Color(0xFFFEF08A),
                radius = headRadius * 0.26f,
                center = Offset(centerX, beanieY - beanieHeight * 0.45f)
            )
        }
        "bow" -> {
            // Giant Satin Ribbon Bow
            val bowY = headCenterY - headRadius * 0.85f
            val bowPath = Path().apply {
                moveTo(centerX, bowY)
                lineTo(centerX - 42f, bowY - 24f)
                lineTo(centerX - 42f, bowY + 24f)
                lineTo(centerX, bowY)
                lineTo(centerX + 42f, bowY - 24f)
                lineTo(centerX + 42f, bowY + 24f)
                close()
            }
            drawPath(bowPath, color = Color(0xFFE11D48))
            drawCircle(color = Color(0xFFBE123C), radius = 12f, center = Offset(centerX, bowY))
        }
    }
}

/**
 * Draws equipped glasses (Sunglasses, Nerd Glasses)
 */
private fun DrawScope.drawGlasses(
    state: BabyState,
    centerX: Float,
    headCenterY: Float,
    headRadius: Float,
    w: Float
) {
    val eyeOffsetX = headRadius * 0.38f
    val eyeOffsetY = headCenterY + headRadius * 0.04f

    when (state.equippedGlasses) {
        "sunglasses" -> {
            // Cool Pilot / Aviator Sunglasses (Dark tinted lenses with gold rims)
            val lensWidth = headRadius * 0.62f
            val lensHeight = headRadius * 0.42f

            // Left lens
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(centerX - eyeOffsetX - lensWidth / 2f, eyeOffsetY - lensHeight / 2f),
                size = Size(lensWidth, lensHeight),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            // Left gold rim
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(centerX - eyeOffsetX - lensWidth / 2f, eyeOffsetY - lensHeight / 2f),
                size = Size(lensWidth, lensHeight),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(width = 3.5f)
            )

            // Right lens
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(centerX + eyeOffsetX - lensWidth / 2f, eyeOffsetY - lensHeight / 2f),
                size = Size(lensWidth, lensHeight),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
            // Right gold rim
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(centerX + eyeOffsetX - lensWidth / 2f, eyeOffsetY - lensHeight / 2f),
                size = Size(lensWidth, lensHeight),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(width = 3.5f)
            )

            // Center Bridge
            drawLine(
                color = Color(0xFFFBBF24),
                start = Offset(centerX - eyeOffsetX + lensWidth / 2f, eyeOffsetY - 4f),
                end = Offset(centerX + eyeOffsetX - lensWidth / 2f, eyeOffsetY - 4f),
                strokeWidth = 4f
            )

            // Specular reflection streaks on lenses
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(centerX - eyeOffsetX - 12f, eyeOffsetY - 10f),
                end = Offset(centerX - eyeOffsetX + 12f, eyeOffsetY + 8f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(centerX + eyeOffsetX - 12f, eyeOffsetY - 10f),
                end = Offset(centerX + eyeOffsetX + 12f, eyeOffsetY + 8f),
                strokeWidth = 3f
            )
        }
        "nerd" -> {
            // Round Oversized Smart Glasses (Black/Tortoise frames with clear bluish glass)
            val glassRadius = headRadius * 0.28f

            // Left round frame & glass
            drawCircle(color = Color(0xFFE0F2FE).copy(alpha = 0.35f), radius = glassRadius, center = Offset(centerX - eyeOffsetX, eyeOffsetY))
            drawCircle(color = Color(0xFF1E293B), radius = glassRadius, center = Offset(centerX - eyeOffsetX, eyeOffsetY), style = Stroke(width = 4f))

            // Right round frame & glass
            drawCircle(color = Color(0xFFE0F2FE).copy(alpha = 0.35f), radius = glassRadius, center = Offset(centerX + eyeOffsetX, eyeOffsetY))
            drawCircle(color = Color(0xFF1E293B), radius = glassRadius, center = Offset(centerX + eyeOffsetX, eyeOffsetY), style = Stroke(width = 4f))

            // Bridge
            drawArc(
                color = Color(0xFF1E293B),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - 12f, eyeOffsetY - 14f),
                size = Size(24f, 16f),
                style = Stroke(width = 4f)
            )

            // Little reflection arc
            drawArc(
                color = Color.White.copy(alpha = 0.6f),
                startAngle = 210f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(centerX - eyeOffsetX - glassRadius * 0.7f, eyeOffsetY - glassRadius * 0.7f),
                size = Size(glassRadius * 1.4f, glassRadius * 1.4f),
                style = Stroke(width = 2.5f)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.6f),
                startAngle = 210f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(centerX + eyeOffsetX - glassRadius * 0.7f, eyeOffsetY - glassRadius * 0.7f),
                size = Size(glassRadius * 1.4f, glassRadius * 1.4f),
                style = Stroke(width = 2.5f)
            )
        }
    }
}
