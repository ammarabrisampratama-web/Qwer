package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.domain.model.CodingLesson
import com.example.domain.model.SandboxRunResult
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityMedium
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ViralAutoTypingTerminalCard(
    lesson: CodingLesson,
    modifier: Modifier = Modifier
) {
    var speedMultiplier by remember { mutableIntStateOf(1) }
    var replayTrigger by remember(lesson.id) { mutableIntStateOf(0) }
    var visibleChars by remember(lesson.id, replayTrigger) { mutableIntStateOf(0) }
    val fullCode = lesson.viralDemoCode

    LaunchedEffect(lesson.id, replayTrigger, speedMultiplier) {
        visibleChars = 0
        val charsPerSec = when (speedMultiplier) {
            2 -> 95f
            3 -> 320f
            else -> 44f
        }
        val startNanos = withFrameNanos { it }
        while (visibleChars < fullCode.length) {
            val now = withFrameNanos { it }
            val elapsedSec = (now - startNanos) / 1_000_000_000f
            visibleChars = (elapsedSec * charsPerSec).toInt().coerceIn(0, fullCode.length)
        }
    }

    val typedText = fullCode.substring(0, visibleChars)
    val isFinished = visibleChars >= fullCode.length
    val rawProgress = if (fullCode.isEmpty()) 1f else visibleChars.toFloat() / fullCode.length.toFloat()
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "coding_reel_progress"
    )
    val cursorPulse = rememberInfiniteTransition(label = "coding_cursor")
    val cursorAlpha by cursorPulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    CyberCard(
        modifier = modifier,
        highlightColor = CyberEmerald.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(SeverityCritical))
                Spacer(modifier = Modifier.width(5.dp))
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(SeverityMedium))
                Spacer(modifier = Modifier.width(5.dp))
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(CyberEmerald))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LIVE REEL • ${lesson.language.label}${lesson.language.fileExt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingTelemetryDot(color = if (isFinished) CyberEmerald else CyberCyan)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isFinished) "COMPLETE" else "TYPING",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFinished) CyberEmerald else CyberCyan
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = CyberEmerald,
            trackColor = CarbonElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianVoid)
                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = highlightCyberCode(typedText + if (!isFinished && cursorAlpha > 0.45f) " █" else ""),
                style = MaterialTheme.typography.labelMedium
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(1 to "1x", 2 to "2x", 3 to "Cepat").forEach { (spd, lbl) ->
                FilterChip(
                    selected = speedMultiplier == spd,
                    onClick = { speedMultiplier = spd },
                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                        selectedLabelColor = CyberCyan
                    )
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = { replayTrigger++ },
                modifier = Modifier
                    .height(44.dp)
                    .testTag("replay_viral_demo_button")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Putar Ulang Demo", tint = CyberEmerald, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Putar Ulang", color = CyberEmerald)
            }
        }
    }
}

