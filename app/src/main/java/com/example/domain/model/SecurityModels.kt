package com.example.domain.model

enum class Severity(val label: String, val weight: Int) {
    CRITICAL("KRITIS", 4),
    HIGH("TINGGI", 3),
    MEDIUM("SEDANG", 2),
    LOW("RENDAH", 1),
    PASS("AMAN", 0)
}

data class HeaderCheckResult(
    val headerName: String,
    val present: Boolean,
    val value: String?,
    val severity: Severity,
    val summary: String,
    val remediation: String
)

data class TlsCertInfo(
    val protocol: String,
    val cipherSuite: String,
    val subject: String,
    val issuer: String,
    val validFrom: String,
    val validUntil: String,
    val daysRemaining: Long,
    val sha256Fingerprint: String,
    val subjectAltNames: List<String>,
    val isStrongTls: Boolean,
    val tlsWarnings: List<String>
)

data class RedirectHop(
    val url: String,
    val statusCode: Int,
    val location: String?
)

data class CookieSecurityInfo(
    val name: String,
    val hasSecure: Boolean,
    val hasHttpOnly: Boolean,
    val sameSite: String?,
    val isCompliant: Boolean
)

data class DisclosureFilesInfo(
    val hasSecurityTxt: Boolean,
    val securityTxtPreview: String?,
    val hasRobotsTxt: Boolean,
    val robotsDisallowCount: Int,
    val robotsInterestingPaths: List<String>
)

data class WafDetectionInfo(
    val detected: Boolean,
    val providerName: String,
    val confidence: String,
    val evidenceHeaders: List<String>
)

data class TechStackItem(
    val name: String,
    val category: String,
    val evidence: String
)

data class CorsAuditInfo(
    val testedOrigin: String,
    val allowOriginHeader: String?,
    val allowCredentials: Boolean,
    val allowMethods: String?,
    val reflectsUntrustedOrigin: Boolean,
    val isWildcardWithCredentials: Boolean,
    val severity: Severity,
    val summary: String,
    val remediation: String
)

data class ScoreMatrix(
    val tlsScore: Int,
    val headersScore: Int,
    val corsScore: Int,
    val wafStackScore: Int,
    val surfaceScore: Int
)

data class ExecutiveSummary(
    val riskRating: String,
    val criticalCount: Int,
    val highCount: Int,
    val mediumCount: Int,
    val topRemediations: List<String>,
    val summaryParagraph: String
)

