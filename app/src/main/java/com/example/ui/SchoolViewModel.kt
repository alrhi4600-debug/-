package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AnnouncementEntity
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.BehaviorRecordEntity
import com.example.data.BehaviorType
import com.example.data.ExamScheduleEntity
import com.example.data.FeeRecordEntity
import com.example.data.GradeEntity
import com.example.data.ScheduleSlotEntity
import com.example.data.SchoolClassEntity
import com.example.data.SchoolRepository
import com.example.data.StudentEntity
import com.example.data.TeacherEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SchoolUiState(
    val isLoading: Boolean = true,
    val classes: List<SchoolClassEntity> = emptyList(),
    val teachers: List<TeacherEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val grades: List<GradeEntity> = emptyList(),
    val attendanceRecords: List<AttendanceEntity> = emptyList(),
    val scheduleSlots: List<ScheduleSlotEntity> = emptyList(),
    val announcements: List<AnnouncementEntity> = emptyList(),
    val feeRecords: List<FeeRecordEntity> = emptyList(),
    val behaviorRecords: List<BehaviorRecordEntity> = emptyList(),
    val examSchedules: List<ExamScheduleEntity> = emptyList(),
    val todayDateIso: String = SchoolRepository.currentDateIso(0)
) {
    val activeTeachersCount: Int get() = teachers.count { it.isActive }

    val studentAverageMap: Map<Long, Double> by lazy {
        grades.groupBy { it.studentId }
            .mapValues { (_, list) ->
                if (list.isEmpty()) 0.0 else list.map { it.score }.average()
            }
    }

    val overallAverageGrade: Double by lazy {
        if (grades.isEmpty()) 0.0 else grades.map { it.score }.average()
    }

    val todayAttendanceByStudent: Map<Long, AttendanceStatus> by lazy {
        attendanceRecords
            .filter { it.dateIso == todayDateIso }
            .associate { record ->
                val status = runCatching { AttendanceStatus.valueOf(record.status) }
                    .getOrDefault(AttendanceStatus.PRESENT)
                record.studentId to status
            }
    }

    val presentTodayCount: Int get() = todayAttendanceByStudent.values.count { it == AttendanceStatus.PRESENT }
    val absentTodayCount: Int get() = todayAttendanceByStudent.values.count { it == AttendanceStatus.ABSENT }
    val lateTodayCount: Int get() = todayAttendanceByStudent.values.count { it == AttendanceStatus.LATE }

    val todayAttendanceRatePercent: Int
        get() {
            if (students.isEmpty()) return 0
            val recorded = todayAttendanceByStudent.size
            if (recorded == 0) return 0
            val attended = presentTodayCount + lateTodayCount
            return ((attended * 100.0) / students.size).toInt().coerceIn(0, 100)
        }

    fun attendanceMapForDate(dateIso: String): Map<Long, AttendanceStatus> {
        return attendanceRecords
            .filter { it.dateIso == dateIso }
            .associate { record ->
                val status = runCatching { AttendanceStatus.valueOf(record.status) }
                    .getOrDefault(AttendanceStatus.PRESENT)
                record.studentId to status
            }
    }

    fun studentCountForClass(classId: Long): Int = students.count { it.classId == classId }

    val totalFeesBilled: Double get() = feeRecords.sumOf { it.totalAmount }
    val totalFeesCollected: Double get() = feeRecords.sumOf { it.paidAmount }
    val totalFeesRemaining: Double get() = (totalFeesBilled - totalFeesCollected).coerceAtLeast(0.0)
    val upcomingExamsCount: Int get() = examSchedules.count { !it.isCompleted }

    fun behaviorScoreForStudent(studentId: Long): Int =
        behaviorRecords.filter { it.studentId == studentId }.sumOf { it.points }
}

private data class CoreSchoolData(
    val classes: List<SchoolClassEntity>,
    val teachers: List<TeacherEntity>,
    val students: List<StudentEntity>,
    val grades: List<GradeEntity>
)

private data class ActivitySchoolData(
    val attendance: List<AttendanceEntity>,
    val schedule: List<ScheduleSlotEntity>,
    val announcements: List<AnnouncementEntity>
)

private data class ServicesSchoolData(
    val fees: List<FeeRecordEntity>,
    val behaviors: List<BehaviorRecordEntity>,
    val exams: List<ExamScheduleEntity>
)

class SchoolViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeedDataIfNeeded()
        }
    }

    private val coreFlow = combine(
        repository.classesFlow,
        repository.teachersFlow,
        repository.studentsFlow,
        repository.gradesFlow
    ) { classes, teachers, students, grades ->
        CoreSchoolData(classes, teachers, students, grades)
    }

    private val activityFlow = combine(
        repository.attendanceFlow,
        repository.scheduleFlow,
        repository.announcementsFlow
    ) { attendance, schedule, announcements ->
        ActivitySchoolData(attendance, schedule, announcements)
    }

    private val servicesFlow = combine(
        repository.feesFlow,
        repository.behaviorFlow,
        repository.examsFlow
    ) { fees, behaviors, exams ->
        ServicesSchoolData(fees, behaviors, exams)
    }

    val uiState: StateFlow<SchoolUiState> = combine(coreFlow, activityFlow, servicesFlow) { core, activity, services ->
        SchoolUiState(
            isLoading = false,
            classes = core.classes,
            teachers = core.teachers,
            students = core.students,
            grades = core.grades,
            attendanceRecords = activity.attendance,
            scheduleSlots = activity.schedule,
            announcements = activity.announcements,
            feeRecords = services.fees,
            behaviorRecords = services.behaviors,
            examSchedules = services.exams,
            todayDateIso = SchoolRepository.currentDateIso(0)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SchoolUiState(isLoading = true)
    )

    fun saveStudent(
        existing: StudentEntity?,
        fullName: String,
        studentCode: String,
        schoolClass: SchoolClassEntity,
        guardianName: String,
        guardianPhone: String,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = StudentEntity(
                id = existing?.id ?: 0L,
                fullName = fullName.trim(),
                studentCode = studentCode.trim(),
                classId = schoolClass.id,
                className = schoolClass.name,
                guardianName = guardianName.trim(),
                guardianPhone = guardianPhone.trim(),
                notes = notes.trim()
            )
            repository.saveStudent(entity)
            _events.emit(if (existing == null) "تم تسجيل الطالب بنجاح" else "تم تحديث بيانات الطالب")
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            _events.emit("تم حذف سجل الطالب ${student.fullName}")
        }
    }

    fun saveGrade(
        existing: GradeEntity?,
        studentId: Long,
        subject: String,
        score: Double,
        termLabel: String
    ) {
        viewModelScope.launch {
            val grade = GradeEntity(
                id = existing?.id ?: 0L,
                studentId = studentId,
                subject = subject.trim(),
                score = score.coerceIn(0.0, 100.0),
                termLabel = termLabel.trim().ifEmpty { "الفصل الأول" },
                recordedAt = System.currentTimeMillis()
            )
            repository.saveGrade(grade)
            _events.emit(if (existing == null) "تمت إضافة الدرجة" else "تم تحديث الدرجة")
        }
    }

    fun deleteGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.deleteGrade(grade)
            _events.emit("تم حذف الدرجة")
        }
    }

    fun setAttendance(student: StudentEntity, dateIso: String, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.setAttendance(
                studentId = student.id,
                classId = student.classId,
                dateIso = dateIso,
                status = status
            )
        }
    }

    fun markAllPresent(students: List<StudentEntity>, dateIso: String) {
        if (students.isEmpty()) return
        viewModelScope.launch {
            repository.markAllPresent(students, dateIso)
            _events.emit("تم تحضير جميع الطلاب (${students.size} طالب)")
        }
    }

    fun saveTeacher(
        existing: TeacherEntity?,
        fullName: String,
        subject: String,
        phone: String,
        email: String,
        assignedClassesText: String,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            val teacher = TeacherEntity(
                id = existing?.id ?: 0L,
                fullName = fullName.trim(),
                subject = subject.trim(),
                phone = phone.trim(),
                email = email.trim(),
                assignedClassesText = assignedClassesText.trim(),
                isActive = isActive
            )
            repository.saveTeacher(teacher)
            _events.emit(if (existing == null) "تمت إضافة المعلم بنجاح" else "تم تحديث بيانات المعلم")
        }
    }

    fun toggleTeacherActive(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.saveTeacher(teacher.copy(isActive = !teacher.isActive))
        }
    }

    fun deleteTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
            _events.emit("تم حذف المعلم ${teacher.fullName}")
        }
    }

    fun saveSchoolClass(
        existing: SchoolClassEntity?,
        name: String,
        gradeLevel: String,
        roomNumber: String,
        homeroomTeacherName: String,
        capacity: Int
    ) {
        viewModelScope.launch {
            val schoolClass = SchoolClassEntity(
                id = existing?.id ?: 0L,
                name = name.trim(),
                gradeLevel = gradeLevel.trim(),
                roomNumber = roomNumber.trim(),
                homeroomTeacherName = homeroomTeacherName.trim(),
                capacity = capacity.coerceIn(5, 60)
            )
            repository.saveClass(schoolClass)
            _events.emit(if (existing == null) "تمت إضافة الفصل الدراسي" else "تم تحديث بيانات الفصل")
        }
    }

    fun deleteSchoolClass(schoolClass: SchoolClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(schoolClass)
            _events.emit("تم حذف الفصل ${schoolClass.name}")
        }
    }

    fun saveScheduleSlot(
        existing: ScheduleSlotEntity?,
        schoolClass: SchoolClassEntity,
        dayOfWeek: String,
        periodNumber: Int,
        timeRange: String,
        subject: String,
        teacherName: String,
        roomNumber: String
    ) {
        viewModelScope.launch {
            val slot = ScheduleSlotEntity(
                id = existing?.id ?: 0L,
                classId = schoolClass.id,
                className = schoolClass.name,
                dayOfWeek = dayOfWeek,
                periodNumber = periodNumber,
                timeRange = timeRange.trim(),
                subject = subject.trim(),
                teacherName = teacherName.trim(),
                roomNumber = roomNumber.trim()
            )
            repository.saveScheduleSlot(slot)
            _events.emit(if (existing == null) "تمت إضافة الحصة للجدول" else "تم تحديث الحصة")
        }
    }

    fun deleteScheduleSlot(slot: ScheduleSlotEntity) {
        viewModelScope.launch {
            repository.deleteScheduleSlot(slot)
            _events.emit("تم حذف الحصة من الجدول")
        }
    }

    fun saveAnnouncement(
        title: String,
        body: String,
        category: String,
        isPinned: Boolean
    ) {
        viewModelScope.launch {
            val timeFmt = SimpleDateFormat("hh:mm a", Locale("ar"))
            val announcement = AnnouncementEntity(
                title = title.trim(),
                body = body.trim(),
                category = category,
                isPinned = isPinned,
                createdAtLabel = "اليوم • ${timeFmt.format(Date())}",
                timestamp = System.currentTimeMillis()
            )
            repository.saveAnnouncement(announcement)
            _events.emit("تم نشر الإعلان المدرسي")
        }
    }

    fun togglePinAnnouncement(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            repository.togglePinAnnouncement(announcement)
        }
    }

    fun deleteAnnouncement(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcement)
            _events.emit("تم حذف الإعلان")
        }
    }

    // Fees
    fun saveFee(
        existing: FeeRecordEntity?,
        student: StudentEntity,
        title: String,
        totalAmount: Double,
        paidAmount: Double,
        dueDateLabel: String
    ) {
        viewModelScope.launch {
            val safeTotal = totalAmount.coerceAtLeast(0.0)
            val safePaid = paidAmount.coerceIn(0.0, safeTotal)
            val fee = FeeRecordEntity(
                id = existing?.id ?: 0L,
                studentId = student.id,
                studentName = student.fullName,
                className = student.className,
                title = title.trim(),
                totalAmount = safeTotal,
                paidAmount = safePaid,
                dueDateLabel = dueDateLabel.trim(),
                updatedAt = System.currentTimeMillis()
            )
            repository.saveFee(fee)
            _events.emit(if (existing == null) "تمت إضافة فاتورة الرسوم" else "تم تحديث سجل الدفع")
        }
    }

    fun recordFeePayment(fee: FeeRecordEntity, paymentAmount: Double) {
        viewModelScope.launch {
            val newPaid = (fee.paidAmount + paymentAmount).coerceIn(0.0, fee.totalAmount)
            repository.saveFee(
                fee.copy(
                    paidAmount = newPaid,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _events.emit("تم تسجيل الدفعة المالية بنجاح")
        }
    }

    fun deleteFee(fee: FeeRecordEntity) {
        viewModelScope.launch {
            repository.deleteFee(fee)
            _events.emit("تم حذف سجل الرسوم")
        }
    }

    // Behavior & Merit
    fun addBehaviorRecord(
        student: StudentEntity,
        type: BehaviorType,
        points: Int,
        title: String,
        description: String
    ) {
        viewModelScope.launch {
            val signedPoints = if (type == BehaviorType.POSITIVE) kotlin.math.abs(points) else -kotlin.math.abs(points)
            val record = BehaviorRecordEntity(
                studentId = student.id,
                studentName = student.fullName,
                className = student.className,
                type = type.name,
                points = signedPoints,
                title = title.trim(),
                description = description.trim(),
                dateLabel = "اليوم",
                timestamp = System.currentTimeMillis()
            )
            repository.insertBehaviorRecord(record)
            _events.emit("تم تسجيل الملاحظة السلوكية")
        }
    }

    fun deleteBehaviorRecord(record: BehaviorRecordEntity) {
        viewModelScope.launch {
            repository.deleteBehaviorRecord(record)
            _events.emit("تم حذف السجل السلوكي")
        }
    }

    // Exams & Deadlines
    fun saveExam(
        schoolClass: SchoolClassEntity,
        subject: String,
        title: String,
        examDateLabel: String,
        timeRange: String,
        roomNumber: String
    ) {
        viewModelScope.launch {
            val exam = ExamScheduleEntity(
                classId = schoolClass.id,
                className = schoolClass.name,
                subject = subject.trim(),
                title = title.trim(),
                examDateLabel = examDateLabel.trim(),
                timeRange = timeRange.trim(),
                roomNumber = roomNumber.trim(),
                isCompleted = false
            )
            repository.saveExam(exam)
            _events.emit("تمت جدولة الاختبار بنجاح")
        }
    }

    fun toggleExamCompleted(exam: ExamScheduleEntity) {
        viewModelScope.launch {
            repository.saveExam(exam.copy(isCompleted = !exam.isCompleted))
        }
    }

    fun deleteExam(exam: ExamScheduleEntity) {
        viewModelScope.launch {
            repository.deleteExam(exam)
            _events.emit("تم حذف الاختبار")
        }
    }

    class Factory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SchoolViewModel(repository) as T
        }
    }
}
