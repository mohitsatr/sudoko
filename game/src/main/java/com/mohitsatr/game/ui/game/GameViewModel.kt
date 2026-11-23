package com.mohitsatr.game.ui.game

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.savedstate.serialization.decodeFromSavedState
import com.mohitsatr.domain.repository.SavedGameRepository
import com.mohitsatr.domain.usecase.GetSavedGameUseCase
import com.mohitsatr.domain.usecase.SaveGameUseCase
import com.mohitsatr.game.ui.Cell
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.ilikeyourhat.kudoku.generating.SudokuGenerator
import io.github.ilikeyourhat.kudoku.solving.SudokuSolver
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class GameViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val saveGameUseCase: SaveGameUseCase,
    private val sudokuGenerator: SudokuGenerator,
    private val sudokuSolver: SudokuSolver,
    private val getSavedGameUseCase: GetSavedGameUseCase,
    private val savedGameRepository: SavedGameRepository,
) : ViewModel() {

//        val savedDuration: Duration? = savedStateHandle
//            .get<Bundle>("date")
//            ?.let { decodeFromSavedState(it) }


//        val navArgs: GameScreenNavArgs? = savedStateHandle.get<GameScreenNavArgs>("args")
//        if (navArgs != null) {
//            loadGame(navArgs.gameUid, navArgs.newGame)
//        }

//        val initialLoaderState = if (cells != null) { // && savedDate != null) {
//            LoaderState.Loaded(cells, SudokuGame(cells = cells))
//        } else {
//            LoaderState.Loading

    val gameLoader: GameLoader = GameLoader(
        scope = viewModelScope,
        sudokuGenerator = sudokuGenerator,
        sudokuSolver = sudokuSolver,
        getSavedGameUseCase = getSavedGameUseCase
    )

//    val gameSaver: GameSaver = GameSaver(
//        scope = viewModelScope,
//        savedGameRepository = savedGameRepository
//    )
//
//    val gameClock: GameClock = GameClock(
//        gameLoader = gameLoader
////        savedGame = SavedGameModel(12L, "", ""),
//    )
//    private val gameSaver: Int = 0


//    fun processInput(cell: Cell): Boolean {
//        val curKeyIndex = _gameBoardUiState.value.selectedKey - 1
//        val countLeft = _gameBoardUiState.value.remainingKeyUseCount[curKeyIndex]
//        if (curKeyIndex == _gameBoardUiState.value.gameSize && cell.emptyToFill()) {
////            cell.clear()
//            _gameBoardUiState.update {
//                it.copy(selectedCell = cell)
//            }
//        } else if (countLeft > 0 && cell.emptyToFill()) {
//            val newCell = Cell(cell, _gameBoardUiState.value.selectedKey)
//            _gameBoardUiState.update {
//                it.copy(selectedCell = newCell)
//            }
//        }
//        return true
//    }

//    fun processKeyboardInput(key: Int) {
//        updateGameData { it.copy(selectedKey = key) }
//
//        _gameBoardUiState.update { it.copy(selectedKey = key) }
//    }
//
//    fun restartGame() {
//        updateGameData { it.copy(board = initialBoard) }
//        _gameBoardUiState.update {
//            it.copy(board = savedGameModel.initialBoard)
//        }
//    }

    fun finishGame() {
//        giveUpDialog = true
    }

    companion object {
        private const val TAG = "GameViewModel"
    }
}
