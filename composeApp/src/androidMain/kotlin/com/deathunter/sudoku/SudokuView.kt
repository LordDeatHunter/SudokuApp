package com.deathunter.sudoku

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import com.deathunter.sudoku.data.Vector2i
import com.deathunter.sudoku.sudokus.Sudoku9x9
import androidx.core.graphics.toColorInt

class SudokuView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var board = Sudoku9x9()
    private val paint = Paint()
    private var cellSize = 0f
    private var selectedNumber = 1
    private var soundEffects = SoundEffects()

    var onNumberSelected: ((Int) -> Unit)? = null

    init {
        paint.isAntiAlias = true
        this.board = Sudoku9x9()
        soundEffects.initSoundPool(context)
        this.board.onGenerationComplete = {
            soundEffects.play(SoundEffects.NEW_GAME_SFX)
            invalidate()
        }
    }

    fun generateNewGame(difficulty: Sudoku9x9.Difficulty) = board.generateAsync(difficulty)

    fun cancelGeneration() {
        board.cancelGeneration()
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

        drawBackground(canvas)
        drawBoard(canvas)
        drawNumbers(canvas)
    }

    private fun drawBackground(canvas: Canvas) {
        paint.color = "#E7F2EF".toColorInt()
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        paint.color = "#A1C2BD".toColorInt()
        for (y in 0..8) {
            for (x in 0..8) {
                val cell = Vector2i(x, y)
                if (board.getCell(cell) != selectedNumber) continue

                canvas.drawRect(
                    x * cellSize, y * cellSize,
                    (x + 1) * cellSize, (y + 1) * cellSize,
                    paint
                )
            }
        }
        paint.style = Paint.Style.STROKE
    }

    private fun drawBoard(canvas: Canvas) {
        paint.color = "#19183B".toColorInt()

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

    private fun drawNumbers(canvas: Canvas) {
        paint.textSize = cellSize * 0.5f
        paint.textAlign = Paint.Align.CENTER
        paint.style = Paint.Style.FILL

        val fontMetrics = paint.fontMetrics
        val textHeight = fontMetrics.bottom - fontMetrics.top
        val textOffset = textHeight / 2 - fontMetrics.bottom

        for (y in 0..8) {
            for (x in 0..8) {
                val cell = Vector2i(x, y)
                val value = board.getCell(cell)
                if (value == 0) continue

                paint.color = if (board.getCell(cell) == selectedNumber) {
                    Color.WHITE
                } else if (board.getInitialCell(cell) != 0) {
                    Color.BLACK
                } else {
                    Color.BLUE
                }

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

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true

        val cell = Vector2i((event.x / cellSize).toInt(), (event.y / cellSize).toInt())

        if (cell.x !in 0..8 || cell.y !in 0..8) return true

        if (board.getInitialCell(cell) != 0) {
            Toast.makeText(context, "Cannot change initial cell!", Toast.LENGTH_SHORT).show()
            return true
        }

        if (board.getCell(cell) == selectedNumber) {
            board.setCell(cell, 0)
            invalidate()
            return true
        }

        if (!board.checkValidity(cell, selectedNumber)) {
            Toast.makeText(
                context,
                "Invalid move! Number already exists in row, column, or box.",
                Toast.LENGTH_LONG
            ).show()
            return true
        }

        board.setCell(cell, selectedNumber)
        soundEffects.play(SoundEffects.SLOT_CLICK_SFX)

        if (isValidSolution()) {
            Toast.makeText(context, "Game won!", Toast.LENGTH_LONG).show()
            soundEffects.play(SoundEffects.GAME_WON_SFX)
        }
        invalidate()

        return true
    }

    fun isValidSolution(): Boolean {
        for (y in 0..8) {
            for (x in 0..8) {
                val cell = Vector2i(x, y)
                if (!board.checkCorrectness(cell, board.getCell(cell))) return false
            }
        }

        return true
    }

    fun isBoardFull(): Boolean {
        for (i in 0..8) {
            for (j in 0..8) {
                if (board.getCell(Vector2i(j, i)) == 0) return false
            }
        }
        return true
    }

    fun selectNumber(number: Int) {
        if (number !in 1..9) return

        selectedNumber = number
        onNumberSelected?.invoke(number)
        invalidate()
    }

    fun getSelectedNumber(): Int = selectedNumber
}
