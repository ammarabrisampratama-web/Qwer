package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.HackerReelEpisode
import com.example.domain.model.ReelVisualMode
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
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HackerReelsFeedSection(
    reels: List<HackerReelEpisode>,
    onPracticeLesson: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (reels.isEmpty()) return

    var speedFactor by remember { mutableFloatStateOf(1f) }
    var simpleMode by remember { mutableStateOf(true) }
    var fullScreenOpen by remember { mutableStateOf(false) }
    val likedMap = remember { mutableStateMapOf<String, Boolean>() }
    val savedMap = remember { mutableStateMapOf<String, Boolean>() }

    val pagerState = rememberPagerState(pageCount = { reels.size })
    val scope = rememberCoroutineScope()

    CyberCard(
        modifier = modifier,
        highlightColor = CyberEmerald.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🎬 Reels Edukasi Hacking (Swipe 60fps)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Geser atas/bawah seperti TikTok — simulasi visual aman & halus",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }
            IconButton(
                onClick = { fullScreenOpen = true },
                modifier = Modifier.testTag("open_fullscreen_reels_button")
            ) {
                Icon(CyberIcons.Fullscreen, contentDescription = "Layar Penuh Reels", tint = CyberEmerald)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Speed & Language Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(0.5f to "Halus 0.5x", 1f to "1x", 2f to "2x").forEach { (spd, lbl) ->
                FilterChip(
                    selected = speedFactor == spd,
                    onClick = { speedFactor = spd },
                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                        selectedLabelColor = CyberCyan
                    )
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            FilterChip(
                selected = simpleMode,
                onClick = { simpleMode = !simpleMode },
                label = { Text(if (simpleMode) "🐣 SD–SMP" else "⚡ SOC Pro", style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberEmerald.copy(alpha = 0.22f),
                    selectedLabelColor = CyberEmerald
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianVoid)
                .border(1.2.dp, CyberEmerald.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("hacker_reels_pager")
            ) { pageIndex ->
                val episode = reels[pageIndex]
                val isActive = pagerState.currentPage == pageIndex
                HackerReelSlideCard(
                    episode = episode,
                    isActive = isActive,
                    simpleMode = simpleMode,
                    speedFactor = speedFactor,
                    liked = likedMap[episode.id] == true,
                    saved = savedMap[episode.id] == true,
                    pageIndex = pageIndex,
                    totalPages = reels.size,
                    onToggleLike = { likedMap[episode.id] = !(likedMap[episode.id] == true) },
                    onToggleSave = { savedMap[episode.id] = !(savedMap[episode.id] == true) },
                    onNext = {
                        scope.launch {
                            val next = (pageIndex + 1) % reels.size
                            pagerState.animateScrollToPage(next, animationSpec = tween(460, easing = FastOutSlowInEasing))
                        }
                    },
                    onPrev = {
                        scope.launch {
                            val prev = if (pageIndex == 0) reels.size - 1 else pageIndex - 1
                            pagerState.animateScrollToPage(prev, animationSpec = tween(460, easing = FastOutSlowInEasing))
                        }
                    },
                    onPractice = { onPracticeLesson(episode.practiceLessonId) }
                )
            }
        }
    }

    if (fullScreenOpen) {
        Dialog(
            onDismissRequest = { fullScreenOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val modalPager = rememberPagerState(initialPage = pagerState.currentPage, pageCount = { reels.size })
            val modalScope = rememberCoroutineScope()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF03060C))
                    .padding(12.dp)
            ) {
                VerticalPager(
                    state = modalPager,
                    modifier = Modifier.fillMaxSize()
                ) { idx ->
                    val episode = reels[idx]
                    HackerReelSlideCard(
                        episode = episode,
                        isActive = modalPager.currentPage == idx,
                        simpleMode = simpleMode,
                        speedFactor = speedFactor,
                        liked = likedMap[episode.id] == true,
                        saved = savedMap[episode.id] == true,
                        pageIndex = idx,
                        totalPages = reels.size,
                        onToggleLike = { likedMap[episode.id] = !(likedMap[episode.id] == true) },
                        onToggleSave = { savedMap[episode.id] = !(savedMap[episode.id] == true) },
                        onNext = {
                            modalScope.launch {
                                modalPager.animateScrollToPage((idx + 1) % reels.size, animationSpec = tween(460, easing = FastOutSlowInEasing))
                            }
                        },
                        onPrev = {
                            modalScope.launch {
                                val prev = if (idx == 0) reels.size - 1 else idx - 1
                                modalPager.animateScrollToPage(prev, animationSpec = tween(460, easing = FastOutSlowInEasing))
                            }
                        },
                        onPractice = {
                            fullScreenOpen = false
                            onPracticeLesson(episode.practiceLessonId)
                        }
                    )
                }
                IconButton(
                    onClick = { fullScreenOpen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.85f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup Reels", tint = SeverityCritical)
                }
            }
        }
    }
}

@Composable
private fun HackerReelSlideCard(
    episode: HackerReelEpisode,
    isActive: Boolean,
    simpleMode: Boolean,
    speedFactor: Float,
    liked: Boolean,
    saved: Boolean,
    pageIndex: Int,
    totalPages: Int,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPractice: () -> Unit
) {
    var replaySeed by remember(episode.id) { mutableIntStateOf(0) }
    var visibleChars by remember(episode.id, replaySeed, isActive) { mutableIntStateOf(0) }
    val script = episode.terminalScript

    // 60fps time-based interpolation via withFrameNanos for ultra-smooth character flow
    LaunchedEffect(episode.id, replaySeed, isActive, speedFactor) {
        if (!isActive) return@LaunchedEffect
        visibleChars = 0
        val charsPerSecond = 44f * speedFactor
        val startNanos = withFrameNanos { it }
        while (visibleChars < script.length) {
            val now = withFrameNanos { it }
            val elapsedSec = (now - startNanos) / 1_000_000_000f
            visibleChars = (elapsedSec * charsPerSecond).toInt().coerceIn(0, script.length)
        }
    }

    val infinite = rememberInfiniteTransition(label = "reel_smooth_${episode.id}")
    val cursorAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_pulse"
    )

    val rawProgress = if (script.isEmpty()) 1f else visibleChars.toFloat() / script.length.toFloat()
    val smoothProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "reel_progress"
    )
    val likeScale by animateFloatAsState(
        targetValue = if (liked) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "like_bounce"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF040811), Color(0xFF07111F), Color(0xFF040811))
                )
            )
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Creator & Episode HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingTelemetryDot(color = CyberEmerald)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${episode.creatorHandle} • ${episode.badgeTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${pageIndex + 1}/$totalPages",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 60fps Animated Visual Defense Stage
            HackerReelVisualCanvas(
                mode = episode.visualMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CyberCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Main Content Row: Terminal + TikTok Action Rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Left 82%: Live 60fps Terminal + Hook Caption
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF03060B))
                            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        val typed = script.substring(0, visibleChars)
                        val cursorText = if (visibleChars < script.length && cursorAlpha > 0.45f) " █" else ""
                        Text(
                            text = highlightCyberCode(typed + cursorText),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = episode.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    AnimatedContent(
                        targetState = simpleMode,
                        transitionSpec = {
                            fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                        },
                        label = "caption_mode"
                    ) { isSimple ->
                        Text(
                            text = if (isSimple) "🐣 ${episode.captionSimple}" else "⚡ ${episode.captionPro}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onPractice,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberEmerald,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Praktik Kode", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Right TikTok Action Rail
                Column(
                    modifier = Modifier
                        .width(52.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleLike() }
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Suka",
                            tint = if (liked) SeverityCritical else TextPrimary,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(likeScale)
                        )
                        val count = episode.defaultLikes + (if (liked) 1 else 0)
                        Text(
                            text = "${count / 1000}.${(count % 1000) / 100}K",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    IconButton(onClick = onToggleSave, modifier = Modifier.size(38.dp)) {
                        Icon(
                            imageVector = if (saved) CyberIcons.Bookmark else CyberIcons.BookmarkBorder,
                            contentDescription = "Simpan",
                            tint = if (saved) SeverityMedium else TextPrimary
                        )
                    }

                    IconButton(onClick = { replaySeed++ }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Putar Ulang", tint = CyberCyan)
                    }

                    IconButton(onClick = onPrev, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Sebelumnya", tint = TextSecondary)
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Berikutnya", tint = CyberEmerald)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { smoothProgress },
                color = CyberEmerald,
                trackColor = CarbonElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun HackerReelVisualCanvas(
    mode: ReelVisualMode,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "reel_canvas_${mode.name}")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "linear_t"
    )
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_t"
    )

    Box(
        modifier = modifier.background(
            Brush.horizontalGradient(
                listOf(Color(0xFF040914), Color(0xFF0A1628), Color(0xFF040914))
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h / 2f

            // Subtle smooth grid lines
            val gridStep = 36f
            var gx = (t * gridStep) % gridStep
            while (gx < w) {
                drawLine(Color(0x1638BDF8), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += gridStep
            }

            when (mode) {
                ReelVisualMode.PASSWORD_CRACK -> {
                    // Weak lane cracking quickly vs Strong locked lane
                    drawRoundRect(
                        color = SeverityCritical.copy(alpha = 0.25f),
                        topLeft = Offset(18f, h * 0.16f),
                        size = Size((w - 36f) * t, h * 0.24f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = CyberEmerald.copy(alpha = 0.22f + 0.15f * breath),
                        topLeft = Offset(18f, h * 0.56f),
                        size = Size(w - 36f, h * 0.26f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2.5f)
                    )
                    val shieldX = 28f + (w - 56f) * (0.15f + 0.12f * breath)
                    drawCircle(CyberEmerald, radius = 9f, center = Offset(shieldX, h * 0.69f))
                }
                ReelVisualMode.SQL_INJECTION, ReelVisualMode.XSS_BLOCK -> {
                    // Smooth incoming payload deflected by emerald Forcefield
                    val shieldX = w * 0.68f
                    val laserX = (t * shieldX * 1.15f).coerceAtMost(shieldX - 10f)
                    drawLine(
                        color = SeverityCritical,
                        start = Offset(20f, cy),
                        end = Offset(laserX, cy),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(SeverityCritical, radius = 6f, center = Offset(laserX, cy))
                    // Curved emerald shield arc
                    drawArc(
                        color = CyberEmerald,
                        startAngle = 115f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(shieldX - 24f, h * 0.12f),
                        size = Size(48f, h * 0.76f),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = CyberEmerald.copy(alpha = 0.2f * breath),
                        radius = 22f + 8f * breath,
                        center = Offset(shieldX + 18f, cy)
                    )
                }
                ReelVisualMode.PACKET_TLS -> {
                    // Two parallel streams: red plaintext leaked, emerald TLS tunnel protected
                    drawLine(SeverityCritical.copy(alpha = 0.35f), Offset(20f, h * 0.3f), Offset(w - 20f, h * 0.3f), 2f)
                    drawLine(CyberEmerald.copy(alpha = 0.45f), Offset(20f, h * 0.72f), Offset(w - 20f, h * 0.72f), 3f)
                    for (i in 0..3) {
                        val phase = (t + i * 0.25f) % 1f
                        val x = 20f + (w - 40f) * phase
                        drawCircle(SeverityCritical, radius = 5.5f, center = Offset(x, h * 0.3f))
                        drawCircle(CyberEmerald, radius = 6.5f, center = Offset(x, h * 0.72f))
                    }
                }
                ReelVisualMode.PORT_SCAN -> {
                    // Smooth rotating radar sweep on left + 3 port nodes on right
                    val rc = Offset(w * 0.28f, cy)
                    val rr = (h * 0.38f)
                    drawCircle(CyberCyan.copy(alpha = 0.3f), rr, rc, style = Stroke(1.8f))
                    drawCircle(CyberCyan.copy(alpha = 0.2f), rr * 0.55f, rc, style = Stroke(1.2f))
                    val angle = t * 2f * PI.toFloat()
                    drawLine(CyberEmerald, rc, Offset(rc.x + cos(angle) * rr, rc.y + sin(angle) * rr), 3f, StrokeCap.Round)
                    listOf(0.24f to CyberEmerald, 0.5f to SeverityMedium, 0.76f to SeverityCritical).forEach { (yr, clr) ->
                        drawCircle(clr.copy(alpha = 0.35f + 0.45f * breath), 7f, Offset(w * 0.74f, h * yr))
                    }
                }
                ReelVisualMode.PHISHING_SCAN -> {
                    // Laser inspection bar sweeping smoothly back and forth
                    val lx = 24f + (w - 48f) * breath
                    drawRoundRect(
                        color = CyberCyan.copy(alpha = 0.16f),
                        topLeft = Offset(24f, h * 0.28f),
                        size = Size(w - 48f, h * 0.44f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 1.8f)
                    )
                    drawLine(
                        color = SeverityCritical,
                        start = Offset(lx, h * 0.15f),
                        end = Offset(lx, h * 0.85f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(CyberIcons.Security, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = when (mode) {
                    ReelVisualMode.PASSWORD_CRACK -> "BRUTE-FORCE VS 12-CHAR HASH"
                    ReelVisualMode.SQL_INJECTION -> "SQL INJECTION VS SHIELD (?)"
                    ReelVisualMode.PACKET_TLS -> "HTTP POLOS VS TLS 1.3"
                    ReelVisualMode.PORT_SCAN -> "RADAR PORT & FIREWALL UFW"
                    ReelVisualMode.PHISHING_SCAN -> "LASER SCAN TYPOSQUATTING"
                    ReelVisualMode.XSS_BLOCK -> "XSS PAYLOAD VS TEXTCONTENT"
                },
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
