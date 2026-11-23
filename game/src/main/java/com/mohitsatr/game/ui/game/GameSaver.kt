package com.mohitsatr.game.ui.game

import android.R.attr.duration
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.mohitsatr.domain.repository.SavedGameModel
import com.mohitsatr.domain.repository.SavedGameRepository
import com.mohitsatr.domain.usecase.TAG
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZonedDateTime

/**
 * When should I save the game? When the user has made atleast one move, so saving is more like a
 * side effect.
 */
class GameSaver(
    val savedGameRepository: SavedGameRepository,
    scope: CoroutineScope,
//    val saveGameUseCase: SaveGameUseCase,
//    val getSavedGameUseCase: GetSavedGameUseCase,
) {

    suspend fun updateGame(savedGameModel: SavedGameModel) {
//        savedGameRepository.update(
//            savedGameModel.copy(
//                initialBoard = inGameBoard.toString(),
//                timer = java.time.Duration.ofSeconds(duration.inWholeSeconds),
//                lastPlayed = ZonedDateTime.now()
//            )
//        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun saveGame(
        uid: Long,
        savedGameModel: SavedGameModel?,
    ) {
//        withContext(Dispatchers.IO) {
//            if (savedGameModel != null) {
//                updateGame(savedGameModel)
//            } else {
//                val thisGame = SavedGameModel(
//                    uid = uid,
//                    timer = java.time.Duration.ofSeconds(duration.inWholeSeconds),
//                    lastPlayed = ZonedDateTime.now(),
//                    initialBoard = inGameBoard.toString(),
//                    solvedBoard = solvedBoard.toString(),
////                    difficulty = gameDifficulty,
//                )
//                savedGameRepository.insert(thisGame)
//                Log.d(TAG, "New Game with $uid Saved")
//            }
//        }
    }

    fun getSavedGames(): List<SavedGameModel> {
        TODO("Not yet implemented")
    }

}