@Composable
fun InteractiveCodingSandboxCard(
    lessons: List<CodingLesson>,
    selectedLesson: CodingLesson,
    solvedCodingIds: Set<String>,
    editorInput: String,
    runResult: SandboxRunResult?,
    onSelectLesson: (CodingLesson) -> Unit,
    onCodeChanged: (String) -> Unit,
    onRunCode: () -> Unit,
    onLoadViralDemo: () -> Unit
) {
    var showHint by remember(selectedLesson.id) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Lesson Selector Chips across SD/MI - Campus
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            lessons.forEach { lesson ->
                val isSelected = lesson.id == selectedLesson.id
                val isDone = lesson.id in solvedCodingIds
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectLesson(lesson) },
                    leadingIcon = if (isDone) {
                        {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Selesai",
                                tint = CyberEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            text = "${lesson.level.label}: ${lesson.language.label}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberEmerald.copy(alpha = 0.22f),
                        selectedLabelColor = CyberEmerald
                    ),
                    modifier = Modifier.testTag("coding_lesson_${lesson.id.lowercase()}")
                )
            }
        }

        // Lesson Briefing + Interactive Code Editor
        CyberCard(highlightColor = CyberCyan.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(CyberIcons.Code, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = selectedLesson.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedLesson.level.label} • +${selectedLesson.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }
                if (selectedLesson.id in solvedCodingIds) {
                    Text(
                        text = "SOLVED",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianVoid)
                    .padding(10.dp)
            ) {
                Column {
                    Text(
                        text = "🐣 Penjelasan Simpel:",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedLesson.simpleSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⚡ Teknis Pro: ${selectedLesson.proSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = editorInput,
                onValueChange = onCodeChanged,
                label = { Text("Editor Kode (${selectedLesson.language.label})") },
                minLines = 5,
                maxLines = 10,
                textStyle = MaterialTheme.typography.labelMedium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberEmerald,
                    unfocusedBorderColor = CarbonBorder,
                    focusedLabelColor = CyberEmerald,
                    unfocusedLabelColor = TextSecondary,
                    focusedTextColor = CyberEmerald,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coding_editor_input")
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRunCode,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberEmerald,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("run_coding_sandbox_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Jalankan & Uji", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onLoadViralDemo,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("load_viral_solution_button")
                ) {
                    Text("Lihat Solusi", color = CyberCyan)
                }
            }

            TextButton(onClick = { showHint = !showHint }) {
                Icon(
                    imageVector = if (showHint) CyberIcons.ExpandLess else CyberIcons.ExpandMore,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showHint) "Tutup Petunjuk" else "Lihat Petunjuk Coding", color = CyberCyan)
            }
            AnimatedVisibility(visible = showHint) {
                Text(selectedLesson.hint, style = MaterialTheme.typography.bodySmall, color = CyberCyan)
            }
        }

        // Console Output Card
        runResult?.let { res ->
            val borderClr = if (res.passed) CyberEmerald else SeverityMedium
            CyberCard(highlightColor = borderClr.copy(alpha = 0.7f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(CyberIcons.Terminal, contentDescription = null, tint = borderClr)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (res.passed) "OUTPUT TERMINAL • LOLOS UJI KEAMANAN" else "OUTPUT TERMINAL • PERLU PERBAIKAN",
                        style = MaterialTheme.typography.labelMedium,
                        color = borderClr,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianVoid)
                        .padding(10.dp)
                ) {
                    Column {
                        res.consoleLines.forEach { line ->
                            val clr = when {
                                line.contains("BAHAYA") || line.contains("KRITIS") || line.contains("FAIL") || line.contains("ERROR") -> SeverityCritical
                                line.contains("PASS") || line.contains("SAFE") || line.contains("OK") || line.contains("AMAN") -> CyberEmerald
                                else -> TextPrimary
                            }
                            Text(
                                text = "> $line",
                                style = MaterialTheme.typography.labelSmall,
                                color = clr,
                                modifier = Modifier.padding(vertical = 1.5.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "🐣 ${res.feedbackSimple}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Text(
                    text = "⚡ ${res.feedbackPro}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

internal fun highlightCyberCode(code: String): AnnotatedString = buildAnnotatedString {
    val keywords = setOf(
        "for", "in", "range", "const", "let", "var", "print", "console", "log",
        "document", "true", "false", "SELECT", "FROM", "WHERE",
        "systemctl", "start", "stop", "ufw", "default", "deny", "allow", "enable", "incoming",
        "server", "listen", "server_tokens", "off", "on", "add_header", "proxy_pass", "always",
        "WORKDIR", "COPY", "RUN", "USER", "PermitRootLogin", "no", "yes", "chmod"
    )
    code.lines().forEachIndexed { idx, line ->
        if (idx > 0) append('\n')
        val trimmed = line.trimStart()
        if (trimmed.startsWith("#") || trimmed.startsWith("//") || trimmed.startsWith("--")) {
            withStyle(SpanStyle(color = TextMuted)) { append(line) }
        } else {
            var i = 0
            while (i < line.length) {
                val ch = line[i]
                if (ch == '"' || ch == '\'') {
                    val end = line.indexOf(ch, i + 1).let { if (it == -1) line.length else it + 1 }
                    withStyle(SpanStyle(color = CyberEmerald)) { append(line.substring(i, end)) }
                    i = end
                } else if (ch.isLetter() || ch == '_') {
                    var j = i
                    while (j < line.length && (line[j].isLetterOrDigit() || line[j] == '_')) j++
                    val word = line.substring(i, j)
                    val color: Color = if (word in keywords) CyberCyan else TextPrimary
                    withStyle(SpanStyle(color = color)) { append(word) }
                    i = j
                } else if (ch.isDigit()) {
                    var j = i
                    while (j < line.length && line[j].isDigit()) j++
                    withStyle(SpanStyle(color = SeverityMedium)) { append(line.substring(i, j)) }
                    i = j
                } else {
                    withStyle(SpanStyle(color = TextSecondary)) { append(ch) }
                    i++
                }
            }
        }
    }
}
