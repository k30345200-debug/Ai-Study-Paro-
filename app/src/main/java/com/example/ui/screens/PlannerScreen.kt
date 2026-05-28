package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlannerTask
import com.example.ui.components.CosmicTheme
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.viewmodel.StudyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannerScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val calendarMonth by viewModel.selectedCalendarMonth.collectAsState()
    val selectedDateString by viewModel.selectedDateString.collectAsState()
    val allTasks by viewModel.plannerTasks.collectAsState()

    var taskInputText by remember { mutableStateOf("") }

    // Constants for Calendar Math
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.US)
    val dayFormat = SimpleDateFormat("EEE MMM dd yyyy", Locale.US)

    // Current Date constants
    val today = Calendar.getInstance()
    val todayDateString = dayFormat.format(today.time)

    // Generate Calendar parameters
    val tempCal = calendarMonth.clone() as Calendar
    tempCal.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1 // 0-indexed (Sunday = 0, Saturday = 6)
    val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Filter tasks for the selected date
    val selectedTasks = allTasks.filter { it.dateString == selectedDateString }

    // Map tasks by date to render green markers on days with items
    val taskMap = allTasks.groupBy { it.dateString }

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
                text = "📅 Study Planner",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "अपने अध्ययन की योजना बनाएँ — लक्ष्य हासिल करें!",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Calendar Grid Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header navigation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val newMonth = calendarMonth.clone() as Calendar
                            newMonth.add(Calendar.MONTH, -1)
                            viewModel.selectedCalendarMonth.value = newMonth
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("← Prev", color = CosmicTheme.Text, fontSize = 11.sp)
                    }

                    Text(
                        text = monthFormat.format(calendarMonth.time),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = CosmicTheme.Text
                        )
                    )

                    Button(
                        onClick = {
                            val newMonth = calendarMonth.clone() as Calendar
                            newMonth.add(Calendar.MONTH, 1)
                            viewModel.selectedCalendarMonth.value = newMonth
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Next →", color = CosmicTheme.Text, fontSize = 11.sp)
                    }
                }

                // Days headers row
                val dayNames = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayNames.forEach { name ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CosmicTheme.TextMutedDark,
                                    letterSpacing = 1.sp
                                ),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }

                // Grid Days Rendering (7 columns)
                val totalCells = firstDayOfWeek + daysInMonth
                val rows = (totalCells + 6) / 7

                Column {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (col in 0 until 7) {
                                val cellIdx = (row * 7) + col
                                val dayNum = cellIdx - firstDayOfWeek + 1

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (dayNum in 1..daysInMonth) {
                                        val dayCal = calendarMonth.clone() as Calendar
                                        dayCal.set(Calendar.DAY_OF_MONTH, dayNum)
                                        val dateString = dayFormat.format(dayCal.time)

                                        val isToday = dateString == todayDateString
                                        val isSelected = dateString == selectedDateString
                                        val hasTasks = taskMap[dateString]?.isNotEmpty() == true

                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        isSelected -> CosmicTheme.Accent
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    width = if (isToday) 1.5.dp else 1.dp,
                                                    color = when {
                                                        isSelected -> Color.Transparent
                                                        isToday -> CosmicTheme.Accent
                                                        else -> Color.Transparent
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    viewModel.selectedDateString.value = dateString
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "$dayNum",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) Color.White else CosmicTheme.Text
                                                    )
                                                )
                                                if (hasTasks && !isSelected) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(CosmicTheme.Green)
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
            }
        }

        // Selected Date Task Manager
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
                // Header displaying selected date with readable Hindi style
                val dateParser = dayFormat.parse(selectedDateString) ?: Date()
                val friendlyFormat = SimpleDateFormat("EEEE, d MMMM", Locale.US).format(dateParser)
                Text(
                    text = "📝 Tasks — $friendlyFormat",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    )
                )

                // Task inputs Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = taskInputText,
                        onValueChange = { taskInputText = it },
                        placeholder = { Text("टास्क जोड़ें...", color = CosmicTheme.TextMuted) },
                        modifier = Modifier.weight(1f).heightIn(max = 50.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CosmicTheme.Text,
                            unfocusedTextColor = CosmicTheme.Text,
                            focusedContainerColor = CosmicTheme.Surface2,
                            unfocusedContainerColor = CosmicTheme.Surface2,
                            focusedBorderColor = CosmicTheme.Accent,
                            unfocusedBorderColor = CosmicTheme.Border
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (taskInputText.trim().isNotEmpty()) {
                                viewModel.savePlannerTask(taskInputText)
                                taskInputText = ""
                                keyboardController?.hide()
                            }
                        })
                    )
                    IconButton(
                        onClick = {
                            if (taskInputText.trim().isNotEmpty()) {
                                viewModel.savePlannerTask(taskInputText)
                                taskInputText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = CosmicTheme.Accent)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add planner item",
                            tint = Color.White
                        )
                    }
                }

                // Render specific selected date Task Items
                if (selectedTasks.isEmpty()) {
                    EmptyPlaceholder(icon = Icons.Default.DateRange, message = "इस दिन के लिए कोई टास्क नहीं है!")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        selectedTasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CosmicTheme.Surface2)
                                    .border(1.dp, CosmicTheme.Border, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Custom Radio Indicator
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (task.isCompleted) CosmicTheme.GreenLight else Color.Transparent)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (task.isCompleted) CosmicTheme.Green else CosmicTheme.BorderHeavy,
                                                shape = CircleShape
                                            )
                                            .clickable { viewModel.togglePlannerTask(task) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (task.isCompleted) {
                                            Text(
                                                text = "✓",
                                                color = CosmicTheme.Green,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    // Task Text representation
                                    Text(
                                        text = task.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (task.isCompleted) CosmicTheme.TextMuted else CosmicTheme.Text,
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deletePlannerTask(task) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Remove planner option item",
                                        tint = CosmicTheme.TextMuted,
                                        modifier = Modifier.size(18.dp)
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
