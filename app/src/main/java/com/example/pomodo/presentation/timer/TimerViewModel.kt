package com.example.pomodo.presentation.timer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pomodo.data.AndroidMovementSensor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val  defaultTime = 1500

    private val _timeLeft = MutableStateFlow(defaultTime)

    val timeLeft : StateFlow<Int> = _timeLeft.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var timerJob: Job? = null

    private val movementSensor = AndroidMovementSensor(application)
    var isStrictModeEnabled = MutableStateFlow(false)

    fun startTimer(){
        if (_isRunning.value) return

        _isRunning.value = true

        timerJob = viewModelScope.launch {
            while (_timeLeft.value > 0 ){
                delay(1000)
                _timeLeft.value -= 1
            }
            _isRunning.value = false
            movementSensor.stopListening()
        }
        if (isStrictModeEnabled.value) {
            movementSensor.startListening {
                pauseTimer()
            }
        }
    }

    fun pauseTimer() {
        _isRunning.value = false
        timerJob?.cancel()
        movementSensor.stopListening()

    }

    fun formatTime(timeSeconds: Int): String {
        val minutes = timeSeconds / 60
        val seconds = timeSeconds % 60

        val minutesString = minutes.toString().padStart(2, '0')
        val secondsString = seconds.toString().padStart(2, '0')

        return "$minutesString:$secondsString"
    }

    fun resetTimer(){

        _isRunning.value = false
        timerJob?.cancel()
        _timeLeft.value = defaultTime
    }

    fun toggleStrictMode(isStrict: Boolean) {
        isStrictModeEnabled.value = !isStrictModeEnabled.value
    }
}