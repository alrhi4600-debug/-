package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SchoolRepository(
    private val dao: SchoolDao,
    private val context: Context
) {
    val classesFlow: Flow<List<SchoolClassEntity>> = dao.observeAllClasses()
    val teachersFlow: Flow<List<TeacherEntity>> = dao.observeAllTeachers()
    val studentsFlow: Flow<List<StudentEntity>> = dao.observeAllStudents()
    val gradesFlow: Flow<List<GradeEntity>> = dao.observeAllGrades()
    val attendanceFlow: Flow<List<AttendanceEntity>> = dao.observeAllAttendance()
    val scheduleFlow: Flow<List<ScheduleSlotEntity>> = dao.observeAllScheduleSlots()
    val announcementsFlow: Flow<List<AnnouncementEntity>> = dao.observeAllAnnouncements()
    val feesFlow: Flow<List<FeeRecordEntity>> = dao.observeAllFees()
    val behaviorFlow: Flow<List<BehaviorRecordEntity>> = dao.observeAllBehaviorRecords()
    val examsFlow: Flow<List<ExamScheduleEntity>> = dao.observeAllExams()

    suspend fun ensureSeedDataIfNeeded() = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("jaafar_school_prefs", Context.MODE_PRIVATE)
        val hasClasses = dao.getClassCount() > 0
        if (hasClasses && prefs.getBoolean("seed_v2_extra_done", false)) return@withContext
        if (!hasClasses) {

        // 1. Seed Classes
        val c1 = dao.insertClass(
            SchoolClassEntity(
                name = "الأول أ",
                gradeLevel = "الصف الأول المتوسط",
                roomNumber = "١٠١",
                homeroomTeacherName = "أ. خالد العتيبي",
                capacity = 28
            )
        )
        val c2 = dao.insertClass(
            SchoolClassEntity(
                name = "الثاني أ",
                gradeLevel = "الصف الثاني المتوسط",
                roomNumber = "١٠٤",
                homeroomTeacherName = "أ. سارة القحطاني",
                capacity = 28
            )
        )
        val c3 = dao.insertClass(
            SchoolClassEntity(
                name = "الثالث أ",
                gradeLevel = "الصف الثالث المتوسط",
                roomNumber = "٢٠٢",
                homeroomTeacherName = "أ. فهد الدوسري",
                capacity = 26
            )
        )
        val c4 = dao.insertClass(
            SchoolClassEntity(
                name = "الثالث ب",
                gradeLevel = "الصف الثالث المتوسط",
                roomNumber = "٢٠٥",
                homeroomTeacherName = "أ. نورة الشمري",
                capacity = 26
            )
        )

        // 2. Seed Teachers
        dao.insertTeacher(
            TeacherEntity(
                fullName = "أ. خالد العتيبي",
                subject = "الرياضيات",
                phone = "0501234501",
                email = "k.alotaibi@jaafar.edu",
                assignedClassesText = "الأول أ، الثاني أ",
                isActive = true
            )
        )
        dao.insertTeacher(
            TeacherEntity(
                fullName = "أ. سارة القحطاني",
                subject = "اللغة العربية",
                phone = "0501234502",
                email = "s.alqahtani@jaafar.edu",
                assignedClassesText = "الأول أ، الثاني أ",
                isActive = true
            )
        )
        dao.insertTeacher(
            TeacherEntity(
                fullName = "أ. فهد الدوسري",
                subject = "العلوم",
                phone = "0501234503",
                email = "f.aldosari@jaafar.edu",
                assignedClassesText = "الثالث أ، الثالث ب",
                isActive = true
            )
        )
        dao.insertTeacher(
            TeacherEntity(
                fullName = "أ. نورة الشمري",
                subject = "اللغة الإنجليزية",
                phone = "0501234504",
                email = "n.alshammari@jaafar.edu",
                assignedClassesText = "الثاني أ، الثالث ب",
                isActive = true
            )
        )
        dao.insertTeacher(
            TeacherEntity(
                fullName = "أ. طارق الغامدي",
                subject = "التربية الإسلامية",
                phone = "0501234505",
                email = "t.alghamdi@jaafar.edu",
                assignedClassesText = "الأول أ، الثالث أ",
                isActive = true
            )
        )
        dao.insertTeacher(
            TeacherEntity(
                fullName = "أ. ريم الحربي",
                subject = "الدراسات الاجتماعية",
                phone = "0501234506",
                email = "r.alharbi@jaafar.edu",
                assignedClassesText = "الثاني أ، الثالث أ",
                isActive = false
            )
        )

        // 3. Seed Students
        val studentsSeed = listOf(
            StudentEntity(fullName = "عمر عبدالعزيز السالم", studentCode = "JF-1001", classId = c1, className = "الأول أ", guardianName = "عبدالعزيز السالم", guardianPhone = "0552100101", notes = "متفوق في الرياضيات"),
            StudentEntity(fullName = "سلمان محمد الزهراني", studentCode = "JF-1002", classId = c1, className = "الأول أ", guardianName = "محمد الزهراني", guardianPhone = "0552100102"),
            StudentEntity(fullName = "يوسف أحمد الشهري", studentCode = "JF-1003", classId = c1, className = "الأول أ", guardianName = "أحمد الشهري", guardianPhone = "0552100103"),
            StudentEntity(fullName = "ليان سعد المطيري", studentCode = "JF-2001", classId = c2, className = "الثاني أ", guardianName = "سعد المطيري", guardianPhone = "0552100201", notes = "عضوة النادي العلمي"),
            StudentEntity(fullName = "جود ناصر الحارثي", studentCode = "JF-2002", classId = c2, className = "الثاني أ", guardianName = "ناصر الحارثي", guardianPhone = "0552100202"),
            StudentEntity(fullName = "فيصل بندر العنزي", studentCode = "JF-2003", classId = c2, className = "الثاني أ", guardianName = "بندر العنزي", guardianPhone = "0552100203"),
            StudentEntity(fullName = "عبدالله راشد السبيعي", studentCode = "JF-3001", classId = c3, className = "الثالث أ", guardianName = "راشد السبيعي", guardianPhone = "0552100301", notes = "عريف الفصل"),
            StudentEntity(fullName = "زياد علي المالكي", studentCode = "JF-3002", classId = c3, className = "الثالث أ", guardianName = "علي المالكي", guardianPhone = "0552100302"),
            StudentEntity(fullName = "تركي ماجد البلوي", studentCode = "JF-3003", classId = c3, className = "الثالث أ", guardianName = "ماجد البلوي", guardianPhone = "0552100303"),
            StudentEntity(fullName = "تالا فهد الرشيدي", studentCode = "JF-3101", classId = c4, className = "الثالث ب", guardianName = "فهد الرشيدي", guardianPhone = "0552100401"),
            StudentEntity(fullName = "يارا سلطان البقمي", studentCode = "JF-3102", classId = c4, className = "الثالث ب", guardianName = "سلطان البقمي", guardianPhone = "0552100402"),
            StudentEntity(fullName = "معاذ إبراهيم الجهني", studentCode = "JF-3103", classId = c4, className = "الثالث ب", guardianName = "إبراهيم الجهني", guardianPhone = "0552100403")
        )

        val studentIds = studentsSeed.map { dao.insertStudent(it) }

        // 4. Seed Grades
        val subjects = listOf("الرياضيات", "اللغة العربية", "العلوم", "اللغة الإنجليزية", "التربية الإسلامية")
        val sampleScores = listOf(
            listOf(96.0, 92.0, 94.0, 89.0, 98.0),
            listOf(84.0, 88.0, 81.0, 79.0, 92.0),
            listOf(91.0, 85.0, 90.0, 87.0, 95.0),
            listOf(98.0, 95.0, 97.0, 94.0, 99.0),
            listOf(88.0, 91.0, 85.0, 90.0, 93.0),
            listOf(76.0, 80.0, 78.0, 74.0, 86.0),
            listOf(93.0, 90.0, 95.0, 92.0, 96.0),
            listOf(82.0, 79.0, 84.0, 80.0, 89.0),
            listOf(87.0, 84.0, 88.0, 85.0, 91.0),
            listOf(95.0, 97.0, 92.0, 96.0, 98.0),
            listOf(89.0, 93.0, 87.0, 91.0, 94.0),
            listOf(80.0, 82.0, 85.0, 78.0, 88.0)
        )
        studentIds.forEachIndexed { idx, sid ->
            val scores = sampleScores[idx % sampleScores.size]
            subjects.forEachIndexed { sIdx, subj ->
                dao.insertGrade(
                    GradeEntity(
                        studentId = sid,
                        subject = subj,
                        score = scores[sIdx],
                        termLabel = "اختبار منتصف الفصل"
                    )
                )
            }
        }

        // 5. Seed Today's Attendance
        val todayIso = currentDateIso()
        val initialStatuses = listOf(
            AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT,
            AttendanceStatus.LATE,
            AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT,
            AttendanceStatus.ABSENT,
            AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT,
            AttendanceStatus.PRESENT,
            AttendanceStatus.LATE,
            AttendanceStatus.PRESENT
        )
        val attendanceBatch = studentIds.mapIndexed { idx, sid ->
            AttendanceEntity(
                studentId = sid,
                classId = studentsSeed[idx].classId,
                dateIso = todayIso,
                status = initialStatuses[idx].name
            )
        }
        dao.upsertAttendanceBatch(attendanceBatch)

        // 6. Seed Weekly Schedule Slots
        val slots = listOf(
            ScheduleSlotEntity(classId = c1, className = "الأول أ", dayOfWeek = "الأحد", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "الرياضيات", teacherName = "أ. خالد العتيبي", roomNumber = "١٠١"),
            ScheduleSlotEntity(classId = c1, className = "الأول أ", dayOfWeek = "الأحد", periodNumber = 2, timeRange = "08:20 - 09:05", subject = "اللغة العربية", teacherName = "أ. سارة القحطاني", roomNumber = "١٠١"),
            ScheduleSlotEntity(classId = c1, className = "الأول أ", dayOfWeek = "الأحد", periodNumber = 3, timeRange = "09:25 - 10:10", subject = "التربية الإسلامية", teacherName = "أ. طارق الغامدي", roomNumber = "١٠١"),
            ScheduleSlotEntity(classId = c1, className = "الأول أ", dayOfWeek = "الإثنين", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "العلوم", teacherName = "أ. فهد الدوسري", roomNumber = "مختبر ١"),
            ScheduleSlotEntity(classId = c1, className = "الأول أ", dayOfWeek = "الإثنين", periodNumber = 2, timeRange = "08:20 - 09:05", subject = "اللغة الإنجليزية", teacherName = "أ. نورة الشمري", roomNumber = "١٠١"),

            ScheduleSlotEntity(classId = c2, className = "الثاني أ", dayOfWeek = "الأحد", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "اللغة العربية", teacherName = "أ. سارة القحطاني", roomNumber = "١٠٤"),
            ScheduleSlotEntity(classId = c2, className = "الثاني أ", dayOfWeek = "الأحد", periodNumber = 2, timeRange = "08:20 - 09:05", subject = "الرياضيات", teacherName = "أ. خالد العتيبي", roomNumber = "١٠٤"),
            ScheduleSlotEntity(classId = c2, className = "الثاني أ", dayOfWeek = "الثلاثاء", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "اللغة الإنجليزية", teacherName = "أ. نورة الشمري", roomNumber = "١٠٤"),

            ScheduleSlotEntity(classId = c3, className = "الثالث أ", dayOfWeek = "الأحد", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "العلوم", teacherName = "أ. فهد الدوسري", roomNumber = "٢٠٢"),
            ScheduleSlotEntity(classId = c3, className = "الثالث أ", dayOfWeek = "الأحد", periodNumber = 2, timeRange = "08:20 - 09:05", subject = "التربية الإسلامية", teacherName = "أ. طارق الغامدي", roomNumber = "٢٠٢"),
            ScheduleSlotEntity(classId = c3, className = "الثالث أ", dayOfWeek = "الأربعاء", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "الدراسات الاجتماعية", teacherName = "أ. ريم الحربي", roomNumber = "٢٠٢"),

            ScheduleSlotEntity(classId = c4, className = "الثالث ب", dayOfWeek = "الأحد", periodNumber = 1, timeRange = "07:30 - 08:15", subject = "اللغة الإنجليزية", teacherName = "أ. نورة الشمري", roomNumber = "٢٠٥"),
            ScheduleSlotEntity(classId = c4, className = "الثالث ب", dayOfWeek = "الخميس", periodNumber = 2, timeRange = "08:20 - 09:05", subject = "العلوم", teacherName = "أ. فهد الدوسري", roomNumber = "مختبر ٢")
        )
        slots.forEach { dao.insertScheduleSlot(it) }

        // 7. Seed Announcements
        dao.insertAnnouncement(
            AnnouncementEntity(
                title = "بدء اختبارات منتصف الفصل الدراسي",
                body = "تبدأ اختبارات منتصف الفصل يوم الأحد القادم لجميع المراحل الدراسية. يرجى مراجعة جدول الاختبارات المحدث والحضور قبل الموعد بـ ١٥ دقيقة.",
                category = "اختبارات",
                isPinned = true,
                createdAtLabel = "اليوم • 08:30 ص",
                timestamp = System.currentTimeMillis()
            )
        )
        dao.insertAnnouncement(
            AnnouncementEntity(
                title = "اجتماع مجلس أولياء الأمور",
                body = "تدعو إدارة مدرسة جعفر أولياء الأمور لحضور اللقاء التربوي الشهري لمناقشة مستوى التحصيل الدراسي للطلاب يوم الخميس الساعة ٥ مساءً.",
                category = "أولياء الأمور",
                isPinned = false,
                createdAtLabel = "أمس • 01:15 م",
                timestamp = System.currentTimeMillis() - 86_400_000L
            )
        )
        dao.insertAnnouncement(
            AnnouncementEntity(
                title = "مسابقة الأولمبياد العلمي للرياضيات والعلوم",
                body = "فتح باب التسجيل للطلاب المتميزين للمشاركة في مسابقة الأولمبياد المدرسي السنوي بإشراف أ. خالد العتيبي وأ. فهد الدوسري.",
                category = "نشاط",
                isPinned = false,
                createdAtLabel = "قبل يومين",
                timestamp = System.currentTimeMillis() - 172_800_000L
            )
        )

        prefs.edit().putBoolean("seed_v1_done", true).apply()
        }

        // Seed Fees, Behavior, and Exams if not yet seeded in v2
        if (!prefs.getBoolean("seed_v2_extra_done", false) && dao.getFeeCount() == 0) {
            val allClasses = dao.observeAllClasses()
            // Query via existing DAO? Let's use current students & classes from insert or observeFirst
            seedV2Features()
            prefs.edit().putBoolean("seed_v2_extra_done", true).apply()
        }
    }

    private suspend fun seedV2Features() {
        // Seed exams directly using default class IDs (1..4) or safe fallback
        val exams = listOf(
            ExamScheduleEntity(classId = 1, className = "الأول أ", subject = "الرياضيات", title = "اختبار منتصف الفصل — الجبر", examDateLabel = "الأحد القادم", timeRange = "08:00 - 09:00", roomNumber = "١٠١", isCompleted = false),
            ExamScheduleEntity(classId = 2, className = "الثاني أ", subject = "اللغة العربية", title = "تطبيق القراءة والنحو", examDateLabel = "الإثنين القادم", timeRange = "09:15 - 10:00", roomNumber = "١٠٤", isCompleted = false),
            ExamScheduleEntity(classId = 3, className = "الثالث أ", subject = "العلوم", title = "اختبار عملي — الكيمياء", examDateLabel = "الثلاثاء القادم", timeRange = "08:20 - 09:05", roomNumber = "مختبر ١", isCompleted = false),
            ExamScheduleEntity(classId = 4, className = "الثالث ب", subject = "اللغة الإنجليزية", title = "اختبار الاستماع والمحادثة", examDateLabel = "الأربعاء القادم", timeRange = "10:15 - 11:00", roomNumber = "٢٠٥", isCompleted = false)
        )
        exams.forEach { dao.insertExam(it) }

        val fees = listOf(
            FeeRecordEntity(studentId = 1, studentName = "عمر عبدالعزيز السالم", className = "الأول أ", title = "رسوم الفصل الدراسي الأول", totalAmount = 4500.0, paidAmount = 4500.0, dueDateLabel = "2026-10-15"),
            FeeRecordEntity(studentId = 2, studentName = "سلمان محمد الزهراني", className = "الأول أ", title = "رسوم الفصل الدراسي الأول", totalAmount = 4500.0, paidAmount = 3000.0, dueDateLabel = "2026-12-05"),
            FeeRecordEntity(studentId = 4, studentName = "ليان سعد المطيري", className = "الثاني أ", title = "رسوم الفصل الدراسي الأول", totalAmount = 4800.0, paidAmount = 4800.0, dueDateLabel = "2026-10-15"),
            FeeRecordEntity(studentId = 6, studentName = "فيصل بندر العنزي", className = "الثاني أ", title = "رسوم الفصل الدراسي الأول", totalAmount = 4800.0, paidAmount = 0.0, dueDateLabel = "2026-12-01"),
            FeeRecordEntity(studentId = 7, studentName = "عبدالله راشد السبيعي", className = "الثالث أ", title = "رسوم الفصل والحافلة", totalAmount = 5200.0, paidAmount = 3500.0, dueDateLabel = "2026-12-10"),
            FeeRecordEntity(studentId = 10, studentName = "تالا فهد الرشيدي", className = "الثالث ب", title = "رسوم الفصل الدراسي الأول", totalAmount = 5000.0, paidAmount = 5000.0, dueDateLabel = "2026-10-20")
        )
        fees.forEach { dao.insertFee(it) }

        val behaviors = listOf(
            BehaviorRecordEntity(studentId = 1, studentName = "عمر عبدالعزيز السالم", className = "الأول أ", type = BehaviorType.POSITIVE.name, points = 10, title = "المركز الأول في تحدي الرياضيات", description = "مشاركة متميزة وحل المسائل الإثرائية", dateLabel = "اليوم"),
            BehaviorRecordEntity(studentId = 4, studentName = "ليان سعد المطيري", className = "الثاني أ", type = BehaviorType.POSITIVE.name, points = 15, title = "قيادة فريق النادي العلمي", description = "إعداد نموذج تجربة الطاقة المتجددة", dateLabel = "أمس"),
            BehaviorRecordEntity(studentId = 7, studentName = "عبدالله راشد السبيعي", className = "الثالث أ", type = BehaviorType.POSITIVE.name, points = 8, title = "تنظيم الإذاعة المدرسية", description = "التزام وانضباط مثالي كعريف فصل", dateLabel = "قبل يومين"),
            BehaviorRecordEntity(studentId = 6, studentName = "فيصل بندر العنزي", className = "الثاني أ", type = BehaviorType.NOTE.name, points = -3, title = "تأخر عن الطابور الصباحي", description = "تم إرسال تنبيه لولي الأمر", dateLabel = "اليوم")
        )
        behaviors.forEach { dao.insertBehaviorRecord(it) }
    }

    suspend fun saveClass(schoolClass: SchoolClassEntity) {
        if (schoolClass.id == 0L) dao.insertClass(schoolClass) else dao.updateClass(schoolClass)
    }

    suspend fun deleteClass(schoolClass: SchoolClassEntity) = dao.deleteClass(schoolClass)

    suspend fun saveTeacher(teacher: TeacherEntity) {
        if (teacher.id == 0L) dao.insertTeacher(teacher) else dao.updateTeacher(teacher)
    }

    suspend fun deleteTeacher(teacher: TeacherEntity) = dao.deleteTeacher(teacher)

    suspend fun saveStudent(student: StudentEntity) {
        if (student.id == 0L) dao.insertStudent(student) else dao.updateStudent(student)
    }

    suspend fun deleteStudent(student: StudentEntity) {
        dao.deleteGradesForStudent(student.id)
        dao.deleteAttendanceForStudent(student.id)
        dao.deleteFeesForStudent(student.id)
        dao.deleteBehaviorForStudent(student.id)
        dao.deleteStudent(student)
    }

    suspend fun saveGrade(grade: GradeEntity) {
        if (grade.id == 0L) dao.insertGrade(grade) else dao.updateGrade(grade)
    }

    suspend fun deleteGrade(grade: GradeEntity) = dao.deleteGrade(grade)

    suspend fun setAttendance(
        studentId: Long,
        classId: Long,
        dateIso: String,
        status: AttendanceStatus
    ) {
        dao.upsertAttendance(
            AttendanceEntity(
                studentId = studentId,
                classId = classId,
                dateIso = dateIso,
                status = status.name
            )
        )
    }

    suspend fun markAllPresent(students: List<StudentEntity>, dateIso: String) {
        val records = students.map { student ->
            AttendanceEntity(
                studentId = student.id,
                classId = student.classId,
                dateIso = dateIso,
                status = AttendanceStatus.PRESENT.name
            )
        }
        dao.upsertAttendanceBatch(records)
    }

    suspend fun saveScheduleSlot(slot: ScheduleSlotEntity) {
        if (slot.id == 0L) dao.insertScheduleSlot(slot) else dao.updateScheduleSlot(slot)
    }

    suspend fun deleteScheduleSlot(slot: ScheduleSlotEntity) = dao.deleteScheduleSlot(slot)

    suspend fun saveAnnouncement(announcement: AnnouncementEntity) {
        if (announcement.id == 0L) dao.insertAnnouncement(announcement) else dao.updateAnnouncement(announcement)
    }

    suspend fun togglePinAnnouncement(announcement: AnnouncementEntity) {
        dao.updateAnnouncement(announcement.copy(isPinned = !announcement.isPinned))
    }

    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) = dao.deleteAnnouncement(announcement)

    suspend fun saveFee(fee: FeeRecordEntity) {
        if (fee.id == 0L) dao.insertFee(fee) else dao.updateFee(fee)
    }

    suspend fun deleteFee(fee: FeeRecordEntity) = dao.deleteFee(fee)

    suspend fun insertBehaviorRecord(record: BehaviorRecordEntity) = dao.insertBehaviorRecord(record)

    suspend fun deleteBehaviorRecord(record: BehaviorRecordEntity) = dao.deleteBehaviorRecord(record)

    suspend fun saveExam(exam: ExamScheduleEntity) {
        if (exam.id == 0L) dao.insertExam(exam) else dao.updateExam(exam)
    }

    suspend fun deleteExam(exam: ExamScheduleEntity) = dao.deleteExam(exam)

    companion object {
        fun currentDateIso(daysOffset: Int = 0): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, daysOffset)
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(cal.time)
        }

        fun formatDateArabicLabel(dateIso: String): String {
            val today = currentDateIso(0)
            val yesterday = currentDateIso(-1)
            val twoDaysAgo = currentDateIso(-2)
            return when (dateIso) {
                today -> "اليوم ($dateIso)"
                yesterday -> "أمس ($dateIso)"
                twoDaysAgo -> "قبل يومين ($dateIso)"
                else -> dateIso
            }
        }
    }
}
