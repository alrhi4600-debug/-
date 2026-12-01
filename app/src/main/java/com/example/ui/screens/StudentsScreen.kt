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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.example.data.AttendanceStatus
import com.example.data.FeeRecordEntity
import com.example.data.GradeEntity
import com.example.data.SchoolClassEntity
import com.example.data.StudentEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SearchPillField
import com.example.ui.components.StatusPill
import com.example.ui.components.gradeEvaluationLabel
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
import java.util.Locale

private enum class StudentSortMode(val labelAr: String) {
    DEFAULT("الافتراضي"),
    ALPHABETICAL("أبجدي أ-ي"),
    HIGHEST_AVG("الأعلى معدلاً")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    uiState: SchoolUiState,
    emblemResId: Int = R.drawable.img_yemeni_eagle_crest,
    onSaveStudent: (
        existing: StudentEntity?,
        fullName: String,
        studentCode: String,
        schoolClass: SchoolClassEntity,
        guardianName: String,
        guardianPhone: String,
        notes: String
    ) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onSaveGrade: (
        existing: GradeEntity?,
        studentId: Long,
        subject: String,
        score: Double,
        termLabel: String
    ) -> Unit,
    onDeleteGrade: (GradeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedClassId by remember { mutableStateOf<Long?>(null) }
    var sortMode by remember { mutableStateOf(StudentSortMode.DEFAULT) }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showStudentDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var pendingDeleteStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val filteredStudents = remember(uiState.students, uiState.studentAverageMap, searchQuery, selectedClassId, sortMode) {
        val base = uiState.students.filter { student ->
            val matchesClass = selectedClassId == null || student.classId == selectedClassId
            val query = searchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                student.fullName.contains(query, ignoreCase = true) ||
                student.studentCode.contains(query, ignoreCase = true) ||
                student.guardianName.contains(query, ignoreCase = true)
            matchesClass && matchesQuery
        }
        when (sortMode) {
            StudentSortMode.DEFAULT -> base
            StudentSortMode.ALPHABETICAL -> base.sortedBy { it.fullName }
            StudentSortMode.HIGHEST_AVG -> base.sortedByDescending { uiState.studentAverageMap[it.id] ?: -1.0 }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (selectedSubTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingStudent = null
                        showStudentDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_student_fab")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.action_add_student)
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
                    text = "الطلاب ونتائج الفصل الدراسي",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButton(
                        selected = selectedSubTab == 0,
                        onClick = { selectedSubTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_students_list_segment")
                    ) {
                        Text("قائمة الطلاب")
                    }
                    SegmentedButton(
                        selected = selectedSubTab == 1,
                        onClick = { selectedSubTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_term_results_segment")
                    ) {
                        Text("نتائج الفصل الدراسي")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (selectedSubTab == 1) {
                    TermResultsContent(
                        uiState = uiState,
                        emblemResId = emblemResId,
                        onSelectStudent = { selectedStudent = it }
                    )
                } else {
                    SearchPillField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "ابحث بالاسم، الرقم الأكاديمي، أو ولي الأمر...",
                        modifier = Modifier.testTag("student_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedClassId == null,
                                onClick = { selectedClassId = null },
                                label = { Text("الكل (${uiState.students.size})") }
                            )
                        }
                        items(uiState.classes, key = { it.id }) { schoolClass ->
                            val count = uiState.studentCountForClass(schoolClass.id)
                            FilterChip(
                                selected = selectedClassId == schoolClass.id,
                                onClick = { selectedClassId = schoolClass.id },
                                label = { Text("${schoolClass.name} ($count)") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val filteredAverages = filteredStudents.mapNotNull { st ->
                        uiState.studentAverageMap[st.id]?.takeIf { it > 0.0 }
                    }
                    val listAvg = if (filteredAverages.isEmpty()) 0.0 else filteredAverages.average()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "العدد: ${filteredStudents.size} • المعدل: ${if (listAvg > 0) String.format(Locale.US, "%.1f%%", listAvg) else "—"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudentSortMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = sortMode == mode,
                                    onClick = { sortMode = mode },
                                    label = {
                                        Text(
                                            text = mode.labelAr,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("sort_chip_${mode.name}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredStudents.isEmpty()) {
                        EmptyStateCard(
                            title = "لا يوجد طلاب مطابقون",
                            subtitle = if (uiState.students.isEmpty()) {
                                "اضغط على زر الإضافة لتسجيل أول طالب في مدرسة جعفر."
                            } else {
                                "جرّب تعديل كلمات البحث أو تغيير تصفية الفصل الدراسي."
                            }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredStudents, key = { it.id }) { student ->
                                val avg = uiState.studentAverageMap[student.id] ?: 0.0
                                val todayStatus = uiState.todayAttendanceByStudent[student.id]
                                val behaviorPoints = uiState.behaviorScoreForStudent(student.id)
                                StudentRowCard(
                                    student = student,
                                    averageGrade = avg,
                                    todayStatus = todayStatus,
                                    behaviorPoints = behaviorPoints,
                                    onClick = { selectedStudent = student }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Student Detail & Grades Bottom Sheet
    val currentDetailStudent = selectedStudent?.let { sel ->
        uiState.students.find { it.id == sel.id }
    }
    if (currentDetailStudent != null) {
        val studentGrades = uiState.grades.filter { it.studentId == currentDetailStudent.id }
        val studentAttendance = uiState.attendanceRecords.filter { it.studentId == currentDetailStudent.id }
        val studentFees = uiState.feeRecords.filter { it.studentId == currentDetailStudent.id }
        val behaviorScore = uiState.behaviorScoreForStudent(currentDetailStudent.id)
        StudentDetailBottomSheet(
            student = currentDetailStudent,
            grades = studentGrades,
            presentCount = studentAttendance.count { it.status == AttendanceStatus.PRESENT.name },
            lateCount = studentAttendance.count { it.status == AttendanceStatus.LATE.name },
            absentCount = studentAttendance.count { it.status == AttendanceStatus.ABSENT.name },
            behaviorScore = behaviorScore,
            feeRecords = studentFees,
            onDismiss = { selectedStudent = null },
            onEditStudent = {
                editingStudent = currentDetailStudent
                showStudentDialog = true
            },
            onDeleteStudent = {
                pendingDeleteStudent = currentDetailStudent
            },
            onSaveGrade = onSaveGrade,
            onDeleteGrade = onDeleteGrade
        )
    }

    if (showStudentDialog) {
        AddEditStudentDialog(
            existing = editingStudent,
            classes = uiState.classes,
            onDismiss = { showStudentDialog = false },
            onSave = { name, code, schoolClass, guardian, phone, notes ->
                onSaveStudent(editingStudent, name, code, schoolClass, guardian, phone, notes)
                showStudentDialog = false
            }
        )
    }

    pendingDeleteStudent?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف سجل الطالب",
            message = "سيتم حذف الطالب \"${target.fullName}\" مع جميع درجاته وسجل حضوره نهائياً.",
            onConfirm = {
                onDeleteStudent(target)
                pendingDeleteStudent = null
                selectedStudent = null
            },
            onDismiss = { pendingDeleteStudent = null }
        )
    }
}

@Composable
private fun StudentRowCard(
    student: StudentEntity,
    averageGrade: Double,
    todayStatus: AttendanceStatus?,
    behaviorPoints: Int,
    onClick: () -> Unit
) {
    val isHonor = averageGrade >= 90.0
    val avgColors = when {
        averageGrade >= 90.0 -> PresentGreen to PresentGreenContainer
        averageGrade >= 80.0 -> EmeraldPrimary to EmeraldPrimaryContainer
        averageGrade >= 60.0 -> GoldSecondary to GoldSecondaryContainer
        averageGrade > 0.0 -> AbsentRed to AbsentRedContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_card_${student.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isHonor) GoldSecondary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarBadge(name = student.fullName)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = student.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isHonor) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "طالب متفوق",
                                tint = GoldSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = student.className,
                            contentColor = EmeraldPrimary,
                            containerColor = EmeraldPrimaryContainer
                        )
                        Text(
                            text = student.studentCode,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (behaviorPoints != 0) {
                            StatusPill(
                                text = if (behaviorPoints > 0) "+$behaviorPoints" else "$behaviorPoints",
                                contentColor = if (behaviorPoints > 0) GoldSecondary else AbsentRed,
                                containerColor = if (behaviorPoints > 0) GoldSecondaryContainer else AbsentRedContainer
                            )
                        }
                    }
                    if (student.guardianName.isNotBlank()) {
                        Text(
                            text = "ولي الأمر: ${student.guardianName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val avgFormatted = if (averageGrade > 0) {
                        String.format(Locale.US, "%.1f%%", averageGrade)
                    } else {
                        "—"
                    }
                    StatusPill(
                        text = avgFormatted,
                        contentColor = avgColors.first,
                        containerColor = avgColors.second
                    )
                    if (todayStatus != null) {
                        val (color, bg) = when (todayStatus) {
                            AttendanceStatus.PRESENT -> PresentGreen to PresentGreenContainer
                            AttendanceStatus.LATE -> LateAmber to LateAmberContainer
                            AttendanceStatus.ABSENT -> AbsentRed to AbsentRedContainer
                        }
                        StatusPill(
                            text = todayStatus.labelAr,
                            contentColor = color,
                            containerColor = bg
                        )
                    }
                }
            }
            if (averageGrade > 0.0) {
                LinearProgressIndicator(
                    progress = { (averageGrade / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = avgColors.first,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun StudentDetailBottomSheet(
    student: StudentEntity,
    grades: List<GradeEntity>,
    presentCount: Int,
    lateCount: Int,
    absentCount: Int,
    behaviorScore: Int,
    feeRecords: List<FeeRecordEntity>,
    onDismiss: () -> Unit,
    onEditStudent: () -> Unit,
    onDeleteStudent: () -> Unit,
    onSaveGrade: (GradeEntity?, Long, String, Double, String) -> Unit,
    onDeleteGrade: (GradeEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showGradeDialog by remember { mutableStateOf(false) }
    var editingGrade by remember { mutableStateOf<GradeEntity?>(null) }

    val average = if (grades.isEmpty()) 0.0 else grades.map { it.score }.average()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarBadge(name = student.fullName, sizeDp = 56)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${student.className} • الرقم: ${student.studentCode}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onEditStudent,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "تعديل بيانات الطالب")
                }
                IconButton(
                    onClick = onDeleteStudent,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "حذف الطالب",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Guardian & Notes Card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ولي الأمر: ${student.guardianName.ifBlank { "غير محدد" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (student.guardianPhone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.Phone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = student.guardianPhone,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    if (student.notes.isNotBlank()) {
                        Text(
                            text = "ملاحظات: ${student.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Attendance, Behavior & Fees Summary
            val totalFeeRemaining = feeRecords.sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0.0) }
            val feeText = when {
                feeRecords.isEmpty() -> "الرسوم: غير مسجلة"
                totalFeeRemaining <= 0.0 -> "الرسوم: مسددة بالكامل"
                else -> "الرسوم: متبقي ${totalFeeRemaining.toInt()} ر.س"
            }
            val feeColors = when {
                feeRecords.isEmpty() -> EmeraldPrimary to EmeraldPrimaryContainer
                totalFeeRemaining <= 0.0 -> PresentGreen to PresentGreenContainer
                else -> LateAmber to LateAmberContainer
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill("حضور: $presentCount", PresentGreen, PresentGreenContainer)
                StatusPill("تأخر: $lateCount", LateAmber, LateAmberContainer)
                StatusPill("غياب: $absentCount", AbsentRed, AbsentRedContainer)
                StatusPill(
                    text = "السلوك: ${if (behaviorScore >= 0) "+$behaviorScore" else "$behaviorScore"} نقطة",
                    contentColor = if (behaviorScore >= 0) GoldSecondary else AbsentRed,
                    containerColor = if (behaviorScore >= 0) GoldSecondaryContainer else AbsentRedContainer
                )
                StatusPill(
                    text = feeText,
                    contentColor = feeColors.first,
                    containerColor = feeColors.second
                )
            }

            HorizontalDivider()

            // Grades Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الدرجات والتقييمات",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (grades.isNotEmpty()) {
                        Text(
                            text = "المعدل: ${String.format(Locale.US, "%.1f", average)}% (${gradeEvaluationLabel(average)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        editingGrade = null
                        showGradeDialog = true
                    },
                    modifier = Modifier.testTag("add_grade_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_grade))
                }
            }

            if (grades.isEmpty()) {
                Text(
                    text = "لم تُسجّل درجات لهذا الطالب بعد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                grades.forEach { grade ->
                    Card(
                        onClick = {
                            editingGrade = grade
                            showGradeDialog = true
                        },
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = grade.subject,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = grade.termLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${grade.score.toInt()}/100",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { onDeleteGrade(grade) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "حذف الدرجة",
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (grade.score / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (grade.score >= 85) PresentGreen else GoldSecondary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGradeDialog) {
        AddEditGradeDialog(
            existing = editingGrade,
            onDismiss = { showGradeDialog = false },
            onSave = { subject, score, term ->
                onSaveGrade(editingGrade, student.id, subject, score, term)
                showGradeDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditStudentDialog(
    existing: StudentEntity?,
    classes: List<SchoolClassEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, SchoolClassEntity, String, String, String) -> Unit
) {
    var fullName by remember { mutableStateOf(existing?.fullName ?: "") }
    var studentCode by remember {
        mutableStateOf(existing?.studentCode ?: "JF-${(1000..9999).random()}")
    }
    var selectedClass by remember {
        mutableStateOf(
            classes.find { it.id == existing?.classId } ?: classes.firstOrNull()
        )
    }
    var guardianName by remember { mutableStateOf(existing?.guardianName ?: "") }
    var guardianPhone by remember { mutableStateOf(existing?.guardianPhone ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "تسجيل طالب جديد" else "تعديل بيانات الطالب",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("الاسم الكامل للطالب *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_name_input")
                )
                OutlinedTextField(
                    value = studentCode,
                    onValueChange = { studentCode = it },
                    label = { Text("الرقم الأكاديمي *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (classes.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedClass?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("الفصل الدراسي *") },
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
                                    text = { Text("${schoolClass.name} (${schoolClass.gradeLevel})") },
                                    onClick = {
                                        selectedClass = schoolClass
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = guardianName,
                    onValueChange = { guardianName = it },
                    label = { Text("اسم ولي الأمر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    label = { Text("رقم جوال ولي الأمر") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val targetClass = selectedClass
            Button(
                onClick = {
                    if (targetClass != null) {
                        onSave(fullName, studentCode, targetClass, guardianName, guardianPhone, notes)
                    }
                },
                enabled = fullName.isNotBlank() && studentCode.isNotBlank() && targetClass != null,
                modifier = Modifier.testTag("save_student_button")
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
private fun AddEditGradeDialog(
    existing: GradeEntity?,
    onDismiss: () -> Unit,
    onSave: (subject: String, score: Double, termLabel: String) -> Unit
) {
    var subject by remember { mutableStateOf(existing?.subject ?: "الرياضيات") }
    var scoreText by remember { mutableStateOf(existing?.score?.toInt()?.toString() ?: "") }
    var termLabel by remember { mutableStateOf(existing?.termLabel ?: "اختبار منتصف الفصل") }
    val quickSubjects = listOf("الرياضيات", "اللغة العربية", "العلوم", "اللغة الإنجليزية", "التربية الإسلامية")

    val parsedScore = scoreText.toDoubleOrNull()
    val isValidScore = parsedScore != null && parsedScore in 0.0..100.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "إضافة درجة جديدة" else "تعديل الدرجة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickSubjects) { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(s) }
                        )
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("المادة الدراسية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it },
                    label = { Text("الدرجة (من 100)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = scoreText.isNotBlank() && !isValidScore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grade_score_input")
                )
                OutlinedTextField(
                    value = termLabel,
                    onValueChange = { termLabel = it },
                    label = { Text("نوع التقييم / الفصل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedScore != null) {
                        onSave(subject, parsedScore, termLabel)
                    }
                },
                enabled = subject.isNotBlank() && isValidScore,
                modifier = Modifier.testTag("save_grade_button")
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
