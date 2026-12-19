package com.ionxtech.pulsehn

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Holds UI state across configuration changes (such as screen rotation)
 * so the feed does not unnecessarily re-fetch when the activity is recreated.
 */
class MainViewModel : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val stories: List<Story>) : UiState
        data class Error(val message: String) : UiState
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var fetchJob: Job? = null

    private val _uiState = MutableLiveData<UiState>()
    val uiState: LiveData<UiState> = _uiState

    init {
        loadStories()
    }

    fun loadStories() {
        // Cancel any in-flight request before starting a fresh refresh/retry.
        fetchJob?.cancel()
        _uiState.value = UiState.Loading

        fetchJob = scope.launch {
            HackerNewsApi.fetchFrontPage()
                .onSuccess { stories ->
                    _uiState.value = UiState.Success(stories)
                }
                .onFailure { error ->
                    _uiState.value = UiState.Error(
                        error.message ?: "Unable to load stories. Please try again."
                    )
                }
        }
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
