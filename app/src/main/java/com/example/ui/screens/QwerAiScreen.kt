package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.EducationLevel
import com.example.domain.model.QwerAiMessage
import com.example.domain.model.QwerAiStructuredBrief
import com.example.domain.model.QwerAiUiState
import com.example.domain.model.ScanUiState
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberIcons
import com.example.ui.components.PulsingTelemetryDot
import com.example.ui.components.QwerAiWorkbenchSection
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun QwerAiScreen(
    selectedLevel: EducationLevel,
    activeTargetHost: String,
    messages: List<QwerAiMessage>,
    inputText: String,
    attachedBitmap: Bitmap?,
    chatState: QwerAiUiState,
    briefTopicInput: String,
    briefState: ScanUiState<QwerAiStructuredBrief>,
    onSelectLevel: (EducationLevel) -> Unit,
    onInputChanged: (String) -> Unit,
    onAttachBitmap: (Bitmap?) -> Unit,
    onSendPrompt: (String?) -> Unit,
    onClearChat: () -> Unit,
    onBriefTopicChanged: (String) -> Unit,
    onGenerateBrief: (String?) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CyberCard(highlightColor = CyberCyan.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = CyberIcons.AutoAwesome,
                            contentDescription = "Qwer AI Core",
                            tint = CyberCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "QWER AI // CYBER INTELLIGENCE",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Asisten Siber, OSINT, IT Server, Coding Aman & Analisis Gambar",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PulsingTelemetryDot(color = CyberCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Sesuaikan gaya penjelasan AI sesuai jenjang Anda:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EducationLevel.entries.forEach { level ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { onSelectLevel(level) },
                            label = {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                                selectedLabelColor = CyberCyan
                            ),
                            modifier = Modifier.testTag("ai_screen_level_${level.name.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            QwerAiWorkbenchSection(
                selectedLevel = selectedLevel,
                activeTargetHost = activeTargetHost,
                messages = messages,
                inputText = inputText,
                attachedBitmap = attachedBitmap,
                chatState = chatState,
                briefTopicInput = briefTopicInput,
                briefState = briefState,
                onInputChanged = onInputChanged,
                onAttachBitmap = onAttachBitmap,
                onSendPrompt = onSendPrompt,
                onClearChat = onClearChat,
                onBriefTopicChanged = onBriefTopicChanged,
                onGenerateBrief = onGenerateBrief,
                onCopied = onCopied
            )
        }
    }
}
