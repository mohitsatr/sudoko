package com.mohitsatr.game.ui.game

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import com.mohitsatr.domain.usecase.GetSavedGameUseCase
import com.mohitsatr.game.ui.CBoard
import com.mohitsatr.game.ui.toGameBoard
import io.github.ilikeyourhat.kudoku.generating.SudokuGenerator
import io.github.ilikeyourhat.kudoku.parsing.toSingleLineString
import io.github.ilikeyourhat.kudoku.solving.SudokuSolver
import io.github.ilikeyourhat.kudoku.type.Classic9x9
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

const val TAG = "GameLoader"
/**
 * Handles Loading a new/old game, Pause/resume and game timer. Maybe Game Timer should have its
 * own class.
 */
class GameLoader(
    val scope: CoroutineScope,
    initialState: LoaderState = LoaderState.Loading,
    private val sudokuGenerator: SudokuGenerator,
    private val sudokuSolver: SudokuSolver,
    private val getSavedGameUseCase: GetSavedGameUseCase,
) {

    private val _state = mutableStateOf(initialState)
    val state by _state

    fun resumeGame(gameUid: Long) {
        scope.launch(Dispatchers.IO) {
            val savedGame = getSavedGameUseCase(gameUid)
            if (savedGame != null) {
                val cells = savedGame.initialBoard.toGameBoard()
                _state.value = LoaderState.Loaded(
//                    duration = savedGame.timer.toKotlinDuration(),
                    game = CBoard(initialCells = cells, scope = scope)
                )
            }
//                solvedBoard = savedGame.solvedBoard.toGameBoard()
//                initialBoard = savedGame.initialBoard.toGameBoard()

//                withContext(Dispatchers.Main) {
//                    updateGameData {
//                        it.copy(
//                            duration = savedGame.timer.toKotlinDuration(),
//                            board = savedGame.initialBoard.toGameBoard()
//                        )
//                    }
//                }
//            }
//            saveGame(gameUid)
        }
    }

    fun createNewGame(size: Int) {
        scope.launch(Dispatchers.Default) {
            val cells = sudokuGenerator.generate(Classic9x9)
                .toSingleLineString()

            _state.value = LoaderState.Loaded(CBoard(initialCells = cells.toGameBoard(), scope = scope))

            Log.d(TAG, cells)
            Log.d(TAG, cells.toGameBoard().toString())
//            val insertedBoardUid = withContext(Dispatchers.IO) {
////                saveGameUseCase(
////                    SavedGameModel(
////                        0,
////                        initialBoard = puzzle,
////                        solvedBoard = newPuzzleSolved,
////                        difficulty = Difficulty.EASY,
////                    )
////                )
//            }
        }
    }
}

sealed interface LoaderState {

    data object Loading : LoaderState
    data class Loaded(val game: CBoard) : LoaderState
}
