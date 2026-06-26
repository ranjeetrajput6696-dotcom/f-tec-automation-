package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class InstituteViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val dao = database.instituteDao()
    private val repository = InstituteRepository(dao)

    // Current User Session
    var currentUserEmail by mutableStateOf("ranjeetrajput6696@gmail.com")
        private set
    var currentUserRole by mutableStateOf("STUDENT") // STUDENT, FACULTY, ADMIN
    var currentUserName by mutableStateOf("Ranjeet Rajput")
    var currentUserMobile by mutableStateOf("9027599535")

    // UI States
    val courses: StateFlow<List<CourseEntity>> = repository.allCourses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val demoBookings: StateFlow<List<DemoBookingEntity>> = repository.allDemoBookings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val demoVideos: StateFlow<List<DemoVideoEntity>> = repository.allDemoVideos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val upcomingDemos: StateFlow<List<UpcomingDemoEntity>> = repository.allUpcomingDemos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val enquiries: StateFlow<List<EnquiryEntity>> = repository.allEnquiries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val payments: StateFlow<List<FeePaymentEntity>> = repository.allPayments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val enrollments: StateFlow<List<EnrollmentEntity>> = repository.allEnrollments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val assignments: StateFlow<List<AssignmentEntity>> = repository.allAssignments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Derived states
    val myEnrollments: StateFlow<List<EnrollmentEntity>> = repository.getEnrollmentsByStudent(currentUserEmail)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myPayments: StateFlow<List<FeePaymentEntity>> = repository.getPaymentsByStudent(currentUserEmail)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myAssignments: StateFlow<List<AssignmentEntity>> = repository.getAssignmentsByStudent(currentUserEmail)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessagesAI: StateFlow<List<ChatMessageEntity>> = repository.getChatMessages("AI")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val forumMessages: StateFlow<List<ChatMessageEntity>> = repository.getChatMessages("FORUM")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Filters
    var courseSearchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf("All")

    // Booking state
    var bookingStatusLogs by mutableStateOf<List<String>>(emptyList())
        private set

    // Fee payment states
    var activePaymentCourse by mutableStateOf<CourseEntity?>(null)
    var isPaymentSuccessSheetVisible by mutableStateOf(false)
    var generatedReceipt by mutableStateOf<FeePaymentEntity?>(null)

    // Placement Portal state
    var resumeTextState by mutableStateOf("")
    var atsScoreState by mutableStateOf<Int?>(null)
    var atsFeedbackState by mutableStateOf<List<String>>(emptyList())
    var isAnalyzingATS by mutableStateOf(false)

    // AI chat state
    var isAILoading by mutableStateOf(false)

    // Job list
    val jobsList = repository.jobListingsList

    init {
        viewModelScope.launch {
            repository.prepopulateCoursesIfNeeded()
            repository.prepopulateUsersIfNeeded()
            repository.prepopulateDemoBookingsIfNeeded()
            repository.prepopulateDemoVideosIfNeeded()
            repository.prepopulateUpcomingDemosIfNeeded()
            
            // Populate initial chat / forum greetings if empty
            if (repository.getChatMessages("AI").first().isEmpty()) {
                repository.insertChatMessage(
                    ChatMessageEntity(
                        chatSessionId = "AI",
                        senderName = "F-TEC AI Advisor",
                        senderRole = "GEMINI",
                        messageText = "Hello! I am your F-TEC AI Career Advisor. Ask me anything about admission guidance, course recommendations, doubt solving, fee details, or placement forecasts!"
                    )
                )
            }
            if (repository.getChatMessages("FORUM").first().isEmpty()) {
                repository.insertChatMessage(
                    ChatMessageEntity(
                        chatSessionId = "FORUM",
                        senderName = "Dr. Amit Sharma",
                        senderRole = "FACULTY",
                        messageText = "Welcome to the F-TEC Student Discussion Forum! Post your technical queries, project updates, or collaboration goals here."
                    )
                )
            }
        }
    }

    // Role switching simulation
    fun switchUser(email: String, role: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user != null) {
                currentUserEmail = email
                currentUserRole = role
                currentUserName = user.name
                currentUserMobile = user.mobile
            } else {
                // Register and switch
                val name = when (role) {
                    "ADMIN" -> "Institute Director"
                    "FACULTY" -> "Dr. Amit Sharma"
                    else -> "New Student"
                }
                val newUser = UserEntity(email, name, "9876543210", role)
                repository.insertUser(newUser)
                currentUserEmail = email
                currentUserRole = role
                currentUserName = name
                currentUserMobile = "9876543210"
            }
        }
    }

    // Register a new user
    fun registerStudent(name: String, email: String, mobile: String) {
        viewModelScope.launch {
            val newUser = UserEntity(email, name, mobile, "STUDENT")
            repository.insertUser(newUser)
            currentUserEmail = email
            currentUserRole = "STUDENT"
            currentUserName = name
            currentUserMobile = mobile
        }
    }

    // Free Demo booking trigger
    fun bookFreeDemo(
        fullName: String,
        email: String,
        mobile: String,
        course: String,
        date: String,
        time: String
    ) {
        viewModelScope.launch {
            val booking = DemoBookingEntity(
                fullName = fullName,
                email = email,
                mobile = mobile,
                courseInterested = course,
                preferredDate = date,
                preferredTime = time,
                status = "Pending"
            )
            repository.insertDemoBooking(booking)
            bookingStatusLogs = repository.simulateBookingNotifications(booking)
        }
    }

    fun submitEnquiry(name: String, email: String, message: String) {
        viewModelScope.launch {
            val enquiry = EnquiryEntity(
                name = name,
                email = email,
                message = message,
                status = "Routed to CRM"
            )
            repository.insertEnquiry(enquiry)
            bookingStatusLogs = repository.simulateEnquiryNotifications(enquiry)
        }
    }

    fun clearBookingLogs() {
        bookingStatusLogs = emptyList()
    }

    // Dynamic Invoice / Receipt Payment handler
    fun processUPIPayment(course: CourseEntity, amount: Int, utrCode: String) {
        viewModelScope.launch {
            val cleanUtr = utrCode.filter { it.isDigit() }.takeLast(6).ifEmpty { "123456" }
            val receiptNo = "REC-FT-$cleanUtr"
            val payment = FeePaymentEntity(
                studentEmail = currentUserEmail,
                courseId = course.id,
                amountPaid = amount,
                paymentDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()),
                paymentMethod = "UPI (UTR: $utrCode)",
                receiptNumber = receiptNo
            )
            repository.insertPayment(payment)

            // Update/Create enrollment progress
            val currentEnr = myEnrollments.value.firstOrNull { it.courseId == course.id }
            if (currentEnr != null) {
                val updatedEnr = currentEnr.copy(
                    totalPaid = currentEnr.totalPaid + amount
                )
                repository.updateEnrollment(updatedEnr)
            } else {
                val newEnr = EnrollmentEntity(
                    studentEmail = currentUserEmail,
                    courseId = course.id,
                    progress = 5,
                    totalPaid = amount
                )
                repository.insertEnrollment(newEnr)
            }

            generatedReceipt = payment
            isPaymentSuccessSheetVisible = true
            activePaymentCourse = null
        }
    }

    // Enroll with 0 initial fee (or manual/EMI enroll)
    fun enrollInCourse(courseId: String) {
        viewModelScope.launch {
            val existing = myEnrollments.value.firstOrNull { it.courseId == courseId }
            if (existing == null) {
                repository.insertEnrollment(
                    EnrollmentEntity(
                        studentEmail = currentUserEmail,
                        courseId = courseId,
                        progress = 0,
                        totalPaid = 0
                    )
                )
            }
        }
    }

    // Chatbot text generator
    fun sendAIChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            // Save User message
            repository.insertChatMessage(
                ChatMessageEntity(
                    chatSessionId = "AI",
                    senderName = currentUserName,
                    senderRole = "USER",
                    messageText = text
                )
            )

            isAILoading = true

            // System prompt
            val systemPrompt = "You are F-TEC Institute's premier AI Learning Advisor & Admissions Assistant. " +
                    "The institute F-TEC Institute Kamla Nagar provides industry expert training with contact: 011-42481242, email: info@fteckamlanagar.com, " +
                    "location: Kamla Nagar, Delhi. Answer user query politely, and recommend F-TEC courses, career tracks, fee configurations, placement stats."

            val aiResult = GeminiRetrofitClient.getAIResponse(text, systemPrompt)

            repository.insertChatMessage(
                ChatMessageEntity(
                    chatSessionId = "AI",
                    senderName = "F-TEC AI Advisor",
                    senderRole = "GEMINI",
                    messageText = aiResult
                )
            )

            isAILoading = false
        }
    }

    // Public Forum chat handler
    fun postForumMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.insertChatMessage(
                ChatMessageEntity(
                    chatSessionId = "FORUM",
                    senderName = currentUserName,
                    senderRole = currentUserRole,
                    messageText = text
                )
            )
        }
    }

    // Simulated ATS Resume checker with feedback
    fun analyzeATSResume(skills: String) {
        if (skills.trim().isEmpty()) return
        isAnalyzingATS = true
        viewModelScope.launch {
            // Wait for visual feedback
            kotlinx.coroutines.delay(1500)
            val score = repository.analyzeResumeATS(skills)
            atsScoreState = score

            val feedback = mutableListOf<String>()
            val resumeLower = skills.lowercase()

            if (score < 45) {
                feedback.add("⚠️ Critical: Your resume has very low keyword matching. Standard EdTech recruiters will filter this out.")
                feedback.add("💡 Recommendation: Explicitly list technical tools rather than general verbs. For example: SQL, Python, Tally Prime, React, or Advanced Excel.")
            } else if (score < 75) {
                feedback.add("⚡ Moderate: Your resume holds good baseline credentials but is missing core technical weights.")
                feedback.add("💡 Tip: Try listing projects with concrete outcomes. e.g., 'Developed SQL databases to store 10,000 corporate records' or 'Configured multi-agent chains with CrewAI'.")
            } else {
                feedback.add("🌟 Excellent! Your resume exhibits high technical index scores and outstanding ATS alignment.")
                feedback.add("💡 Next Step: Apply to top tier roles on our jobs board! Highlight your F-TEC project certificates in interviews.")
            }

            // Keyword checker
            val keywords = listOf("python", "sql", "excel", "power bi", "tally", "generative ai", "agents")
            val missing = keywords.filter { !resumeLower.contains(it) }
            if (missing.isNotEmpty()) {
                feedback.add("🔍 Missing Industry-Standard Keywords: ${missing.joinToString(", ").uppercase()}")
            } else {
                feedback.add("✅ Perfect Tool alignment! Your resume covers all core modern tech stack terms.")
            }

            atsFeedbackState = feedback
            isAnalyzingATS = false
        }
    }

    fun resetATSChecker() {
        resumeTextState = ""
        atsScoreState = null
        atsFeedbackState = emptyList()
    }

    // Faculty Actions: Note uploads / Class notifications / Assignments
    fun facultyCreateAssignment(courseId: String, title: String, description: String) {
        viewModelScope.launch {
            repository.insertAssignment(
                AssignmentEntity(
                    courseId = courseId,
                    title = title,
                    description = description,
                    status = "Assigned"
                )
            )
        }
    }

    // Student action: Submit Assignment
    fun submitAssignment(assignmentId: Int, submissionText: String) {
        viewModelScope.launch {
            val all = assignments.value
            val current = all.firstOrNull { it.id == assignmentId }
            if (current != null) {
                val submission = current.copy(
                    studentEmail = currentUserEmail,
                    submissionText = submissionText,
                    status = "Submitted",
                    grade = "Pending"
                )
                repository.updateAssignment(submission)
            }
        }
    }

    // Faculty Action: Grade Assignment
    fun facultyGradeAssignment(assignment: AssignmentEntity, grade: String) {
        viewModelScope.launch {
            val graded = assignment.copy(
                grade = grade,
                status = "Graded"
            )
            repository.updateAssignment(graded)
        }
    }

    // Student Action: Update simulated course progress (e.g. read notes, watch lectures)
    fun incrementCourseProgress(courseId: String, amount: Int) {
        viewModelScope.launch {
            val current = myEnrollments.value.firstOrNull { it.courseId == courseId }
            if (current != null) {
                val newProgress = (current.progress + amount).coerceAtMost(100)
                val updated = current.copy(
                    progress = newProgress
                )
                repository.updateEnrollment(updated)
            }
        }
    }

    // Admin action: Confirm booking
    fun adminConfirmBooking(booking: DemoBookingEntity) {
        viewModelScope.launch {
            val updated = booking.copy(status = "Confirmed")
            repository.updateDemoBooking(updated)
        }
    }

    // Admin action: Update booking status directly
    fun adminUpdateBookingStatus(booking: DemoBookingEntity, status: String) {
        viewModelScope.launch {
            val updated = booking.copy(status = status)
            repository.updateDemoBooking(updated)
        }
    }

    // Demo Video management
    fun uploadDemoVideo(
        courseId: String,
        courseTitle: String,
        videoTitle: String,
        videoUrl: String,
        description: String,
        duration: String
    ) {
        viewModelScope.launch {
            val video = DemoVideoEntity(
                courseId = courseId,
                courseTitle = courseTitle,
                videoTitle = videoTitle,
                videoUrl = videoUrl,
                description = description,
                duration = duration,
                uploadedBy = currentUserName.ifEmpty { "Faculty Coordinator" }
            )
            repository.insertDemoVideo(video)
        }
    }

    fun removeDemoVideo(id: Int) {
        viewModelScope.launch {
            repository.deleteDemoVideo(id)
        }
    }
}
