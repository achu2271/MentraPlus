package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CommunityComment
import com.example.data.CommunityPost
import com.example.data.JournalEntry
import com.example.data.CoachMessage
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentraCareApp(viewModel: MentraViewModel) {
    val selectedTab = viewModel.selectedTab
    val isCrisisDetected = viewModel.isCrisisDetected
    val activeModerationPending = viewModel.activeModerationPending

    // Crisis Helpline Dialog
    if (isCrisisDetected) {
        CrisisHelplineDialog(
            details = viewModel.crisisMessageDetails,
            onDismiss = { viewModel.isCrisisDetected = false }
        )
    }

    // AI Educational Moderation Dialog
    if (activeModerationPending != null) {
        EducationalModerationDialog(
            pending = activeModerationPending,
            onAccept = { viewModel.approveSuggestedRewriteAndPublish() },
            onDiscard = { viewModel.ignoreRewriteAndDiscard() }
        )
    }

    Scaffold(
        topBar = {
            if (selectedTab != "Journal") {
                TopAppBar(
                    title = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(end = 12.dp, top = 8.dp)
                                .border(1.dp, Color(0x1F8B5CF6), RoundedCornerShape(16.dp))
                                .background(Color(0x99050816), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.SelfImprovement,
                                    contentDescription = "MentraCare Emblem",
                                    tint = Color(0xFF06B6D4), // Neon Cyan emblem
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Mentra+",
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    letterSpacing = 1.2.sp
                                )
                            }
                            
                            // Glowing online badge
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0x2600FAFF),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x7F00FAFF))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(Color(0xFF00FAFF), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "CLOUD SYNC",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00FAFF)
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        navigationIconContentColor = Color(0xFF8B5CF6),
                        titleContentColor = Color.White,
                        actionIconContentColor = Color(0xFF8B5CF6)
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0x99050816), // 60% opacity glass look
                tonalElevation = 0.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .border(width = 1.dp, color = Color(0x2A8B5CF6), shape = RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
            ) {
                NavigationBarItem(
                    selected = selectedTab == "Dashboard",
                    onClick = { viewModel.selectedTab = "Dashboard" },
                    icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Daily Brief Tab", modifier = Modifier.size(20.dp)) },
                    label = { Text("Daily Brief", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF06B6D4),
                        selectedTextColor = Color(0xFF06B6D4),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8),
                        indicatorColor = Color(0x338B5CF6)
                    ),
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = selectedTab == "Journal",
                    onClick = { viewModel.selectedTab = "Journal" },
                    icon = { Icon(Icons.Filled.Book, contentDescription = "Reflection Tab", modifier = Modifier.size(20.dp)) },
                    label = { Text("Reflection", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF06B6D4),
                        selectedTextColor = Color(0xFF06B6D4),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8),
                        indicatorColor = Color(0x338B5CF6)
                    ),
                    modifier = Modifier.testTag("nav_journal")
                )
                NavigationBarItem(
                    selected = selectedTab == "Journey",
                    onClick = { viewModel.selectedTab = "Journey" },
                    icon = { Icon(Icons.Filled.Map, contentDescription = "Journey Tab", modifier = Modifier.size(20.dp)) },
                    label = { Text("Journey", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF06B6D4),
                        selectedTextColor = Color(0xFF06B6D4),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8),
                        indicatorColor = Color(0x338B5CF6)
                    ),
                    modifier = Modifier.testTag("nav_journey")
                )
                NavigationBarItem(
                    selected = selectedTab == "AI Coach",
                    onClick = { viewModel.selectedTab = "AI Coach" },
                    icon = { Icon(Icons.Filled.SelfImprovement, contentDescription = "AI Coach Tab", modifier = Modifier.size(20.dp)) },
                    label = { Text("AI Coach", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF06B6D4),
                        selectedTextColor = Color(0xFF06B6D4),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8),
                        indicatorColor = Color(0x338B5CF6)
                    ),
                    modifier = Modifier.testTag("nav_coach")
                )
                NavigationBarItem(
                    selected = selectedTab == "Circles",
                    onClick = { viewModel.selectedTab = "Circles" },
                    icon = { Icon(Icons.Filled.People, contentDescription = "Circles Community Tab", modifier = Modifier.size(20.dp)) },
                    label = { Text("Circles", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF06B6D4),
                        selectedTextColor = Color(0xFF06B6D4),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8),
                        indicatorColor = Color(0x338B5CF6)
                    ),
                    modifier = Modifier.testTag("nav_circles")
                )
                NavigationBarItem(
                    selected = selectedTab == "Wellness",
                    onClick = { viewModel.selectedTab = "Wellness" },
                    icon = { Icon(Icons.Filled.Insights, contentDescription = "Wellness Tab", modifier = Modifier.size(20.dp)) },
                    label = { Text("Wellness", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF06B6D4),
                        selectedTextColor = Color(0xFF06B6D4),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8),
                        indicatorColor = Color(0x338B5CF6)
                    ),
                    modifier = Modifier.testTag("nav_wellness")
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    )
                )
        ) {
            when (selectedTab) {
                "Dashboard" -> DashboardScreen(viewModel)
                "Journal" -> JournalScreen(viewModel)
                "Journey" -> JourneyScreen(viewModel)
                "AI Coach" -> CoachScreen(viewModel)
                "Circles" -> CirclesScreen(viewModel)
                "Wellness" -> ProfileScreen(viewModel)
            }
        }
    }
}

@Composable
fun Modifier.bouncyClickable(
    haptic: HapticFeedback,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_scale"
    )
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            try {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            } catch (e: Exception) {}
        }
    }

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

