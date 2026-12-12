package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ApexAnalysisReport
import com.example.domain.model.ApexCommand
import com.example.domain.model.ApexLabPreset
import com.example.domain.model.CodingLesson
import com.example.domain.model.CtfMission
import com.example.domain.model.CvssMetricsInput
import com.example.domain.model.CyberConceptGuide
import com.example.domain.model.CyberTerm
import com.example.domain.model.EducationLevel
import com.example.domain.model.EducationModule
import com.example.domain.model.GlobalCityNode
import com.example.domain.model.GlobalThreatArc
import com.example.domain.model.HackerReelEpisode
import com.example.domain.model.LiveCveFeedItem
import com.example.domain.model.PhishingAnalysisResult
import com.example.domain.model.QwerAiMessage
import com.example.domain.model.QwerAiStructuredBrief
import com.example.domain.model.QwerAiUiState
import com.example.domain.model.SandboxRunResult
import com.example.domain.model.ScanUiState
import com.example.domain.model.ServerEduModule
import com.example.domain.model.ServerHealthReport
import com.example.domain.model.ThreatVectorCategory
import com.example.domain.model.VirtualServerDefenseState
import com.example.ui.components.ApexRedTeamWorkbenchSection
import com.example.ui.components.CtfMissionCard
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberConceptGuideCard
import com.example.ui.components.CyberIcons
import com.example.ui.components.EducationLevelCard
import com.example.ui.components.GlobalThreatCommandMapCard
import com.example.ui.components.HackerReelsFeedSection
import com.example.ui.components.InteractiveCodingSandboxCard
import com.example.ui.components.LinuxFirewallTerminalCard
import com.example.ui.components.PulsingTelemetryDot
import com.example.ui.components.QwerAiWorkbenchSection
import com.example.ui.components.RealServerHealthMonitorCard
import com.example.ui.components.ServerEduGuideCard
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StaggeredCyberReveal
import com.example.ui.components.ViralAutoTypingTerminalCard
import com.example.ui.theme.CyberTheme

