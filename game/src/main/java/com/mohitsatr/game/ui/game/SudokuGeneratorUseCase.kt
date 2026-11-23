package com.mohitsatr.game.ui.game

import com.mohitsatr.domain.repository.SavedGameModel
import com.mohitsatr.domain.repository.SavedGameRepository
import io.github.ilikeyourhat.kudoku.generating.SudokuGenerator
import io.github.ilikeyourhat.kudoku.parsing.toSingleLineString
import io.github.ilikeyourhat.kudoku.rating.Difficulty
import io.github.ilikeyourhat.kudoku.type.Classic9x9
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SudokuGeneratorUseCase @Inject constructor(
    private val sudokuGenerator: SudokuGenerator,
) {
    suspend fun generate(): String = withContext(Dispatchers.IO) {
        sudokuGenerator.generate(Classic9x9, Difficulty.EASY).toSingleLineString()
    }
}
