package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceStatus
import com.example.data.ExamScheduleEntity
import com.example.data.ScheduleSlotEntity
import com.example.data.SchoolClassEntity
import com.example.data.SchoolRepository
import com.example.data.StudentEntity
import com.example.data.TeacherEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AbsentRed
import com.example.ui.theme.AbsentRedContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryContainer
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.GoldSecondaryContainer
import com.example.ui.theme.LateAmber
import com.example.ui.theme.LateAmberContainer
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScheduleScreen(
    uiState: SchoolUiState,
    initialSubTab: Int,
    onSetAttendance: (StudentEntity, String, AttendanceStatus) -> Unit,
    onMarkAllPresent: (List<StudentEntity>, String) -> Unit,
    onSaveScheduleSlot: (
        existing: ScheduleSlotEntity?,
        schoolClass: SchoolClassEntity,
        dayOfWeek: String,
        periodNumber: Int,
        timeRange: String,
        subject: String,
        teacherName: String,
        roomNumber: String
    ) -> Unit,
    onDeleteScheduleSlot: (ScheduleSlotEntity) -> Unit,
    onSaveExam: (
        schoolClass: SchoolClassEntity,
        subject: String,
        title: String,
        examDateLabel: String,
        timeRange: String,
        roomNumber: String
    ) -> Unit,
    onToggleExamCompleted: (ExamScheduleEntity) -> Unit,
    onDeleteExam: (ExamScheduleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(initialSubTab) }
    LaunchedEffect(initialSubTab) {
        selectedTab = initialSubTab
    }

    var showAddSlotDialog by remember { mutableStateOf(false) }
    var pendingDeleteSlot by remember { mutableStateOf<ScheduleSlotEntity?>(null) }
    var showAddExamDialog by remember { mutableStateOf(false) }
    var pendingDeleteExam by remember { mutableStateOf<ExamScheduleEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if ((selectedTab == 1 || selectedTab == 2) && uiState.classes.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 1) showAddSlotDialog = true else showAddExamDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag(
                        if (selectedTab == 1) "add_schedule_slot_fab" else "add_exam_fab"
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = if (selectedTab == 1) {
                            stringResource(R.string.action_add_lesson)
                        } else {
                            "إضافة اختبار"
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "الحضور والجدول والاختبارات",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        modifier = Modifier.testTag("tab_attendance_segment")
                    ) {
                        Text("الحضور", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        modifier = Modifier.testTag("tab_timetable_segment")
                    ) {
                        Text("الجدول", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        modifier = Modifier.testTag("tab_exams_segment")
                    ) {
                        Text("الاختبارات", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    0 -> AttendanceTabContent(
                        uiState = uiState,
                        onSetAttendance = onSetAttendance,
                        onMarkAllPresent = onMarkAllPresent
                    )
                    1 -> TimetableTabContent(
                        uiState = uiState,
                        onDeleteSlot = { pendingDeleteSlot = it }
                    )
                    else -> ExamsTabContent(
                        uiState = uiState,
                        onToggleCompleted = onToggleExamCompleted,
                        onDeleteExam = { pendingDeleteExam = it }
                    )
                }
            }
        }
    }

    if (showAddSlotDialog) {
        AddScheduleSlotDialog(
            classes = uiState.classes,
            teachers = uiState.teachers,
            onDismiss = { showAddSlotDialog = false },
            onSave = { schoolClass, day, period, timeRange, subject, teacher, room ->
                onSaveScheduleSlot(null, schoolClass, day, period, timeRange, subject, teacher, room)
                showAddSlotDialog = false
            }
        )
    }

    if (showAddExamDialog) {
        AddExamDialog(
            classes = uiState.classes,
            onDismiss = { showAddExamDialog = false },
            onSave = { schoolClass, subject, title, dateLabel, timeRange, room ->
                onSaveExam(schoolClass, subject, title, dateLabel, timeRange, room)
                showAddExamDialog = false
            }
        )
    }

    pendingDeleteSlot?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف الحصة",
            message = "هل تريد حذف حصة \"${target.subject}\" (${target.dayOfWeek} - الحصة ${target.periodNumber})؟",
            onConfirm = {
                onDeleteScheduleSlot(target)
                pendingDeleteSlot = null
            },
            onDismiss = { pendingDeleteSlot = null }
        )
    }

    pendingDeleteExam?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف الاختبار",
            message = "هل تريد حذف اختبار \"${target.title}\"؟",
            onConfirm = {
                onDeleteExam(target)
                pendingDeleteExam = null
            },
            onDismiss = { pendingDeleteExam = null }
        )
    }
}

