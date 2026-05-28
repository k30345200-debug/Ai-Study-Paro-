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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel

@Composable
fun QuizScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Setup and Flow Variables
    val savedNotes by viewModel.savedNotes.collectAsState()
    val numQuestions by viewModel.numQuizQuestions.collectAsState()
    val source by viewModel.quizSource.collectAsState()
    val customText by viewModel.quizCustomText.collectAsState()
    val isGenerating by viewModel.isQuizGenerating.collectAsState()

    // Evaluation States
    val questions by viewModel.quizQuestions.collectAsState()
    val currentIdx by viewModel.currentQuizIndex.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val selectedOpt by viewModel.selectedOption.collectAsState()
    val isAnswered by viewModel.isQuizAnswered.collectAsState()
    val showResult by viewModel.showQuizResult.collectAsState()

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
                text = "📊 Quiz Generator",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "Notes से MCQ बनाएँ — खुद को जांचें!",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        if (questions.isEmpty()) {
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
                        text = "⚙️ Setup Quiz",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        )
                    )

                    // Question Count Rows Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "NUMBER OF QUESTIONS",
                            color = CosmicTheme.TextMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15).forEach { num ->
                                val active = numQuestions == num
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) CosmicTheme.AccentLight else CosmicTheme.Surface2)
                                        .border(1.dp, if (active) CosmicTheme.Accent else CosmicTheme.Border, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.numQuizQuestions.value = num }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "$num",
                                        color = if (active) CosmicTheme.Accent else CosmicTheme.Text,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Source Dropdown Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SOURCE MATERIAL",
                            color = CosmicTheme.TextMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Box {
                            var expanded by remember { mutableStateOf(false) }
                            val displaySource = when (source) {
                                "current" -> "Current Notes Maker"
                                "saved" -> "Saved Notes"
                                else -> "Custom Text Input"
                            }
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
                                        viewModel.quizSource.value = "current"
                                        expanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Saved Notes (Latest)", color = CosmicTheme.Text) },
                                    onClick = {
                                        viewModel.quizSource.value = "saved"
                                        expanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Custom Text Input", color = CosmicTheme.Text) },
                                    onClick = {
                                        viewModel.quizSource.value = "custom"
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Custom Text Field Area
                    if (source == "custom") {
                        OutlinedTextField(
                            value = customText,
                            onValueChange = { viewModel.quizCustomText.value = it },
                            placeholder = { Text("यहाँ अपना पाठ डालें...", color = CosmicTheme.TextMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = CosmicTheme.Text,
                                unfocusedTextColor = CosmicTheme.Text,
                                focusedContainerColor = CosmicTheme.Surface2,
                                unfocusedContainerColor = CosmicTheme.Surface2,
                                focusedBorderColor = CosmicTheme.Accent,
                                unfocusedBorderColor = CosmicTheme.Border
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Submit Action Trigger
                    Button(
                        onClick = { viewModel.triggerGenerateQuiz() },
                        enabled = !isGenerating,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Accent),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Text(
                            text = if (isGenerating) "⏳ बन रहा है..." else "📊 Quiz Generate करो",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Live/Finished Quiz Mode
            if (showResult) {
                // Display overall Score feedback
                val percentage = (score * 100) / questions.size
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = when {
                                percentage >= 80 -> "🏆"
                                percentage >= 50 -> "😊"
                                else -> "😅"
                            },
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "$score / ${questions.size}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = CosmicTheme.Accent
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$percentage% Score",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CosmicTheme.Text
                            )
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    viewModel.quizQuestions.value = emptyList()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("New Quiz", color = CosmicTheme.Text)
                            }
                            Button(
                                onClick = {
                                    viewModel.triggerGenerateQuiz()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Accent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Restart Quiz", color = Color.White)
                            }
                        }
                    }
                }
            } else {
                // Interactive Question Layout View
                val q = questions[currentIdx]
                val currentProgress = (currentIdx.toFloat() / questions.size)

                // Top stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Q${currentIdx + 1} of ${questions.size}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        )
                    )
                    Text(
                        text = "✅ $score Correct",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Green
                        )
                    )
                }

                // Progress Bar lines
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(CosmicTheme.Border)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(currentProgress)
                            .height(4.dp)
                            .background(CosmicTheme.Accent)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Question Box card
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
                        // Title
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CosmicTheme.AccentLight)
                                    .border(1.dp, CosmicTheme.Accent, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Q${currentIdx + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CosmicTheme.Accent
                                )
                            }
                            Text(
                                text = q.q,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CosmicTheme.Text,
                                    lineHeight = 22.sp
                                )
                            )
                        }

                        // Options rows
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            q.options.forEachIndexed { optIndex, optionString ->
                                val isCorrectOption = optIndex == q.answer
                                val isSelected = optIndex == selectedOpt

                                val containerColor = when {
                                    isAnswered && isCorrectOption -> CosmicTheme.GreenLight
                                    isAnswered && isSelected -> CosmicTheme.PinkLight
                                    else -> CosmicTheme.Surface2
                                }

                                val borderColor = when {
                                    isAnswered && isCorrectOption -> CosmicTheme.Green
                                    isAnswered && isSelected -> CosmicTheme.Pink
                                    else -> CosmicTheme.Border
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(containerColor)
                                        .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
                                        .clickable(!isAnswered) {
                                            viewModel.answerQuizQuestion(optIndex, q.answer)
                                        }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(CosmicTheme.Bg)
                                            .border(1.dp, if (isSelected) CosmicTheme.Accent else CosmicTheme.Border, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A' + optIndex).toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) CosmicTheme.Accent else CosmicTheme.TextMuted
                                        )
                                    }
                                    Text(
                                        text = optionString.replace(Regex("^[A-D]\\.\\s*"), ""),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = CosmicTheme.Text,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Next button footer
                        if (isAnswered) {
                            Button(
                                onClick = { viewModel.nextQuizQuestion() },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Accent),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(
                                    text = if (currentIdx == questions.size - 1) "Finish 📊" else "Next →",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
