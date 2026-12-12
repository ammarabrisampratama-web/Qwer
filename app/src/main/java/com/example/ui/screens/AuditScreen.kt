package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ApiProbeResult
import com.example.domain.model.CyberConceptGuide
import com.example.domain.model.EducationLevel
import com.example.domain.model.EducationModule
import com.example.domain.model.HeaderCheckResult
import com.example.domain.model.ScanUiState
import com.example.domain.model.Severity
import com.example.domain.model.WebAuditResult
import com.example.ui.components.AcademyQuickLaunchBanner
import com.example.ui.components.CopyableMonoBlock
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberConceptGuideCard
import com.example.ui.components.CyberIcons
import com.example.ui.components.LiveTelemetryTerminal
import com.example.ui.components.PulsingTelemetryDot
import com.example.ui.components.RoeStatusPill
import com.example.ui.components.SecurityScoreMatrixView
import com.example.ui.components.SecurityScoreRing
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StaggeredCyberReveal
import com.example.ui.components.TacticalRadarSweep
import com.example.ui.components.ThemeModeShowcaseCard
import com.example.ui.theme.CyberTheme

@Composable
fun AuditScreen(
    targetInput: String,
    customTargets: List<String>,
    isRoeConfirmed: Boolean,
    auditState: ScanUiState<WebAuditResult>,
    telemetryLogs: List<String>,
    apiPath: String,
    apiMethod: String,
    apiProbeState: ScanUiState<ApiProbeResult>,
    onTargetChanged: (String) -> Unit,
    onSaveCustomPreset: () -> Unit,
    onRemoveCustomPreset: (String) -> Unit,
    onRunAudit: (String?) -> Unit,
    onToggleRoe: () -> Unit,
    onSaveToVault: () -> Unit,
    onShareReport: (WebAuditResult) -> Unit,
    onApiPathChanged: (String) -> Unit,
    onApiMethodSelected: (String) -> Unit,
    onRunApiProbe: () -> Unit,
    academyXp: Int,
    rankTitle: String,
    isDarkTheme: Boolean = true,
    onSelectTheme: (Boolean) -> Unit = {},
    selectedLevel: EducationLevel = EducationLevel.SMA_SMK,
    educationModule: EducationModule? = null,
    coreConceptGuides: List<CyberConceptGuide> = emptyList(),
    onSelectLevel: (EducationLevel) -> Unit = {},
    onOpenAcademy: () -> Unit,
    onOpenItServer: () -> Unit = onOpenAcademy,
    onOpenApex: () -> Unit = onOpenAcademy,
    onOpenQwerAi: () -> Unit = onOpenAcademy,
    onOpenForum: () -> Unit = onOpenAcademy,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    val defaultPresets = listOf("qwer.dev", "cloudflare.com", "example.com")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroCommandBanner(
                isRoeConfirmed = isRoeConfirmed,
                onToggleRoe = onToggleRoe,
                onOpenQwerAi = onOpenQwerAi
            )
        }

        item {
            ThemeModeShowcaseCard(
                isDarkTheme = isDarkTheme,
                onSelectTheme = onSelectTheme
            )
        }

        item {
            AcademyQuickLaunchBanner(
                academyXp = academyXp,
                rankTitle = rankTitle,
                onOpenAcademy = onOpenAcademy,
                onOpenServer = onOpenItServer,
                onOpenApex = onOpenApex,
                onOpenAi = onOpenQwerAi,
                onOpenForum = onOpenForum
            )
        }

        if (educationModule != null || coreConceptGuides.isNotEmpty()) {
            item {
                HomeCyberLearningSection(
                    selectedLevel = selectedLevel,
                    educationModule = educationModule,
                    coreConceptGuides = coreConceptGuides.take(3),
                    onSelectLevel = onSelectLevel,
                    onOpenAcademy = onOpenAcademy
                )
            }
        }

        item {
            CyberCard(highlightColor = colors.cyan.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PTES Target Assessment Scope",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PulsingTelemetryDot(color = colors.emerald)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SOC ONLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.emerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Inspeksi TLS X.509, WAF & Tech Stack, CORS Preflight, header OWASP ASVS, serta API Endpoint Prober.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = onTargetChanged,
                        label = { Text(stringResource(R.string.target_url_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = CyberIcons.Language,
                                contentDescription = "Domain Web",
                                tint = colors.emerald
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go
                        ),
                        keyboardActions = KeyboardActions(onGo = { onRunAudit(null) }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.emerald,
                            unfocusedBorderColor = colors.border,
                            focusedLabelColor = colors.emerald,
                            unfocusedLabelColor = colors.textSecondary,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            cursorColor = colors.emerald
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("audit_target_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onSaveCustomPreset,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.elevated)
                            .testTag("save_custom_target_button")
                    ) {
                        Icon(
                            imageVector = CyberIcons.AddCircleOutline,
                            contentDescription = "Simpan Domain Kustom",
                            tint = colors.emerald
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    customTargets.forEach { custom ->
                        FilterChip(
                            selected = targetInput.equals(custom, ignoreCase = true),
                            onClick = { onTargetChanged(custom) },
                            label = { Text(custom, style = MaterialTheme.typography.labelMedium) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Hapus preset $custom",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onRemoveCustomPreset(custom) }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.cyanDim,
                                selectedLabelColor = colors.cyan,
                                containerColor = colors.elevated,
                                labelColor = colors.cyan
                            ),
                            modifier = Modifier.testTag("custom_preset_${custom.replace(".", "_")}")
                        )
                    }
                    defaultPresets.forEach { preset ->
                        FilterChip(
                            selected = targetInput.equals(preset, ignoreCase = true),
                            onClick = { onTargetChanged(preset) },
                            label = {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.emeraldDim,
                                selectedLabelColor = colors.emerald,
                                containerColor = colors.elevated,
                                labelColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("preset_${preset.replace(".", "_")}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onRunAudit(null) },
                    enabled = auditState !is ScanUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.emerald,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("run_web_audit_button")
                ) {
                    if (auditState is ScanUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.onAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(stringResource(R.string.scanning_web))
                    } else {
                        Icon(
                            imageVector = CyberIcons.Radar,
                            contentDescription = "Mulai Audit Web",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.scan_web_button),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            ApiEndpointProberCard(
                apiPath = apiPath,
                apiMethod = apiMethod,
                apiProbeState = apiProbeState,
                onPathChanged = onApiPathChanged,
                onMethodSelected = onApiMethodSelected,
                onRunProbe = onRunApiProbe
            )
        }

        item {
            LiveTelemetryTerminal(
                logs = telemetryLogs,
                isScanning = auditState is ScanUiState.Loading || apiProbeState is ScanUiState.Loading
            )
        }

        when (auditState) {
            is ScanUiState.Idle -> {
                item {
                    StaggeredCyberReveal(index = 0) {
                        CyberCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = CyberIcons.Security,
                                    contentDescription = "Siap Audit",
                                    tint = colors.cyan,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Pipeline Diagnostik PTES/OWASP Siap",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Tentukan target domain berizin atau pilih preset qwer.dev lalu jalankan audit untuk memicu Radar Telemetry & Matriks Skor 5-Dimensi.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is ScanUiState.Loading -> {
                item {
                    TacticalRadarSweep(
                        title = "Active Threat & Posture Telemetry (${targetInput.trim()})",
                        subtitle = "Menginspeksi TLS X.509, WAF/Edge, CORS Preflight & header OWASP ASVS…"
                    )
                }
            }

            is ScanUiState.Error -> {
                item {
                    StaggeredCyberReveal(index = 0) {
                        CyberCard(highlightColor = colors.crit) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Error Audit",
                                    tint = colors.crit,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Audit Tidak Dapat Diselesaikan",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.crit
                                    )
                                    Text(
                                        text = auditState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is ScanUiState.Success -> {
                val result = auditState.data
                item {
                    StaggeredCyberReveal(index = 0) {
                        ScoreOverviewCard(
                            result = result,
                            onSaveToVault = onSaveToVault,
                            onShareReport = { onShareReport(result) }
                        )
                    }
                }

                item {
                    StaggeredCyberReveal(index = 1) {
                        SecurityScoreMatrixView(matrix = result.scoreMatrix)
                    }
                }

                item {
                    StaggeredCyberReveal(index = 2) {
                        ExecutiveSummaryCard(summary = result.executiveSummary)
                    }
                }

                item {
                    StaggeredCyberReveal(index = 3) {
                        WafTechCorsCard(
                            wafInfo = result.wafInfo,
                            techStack = result.techStack,
                            corsAudit = result.corsAudit
                        )
                    }
                }

                result.tlsInfo?.let { tls ->
                    item {
                        StaggeredCyberReveal(index = 4) {
                            TlsCertificateCard(tls = tls, onCopied = onCopied)
                        }
                    }
                }

                if (result.redirectChain.isNotEmpty()) {
                    item {
                        StaggeredCyberReveal(index = 5) {
                            CyberCard {
                                Text(
                                    text = "Rantai Pengalihan (${result.redirectChain.size} Hop)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                result.redirectChain.forEachIndexed { idx, hop ->
                                    Text(
                                        text = "${idx + 1}. [${hop.statusCode}] ${hop.url} → ${hop.location ?: "-"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.cyan,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Analisis Header Keamanan OWASP (${result.headerChecks.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(result.headerChecks, key = { it.headerName }) { check ->
                    HeaderCheckCard(check = check)
                }

                item {
                    StaggeredCyberReveal(index = 6) {
                        CookiesAndDisclosureCard(result = result)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCommandBanner(
    isRoeConfirmed: Boolean,
    onToggleRoe: () -> Unit,
    onOpenQwerAi: () -> Unit
) {
    val colors = CyberTheme.colors
    // Always keep dark backdrop scrim and bright light labels over dark hero artwork
    val scrimDark = Color(0xFF060A10)
    val heroTextLight = Color(0xFFF1F5F9)
    val heroCyanAccent = Color(0xFF38BDF8)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, colors.border, MaterialTheme.shapes.large)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_qwer_hero_1796872714639),
            contentDescription = "Ilustrasi Pusat Komando Keamanan Siber Qwer",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            scrimDark.copy(alpha = 0.35f),
                            scrimDark.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    RoeStatusPill(isAuthorized = isRoeConfirmed, onClick = onToggleRoe)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenQwerAi)
                        .testTag("hero_qwer_ai_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(heroCyanAccent)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = CyberIcons.AutoAwesome,
                            contentDescription = "Buka Qwer AI",
                            tint = scrimDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Qwer AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = scrimDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.brand_header),
                    style = MaterialTheme.typography.headlineMedium,
                    color = heroTextLight
                )
                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = heroCyanAccent
                )
            }
        }
    }
}

@Composable
private fun ScoreOverviewCard(
    result: WebAuditResult,
    onSaveToVault: () -> Unit,
    onShareReport: () -> Unit
) {
    val colors = CyberTheme.colors
    CyberCard(highlightColor = colors.emerald.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecurityScoreRing(score = result.score, grade = result.grade)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.host,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = result.finalUrl,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip("HTTP ${result.statusCode}", colors.emerald)
                    MetricChip(result.protocol, colors.cyan)
                    MetricChip("${result.latencyMs}ms", colors.textSecondary)
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSaveToVault,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.elevated,
                    contentColor = colors.emerald
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_web_audit_button")
            ) {
                Icon(CyberIcons.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.save_to_vault))
            }
            OutlinedButton(
                onClick = onShareReport,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_web_audit_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.share_report))
            }
        }
    }
}

@Composable
private fun MetricChip(text: String, color: Color) {
    val colors = CyberTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.elevated)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
private fun TlsCertificateCard(
    tls: com.example.domain.model.TlsCertInfo,
    onCopied: (String) -> Unit
) {
    val colors = CyberTheme.colors
    CyberCard(highlightColor = if (tls.isStrongTls) colors.emerald.copy(alpha = 0.45f) else colors.med) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = CyberIcons.Https,
                    contentDescription = "TLS Certificate",
                    tint = if (tls.isStrongTls) colors.emerald else colors.med
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Inspeksi TLS & Sertifikat X.509",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            }
            SeverityBadge(if (tls.isStrongTls) Severity.PASS else Severity.MEDIUM)
        }
        Spacer(modifier = Modifier.height(10.dp))
        KeyValueRow("Protokol", tls.protocol)
        KeyValueRow("Cipher Suite", tls.cipherSuite)
        KeyValueRow("Penerbit", tls.issuer)
        KeyValueRow("Berlaku s/d", "${tls.validUntil} (${tls.daysRemaining} hari lagi)")
        if (tls.subjectAltNames.isNotEmpty()) {
            KeyValueRow("SANs", tls.subjectAltNames.take(4).joinToString(", "))
        }
        if (tls.tlsWarnings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            tls.tlsWarnings.forEach { warn ->
                Text(
                    text = "• $warn",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.med
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        CopyableMonoBlock(
            label = "SHA-256 Fingerprint",
            value = tls.sha256Fingerprint,
            onCopied = onCopied
        )
    }
}

@Composable
private fun HeaderCheckCard(check: HeaderCheckResult) {
    val colors = CyberTheme.colors
    var expanded by remember { mutableStateOf(check.severity != Severity.PASS) }
    CyberCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .testTag("header_card_${check.headerName}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (check.severity == Severity.PASS) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = check.severity.label,
                    tint = if (check.severity == Severity.PASS) colors.emerald else colors.med,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = check.headerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                SeverityBadge(check.severity)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) CyberIcons.ExpandLess else CyberIcons.ExpandMore,
                    contentDescription = "Detail Header",
                    tint = colors.textMuted
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Text(
                    text = check.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                if (!check.value.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = check.value,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.codeBg)
                            .padding(8.dp)
                    )
                }
                if (check.severity != Severity.PASS) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Mitigasi: ${check.remediation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.emerald
                    )
                }
            }
        }
    }
}

@Composable
private fun CookiesAndDisclosureCard(result: WebAuditResult) {
    val colors = CyberTheme.colors
    CyberCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.Cookie, contentDescription = null, tint = colors.cyan)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Cookie & Passive Discovery",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (result.cookieFindings.isEmpty()) {
            Text(
                text = "Tidak ada header Set-Cookie pada respons utama.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        } else {
            result.cookieFindings.forEach { c ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Text(
                            text = "Secure=${c.hasSecure} • HttpOnly=${c.hasHttpOnly} • SameSite=${c.sameSite ?: "NONE"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    SeverityBadge(if (c.isCompliant) Severity.PASS else Severity.MEDIUM)
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
        KeyValueRow(
            "/.well-known/security.txt",
            if (result.disclosureFiles.hasSecurityTxt) "Tersedia (RFC 9116)" else "Tidak ditemukan"
        )
        result.disclosureFiles.securityTxtPreview?.let { preview ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = preview,
                style = MaterialTheme.typography.labelSmall,
                color = colors.cyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.codeBg)
                    .padding(8.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        KeyValueRow(
            "/robots.txt",
            if (result.disclosureFiles.hasRobotsTxt) {
                "Ditemukan (${result.disclosureFiles.robotsDisallowCount} Disallow)"
            } else {
                "Tidak ditemukan"
            }
        )
        if (result.disclosureFiles.robotsInterestingPaths.isNotEmpty()) {
            Text(
                text = "Path Disallow: ${result.disclosureFiles.robotsInterestingPaths.joinToString()}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    val colors = CyberTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(0.62f)
        )
    }
}

@Composable
private fun HomeCyberLearningSection(
    selectedLevel: EducationLevel,
    educationModule: EducationModule?,
    coreConceptGuides: List<CyberConceptGuide>,
    onSelectLevel: (EducationLevel) -> Unit,
    onOpenAcademy: () -> Unit
) {
    val colors = CyberTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(highlightColor = colors.emerald.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(CyberIcons.MenuBook, contentDescription = null, tint = colors.emerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Materi Cyber Security (Mudah Dipahami)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pilih jenjang belajar untuk penjelasan ringkas & analogi nyata",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.cyan
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EducationLevel.entries.forEach { level ->
                    val isSelected = level == selectedLevel
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectLevel(level) },
                        label = {
                            Text(
                                text = level.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.emeraldDim,
                            selectedLabelColor = colors.emerald,
                            containerColor = colors.elevated,
                            labelColor = colors.textSecondary
                        ),
                        modifier = Modifier.testTag("home_edu_level_${level.name.lowercase()}")
                    )
                }
            }
            if (educationModule != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = educationModule.headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.emerald,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    educationModule.points.forEachIndexed { idx, point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.elevated)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.emerald,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenAcademy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("home_open_all_materials")
            ) {
                Icon(CyberIcons.School, contentDescription = null, tint = colors.emerald, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Buka Semua 6 Materi, CTF & Lab Coding",
                    color = colors.emerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        coreConceptGuides.forEach { guide ->
            CyberConceptGuideCard(guide = guide)
        }
    }
}