data class WebAuditResult(
    val targetUrl: String,
    val finalUrl: String,
    val host: String,
    val statusCode: Int,
    val protocol: String,
    val latencyMs: Long,
    val serverBanner: String?,
    val poweredByBanner: String?,
    val score: Int,
    val grade: String,
    val scoreMatrix: ScoreMatrix,
    val executiveSummary: ExecutiveSummary,
    val wafInfo: WafDetectionInfo,
    val techStack: List<TechStackItem>,
    val corsAudit: CorsAuditInfo,
    val tlsInfo: TlsCertInfo?,
    val redirectChain: List<RedirectHop>,
    val headerChecks: List<HeaderCheckResult>,
    val cookieFindings: List<CookieSecurityInfo>,
    val disclosureFiles: DisclosureFilesInfo,
    val rawHeaders: Map<String, String>,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class ApiProbeFinding(
    val title: String,
    val severity: Severity,
    val detail: String
)

data class ApiProbeResult(
    val endpointUrl: String,
    val method: String,
    val statusCode: Int,
    val latencyMs: Long,
    val contentType: String?,
    val cacheControl: String?,
    val rateLimitInfo: String?,
    val corsAllowOrigin: String?,
    val cspHeader: String?,
    val bodyPreview: String,
    val findings: List<ApiProbeFinding>
)

data class DnsRecordItem(
    val name: String,
    val type: String,
    val ttl: Int,
    val data: String
)

data class EmailSecurityAudit(
    val hasSpf: Boolean,
    val spfRecord: String?,
    val hasDmarc: Boolean,
    val dmarcRecord: String?,
    val hasCaa: Boolean,
    val caaRecords: List<String>,
    val summaryNotes: List<String>
)

data class DnsReconResult(
    val domain: String,
    val records: List<DnsRecordItem>,
    val emailAudit: EmailSecurityAudit,
    val queryTimeMs: Long,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class CtSubdomainItem(
    val hostname: String,
    val issuerCount: Int
)

data class CtSubdomainResult(
    val domain: String,
    val subdomains: List<CtSubdomainItem>,
    val totalCertEntries: Int,
    val queryTimeMs: Long
)

data class RdapDomainInfo(
    val domain: String,
    val registrar: String,
    val createdDate: String?,
    val updatedDate: String?,
    val expiresDate: String?,
    val statusFlags: List<String>,
    val dnssecSigned: Boolean,
    val nameservers: List<String>
)

data class PortScanResult(
    val port: Int,
    val serviceName: String,
    val isOpen: Boolean,
    val latencyMs: Long,
    val banner: String?,
    val riskNote: String,
    val severity: Severity
)

data class JwtFinding(
    val title: String,
    val severity: Severity,
    val detail: String
)

data class JwtAuditResult(
    val validStructure: Boolean,
    val headerJson: String,
    val payloadJson: String,
    val signatureHexPreview: String,
    val algorithm: String,
    val issuer: String?,
    val subject: String?,
    val expiresAtFormatted: String?,
    val isExpired: Boolean?,
    val findings: List<JwtFinding>
)

data class PasswordAuditResult(
    val length: Int,
    val entropyBits: Double,
    val strengthLabel: String,
    val crackTimeEstimate: String,
    val charsetSize: Int,
    val hasLower: Boolean,
    val hasUpper: Boolean,
    val hasDigit: Boolean,
    val hasSymbol: Boolean,
    val recommendations: List<String>
)

data class HashOutput(
    val md5: String,
    val sha1: String,
    val sha256: String,
    val sha512: String,
    val hmacSha256: String?
)

data class PhishingIndicator(
    val title: String,
    val severity: Severity,
    val detail: String
)

data class PhishingAnalysisResult(
    val normalizedUrl: String,
    val host: String,
    val riskScore: Int,
    val verdict: String,
    val isSafeLikely: Boolean,
    val indicators: List<PhishingIndicator>,
    val advice: String
)

data class CtfMission(
    val id: String,
    val title: String,
    val category: String,
    val xpReward: Int,
    val briefing: String,
    val artifact: String,
    val hint: String,
    val expectedAnswer: String
)

data class CyberTerm(
    val term: String,
    val simpleMeaning: String,
    val realWorldExample: String
)

data class CyberConceptGuide(
    val id: String,
    val title: String,
    val levelTag: String,
    val simpleAnalogy: String,
    val whyDangerous: String,
    val howToProtect: String,
    val quickExample: String
)

enum class EducationLevel(val label: String, val badge: String) {
    SD_MI("SD / MI", "Dasar Keamanan Anak"),
    SMP("SMP", "Remaja & Sosmed Aman"),
    SMA_SMK("SMA / SMK", "Etika Siber & CTF"),
    KAMPUS("Kuliah / Kampus", "AppSec, OWASP & PTES")
}

data class EducationModule(
    val level: EducationLevel,
    val headline: String,
    val points: List<String>,
    val samplePhishingUrl: String
)

enum class CodingLanguage(val label: String, val fileExt: String) {
    PYTHON("Python", ".py"),
    HTML_JS("HTML / JS", ".html"),
    SQL_SEC("SQL Defense", ".sql"),
    SERVER_SEC("Server / Docker", ".conf")
}

data class CodingLesson(
    val id: String,
    val level: EducationLevel,
    val language: CodingLanguage,
    val title: String,
    val simpleSummary: String,
    val proSummary: String,
    val starterCode: String,
    val viralDemoCode: String,
    val hint: String,
    val xpReward: Int
)

data class SandboxRunResult(
    val consoleLines: List<String>,
    val passed: Boolean,
    val feedbackSimple: String,
    val feedbackPro: String
)

enum class ThreatVectorCategory(val label: String) {
    ALL("Semua"),
    DDOS("DDoS Flood"),
    SSH_BRUTE("SSH Brute-Force"),
    WEB_SQLI("Web / SQLi"),
    PHISHING("Phishing")
}

data class GlobalCityNode(
    val id: String,
    val name: String,
    val country: String,
    val xRatio: Float,
    val yRatio: Float
)

data class GlobalThreatArc(
    val id: String,
    val source: GlobalCityNode,
    val target: GlobalCityNode,
    val category: ThreatVectorCategory,
    val protocolPort: String,
    val severity: Severity,
    val simpleNote: String,
    val proNote: String
)

data class LiveCveFeedItem(
    val cveId: String,
    val vendorProduct: String,
    val title: String,
    val dateAdded: String,
    val shortSummary: String,
    val mitigation: String,
    val isLiveFromFeed: Boolean
)

data class ServerEduModule(
    val level: EducationLevel,
    val headline: String,
    val analogySimple: String,
    val points: List<String>,
    val keyPorts: List<String>,
    val sampleCommand: String
)

data class VirtualServerDefenseState(
    val ufwActive: Boolean = false,
    val telnetBlocked: Boolean = false,
    val envProtected: Boolean = false,
    val nginxHidden: Boolean = false,
    val hardeningCompleted: Boolean = false,
    val terminalHistory: List<String> = listOf(
        "QWER Linux Server 24.04 LTS (Kernel 6.8.0-sec) // Virtual SysAdmin Sandbox",
        "Ketik 'help' atau ketuk chip perintah cepat untuk mengamankan server.",
        "Misi: Aktifkan UFW, blokir port Telnet 23, kunci izin .env (chmod 600), & sembunyikan versi Nginx."
    )
)

data class ServerHealthReport(
    val host: String,
    val finalUrl: String,
    val httpStatus: Int,
    val latencyMs: Long,
    val serverBanner: String?,
    val poweredByBanner: String?,
    val tlsProtocol: String?,
    val hasSpf: Boolean,
    val hasDmarc: Boolean,
    val hasCaa: Boolean,
    val openPorts: List<PortScanResult>,
    val score: Int,
    val simpleVerdict: String,
    val proNotes: List<String>,
    val checkedAtMillis: Long = System.currentTimeMillis()
)

enum class ReelVisualMode {
    PASSWORD_CRACK,
    SQL_INJECTION,
    PACKET_TLS,
    PORT_SCAN,
    PHISHING_SCAN,
    XSS_BLOCK
}

data class HackerReelEpisode(
    val id: String,
    val creatorHandle: String,
    val badgeTag: String,
    val title: String,
    val level: EducationLevel,
    val visualMode: ReelVisualMode,
    val captionSimple: String,
    val captionPro: String,
    val terminalScript: String,
    val defenseRule: String,
    val practiceLessonId: String?,
    val defaultLikes: Int
)

enum class ApexCommand(
    val slash: String,
    val title: String,
    val phaseLabel: String,
    val summary: String
) {
    RECON("/recon", "Deep Recon & Surface", "FASE 1 • RECON", "Subdomain, JS/secret mining, endpoint high-value & workflow pasif/aktif."),
    AUDIT("/audit", "Web & API Hunter", "FASE 2 • OWASP", "Inspeksi HTTP/kode: IDOR/BOLA, SQLi, SSRF, XSS, JWT, CORS & LFI."),
    LOGIC("/logic", "Business Logic & Race", "FASE 2 • LOGIC", "Cek race condition, manipulasi harga/kupon, mass assignment & bypass alur."),
    AI_REDTEAM("/ai-redteam", "AI / LLM Red Team", "FASE 3 • OWASP LLM", "Audit Prompt Injection, Excessive Agency, RAG poisoning & Markdown exfil."),
    CHAIN("/chain", "Vulnerability Chaining", "FASE 4 • ESCALATION", "Rangkai beberapa celah Low/Medium menjadi dampak Critical/High nyata."),
    REPORT("/report", "Triage-Ready Report", "FASE 5 • CVSS 3.1", "Hitung CVSS v3.1 + susun laporan siap kirim HackerOne/Bugcrowd/Audit."),
    PATCH("/patch", "Patch & WAF Guardrail", "FASE 5 • DEFENSE", "Sintesis kode patch aman, rule WAF, serta pagar guardrail AI/Agent.")
}

data class CvssMetricsInput(
    val av: String = "N",    // N, A, L, P
    val ac: String = "L",    // L, H
    val pr: String = "N",    // N, L, H
    val ui: String = "N",    // N, R
    val scope: String = "U", // U, C
    val conf: String = "H",  // N, L, H
    val integ: String = "L", // N, L, H
    val avail: String = "N"  // N, L, H
)

data class CvssScoreResult(
    val score: Double,
    val severityLabel: String,
    val vectorString: String
)

data class ApexFinding(
    val id: String,
    val phase: String,
    val title: String,
    val category: String,
    val severity: Severity,
    val cvssVector: String,
    val cvssScore: Double,
    val evidence: String,
    val nonDestructivePoc: String,
    val impactAnalysis: String,
    val remediationPatch: String
)

data class ApexChainLink(
    val title: String,
    val combinedSeverity: Severity,
    val combinedCvss: Double,
    val steps: List<String>,
    val businessImpact: String
)

data class ApexLabPreset(
    val id: String,
    val label: String,
    val command: ApexCommand,
    val scope: String,
    val stack: String,
    val payload: String
)

data class ApexAnalysisReport(
    val command: ApexCommand,
    val scope: String,
    val stack: String,
    val highValueSurface: List<String>,
    val workflowCommands: List<String>,
    val findings: List<ApexFinding>,
    val chains: List<ApexChainLink>,
    val cvssSummary: CvssScoreResult,
    val triageMarkdown: String,
    val patchSnippet: String,
    val wafGuardrailRules: List<String>
)

enum class QwerAiRole { USER, MODEL }

data class QwerAiMessage(
    val id: String,
    val role: QwerAiRole,
    val text: String,
    val hasImage: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class QwerAiStructuredBrief(
    val title: String,
    val riskLevel: String,
    val simpleSummary: String,
    val actionSteps: List<String>,
    val secureExample: String
)

sealed interface QwerAiUiState {
    data object Idle : QwerAiUiState
    data object Loading : QwerAiUiState
    data class Streaming(val partialText: String) : QwerAiUiState
    data class Success(val text: String) : QwerAiUiState
    data class Error(val message: String) : QwerAiUiState
}

sealed interface ScanUiState<out T> {
    data object Idle : ScanUiState<Nothing>
    data object Loading : ScanUiState<Nothing>
    data class Success<T>(val data: T) : ScanUiState<T>
    data class Error(val message: String) : ScanUiState<Nothing>
}
