package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel
import kotlinx.coroutines.launch
import java.io.InputStream
import android.util.Base64

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesMakerScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier,
    onNavigateSharing: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val currentMode by viewModel.currentMode.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    // Base64 Selection States
    val imgName by viewModel.imgName.collectAsState()
    val imgSize by viewModel.imgSize.collectAsState()
    val pdfName by viewModel.pdfName.collectAsState()
    val pdfSize by viewModel.pdfSize.collectAsState()

    // Core Generation States
    val isGenerating by viewModel.isGenerating.collectAsState()
    val notes by viewModel.generatedNotes.collectAsState()
    val summary by viewModel.generatedSummary.collectAsState()
    val showingOutput by viewModel.showingOutput.collectAsState()

    // Output tab Selection
    var activeOutputTab by remember { mutableStateOf("notes") }

    // Uri selection launchers
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileMeta = getFileMetadata(context, it)
            viewModel.imgName.value = fileMeta.first
            viewModel.imgSize.value = fileMeta.second
            val parsedBytes = readUriBytes(context, it)
            parsedBytes?.let { bytes ->
                viewModel.imgB64.value = Base64.encodeToString(bytes, Base64.NO_WRAP)
                viewModel.imgMimeType.value = context.contentResolver.getType(it) ?: "image/jpeg"
                viewModel.showToast("📷 फोटो तैयार है!")
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileMeta = getFileMetadata(context, it)
            viewModel.pdfName.value = fileMeta.first
            viewModel.pdfSize.value = fileMeta.second
            val parsedBytes = readUriBytes(context, it)
            parsedBytes?.let { bytes ->
                viewModel.pdfB64.value = Base64.encodeToString(bytes, Base64.NO_WRAP)
                viewModel.showToast("📄 PDF तैयार है!")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Mode Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CosmicTheme.Surface)
                .padding(4.dp)
        ) {
            ModeTabItem(
                title = "Text",
                isActive = currentMode == "text",
                onClick = { viewModel.currentMode.value = "text" },
                modifier = Modifier.weight(1f)
            )
            ModeTabItem(
                title = "Photo",
                isActive = currentMode == "image",
                onClick = { viewModel.currentMode.value = "image" },
                modifier = Modifier.weight(1f)
            )
            ModeTabItem(
                title = "PDF",
                isActive = currentMode == "pdf",
                onClick = { viewModel.currentMode.value = "pdf" },
                modifier = Modifier.weight(1f)
            )
        }

        // Input Layout Card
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
                // Header
                Text(
                    text = when (currentMode) {
                        "text" -> "✏️ Text पेस्ट करें"
                        "image" -> "📷 फोटो अपलोड करें"
                        else -> "📄 PDF अपलोड करें"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    )
                )

                // Input Content Body
                when (currentMode) {
                    "text" -> {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { viewModel.inputText.value = it },
                            placeholder = {
                                Text(
                                    text = "यहाँ अपना पाठ दर्ज करें...",
                                    color = CosmicTheme.TextMuted
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = CosmicTheme.Text,
                                unfocusedTextColor = CosmicTheme.Text,
                                focusedContainerColor = CosmicTheme.Surface2,
                                unfocusedContainerColor = CosmicTheme.Surface2,
                                focusedBorderColor = CosmicTheme.Accent,
                                unfocusedBorderColor = CosmicTheme.Border
                            ),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
                        )
                    }
                    "image" -> {
                        if (imgName.isNullOrEmpty()) {
                            UploadDropZone(
                                iconString = "📷",
                                helperText = "फोटो का चयन करें",
                                subText = "PNG, JPG - अधिकतम 10MB",
                                onClick = { imageLauncher.launch("image/*") }
                            )
                        } else {
                            SelectedFileCard(
                                name = imgName ?: "image_file.jpg",
                                size = imgSize ?: "Unknown size",
                                icon = "📷",
                                onClear = {
                                    viewModel.imgName.value = null
                                    viewModel.imgSize.value = null
                                    viewModel.imgB64.value = null
                                    viewModel.imgMimeType.value = null
                                }
                            )
                        }
                    }
                    "pdf" -> {
                        if (pdfName.isNullOrEmpty()) {
                            UploadDropZone(
                                iconString = "📄",
                                helperText = "PDF का चयन करें",
                                subText = "PDF - अधिकतम 20MB",
                                onClick = { pdfLauncher.launch("application/pdf") }
                            )
                        } else {
                            SelectedFileCard(
                                name = pdfName ?: "document_file.pdf",
                                size = pdfSize ?: "Unknown size",
                                icon = "📄",
                                onClear = {
                                    viewModel.pdfName.value = null
                                    viewModel.pdfSize.value = null
                                    viewModel.pdfB64.value = null
                                }
                            )
                        }
                    }
                }

                // Toolbar Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language Dropdown Selector
                    Box {
                        var expanded by remember { mutableStateOf(false) }
                        val displayLangName = when (currentLanguage) {
                            "hi" -> "🇮🇳 Hindi"
                            "en" -> "🇬🇧 English"
                            else -> "🔀 Hinglish"
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CosmicTheme.Surface2)
                                .border(1.dp, CosmicTheme.Border, RoundedCornerShape(8.dp))
                                .clickable { expanded = !expanded }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayLangName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CosmicTheme.Text
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown languages",
                                tint = CosmicTheme.Text,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(CosmicTheme.Surface2)
                        ) {
                            DropdownMenuItem(
                                text = { Text("🇮🇳 Hindi", color = CosmicTheme.Text) },
                                onClick = {
                                    viewModel.currentLanguage.value = "hi"
                                    expanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🇬🇧 English", color = CosmicTheme.Text) },
                                onClick = {
                                    viewModel.currentLanguage.value = "en"
                                    expanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🔀 Hinglish", color = CosmicTheme.Text) },
                                onClick = {
                                    viewModel.currentLanguage.value = "hinglish"
                                    expanded = false
                                }
                            )
                        }
                    }

                    // Generate Button
                    Button(
                        onClick = {
                            keyboardController?.hide()
                            viewModel.triggerGenerateNotes()
                        },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CosmicTheme.Accent,
                            contentColor = Color.White,
                            disabledContainerColor = CosmicTheme.Accent.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isGenerating) "⏳ बन रहा है..." else "✨ Notes बनाएँ",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Progress Bar
        if (isGenerating) {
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

        // Output Display Area
        AnimatedVisibility(
            visible = showingOutput && !isGenerating,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
            ) {
                Column {
                    // Inner Output Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawLine(
                                    color = CosmicTheme.Border,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                    ) {
                        OutputTabItem(
                            title = "Key Notes",
                            isActive = activeOutputTab == "notes",
                            onClick = { activeOutputTab = "notes" },
                            modifier = Modifier.weight(1f)
                        )
                        OutputTabItem(
                            title = "Summary",
                            isActive = activeOutputTab == "summary",
                            onClick = { activeOutputTab = "summary" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Tab Content rendering
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (activeOutputTab == "notes") {
                            // Key Notes List
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        val cText = notes.mapIndexed { idx, it -> "${idx + 1}. $it" }.joinToString("\n")
                                        clipboardManager.setText(AnnotatedString(cText))
                                        viewModel.showToast("📋 नोट्स कॉपी हो गए!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Copy Notes", color = CosmicTheme.Text, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                notes.forEachIndexed { index, note ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(CosmicTheme.AccentLight)
                                                .border(1.dp, CosmicTheme.Accent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = CosmicTheme.Accent
                                                )
                                            )
                                        }
                                        Card(
                                            modifier = Modifier.weight(1f),
                                            colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface2),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = note,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = CosmicTheme.Text,
                                                    lineHeight = 20.sp
                                                ),
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Summary Section Page
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(summary))
                                        viewModel.showToast("📋 सारांश कॉपी हो गया!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Surface2),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Copy Summary", color = CosmicTheme.Text, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CosmicTheme.GreenLight)
                                    .border(1.dp, CosmicTheme.Green, RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = summary,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = CosmicTheme.Text,
                                        lineHeight = 22.sp
                                    )
                                )
                            }
                        }
                    }

                    // Outputs Action Cards
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicTheme.Surface2)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.saveCurrentNotes() },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Green),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("💾 Save", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onNavigateSharing() },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Blue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("📤 Export", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.currentScreen.value = "quiz" },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Purple),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("📊 Take Quiz", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.currentScreen.value = "flash" },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Pink),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("🎨 Cards", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- Local Styled Helpers ---

@Composable
fun ModeTabItem(
    title: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) CosmicTheme.AccentLight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isActive) CosmicTheme.Accent else CosmicTheme.TextMuted
            )
        )
    }
}

