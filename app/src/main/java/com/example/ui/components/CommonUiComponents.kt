package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// --- Cosmic Color Palette ---
object CosmicTheme {
    val Bg = Color(0xFF0B0D17)
    val Surface = Color(0xFF141727)
    val Surface2 = Color(0xFF1E223B)
    val Border = Color(0x14FFFFFF)
    val BorderHeavy = Color(0x26FFFFFF)
    val Text = Color(0xFFF8F9FD)
    val TextMuted = Color(0xFF94A3B8)
    val TextMutedDark = Color(0xFF475569)
    val Accent = Color(0xFF6366F1)
    val AccentLight = Color(0x1C6366F1)
    val Green = Color(0xFF10B981)
    val GreenLight = Color(0x1E10B981)
    val Blue = Color(0xFF38BDF8)
    val BlueLight = Color(0x1E38BDF8)
    val Purple = Color(0xFF8B5CF6)
    val PurpleLight = Color(0x1E8B5CF6)
    val Yellow = Color(0xFFF59E0B)
    val YellowLight = Color(0x1EF59E0B)
    val Pink = Color(0xFFEC4899)
    val PinkLight = Color(0x1EEC4899)

    val BackgroundBrush = Brush.verticalGradient(
        colors = listOf(Bg, Color(0xFF0F1222), Color(0xFF070810))
    )
}

// --- Status Bar & Top App Bar ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CosmicAppBar(
    title: String,
    onMenuClick: () -> Unit,
    trailingContent: @Composable (RowScope.() -> Unit)? = null
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Study",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = CosmicTheme.Text,
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    text = "AI",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = CosmicTheme.Accent,
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    text = " Pro",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CosmicTheme.TextMuted,
                        fontSize = 17.sp
                    )
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu Drawer",
                    tint = CosmicTheme.Text
                )
            }
        },
        actions = {
            if (trailingContent != null) {
                trailingContent()
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = CosmicTheme.Surface.copy(alpha = 0.95f),
            titleContentColor = CosmicTheme.Text,
            navigationIconContentColor = CosmicTheme.Text
        ),
        modifier = Modifier.drawBehind {
            drawLine(
                color = CosmicTheme.Border,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }
    )
}

// --- Custom Toast Banner ---
@Composable
fun ToastNotification(
    message: String?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = !message.isNullOrEmpty(),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        if (!message.isNullOrEmpty()) {
            LaunchedEffect(message) {
                delay(2800)
                onDismiss()
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(CosmicTheme.Surface2)
                    .border(1.dp, CosmicTheme.BorderHeavy, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Alert Info",
                        tint = CosmicTheme.Accent
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = CosmicTheme.Text,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

// --- Empty States Widget ---
@Composable
fun EmptyPlaceholder(
    icon: ImageVector,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(CosmicTheme.Surface2)
                .border(1.dp, CosmicTheme.Border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Placeholder Icon",
                modifier = Modifier.size(36.dp),
                tint = CosmicTheme.TextMuted
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = CosmicTheme.TextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        )
    }
}

// --- Navigation Item Grid/Row ---
@Composable
fun SidebarItem(
    title: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 12.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) CosmicTheme.AccentLight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isActive) CosmicTheme.Accent else CosmicTheme.TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) CosmicTheme.Accent else CosmicTheme.Text
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
