package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.gateway.TritEinButton
import com.example.ui.viewmodel.BabyViewModel

@Composable
fun StartGatewayScreen(
    viewModel: BabyViewModel,
    onEnterApp: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Gentle floating ambient animation
    val infiniteTransition = rememberInfiniteTransition(label = "gateway_ambient")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    // Rainbow rotating / shifting aura gradient
    val auraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E1B4B),
                        Color(0xFF2E1065),
                        Color(0xFF0F172A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Spacer(modifier = Modifier.weight(0.8f))

            // Luis character with radiant rainbow aura ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(240.dp)
                    .offset(y = floatOffset.dp)
            ) {
                // Outer Rainbow Glow Aura Ring
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFF0055),
                                    Color(0xFFFF7700),
                                    Color(0xFFFFDD00),
                                    Color(0xFF00FF66),
                                    Color(0xFF00AAFF),
                                    Color(0xFF8800FF),
                                    Color(0xFFFF0055)
                                )
                            )
                        )
                        .border(
                            width = 4.dp,
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFFDD00),
                                    Color(0xFF00FFFF),
                                    Color(0xFFFF0077),
                                    Color(0xFFFFDD00)
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Luis Character Image inside circle
                Image(
                    painter = painterResource(id = R.drawable.img_luis_character),
                    contentDescription = "Luis",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App & Character Title
            Text(
                text = state.name,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Dein interaktiver Begleiter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF93C5FD),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Spiele, pflege, kleide ein & erlebe unvergessliche Abenteuer zusammen mit Luis!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1).copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Dedicated "Tritt ein" 60-BPM pulsing heartbeat button
            TritEinButton(
                modifier = Modifier
                    .padding(bottom = 20.dp),
                onClick = {
                    onEnterApp()
                }
            )

            Spacer(modifier = Modifier.weight(0.4f))
        }
    }
}
