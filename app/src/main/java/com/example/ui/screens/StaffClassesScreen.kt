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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SchoolClassEntity
import com.example.data.TeacherEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SearchPillField
import com.example.ui.components.StatusPill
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffClassesScreen(
    uiState: SchoolUiState,
    initialSubTab: Int,
    onSaveTeacher: (
        existing: TeacherEntity?,
        fullName: String,
        subject: String,
        phone: String,
        email: String,
        assignedClassesText: String,
        isActive: Boolean
    ) -> Unit,
    onToggleTeacherActive: (TeacherEntity) -> Unit,
    onDeleteTeacher: (TeacherEntity) -> Unit,
    onSaveSchoolClass: (
        existing: SchoolClassEntity?,
        name: String,
        gradeLevel: String,
        roomNumber: String,
        homeroomTeacherName: String,
        capacity: Int
    ) -> Unit,
    onDeleteSchoolClass: (SchoolClassEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(initialSubTab) }
    LaunchedEffect(initialSubTab) {
        selectedTab = initialSubTab
    }

    var searchQuery by remember { mutableStateOf("") }
    var teacherStatusFilter by remember { mutableIntStateOf(0) } // 0=الكل، 1=نشط، 2=في إجازة
    var showTeacherDialog by remember { mutableStateOf(false) }
    var editingTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
    var pendingDeleteTeacher by remember { mutableStateOf<TeacherEntity?>(null) }

    var showClassDialog by remember { mutableStateOf(false) }
    var editingClass by remember { mutableStateOf<SchoolClassEntity?>(null) }
    var pendingDeleteClass by remember { mutableStateOf<SchoolClassEntity?>(null) }

    val filteredTeachers = remember(uiState.teachers, searchQuery, teacherStatusFilter) {
        val q = searchQuery.trim()
        uiState.teachers.filter { teacher ->
            val matchesSearch = q.isEmpty() ||
                teacher.fullName.contains(q, ignoreCase = true) ||
                teacher.subject.contains(q, ignoreCase = true)
            val matchesStatus = when (teacherStatusFilter) {
                1 -> teacher.isActive
                2 -> !teacher.isActive
                else -> true
            }
            matchesSearch && matchesStatus
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingTeacher = null
                        showTeacherDialog = true
                    } else {
                        editingClass = null
                        showClassDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(
                    if (selectedTab == 0) "add_teacher_fab" else "add_class_fab"
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = if (selectedTab == 0) {
                        stringResource(R.string.action_add_teacher)
                    } else {
                        stringResource(R.string.action_add_class)
                    }
                )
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
                    text = "الهيئة التعليمية والفصول",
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
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_teachers_segment")
                    ) {
                        Text("المعلمون (${uiState.teachers.size})")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_classes_segment")
                    ) {
                        Text("الفصول الدراسية (${uiState.classes.size})")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == 0) {
                    SearchPillField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "ابحث باسم المعلم أو التخصص...",
                        modifier = Modifier.testTag("teacher_search_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        androidx.compose.material3.FilterChip(
                            selected = teacherStatusFilter == 0,
                            onClick = { teacherStatusFilter = 0 },
                            label = { Text("الكل (${uiState.teachers.size})") }
                        )
                        androidx.compose.material3.FilterChip(
                            selected = teacherStatusFilter == 1,
                            onClick = { teacherStatusFilter = 1 },
                            label = { Text("نشط (${uiState.activeTeachersCount})") }
                        )
                        androidx.compose.material3.FilterChip(
                            selected = teacherStatusFilter == 2,
                            onClick = { teacherStatusFilter = 2 },
                            label = { Text("في إجازة (${uiState.teachers.size - uiState.activeTeachersCount})") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredTeachers.isEmpty()) {
                        EmptyStateCard(
                            title = "لا يوجد معلمون مطابقون",
                            subtitle = "أضف معلمين جدداً إلى طاقم مدرسة جعفر أو عدّل كلمات البحث."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredTeachers, key = { it.id }) { teacher ->
                                TeacherCard(
                                    teacher = teacher,
                                    onToggleStatus = { onToggleTeacherActive(teacher) },
                                    onEdit = {
                                        editingTeacher = teacher
                                        showTeacherDialog = true
                                    },
                                    onDelete = { pendingDeleteTeacher = teacher }
                                )
                            }
                        }
                    }
                } else {
                    if (uiState.classes.isEmpty()) {
                        EmptyStateCard(
                            title = "لا توجد فصول دراسية",
                            subtitle = "اضغط على زر + لإضافة أول فصل دراسي في المدرسة."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.classes, key = { it.id }) { schoolClass ->
                                val enrolledCount = uiState.studentCountForClass(schoolClass.id)
                                SchoolClassCard(
                                    schoolClass = schoolClass,
                                    enrolledCount = enrolledCount,
                                    onEdit = {
                                        editingClass = schoolClass
                                        showClassDialog = true
                                    },
                                    onDelete = { pendingDeleteClass = schoolClass }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTeacherDialog) {
        AddEditTeacherDialog(
            existing = editingTeacher,
            onDismiss = { showTeacherDialog = false },
            onSave = { name, subject, phone, email, classesText, isActive ->
                onSaveTeacher(editingTeacher, name, subject, phone, email, classesText, isActive)
                showTeacherDialog = false
            }
        )
    }

    if (showClassDialog) {
        AddEditClassDialog(
            existing = editingClass,
            onDismiss = { showClassDialog = false },
            onSave = { name, gradeLevel, room, teacher, capacity ->
                onSaveSchoolClass(editingClass, name, gradeLevel, room, teacher, capacity)
                showClassDialog = false
            }
        )
    }

    pendingDeleteTeacher?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف معلم",
            message = "هل تريد حذف سجل المعلم \"${target.fullName}\"؟",
            onConfirm = {
                onDeleteTeacher(target)
                pendingDeleteTeacher = null
            },
            onDismiss = { pendingDeleteTeacher = null }
        )
    }

    pendingDeleteClass?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف فصل دراسي",
            message = "هل تريد حذف الفصل \"${target.name}\"؟",
            onConfirm = {
                onDeleteSchoolClass(target)
                pendingDeleteClass = null
            },
            onDismiss = { pendingDeleteClass = null }
        )
    }
}

