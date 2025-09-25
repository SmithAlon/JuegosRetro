package com.example.juegosretro3000.sudoku

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random
import android.media.MediaPlayer
import com.example.juegosretro3000.R
import com.example.juegosretro3000.menu.MenuActivity

class sudokuActivity : AppCompatActivity() {

    private lateinit var sudokuBoard: GridLayout
    private lateinit var cells: Array<Array<TextView>>
    private lateinit var solution: Array<IntArray>
    private lateinit var puzzle: Array<IntArray>
    private var selectedNumber = 0
    private var selectedCell: TextView? = null
    private var currentDifficulty = Difficulty.EASY

    private var mediaPlayer: MediaPlayer? = null

    enum class Difficulty(val emptyCells: Int) {
        EASY(40),
        MEDIUM(50),
        HARD(60)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sudoku)

        sudokuBoard = findViewById(R.id.sudokuBoard)
        cells = Array(9) { Array(9) { TextView(this) } }
        solution = Array(9) { IntArray(9) }
        puzzle = Array(9) { IntArray(9) }

        setupBoard()
        setupButtons()
        generateNewGame()
        mediaPlayer = MediaPlayer.create(this, R.raw.sudokumusic)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        findViewById<Button>(R.id.btnSalir).setOnClickListener {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            val intent = Intent(this, MenuActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun setupBoard() {
        sudokuBoard.removeAllViews()

        for (row in 0..8) {
            for (col in 0..8) {
                val cell = TextView(this)
                cells[row][col] = cell

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    columnSpec = GridLayout.spec(col, 1f)
                    rowSpec = GridLayout.spec(row, 1f)
                    setMargins(2, 2, 2, 2)
                }

                cell.layoutParams = params
                cell.textSize = 18f
                cell.gravity = android.view.Gravity.CENTER
                cell.typeface = Typeface.DEFAULT_BOLD
                cell.setTextColor(Color.parseColor("#E8D5C4"))

                val blockRow = row / 3
                val blockCol = col / 3
                val backgroundColor = if ((blockRow + blockCol) % 2 == 0) {
                    Color.parseColor("#4A2C2A")
                } else {
                    Color.parseColor("#5D4037")
                }
                cell.setBackgroundColor(backgroundColor)

                cell.setOnClickListener {
                    selectCell(cell, row, col)
                }

                sudokuBoard.addView(cell)
            }
        }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btneasy).setOnClickListener {
            currentDifficulty = Difficulty.EASY
            generateNewGame()
            Toast.makeText(this, "Dificultad: Fácil", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnMedium).setOnClickListener {
            currentDifficulty = Difficulty.MEDIUM
            generateNewGame()
            Toast.makeText(this, "Dificultad: Medio", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnHard).setOnClickListener {
            currentDifficulty = Difficulty.HARD
            generateNewGame()
            Toast.makeText(this, "Dificultad: Difícil", Toast.LENGTH_SHORT).show()
        }

        for (i in 1..9) {
            val buttonId = resources.getIdentifier("num$i", "id", packageName)
            findViewById<Button>(buttonId).setOnClickListener {
                selectedNumber = i
                highlightSelectedNumber()
                selectedCell?.let { cell ->
                    val row = getCellRow(cell)
                    val col = getCellCol(cell)
                    if (cell.tag == "editable") {
                        cell.text = selectedNumber.toString()
                        puzzle[row][col] = selectedNumber
                        cell.setTextColor(Color.parseColor("#D4B896"))
                    }
                }
            }
        }

        findViewById<Button>(R.id.numClear).setOnClickListener {
            selectedNumber = 0
            highlightSelectedNumber()
            selectedCell?.let { cell ->
                val row = getCellRow(cell)
                val col = getCellCol(cell)
                if (cell.tag == "editable") {
                    cell.text = ""
                    puzzle[row][col] = 0
                }
            }
        }

        findViewById<Button>(R.id.btnNewGame).setOnClickListener {
            generateNewGame()
        }

        findViewById<Button>(R.id.btnCheck).setOnClickListener {
            checkSolution()
        }
    }

    private fun selectCell(cell: TextView, row: Int, col: Int) {
        selectedCell?.let {
            val oldRow = getCellRow(it)
            val oldCol = getCellCol(it)
            resetCellColor(it, oldRow, oldCol)
        }

        selectedCell = cell
        cell.setBackgroundColor(Color.parseColor("#8BC34A"))

        if (cell.tag == "editable") {
            if (selectedNumber > 0) {
                cell.text = selectedNumber.toString()
                puzzle[row][col] = selectedNumber
                cell.setTextColor(Color.parseColor("#D4B896"))
            } else if (selectedNumber == 0) {
                cell.text = ""
                puzzle[row][col] = 0
            }
        } else {
            Toast.makeText(this, "No puedes cambiar los números iniciales", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getCellRow(cell: TextView): Int {
        for (row in 0..8) {
            for (col in 0..8) {
                if (cells[row][col] == cell) return row
            }
        }
        return 0
    }

    private fun getCellCol(cell: TextView): Int {
        for (row in 0..8) {
            for (col in 0..8) {
                if (cells[row][col] == cell) return col
            }
        }
        return 0
    }

    private fun resetCellColor(cell: TextView, row: Int, col: Int) {
        val blockRow = row / 3
        val blockCol = col / 3
        val backgroundColor = if ((blockRow + blockCol) % 2 == 0) {
            Color.parseColor("#4A2C2A")
        } else {
            Color.parseColor("#5D4037")
        }
        cell.setBackgroundColor(backgroundColor)
    }

    private fun highlightSelectedNumber() {
        for (i in 1..9) {
            val buttonId = resources.getIdentifier("num$i", "id", packageName)
            val button = findViewById<Button>(buttonId)
            button.setBackgroundColor(Color.parseColor("#8D6E63"))
            button.setTextColor(Color.parseColor("#FFFFFF"))
        }
        val clearButton = findViewById<Button>(R.id.numClear)
        clearButton.setBackgroundColor(Color.parseColor("#A1887F"))
        clearButton.setTextColor(Color.parseColor("#FFFFFF"))

        if (selectedNumber > 0) {
            val buttonId = resources.getIdentifier("num$selectedNumber", "id", packageName)
            val selectedButton = findViewById<Button>(buttonId)
            selectedButton.setBackgroundColor(Color.parseColor("#8BC34A"))
            selectedButton.setTextColor(Color.parseColor("#1B5E20"))
        } else {
            clearButton.setBackgroundColor(Color.parseColor("#8BC34A"))
            clearButton.setTextColor(Color.parseColor("#1B5E20"))
        }
    }

    private fun generateNewGame() {
        generateSolution()
        createPuzzle()
        updateBoard()
    }

    private fun generateSolution() {
        for (row in 0..8) {
            for (col in 0..8) {
                solution[row][col] = 0
            }
        }

        val baseSolution = arrayOf(
            intArrayOf(5, 3, 4, 6, 7, 8, 9, 1, 2),
            intArrayOf(6, 7, 2, 1, 9, 5, 3, 4, 8),
            intArrayOf(1, 9, 8, 3, 4, 2, 5, 6, 7),
            intArrayOf(8, 5, 9, 7, 6, 1, 4, 2, 3),
            intArrayOf(4, 2, 6, 8, 5, 3, 7, 9, 1),
            intArrayOf(7, 1, 3, 9, 2, 4, 8, 5, 6),
            intArrayOf(9, 6, 1, 5, 3, 7, 2, 8, 4),
            intArrayOf(2, 8, 7, 4, 1, 9, 6, 3, 5),
            intArrayOf(3, 4, 5, 2, 8, 6, 1, 7, 9)
        )

        for (row in 0..8) {
            for (col in 0..8) {
                solution[row][col] = baseSolution[row][col]
            }
        }

        shuffleNumbers()
        shuffleRows()
        shuffleColumns()
    }

    private fun shuffleNumbers() {
        val num1 = Random.nextInt(1, 10)
        var num2 = Random.nextInt(1, 10)
        while (num2 == num1) {
            num2 = Random.nextInt(1, 10)
        }

        for (row in 0..8) {
            for (col in 0..8) {
                when (solution[row][col]) {
                    num1 -> solution[row][col] = num2
                    num2 -> solution[row][col] = num1
                }
            }
        }
    }

    private fun shuffleRows() {
        for (group in 0..2) {
            val row1 = group * 3 + Random.nextInt(3)
            val row2 = group * 3 + Random.nextInt(3)
            if (row1 != row2) {
                for (col in 0..8) {
                    val temp = solution[row1][col]
                    solution[row1][col] = solution[row2][col]
                    solution[row2][col] = temp
                }
            }
        }
    }

    private fun shuffleColumns() {
        for (group in 0..2) {
            val col1 = group * 3 + Random.nextInt(3)
            val col2 = group * 3 + Random.nextInt(3)
            if (col1 != col2) {
                for (row in 0..8) {
                    val temp = solution[row][col1]
                    solution[row][col1] = solution[row][col2]
                    solution[row][col2] = temp
                }
            }
        }
    }

    private fun solveSudoku(board: Array<IntArray>): Boolean {
        for (row in 0..8) {
            for (col in 0..8) {
                if (board[row][col] == 0) {
                    for (num in 1..9) {
                        if (isValidMove(board, row, col, num)) {
                            board[row][col] = num
                            if (solveSudoku(board)) {
                                return true
                            }
                            board[row][col] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    private fun isValidMove(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
        for (i in 0..8) {
            if (board[row][i] == num) return false
        }

        for (i in 0..8) {
            if (board[i][col] == num) return false
        }

        val boxRow = row - row % 3
        val boxCol = col - col % 3
        for (i in boxRow..boxRow + 2) {
            for (j in boxCol..boxCol + 2) {
                if (board[i][j] == num) return false
            }
        }

        return true
    }

    private fun createPuzzle() {
        for (row in 0..8) {
            for (col in 0..8) {
                puzzle[row][col] = solution[row][col]
            }
        }

        var cellsToRemove = currentDifficulty.emptyCells
        while (cellsToRemove > 0) {
            val row = Random.nextInt(9)
            val col = Random.nextInt(9)
            if (puzzle[row][col] != 0) {
                puzzle[row][col] = 0
                cellsToRemove--
            }
        }
    }

    private fun updateBoard() {
        for (row in 0..8) {
            for (col in 0..8) {
                val cell = cells[row][col]
                resetCellColor(cell, row, col)

                if (puzzle[row][col] != 0) {
                    cell.text = puzzle[row][col].toString()
                    cell.setTextColor(Color.parseColor("#E8D5C4"))
                    cell.typeface = Typeface.DEFAULT_BOLD
                    cell.tag = "fixed"
                } else {
                    cell.text = ""
                    cell.setTextColor(Color.parseColor("#D4B896"))
                    cell.typeface = Typeface.DEFAULT
                    cell.tag = "editable"
                }
            }
        }
        selectedCell = null
        selectedNumber = 0
        highlightSelectedNumber()
    }

    private fun checkSolution() {
        var isComplete = true
        var isCorrect = true

        for (row in 0..8) {
            for (col in 0..8) {
                if (puzzle[row][col] == 0) {
                    isComplete = false
                } else if (puzzle[row][col] != solution[row][col]) {
                    isCorrect = false
                    cells[row][col].setTextColor(Color.parseColor("#F44336"))
                } else {
                    cells[row][col].setTextColor(Color.parseColor("#E8D5C4"))
                }
            }
        }

        when {
            isComplete && isCorrect -> {
                Toast.makeText(this, "¡Felicidades! Has resuelto el Sudoku", Toast.LENGTH_LONG).show()
            }
            !isCorrect -> {
                Toast.makeText(this, "Hay errores en el tablero (números en rojo)", Toast.LENGTH_LONG).show()
            }
            else -> {
                Toast.makeText(this, "El Sudoku está incompleto", Toast.LENGTH_SHORT).show()
            }
        }
    }
}