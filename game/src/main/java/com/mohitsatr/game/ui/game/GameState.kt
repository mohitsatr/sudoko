package com.mohitsatr.game.ui.game

import com.mohitsatr.game.ui.Cell
import com.mohitsatr.game.ui.GameKey
import kotlin.math.sqrt
import kotlin.time.Duration

// Is there a better way than having the GameBoard object as state
data class SudokuGame(
    val cells: List<Cell>,
    val size: Int = sqrt(cells.size.toFloat()).toInt(),
    val duration: Duration = Duration.ZERO,
    val keys: List<GameKey>
) {
    val timer: String get() = duration.toFormattedString()
}

sealed interface GameEvent {

    data class OnKeyboardKeySelect(val key: Int, val isEraser: Boolean) : GameEvent
    data class OnThemePaletteSelect(val theme: List<Int>) : GameEvent
    data class BoardCellSelect(val cell: Cell, val key: Int) : GameEvent
    data object OnGiveUp : GameEvent
    data object OnResetGame : GameEvent
}