@Composable
private fun TeacherCard(
    teacher: TeacherEntity,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarBadge(name = teacher.fullName)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = teacher.fullName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(
                            text = teacher.subject,
                            contentColor = IndigoTertiary,
                            containerColor = IndigoTertiaryContainer
                        )
                        Surface(
                            onClick = onToggleStatus,
                            shape = RoundedCornerShape(50),
                            color = if (teacher.isActive) PresentGreenContainer else LateAmberContainer
                        ) {
                            Text(
                                text = if (teacher.isActive) "نشط" else "في إجازة",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (teacher.isActive) PresentGreen else LateAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل المعلم")
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "حذف المعلم",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (teacher.assignedClassesText.isNotBlank()) {
                Text(
                    text = "الفصول المسندة: ${teacher.assignedClassesText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (teacher.phone.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(teacher.phone, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (teacher.email.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Email,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(teacher.email, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SchoolClassCard(
    schoolClass: SchoolClassEntity,
    enrolledCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val occupancy = if (schoolClass.capacity > 0) {
        (enrolledCount.toFloat() / schoolClass.capacity).coerceIn(0f, 1f)
    } else 0f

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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldSecondaryContainer,
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.MeetingRoom,
                            contentDescription = null,
                            tint = GoldSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = schoolClass.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusPill(
                            text = "قاعة ${schoolClass.roomNumber}",
                            contentColor = EmeraldPrimary,
                            containerColor = EmeraldPrimaryContainer
                        )
                    }
                    Text(
                        text = schoolClass.gradeLevel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل الفصل")
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "حذف الفصل",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (schoolClass.homeroomTeacherName.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "رائد الفصل: ${schoolClass.homeroomTeacherName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "الطلاب المسجلون",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$enrolledCount / ${schoolClass.capacity} طالب",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { occupancy },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddEditTeacherDialog(
    existing: TeacherEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Boolean) -> Unit
) {
    var fullName by remember { mutableStateOf(existing?.fullName ?: "") }
    var subject by remember { mutableStateOf(existing?.subject ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }
    var assignedClasses by remember { mutableStateOf(existing?.assignedClassesText ?: "") }
    var isActive by remember { mutableStateOf(existing?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة معلم جديد" else "تعديل بيانات المعلم",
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
                    label = { Text("الاسم الكامل للمعلم *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_name_input")
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("التخصص / المادة *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_subject_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الجوال") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assignedClasses,
                    onValueChange = { assignedClasses = it },
                    label = { Text("الفصول المسندة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isActive,
                        onCheckedChange = { isActive = it }
                    )
                    Text("على رأس العمل (نشط)", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(fullName, subject, phone, email, assignedClasses, isActive) },
                enabled = fullName.isNotBlank() && subject.isNotBlank(),
                modifier = Modifier.testTag("save_teacher_button")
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
private fun AddEditClassDialog(
    existing: SchoolClassEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var gradeLevel by remember { mutableStateOf(existing?.gradeLevel ?: "الصف الأول المتوسط") }
    var roomNumber by remember { mutableStateOf(existing?.roomNumber ?: "") }
    var homeroomTeacher by remember { mutableStateOf(existing?.homeroomTeacherName ?: "") }
    var capacityText by remember { mutableStateOf(existing?.capacity?.toString() ?: "28") }

    val parsedCapacity = capacityText.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة فصل دراسي" else "تعديل بيانات الفصل",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الفصل (مثال: الرابع أ) *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("class_name_input")
                )
                OutlinedTextField(
                    value = gradeLevel,
                    onValueChange = { gradeLevel = it },
                    label = { Text("المرحلة / الصف *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("رقم القاعة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = homeroomTeacher,
                    onValueChange = { homeroomTeacher = it },
                    label = { Text("رائد الفصل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it },
                    label = { Text("السعة الاستيعابية") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedCapacity != null) {
                        onSave(name, gradeLevel, roomNumber, homeroomTeacher, parsedCapacity)
                    }
                },
                enabled = name.isNotBlank() && gradeLevel.isNotBlank() && roomNumber.isNotBlank() && parsedCapacity != null,
                modifier = Modifier.testTag("save_class_button")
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
