package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ApexAnalysisReport
import com.example.domain.model.ApexCommand
import com.example.domain.model.ApexLabPreset
import com.example.domain.model.CvssMetricsInput
import com.example.ui.theme.CyberTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApexRedTeamWorkbenchSection(
    activeCommand: ApexCommand,
    scopeInput: String,
    stackInput: String,
    dataInput: String,
    presets: List<ApexLabPreset>,
    chainCatalog: List<String>,
    selectedChainSignals: Set<String>,
    cvssMetrics: CvssMetricsInput,
    report: ApexAnalysisReport,
    onSelectCommand: (ApexCommand) -> Unit,
    onInputsChanged: (String, String, String) -> Unit,
    onLoadPreset: (ApexLabPreset) -> Unit,
    onToggleChainSignal: (String) -> Unit,
    onUpdateCvssMetrics: (CvssMetricsInput) -> Unit,
    onExecuteAnalysis: () -> Unit,
    onSaveToVault: () -> Unit,
    onShareMarkdown: (String) -> Unit,
    onCopied: (String) -> Unit
) {
    val colors = CyberTheme.colors
    val clipboard = LocalClipboardManager.current
    var showTriageMarkdown by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(highlightColor = colors.crit.copy(alpha = 0.55f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(CyberIcons.Radar, contentDescription = "APEX Workbench", tint = colors.emerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "APEX Bug Bounty & AI Red Team Master",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "5-Phase Methodology • OWASP LLM Top 10 • CVSS v3.1 • Triage Report",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyan
                        )
                    }
                }
                val cvssColor = when {
                    report.cvssSummary.score >= 9.0 -> colors.crit
                    report.cvssSummary.score >= 7.0 -> colors.high
                    report.cvssSummary.score >= 4.0 -> colors.med
                    else -> colors.emerald
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(cvssColor.copy(alpha = 0.16f))
                        .border(1.dp, cvssColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "CVSS ${report.cvssSummary.score} ${report.cvssSummary.severityLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = cvssColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Etika Wajib: Khusus program Bug Bounty in-scope, pentest berizin, dan lab legal (HTB/PortSwigger/TryHackMe/CTF). PoC minimal & non-destruktif.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "PERINTAH CEPAT (SLASH WORKFLOW)",
                style = MaterialTheme.typography.labelSmall,
                color = colors.emerald,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ApexCommand.entries.forEach { cmd ->
                    val selected = cmd == activeCommand
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCommand(cmd) },
                        label = {
                            Text(
                                text = "${cmd.slash} • ${cmd.title}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.emeraldDim,
                            selectedLabelColor = colors.emerald,
                            containerColor = colors.elevated,
                            labelColor = colors.textSecondary
                        ),
                        modifier = Modifier.testTag("apex_cmd_${cmd.name.lowercase()}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${activeCommand.phaseLabel} — ${activeCommand.summary}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.cyan
            )
        }

        CyberCard(highlightColor = colors.cyan.copy(alpha = 0.45f)) {
            Text(
                text = "Preset Lab Legal & Data Bedah",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = scopeInput == preset.scope && activeCommand == preset.command,
                        onClick = { onLoadPreset(preset) },
                        label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.cyanDim,
                            selectedLabelColor = colors.cyan,
                            containerColor = colors.elevated,
                            labelColor = colors.textSecondary
                        ),
                        modifier = Modifier.testTag("apex_preset_${preset.id.lowercase()}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = scopeInput,
                onValueChange = { onInputsChanged(it, stackInput, dataInput) },
                label = { Text("Ruang Lingkup (In-Scope / Lab)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.emerald,
                    unfocusedBorderColor = colors.border,
                    focusedLabelColor = colors.emerald,
                    unfocusedLabelColor = colors.textSecondary,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apex_scope_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = stackInput,
                onValueChange = { onInputsChanged(scopeInput, it, dataInput) },
                label = { Text("Teknologi / Stack (Node, LLM, Cloud, OAuth, dll)") },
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
                    .testTag("apex_stack_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dataInput,
                onValueChange = { onInputsChanged(scopeInput, stackInput, it) },
                label = { Text("Data / Kode / HTTP Request / AI Prompt / Temuan") },
                minLines = 4,
                maxLines = 8,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.emerald,
                    unfocusedBorderColor = colors.border,
                    focusedLabelColor = colors.emerald,
                    unfocusedLabelColor = colors.textSecondary,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apex_data_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onExecuteAnalysis,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.emerald,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apex_execute_button")
            ) {
                Icon(CyberIcons.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Jalankan Analisis ${activeCommand.slash}", fontWeight = FontWeight.Bold)
            }
        }

        if (activeCommand == ApexCommand.RECON || report.highValueSurface.isNotEmpty()) {
            CyberCard(highlightColor = colors.cyan.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(CyberIcons.Dns, contentDescription = null, tint = colors.cyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fase 1: Attack Surface & Recon Workflow",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                report.highValueSurface.forEach { target ->
                    Text(
                        text = "• $target",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = colors.cyan,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                CopyableMonoBlock(
                    label = "Workflow Recon Non-Destruktif (In-Scope)",
                    value = report.workflowCommands.joinToString("\n"),
                    onCopied = onCopied
                )
            }
        }

        CyberCard(highlightColor = colors.high.copy(alpha = 0.45f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(CyberIcons.Assessment, contentDescription = null, tint = colors.high)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Temuan Teknis & PoC Non-Destruktif (${report.findings.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            report.findings.forEachIndexed { idx, finding ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = colors.border,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = finding.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${finding.phase} • ${finding.category} • CVSS ${finding.cvssScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyan
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SeverityBadge(finding.severity)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Bukti: ${finding.evidence}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "PoC Aman: ${finding.nonDestructivePoc}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.emerald
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mitigasi: ${finding.remediationPatch}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
        }

        CyberCard(highlightColor = colors.crit.copy(alpha = 0.42f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(CyberIcons.AccountTree, contentDescription = null, tint = colors.crit)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Fase 4: Vulnerability Chaining & Escalation",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pilih 2+ temuan kecil untuk menyimulasikan rantai eskalasi ke dampak High/Critical:",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chainCatalog.forEach { signal ->
                    val selected = signal in selectedChainSignals
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleChainSignal(signal) },
                        label = { Text(signal, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.crit.copy(alpha = 0.18f),
                            selectedLabelColor = colors.crit,
                            containerColor = colors.elevated,
                            labelColor = colors.textSecondary
                        ),
                        modifier = Modifier.testTag("apex_chain_${signal.take(12).lowercase().replace(" ", "_")}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (report.chains.isEmpty()) {
                Text(
                    text = "Pilih kombinasi sinyal seperti 'Open Redirect' + 'OAuth / SSO Misconfig' atau 'LLM Indirect Injection' + 'Agentic Excessive Agency' untuk melihat eskalasi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted
                )
            } else {
                report.chains.forEach { chain ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.codeBg)
                            .border(1.dp, colors.crit.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = chain.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.crit,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "CVSS ${chain.combinedCvss}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.emerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            chain.steps.forEach { step ->
                                Text(step, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Dampak Bisnis: ${chain.businessImpact}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyan
                            )
                        }
                    }
                }
            }
        }

        CyberCard(highlightColor = colors.emerald.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(CyberIcons.VerifiedUser, contentDescription = null, tint = colors.emerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fase 5: Kalkulator CVSS v3.1 & Triage Report",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            CvssMetricRow("AV", listOf("N", "A", "L", "P"), cvssMetrics.av) {
                onUpdateCvssMetrics(cvssMetrics.copy(av = it))
            }
            CvssMetricRow("AC", listOf("L", "H"), cvssMetrics.ac) {
                onUpdateCvssMetrics(cvssMetrics.copy(ac = it))
            }
            CvssMetricRow("PR", listOf("N", "L", "H"), cvssMetrics.pr) {
                onUpdateCvssMetrics(cvssMetrics.copy(pr = it))
            }
            CvssMetricRow("UI", listOf("N", "R"), cvssMetrics.ui) {
                onUpdateCvssMetrics(cvssMetrics.copy(ui = it))
            }
            CvssMetricRow("Scope", listOf("U", "C"), cvssMetrics.scope) {
                onUpdateCvssMetrics(cvssMetrics.copy(scope = it))
            }
            CvssMetricRow("C/I/A", listOf("H/H/N", "H/L/N", "H/H/H", "L/L/N"), "${cvssMetrics.conf}/${cvssMetrics.integ}/${cvssMetrics.avail}") { cia ->
                val parts = cia.split("/")
                if (parts.size == 3) {
                    onUpdateCvssMetrics(cvssMetrics.copy(conf = parts[0], integ = parts[1], avail = parts[2]))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CopyableMonoBlock(
                label = "Vector CVSS v3.1 Aktif (${report.cvssSummary.score} • ${report.cvssSummary.severityLabel})",
                value = report.cvssSummary.vectorString,
                onCopied = onCopied
            )
            Spacer(modifier = Modifier.height(8.dp))
            CopyableMonoBlock(
                label = "Secure Patch & WAF / AI Guardrail (/patch)",
                value = report.patchSnippet + "\n\n" + report.wafGuardrailRules.joinToString("\n") { "• $it" },
                onCopied = onCopied
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showTriageMarkdown = !showTriageMarkdown },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (showTriageMarkdown) "Sembunyikan Preview Triage Markdown" else "Tampilkan Preview Triage Markdown",
                    color = colors.cyan
                )
            }
            AnimatedVisibility(visible = showTriageMarkdown) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.codeBg)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = report.triageMarkdown,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSaveToVault,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.emerald,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("apex_save_vault_button")
                ) {
                    Text("Simpan ke Brankas", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(report.triageMarkdown))
                        onCopied("Laporan Triage APEX")
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("apex_copy_report_button")
                ) {
                    Icon(CyberIcons.ContentCopy, contentDescription = "Salin Triage", tint = colors.cyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin", color = colors.cyan)
                }
                OutlinedButton(
                    onClick = { onShareMarkdown(report.triageMarkdown) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("apex_share_report_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Bagikan Laporan APEX", tint = colors.emerald, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CvssMetricRow(
    label: String,
    options: List<String>,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    val colors = CyberTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
            modifier = Modifier.width(56.dp)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                FilterChip(
                    selected = opt == selectedValue,
                    onClick = { onSelect(opt) },
                    label = { Text(opt, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.cyanDim,
                        selectedLabelColor = colors.cyan,
                        containerColor = colors.elevated,
                        labelColor = colors.textSecondary
                    )
                )
            }
        }
    }
}
