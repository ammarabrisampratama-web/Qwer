package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EducationLevel
import com.example.domain.model.GlobalCityNode
import com.example.domain.model.GlobalThreatArc
import com.example.domain.model.LiveCveFeedItem
import com.example.domain.model.ScanUiState
import com.example.domain.model.ServerEduModule
import com.example.domain.model.ServerHealthReport
import com.example.domain.model.ThreatVectorCategory
import com.example.domain.model.VirtualServerDefenseState
import com.example.ui.theme.CyberTheme
import com.example.ui.theme.DarkCyberPalette

@Composable
fun GlobalThreatCommandMapCard(
    cities: List<GlobalCityNode>,
    arcs: List<GlobalThreatArc>,
    selectedCategory: ThreatVectorCategory,
    liveCveFeed: List<LiveCveFeedItem>,
    isFeedLoading: Boolean,
    onSelectCategory: (ThreatVectorCategory) -> Unit,
    onRefreshFeed: () -> Unit
) {
    val colors = CyberTheme.colors
    val mapStage = DarkCyberPalette

    val filteredArcs = remember(arcs, selectedCategory) {
        if (selectedCategory == ThreatVectorCategory.ALL) arcs
        else arcs.filter { it.category == selectedCategory }
    }
    var selectedArcId by remember(selectedCategory) {
        mutableStateOf(filteredArcs.firstOrNull()?.id ?: "ARC_1")
    }
    val highlightedArc = filteredArcs.firstOrNull { it.id == selectedArcId } ?: filteredArcs.firstOrNull()

    val infinite = rememberInfiniteTransition(label = "threat_map_pulse")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "packet_phase"
    )

    CyberCard(highlightColor = colors.emerald.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(CyberIcons.Public, contentDescription = null, tint = colors.emerald)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Peta Serangan Siber Dunia (SOC)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Simulasi Vektor Serangan Global + Data CVE Nyata",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyan
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingTelemetryDot(color = colors.crit)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LIVE RADAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.crit,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, mapStage.cyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_threat_command_1796900633948),
                contentDescription = "Visualisasi Peta Komando Serangan Siber Dunia",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                mapStage.voidBg.copy(alpha = 0.25f),
                                mapStage.voidBg.copy(alpha = 0.45f),
                                mapStage.voidBg.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                filteredArcs.forEachIndexed { idx, arc ->
                    val p0 = Offset(arc.source.xRatio * w, arc.source.yRatio * h)
                    val p2 = Offset(arc.target.xRatio * w, arc.target.yRatio * h)
                    val midX = (p0.x + p2.x) / 2f
                    val lift = (kotlin.math.abs(p2.x - p0.x) * 0.24f).coerceAtLeast(24f)
                    val p1 = Offset(midX, minOf(p0.y, p2.y) - lift)

                    val arcColor = when (arc.category) {
                        ThreatVectorCategory.DDOS -> mapStage.crit
                        ThreatVectorCategory.SSH_BRUTE -> mapStage.med
                        ThreatVectorCategory.WEB_SQLI -> mapStage.cyan
                        else -> mapStage.high
                    }

                    val path = Path().apply {
                        moveTo(p0.x, p0.y)
                        quadraticTo(p1.x, p1.y, p2.x, p2.y)
                    }
                    drawPath(
                        path = path,
                        color = arcColor.copy(alpha = 0.6f),
                        style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                    )

                    val t = (animPhase + idx * 0.19f) % 1f
                    val u = 1f - t
                    val px = u * u * p0.x + 2 * u * t * p1.x + t * t * p2.x
                    val py = u * u * p0.y + 2 * u * t * p1.y + t * t * p2.y
                    drawCircle(color = arcColor.copy(alpha = 0.35f), radius = 11f, center = Offset(px, py))
                    drawCircle(color = Color.White, radius = 4.2f, center = Offset(px, py))
                }

                cities.forEachIndexed { idx, node ->
                    val pos = Offset(node.xRatio * w, node.yRatio * h)
                    val ringRadius = 6f + ((animPhase + idx * 0.13f) % 1f) * 14f
                    val ringAlpha = 1f - ((animPhase + idx * 0.13f) % 1f)
                    drawCircle(
                        color = mapStage.emerald.copy(alpha = ringAlpha * 0.65f),
                        radius = ringRadius,
                        center = pos,
                        style = Stroke(width = 1.6f)
                    )
                    drawCircle(color = mapStage.emerald, radius = 4.5f, center = pos)
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(mapStage.voidBg.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Simulasi Aliran: ${filteredArcs.size} Vektor Aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = mapStage.emerald,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Node: JKT • SGP • TYO • FRA • IAD",
                    style = MaterialTheme.typography.labelSmall,
                    color = mapStage.cyan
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
            ThreatVectorCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.cyanDim,
                        selectedLabelColor = colors.cyan,
                        containerColor = colors.elevated,
                        labelColor = colors.textSecondary
                    ),
                    modifier = Modifier.testTag("threat_filter_${cat.name.lowercase()}")
                )
            }
        }

        if (filteredArcs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredArcs.forEach { arc ->
                    FilterChip(
                        selected = arc.id == highlightedArc?.id,
                        onClick = { selectedArcId = arc.id },
                        label = {
                            Text(
                                text = "${arc.source.name} → ${arc.target.name}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.emeraldDim,
                            selectedLabelColor = colors.emerald,
                            containerColor = colors.elevated,
                            labelColor = colors.textSecondary
                        )
                    )
                }
            }
        }

        highlightedArc?.let { arc ->
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.codeBg)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${arc.source.name} (${arc.source.country}) → ${arc.target.name} (${arc.target.country})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        SeverityBadge(arc.severity)
                    }
                    Text(
                        text = arc.protocolPort,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mudah Dipahami: ${arc.simpleNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.emerald
                    )
                    Text(
                        text = "Info SOC Pro: ${arc.proNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Katalog Kerentanan Siber Dunia (CISA KEV)",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                val isLive = liveCveFeed.any { it.isLiveFromFeed }
                Text(
                    text = if (isLive) "Sumber resmi CISA Live Feed • Wajib dipatch di server" else "Katalog Terkurasi KEV (siap offline)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLive) colors.emerald else colors.cyan
                )
            }
            IconButton(onClick = onRefreshFeed, modifier = Modifier.size(48.dp)) {
                if (isFeedLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.cyan, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Refresh, contentDescription = "Muat Ulang Feed CVE", tint = colors.cyan)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            liveCveFeed.take(4).forEach { cve ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.codeBg)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cve.cveId,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.high,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = cve.dateAdded,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                        Text(
                            text = "${cve.vendorProduct} — ${cve.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.cyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cve.shortSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = "Mitigasi: ${cve.mitigation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.emerald,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServerEduGuideCard(
    selectedLevel: EducationLevel,
    module: ServerEduModule,
    onSelectLevel: (EducationLevel) -> Unit,
    onRunSampleCommand: (String) -> Unit
) {
    val colors = CyberTheme.colors

    CyberCard(highlightColor = colors.cyan.copy(alpha = 0.52f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.Storage, contentDescription = null, tint = colors.cyan)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Materi IT Server (SD/MI – Kampus)",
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
                FilterChip(
                    selected = level == selectedLevel,
                    onClick = { onSelectLevel(level) },
                    label = { Text(level.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.cyanDim,
                        selectedLabelColor = colors.cyan,
                        containerColor = colors.elevated,
                        labelColor = colors.textSecondary
                    ),
                    modifier = Modifier.testTag("server_edu_${level.name.lowercase()}")
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = module.headline,
            style = MaterialTheme.typography.titleSmall,
            color = colors.cyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = module.analogySimple,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        module.points.forEachIndexed { idx, point ->
            Text(
                text = "${idx + 1}. $point",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            module.keyPorts.forEach { portInfo ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.elevated)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(portInfo, style = MaterialTheme.typography.labelSmall, color = colors.emerald)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onRunSampleCommand(module.sampleCommand) },
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.cyan,
                contentColor = colors.onAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(CyberIcons.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Coba Perintah '${module.sampleCommand}'", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RealServerHealthMonitorCard(
    targetHost: String,
    healthState: ScanUiState<ServerHealthReport>,
    onHostChanged: (String) -> Unit,
    onCheckHealth: (String?) -> Unit
) {
    val colors = CyberTheme.colors
    val samples = listOf("qwer.dev", "cloudflare.com", "github.com")

    CyberCard(highlightColor = colors.emerald.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(CyberIcons.HealthAndSafety, contentDescription = null, tint = colors.emerald)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Cek Kesehatan & Status HTTP Server Asli",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "Uji latensi nyata, HTTP/TLS, banner Server, SPF/DMARC & port layanan",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = targetHost,
            onValueChange = onHostChanged,
            label = { Text("Domain Server Berizin (cth: qwer.dev)") },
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
                .testTag("server_health_host_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            samples.forEach { s ->
                FilterChip(
                    selected = targetHost.trim().equals(s, true),
                    onClick = { onCheckHealth(s) },
                    label = { Text(s, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.emeraldDim,
                        selectedLabelColor = colors.emerald,
                        containerColor = colors.elevated,
                        labelColor = colors.textSecondary
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onCheckHealth(null) },
            enabled = healthState !is ScanUiState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.emerald,
                contentColor = colors.onAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_server_health_button")
        ) {
            if (healthState is ScanUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onAccent, strokeWidth = 2.dp)
            } else {
                Icon(CyberIcons.Dns, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cek Kesehatan Server", fontWeight = FontWeight.Bold)
            }
        }

        when (healthState) {
            is ScanUiState.Loading -> {
                Spacer(modifier = Modifier.height(10.dp))
                TacticalRadarSweep(
                    title = "Memeriksa Kesehatan Server ($targetHost)",
                    subtitle = "Menguji HTTP/TLS, DNS-over-HTTPS & probe port layanan…"
                )
            }
            is ScanUiState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = colors.crit)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(healthState.message, style = MaterialTheme.typography.bodyMedium, color = colors.crit)
                }
            }
            is ScanUiState.Success -> {
                val r = healthState.data
                val scoreColor = when {
                    r.score >= 85 -> colors.emerald
                    r.score >= 65 -> colors.med
                    else -> colors.crit
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.codeBg)
                        .border(1.dp, scoreColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${r.host} • HTTP ${r.httpStatus}",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${r.score}/100 (${r.latencyMs}ms)",
                                style = MaterialTheme.typography.labelMedium,
                                color = scoreColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = r.simpleVerdict,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scoreColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        r.proNotes.forEach { note ->
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            ScanUiState.Idle -> Unit
        }
    }
}

@Composable
fun LinuxFirewallTerminalCard(
    serverState: VirtualServerDefenseState,
    onExecuteCommand: (String) -> Unit
) {
    val colors = CyberTheme.colors
    var cmdInput by remember { mutableStateOf("") }
    val quickCmds = listOf(
        "help",
        "ss -tulpn",
        "ufw deny 23/tcp",
        "ufw enable",
        "chmod 600 .env",
        "server_tokens off",
        "fail2ban-client status",
        "clear"
    )

    CyberCard(highlightColor = colors.cyan.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(CyberIcons.Terminal, contentDescription = null, tint = colors.cyan)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Simulasi Terminal Linux & Firewall",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "root@qwer-server:~# • Selesaikan 4 lapis keamanan server (+150 XP)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald
                    )
                }
            }
            if (serverState.hardeningCompleted) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Server Aman", tint = colors.emerald)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DefenseFlagBadge("UFW Firewall", serverState.ufwActive)
            DefenseFlagBadge("Blokir Telnet 23", serverState.telnetBlocked)
            DefenseFlagBadge("chmod 600 .env", serverState.envProtected)
            DefenseFlagBadge("Nginx Tokens Off", serverState.nginxHidden)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickCmds.forEach { q ->
                FilterChip(
                    selected = false,
                    onClick = { onExecuteCommand(q) },
                    label = { Text(q, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = colors.elevated,
                        labelColor = colors.cyan
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.codeBg)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Column {
                serverState.terminalHistory.takeLast(12).forEach { line ->
                    val clr = when {
                        line.contains("[OK]") || line.contains("[MISSION_COMPLETE]") -> colors.emerald
                        line.contains("PERINGATAN") || line.contains("BAHAYA") -> colors.crit
                        line.startsWith("root@qwer-server") -> colors.cyan
                        else -> colors.textPrimary
                    }
                    Text(
                        text = line,
                        style = MaterialTheme.typography.labelSmall,
                        color = clr,
                        modifier = Modifier.padding(vertical = 1.5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = cmdInput,
                onValueChange = { cmdInput = it },
                label = { Text("Ketik perintah Linux (cth: ufw enable)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (cmdInput.isNotBlank()) {
                        onExecuteCommand(cmdInput)
                        cmdInput = ""
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.emerald,
                    unfocusedBorderColor = colors.border,
                    focusedLabelColor = colors.emerald,
                    unfocusedLabelColor = colors.textSecondary,
                    focusedTextColor = colors.emerald,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("server_terminal_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (cmdInput.isNotBlank()) {
                        onExecuteCommand(cmdInput)
                        cmdInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.emerald,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("server_terminal_send")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Jalankan Perintah")
            }
        }
    }
}

@Composable
private fun DefenseFlagBadge(label: String, active: Boolean) {
    val colors = CyberTheme.colors
    val bg = if (active) colors.emerald.copy(alpha = 0.16f) else colors.med.copy(alpha = 0.14f)
    val fg = if (active) colors.emerald else colors.med
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = if (active) Icons.Filled.CheckCircle else CyberIcons.Security,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$label: ${if (active) "AMAN" else "BELUM"}",
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}
