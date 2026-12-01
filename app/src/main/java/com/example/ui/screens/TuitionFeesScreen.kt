package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeeRecordEntity
import com.example.data.StudentEntity
import com.example.ui.SchoolUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AbsentRed
import com.example.ui.theme.AbsentRedContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryContainer
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LateAmber
import com.example.ui.theme.LateAmberContainer
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PresentGreenContainer
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TuitionFeesScreen(
    uiState: SchoolUiState,
    onNavigateBack: () -> Unit,
    onSaveFee: (
        existing: FeeRecordEntity?,
        student: StudentEntity,
        title: String,
        totalAmount: Double,
        paidAmount: Double,
        dueDateLabel: String
    ) -> Unit,
    onRecordPayment: (FeeRecordEntity, Double) -> Unit,
    onDeleteFee: (FeeRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableIntStateOf(0) } // 0=الكل، 1=مدفوع، 2=جزئي، 3=غير مدفوع
    var showAddDialog by remember { mutableStateOf(false) }
    var paymentTargetFee by remember { mutableStateOf<FeeRecordEntity?>(null) }
    var pendingDeleteFee by remember { mutableStateOf<FeeRecordEntity?>(null) }

    val filteredFees = remember(uiState.feeRecords, statusFilter) {
        uiState.feeRecords.filter { fee ->
            when (statusFilter) {
                1 -> fee.paidAmount >= fee.totalAmount && fee.totalAmount > 0
                2 -> fee.paidAmount > 0 && fee.paidAmount < fee.totalAmount
                3 -> fee.paidAmount <= 0.0
                else -> true
            }
        }
    }

    val collectionRate = if (uiState.totalFeesBilled > 0) {
        ((uiState.totalFeesCollected * 100.0) / uiState.totalFeesBilled).toInt().coerceIn(0, 100)
    } else 0

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("الرسوم الدراسية والمالية") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("fees_back_button")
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
                    modifier = Modifier.testTag("add_fee_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "إضافة فاتورة رسوم")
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

                // Financial Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ملخص التحصيل المالي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = "نسبة التحصيل: $collectionRate%",
                                contentColor = PresentGreen,
                                containerColor = PresentGreenContainer
                            )
                        }
                        LinearProgressIndicator(
                            progress = { collectionRate / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = PresentGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("الإجمالي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${uiState.totalFeesBilled.toInt()} ر.س",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text("المحصّل", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${uiState.totalFeesCollected.toInt()} ر.س",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PresentGreen
                                )
                            }
                            Column {
                                Text("المتبقي", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${uiState.totalFeesRemaining.toInt()} ر.س",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AbsentRed
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val labels = listOf("الكل", "مدفوع بالكامل", "مدفوع جزئياً", "غير مدفوع")
                    items(labels.size) { index ->
                        FilterChip(
                            selected = statusFilter == index,
                            onClick = { statusFilter = index },
                            label = { Text(labels[index]) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredFees.isEmpty()) {
                    EmptyStateCard(
                        title = "لا توجد فواتير مطابقة",
                        subtitle = "اضغط على زر + لإضافة فاتورة رسوم دراسية جديدة."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredFees, key = { it.id }) { fee ->
                            FeeRecordCard(
                                fee = fee,
                                onPayClick = { paymentTargetFee = fee },
                                onDeleteClick = { pendingDeleteFee = fee }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFeeDialog(
            students = uiState.students,
            onDismiss = { showAddDialog = false },
            onSave = { student, title, total, paid, dueDate ->
                onSaveFee(null, student, title, total, paid, dueDate)
                showAddDialog = false
            }
        )
    }

    paymentTargetFee?.let { fee ->
        RecordPaymentDialog(
            fee = fee,
            onDismiss = { paymentTargetFee = null },
            onConfirm = { amount ->
                onRecordPayment(fee, amount)
                paymentTargetFee = null
            }
        )
    }

    pendingDeleteFee?.let { target ->
        ConfirmDeleteDialog(
            title = "حذف سجل الرسوم",
            message = "هل تريد حذف فاتورة \"${target.studentName}\"؟",
            onConfirm = {
                onDeleteFee(target)
                pendingDeleteFee = null
            },
            onDismiss = { pendingDeleteFee = null }
        )
    }
}

@Composable
private fun FeeRecordCard(
    fee: FeeRecordEntity,
    onPayClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val remaining = (fee.totalAmount - fee.paidAmount).coerceAtLeast(0.0)
    val ratio = if (fee.totalAmount > 0) (fee.paidAmount / fee.totalAmount).toFloat().coerceIn(0f, 1f) else 1f
    val (statusLabel, statusColor, statusBg) = when {
        remaining <= 0.0 -> Triple("مدفوع بالكامل", PresentGreen, PresentGreenContainer)
        fee.paidAmount > 0.0 -> Triple("مدفوع جزئياً", LateAmber, LateAmberContainer)
        else -> Triple("غير مدفوع", AbsentRed, AbsentRedContainer)
    }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fee.studentName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${fee.className} • ${fee.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(statusLabel, statusColor, statusBg)
            }

            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "المدفوع: ${fee.paidAmount.toInt()} / ${fee.totalAmount.toInt()} ر.س",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (remaining > 0) {
                        Text(
                            text = "المتبقي: ${remaining.toInt()} ر.س • الاستحقاق: ${fee.dueDateLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (remaining > 0) {
                        FilledTonalButton(
                            onClick = onPayClick,
                            modifier = Modifier.testTag("record_payment_button_${fee.id}")
                        ) {
                            Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("سداد")
                        }
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "حذف الفاتورة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFeeDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onSave: (StudentEntity, String, Double, Double, String) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("رسوم الفصل الدراسي الأول") }
    var totalText by remember { mutableStateOf("4500") }
    var paidText by remember { mutableStateOf("0") }
    var dueDate by remember { mutableStateOf("2026-12-15") }

    val total = totalText.toDoubleOrNull()
    val paid = paidText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة فاتورة رسوم") },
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
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("وصف الرسوم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = totalText,
                        onValueChange = { totalText = it },
                        label = { Text("الإجمالي (ر.س)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text("المدفوع (ر.س)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("تاريخ الاستحقاق") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val st = selectedStudent
            Button(
                onClick = {
                    if (st != null && total != null) {
                        onSave(st, title, total, paid, dueDate)
                    }
                },
                enabled = st != null && title.isNotBlank() && total != null && total > 0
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
private fun RecordPaymentDialog(
    fee: FeeRecordEntity,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val remaining = (fee.totalAmount - fee.paidAmount).coerceAtLeast(0.0)
    var amountText by remember { mutableStateOf(String.format(Locale.US, "%.0f", remaining)) }
    val amount = amountText.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل دفعة مالية") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${fee.studentName} • المتبقي: ${remaining.toInt()} ر.س",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("مبلغ الدفعة (ر.س)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (amount != null) onConfirm(amount) },
                enabled = amount != null && amount > 0
            ) {
                Text("تأكيد السداد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
