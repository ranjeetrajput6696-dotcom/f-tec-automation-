package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.InstituteViewModel

// Sealed class representing navigation tabs
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Courses : Screen("courses", "Courses", Icons.Default.List)
    object Portal : Screen("portal", "Portal", Icons.Default.Person)
    object Placement : Screen("placement", "Placement", Icons.Default.Build)
    object AIAdvisor : Screen("ai_advisor", "AI Advisor", Icons.Default.Face)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer() {
    val viewModel: InstituteViewModel = viewModel()
    var currentTab by remember { mutableStateOf<Screen>(Screen.Home) }
    val context = LocalContext.current

    // Observe StateFlows
    val coursesList by viewModel.courses.collectAsState()
    val demoBookingsList by viewModel.demoBookings.collectAsState()
    val paymentsList by viewModel.payments.collectAsState()
    val enrollmentsList by viewModel.enrollments.collectAsState()
    val assignmentsList by viewModel.assignments.collectAsState()

    val myEnrollmentsList by viewModel.myEnrollments.collectAsState()
    val myPaymentsList by viewModel.myPayments.collectAsState()
    val myAssignmentsList by viewModel.myAssignments.collectAsState()

    var activeCourseForDetail by remember { mutableStateOf<CourseEntity?>(null) }
    var isBookingDialogOpen by remember { mutableStateOf(false) }
    var selectedCourseForBooking by remember { mutableStateOf("") }
    var isContactDialogOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sticky_nav_bar")
            ) {
                Column {
                    // Logo Area & Quick Contact Icon
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Logo Area
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .clickable { currentTab = Screen.Home }
                                .testTag("logo_area")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "F-TEC Logo",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "F-TEC",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "KAMLA NAGAR • DELHI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }

                        // Right Corner Quick Actions
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Pulse Alert Box
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                            // Call Shortcut Avatar
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondary)
                                    .clickable {
                                        try {
                                            val phoneIntent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:01142481242")
                                            }
                                            context.startActivity(phoneIntent)
                                        } catch (e: Exception) {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            val clip = android.content.ClipData.newPlainText("F-TEC Landline", "011-42481242")
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied landline 011-42481242 to clipboard. No dialer found.", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "JD",
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), thickness = 1.dp)

                    // Navigation Links Area (Sticky under logo)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val navLinks = listOf(
                            Triple("Home", Screen.Home, "nav_link_home"),
                            Triple("Courses", Screen.Courses, "nav_link_courses"),
                            Triple("Student Portal", Screen.Portal, "nav_link_portal"),
                            Triple("Contact Us", null, "nav_link_contact")
                        )

                        navLinks.forEach { (title, screen, tag) ->
                            val isSelected = screen != null && currentTab == screen
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFF1E293B) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color(0xFF22D3EE).copy(alpha = 0.3f) else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        if (screen != null) {
                                            currentTab = screen
                                        } else {
                                            isContactDialogOpen = true
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .testTag(tag)
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF22D3EE) else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFF1E293B), thickness = 1.dp)
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), thickness = 1.dp)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("bottom_nav")
                ) {
                    val screens = listOf(
                        Screen.Home,
                        Screen.Courses,
                        Screen.Portal,
                        Screen.Placement,
                        Screen.AIAdvisor
                    )
                    screens.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                            selected = currentTab == screen,
                            onClick = { currentTab = screen },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier.testTag("nav_tab_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main content transition
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "tab_animation"
            ) { targetScreen ->
                when (targetScreen) {
                    Screen.Home -> HomeScreen(
                        viewModel = viewModel,
                        coursesList = coursesList,
                        onExploreCourses = { currentTab = Screen.Courses },
                        onBookDemo = { course ->
                            selectedCourseForBooking = course
                            isBookingDialogOpen = true
                        }
                    )
                    Screen.Courses -> CoursesScreen(
                        viewModel = viewModel,
                        coursesList = coursesList,
                        onCourseSelected = { activeCourseForDetail = it },
                        onBookDemo = { course ->
                            selectedCourseForBooking = course
                            isBookingDialogOpen = true
                        }
                    )
                    Screen.Portal -> PortalScreen(
                        viewModel = viewModel,
                        enrollmentsList = enrollmentsList,
                        assignmentsList = assignmentsList,
                        paymentsList = paymentsList,
                        myEnrollmentsList = myEnrollmentsList,
                        myPaymentsList = myPaymentsList,
                        myAssignmentsList = myAssignmentsList,
                        demoBookingsList = demoBookingsList,
                        coursesList = coursesList,
                        onBookDemo = {
                            selectedCourseForBooking = "Any Course"
                            isBookingDialogOpen = true
                        }
                    )
                    Screen.Placement -> PlacementPortalScreen(
                        viewModel = viewModel,
                        coursesList = coursesList
                    )
                    Screen.AIAdvisor -> AIAdvisorScreen(
                        viewModel = viewModel
                    )
                }
            }

            // Global Booking dialog
            if (isBookingDialogOpen) {
                FreeDemoBookingDialog(
                    initialCourse = selectedCourseForBooking,
                    coursesList = coursesList,
                    onDismiss = { isBookingDialogOpen = false },
                    onConfirm = { name, email, mobile, course, date, time ->
                        viewModel.bookFreeDemo(name, email, mobile, course, date, time)
                        isBookingDialogOpen = false
                    }
                )
            }

            // Contact Us Dialog
            if (isContactDialogOpen) {
                ContactUsDialog(
                    onDismiss = { isContactDialogOpen = false },
                    onSubmitEnquiry = { name, email, message ->
                        viewModel.submitEnquiry(name, email, message)
                        Toast.makeText(context, "Thank you, $name! Your enquiry has been received and routed to CRM.", Toast.LENGTH_LONG).show()
                        isContactDialogOpen = false
                    }
                )
            }

            // Course details sheet
            activeCourseForDetail?.let { course ->
                CourseDetailSheet(
                    course = course,
                    isEnrolled = myEnrollmentsList.any { it.courseId == course.id },
                    onDismiss = { activeCourseForDetail = null },
                    onEnroll = {
                        viewModel.enrollInCourse(course.id)
                        Toast.makeText(context, "Successfully Enrolled in ${course.title}!", Toast.LENGTH_SHORT).show()
                    },
                    onBookDemo = {
                        selectedCourseForBooking = course.title
                        isBookingDialogOpen = true
                        activeCourseForDetail = null
                    }
                )
            }

            // Demo booking simulation output modal
            if (viewModel.bookingStatusLogs.isNotEmpty()) {
                SimulatedNotificationsDialog(
                    logs = viewModel.bookingStatusLogs,
                    onDismiss = { viewModel.clearBookingLogs() }
                )
            }

            // Payment success / invoice sheet
            if (viewModel.isPaymentSuccessSheetVisible && viewModel.generatedReceipt != null) {
                InvoiceReceiptDialog(
                    receipt = viewModel.generatedReceipt!!,
                    course = coursesList.firstOrNull { it.id == viewModel.generatedReceipt!!.courseId },
                    onDismiss = { viewModel.isPaymentSuccessSheetVisible = false }
                )
            }

            // Active course UPI payment form sheet
            viewModel.activePaymentCourse?.let { course ->
                UPIPaymentDialog(
                    course = course,
                    onDismiss = { viewModel.activePaymentCourse = null },
                    onPay = { utr ->
                        viewModel.processUPIPayment(course, course.fees / 3, utr)
                    }
                )
            }
        }
    }
}

