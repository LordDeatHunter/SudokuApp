package com.deathunter.sudoku

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var sudokuView: SudokuView
    private val numberButtons = mutableMapOf<Int, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sudokuView = findViewById(R.id.sudokuView)

        sudokuView.onNumberSelected = ::updateButtonSelection

        findViewById<Button>(R.id.btnNewGame).setOnClickListener {
            sudokuView.generateNewGame()
            Toast.makeText(this, "New game started!", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnValidate).setOnClickListener {
            when {
                sudokuView.isValidSolution() -> {
                    Toast.makeText(this, "Game won!", Toast.LENGTH_LONG).show()
                }

                sudokuView.isBoardFull() -> {
                    Toast.makeText(this, "Invalid solution, try again!", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    Toast.makeText(this, "Missing numbers, keep going!", Toast.LENGTH_SHORT).show()
                }
            }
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

    private fun updateButtonSelection(selectedNum: Int) {
        numberButtons.forEach { (number, button) ->
            println("$number - $selectedNum")
            if (number == selectedNum) {
                button.setBackgroundColor(Color.parseColor("#A1C2BD"))
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundColor(Color.parseColor("#E7F2EF"))
                button.setTextColor(Color.parseColor("#19183B"))
            }
        }
    }
}