package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ApiProbeResult
import com.example.domain.model.CorsAuditInfo
import com.example.domain.model.ExecutiveSummary
import com.example.domain.model.ScanUiState
import com.example.domain.model.TechStackItem
import com.example.domain.model.WafDetectionInfo
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberIcons
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.CyberTheme

@Composable
fun ExecutiveSummaryCard(summary: ExecutiveSummary) {
    val colors = CyberTheme.colors
    CyberCard(highlightColor = colors.cyan.copy(alpha = 0.45f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(CyberIcons.Assessment, contentDescription = null, tint = colors.cyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ringkasan Eksekutif",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.elevated)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = summary.riskRating,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.emerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = summary.summaryParagraph,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.codeBg)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "Arti Sederhana (SD/MI – Umum)",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.cyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (summary.criticalCount == 0 && summary.highCount == 0) {
                        "Kunci pengaman website ini sudah sangat bagus! Tetap cek alamat domain sebelum memasukkan password."
                    } else {
                        "Website ini masih punya ${summary.criticalCount + summary.highCount} celah penting yang sebaiknya diperbaiki pengelolanya agar lebih aman dari penipu."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CountChip("Kritis: ${summary.criticalCount}", colors.crit)
            CountChip("Tinggi: ${summary.highCount}", colors.high)
            CountChip("Sedang: ${summary.mediumCount}", colors.med)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Prioritas Mitigasi:",
            style = MaterialTheme.typography.labelMedium,
            color = colors.emerald
        )
        summary.topRemediations.forEachIndexed { index, item ->
            Text(
                text = "${index + 1}. $item",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}

@Composable
fun WafTechCorsCard(
    wafInfo: WafDetectionInfo,
    techStack: List<TechStackItem>,
    corsAudit: CorsAuditInfo
) {
    val colors = CyberTheme.colors
    CyberCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.Shield, contentDescription = null, tint = colors.emerald)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "WAF, Tech Stack & Audit CORS",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("WAF / Edge Protection", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                Text(wafInfo.providerName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                if (wafInfo.evidenceHeaders.isNotEmpty()) {
                    Text(
                        text = wafInfo.evidenceHeaders.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyan
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background((if (wafInfo.detected) colors.emerald else colors.med).copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (wafInfo.detected) "TERLINDUNGI" else "DIRECT",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (wafInfo.detected) colors.emerald else colors.med,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.Layers, contentDescription = null, tint = colors.cyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Teknologi Terdeteksi", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        techStack.forEach { tech ->
            Text(
                text = "• ${tech.category}: ${tech.name} (${tech.evidence})",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = 1.dp)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Uji Preflight CORS (${corsAudit.testedOrigin})",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            SeverityBadge(corsAudit.severity)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = corsAudit.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        if (corsAudit.allowOriginHeader != null) {
            Text(
                text = "ACAO: ${corsAudit.allowOriginHeader} | Credentials: ${corsAudit.allowCredentials}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.cyan,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun ApiEndpointProberCard(
    apiPath: String,
    apiMethod: String,
    apiProbeState: ScanUiState<ApiProbeResult>,
    onPathChanged: (String) -> Unit,
    onMethodSelected: (String) -> Unit,
    onRunProbe: () -> Unit
) {
    val colors = CyberTheme.colors
    CyberCard(highlightColor = colors.cyan.copy(alpha = 0.45f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.Api, contentDescription = null, tint = colors.cyan)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Inspektor Endpoint API & CORS/CSP",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Uji rute API spesifik pada target untuk memeriksa Cache-Control, Rate-Limit, CORS, dan tipe respons.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = apiPath,
            onValueChange = onPathChanged,
            label = { Text("Path Endpoint (cth: /api/health)") },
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
                .testTag("api_endpoint_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("GET", "HEAD", "OPTIONS").forEach { m ->
                FilterChip(
                    selected = apiMethod == m,
                    onClick = { onMethodSelected(m) },
                    label = { Text(m, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.cyanDim,
                        selectedLabelColor = colors.cyan
                    ),
                    modifier = Modifier.testTag("api_method_${m.lowercase()}")
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = onRunProbe,
                enabled = apiProbeState !is ScanUiState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.cyan,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("run_api_probe_button")
            ) {
                if (apiProbeState is ScanUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = colors.onAccent,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Uji API", fontWeight = FontWeight.Bold)
                }
            }
        }

        when (apiProbeState) {
            is ScanUiState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                Text(apiProbeState.message, style = MaterialTheme.typography.bodySmall, color = colors.crit)
            }
            is ScanUiState.Success -> {
                val res = apiProbeState.data
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${res.method} ${res.endpointUrl} → HTTP ${res.statusCode} (${res.latencyMs}ms)",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.emerald
                )
                Spacer(modifier = Modifier.height(6.dp))
                res.findings.forEach { finding ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(finding.title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                            Text(finding.detail, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        SeverityBadge(finding.severity)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = res.bodyPreview,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.cyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.codeBg)
                        .padding(10.dp)
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun CountChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
