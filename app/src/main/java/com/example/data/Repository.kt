package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Mock Job Listing for Placement Portal
data class JobListing(
    val id: String,
    val title: String,
    val company: String,
    val location: String,
    val salary: String,
    val requiredSkills: List<String>,
    val description: String,
    val logoText: String
)

class InstituteRepository(private val dao: InstituteDao) {

    // Courses Flows
    val allCourses: Flow<List<CourseEntity>> = dao.getAllCourses()
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()
    val allDemoBookings: Flow<List<DemoBookingEntity>> = dao.getAllDemoBookings()
    val allPayments: Flow<List<FeePaymentEntity>> = dao.getAllPayments()
    val allEnrollments: Flow<List<EnrollmentEntity>> = dao.getAllEnrollments()
    val allAssignments: Flow<List<AssignmentEntity>> = dao.getAllAssignments()

    suspend fun getCourseById(id: String): CourseEntity? = dao.getCourseById(id)
    suspend fun getUserByEmail(email: String): UserEntity? = dao.getUserByEmail(email)
    fun getUsersByRole(role: String): Flow<List<UserEntity>> = dao.getUsersByRole(role)

    fun getEnrollmentsByStudent(studentEmail: String): Flow<List<EnrollmentEntity>> =
        dao.getEnrollmentsByStudent(studentEmail)

    fun getPaymentsByStudent(studentEmail: String): Flow<List<FeePaymentEntity>> =
        dao.getPaymentsByStudent(studentEmail)

    fun getChatMessages(sessionId: String): Flow<List<ChatMessageEntity>> =
        dao.getChatMessages(sessionId)

    fun getAssignmentsByCourse(courseId: String): Flow<List<AssignmentEntity>> =
        dao.getAssignmentsByCourse(courseId)

    fun getAssignmentsByStudent(studentEmail: String): Flow<List<AssignmentEntity>> =
        dao.getAssignmentsByStudent(studentEmail)

