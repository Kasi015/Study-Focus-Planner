package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.StudyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyApp(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val uiEvent = viewModel.uiEvent

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (userStats == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!userStats!!.isLoggedIn) {
        AuthScreen(viewModel = viewModel, modifier = modifier)
        return
    }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Listen to VM feedback events
    LaunchedEffect(key1 = true) {
        uiEvent.collect { message ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                // Desktop / Windows Navigation Rail for wide layouts
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Desktop Hub",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(vertical = 24.dp)
                                .size(32.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxHeight()
                        .testTag("nav_rail")
                ) {
                    val screens = listOf(
                        StudyNavigationItem("timer", "Timer", Icons.Default.Timer, "timer_tab"),
                        StudyNavigationItem("planner", "Planner", Icons.Default.CalendarToday, "planner_tab"),
                        StudyNavigationItem("todos", "Tasks", Icons.Default.CheckCircle, "todos_tab"),
                        StudyNavigationItem("goals", "Goals", Icons.Default.TrendingUp, "goals_tab"),
                        StudyNavigationItem("community", "Hub", Icons.Default.Group, "community_tab"),
                        StudyNavigationItem("achievements", "Badges", Icons.Default.EmojiEvents, "achievements_tab"),
                        StudyNavigationItem("gemini", "AI Coach", Icons.Default.AutoAwesome, "gemini_tab")
                    )

                    screens.forEach { item ->
                        NavigationRailItem(
                            selected = currentScreen == item.id,
                            onClick = { viewModel.navigateTo(item.id) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 11.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag(item.testTag + "_rail")
                        )
                    }
                }
            }

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewModel.navigateTo("profile") }
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (userStats?.username?.take(1) ?: "S").uppercase(),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = userStats?.username ?: "Scholar",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("app_title")
                                        )
                                        Text(
                                            text = userStats?.email?.ifBlank { "gkviswa123@gmail.com" } ?: "gkviswa123@gmail.com",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                userStats?.let { stats ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.secondary,
                                            contentColor = MaterialTheme.colorScheme.onSecondary,
                                            modifier = Modifier.padding(end = 4.dp)
                                        ) {
                                            Text(
                                                text = "Lv. ${stats.level}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        if (stats.currentStreak > 0) {
                                            Text(
                                                text = "🔥 ${stats.currentStreak}d",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.toggleDarkMode() },
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.border(0.dp, Color.Transparent).testTag("top_bar")
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp,
                            modifier = Modifier.testTag("bottom_nav")
                        ) {
                            val screens = listOf(
                                StudyNavigationItem("timer", "Timer", Icons.Default.Timer, "timer_tab"),
                                StudyNavigationItem("planner", "Planner", Icons.Default.CalendarToday, "planner_tab"),
                                StudyNavigationItem("todos", "Tasks", Icons.Default.CheckCircle, "todos_tab"),
                                StudyNavigationItem("goals", "Goals", Icons.Default.TrendingUp, "goals_tab"),
                                StudyNavigationItem("community", "Hub", Icons.Default.Group, "community_tab"),
                                StudyNavigationItem("achievements", "Badges", Icons.Default.EmojiEvents, "achievements_tab"),
                                StudyNavigationItem("gemini", "AI Coach", Icons.Default.AutoAwesome, "gemini_tab")
                            )

                            screens.forEach { item ->
                                NavigationBarItem(
                                    selected = currentScreen == item.id,
                                    onClick = { viewModel.navigateTo(item.id) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // XP Progress bar below TopAppBar
            userStats?.let { stats ->
                val currentXpInLevel = stats.xp % 500
                val progress = currentXpInLevel.toFloat() / 500f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Level Progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "$currentXpInLevel / 500 XP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }

            // Distraction-free View Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // To keep layout neat on tablets/foldables, restrict max width
                Box(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            "timer" -> TimerScreen(viewModel)
                            "planner" -> PlannerScreen(viewModel)
                            "todos" -> TodoScreen(viewModel)
                            "goals" -> GoalsScreen(viewModel)
                            "community" -> CommunityScreen(viewModel)
                            "achievements" -> AchievementsScreen(viewModel)
                            "profile" -> ProfileScreen(viewModel)
                            "gemini" -> GeminiScreen(viewModel)
                            else -> TimerScreen(viewModel)
                        }
                    }
                }
            }
        }
    }
}
}
}

data class StudyNavigationItem(
    val id: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)

