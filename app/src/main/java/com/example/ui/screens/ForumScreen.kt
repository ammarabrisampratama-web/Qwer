package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.QwerAiService
import com.example.data.forum.ForumRepository
import com.example.domain.model.ForumAiTriageResult
import com.example.domain.model.ForumCategory
import com.example.domain.model.ForumSeverity
import com.example.domain.model.IntelReply
import com.example.domain.model.IntelThread
import com.example.domain.model.ScanUiState
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOutGoogleSession
import com.example.ui.components.CopyableMonoBlock
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberIcons
import com.example.ui.components.PulsingTelemetryDot
import com.example.ui.theme.CyberTheme
import com.example.ui.viewmodel.ForumViewModel
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ForumRoute(
    snackbarHostState: SnackbarHostState,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(context) { err -> authError = err }
        }
    }

    val user = currentUser
    if (user == null) {
        ForumAuthGateScreen(
            errorMessage = authError,
            onSignInSuccess = { authError = null },
            onSignInError = { err -> authError = err },
            modifier = modifier
        )
    } else {
        key(user.uid) {
            val appContext = context.applicationContext
            val forumViewModel: ForumViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        ForumViewModel(
                            repository = ForumRepository(appContext),
                            aiService = QwerAiService(),
                            currentUserId = user.uid
                        )
                    }
                }
            )

            LaunchedEffect(forumViewModel) {
                forumViewModel.snackbarEvents.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            ForumScreen(
                viewModel = forumViewModel,
                onSignOut = {
                    scope.launch {
                        signOutGoogleSession(context, auth)
                    }
                },
                onCopied = onCopied,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun ForumAuthGateScreen(
    errorMessage: String?,
    onSignInSuccess: () -> Unit,
    onSignInError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CyberCard(highlightColor = colors.emerald.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = CyberIcons.Forum,
                            contentDescription = "Forum Intel",
                            tint = colors.emerald,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DARKNODE // FORUM INTEL ETIS",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Node OSINT, CVE Watch, Bug Bounty & Triage AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyan
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Terkunci sebelum masuk",
                        tint = colors.emerald,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ruang kolaborasi peneliti keamanan siber bergaya terminal bawah tanah. Kumpulkan intelijen ancaman, temuan OSINT, catatan CVE, dan ringkas setiap diskusi secara instan menggunakan Qwer AI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.codeBg)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "> PROTOKOL ETIKA NODE (RULES OF ENGAGEMENT):",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Khusus riset etis, OSINT, CTF, Bug Bounty & Blue Team.\n• Dilarang menyebarkan malware aktif, data curian/doxxing, atau akses tanpa izin.\n• Identitas publik memakai Alias Peneliti (email Google tidak dipublikasikan).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                GoogleSignInButton(
                    onSuccess = onSignInSuccess,
                    onError = onSignInError
                )
                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.crit.copy(alpha = 0.14f))
                            .border(1.dp, colors.crit.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Error masuk",
                            tint = colors.crit,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumScreen(
    viewModel: ForumViewModel,
    onSignOut: () -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    val userAlias by viewModel.userAlias.collectAsStateWithLifecycle()
    val threads by viewModel.filteredThreads.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedThread by viewModel.selectedThread.collectAsStateWithLifecycle()
    val replies by viewModel.replies.collectAsStateWithLifecycle()
    val aiTriageMap by viewModel.aiTriageMap.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val forumError by viewModel.forumError.collectAsStateWithLifecycle()

    var showComposerDialog by remember { mutableStateOf(false) }
    var showAliasDialog by remember { mutableStateOf(false) }

    val activeAlias = userAlias?.alias?.takeIf { it.isNotBlank() }
        ?: "node_${viewModel.currentUserId.take(6)}"

    val currentDetail = selectedThread
    if (currentDetail != null) {
        BackHandler { viewModel.closeThread() }
        ForumThreadDetailView(
            thread = currentDetail,
            replies = replies,
            currentUserId = viewModel.currentUserId,
            aiState = aiTriageMap[currentDetail.id] ?: ScanUiState.Idle,
            isSubmitting = isSubmitting,
            onBack = viewModel::closeThread,
            onAnalyzeWithAi = { viewModel.analyzeThreadWithAi(currentDetail) },
            onDeleteThread = { viewModel.deleteThread(currentDetail.id) },
            onSendReply = { body, clear ->
                viewModel.postReply(currentDetail.id, body, onDone = clear)
            },
            onDeleteReply = { replyId -> viewModel.deleteReply(currentDetail.id, replyId) },
            onCopied = onCopied,
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CyberCard(highlightColor = colors.emerald.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PulsingTelemetryDot(color = colors.emerald)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DARKNODE // INTEL COLLECTIVE",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Node aktif: @$activeAlias • ${userAlias?.specialty?.ifBlank { "OSINT & AppSec" } ?: "OSINT & AppSec"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showAliasDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("forum_edit_alias_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Ubah Alias Hacker",
                                    tint = colors.cyan
                                )
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("forum_signout_button")
                            ) {
                                Icon(
                                    imageVector = CyberIcons.Logout,
                                    contentDescription = "Keluar dari Forum",
                                    tint = colors.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Forum kolektif peneliti keamanan etis: berbagi informasi OSINT, CVE watch, bug bounty, dan ringkasan AI.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showComposerDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.emerald,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("forum_new_intel_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Posting Intel Baru", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showAliasDialog = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("forum_alias_pill")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = colors.cyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Alias", color = colors.cyan)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Cari intel",
                            tint = colors.cyan
                        )
                    },
                    label = { Text("Cari CVE, OSINT, domain riset, atau alias…") },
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
                        .testTag("forum_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("ALL NODES", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.emeraldDim,
                            selectedLabelColor = colors.emerald
                        ),
                        modifier = Modifier.testTag("forum_cat_all")
                    )
                    ForumCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat.nodeTag, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.cyanDim,
                                selectedLabelColor = colors.cyan
                            ),
                            modifier = Modifier.testTag("forum_cat_${cat.wireValue.lowercase()}")
                        )
                    }
                }
            }

            if (!forumError.isNullOrBlank()) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.crit.copy(alpha = 0.14f))
                            .border(1.dp, colors.crit.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Peringatan Forum",
                            tint = colors.crit
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = forumError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::clearForumError) {
                            Text("Tutup", color = colors.cyan)
                        }
                    }
                }
            }

            if (threads.isEmpty()) {
                item {
                    CyberCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = CyberIcons.Terminal,
                                contentDescription = null,
                                tint = colors.cyan,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Node Intel Masih Kosong",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Jadilah peneliti pertama yang membagikan ringkasan OSINT, catatan CVE, atau tips Bug Bounty etis. Setiap thread bisa langsung diringkas dengan Qwer AI.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { showComposerDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.cyan,
                                    contentColor = colors.onAccent
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Tulis Intel Pertama", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(threads, key = { it.id }) { thread ->
                    IntelThreadCard(
                        thread = thread,
                        isAuthor = thread.authorUid == viewModel.currentUserId,
                        aiState = aiTriageMap[thread.id],
                        onOpen = { viewModel.openThread(thread.id) },
                        onAnalyzeWithAi = { viewModel.analyzeThreadWithAi(thread) },
                        onDelete = { viewModel.deleteThread(thread.id) },
                        onCopied = onCopied
                    )
                }
            }
        }
    }

    if (showComposerDialog) {
        NewIntelDialog(
            isSubmitting = isSubmitting,
            onDismiss = { showComposerDialog = false },
            onSubmit = { cat, sev, title, indicator, body ->
                viewModel.publishIntelThread(
                    category = cat,
                    severity = sev,
                    title = title,
                    targetIndicator = indicator,
                    body = body,
                    onDone = { showComposerDialog = false }
                )
            }
        )
    }

    if (showAliasDialog) {
        EditAliasDialog(
            initialAlias = userAlias?.alias ?: activeAlias,
            initialSpecialty = userAlias?.specialty ?: "OSINT & AppSec",
            isSubmitting = isSubmitting,
            onDismiss = { showAliasDialog = false },
            onSave = { alias, spec ->
                viewModel.saveAliasProfile(alias, spec) { showAliasDialog = false }
            }
        )
    }
}

