package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.api.RetrofitClient
import com.example.data.database.AppDatabase
import com.example.data.repository.StudyRepository
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.viewmodel.StudyViewModel
import com.example.ui.viewmodel.StudyViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "study_ai_pro_database"
        ).fallbackToDestructiveMigration(true).build()
    }

    private val repository by lazy {
        StudyRepository(
            savedNoteDao = database.savedNoteDao(),
            plannerTaskDao = database.plannerTaskDao(),
            userVaultItemDao = database.userVaultItemDao(),
            apiService = RetrofitClient.service
        )
    }

    private val viewModel: StudyViewModel by viewModels {
        StudyViewModelFactory(application, repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val currentScreen by viewModel.currentScreen.collectAsState()
            val toastMessage by viewModel.toastMessage.collectAsState()
            val savedNotes by viewModel.savedNotes.collectAsState()

            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            // Material 3 Cosmic Dark Theme container
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = CosmicTheme.Accent,
                    onPrimary = Color.White,
                    surface = CosmicTheme.Surface,
                    onSurface = CosmicTheme.Text,
                    background = CosmicTheme.Bg,
                    onBackground = CosmicTheme.Text
                )
            ) {
                if (currentScreen == "splash") {
                    SplashScreen(
                        onTimeout = { viewModel.currentScreen.value = "home" }
                    )
                } else {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = CosmicTheme.Surface,
                            modifier = Modifier
                                .width(280.dp)
                                .fillMaxHeight()
                                .background(CosmicTheme.Surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(CosmicTheme.Accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "SL",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "StudyAI Pro",
                                            fontWeight = FontWeight.Black,
                                            color = CosmicTheme.Text,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = "by Tech Leader",
                                            color = CosmicTheme.TextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = CosmicTheme.Border, modifier = Modifier.padding(horizontal = 16.dp))
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "MAIN OPTIONS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CosmicTheme.TextMutedDark,
                                    letterSpacing = 1.3.sp
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )

                            SidebarItem(
                                title = "Home",
                                icon = Icons.Default.Home,
                                isActive = currentScreen == "home",
                                onClick = {
                                    viewModel.currentScreen.value = "home"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Notes Maker",
                                icon = Icons.Default.Edit,
                                isActive = currentScreen == "notes",
                                onClick = {
                                    viewModel.currentScreen.value = "notes"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Saved Notes",
                                icon = Icons.Default.Star,
                                isActive = currentScreen == "saved",
                                onClick = {
                                    viewModel.currentScreen.value = "saved"
                                    scope.launch { drawerState.close() }
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "LEARNING TOOLS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CosmicTheme.TextMutedDark,
                                    letterSpacing = 1.3.sp
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )

                            SidebarItem(
                                title = "Flashcards",
                                icon = Icons.Default.Face,
                                isActive = currentScreen == "flash",
                                onClick = {
                                    viewModel.currentScreen.value = "flash"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Take Quiz",
                                icon = Icons.Default.CheckCircle,
                                isActive = currentScreen == "quiz",
                                onClick = {
                                    viewModel.currentScreen.value = "quiz"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Translate",
                                icon = Icons.Default.Build,
                                isActive = currentScreen == "trans",
                                onClick = {
                                    viewModel.currentScreen.value = "trans"
                                    scope.launch { drawerState.close() }
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "SCHEDULE & SHARE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CosmicTheme.TextMutedDark,
                                    letterSpacing = 1.3.sp
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )

                            SidebarItem(
                                title = "Study Planner",
                                icon = Icons.Default.DateRange,
                                isActive = currentScreen == "plan",
                                onClick = {
                                    viewModel.currentScreen.value = "plan"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Safe Vault (तिजोरी)",
                                icon = Icons.Default.Lock,
                                isActive = currentScreen == "vault",
                                onClick = {
                                    viewModel.currentScreen.value = "vault"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Share & Export",
                                icon = Icons.AutoMirrored.Filled.Send,
                                isActive = currentScreen == "share",
                                onClick = {
                                    viewModel.currentScreen.value = "share"
                                    scope.launch { drawerState.close() }
                                }
                            )
                            SidebarItem(
                                title = "Customer Care (सहायता)",
                                icon = Icons.Default.Call,
                                isActive = currentScreen == "support",
                                onClick = {
                                    viewModel.currentScreen.value = "support"
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            CosmicAppBar(
                                title = "StudyAI Pro",
                                onMenuClick = {
                                    scope.launch {
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                },
                                trailingContent = {
                                    // Header metrics indicators
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(CosmicTheme.AccentLight)
                                            .border(1.dp, CosmicTheme.Accent, RoundedCornerShape(20.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${savedNotes.size} Notes",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = CosmicTheme.Accent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = CosmicTheme.Surface,
                                tonalElevation = 8.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    .border(1.dp, CosmicTheme.Border, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == "home",
                                    onClick = { viewModel.currentScreen.value = "home" },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("मुख्य", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicTheme.Accent,
                                        selectedTextColor = CosmicTheme.Accent,
                                        unselectedIconColor = CosmicTheme.TextMuted,
                                        unselectedTextColor = CosmicTheme.TextMuted,
                                        indicatorColor = CosmicTheme.AccentLight
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "notes",
                                    onClick = { viewModel.currentScreen.value = "notes" },
                                    icon = { Icon(Icons.Default.Edit, contentDescription = "Notes") },
                                    label = { Text("नोट्स", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicTheme.Accent,
                                        selectedTextColor = CosmicTheme.Accent,
                                        unselectedIconColor = CosmicTheme.TextMuted,
                                        unselectedTextColor = CosmicTheme.TextMuted,
                                        indicatorColor = CosmicTheme.AccentLight
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "saved",
                                    onClick = { viewModel.currentScreen.value = "saved" },
                                    icon = { Icon(Icons.Default.Star, contentDescription = "Saved") },
                                    label = { Text("संग्रह", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicTheme.Accent,
                                        selectedTextColor = CosmicTheme.Accent,
                                        unselectedIconColor = CosmicTheme.TextMuted,
                                        unselectedTextColor = CosmicTheme.TextMuted,
                                        indicatorColor = CosmicTheme.AccentLight
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "plan",
                                    onClick = { viewModel.currentScreen.value = "plan" },
                                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Planner") },
                                    label = { Text("योजना", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicTheme.Accent,
                                        selectedTextColor = CosmicTheme.Accent,
                                        unselectedIconColor = CosmicTheme.TextMuted,
                                        unselectedTextColor = CosmicTheme.TextMuted,
                                        indicatorColor = CosmicTheme.AccentLight
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "vault",
                                    onClick = { viewModel.currentScreen.value = "vault" },
                                    icon = { Icon(Icons.Default.Lock, contentDescription = "Vault") },
                                    label = { Text("तिजोरी", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicTheme.Accent,
                                        selectedTextColor = CosmicTheme.Accent,
                                        unselectedIconColor = CosmicTheme.TextMuted,
                                        unselectedTextColor = CosmicTheme.TextMuted,
                                        indicatorColor = CosmicTheme.AccentLight
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CosmicTheme.BackgroundBrush)
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            // Page/Screen Router Container
                            when (currentScreen) {
                                "home" -> HomeScreen(viewModel = viewModel)
                                "notes" -> NotesMakerScreen(
                                    viewModel = viewModel,
                                    onNavigateSharing = { viewModel.currentScreen.value = "share" }
                                )
                                "saved" -> SavedNotesScreen(viewModel = viewModel)
                                "quiz" -> QuizScreen(viewModel = viewModel)
                                "flash" -> FlashcardsScreen(viewModel = viewModel)
                                "trans" -> TranslateScreen(viewModel = viewModel)
                                "plan" -> PlannerScreen(viewModel = viewModel)
                                "vault" -> MediaVaultScreen(viewModel = viewModel)
                                "share" -> ShareScreen(viewModel = viewModel)
                                "support" -> SupportScreen(viewModel = viewModel)
                            }

                            // Overlay Toast Messages
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                ToastNotification(
                                    message = toastMessage,
                                    onDismiss = { viewModel.clearToast() }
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
