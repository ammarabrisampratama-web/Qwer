package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.CtfMission
import com.example.domain.model.CyberConceptGuide
import com.example.domain.model.EducationLevel
import com.example.domain.model.EducationModule
import com.example.domain.model.Severity
import com.example.ui.theme.CyberTheme

@Composable
fun AcademyQuickLaunchBanner(
    academyXp: Int,
    rankTitle: String,
    onOpenAcademy: () -> Unit,
    onOpenServer: () -> Unit = onOpenAcademy,
    onOpenApex: () -> Unit = onOpenAcademy,
    onOpenAi: () -> Unit = onOpenAcademy,
    onOpenForum: () -> Unit = onOpenAcademy
) {
    val colors = CyberTheme.colors

    CyberCard(highlightColor = colors.emerald.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(CyberIcons.School, contentDescription = null, tint = colors.emerald)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Qwer AI, Forum Intel & Akademi",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Asisten AI, DarkNode Forum & Bug Bounty • $academyXp XP ($rankTitle)",
                        style = MaterialTheme.typography.labelSmall,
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
            Button(
                onClick = onOpenAi,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.cyan,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_ai_quick_button")
            ) {
                Icon(CyberIcons.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Qwer AI", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onOpenForum,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.emerald,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_forum_quick_button")
            ) {
                Icon(CyberIcons.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Forum Intel", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOpenAcademy,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_academy_quick_button")
            ) {
                Text("Akademi & Coding", color = colors.emerald, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOpenServer,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_server_quick_button")
            ) {
                Text("IT Server", color = colors.cyan, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOpenApex,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_apex_quick_button")
            ) {
                Text("APEX Red Team", color = colors.emerald, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EducationLevelCard(
    selectedLevel: EducationLevel,
    module: EducationModule,
    onSelectLevel: (EducationLevel) -> Unit,
    onTrySamplePhishing: (String) -> Unit
) {
    val colors = CyberTheme.colors

    CyberCard(highlightColor = colors.cyan.copy(alpha = 0.52f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.School, contentDescription = null, tint = colors.cyan)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Pilih Jenjang Belajar (SD/MI – Kampus)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "${selectedLevel.label} • ${selectedLevel.badge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.emerald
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
            EducationLevel.entries.forEach { level ->
                val isSelected = level == selectedLevel
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectLevel(level) },
                    label = {
                        Text(
                            text = level.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.emeraldDim,
                        selectedLabelColor = colors.emerald,
                        containerColor = colors.elevated,
                        labelColor = colors.textSecondary
                    ),
                    modifier = Modifier.testTag("edu_level_${level.name.lowercase()}")
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = module.headline,
            style = MaterialTheme.typography.titleSmall,
            color = colors.cyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            module.points.forEachIndexed { index, point ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.codeBg)
                        .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.emeraldDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.emerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { onTrySamplePhishing(module.samplePhishingUrl) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("try_sample_level_phishing")
        ) {
            Text(
                text = "Coba Cek Contoh Link (${selectedLevel.label})",
                color = colors.emerald,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun ThemeModeShowcaseCard(
    isDarkTheme: Boolean,
    onSelectTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors

    CyberCard(
        modifier = modifier,
        highlightColor = if (isDarkTheme) colors.cyan.copy(alpha = 0.5f) else colors.emerald.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tampilan Layar Hitam & Layar Putih",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isDarkTheme) {
                        "Layar Hitam SOC aktif — nyaman di ruang redup dengan aksen terminal neon."
                    } else {
                        "Layar Putih aktif — kartu baca cerah dipadu terminal hitam agar mudah dipahami."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemePreviewOption(
                title = "Layar Hitam",
                subtitle = "Dark SOC Terminal",
                previewBg = androidx.compose.ui.graphics.Color(0xFF070C14),
                previewBorder = androidx.compose.ui.graphics.Color(0xFF00E5A3),
                previewTitleColor = androidx.compose.ui.graphics.Color(0xFFF1F5F9),
                previewAccentColor = androidx.compose.ui.graphics.Color(0xFF00E5A3),
                icon = CyberIcons.DarkMode,
                selected = isDarkTheme,
                onClick = { onSelectTheme(true) },
                tag = "home_theme_dark",
                modifier = Modifier.weight(1f)
            )
            ThemePreviewOption(
                title = "Layar Putih",
                subtitle = "Paper + Terminal",
                previewBg = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                previewBorder = androidx.compose.ui.graphics.Color(0xFF0369A1),
                previewTitleColor = androidx.compose.ui.graphics.Color(0xFF0B1324),
                previewAccentColor = androidx.compose.ui.graphics.Color(0xFF0369A1),
                icon = CyberIcons.LightMode,
                selected = !isDarkTheme,
                onClick = { onSelectTheme(false) },
                tag = "home_theme_light",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ThemePreviewOption(
    title: String,
    subtitle: String,
    previewBg: androidx.compose.ui.graphics.Color,
    previewBorder: androidx.compose.ui.graphics.Color,
    previewTitleColor: androidx.compose.ui.graphics.Color,
    previewAccentColor: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = previewBg,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) previewBorder else colors.border
        ),
        modifier = modifier.testTag(tag)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = previewAccentColor,
                    modifier = Modifier.size(18.dp)
                )
                if (selected) {
                    Text(
                        text = "AKTIF",
                        style = MaterialTheme.typography.labelSmall,
                        color = previewAccentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = previewTitleColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = previewAccentColor
            )
        }
    }
}

@Composable
fun CyberConceptGuideCard(
    guide: CyberConceptGuide
) {
    val colors = CyberTheme.colors

    CyberCard(highlightColor = colors.emerald.copy(alpha = 0.38f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = guide.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.cyanDim)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = guide.levelTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.cyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        GuideSectionPill(
            label = "ANALOGI MUDAH",
            badgeColor = colors.cyan,
            badgeBg = colors.cyanDim
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = guide.simpleAnalogy,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))
        GuideSectionPill(
            label = "KENAPA BERBAHAYA",
            badgeColor = colors.high,
            badgeBg = colors.high.copy(alpha = 0.14f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = guide.whyDangerous,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        GuideSectionPill(
            label = "CARA MELINDUNGI",
            badgeColor = colors.emerald,
            badgeBg = colors.emeraldDim
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = guide.howToProtect,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.terminalBg)
                .border(1.dp, colors.terminalCyan.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = "TERMINAL CONTOH",
                style = MaterialTheme.typography.labelSmall,
                color = colors.terminalGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$ ${guide.quickExample}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = colors.terminalText
            )
        }
    }
}

@Composable
private fun GuideSectionPill(
    label: String,
    badgeColor: androidx.compose.ui.graphics.Color,
    badgeBg: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(badgeBg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CtfMissionCard(
    mission: CtfMission,
    solved: Boolean,
    onSubmit: (String) -> Unit,
    onCopied: (String) -> Unit
) {
    val colors = CyberTheme.colors
    var answer by remember(mission.id) { mutableStateOf(if (solved) mission.expectedAnswer else "") }
    var showHint by remember(mission.id) { mutableStateOf(false) }

    CyberCard(highlightColor = if (solved) colors.emerald.copy(alpha = 0.7f) else colors.border) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(mission.category, style = MaterialTheme.typography.labelSmall, color = colors.cyan)
                Text(mission.title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            }
            if (solved) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Selesai",
                        tint = colors.emerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "DONE",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                SeverityBadge(Severity.LOW)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(mission.briefing, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        CopyableMonoBlock(
            label = "Artefak Misi (+${mission.xpReward} XP)",
            value = mission.artifact,
            onCopied = onCopied
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (!solved) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Masukkan Flag / Jawaban") },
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
                        .weight(1f)
                        .testTag("ctf_input_${mission.id}")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onSubmit(answer) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.emerald,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("ctf_submit_${mission.id}")
                ) {
                    Text("Cek", fontWeight = FontWeight.Bold)
                }
            }
            TextButton(onClick = { showHint = !showHint }) {
                Icon(
                    imageVector = if (showHint) CyberIcons.ExpandLess else CyberIcons.ExpandMore,
                    contentDescription = null,
                    tint = colors.cyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showHint) "Tutup Petunjuk" else "Lihat Petunjuk", color = colors.cyan)
            }
            AnimatedVisibility(visible = showHint) {
                Text(mission.hint, style = MaterialTheme.typography.bodyMedium, color = colors.cyan)
            }
        }
    }
}
