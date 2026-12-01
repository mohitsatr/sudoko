package com.mohitsatr.game.ui.game

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

data class TimerState(
    val gameTimer: Duration = 0.seconds,
    val status: TimerStatus = TimerStatus.NotStarted,
)

enum class TimerStatus {
    NotStarted,
    Running,
    Paused,
    Finished
}


/**
 * This is responsible for Timer and pausing/resume. I wonder how I should update the [SudokuGame]
 * from here. Currently, this class and Loader class both are dealing [Cboard]'s instances.
 */
class GameTimer(val scope: CoroutineScope) {

    private val _timer = mutableStateOf(TimerState())
    val state: State<TimerState> = _timer

    private var timerJob: Job? = null

    fun run() {
        timerJob?.cancel()
        _timer.value = _timer.value.copy(status = TimerStatus.Running)
        timerJob = scope.launch {
            while (true) {
                delay(1.seconds)
                val curDuration = _timer.value.gameTimer
                _timer.value = _timer.value.copy(gameTimer = curDuration.plus(1.seconds))
                Log.d("GameTimer", "${_timer.value.gameTimer}")
            }
        }
    }

    fun pause() {
        timerJob?.cancel()
        _timer.value = _timer.value.copy(status = TimerStatus.Paused)
        Log.d(TAG, "Timer is Paused at ${_timer.value.gameTimer}")
    }

    fun finish() {
        timerJob?.cancel()
        _timer.value = _timer.value.copy(status = TimerStatus.Finished)
        Log.d(TAG, "Game is finished at ${_timer.value.gameTimer}")
    }

    fun isFinished(): Boolean = _timer.value.status == TimerStatus.Finished

    companion object {
        const val TAG = "GameTimer"
    }
}
