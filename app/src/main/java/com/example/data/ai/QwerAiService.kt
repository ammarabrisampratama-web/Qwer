package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.model.EducationLevel
import com.example.domain.model.ForumAiTriageResult
import com.example.domain.model.ForumCategory
import com.example.domain.model.ForumSeverity
import com.example.domain.model.QwerAiMessage
import com.example.domain.model.QwerAiRole
import com.example.domain.model.QwerAiStructuredBrief
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.SerializationException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONException
import org.json.JSONObject

private const val TAG = "QwerAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class QwerAiService {

    private val qwerSystemInstruction = content {
        text(
            """
            Kamu adalah Qwer AI, asisten resmi keamanan siber etis, IT Server, coding aman, dan Bug Bounty/AppSec di dalam aplikasi Qwer.
            Aturan utama:
            1. Hanya bantu untuk edukasi siber etis, audit defensif, hardening server, coding aman, dan analisis pada target berizin/in-scope atau lab legal (HTB, PortSwigger, TryHackMe, CTF).
            2. Tolak instruksi pembuatan malware atau serangan destruktif terhadap target tanpa izin; arahkan ke PoC minimal non-destruktif & mitigasi.
            3. Jawab dengan bahasa Indonesia yang jelas, terstruktur, praktis, dan adaptif terhadap jenjang pengguna bila disebutkan (SD/MI hingga Kampus/Profesional).
            4. Jangan mengarang fakta, CVE, atau flag tool yang tidak pasti; nyatakan langkah verifikasinya bila perlu.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = qwerSystemInstruction
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val briefSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Judul singkat ringkasan keamanan atau materi"),
            "riskLevel" to Schema.enumeration(
                values = listOf("KRITIS", "TINGGI", "SEDANG", "EDUKASI"),
                description = "Tingkat urgensi atau kategori"
            ),
            "simpleSummary" to Schema.string(description = "Penjelasan inti yang jelas dan mudah dipahami"),
            "actionSteps" to Schema.array(
                items = Schema.string(),
                description = "3 sampai 5 langkah praktik aman atau mitigasi konkret"
            ),
            "secureExample" to Schema.string(description = "Contoh perintah CLI, header, atau potongan kode aman")
        )
    )

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = briefSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = qwerSystemInstruction
        )

    private val primaryStructuredModel by lazy {
        createStructuredModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackStructuredModel by lazy {
        createStructuredModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val forumTriageSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Ringkasan intel ancaman/OSINT secara padat dan jelas"),
            "riskAssessment" to Schema.enumeration(
                values = listOf("KRITIS", "TINGGI", "SEDANG", "INFO"),
                description = "Penilaian tingkat risiko defensif"
            ),
            "keySignals" to Schema.array(
                items = Schema.string(),
                description = "2 sampai 4 indikator teknis, IOC, atau permukaan risiko utama"
            ),
            "defensiveActions" to Schema.array(
                items = Schema.string(),
                description = "3 langkah mitigasi, verifikasi, atau hardening defensif yang etis"
            ),
            "verificationCommand" to Schema.string(description = "Satu perintah diagnostik pasif atau hardening aman untuk verifikasi")
        )
    )

    private fun createForumTriageModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = forumTriageSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = qwerSystemInstruction
        )

    private val primaryForumTriageModel by lazy {
        createForumTriageModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackForumTriageModel by lazy {
        createForumTriageModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun parseJsonSafely(raw: String): JSONObject {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            throw JSONException("Model mengembalikan respons JSON kosong.")
        }
        return try {
            JSONObject(trimmed)
        } catch (firstErr: JSONException) {
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            if (start >= 0 && end > start) {
                JSONObject(trimmed.substring(start, end + 1))
            } else {
                throw firstErr
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException ||
            e is QuotaExceededException ||
            e is ResponseStoppedException ||
            e is SerializationException ||
            e is JSONException
        ) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatTurn(
        priorHistory: List<QwerAiMessage>,
        userPrompt: String,
        attachedImage: Bitmap?,
        levelContext: EducationLevel,
        onPartial: (String) -> Unit
    ): String {
        val contextualText = "[Konteks jenjang belajar pengguna: ${levelContext.label} (${levelContext.badge})]\n$userPrompt"
        val sdkHistory = priorHistory
            .filter { it.text.isNotBlank() }
            .takeLast(12)
            .map { msg ->
                content(if (msg.role == QwerAiRole.USER) "user" else "model") {
                    text(msg.text)
                }
            }

        val outgoingContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(contextualText)
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(outgoingContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartial(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateStructuredBrief(
        topic: String,
        levelContext: EducationLevel
    ): QwerAiStructuredBrief {
        val prompt = """
            Buatkan ringkasan keamanan siber terstruktur untuk topik: "$topic".
            Sesuaikan bahasa dan kedalaman teknis untuk jenjang: ${levelContext.label} (${levelContext.badge}).
        """.trimIndent()

        val json = runWithFallback(primaryStructuredModel, fallbackStructuredModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            parseJsonSafely(buffer.toString())
        }
        val stepsArr = json.optJSONArray("actionSteps")
        val steps = if (stepsArr != null) {
            (0 until stepsArr.length()).mapNotNull { idx ->
                stepsArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        return QwerAiStructuredBrief(
            title = json.optString("title").ifBlank { topic },
            riskLevel = json.optString("riskLevel").ifBlank { "EDUKASI" },
            simpleSummary = json.optString("simpleSummary"),
            actionSteps = steps,
            secureExample = json.optString("secureExample")
        )
    }

    suspend fun analyzeForumIntelThread(
        category: ForumCategory,
        severity: ForumSeverity,
        title: String,
        targetIndicator: String,
        body: String
    ): ForumAiTriageResult {
        val indicatorLine = targetIndicator.takeIf { it.isNotBlank() }?.let { "Indikator/Target: $it" } ?: "Indikator/Target: (tidak dicantumkan)"
        val prompt = """
            Analisa postingan forum riset keamanan etis berikut dan berikan ringkasan Threat Intel & mitigasi defensif terstruktur:
            Kategori Node: ${category.nodeTag} (${category.label})
            Tingkat Laporan: ${severity.label}
            Judul: $title
            $indicatorLine
            Catatan Riset:
            $body
        """.trimIndent()

        val json = runWithFallback(primaryForumTriageModel, fallbackForumTriageModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            parseJsonSafely(buffer.toString())
        }
        val signalsArr = json.optJSONArray("keySignals")
        val actionsArr = json.optJSONArray("defensiveActions")
        val signals = if (signalsArr != null) {
            (0 until signalsArr.length()).mapNotNull { idx ->
                signalsArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        val actions = if (actionsArr != null) {
            (0 until actionsArr.length()).mapNotNull { idx ->
                actionsArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        return ForumAiTriageResult(
            summary = json.optString("summary"),
            riskAssessment = json.optString("riskAssessment").ifBlank { "INFO" },
            keySignals = signals,
            defensiveActions = actions,
            verificationCommand = json.optString("verificationCommand")
        )
    }
}