@Composable
fun CyberAcademyScreen(
    activeSubTab: Int,
    selectedLevel: EducationLevel,
    educationModule: EducationModule,
    phishingUrlInput: String,
    phishingAnalysis: PhishingAnalysisResult?,
    ctfMissions: List<CtfMission>,
    solvedCtfIds: Set<String>,
    codingLessons: List<CodingLesson>,
    selectedCodingLesson: CodingLesson,
    solvedCodingIds: Set<String>,
    codingEditorInput: String,
    codingRunResult: SandboxRunResult?,
    academyXp: Int,
    rankTitle: String,
    glossaryTerms: List<CyberTerm>,
    coreConceptGuides: List<CyberConceptGuide>,
    hygieneChecklist: List<Pair<String, String>>,
    checkedHygieneIds: Set<String>,
    hackerReels: List<HackerReelEpisode>,
    globalCities: List<GlobalCityNode>,
    globalThreatArcs: List<GlobalThreatArc>,
    threatCategoryFilter: ThreatVectorCategory,
    liveCveFeed: List<LiveCveFeedItem>,
    isFeedLoading: Boolean,
    serverEduModule: ServerEduModule,
    serverHealthTarget: String,
    serverHealthState: ScanUiState<ServerHealthReport>,
    virtualServerState: VirtualServerDefenseState,
    apexCommand: ApexCommand,
    apexScopeInput: String,
    apexStackInput: String,
    apexDataInput: String,
    apexPresets: List<ApexLabPreset>,
    apexChainCatalog: List<String>,
    apexSelectedChains: Set<String>,
    apexCvssMetrics: CvssMetricsInput,
    apexReport: ApexAnalysisReport,
    activeTargetHost: String,
    aiMessages: List<QwerAiMessage>,
    aiInput: String,
    aiAttachedBitmap: Bitmap?,
    aiChatState: QwerAiUiState,
    aiBriefTopicInput: String,
    aiBriefState: ScanUiState<QwerAiStructuredBrief>,
    onSelectSubTab: (Int) -> Unit,
    onSelectLevel: (EducationLevel) -> Unit,
    onPhishingUrlChanged: (String) -> Unit,
    onRunPhishingCheck: (String?) -> Unit,
    onSubmitCtf: (CtfMission, String) -> Unit,
    onSelectCodingLesson: (CodingLesson) -> Unit,
    onCodingInputChanged: (String) -> Unit,
    onRunCodingSandbox: () -> Unit,
    onLoadViralDemo: () -> Unit,
    onToggleHygiene: (String) -> Unit,
    onPracticeFromReel: (String?) -> Unit,
    onSelectThreatCategory: (ThreatVectorCategory) -> Unit,
    onRefreshCveFeed: () -> Unit,
    onServerHealthHostChanged: (String) -> Unit,
    onRunServerHealthCheck: (String?) -> Unit,
    onRunServerCommand: (String) -> Unit,
    onSelectApexCommand: (ApexCommand) -> Unit,
    onApexInputsChanged: (String, String, String) -> Unit,
    onLoadApexPreset: (ApexLabPreset) -> Unit,
    onToggleApexChainSignal: (String) -> Unit,
    onUpdateApexCvssMetrics: (CvssMetricsInput) -> Unit,
    onExecuteApexAnalysis: () -> Unit,
    onSaveApexToVault: () -> Unit,
    onShareMarkdown: (String) -> Unit,
    onAiInputChanged: (String) -> Unit,
    onAiAttachBitmap: (Bitmap?) -> Unit,
    onSendAiPrompt: (String?) -> Unit,
    onClearAiChat: () -> Unit,
    onAiBriefTopicChanged: (String) -> Unit,
    onGenerateAiBrief: (String?) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    val maxXp = remember(ctfMissions, codingLessons) {
        (ctfMissions.sumOf { it.xpReward } + codingLessons.sumOf { it.xpReward } + 150).coerceAtLeast(1)
    }
    val sampleUrls = listOf(
        "http://login-dana-gratis.xyz/verify?kuota=1",
        "https://accounts.g00gle-security.tk/claim",
        "https://qwer.dev"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            StaggeredCyberReveal(index = 0) {
                CyberCard(highlightColor = colors.emerald.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(CyberIcons.EmojiEvents, contentDescription = null, tint = colors.emerald)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "QWER Cyber Academy & Coding Lab",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Rank: $rankTitle • ${solvedCtfIds.size}/${ctfMissions.size} CTF • ${solvedCodingIds.size}/${codingLessons.size} Coding",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.cyan
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingTelemetryDot(color = colors.emerald)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$academyXp XP",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.emerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (academyXp.toFloat() / maxXp.toFloat()).coerceIn(0f, 1f) },
                        color = colors.emerald,
                        trackColor = colors.elevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = activeSubTab == 0,
                            onClick = { onSelectSubTab(0) },
                            leadingIcon = { Icon(CyberIcons.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Akademi", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.cyanDim,
                                selectedLabelColor = colors.cyan,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("academy_subtab_general")
                        )
                        FilterChip(
                            selected = activeSubTab == 5,
                            onClick = { onSelectSubTab(5) },
                            leadingIcon = { Icon(CyberIcons.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Qwer AI", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.cyanDim,
                                selectedLabelColor = colors.cyan,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("academy_subtab_ai")
                        )
                        FilterChip(
                            selected = activeSubTab == 1,
                            onClick = { onSelectSubTab(1) },
                            leadingIcon = { Icon(CyberIcons.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Lab Coding", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.emeraldDim,
                                selectedLabelColor = colors.emerald,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("academy_subtab_coding")
                        )
                        FilterChip(
                            selected = activeSubTab == 3,
                            onClick = { onSelectSubTab(3) },
                            leadingIcon = { Icon(CyberIcons.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Reels Hacking", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.emeraldDim,
                                selectedLabelColor = colors.emerald,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("academy_subtab_reels")
                        )
                        FilterChip(
                            selected = activeSubTab == 2,
                            onClick = { onSelectSubTab(2) },
                            leadingIcon = { Icon(CyberIcons.Storage, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("IT Server & Peta", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.cyanDim,
                                selectedLabelColor = colors.cyan,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("academy_subtab_server")
                        )
                        FilterChip(
                            selected = activeSubTab == 4,
                            onClick = { onSelectSubTab(4) },
                            leadingIcon = { Icon(CyberIcons.Radar, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("APEX Master", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.crit.copy(alpha = 0.18f),
                                selectedLabelColor = colors.crit,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("academy_subtab_apex")
                        )
                    }
                }
            }
        }

        if (activeSubTab == 5) {
            item {
                StaggeredCyberReveal(index = 1) {
                    QwerAiWorkbenchSection(
                        selectedLevel = selectedLevel,
                        activeTargetHost = activeTargetHost,
                        messages = aiMessages,
                        inputText = aiInput,
                        attachedBitmap = aiAttachedBitmap,
                        chatState = aiChatState,
                        briefTopicInput = aiBriefTopicInput,
                        briefState = aiBriefState,
                        onInputChanged = onAiInputChanged,
                        onAttachBitmap = onAiAttachBitmap,
                        onSendPrompt = onSendAiPrompt,
                        onClearChat = onClearAiChat,
                        onBriefTopicChanged = onAiBriefTopicChanged,
                        onGenerateBrief = onGenerateAiBrief,
                        onCopied = onCopied
                    )
                }
            }
        } else if (activeSubTab == 4) {
            item {
                StaggeredCyberReveal(index = 1) {
                    ApexRedTeamWorkbenchSection(
                        activeCommand = apexCommand,
                        scopeInput = apexScopeInput,
                        stackInput = apexStackInput,
                        dataInput = apexDataInput,
                        presets = apexPresets,
                        chainCatalog = apexChainCatalog,
                        selectedChainSignals = apexSelectedChains,
                        cvssMetrics = apexCvssMetrics,
                        report = apexReport,
                        onSelectCommand = onSelectApexCommand,
                        onInputsChanged = onApexInputsChanged,
                        onLoadPreset = onLoadApexPreset,
                        onToggleChainSignal = onToggleApexChainSignal,
                        onUpdateCvssMetrics = onUpdateApexCvssMetrics,
                        onExecuteAnalysis = onExecuteApexAnalysis,
                        onSaveToVault = onSaveApexToVault,
                        onShareMarkdown = onShareMarkdown,
                        onCopied = onCopied
                    )
                }
            }
        } else if (activeSubTab == 3) {
            item {
                StaggeredCyberReveal(index = 1) {
                    HackerReelsFeedSection(
                        reels = hackerReels,
                        onPracticeLesson = onPracticeFromReel
                    )
                }
            }
        } else if (activeSubTab == 2) {
            item {
                StaggeredCyberReveal(index = 1) {
                    GlobalThreatCommandMapCard(
                        cities = globalCities,
                        arcs = globalThreatArcs,
                        selectedCategory = threatCategoryFilter,
                        liveCveFeed = liveCveFeed,
                        isFeedLoading = isFeedLoading,
                        onSelectCategory = onSelectThreatCategory,
                        onRefreshFeed = onRefreshCveFeed
                    )
                }
            }
            item {
                StaggeredCyberReveal(index = 2) {
                    ServerEduGuideCard(
                        selectedLevel = selectedLevel,
                        module = serverEduModule,
                        onSelectLevel = onSelectLevel,
                        onRunSampleCommand = onRunServerCommand
                    )
                }
            }
            item {
                StaggeredCyberReveal(index = 3) {
                    RealServerHealthMonitorCard(
                        targetHost = serverHealthTarget,
                        healthState = serverHealthState,
                        onHostChanged = onServerHealthHostChanged,
                        onCheckHealth = onRunServerHealthCheck
                    )
                }
            }
            item {
                StaggeredCyberReveal(index = 4) {
                    LinuxFirewallTerminalCard(
                        serverState = virtualServerState,
                        onExecuteCommand = onRunServerCommand
                    )
                }
            }
        } else if (activeSubTab == 1) {
            item {
                ViralAutoTypingTerminalCard(lesson = selectedCodingLesson)
            }
            item {
                InteractiveCodingSandboxCard(
                    lessons = codingLessons,
                    selectedLesson = selectedCodingLesson,
                    solvedCodingIds = solvedCodingIds,
                    editorInput = codingEditorInput,
                    runResult = codingRunResult,
                    onSelectLesson = onSelectCodingLesson,
                    onCodeChanged = onCodingInputChanged,
                    onRunCode = onRunCodingSandbox,
                    onLoadViralDemo = onLoadViralDemo
                )
            }
        } else {
            item {
                StaggeredCyberReveal(index = 1) {
                    EducationLevelCard(
                        selectedLevel = selectedLevel,
                        module = educationModule,
                        onSelectLevel = onSelectLevel,
                        onTrySamplePhishing = { sample -> onRunPhishingCheck(sample) }
                    )
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(CyberIcons.MenuBook, contentDescription = null, tint = colors.emerald, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Materi Inti Keamanan Siber (Mudah Dipahami)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Analogi nyata, bahaya, dan langkah perlindungan praktis",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            itemsIndexed(coreConceptGuides, key = { _, g -> g.id }) { idx, guide ->
                StaggeredCyberReveal(index = idx + 2) {
                    CyberConceptGuideCard(guide = guide)
                }
            }

            item {
                StaggeredCyberReveal(index = 3) {
                    CyberCard(highlightColor = colors.cyan.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(CyberIcons.LinkOff, contentDescription = null, tint = colors.cyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Detektor Tautan Phishing & Link Palsu",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tempel tautan mencurigakan dari WhatsApp/DM (hadiah kuota, game, login palsu, APK) untuk mendeteksi typosquatting, trik '@', dan TLD berisiko.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = phishingUrlInput,
                            onValueChange = onPhishingUrlChanged,
                            label = { Text("Tempel Tautan / URL Mencurigakan") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.cyan,
                                unfocusedBorderColor = colors.border,
                                focusedLabelColor = colors.cyan,
                                unfocusedLabelColor = colors.textSecondary,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phishing_url_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sampleUrls.forEachIndexed { idx, sample ->
                                val label = when (idx) {
                                    0 -> "Contoh Scam Kuota"
                                    1 -> "Contoh Typo Google"
                                    else -> "qwer.dev (Resmi)"
                                }
                                FilterChip(
                                    selected = phishingUrlInput == sample,
                                    onClick = { onRunPhishingCheck(sample) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.cyanDim,
                                        selectedLabelColor = colors.cyan,
                                        containerColor = colors.elevated,
                                        labelColor = colors.textSecondary
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onRunPhishingCheck(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.cyan,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("analyze_phishing_button")
                        ) {
                            Text("Periksa Keamanan Tautan", fontWeight = FontWeight.Bold)
                        }

                        phishingAnalysis?.let { res ->
                            Spacer(modifier = Modifier.height(12.dp))
                            val riskColor = when {
                                res.riskScore >= 55 -> colors.crit
                                res.riskScore >= 22 -> colors.med
                                else -> colors.emerald
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.codeBg)
                                    .border(1.dp, riskColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = res.verdict,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = riskColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Risiko ${res.riskScore}/100",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = riskColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = res.advice,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    res.indicators.forEach { ind ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(ind.title, style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                                                Text(ind.detail, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            SeverityBadge(ind.severity)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(CyberIcons.Flag, contentDescription = null, tint = colors.emerald, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Misi Tantangan CTF (Capture The Flag)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                }
            }

            itemsIndexed(ctfMissions, key = { _, m -> m.id }) { idx, mission ->
                StaggeredCyberReveal(index = idx + 3) {
                    CtfMissionCard(
                        mission = mission,
                        solved = mission.id in solvedCtfIds,
                        onSubmit = { ans -> onSubmitCtf(mission, ans) },
                        onCopied = onCopied
                    )
                }
            }

            item {
                StaggeredCyberReveal(index = 4) {
                    CyberCard(highlightColor = colors.emerald.copy(alpha = 0.45f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(CyberIcons.VerifiedUser, contentDescription = null, tint = colors.emerald)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Checklist Keamanan Akun & HP (${checkedHygieneIds.size}/${hygieneChecklist.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        hygieneChecklist.forEach { (id, label) ->
                            val checked = id in checkedHygieneIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleHygiene(id) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleHygiene(id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = colors.emerald,
                                        uncheckedColor = colors.textSecondary
                                    )
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (checked) colors.emerald else colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(CyberIcons.MenuBook, contentDescription = null, tint = colors.cyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kamus Hacker Etis (Bahasa Simpel)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                }
            }

            itemsIndexed(glossaryTerms, key = { _, t -> t.term }) { _, item ->
                CyberCard {
                    Text(item.term, style = MaterialTheme.typography.titleSmall, color = colors.cyan, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(item.simpleMeaning, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Contoh nyata: ${item.realWorldExample}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
            }
        }
    }
}
