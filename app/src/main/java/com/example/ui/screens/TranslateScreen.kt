package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslateScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val clipboardManager = LocalClipboardManager.current

    val notes by viewModel.generatedNotes.collectAsState()
    val targetLang by viewModel.targetLanguage.collectAsState()
    val isTranslating by viewModel.isTranslating.collectAsState()
    val translatedText by viewModel.translatedText.collectAsState()
    val showTranslation by viewModel.showTranslationOutput.collectAsState()

    // 12 languages matching the HTML layout
    val languages = listOf(
        "Hindi" to "🇮🇳 Hindi",
        "English" to "🇬🇧 English",
        "Bengali" to "🇧🇩 Bengali",
        "Tamil" to "🏴 Tamil",
        "Telugu" to "🏴 Telugu",
        "Marathi" to "🏴 Marathi",
        "Gujarati" to "🏴 Gujarati",
        "Punjabi" to "🏴 Punjabi",
        "Urdu" to "🏴 Urdu",
        "Japanese" to "🇯🇵 Japanese",
        "Spanish" to "🇪🇸 Spanish",
        "French" to "🇫🇷 French"
    )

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
                text = "🌐 Translate Notes",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "तैयार नोट्स को किसी भी भाषा में अनुवाद करें।",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Language Grid Selection Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "🌍 भाषा चुनिए",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    )
                )

                // Grid FlowRow
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languages.forEach { (langKey, display) ->
                        val active = targetLang == langKey
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) CosmicTheme.BlueLight else CosmicTheme.Surface2)
                                .border(1.dp, if (active) CosmicTheme.Blue else CosmicTheme.Border, RoundedCornerShape(8.dp))
                                .clickable { viewModel.targetLanguage.value = langKey }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = display,
                                color = if (active) CosmicTheme.Blue else CosmicTheme.TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Submit Button
                Button(
                    onClick = { viewModel.triggerTranslateNotes() },
                    enabled = !isTranslating && notes.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Accent),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text(
                        text = if (isTranslating) "⏳ अनुवाद हो रहा है..." else "🌐 Translate करो",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Loading Bar indicator
        if (isTranslating) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(CosmicTheme.Border)
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = CosmicTheme.Accent,
                    trackColor = Color.Transparent
                )
            }
        }

        // Translation Output Card
        AnimatedVisibility(
            visible = showTranslation && !isTranslating,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌐 $targetLang में Notes",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CosmicTheme.Text
                            )
                        )
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(translatedText))
                                viewModel.showToast("📋 अनुवाद कॉपी हो गया!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Copy", color = CosmicTheme.Text, fontSize = 12.sp)
                        }
                    }

                    // Translated Content box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CosmicTheme.Surface2)
                            .padding(16.dp)
                    ) {
                        Column {
                            translatedText.split("\n").forEach { line ->
                                if (line.matches(Regex("^\\d+\\..*"))) {
                                    val number = line.substringBefore(".")
                                    val rest = line.substringAfter(".").trim()
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "$number.",
                                            color = CosmicTheme.Accent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = rest,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = CosmicTheme.Text,
                                                lineHeight = 20.sp
                                            )
                                        )
                                    }
                                } else {
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = CosmicTheme.Text,
                                            lineHeight = 20.sp
                                        ),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
