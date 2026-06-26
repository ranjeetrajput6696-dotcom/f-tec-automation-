package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InstituteDao {
    // Courses
    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getCourseById(id: String): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    // Users
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Enrollments
    @Query("SELECT * FROM enrollments WHERE studentEmail = :studentEmail")
    fun getEnrollmentsByStudent(studentEmail: String): Flow<List<EnrollmentEntity>>

    @Query("SELECT * FROM enrollments")
    fun getAllEnrollments(): Flow<List<EnrollmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollment(enrollment: EnrollmentEntity)

    @Update
    suspend fun updateEnrollment(enrollment: EnrollmentEntity)

    // Demo Bookings
    @Query("SELECT * FROM demo_bookings ORDER BY bookedAt DESC")
    fun getAllDemoBookings(): Flow<List<DemoBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemoBooking(booking: DemoBookingEntity)

    @Update
    suspend fun updateDemoBooking(booking: DemoBookingEntity)

    // Fee Payments
    @Query("SELECT * FROM fee_payments WHERE studentEmail = :studentEmail")
    fun getPaymentsByStudent(studentEmail: String): Flow<List<FeePaymentEntity>>

    @Query("SELECT * FROM fee_payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<FeePaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: FeePaymentEntity)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE chatSessionId = :chatSessionId ORDER BY timestamp ASC")
    fun getChatMessages(chatSessionId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    // Assignments
    @Query("SELECT * FROM assignments WHERE courseId = :courseId")
    fun getAssignmentsByCourse(courseId: String): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE studentEmail = :studentEmail")
    fun getAssignmentsByStudent(studentEmail: String): Flow<List<AssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    // Demo Videos
    @Query("SELECT * FROM demo_videos ORDER BY timestamp DESC")
    fun getAllDemoVideos(): Flow<List<DemoVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemoVideo(video: DemoVideoEntity)

    @Query("DELETE FROM demo_videos WHERE id = :id")
    suspend fun deleteDemoVideo(id: Int)

    // Upcoming Demo Schedules
    @Query("SELECT * FROM upcoming_demos ORDER BY id ASC")
    fun getAllUpcomingDemos(): Flow<List<UpcomingDemoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpcomingDemos(demos: List<UpcomingDemoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpcomingDemo(demo: UpcomingDemoEntity)

    // Enquiries / Contact submissions
    @Query("SELECT * FROM enquiries ORDER BY timestamp DESC")
    fun getAllEnquiries(): Flow<List<EnquiryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(enquiry: EnquiryEntity)
}

@Database(
    entities = [
        CourseEntity::class,
        UserEntity::class,
        EnrollmentEntity::class,
        DemoBookingEntity::class,
        FeePaymentEntity::class,
        ChatMessageEntity::class,
        AssignmentEntity::class,
        DemoVideoEntity::class,
        UpcomingDemoEntity::class,
        EnquiryEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun instituteDao(): InstituteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ftec_institute_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
