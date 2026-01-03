package com.interlink.mesh.data.util

import androidx.compose.ui.graphics.Color

// The Data Packet we get from the ID
data class StudentMetadata(
    val isValid: Boolean = false,
    val year: String = "",
    val branch: String = "",
    val branchCode: String = "",
    val welcomeMessage: String = "",
    val themeColor: Color = Color.Gray, // The "Card" Color
    val textColor: Color = Color.Black, // The Text Color
    val tierEmoji: String = ""          // 👑, ⚔️, or 🛡️
)

object StudentIdUtils {

    // --- CONFIGURATION (The only place you need to edit later) ---
    private const val CODE_AIDS = "06"      // Artificial Intelligence & Data Science
    private const val CODE_CYBER = "05"     // CSE - Cyber Security
    private const val CODE_ROBOTICS = "04"  // Robotics & Automation
    private const val CODE_CE = "01"       // Computer Engineering
    private const val CODE_IT = "03"        // Information Technology
    private const val CODE_AIML = "02"      // AI & Machine Learning

    fun parse(id: String): StudentMetadata {
        val cleanId = id.trim().uppercase()

        // Basic Length Check
        if (cleanId.length != 12) return StudentMetadata(isValid = false)

        try {
            // ID Format: AUM 25 01 06 011
            val yearCode = cleanId.substring(3, 5)   // "25"
            val degreeCode = cleanId.substring(5, 7) // "01" (B.Tech)
            val branchCode = cleanId.substring(7, 9) // "06"

            // Only validate B.Tech (01) for now
            if (degreeCode != "01") return StudentMetadata(isValid = false)

            // --- 1. IDENTIFY BRANCH NAME ---
            val branchName = when (branchCode) {
                CODE_AIDS -> "AIDS"
                CODE_CYBER -> "CSE-CY"
                CODE_ROBOTICS -> "RA"
                CODE_CE -> "CE"
                CODE_IT -> "IT"
                CODE_AIML -> "AIML"
                else -> "Unknown Branch"
            }

            // --- 2. THE VIBE ENGINE (Personality Matrix) ---
            val (message, bgColor, txtColor, emoji) = when (branchCode) {

                // 👑 TIER 1: AIDS
                CODE_AIDS -> {
                    val randomMsg = listOf(
                        "✨ System Owner Detected.\nWelcome, A.I. Architect.",
                        "🧠 The Brains of the Operation.\nA.I.D.S. Supremacy.",
                        "🚀 Building the Future.\n(Everyone else just lives in it)."
                    ).random()

                    VibeParams(
                        message = randomMsg,
                        bg = Color(0xFFFFF8E1),   // Gold Tint Background
                        text = Color(0xFFFF8F00), // Deep Gold Text
                        emoji = "👑"
                    )
                }

                // ⚔️ TIER 2: ELITE SQUAD (CY & RA)
                CODE_CYBER -> VibeParams(
                    "🕵️‍♂️ Encryption Key Verified.\nWelcome, Mr. Robot.",
                    Color(0xFFECEFF1), // Metallic Silver Background
                    Color(0xFF455A64), // Blue Grey Text
                    "⚔️"
                )
                CODE_ROBOTICS -> VibeParams(
                    "🦾 Hardware Online.\nBuilding the Iron Man suit?",
                    Color(0xFFECEFF1), // Metallic Silver Background
                    Color(0xFF37474F), // Dark Grey Text
                    "⚔️"
                )

                // 🛡️ TIER 3: SPECIALISTS
                CODE_AIML -> VibeParams(
                    "🤖 Neural Navigator Detected.\nModel Training in Progress.",
                    Color(0xFFF3E5F5), // Light Purple
                    Color(0xFF7B1FA2), // Deep Purple
                    "🛡️"
                )
                CODE_IT -> VibeParams(
                    "☁️ Cloud Commander Detected.\nServer Uplink Established.",
                    Color(0xFFE0F7FA), // Light Cyan
                    Color(0xFF0097A7), // Cyan/Teal
                    "🛡️"
                )
                CODE_CE -> VibeParams(
                    "💻 Silicon Master Detected.\nWelcome to the Mainframe.",
                    Color(0xFFE3F2FD), // Light Blue
                    Color(0xFF1565C0), // Royal Blue
                    "🛡️"
                )

                // FALLBACK
                else -> VibeParams(
                    "🎓 Verified Student.\nClass of '25.",
                    Color(0xFFE8F5E9), // Light Green
                    Color(0xFF2E7D32), // Dark Green
                    "✅"
                )
            }

            return StudentMetadata(
                isValid = true,
                year = "20$yearCode",
                branch = branchName,
                branchCode = branchCode,
                welcomeMessage = message,
                themeColor = bgColor,
                textColor = txtColor,
                tierEmoji = emoji
            )

        } catch (e: Exception) {
            return StudentMetadata(isValid = false)
        }
    }

    // Helper data class to keep the 'when' block clean
    private data class VibeParams(
        val message: String,
        val bg: Color,
        val text: Color,
        val emoji: String
    )
}