package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GradeEntity
import com.example.data.StudentEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.gradeEvaluationLabel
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

private data class StudentResultRow(
    val rank: Int,
    val student: StudentEntity,
    val grades: List<GradeEntity>,
    val totalScore: Double,
    val average: Double,
    val subjectsCount: Int
)

private data class SubjectAverageItem(
    val subject: String,
    val average: Double
)

private data class DistributionBand(
    val key: String,
    val label: String,
    val count: Int,
    val color: Color,
    val containerColor: Color
)

@Composable
fun TermResultsContent(
    uiState: SchoolUiState,
    emblemResId: Int = R.drawable.img_yemeni_eagle_crest,
    onSelectStudent: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedClassId by remember { mutableStateOf<Long?>(null) }
    var selectedBandKey by remember { mutableStateOf<String?>(null) }
    var viewMode by remember { mutableIntStateOf(0) } // 0 = بطاقات, 1 = جدول النتائج

    val classStudents = remember(uiState.students, selectedClassId) {
        uiState.students.filter { selectedClassId == null || it.classId == selectedClassId }
    }

    val classStudentIds = remember(classStudents) {
        classStudents.map { it.id }.toSet()
    }

    val classGrades = remember(uiState.grades, classStudentIds) {
        uiState.grades.filter { it.studentId in classStudentIds }
    }

    val allSubjects = remember(classGrades) {
        classGrades.map { it.subject }.distinct()
    }

    val rankedResults = remember(classStudents, classGrades) {
        classStudents.map { student ->
            val studentGrades = classGrades.filter { it.studentId == student.id }
            val total = studentGrades.sumOf { it.score }
            val avg = if (studentGrades.isEmpty()) 0.0 else total / studentGrades.size
            StudentResultRow(
                rank = 0,
                student = student,
                grades = studentGrades,
                totalScore = total,
                average = avg,
                subjectsCount = studentGrades.size
            )
        }
            .sortedByDescending { it.average }
            .mapIndexed { idx, row -> row.copy(rank = idx + 1) }
    }

    val subjectAverages = remember(classGrades) {
        classGrades.groupBy { it.subject }
            .map { (subj, list) ->
                SubjectAverageItem(
                    subject = subj,
                    average = list.map { it.score }.average()
                )
            }
            .sortedByDescending { it.average }
    }

    val gradedStudents = rankedResults.filter { it.subjectsCount > 0 }
    val classAverage = if (gradedStudents.isEmpty()) 0.0 else gradedStudents.map { it.average }.average()
    val passCount = gradedStudents.count { it.average >= 60.0 }
    val passRatePercent = if (gradedStudents.isEmpty()) 0 else ((passCount * 100.0) / gradedStudents.size).toInt()
    val topScore = gradedStudents.firstOrNull()?.average ?: 0.0

    val bands = remember(gradedStudents) {
        listOf(
            DistributionBand("EXCELLENT", "ممتاز", gradedStudents.count { it.average >= 90.0 }, PresentGreen, PresentGreenContainer),
            DistributionBand("VERY_GOOD", "جيد جداً", gradedStudents.count { it.average in 80.0..<90.0 }, EmeraldPrimary, EmeraldPrimaryContainer),
            DistributionBand("GOOD", "جيد", gradedStudents.count { it.average in 70.0..<80.0 }, IndigoTertiary, IndigoTertiaryContainer),
            DistributionBand("PASS", "مقبول", gradedStudents.count { it.average in 60.0..<70.0 }, LateAmber, LateAmberContainer),
            DistributionBand("NEEDS_FOLLOWUP", "متابعة", gradedStudents.count { it.average < 60.0 }, AbsentRed, AbsentRedContainer)
        )
    }

    val filteredRankedResults = remember(rankedResults, selectedBandKey) {
        when (selectedBandKey) {
            "EXCELLENT" -> rankedResults.filter { it.subjectsCount > 0 && it.average >= 90.0 }
            "VERY_GOOD" -> rankedResults.filter { it.subjectsCount > 0 && it.average in 80.0..<90.0 }
            "GOOD" -> rankedResults.filter { it.subjectsCount > 0 && it.average in 70.0..<80.0 }
            "PASS" -> rankedResults.filter { it.subjectsCount > 0 && it.average in 60.0..<70.0 }
            "NEEDS_FOLLOWUP" -> rankedResults.filter { it.subjectsCount > 0 && it.average < 60.0 }
            else -> rankedResults
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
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

        Spacer(modifier = Modifier.height(10.dp))

        if (rankedResults.isEmpty()) {
            EmptyStateCard(
                title = "لا توجد نتائج مسجلة",
                subtitle = "أضف طلاباً وسجّل درجاتهم لعرض ملخص نتائج الفصل الدراسي."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Overview Card with Visual Distribution Bar Chart
                item {
                    TermResultsSummaryCard(
                        scopeTitle = uiState.classes.find { it.id == selectedClassId }?.name ?: "كافة الفصول",
                        emblemResId = emblemResId,
                        average = classAverage,
                        passRatePercent = passRatePercent,
                        topScore = topScore,
                        bands = bands,
                        totalGraded = gradedStudents.size
                    )
                }

                // Honor Roll Podium (Top 3)
                if (gradedStudents.isNotEmpty()) {
                    item {
                        HonorRollPodiumSection(
                            topStudents = gradedStudents.take(3),
                            onSelectStudent = onSelectStudent
                        )
                    }
                }

                // Subject Averages Card
                if (subjectAverages.isNotEmpty()) {
                    item {
                        SubjectPerformanceCard(subjectAverages = subjectAverages)
                    }
                }

                // View Switcher + Band Filter Header
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "نتائج الطلاب (${filteredRankedResults.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SegmentedButton(
                                selected = viewMode == 0,
                                onClick = { viewMode = 0 },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                icon = {
                                    Icon(
                                        Icons.Filled.ViewAgenda,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("results_view_cards_button")
                            ) {
                                Text("عرض البطاقات")
                            }
                            SegmentedButton(
                                selected = viewMode == 1,
                                onClick = { viewMode = 1 },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                icon = {
                                    Icon(
                                        Icons.Filled.TableChart,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("results_view_table_button")
                            ) {
                                Text("جدول النتائج التفصيلي")
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedBandKey == null,
                                    onClick = { selectedBandKey = null },
                                    label = { Text("الكل (${rankedResults.size})") }
                                )
                            }
                            items(bands) { band ->
                                FilterChip(
                                    selected = selectedBandKey == band.key,
                                    onClick = {
                                        selectedBandKey = if (selectedBandKey == band.key) null else band.key
                                    },
                                    label = { Text("${band.label} (${band.count})") }
                                )
                            }
                        }
                    }
                }

                if (filteredRankedResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "لا توجد نتائج ضمن هذا التقدير",
                            subtitle = "اختر تقديراً آخر أو اعرض جميع الطلاب في الفصل."
                        )
                    }
                } else if (viewMode == 1) {
                    item {
                        TermResultsMatrixTable(
                            rows = filteredRankedResults,
                            subjects = allSubjects,
                            classAverage = classAverage,
                            onSelectStudent = onSelectStudent
                        )
                    }
                } else {
                    items(filteredRankedResults, key = { it.student.id }) { row ->
                        RankedStudentResultCard(
                            rank = row.rank,
                            row = row,
                            onClick = { onSelectStudent(row.student) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TermResultsMatrixTable(
    rows: List<StudentResultRow>,
    subjects: List<String>,
    classAverage: Double,
    onSelectStudent: (StudentEntity) -> Unit
) {
    val hScroll = rememberScrollState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("term_results_matrix_table"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row (Pinned Rank + Name + Scrollable Subjects & Totals)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldPrimaryContainer.copy(alpha = 0.65f))
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .width(166.dp)
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MatrixCell("#", 32.dp, bold = true, alignCenter = true)
                    MatrixCell("اسم الطالب", 126.dp, bold = true)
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
                        MatrixCell(subj, 84.dp, bold = true, alignCenter = true)
                    }
                    MatrixCell("المجموع", 74.dp, bold = true, alignCenter = true)
                    MatrixCell("المعدل", 76.dp, bold = true, alignCenter = true)
                    MatrixCell("التقدير", 86.dp, bold = true, alignCenter = true)
                    MatrixCell("الحالة", 82.dp, bold = true, alignCenter = true)
                }
            }
            HorizontalDivider()

            // Body Rows
            rows.forEachIndexed { index, row ->
                val bgColor = if (index % 2 == 0) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                }
                val isPassing = row.subjectsCount > 0 && row.average >= 60.0
                val evalColor = when {
                    row.subjectsCount == 0 -> IndigoTertiary
                    row.average >= 90.0 -> PresentGreen
                    row.average >= 80.0 -> EmeraldPrimary
                    row.average >= 70.0 -> GoldSecondary
                    row.average >= 60.0 -> LateAmber
                    else -> AbsentRed
                }

                Surface(
                    onClick = { onSelectStudent(row.student) },
                    color = bgColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .width(166.dp)
                                .padding(start = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MatrixCell(
                                text = "${row.rank}",
                                width = 32.dp,
                                bold = row.rank <= 3,
                                color = if (row.rank == 1) GoldSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                alignCenter = true
                            )
                            MatrixCell(
                                text = row.student.fullName,
                                width = 126.dp,
                                bold = true
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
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
                                val score = row.grades.firstOrNull { it.subject == subj }?.score
                                val scoreColor = when {
                                    score == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                    score >= 90.0 -> PresentGreen
                                    score >= 80.0 -> EmeraldPrimary
                                    score >= 60.0 -> MaterialTheme.colorScheme.onSurface
                                    else -> AbsentRed
                                }
                                MatrixCell(
                                    text = score?.toInt()?.toString() ?: "—",
                                    width = 84.dp,
                                    bold = score != null && score >= 90.0,
                                    color = scoreColor,
                                    alignCenter = true
                                )
                            }
                            MatrixCell(
                                text = if (row.subjectsCount > 0) "${row.totalScore.toInt()}" else "—",
                                width = 74.dp,
                                bold = true,
                                alignCenter = true
                            )
                            MatrixCell(
                                text = if (row.subjectsCount > 0) String.format(Locale.US, "%.1f%%", row.average) else "—",
                                width = 76.dp,
                                bold = true,
                                color = evalColor,
                                alignCenter = true
                            )
                            MatrixCell(
                                text = if (row.subjectsCount > 0) gradeEvaluationLabel(row.average) else "—",
                                width = 86.dp,
                                color = evalColor,
                                alignCenter = true
                            )
                            Box(
                                modifier = Modifier.width(82.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (row.subjectsCount > 0) {
                                    StatusPill(
                                        text = if (isPassing) "ناجح" else "متابعة",
                                        contentColor = if (isPassing) PresentGreen else AbsentRed,
                                        containerColor = if (isPassing) PresentGreenContainer else AbsentRedContainer
                                    )
                                } else {
                                    Text("—", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }

            // Summary Footer Row (Subject Averages + Overall Class Average)
            if (rows.isNotEmpty() && subjects.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GoldSecondaryContainer.copy(alpha = 0.45f))
                        .padding(vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .width(166.dp)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MatrixCell(
                            text = "متوسط الفصل",
                            width = 158.dp,
                            bold = true,
                            color = EmeraldPrimary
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
                            val subjScores = rows.flatMap { it.grades }.filter { it.subject == subj }.map { it.score }
                            val avgStr = if (subjScores.isNotEmpty()) {
                                String.format(Locale.US, "%.1f", subjScores.average())
                            } else "—"
                            MatrixCell(
                                text = avgStr,
                                width = 84.dp,
                                bold = true,
                                color = EmeraldPrimary,
                                alignCenter = true
                            )
                        }
                        MatrixCell("—", 74.dp, alignCenter = true)
                        MatrixCell(
                            text = if (classAverage > 0) String.format(Locale.US, "%.1f%%", classAverage) else "—",
                            width = 76.dp,
                            bold = true,
                            color = GoldSecondary,
                            alignCenter = true
                        )
                        MatrixCell(
                            text = if (classAverage > 0) gradeEvaluationLabel(classAverage) else "—",
                            width = 86.dp,
                            bold = true,
                            color = GoldSecondary,
                            alignCenter = true
                        )
                        MatrixCell("", 82.dp, alignCenter = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixCell(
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
private fun TermResultsSummaryCard(
    scopeTitle: String,
    emblemResId: Int,
    average: Double,
    passRatePercent: Int,
    topScore: Double,
    bands: List<DistributionBand>,
    totalGraded: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("term_results_summary_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            EmeraldPrimaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, GoldSecondary.copy(alpha = 0.8f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = emblemResId),
                            contentDescription = "شعار المدرسة",
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column {
                        Text(
                            text = "ملخص نتائج $scopeTitle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الفصل الدراسي الأول • $totalGraded طالب مُقيّم",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultMetricBox(
                    label = "المعدل العام",
                    value = String.format(Locale.US, "%.1f%%", average),
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                ResultMetricBox(
                    label = "نسبة النجاح",
                    value = "$passRatePercent%",
                    accent = PresentGreen,
                    modifier = Modifier.weight(1f)
                )
                ResultMetricBox(
                    label = "أعلى معدل",
                    value = String.format(Locale.US, "%.1f%%", topScore),
                    accent = GoldSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Visual Distribution Chart
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "التوزيع البياني للتقديرات",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Stacked proportional bar via Canvas
                if (totalGraded > 0) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(50))
                    ) {
                        var startX = 0f
                        bands.filter { it.count > 0 }.forEach { band ->
                            val sliceWidth = (band.count.toFloat() / totalGraded.toFloat()) * size.width
                            drawRoundRect(
                                color = band.color,
                                topLeft = Offset(startX, 0f),
                                size = Size(sliceWidth, size.height),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                            startX += sliceWidth
                        }
                    }
                }

                // Vertical Bar Chart per Band
                val maxBandCount = (bands.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    bands.forEach { band ->
                        val ratio = band.count.toFloat() / maxBandCount.toFloat()
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${band.count}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = band.color
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.62f)
                                        .height((10f + (44f * ratio)).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            if (band.count > 0) band.color else band.containerColor.copy(alpha = 0.5f)
                                        )
                                )
                            }
                            Text(
                                text = band.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HonorRollPodiumSection(
    topStudents: List<StudentResultRow>,
    onSelectStudent: (StudentEntity) -> Unit
) {
    val first = topStudents.getOrNull(0)
    val second = topStudents.getOrNull(1)
    val third = topStudents.getOrNull(2)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = GoldSecondary
            )
            Text(
                text = "منصة الأوائل — لوحة الشرف",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (second != null) {
                PodiumCard(
                    rank = 2,
                    row = second,
                    accent = IndigoTertiary,
                    container = IndigoTertiaryContainer,
                    podiumHeightDp = 128,
                    onClick = { onSelectStudent(second.student) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (first != null) {
                PodiumCard(
                    rank = 1,
                    row = first,
                    accent = GoldSecondary,
                    container = GoldSecondaryContainer,
                    podiumHeightDp = 148,
                    onClick = { onSelectStudent(first.student) },
                    modifier = Modifier.weight(1.08f)
                )
            }
            if (third != null) {
                PodiumCard(
                    rank = 3,
                    row = third,
                    accent = EmeraldPrimary,
                    container = EmeraldPrimaryContainer,
                    podiumHeightDp = 118,
                    onClick = { onSelectStudent(third.student) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PodiumCard(
    rank: Int,
    row: StudentResultRow,
    accent: Color,
    container: Color,
    podiumHeightDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(podiumHeightDp.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            container.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = accent,
                modifier = Modifier.size(if (rank == 1) 30.dp else 26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$rank",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = row.student.fullName.substringBefore(" "),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = row.student.className,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = String.format(Locale.US, "%.1f%%", row.average),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun SubjectPerformanceCard(subjectAverages: List<SubjectAverageItem>) {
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "متوسط الأداء حسب المادة",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            subjectAverages.forEach { item ->
                val barColor = when {
                    item.average >= 90.0 -> PresentGreen
                    item.average >= 80.0 -> EmeraldPrimary
                    item.average >= 70.0 -> GoldSecondary
                    else -> LateAmber
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.subject,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f%%", item.average),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (item.average / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent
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

@Composable
private fun RankedStudentResultCard(
    rank: Int,
    row: StudentResultRow,
    onClick: () -> Unit
) {
    val eval = if (row.subjectsCount > 0) gradeEvaluationLabel(row.average) else "غير مقيم"
    val (pillColor, pillBg) = when {
        row.subjectsCount == 0 -> IndigoTertiary to IndigoTertiaryContainer
        row.average >= 90.0 -> PresentGreen to PresentGreenContainer
        row.average >= 80.0 -> EmeraldPrimary to EmeraldPrimaryContainer
        row.average >= 70.0 -> GoldSecondary to GoldSecondaryContainer
        row.average >= 60.0 -> LateAmber to LateAmberContainer
        else -> AbsentRed to AbsentRedContainer
    }

    val (rankBg, rankFg) = when (rank) {
        1 -> GoldSecondary to Color.White
        2 -> IndigoTertiary to Color.White
        3 -> EmeraldPrimary to Color.White
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (rank <= 3) rankBg.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = rankBg,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = rankFg
                        )
                    }
                }
                AvatarBadge(name = row.student.fullName, sizeDp = 40)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.student.fullName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${row.student.className} • ${row.subjectsCount} مواد",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (row.subjectsCount > 0) String.format(Locale.US, "%.1f%%", row.average) else "—",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = pillColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    StatusPill(
                        text = eval,
                        contentColor = pillColor,
                        containerColor = pillBg
                    )
                }
            }

            if (row.subjectsCount > 0) {
                LinearProgressIndicator(
                    progress = { (row.average / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = pillColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}