// --- TIMER SCREEN ---
@Composable
fun TimerScreen(viewModel: StudyViewModel) {
    val timeLeft by viewModel.timerTimeLeft.collectAsStateWithLifecycle()
    val totalDuration by viewModel.timerDurationSeconds.collectAsStateWithLifecycle()
    val isRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val mode by viewModel.timerMode.collectAsStateWithLifecycle()

    val focusDuration by viewModel.focusTimerDurationSeconds.collectAsStateWithLifecycle()
    val focusTimeLeft by viewModel.focusTimerTimeLeft.collectAsStateWithLifecycle()
    val isFocusRunning by viewModel.isFocusTimerRunning.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("timer") } // "timer" or "custom_timer"

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Minimal Sub-Tabs
        TabRow(
            selectedTabIndex = if (activeSubTab == "timer") 0 else 1,
            containerColor = Color.Transparent,
            divider = {},
            modifier = Modifier.width(280.dp)
        ) {
            Tab(
                selected = activeSubTab == "timer",
                onClick = { activeSubTab = "timer" },
                text = { Text("Pomodoro Timer", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("subtab_timer")
            )
            Tab(
                selected = activeSubTab == "custom_timer",
                onClick = { activeSubTab = "custom_timer" },
                text = { Text("Focus Timer", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("subtab_custom_timer")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeSubTab == "timer") {
            // POMODORO TIMER LAYOUT
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (mode == "Study") "DEEP FOCUS TIME" else "WELL-DESERVED BREAK",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mode == "Study") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    )

                    // Large Clock
                    val mins = timeLeft / 60
                    val secs = timeLeft % 60
                    val timeString = String.format("%02d:%02d", mins, secs)

                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Light,
                            fontSize = 68.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("timer_countdown")
                    )

                    // Minimal Circular Progress fraction representation
                    val progressFraction = if (totalDuration > 0) timeLeft.toFloat() / totalDuration.toFloat() else 0f
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (mode == "Study") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pill-shaped control triggers
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.stopTimer() },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_timer_button"),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset Timer")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }

                        Button(
                            onClick = {
                                if (isRunning) viewModel.pauseTimer() else viewModel.startTimer()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .width(130.dp)
                                .testTag("play_pause_timer_button"),
                            shape = CircleShape
                        ) {
                            Icon(
                                if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isRunning) "Pause" else "Play"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isRunning) "Pause" else "Start")
                        }
                    }
                }
            }

            // Quick configs
            Text(
                text = "Preset Sessions",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = listOf(
                    PresetOption(25, "Pomodoro"),
                    PresetOption(45, "Deep Focus"),
                    PresetOption(60, "Marathon"),
                    PresetOption(5, "Short Break")
                )

                presets.forEach { preset ->
                    OutlinedCard(
                        onClick = { viewModel.setTimerDuration(preset.minutes) },
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .testTag("preset_${preset.minutes}"),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = if (totalDuration == preset.minutes * 60L) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${preset.minutes}m",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

        } else {
            // CUSTOM FOCUS TIMER COUNTDOWN LAYOUT
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "CUSTOM FOCUS TIMER",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )

                    val mins = focusTimeLeft / 60
                    val secs = focusTimeLeft % 60
                    val focusString = String.format("%02d:%02d", mins, secs)

                    Text(
                        text = focusString,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Light,
                            fontSize = 72.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("focus_timer_countdown")
                    )

                    // Linear progress indicator
                    val progressFraction = if (focusDuration > 0) focusTimeLeft.toFloat() / focusDuration.toFloat() else 0f
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )

                    Text(
                        text = "Counts down from target focus. Awarded 5 XP per minute on completion.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // Custom duration setter controls (+/- buttons)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                val currentMin = (focusDuration / 60).toInt()
                                if (currentMin > 5) {
                                    viewModel.setFocusTimerDuration(Math.max(1, currentMin - 5))
                                }
                            },
                            modifier = Modifier.testTag("minus_5m_button"),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("-5m")
                        }
                        OutlinedButton(
                            onClick = {
                                val currentMin = (focusDuration / 60).toInt()
                                if (currentMin > 1) {
                                    viewModel.setFocusTimerDuration(Math.max(1, currentMin - 1))
                                }
                            },
                            modifier = Modifier.testTag("minus_1m_button"),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("-1m")
                        }
                        Text(
                            text = "${focusDuration / 60}m",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        OutlinedButton(
                            onClick = {
                                val currentMin = (focusDuration / 60).toInt()
                                viewModel.setFocusTimerDuration(Math.min(120, currentMin + 1))
                            },
                            modifier = Modifier.testTag("plus_1m_button"),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("+1m")
                        }
                        OutlinedButton(
                            onClick = {
                                val currentMin = (focusDuration / 60).toInt()
                                viewModel.setFocusTimerDuration(Math.min(120, currentMin + 5))
                            },
                            modifier = Modifier.testTag("plus_5m_button"),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("+5m")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.stopFocusTimer() },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_focus_timer_button"),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset Focus Timer")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }

                        Button(
                            onClick = {
                                if (isFocusRunning) viewModel.pauseFocusTimer() else viewModel.startFocusTimer()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFocusRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .width(130.dp)
                                .testTag("play_pause_focus_timer_button"),
                            shape = CircleShape
                        ) {
                            Icon(
                                if (isFocusRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isFocusRunning) "Pause" else "Play"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFocusRunning) "Pause" else "Start")
                        }
                    }
                }
            }

            // Quick preset sessions
            Text(
                text = "Preset Focus Intervals",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val focusPresets = listOf(
                    PresetOption(10, "Quick sprint"),
                    PresetOption(15, "Power Focus"),
                    PresetOption(30, "Intense Study"),
                    PresetOption(60, "Heavy Lift")
                )

                focusPresets.forEach { preset ->
                    OutlinedCard(
                        onClick = { viewModel.setFocusTimerDuration(preset.minutes) },
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .testTag("focus_preset_${preset.minutes}"),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = if (focusDuration == preset.minutes * 60L) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${preset.minutes}m",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class PresetOption(val minutes: Int, val label: String)

// --- PLANNER SCREEN ---
@Composable
fun PlannerScreen(viewModel: StudyViewModel) {
    val blocks by viewModel.plannerBlocks.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var startInput by remember { mutableStateOf("") }
    var endInput by remember { mutableStateOf("") }
    var selectedDayIndex by remember { mutableStateOf(1) } // Default Mon

    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Study Planner",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .height(40.dp)
                    .testTag("add_planner_block_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add block")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Schedule")
            }
        }

        if (blocks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = "Empty Schedule",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No study sessions planned yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(blocks) { block ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (block.isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_block_${block.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = block.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (block.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) {
                                        Text(
                                            text = days[block.dayOfWeek],
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Text(
                                        text = "${block.startTime} - ${block.endTime}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = block.isCompleted,
                                    onCheckedChange = { viewModel.togglePlannerBlockCompleted(block) },
                                    modifier = Modifier.testTag("planner_check_${block.id}")
                                )
                                IconButton(
                                    onClick = { viewModel.deletePlannerBlock(block) },
                                    modifier = Modifier.testTag("planner_delete_${block.id}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Schedule Focus Block") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Topic/Subject (e.g. Kotlin, Physics)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("planner_input_title")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = startInput,
                                onValueChange = { startInput = it },
                                label = { Text("Start (e.g., 09:30)") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("planner_input_start")
                            )
                            OutlinedTextField(
                                value = endInput,
                                onValueChange = { endInput = it },
                                label = { Text("End (e.g., 11:00)") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("planner_input_end")
                            )
                        }

                        Text("Day of week", style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            days.forEachIndexed { index, day ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedDayIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                        )
                                        .clickable { selectedDayIndex = index }
                                        .testTag("day_chip_$day"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day[0].toString(),
                                        color = if (selectedDayIndex == index) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (titleInput.isNotBlank() && startInput.isNotBlank() && endInput.isNotBlank()) {
                                viewModel.addPlannerBlock(titleInput, startInput, endInput, selectedDayIndex)
                                titleInput = ""
                                startInput = ""
                                endInput = ""
                                showAddDialog = false
                            }
                        },
                        modifier = Modifier.testTag("planner_dialog_confirm")
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// --- TODO SCREEN ---
@Composable
fun TodoScreen(viewModel: StudyViewModel) {
    val items by viewModel.todoItems.collectAsStateWithLifecycle()

    var todoTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(1) } // 0=Low, 1=Medium, 2=High

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "To-Do List",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        // Add task card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = todoTitle,
                    onValueChange = { todoTitle = it },
                    placeholder = { Text("What needs study focus?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("todo_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Priority Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Priority:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        listOf("Low", "Mid", "High").forEachIndexed { index, label ->
                            val chipColor = when (index) {
                                0 -> MaterialTheme.colorScheme.primary
                                1 -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.error
                            }
                            val isSelected = selectedPriority == index
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) chipColor else chipColor.copy(alpha = 0.15f)
                                    )
                                    .clickable { selectedPriority = index }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("priority_chip_$index"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else chipColor
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (todoTitle.isNotBlank()) {
                                viewModel.addTodoItem(todoTitle, selectedPriority)
                                todoTitle = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("todo_add_submit")
                    ) {
                        Text("Add")
                    }
                }
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Empty tasks",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "All clear! Add a task to start focused work.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items) { item ->
                    val priorityColor = when (item.priority) {
                        0 -> MaterialTheme.colorScheme.primary
                        1 -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.error
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("todo_item_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Priority visual tag
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(priorityColor)
                                        .padding(end = 8.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = if (item.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = item.isCompleted,
                                    onCheckedChange = { viewModel.toggleTodoCompleted(item) },
                                    modifier = Modifier.testTag("todo_check_${item.id}")
                                )
                                IconButton(
                                    onClick = { viewModel.deleteTodoItem(item) },
                                    modifier = Modifier.testTag("todo_delete_${item.id}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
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

// --- GOALS SCREEN ---
@Composable
fun GoalsScreen(viewModel: StudyViewModel) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var goalTitle by remember { mutableStateOf("") }
    var goalHoursInput by remember { mutableStateOf("") }
    var goalNotes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Long-Term Goals",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .height(40.dp)
                    .testTag("add_goal_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Goal")
            }
        }

        if (goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = "Empty Goals",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Set structural long-term learning goals.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(goals) { goal ->
                    val progress = if (goal.targetHours > 0) goal.completedHours / goal.targetHours else 0f
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goal_card_${goal.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    if (goal.notes.isNotBlank()) {
                                        Text(
                                            text = goal.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteGoal(goal) },
                                    modifier = Modifier.testTag("goal_delete_${goal.id}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            // Progress row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Progress: ${String.format("%.1f", goal.completedHours)} / ${goal.targetHours} hours",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            )

                            // Quick progress incrementors
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.incrementGoalProgress(goal, 0.5f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("goal_add_30m_${goal.id}"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("+30 Min", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.incrementGoalProgress(goal, 1.0f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("goal_add_1h_${goal.id}"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("+1 Hour", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { viewModel.incrementGoalProgress(goal, 2.5f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("goal_add_2h_${goal.id}"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("+2.5 Hr", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Define Academic Goal") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = goalTitle,
                            onValueChange = { goalTitle = it },
                            label = { Text("Goal Title (e.g., Ace Math Final)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_input_title")
                        )
                        OutlinedTextField(
                            value = goalHoursInput,
                            onValueChange = { goalHoursInput = it },
                            label = { Text("Target Study Hours") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_input_hours")
                        )
                        OutlinedTextField(
                            value = goalNotes,
                            onValueChange = { goalNotes = it },
                            label = { Text("Extra Notes") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_input_notes")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val hrs = goalHoursInput.toIntOrNull() ?: 0
                            if (goalTitle.isNotBlank() && hrs > 0) {
                                viewModel.addGoal(goalTitle, hrs, goalNotes)
                                goalTitle = ""
                                goalHoursInput = ""
                                goalNotes = ""
                                showAddDialog = false
                            }
                        },
                        modifier = Modifier.testTag("goal_dialog_confirm")
                    ) {
                        Text("Set Goal")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// --- COMMUNITY SCREEN (STUDY ROOM / PEER HUB) ---
@Composable
fun CommunityScreen(viewModel: StudyViewModel) {
    val materials by viewModel.communityMaterials.collectAsStateWithLifecycle()
    val rooms by viewModel.studyRooms.collectAsStateWithLifecycle()
    val activeRoomId by viewModel.activeRoomId.collectAsStateWithLifecycle()
    val roomChats by viewModel.roomChats.collectAsStateWithLifecycle()
    val isJoinedCall by viewModel.isJoinedCall.collectAsStateWithLifecycle()
    val isMyScreenShared by viewModel.isMyScreenShared.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("notes") } // "notes", "rooms", or "friends"

    var showShareDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var subjectInput by remember { mutableStateOf("") }
    var contentInput by remember { mutableStateOf("") }

    var showCreateRoomDialog by remember { mutableStateOf(false) }
    var roomNameInput by remember { mutableStateOf("") }
    var roomDescInput by remember { mutableStateOf("") }
    var roomSubjectInput by remember { mutableStateOf("") }

    var chatMessageInput by remember { mutableStateOf("") }
    
    // File upload simulation states
    var isUploadingFile by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0f) }
    var uploadingFileName by remember { mutableStateOf("") }

    // Friends list and dialog states
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var friendNameInput by remember { mutableStateOf("") }
    var friendDailyStreakInput by remember { mutableStateOf("") }
    var friendWeeklyStreakInput by remember { mutableStateOf("") }
    var friendMonthlyStreakInput by remember { mutableStateOf("") }
    var friendYearlyStreakInput by remember { mutableStateOf("") }
    var friendFocusInput by remember { mutableStateOf("") }

    var friendsList by remember { mutableStateOf(listOf(
        MockFriend("Alice Vance", 5, 3, 1, 1, 24.5f, true),
        MockFriend("David Miller", 12, 6, 2, 1, 45.2f, false),
        MockFriend("Emily Sophia", 3, 2, 1, 1, 12.8f, true),
        MockFriend("Rohan Sharma", 21, 9, 3, 1, 78.4f, false)
    )) }

    val coroutineScope = rememberCoroutineScope()

    if (activeRoomId != null) {
        // --- INSIDE STUDY ROOM SCREEN ---
        val room = rooms.find { it.id == activeRoomId } ?: rooms.first()
        val messages = roomChats[room.id] ?: emptyList()

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Room Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.enterRoom(null) },
                    modifier = Modifier.testTag("leave_room_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Leave Room")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${room.subject} • ${room.participantCount} peers active",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                // Call status toggle button
                Button(
                    onClick = { viewModel.toggleJoinCall() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isJoinedCall) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.height(36.dp).testTag("join_call_toggle_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = if (isJoinedCall) Icons.Default.Close else Icons.Default.Phone,
                        contentDescription = if (isJoinedCall) "Leave Call" else "Join Call",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isJoinedCall) "Leave" else "Join Call", fontSize = 11.sp)
                }
            }

            // Group Call Section (Video/Audio grid with Screenshare)
            if (isJoinedCall) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("active_call_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎙️ ACTIVE GROUP CALL",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            // Screenshare control button
                            OutlinedButton(
                                onClick = { viewModel.toggleScreenshare() },
                                modifier = Modifier.height(32.dp).testTag("screenshare_toggle_button"),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tv,
                                    contentDescription = "Screenshare",
                                    modifier = Modifier.size(14.dp)
                               )
                               Spacer(modifier = Modifier.width(4.dp))
                               Text(if (isMyScreenShared) "Stop Share" else "Share Screen", fontSize = 10.sp)
                            }
                        }

                        // Simulated Participant Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Participant 1: You
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMyScreenShared) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.weight(1f).height(68.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("You", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = if (isMyScreenShared) "🖥️ Sharing Screen" else "🔊 Speaking",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            // Participant 2: Jane
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.weight(1f).height(68.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Jane", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text("🤫 Muted", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }

                            // Participant 3: John
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.weight(1f).height(68.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("John", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text("🔊 Speaking", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }

                        // Real-time screenshare visual display feed
                        if (room.isScreenSharing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.Tv,
                                        contentDescription = "Screen Stream",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "LIVE SCREENSHARE • ${room.screenShareAuthor ?: "Peer"}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Sharing Chemistry Study Notes & Mindmap.pdf",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // File Upload Progress HUD
            if (isUploadingFile) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth().testTag("upload_progress_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Uploading '$uploadingFileName'...",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${(uploadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Room Chat Message Box List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("room_chat_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    if (msg.isSystem) {
                        Text(
                            text = "[System] ${msg.content}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        val isMe = msg.author.startsWith("You")
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                        ) {
                            Text(
                                text = "${msg.author} • ${msg.timestamp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isMe) 12.dp else 0.dp,
                                    bottomEnd = if (isMe) 0.dp else 12.dp
                                ),
                                modifier = Modifier.widthIn(max = 240.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    if (msg.content.isNotBlank()) {
                                        Text(
                                            text = msg.content,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    
                                    // Attached File Card
                                    if (msg.fileAttachmentName != null) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isMe) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                            ),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.CloudUpload,
                                                    contentDescription = "File Attached",
                                                    tint = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = msg.fileAttachmentName,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = if (isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = msg.fileAttachmentSize ?: "Unknown size",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isMe) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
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

            // Quick Emojis reaction bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val reactionEmojis = listOf("🔥", "📚", "💡", "👏", "✅")
                reactionEmojis.forEach { emoji ->
                    TextButton(
                        onClick = { viewModel.sendChatMessage(room.id, emoji) },
                        modifier = Modifier.weight(1f).testTag("emoji_react_$emoji")
                    ) {
                        Text(emoji, fontSize = 18.sp)
                    }
                }
            }

            // Message Input bar with File Attachment trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Simulated File Attachment button
                IconButton(
                    onClick = {
                        if (!isUploadingFile) {
                            val mockFiles = listOf("biochemistry_formulas.xlsx", "study_guide_physics.pdf", "midterm_questions.docx", "programming_cheatsheet.py")
                            uploadingFileName = mockFiles.random()
                            isUploadingFile = true
                            uploadProgress = 0f
                            coroutineScope.launch {
                                for (i in 1..10) {
                                    delay(150)
                                    uploadProgress = i.toFloat() / 10f
                                }
                                isUploadingFile = false
                                viewModel.sendChatMessage(
                                    roomId = room.id,
                                    content = "Attached learning resources:",
                                    fileAttachmentName = uploadingFileName,
                                    fileAttachmentSize = "${String.format("%.1f", (1..5).random() + (0..9).random() / 10f)} MB"
                                )
                            }
                        }
                    },
                    modifier = Modifier.testTag("attach_file_button")
                ) {
                    Icon(
                        Icons.Default.CloudUpload,
                        contentDescription = "Attach File",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = chatMessageInput,
                    onValueChange = { chatMessageInput = it },
                    placeholder = { Text("Ask, chat, or share notes...", fontSize = 13.sp) },
                    modifier = Modifier.weight(1f).testTag("chat_input_field"),
                    maxLines = 2,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    shape = RoundedCornerShape(20.dp)
                )

                IconButton(
                    onClick = {
                        if (chatMessageInput.isNotBlank()) {
                            viewModel.sendChatMessage(room.id, chatMessageInput)
                            chatMessageInput = ""
                        }
                    },
                    modifier = Modifier.testTag("send_chat_button")
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    } else {
        // --- COMMUNITY MAIN SCREEN LIST VIEW ---
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scholar Hub",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                if (activeSubTab == "notes") {
                    Button(
                        onClick = { showShareDialog = true },
                        modifier = Modifier.height(40.dp).testTag("share_material_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share Notes")
                    }
                } else if (activeSubTab == "rooms") {
                    Button(
                        onClick = { showCreateRoomDialog = true },
                        modifier = Modifier.height(40.dp).testTag("create_room_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create Room")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create Room")
                    }
                } else {
                    Button(
                        onClick = { showAddFriendDialog = true },
                        modifier = Modifier.height(40.dp).testTag("add_friend_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Friend")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Friend")
                    }
                }
            }

            // Minimalist TabRow for Scholar Hub subtabs
            TabRow(
                selectedTabIndex = when (activeSubTab) {
                    "notes" -> 0
                    "rooms" -> 1
                    else -> 2
                },
                containerColor = Color.Transparent,
                divider = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = activeSubTab == "notes",
                    onClick = { activeSubTab = "notes" },
                    text = { Text("Shared Notes", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    modifier = Modifier.testTag("subtab_shared_notes")
                )
                Tab(
                    selected = activeSubTab == "rooms",
                    onClick = { activeSubTab = "rooms" },
                    text = { Text("Study Rooms", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    modifier = Modifier.testTag("subtab_study_rooms")
                )
                Tab(
                    selected = activeSubTab == "friends",
                    onClick = { activeSubTab = "friends" },
                    text = { Text("Friends", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    modifier = Modifier.testTag("subtab_friends")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (activeSubTab == "notes") {
                // --- SHARED NOTES LIST ---
                Text(
                    text = "Peer study guides, cheatsheets, and academic insights shared by the community.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(materials) { material ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("material_card_${material.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = material.author.firstOrNull()?.toString() ?: "S",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = material.author,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = "Shared just now",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                            )
                                        }
                                    }

                                    Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                        Text(
                                            text = material.subject,
                                            color = MaterialTheme.colorScheme.onSecondary,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = material.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )

                                Text(
                                    text = material.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clickable { viewModel.toggleLikeMaterial(material) }
                                                .testTag("like_material_${material.id}"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.ThumbUp,
                                                contentDescription = "Like",
                                                tint = if (material.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${material.likesCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (material.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.downloadMaterial(material) },
                                        modifier = Modifier
                                            .height(32.dp)
                                            .testTag("download_material_${material.id}"),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(
                                            if (material.isDownloaded) Icons.Default.Check else Icons.Default.Download,
                                            contentDescription = "Download",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (material.isDownloaded) "Saved" else "Save Notes", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeSubTab == "rooms") {
                Text(
                    text = "Join study rooms to chat, react, upload files, video/audio group call, and screenshare with peers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                if (rooms.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No active study rooms. Click 'Create Room' to host one!", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rooms) { room ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth().testTag("study_room_card_${room.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = room.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                            Text(
                                                text = room.subject,
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = room.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "👥 ${room.participantCount} peers active" + if (room.isCallActive) " • 📞 Call Active" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                        
                                        Button(
                                            onClick = { viewModel.enterRoom(room.id) },
                                            modifier = Modifier.height(32.dp).testTag("enter_room_button_${room.id}"),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp)
                                        ) {
                                            Text("Enter Room", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // --- FRIENDS TAB CONTENT ---
                Text(
                    text = "Compete, collaborate, and track study milestones with your academic peers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. Render User (gkviswa123) first at the top of the leaderboard
                    item {
                        userStats?.let { stats ->
                            val userHours = stats.totalStudySeconds / 3600f
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth().testTag("user_leaderboard_card")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = (stats.username.firstOrNull() ?: 'S').uppercaseChar().toString(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "${stats.username} (You)",
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                                Text(
                                                    text = stats.email,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                )
                                            }
                                        }
                                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                            Text(
                                                text = "RANK #1",
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Display 4 Streaks and Total focus
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("🔥 ${stats.currentStreak}d", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Daily", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("📅 ${stats.weeklyStreak}w", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Weekly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("🗓️ ${stats.monthlyStreak}m", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Monthly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("⭐ ${stats.yearlyStreak}y", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Yearly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                            Text("⏱️ ${String.format("%.1f", userHours)}h", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Focus", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Render Peers
                    items(friendsList) { friend ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth().testTag("friend_card_${friend.name}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = friend.name.firstOrNull()?.toString() ?: "F",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = friend.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(if (friend.isOnline) Color(0xFF10B981) else Color.Gray)
                                                )
                                                Text(
                                                    text = if (friend.isOnline) "Active" else "Offline",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                Spacer(modifier = Modifier.height(8.dp))

                                // Display 4 streaks and total focus
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Text("🔥 ${friend.dailyStreak}d", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("Daily", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Text("📅 ${friend.weeklyStreak}w", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("Weekly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Text("🗓️ ${friend.monthlyStreak}m", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("Monthly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Text("⭐ ${friend.yearlyStreak}y", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("Yearly", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Text("⏱️ ${String.format("%.1f", friend.focusHours)}h", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("Focus", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- DIALOGS ---
        if (showShareDialog) {
            AlertDialog(
                onDismissRequest = { showShareDialog = false },
                title = { Text("Share Academic Notes") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Resource Title (e.g., Feynman Tip)") },
                            modifier = Modifier.fillMaxWidth().testTag("share_input_title")
                        )
                        OutlinedTextField(
                            value = subjectInput,
                            onValueChange = { subjectInput = it },
                            label = { Text("Subject (e.g. Physics, Study Tip)") },
                            modifier = Modifier.fillMaxWidth().testTag("share_input_subject")
                        )
                        OutlinedTextField(
                            value = contentInput,
                            onValueChange = { contentInput = it },
                            label = { Text("Content Notes") },
                            modifier = Modifier.fillMaxWidth().testTag("share_input_content"),
                            minLines = 3
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (titleInput.isNotBlank() && subjectInput.isNotBlank() && contentInput.isNotBlank()) {
                                viewModel.uploadCommunityMaterial(titleInput, subjectInput, contentInput)
                                titleInput = ""
                                subjectInput = ""
                                contentInput = ""
                                showShareDialog = false
                            }
                        },
                        modifier = Modifier.testTag("share_dialog_confirm")
                    ) {
                        Text("Share")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showShareDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showCreateRoomDialog) {
            AlertDialog(
                onDismissRequest = { showCreateRoomDialog = false },
                title = { Text("Create Live Study Room") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = roomNameInput,
                            onValueChange = { roomNameInput = it },
                            label = { Text("Room Name") },
                            modifier = Modifier.fillMaxWidth().testTag("room_name_input")
                        )
                        OutlinedTextField(
                            value = roomDescInput,
                            onValueChange = { roomDescInput = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth().testTag("room_desc_input")
                        )
                        OutlinedTextField(
                            value = roomSubjectInput,
                            onValueChange = { roomSubjectInput = it },
                            label = { Text("Subject (e.g., Chemistry, Coding)") },
                            modifier = Modifier.fillMaxWidth().testTag("room_subject_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (roomNameInput.isNotBlank() && roomSubjectInput.isNotBlank()) {
                                viewModel.createStudyRoom(roomNameInput, roomDescInput, roomSubjectInput)
                                roomNameInput = ""
                                roomDescInput = ""
                                roomSubjectInput = ""
                                showCreateRoomDialog = false
                            }
                        },
                        modifier = Modifier.testTag("room_dialog_confirm")
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateRoomDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showAddFriendDialog) {
            AlertDialog(
                onDismissRequest = { showAddFriendDialog = false },
                title = { Text("Add Study Friend") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = friendNameInput,
                            onValueChange = { friendNameInput = it },
                            label = { Text("Friend's Name") },
                            modifier = Modifier.fillMaxWidth().testTag("friend_name_input")
                        )
                        OutlinedTextField(
                            value = friendDailyStreakInput,
                            onValueChange = { friendDailyStreakInput = it },
                            label = { Text("Daily Streak (days)") },
                            modifier = Modifier.fillMaxWidth().testTag("friend_daily_input")
                        )
                        OutlinedTextField(
                            value = friendWeeklyStreakInput,
                            onValueChange = { friendWeeklyStreakInput = it },
                            label = { Text("Weekly Streak (weeks)") },
                            modifier = Modifier.fillMaxWidth().testTag("friend_weekly_input")
                        )
                        OutlinedTextField(
                            value = friendMonthlyStreakInput,
                            onValueChange = { friendMonthlyStreakInput = it },
                            label = { Text("Monthly Streak (months)") },
                            modifier = Modifier.fillMaxWidth().testTag("friend_monthly_input")
                        )
                        OutlinedTextField(
                            value = friendYearlyStreakInput,
                            onValueChange = { friendYearlyStreakInput = it },
                            label = { Text("Yearly Streak (years)") },
                            modifier = Modifier.fillMaxWidth().testTag("friend_yearly_input")
                        )
                        OutlinedTextField(
                            value = friendFocusInput,
                            onValueChange = { friendFocusInput = it },
                            label = { Text("Total Focus Invested (hours)") },
                            modifier = Modifier.fillMaxWidth().testTag("friend_focus_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (friendNameInput.isNotBlank()) {
                                val daily = friendDailyStreakInput.toIntOrNull() ?: 0
                                val weekly = friendWeeklyStreakInput.toIntOrNull() ?: 0
                                val monthly = friendMonthlyStreakInput.toIntOrNull() ?: 0
                                val yearly = friendYearlyStreakInput.toIntOrNull() ?: 0
                                val focus = friendFocusInput.toFloatOrNull() ?: 0f

                                val newFriend = MockFriend(
                                    name = friendNameInput,
                                    dailyStreak = daily,
                                    weeklyStreak = weekly,
                                    monthlyStreak = monthly,
                                    yearlyStreak = yearly,
                                    focusHours = focus,
                                    isOnline = true
                                )
                                friendsList = friendsList + newFriend

                                friendNameInput = ""
                                friendDailyStreakInput = ""
                                friendWeeklyStreakInput = ""
                                friendMonthlyStreakInput = ""
                                friendYearlyStreakInput = ""
                                friendFocusInput = ""
                                showAddFriendDialog = false
                            }
                        },
                        modifier = Modifier.testTag("friend_dialog_confirm")
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddFriendDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// --- ACHIEVEMENTS SCREEN ---
@Composable
fun AchievementsScreen(viewModel: StudyViewModel) {
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Study Badges & Achievements",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Gamified challenges to unlock by keeping consistent academic focus streaks.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(achievements) { ach ->
                val progressFraction = if (ach.maxProgress > 0) ach.progress.toFloat() / ach.maxProgress.toFloat() else 0f
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (ach.isUnlocked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("achievement_card_${ach.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (ach.isUnlocked) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (ach.iconName) {
                                    "CheckCircle" -> Icons.Default.CheckCircle
                                    "Timer" -> Icons.Default.Timer
                                    "School" -> Icons.Default.School
                                    "CalendarToday" -> Icons.Default.CalendarToday
                                    "TrendingUp" -> Icons.Default.TrendingUp
                                    "Group" -> Icons.Default.Group
                                    else -> Icons.Default.Star
                                },
                                contentDescription = ach.title,
                                tint = if (ach.isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ach.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (ach.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Badge(
                                    containerColor = if (ach.isUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                ) {
                                    Text(
                                        text = "+${ach.xpReward} XP",
                                        color = if (ach.isUnlocked) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )

                            if (!ach.isUnlocked && ach.maxProgress > 1) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class MockFriend(
    val name: String,
    val dailyStreak: Int,
    val weeklyStreak: Int,
    val monthlyStreak: Int,
    val yearlyStreak: Int,
    val focusHours: Float,
    val isOnline: Boolean
)