// --- 1. DASHBOARD SCREEN CORNER ---

@Composable
fun DashboardScreen(viewModel: MentraViewModel) {
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val latestProfile by viewModel.latestProfile.collectAsStateWithLifecycle()

    val profile = latestProfile
    val currentEmotion = if (journals.isNotEmpty()) journals.first().analyzedEmotion else "Reflecting"

    // Calculate current week's (Mon-Sun) logging status in real-time
    val weekLogs = remember(journals) {
        val results = BooleanArray(7) { false }
        val cal = java.util.Calendar.getInstance().apply {
            firstDayOfWeek = java.util.Calendar.MONDAY
            set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        for (i in 0..6) {
            val startOfDay = cal.timeInMillis
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            val endOfDay = cal.timeInMillis
            results[i] = journals.any { it.date in startOfDay until endOfDay }
        }
        results
    }

    val currentDayIndex = remember {
        val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
        if (day == java.util.Calendar.SUNDAY) 6 else day - 2
    }

    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )
    val breathingPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_pulse"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        contentPadding = PaddingValues(top = 80.dp, bottom = 48.dp)
    ) {
        // 1. Serene Visual Greeting Header + Interactive Serenity Dial
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                // Greeting & Asymmetrical Fire Streak Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "DAILY ANCHOR",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Welcome to Mentra+",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Elegant Flame Floating Capsule
                    val activeStreak = journals.size
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(32.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "🔥",
                                fontSize = 18.sp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = breathingScale
                                    scaleY = breathingScale
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$activeStreak Days",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // The Central Immersive Alignment Dial (Action Focus / Big Circle Button)
                val hasLoggedToday = if (currentDayIndex in 0..6) weekLogs[currentDayIndex] else false

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .border(1.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(32.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (hasLoggedToday) "MIND ENERGY ALIGNED" else "AWAITING REFLECTION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hasLoggedToday) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Immersive Breathing Portal (Dial)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(170.dp)
                                .testTag("primary_home_log_cta")
                                .bouncyClickable(haptic) {
                                    viewModel.activeDraftLog = "Today's check-in: "
                                    viewModel.selectedTab = "Journal"
                                }
                        ) {
                            // Pulsing Outer Waves
                            Box(
                                modifier = Modifier
                                    .size(170.dp)
                                    .graphicsLayer {
                                        scaleX = breathingScale * 1.25f
                                        scaleY = breathingScale * 1.25f
                                        alpha = 0.45f * (1f - breathingPulse)
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        if (hasLoggedToday) Color(0xFF4CAF50).copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .graphicsLayer {
                                        scaleX = breathingScale * 1.12f
                                        scaleY = breathingScale * 1.12f
                                        alpha = 0.7f * (1f - breathingPulse)
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        if (hasLoggedToday) Color(0xFF4CAF50).copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    )
                            )

                            // Main Solid Ring Dial
                            Box(
                                modifier = Modifier
                                    .size(115.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (hasLoggedToday) Color(0xFF4CAF50)
                                        else MaterialTheme.colorScheme.primary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (hasLoggedToday) Icons.Filled.Spa else Icons.Filled.SelfImprovement,
                                        contentDescription = "Breathing Dial Anchor",
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (hasLoggedToday) "Perfect!" else "Check In",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Dialogue Detail Status
                        Text(
                            text = if (hasLoggedToday) {
                                "Your mindfulness brief is recorded for today. Savor this balance!"
                            } else {
                                "Focus of the day is set on '$currentEmotion'. Take 2 minutes to center your energy securely."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        // 2. Beautiful Integrated Habit Tracker Row
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_action_target_card")
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "Habit Pacing Strip",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val totalLogged = weekLogs.count { it }
                        Text(
                            "$totalLogged / 7 Days",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Minimal strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val daysList = listOf("M", "T", "W", "T", "F", "S", "S")
                        for (i in 0..6) {
                            val isLogged = weekLogs[i]
                            val isToday = i == currentDayIndex

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = daysList[i],
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isLogged -> Color(0xFF4CAF50).copy(alpha = 0.15f)
                                                isToday -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                                            }
                                        )
                                        .border(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = when {
                                                isLogged -> Color(0xFF4CAF50)
                                                isToday -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            if (isToday) {
                                                viewModel.activeDraftLog = "Today is a new day! I want to reflect on my study focus..."
                                                viewModel.selectedTab = "Journal"
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLogged) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Logged",
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else if (isToday) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Compact Current Journey Stage Summary Card
        item {
            val journalCount = journals.size
            val currentStageName = when {
                journalCount >= 10 -> "Growth"
                journalCount >= 8 -> "Focus"
                journalCount >= 5 -> "Consistency"
                journalCount >= 3 -> "Pattern Recognition"
                journalCount >= 1 -> "Awareness"
                else -> "Initiation"
            }
            val currentStageLevel = when {
                journalCount >= 10 -> 5
                journalCount >= 8 -> 4
                journalCount >= 5 -> 3
                journalCount >= 3 -> 2
                journalCount >= 1 -> 1
                else -> 0
            }
            val currentStageDesc = when {
                journalCount >= 10 -> "Cultivating long-term academic perspective and adaptive mental resilience."
                journalCount >= 8 -> "Centering focus on healthy lifestyle adjustments and stress limits."
                journalCount >= 5 -> "Developing a consistent rhythm of private, mindful check-ins."
                journalCount >= 3 -> "Identifying correlation between study hours, exams, and energy drops."
                journalCount >= 1 -> "Gaining mindful awareness of daily stressors and primary mind states."
                else -> "Write your first entry to begin your self-guided awareness stream."
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compact_growth_stages_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "CURRENT JOURNEY STAGE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Stage $currentStageLevel of 5: $currentStageName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentStageDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Minimal horizontal progress track
                    val progressFraction = currentStageLevel / 5.0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { viewModel.selectedTab = "Journey" },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View Full Journey Map", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- 1B. ORIGINAL DASHBOARD SCREEN CORNER ---

@Composable
fun DashboardScreenOriginal(viewModel: MentraViewModel) {
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val latestProfile by viewModel.latestProfile.collectAsStateWithLifecycle()

    val profile = latestProfile
    val avgAcademicStress = profile?.academicStress ?: (if (journals.isNotEmpty()) journals.map { it.academicStress }.average().toInt() else 55)
    val avgMotivation = profile?.motivation ?: (if (journals.isNotEmpty()) journals.map { it.motivation }.average().toInt() else 65)
    val avgConfidence = profile?.focus ?: (if (journals.isNotEmpty()) journals.map { it.confidence }.average().toInt() else 50)
    val avgFocus = profile?.focus ?: (if (journals.isNotEmpty()) journals.map { it.focus }.average().toInt() else 70)
    val avgSleep = profile?.sleepHealth ?: (if (journals.isNotEmpty()) journals.map { it.sleepHealth }.average().toInt() else 60)
    val avgBurnout = profile?.burnoutRisk ?: (if (journals.isNotEmpty()) journals.map { it.burnoutRisk }.average().toInt() else 45)
    val currentEmotion = if (journals.isNotEmpty()) journals.first().analyzedEmotion else "Reflecting"

    // Calculate current week's (Mon-Sun) logging status in real-time
    val weekLogs = remember(journals) {
        val results = BooleanArray(7) { false }
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        for (i in 0..6) {
            val startOfDay = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 1)
            val endOfDay = cal.timeInMillis
            results[i] = journals.any { it.date in startOfDay until endOfDay }
        }
        results
    }

    val currentDayIndex = remember {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (day == Calendar.SUNDAY) 6 else day - 2
    }

    var isAnalyticsExpanded by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )
    val breathingPulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_pulse"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        contentPadding = PaddingValues(top = 80.dp, bottom = 48.dp)
    ) {
        // 1. Serene Visual Greeting Header + Interactive Serenity Dial
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                // Greeting & Asymmetrical Fire Streak Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "DAILY ANCHOR",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Welcome to Mentra+",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Elegant Flame Floating Capsule
                    val activeStreak = journals.size
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(32.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "🔥",
                                fontSize = 18.sp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = breathingScale
                                    scaleY = breathingScale
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$activeStreak Days",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // The Central Immersive Alignment Dial (Action Focus / Big Circle Button)
                val hasLoggedToday = if (currentDayIndex in 0..6) weekLogs[currentDayIndex] else false

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .border(1.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(32.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (hasLoggedToday) "MIND ENERGY ALIGNED" else "AWAITING REFLECTION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hasLoggedToday) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Immersive Breathing Portal (Dial)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(170.dp)
                                .testTag("primary_home_log_cta")
                                .bouncyClickable(haptic) {
                                    viewModel.activeDraftLog = "Today's check-in: "
                                    viewModel.selectedTab = "Journal"
                                }
                        ) {
                            // Pulsing Outer Waves
                            Box(
                                modifier = Modifier
                                    .size(170.dp)
                                    .graphicsLayer {
                                        scaleX = breathingScale * 1.25f
                                        scaleY = breathingScale * 1.25f
                                        alpha = 0.45f * (1f - breathingPulse)
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        if (hasLoggedToday) Color(0xFF4CAF50).copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .graphicsLayer {
                                        scaleX = breathingScale * 1.12f
                                        scaleY = breathingScale * 1.12f
                                        alpha = 0.7f * (1f - breathingPulse)
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        if (hasLoggedToday) Color(0xFF4CAF50).copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    )
                            )

                            // Main Solid Ring Dial
                            Box(
                                modifier = Modifier
                                    .size(115.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (hasLoggedToday) Color(0xFF4CAF50)
                                        else MaterialTheme.colorScheme.primary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (hasLoggedToday) Icons.Filled.Spa else Icons.Filled.SelfImprovement,
                                        contentDescription = "Breathing Dial Anchor",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (hasLoggedToday) "Perfect!" else "Check In",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Dialogue Detail Status
                        Text(
                            text = if (hasLoggedToday) {
                                "Your mindfulness brief is recorded for today. Savor this balance!"
                            } else {
                                "Focus of the day is set on '$currentEmotion'. Take 2 minutes to center your energy securely."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        // 2. Beautiful Integrated Habit Tracker Row
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_action_target_card")
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "Habit Pacing Strip",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val totalLogged = weekLogs.count { it }
                        Text(
                            "$totalLogged / 7 Days",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Minimal strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val daysList = listOf("M", "T", "W", "T", "F", "S", "S")
                        for (i in 0..6) {
                            val isLogged = weekLogs[i]
                            val isToday = i == currentDayIndex

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = daysList[i],
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isLogged -> Color(0xFF4CAF50).copy(alpha = 0.15f)
                                                isToday -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.05f)
                                            }
                                        )
                                        .border(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = when {
                                                isLogged -> Color(0xFF4CAF50)
                                                isToday -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            if (isToday) {
                                                viewModel.activeDraftLog = "Today is a new day! I want to reflect on my study focus..."
                                                viewModel.selectedTab = "Journal"
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLogged) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Logged",
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else if (isToday) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Signature Dominant Reflection Journey Roadmap (Wavy, Game-like)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reflection_journey_road")
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    "REFLECTION PATHWAY",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "My Self-Guided Evolution",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Wander through checkpoint stages as you consistently log daily milestones.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                val journalCount = journals.size
                val primaryColor = MaterialTheme.colorScheme.primary

                // 2D Winding Roadmap Canvas & Box Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                ) {
                    // Wavy S-Curve Connection Background (Temporarily disabled for performance isolation test)
                    Canvas(modifier = Modifier.fillMaxSize()) {}

                    // Floating check-point stages nodes
                    val checkpoints = listOf(
                        Triple("Awareness", 1, Icons.Filled.Visibility),
                        Triple("Patterns", 3, Icons.Filled.Timeline),
                        Triple("Consistency", 5, Icons.Filled.DateRange),
                        Triple("Focus", 8, Icons.Filled.Star),
                        Triple("Growth", 10, Icons.Filled.Spa)
                    )

                    checkpoints.forEachIndexed { idx, (label, targetCount, icon) ->
                        val isReached = journalCount >= targetCount
                        val isCurrent = (idx == 0 && journalCount < 1) ||
                                (idx == 1 && journalCount in 1..2) ||
                                (idx == 2 && journalCount in 3..4) ||
                                (idx == 3 && journalCount in 5..7) ||
                                (idx == 4 && journalCount in 8..9) ||
                                (idx == 4 && journalCount >= 10)

                        val alignment = when (idx) {
                            0 -> Alignment.TopStart
                            1 -> Alignment.TopEnd
                            2 -> Alignment.CenterStart
                            3 -> Alignment.CenterEnd
                            4 -> Alignment.BottomCenter
                            else -> Alignment.Center
                        }

                        val paddingModifier = when (idx) {
                            0 -> Modifier.padding(start = 24.dp, top = 22.dp)
                            1 -> Modifier.padding(end = 36.dp, top = 102.dp)
                            2 -> Modifier.padding(start = 32.dp, top = 172.dp)
                            3 -> Modifier.padding(end = 40.dp, top = 242.dp)
                            4 -> Modifier.padding(bottom = 12.dp)
                            else -> Modifier
                        }

                        Box(
                            modifier = Modifier
                                .align(alignment)
                                .then(paddingModifier)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (idx % 2 == 0) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .graphicsLayer {
                                                    if (isCurrent) {
                                                        scaleX = breathingScale
                                                        scaleY = breathingScale
                                                    }
                                                }
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCurrent) primaryColor
                                                    else if (isReached) primaryColor.copy(alpha = 0.85f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                )
                                                .border(2.dp, if (isCurrent) primaryColor.copy(alpha = 0.3f) else Color.Transparent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (isReached || isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                                            color = if (isCurrent) primaryColor else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$targetCount / $journalCount log${if (targetCount > 1) "s" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    }
                                } else {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                                            color = if (isCurrent) primaryColor else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$targetCount / $journalCount log${if (targetCount > 1) "s" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .graphicsLayer {
                                                    if (isCurrent) {
                                                        scaleX = breathingScale
                                                        scaleY = breathingScale
                                                    }
                                                }
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCurrent) primaryColor
                                                    else if (isReached) primaryColor.copy(alpha = 0.85f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                )
                                                .border(2.dp, if (isCurrent) primaryColor.copy(alpha = 0.3f) else Color.Transparent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (isReached || isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                                modifier = Modifier.size(20.dp)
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

        // 4. Asymmetrical Split Focus Column Layout
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Column: Reflection Seeds list (Take 60% with deep glass container)
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                "Daily Seeds",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Seed 1
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.activeDraftLog = "Exam preparation feels heavy right now. I need to unpack how to structure deep focus blocks without overwhelming myself..."
                                    viewModel.selectedTab = "Journal"
                                }
                        ) {
                            Text(
                                "Study Focus Check-In",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Feeling overwhelmed with exam prep? Write down your immediate micro-focus step.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Seed 2
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.activeDraftLog = "Thinking about career prep and future internship placement stress, I realize..."
                                    viewModel.selectedTab = "Journal"
                                }
                        ) {
                            Text(
                                "Future Stress Anchor",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "What stresses surrounding your post-grad plans or career search are active?",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // Right Column: Asymmetric quick unwinder panel (40% width, tinted focus background)
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                        .padding(18.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "UNWIND",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Breathing Anchor",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            "Hold button for 4s, release for 4s to trigger deep calm.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Small button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    viewModel.activeDraftLog = "Just finished a mindful breathing exercise. Feeling re-centered and ready..."
                                    viewModel.selectedTab = "Journal"
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                Text(
                                    "Breathe",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Secondary Analytics Card (Expandable list-based details, prioritizing progress first)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_expandable_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAnalyticsExpanded = !isAnalyticsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "My Wellness & Balance Metrics",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap to see how you are doing across different areas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                        Icon(
                            imageVector = if (isAnalyticsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle analytics display",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    AnimatedVisibility(visible = isAnalyticsExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    MetricCard(
                                        title = "Study Workload",
                                        value = avgAcademicStress,
                                        color = MaterialTheme.colorScheme.primary,
                                        icon = Icons.Filled.School,
                                        description = "Task & homework pressure"
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    MetricCard(
                                        title = "Daily Motivation",
                                        value = avgMotivation,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        icon = Icons.Filled.BatteryChargingFull,
                                        description = "Motivation for studying"
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    MetricCard(
                                        title = "Prep Confidence",
                                        value = avgConfidence,
                                        color = Color(0xFF4CAF50),
                                        icon = Icons.Filled.ThumbUp,
                                        description = "Exam & prep readiness"
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    MetricCard(
                                        title = "Attention Flow",
                                        value = avgFocus,
                                        color = Color(0xFF00bcd4),
                                        icon = Icons.Filled.Speed,
                                        description = "Attention span strength"
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    MetricCard(
                                        title = "Night's Rest",
                                        value = avgSleep,
                                        color = Color(0xFF3F51B5),
                                        icon = Icons.Filled.Bedtime,
                                        description = "Sleep & physical recovery"
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    MetricCard(
                                        title = "Energy & Balance",
                                        value = avgBurnout,
                                        color = Color(0xFFFF5722),
                                        icon = Icons.Filled.LocalFireDepartment,
                                        description = "Level of current stamina"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Safe & Gentle Crisis Hotlines (Cozy companion reassurance card)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("student_safety_advisory"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = "Guidance Star",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "Safe Growth Advisory Note",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Mentra+ is a companion tool helping university students keep up healthy study habits, manage work fatigue peacefully, and interact safely. It is not professional medicine. Emergency peer lines (988) are always active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // 7. Instant Crisis Helpline Switch CTA
        item {
            OutlinedButton(
                onClick = {
                    viewModel.isCrisisDetected = true
                    viewModel.crisisMessageDetails = "Manual helpline touch from Progress Hub"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trigger_help_button"),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.PhoneInTalk, contentDescription = "Helpline Icon", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Instant Safety and Support Hotline (988)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // 8. Dynamic Highlight Note (The Personalized Daily Insight Card - warm student advice)
        item {
            PersonalizedDailyInsightCard(journals = journals)
        }

        // 9. Workload Drivers Overview (Revising stressors and focus points)
        item {
            TopStressDriversCard(journals = journals)
        }

        // 10. Reflection Log Timeline Graphs
        item {
            StudentWellnessTimeline(journals = journals)
        }

        // 11. Internal Student Coaching Reasoning Panel
        item {
            InternalReasoningPanel(reasoning = viewModel.activeReasoningContext)
        }
    }
}

@Composable
fun PersonalizedDailyInsightCard(journals: List<JournalEntry>) {
    val insightText = remember(journals) {
        if (journals.isEmpty()) {
            "Your private reflection drawer is open. Write a quick daily journal entry in 'Reflection' to start tracking your flow and progress stages!"
        } else if (journals.size < 2) {
            "Nice job on logging your first thoughts! Share another reflection tomorrow to start seeing your weekly stress-relief markers and pacing patterns."
        } else {
            // Calculate actual trends comparing the first half to the second half
            val half = journals.size / 2
            val recentEntries = journals.take(half)
            val olderEntries = journals.drop(half)
            
            val recentStress = recentEntries.map { it.academicStress }.average()
            val olderStress = olderEntries.map { it.academicStress }.average()
            
            val diff = recentStress - olderStress
            val percent = if (olderStress > 0) {
                ((diff / olderStress) * 100).toInt()
            } else {
                0
            }
            
            val primaryStressor = journals.map { it.stressors }
                .flatMap { it.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals("None", ignoreCase = true) }
                .groupBy { it }
                .maxByOrNull { it.value.size }?.key ?: "assignment workload"

            if (percent > 0) {
                "It looks like your workloads rose by $percent% this week, with '$primaryStressor' taking up some energy. Remember to pace yourself and take small mental breaks!"
            } else if (percent < 0) {
                "Great news! Your tension levels dropped by ${-percent}%. You're finding a great steady rhythm despite '$primaryStressor' pressures!"
            } else {
                "Your pacing remains steady and balanced. Reflecting occasionally on '$primaryStressor' factors is a fantastic way to keep your focus sharp!"
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("personalized_insight_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.TipsAndUpdates,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    "Personalized Daily Insight",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = insightText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun TopStressDriversCard(journals: List<JournalEntry>) {
    val topDrivers = remember(journals) {
        if (journals.isEmpty()) {
            listOf(
                "Placement Preparation" to 0.8f,
                "Assignment Deadlines" to 0.65f,
                "Poor Sleep" to 0.45f
            )
        } else {
            val rawStressors = journals.flatMap { it.stressors.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals("None", ignoreCase = true) }
            
            if (rawStressors.isEmpty()) {
                listOf(
                    "Placement Preparation" to 0.8f,
                    "Assignment Deadlines" to 0.65f,
                    "Poor Sleep" to 0.45f
                )
            } else {
                val totalCount = rawStressors.size.toFloat()
                rawStressors.groupBy { it }
                    .map { (name, list) -> name to (list.size / totalCount) }
                    .sortedByDescending { it.second }
                    .take(3)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("top_stress_drivers_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    "Top Stress Drivers",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            topDrivers.forEach { (driver, ratio) ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = driver,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (journals.isEmpty()) "Demo Impact" else "${(ratio * 100).toInt()}% Impact",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.error,
                        trackColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentWellnessTimeline(journals: List<JournalEntry>) {
    val haptic = LocalHapticFeedback.current
    val points = remember(journals) {
        if (journals.isEmpty()) {
            listOf(
                TimelinePoint("Mon", 45, 75, 30),
                TimelinePoint("Tue", 50, 70, 35),
                TimelinePoint("Wed", 65, 55, 50),
                TimelinePoint("Thu", 55, 60, 42),
                TimelinePoint("Fri", 60, 62, 48),
                TimelinePoint("Sat", 40, 78, 32),
                TimelinePoint("Sun", 35, 80, 25)
            )
        } else {
            val list = journals.take(7).reversed()
            val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
            list.map { entry ->
                val label = dateFormat.format(Date(entry.date))
                TimelinePoint(label, entry.academicStress, entry.motivation, entry.burnoutRisk)
            }
        }
    }

    var isAnimatingChart by remember { mutableStateOf(false) }
    LaunchedEffect(points) {
        isAnimatingChart = false
        delay(80)
        isAnimatingChart = true
    }
    val chartProgress by animateFloatAsState(
        targetValue = if (isAnimatingChart) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "chart_growth_animation"
    )

    var selectedPointIndex by remember { mutableStateOf(-1) }
    LaunchedEffect(points) {
        selectedPointIndex = -1
    }

    val stressColor = Color(0xFFFF5722)
    val motivationColor = Color(0xFF4CAF50)
    val burnoutColor = Color(0xFF9C27B0)

    Card(
        modifier = Modifier.fillMaxWidth().testTag("student_wellness_timeline_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Student Wellness Timeline",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (journals.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            "Preview",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(label = "Stress", color = stressColor)
                    LegendItem(label = "Motivation", color = motivationColor)
                    LegendItem(label = "Burnout Risk", color = burnoutColor)
                }
                
                if (selectedPointIndex == -1) {
                    Text(
                        "Tap nodes to inspect",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Interactive Flow HUD displaying the exact day stats
            AnimatedVisibility(
                visible = selectedPointIndex in points.indices,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (selectedPointIndex in points.indices) {
                    val point = points[selectedPointIndex]
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Entry (${point.label})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(stressColor))
                                    Text("Stress: ${point.stress}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = stressColor)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(motivationColor))
                                    Text("Motiv: ${point.motivation}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = motivationColor)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(burnoutColor))
                                    Text("Risk: ${point.burnoutRisk}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = burnoutColor)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                val margin = 12.dp.toPx()
                                var closestIndex = -1
                                var minDistance = Float.MAX_VALUE
                                for (i in points.indices) {
                                    val x = margin + (i.toFloat() / (points.size - 1)) * (size.width - 2 * margin)
                                    val distance = kotlin.math.abs(offset.x - x)
                                    if (distance < minDistance && distance < 24.dp.toPx()) {
                                        minDistance = distance
                                        closestIndex = i
                                    }
                                }
                                if (closestIndex != -1) {
                                    selectedPointIndex = closestIndex
                                    try {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } catch(e: Exception) {}
                                }
                            }
                        }
                ) {
                    val margin = 12.dp.toPx()
                    val chartWidth = size.width - 2 * margin
                    val chartHeight = size.height

                    val strokeWidth = 3.dp.toPx()
                    val nodeRadius = 5.dp.toPx()
                    val selectHighlightRadius = 8.dp.toPx()

                    // 1. Draw horizontal grid lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val fraction = i.toFloat() / gridLines
                        val y = fraction * chartHeight
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    if (points.isNotEmpty()) {
                        // Helper to map values to coordinates
                        fun getCoordinates(value: Int, index: Int): Offset {
                            val x = margin + (index.toFloat() / (points.size - 1)) * chartWidth
                            val y = chartHeight - (value / 100f) * chartHeight * chartProgress
                            return Offset(x, y)
                        }

                        // Paths for each line
                        val stressPath = androidx.compose.ui.graphics.Path()
                        val motivationPath = androidx.compose.ui.graphics.Path()
                        val burnoutPath = androidx.compose.ui.graphics.Path()

                        points.forEachIndexed { i, point ->
                            val stressOffset = getCoordinates(point.stress, i)
                            val motivationOffset = getCoordinates(point.motivation, i)
                            val burnoutOffset = getCoordinates(point.burnoutRisk, i)

                            if (i == 0) {
                                stressPath.moveTo(stressOffset.x, stressOffset.y)
                                motivationPath.moveTo(motivationOffset.x, motivationOffset.y)
                                burnoutPath.moveTo(burnoutOffset.x, burnoutOffset.y)
                            } else {
                                stressPath.lineTo(stressOffset.x, stressOffset.y)
                                motivationPath.lineTo(motivationOffset.x, motivationOffset.y)
                                burnoutPath.lineTo(burnoutOffset.x, burnoutOffset.y)
                            }
                        }

                        // Draw lines
                        drawPath(stressPath, color = stressColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                        drawPath(motivationPath, color = motivationColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                        drawPath(burnoutPath, color = burnoutColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round))

                        // Draw nodes
                        points.forEachIndexed { i, point ->
                            val stressOffset = getCoordinates(point.stress, i)
                            val motivationOffset = getCoordinates(point.motivation, i)
                            val burnoutOffset = getCoordinates(point.burnoutRisk, i)

                            // Outline for selected point
                            if (i == selectedPointIndex) {
                                drawCircle(color = stressColor.copy(alpha = 0.2f), radius = selectHighlightRadius, center = stressOffset)
                                drawCircle(color = motivationColor.copy(alpha = 0.2f), radius = selectHighlightRadius, center = motivationOffset)
                                drawCircle(color = burnoutColor.copy(alpha = 0.2f), radius = selectHighlightRadius, center = burnoutOffset)
                            }

                            // Stress point
                            drawCircle(color = Color.White, radius = nodeRadius, center = stressOffset)
                            drawCircle(color = stressColor, radius = nodeRadius - 1.5.dp.toPx(), center = stressOffset)

                            // Motivation point
                            drawCircle(color = Color.White, radius = nodeRadius, center = motivationOffset)
                            drawCircle(color = motivationColor, radius = nodeRadius - 1.5.dp.toPx(), center = motivationOffset)

                            // Burnout point
                            drawCircle(color = Color.White, radius = nodeRadius, center = burnoutOffset)
                            drawCircle(color = burnoutColor, radius = nodeRadius - 1.5.dp.toPx(), center = burnoutOffset)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 30.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { point ->
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

data class TimelinePoint(
    val label: String,
    val stress: Int,
    val motivation: Int,
    val burnoutRisk: Int
)

@Composable
fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: Int,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "$value%",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { value / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = color,
                trackColor = color.copy(alpha = 0.2f)
            )
        }
    }
}

// --- 2. ADAPTIVE JOURNAL SCREEN ---
// Moved to dedicated JournalScreen.kt file

// --- 3. PERSONALIZED AI COACH SCREEN ---

@Composable
fun CoachScreen(viewModel: MentraViewModel) {
    val messages by viewModel.coachMessages.collectAsStateWithLifecycle()
    var inputChatText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Scroll to latest message on update
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Dynamic detection of unconfigured API Key
        val isApiKeyUnconfigured = com.example.BuildConfig.GEMINI_API_KEY.isEmpty() ||
                com.example.BuildConfig.GEMINI_API_KEY == "MY_GEMINI_API_KEY"

        if (isApiKeyUnconfigured) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(width = 1.dp, color = Color(0x7FEC4899), shape = RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x26EC4899) // 15% opacity Soft Pink / Coral glow
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Config Error",
                            tint = Color(0xFFEC4899),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "GEMINI API KEY REQUIRED",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFEC4899),
                            letterSpacing = 1.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "To allow the companion chat to think and analyze your journals, please follow these simple steps:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("1. ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF06B6D4))
                            Text("Locate the ", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Text("Secrets panel", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF06B6D4))
                            Text(" on your left/bottom in AI Studio.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Text("2. ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF06B6D4))
                            Text("Add a new secret variable named: ", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Text("GEMINI_API_KEY", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Text("3. ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF06B6D4))
                            Text("Paste your valid Gemini API Key into it, then save.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "The emulator will auto-rebuild and reload with a fully active AI companion interface!",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
        // Chat Header with status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.SupportAgent,
                        contentDescription = "Coach Avatar",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Mentra Coach",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Contextualized on Log Trends",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Message Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                BubbleMessageRow(message)
            }

            if (viewModel.isCoachTyping) {
                item {
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dots = listOf(
                            remember { mutableStateOf(1.0f) },
                            remember { mutableStateOf(1.0f) },
                            remember { mutableStateOf(1.0f) }
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dots.forEach { scaleValue ->
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .graphicsLayer {
                                            scaleX = scaleValue.value
                                            scaleY = scaleValue.value
                                        }
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Coach is typing...",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Preset Topic Quick Chips
        Text(
            "Quick conversation starters:",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chips = listOf(
                "Combating exam stress",
                "Placement interview confidence boosting",
                "Resetting focus routine",
                "Coping with campus burnout"
            )
            items(chips) { chip ->
                SuggestionChip(
                    onClick = { viewModel.sendCoachMessage(chip) },
                    label = { Text(chip, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input Console Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputChatText,
                onValueChange = { inputChatText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("coach_chat_input"),
                placeholder = { Text("Ask about stress management, placements, workload...", fontSize = 14.sp) },
                maxLines = 3,
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = {
                    if (inputChatText.trim().isNotEmpty()) {
                        viewModel.sendCoachMessage(inputChatText)
                        inputChatText = ""
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("coach_send_fab")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Chat",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun BubbleMessageRow(message: CoachMessage) {
    val holdsAlignment = if (message.isUser) Alignment.End else Alignment.Start
    val containerBg = if (message.isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (message.isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val edgeForm = if (message.isUser) {
        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    }

    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(message.id) {
        delay(60) // Stagger lag
        isVisible = true
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { 24 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(300)),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = holdsAlignment
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 280.dp),
                shape = edgeForm,
                color = containerBg,
                contentColor = contentColor
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

// --- 4. INTEREST CIRCLES COMMUNITY SCREEN ---

@Composable
fun CirclesScreen(viewModel: MentraViewModel) {
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val activeCircle = viewModel.selectedCircle
    var postDraftText by remember { mutableStateOf("") }
    
    // Filter posts corresponding to selected Circle
    val currentCirclePosts = posts.filter { it.circle == activeCircle }

    // State for managing active comment sections inside individual items
    var expandedCommentsPostId by remember { mutableIntStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Community Circles Header
        Text(
            "Interest Circles Community",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Safely bounded moderated student peer circles",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Circle Chooser Tabs
        val circlesList = listOf("AI & Technology", "Career Growth", "Fitness", "Music")
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(circlesList) { circ ->
                val isSelected = circ == activeCircle
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedCircle = circ },
                    label = { Text(circ) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Post composing card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    "Share inside $activeCircle:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = postDraftText,
                        onValueChange = { postDraftText = it },
                        placeholder = { Text("What's on your mind? Keep it respectful.") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("circle_post_draft"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    if (viewModel.isModeratingInProcess) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        IconButton(
                            onClick = {
                                if (postDraftText.trim().isNotEmpty()) {
                                    viewModel.submitPostWithModeration(
                                        circle = activeCircle,
                                        author = "Peer_Warrior",
                                        content = postDraftText
                                    )
                                    postDraftText = ""
                                }
                            },
                            modifier = Modifier.testTag("publish_post_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Publish Post",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Posts Feathers Section
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (currentCirclePosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "This circle is silent. Start the support dialogue now!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(currentCirclePosts, key = { it.id }) { post ->
                    CommunityPostCard(
                        post = post,
                        onLike = { viewModel.likePost(post.id) },
                        isCommentSectionExpanded = expandedCommentsPostId == post.id,
                        onToggleComments = {
                            if (expandedCommentsPostId == post.id) {
                                expandedCommentsPostId = -1
                            } else {
                                expandedCommentsPostId = post.id
                                viewModel.loadCommentsForPost(post.id)
                            }
                        },
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun CommunityPostCard(
    post: CommunityPost,
    onLike: () -> Unit,
    isCommentSectionExpanded: Boolean,
    onToggleComments: () -> Unit,
    viewModel: MentraViewModel
) {
    val comments by viewModel.commentsState.collectAsStateWithLifecycle()
    var commentDraftText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Author Meta Row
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
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = post.author.take(2).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "@${post.author}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(post.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                if (post.isModerated) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle, 
                                contentDescription = null, 
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "AI Moderated & Refined",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Post Content Text
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (post.isModerated && post.rewrittenAlternative.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Original draft was constructively refined to preserve safe communication rules.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interventions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Like Button action
                Row(
                    modifier = Modifier.clickable { onLike() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Like button icon",
                        tint = if (post.likesCount > 0) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${post.likesCount} student likes",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Comment section toggle action
                Row(
                    modifier = Modifier.clickable { onToggleComments() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Comment,
                        contentDescription = "Toggle Comment icon",
                        tint = if (isCommentSectionExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (isCommentSectionExpanded) "Hide Comments" else "View Comments",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // Expanding comment drawer
            AnimatedVisibility(
                visible = isCommentSectionExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Comment lists
                    if (comments.isEmpty()) {
                        Text(
                            "No comments yet. Write a supportive word below!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (comm in comments) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "@${comm.author}: ",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = comm.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Write Comment Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentDraftText,
                            onValueChange = { commentDraftText = it },
                            placeholder = { Text("Write supportive comment...", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (commentDraftText.trim().isNotEmpty()) {
                                    viewModel.addCommentToPost(post.id, "Student_Warrior", commentDraftText)
                                    commentDraftText = ""
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Submit comment",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 5. SUPPORT DIALOGS & OVERLAYS ---

@Composable
fun CrisisHelplineDialog(
    details: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = "Crisis Warn",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "You Are Not Alone. We Care.",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Our AI systems or your active trigger detected high stress metrics or distress indicators. MentraCare is a companion aid, but physical therapists can help you guide your light.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Hotlines list M3 elevated
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "Immediate Emergency Support:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("📞 National Distress Support Helpline: Dial or SMS 988 (Available 24/7)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("🚨 Crisis Text Line: Text HOME to 741741 in USA", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("🏥 Campus Safety / Medical Wing: (Please check local छात्रावास helpline contacts)", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("I Understand. Close Panel Safely.")
                }
            }
        }
    }
}

@Composable
fun EducationalModerationDialog(
    pending: ModerationPending,
    onAccept: () -> Unit,
    onDiscard: () -> Unit
) {
    Dialog(onDismissRequest = onDiscard) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(16.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Community Polish Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Our educational AI checker detected patterns in your draft that might reduce supportive community morale.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Explanations Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "AI Explanation:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pending.explanation.ifEmpty { "Draft exhibits elevated negative feedback or stressful tone." },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                // Comparisons Row
                Text(
                    "Proposed Respectful Suggestion:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = pending.suggestedRewrite,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDiscard) {
                        Text("Discard Post")
                    }
                    Button(onClick = onAccept) {
                        Icon(Icons.Filled.ContentPaste, contentDescription = "Apply rewrite")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept & Publish")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyWellnessReportCard(profile: com.example.data.WellnessProfile?, journals: List<JournalEntry>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_wellness_report_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Assessment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    "Weekly Wellness Report",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val stressTrend = profile?.stressTrend ?: "Academic stress has been stable."
            val motivationTrend = profile?.motivationTrend ?: "Motivation remains steady matching study routine."
            val burnoutTrend = profile?.burnoutTrend ?: "Sustainable academic load observed."
            val recommendation = profile?.personalizedRecommendation ?: "Log private reflections in the Adaptive Reflection Journal to compute dynamic Student Wellness Insights."
            val circleRecommendations = profile?.circleRecommendations ?: "AI & Technology, Career Growth"

            // 1. Stress Trend Row
            TrendRow(label = "Stress Trend", trendText = stressTrend, icon = Icons.Filled.School, color = Color(0xFFFF5722))
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // 2. Motivation Trend Row
            TrendRow(label = "Motivation Trend", trendText = motivationTrend, icon = Icons.Filled.BatteryChargingFull, color = Color(0xFF4CAF50))
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // 3. Burnout Trend Row
            TrendRow(label = "Burnout Risk Trend", trendText = burnoutTrend, icon = Icons.Filled.LocalFireDepartment, color = Color(0xFFF44336))
            
            Spacer(modifier = Modifier.height(14.dp))
            
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            
            Spacer(modifier = Modifier.height(14.dp))
            
            Text(
                text = "Coach Recommendation Advisory",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recommendation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(14.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Group,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Recommended Peer Circles:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                circleRecommendations.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { circle ->
                    SuggestionChip(
                        onClick = { /* Could highlight or navigate */ },
                        label = { Text(circle, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
    }
}

@Composable
fun TrendRow(label: String, trendText: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = trendText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun InternalReasoningPanel(reasoning: String) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("internal_reasoning_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Internal Coach Reasoning Context",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Contract" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = reasoning,
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
