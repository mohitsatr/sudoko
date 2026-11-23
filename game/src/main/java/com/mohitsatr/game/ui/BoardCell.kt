package com.mohitsatr.game.ui

data class BoardCell(
    override val row: Int,
    override val column: Int,
    override val value: Int = DEFAULT_VALUE,
    override val selected: Boolean = false,
    val locked: Boolean = false,
) : Cell {
    constructor(cell: Cell, value: Int) : this(cell.row, cell.column, value)

    override fun isEmpty(): Boolean = !locked

    override fun equals(other: Any?): Boolean {
        return other is Cell && this.row == other.row && this.column == other.column
    }

    companion object {
        const val DEFAULT_VALUE = -1
        val unSelectedCell = BoardCell(-1, -1, 0)
    }
}