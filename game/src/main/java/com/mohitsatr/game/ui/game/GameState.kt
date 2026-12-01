package com.mohitsatr.game.ui.game

import androidx.compose.runtime.State
import com.mohitsatr.game.ui.Cell
import com.mohitsatr.game.ui.GameKey
import kotlin.math.sqrt

// take it out as closest to the boundary
// leak the State object outer

// Now UI is actually observing the State, but in the case of cells/keys, it is just observing a
// list of objects, backed by State

// Why Non State constructs work in the case of cells, keys but not for TimerState
data class SudokuGame(
    val cells: List<Cell>,
    val size: Int = sqrt(cells.size.toFloat()).toInt(),
    val keys: List<GameKey>,

    // leaking State<> till here only makes the timer work
    // if I just update SudokuGame with timerState.value, ui cannot observe it
    val timerState: State<TimerState>,
//    val timerState: TimerState,
)

sealed interface GameEvent {

    data class OnKeyboardKeySelect(val key: Int, val isEraser: Boolean) : GameEvent
    data class OnThemePaletteSelect(val theme: List<Int>) : GameEvent
    data class BoardCellSelect(val cell: Cell, val key: Int) : GameEvent
    data object OnGiveUp : GameEvent
    data object OnResetGame : GameEvent
}
