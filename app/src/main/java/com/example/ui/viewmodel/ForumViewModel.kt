package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.QwerAiService
import com.example.data.forum.ForumRepository
import com.example.domain.model.ForumAiTriageResult
import com.example.domain.model.ForumCategory
import com.example.domain.model.ForumSeverity
import com.example.domain.model.IntelReply
import com.example.domain.model.IntelThread
import com.example.domain.model.ScanUiState
import com.example.domain.model.UserAliasProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ForumViewModel(
    private val repository: ForumRepository,
    private val aiService: QwerAiService,
    val currentUserId: String
) : ViewModel() {

    private val _forumError = MutableStateFlow<String?>(null)
    val forumError: StateFlow<String?> = _forumError.asStateFlow()

    val userAlias: StateFlow<UserAliasProfile?> = repository.observeUserAlias(currentUserId)
        .catch { err ->
            if (err is CancellationException) throw err
            Log.e("ForumViewModel", "Error observing user alias", err)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val allThreads: StateFlow<List<IntelThread>> = repository.observePublicThreads()
        .catch { err ->
            if (err is CancellationException) throw err
            val fsErr = (err as? FirebaseFirestoreException) ?: (err.cause as? FirebaseFirestoreException)
            Log.e("ForumViewModel", "Error observing forum threads", err)
            _forumError.value = when (fsErr?.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Akses Firestore ditolak. Pastikan Anda masuk dengan akun Google yang aktif."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Koneksi node Firestore terganggu. Menampilkan cache terakhir bila tersedia."
                else -> "Gagal memuat feed intel: ${err.localizedMessage ?: "coba lagi"}"
            }
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCategory = MutableStateFlow<ForumCategory?>(null)
    val selectedCategory: StateFlow<ForumCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredThreads: StateFlow<List<IntelThread>> = combine(
        allThreads,
        _selectedCategory,
        _searchQuery
    ) { threads, category, query ->
        val q = query.trim().lowercase()
        threads.filter { item ->
            val catMatch = category == null || item.category == category.wireValue
            val qMatch = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.body.lowercase().contains(q) ||
                item.targetIndicator.lowercase().contains(q) ||
                item.authorAlias.lowercase().contains(q)
            catMatch && qMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedThreadId = MutableStateFlow<String?>(null)
    val selectedThreadId: StateFlow<String?> = _selectedThreadId.asStateFlow()

    val selectedThread: StateFlow<IntelThread?> = combine(allThreads, _selectedThreadId) { list, id ->
        if (id == null) null else list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val replies: StateFlow<List<IntelReply>> = _selectedThreadId.flatMapLatest { threadId ->
        if (threadId == null) {
            flowOf(emptyList())
        } else {
            repository.observeReplies(threadId).catch { err ->
                if (err is CancellationException) throw err
                Log.e("ForumViewModel", "Error observing replies for $threadId", err)
                emit(emptyList())
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiTriageMap = MutableStateFlow<Map<String, ScanUiState<ForumAiTriageResult>>>(emptyMap())
    val aiTriageMap: StateFlow<Map<String, ScanUiState<ForumAiTriageResult>>> = _aiTriageMap.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    fun effectiveAlias(): String =
        userAlias.value?.alias?.takeIf { it.isNotBlank() } ?: "node_${currentUserId.take(6)}"

    fun selectCategory(category: ForumCategory?) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openThread(threadId: String) {
        _selectedThreadId.value = threadId
    }

    fun closeThread() {
        _selectedThreadId.value = null
    }

    fun clearForumError() {
        _forumError.value = null
    }

    fun saveAliasProfile(alias: String, specialty: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.upsertUserAlias(alias, specialty)
                .onSuccess {
                    _snackbarEvents.tryEmit("Identitas node peneliti diperbarui: @$alias")
                    onDone()
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.message ?: "Gagal menyimpan alias.")
                }
            _isSubmitting.value = false
        }
    }

    fun publishIntelThread(
        category: ForumCategory,
        severity: ForumSeverity,
        title: String,
        targetIndicator: String,
        body: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.createThread(
                authorAlias = effectiveAlias(),
                category = category,
                severity = severity,
                title = title,
                body = body,
                targetIndicator = targetIndicator
            )
                .onSuccess {
                    _forumError.value = null
                    _snackbarEvents.tryEmit("Intel dipublikasikan ke node forum.")
                    onDone()
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.message ?: "Gagal mempublikasikan intel.")
                }
            _isSubmitting.value = false
        }
    }

    fun deleteThread(threadId: String) {
        viewModelScope.launch {
            repository.deleteThread(threadId)
                .onSuccess {
                    if (_selectedThreadId.value == threadId) {
                        _selectedThreadId.value = null
                    }
                    _snackbarEvents.tryEmit("Thread intel dihapus.")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.message ?: "Gagal menghapus thread.")
                }
        }
    }

    fun postReply(threadId: String, body: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.createReply(
                threadId = threadId,
                authorAlias = effectiveAlias(),
                body = body
            )
                .onSuccess {
                    _snackbarEvents.tryEmit("Balasan riset terkirim.")
                    onDone()
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.message ?: "Gagal mengirim balasan.")
                }
            _isSubmitting.value = false
        }
    }

    fun deleteReply(threadId: String, replyId: String) {
        viewModelScope.launch {
            repository.deleteReply(threadId, replyId)
                .onSuccess { _snackbarEvents.tryEmit("Balasan dihapus.") }
                .onFailure { err -> _snackbarEvents.tryEmit(err.message ?: "Gagal menghapus balasan.") }
        }
    }

    fun analyzeThreadWithAi(thread: IntelThread) {
        val existing = _aiTriageMap.value[thread.id]
        if (existing is ScanUiState.Loading) return

        _aiTriageMap.value = _aiTriageMap.value + (thread.id to ScanUiState.Loading)
        viewModelScope.launch {
            try {
                val result = aiService.analyzeForumIntelThread(
                    category = ForumCategory.fromWire(thread.category),
                    severity = ForumSeverity.fromWire(thread.severity),
                    title = thread.title,
                    targetIndicator = thread.targetIndicator,
                    body = thread.body
                )
                _aiTriageMap.value = _aiTriageMap.value + (thread.id to ScanUiState.Success(result))
            } catch (e: TimeoutCancellationException) {
                Log.e("ForumViewModel", "Forum AI triage timeout", e)
                _aiTriageMap.value = _aiTriageMap.value + (
                    thread.id to ScanUiState.Error("Analisis Qwer AI melebihi batas waktu.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ForumViewModel", "Forum AI triage failed", e)
                _aiTriageMap.value = _aiTriageMap.value + (
                    thread.id to ScanUiState.Error(
                        e.localizedMessage?.takeIf { it.isNotBlank() }
                            ?: "Gagal menganalisa postingan dengan Qwer AI."
                    )
                )
            }
        }
    }
}
