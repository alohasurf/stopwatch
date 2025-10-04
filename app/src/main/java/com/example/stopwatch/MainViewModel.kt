package com.example.stopwatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stopwatch.utils.formatTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MainViewModel : ViewModel() {

    // Theme State
    enum class ThemeMode { LIGHT, DARK, SYSTEM }
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    // UI State - Sourced from the service, but exposed from ViewModel
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime: StateFlow<Long> = _elapsedTime.asStateFlow()

    private val _formattedTime = MutableStateFlow("00:00:00.00")
    val formattedTime: StateFlow<String> = _formattedTime.asStateFlow()

    // Splits are managed in the ViewModel as they are part of the UI state
    private val _splits = MutableStateFlow<List<Long>>(emptyList())
    val splits: StateFlow<List<Long>> = _splits.asStateFlow()

    init {
        // This coroutine will update the formatted time string whenever the elapsed time changes.
        _elapsedTime.onEach { time ->
            _formattedTime.value = formatTime(time)
        }.launchIn(viewModelScope)
    }

    // --- Public Actions ---

    fun recordSplit() {
        if (!_isRunning.value) return
        val currentSplits = _splits.value.toMutableList()
        currentSplits.add(0, _elapsedTime.value) // Add to top of the list
        _splits.value = currentSplits
    }

    fun resetSplits() {
        _splits.value = emptyList()
    }

    fun toggleTheme() {
        _themeMode.value = when (_themeMode.value) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
    }

    // --- Service Data Callbacks ---

    fun updateFromService(isRunning: Boolean, elapsedTime: Long) {
        _isRunning.value = isRunning
        _elapsedTime.value = elapsedTime
    }
}