package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SavedNote
import com.example.ui.components.CosmicTheme
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.viewmodel.StudyViewModel

@Composable
fun SavedNotesScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val savedNotes by viewModel.savedNotes.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredNotes = remember(savedNotes, searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            savedNotes
        } else {
            savedNotes.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.notes.any { note -> note.contains(searchQuery, ignoreCase = true) } ||
                        it.summary.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "💾 Saved Notes",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "तुम्हारे सभी सहेजे गए नोट्स यहाँ हैं।",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Search Block
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Notes खोजें...", color = CosmicTheme.TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search bar icon",
                        tint = CosmicTheme.TextMuted
                    )
                },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CosmicTheme.Text,
                    unfocusedTextColor = CosmicTheme.Text,
                    focusedContainerColor = CosmicTheme.Surface,
                    unfocusedContainerColor = CosmicTheme.Surface,
                    focusedBorderColor = CosmicTheme.Accent,
                    unfocusedBorderColor = CosmicTheme.Border
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Clear All Button
            if (savedNotes.isNotEmpty()) {
                Button(
                    onClick = { viewModel.clearAllSavedNotes() },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Clear All", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        // Notes List representation
        if (filteredNotes.isEmpty()) {
            EmptyPlaceholder(
                icon = Icons.Default.Search,
                message = if (searchQuery.isNotEmpty()) "कोई मिलान नोट्स नहीं मिला!" else "अभी तक कोई नोट्स सहेजे नहीं गए हैं। Notes Maker से बनाएँ!"
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredNotes, key = { it.id }) { note ->
                    SavedNoteListItem(
                        note = note,
                        onLoad = {
                            viewModel.generatedNotes.value = note.notes
                            viewModel.generatedSummary.value = note.summary
                            viewModel.showingOutput.value = true
                            viewModel.currentScreen.value = "notes"
                            viewModel.showToast("📂 Notes लोड हो गए!")
                        },
                        onDelete = { viewModel.deleteSavedNote(note) }
                    )
                }
            }
        }
    }
}

@Composable
fun SavedNoteListItem(
    note: SavedNote,
    onLoad: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Top line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = note.date,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = CosmicTheme.TextMuted,
                        fontSize = 11.sp
                    )
                )
            }

            // Preview List
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                note.notes.take(3).forEach { text ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "›", color = CosmicTheme.Accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium.copy(color = CosmicTheme.TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (note.notes.size > 3) {
                    Text(
                        text = "+${note.notes.size - 3} more",
                        color = CosmicTheme.TextMutedDark,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            // Footer bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Info Chips Row
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val langDisplay = when (note.lang) {
                        "hi" -> "Hinglish"
                        "en" -> "English"
                        else -> "Hinglish"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CosmicTheme.BlueLight)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = langDisplay, fontSize = 10.sp, color = CosmicTheme.Blue, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CosmicTheme.AccentLight)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = "${note.notes.size} Notes", fontSize = 10.sp, color = CosmicTheme.Accent, fontWeight = FontWeight.Bold)
                    }
                }

                // CTA Action Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onLoad,
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("📂 Load", color = CosmicTheme.Text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete item",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