@Composable
private fun IntelThreadCard(
    thread: IntelThread,
    isAuthor: Boolean,
    aiState: ScanUiState<ForumAiTriageResult>?,
    onOpen: () -> Unit,
    onAnalyzeWithAi: () -> Unit,
    onDelete: () -> Unit,
    onCopied: (String) -> Unit
) {
    val colors = CyberTheme.colors
    val cat = ForumCategory.fromWire(thread.category)
    val sev = ForumSeverity.fromWire(thread.severity)
    val sevColor = severityColor(sev)

    CyberCard(
        highlightColor = sevColor.copy(alpha = 0.45f),
        modifier = Modifier
            .clickable(onClick = onOpen)
            .testTag("forum_thread_card_${thread.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.cyanDim)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = cat.nodeTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyan,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(sevColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = sev.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = sevColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (isAuthor) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Hapus thread intel",
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = thread.title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "@${thread.authorAlias} • ${formatTimestamp(thread.createdAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.emerald,
            fontFamily = FontFamily.Monospace
        )
        if (thread.targetIndicator.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "IOC/Scope: ${thread.targetIndicator}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.cyan,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = thread.body,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = CyberIcons.Forum,
                    contentDescription = null,
                    tint = colors.emerald,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Buka Diskusi", color = colors.emerald)
            }
            Button(
                onClick = onAnalyzeWithAi,
                enabled = aiState !is ScanUiState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.cyan,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("forum_ai_triage_btn_${thread.id}")
            ) {
                if (aiState is ScanUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = colors.onAccent,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Triage AI…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = CyberIcons.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Analisa AI", fontWeight = FontWeight.Bold)
                }
            }
        }

        AnimatedVisibility(visible = aiState != null && aiState !is ScanUiState.Idle && aiState !is ScanUiState.Loading) {
            aiState?.let { state ->
                Spacer(modifier = Modifier.height(10.dp))
                ForumAiTriageCard(state = state, onCopied = onCopied)
            }
        }
    }
}

