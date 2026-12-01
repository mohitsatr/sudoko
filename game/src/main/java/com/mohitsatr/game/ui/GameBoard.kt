package com.mohitsatr.game.ui

import android.util.Log
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.toMutableStateList
import com.mohitsatr.game.ui.Cell.Companion.EMPTY_VAL
import com.mohitsatr.game.ui.game.GameTimer
import com.mohitsatr.game.ui.game.SudokuGame
import io.github.ilikeyourhat.kudoku.solving.SudokuSolutionChecker
import kotlinx.coroutines.CoroutineScope
import kotlin.concurrent.timer
import kotlin.math.sqrt

const val TAG = "CBoard"

/**
 * Wrapper around library's Board
 */
interface GameBoard {

    fun selectCell(tappedCell: Cell)
    fun writeCell(tappedCell: Cell)
    fun selectKey(tappedKey: GameKey)
    fun clearCell(cell: Cell)
}

@Stable
class CBoard(
    val size: Int = 9,
    scope: CoroutineScope,
    initialCells: List<Cell>,
    val keypad: Keypad = Keypad(size, initialCells),
    val timer: GameTimer = GameTimer(scope),
    checker: SudokuSolutionChecker? = null,
) : GameBoard {

    // Why this has to be mutable?
    // either a mutableList or replace with newer one for every write to the board
//    private val cells = cells.toMutableStateList()
    val cells = initialCells.toMutableStateList()
//    val model = mutableStateOf(
//        SudokuGame(cells, keys = keypad.state, timerState = timer.state)
//    )

    val model = SudokuGame(cells, keys = keypad.state, timerState = timer.state)

    fun unSelectedAllCells() {
        cells.replaceAllCells { it.copy(selected = it.selected) }
    }

    fun isFinished() = timer.isFinished()

    override fun selectCell(tappedCell: Cell) {
        if (tappedCell.canModify()) {
            writeCell(tappedCell)
            keypad.updateKeyboard(cells)
        }
        else {
            cells.replaceAllCells {
                it.copy(selected = it.value == tappedCell.value)
            }
        }
        Log.d(TAG, "$cells")
    }

    override fun writeCell(tappedCell: Cell) {
        val gameKey = keypad.selectedKey ?: return
        if (tappedCell.value == gameKey.value) {
            clearCell(tappedCell)
        }
        else if (gameKey.count > 0){
            val index = tappedCell.toIndex()
            val target = cells[index]
            cells[index] = target.copy(value = gameKey.value)
            Log.d(TAG, "Wrote $gameKey -> ${cells[index]}")
        }
    }

    override fun clearCell(cell: Cell) {
        val index = cell.toIndex()
        val target = cells[index]
        cells[index] = target.copy(value = EMPTY_VAL)
    }

    override fun selectKey(tappedKey: GameKey) {
        keypad.selectKey(tappedKey)
        unSelectedAllCells()
        cells.replaceAllCells {
            val s = it.value == tappedKey.value
            Log.d(TAG, "$it -> $s")
            it.copy(selected = s)
        }
        Log.d(TAG, "key: $tappedKey, Selected Cells: ${cells.filter { it.selected }}")
    }

    private inline fun <T> MutableList<T>.replaceAllCells(operator: (T) -> T) {
        for (index in indices) {
            set(index, operator(get(index)))
        }
    }
    // here I'm directly accessing a model and updating its value which should not be a problem
    // with cells-> just updating the mutable class project (I think)

    // error below because model is not initialized yet this method is first called
    // model.value = model.value.copy(key = keyMap)
    fun Cell.toIndex() = row * size + column

    fun startTimer() {
        timer.run()
    }

    fun pauseTimer() {
        timer.pause()
    }
}

fun String.toGameBoard(): List<Cell> {
    val size = sqrt(length.toDouble()).toInt()
    return mapIndexed { index, ch ->
        val v = ch - '0'
        val locked = v != 0
        Cell(index / size, index % size, locked = locked, value = v)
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
