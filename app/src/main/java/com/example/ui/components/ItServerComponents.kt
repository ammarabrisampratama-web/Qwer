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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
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
import com.example.domain.model.Severity
import com.example.domain.model.ThreatVectorCategory
import com.example.domain.model.VirtualServerDefenseState
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SeverityCritical
import com.example.ui.theme.SeverityHigh
import com.example.ui.theme.SeverityMedium
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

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

    CyberCard(highlightColor = CyberEmerald.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Public, contentDescription = null, tint = CyberEmerald)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Peta Serangan Siber Dunia (SOC)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Simulasi Vektor Serangan Global + Data CVE Nyata",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulsingTelemetryDot(color = SeverityCritical)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LIVE RADAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = SeverityCritical,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Top-Tier Holographic World Threat Map Canvas over generated SOC artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, CyberCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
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
                                ObsidianVoid.copy(alpha = 0.25f),
                                ObsidianVoid.copy(alpha = 0.45f),
                                ObsidianVoid.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw animated quadratic Bezier attack arcs + moving glowing pulse packet
                filteredArcs.forEachIndexed { idx, arc ->
                    val p0 = Offset(arc.source.xRatio * w, arc.source.yRatio * h)
                    val p2 = Offset(arc.target.xRatio * w, arc.target.yRatio * h)
                    val midX = (p0.x + p2.x) / 2f
                    val lift = (kotlin.math.abs(p2.x - p0.x) * 0.24f).coerceAtLeast(24f)
                    val p1 = Offset(midX, minOf(p0.y, p2.y) - lift)

                    val arcColor = when (arc.category) {
                        ThreatVectorCategory.DDOS -> SeverityCritical
                        ThreatVectorCategory.SSH_BRUTE -> SeverityMedium
                        ThreatVectorCategory.WEB_SQLI -> CyberCyan
                        else -> Color(0xFFFF7B54)
                    }

                    val path = Path().apply {
                        moveTo(p0.x, p0.y)
                        quadraticTo(p1.x, p1.y, p2.x, p2.y)
                    }
                    drawPath(
                        path = path,
                        color = arcColor.copy(alpha = 0.55f),
                        style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                    )

                    val t = (animPhase + idx * 0.19f) % 1f
                    val u = 1f - t
                    val px = u * u * p0.x + 2 * u * t * p1.x + t * t * p2.x
                    val py = u * u * p0.y + 2 * u * t * p1.y + t * t * p2.y
                    drawCircle(color = arcColor.copy(alpha = 0.35f), radius = 11f, center = Offset(px, py))
                    drawCircle(color = Color.White, radius = 4.2f, center = Offset(px, py))
                }

                // Draw pulsing global city SOC nodes
                cities.forEachIndexed { idx, node ->
                    val pos = Offset(node.xRatio * w, node.yRatio * h)
                    val ringRadius = 6f + ((animPhase + idx * 0.13f) % 1f) * 14f
                    val ringAlpha = 1f - ((animPhase + idx * 0.13f) % 1f)
                    drawCircle(
                        color = CyberEmerald.copy(alpha = ringAlpha * 0.65f),
                        radius = ringRadius,
                        center = pos,
                        style = Stroke(width = 1.6f)
                    )
                    drawCircle(color = CyberEmerald, radius = 4.5f, center = pos)
                }
            }

            // Bottom telemetry overlay strip inside map
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(ObsidianVoid.copy(alpha = 0.82f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Simulasi Aliran: ${filteredArcs.size} Vektor Aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberEmerald,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Node: JKT • SGP • TYO • FRA • IAD",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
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
                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                        selectedLabelColor = CyberCyan
                    ),
                    modifier = Modifier.testTag("threat_filter_${cat.name.lowercase()}")
                )
            }
        }

        // Interactive route selector & Kid-Friendly + Pro Explainer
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
                            selectedContainerColor = CyberEmerald.copy(alpha = 0.2f),
                            selectedLabelColor = CyberEmerald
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
                    .background(ObsidianVoid)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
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
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        SeverityBadge(arc.severity)
                    }
                    Text(
                        text = arc.protocolPort,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "🐣 Mudah Dipahami: ${arc.simpleNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberEmerald
                    )
                    Text(
                        text = "⚡ Info SOC Pro: ${arc.proNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Real CISA KEV Global Vulnerability Feed
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Katalog Kerentanan Siber Dunia (CISA KEV)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                val isLive = liveCveFeed.any { it.isLiveFromFeed }
                Text(
                    text = if (isLive) "Sumber resmi CISA Live Feed • Wajib dipatch di server" else "Katalog Terkurasi KEV (siap offline)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLive) CyberEmerald else CyberCyan
                )
            }
            IconButton(onClick = onRefreshFeed, modifier = Modifier.size(48.dp)) {
                if (isFeedLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CyberCyan, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Refresh, contentDescription = "Muat Ulang Feed CVE", tint = CyberCyan)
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
                        .background(ObsidianVoid)
                        .border(1.dp, CarbonBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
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
                                color = SeverityHigh,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = cve.dateAdded,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = "${cve.vendorProduct} — ${cve.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cve.shortSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            text = "🛡️ Mitigasi: ${cve.mitigation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                            modifier = Modifier.padding(top = 3.dp)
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
    CyberCard(highlightColor = CyberCyan.copy(alpha = 0.52f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Storage, contentDescription = null, tint = CyberCyan)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Materi IT Server (SD/MI – Kampus)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${selectedLevel.label} • ${selectedLevel.badge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberEmerald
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
                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                        selectedLabelColor = CyberCyan
                    ),
                    modifier = Modifier.testTag("server_edu_${level.name.lowercase()}")
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = module.headline,
            style = MaterialTheme.typography.titleSmall,
            color = CyberCyan,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "🐣 ${module.analogySimple}",
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        module.points.forEachIndexed { idx, point ->
            Text(
                text = "${idx + 1}. $point",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(vertical = 2.dp)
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
                        .background(CarbonElevated)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(portInfo, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onRunSampleCommand(module.sampleCommand) },
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberCyan,
                contentColor = ObsidianVoid
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Filled.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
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
    val samples = listOf("qwer.dev", "cloudflare.com", "github.com")

    CyberCard(highlightColor = CyberEmerald.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = CyberEmerald)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Cek Kesehatan & Status HTTP Server Asli",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Uji latensi nyata, HTTP/TLS, banner Server, SPF/DMARC & port layanan",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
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
                focusedBorderColor = CyberEmerald,
                unfocusedBorderColor = CarbonBorder,
                focusedLabelColor = CyberEmerald,
                unfocusedLabelColor = TextSecondary,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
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
                        selectedContainerColor = CyberEmerald.copy(alpha = 0.2f),
                        selectedLabelColor = CyberEmerald
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onCheckHealth(null) },
            enabled = healthState !is ScanUiState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberEmerald,
                contentColor = ObsidianVoid
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_server_health_button")
        ) {
            if (healthState is ScanUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ObsidianVoid, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.Dns, contentDescription = null, modifier = Modifier.size(18.dp))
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
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = SeverityCritical)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(healthState.message, style = MaterialTheme.typography.bodySmall, color = SeverityCritical)
                }
            }
            is ScanUiState.Success -> {
                val r = healthState.data
                val scoreColor = when {
                    r.score >= 85 -> CyberEmerald
                    r.score >= 65 -> SeverityMedium
                    else -> SeverityCritical
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianVoid)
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
                                color = TextPrimary,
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
                            text = "🐣 ${r.simpleVerdict}",
                            style = MaterialTheme.typography.bodySmall,
                            color = scoreColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        r.proNotes.forEach { note ->
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = 1.5.dp)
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

    CyberCard(highlightColor = CyberCyan.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Terminal, contentDescription = null, tint = CyberCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Simulasi Terminal Linux & Firewall",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "root@qwer-server:~# • Selesaikan 4 lapis keamanan server (+150 XP)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald
                    )
                }
            }
            if (serverState.hardeningCompleted) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Server Aman", tint = CyberEmerald)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4 Defense Indicators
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

        // Quick-tap SysAdmin Command Chips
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
                        containerColor = CarbonElevated,
                        labelColor = CyberCyan
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Terminal Log Screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianVoid)
                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Column {
                serverState.terminalHistory.takeLast(12).forEach { line ->
                    val clr = when {
                        line.contains("[OK]") || line.contains("[MISSION_COMPLETE]") -> CyberEmerald
                        line.contains("PERINGATAN") || line.contains("BAHAYA") -> SeverityCritical
                        line.startsWith("root@qwer-server") -> CyberCyan
                        else -> TextPrimary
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
                    focusedBorderColor = CyberEmerald,
                    unfocusedBorderColor = CarbonBorder,
                    focusedLabelColor = CyberEmerald,
                    unfocusedLabelColor = TextSecondary,
                    focusedTextColor = CyberEmerald,
                    unfocusedTextColor = TextPrimary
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
                    containerColor = CyberEmerald,
                    contentColor = ObsidianVoid
                ),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("server_terminal_send")
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Jalankan Perintah")
            }
        }
    }
}

@Composable
private fun DefenseFlagBadge(label: String, active: Boolean) {
    val bg = if (active) CyberEmerald.copy(alpha = 0.16f) else SeverityMedium.copy(alpha = 0.14f)
    val fg = if (active) CyberEmerald else SeverityMedium
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = if (active) Icons.Filled.CheckCircle else Icons.Filled.Security,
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