    // Inserts and Updates
    suspend fun insertUser(user: UserEntity) = dao.insertUser(user)
    suspend fun insertEnrollment(enrollment: EnrollmentEntity) = dao.insertEnrollment(enrollment)
    suspend fun updateEnrollment(enrollment: EnrollmentEntity) = dao.updateEnrollment(enrollment)
    suspend fun insertDemoBooking(booking: DemoBookingEntity) = dao.insertDemoBooking(booking)
    suspend fun updateDemoBooking(booking: DemoBookingEntity) = dao.updateDemoBooking(booking)
    suspend fun insertPayment(payment: FeePaymentEntity) = dao.insertPayment(payment)
    suspend fun insertChatMessage(message: ChatMessageEntity) = dao.insertChatMessage(message)
    suspend fun insertAssignment(assignment: AssignmentEntity) = dao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: AssignmentEntity) = dao.updateAssignment(assignment)

    // Demo Videos Repo logic
    val allDemoVideos: Flow<List<DemoVideoEntity>> = dao.getAllDemoVideos()
    suspend fun insertDemoVideo(video: DemoVideoEntity) = dao.insertDemoVideo(video)
    suspend fun deleteDemoVideo(id: Int) = dao.deleteDemoVideo(id)

    // Upcoming Demos Repo logic
    val allUpcomingDemos: Flow<List<UpcomingDemoEntity>> = dao.getAllUpcomingDemos()
    suspend fun insertUpcomingDemo(demo: UpcomingDemoEntity) = dao.insertUpcomingDemo(demo)
    suspend fun insertUpcomingDemos(demos: List<UpcomingDemoEntity>) = dao.insertUpcomingDemos(demos)

    // Enquiry Repo logic
    val allEnquiries: Flow<List<EnquiryEntity>> = dao.getAllEnquiries()
    suspend fun insertEnquiry(enquiry: EnquiryEntity) = dao.insertEnquiry(enquiry)

    // Simulates Email/SMS/CRM confirmation upon Enquiry Submit
    fun simulateEnquiryNotifications(enquiry: EnquiryEntity): List<String> {
        val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(enquiry.timestamp))
        return listOf(
            "📨 [CRM DATABASE INTERACTION]:\nSuccessfully indexed enquiry from ${enquiry.name} (${enquiry.email}) in local Room persistence securely at $timeStr.",
            "📧 [EMAIL CONFIRMATION Sent to ${enquiry.email}]:\nDear ${enquiry.name},\nThank you for reaching out to F-TEC Kamla Nagar! One of our career counselors will review your query:\n\"${enquiry.message}\"\nand contact you shortly at this email address.",
            "🔔 [BACKEND ADMIN NOTIFIED]:\n[ROUTE TO CRM SUCCESSFUL] Created enquiry ticket #${kotlin.math.abs(enquiry.hashCode()) % 100000} and assigned to Counselor. Status: Routed to CRM.",
            "💬 [WHATSAPP ROUTING DISPATCHED]:\nNew lead details sent directly to the F-TEC Admissions Desk WhatsApp (+91 9027599535) for instant response routing.",
            "📱 [SMS DESK NOTIFIED]:\nNew lead ${enquiry.name} (${enquiry.email}) dispatched to Kamla Nagar reception (011-42481242)."
        )
    }

    // Prepopulate Courses
    suspend fun prepopulateCoursesIfNeeded() {
        val currentCourses = allCourses.first()
        if (currentCourses.isEmpty()) {
            val courses = listOf(
                CourseEntity(
                    id = "data_analytics",
                    title = "Data Analytics",
                    overview = "Master modern business intelligence and data visualization. Learn to turn raw data into strategic business insights using advanced industry toolkits.",
                    syllabus = "Introduction to Analytics, Data Cleaning in Excel, SQL Database Querying, Data Visualization with Tableau & Power BI, Statistical Foundations, Capstone Project.",
                    duration = "3 Months",
                    fees = 25000,
                    emiOption = "₹8,333 / month EMI",
                    liveProjects = 4,
                    hasPlacementSupport = true,
                    trainer = "Dr. Amit Sharma (Ex-Microsoft)",
                    category = "Data Science",
                    rating = 4.8f
                ),
                CourseEntity(
                    id = "data_science",
                    title = "Data Science Professional",
                    overview = "Formulate mathematical models and develop deep analytical techniques to process large structured and unstructured datasets.",
                    syllabus = "Python Programming, Data Wrangling (Pandas & NumPy), Exploratory Data Analysis, Applied Statistics, Machine Learning Models, Big Data with Spark, Deep Learning Intro.",
                    duration = "6 Months",
                    fees = 45000,
                    emiOption = "₹7,500 / month EMI",
                    liveProjects = 6,
                    hasPlacementSupport = true,
                    trainer = "Ms. Priya Patel (Ex-Amazon Data Scientist)",
                    category = "Data Science",
                    rating = 4.9f
                ),
                CourseEntity(
                    id = "generative_ai",
                    title = "Generative AI",
                    overview = "Dive deep into the world of Large Language Models (LLMs), Diffusion Models, and how to fine-tune pre-trained architectures for specific enterprise domains.",
                    syllabus = "Transformer Architecture, GPT and Claude APIs, LangChain Framework, Vector Databases (ChromaDB, Pinecone), Retrieval Augmented Generation (RAG), Fine-Tuning LLMs, Image Synthesis.",
                    duration = "2 Months",
                    fees = 35000,
                    emiOption = "₹17,500 / month EMI",
                    liveProjects = 3,
                    hasPlacementSupport = true,
                    trainer = "Dr. Rajeev Nair (AI Research Lead)",
                    category = "Artificial Intelligence",
                    rating = 4.95f
                ),
                CourseEntity(
                    id = "agentic_ai",
                    title = "Agentic AI & Multi-Agent Systems",
                    overview = "The next evolution of AI. Build self-directed AI agents capable of planning, using external tools, and collaborating together to solve highly complex tasks.",
                    syllabus = "AI Agentic Architectures, Tool-Calling & Function Calling, AutoGen Framework, CrewAI for Multi-Agent Workflows, State Management in Agents, Memory Preservation, Real-world Deployment.",
                    duration = "2 Months",
                    fees = 38000,
                    emiOption = "₹19,000 / month EMI",
                    liveProjects = 3,
                    hasPlacementSupport = true,
                    trainer = "Mr. Kabir Roy (Founder, AgenticLabs)",
                    category = "Artificial Intelligence",
                    rating = 4.97f
                ),
                CourseEntity(
                    id = "web_dev",
                    title = "Full Stack Web Development",
                    overview = "Become a full-stack developer capable of building lightning-fast, secure, and production-grade responsive web architectures from database to UI.",
                    syllabus = "HTML5 & CSS3, Modern JavaScript (ES6+), React.js & Redux, Node.js & Express.js, Databases (PostgreSQL & MongoDB), REST APIs & GraphQL, AWS S3 & Docker Deployment.",
                    duration = "6 Months",
                    fees = 30000,
                    emiOption = "₹5,000 / month EMI",
                    liveProjects = 8,
                    hasPlacementSupport = true,
                    trainer = "Mr. Rohan Mehta (Senior Developer, F-TEC)",
                    category = "Development",
                    rating = 4.7f
                ),
                CourseEntity(
                    id = "digital_marketing",
                    title = "Digital Marketing & Growth Hacking",
                    overview = "Master online customer acquisition, brand-building, and ROI optimization. Learn programmatic advertising, keyword optimization, and funnel conversion.",
                    syllabus = "Search Engine Optimization (SEO), Google Ads & PPC, Social Media Marketing, Email Campaign Design, Analytics & Google Tag Manager, AI Tools in Marketing.",
                    duration = "3 Months",
                    fees = 15000,
                    emiOption = "₹5,000 / month EMI",
                    liveProjects = 5,
                    hasPlacementSupport = true,
                    trainer = "Ms. Sneha Kapoor (Growth Specialist)",
                    category = "Business",
                    rating = 4.6f
                ),
                CourseEntity(
                    id = "graphics_design",
                    title = "Graphics & UI/UX Designing",
                    overview = "Create highly engaging visual materials and intuitive interface designs. Express brand narratives through typography, layouts, and interactive design.",
                    syllabus = "Design Principles, Adobe Photoshop, Adobe Illustrator, Figma for UI/UX, Typography, Brand Identity Design, Interactive Prototyping.",
                    duration = "4 Months",
                    fees = 18000,
                    emiOption = "₹4,500 / month EMI",
                    liveProjects = 6,
                    hasPlacementSupport = true,
                    trainer = "Mr. Vicky Malhotra (Creative Director)",
                    category = "Design",
                    rating = 4.75f
                ),
                CourseEntity(
                    id = "tally_gst",
                    title = "Tally Prime with GST",
                    overview = "Become a professional accountant with comprehensive mastery over financial reporting, taxation compliance, inventory controls, and GST filing inside Tally Prime.",
                    syllabus = "Accounting Principles, Tally Prime Interface, Ledgers & Voucher Entries, GST Calculations, E-way Bills, TDS & TCS, Financial Statements, Audit Logs.",
                    duration = "2 Months",
                    fees = 12000,
                    emiOption = "₹6,000 / month EMI",
                    liveProjects = 3,
                    hasPlacementSupport = true,
                    trainer = "CA Sandeep Gupta (Chartered Accountant)",
                    category = "Accounting",
                    rating = 4.8f
                ),
                CourseEntity(
                    id = "advanced_excel",
                    title = "Advanced Excel for Business",
                    overview = "Unlock the ultimate productivity potential of Excel. Build advanced interactive spreadsheets, dynamic macro-powered calculators, and robust summary tools.",
                    syllabus = "VLOOKUP & INDEX-MATCH, Pivot Tables & Slicers, Logical and Financial Formulas, Power Query for Data Transformation, VBA Macros, Dashboard Design.",
                    duration = "1 Month",
                    fees = 6000,
                    emiOption = "No Cost EMI Available",
                    liveProjects = 2,
                    hasPlacementSupport = false,
                    trainer = "Mrs. Neha Bajaj (Excel Specialist)",
                    category = "Business",
                    rating = 4.7f
                ),
                CourseEntity(
                    id = "english_speaking",
                    title = "English Speaking & Professional Communication",
                    overview = "Conquer your fear of public speaking. Accelerate your career with elite presentation skills, structured conversational fluency, and executive charisma.",
                    syllabus = "Grammar Foundations, Accent Correction, Conversational Drills, Interview Presentation Skills, Group Discussion Prep, Corporate Writing Ethics.",
                    duration = "2 Months",
                    fees = 8000,
                    emiOption = "No Cost EMI Available",
                    liveProjects = 4,
                    hasPlacementSupport = true,
                    trainer = "Ms. Reema Sen (Corporate Communications Coach)",
                    category = "Soft Skills",
                    rating = 4.9f
                ),
                CourseEntity(
                    id = "python_prog",
                    title = "Python Programming Foundations",
                    overview = "The baseline for modern technology. Write clean, readable, object-oriented code to automate everyday workflows or build massive computing applications.",
                    syllabus = "Syntax & Operators, Flow Control, Functions & Modules, Object-Oriented Programming (OOP), File Handling, APIs, Intro to Data Libraries (NumPy).",
                    duration = "2 Months",
                    fees = 10000,
                    emiOption = "₹5,000 / month EMI",
                    liveProjects = 3,
                    hasPlacementSupport = true,
                    trainer = "Mr. Rohan Mehta (Senior Developer, F-TEC)",
                    category = "Development",
                    rating = 4.82f
                ),
                CourseEntity(
                    id = "machine_learning",
                    title = "Machine Learning Engineering",
                    overview = "Construct mathematical models from high-dimensional data. Master supervised and unsupervised learning, dimension reduction, and pipeline deployment.",
                    syllabus = "Supervised Learning (Regression & Classification), Decision Trees & Random Forests, Support Vector Machines, Clustering (K-Means), Overfitting & Regularization, ML Pipelines.",
                    duration = "4 Months",
                    fees = 32000,
                    emiOption = "₹8,000 / month EMI",
                    liveProjects = 5,
                    hasPlacementSupport = true,
                    trainer = "Dr. Amit Sharma (Ex-Microsoft)",
                    category = "Data Science",
                    rating = 4.88f
                ),
                CourseEntity(
                    id = "power_bi",
                    title = "Power BI Mastery",
                    overview = "Convert complex enterprise metrics into clean, interactive analytics. Learn the DAX formula language and build highly informative dashboards.",
                    syllabus = "Power BI Desktop Interface, Connecting Data Sources, Data Modeling, DAX Expressions, Interactive Visualizations, Power BI Service & Publishing.",
                    duration = "1.5 Months",
                    fees = 10000,
                    emiOption = "₹5,000 / month EMI",
                    liveProjects = 3,
                    hasPlacementSupport = true,
                    trainer = "Mrs. Neha Bajaj (BI Developer)",
                    category = "Data Science",
                    rating = 4.76f
                ),
                CourseEntity(
                    id = "sql_databases",
                    title = "SQL Database Engineering",
                    overview = "Learn to store, update, query, and optimize enterprise relational database clusters. Master complex joins, subqueries, indexing, and procedures.",
                    syllabus = "Relational Database Concepts, DDL & DML Commands, Joins & Subqueries, Aggregate Functions, Database Indexes, Views & Triggers, Performance Tuning.",
                    duration = "1.5 Months",
                    fees = 8000,
                    emiOption = "No Cost EMI",
                    liveProjects = 2,
                    hasPlacementSupport = true,
                    trainer = "Ms. Priya Patel (Ex-Amazon)",
                    category = "Development",
                    rating = 4.85f
                ),
                CourseEntity(
                    id = "prompt_eng",
                    title = "Prompt Engineering Specialist",
                    overview = "The art of speaking to AI. Learn the exact prompt patterns, roleplay prompts, chain-of-thought methodologies, and context formatting keys.",
                    syllabus = "Zero-shot and Few-shot Prompts, Chain-of-Thought (CoT) Prompting, Roleplay & Context Structuring, Jailbreak Mitigations, Prompt Security, Automating with Prompts.",
                    duration = "1 Month",
                    fees = 8000,
                    emiOption = "No Cost EMI",
                    liveProjects = 2,
                    hasPlacementSupport = false,
                    trainer = "Dr. Rajeev Nair (AI Lead)",
                    category = "Artificial Intelligence",
                    rating = 4.91f
                ),
                CourseEntity(
                    id = "context_eng",
                    title = "Context Engineering",
                    overview = "Master structural database querying, Retrieval Augmented Generation (RAG) vectorization, and managing state across hundreds of page-long LLM instructions.",
                    syllabus = "Structure of LLM Context Windows, Chunking Algorithms, Embedding Generators, Vector Databases, Context Compression Techniques, Evaluation Metrics for Context.",
                    duration = "1.5 Months",
                    fees = 15000,
                    emiOption = "₹10,000 / month EMI",
                    liveProjects = 3,
                    hasPlacementSupport = true,
                    trainer = "Mr. Kabir Roy (AgenticLabs)",
                    category = "Artificial Intelligence",
                    rating = 4.93f
                )
            )
            dao.insertCourses(courses)
        }
    }

    // Prepopulate default roles/users for easy testing
    suspend fun prepopulateUsersIfNeeded() {
        if (getUserByEmail("ranjeetrajput6696@gmail.com") == null) {
            dao.insertUser(UserEntity("ranjeetrajput6696@gmail.com", "Ranjeet Rajput", "9027599535", "STUDENT", "Python Programming Foundations, Data Analytics, Tally Prime with GST", ""))
        }
        if (getUserByEmail("student@ftec.com") == null) {
            dao.insertUser(UserEntity("student@ftec.com", "Ranjeet Rajput", "9876543210", "STUDENT", "Python, Excel, SQL", ""))
        }
        if (getUserByEmail("faculty@ftec.com") == null) {
            dao.insertUser(UserEntity("faculty@ftec.com", "Dr. Amit Sharma", "011-42481242", "FACULTY", "Machine Learning, Python, Power BI", ""))
        }
        if (getUserByEmail("admin@ftec.com") == null) {
            dao.insertUser(UserEntity("admin@ftec.com", "Institute Director", "011-42481242", "ADMIN", "Management, Leadership", ""))
        }
    }

    // Prepopulate default student demo bookings
    suspend fun prepopulateDemoBookingsIfNeeded() {
        val currentBookings = dao.getAllDemoBookings().first()
        if (currentBookings.isEmpty()) {
            val defaultBookings = listOf(
                DemoBookingEntity(
                    fullName = "Ranjeet Rajput",
                    email = "ranjeetrajput6696@gmail.com",
                    mobile = "9027599535",
                    courseInterested = "Python Programming Foundations",
                    preferredDate = "2026-06-29",
                    preferredTime = "05:30 PM - 07:00 PM",
                    status = "Pending"
                ),
                DemoBookingEntity(
                    fullName = "Amit Kumar",
                    email = "amit.k@ftec.com",
                    mobile = "9876543210",
                    courseInterested = "Data Analytics",
                    preferredDate = "2026-06-30",
                    preferredTime = "04:00 PM - 05:30 PM",
                    status = "Attended"
                ),
                DemoBookingEntity(
                    fullName = "Neha Sharma",
                    email = "neha@gmail.com",
                    mobile = "9012345678",
                    courseInterested = "Tally Prime with GST",
                    preferredDate = "2026-07-02",
                    preferredTime = "03:00 PM - 04:30 PM",
                    status = "Completed"
                )
            )
            for (booking in defaultBookings) {
                dao.insertDemoBooking(booking)
            }
        }
    }

    // Prepopulate high-quality Course Demo Videos out-of-the-box
    suspend fun prepopulateDemoVideosIfNeeded() {
        val currentVideos = dao.getAllDemoVideos().first()
        if (currentVideos.isEmpty()) {
            val defaultVideos = listOf(
                DemoVideoEntity(
                    courseId = "data_science",
                    courseTitle = "Data Science Professional",
                    videoTitle = "Introduction to Machine Learning Models",
                    videoUrl = "https://www.youtube.com/embed/HcqpanDadyQ",
                    description = "Learn the difference between Supervised and Unsupervised Learning. Master the intuition behind Linear Regression, decision boundaries, and clustering.",
                    duration = "12:45",
                    uploadedBy = "Ms. Priya Patel (Ex-Amazon)"
                ),
                DemoVideoEntity(
                    courseId = "python_prog",
                    courseTitle = "Python Programming Foundations",
                    videoTitle = "Mastering Loops and Functions in Python",
                    videoUrl = "https://www.youtube.com/embed/rfscVS0vtbw",
                    description = "Understand the syntax of modern for-loops, conditional list comprehensions, and custom python functions with proper docstrings.",
                    duration = "15:20",
                    uploadedBy = "Mr. Rohan Mehta (Senior Dev)"
                ),
                DemoVideoEntity(
                    courseId = "advanced_excel",
                    courseTitle = "Advanced Excel for Business",
                    videoTitle = "Pivot Tables & Slicers Quick Start Guide",
                    videoUrl = "https://www.youtube.com/embed/3v_707t0Hks",
                    description = "Construct highly interactive spreadsheets to summarize millions of records instantly. Pair with visual Slicers to build live business dashboards.",
                    duration = "08:15",
                    uploadedBy = "Mrs. Neha Bajaj (Excel Expert)"
                ),
                DemoVideoEntity(
                    courseId = "tally_gst",
                    courseTitle = "Tally Prime with GST",
                    videoTitle = "Step-by-Step GST Configuration & Filings",
                    videoUrl = "https://www.youtube.com/embed/bL7XorPZ_5g",
                    description = "Configure tax rates, record CGST/SGST ledger entries, generate automatic invoice tallies, and audit trial compliance records effortlessly.",
                    duration = "18:40",
                    uploadedBy = "CA Sandeep Gupta (Chartered Accountant)"
                )
            )
            for (video in defaultVideos) {
                dao.insertDemoVideo(video)
            }
        }
    }

    // Prepopulate upcoming expert demo schedule
    suspend fun prepopulateUpcomingDemosIfNeeded() {
        val currentDemos = dao.getAllUpcomingDemos().first()
        if (currentDemos.isEmpty()) {
            val defaultDemos = listOf(
                UpcomingDemoEntity(
                    courseId = "generative_ai",
                    courseTitle = "Generative AI Foundations",
                    date = "Mon, Jun 29",
                    time = "05:30 PM - 07:00 PM",
                    instructorName = "Dr. Rajeev Nair",
                    instructorTitle = "AI Research Lead & Ex-IIT Coordinator",
                    availableSeats = 14
                ),
                UpcomingDemoEntity(
                    courseId = "data_analytics",
                    courseTitle = "Data Analytics bootcamp",
                    date = "Tue, Jun 30",
                    time = "04:00 PM - 05:30 PM",
                    instructorName = "Dr. Amit Sharma",
                    instructorTitle = "Ex-Microsoft Chief Analyst",
                    availableSeats = 18
                ),
                UpcomingDemoEntity(
                    courseId = "web_dev",
                    courseTitle = "Full Stack Web Mastery",
                    date = "Wed, Jul 01",
                    time = "06:00 PM - 07:30 PM",
                    instructorName = "Mr. Rohan Mehta",
                    instructorTitle = "Senior Dev & F-TEC Technical Head",
                    availableSeats = 8
                ),
                UpcomingDemoEntity(
                    courseId = "tally_gst",
                    courseTitle = "Tally Prime with GST Setup",
                    date = "Thu, Jul 02",
                    time = "03:00 PM - 04:30 PM",
                    instructorName = "CA Sandeep Gupta",
                    instructorTitle = "Senior Practicing Chartered Accountant",
                    availableSeats = 22
                )
            )
            dao.insertUpcomingDemos(defaultDemos)
        }
    }

    // Mock Company Job Listings for Placements Tab
    val jobListingsList = listOf(
        JobListing("1", "Junior Data Analyst", "Tech Mahindra", "Noida, India", "₹4.5 - ₹6.5 LPA", listOf("SQL", "Power BI", "Excel"), "Looking for a proactive Data Analyst to analyze performance metrics and compile visual reports.", "TM"),
        JobListing("2", "AI Engineer", "Cognizant AI Labs", "Gurugram, India", "₹12 - ₹18 LPA", listOf("Generative AI", "Python Programming", "Prompt Engineering"), "Exciting opportunity to build enterprise-level LLM applications and RAG systems.", "CG"),
        JobListing("3", "Associate Data Scientist", "Wipro Technologies", "Delhi NCR", "₹6 - ₹9 LPA", listOf("Python Programming", "Machine Learning", "SQL"), "Develop algorithms and predictive models using Python, regression, and tree-based models.", "WP"),
        JobListing("4", "Junior Web Developer", "Infosys Ltd", "Bengaluru, India (Remote)", "₹4 - ₹6 LPA", listOf("Web Development", "SQL"), "Join our team to build next-generation web platforms using JavaScript, HTML, CSS, and database frameworks.", "IF"),
        JobListing("5", "Accounts Executive", "Lenskart Solutions", "Delhi, India", "₹3.5 - ₹4.5 LPA", listOf("Tally Prime with GST", "Advanced Excel"), "Manage day-to-day corporate ledger entries, GST audits, and payroll filing in Tally Prime.", "LK"),
        JobListing("6", "Digital Marketing Specialist", "Zomato", "Gurugram, India", "₹5 - ₹8 LPA", listOf("Digital Marketing"), "Lead local content SEO strategy, social media campaigns, and optimize paid marketing funnels.", "ZM")
    )

    // Simulate Resume ATS Score Checker Offline Keyword Matcher
    fun analyzeResumeATS(skillsInUserResume: String): Int {
        val resumeText = skillsInUserResume.lowercase()
        var matchCount = 0
        val importantKeywords = listOf(
            "python", "data science", "sql", "machine learning", "excel", "power bi", "tally", "gst", 
            "javascript", "react", "html", "css", "seo", "marketing", "tableau", "deep learning", 
            "generative ai", "rag", "agents", "prompt engineering", "analytics", "statistics", "databases"
        )
        for (keyword in importantKeywords) {
            if (resumeText.contains(keyword)) {
                matchCount++
            }
        }
        if (matchCount == 0) return 25
        val score = 25 + (matchCount * 10)
        return score.coerceIn(15, 98)
    }

    // Simulates Email/SMS/WhatsApp confirmation upon Demo Booking
    fun simulateBookingNotifications(booking: DemoBookingEntity): List<String> {
        val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(booking.bookedAt))
        return listOf(
            "📧 [EMAIL CONFIRMATION Sent to ${booking.email}]:\nDear ${booking.fullName},\nYour Free Demo for '${booking.courseInterested}' at F-TEC Institute is booked for ${booking.preferredDate} at ${booking.preferredTime}.\nJoin link and location will be sent shortly.",
            "💬 [WHATSAPP CONFIRMATION Sent to +91 ${booking.mobile}]:\nHi ${booking.fullName}! F-TEC Institute welcomes you! Your demo for ${booking.courseInterested} is confirmed on ${booking.preferredDate} - ${booking.preferredTime}. Tap here to chat with our counselor: https://wa.me/919027599535",
            "📱 [SMS REMINDER Configured for +91 ${booking.mobile}]:\nRemind Student ${booking.fullName} 2 hours prior to ${booking.preferredDate} ${booking.preferredTime}. F-TEC Kamla Nagar (011-42481242).",
            "🔔 [ADMIN NOTIFIED]:\nNew Demo Registration! Name: ${booking.fullName}, Mobile: ${booking.mobile}, Course: ${booking.courseInterested}. Time: $timeStr"
        )
    }
}
