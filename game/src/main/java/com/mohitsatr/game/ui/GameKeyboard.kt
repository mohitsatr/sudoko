package com.mohitsatr.game.ui

import android.util.Log
import androidx.compose.runtime.toMutableStateList

data class GameKey(
    val selected: Boolean = false,
    val value: Int,
    val count: Int,
)

class Keypad(val size: Int, initialCells: List<Cell>) {

    private val keypadKeys = (1..size).map { GameKey(value = it, count = countNumber(initialCells, it)) }
    val state = keypadKeys.toMutableStateList()

    val selectedKey: GameKey? get() = state.find { it.selected }

    internal fun selectKey(key: GameKey) {
        val previousSelected = state.indexOfFirst { it.selected }
        if (previousSelected != -1)
            state[previousSelected] = state[previousSelected].copy(selected = false)
        state[key.value - 1] = state[key.value - 1].copy(selected = true)
        Log.d("Keypad", "$state")
    }

    fun countNumber(cells: List<Cell>, num: Int): Int {
        return size - cells.count { it.value == num }
    }

    fun updateKeyboard(cells: List<Cell>) {
        selectedKey?.value?.let {
            val newCount = countNumber(cells, it)
            state[it - 1] = state[it - 1].copy(count = newCount)
            Log.d(TAG, "key $it count updated to $newCount")
        }
    }
}
