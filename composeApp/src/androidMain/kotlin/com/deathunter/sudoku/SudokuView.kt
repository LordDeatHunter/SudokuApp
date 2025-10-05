package com.deathunter.sudoku

import android.app.AlertDialog
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.core.graphics.toColorInt
import com.deathunter.sudoku.data.Vector2i

class SudokuView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var sudokuGame: SudokuGame? = null
    private val paint = Paint()
    private var cellSize = 0f
    private var selectedCell = Vector2i.from(-1)

    init {
        paint.isAntiAlias = true
    }

    fun setSudokuGame(game: SudokuGame) {
        this.sudokuGame = game
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = minOf(
            MeasureSpec.getSize(widthMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec)
        )
        setMeasuredDimension(size, size)
        cellSize = size / 9f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        sudokuGame?.let { game ->
            drawBackground(canvas)
            drawBoard(canvas)
            drawNumbers(canvas, game)
            drawSelection(canvas)
        }
    }

    private fun drawBackground(canvas: Canvas) {
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.style = Paint.Style.STROKE
    }

    private fun drawBoard(canvas: Canvas) {
        paint.color = Color.BLACK

        for (i in 0..9) {
            val lineThickness = if (i % 3 == 0) 4f else 1f
            paint.strokeWidth = lineThickness

            // Vertical lines
            canvas.drawLine(
                i * cellSize, 0f,
                i * cellSize, 9 * cellSize,
                paint
            )

            // Horizontal lines
            canvas.drawLine(
                0f, i * cellSize,
                9 * cellSize, i * cellSize,
                paint
            )
        }
    }

    private fun drawNumbers(canvas: Canvas, game: SudokuGame) {
        paint.textSize = cellSize * 0.5f
        paint.textAlign = Paint.Align.CENTER
        paint.style = Paint.Style.FILL

        val fontMetrics = paint.fontMetrics
        val textHeight = fontMetrics.bottom - fontMetrics.top
        val textOffset = textHeight / 2 - fontMetrics.bottom

        for (y in 0..8) {
            for (x in 0..8) {
                val cell = Vector2i(x, y)
                val value = game.getCell(cell)
                if (value == 0) continue

                paint.color = if (game.isInitialCell(cell)) Color.BLACK else Color.BLUE

                canvas.drawText(
                    value.toString(),
                    x * cellSize + cellSize / 2,
                    y * cellSize + cellSize / 2 + textOffset,
                    paint
                )
            }
        }
        paint.style = Paint.Style.STROKE
    }

    private fun drawSelection(canvas: Canvas) {
        if (selectedCell.x !in 0..8 || selectedCell.y !in 0..8) return

        paint.color = "#E3F2FD".toColorInt()
        paint.style = Paint.Style.FILL
        canvas.drawRect(
            selectedCell.x * cellSize,
            selectedCell.y * cellSize,
            (selectedCell.x + 1) * cellSize,
            (selectedCell.y + 1) * cellSize,
            paint
        )

        paint.color = "#2196F3".toColorInt()
        paint.strokeWidth = 3f
        paint.style = Paint.Style.STROKE
        canvas.drawRect(
            selectedCell.x * cellSize,
            selectedCell.y * cellSize,
            (selectedCell.x + 1) * cellSize,
            (selectedCell.y + 1) * cellSize,
            paint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true

        val cell = Vector2i((event.x / cellSize).toInt(), (event.y / cellSize).toInt())

        if (cell.x !in 0..8 || cell.y !in 0..8) return true

        sudokuGame?.let { game ->
            if (game.isInitialCell(cell)) {
                return@let
            }

            selectedCell = cell
            invalidate()

            showNumberInputDialog(cell)
        }
        return true
    }

    private fun showNumberInputDialog(cell: Vector2i) {
        val editText = EditText(context)
        editText.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        editText.hint = "1-9 or leave empty to clear"

        val currentValue = sudokuGame?.getCell(cell)
        if (currentValue != null && currentValue != 0) {
            editText.setText(currentValue.toString())
        }

        AlertDialog.Builder(context)
            .setTitle("Enter Number")
            .setView(editText)
            .setPositiveButton("OK") { _, _ ->
                val input = editText.text.toString().trim()
                val number = if (input.isEmpty()) 0 else input.toIntOrNull()

                if (number == null || number !in 0..9) {
                    Toast.makeText(context, "Please enter a number between 1-9", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                sudokuGame?.let { game ->
                    if (number != 0 && !game.isValidMove(cell, number)) {
                        Toast.makeText(
                            context,
                            "Invalid move! Number already exists in row, column, or box.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@setPositiveButton
                    }

                    game.setCell(cell, number)
                    invalidate()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
