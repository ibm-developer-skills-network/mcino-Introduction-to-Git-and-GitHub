package com.interlink.mesh.data.util

import androidx.compose.ui.graphics.Color

// The Data Packet we get from the ID
data class StudentMetadata(
    val isValid: Boolean = false,
    val year: String = "",
    val institute: String = "", // Changed from 'degree' to 'institute'
    val branch: String = "",
    val rollNo: String = "",

    // --- VIBE ENGINE PROPERTIES ---
    val welcomeMessage: String = "",
    val themeColor: Color = Color.Gray,
    val textColor: Color = Color.Black,
    val tierEmoji: String = ""
)

object StudentIdUtils {

    // --- CONFIGURATION ---
    // Course Codes (Based on "School of Engineering & Technology" Institute 01)
    private const val CODE_AIDS = "06"      // Artificial Intelligence & Data Science (Confirmed)
    private const val CODE_CYBER = "05"     // Cyber Security (Hypothesis)
    private const val CODE_ROBOTICS = "04"  // Robotics (Hypothesis)
    private const val CODE_CSE = "01"       // Computer Science (Hypothesis)
    private const val CODE_IT = "03"        // IT (Hypothesis)
    private const val CODE_AIML = "07"      // AIML (Hypothesis)

    fun parse(id: String): StudentMetadata {
        val cleanId = id.trim().uppercase()

        if (cleanId.length != 12) return StudentMetadata(isValid = false)

        try {
            // ID Format: AUM 25 01 06 011
            // Indices:   012 34 56 78 901

            val uniCode = cleanId.substring(0, 3)    // "AUM"
            val yearCode = cleanId.substring(3, 5)   // "25" (Batch Year)
            val instituteCode = cleanId.substring(5, 7) // "01" (Institute / School Code)
            val courseCode = cleanId.substring(7, 9) // "06" (Course / Branch Code)
            val rollNo = cleanId.substring(9, 12)    // "011" (Roll No)

            // 1. YEAR LOGIC
            val fullYear = "20$yearCode"

            // 2. INSTITUTE LOGIC
            // 01 = School of Engineering & Technology
            // We only validate Engineering for this app version
            if (instituteCode != "01") return StudentMetadata(isValid = false)
            val instituteName = "School of Engineering"

            // 3. BRANCH/COURSE LOGIC
            val branchName = when (courseCode) {
                CODE_AIDS -> "AIDS"
                CODE_CYBER -> "CSE-CY"
                CODE_ROBOTICS -> "RA"
                CODE_CSE -> "CSE"
                CODE_IT -> "IT"
                CODE_AIML -> "AIML"
                else -> "Unknown Course"
            }

            // --- 4. THE VIBE ENGINE ---
            val (message, bgColor, txtColor, emoji) = when (courseCode) {

                // 👑 TIER 1: AIDS (System Owners)
                CODE_AIDS -> {
                    val randomMsg = listOf(
                        "✨ System Owner Detected.\nWelcome, A.I. Architect.",
                        "🧠 The Brains of the Operation.\nA.I.D.S. Supremacy.",
                        "🚀 Building the Future.\n(Everyone else just lives in it)."
                    ).random()

                    VibeParams(
                        message = randomMsg,
                        bg = Color(0xFFFFF8E1),   // Gold Tint
                        text = Color(0xFFFF8F00), // Deep Gold
                        emoji = "👑"
                    )
                }

                // ⚔️ TIER 2: ELITE SQUAD (CY & RA)
                CODE_CYBER -> VibeParams(
                    "🕵️‍♂️ Encryption Key Verified.\nWelcome, Mr. Robot.",
                    Color(0xFFECEFF1), // Silver
                    Color(0xFF455A64), // Blue Grey
                    "⚔️"
                )
                CODE_ROBOTICS -> VibeParams(
                    "🦾 Hardware Online.\nBuilding the Iron Man suit?",
                    Color(0xFFECEFF1), // Silver
                    Color(0xFF37474F), // Dark Grey
                    "⚔️"
                )

                // 🛡️ TIER 3: SPECIALISTS (Neutral Cool)
                CODE_AIML -> VibeParams("🤖 Neural Navigator Detected.\nModel Training...", Color(0xFFF3E5F5), Color(0xFF7B1FA2), "🛡️")
                CODE_IT -> VibeParams("☁️ Cloud Commander Detected.\nUplink Established.", Color(0xFFE0F7FA), Color(0xFF0097A7), "🛡️")
                CODE_CSE -> VibeParams("💻 Silicon Master Detected.\nWelcome to Mainframe.", Color(0xFFE3F2FD), Color(0xFF1565C0), "🛡️")

                // FALLBACK
                else -> VibeParams(
                    "🎓 Verified Student.\nClass of '$yearCode.",
                    Color(0xFFE8F5E9), // Green
                    Color(0xFF2E7D32), // Dark Green
                    "✅"
                )
            }

            return StudentMetadata(
                isValid = true,
                year = fullYear,
                institute = instituteName,
                branch = branchName,
                rollNo = rollNo,
                welcomeMessage = message,
                themeColor = bgColor,
                textColor = txtColor,
                tierEmoji = emoji
            )

        } catch (e: Exception) {
            return StudentMetadata(isValid = false)
        }
    }

    private data class VibeParams(
        val message: String,
        val bg: Color,
        val text: Color,
        val emoji: String
    )
}