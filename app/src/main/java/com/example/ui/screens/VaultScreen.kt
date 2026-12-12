package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AuditReportEntity
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberIcons
import com.example.ui.components.ScoreTrendChart
import com.example.ui.components.StaggeredCyberReveal
import com.example.ui.theme.CyberTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultScreen(
    reports: List<AuditReportEntity>,
    onDeleteReport: (Long) -> Unit,
    onClearVault: () -> Unit,
    onShareMarkdown: (String) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors

    if (reports.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CyberCard(highlightColor = colors.cyan.copy(alpha = 0.4f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = CyberIcons.FolderSpecial,
                        contentDescription = null,
                        tint = colors.cyan,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.vault_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.vault_empty_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val avgScore = reports.map { it.score }.average().toInt()
    val trendPoints = remember(reports) {
        reports.reversed().takeLast(8).map { report ->
            report.targetHost.take(12) to report.score
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberCard(highlightColor = colors.emerald.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Brankas Laporan & Tren (${reports.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Rata-rata skor postur: $avgScore/100",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.emerald
                        )
                    }
                    TextButton(
                        onClick = onClearVault,
                        modifier = Modifier.testTag("clear_vault_button")
                    ) {
                        Icon(CyberIcons.DeleteSweep, contentDescription = null, tint = colors.crit)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bersihkan", color = colors.crit)
                    }
                }
            }
        }

        if (trendPoints.size >= 2) {
            item {
                StaggeredCyberReveal(index = 0) {
                    ScoreTrendChart(points = trendPoints)
                }
            }
        }

        items(reports, key = { it.id }) { report ->
            StaggeredCyberReveal(index = 1) {
                VaultReportCard(
                    report = report,
                    onDelete = { onDeleteReport(report.id) },
                    onShare = { onShareMarkdown(report.detailedMarkdown) },
                    onCopied = onCopied
                )
            }
        }
    }
}

@Composable
private fun VaultReportCard(
    report: AuditReportEntity,
    onDelete: () -> Unit,
    onShare: () -> Unit,
    onCopied: (String) -> Unit
) {
    val colors = CyberTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val dateStr = remember(report.timestampMillis) {
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.US).format(Date(report.timestampMillis))
    }
    val scoreColor = when {
        report.score >= 85 -> colors.emerald
        report.score >= 65 -> colors.med
        else -> colors.crit
    }

    CyberCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .testTag("vault_report_card_${report.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scoreColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = report.grade,
                    style = MaterialTheme.typography.titleMedium,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.targetHost,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
                Text(
                    text = "${report.scanType} • ${report.tlsProtocol} • ${report.score}/100",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.cyan
                )
                Text(
                    text = "${report.summary} • $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
            Icon(
                imageVector = if (expanded) CyberIcons.ExpandLess else CyberIcons.ExpandMore,
                contentDescription = "Buka Detail Laporan",
                tint = colors.textSecondary
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = report.detailedMarkdown,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.codeBg)
                        .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(report.detailedMarkdown))
                            onCopied("Ringkasan eksekutif ${report.targetHost}")
                        },
                        modifier = Modifier.testTag("copy_vault_report_${report.id}")
                    ) {
                        Icon(CyberIcons.ContentCopy, contentDescription = "Salin Laporan", tint = colors.cyan)
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_vault_report_${report.id}")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Bagikan Laporan", tint = colors.emerald)
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_vault_report_${report.id}")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus Laporan", tint = colors.crit)
                    }
                }
            }
        }
    }
}
