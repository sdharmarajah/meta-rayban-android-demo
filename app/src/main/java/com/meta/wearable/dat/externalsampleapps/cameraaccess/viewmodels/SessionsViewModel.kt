package com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.SessionEntity
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.UploadEventEntity
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.repository.RayBanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val repository: RayBanRepository
) : ViewModel() {

    private val _sessions = MutableStateFlow<List<SessionEntity>>(emptyList())
    val sessions: StateFlow<List<SessionEntity>> = _sessions.asStateFlow()

    private val _selectedSession = MutableStateFlow<SessionEntity?>(null)
    val selectedSession: StateFlow<SessionEntity?> = _selectedSession.asStateFlow()

    private val _sessionEvents = MutableStateFlow<List<UploadEventEntity>>(emptyList())
    val sessionEvents: StateFlow<List<UploadEventEntity>> = _sessionEvents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _filterStatus = MutableStateFlow<String?>(null)
    val filterStatus: StateFlow<String?> = _filterStatus.asStateFlow()

    init {
        loadSessions()
    }

    private fun loadSessions() {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getAllSessions()
                .catch { error ->
                    // Handle error
                }
                .collect { sessions ->
                    // Apply filter if active
                    val filtered = if (_filterStatus.value != null) {
                        sessions.filter { it.status == _filterStatus.value }
                    } else {
                        sessions
                    }
                    _sessions.value = filtered
                    _isLoading.value = false
                }
        }
    }

    fun setFilterStatus(status: String?) {
        _filterStatus.value = status
        loadSessions()
    }

    fun selectSession(sessionId: String) {
        viewModelScope.launch {
            _isLoading.value = true

            // Load session details
            repository.getSessionById(sessionId)
                .catch { error ->
                    // Handle error
                }
                .collect { session ->
                    _selectedSession.value = session
                }

            // Load session events
            repository.getEventsForSession(sessionId)
                .catch { error ->
                    // Handle error
                }
                .collect { events ->
                    _sessionEvents.value = events
                    _isLoading.value = false
                }
        }
    }

    fun refreshSessionStatus(sessionId: String) {
        viewModelScope.launch {
            val result = repository.getSessionStatus(sessionId)
            // Status will be updated automatically in the database via the repository
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_selectedSession.value?.sessionId == sessionId) {
                _selectedSession.value = null
                _sessionEvents.value = emptyList()
            }
        }
    }

    fun deleteAllSessions() {
        viewModelScope.launch {
            repository.deleteAllSessions()
            _selectedSession.value = null
            _sessionEvents.value = emptyList()
        }
    }

    fun getStatusColor(status: String): Long {
        return when (status) {
            "created", "uploading" -> 0xFFFF9800 // Orange
            "uploaded", "processing" -> 0xFF2196F3 // Blue
            "ready" -> 0xFF4CAF50 // Green
            "published" -> 0xFF9C27B0 // Purple
            "failed" -> 0xFFF44336 // Red
            else -> 0xFF9E9E9E // Gray
        }
    }

    fun getStatusIcon(status: String): String {
        return when (status) {
            "created" -> "📝"
            "uploading" -> "⬆️"
            "uploaded" -> "✅"
            "processing" -> "⚙️"
            "ready" -> "🎨"
            "published" -> "🛍️"
            "failed" -> "❌"
            else -> "❓"
        }
    }

    fun formatTimestamp(timestamp: Long): String {
        val date = java.util.Date(timestamp)
        val format = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm:ss", java.util.Locale.getDefault())
        return format.format(date)
    }
}