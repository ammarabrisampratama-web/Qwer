package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ForumCategory(
    val wireValue: String,
    val nodeTag: String,
    val label: String
) {
    OSINT("OSINT", "[OSINT-NODE]", "OSINT"),
    CVE_WATCH("CVE_WATCH", "[CVE-WATCH]", "CVE Watch"),
    BUG_BOUNTY("BUG_BOUNTY", "[BUG-BOUNTY]", "Bug Bounty"),
    BLUE_TEAM("BLUE_TEAM", "[BLUE-TEAM]", "Blue Team"),
    RED_TEAM_LAB("RED_TEAM_LAB", "[LAB-ETHICAL]", "Ethical Lab");

    companion object {
        fun fromWire(value: String): ForumCategory =
            entries.firstOrNull { it.wireValue == value } ?: OSINT
    }
}

enum class ForumSeverity(
    val wireValue: String,
    val label: String
) {
    INFO("INFO", "INFO"),
    MEDIUM("MEDIUM", "MEDIUM"),
    HIGH("HIGH", "HIGH"),
    CRITICAL("CRITICAL", "CRITICAL");

    companion object {
        fun fromWire(value: String): ForumSeverity =
            entries.firstOrNull { it.wireValue == value } ?: INFO
    }
}

@Keep
@IgnoreExtraProperties
data class UserAliasProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val alias: String = "",
    val specialty: String = "OSINT & AppSec",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IntelThread(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorAlias: String = "",
    val category: String = ForumCategory.OSINT.wireValue,
    val severity: String = ForumSeverity.INFO.wireValue,
    val title: String = "",
    val body: String = "",
    val targetIndicator: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IntelReply(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val authorUid: String = "",
    val authorAlias: String = "",
    val body: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class ForumAiTriageResult(
    val summary: String,
    val riskAssessment: String,
    val keySignals: List<String>,
    val defensiveActions: List<String>,
    val verificationCommand: String
)