@Composable
fun OutputTabItem(
    title: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .drawBehind {
                if (isActive) {
                    drawLine(
                        color = CosmicTheme.Accent,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 3.dp.toPx()
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isActive) CosmicTheme.Accent else CosmicTheme.TextMuted
            )
        )
    }
}

@Composable
fun UploadDropZone(
    iconString: String,
    helperText: String,
    subText: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicTheme.Surface2)
            .border(1.5.dp, CosmicTheme.Border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = iconString, fontSize = 42.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = helperText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                color = CosmicTheme.Text
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subText,
            style = MaterialTheme.typography.bodySmall.copy(
                color = CosmicTheme.TextMuted
            )
        )
    }
}

@Composable
fun SelectedFileCard(
    name: String,
    size: String,
    icon: String,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicTheme.Surface2)
            .border(1.dp, CosmicTheme.Border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CosmicTheme.AccentLight),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 180.dp)
                )
                Text(
                    text = size,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = CosmicTheme.TextMuted
                    )
                )
            }
        }
        IconButton(onClick = onClear) {
            Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = "Remove file item",
                tint = CosmicTheme.TextMuted
            )
        }
    }
}

// --- ContentResolver File Access Helpers ---

private fun getFileMetadata(context: Context, uri: Uri): Pair<String, String> {
    var name = "unknown_file"
    var size = "0 Bytes"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (cursor.moveToFirst()) {
            if (nameIndex != -1) name = cursor.getString(nameIndex)
            if (sizeIndex != -1) {
                val sizeBytes = cursor.getLong(sizeIndex)
                size = when {
                    sizeBytes < 1024 -> "$sizeBytes Bytes"
                    sizeBytes < 1024 * 1024 -> "${String.format(Locale.US, "%.1f", sizeBytes / 1024.0)} KB"
                    else -> "${String.format(Locale.US, "%.1f", sizeBytes / (1024.0 * 1024.0))} MB"
                }
            }
        }
    }
    return Pair(name, size)
}

private fun readUriBytes(context: Context, uri: Uri): ByteArray? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { inputStream: InputStream ->
            inputStream.readBytes()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
