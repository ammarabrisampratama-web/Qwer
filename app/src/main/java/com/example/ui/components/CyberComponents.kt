package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ScoreMatrix
import com.example.domain.model.Severity
import com.example.ui.theme.CyberTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    highlightColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CyberTheme.colors
    val effectiveBorder = if (highlightColor == Color.Unspecified) colors.border else highlightColor
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = effectiveBorder.copy(alpha = if (colors.isDark) 0.65f else 0.78f)
        ),
        tonalElevation = if (colors.isDark) 2.dp else 0.dp,
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SeverityBadge(severity: Severity, modifier: Modifier = Modifier) {
    val color = severityColor(severity)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = severity.label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun severityColor(severity: Severity): Color {
    val colors = CyberTheme.colors
    return when (severity) {
        Severity.CRITICAL -> colors.crit
        Severity.HIGH -> colors.high
        Severity.MEDIUM -> colors.med
        Severity.LOW -> colors.low
        Severity.PASS -> colors.pass
    }
}

@Composable
fun SecurityScoreRing(
    score: Int,
    grade: String,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "score_ring"
    )
    val accent = when {
        score >= 85 -> colors.emerald
        score >= 65 -> colors.med
        else -> colors.crit
    }

    Box(
        modifier = modifier.size(112.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(112.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.2f), Color.Transparent),
                    center = center,
                    radius = size.minDimension / 2f
                )
            )
            val strokeWidth = 10.dp.toPx()
            val inset = 4.dp.toPx()
            val arcSize = Size(size.width - strokeWidth - inset * 2, size.height - strokeWidth - inset * 2)
            val topLeft = Offset(strokeWidth / 2f + inset, strokeWidth / 2f + inset)

            drawArc(
                color = colors.elevated,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(accent, colors.cyan, accent)),
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = grade,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = "$score/100",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun SecurityScoreMatrixView(
    matrix: ScoreMatrix,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    val axes = listOf(
        "TLS" to matrix.tlsScore,
        "Headers" to matrix.headersScore,
        "CORS" to matrix.corsScore,
        "WAF/Stack" to matrix.wafStackScore,
        "Surface" to matrix.surfaceScore
    )

    CyberCard(
        modifier = modifier,
        highlightColor = colors.emerald.copy(alpha = 0.5f)
    ) {
        Text(
            text = "Matriks Skor Keamanan 5-Dimensi",
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(
                modifier = Modifier
                    .size(132.dp)
                    .padding(4.dp)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2f * 0.86f
                val count = axes.size

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.emerald.copy(alpha = 0.14f), Color.Transparent),
                        center = center,
                        radius = maxRadius * 1.15f
                    )
                )

                listOf(0.33f, 0.66f, 1.0f).forEach { factor ->
                    val ringPath = Path()
                    for (i in 0 until count) {
                        val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                        val pt = Offset(
                            x = center.x + (maxRadius * factor * cos(angle)).toFloat(),
                            y = center.y + (maxRadius * factor * sin(angle)).toFloat()
                        )
                        if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
                    }
                    ringPath.close()
                    drawPath(ringPath, color = colors.border.copy(alpha = 0.7f), style = Stroke(width = 1.dp.toPx()))
                }

                for (i in 0 until count) {
                    val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                    val end = Offset(
                        x = center.x + (maxRadius * cos(angle)).toFloat(),
                        y = center.y + (maxRadius * sin(angle)).toFloat()
                    )
                    drawLine(colors.border.copy(alpha = 0.6f), center, end, strokeWidth = 1.dp.toPx())
                }

                val scorePath = Path()
                val vertices = axes.mapIndexed { i, (_, value) ->
                    val ratio = (value / 100f).coerceIn(0.12f, 1f)
                    val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                    Offset(
                        x = center.x + (maxRadius * ratio * cos(angle)).toFloat(),
                        y = center.y + (maxRadius * ratio * sin(angle)).toFloat()
                    )
                }
                vertices.forEachIndexed { idx, pt ->
                    if (idx == 0) scorePath.moveTo(pt.x, pt.y) else scorePath.lineTo(pt.x, pt.y)
                }
                scorePath.close()

                drawPath(
                    path = scorePath,
                    brush = Brush.radialGradient(
                        colors = listOf(colors.emerald.copy(alpha = 0.42f), colors.cyan.copy(alpha = 0.2f)),
                        center = center,
                        radius = maxRadius
                    )
                )
                drawPath(
                    path = scorePath,
                    color = colors.emerald,
                    style = Stroke(width = 2.dp.toPx())
                )
                vertices.forEach { pt ->
                    drawCircle(color = colors.cyan, radius = 3.5.dp.toPx(), center = pt)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                axes.forEach { (label, value) ->
                    val barColor = when {
                        value >= 85 -> colors.emerald
                        value >= 65 -> colors.med
                        else -> colors.crit
                    }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text("$value", style = MaterialTheme.typography.labelSmall, color = barColor, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { (value / 100f).coerceIn(0f, 1f) },
                            color = barColor,
                            trackColor = colors.elevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreTrendChart(
    points: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return
    val colors = CyberTheme.colors
    CyberCard(
        modifier = modifier,
        highlightColor = colors.cyan.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tren Skor Keamanan Historis",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
            )
            val delta = points.last().second - points.first().second
            val deltaText = if (delta >= 0) "+$delta pts" else "$delta pts"
            val deltaColor = if (delta >= 0) colors.emerald else colors.crit
            Text(
                text = deltaText,
                style = MaterialTheme.typography.labelMedium,
                color = deltaColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val padX = 10.dp.toPx()
            val padY = 10.dp.toPx()
            val chartW = (size.width - padX * 2).coerceAtLeast(1f)
            val chartH = (size.height - padY * 2).coerceAtLeast(1f)

            listOf(0.25f, 0.5f, 0.75f).forEach { yRatio ->
                val y = padY + chartH * yRatio
                drawLine(
                    color = colors.border.copy(alpha = 0.55f),
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { index, (_, score) ->
                val x = padX + (chartW * index / (points.size - 1).coerceAtLeast(1))
                val y = padY + chartH * (1f - (score / 100f).coerceIn(0f, 1f))
                Offset(x, y)
            }

            val linePath = Path()
            val fillPath = Path()
            coords.forEachIndexed { idx, pt ->
                if (idx == 0) {
                    linePath.moveTo(pt.x, pt.y)
                    fillPath.moveTo(pt.x, size.height - padY)
                    fillPath.lineTo(pt.x, pt.y)
                } else {
                    linePath.lineTo(pt.x, pt.y)
                    fillPath.lineTo(pt.x, pt.y)
                }
            }
            fillPath.lineTo(coords.last().x, size.height - padY)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(colors.emerald.copy(alpha = 0.32f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = colors.emerald,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            coords.forEach { pt ->
                drawCircle(color = colors.surface, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = colors.cyan, radius = 3.2.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${points.first().first} (${points.first().second})",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Text(
                text = "Terbaru: ${points.last().first} (${points.last().second})",
                style = MaterialTheme.typography.labelSmall,
                color = colors.emerald
            )
        }
    }
}

@Composable
fun CopyableMonoBlock(
    label: String,
    value: String,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(colors.terminalBg)
            .border(1.dp, colors.terminalCyan.copy(alpha = 0.35f), MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.terminalCyan,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = {
                    clipboard.setText(AnnotatedString(value))
                    onCopied(label)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("copy_${label.lowercase().replace(" ", "_")}")
            ) {
                Icon(
                    imageVector = CyberIcons.ContentCopy,
                    contentDescription = "Salin $label",
                    tint = colors.terminalText.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.terminalText,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RoeStatusPill(
    isAuthorized: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    val color = if (isAuthorized) colors.emerald else colors.med
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.surface.copy(alpha = 0.92f))
            .border(1.dp, color.copy(alpha = 0.7f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("roe_status_pill"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PulsingTelemetryDot(color = color)
        Spacer(modifier = Modifier.width(7.dp))
        Icon(
            imageVector = if (isAuthorized) CyberIcons.VerifiedUser else CyberIcons.Shield,
            contentDescription = "Status Otorisasi RoE",
            tint = color,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(
                if (isAuthorized) R.string.roe_badge_authorized else R.string.roe_badge_locked
            ),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RoeAuthorizationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CyberTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        icon = {
            Icon(
                imageVector = CyberIcons.GppGood,
                contentDescription = "Otorisasi Keamanan Berizin",
                tint = colors.emerald,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.roe_dialog_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = stringResource(R.string.roe_dialog_body),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.emerald,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier.testTag("confirm_roe_button")
            ) {
                Text(stringResource(R.string.roe_confirm_button))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_roe_button")
            ) {
                Text(stringResource(R.string.roe_cancel_button), color = colors.textSecondary)
            }
        }
    )
}
