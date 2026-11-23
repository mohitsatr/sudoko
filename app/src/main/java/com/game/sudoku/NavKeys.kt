package com.game.sudoku

import com.mohitsatr.game.ui.CBoard

sealed interface SudokuNavKey {

    object Home: SudokuNavKey

    data class Game(val game: CBoard): SudokuNavKey
}
