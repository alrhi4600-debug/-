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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BehaviorRecordEntity
import com.example.data.BehaviorType
import com.example.data.StudentEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AbsentRed
import com.example.ui.theme.AbsentRedContainer
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.GoldSecondaryContainer
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BehaviorLogScreen(
    uiState: SchoolUiState,
    onNavigateBack: () -> Unit,
    onAddBehaviorRecord: (
        student: StudentEntity,
        type: BehaviorType,
        points: Int,
        title: String,
        description: String
    ) -> Unit,
    onDeleteBehaviorRecord: (BehaviorRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterMode by remember { mutableIntStateOf(0) } // 0=الكل, 1=إيجابي, 2=تنبيه
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<BehaviorRecordEntity?>(null) }

    val filteredRecords = remember(uiState.behaviorRecords, filterMode) {
        uiState.behaviorRecords.filter { rec ->
            when (filterMode) {
                1 -> rec.type == BehaviorType.POSITIVE.name
                2 -> rec.type == BehaviorType.NOTE.name
                else -> true
            }
        }
    }

    val topMeritStudents = remember(uiState.students, uiState.behaviorRecords) {
        uiState.students
            .map { st -> st to uiState.behaviorScoreForStudent(st.id) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(5)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("السلوك ونقاط التميز") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("behavior_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (uiState.students.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_behavior_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "تسجيل سلوك")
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
                if (topMeritStudents.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Stars, contentDescription = null, tint = GoldSecondary)
                        Text(
                            text = "نجوم التميز السلوكي",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(topMeritStudents, key = { it.first.id }) { (student, score) ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, GoldSecondary.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AvatarBadge(name = student.fullName, sizeDp = 36)
                                    Column {
                                        Text(
                                            text = student.fullName.substringBefore(" "),
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        StatusPill(
                                            text = "+$score نقطة",
                                            contentColor = GoldSecondary,
                                            containerColor = GoldSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val labels = listOf("الكل", "تميز وإيجابية", "تنبيه سلوكي")
                    items(labels.size) { idx ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = { filterMode = idx },
                            label = { Text(labels[idx]) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredRecords.isEmpty()) {
                    EmptyStateCard(
                        title = "لا توجد سجلات سلوكية",
                        subtitle = "اضغط على زر + لتسجيل نقاط تميز أو ملاحظة سلوكية لطالب."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredRecords, key = { it.id }) { record ->
                            BehaviorRecordCard(
                                record = record,
                                onDelete = { pendingDelete = record }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBehaviorDialog(
            students = uiState.students,
            onDismiss = { showAddDialog = false },
            onSave = { student, type, points, title, desc ->
                onAddBehaviorRecord(student, type, points, title, desc)
                showAddDialog = false
            }
        )
    }

    pendingDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف السجل السلوكي",
            message = "هل تريد حذف سجل \"${target.title}\"؟",
            onConfirm = {
                onDeleteBehaviorRecord(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun BehaviorRecordCard(
    record: BehaviorRecordEntity,
    onDelete: () -> Unit
) {
    val isPositive = record.type == BehaviorType.POSITIVE.name
    val tint = if (isPositive) PresentGreen else AbsentRed
    val bg = if (isPositive) PresentGreenContainer else AbsentRedContainer
    val pointsText = if (record.points >= 0) "+${record.points}" else "${record.points}"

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
                        text = "$pointsText نقطة",
                        contentColor = tint,
                        containerColor = bg,
                        icon = if (isPositive) Icons.Filled.ThumbUp else Icons.Filled.ThumbDown
                    )
                    Text(
                        text = record.dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "حذف السجل",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "${record.studentName} • ${record.className}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = record.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (record.description.isNotBlank()) {
                Text(
                    text = record.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBehaviorDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onSave: (StudentEntity, BehaviorType, Int, String, String) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(BehaviorType.POSITIVE) }
    var pointsText by remember { mutableStateOf("5") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val parsedPoints = pointsText.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل ملاحظة سلوكية") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (students.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedStudent?.fullName ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("الطالب") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            students.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text("${st.fullName} (${st.className})") },
                                    onClick = {
                                        selectedStudent = st
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedType == BehaviorType.POSITIVE,
                        onClick = { selectedType = BehaviorType.POSITIVE },
                        label = { Text(BehaviorType.POSITIVE.labelAr) }
                    )
                    FilterChip(
                        selected = selectedType == BehaviorType.NOTE,
                        onClick = { selectedType = BehaviorType.NOTE },
                        label = { Text(BehaviorType.NOTE.labelAr) }
                    )
                }
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it },
                    label = { Text("عدد النقاط") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("العنوان *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("التفاصيل") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val st = selectedStudent
            Button(
                onClick = {
                    if (st != null && parsedPoints != null) {
                        onSave(st, selectedType, parsedPoints, title, description)
                    }
                },
                enabled = st != null && parsedPoints != null && parsedPoints > 0 && title.isNotBlank()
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
