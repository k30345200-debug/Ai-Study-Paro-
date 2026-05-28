package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    // Form inputs
    var userName by remember { mutableStateOf("") }
    var userContact by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("सॉफ्टवेयर/ऐप समस्या (App Bug)") }
    var issueDetail by remember { mutableStateOf("") }

    var isDropdownExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        "सॉफ्टवेयर/ऐप समस्या (App Bug)",
        "नोट्स और एआई समस्या (AI Generation Error)",
        "तिजोरी / डेटा सुरक्षित समस्या (Vault Issue)",
        "नया फीचर सुझाव (Feature Suggestion)",
        "सामान्य सवाल (General Query/Inquiry)"
    )

    // Build the ticket document content
    fun buildSupportTicket(): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val dateString = dateFormat.format(Date())
        return """
📄 [ STUDYAI PRO - SUPPORT TICKET FILE ]
----------------------------------------------
👤 USER DETAILS (उपयोगकर्ता विवरण):
----------------------------------------------
📛 Name: ${userName.ifEmpty { "Not Provided" }}
📞 Contact: ${userContact.ifEmpty { "Not Provided" }}
📅 Date & Time: $dateString
🏷️ Category: $selectedCategory

----------------------------------------------
🔧 ISSUE DESCRIPTION (समस्या का विवरण):
----------------------------------------------
📝 ${issueDetail.ifEmpty { "No details specified." }}

----------------------------------------------
⚙️ DIAGNOSTICS (सिस्टम निदान):
- App: StudyAI Pro Premium Edition
- OS: Android OS Core Platform
- Ticket Status: PENDING / OPEN
----------------------------------------------
        """.trimIndent()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Support Banner Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "📞 ग्राहक सहायता (Customer Care)",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "ऐप में कोई भी समस्या हो, नीचे अपनी शिकायत दर्ज करें। वह सीधे हमारे WhatsApp नंबर 8824062214 पर फाइल के रूप में भेजी जाएगी।",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                ),
                lineHeight = 20.sp
            )
        }

        // Card Container for Support Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "✍️ सहायता टिकट शिकायत फॉर्म (Complaint Form)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    )
                )

                // Input Name
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("आपका नाम (Your Name)", color = CosmicTheme.TextMuted) },
                    placeholder = { Text("उदा. धर्मेंद्र मीणा", color = CosmicTheme.TextMutedDark) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CosmicTheme.Text,
                        unfocusedTextColor = CosmicTheme.Text,
                        focusedBorderColor = CosmicTheme.Accent,
                        unfocusedBorderColor = CosmicTheme.Border
                    ),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User Name Icon", tint = CosmicTheme.TextMuted) },
                    shape = RoundedCornerShape(10.dp)
                )

                // Input Contact
                OutlinedTextField(
                    value = userContact,
                    onValueChange = { userContact = it },
                    label = { Text("आपका मोबाइल नंबर (Mobile Number)", color = CosmicTheme.TextMuted) },
                    placeholder = { Text("उदा. 8824062214", color = CosmicTheme.TextMutedDark) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CosmicTheme.Text,
                        unfocusedTextColor = CosmicTheme.Text,
                        focusedBorderColor = CosmicTheme.Accent,
                        unfocusedBorderColor = CosmicTheme.Border
                    ),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Contact Icon", tint = CosmicTheme.TextMuted) },
                    shape = RoundedCornerShape(10.dp)
                )

                // Problem Category dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("समस्या का विभाग (Select Category)", color = CosmicTheme.TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CosmicTheme.Text,
                            unfocusedTextColor = CosmicTheme.Text,
                            focusedBorderColor = CosmicTheme.Accent,
                            unfocusedBorderColor = CosmicTheme.Border
                        ),
                        trailingIcon = {
                            IconButton(onClick = { isDropdownExpanded = !isDropdownExpanded }) {
                                Icon(
                                    imageVector = if (isDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                                    contentDescription = "Drop Menu",
                                    tint = CosmicTheme.TextMuted
                                )
                            }
                        },
                        leadingIcon = { Icon(Icons.Default.List, contentDescription = "Category Icon", tint = CosmicTheme.TextMuted) },
                        shape = RoundedCornerShape(10.dp)
                    )

                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(CosmicTheme.Surface2)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = CosmicTheme.Text, fontSize = 14.sp) },
                                onClick = {
                                    selectedCategory = cat
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Problem Details Input
                OutlinedTextField(
                    value = issueDetail,
                    onValueChange = { issueDetail = it },
                    label = { Text("अपनी समस्या विस्तार से लिखें (Write Issue Here)", color = CosmicTheme.TextMuted) },
                    placeholder = { Text("उदा. ऐप का एआई नोट्स जनरेटर ठीक से रेस्पोंस नहीं कर रहा है...", color = CosmicTheme.TextMutedDark) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CosmicTheme.Text,
                        unfocusedTextColor = CosmicTheme.Text,
                        focusedBorderColor = CosmicTheme.Accent,
                        unfocusedBorderColor = CosmicTheme.Border
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                // Detailed Informative Note
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicTheme.AccentLight, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Information info", tint = CosmicTheme.Accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "सबमिट करने पर यह शिकायत एक साफ फाइल जैसा रूप लेकर आपके व्हाट्सएप चैट पर ऑटो-फिल हो जाएगी। जिससे डेवलपर को तुरंत समझ आ सके।",
                            color = CosmicTheme.Text,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Primary WhatsApp Button
                Button(
                    onClick = {
                        if (issueDetail.trim().isEmpty()) {
                            viewModel.showToast("कृपया पहले समस्या का विवरण लिखें!")
                            return@Button
                        }
                        val finalReport = buildSupportTicket()

                        // Copy to clipboard for maximum user security/reliability
                        clipboardManager.setText(AnnotatedString(finalReport))
                        viewModel.showToast("📋 शिकायत टिकट कॉपी कर ली गई है!")

                        // Launch whatsapp URL
                        val phoneNo = "918824062214"
                        try {
                            val whatsappIntent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://api.whatsapp.com/send?phone=$phoneNo&text=${Uri.encode(finalReport)}")
                            }
                            context.startActivity(whatsappIntent)
                        } catch (ex: Exception) {
                            // Secondary fallback deep link
                            try {
                                val fallbackUri = Uri.parse("https://wa.me/$phoneNo?text=${Uri.encode(finalReport)}")
                                val webIntent = Intent(Intent.ACTION_VIEW, fallbackUri)
                                context.startActivity(webIntent)
                            } catch (e: Exception) {
                                viewModel.showToast("⚠️ व्हाट्सएप खोलने में असमर्थ: ${e.localizedMessage}")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicTheme.Green),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.dp, CosmicTheme.GreenLight, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Send WhatsApp Info", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WhatsApp पर शिकायत फाइल भेजें",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Secondary Copy File content button
                OutlinedButton(
                    onClick = {
                        val report = buildSupportTicket()
                        clipboardManager.setText(AnnotatedString(report))
                        viewModel.showToast("📋 रिपोर्ट टेक्स्ट फाइल क्लिपबोर्ड पर कॉपी हो गई है!")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.Border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CosmicTheme.Text)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Copy Report text Icon", tint = CosmicTheme.TextMuted, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("रिपोर्ट फाइल कॉपी करें (Copy Ticket File)")
                }
            }
        }

        // Live Preview of Ticket File
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicTheme.Surface2),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicTheme.BorderHeavy)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = "File Icon badge", tint = CosmicTheme.Accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "शिकायत टिकट प्रीव्यू (Ticket File Preview)",
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text,
                        fontSize = 13.sp
                    )
                }

                Divider(color = CosmicTheme.Border, thickness = 1.dp)

                Text(
                    text = buildSupportTicket(),
                    color = CosmicTheme.TextMuted,
                    fontSize = 11.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x11000000), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                )
            }
        }
    }
}