@Composable
private fun AttendanceTabContent(
    uiState: SchoolUiState,
    onSetAttendance: (StudentEntity, String, AttendanceStatus) -> Unit,
    onMarkAllPresent: (List<StudentEntity>, String) -> Unit
) {
    val dateOptions = remember {
        listOf(
            SchoolRepository.currentDateIso(0),
            SchoolRepository.currentDateIso(-1),
            SchoolRepository.currentDateIso(-2)
        )
    }
    var selectedDateIso by remember { mutableStateOf(dateOptions.first()) }
    var selectedClassId by remember { mutableStateOf<Long?>(null) }

    val filteredStudents = remember(uiState.students, selectedClassId) {
        uiState.students.filter { selectedClassId == null || it.classId == selectedClassId }
    }

    val attendanceMap = remember(uiState.attendanceRecords, selectedDateIso) {
        uiState.attendanceMapForDate(selectedDateIso)
    }

    val presentCount = filteredStudents.count { attendanceMap[it.id] == AttendanceStatus.PRESENT }
    val lateCount = filteredStudents.count { attendanceMap[it.id] == AttendanceStatus.LATE }
    val absentCount = filteredStudents.count { attendanceMap[it.id] == AttendanceStatus.ABSENT }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dateOptions) { dateIso ->
                FilterChip(
                    selected = selectedDateIso == dateIso,
                    onClick = { selectedDateIso = dateIso },
                    label = { Text(SchoolRepository.formatDateArabicLabel(dateIso)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedClassId == null,
                    onClick = { selectedClassId = null },
                    label = { Text("كل الفصول") }
                )
            }
            items(uiState.classes, key = { it.id }) { schoolClass ->
                FilterChip(
                    selected = selectedClassId == schoolClass.id,
                    onClick = { selectedClassId = schoolClass.id },
                    label = { Text(schoolClass.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill("حاضر: $presentCount", PresentGreen, PresentGreenContainer)
                StatusPill("متأخر: $lateCount", LateAmber, LateAmberContainer)
                StatusPill("غائب: $absentCount", AbsentRed, AbsentRedContainer)
            }
            FilledTonalButton(
                onClick = { onMarkAllPresent(filteredStudents, selectedDateIso) },
                enabled = filteredStudents.isNotEmpty(),
                modifier = Modifier.testTag("mark_all_present_button")
            ) {
                Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تحضير الكل")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredStudents.isEmpty()) {
            EmptyStateCard(
                title = "لا يوجد طلاب في هذا الفصل",
                subtitle = "اختر فصلاً آخر أو أضف طلاباً من شاشة الطلاب."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredStudents, key = { it.id }) { student ->
                    val status = attendanceMap[student.id]
                    AttendanceStudentCard(
                        student = student,
                        currentStatus = status,
                        onSelectStatus = { newStatus ->
                            onSetAttendance(student, selectedDateIso, newStatus)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceStudentCard(
    student: StudentEntity,
    currentStatus: AttendanceStatus?,
    onSelectStatus: (AttendanceStatus) -> Unit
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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarBadge(name = student.fullName, sizeDp = 40)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${student.className} • ${student.studentCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttendancePillButton(
                    label = "حاضر",
                    selected = currentStatus == AttendanceStatus.PRESENT,
                    activeColor = PresentGreen,
                    activeContainer = PresentGreenContainer,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(AttendanceStatus.PRESENT) }
                )
                AttendancePillButton(
                    label = "متأخر",
                    selected = currentStatus == AttendanceStatus.LATE,
                    activeColor = LateAmber,
                    activeContainer = LateAmberContainer,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(AttendanceStatus.LATE) }
                )
                AttendancePillButton(
                    label = "غائب",
                    selected = currentStatus == AttendanceStatus.ABSENT,
                    activeColor = AbsentRed,
                    activeContainer = AbsentRedContainer,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectStatus(AttendanceStatus.ABSENT) }
                )
            }
        }
    }
}

@Composable
private fun AttendancePillButton(
    label: String,
    selected: Boolean,
    activeColor: Color,
    activeContainer: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) activeColor else activeContainer.copy(alpha = 0.45f),
            contentColor = if (selected) Color.White else activeColor
        ),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (selected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TimetableTabContent(
    uiState: SchoolUiState,
    onDeleteSlot: (ScheduleSlotEntity) -> Unit
) {
    val days = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس")
    var selectedDay by remember { mutableStateOf(days.first()) }
    var selectedClassId by remember { mutableStateOf<Long?>(uiState.classes.firstOrNull()?.id) }

    LaunchedEffect(uiState.classes) {
        if (selectedClassId == null && uiState.classes.isNotEmpty()) {
            selectedClassId = uiState.classes.first().id
        }
    }

    val filteredSlots = remember(uiState.scheduleSlots, selectedDay, selectedClassId) {
        uiState.scheduleSlots
            .filter { slot ->
                slot.dayOfWeek == selectedDay &&
                    (selectedClassId == null || slot.classId == selectedClassId)
            }
            .sortedBy { it.periodNumber }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(days) { day ->
                FilterChip(
                    selected = selectedDay == day,
                    onClick = { selectedDay = day },
                    label = { Text(day) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedClassId == null,
                    onClick = { selectedClassId = null },
                    label = { Text("الكل") }
                )
            }
            items(uiState.classes, key = { it.id }) { schoolClass ->
                FilterChip(
                    selected = selectedClassId == schoolClass.id,
                    onClick = { selectedClassId = schoolClass.id },
                    label = { Text(schoolClass.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredSlots.isEmpty()) {
            EmptyStateCard(
                title = "لا توجد حصص مجدولة ليوم $selectedDay",
                subtitle = "اضغط على زر + لإضافة حصة دراسية جديدة لهذا اليوم."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(filteredSlots, key = { _, slot -> slot.id }) { index, slot ->
                    ScheduleSlotCard(
                        slot = slot,
                        isFirst = index == 0,
                        isLast = index == filteredSlots.lastIndex,
                        onDelete = { onDeleteSlot(slot) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleSlotCard(
    slot: ScheduleSlotEntity,
    isFirst: Boolean,
    isLast: Boolean,
    onDelete: () -> Unit
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val nodeColor = MaterialTheme.colorScheme.primary
    val innerNodeColor = MaterialTheme.colorScheme.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier
                .width(24.dp)
                .fillMaxHeight()
        ) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            if (!isFirst) {
                drawLine(
                    color = lineColor,
                    start = Offset(centerX, 0f),
                    end = Offset(centerX, centerY),
                    strokeWidth = 2.dp.toPx()
                )
            }
            if (!isLast) {
                drawLine(
                    color = lineColor,
                    start = Offset(centerX, centerY),
                    end = Offset(centerX, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
            drawCircle(
                color = nodeColor,
                radius = 6.dp.toPx(),
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = innerNodeColor,
                radius = 2.5.dp.toPx(),
                center = Offset(centerX, centerY)
            )
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 5.dp),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPrimaryContainer,
                    modifier = Modifier.size(54.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "حصة",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary
                        )
                        Text(
                            text = "${slot.periodNumber}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = slot.subject,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(
                            text = slot.className,
                            contentColor = EmeraldPrimary,
                            containerColor = EmeraldPrimaryContainer
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = slot.timeRange,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.MeetingRoom,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "قاعة ${slot.roomNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = slot.teacherName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "حذف الحصة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddScheduleSlotDialog(
    classes: List<SchoolClassEntity>,
    teachers: List<TeacherEntity>,
    onDismiss: () -> Unit,
    onSave: (SchoolClassEntity, String, Int, String, String, String, String) -> Unit
) {
    val days = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس")
    var selectedClass by remember { mutableStateOf(classes.firstOrNull()) }
    var selectedDay by remember { mutableStateOf(days.first()) }
    var periodText by remember { mutableStateOf("1") }
    var timeRange by remember { mutableStateOf("07:30 - 08:15") }
    var subject by remember { mutableStateOf(teachers.firstOrNull()?.subject ?: "الرياضيات") }
    var teacherName by remember { mutableStateOf(teachers.firstOrNull()?.fullName ?: "") }
    var roomNumber by remember { mutableStateOf(classes.firstOrNull()?.roomNumber ?: "١٠١") }
    var classDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة حصة للجدول", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (classes.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = classDropdownExpanded,
                        onExpandedChange = { classDropdownExpanded = !classDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedClass?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("الفصل الدراسي") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = classDropdownExpanded,
                            onDismissRequest = { classDropdownExpanded = false }
                        ) {
                            classes.forEach { schoolClass ->
                                DropdownMenuItem(
                                    text = { Text(schoolClass.name) },
                                    onClick = {
                                        selectedClass = schoolClass
                                        roomNumber = schoolClass.roomNumber
                                        classDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(days) { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(day) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = periodText,
                        onValueChange = { periodText = it },
                        label = { Text("رقم الحصة") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = roomNumber,
                        onValueChange = { roomNumber = it },
                        label = { Text("القاعة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = timeRange,
                    onValueChange = { timeRange = it },
                    label = { Text("الوقت (مثال: 07:30 - 08:15)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("المادة الدراسية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("اسم المعلم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val targetClass = selectedClass
            val periodNum = periodText.toIntOrNull()
            Button(
                onClick = {
                    if (targetClass != null && periodNum != null) {
                        onSave(targetClass, selectedDay, periodNum, timeRange, subject, teacherName, roomNumber)
                    }
                },
                enabled = targetClass != null && periodNum != null && subject.isNotBlank() && teacherName.isNotBlank(),
                modifier = Modifier.testTag("save_schedule_slot_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun ExamsTabContent(
    uiState: SchoolUiState,
    onToggleCompleted: (ExamScheduleEntity) -> Unit,
    onDeleteExam: (ExamScheduleEntity) -> Unit
) {
    var selectedClassId by remember { mutableStateOf<Long?>(null) }

    val filteredExams = remember(uiState.examSchedules, selectedClassId) {
        uiState.examSchedules.filter { selectedClassId == null || it.classId == selectedClassId }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedClassId == null,
                    onClick = { selectedClassId = null },
                    label = { Text("جميع الفصول (${uiState.examSchedules.size})") }
                )
            }
            items(uiState.classes, key = { it.id }) { schoolClass ->
                FilterChip(
                    selected = selectedClassId == schoolClass.id,
                    onClick = { selectedClassId = schoolClass.id },
                    label = { Text(schoolClass.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredExams.isEmpty()) {
            EmptyStateCard(
                title = "لا توجد اختبارات مجدولة",
                subtitle = "اضغط على زر + لجدولة اختبار قادم أو موعد تسليم مشروع."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredExams, key = { it.id }) { exam ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (exam.isCompleted) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = exam.isCompleted,
                                onCheckedChange = { onToggleCompleted(exam) }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(
                                        text = exam.subject,
                                        contentColor = GoldSecondary,
                                        containerColor = GoldSecondaryContainer
                                    )
                                    StatusPill(
                                        text = exam.className,
                                        contentColor = EmeraldPrimary,
                                        containerColor = EmeraldPrimaryContainer
                                    )
                                }
                                Text(
                                    text = exam.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (exam.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${exam.examDateLabel} • ${exam.timeRange} • قاعة ${exam.roomNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteExam(exam) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "حذف الاختبار",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExamDialog(
    classes: List<SchoolClassEntity>,
    onDismiss: () -> Unit,
    onSave: (SchoolClassEntity, String, String, String, String, String) -> Unit
) {
    var selectedClass by remember { mutableStateOf(classes.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("الرياضيات") }
    var title by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf("الأحد القادم") }
    var timeRange by remember { mutableStateOf("08:00 - 09:00") }
    var roomNumber by remember { mutableStateOf(classes.firstOrNull()?.roomNumber ?: "١٠١") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("جدولة اختبار قادم") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (classes.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedClass?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("الفصل الدراسي") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            classes.forEach { schoolClass ->
                                DropdownMenuItem(
                                    text = { Text(schoolClass.name) },
                                    onClick = {
                                        selectedClass = schoolClass
                                        roomNumber = schoolClass.roomNumber
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("المادة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الاختبار / المهمة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text("الموعد / اليوم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timeRange,
                        onValueChange = { timeRange = it },
                        label = { Text("الوقت") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = roomNumber,
                        onValueChange = { roomNumber = it },
                        label = { Text("القاعة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            val cls = selectedClass
            Button(
                onClick = {
                    if (cls != null) {
                        onSave(cls, subject, title, dateLabel, timeRange, roomNumber)
                    }
                },
                enabled = cls != null && subject.isNotBlank() && title.isNotBlank()
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
