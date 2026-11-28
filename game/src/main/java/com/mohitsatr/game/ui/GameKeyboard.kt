package com.mohitsatr.game.ui

import android.util.Log
import androidx.compose.runtime.toMutableStateList

data class GameKey(
    val selected: Boolean = false,
    val value: Int,
    val count: Int,
)

class Keypad(val size: Int, val cells: List<Cell>) {

    private val keypadKeys = (1..size).map { GameKey(value = it, count = countNumber(it)) }

    val state = keypadKeys.toMutableStateList()
//    val state by mutableStateOf(keypadKeys)

    val selectedNum: Int? get() = state.find { it.selected }?.value

    internal fun selectKey(key: GameKey) {
        val previousSelected = state.indexOfFirst { it.selected }
        if (previousSelected != -1)
            state[previousSelected] = state[previousSelected].copy(selected = false)
//            keypadKeys[previousSelected] = keypadKeys[previousSelected].copy(selected = false)
        state[key.value - 1] = state[key.value - 1].copy(selected = true)
//        keypadKeys[key.value - 1] = keypadKeys[key.value - 1].copy(selected = true)

        Log.d("Keypad", "$state")
    }

    fun countNumber(num: Int): Int {
        return size - cells.count { it.value == num }
    }

    fun updateKeyboard(key: Int) {
        val newCount = countNumber(key)
        state[key - 1] = state[key - 1].copy(count = newCount)
//        keypadKeys[key - 1] = keypadKeys[key - 1].copy(count = newCount)
    }
}
