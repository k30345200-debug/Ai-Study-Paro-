package com.example.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserVaultItem
import com.example.ui.components.CosmicTheme
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.viewmodel.StudyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaVaultScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val vaultItems by viewModel.vaultItems.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedItemForDetail by remember { mutableStateOf<UserVaultItem?>(null) }
    var showAddTextDialog by remember { mutableStateOf(false) }

    // Text Input Form State
    var textNoteTitle by remember { mutableStateOf("") }
    var textNoteContent by remember { mutableStateOf("") }

    // Helper to query filename & size safely
    fun getFileNameAndSize(uri: Uri): Pair<String, String> {
        var name = "unknown_file"
        var sizeStr = "Unknown size"
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) {
                        name = cursor.getString(nameIndex)
                    }
                    if (sizeIndex != -1) {
                        val sizeBytes = cursor.getLong(sizeIndex)
                        sizeStr = when {
                            sizeBytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", sizeBytes.toDouble() / (1024 * 1024))
                            sizeBytes >= 1024 -> "${sizeBytes / 1024} KB"
                            else -> "$sizeBytes B"
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return Pair(name, sizeStr)
    }

    // Launchers for media & file picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val (name, size) = getFileNameAndSize(it)
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val bytes = stream.readBytes()
                    val base64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                    viewModel.saveVaultMedia(
                        title = "",
                        base64 = base64,
                        mimeType = context.contentResolver.getType(it) ?: "image/jpeg",
                        fileName = name,
                        fileSize = size
                    )
                }
            } catch (e: Exception) {
                viewModel.showToast("फ़ोटो लोड करने में विफल: ${e.localizedMessage}")
            }
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val (name, size) = getFileNameAndSize(it)
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val bytes = stream.readBytes()
                    val base64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                    viewModel.saveVaultMedia(
                        title = "",
                        base64 = base64,
                        mimeType = context.contentResolver.getType(it) ?: "application/octet-stream",
                        fileName = name,
                        fileSize = size
                    )
                }
            } catch (e: Exception) {
                viewModel.showToast("फाइल लोड करने में विफल: ${e.localizedMessage}")
            }
        }
    }

    val filteredItems = remember(vaultItems, searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            vaultItems
        } else {
            vaultItems.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        (it.textContent?.contains(searchQuery, ignoreCase = true) == true) ||
                        (it.fileName?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "📁 मेरी सुरक्षित तिजोरी",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "यहाँ पर किसी भी तरह की फ़ाइल, फ़ोटो, या टेक्स्ट सुरक्षित रखें।",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Action Grid Buttons (Text, Photo, File)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { showAddTextDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.PurpleLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, CosmicTheme.Purple.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Text Icon", tint = CosmicTheme.Purple)
                Spacer(modifier = Modifier.width(6.dp))
                Text("टेक्स्ट जोड़ें", color = CosmicTheme.Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { imagePickerLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.GreenLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, CosmicTheme.Green.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = "Add Photo Icon", tint = CosmicTheme.Green)
                Spacer(modifier = Modifier.width(6.dp))
                Text("फ़ोटो सहेजें", color = CosmicTheme.Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { filePickerLauncher.launch("*/*") },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.BlueLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, CosmicTheme.Blue.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Build, contentDescription = "Upload File Icon", tint = CosmicTheme.Blue)
                Spacer(modifier = Modifier.width(6.dp))
                Text("फ़ाइल जोड़ें", color = CosmicTheme.Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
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
                placeholder = { Text("तिजोरी में खोजें...", color = CosmicTheme.TextMuted) },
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

            if (vaultItems.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearAllVaultItems() },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CosmicTheme.Surface2, RoundedCornerShape(12.dp))
                        .border(1.dp, CosmicTheme.Border, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear All Vault",
                        tint = Color.Red
                    )
                }
            }
        }

        // Vault Safe items count & stats
        Text(
            text = "आइटम की कुल संख्या: ${vaultItems.size}",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = CosmicTheme.TextMuted,
                letterSpacing = 1.1.sp
            )
        )

        // Vault Display Content
        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyPlaceholder(
                    icon = Icons.Default.Star,
                    message = if (searchQuery.isNotEmpty()) "कोई मिलान परिणाम नहीं मिला!" else "आपकी सुरक्षित तिजोरी खाली है! ऊपर दिए बटनों का उपयोग करके फ़ाइलें, फ़ोटो या टेक्स्ट सुरक्षित रखें।"
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems) { item ->
                    VaultItemCard(
                        item = item,
                        onClick = { selectedItemForDetail = item },
                        onDelete = { viewModel.deleteVaultItem(item) }
                    )
                }
            }
        }
    }

    // --- DIALOGS & OVERLAYS ---

    // 1. Detail View Modal Dialog
    selectedItemForDetail?.let { item ->
        Dialog(onDismissRequest = { selectedItemForDetail = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(20.dp),
                color = CosmicTheme.Surface2,
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.BorderHeavy)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val badgeClr = when (item.type) {
                                "text" -> CosmicTheme.Purple
                                "image" -> CosmicTheme.Green
                                else -> CosmicTheme.Blue
                            }
                            val badgeBg = when (item.type) {
                                "text" -> CosmicTheme.PurpleLight
                                "image" -> CosmicTheme.GreenLight
                                else -> CosmicTheme.BlueLight
                            }
                            val typeIcon = when (item.type) {
                                "text" -> Icons.Default.Edit
                                "image" -> Icons.Default.Star
                                else -> Icons.Default.Build
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(badgeBg, CircleShape)
                                    .border(1.dp, badgeClr.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(typeIcon, contentDescription = "Type Badge", tint = badgeClr, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = item.type.uppercase(Locale.getDefault()),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = badgeClr
                                )
                            )
                        }

                        IconButton(
                            onClick = { selectedItemForDetail = null }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close details modal", tint = CosmicTheme.TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = CosmicTheme.Text
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                    Text(
                        text = "जोड़ा गया: $dateStr",
                        style = MaterialTheme.typography.labelSmall.copy(color = CosmicTheme.TextMuted),
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(top = 4.dp, bottom = 16.dp)
                    )

                    // Content Viewer
                    when (item.type) {
                        "text" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                                    .background(CosmicTheme.Surface, RoundedCornerShape(12.dp))
                                    .border(1.dp, CosmicTheme.Border, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()
                                ) {
                                    Text(
                                        text = item.textContent ?: "",
                                        color = CosmicTheme.Text,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(item.textContent ?: ""))
                                        viewModel.showToast("📋 टेक्स्ट क्लिपबोर्ड पर कॉपी किया गया!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.PurpleLight),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Copy text", tint = CosmicTheme.Purple)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("कॉपी करें", color = CosmicTheme.Purple)
                                }
                                Button(
                                    onClick = {
                                        viewModel.deleteVaultItem(item)
                                        selectedItemForDetail = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FF0000)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = Color.Red)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("हटाएं", color = Color.Red)
                                }
                            }
                        }
                        "image" -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CosmicTheme.Bg)
                                    .border(1.dp, CosmicTheme.Border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val bitmap = remember(item.fileBase64) {
                                    try {
                                        val decodedBytes = Base64.decode(item.fileBase64, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                                    } catch (e: Exception) {
                                        null
                                    }
                                }
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Full visual",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Default.Warning, contentDescription = "Error image", tint = CosmicTheme.TextMuted, modifier = Modifier.size(50.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "फ़ाइल का नाम: ${item.fileName ?: "N/A"}",
                                color = CosmicTheme.Text,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Text(
                                text = "फ़ाइल साइज़: ${item.fileSize ?: "Unknown"}",
                                color = CosmicTheme.TextMuted,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.Start)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    viewModel.deleteVaultItem(item)
                                    selectedItemForDetail = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FF0000)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = Color.Red)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("तिजोरी से हटाएं", color = Color.Red)
                            }
                        }
                        else -> {
                            // File view dialog
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CosmicTheme.Border, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(CosmicTheme.BlueLight, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Build, contentDescription = "Doc Icon", tint = CosmicTheme.Blue, modifier = Modifier.size(24.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.fileName ?: "unsupported_doc", color = CosmicTheme.Text, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(item.fileSize ?: "Unknown size", color = CosmicTheme.TextMuted, fontSize = 12.sp)
                                        Text("Mime: ${item.mimeType ?: "binary"}", color = CosmicTheme.TextMutedDark, fontSize = 10.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    viewModel.deleteVaultItem(item)
                                    selectedItemForDetail = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FF0000)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete file item", tint = Color.Red)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("फ़ाइल तिजोरी से मिटाएं", color = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. Add New Text Dialog Box
    if (showAddTextDialog) {
        Dialog(onDismissRequest = { showAddTextDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(20.dp),
                color = CosmicTheme.Surface2,
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.BorderHeavy)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "✍️ सहेजें गुप्त टेक्स्ट",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        )
                    )

                    OutlinedTextField(
                        value = textNoteTitle,
                        onValueChange = { textNoteTitle = it },
                        label = { Text("शीर्षक (Title)", color = CosmicTheme.TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CosmicTheme.Text,
                            unfocusedTextColor = CosmicTheme.Text,
                            focusedBorderColor = CosmicTheme.Accent,
                            unfocusedBorderColor = CosmicTheme.Border
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = textNoteContent,
                        onValueChange = { textNoteContent = it },
                        label = { Text("टेक्स्ट या गुप्त संदेश (Text Content)", color = CosmicTheme.TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CosmicTheme.Text,
                            unfocusedTextColor = CosmicTheme.Text,
                            focusedBorderColor = CosmicTheme.Accent,
                            unfocusedBorderColor = CosmicTheme.Border
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showAddTextDialog = false
                                textNoteTitle = ""
                                textNoteContent = ""
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CosmicTheme.Text)
                        ) {
                            Text("रद्द करें")
                        }

                        Button(
                            onClick = {
                                if (textNoteTitle.trim().isEmpty() || textNoteContent.trim().isEmpty()) {
                                    viewModel.showToast("कृपया दोनों फ़ील्ड्स भरें!")
                                    return@Button
                                }
                                viewModel.saveVaultText(textNoteTitle, textNoteContent)
                                showAddTextDialog = false
                                textNoteTitle = ""
                                textNoteContent = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Accent),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("सुरक्षित सहेजें", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VaultItemCard(
    item: UserVaultItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .border(1.dp, CosmicTheme.Border, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (item.type == "image") {
                // Background visual thumbnail for photos!
                val bitmap = remember(item.fileBase64) {
                    try {
                        val decodedBytes = Base64.decode(item.fileBase64, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                    } catch (e: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                // Smooth dark gradient cover over thumb to ensure text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xAA000000), Color(0xEC000000))
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header badge row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val iconVal = when (item.type) {
                        "text" -> Icons.Default.Edit
                        "image" -> Icons.Default.Star
                        else -> Icons.Default.Build
                    }
                    val tintClr = when (item.type) {
                        "text" -> CosmicTheme.Purple
                        "image" -> CosmicTheme.Green
                        else -> CosmicTheme.Blue
                    }
                    val bgClr = when (item.type) {
                        "text" -> CosmicTheme.PurpleLight
                        "image" -> CosmicTheme.GreenLight
                        else -> CosmicTheme.BlueLight
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(bgClr, CircleShape)
                            .border(1.dp, tintClr.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(iconVal, contentDescription = "Item type", tint = tintClr, modifier = Modifier.size(14.dp))
                    }

                    IconButton(
                        onClick = { onDelete() },
                        modifier = Modifier
                            .size(26.dp)
                            .background(Color(0x33FF0000), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Quick delete", tint = Color.Red, modifier = Modifier.size(14.dp))
                    }
                }

                // Footer title and info description
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CosmicTheme.Text
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val relativeDesc = when (item.type) {
                        "text" -> "टेक्स्ट नोट"
                        "image" -> item.fileSize ?: "फ़ोटो सहेजी"
                        else -> item.fileSize ?: "फ़ाइल सहेजी"
                    }
                    Text(
                        text = relativeDesc,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (item.type == "image") CosmicTheme.TextMuted.copy(alpha = 0.9f) else CosmicTheme.TextMuted,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
