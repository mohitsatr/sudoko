package com.mohitsatr.game.ui.game

import android.annotation.SuppressLint
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.mohitsatr.game.ui.CBoard
import com.mohitsatr.game.ui.toGameBoard
import kotlin.concurrent.fixedRateTimer
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import kotlin.time.toKotlinDuration

/**
 * This is responsible for Timer and pausing/resume. I wonder how I should update the [SudokuGame]
 * from here. Currently, this class and Loader class both are dealing [Cboard]'s instances.
 */
class GameClock(
    private val duration: Duration = Duration.ZERO,
    initialState: TimerState = TimerState.NotStarted,
//    val savedGame: SavedGameModel,
    val gameLoader: GameLoader,
) {

   init {
//       when (val loader = gameLoader.state.value) {
//           is LoaderState.Loaded -> {
//               startGame(loader.game)
////               backStack.add(SudokuNavKey.Game(GameState.NotStarted(loader.game)))
//           }
//
//           LoaderState.Loading -> {}
//       }
   }

    private var _state = mutableStateOf(initialState)
    val state: State<TimerState> = _state

    fun startGame(game: CBoard) {
        _state.value = TimerState.Started(
            timer = duration,
            game = game
        )
        val updateRate = 50L
        fixedRateTimer(initialDelay = updateRate, period = updateRate) {
            val curDuration = duration
            val updatedDuration =
                curDuration.plus((updateRate * 1e6).toDuration(DurationUnit.NANOSECONDS))
            _state.value = TimerState.Started(updatedDuration, game = game)
        }

//                if (prevTime.toInt(DurationUnit.SECONDS) != _gameBoardUiState.value.duration.toInt(DurationUnit.SECONDS)) {
//
//                    timeText = _gameBoardUiState.value.duration.toFormattedString()

//                    if (gameBoard.any { it.any { cell -> cell.value != 0}}) {
//                        viewModelScope.launch(Dispatchers.IO) {
//                            saveGame()
//                            Log.d("StartTimer", "savedGame()")
//                        }
//
        //                    }
    }

    fun pauseGame() {
        _state.value = when (val cur = _state.value) {
            is TimerState.Paused -> {
                TimerState.Started(cur.timer, cur.game)
            }

            is TimerState.Started -> {
                _state.value = TimerState.Paused(cur.timer, cur.game)
            }

            else -> {
                state.value
            }
        } as TimerState
//        timer.cancel()
    }
}

@SuppressLint("DefaultLocale")
fun Duration.toFormattedString(): String {
    return this.toComponents { hours, minutes, seconds, _ ->
        if (hours > 0) String.format("%02d:%02d:%02d", hours, minutes, seconds)
        else String.format("%02d:%02d", minutes, seconds)
    }
}

sealed interface TimerState {
    data class Started(val timer: Duration, val game: CBoard) : TimerState
    data class Paused(val timer: Duration, val game: CBoard) : TimerState
    object NotStarted : TimerState
    data class GiveUp(val timer: Duration, val solvedBoard: CBoard)
    data class Restart(val timer: Duration, val initialBoard: CBoard)
}
