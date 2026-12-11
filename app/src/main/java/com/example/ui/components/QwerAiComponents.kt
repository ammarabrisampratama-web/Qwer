package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EducationLevel
import com.example.domain.model.QwerAiMessage
import com.example.domain.model.QwerAiRole
import com.example.domain.model.QwerAiStructuredBrief
import com.example.domain.model.QwerAiUiState
import com.example.domain.model.ScanUiState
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QwerAiWorkbenchSection(
    selectedLevel: EducationLevel,
    activeTargetHost: String,
    messages: List<QwerAiMessage>,
    inputText: String,
    attachedBitmap: Bitmap?,
    chatState: QwerAiUiState,
    briefTopicInput: String,
    briefState: ScanUiState<QwerAiStructuredBrief>,
    onInputChanged: (String) -> Unit,
    onAttachBitmap: (Bitmap?) -> Unit,
    onSendPrompt: (String?) -> Unit,
    onClearChat: () -> Unit,
    onBriefTopicChanged: (String) -> Unit,
    onGenerateBrief: (String?) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = decodeScaledBitmap(context, uri)
                onAttachBitmap(decoded)
            }
        }
    }

    val isChatBusy = chatState is QwerAiUiState.Loading || chatState is QwerAiUiState.Streaming
    val quickPrompts = listOf(
        "Cara kerja TLS/HTTPS" to "Jelaskan cara kerja HTTPS dan TLS dengan analogi sederhana serta contoh cek sertifikat.",
        "Hardening Nginx & UFW" to "Berikan checklist hardening Ubuntu Nginx + UFW + Fail2ban yang aman dan non-destruktif.",
        "Patch SQL Injection" to "Bagaimana cara menambal SQL Injection dengan parameterized query di Python dan SQL?",
        "Checklist OWASP API" to "Apa risiko utama OWASP API Security Top 10 (BOLA/IDOR, BFLA) dan cara mitigasi defensifnya?",
        "Audit $activeTargetHost" to "Bantu saya menyusun rencana audit keamanan pasif & checklist defensif berizin untuk domain $activeTargetHost."
    )

    val briefTopics = listOf(
        "Mitigasi XSS & CSP",
        "Hardening SSH Linux",
        "Keamanan JWT & OAuth",
        "OWASP LLM Top 10"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberCard(highlightColor = CyberCyan.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = CyberIcons.AutoAwesome,
                        contentDescription = "Qwer AI",
                        tint = CyberCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.qwer_ai_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${stringResource(R.string.qwer_ai_subtitle)} • Mode ${selectedLevel.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald
                        )
                    }
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("qwer_ai_clear_button")
                ) {
                    Icon(
                        imageVector = CyberIcons.DeleteSweep,
                        contentDescription = "Bersihkan percakapan Qwer AI",
                        tint = TextSecondary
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
                quickPrompts.forEachIndexed { idx, (label, prompt) ->
                    FilterChip(
                        selected = false,
                        enabled = !isChatBusy,
                        onClick = { onSendPrompt(prompt) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CarbonElevated,
                            labelColor = CyberCyan
                        ),
                        modifier = Modifier.testTag("qwer_ai_quick_prompt_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianVoid)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                messages.forEach { msg ->
                    val isUser = msg.role == QwerAiRole.USER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isUser) CyberEmerald.copy(alpha = 0.16f) else CarbonElevated
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isUser) CyberEmerald.copy(alpha = 0.45f) else CarbonBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isUser) "Anda" else "Qwer AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUser) CyberEmerald else CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!isUser) {
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(msg.text))
                                            onCopied("Jawaban Qwer AI")
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = CyberIcons.ContentCopy,
                                            contentDescription = "Salin jawaban Qwer AI",
                                            tint = TextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (msg.hasImage) {
                                Text(
                                    text = "[Lampiran Gambar Screenshot/Kode]",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                when (chatState) {
                    is QwerAiUiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonElevated)
                                .padding(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = CyberCyan,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Qwer AI sedang menganalisis permintaan Anda…",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }

                    is QwerAiUiState.Streaming -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonElevated)
                                .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PulsingTelemetryDot(color = CyberCyan)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Qwer AI • Menjawab…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = chatState.partialText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }

                    is QwerAiUiState.Error -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SeverityCritical.copy(alpha = 0.14f))
                                .border(1.dp, SeverityCritical.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Error Qwer AI",
                                tint = SeverityCritical,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = chatState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }

                    is QwerAiUiState.Idle,
                    is QwerAiUiState.Success -> Unit
                }
            }

            AnimatedVisibility(visible = attachedBitmap != null) {
                attachedBitmap?.let { bmp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CarbonElevated)
                            .border(1.dp, CyberCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Pratinjau gambar terlampir",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gambar siap dianalisis Qwer AI",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${bmp.width}×${bmp.height} px • Multimodal Vision",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { onAttachBitmap(null) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("qwer_ai_remove_image_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus lampiran gambar",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    enabled = !isChatBusy,
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CarbonElevated)
                        .testTag("qwer_ai_pick_image_button")
                ) {
                    Icon(
                        imageVector = CyberIcons.PhotoLibrary,
                        contentDescription = "Lampirkan screenshot atau foto kode",
                        tint = CyberCyan
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChanged,
                    enabled = !isChatBusy,
                    label = { Text(stringResource(R.string.qwer_ai_input_label)) },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSendPrompt(null) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CarbonBorder,
                        focusedLabelColor = CyberCyan,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = CyberCyan
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qwer_ai_input")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onSendPrompt(null) },
                    enabled = !isChatBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberEmerald,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("qwer_ai_send_button")
                ) {
                    Icon(
                        imageVector = CyberIcons.Send,
                        contentDescription = "Kirim pertanyaan ke Qwer AI",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        CyberCard(highlightColor = CyberEmerald.copy(alpha = 0.5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = CyberIcons.Terminal,
                    contentDescription = "Briefing Terstruktur",
                    tint = CyberEmerald
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.qwer_ai_brief_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Sintesis ringkasan risiko, langkah aksi & contoh kode/CLI aman sesuai jenjang ${selectedLevel.label}.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = briefTopicInput,
                onValueChange = onBriefTopicChanged,
                singleLine = true,
                label = { Text("Topik Audit / Hardening / Materi Siber") },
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
                    .testTag("qwer_ai_brief_topic_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                briefTopics.forEachIndexed { idx, topic ->
                    FilterChip(
                        selected = briefTopicInput.equals(topic, ignoreCase = true),
                        onClick = { onGenerateBrief(topic) },
                        label = { Text(topic, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberEmerald.copy(alpha = 0.22f),
                            selectedLabelColor = CyberEmerald
                        ),
                        modifier = Modifier.testTag("qwer_ai_brief_chip_$idx")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onGenerateBrief(null) },
                enabled = briefState !is ScanUiState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberEmerald,
                    contentColor = ObsidianVoid
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("qwer_ai_generate_brief_button")
            ) {
                if (briefState is ScanUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = ObsidianVoid,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyusun Briefing Terstruktur…", fontWeight = FontWeight.Bold)
                } else {
                    Text("Buat Briefing Terstruktur", fontWeight = FontWeight.Bold)
                }
            }

            when (briefState) {
                is ScanUiState.Idle -> Unit
                is ScanUiState.Loading -> Unit
                is ScanUiState.Error -> {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SeverityCritical.copy(alpha = 0.14f))
                            .border(1.dp, SeverityCritical.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Error Ringkasan AI",
                                tint = SeverityCritical,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = briefState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                        Button(
                            onClick = { onGenerateBrief(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberCyan,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("qwer_ai_retry_brief_button")
                        ) {
                            Text("Coba Susun Ulang", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is ScanUiState.Success -> {
                    val brief = briefState.data
                    val riskColor = when (brief.riskLevel.uppercase()) {
                        "KRITIS" -> SeverityCritical
                        "TINGGI" -> SeverityMedium
                        "SEDANG" -> CyberCyan
                        else -> CyberEmerald
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianVoid)
                            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = brief.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(riskColor.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = brief.riskLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = riskColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (brief.simpleSummary.isNotBlank()) {
                            Text(
                                text = brief.simpleSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (brief.actionSteps.isNotEmpty()) {
                            Text(
                                text = "Langkah Praktik & Mitigasi:",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                            brief.actionSteps.forEachIndexed { idx, step ->
                                Text(
                                    text = "${idx + 1}. $step",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                        if (brief.secureExample.isNotBlank()) {
                            CopyableMonoBlock(
                                label = "Contoh Konfigurasi / Kode Aman",
                                value = brief.secureExample,
                                onCopied = onCopied
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxSide / sampleSize > 1280) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext null

        val largest = maxOf(decoded.width, decoded.height)
        if (largest > 1280) {
            val scale = 1280f / largest.toFloat()
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        } else {
            decoded
        }
    } catch (_: Exception) {
        null
    }
}
