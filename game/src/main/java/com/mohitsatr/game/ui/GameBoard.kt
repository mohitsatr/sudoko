package com.mohitsatr.game.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.toMutableStateList
import com.mohitsatr.game.ui.BoardCell.Companion.DEFAULT_VALUE
import com.mohitsatr.game.ui.game.SudokuGame
import io.github.ilikeyourhat.kudoku.solving.SudokuSolutionChecker
import kotlin.math.sqrt

/**
 * Wrapper around library's Board
 */
interface GameBoard {

    fun selectCell(cell: Cell)
    fun writeCell(cell: Cell, value: Int)
    fun clearCell(cell: Cell)
    fun countNumber(num: Int): Int
}

class CBoard(
    val size: Int = 9,
    cells: List<Cell>,
    checker: SudokuSolutionChecker? = null,
) : GameBoard {

    // Why this has to be mutable?
    // either a mutableList or replace with newer one for every write to the board
    private val cells = cells.toMutableStateList()

    val model = mutableStateOf(SudokuGame(cells))

    override fun selectCell(cell: Cell) {
        val index = cell.row * size + cell.column
        val target = cells[index]
        cells[index] = (target as BoardCell).copy(selected = true)
    }

    override fun countNumber(num: Int): Int {
        return cells.count { it.value == num }
    }

    override fun clearCell(cell: Cell) {
        val index = cell.toIndex()
        val target = cells[index]
        if (target is BoardCell)
            cells[index] = target.copy(value = DEFAULT_VALUE)
    }

    override fun writeCell(cell: Cell, value: Int) {
        if (cell.isEmpty()) {
            val index = cell.toIndex()
            val target = cells[index]
            if (target is BoardCell)
                cells[index] = target.copy(value = value)
        }
    }

    fun Cell.toIndex() = column * size + column
}

fun String.toGameBoard(): List<Cell> {
    val size = sqrt(length.toDouble()).toInt()
    return mapIndexed { index, ch ->
        val v = ch - '0'
        val locked = v != 0
        BoardCell(index / size, index % size, locked = locked, value = v)
    }
}

/**
 * Kudoku Board is not Mutable, it seems.
 */
//class KudokuBoard(
//    val size: Int,
//    override val cells: List<Int>,
//) : GameBoard {
//
//    private val internalBoard: Board = Board(size, size, cells)
//
//    //
//    private var internalCells: MutableList<Cell> = emptyList()
//
//    operator fun get(x: Int, y: Int): com.mohitsatr.domain.Cell = internalCells[x * size + size]
//
//    operator fun set(x: Int, y: Int, value: Cell) {
//        internalBoard.get(x, y).value = value.value
//    }
//
//    fun countNumber(number: Int): Int = internalBoard.cells().count { it.value == number }
//
//    override fun toString(): String = internalBoard.toString()
//
//    companion object {
//        private const val TAG = "GameBoard"
//
//        val nullCell = Cell(-1, -1, -1)
//        fun parseToGameBoard(
//            boardString: String,
//        ): GameBoard {
//
//            val sudoku = Sudoku.fromSingleLineString(boardString)
//            return GameBoard(sudoku.sizeX(), sudoku.values()).also {
//                Log.d(TAG, " ${sudoku.values()}")
//            }
//        }
//    }
//}
