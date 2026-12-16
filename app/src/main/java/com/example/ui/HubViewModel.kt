package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.ChapterEntity
import com.example.data.ChapterOverview
import com.example.data.HubSnapshot
import com.example.data.McqEntity
import com.example.data.NcertDatabase
import com.example.data.NcertRepository
import com.example.data.PreferencesManager
import com.example.data.QuestionEntity
import com.example.data.SearchMatch
import com.example.data.StudyClassEntity
import com.example.data.SubjectEntity
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.util.PdfHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class HubUiState(
    val isReady: Boolean = false,
    val snapshot: HubSnapshot = HubSnapshot(),
    val prefs: UserPreferences = UserPreferences(),
    val isAdminUnlocked: Boolean = false,
    val statusMessage: String? = null,
)

class HubViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NcertDatabase.getInstance(application)
    private val prefsManager = PreferencesManager(application)
    val repository = NcertRepository(db.ncertDao(), prefsManager)

    private val _isAdminUnlocked = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isReady = MutableStateFlow(false)

    val searchQuery = MutableStateFlow("")
    val searchFilter = MutableStateFlow("all")

    val uiState: StateFlow<HubUiState> = combine(
        _isReady,
        repository.hubSnapshot,
        repository.userPreferences,
        _isAdminUnlocked,
        _statusMessage,
    ) { ready, snap, prefs, adminUnlocked, msg ->
        HubUiState(
            isReady = ready,
            snapshot = snap,
            prefs = prefs,
            isAdminUnlocked = adminUnlocked,
            statusMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HubUiState(),
    )

    val searchResults: StateFlow<List<SearchMatch>> = combine(
        repository.hubSnapshot,
        searchQuery,
        searchFilter,
    ) { snap, query, filter ->
        repository.search(snap, query, filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _generatedPdf = MutableStateFlow<File?>(null)
    val generatedPdf = _generatedPdf.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun toggleLanguage() {
        val current = uiState.value.prefs.language
        val next = if (current == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        viewModelScope.launch { repository.setLanguage(next) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(lang) }
    }

    fun cycleThemeMode() {
        val next = when (uiState.value.prefs.themeMode) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        viewModelScope.launch { repository.setThemeMode(next) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { repository.setDailyGoal(goal) }
    }

    fun toggleBookmark(overview: ChapterOverview) {
        viewModelScope.launch {
            repository.toggleBookmark(overview.chapter.id, overview.isBookmarked)
            val isHi = uiState.value.prefs.language == AppLanguage.HI
            _statusMessage.value = if (!overview.isBookmarked) {
                if (isHi) "बुकमार्क में सहेजा गया" else "Saved to bookmarks"
            } else {
                if (isHi) "बुकमार्क से हटाया गया" else "Removed from bookmarks"
            }
        }
    }

    fun toggleCompleted(overview: ChapterOverview) {
        viewModelScope.launch {
            repository.toggleCompleted(overview.chapter.id, overview.isCompleted)
        }
    }

    fun recordChapterView(chapterId: Long) {
        viewModelScope.launch { repository.recordChapterView(chapterId) }
    }

    fun clearRecentViews() {
        viewModelScope.launch { repository.clearRecentViews() }
    }

    fun recordQuizAttempt(chapterId: Long?, titleEn: String, titleHi: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizAttempt(chapterId, titleEn, titleHi, score, total)
        }
    }

    fun commitSearchQuery(query: String) {
        viewModelScope.launch { repository.saveSearchQuery(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    // PDF Generation & File management
    fun generatePdf(overview: ChapterOverview, questions: List<QuestionEntity>, mcqs: List<McqEntity>, onReady: (File) -> Unit) {
        viewModelScope.launch {
            runCatching {
                PdfHelper.generateChapterPdf(
                    context = getApplication(),
                    overview = overview,
                    questions = questions,
                    mcqs = mcqs,
                    language = uiState.value.prefs.language,
                )
            }.onSuccess { file ->
                _generatedPdf.value = file
                onReady(file)
            }.onFailure { err ->
                _statusMessage.value = "PDF generation failed: ${err.localizedMessage ?: "unknown error"}"
            }
        }
    }

    fun copyPickedPdf(uri: Uri, label: String, onCopied: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                PdfHelper.copyPickedPdfToInternal(getApplication(), uri, label)
            }.onSuccess { path ->
                onCopied(path)
                _statusMessage.value = "PDF attached locally"
            }.onFailure { err ->
                _statusMessage.value = "Could not attach PDF: ${err.localizedMessage ?: "error"}"
            }
        }
    }

    // Local Demo Admin Authentication (since Firebase Auth was declined)
    fun unlockAdmin(pin: String): Boolean {
        val ok = pin.trim() == uiState.value.prefs.adminPin
        if (ok) _isAdminUnlocked.value = true
        return ok
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
    }

    fun updateAdminPin(newPin: String) {
        if (newPin.trim().length < 4) return
        viewModelScope.launch {
            repository.setAdminPin(newPin.trim())
            _statusMessage.value = "Admin PIN updated locally"
        }
    }

    // Admin CRUD
    fun saveClass(entity: StudyClassEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveClass(entity)
            _statusMessage.value = "Class saved"
            onDone()
        }
    }

    fun deleteClass(entity: StudyClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(entity)
            _statusMessage.value = "Class deleted"
        }
    }

    fun saveSubject(entity: SubjectEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveSubject(entity)
            _statusMessage.value = "Subject saved"
            onDone()
        }
    }

    fun deleteSubject(entity: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(entity)
            _statusMessage.value = "Subject deleted"
        }
    }

    fun saveChapter(entity: ChapterEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveChapter(entity)
            _statusMessage.value = "Chapter saved"
            onDone()
        }
    }

    fun deleteChapter(entity: ChapterEntity) {
        viewModelScope.launch {
            repository.deleteChapter(entity)
            _statusMessage.value = "Chapter deleted"
        }
    }

    fun saveQuestion(entity: QuestionEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveQuestion(entity)
            _statusMessage.value = "Question saved"
            onDone()
        }
    }

    fun deleteQuestion(entity: QuestionEntity) {
        viewModelScope.launch {
            repository.deleteQuestion(entity)
            _statusMessage.value = "Question deleted"
        }
    }

    fun saveMcq(entity: McqEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveMcq(entity)
            _statusMessage.value = "MCQ saved"
            onDone()
        }
    }

    fun deleteMcq(entity: McqEntity) {
        viewModelScope.launch {
            repository.deleteMcq(entity)
            _statusMessage.value = "MCQ deleted"
        }
    }
}
