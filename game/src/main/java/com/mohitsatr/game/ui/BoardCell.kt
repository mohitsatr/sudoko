package com.mohitsatr.game.ui

data class Cell(
    val row: Int,
    val column: Int,
    val value: Int = EMPTY_VAL,
    val selected: Boolean = false,
    val locked: Boolean = false,
) {
    fun canModify(): Boolean = !locked

    fun isEmpty(): Boolean = value == EMPTY_VAL

    companion object {
        // following Kudoku conventions
        const val EMPTY_VAL = 0
    }
}