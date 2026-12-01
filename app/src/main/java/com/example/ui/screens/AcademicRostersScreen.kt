package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceStatus
import com.example.data.GradeEntity
import com.example.data.StudentEntity
import com.example.ui.SchoolUiState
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

private enum class RosterSortField {
    DEFAULT,
    NAME,
    AVERAGE,
    ABSENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicRostersScreen(
    uiState: SchoolUiState,
    emblemResId: Int = R.drawable.img_yemeni_eagle_crest,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var rosterType by remember { mutableIntStateOf(0) } // 0 = الطلاب, 1 = الدرجات, 2 = الحضور
    var selectedClassId by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var sortField by remember { mutableStateOf(RosterSortField.DEFAULT) }
    var sortAscending by remember { mutableStateOf(true) }
    var quickRosterFilter by remember { mutableIntStateOf(0) } // 0=الكل, 1=المتفوقون/الحاضرون, 2=يحتاج متابعة/الغائبون

    val filteredStudents = remember(
        uiState.students,
        uiState.grades,
        uiState.attendanceRecords,
        uiState.studentAverageMap,
        uiState.todayAttendanceByStudent,
        selectedClassId,
        searchQuery,
        rosterType,
        quickRosterFilter,
        sortField,
        sortAscending
    ) {
        val q = searchQuery.trim()
        val base = uiState.students.filter { student ->
            val matchesClass = selectedClassId == null || student.classId == selectedClassId
            val matchesQuery = q.isEmpty() ||
                student.fullName.contains(q, ignoreCase = true) ||
                student.studentCode.contains(q, ignoreCase = true)
            val matchesQuick = when {
                rosterType == 1 && quickRosterFilter == 1 -> (uiState.studentAverageMap[student.id] ?: 0.0) >= 90.0
                rosterType == 1 && quickRosterFilter == 2 -> {
                    val avg = uiState.studentAverageMap[student.id]
                    avg != null && avg < 60.0
                }
                rosterType == 2 && quickRosterFilter == 1 -> uiState.todayAttendanceByStudent[student.id] == AttendanceStatus.PRESENT
                rosterType == 2 && quickRosterFilter == 2 -> {
                    val st = uiState.todayAttendanceByStudent[student.id]
                    st == AttendanceStatus.ABSENT || st == AttendanceStatus.LATE
                }
                else -> true
            }
            matchesClass && matchesQuery && matchesQuick
        }

        when (sortField) {
            RosterSortField.DEFAULT -> base
            RosterSortField.NAME -> if (sortAscending) base.sortedBy { it.fullName } else base.sortedByDescending { it.fullName }
            RosterSortField.AVERAGE -> {
                if (sortAscending) base.sortedBy { uiState.studentAverageMap[it.id] ?: 0.0 }
                else base.sortedByDescending { uiState.studentAverageMap[it.id] ?: 0.0 }
            }
            RosterSortField.ABSENT -> {
                val absentCounts = uiState.attendanceRecords
                    .filter { it.status == AttendanceStatus.ABSENT.name }
                    .groupingBy { it.studentId }
                    .eachCount()
                if (sortAscending) base.sortedBy { absentCounts[it.id] ?: 0 }
                else base.sortedByDescending { absentCounts[it.id] ?: 0 }
            }
        }
    }

    val selectedClassName = remember(uiState.classes, selectedClassId) {
        uiState.classes.find { it.id == selectedClassId }?.name ?: "جميع الفصول"
    }

    val allSubjects = remember(uiState.grades) {
        val distinct = uiState.grades.map { it.subject }.distinct()
        if (distinct.isNotEmpty()) distinct else listOf("الرياضيات", "اللغة العربية", "العلوم")
    }

    fun toggleSort(target: RosterSortField, defaultAsc: Boolean = true) {
        if (sortField == target) {
            sortAscending = !sortAscending
        } else {
            sortField = target
            sortAscending = defaultAsc
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, GoldSecondary.copy(alpha = 0.8f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Image(
                            painter = painterResource(id = emblemResId),
                            contentDescription = "شعار المدرسة",
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column {
                        Text(
                            text = "الكشوفات الدراسية",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "الجمهورية اليمنية • مدرسة جعفر",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                FilledTonalButton(
                    onClick = {
                        val reportText = buildRosterShareText(
                            rosterType = rosterType,
                            className = selectedClassName,
                            students = filteredStudents,
                            grades = uiState.grades,
                            subjects = allSubjects,
                            uiState = uiState
                        )
                        sharePlainText(context, "كشف $selectedClassName - مدرسة جعفر", reportText)
                    },
                    enabled = filteredStudents.isNotEmpty(),
                    modifier = Modifier.testTag("share_roster_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة الكشف")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = rosterType == 0,
                    onClick = {
                        rosterType = 0
                        quickRosterFilter = 0
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("roster_tab_students")
                ) {
                    Text("كشف الطلاب", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = rosterType == 1,
                    onClick = {
                        rosterType = 1
                        quickRosterFilter = 0
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("roster_tab_grades")
                ) {
                    Text("كشف الدرجات", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = rosterType == 2,
                    onClick = {
                        rosterType = 2
                        quickRosterFilter = 0
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("roster_tab_attendance")
                ) {
                    Text("كشف الحضور", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SearchPillField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "ابحث في الكشف بالاسم أو الرقم الأكاديمي...",
                modifier = Modifier.testTag("roster_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedClassId == null,
                        onClick = { selectedClassId = null },
                        label = { Text("جميع الفصول (${uiState.students.size})") }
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

            if (rosterType != 0) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = quickRosterFilter == 0,
                            onClick = { quickRosterFilter = 0 },
                            label = { Text("عرض الكل") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = quickRosterFilter == 1,
                            onClick = { quickRosterFilter = if (quickRosterFilter == 1) 0 else 1 },
                            label = { Text(if (rosterType == 1) "المتفوقون (≥ 90%)" else "الحاضرون اليوم") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = quickRosterFilter == 2,
                            onClick = { quickRosterFilter = if (quickRosterFilter == 2) 0 else 2 },
                            label = { Text(if (rosterType == 1) "يحتاج متابعة (< 60%)" else "غائب / متأخر اليوم") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            RosterKpiStrip(
                rosterType = rosterType,
                students = filteredStudents,
                uiState = uiState
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredStudents.isEmpty()) {
                EmptyStateCard(
                    title = "لا توجد سجلات في هذا الكشف",
                    subtitle = "اختر فصلاً آخر أو عدّل معايير التصفية لعرض الكشوفات الدراسية."
                )
            } else {
                when (rosterType) {
                    0 -> StudentRosterTable(
                        className = selectedClassName,
                        students = filteredStudents,
                        sortField = sortField,
                        sortAscending = sortAscending,
                        onToggleSortName = { toggleSort(RosterSortField.NAME, defaultAsc = true) },
                        onRowClick = { inspectingStudent = it }
                    )
                    1 -> GradesRosterTable(
                        className = selectedClassName,
                        students = filteredStudents,
                        grades = uiState.grades,
                        subjects = allSubjects,
                        sortField = sortField,
                        sortAscending = sortAscending,
                        onToggleSortName = { toggleSort(RosterSortField.NAME, defaultAsc = true) },
                        onToggleSortAverage = { toggleSort(RosterSortField.AVERAGE, defaultAsc = false) },
                        onRowClick = { inspectingStudent = it }
                    )
                    else -> AttendanceRosterTable(
                        className = selectedClassName,
                        students = filteredStudents,
                        uiState = uiState,
                        sortField = sortField,
                        sortAscending = sortAscending,
                        onToggleSortName = { toggleSort(RosterSortField.NAME, defaultAsc = true) },
                        onToggleSortAbsent = { toggleSort(RosterSortField.ABSENT, defaultAsc = false) },
                        onRowClick = { inspectingStudent = it }
                    )
                }
            }
        }
    }

    inspectingStudent?.let { student ->
        val studentGrades = uiState.grades.filter { it.studentId == student.id }
        val studentAttendance = uiState.attendanceRecords.filter { it.studentId == student.id }
        val behaviorScore = uiState.behaviorScoreForStudent(student.id)
        StudentTranscriptDialog(
            student = student,
            emblemResId = emblemResId,
            grades = studentGrades,
            presentCount = studentAttendance.count { it.status == AttendanceStatus.PRESENT.name },
            lateCount = studentAttendance.count { it.status == AttendanceStatus.LATE.name },
            absentCount = studentAttendance.count { it.status == AttendanceStatus.ABSENT.name },
            behaviorScore = behaviorScore,
            onShare = {
                val text = buildSingleStudentReportText(
                    student,
                    studentGrades,
                    studentAttendance.size,
                    studentAttendance.count { it.status == AttendanceStatus.PRESENT.name },
                    studentAttendance.count { it.status == AttendanceStatus.LATE.name },
                    studentAttendance.count { it.status == AttendanceStatus.ABSENT.name },
                    behaviorScore
                )
                sharePlainText(context, "كشف الطالب ${student.fullName}", text)
            },
            onDismiss = { inspectingStudent = null }
        )
    }
}

@Composable
private fun RosterKpiStrip(
    rosterType: Int,
    students: List<StudentEntity>,
    uiState: SchoolUiState
) {
    val metrics: List<Triple<String, String, Color>> = when (rosterType) {
        0 -> {
            val classesCount = students.map { it.classId }.distinct().size
            val totalCapacity = uiState.classes.sumOf { it.capacity }.coerceAtLeast(1)
            val occupancyPct = ((uiState.students.size * 100.0) / totalCapacity).toInt().coerceIn(0, 100)
            listOf(
                Triple("إجمالي الطلاب", "${students.size}", EmeraldPrimary),
                Triple("الفصول المشمولة", "$classesCount", GoldSecondary),
                Triple("نسبة الإشغال", "$occupancyPct%", PresentGreen)
            )
        }
        1 -> {
            val avgs = students.mapNotNull { st -> uiState.studentAverageMap[st.id]?.takeIf { it > 0.0 } }
            val avg = if (avgs.isEmpty()) 0.0 else avgs.average()
            val passPct = if (avgs.isEmpty()) 0 else ((avgs.count { it >= 60.0 } * 100.0) / avgs.size).toInt()
            val highest = avgs.maxOrNull() ?: 0.0
            listOf(
                Triple("معدل الكشف", String.format(Locale.US, "%.1f%%", avg), EmeraldPrimary),
                Triple("نسبة النجاح", "$passPct%", PresentGreen),
                Triple("أعلى معدل", String.format(Locale.US, "%.1f%%", highest), GoldSecondary)
            )
        }
        else -> {
            val presentToday = students.count { uiState.todayAttendanceByStudent[it.id] == AttendanceStatus.PRESENT }
            val absentToday = students.count { uiState.todayAttendanceByStudent[it.id] == AttendanceStatus.ABSENT }
            val rate = if (students.isEmpty()) 0 else ((presentToday * 100.0) / students.size).toInt()
            listOf(
                Triple("الحضور اليوم", "$presentToday / ${students.size}", PresentGreen),
                Triple("نسبة الانضباط", "$rate%", EmeraldPrimary),
                Triple("الغياب اليوم", "$absentToday", AbsentRed)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        metrics.forEach { (label, value, color) ->
            Surface(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RosterHeaderMetaBar(
    title: String,
    className: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$title • $className",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        StatusPill(
            text = "السجلات: $count",
            contentColor = EmeraldPrimary,
            containerColor = EmeraldPrimaryContainer
        )
    }
}

@Composable
private fun StudentRosterTable(
    className: String,
    students: List<StudentEntity>,
    sortField: RosterSortField,
    sortAscending: Boolean,
    onToggleSortName: () -> Unit,
    onRowClick: (StudentEntity) -> Unit
) {
    val hScroll = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        RosterHeaderMetaBar(title = "كشف الأسماء", className = className, count = students.size)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                // Header Row (Pinned # + Student Name + Scrollable Columns)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimaryContainer.copy(alpha = 0.6f))
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .width(164.dp)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("م", 32.dp, bold = true, alignCenter = true)
                        SortableHeaderCell(
                            text = "اسم الطالب",
                            width = 124.dp,
                            isSorted = sortField == RosterSortField.NAME,
                            ascending = sortAscending,
                            onClick = onToggleSortName
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(hScroll)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("الرقم", 86.dp, bold = true)
                        TableCell("الفصل", 86.dp, bold = true)
                        TableCell("ولي الأمر", 142.dp, bold = true)
                        TableCell("الجوال", 112.dp, bold = true)
                    }
                }
                HorizontalDivider()
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    itemsIndexed(students, key = { _, s -> s.id }) { index, student ->
                        Surface(
                            onClick = { onRowClick(student) },
                            color = if (index % 2 == 0) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .width(164.dp)
                                        .padding(start = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell("${index + 1}", 32.dp, alignCenter = true)
                                    TableCell(student.fullName, 124.dp, bold = true)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                                )
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(hScroll)
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell(student.studentCode, 86.dp)
                                    TableCell(student.className, 86.dp)
                                    TableCell(student.guardianName.ifBlank { "—" }, 142.dp)
                                    TableCell(student.guardianPhone.ifBlank { "—" }, 112.dp)
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun GradesRosterTable(
    className: String,
    students: List<StudentEntity>,
    grades: List<GradeEntity>,
    subjects: List<String>,
    sortField: RosterSortField,
    sortAscending: Boolean,
    onToggleSortName: () -> Unit,
    onToggleSortAverage: () -> Unit,
    onRowClick: (StudentEntity) -> Unit
) {
    val hScroll = rememberScrollState()
    val visibleStudentIds = remember(students) { students.map { it.id }.toSet() }
    val visibleGrades = remember(grades, visibleStudentIds) { grades.filter { it.studentId in visibleStudentIds } }
    val overallAvg = if (visibleGrades.isEmpty()) 0.0 else visibleGrades.map { it.score }.average()

    Column(modifier = Modifier.fillMaxSize()) {
        RosterHeaderMetaBar(title = "كشف الدرجات", className = className, count = students.size)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimaryContainer.copy(alpha = 0.6f))
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .width(164.dp)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("م", 32.dp, bold = true, alignCenter = true)
                        SortableHeaderCell(
                            text = "اسم الطالب",
                            width = 124.dp,
                            isSorted = sortField == RosterSortField.NAME,
                            ascending = sortAscending,
                            onClick = onToggleSortName
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(hScroll)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        subjects.forEach { subj ->
                            TableCell(subj, 86.dp, bold = true, alignCenter = true)
                        }
                        SortableHeaderCell(
                            text = "المعدل",
                            width = 82.dp,
                            isSorted = sortField == RosterSortField.AVERAGE,
                            ascending = sortAscending,
                            alignCenter = true,
                            onClick = onToggleSortAverage
                        )
                        TableCell("التقدير", 88.dp, bold = true, alignCenter = true)
                    }
                }
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    itemsIndexed(students, key = { _, s -> s.id }) { index, student ->
                        val studentGrades = grades.filter { it.studentId == student.id }
                        val avg = if (studentGrades.isEmpty()) 0.0 else studentGrades.map { it.score }.average()
                        val avgColor = when {
                            studentGrades.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant
                            avg >= 90.0 -> PresentGreen
                            avg >= 80.0 -> EmeraldPrimary
                            avg >= 60.0 -> GoldSecondary
                            else -> AbsentRed
                        }

                        Surface(
                            onClick = { onRowClick(student) },
                            color = if (index % 2 == 0) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .width(164.dp)
                                        .padding(start = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell("${index + 1}", 32.dp, alignCenter = true)
                                    TableCell(student.fullName, 124.dp, bold = true)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                                )
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(hScroll)
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    subjects.forEach { subj ->
                                        val score = studentGrades.firstOrNull { it.subject == subj }?.score
                                        val scoreColor = when {
                                            score == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                            score >= 90.0 -> PresentGreen
                                            score >= 80.0 -> EmeraldPrimary
                                            score >= 60.0 -> MaterialTheme.colorScheme.onSurface
                                            else -> AbsentRed
                                        }
                                        TableCell(
                                            text = if (score != null) "${score.toInt()}" else "—",
                                            width = 86.dp,
                                            bold = score != null && score >= 90.0,
                                            color = scoreColor,
                                            alignCenter = true
                                        )
                                    }
                                    TableCell(
                                        text = if (studentGrades.isNotEmpty()) String.format(Locale.US, "%.1f%%", avg) else "—",
                                        width = 82.dp,
                                        bold = true,
                                        color = avgColor,
                                        alignCenter = true
                                    )
                                    TableCell(
                                        text = if (studentGrades.isNotEmpty()) gradeEvaluationLabel(avg) else "—",
                                        width = 88.dp,
                                        color = avgColor,
                                        alignCenter = true
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }

                // Class Averages Footer Row
                if (students.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GoldSecondaryContainer.copy(alpha = 0.45f))
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .width(164.dp)
                                .padding(start = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableCell("المتوسط العام", 156.dp, bold = true, color = EmeraldPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(hScroll)
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            subjects.forEach { subj ->
                                val scores = visibleGrades.filter { it.subject == subj }.map { it.score }
                                TableCell(
                                    text = if (scores.isNotEmpty()) String.format(Locale.US, "%.1f", scores.average()) else "—",
                                    width = 86.dp,
                                    bold = true,
                                    color = EmeraldPrimary,
                                    alignCenter = true
                                )
                            }
                            TableCell(
                                text = if (visibleGrades.isNotEmpty()) String.format(Locale.US, "%.1f%%", overallAvg) else "—",
                                width = 82.dp,
                                bold = true,
                                color = GoldSecondary,
                                alignCenter = true
                            )
                            TableCell(
                                text = if (visibleGrades.isNotEmpty()) gradeEvaluationLabel(overallAvg) else "—",
                                width = 88.dp,
                                bold = true,
                                color = GoldSecondary,
                                alignCenter = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceRosterTable(
    className: String,
    students: List<StudentEntity>,
    uiState: SchoolUiState,
    sortField: RosterSortField,
    sortAscending: Boolean,
    onToggleSortName: () -> Unit,
    onToggleSortAbsent: () -> Unit,
    onRowClick: (StudentEntity) -> Unit
) {
    val hScroll = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        RosterHeaderMetaBar(title = "كشف الحضور والغياب", className = className, count = students.size)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimaryContainer.copy(alpha = 0.6f))
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .width(164.dp)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("م", 32.dp, bold = true, alignCenter = true)
                        SortableHeaderCell(
                            text = "اسم الطالب",
                            width = 124.dp,
                            isSorted = sortField == RosterSortField.NAME,
                            ascending = sortAscending,
                            onClick = onToggleSortName
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(hScroll)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("الفصل", 82.dp, bold = true)
                        TableCell("حاضر", 62.dp, bold = true, alignCenter = true)
                        TableCell("متأخر", 62.dp, bold = true, alignCenter = true)
                        SortableHeaderCell(
                            text = "غائب",
                            width = 66.dp,
                            isSorted = sortField == RosterSortField.ABSENT,
                            ascending = sortAscending,
                            alignCenter = true,
                            onClick = onToggleSortAbsent
                        )
                        TableCell("حالة اليوم", 96.dp, bold = true, alignCenter = true)
                    }
                }
                HorizontalDivider()
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    itemsIndexed(students, key = { _, s -> s.id }) { index, student ->
                        val records = uiState.attendanceRecords.filter { it.studentId == student.id }
                        val present = records.count { it.status == AttendanceStatus.PRESENT.name }
                        val late = records.count { it.status == AttendanceStatus.LATE.name }
                        val absent = records.count { it.status == AttendanceStatus.ABSENT.name }
                        val todayStatus = uiState.todayAttendanceByStudent[student.id]

                        Surface(
                            onClick = { onRowClick(student) },
                            color = if (index % 2 == 0) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .width(164.dp)
                                        .padding(start = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell("${index + 1}", 32.dp, alignCenter = true)
                                    TableCell(student.fullName, 124.dp, bold = true)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                                )
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(hScroll)
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell(student.className, 82.dp)
                                    TableCell("$present", 62.dp, color = PresentGreen, bold = true, alignCenter = true)
                                    TableCell("$late", 62.dp, color = LateAmber, alignCenter = true)
                                    TableCell("$absent", 66.dp, color = if (absent > 0) AbsentRed else MaterialTheme.colorScheme.onSurfaceVariant, bold = absent > 0, alignCenter = true)
                                    Box(
                                        modifier = Modifier.width(96.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (todayStatus != null) {
                                            val (c, bg) = when (todayStatus) {
                                                AttendanceStatus.PRESENT -> PresentGreen to PresentGreenContainer
                                                AttendanceStatus.LATE -> LateAmber to LateAmberContainer
                                                AttendanceStatus.ABSENT -> AbsentRed to AbsentRedContainer
                                            }
                                            StatusPill(todayStatus.labelAr, c, bg)
                                        } else {
                                            Text("غير مرصود", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SortableHeaderCell(
    text: String,
    width: Dp,
    isSorted: Boolean,
    ascending: Boolean,
    alignCenter: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = if (alignCenter) Arrangement.Center else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (isSorted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isSorted) {
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = if (ascending) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                contentDescription = "فرز",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    width: Dp,
    bold: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
    alignCenter: Boolean = false
) {
    Text(
        text = text,
        style = if (bold) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = if (alignCenter) TextAlign.Center else TextAlign.Start,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun StudentTranscriptDialog(
    student: StudentEntity,
    emblemResId: Int,
    grades: List<GradeEntity>,
    presentCount: Int,
    lateCount: Int,
    absentCount: Int,
    behaviorScore: Int,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val average = if (grades.isEmpty()) 0.0 else grades.map { it.score }.average()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, GoldSecondary.copy(alpha = 0.8f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Image(
                        painter = painterResource(id = emblemResId),
                        contentDescription = "شعار المدرسة",
                        contentScale = ContentScale.Crop
                    )
                }
                Column {
                    Text("كشف درجات الطالب", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${student.fullName} • ${student.className}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "الرقم الأكاديمي: ${student.studentCode} • ولي الأمر: ${student.guardianName.ifBlank { "—" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill("حاضر: $presentCount", PresentGreen, PresentGreenContainer)
                    StatusPill("متأخر: $lateCount", LateAmber, LateAmberContainer)
                    StatusPill("غائب: $absentCount", AbsentRed, AbsentRedContainer)
                }
                StatusPill(
                    text = "نقاط السلوك: ${if (behaviorScore >= 0) "+$behaviorScore" else "$behaviorScore"}",
                    contentColor = if (behaviorScore >= 0) GoldSecondary else AbsentRed,
                    containerColor = if (behaviorScore >= 0) GoldSecondaryContainer else AbsentRedContainer
                )
                HorizontalDivider()
                if (grades.isEmpty()) {
                    Text("لا توجد درجات مسجلة بعد.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    grades.forEach { g ->
                        val barColor = when {
                            g.score >= 90.0 -> PresentGreen
                            g.score >= 80.0 -> EmeraldPrimary
                            g.score >= 60.0 -> GoldSecondary
                            else -> AbsentRed
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(g.subject, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "${g.score.toInt()}/100",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = barColor
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (g.score / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = barColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("المعدل النهائي", style = MaterialTheme.typography.titleSmall)
                        StatusPill(
                            text = "${String.format(Locale.US, "%.1f%%", average)} (${gradeEvaluationLabel(average)})",
                            contentColor = GoldSecondary,
                            containerColor = GoldSecondaryContainer
                        )
                    }
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onShare) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مشاركة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

private fun buildRosterShareText(
    rosterType: Int,
    className: String,
    students: List<StudentEntity>,
    grades: List<GradeEntity>,
    subjects: List<String>,
    uiState: SchoolUiState
): String = buildString {
    val title = when (rosterType) {
        0 -> "كشف أسماء الطلاب"
        1 -> "كشف الدرجات والمواد"
        else -> "كشف الحضور والغياب"
    }
    appendLine("مدرسة جعفر — $title ($className)")
    appendLine("================================")
    students.forEachIndexed { idx, student ->
        when (rosterType) {
            0 -> {
                appendLine("${idx + 1}. ${student.fullName} | ${student.studentCode} | ${student.className} | ولي الأمر: ${student.guardianName} (${student.guardianPhone})")
            }
            1 -> {
                val sg = grades.filter { it.studentId == student.id }
                val avg = if (sg.isEmpty()) 0.0 else sg.map { it.score }.average()
                val subjectScores = subjects.joinToString("، ") { subj ->
                    val s = sg.firstOrNull { it.subject == subj }?.score
                    "$subj: ${s?.toInt()?.toString() ?: "—"}"
                }
                appendLine("${idx + 1}. ${student.fullName} ($subjectScores) — المعدل: ${String.format(Locale.US, "%.1f%%", avg)}")
            }
            else -> {
                val records = uiState.attendanceRecords.filter { it.studentId == student.id }
                val p = records.count { it.status == AttendanceStatus.PRESENT.name }
                val l = records.count { it.status == AttendanceStatus.LATE.name }
                val a = records.count { it.status == AttendanceStatus.ABSENT.name }
                appendLine("${idx + 1}. ${student.fullName} | حاضر: $p | متأخر: $l | غائب: $a")
            }
        }
    }
}

private fun buildSingleStudentReportText(
    student: StudentEntity,
    grades: List<GradeEntity>,
    totalDays: Int,
    presentCount: Int,
    lateCount: Int,
    absentCount: Int,
    behaviorScore: Int
): String = buildString {
    appendLine("مدرسة جعفر — كشف درجات الطالب")
    appendLine("الاسم: ${student.fullName} (${student.studentCode})")
    appendLine("الفصل: ${student.className}")
    appendLine("الحضور ($totalDays أيام): حاضر $presentCount | متأخر $lateCount | غائب $absentCount")
    appendLine("نقاط السلوك: ${if (behaviorScore >= 0) "+$behaviorScore" else "$behaviorScore"}")
    appendLine("----------------")
    grades.forEach {
        appendLine("${it.subject}: ${it.score.toInt()}/100")
    }
    if (grades.isNotEmpty()) {
        val avg = grades.map { it.score }.average()
        appendLine("المعدل: ${String.format(Locale.US, "%.1f%%", avg)} (${gradeEvaluationLabel(avg)})")
    }
}

private fun sharePlainText(context: Context, subject: String, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "مشاركة الكشف عبر"))
}
