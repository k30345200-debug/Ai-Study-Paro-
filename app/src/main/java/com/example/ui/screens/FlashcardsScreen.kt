package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel

@Composable
fun FlashcardsScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Flow Setup
    val savedNotes by viewModel.savedNotes.collectAsState()
    val source by viewModel.flashcardSource.collectAsState()
    val isGenerating by viewModel.isFlashcardsGenerating.collectAsState()

    // Flip index metrics
    val cards by viewModel.flashcards.collectAsState()
    val currentIdx by viewModel.currentFlashcardIndex.collectAsState()

    // local flipped state for animation
    var isFlipped by remember { mutableStateOf(false) }

    // Reset flipped state when moving to next/prev card
    LaunchedEffect(currentIdx) {
        isFlipped = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming header title
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "🎨 Flashcards",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "Card flip करके revise करें — परीक्षा की तैयारी!",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        if (cards.isEmpty()) {
            // Setup Screen mode
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "⚙️ Setup Flashcards",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        )
                    )

                    // Source Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SOURCE MATERIAL",
                            color = CosmicTheme.TextMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Box {
                            var expanded by remember { mutableStateOf(false) }
                            val displaySource = if (source == "current") "Current Notes Maker" else "Saved Notes"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CosmicTheme.Surface2)
                                    .border(1.dp, CosmicTheme.Border, RoundedCornerShape(10.dp))
                                    .clickable { expanded = !expanded }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(displaySource, color = CosmicTheme.Text, fontWeight = FontWeight.Medium)
                                Text("▼", color = CosmicTheme.TextMuted, fontSize = 10.sp)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .background(CosmicTheme.Surface2)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Current Notes Maker", color = CosmicTheme.Text) },
                                    onClick = {
                                        viewModel.flashcardSource.value = "current"
                                        expanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Saved Notes (Latest)", color = CosmicTheme.Text) },
                                    onClick = {
                                        viewModel.flashcardSource.value = "saved"
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Card Generation Submit Trigger
                    Button(
                        onClick = { viewModel.triggerGenerateFlashcards() },
                        enabled = !isGenerating,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Accent),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Text(
                            text = if (isGenerating) "⏳ बन रहा है..." else "🎨 Flashcards बनाओ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Live Interactive Flashcards mode
            val c = cards[currentIdx]

            // 3D Rotation Animation Configuration
            val rotation by animateFloatAsState(
                targetValue = if (isFlipped) 180f else 0f,
                animationSpec = tween(durationMillis = 600)
            )

            // Card Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { isFlipped = !isFlipped },
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                if (rotation <= 90f) {
                    // Front side representation (Question)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CosmicTheme.AccentLight, CosmicTheme.Surface),
                                    start = Offset(0f, 0f),
                                    end = Offset(100f, 600f)
                                )
                            )
                            .border(1.5.dp, CosmicTheme.Accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Question / Term",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CosmicTheme.Accent,
                                letterSpacing = 1.5.sp
                            )
                        )
                        Text(
                            text = c.front,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = CosmicTheme.Text,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 28.sp
                            )
                        )
                        Text(
                            text = "👆 Tap to Flip",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CosmicTheme.TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                } else {
                    // Back side representation (Answer)
                    // We must mirror on Y axis internally so the back text doesn't display mirrored
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CosmicTheme.GreenLight, CosmicTheme.Surface),
                                    start = Offset(0f, 0f),
                                    end = Offset(100f, 600f)
                                )
                            )
                            .border(1.5.dp, CosmicTheme.Green.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Answer / Definition",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CosmicTheme.Green,
                                letterSpacing = 1.5.sp
                            )
                        )
                        Text(
                            text = c.back,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = CosmicTheme.Text,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp
                            ),
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        )
                        Text(
                            text = "↩️ Tap to flip back",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CosmicTheme.TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Navigation Controls Footer row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev Button
                Button(
                    onClick = {
                        if (currentIdx > 0) {
                            viewModel.currentFlashcardIndex.value = currentIdx - 1
                        }
                    },
                    enabled = currentIdx > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("← Prev", color = if (currentIdx > 0) CosmicTheme.Text else CosmicTheme.TextMuted)
                }

                // Middle Dots and Index details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${currentIdx + 1} of ${cards.size}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        )
                    )
                    // Custom active progress indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        cards.forEachIndexed { i, _ ->
                            val isCurrent = i == currentIdx
                            val isVisited = i < currentIdx
                            Box(
                                modifier = Modifier
                                    .size(if (isCurrent) 10.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> CosmicTheme.Accent
                                            isVisited -> CosmicTheme.Green
                                            else -> CosmicTheme.Border
                                        }
                                    )
                            )
                        }
                    }
                }

                // Next Button
                Button(
                    onClick = {
                        if (currentIdx < cards.size - 1) {
                            viewModel.currentFlashcardIndex.value = currentIdx + 1
                        }
                    },
                    enabled = currentIdx < cards.size - 1,
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Next →", color = if (currentIdx < cards.size - 1) CosmicTheme.Text else CosmicTheme.TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Setup Options Reset Button links
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, alignment = Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.currentFlashcardIndex.value = 0 },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Reset 🔄", color = CosmicTheme.Text)
                }
                Button(
                    onClick = { viewModel.flashcards.value = emptyList() },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Change Set ⚙️", color = CosmicTheme.Text)
                }
            }
        }
    }
}
