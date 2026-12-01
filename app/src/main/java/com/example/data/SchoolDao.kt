package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {

    // Classes
    @Query("SELECT * FROM school_classes ORDER BY id ASC")
    fun observeAllClasses(): Flow<List<SchoolClassEntity>>

    @Query("SELECT COUNT(*) FROM school_classes")
    suspend fun getClassCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(schoolClass: SchoolClassEntity): Long

    @Update
    suspend fun updateClass(schoolClass: SchoolClassEntity)

    @Delete
    suspend fun deleteClass(schoolClass: SchoolClassEntity)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY isActive DESC, fullName ASC")
    fun observeAllTeachers(): Flow<List<TeacherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    // Students
    @Query("SELECT * FROM students ORDER BY fullName ASC")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("DELETE FROM grades WHERE studentId = :studentId")
    suspend fun deleteGradesForStudent(studentId: Long)

    @Query("DELETE FROM attendance_records WHERE studentId = :studentId")
    suspend fun deleteAttendanceForStudent(studentId: Long)

    // Grades
    @Query("SELECT * FROM grades ORDER BY recordedAt DESC")
    fun observeAllGrades(): Flow<List<GradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: GradeEntity): Long

    @Update
    suspend fun updateGrade(grade: GradeEntity)

    @Delete
    suspend fun deleteGrade(grade: GradeEntity)

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY dateIso DESC")
    fun observeAllAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendanceBatch(records: List<AttendanceEntity>)

    // Schedule
    @Query("SELECT * FROM schedule_slots ORDER BY periodNumber ASC")
    fun observeAllScheduleSlots(): Flow<List<ScheduleSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleSlot(slot: ScheduleSlotEntity): Long

    @Update
    suspend fun updateScheduleSlot(slot: ScheduleSlotEntity)

    @Delete
    suspend fun deleteScheduleSlot(slot: ScheduleSlotEntity)

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY isPinned DESC, timestamp DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Update
    suspend fun updateAnnouncement(announcement: AnnouncementEntity)

    @Delete
    suspend fun deleteAnnouncement(announcement: AnnouncementEntity)

    // Tuition & Fees
    @Query("SELECT * FROM fee_records ORDER BY updatedAt DESC")
    fun observeAllFees(): Flow<List<FeeRecordEntity>>

    @Query("SELECT COUNT(*) FROM fee_records")
    suspend fun getFeeCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFee(fee: FeeRecordEntity): Long

    @Update
    suspend fun updateFee(fee: FeeRecordEntity)

    @Delete
    suspend fun deleteFee(fee: FeeRecordEntity)

    @Query("DELETE FROM fee_records WHERE studentId = :studentId")
    suspend fun deleteFeesForStudent(studentId: Long)

    // Behavior & Merit
    @Query("SELECT * FROM behavior_records ORDER BY timestamp DESC")
    fun observeAllBehaviorRecords(): Flow<List<BehaviorRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBehaviorRecord(record: BehaviorRecordEntity): Long

    @Delete
    suspend fun deleteBehaviorRecord(record: BehaviorRecordEntity)

    @Query("DELETE FROM behavior_records WHERE studentId = :studentId")
    suspend fun deleteBehaviorForStudent(studentId: Long)

    // Upcoming Exams & Assignments
    @Query("SELECT * FROM exam_schedules ORDER BY isCompleted ASC, id ASC")
    fun observeAllExams(): Flow<List<ExamScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamScheduleEntity): Long

    @Update
    suspend fun updateExam(exam: ExamScheduleEntity)

    @Delete
    suspend fun deleteExam(exam: ExamScheduleEntity)
}
