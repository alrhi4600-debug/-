package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnnouncementEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatSummaryCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AbsentRed
import com.example.ui.theme.AbsentRedContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryContainer
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.GoldSecondaryContainer
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.IndigoTertiaryContainer
import com.example.ui.theme.LateAmber
import com.example.ui.theme.LateAmberContainer
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenContainer
import java.util.Locale

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun DashboardScreen(
    uiState: SchoolUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    emblemResId: Int,
    useEagleEmblem: Boolean,
    onToggleEmblem: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToTimetable: () -> Unit,
    onNavigateToExams: () -> Unit,
    onNavigateToRosters: () -> Unit,
    onNavigateToFees: () -> Unit,
    onNavigateToBehavior: () -> Unit,
    onNavigateToStaff: () -> Unit,
    onAddAnnouncement: (title: String, body: String, category: String, isPinned: Boolean) -> Unit,
    onTogglePinAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (AnnouncementEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var pendingDeleteAnnouncement by remember { mutableStateOf<AnnouncementEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            item {
                SchoolHeroCard(
                    studentCount = uiState.students.size,
                    classCount = uiState.classes.size,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    emblemResId = emblemResId,
                    useEagleEmblem = useEagleEmblem,
                    onToggleEmblem = onToggleEmblem
                )
            }

            // KPI Metrics Grid (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatSummaryCard(
                            title = "الطلاب المسجلون",
                            value = "${uiState.students.size}",
                            subtitle = "في ${uiState.classes.size} فصول دراسية",
                            icon = Icons.Filled.School,
                            accentColor = EmeraldPrimary,
                            containerColor = EmeraldPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_students_card"),
                            onClick = onNavigateToStudents
                        )
                        StatSummaryCard(
                            title = "الهيئة التعليمية",
                            value = "${uiState.teachers.size}",
                            subtitle = "${uiState.activeTeachersCount} معلم نشط حالياً",
                            icon = Icons.Filled.Groups,
                            accentColor = IndigoTertiary,
                            containerColor = IndigoTertiaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_teachers_card"),
                            onClick = onNavigateToStaff
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatSummaryCard(
                            title = "نسبة الحضور اليوم",
                            value = "${uiState.todayAttendanceRatePercent}%",
                            subtitle = "${uiState.presentTodayCount} حاضر من ${uiState.students.size}",
                            icon = Icons.Filled.FactCheck,
                            accentColor = PresentGreen,
                            containerColor = PresentGreenContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_attendance_card"),
                            onClick = onNavigateToAttendance
                        )
                        StatSummaryCard(
                            title = "متوسط التحصيل",
                            value = String.format(Locale.US, "%.1f", uiState.overallAverageGrade),
                            subtitle = "المعدل العام للمدرسة",
                            icon = Icons.Filled.Grade,
                            accentColor = GoldSecondary,
                            containerColor = GoldSecondaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_grades_card"),
                            onClick = onNavigateToStudents
                        )
                    }
                }
            }

            // Quick Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "إجراءات سريعة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            QuickActionTile(
                                label = "رصد الحضور",
                                icon = Icons.Filled.CheckCircle,
                                tint = PresentGreen,
                                tag = "quick_action_attendance",
                                onClick = onNavigateToAttendance
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "الطلاب والدرجات",
                                icon = Icons.Filled.PersonAdd,
                                tint = EmeraldPrimary,
                                tag = "quick_action_students",
                                onClick = onNavigateToStudents
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "الكشوفات الدراسية",
                                icon = Icons.Filled.Assignment,
                                tint = EmeraldPrimary,
                                tag = "quick_action_rosters",
                                onClick = onNavigateToRosters
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "الرسوم الدراسية",
                                icon = Icons.Filled.Payments,
                                tint = PresentGreen,
                                tag = "quick_action_fees",
                                onClick = onNavigateToFees
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "السلوك والمكافآت",
                                icon = Icons.Filled.Stars,
                                tint = GoldSecondary,
                                tag = "quick_action_behavior",
                                onClick = onNavigateToBehavior
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "الاختبارات القادمة",
                                icon = Icons.Filled.EventNote,
                                tint = IndigoTertiary,
                                tag = "quick_action_exams",
                                onClick = onNavigateToExams
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "الجدول الدراسي",
                                icon = Icons.Filled.Schedule,
                                tint = IndigoTertiary,
                                tag = "quick_action_timetable",
                                onClick = onNavigateToTimetable
                            )
                        }
                        item {
                            QuickActionTile(
                                label = "الفصول والمعلمون",
                                icon = Icons.Filled.MeetingRoom,
                                tint = GoldSecondary,
                                tag = "quick_action_classes",
                                onClick = onNavigateToStaff
                            )
                        }
                    }
                }
            }

            // Today's Attendance Snapshot
            item {
                AttendanceSnapshotCard(
                    totalStudents = uiState.students.size,
                    presentCount = uiState.presentTodayCount,
                    lateCount = uiState.lateTodayCount,
                    absentCount = uiState.absentTodayCount,
                    attendanceRate = uiState.todayAttendanceRatePercent,
                    onTakeAttendance = onNavigateToAttendance
                )
            }

            // Financial & Behavior Pulse Row
            item {
                val billed = uiState.totalFeesBilled
                val collected = uiState.totalFeesCollected
                val collectionPct = if (billed > 0.0) ((collected / billed) * 100).toInt().coerceIn(0, 100) else 0
                val netBehaviorPoints = uiState.behaviorRecords.sumOf { it.points }
                val positiveCount = uiState.behaviorRecords.count { it.points > 0 }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatSummaryCard(
                        title = "التحصيل المالي",
                        value = "$collectionPct%",
                        subtitle = "${collected.toInt()} من ${billed.toInt()} ر.س",
                        icon = Icons.Filled.Payments,
                        accentColor = PresentGreen,
                        containerColor = PresentGreenContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pulse_fees_card"),
                        onClick = onNavigateToFees
                    )
                    StatSummaryCard(
                        title = "نقاط التميز السلوكي",
                        value = if (netBehaviorPoints >= 0) "+$netBehaviorPoints" else "$netBehaviorPoints",
                        subtitle = "$positiveCount مبادرة إيجابية مسجلة",
                        icon = Icons.Filled.Stars,
                        accentColor = GoldSecondary,
                        containerColor = GoldSecondaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pulse_behavior_card"),
                        onClick = onNavigateToBehavior
                    )
                }
            }

            // Upcoming Exams & Financial Pulse Card
            if (uiState.examSchedules.any { !it.isCompleted }) {
                item {
                    val nextExams = uiState.examSchedules.filter { !it.isCompleted }.take(2)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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
                                        Icons.Filled.EventNote,
                                        contentDescription = null,
                                        tint = IndigoTertiary
                                    )
                                    Text(
                                        text = "الاختبارات القادمة (${uiState.upcomingExamsCount})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                TextButton(onClick = onNavigateToExams) {
                                    Text("عرض الكل")
                                }
                            }
                            nextExams.forEach { exam ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${exam.subject} — ${exam.title}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${exam.className} • ${exam.examDateLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusPill(
                                        text = exam.timeRange,
                                        contentColor = IndigoTertiary,
                                        containerColor = IndigoTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Announcements Header
            item {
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
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "لوحة الإعلانات المدرسية",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    TextButton(
                        onClick = { showAnnouncementDialog = true },
                        modifier = Modifier.testTag("add_announcement_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_add_announcement))
                    }
                }
            }

            if (uiState.announcements.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "لا توجد إعلانات منشورة",
                        subtitle = "أضف إعلاناً جديداً لإبلاغ المعلمين وأولياء الأمور بآخر المستجدات."
                    )
                }
            } else {
                items(uiState.announcements, key = { it.id }) { announcement ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        AnnouncementCard(
                            announcement = announcement,
                            onTogglePin = { onTogglePinAnnouncement(announcement) },
                            onDelete = { pendingDeleteAnnouncement = announcement }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showAnnouncementDialog) {
        AddAnnouncementDialog(
            onDismiss = { showAnnouncementDialog = false },
            onSave = { title, body, category, isPinned ->
                onAddAnnouncement(title, body, category, isPinned)
                showAnnouncementDialog = false
            }
        )
    }

    pendingDeleteAnnouncement?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف الإعلان",
            message = "هل تريد حذف الإعلان \"${target.title}\"؟",
            onConfirm = {
                onDeleteAnnouncement(target)
                pendingDeleteAnnouncement = null
            },
            onDismiss = { pendingDeleteAnnouncement = null }
        )
    }
}

