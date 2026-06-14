package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JournalEntry

@Composable
fun ProfileScreen(viewModel: MentraViewModel) {
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val latestProfile by viewModel.latestProfile.collectAsStateWithLifecycle()

    val profile = latestProfile
    val avgAcademicStress = profile?.academicStress ?: (if (journals.isNotEmpty()) journals.map { it.academicStress }.average().toInt() else 55)
    val avgMotivation = profile?.motivation ?: (if (journals.isNotEmpty()) journals.map { it.motivation }.average().toInt() else 65)
    val avgConfidence = profile?.confidence ?: (if (journals.isNotEmpty()) journals.map { it.confidence }.average().toInt() else 50)
    val avgFocus = profile?.focus ?: (if (journals.isNotEmpty()) journals.map { it.focus }.average().toInt() else 70)
    val avgSleep = profile?.sleepHealth ?: (if (journals.isNotEmpty()) journals.map { it.sleepHealth }.average().toInt() else 60)
    val avgBurnout = profile?.burnoutRisk ?: (if (journals.isNotEmpty()) journals.map { it.burnoutRisk }.average().toInt() else 45)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        contentPadding = PaddingValues(top = 80.dp, bottom = 48.dp)
    ) {
        // Title block
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    "STUDENT INSIGHTS & WELLNESS PROFILE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "My Wellness Insights",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Observe deep study motivation trends, custom recommendations, and local active support systems privately.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // 1. Weekly Wellness Report
        item {
            WeeklyWellnessReportCard(profile = latestProfile, journals = journals)
        }

        // 2. Comprehensive Wellness & Balance Metrics Group
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "WELLNESS MATRIX METRICS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                color = Color(0xFF00BCD4),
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

        // 3. Personalized Daily Insight Notes
        item {
            PersonalizedDailyInsightCard(journals = journals)
        }

        // 4. Academic Stressors / Top Drivers Card
        item {
            TopStressDriversCard(journals = journals)
        }

        // 5. Emergency hotline Resources
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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

                OutlinedButton(
                    onClick = {
                        viewModel.isCrisisDetected = true
                        viewModel.crisisMessageDetails = "Manual helpline touch from Insights Hub"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Filled.PhoneInTalk, contentDescription = "Helpline Icon", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Instant Safety and Support Hotline (988)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
