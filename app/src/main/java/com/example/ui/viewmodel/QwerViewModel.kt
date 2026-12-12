package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.academy.CyberAcademyEngine
import com.example.data.academy.CyberCodingEngine
import com.example.data.ai.QwerAiService
import com.example.data.crypto.CryptoSecurityLab
import com.example.data.local.AuditReportEntity
import com.example.data.local.AuthorizationPreferences
import com.example.data.local.QwerDatabase
import com.example.data.local.SecurityRepository
import com.example.data.network.NetworkReconScanner
import com.example.data.network.WebSecurityScanner
import com.example.data.server.ItServerThreatEngine
import com.example.domain.model.ApexAnalysisReport
import com.example.domain.model.ApexCommand
import com.example.domain.model.ApexLabPreset
import com.example.domain.model.ApiProbeResult
import com.example.domain.model.CodingLesson
import com.example.domain.model.CvssMetricsInput
import com.example.domain.model.CvssScoreResult
import com.example.domain.model.CtSubdomainResult
import com.example.domain.model.CtfMission
import com.example.domain.model.CyberConceptGuide
import com.example.domain.model.CyberTerm
import com.example.domain.model.DnsReconResult
import com.example.domain.model.EducationLevel
import com.example.domain.model.EducationModule
import com.example.domain.model.GlobalCityNode
import com.example.domain.model.GlobalThreatArc
import com.example.domain.model.HackerReelEpisode
import com.example.domain.model.HashOutput
import com.example.domain.model.JwtAuditResult
import com.example.domain.model.LiveCveFeedItem
import com.example.domain.model.PasswordAuditResult
import com.example.domain.model.PhishingAnalysisResult
import com.example.domain.model.PortScanResult
import com.example.domain.model.QwerAiMessage
import com.example.domain.model.QwerAiRole
import com.example.domain.model.QwerAiStructuredBrief
import com.example.domain.model.QwerAiUiState
import com.example.domain.model.RdapDomainInfo
import com.example.domain.model.SandboxRunResult
import com.example.domain.model.ScanUiState
import com.example.domain.model.ServerEduModule
import com.example.domain.model.ServerHealthReport
import com.example.domain.model.ThreatVectorCategory
import com.example.domain.model.VirtualServerDefenseState
import com.example.domain.model.WebAuditResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CryptoSubTab { JWT, HASH, ENTROPY, CODEC }
enum class CodecMode { BASE64, URL, HEX, ROT13 }

class QwerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SecurityRepository(
        webScanner = WebSecurityScanner(),
        reconScanner = NetworkReconScanner(),
        cryptoLab = CryptoSecurityLab(),
        academyEngine = CyberAcademyEngine(),
        codingEngine = CyberCodingEngine(),
        serverEngine = ItServerThreatEngine(),
        auditReportDao = QwerDatabase.getInstance(application).auditReportDao(),
        authPrefs = AuthorizationPreferences(application)
    )
    private val aiService = QwerAiService()

    val isRoeConfirmed: StateFlow<Boolean> = repository.isRoeConfirmed.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val isDarkTheme: StateFlow<Boolean> = repository.isDarkTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    fun setThemeMode(isDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(isDark)
            appendTelemetry(if (isDark) "[THEME] Mode Layar Hitam (Dark SOC) aktif." else "[THEME] Mode Layar Putih (Daylight Paper) aktif.")
        }
    }

    fun toggleThemeMode() {
        setThemeMode(!isDarkTheme.value)
    }

    val customTargets: StateFlow<List<String>> = repository.customTargets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedReports: StateFlow<List<AuditReportEntity>> = repository.savedReports.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _targetInput = MutableStateFlow("qwer.dev")
    val targetInput: StateFlow<String> = _targetInput.asStateFlow()

    private val _showRoeDialog = MutableStateFlow(false)
    val showRoeDialog: StateFlow<Boolean> = _showRoeDialog.asStateFlow()

    private var pendingAuthorizedAction: (() -> Unit)? = null

    private val _webAuditState = MutableStateFlow<ScanUiState<WebAuditResult>>(ScanUiState.Idle)
    val webAuditState: StateFlow<ScanUiState<WebAuditResult>> = _webAuditState.asStateFlow()

    // API Endpoint Prober states
    private val _apiPathInput = MutableStateFlow("/.well-known/security.txt")
    val apiPathInput: StateFlow<String> = _apiPathInput.asStateFlow()

    private val _apiMethod = MutableStateFlow("GET")
    val apiMethod: StateFlow<String> = _apiMethod.asStateFlow()

    private val _apiProbeState = MutableStateFlow<ScanUiState<ApiProbeResult>>(ScanUiState.Idle)
    val apiProbeState: StateFlow<ScanUiState<ApiProbeResult>> = _apiProbeState.asStateFlow()

    // Recon states
    private val _reconDomainInput = MutableStateFlow("qwer.dev")
    val reconDomainInput: StateFlow<String> = _reconDomainInput.asStateFlow()

    private val _dnsReconState = MutableStateFlow<ScanUiState<DnsReconResult>>(ScanUiState.Idle)
    val dnsReconState: StateFlow<ScanUiState<DnsReconResult>> = _dnsReconState.asStateFlow()

    private val _ctSubdomainState = MutableStateFlow<ScanUiState<CtSubdomainResult>>(ScanUiState.Idle)
    val ctSubdomainState: StateFlow<ScanUiState<CtSubdomainResult>> = _ctSubdomainState.asStateFlow()

    private val _rdapState = MutableStateFlow<ScanUiState<RdapDomainInfo>>(ScanUiState.Idle)
    val rdapState: StateFlow<ScanUiState<RdapDomainInfo>> = _rdapState.asStateFlow()

    private val _portScanState = MutableStateFlow<ScanUiState<List<PortScanResult>>>(ScanUiState.Idle)
    val portScanState: StateFlow<ScanUiState<List<PortScanResult>>> = _portScanState.asStateFlow()

    private val _telemetryLogs = MutableStateFlow(
        listOf(
            "[SYS_BOOT] QWER Tactical Cyber Console v2.4 siap.",
            "[CRYPTO_CORE] SHA-256 / HMAC / CSPRNG & JWT Auditor aktif.",
            "[ROE_GATE] Menunggu konfirmasi lingkup otorisasi resmi..."
        )
    )
    val telemetryLogs: StateFlow<List<String>> = _telemetryLogs.asStateFlow()

    // Crypto Lab States
    private val _cryptoSubTab = MutableStateFlow(CryptoSubTab.JWT)
    val cryptoSubTab: StateFlow<CryptoSubTab> = _cryptoSubTab.asStateFlow()

    private val _jwtInput = MutableStateFlow(
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJxd2VyLWFkbWluIiwiaXNzIjoicXdlci5kZXYiLCJyb2xlIjoiYXVkaXRvciIsImlhdCI6MTc2MDAwMDAwMH0.dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
    )
    val jwtInput: StateFlow<String> = _jwtInput.asStateFlow()

    private val _jwtAuditResult = MutableStateFlow<JwtAuditResult?>(null)
    val jwtAuditResult: StateFlow<JwtAuditResult?> = _jwtAuditResult.asStateFlow()

    private val _hashInput = MutableStateFlow("qwer-security-payload")
    val hashInput: StateFlow<String> = _hashInput.asStateFlow()

    private val _hmacSecret = MutableStateFlow("qwer-hmac-key")
    val hmacSecret: StateFlow<String> = _hmacSecret.asStateFlow()

    private val _hashOutput = MutableStateFlow(repository.computeHashes("qwer-security-payload", "qwer-hmac-key"))
    val hashOutput: StateFlow<HashOutput> = _hashOutput.asStateFlow()

    private val _passwordInput = MutableStateFlow("Qwer!2026#CyberSec")
    val passwordInput: StateFlow<String> = _passwordInput.asStateFlow()

    private val _passwordAudit = MutableStateFlow(repository.auditPassword("Qwer!2026#CyberSec"))
    val passwordAudit: StateFlow<PasswordAuditResult> = _passwordAudit.asStateFlow()

    private val _codecMode = MutableStateFlow(CodecMode.BASE64)
    val codecMode: StateFlow<CodecMode> = _codecMode.asStateFlow()

    private val _codecInput = MutableStateFlow("QWER-Authorized-Pentest-Scope")
    val codecInput: StateFlow<String> = _codecInput.asStateFlow()

    private val _codecOutput = MutableStateFlow("")
    val codecOutput: StateFlow<String> = _codecOutput.asStateFlow()

    // Cyber Academy & Coding Lab States
    val ctfMissions: List<CtfMission> = repository.getCtfMissions()
    val codingLessons: List<CodingLesson> = repository.getCodingLessons()
    val hackerReels: List<HackerReelEpisode> = repository.getHackerReels()
    val coreConceptGuides: List<CyberConceptGuide> = repository.getCoreConceptGuides()
    val glossaryTerms: List<CyberTerm> = repository.getGlossaryTerms()
    val hygieneChecklist: List<Pair<String, String>> = repository.getHygieneChecklist()

    val solvedCtfIds: StateFlow<Set<String>> = repository.solvedCtfIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val solvedCodingIds: StateFlow<Set<String>> = repository.solvedCodingIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val checkedHygieneIds: StateFlow<Set<String>> = repository.checkedHygieneIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val isServerHardened: StateFlow<Boolean> = repository.isServerHardened.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val academyXp: StateFlow<Int> = combine(
        repository.solvedCtfIds,
        repository.solvedCodingIds,
        repository.isServerHardened
    ) { solvedCtf, solvedCoding, hardened ->
        ctfMissions.filter { it.id in solvedCtf }.sumOf { it.xpReward } +
            codingLessons.filter { it.id in solvedCoding }.sumOf { it.xpReward } +
            if (hardened) 150 else 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _academySubTab = MutableStateFlow(0)
    val academySubTab: StateFlow<Int> = _academySubTab.asStateFlow()

    private val _selectedEducationLevel = MutableStateFlow(EducationLevel.SMA_SMK)
    val selectedEducationLevel: StateFlow<EducationLevel> = _selectedEducationLevel.asStateFlow()

    val educationModule: StateFlow<EducationModule> = _selectedEducationLevel.map { level ->
        repository.getEducationModule(level)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.getEducationModule(EducationLevel.SMA_SMK)
    )

    val serverEduModule: StateFlow<ServerEduModule> = _selectedEducationLevel.map { level ->
        repository.getServerEduModule(level)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.getServerEduModule(EducationLevel.SMA_SMK)
    )

    // Global Threat Map & IT Server States
    val globalCities: List<GlobalCityNode> = repository.getGlobalCities()
    val globalThreatArcs: List<GlobalThreatArc> = repository.getAllThreatArcs()

    private val _threatCategoryFilter = MutableStateFlow(ThreatVectorCategory.ALL)
    val threatCategoryFilter: StateFlow<ThreatVectorCategory> = _threatCategoryFilter.asStateFlow()

    private val _liveCveFeed = MutableStateFlow<List<LiveCveFeedItem>>(emptyList())
    val liveCveFeed: StateFlow<List<LiveCveFeedItem>> = _liveCveFeed.asStateFlow()

    private val _isFeedLoading = MutableStateFlow(false)
    val isFeedLoading: StateFlow<Boolean> = _isFeedLoading.asStateFlow()

    private val _serverHealthTarget = MutableStateFlow("qwer.dev")
    val serverHealthTarget: StateFlow<String> = _serverHealthTarget.asStateFlow()

    private val _serverHealthState = MutableStateFlow<ScanUiState<ServerHealthReport>>(ScanUiState.Idle)
    val serverHealthState: StateFlow<ScanUiState<ServerHealthReport>> = _serverHealthState.asStateFlow()

    private val _virtualServerState = MutableStateFlow(VirtualServerDefenseState())
    val virtualServerState: StateFlow<VirtualServerDefenseState> = _virtualServerState.asStateFlow()

    private val _selectedCodingLesson = MutableStateFlow(
        codingLessons.first { it.level == EducationLevel.SMA_SMK }
    )
    val selectedCodingLesson: StateFlow<CodingLesson> = _selectedCodingLesson.asStateFlow()

    private val _codingEditorInput = MutableStateFlow(_selectedCodingLesson.value.starterCode)
    val codingEditorInput: StateFlow<String> = _codingEditorInput.asStateFlow()

    private val _codingRunResult = MutableStateFlow<SandboxRunResult?>(null)
    val codingRunResult: StateFlow<SandboxRunResult?> = _codingRunResult.asStateFlow()

    private val _phishingUrlInput = MutableStateFlow("http://login-dana-gratis.xyz/verify?kuota=1")
    val phishingUrlInput: StateFlow<String> = _phishingUrlInput.asStateFlow()

    private val _phishingAnalysis = MutableStateFlow<PhishingAnalysisResult?>(
        repository.analyzePhishingUrl("http://login-dana-gratis.xyz/verify?kuota=1")
    )
    val phishingAnalysis: StateFlow<PhishingAnalysisResult?> = _phishingAnalysis.asStateFlow()

    // APEX Cybersecurity, Bug Bounty & AI Red Team Master states
    val apexPresets: List<ApexLabPreset> = repository.getApexPresets()
    val apexChainCatalog: List<String> = repository.getApexChainCatalog()

    private val _apexCommand = MutableStateFlow(ApexCommand.AUDIT)
    val apexCommand: StateFlow<ApexCommand> = _apexCommand.asStateFlow()

    private val _apexScopeInput = MutableStateFlow(apexPresets.first().scope)
    val apexScopeInput: StateFlow<String> = _apexScopeInput.asStateFlow()

    private val _apexStackInput = MutableStateFlow(apexPresets.first().stack)
    val apexStackInput: StateFlow<String> = _apexStackInput.asStateFlow()

    private val _apexDataInput = MutableStateFlow(apexPresets.first().payload)
    val apexDataInput: StateFlow<String> = _apexDataInput.asStateFlow()

    private val _apexSelectedChains = MutableStateFlow<Set<String>>(emptySet())
    val apexSelectedChains: StateFlow<Set<String>> = _apexSelectedChains.asStateFlow()

    private val _apexCvssMetrics = MutableStateFlow(CvssMetricsInput())
    val apexCvssMetrics: StateFlow<CvssMetricsInput> = _apexCvssMetrics.asStateFlow()

    private val _apexReport = MutableStateFlow(
        repository.runApexAnalysis(
            command = ApexCommand.AUDIT,
            scopeInput = apexPresets.first().scope,
            stackInput = apexPresets.first().stack,
            rawData = apexPresets.first().payload,
            selectedChainNodes = emptySet(),
            cvssMetrics = CvssMetricsInput()
        )
    )
    val apexReport: StateFlow<ApexAnalysisReport> = _apexReport.asStateFlow()

    // Qwer AI (Firebase AI Logic + App Check) states
    private val welcomeAiMessage = QwerAiMessage(
        id = "qwer_welcome",
        role = QwerAiRole.MODEL,
        text = "Halo! Saya Qwer AI. Tanyakan seputar keamanan web (OWASP), hardening server Linux, coding aman, analisis temuan Bug Bounty, atau lampirkan screenshot kode/log untuk dibedah."
    )
    private val _aiMessages = MutableStateFlow(listOf(welcomeAiMessage))
    val aiMessages: StateFlow<List<QwerAiMessage>> = _aiMessages.asStateFlow()

    private val _aiInput = MutableStateFlow("")
    val aiInput: StateFlow<String> = _aiInput.asStateFlow()

    private val _aiAttachedBitmap = MutableStateFlow<Bitmap?>(null)
    val aiAttachedBitmap: StateFlow<Bitmap?> = _aiAttachedBitmap.asStateFlow()

    private val _aiChatState = MutableStateFlow<QwerAiUiState>(QwerAiUiState.Idle)
    val aiChatState: StateFlow<QwerAiUiState> = _aiChatState.asStateFlow()

    private val _aiBriefTopicInput = MutableStateFlow("Hardening Nginx, HTTPS TLS 1.3 & Rate Limiting")
    val aiBriefTopicInput: StateFlow<String> = _aiBriefTopicInput.asStateFlow()

    private val _aiBriefState = MutableStateFlow<ScanUiState<QwerAiStructuredBrief>>(ScanUiState.Idle)
    val aiBriefState: StateFlow<ScanUiState<QwerAiStructuredBrief>> = _aiBriefState.asStateFlow()

    private var aiChatJob: Job? = null
    private var aiBriefJob: Job? = null

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private fun appendTelemetry(line: String) {
        val current = _telemetryLogs.value
        _telemetryLogs.value = (current + line).takeLast(14)
    }

    init {
        viewModelScope.launch {
            repository.lastTarget.collect { saved ->
                if (saved.isNotBlank() && _webAuditState.value is ScanUiState.Idle) {
                    _targetInput.value = saved
                    val clean = saved.removePrefix("https://").removePrefix("http://").substringBefore("/")
                    _reconDomainInput.value = clean
                    _serverHealthTarget.value = clean
                }
            }
        }
        _jwtAuditResult.value = repository.auditJwt(_jwtInput.value)
        _codecOutput.value = repository.encodeBase64(_codecInput.value)
        refreshGlobalCveFeed()
    }

    fun updateTargetInput(value: String) {
        _targetInput.value = value
    }

    fun saveCurrentTargetAsCustomPreset() {
        val cleaned = _targetInput.value.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
        if (cleaned.isBlank() || !cleaned.contains(".")) {
            _snackbarEvents.tryEmit("Masukkan domain kustom yang valid terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            repository.addCustomTarget(cleaned)
            appendTelemetry("[SCOPE_ADD] Target berizin '$cleaned' ditambahkan ke profil.")
            _snackbarEvents.tryEmit("Domain kustom '$cleaned' disimpan ke preset.")
        }
    }

    fun removeCustomPreset(target: String) {
        viewModelScope.launch {
            repository.removeCustomTarget(target)
        }
    }

    fun updateApiPathInput(path: String) {
        _apiPathInput.value = path
    }

    fun selectApiMethod(method: String) {
        _apiMethod.value = method
    }

    fun updateReconDomainInput(value: String) {
        _reconDomainInput.value = value
    }

    fun openRoeDialog() {
        _showRoeDialog.value = true
    }

    fun dismissRoeDialog() {
        pendingAuthorizedAction = null
        _showRoeDialog.value = false
    }

    fun confirmRoeAuthorization() {
        viewModelScope.launch {
            repository.confirmRoe(true)
            _showRoeDialog.value = false
            appendTelemetry("[ROE_VERIFIED] Otorisasi tertulis dikonfirmasi oleh operator.")
            val action = pendingAuthorizedAction
            pendingAuthorizedAction = null
            if (action != null) {
                action()
            } else {
                _snackbarEvents.tryEmit("Lingkup berizin aktif. Siap melakukan operasi.")
            }
        }
    }

    fun revokeRoeAuthorization() {
        viewModelScope.launch {
            repository.confirmRoe(false)
            appendTelemetry("[ROE_REVOKED] Lingkup otorisasi dinonaktifkan.")
            _snackbarEvents.tryEmit("Konfirmasi izin dicabut.")
        }
    }

    private fun requireAuthorized(action: () -> Unit) {
        if (isRoeConfirmed.value) {
            action()
        } else {
            pendingAuthorizedAction = action
            _showRoeDialog.value = true
        }
    }

    fun runWebAudit(overrideTarget: String? = null) {
        if (overrideTarget != null) {
            _targetInput.value = overrideTarget
        }
        val target = _targetInput.value.trim()
        if (target.isEmpty()) {
            _snackbarEvents.tryEmit("Masukkan URL atau domain target terlebih dahulu.")
            return
        }
        requireAuthorized {
            viewModelScope.launch {
                _telemetryLogs.value = emptyList()
                _webAuditState.value = ScanUiState.Loading
                val cleanHost = target.removePrefix("https://").removePrefix("http://").substringBefore("/")
                _reconDomainInput.value = cleanHost
                repository.runWebAudit(target, onTelemetry = ::appendTelemetry)
                    .onSuccess { audit -> _webAuditState.value = ScanUiState.Success(audit) }
                    .onFailure { err ->
                        appendTelemetry("[AUDIT_FAIL] ${err.message ?: "Koneksi gagal"}")
                        _webAuditState.value = ScanUiState.Error(
                            err.message ?: "Gagal menghubungi target. Periksa domain dan koneksi internet."
                        )
                    }
            }
        }
    }

    fun runApiProbe() {
        val base = _targetInput.value.trim()
        val path = _apiPathInput.value.trim().ifBlank { "/" }
        val method = _apiMethod.value
        requireAuthorized {
            viewModelScope.launch {
                _apiProbeState.value = ScanUiState.Loading
                appendTelemetry("[API_PROBE] $method $base$path ...")
                repository.probeApiEndpoint(base, path, method, onTelemetry = ::appendTelemetry)
                    .onSuccess {
                        appendTelemetry("[API_RESP] HTTP ${it.statusCode} (${it.latencyMs}ms)")
                        _apiProbeState.value = ScanUiState.Success(it)
                    }
                    .onFailure { err ->
                        appendTelemetry("[API_ERR] ${err.message}")
                        _apiProbeState.value = ScanUiState.Error(
                            err.message ?: "Gagal menguji endpoint API."
                        )
                    }
            }
        }
    }

    fun saveCurrentWebAudit() {
        val current = (_webAuditState.value as? ScanUiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveWebAuditToVault(current)
            appendTelemetry("[VAULT_SYNC] Laporan ${current.host} diarsipkan ke SQLite Room.")
            _snackbarEvents.tryEmit("Ringkasan eksekutif ${current.host} disimpan ke Brankas.")
        }
    }

    fun formatWebAuditReport(result: WebAuditResult): String =
        repository.formatWebAuditMarkdown(result)

    fun runDnsRecon(overrideDomain: String? = null) {
        if (overrideDomain != null) {
            _reconDomainInput.value = overrideDomain
        }
        val domain = _reconDomainInput.value.trim()
        requireAuthorized {
            viewModelScope.launch {
                _dnsReconState.value = ScanUiState.Loading
                repository.runDnsRecon(domain, onTelemetry = ::appendTelemetry)
                    .onSuccess { _dnsReconState.value = ScanUiState.Success(it) }
                    .onFailure {
                        appendTelemetry("[DOH_ERR] ${it.message}")
                        _dnsReconState.value = ScanUiState.Error(
                            it.message ?: "Gagal melakukan resolusi DoH."
                        )
                    }
            }
        }
    }

    fun runCtSubdomainDiscovery() {
        val domain = _reconDomainInput.value.trim()
        requireAuthorized {
            viewModelScope.launch {
                _ctSubdomainState.value = ScanUiState.Loading
                repository.discoverCtSubdomains(domain, onTelemetry = ::appendTelemetry)
                    .onSuccess {
                        appendTelemetry("[CT_DONE] ${it.subdomains.size} subdomain unik ditemukan.")
                        _ctSubdomainState.value = ScanUiState.Success(it)
                    }
                    .onFailure {
                        appendTelemetry("[CT_ERR] ${it.message}")
                        _ctSubdomainState.value = ScanUiState.Error(
                            it.message ?: "Gagal mengambil data Certificate Transparency."
                        )
                    }
            }
        }
    }

    fun runRdapLookup() {
        val domain = _reconDomainInput.value.trim()
        requireAuthorized {
            viewModelScope.launch {
                _rdapState.value = ScanUiState.Loading
                appendTelemetry("[RDAP_QUERY] Mengambil registrasi IANA RDAP untuk $domain...")
                repository.lookupRdapDomain(domain)
                    .onSuccess {
                        appendTelemetry("[RDAP_DONE] Registrar: ${it.registrar} | DNSSEC=${it.dnssecSigned}")
                        _rdapState.value = ScanUiState.Success(it)
                    }
                    .onFailure {
                        appendTelemetry("[RDAP_ERR] ${it.message}")
                        _rdapState.value = ScanUiState.Error(
                            it.message ?: "Gagal mengambil data RDAP domain."
                        )
                    }
            }
        }
    }

    fun runPortProbe() {
        val domain = _reconDomainInput.value.trim()
        requireAuthorized {
            viewModelScope.launch {
                _portScanState.value = ScanUiState.Loading
                appendTelemetry("[TCP_PROBE] Memindai 11 port layanan terstandarisasi pada $domain...")
                repository.runPortProbe(domain)
                    .onSuccess { ports ->
                        val open = ports.count { it.isOpen }
                        appendTelemetry("[TCP_DONE] $open/${ports.size} port merespons koneksi TCP.")
                        _portScanState.value = ScanUiState.Success(ports)
                    }
                    .onFailure {
                        appendTelemetry("[TCP_ERR] ${it.message}")
                        _portScanState.value = ScanUiState.Error(
                            it.message ?: "Gagal melakukan probe port TCP."
                        )
                    }
            }
        }
    }

    fun saveCurrentReconToVault() {
        val dns = (_dnsReconState.value as? ScanUiState.Success)?.data ?: return
        val ports = (_portScanState.value as? ScanUiState.Success)?.data ?: emptyList()
        val ct = (_ctSubdomainState.value as? ScanUiState.Success)?.data
        val rdap = (_rdapState.value as? ScanUiState.Success)?.data
        viewModelScope.launch {
            repository.saveDnsReconToVault(dns, ports, ct, rdap)
            _snackbarEvents.tryEmit("Hasil Recon ${dns.domain} disimpan ke Brankas.")
        }
    }

    // Crypto Lab Actions
    fun selectCryptoSubTab(tab: CryptoSubTab) {
        _cryptoSubTab.value = tab
    }

    fun updateJwtInput(value: String) {
        _jwtInput.value = value
        _jwtAuditResult.value = if (value.isBlank()) null else repository.auditJwt(value)
    }

    fun updateHashInputs(payload: String, secret: String) {
        _hashInput.value = payload
        _hmacSecret.value = secret
        _hashOutput.value = repository.computeHashes(payload, secret)
    }

    fun updatePasswordInput(value: String) {
        _passwordInput.value = value
        _passwordAudit.value = repository.auditPassword(value)
    }

    fun generateRandomSecurePassword() {
        val generated = repository.generateSecureToken(24)
        updatePasswordInput(generated)
    }

    fun selectCodecMode(mode: CodecMode) {
        _codecMode.value = mode
        encodeCodecInput()
    }

    fun updateCodecInput(value: String) {
        _codecInput.value = value
    }

    fun encodeCodecInput() {
        val input = _codecInput.value
        _codecOutput.value = when (_codecMode.value) {
            CodecMode.BASE64 -> repository.encodeBase64(input)
            CodecMode.URL -> repository.encodeUrl(input)
            CodecMode.HEX -> repository.encodeHex(input)
            CodecMode.ROT13 -> repository.rot13(input)
        }
    }

    fun decodeCodecInput() {
        val input = _codecInput.value
        _codecOutput.value = when (_codecMode.value) {
            CodecMode.BASE64 -> repository.decodeBase64(input)
            CodecMode.URL -> repository.decodeUrl(input)
            CodecMode.HEX -> repository.decodeHex(input)
            CodecMode.ROT13 -> repository.rot13(input)
        }
    }

    fun updatePhishingUrlInput(value: String) {
        _phishingUrlInput.value = value
    }

    fun runPhishingAnalysis(overrideUrl: String? = null) {
        if (overrideUrl != null) {
            _phishingUrlInput.value = overrideUrl
        }
        val url = _phishingUrlInput.value.trim()
        if (url.isEmpty()) {
            _snackbarEvents.tryEmit("Masukkan URL atau tautan yang ingin diinspeksi.")
            return
        }
        val res = repository.analyzePhishingUrl(url)
        _phishingAnalysis.value = res
        appendTelemetry("[PHISH_GUARD] Analisis tautan ${res.host}: Risk=${res.riskScore}/100")
    }

    fun submitCtfAnswer(mission: CtfMission, rawAttempt: String) {
        val attempt = rawAttempt.trim()
        if (attempt.equals(mission.expectedAnswer, ignoreCase = true)) {
            viewModelScope.launch {
                repository.markCtfSolved(mission.id)
                appendTelemetry("[CTF_CAPTURED] ${mission.title} selesai (+${mission.xpReward} XP)!")
                _snackbarEvents.tryEmit("Flag Valid! +${mission.xpReward} XP ditambahkan.")
            }
        } else {
            _snackbarEvents.tryEmit("Jawaban belum tepat — cek Petunjuk atau pakai Lab Kripto.")
        }
    }

    fun toggleHygieneItem(itemId: String) {
        viewModelScope.launch {
            repository.toggleHygieneItem(itemId)
        }
    }

    fun selectEducationLevel(level: EducationLevel) {
        _selectedEducationLevel.value = level
        val matching = codingLessons.firstOrNull { it.level == level }
        if (matching != null) {
            selectCodingLesson(matching)
        }
        appendTelemetry("[ACADEMY_LVL] Mode pembelajaran disetel ke ${level.label}.")
    }

    fun selectAcademySubTab(tab: Int) {
        _academySubTab.value = tab.coerceIn(0, 5)
    }

    // Qwer AI Actions
    fun updateAiInput(value: String) {
        _aiInput.value = value
    }

    fun attachAiBitmap(bitmap: Bitmap?) {
        _aiAttachedBitmap.value = bitmap
    }

    fun updateAiBriefTopicInput(value: String) {
        _aiBriefTopicInput.value = value
    }

    fun clearAiChat() {
        aiChatJob?.cancel()
        _aiMessages.value = listOf(welcomeAiMessage)
        _aiAttachedBitmap.value = null
        _aiChatState.value = QwerAiUiState.Idle
    }

    fun sendAiPrompt(overridePrompt: String? = null) {
        val rawPrompt = (overridePrompt ?: _aiInput.value).trim()
        val attached = _aiAttachedBitmap.value
        if (rawPrompt.isEmpty() && attached == null) {
            _snackbarEvents.tryEmit("Tulis pertanyaan atau lampirkan gambar terlebih dahulu.")
            return
        }
        if (_aiChatState.value is QwerAiUiState.Loading || _aiChatState.value is QwerAiUiState.Streaming) {
            return
        }
        val effectivePrompt = if (rawPrompt.isNotEmpty()) {
            rawPrompt
        } else {
            "Analisis gambar ini dari sudut pandang keamanan siber, potensi risiko, dan perbaikannya."
        }
        val priorHistory = _aiMessages.value.filter { it.id != welcomeAiMessage.id }
        val userMsg = QwerAiMessage(
            id = "u_${System.currentTimeMillis()}",
            role = QwerAiRole.USER,
            text = effectivePrompt,
            hasImage = attached != null
        )
        _aiMessages.value = _aiMessages.value + userMsg
        if (overridePrompt == null) {
            _aiInput.value = ""
        }
        _aiAttachedBitmap.value = null
        _aiChatState.value = QwerAiUiState.Loading
        appendTelemetry("[QWER_AI] Memproses prompt (${_selectedEducationLevel.value.label})...")

        aiChatJob = viewModelScope.launch {
            try {
                val fullResponse = aiService.streamChatTurn(
                    priorHistory = priorHistory,
                    userPrompt = effectivePrompt,
                    attachedImage = attached,
                    levelContext = _selectedEducationLevel.value,
                    onPartial = { partial ->
                        _aiChatState.value = QwerAiUiState.Streaming(partial)
                    }
                )
                if (fullResponse.isNotBlank()) {
                    _aiMessages.value = _aiMessages.value + QwerAiMessage(
                        id = "m_${System.currentTimeMillis()}",
                        role = QwerAiRole.MODEL,
                        text = fullResponse
                    )
                    _aiChatState.value = QwerAiUiState.Success(fullResponse)
                    appendTelemetry("[QWER_AI_OK] Respons selesai (${fullResponse.length} karakter).")
                } else {
                    _aiChatState.value = QwerAiUiState.Error("Qwer AI tidak mengembalikan teks. Silakan coba lagi.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("QwerViewModel", "Qwer AI chat request timed out", e)
                val msg = "Koneksi Qwer AI melebihi batas waktu. Periksa jaringan lalu coba lagi."
                _aiChatState.value = QwerAiUiState.Error(msg)
                appendTelemetry("[QWER_AI_TIMEOUT] $msg")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("QwerViewModel", "Qwer AI chat failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() } ?: "Gagal menghubungi Qwer AI."
                _aiChatState.value = QwerAiUiState.Error(msg)
                appendTelemetry("[QWER_AI_ERR] $msg")
            }
        }
    }

    fun generateAiDefenseBrief(overrideTopic: String? = null) {
        if (overrideTopic != null) {
            _aiBriefTopicInput.value = overrideTopic
        }
        val topic = _aiBriefTopicInput.value.trim()
        if (topic.isEmpty()) {
            _snackbarEvents.tryEmit("Masukkan topik keamanan terlebih dahulu.")
            return
        }
        if (_aiBriefState.value is ScanUiState.Loading) return
        _aiBriefState.value = ScanUiState.Loading
        appendTelemetry("[QWER_AI_BRIEF] Menyusun briefing terstruktur: $topic")

        aiBriefJob = viewModelScope.launch {
            try {
                val brief = aiService.generateStructuredBrief(topic, _selectedEducationLevel.value)
                _aiBriefState.value = ScanUiState.Success(brief)
                appendTelemetry("[QWER_AI_BRIEF_OK] Briefing '${brief.title}' (${brief.riskLevel}) selesai.")
            } catch (e: TimeoutCancellationException) {
                Log.e("QwerViewModel", "Qwer AI structured brief timed out", e)
                _aiBriefState.value = ScanUiState.Error("Permintaan ringkasan AI melebihi batas waktu.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("QwerViewModel", "Qwer AI structured brief failed", e)
                _aiBriefState.value = ScanUiState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() } ?: "Gagal menyusun ringkasan terstruktur AI."
                )
            }
        }
    }

    // APEX Master Actions
    fun selectApexCommand(cmd: ApexCommand) {
        _apexCommand.value = cmd
        executeApexAnalysis()
    }

    fun updateApexInputs(scope: String, stack: String, data: String) {
        _apexScopeInput.value = scope
        _apexStackInput.value = stack
        _apexDataInput.value = data
    }

    fun loadApexPreset(preset: ApexLabPreset) {
        _apexCommand.value = preset.command
        _apexScopeInput.value = preset.scope
        _apexStackInput.value = preset.stack
        _apexDataInput.value = preset.payload
        executeApexAnalysis()
    }

    fun toggleApexChainSignal(signal: String) {
        val current = _apexSelectedChains.value
        _apexSelectedChains.value = if (signal in current) current - signal else current + signal
        executeApexAnalysis()
    }

    fun updateApexCvssMetrics(metrics: CvssMetricsInput) {
        _apexCvssMetrics.value = metrics
        executeApexAnalysis()
    }

    fun executeApexAnalysis() {
        val result = repository.runApexAnalysis(
            command = _apexCommand.value,
            scopeInput = _apexScopeInput.value,
            stackInput = _apexStackInput.value,
            rawData = _apexDataInput.value,
            selectedChainNodes = _apexSelectedChains.value,
            cvssMetrics = _apexCvssMetrics.value
        )
        _apexReport.value = result
        appendTelemetry("[APEX_${_apexCommand.value.name}] ${result.findings.size} temuan | ${result.chains.size} chain | CVSS ${result.cvssSummary.score}")
    }

    fun saveCurrentApexToVault() {
        val rep = _apexReport.value
        viewModelScope.launch {
            repository.saveApexReportToVault(rep)
            _snackbarEvents.tryEmit("Laporan Triage APEX (${rep.cvssSummary.severityLabel} ${rep.cvssSummary.score}) disimpan ke Brankas.")
        }
    }

    fun selectThreatCategory(cat: ThreatVectorCategory) {
        _threatCategoryFilter.value = cat
    }

    fun refreshGlobalCveFeed() {
        viewModelScope.launch {
            _isFeedLoading.value = true
            _liveCveFeed.value = repository.fetchLiveGlobalThreatFeed()
            _isFeedLoading.value = false
        }
    }

    fun updateServerHealthTarget(host: String) {
        _serverHealthTarget.value = host
    }

    fun runServerHealthCheck(overrideHost: String? = null) {
        if (overrideHost != null) {
            _serverHealthTarget.value = overrideHost
        }
        val host = _serverHealthTarget.value.trim()
        if (host.isEmpty()) {
            _snackbarEvents.tryEmit("Masukkan domain server terlebih dahulu.")
            return
        }
        requireAuthorized {
            viewModelScope.launch {
                _serverHealthState.value = ScanUiState.Loading
                repository.probeRealServerHealth(host, onTelemetry = ::appendTelemetry)
                    .onSuccess { _serverHealthState.value = ScanUiState.Success(it) }
                    .onFailure { err ->
                        _serverHealthState.value = ScanUiState.Error(
                            err.message ?: "Gagal memeriksa kesehatan server."
                        )
                    }
            }
        }
    }

    fun runServerTerminalCommand(command: String) {
        val prev = _virtualServerState.value
        val next = repository.executeTerminalCommand(command, prev)
        _virtualServerState.value = next
        if (!prev.hardeningCompleted && next.hardeningCompleted) {
            viewModelScope.launch {
                repository.markServerHardened()
                appendTelemetry("[SRV_HARDENED] 4 lapis pertahanan Linux server aktif (+150 XP)!")
                _snackbarEvents.tryEmit("Mantap! 4 lapis keamanan Server Linux aktif (+150 XP)!")
            }
        }
    }

    fun selectCodingLesson(lesson: CodingLesson) {
        _selectedCodingLesson.value = lesson
        _codingEditorInput.value = lesson.starterCode
        _codingRunResult.value = null
    }

    fun jumpToPracticeFromReel(lessonId: String?) {
        val target = lessonId?.let { id -> codingLessons.firstOrNull { it.id == id } }
        if (target != null) {
            selectCodingLesson(target)
        }
        selectAcademySubTab(1)
    }

    fun updateCodingEditorInput(code: String) {
        _codingEditorInput.value = code
    }

    fun loadViralDemoToEditor() {
        _codingEditorInput.value = _selectedCodingLesson.value.viralDemoCode
        runCodingSandbox()
    }

    fun runCodingSandbox() {
        val lesson = _selectedCodingLesson.value
        val result = repository.evaluateCodingSubmission(lesson, _codingEditorInput.value)
        _codingRunResult.value = result
        if (result.passed) {
            viewModelScope.launch {
                val alreadySolved = lesson.id in solvedCodingIds.value
                repository.markCodingSolved(lesson.id)
                appendTelemetry("[CODE_PASS] ${lesson.title} terverifikasi (+${lesson.xpReward} XP)!")
                if (!alreadySolved) {
                    _snackbarEvents.tryEmit("Mantap! Kode aman lolos uji (+${lesson.xpReward} XP)")
                } else {
                    _snackbarEvents.tryEmit("Kode valid dan aman dijalankan!")
                }
            }
        }
    }

    fun rankForXp(xp: Int): String = repository.rankForXp(xp)

    fun deleteVaultReport(id: Long) {
        viewModelScope.launch {
            repository.deleteReport(id)
            _snackbarEvents.tryEmit("Laporan dihapus dari Brankas.")
        }
    }

    fun clearVault() {
        viewModelScope.launch {
            repository.clearVault()
            _snackbarEvents.tryEmit("Brankas audit dibersihkan.")
        }
    }

    fun notifyCopied(label: String) {
        _snackbarEvents.tryEmit("$label disalin ke clipboard.")
    }
}