@Composable
private fun ForumThreadDetailView(
    thread: IntelThread,
    replies: List<IntelReply>,
    currentUserId: String,
    aiState: ScanUiState<ForumAiTriageResult>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onAnalyzeWithAi: () -> Unit,
    onDeleteThread: () -> Unit,
    onSendReply: (String, () -> Unit) -> Unit,
    onDeleteReply: (String) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CyberTheme.colors
    var replyDraft by remember { mutableStateOf("") }
    val cat = ForumCategory.fromWire(thread.category)
    val sev = ForumSeverity.fromWire(thread.severity)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("forum_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke daftar forum",
                        tint = colors.cyan
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kembali ke Feed", color = colors.cyan)
                }
                if (thread.authorUid == currentUserId) {
                    IconButton(
                        onClick = onDeleteThread,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Hapus thread",
                            tint = colors.crit
                        )
                    }
                }
            }
        }

        item {
            CyberCard(highlightColor = severityColor(sev).copy(alpha = 0.6f)) {
                Text(
                    text = "${cat.nodeTag} • ${sev.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = severityColor(sev),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = thread.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Oleh @${thread.authorAlias} • ${formatTimestamp(thread.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.emerald
                )
                if (thread.targetIndicator.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CopyableMonoBlock(
                        label = "Indikator / Referensi Scope",
                        value = thread.targetIndicator,
                        onCopied = onCopied
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = thread.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAnalyzeWithAi,
                    enabled = aiState !is ScanUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.cyan,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("forum_detail_ai_button")
                ) {
                    if (aiState is ScanUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.onAccent,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Qwer AI sedang menganalisa intel…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(CyberIcons.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ringkas & Analisa Intel dengan Qwer AI", fontWeight = FontWeight.Bold)
                    }
                }
                if (aiState !is ScanUiState.Idle && aiState !is ScanUiState.Loading) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ForumAiTriageCard(state = aiState, onCopied = onCopied)
                }
            }
        }

        item {
            Text(
                text = "Balasan Peneliti (${replies.size})",
                style = MaterialTheme.typography.titleSmall,
                color = colors.cyan,
                fontWeight = FontWeight.Bold
            )
        }

        items(replies, key = { it.id }) { reply ->
            CyberCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "@${reply.authorAlias} • ${formatTimestamp(reply.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald,
                        fontFamily = FontFamily.Monospace
                    )
                    if (reply.authorUid == currentUserId) {
                        IconButton(
                            onClick = { onDeleteReply(reply.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Hapus balasan",
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reply.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }
        }

        item {
            CyberCard(highlightColor = colors.emerald.copy(alpha = 0.45f)) {
                OutlinedTextField(
                    value = replyDraft,
                    onValueChange = { replyDraft = it },
                    label = { Text("Tulis catatan OSINT, verifikasi, atau mitigasi…") },
                    maxLines = 4,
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
                        .testTag("forum_reply_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSendReply(replyDraft) { replyDraft = "" }
                    },
                    enabled = !isSubmitting && replyDraft.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.emerald,
                        contentColor = colors.onAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("forum_send_reply_button")
                ) {
                    Icon(CyberIcons.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kirim Balasan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ForumAiTriageCard(
    state: ScanUiState<ForumAiTriageResult>,
    onCopied: (String) -> Unit
) {
    val colors = CyberTheme.colors
    when (state) {
        is ScanUiState.Error -> {
            Text(
                text = state.message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.crit
            )
        }
        is ScanUiState.Success -> {
            val res = state.data
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.codeBg)
                    .border(1.dp, colors.cyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QWER AI // INTEL TRIAGE",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = res.riskAssessment,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (res.summary.isNotBlank()) {
                    Text(
                        text = res.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
                if (res.keySignals.isNotEmpty()) {
                    HorizontalDivider(color = colors.border)
                    Text(
                        text = "Sinyal & Indikator Kunci:",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyan,
                        fontWeight = FontWeight.SemiBold
                    )
                    res.keySignals.forEach { sig ->
                        Text("• $sig", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
                if (res.defensiveActions.isNotEmpty()) {
                    Text(
                        text = "Aksi Pertahanan & Verifikasi:",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald,
                        fontWeight = FontWeight.SemiBold
                    )
                    res.defensiveActions.forEachIndexed { idx, act ->
                        Text("${idx + 1}. $act", style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                    }
                }
                if (res.verificationCommand.isNotBlank()) {
                    CopyableMonoBlock(
                        label = "Perintah Verifikasi Pasif",
                        value = res.verificationCommand,
                        onCopied = onCopied
                    )
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun NewIntelDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (ForumCategory, ForumSeverity, String, String, String) -> Unit
) {
    val colors = CyberTheme.colors
    var category by remember { mutableStateOf(ForumCategory.OSINT) }
    var severity by remember { mutableStateOf(ForumSeverity.INFO) }
    var title by remember { mutableStateOf("") }
    var indicator by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Publikasikan Intel Riset Etis",
                color = colors.emerald,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pilih Node Kategori:",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ForumCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.cyanDim,
                                selectedLabelColor = colors.cyan
                            )
                        )
                    }
                }
                Text(
                    text = "Prioritas / Tingkat Dampak:",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ForumSeverity.entries.forEach { sev ->
                        FilterChip(
                            selected = severity == sev,
                            onClick = { severity = sev },
                            label = { Text(sev.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Intel (min 4 karakter)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_composer_title")
                )
                OutlinedTextField(
                    value = indicator,
                    onValueChange = { indicator = it },
                    label = { Text("CVE / Domain / Tag IOC (opsional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_composer_indicator")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Detail temuan OSINT, langkah PoC pasif, atau mitigasi") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_composer_body")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(category, severity, title, indicator, body) },
                enabled = !isSubmitting && title.trim().length >= 4 && body.trim().length >= 8,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.emerald,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier.testTag("forum_composer_submit")
            ) {
                Text(if (isSubmitting) "Mengirim…" else "Kirim Intel", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun EditAliasDialog(
    initialAlias: String,
    initialSpecialty: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val colors = CyberTheme.colors
    var alias by remember { mutableStateOf(initialAlias) }
    var specialty by remember { mutableStateOf(initialSpecialty) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Identitas Alias Peneliti",
                color = colors.cyan,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Gunakan nama alias samaran. Email Google Anda tidak pernah ditampilkan di forum publik.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    singleLine = true,
                    label = { Text("Alias Handle (2–32 karakter)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_alias_input")
                )
                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it },
                    singleLine = true,
                    label = { Text("Fokus Riset (cth: OSINT & Blue Team)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_specialty_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(alias, specialty) },
                enabled = !isSubmitting && alias.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.cyan,
                    contentColor = colors.onAccent
                ),
                modifier = Modifier.testTag("forum_alias_save")
            ) {
                Text("Simpan Alias", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun severityColor(severity: ForumSeverity): Color {
    val colors = CyberTheme.colors
    return when (severity) {
        ForumSeverity.CRITICAL -> colors.crit
        ForumSeverity.HIGH -> colors.high
        ForumSeverity.MEDIUM -> colors.med
        ForumSeverity.INFO -> colors.emerald
    }
}

private fun formatTimestamp(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Baru saja"
    val formatter = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())
    return formatter.format(date)
}