// ==========================================
// 1. HOME SCREEN
// ==========================================
@Composable
fun HomeScreen(
    viewModel: InstituteViewModel,
    coursesList: List<CourseEntity>,
    onExploreCourses: () -> Unit,
    onBookDemo: (String) -> Unit
) {
    val context = LocalContext.current
    val myEnrollmentsList by viewModel.myEnrollments.collectAsState()
    val demoVideosList by viewModel.demoVideos.collectAsState()
    val demoBookingsList by viewModel.demoBookings.collectAsState()
    val upcomingDemosList by viewModel.upcomingDemos.collectAsState()

    var activeDemoVideoForPlaying by remember { mutableStateOf<DemoVideoEntity?>(null) }
    var isUploadDialogOpen by remember { mutableStateOf(false) }
    var activeDemoClassForStream by remember { mutableStateOf<DemoBookingEntity?>(null) }
    var launchCallWithDialog by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_scroll"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // AI Hero Section (with linear gradient, badge, bold title, and premium buttons)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF22D3EE))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                    .testTag("hero_section")
            ) {
                // Decorative circle gradients for design depth
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 16.dp, y = 16.dp)
                        .size(120.dp)
                        .background(Color(0xFF22D3EE).copy(alpha = 0.25f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-16).dp, y = (-16).dp)
                        .size(96.dp)
                        .background(Color(0xFF2563EB).copy(alpha = 0.2f), CircleShape)
                )

                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(100.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "AI-POWERED LEARNING",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Master Generative AI & Professional Skills",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Upgrade your future with industry expert training and placement support.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onBookDemo("Any Course") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("btn_book_demo")
                        ) {
                            Text("Book Free Demo", color = Color(0xFF2563EB), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = onExploreCourses,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB).copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("btn_explore_courses")
                        ) {
                            Text("Explore Courses", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    // WhatsApp floating integration inside Hero
                    Button(
                        onClick = {
                            val chatUri = Uri.parse("https://wa.me/919027599535?text=Hi%20F-TEC%20Institute%2C%20I%20want%20to%20know%20more%20about%20your%20career%20courses.")
                            val whatsappIntent = Intent(Intent.ACTION_VIEW, chatUri)
                            context.startActivity(whatsappIntent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("btn_whatsapp")
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp Support", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Placement & Stats Grid (Asymmetrical 2x2 Slate cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 1
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("95%", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color(0xFF22D3EE))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("PLACEMENT RATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                        }
                    }
                    // Card 2
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("500+", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("HIRING PARTNERS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 3
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("15K+", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color(0xFF22D3EE))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("TRAINED ALUMNI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                        }
                    }
                    // Card 4
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("4.9★", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("GOOGLE RATING", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                        }
                    }
                }
            }
        }

        // Quick Actions Services Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quick Actions", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFCBD5E1))
                    Text(
                        "View All",
                        fontSize = 12.sp,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onExploreCourses() }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val quickActions = listOf(
                        Triple("Mock Test", Icons.Default.List, Screen.Courses),
                        Triple("Live Class", Icons.Default.PlayArrow, Screen.Portal),
                        Triple("Fees", Icons.Default.Lock, Screen.Portal),
                        Triple("Portal", Icons.Default.Person, Screen.Portal)
                    )
                    quickActions.forEach { action ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    // Navigate to matching screen or actions
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF1E293B))
                                    .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    action.second,
                                    contentDescription = action.first,
                                    tint = Color(0xFF22D3EE),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                action.first,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Active Course Progress Card
        item {
            val activeCourseTitle = myEnrollmentsList.firstOrNull()?.let { enrollment ->
                coursesList.firstOrNull { it.id == enrollment.courseId }?.title
            } ?: "Data Analytics & SQL"
            val progressVal = if (myEnrollmentsList.isNotEmpty()) 0.45f else 0.75f
            val progressPercent = (progressVal * 100).toInt()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Build,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeCourseTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = progressVal,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text("$progressPercent%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // ----------------------------------------------------------------
        // 1. SCHEDULED DEMO CLASSES
        // ----------------------------------------------------------------
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Your Scheduled Demo Classes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                val myBookings = demoBookingsList.filter { 
                    it.email.lowercase() == viewModel.currentUserEmail.lowercase() || 
                    viewModel.currentUserRole == "ADMIN" || 
                    viewModel.currentUserRole == "FACULTY"
                }
                
                if (myBookings.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF334155).copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "You haven't booked any personal live demo classes yet. Explore the expert-led upcoming schedule below to book one!",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8),
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        myBookings.forEach { booking ->
                            val statusColors = when (booking.status) {
                                "Pending" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
                                "Attended" -> Color(0xFFD1FAE5) to Color(0xFF047857)
                                "Completed" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
                                else -> MaterialTheme.colorScheme.outline to MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp, 
                                        color = statusColors.second.copy(alpha = 0.3f), 
                                        shape = RoundedCornerShape(20.dp)
                                    ),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = statusColors.first,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                booking.status.uppercase(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = statusColors.second
                                            )
                                        }
                                        
                                        // Quick Call connect
                                        IconButton(
                                            onClick = {
                                                launchCallWithDialog = "011-42481242"
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Phone,
                                                contentDescription = "Call counselor",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        booking.courseInterested,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            booking.preferredDate,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            booking.preferredTime,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                activeDemoClassForStream = booking
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(36.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Join Live Demo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        
                                        OutlinedButton(
                                            onClick = {
                                                launchCallWithDialog = "011-42481242"
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier.weight(1.5f).height(36.dp)
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reschedule via Reception", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ----------------------------------------------------------------
        // 1.5. UPCOMING INSTITUTE DEMO SCHEDULE (EXPERT CALENDAR)
        // ----------------------------------------------------------------
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Upcoming Demo Classes Schedule",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                if (upcomingDemosList.isEmpty()) {
                    Text("No upcoming sessions scheduled at the moment.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        upcomingDemosList.forEach { demo ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                    .testTag("demo_schedule_card_${demo.id}"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = demo.courseTitle,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Trainer: ${demo.instructorName}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF22D3EE),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = demo.instructorTitle,
                                                fontSize = 9.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                        
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF22D3EE).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${demo.availableSeats} Seats Left",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF22D3EE)
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Spacer(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(Color(0xFF334155).copy(alpha = 0.5f))
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DateRange,
                                                    contentDescription = null,
                                                    tint = Color(0xFF94A3B8),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(demo.date, fontSize = 11.sp, color = Color(0xFFCBD5E1), fontWeight = FontWeight.Medium)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color(0xFF94A3B8),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(demo.time, fontSize = 11.sp, color = Color(0xFFCBD5E1), fontWeight = FontWeight.Medium)
                                            }
                                        }
                                        
                                        val isAlreadyBooked = demoBookingsList.any { 
                                            it.courseInterested.lowercase() == demo.courseTitle.lowercase() &&
                                            it.email.lowercase() == viewModel.currentUserEmail.lowercase()
                                        }
                                        
                                        Button(
                                            onClick = {
                                                if (!isAlreadyBooked) {
                                                    viewModel.bookFreeDemo(
                                                        fullName = viewModel.currentUserName,
                                                        email = viewModel.currentUserEmail,
                                                        mobile = viewModel.currentUserMobile,
                                                        course = demo.courseTitle,
                                                        date = demo.date,
                                                        time = demo.time
                                                    )
                                                    Toast.makeText(context, "Successfully booked Free Demo for ${demo.courseTitle}!", Toast.LENGTH_LONG).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isAlreadyBooked) Color(0xFF1E293B) else Color(0xFF22D3EE),
                                                contentColor = if (isAlreadyBooked) Color(0xFF64748B) else Color(0xFF0F172A)
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("btn_quick_book_${demo.id}")
                                        ) {
                                            Text(
                                                text = if (isAlreadyBooked) "Booked ✓" else "Register Free",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Popular Courses Scrolling list
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Trending Certifications",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = onExploreCourses) {
                        Text("See All 16")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(coursesList.take(6)) { course ->
                        Card(
                            modifier = Modifier
                                .width(240.dp)
                                .clickable { onExploreCourses() }
                                .border(1.dp, Color(0xFF334155).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            Color(0xFF2563EB).copy(alpha = 0.2f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        course.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF22D3EE)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    course.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    course.overview,
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color(0xFF334155).copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        course.duration,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF22D3EE)
                                    )
                                    Text(
                                        "₹${course.fees}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ----------------------------------------------------------------
        // 2. COURSE DEMO VIDEO CENTER
        // ----------------------------------------------------------------
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Course Demo Video Center",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "Preview expert lecture recordings",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    
                    Button(
                        onClick = { isUploadDialogOpen = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF22D3EE).copy(alpha = 0.15f),
                            contentColor = Color(0xFF22D3EE)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("btn_upload_video")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Video", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                if (demoVideosList.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF334155).copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No demo videos uploaded. Click 'Add Video' to upload.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(demoVideosList) { video ->
                            Card(
                                modifier = Modifier
                                    .width(260.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                    .testTag("video_card_${video.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column {
                                    // Simulated Video Thumbnail Card
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceVariant)
                                                )
                                            )
                                            .clickable { activeDemoVideoForPlaying = video }
                                    ) {
                                        // Play Icon overlay
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .align(Alignment.Center)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Play demo video",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        
                                        // Category badge top-left
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                video.courseTitle.take(18) + (if (video.courseTitle.length > 18) ".." else ""),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        
                                        // Duration badge bottom-right
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(10.dp)
                                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                video.duration,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            video.videoTitle,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            video.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 15.sp
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "By ${video.uploadedBy}",
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                            
                                            // Show Delete if Admin/Faculty
                                            if (viewModel.currentUserRole == "ADMIN" || viewModel.currentUserRole == "FACULTY") {
                                                IconButton(
                                                    onClick = {
                                                        viewModel.removeDemoVideo(video.id)
                                                        Toast.makeText(context, "Demo video removed.", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete Video",
                                                        tint = Color(0xFFEF4444),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Student success testimonials Section
        item {
            Column {
                Text(
                    "Student Placement Success Stories",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("KK", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Kamal Kant", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Data Science Professional • Placed at Wipro", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "\"F-TEC Kamla Nagar changed my entire life. I came with a non-technical commerce background. Through their thorough hands-on training, CA-supervised Tally, and rigorous Python/SQL modules, I cracked the interview at Wipro. Highly recommended!\"",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }
        }

        // Map Integration card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Visit Our Delhi Campus", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "F-TEC Institute, Kamla Nagar, Delhi, India.\nNear Delhi University North Campus.\nPhone: 011-42481242",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val mapUri = Uri.parse("geo:0,0?q=F-TEC+Institute+Kamla+Nagar+Delhi")
                            val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                            context.startActivity(mapIntent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Google Maps Navigation")
                    }
                }
            }
        }
    }

    // ----------------------------------------------------------------
    // DIALOGS & OVERLAYS (Renders on top of HomeScreen based on state)
    // ----------------------------------------------------------------
    if (launchCallWithDialog != null) {
        CallEnquiryDialog(
            phoneNumber = launchCallWithDialog!!,
            onDismiss = { launchCallWithDialog = null }
        )
    }

    if (activeDemoClassForStream != null) {
        LiveClassStreamDialog(
            booking = activeDemoClassForStream!!,
            onDismiss = { activeDemoClassForStream = null }
        )
    }

    if (isUploadDialogOpen) {
        DemoVideoUploadDialog(
            coursesList = coursesList,
            onDismiss = { isUploadDialogOpen = false },
            onUpload = { courseId, courseTitle, videoTitle, videoUrl, description, duration ->
                viewModel.uploadDemoVideo(courseId, courseTitle, videoTitle, videoUrl, description, duration)
                isUploadDialogOpen = false
                Toast.makeText(context, "Demo video published successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (activeDemoVideoForPlaying != null) {
        DemoVideoPlayerDialog(
            video = activeDemoVideoForPlaying!!,
            onDismiss = { activeDemoVideoForPlaying = null },
            onBookDemo = {
                onBookDemo(activeDemoVideoForPlaying!!.courseTitle)
            }
        )
    }
}

@Composable
fun HomeStatItem(num: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(num, fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.secondary)
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CallEnquiryDialog(
    phoneNumber: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    
    // Helper function to dial a number, formatting Delhi landline for mobile networks
    val dialNumber = { num: String ->
        try {
            val cleanNum = num.replace("-", "").replace(" ", "").trim()
            val finalNum = if (cleanNum.contains("01142481242") || cleanNum.contains("1142481242")) {
                "01142481242"
            } else if (cleanNum.startsWith("011")) {
                cleanNum
            } else {
                cleanNum
            }
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$finalNum")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("F-TEC Support Number", num)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied $num to clipboard. No dialer found.", Toast.LENGTH_LONG).show()
        }
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    "F-TEC Admission Cell",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Select a direct channel below. If the primary landline is busy or unreachable, tap the admissions mobile to connect instantly.",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. LANDLINE support clickable row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .clickable { dialNumber("011-42481242") }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call Landline",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text("Primary Landline Support", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                                Text("011-42481242", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("TAP TO DIAL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    
                    // 2. MOBILE support clickable row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .clickable { dialNumber("+91 9876543210") }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call Mobile",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text("Admissions Mobile (Alternative)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                                Text("+91 9876543210", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("TAP TO DIAL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
                
                Text(
                    "Both channels connect directly to the Kamla Nagar Admissions Desk. Dialing automatically formats landlines with standard Indian carrier routing (+9111).",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    lineHeight = 14.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { dialNumber(phoneNumber) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Dial Selected", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
    )
}

@Composable
fun LiveClassStreamDialog(
    booking: DemoBookingEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }
    var isVideoOn by remember { mutableStateOf(true) }
    var chatInput by remember { mutableStateOf("") }
    val chatMessages = remember {
        mutableStateListOf(
            "Amit Sharma" to "Welcome everyone to our live orientation!",
            "Tutor (Priya Patel)" to "We'll explore interactive coding challenges in Python and analytics systems today.",
            "Student (Ranjeet)" to "Excited to be part of this live session!"
        )
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color(0xFF0F172A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Column {
                Text("F-TEC Virtual Classroom", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text("LIVE DEMO: ${booking.courseInterested}", fontSize = 11.sp, color = Color(0xFF22D3EE))
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                ) {
                    if (isVideoOn) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Virtual Instructor Board", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Streaming @ 1080p | Live Latency: 12ms", fontSize = 8.sp, color = Color(0xFF22D3EE))
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Video Feed Paused", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .background(Color(0xFFEF4444), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("LIVE BROADCAST", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(onClick = { isMuted = !isMuted }, modifier = Modifier.size(20.dp)) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.List else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        IconButton(onClick = { isVideoOn = !isVideoOn }, modifier = Modifier.size(20.dp)) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .padding(8.dp)
                ) {
                    Text("LIVE CLASS CHAT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8), letterSpacing = 0.5.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        chatMessages.forEach { msg ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${msg.first}:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF22D3EE))
                                Text(msg.second, fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Ask tutor a doubt...", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                    )
                    
                    Button(
                        onClick = {
                            if (chatInput.trim().isNotEmpty()) {
                                chatMessages.add("Me" to chatInput.trim())
                                chatInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22D3EE)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Send", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Leave Class", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
            }
        }
    )
}

@Composable
fun DemoVideoUploadDialog(
    coursesList: List<CourseEntity>,
    onDismiss: () -> Unit,
    onUpload: (String, String, String, String, String, String) -> Unit
) {
    var selectedCourse by remember { mutableStateOf(coursesList.firstOrNull() ?: CourseEntity("python_prog", "Python Programming Foundations", "", "", "", 0, "", 0, false, "", "", 0f)) }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var videoTitle by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    
    var titleError by remember { mutableStateOf(false) }
    var urlError by remember { mutableStateOf(false) }
    var durationError by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color(0xFF0F172A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Text(
                "Upload Course Demo Video",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Add a new expert lecture preview/demo video for our prospective students to view on the home dashboard.",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    lineHeight = 16.sp
                )
                
                Column {
                    Text("Select Target Course", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF22D3EE))
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                            .clickable { isDropdownExpanded = true }
                            .padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedCourse.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF22D3EE))
                        }
                    }
                    
                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .background(Color(0xFF1E293B))
                    ) {
                        coursesList.forEach { course ->
                            DropdownMenuItem(
                                text = { Text(course.title, color = Color.White, fontSize = 12.sp) },
                                onClick = {
                                    selectedCourse = course
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = videoTitle,
                    onValueChange = { 
                        videoTitle = it
                        titleError = false
                    },
                    label = { Text("Video / Lecture Title", fontSize = 12.sp) },
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text("Please enter a title", color = Color(0xFFEF4444), fontSize = 10.sp) }
                    } else null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("upload_input_title")
                )
                
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { 
                        videoUrl = it
                        urlError = false
                    },
                    label = { Text("YouTube Embed / Video Link", fontSize = 12.sp) },
                    placeholder = { Text("e.g., https://www.youtube.com/embed/...", fontSize = 11.sp) },
                    isError = urlError,
                    supportingText = if (urlError) {
                        { Text("Please enter a valid link", color = Color(0xFFEF4444), fontSize = 10.sp) }
                    } else null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("upload_input_url")
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { 
                            duration = it
                            durationError = false
                        },
                        label = { Text("Duration", fontSize = 12.sp) },
                        placeholder = { Text("e.g., 14:30", fontSize = 11.sp) },
                        isError = durationError,
                        supportingText = if (durationError) {
                            { Text("Required", color = Color(0xFFEF4444), fontSize = 10.sp) }
                        } else null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("upload_input_duration")
                    )
                    
                    OutlinedTextField(
                        value = "Faculty Coordinator",
                        onValueChange = {},
                        enabled = false,
                        label = { Text("Publisher", fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = Color(0xFF94A3B8),
                            disabledBorderColor = Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Brief Description / Key Topics", fontSize = 12.sp) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("upload_input_desc")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var hasErr = false
                    if (videoTitle.trim().isEmpty()) {
                        titleError = true
                        hasErr = true
                    }
                    if (videoUrl.trim().isEmpty()) {
                        urlError = true
                        hasErr = true
                    }
                    if (duration.trim().isEmpty()) {
                        durationError = true
                        hasErr = true
                    }
                    if (!hasErr) {
                        onUpload(
                            selectedCourse.id,
                            selectedCourse.title,
                            videoTitle.trim(),
                            videoUrl.trim(),
                            description.trim().ifEmpty { "Free Preview Lecture for F-TEC enrollment candidates." },
                            duration.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF22D3EE),
                    contentColor = Color(0xFF0F172A)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("upload_btn_publish")
            ) {
                Text("Publish Video", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("upload_btn_cancel")
            ) {
                Text("Cancel", color = Color(0xFF94A3B8), fontSize = 12.sp)
            }
        }
    )
}

@Composable
fun DemoVideoPlayerDialog(
    video: DemoVideoEntity,
    onDismiss: () -> Unit,
    onBookDemo: () -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var currentSeconds by remember { mutableStateOf(0) }
    val totalSeconds = remember(video.duration) {
        try {
            val parts = video.duration.split(":")
            if (parts.size == 2) {
                parts[0].toInt() * 60 + parts[1].toInt()
            } else 300
        } catch (e: Exception) {
            300
        }
    }
    
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (currentSeconds < totalSeconds) {
                kotlinx.coroutines.delay(1000)
                currentSeconds++
            }
            isPlaying = false
        }
    }
    
    val formatTime = { secs: Int ->
        val mins = secs / 60
        val s = secs % 60
        String.format("%02d:%02d", mins, s)
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color(0xFF0F172A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Column {
                Text(video.courseTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF22D3EE))
                Text(video.videoTitle, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF1E293B), Color(0xFF020617))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isPlaying) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    listOf(12.dp, 24.dp, 16.dp, 20.dp, 8.dp).forEach { height ->
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(height)
                                                .background(Color(0xFF22D3EE), RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Playing Course Video Preview", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Paused",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Video Paused", fontSize = 10.sp, color = Color(0xFF64748B))
                            }
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "${formatTime(currentSeconds)} / ${video.duration}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.List else Icons.Default.PlayArrow,
                                contentDescription = "PlayPause",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        
                        Slider(
                            value = currentSeconds.toFloat(),
                            onValueChange = { currentSeconds = it.toInt() },
                            valueRange = 0f..totalSeconds.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF22D3EE),
                                activeTrackColor = Color(0xFF22D3EE),
                                inactiveTrackColor = Color(0xFF334155)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "ABOUT THIS PREVIEW",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )
                    Text(
                        video.description,
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1),
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Instructor: ${video.uploadedBy}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Ready to learn this live?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Get individual doubt clearance, live hands-on projects, and official job assistance records.", fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onBookDemo()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF22D3EE),
                    contentColor = Color(0xFF0F172A)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Book Live Free Demo Class", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close Player", color = Color(0xFF94A3B8), fontSize = 11.sp)
            }
        }
    )
}

// ==========================================
// 2. COURSES SCREEN
// ==========================================
@Composable
fun CoursesScreen(
    viewModel: InstituteViewModel,
    coursesList: List<CourseEntity>,
    onCourseSelected: (CourseEntity) -> Unit,
    onBookDemo: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("All", "Artificial Intelligence", "Data Science", "Development", "Business", "Accounting", "Design", "Soft Skills")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search and Filters
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search 16+ courses...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("course_search"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Category Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                val isSelected = viewModel.selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedCategory = category },
                    label = { Text(category, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Courses list grid
        val filteredCourses = coursesList.filter {
            (searchQuery.isEmpty() || it.title.contains(searchQuery, ignoreCase = true) || it.overview.contains(searchQuery, ignoreCase = true)) &&
            (viewModel.selectedCategory == "All" || it.category == viewModel.selectedCategory)
        }

        if (filteredCourses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No matching courses found.", color = Color.Gray)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("courses_grid")
            ) {
                items(filteredCourses) { course ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCourseSelected(course) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        course.title,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        course.category,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "★ ${course.rating}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                course.overview,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Duration: ${course.duration}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Trainer: ${course.trainer.substringBefore(" (")}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Button(
                                    onClick = { onCourseSelected(course) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("View Details", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. STUDENT PORTAL & MANAGEMENT
// ==========================================
@Composable
fun PortalScreen(
    viewModel: InstituteViewModel,
    enrollmentsList: List<EnrollmentEntity>,
    assignmentsList: List<AssignmentEntity>,
    paymentsList: List<FeePaymentEntity>,
    myEnrollmentsList: List<EnrollmentEntity>,
    myPaymentsList: List<FeePaymentEntity>,
    myAssignmentsList: List<AssignmentEntity>,
    demoBookingsList: List<DemoBookingEntity>,
    coursesList: List<CourseEntity>,
    onBookDemo: () -> Unit
) {
    var isUserLoggedIn by remember { mutableStateOf(true) } // Pre-logged in for seamless test
    var selectedTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Faculty, 2: Admin
    var activeDemoClassForStream by remember { mutableStateOf<DemoBookingEntity?>(null) }
    var activeDemoVideoForPlaying by remember { mutableStateOf<DemoVideoEntity?>(null) }
    
    var showAdminPasscodeDialog by remember { mutableStateOf(false) }
    var adminPasscodeAttempt by remember { mutableStateOf("") }
    var isPasscodeIncorrect by remember { mutableStateOf(false) }
    var isAdminAuthenticated by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Quick preset role toggler header for testing all requirements
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "Switch Portal Preset (Testing Console)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.switchUser("ranjeetrajput6696@gmail.com", "STUDENT")
                            selectedTab = 0
                            isAdminAuthenticated = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.currentUserRole == "STUDENT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (viewModel.currentUserRole == "STUDENT") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Student", fontSize = 11.sp)
                    }
                    Button(
                        onClick = {
                            viewModel.switchUser("faculty@ftec.com", "FACULTY")
                            selectedTab = 1
                            isAdminAuthenticated = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.currentUserRole == "FACULTY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (viewModel.currentUserRole == "FACULTY") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Faculty", fontSize = 11.sp)
                    }
                    Button(
                        onClick = {
                            if (isAdminAuthenticated) {
                                viewModel.switchUser("admin@ftec.com", "ADMIN")
                                selectedTab = 2
                            } else {
                                showAdminPasscodeDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.currentUserRole == "ADMIN") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (viewModel.currentUserRole == "ADMIN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Admin", fontSize = 11.sp)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Role based visual redirection
        when (viewModel.currentUserRole) {
            "STUDENT" -> StudentDashboard(
                viewModel = viewModel,
                myEnrollments = myEnrollmentsList,
                myPayments = myPaymentsList,
                myAssignments = myAssignmentsList,
                courses = coursesList,
                demoBookings = demoBookingsList,
                onJoinLiveClass = { activeDemoClassForStream = it },
                onPlayRecordedVideo = { activeDemoVideoForPlaying = it }
            )
            "FACULTY" -> FacultyDashboard(
                viewModel = viewModel,
                assignments = assignmentsList,
                enrollments = enrollmentsList,
                courses = coursesList
            )
            "ADMIN" -> AdminDashboard(
                viewModel = viewModel,
                demoBookings = demoBookingsList,
                enrollments = enrollmentsList,
                payments = paymentsList,
                courses = coursesList,
                onJoinLiveClass = { activeDemoClassForStream = it },
                onPlayRecordedVideo = { activeDemoVideoForPlaying = it }
            )
        }
    }

    if (activeDemoClassForStream != null) {
        LiveClassStreamDialog(
            booking = activeDemoClassForStream!!,
            onDismiss = { activeDemoClassForStream = null }
        )
    }

    if (activeDemoVideoForPlaying != null) {
        DemoVideoPlayerDialog(
            video = activeDemoVideoForPlaying!!,
            onDismiss = { activeDemoVideoForPlaying = null },
            onBookDemo = { onBookDemo() }
        )
    }

    if (showAdminPasscodeDialog) {
        AlertDialog(
            onDismissRequest = { 
                showAdminPasscodeDialog = false 
                adminPasscodeAttempt = ""
                isPasscodeIncorrect = false
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Secure Mode",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Secure Admin Access", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Access to student records, CRM details, and attendance controls is restricted. Enter the administrative credential passcode.", 
                        fontSize = 12.sp, 
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = adminPasscodeAttempt,
                        onValueChange = { 
                            adminPasscodeAttempt = it
                            isPasscodeIncorrect = false
                        },
                        label = { Text("Passcode (Default: 1234)", fontSize = 12.sp) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    if (isPasscodeIncorrect) {
                        Text(
                            "Invalid Administrative Passcode. Access Denied.", 
                            color = Color.Red, 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (adminPasscodeAttempt == "1234") {
                            isAdminAuthenticated = true
                            showAdminPasscodeDialog = false
                            adminPasscodeAttempt = ""
                            isPasscodeIncorrect = false
                            viewModel.switchUser("admin@ftec.com", "ADMIN")
                            selectedTab = 2
                        } else {
                            isPasscodeIncorrect = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Verify Access", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showAdminPasscodeDialog = false 
                        adminPasscodeAttempt = ""
                        isPasscodeIncorrect = false
                    }
                ) {
                    Text("Cancel", fontSize = 12.sp)
                }
            }
        )
    }
}

// ==========================================
// 3.1. STUDENT PORTAL DASHBOARD SUBVIEW
// ==========================================
@Composable
fun StudentDashboard(
    viewModel: InstituteViewModel,
    myEnrollments: List<EnrollmentEntity>,
    myPayments: List<FeePaymentEntity>,
    myAssignments: List<AssignmentEntity>,
    courses: List<CourseEntity>,
    demoBookings: List<DemoBookingEntity> = emptyList(),
    onJoinLiveClass: (DemoBookingEntity) -> Unit = {},
    onPlayRecordedVideo: (DemoVideoEntity) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("student_dashboard")
    ) {
        // Welcome Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("RR", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Welcome, ${viewModel.currentUserName}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(viewModel.currentUserEmail, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }

        // ================================================================
        // LIVE DEMO & RECORDED CLASSES SUB-TRACKER
        // ================================================================
        item {
            val studentEmail = viewModel.currentUserEmail.lowercase()
            val myDemos = demoBookings.filter { it.email.lowercase() == studentEmail }
            
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "My Live Demos & Recorded Videos", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                
                if (myDemos.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("No Registered Demos Found", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "Register for an online session on the Course screen to instantly unlock live streams, counselor desks, and recorded concept lectures.", 
                                fontSize = 11.sp, 
                                color = Color.Gray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    myDemos.forEach { booking ->
                        val statusColors = when (booking.status) {
                            "Pending" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
                            "Attended" -> Color(0xFFD1FAE5) to Color(0xFF047857)
                            "Completed" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
                            else -> MaterialTheme.colorScheme.outline to MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = statusColors.second.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = statusColors.first,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            booking.status.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColors.second
                                        )
                                    }
                                    
                                    Text(
                                        text = "ID: #${kotlin.math.abs(booking.hashCode()) % 10000}", 
                                        fontSize = 10.sp, 
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = booking.courseInterested, 
                                    fontWeight = FontWeight.Bold, 
                                    fontSize = 15.sp
                                )
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
                                    Text("Date: ${booking.preferredDate}", fontSize = 11.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
                                    Text("Time: ${booking.preferredTime}", fontSize = 11.sp, color = Color.Gray)
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Attend detail layout
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                            Text(
                                                text = "Attendance Venue Mode:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "1. F-TEC Virtual Broadcast Room (In-App Live)\n2. Online Live Video Classroom (Google Meet)\n3. Recorded Video Archives available instantly.",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(start = 20.dp),
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Client registered details confirm (fetch client details validation)
                                Text(
                                    text = "Registered Client Details:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Student: ${booking.fullName}", fontSize = 11.sp, color = Color.Gray)
                                        Text("Mobile: ${booking.mobile} | Email: ${booking.email}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    
                                    // Quick WhatsApp invite button
                                    IconButton(
                                        onClick = {
                                            try {
                                                val message = "Hi! I am attending the Live Demo for ${booking.courseInterested} on ${booking.preferredDate} at ${booking.preferredTime}. Here is my Live Demo Link: https://meet.google.com/ftc-demo-live and Recorded Video: https://www.youtube.com/watch?v=demo-video"
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/919027599535?text=${Uri.encode(message)}"))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Could not open WhatsApp", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share, 
                                            contentDescription = "Share on WhatsApp",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 1. Join live interactive classroom
                                    Button(
                                        onClick = { onJoinLiveClass(booking) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("In-App Live", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    
                                    // 2. Open External Google Meet Live Class
                                    Button(
                                        onClick = {
                                            try {
                                                val meetIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://meet.google.com/ftc-demo-live"))
                                                context.startActivity(meetIntent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Could not open web link", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Google Meet", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    
                                    // 3. Play Recorded Video
                                    OutlinedButton(
                                        onClick = {
                                            // Retrieve real video from database
                                            val realVideo = viewModel.demoVideos.value.firstOrNull {
                                                it.courseTitle.lowercase().contains(booking.courseInterested.lowercase()) ||
                                                booking.courseInterested.lowercase().contains(it.courseTitle.lowercase())
                                            } ?: viewModel.demoVideos.value.firstOrNull() ?: DemoVideoEntity(
                                                id = booking.id,
                                                courseId = "default_demo",
                                                courseTitle = booking.courseInterested,
                                                videoTitle = "Comprehensive Orientation & Industry Opportunities",
                                                videoUrl = "https://www.youtube.com/watch?v=demo-video",
                                                description = "In-depth overview of curriculum, verified projects, and job assistance program.",
                                                duration = "18 Mins",
                                                uploadedBy = "Academic Board"
                                            )
                                            onPlayRecordedVideo(realVideo)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1.2f).height(36.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Watch Record", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        // Active Enrolled Courses Progress
        item {
            Text("My Enrolled Courses", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (myEnrollments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("You are not enrolled in any course yet.", fontWeight = FontWeight.Bold)
                        Text("Go to 'Courses' and click 'Enroll Now' or 'Book Free Demo'!", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(myEnrollments) { enrollment ->
                val course = courses.firstOrNull { it.id == enrollment.courseId }
                course?.let { c ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(c.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${enrollment.progress}% Done", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = enrollment.progress / 100f,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Remaining Fees: ₹${c.fees - enrollment.totalPaid}", fontSize = 12.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.incrementCourseProgress(c.id, 10) },
                                        modifier = Modifier.height(32.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Study Next Module", fontSize = 10.sp)
                                    }
                                    if (c.fees - enrollment.totalPaid > 0) {
                                        Button(
                                            onClick = { viewModel.activePaymentCourse = c },
                                            modifier = Modifier.height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text("Pay Installment", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Notes and Lectures downloads list
        item {
            Text("LMS Video Lectures & PDF Study Material", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    LmsMaterialRow(title = "1. Introduction & Setup", format = "Video Tutorial (45 mins)")
                    LmsMaterialRow(title = "2. Foundations Study Guide", format = "Interactive PDF (4.2 MB)")
                    LmsMaterialRow(title = "3. Core Concept Practice Quiz", format = "Interactive Test Sheet")
                    LmsMaterialRow(title = "4. Code Snippets & Resources", format = "ZIP Archive (250 KB)")
                }
            }
        }

        // Active Tasks and Assignments Tracker
        item {
            Text("My Assignments & Grading Progress", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (myAssignments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No active course assignments. Check back after your next live lecture!", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(myAssignments) { assignment ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(assignment.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .background(
                                        when (assignment.status) {
                                            "Submitted" -> Color(0xFFFEF3C7)
                                            "Graded" -> Color(0xFFD1FAE5)
                                            else -> Color(0xFFF3F4F6)
                                        },
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    assignment.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (assignment.status) {
                                        "Submitted" -> Color(0xFFB45309)
                                        "Graded" -> Color(0xFF047857)
                                        else -> Color.Gray
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(assignment.description, fontSize = 12.sp, color = Color.Gray)
                        if (assignment.status == "Graded") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Instructor Grade: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(assignment.grade, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attendance & Fees summary cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Live Attendance", fontSize = 12.sp, color = Color.Gray)
                        Text("92%", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFF10B981))
                        Text("32 classes attended", fontSize = 11.sp, color = Color.Gray)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Completed Courses", fontSize = 12.sp, color = Color.Gray)
                        val completes = myEnrollments.count { it.progress >= 100 }
                        Text("$completes", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Text("Verified Certificates", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun LmsMaterialRow(title: String, format: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(format, fontSize = 11.sp, color = Color.Gray)
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Download Material", tint = MaterialTheme.colorScheme.secondary)
        }
    }
}

// ==========================================
// 3.2. FACULTY DASHBOARD SUBVIEW
// ==========================================
@Composable
fun FacultyDashboard(
    viewModel: InstituteViewModel,
    assignments: List<AssignmentEntity>,
    enrollments: List<EnrollmentEntity>,
    courses: List<CourseEntity>
) {
    var assignCourseId by remember { mutableStateOf("data_science") }
    var assignTitle by remember { mutableStateOf("") }
    var assignDesc by remember { mutableStateOf("") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Faculty Dashboard", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Logged in as ${viewModel.currentUserName} (${viewModel.currentUserEmail})", fontSize = 12.sp, color = Color.Gray)
        }

        // Form to deploy a class assignment
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Create New Student Assignment", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Select Course:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        courses.forEach { c ->
                            FilterChip(
                                selected = assignCourseId == c.id,
                                onClick = { assignCourseId = c.id },
                                label = { Text(c.title, fontSize = 11.sp) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = assignTitle,
                        onValueChange = { assignTitle = it },
                        label = { Text("Assignment Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = assignDesc,
                        onValueChange = { assignDesc = it },
                        label = { Text("Task Instructions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (assignTitle.isNotEmpty() && assignDesc.isNotEmpty()) {
                                viewModel.facultyCreateAssignment(assignCourseId, assignTitle, assignDesc)
                                assignTitle = ""
                                assignDesc = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Publish Task to Students")
                    }
                }
            }
        }

        // List of student submissions requiring grades
        item {
            Text("Student Task Submissions", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        val submissionsToGrade = assignments.filter { it.status == "Submitted" }
        if (submissionsToGrade.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No pending submissions to grade.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(submissionsToGrade) { sub ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Student: ${sub.studentEmail}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Text(sub.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Code/Response: ${sub.submissionText}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { viewModel.facultyGradeAssignment(sub, "A+") }) { Text("Grade A+") }
                            Button(onClick = { viewModel.facultyGradeAssignment(sub, "A") }) { Text("Grade A") }
                            Button(onClick = { viewModel.facultyGradeAssignment(sub, "B") }) { Text("Grade B") }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3.3. ADMIN PORTAL DASHBOARD SUBVIEW
// ==========================================
@Composable
fun AdminDashboard(
    viewModel: InstituteViewModel,
    demoBookings: List<DemoBookingEntity>,
    enrollments: List<EnrollmentEntity>,
    payments: List<FeePaymentEntity>,
    courses: List<CourseEntity>,
    onJoinLiveClass: (DemoBookingEntity) -> Unit = {},
    onPlayRecordedVideo: (DemoVideoEntity) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var filterCourse by remember { mutableStateOf("All Courses") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Admin Dashboard", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Full administrative metrics & control console.", fontSize = 12.sp, color = Color.Gray)
        }

        // Dashboard statistics metric grid (Total Revenue, Students, Pending)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminMetricCard(title = "Total Enrolled Students", value = "${enrollments.size}", modifier = Modifier.weight(1f))
                    val revenue = payments.sumOf { it.amountPaid }
                    AdminMetricCard(title = "Total Revenue", value = "₹$revenue", modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val expectedFees = enrollments.sumOf { enr ->
                        val fee = courses.firstOrNull { it.id == enr.courseId }?.fees ?: 0
                        fee
                    }
                    val collected = payments.sumOf { it.amountPaid }
                    AdminMetricCard(title = "Pending Dues Collection", value = "₹${expectedFees - collected}", modifier = Modifier.weight(1f))
                    AdminMetricCard(title = "Active Demos Requested", value = "${demoBookings.size}", modifier = Modifier.weight(1f))
                }
            }
        }

        // Search and Filter Bar Console
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Search & Retrieve Students", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by Student Name, Email, or Mobile...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    
                    // Horizontal list of course chips
                    val filterOptions = listOf("All Courses") + courses.map { it.title }.distinct()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filterOptions.forEach { courseTitle ->
                            val isSelected = filterCourse == courseTitle
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { filterCourse = courseTitle }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = courseTitle,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Demo bookings manager list
        item {
            Text("Manage Demo Bookings", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        val filteredBookings = demoBookings.filter { booking ->
            val matchesSearch = booking.fullName.lowercase().contains(searchQuery.lowercase()) ||
                    booking.email.lowercase().contains(searchQuery.lowercase()) ||
                    booking.mobile.contains(searchQuery)
            val matchesCourse = filterCourse == "All Courses" || booking.courseInterested.lowercase() == filterCourse.lowercase()
            matchesSearch && matchesCourse
        }

        if (filteredBookings.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No matching demo bookings found.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(filteredBookings) { booking ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(booking.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            val badgeColor = when (booking.status) {
                                "Pending" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
                                "Attended" -> Color(0xFFD1FAE5) to Color(0xFF047857)
                                "Completed" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
                                else -> Color(0xFFE2E8F0) to Color(0xFF475569)
                            }
                            Box(
                                modifier = Modifier
                                    .background(badgeColor.first, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(booking.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeColor.second)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Course: ${booking.courseInterested}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("Mobile: ${booking.mobile} | Email: ${booking.email}", fontSize = 11.sp, color = Color.Gray)
                        Text("Requested Date/Time: ${booking.preferredDate} (${booking.preferredTime})", fontSize = 11.sp, color = Color.Gray)
                        
                        // High-contrast attendance venue mode label
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                Text(
                                    text = "Attendance Mode: In-App Broadcast / Google Meet Virtual Classroom",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        // Actions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Join Classroom shortcut
                            OutlinedButton(
                                onClick = { onJoinLiveClass(booking) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("In-App Stream", fontSize = 10.sp)
                            }

                            // Watch Record shortcut
                            OutlinedButton(
                                onClick = {
                                    // Retrieve real video from database
                                    val realVideo = viewModel.demoVideos.value.firstOrNull {
                                        it.courseTitle.lowercase().contains(booking.courseInterested.lowercase()) ||
                                        booking.courseInterested.lowercase().contains(it.courseTitle.lowercase())
                                    } ?: viewModel.demoVideos.value.firstOrNull() ?: DemoVideoEntity(
                                        id = booking.id,
                                        courseId = "default_demo",
                                        courseTitle = booking.courseInterested,
                                        videoTitle = "Comprehensive Orientation & Industry Opportunities",
                                        videoUrl = "https://www.youtube.com/watch?v=demo-video",
                                        description = "In-depth overview of curriculum, verified projects, and job assistance program.",
                                        duration = "18 Mins",
                                        uploadedBy = "Academic Board"
                                    )
                                    onPlayRecordedVideo(realVideo)
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Orientation Rec", fontSize = 10.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Update Booking Status:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val statuses = listOf("Pending", "Attended", "Completed")
                            statuses.forEach { statusName ->
                                val isSelected = booking.status.lowercase() == statusName.lowercase()
                                val chipColor = when (statusName) {
                                    "Pending" -> Color(0xFFFBBF24) // Yellow/Amber
                                    "Attended" -> Color(0xFF10B981) // Emerald
                                    "Completed" -> Color(0xFF3B82F6) // Blue
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) chipColor else chipColor.copy(alpha = 0.12f))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) chipColor else chipColor.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            viewModel.adminUpdateBookingStatus(booking, statusName)
                                            Toast.makeText(context, "Status updated to $statusName", Toast.LENGTH_SHORT).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = statusName,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else chipColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Dispatch Demo Class Links:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // WhatsApp Dispatch Button
                            Button(
                                onClick = {
                                    try {
                                        val customText = "Hi ${booking.fullName}! F-TEC Kamla Nagar welcomes you.\n\n" +
                                                "Here are your Free Demo Class booking details:\n" +
                                                "👤 Student Name: ${booking.fullName}\n" +
                                                "📚 Selected Course: ${booking.courseInterested}\n" +
                                                "📅 Date: ${booking.preferredDate}\n" +
                                                "⏰ Time: ${booking.preferredTime}\n" +
                                                "📈 Current Status: ${booking.status}\n" +
                                                "📞 Mobile: ${booking.mobile}\n" +
                                                "✉️ Email: ${booking.email}\n\n" +
                                                "📍 Join Live Classroom URL: https://meet.google.com/ftc-demo-live\n" +
                                                "🎥 Recorded Lecture link: https://www.youtube.com/watch?v=demo-video"
                                        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/919027599535?text=${Uri.encode(customText)}"))
                                        context.startActivity(waIntent)
                                        Toast.makeText(context, "Dispatched via WhatsApp!", Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "WhatsApp not installed. Copied message to Clipboard!", Toast.LENGTH_LONG).show()
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText("F-TEC Demo Links", "Live Meet: https://meet.google.com/ftc-demo-live | Recorded: https://www.youtube.com/watch?v=demo-video")
                                        clipboard.setPrimaryClip(clip)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(34.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp Links", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            
                            // Email Dispatch Button
                            Button(
                                onClick = {
                                    try {
                                        val emailUri = Uri.parse("mailto:${booking.email}?subject=" + Uri.encode("F-TEC Institute Demo Class Links") + "&body=" + Uri.encode(
                                            "Dear ${booking.fullName},\n\n" +
                                            "Your registration for the Free Demo Class at F-TEC Kamla Nagar is confirmed.\n\n" +
                                            "Course: ${booking.courseInterested}\n" +
                                            "Scheduled Time: ${booking.preferredDate} at ${booking.preferredTime}\n\n" +
                                            "Please find your access credentials and streaming URLs below:\n" +
                                            "🌐 In-App Virtual Stream: Inside your F-TEC Student Portal -> Live Classes section\n" +
                                            "🎥 Google Meet Virtual Classroom: https://meet.google.com/ftc-demo-live\n" +
                                            "📦 Backup Recorded Video orientation: https://www.youtube.com/watch?v=demo-video\n\n" +
                                            "If you have any queries, reply to this email or chat with our desk at +91 9027599535.\n\n" +
                                            "Best regards,\n" +
                                            "F-TEC Admissions Desk"
                                        ))
                                        val emailIntent = Intent(Intent.ACTION_SENDTO, emailUri)
                                        context.startActivity(emailIntent)
                                        Toast.makeText(context, "Directing link dispatch to ${booking.email} via Email Client!", Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Email Client not found. Copied details to Clipboard!", Toast.LENGTH_LONG).show()
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText("F-TEC Demo Links", "Live Meet: https://meet.google.com/ftc-demo-live | Recorded: https://www.youtube.com/watch?v=demo-video")
                                        clipboard.setPrimaryClip(clip)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(34.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Email Links", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

// ==========================================
// 4. PLACEMENT PORTAL & INTERVIEW PREP
// ==========================================
@Composable
fun PlacementPortalScreen(
    viewModel: InstituteViewModel,
    coursesList: List<CourseEntity>
) {
    var tabIndex by remember { mutableStateOf(0) } // 0: Jobs, 1: ATS Checker, 2: Interview QA, 3: Direct Calls

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tab selector
        TabRow(selectedTabIndex = tabIndex) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Jobs", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("ATS", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Q&A", fontSize = 11.sp, maxLines = 1) })
            Tab(selected = tabIndex == 3, onClick = { tabIndex = 3 }, text = { Text("Direct Calls", fontSize = 11.sp, maxLines = 1) })
        }
        Spacer(modifier = Modifier.height(16.dp))

        when (tabIndex) {
            0 -> PlacementJobsTab(jobs = viewModel.jobsList)
            1 -> PlacementAtsTab(viewModel = viewModel)
            2 -> PlacementQaTab()
            3 -> PlacementRecruiterCallsTab()
        }
    }
}

data class CompanyContact(
    val name: String,
    val location: String,
    val phone: String,
    val logoText: String
)

@Composable
fun PlacementRecruiterCallsTab() {
    val context = LocalContext.current
    
    val companies = listOf(
        CompanyContact("Tata Consultancy Services (TCS)", "Delhi/NCR Corporate Office", "01123711273", "TCS"),
        CompanyContact("Infosys Limited", "Noida Development Center", "01202445145", "INFY"),
        CompanyContact("Wipro Limited", "Noida Corporate Park", "01203074000", "WIP"),
        CompanyContact("Tech Mahindra", "Noida Special Economic Zone", "01204200400", "TECHM"),
        CompanyContact("HCL Technologies", "Noida Sector 60 Campus", "01204384000", "HCL")
    )
    
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Corporate Recruiter Contacts", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Direct calling lines to HR & Reception desks of top IT conglomerates for verified certified students.", fontSize = 11.sp, color = Color.Gray)
        }
        
        items(companies) { company ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = company.logoText,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 12.sp
                            )
                        }
                        Column {
                            Text(company.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(company.location, fontSize = 11.sp, color = Color.Gray)
                            Text("Direct: ${company.phone}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${company.phone}")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not open dialer.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Recruiter",
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CALL", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PlacementJobsTab(jobs: List<JobListing>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Direct Placement Board", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Pre-screened corporate vacancies for F-TEC certified professionals.", fontSize = 11.sp, color = Color.Gray)
        }
        items(jobs) { job ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(job.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${job.company} • ${job.location}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(job.logoText, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Salary: ${job.salary}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(job.description, fontSize = 12.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        job.requiredSkills.forEach { skill ->
                            Box(modifier = Modifier.background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text(skill, fontSize = 10.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlacementAtsTab(viewModel: InstituteViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("ATS Resume Keyword Optimizer", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Paste your resume skills list below to compute matching criteria against modern corporate HR parameters.", fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = viewModel.resumeTextState,
            onValueChange = { viewModel.resumeTextState = it },
            placeholder = { Text("E.g., Python, SQL, Advanced Excel, Tally Prime with GST, Generative AI models, React.js web structures...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .testTag("resume_input_text"),
            maxLines = 10
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.analyzeATSResume(viewModel.resumeTextState) },
                enabled = viewModel.resumeTextState.isNotEmpty() && !viewModel.isAnalyzingATS,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_analyze_ats")
            ) {
                if (viewModel.isAnalyzingATS) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                } else {
                    Text("Analyze ATS Match")
                }
            }
            OutlinedButton(onClick = { viewModel.resetATSChecker() }) {
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        viewModel.atsScoreState?.let { score ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ATS Alignment Results", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        score < 45 -> Color(0xFFEF4444)
                                        score < 75 -> Color(0xFFF59E0B)
                                        else -> Color(0xFF10B981)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$score%", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                when {
                                    score < 45 -> "Critical Optimization Needed"
                                    score < 75 -> "Moderately Aligned"
                                    else -> "Highly Compatible Profile"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Your score reflects the match index across global database fields.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))
                    viewModel.atsFeedbackState.forEach { feedback ->
                        Text("• $feedback", fontSize = 13.sp, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PlacementQaTab() {
    val qas = listOf(
        QaItem("Data Analytics", "What is the difference between VLOOKUP and INDEX/MATCH in Excel?", "VLOOKUP only searches left-to-right from the index column and is slower for big databases. INDEX/MATCH performs multidirectional lookups, is dynamic, and doesn't break if columns are reordered."),
        QaItem("Data Science", "What is overfitting and how do you reduce it?", "Overfitting occurs when a mathematical model learns noise in training data instead of real patterns. We reduce it using regularization (L1/L2), reducing dimensions (PCA), cross-validation, and pruning decision trees."),
        QaItem("AI Engineering", "How does Retrieval-Augmented Generation (RAG) differ from Fine-Tuning?", "Fine-tuning updates model weights with specialized parameters (expensive, static memory). RAG is non-destructive; it searches external database documents, vectors them, and attaches relevant snippets as instant contexts to the prompt."),
        QaItem("Web Development", "Describe the virtual DOM concept in React.", "The virtual DOM is a lightweight memory copy of the real browser DOM. When states update, React builds a virtual representation, performs diff calculations, and batched updates only the changed elements in the real DOM, boosting speed."),
        QaItem("Tally GST", "What is an E-Way Bill in GST accounting?", "An Electronic Way Bill is an online compliance document required under GST for transporting goods worth over ₹50,000. It must be generated on the E-way portal inside Tally Prime before goods move.")
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Technical Interview preparation Q&A", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Expand any category to view curated technical questions and answers.", fontSize = 11.sp, color = Color.Gray)
        }
        items(qas) { qa ->
            var expanded by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${qa.category} prep", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(qa.question, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(qa.answer, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

data class QaItem(val category: String, val question: String, val answer: String)

// ==========================================
// 5. AI CHATBOT & LEARNING COUNSELOR
// ==========================================
@Composable
fun AIAdvisorScreen(viewModel: InstituteViewModel) {
    val messages by viewModel.chatMessagesAI.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = remember { androidx.compose.foundation.lazy.LazyListState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Face, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("F-TEC AI Career Advisor", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("24/7 Guidance powered by Gemini 3.5 Flash", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        // Chat message history
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ai_messages_list")
        ) {
            items(messages) { msg ->
                val isUser = msg.senderRole == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (isUser) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                )
                            )
                            .padding(12.dp)
                            .widthIn(max = 280.dp)
                    ) {
                        Column {
                            Text(
                                msg.senderName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (isUser) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                msg.messageText,
                                fontSize = 13.sp,
                                color = if (isUser) Color.White else Color.Black,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            if (viewModel.isAILoading) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing profile suggestions...", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick advice suggestion pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            QuickPromptChip("Recommend me a course") { viewModel.sendAIChatMessage("Recommend me an F-TEC course based on machine learning and database engineering.") }
            QuickPromptChip("What is the placement record?") { viewModel.sendAIChatMessage("What is F-TEC Institute Kamla Nagar's average salary placement package?") }
            QuickPromptChip("Explain EMI options") { viewModel.sendAIChatMessage("What are the EMI installment plans for F-TEC course fees?") }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // TextInput row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask about courses, placements, syllabus...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_input_text"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputText.trim().isNotEmpty()) {
                        viewModel.sendAIChatMessage(inputText)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .size(48.dp)
                    .testTag("btn_send_ai")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun QuickPromptChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// ==========================================
// POPUPS, DIALOGS & OVERLAYS
// ==========================================

@Composable
fun FreeDemoBookingDialog(
    initialCourse: String,
    coursesList: List<CourseEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var courseInterest by remember { mutableStateOf(if (initialCourse.isEmpty() || initialCourse == "Any Course") "Data Science Professional" else initialCourse) }
    var prefDate by remember { mutableStateOf("2026-07-02") }
    var prefTime by remember { mutableStateOf("11:00 AM") }

    var nameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var mobileError by remember { mutableStateOf("") }
    var dateError by remember { mutableStateOf("") }
    var timeError by remember { mutableStateOf("") }

    val validateForm = {
        var isValid = true
        if (name.trim().length < 2) {
            nameError = "Name must be at least 2 characters"
            isValid = false
        } else {
            nameError = ""
        }

        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()
        if (!emailRegex.matches(email.trim())) {
            emailError = "Please enter a valid email address"
            isValid = false
        } else {
            emailError = ""
        }

        val cleanMobile = mobile.replace(Regex("[^0-9]"), "")
        if (cleanMobile.length != 10) {
            mobileError = "Mobile number must be exactly 10 digits"
            isValid = false
        } else {
            mobileError = ""
        }

        if (prefDate.trim().isEmpty()) {
            dateError = "Preferred date is required"
            isValid = false
        } else {
            dateError = ""
        }

        if (prefTime.trim().isEmpty()) {
            timeError = "Preferred time slot is required"
            isValid = false
        } else {
            timeError = ""
        }

        isValid
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color(0xFF0F172A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Book Free Demo Class",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    "Schedule a session with our industry experts",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError.isNotEmpty()) nameError = ""
                    },
                    label = { Text("Full Name") },
                    isError = nameError.isNotEmpty(),
                    supportingText = if (nameError.isNotEmpty()) {
                        { Text(nameError, color = Color(0xFFEF4444), fontSize = 11.sp) }
                    } else null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = Color(0xFF22D3EE),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        errorBorderColor = Color(0xFFEF4444),
                        errorLabelColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_student_name")
                )

                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        if (emailError.isNotEmpty()) emailError = ""
                    },
                    label = { Text("Email Address") },
                    isError = emailError.isNotEmpty(),
                    supportingText = if (emailError.isNotEmpty()) {
                        { Text(emailError, color = Color(0xFFEF4444), fontSize = 11.sp) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = Color(0xFF22D3EE),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        errorBorderColor = Color(0xFFEF4444),
                        errorLabelColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_email_address")
                )

                // Mobile Field
                OutlinedTextField(
                    value = mobile,
                    onValueChange = {
                        mobile = it
                        if (mobileError.isNotEmpty()) mobileError = ""
                    },
                    label = { Text("Mobile Number (10 Digits)") },
                    isError = mobileError.isNotEmpty(),
                    supportingText = if (mobileError.isNotEmpty()) {
                        { Text(mobileError, color = Color(0xFFEF4444), fontSize = 11.sp) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = Color(0xFF22D3EE),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                        errorBorderColor = Color(0xFFEF4444),
                        errorLabelColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_mobile_number")
                )

                // Course Selection
                Text("Course Interested In:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFCBD5E1))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    coursesList.forEach { c ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (courseInterest == c.title) Color(0xFF22D3EE) else Color(0xFF1E293B))
                                .border(1.dp, if (courseInterest == c.title) Color(0xFF22D3EE) else Color(0xFF334155), RoundedCornerShape(12.dp))
                                .clickable { courseInterest = c.title }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("course_chip_${c.id}")
                        ) {
                            Text(
                                c.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseInterest == c.title) Color(0xFF0F172A) else Color(0xFFCBD5E1)
                            )
                        }
                    }
                }

                // Date & Time Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = prefDate,
                        onValueChange = {
                            prefDate = it
                            if (dateError.isNotEmpty()) dateError = ""
                        },
                        label = { Text("Date") },
                        isError = dateError.isNotEmpty(),
                        supportingText = if (dateError.isNotEmpty()) {
                            { Text(dateError, color = Color(0xFFEF4444), fontSize = 10.sp) }
                        } else null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = Color(0xFF22D3EE),
                            unfocusedLabelColor = Color(0xFF94A3B8),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorBorderColor = Color(0xFFEF4444),
                            errorLabelColor = Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("input_pref_date")
                    )

                    OutlinedTextField(
                        value = prefTime,
                        onValueChange = {
                            prefTime = it
                            if (timeError.isNotEmpty()) timeError = ""
                        },
                        label = { Text("Time Slot") },
                        isError = timeError.isNotEmpty(),
                        supportingText = if (timeError.isNotEmpty()) {
                            { Text(timeError, color = Color(0xFFEF4444), fontSize = 10.sp) }
                        } else null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = Color(0xFF22D3EE),
                            unfocusedLabelColor = Color(0xFF94A3B8),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorBorderColor = Color(0xFFEF4444),
                            errorLabelColor = Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("input_pref_time")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (validateForm()) {
                        onConfirm(name, email, mobile, courseInterest, prefDate, prefTime)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF22D3EE),
                    contentColor = Color(0xFF0F172A)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("btn_submit_booking")
            ) {
                Text("Book Demo Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_cancel_booking")
            ) {
                Text("Cancel", color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
            }
        }
    )
}

@Composable
fun CourseDetailSheet(
    course: CourseEntity,
    isEnrolled: Boolean,
    onDismiss: () -> Unit,
    onEnroll: () -> Unit,
    onBookDemo: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(course.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(course.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(course.overview, fontSize = 13.sp, lineHeight = 18.sp)
                Divider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Duration", fontSize = 11.sp, color = Color.Gray)
                        Text(course.duration, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Column {
                        Text("Fees", fontSize = 11.sp, color = Color.Gray)
                        Text("₹${course.fees}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Column {
                        Text("Installments", fontSize = 11.sp, color = Color.Gray)
                        Text(course.emiOption.substringBefore(" EMI"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Divider()

                Text("Course Syllabus Topics:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                course.syllabus.split(", ").forEachIndexed { i, topic ->
                    Text("${i+1}. $topic", fontSize = 12.sp)
                }

                Divider()
                Text("Expert Trainer: ${course.trainer}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Support: ${course.liveProjects} Live Projects & 100% Placement Support Included", fontSize = 12.sp)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBookDemo) {
                    Text("Book Demo")
                }
                Button(
                    onClick = {
                        onEnroll()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    enabled = !isEnrolled
                ) {
                    Text(if (isEnrolled) "Enrolled" else "Enroll Now")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun SimulatedNotificationsDialog(logs: List<String>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Simulated Dispatch logs", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Under real production conditions, the system initiates background mailers and WhatsApp push APIs. Below are the verified logs of these triggers:", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                logs.forEach { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            log,
                            modifier = Modifier.padding(10.dp),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}

@Composable
fun UPIPaymentDialog(
    course: CourseEntity,
    onDismiss: () -> Unit,
    onPay: (String) -> Unit
) {
    var utr by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Razorpay / UPI Payment Flow", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Course: ${course.title}", fontWeight = FontWeight.Bold)
                Text("Installment Amount: ₹${course.fees / 3} (1/3 of total)", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                // Simulated Razorpay UPI QR drawing
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Lock, contentDescription = "Simulated UPI QR", modifier = Modifier.size(72.dp), tint = Color.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Scan UPI to Pay: ftec@upi", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = utr,
                    onValueChange = { utr = it },
                    label = { Text("Enter 12-Digit Transaction UTR / Ref No") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (utr.isNotEmpty()) {
                        onPay(utr)
                    }
                },
                enabled = utr.isNotEmpty()
            ) {
                Text("Submit Payment Receipt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun InvoiceReceiptDialog(
    receipt: FeePaymentEntity,
    course: CourseEntity?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tax Invoice & Payment Receipt", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("F-TEC INSTITUTE KAMLA NAGAR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("GSTIN: 07FTKND9031K1Z1", fontSize = 10.sp, color = Color.Gray)
                Text("Receipt No: ${receipt.receiptNumber}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Date: ${receipt.paymentDate}", fontSize = 11.sp)
                Divider()
                Spacer(modifier = Modifier.height(4.dp))

                Text("BILL TO STUDENT:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Text(receipt.studentEmail, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Divider()
                Spacer(modifier = Modifier.height(4.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Description", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Amount", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(course?.title ?: "Certified Course Tuition", fontSize = 12.sp)
                    Text("₹${receipt.amountPaid}", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Divider()
                Spacer(modifier = Modifier.height(4.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Collected (Inc GST 18%)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("₹${receipt.amountPaid}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Authorized Signatory\nF-TEC Director", fontSize = 11.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun ContactUsDialog(
    onDismiss: () -> Unit,
    onSubmitEnquiry: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var messageError by remember { mutableStateOf("") }
    val context = LocalContext.current

    val validate = {
        var isValid = true
        if (name.trim().length < 2) {
            nameError = "Name must be at least 2 characters"
            isValid = false
        } else {
            nameError = ""
        }
        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()
        if (!emailRegex.matches(email.trim())) {
            emailError = "Please enter a valid email address"
            isValid = false
        } else {
            emailError = ""
        }
        if (message.trim().length < 5) {
            messageError = "Message must be at least 5 characters"
            isValid = false
        } else {
            messageError = ""
        }
        isValid
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color(0xFF0F172A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Contact Us",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    "F-TEC Institute Kamla Nagar",
                    fontSize = 12.sp,
                    color = Color(0xFF22D3EE)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Quick Contacts Section
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E293B))
                        .padding(12.dp)
                ) {
                    Text(
                        "DIRECT SUPPORT CHANNELS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )

                    // Phone support
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:01142481242")
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText("F-TEC Landline", "011-42481242")
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied landline 011-42481242 to clipboard. No dialer found.", Toast.LENGTH_LONG).show()
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Phone",
                            tint = Color(0xFF22D3EE),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text("Call Campus Reception", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("011-42481242", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // WhatsApp support
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                try {
                                    val chatUri = Uri.parse("https://wa.me/919027599535?text=Hi%20F-TEC%20Institute%2C%20I%20want%20to%20know%20more%20about%20your%20career%20courses.")
                                    val intent = Intent(Intent.ACTION_VIEW, chatUri)
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Could not open WhatsApp support.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "WhatsApp",
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text("WhatsApp Support (9027599535)", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("+91 9027599535", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Email support
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:info@fteckamlanagar.com")
                                }
                                context.startActivity(intent)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email",
                            tint = Color(0xFF22D3EE),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text("Email Admission Cell", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("info@fteckamlanagar.com", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Location Map Support
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val mapIntent = Intent(Intent.ACTION_VIEW).apply {
                                    data = Uri.parse("geo:28.6830,77.2064?q=F-TEC+Institute+Kamla+Nagar+Delhi")
                                }
                                context.startActivity(mapIntent)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Location",
                            tint = Color(0xFF22D3EE),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text("Campus Location", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("Kamla Nagar, Delhi (near DU)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                // Quick Enquiry Form Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "SUBMIT QUICK ENQUIRY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (nameError.isNotEmpty()) nameError = ""
                        },
                        label = { Text("Your Name", fontSize = 12.sp) },
                        isError = nameError.isNotEmpty(),
                        supportingText = if (nameError.isNotEmpty()) {
                            { Text(nameError, color = Color(0xFFEF4444), fontSize = 10.sp) }
                        } else null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = Color(0xFF22D3EE),
                            unfocusedLabelColor = Color(0xFF94A3B8),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorBorderColor = Color(0xFFEF4444),
                            errorLabelColor = Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("contact_input_name")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (emailError.isNotEmpty()) emailError = ""
                        },
                        label = { Text("Email Address", fontSize = 12.sp) },
                        isError = emailError.isNotEmpty(),
                        supportingText = if (emailError.isNotEmpty()) {
                            { Text(emailError, color = Color(0xFFEF4444), fontSize = 10.sp) }
                        } else null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = Color(0xFF22D3EE),
                            unfocusedLabelColor = Color(0xFF94A3B8),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorBorderColor = Color(0xFFEF4444),
                            errorLabelColor = Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("contact_input_email")
                    )

                    OutlinedTextField(
                        value = message,
                        onValueChange = {
                            message = it
                            if (messageError.isNotEmpty()) messageError = ""
                        },
                        label = { Text("Your Message", fontSize = 12.sp) },
                        isError = messageError.isNotEmpty(),
                        supportingText = if (messageError.isNotEmpty()) {
                            { Text(messageError, color = Color(0xFFEF4444), fontSize = 10.sp) }
                        } else null,
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF22D3EE),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = Color(0xFF22D3EE),
                            unfocusedLabelColor = Color(0xFF94A3B8),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                            errorBorderColor = Color(0xFFEF4444),
                            errorLabelColor = Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("contact_input_message")
                    )
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (validate()) {
                            onSubmitEnquiry(name, email, message)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("contact_btn_submit")
                ) {
                    Text("Save & Log", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        if (validate()) {
                            onSubmitEnquiry(name, email, message)
                            try {
                                val encodedText = Uri.encode(
                                    "Hi F-TEC Admissions Desk,\n\n" +
                                    "I would like to submit an enquiry:\n" +
                                    "👤 *Name*: $name\n" +
                                    "📧 *Email*: $email\n" +
                                    "📝 *Message*: $message\n\n" +
                                    "Sent via F-TEC Mobile App."
                                )
                                val chatUri = Uri.parse("https://wa.me/919027599535?text=$encodedText")
                                val intent = Intent(Intent.ACTION_VIEW, chatUri)
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not open WhatsApp. Message saved locally.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("contact_btn_whatsapp_submit")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp Send", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("contact_btn_cancel")
            ) {
                Text("Close", color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium, fontSize = 12.sp)
            }
        }
    )
}
