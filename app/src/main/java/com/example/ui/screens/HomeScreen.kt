package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel

@Composable
fun HomeScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Collect DB states to dynamically compute statistics
    val savedNotes by viewModel.savedNotes.collectAsState()
    val allTasks by viewModel.plannerTasks.collectAsState()
    val genCount by viewModel.notesGeneratedCount.collectAsState()
    val scanCount by viewModel.filesScannedCount.collectAsState()

    val completedTasksCount = allTasks.count { it.isCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcome Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "नमस्ते! 👋",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "StudyAI Pro के साथ पढ़ाई को Smart बनाओ।",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Statistics Grid (2x2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Notes Generated",
                    score = genCount.toString(),
                    numColor = CosmicTheme.Accent,
                    icon = "⚡",
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "notes" }
                )
                StatCard(
                    title = "Notes Saved",
                    score = savedNotes.size.toString(),
                    numColor = CosmicTheme.Green,
                    icon = "💾",
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "saved" }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Files Scanned",
                    score = scanCount.toString(),
                    numColor = CosmicTheme.Blue,
                    icon = "📄",
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "notes" }
                )
                StatCard(
                    title = "Tasks Done",
                    score = completedTasksCount.toString(),
                    numColor = CosmicTheme.Purple,
                    icon = "✅",
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "plan" }
                )
            }
        }

        // Section Divider
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(CosmicTheme.Border)
            )
            Text(
                text = "⚡ QUICK START",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.TextMuted,
                    letterSpacing = 1.sp
                )
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(CosmicTheme.Border)
            )
        }

        // Quick Start Cards (2x2 Grid)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickCard(
                    title = "Notes बनाओ",
                    subtitle = "Text, Photo या PDF से",
                    icon = "📝",
                    borderColor = CosmicTheme.Accent,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "notes" }
                )
                QuickCard(
                    title = "Quiz लो",
                    subtitle = "MCQ से जांचो",
                    icon = "📊",
                    borderColor = CosmicTheme.Purple,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "quiz" }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickCard(
                    title = "Flashcards",
                    subtitle = "Revision flip cards",
                    icon = "🎨",
                    borderColor = CosmicTheme.Pink,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "flash" }
                )
                QuickCard(
                    title = "Planner",
                    subtitle = "Study schedule",
                    icon = "📅",
                    borderColor = CosmicTheme.Green,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentScreen.value = "plan" }
                )
            }
        }

        // 24/7 Helpline Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { viewModel.currentScreen.value = "support" },
            colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface2),
            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.BorderHeavy)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CosmicTheme.GreenLight)
                        .border(1.dp, CosmicTheme.Green, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📞", fontSize = 20.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "24/7 कस्टमर केयर सहायता (Support)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "कोई भी समस्या होने पर सीधे WhatsApp पर शिकायत फाइल भेजें",
                        fontSize = 11.sp,
                        color = CosmicTheme.TextMuted
                    )
                }
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Navigate to Support",
                    tint = CosmicTheme.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    score: String,
    numColor: Color,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicTheme.Surface)
            .border(1.dp, CosmicTheme.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.TextMuted,
                        fontSize = 11.sp
                    )
                )
                Text(text = icon, fontSize = 16.sp)
            }
            Text(
                text = score,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = numColor,
                    fontSize = 28.sp
                )
            )
        }
    }
}

@Composable
fun QuickCard(
    title: String,
    subtitle: String,
    icon: String,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicTheme.Surface)
            .border(1.dp, CosmicTheme.Border, RoundedCornerShape(16.dp))
            .drawBehind {
                // Diagonal highlighted border line for visual depth
                drawLine(
                    color = borderColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 3.dp.toPx()
                )
            }
            .clickable(onClick = onClick)
            .padding(top = 18.dp, bottom = 14.dp, start = 14.dp, end = 14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = icon, fontSize = 28.sp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CosmicTheme.Text,
                    fontSize = 14.sp
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = CosmicTheme.TextMuted,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
