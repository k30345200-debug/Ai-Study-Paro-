package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShareScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val clipboardManager = LocalClipboardManager.current

    val notes by viewModel.generatedNotes.collectAsState()
    val summary by viewModel.generatedSummary.collectAsState()

    // Assemble the complete compiled study note text
    val fullNotesContent = remember(notes, summary) {
        if (notes.isEmpty()) "" else {
            buildString {
                append("📚 STUDY NOTES & SUMMARY - STUDYAI PRO\n\n")
                append("📝 KEY NOTES:\n")
                notes.forEachIndexed { i, n -> append("${i + 1}. $n\n") }
                append("\n💡 SUMMARY:\n")
                append(summary)
            }
        }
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
                text = "📤 Share & Export",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicTheme.Text
                )
            )
            Text(
                text = "तैयार नोट्स को दूसरों के साथ साझा या निर्यात करें।",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = CosmicTheme.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Action Grid card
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
                    text = "📤 Share Actions",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CosmicTheme.Text
                    )
                )

                if (fullNotesContent.isEmpty()) {
                    Text(
                        text = "⚠️ साझा करने के लिए कोई सक्रिय नोट्स नहीं हैं! कृपया पहले Notes Maker से नोट्स तैयार करें।",
                        color = CosmicTheme.TextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShareCardItem(
                            title = "WhatsApp",
                            subtitle = "Share on WhatsApp",
                            icon = "💬",
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, fullNotesContent)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share notes via")
                                context.startActivity(shareIntent)
                            }
                        )

                        ShareCardItem(
                            title = "Email",
                            subtitle = "Send via Mail",
                            icon = "📧",
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "StudyAI Pro - Study Notes & Summary")
                                    putExtra(Intent.EXTRA_TEXT, fullNotesContent)
                                }
                                val chooser = Intent.createChooser(intent, "Send Email")
                                context.startActivity(chooser)
                            }
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShareCardItem(
                            title = "Copy Text",
                            subtitle = "Copy to Clipboard",
                            icon = "📋",
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                            onClick = {
                                clipboardManager.setText(AnnotatedString(fullNotesContent))
                                viewModel.showToast("📋 नोट्स क्लिपबोर्ड पर कॉपी हो गए!")
                            }
                        )

                        ShareCardItem(
                            title = "Print / PDF",
                            subtitle = "Export or print PDF",
                            icon = "🖨️",
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                            onClick = {
                                printHtml(context, fullNotesContent)
                                viewModel.showToast("🖨️ प्रिंट लेआउट खुल रहा है...")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShareCardItem(
    title: String,
    subtitle: String,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicTheme.Surface2)
            .border(1.dp, CosmicTheme.Border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = icon, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CosmicTheme.Text
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = CosmicTheme.TextMuted,
                    fontSize = 11.sp
                )
            )
        }
    }
}

// --- Android Webview Print API helper ---

private fun printHtml(context: Context, text: String) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = "StudyAI-Notes-${System.currentTimeMillis()}"
            val printAdapter = view.createPrintDocumentAdapter(jobName)
            val builder = PrintAttributes.Builder()
            printManager.print(jobName, printAdapter, builder.build())
        }
    }

    val htmlDocument = buildString {
        append("<html><head><style>")
        append("body { font-family: sans-serif; padding: 20px; color: #1a1a1a; line-height: 1.6; }")
        append("h1 { color: #ff5f1f; border-bottom: 2px solid #ff5f1f; padding-bottom: 8px; font-size: 24px; }")
        append("h3 { color: #222; margin-top: 24px; font-size: 18px; }")
        append("ul { padding-left: 20px; }")
        append("li { margin-bottom: 8px; font-size: 14px; }")
        append(".summary { background: #e8f4ed; border-left: 4px solid #22d3a0; padding: 12px; margin-top: 10px; border-radius: 4px; font-size: 14px; }")
        append("</style></head><body>")
        append(
            text.replace("\n", "<br>")
                .replace("📝 KEY NOTES:", "<h3>📝 Key Notes</h3>")
                .replace("💡 SUMMARY:", "<h3>💡 Summary</h3>")
                .replace("📚 STUDY NOTES & SUMMARY - STUDYAI PRO", "<h1>📚 Study Notes & Summary</h1>")
        )
        append("</body></html>")
    }

    webView.loadDataWithBaseURL(null, htmlDocument, "text/html", "UTF-8", null)
}
