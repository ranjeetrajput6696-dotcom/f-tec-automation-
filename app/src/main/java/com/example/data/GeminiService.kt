package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiRetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun getAIResponse(prompt: String, systemPrompt: String = ""): String {
        return try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                return "[Offline Simulation Mode: Set your GEMINI_API_KEY in the Secrets panel to activate live AI answers!]\n\n" +
                        simulateOfflineAI(prompt)
            }

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                ),
                systemInstruction = if (systemPrompt.isNotEmpty()) {
                    GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
                } else null
            )

            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I apologize, but I received an empty response. Please try again."
        } catch (e: Exception) {
            "I encountered a technical issue: ${e.localizedMessage ?: e.message}.\n\n[Falling back to Local Career Advisor Simulation]:\n" + 
                    simulateOfflineAI(prompt)
        }
    }

    private fun simulateOfflineAI(prompt: String): String {
        val p = prompt.lowercase()
        return when {
            p.contains("recommend") || p.contains("suggest") || p.contains("choose") -> {
                "Based on F-TEC's elite curricula, I recommend combining **Data Analytics** and **SQL Database Engineering** if you are interested in corporate business intelligence. If you want to touch cutting-edge tech, go for the **Agentic AI & Multi-Agent Systems** and **Generative AI** track. For creative minds, **Graphics & UI/UX Designing** combined with **Web Development** is highly sought after by local and global brands."
            }
            p.contains("placement") || p.contains("job") || p.contains("salary") -> {
                "F-TEC Institute Kamla Nagar provides complete 100% placement support. Our students secure packages ranging from ₹4.5 LPA to ₹18 LPA in firms like Tech Mahindra, Cognizant, Wipro, and Lenskart. We offer Resume Building, ATS optimization, and mock interview preparation inside our dedicated Placement Portal!"
            }
            p.contains("fee") || p.contains("cost") || p.contains("emi") -> {
                "Our course fees range from ₹6,000 for Advanced Excel to ₹45,000 for our 6-month Data Science Professional course. We offer flexible monthly installment plans (EMIs starting at ₹5,000/month) and interest-free options to ensure financial concerns never stand in the way of your industry training."
            }
            p.contains("python") || p.contains("code") || p.contains("error") || p.contains("doubt") -> {
                "As your local AI tutor, let me help you resolve this doubt: For Python programming or machine learning issues, always check your imports (e.g., import numpy as np) and ensure data dimensions align. If you are query-building in SQL, double-check your JOIN criteria to prevent cartesian products. Upload your complete codebase or doubt details in our discussion forum or contact Dr. Amit Sharma at 011-42481242!"
            }
            else -> {
                "F-TEC Institute Kamla Nagar is Delhi's premier destination for career transformation. Our training in Data Analytics, Agentic AI, Full-Stack Development, and Tally Prime includes live projects, industry-expert mentors, and certified placement support. Let me know if you would like me to help you book a free demo, recommend courses, builder your resume, or analyze placement prospects!"
            }
        }
    }
}
