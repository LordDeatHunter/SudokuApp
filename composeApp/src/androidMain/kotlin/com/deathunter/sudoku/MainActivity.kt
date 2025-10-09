package com.deathunter.sudoku

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import com.deathunter.sudoku.sudokus.Sudoku9x9
import androidx.core.graphics.toColorInt

class MainActivity : Activity() {
    private lateinit var sudokuView: SudokuView
    private val numberButtons = mutableMapOf<Int, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sudokuView = findViewById(R.id.sudokuView)

        sudokuView.onNumberSelected = ::updateButtonSelection

        val newGameContainer = findViewById<GridLayout>(R.id.newGameContainer)

        for (difficulty in Sudoku9x9.Difficulty.entries) {
            val button = Button(this).apply {
                text = difficulty.name
                setOnClickListener {
                    sudokuView.generateNewGame(difficulty)
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(2, 2, 2, 2) }
            }
            newGameContainer.addView(button)
        }

        val numberButtonsContainer = findViewById<LinearLayout>(R.id.numberButtonContainer)

        val horizontalButtonLayoutTop = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        for (i in 1..4) {
            val button = createNumberButton(i)
            numberButtons[i] = button
            horizontalButtonLayoutTop.addView(button)
        }
        numberButtonsContainer.addView(horizontalButtonLayoutTop)

        val horizontalButtonLayoutBottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        for (i in 5..9) {
            val button = createNumberButton(i)
            numberButtons[i] = button
            horizontalButtonLayoutBottom.addView(button)
        }
        numberButtonsContainer.addView(horizontalButtonLayoutBottom)

        updateButtonSelection(sudokuView.getSelectedNumber())
    }

    private fun createNumberButton(number: Int): Button {
        val button = Button(this).apply {
            text = number.toString()
            setOnClickListener {
                sudokuView.selectNumber(number)
            }
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply { setMargins(8, 8, 8, 8) }
        }

        button.textSize = 18f
        button.setPadding(16, 16, 16, 16)
        return button
    }

    override fun onDestroy() {
        super.onDestroy()
        sudokuView.cancelGeneration()
    }

    private fun updateButtonSelection(selectedNum: Int) {
        numberButtons.forEach { (number, button) ->
            if (number == selectedNum) {
                button.setBackgroundColor("#A1C2BD".toColorInt())
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundColor("#E7F2EF".toColorInt())
                button.setTextColor("#19183B".toColorInt())
            }
        }
    }
}