@Composable
private fun SchoolHeroCard(
    studentCount: Int,
    classCount: Int,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    emblemResId: Int,
    useEagleEmblem: Boolean,
    onToggleEmblem: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_school_hero),
                contentDescription = stringResource(R.string.cd_school_hero),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC063128),
                                Color(0xEA084035)
                            )
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            color = GoldSecondary.copy(alpha = 0.14f),
                            radius = size.height * 0.65f,
                            center = Offset(size.width * 0.08f, size.height * 0.15f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.07f),
                            radius = size.height * 0.48f,
                            center = Offset(size.width * 0.08f, size.height * 0.15f)
                        )
                    }
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = onToggleEmblem,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.8.dp, GoldSecondary),
                            color = Color(0xFF0C513E),
                            modifier = Modifier
                                .size(60.dp)
                                .testTag("hero_emblem_button")
                        ) {
                            Image(
                                painter = painterResource(id = emblemResId),
                                contentDescription = if (useEagleEmblem) {
                                    "شعار النسر اليمني والمدرسة"
                                } else {
                                    stringResource(R.string.cd_school_logo)
                                },
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.school_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD2EFE7),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                onClick = onToggleEmblem,
                                shape = RoundedCornerShape(50),
                                color = GoldSecondary.copy(alpha = 0.24f),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = if (useEagleEmblem) "شعار النسر اليمني • اضغط للتبديل" else "الشعار الأكاديمي • اضغط للتبديل",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = "يعمل بدون إنترنت",
                                    tint = Color(0xFFD2EFE7),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "محلي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleTheme,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier
                                .size(38.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("theme_toggle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = if (isDarkTheme) "تفعيل الوضع النهاري" else "تفعيل الوضع الليلي",
                                    tint = GoldSecondaryContainer,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = stringResource(R.string.academic_term),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldSecondary
                    ) {
                        Text(
                            text = "$studentCount طالب • $classCount فصول",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(126.dp)
            .minimumInteractiveComponentSize()
            .testTag(tag),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AttendanceSnapshotCard(
    totalStudents: Int,
    presentCount: Int,
    lateCount: Int,
    absentCount: Int,
    attendanceRate: Int,
    onTakeAttendance: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ملخص الحضور اليومي",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "إجمالي الطلاب: $totalStudents طالب",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onTakeAttendance,
                    modifier = Modifier.testTag("snapshot_take_attendance_button")
                ) {
                    Text("تعديل التحضير")
                }
            }

            LinearProgressIndicator(
                progress = { attendanceRate / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = PresentGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = "حاضر: $presentCount",
                    contentColor = PresentGreen,
                    containerColor = PresentGreenContainer
                )
                StatusPill(
                    text = "متأخر: $lateCount",
                    contentColor = LateAmber,
                    containerColor = LateAmberContainer
                )
                StatusPill(
                    text = "غائب: $absentCount",
                    contentColor = AbsentRed,
                    containerColor = AbsentRedContainer
                )
            }
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: AnnouncementEntity,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val (catColor, catBg) = when (announcement.category) {
        "اختبارات" -> IndigoTertiary to IndigoTertiaryContainer
        "أولياء الأمور" -> GoldSecondary to GoldSecondaryContainer
        "نشاط" -> PresentGreen to PresentGreenContainer
        else -> EmeraldPrimary to EmeraldPrimaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (announcement.isPinned) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (announcement.isPinned) {
                GoldSecondary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            if (announcement.isPinned) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .background(GoldSecondary)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(
                            text = announcement.category,
                            contentColor = catColor,
                            containerColor = catBg
                        )
                        Text(
                            text = announcement.createdAtLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (announcement.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (announcement.isPinned) "إلغاء تثبيت الإعلان" else "تثبيت الإعلان",
                                tint = if (announcement.isPinned) GoldSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "حذف الإعلان",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = announcement.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = announcement.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddAnnouncementDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, category: String, isPinned: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("عام") }
    var isPinned by remember { mutableStateOf(false) }
    val categories = listOf("عام", "اختبارات", "أولياء الأمور", "نشاط")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إعلان مدرسي جديد", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الإعلان") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("announcement_title_input")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("نص الإعلان") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("announcement_body_input")
                )
                Text(
                    text = "التصنيف",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isPinned = !isPinned }
                ) {
                    Checkbox(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it }
                    )
                    Text("تثبيت الإعلان في أعلى القائمة", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, body, category, isPinned) },
                enabled = title.isNotBlank() && body.isNotBlank(),
                modifier = Modifier.testTag("save_announcement_button")
            ) {
                Text("نشر الإعلان")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
