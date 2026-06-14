package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JournalEntry

@Composable
fun JourneyScreen(viewModel: MentraViewModel) {
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val primaryColor = MaterialTheme.colorScheme.primary
    val journalCount = journals.size

    val breathingScale = 1.0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        contentPadding = PaddingValues(top = 80.dp, bottom = 48.dp)
    ) {
        // Title space header
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    "GROWTH PATHWAY",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "My Walk of Growth",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Observe your study consistency, milestone stage evolution, and personalized story timeline over time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // 1. Sleek Growth Pathway (Lightweight Vertical Roadmap)
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "CHECKPOINT ROADMAP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Private Growth Milestones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vertical_growth_roadmap_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Left Column: Timeline vertical wireframe indicators
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(48.dp)
                                ) {
                                    // Animated pulse effect for the current stage indicator
                                    val currentIndicatorScale = 1.0f

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .graphicsLayer {
                                                scaleX = currentIndicatorScale
                                                scaleY = currentIndicatorScale
                                            }
                                            .clip(CircleShape)
                                            .background(
                                                if (isCurrent) primaryColor
                                                else if (isReached) primaryColor.copy(alpha = 0.85f)
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                            )
                                            .border(
                                                width = if (isCurrent) 2.dp else 1.dp,
                                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.08f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isReached || isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    if (idx < checkpoints.size - 1) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(42.dp)
                                                .background(
                                                    if (journalCount >= checkpoints[idx + 1].second) primaryColor
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Right Column: Milestone info context
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 4.dp, bottom = if (idx < checkpoints.size - 1) 16.dp else 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                                            color = if (isCurrent) primaryColor else MaterialTheme.colorScheme.onSurface
                                        )

                                        val badgeText = when {
                                            isCurrent -> "Active"
                                            isReached -> "Reached"
                                            else -> "Locked"
                                        }
                                        val badgeBg = when {
                                            isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                            isReached -> Color(0xFF4CAF50).copy(alpha = 0.12f)
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                                        }
                                        val badgeColor = when {
                                            isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
                                            isReached -> Color(0xFF4CAF50)
                                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(badgeBg)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = badgeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = badgeColor
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    val stageDescription = when (label) {
                                        "Awareness" -> "Gaining mindful awareness of daily stressors and primary mind states."
                                        "Patterns" -> "Identifying correlation between study hours, exams, and energy drops."
                                        "Consistency" -> "Developing a consistent rhythm of private, mindful check-ins."
                                        "Focus" -> "Centering focus on healthy lifestyle adjustments and stress limits."
                                        "Growth" -> "Cultivating long-term academic perspective and adaptive mental resilience."
                                        else -> ""
                                    }

                                    Text(
                                        text = stageDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                        lineHeight = 15.sp
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Requirement: $targetCount Study Log${if (targetCount > 1) "s" else ""} • Progress: $journalCount / $targetCount",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isCurrent) primaryColor.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Personal Story Timeline (Graphs)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "PERSONAL TIMELINE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Historical Relief & Energy Tracking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                StudentWellnessTimeline(journals = journals)
            }
        }
    }
}
