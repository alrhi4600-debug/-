package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "school_classes")
data class SchoolClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gradeLevel: String,
    val roomNumber: String,
    val homeroomTeacherName: String,
    val capacity: Int = 30
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val subject: String,
    val phone: String,
    val email: String,
    val assignedClassesText: String,
    val isActive: Boolean = true
)

@Entity(
    tableName = "students",
    indices = [Index(value = ["classId"])]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val studentCode: String,
    val classId: Long,
    val className: String,
    val guardianName: String,
    val guardianPhone: String,
    val notes: String = ""
)

@Entity(
    tableName = "grades",
    indices = [Index(value = ["studentId"])]
)
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val subject: String,
    val score: Double,
    val termLabel: String = "الفصل الأول",
    val recordedAt: Long = System.currentTimeMillis()
)

enum class AttendanceStatus(val labelAr: String) {
    PRESENT("حاضر"),
    ABSENT("غائب"),
    LATE("متأخر")
}

@Entity(
    tableName = "attendance_records",
    indices = [Index(value = ["studentId", "dateIso"], unique = true), Index(value = ["dateIso"])]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val classId: Long,
    val dateIso: String,
    val status: String = AttendanceStatus.PRESENT.name,
    val note: String = ""
)

@Entity(
    tableName = "schedule_slots",
    indices = [Index(value = ["classId", "dayOfWeek"])]
)
data class ScheduleSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classId: Long,
    val className: String,
    val dayOfWeek: String,
    val periodNumber: Int,
    val timeRange: String,
    val subject: String,
    val teacherName: String,
    val roomNumber: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String,
    val isPinned: Boolean = false,
    val createdAtLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "fee_records",
    indices = [Index(value = ["studentId"])]
)
data class FeeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val title: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueDateLabel: String,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class BehaviorType(val labelAr: String) {
    POSITIVE("تميز وإيجابية"),
    NOTE("تنبيه سلوكي")
}

@Entity(
    tableName = "behavior_records",
    indices = [Index(value = ["studentId"])]
)
data class BehaviorRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val type: String = BehaviorType.POSITIVE.name,
    val points: Int,
    val title: String,
    val description: String = "",
    val dateLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "exam_schedules",
    indices = [Index(value = ["classId"])]
)
data class ExamScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classId: Long,
    val className: String,
    val subject: String,
    val title: String,
    val examDateLabel: String,
    val timeRange: String,
    val roomNumber: String,
    val isCompleted: Boolean = false
)

