package com.mohitsatr.game.ui.game

import com.mohitsatr.game.ui.CBoard
import com.mohitsatr.game.ui.Cell
import kotlin.math.sqrt
import kotlin.time.Duration

// Is there a better way than having the GameBoard object as state
data class SudokuGame(
    val cells: List<Cell>,
    val selectedCell: Cell? = null,
    val selectedKey: Int? = null,
    val duration: Duration = Duration.ZERO,
) {
    val size: Int get() = sqrt(cells.size.toFloat()).toInt()
    val timer: String get() = duration.toFormattedString()
//
//    val remainingKeyUseCount: List<Int>
//        get() = (0..gameSize).map { gameSize - board.countNumber(it + 1) }
}

sealed interface GameState {

}

sealed interface GameEvent {

    data class OnKeyboardKeySelect(val key: Int, val isEraser: Boolean) : GameEvent
    data class OnThemePaletteSelect(val theme: List<Int>) : GameEvent
    data class BoardCellSelect(val cell: Cell, val key: Int) : GameEvent
    data object OnGiveUp : GameEvent
    data object OnResetGame : GameEvent
}
