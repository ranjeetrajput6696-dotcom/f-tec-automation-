package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.CourseEntity
import com.example.ui.screens.FreeDemoBookingDialog
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val mockCourses = listOf(
        CourseEntity(
            id = "ds_prod",
            title = "Data Science Professional",
            overview = "Master Machine Learning and AI models",
            syllabus = "Stats, Python, Regression, Clustering, Neural Networks",
            duration = "6 Months",
            fees = 45000,
            emiOption = "₹7,500/month",
            liveProjects = 4,
            hasPlacementSupport = true,
            trainer = "Dr. Amit Verma",
            category = "Data Science",
            rating = 4.8f
        )
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        FreeDemoBookingDialog(
            initialCourse = "Data Science Professional",
            coursesList = mockCourses,
            onDismiss = {},
            onConfirm = { _, _, _, _, _, _ -> }
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
