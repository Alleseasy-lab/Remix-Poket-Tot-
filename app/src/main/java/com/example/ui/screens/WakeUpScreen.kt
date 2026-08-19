package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CuteBabyAvatar
import com.example.ui.viewmodel.BabyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WakeUpScreen(viewModel: BabyViewModel, onWakeUpFinished: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var inputName by remember { mutableStateOf(state.name.replace("👶", "").trim()) }
    val focusManager = LocalFocusManager.current

    var selectedClothing by remember { mutableStateOf("none") }
    var selectedHairStyle by remember { mutableStateOf("none") }
    var selectedHairColor by remember { mutableStateOf("brown") }

    var expandedClothing by remember { mutableStateOf(false) }
    var expandedHair by remember { mutableStateOf(false) }

    // Pulsing sunrise glow animation
    val infiniteTransition = rememberInfiniteTransition(label = "sunrise")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF4C1D95), Color(0xFFF97316))
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "🌞",
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Guten Morgen! ☀️",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${if(inputName.isEmpty()) "Dein Kind" else inputName} 🧒 wacht gerade auf und freut sich auf einen wunderschönen Tag!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Sleeping/Wake Baby Avatar with dynamic preview
            Box(
                modifier = Modifier
                    .scale(1.1f)
                    .padding(vertical = 12.dp)
            ) {
                CuteBabyAvatar(
                    state = state.copy(
                        isSleeping = false,
                        equippedOutfit = selectedClothing,
                        hairStyle = selectedHairStyle,
                        hairColor = selectedHairColor,
                        name = if(inputName.isEmpty()) "Dein Kind" else inputName
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Look & Entwicklung Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "Aktueller Look & Entwicklung 🎨",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE047)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text("Kleidung wählen:", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    ExposedDropdownMenuBox(
                        expanded = expandedClothing,
                        onExpandedChange = { expandedClothing = it }
                    ) {
                        OutlinedTextField(
                            value = when (selectedClothing) {
                                "superhero" -> "🦸‍♂️ Superhelden-Kostüm"
                                "dino" -> "🦖 Dino-Schlafanzug"
                                "astronaut" -> "🚀 Astronauten-Kombi"
                                else -> "👕 Standard-Kleidung"
                            },
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedClothing) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF1E293B),
                                unfocusedContainerColor = Color(0xFF1E293B),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedClothing,
                            onDismissRequest = { expandedClothing = false },
                            modifier = Modifier.background(Color(0xFF1E293B))
                        ) {
                            DropdownMenuItem(
                                text = { Text("👕 Standard-Kleidung", color = Color.White) },
                                onClick = { selectedClothing = "none"; expandedClothing = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🦸‍♂️ Superhelden-Kostüm", color = Color.White) },
                                onClick = { selectedClothing = "superhero"; expandedClothing = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🦖 Dino-Schlafanzug", color = Color.White) },
                                onClick = { selectedClothing = "dino"; expandedClothing = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🚀 Astronauten-Kombi", color = Color.White) },
                                onClick = { selectedClothing = "astronaut"; expandedClothing = false }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("Frisur & Farbe wählen:", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    ExposedDropdownMenuBox(
                        expanded = expandedHair,
                        onExpandedChange = { expandedHair = it }
                    ) {
                        OutlinedTextField(
                            value = when ("$selectedHairStyle,$selectedHairColor") {
                                "spiky,blonde" -> "Wild & Blond 👱‍♂️"
                                "curly,blue" -> "Lockig & Schwarz 👨‍🦱" // 'blue' displays as black in avatar mapping
                                "afro,pink" -> "Volumen-Afro & Pink 🦁"
                                else -> "Normal, Braun 👦"
                            },
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHair) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF1E293B),
                                unfocusedContainerColor = Color(0xFF1E293B),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedHair,
                            onDismissRequest = { expandedHair = false },
                            modifier = Modifier.background(Color(0xFF1E293B))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Normal, Braun 👦", color = Color.White) },
                                onClick = { selectedHairStyle = "none"; selectedHairColor = "brown"; expandedHair = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Wild & Blond 👱‍♂️", color = Color.White) },
                                onClick = { selectedHairStyle = "spiky"; selectedHairColor = "blonde"; expandedHair = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Lockig & Schwarz 👨‍🦱", color = Color.White) },
                                onClick = { selectedHairStyle = "curly"; selectedHairColor = "blue"; expandedHair = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Volumen-Afro & Pink 🦁", color = Color.White) },
                                onClick = { selectedHairStyle = "afro"; selectedHairColor = "pink"; expandedHair = false }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name Input Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Wie soll dein Kind heißen? ✏️",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { newValue ->
                            if (newValue.length <= 25) {
                                inputName = newValue
                            }
                        },
                        trailingIcon = {
                            if (inputName.isNotEmpty()) {
                                IconButton(onClick = { inputName = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Löschen", tint = Color.White.copy(alpha = 0.5f))
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color(0xFF1E293B),
                            unfocusedContainerColor = Color(0xFF1E293B),
                            cursorColor = Color(0xFFFDE047)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (inputName.isNotBlank()) {
                        viewModel.setBabyName(inputName.trim())
                    }
                    viewModel.setupMorningLook(selectedClothing, selectedHairStyle, selectedHairColor)
                    viewModel.finishWakeUp()
                    onWakeUpFinished()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF97316)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = "Aufstehen & Loslegen! 🚀",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
