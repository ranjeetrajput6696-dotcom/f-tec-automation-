package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val overview: String,
    val syllabus: String, // Comma or newline separated syllabus items
    val duration: String,
    val fees: Int,
    val emiOption: String,
    val liveProjects: Int,
    val hasPlacementSupport: Boolean,
    val trainer: String,
    val category: String,
    val rating: Float
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val mobile: String,
    val role: String, // STUDENT, FACULTY, ADMIN
    val skills: String = "", // Comma-separated list of skills
    val resumeContent: String = "" // Simulates text-based resume upload for ATS
)

@Entity(tableName = "enrollments")
data class EnrollmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentEmail: String,
    val courseId: String,
    val progress: Int = 0, // 0 to 100
    val totalPaid: Int = 0,
    val status: String = "Active" // Active, Completed
)

@Entity(tableName = "demo_bookings")
data class DemoBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val mobile: String,
    val courseInterested: String,
    val preferredDate: String,
    val preferredTime: String,
    val status: String = "Pending", // Pending, Confirmed
    val bookedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fee_payments")
data class FeePaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentEmail: String,
    val courseId: String,
    val amountPaid: Int,
    val paymentDate: String,
    val paymentMethod: String,
    val receiptNumber: String
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatSessionId: String, // "AI" or "FORUM"
    val senderName: String,
    val senderRole: String, // USER, GEMINI, STUDENT, FACULTY
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: String,
    val title: String,
    val description: String,
    val studentEmail: String = "", // empty if created by faculty for everyone, otherwise represents submission
    val submissionText: String = "",
    val grade: String = "Pending", // Pending, A, B, C, F
    val status: String = "Assigned" // Assigned, Submitted, Graded
)

@Entity(tableName = "demo_videos")
data class DemoVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: String,
    val courseTitle: String,
    val videoTitle: String,
    val videoUrl: String,
    val description: String,
    val duration: String,
    val uploadedBy: String = "Faculty",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "upcoming_demos")
data class UpcomingDemoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: String,
    val courseTitle: String,
    val date: String,
    val time: String,
    val instructorName: String,
    val instructorTitle: String,
    val availableSeats: Int = 20
)

@Entity(tableName = "enquiries")
data class EnquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val message: String,
    val status: String = "Routed to CRM",
    val timestamp: Long = System.currentTimeMillis()
)


