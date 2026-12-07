package com.example.colorrush

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private lateinit var playerNameText: TextView
    private lateinit var scoreText: TextView
    private lateinit var timerText: TextView
    private lateinit var instructionText: TextView
    private lateinit var feedbackText: TextView

    private lateinit var colorButtons: List<Button>

    private val colors = listOf(
        "RED", "BLUE", "GREEN", "YELLOW"
    )

    private var score = 0
    private var cheatUsed = false
    private var timeLeft = 30000L
    private var currentColor = "BLUE"
    private var isGameOver = false

    private var gameTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        playerNameText = findViewById(R.id.playerNameText)
        scoreText = findViewById(R.id.scoreText)
        timerText = findViewById(R.id.timerText)
        instructionText = findViewById(R.id.instructionText)
        feedbackText = findViewById(R.id.feedbackText)

        colorButtons = listOf(
            findViewById(R.id.redButton),
            findViewById(R.id.blueButton),
            findViewById(R.id.greenButton),
            findViewById(R.id.yellowButton)
        )

        val playerName = intent.getStringExtra("PLAYER_NAME") ?: "PLAYER"
        playerNameText.text = playerName.uppercase()

        if (savedInstanceState != null) {
            score = savedInstanceState.getInt("SCORE", 0)
            timeLeft = savedInstanceState.getLong("TIME", 30000L)
            currentColor = savedInstanceState.getString("COLOR") ?: "BLUE"
            isGameOver = savedInstanceState.getBoolean("GAME_OVER", false)
            cheatUsed = savedInstanceState.getBoolean("CHEAT_USED", false)
        } else {
            currentColor = colors.random()
        }

        updateScore()
        updateInstruction()
        setupButtons()

        val helpButton = findViewById<Button>(R.id.helpButton)

        helpButton.setOnClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle("How to Play")
                .setMessage(
                    "You have 30 seconds to earn as many points as possible!\n\n" +
                            "CORRECT ANSWER: +10 points\n" +
                            "WRONG ANSWER: -5 points\n\n" +
                            "Tap the color that matches the instruction. " +
                            "Your goal is to beat your high score!"
                )
                .setPositiveButton("GOT IT", null)
                .show()
        }

        scoreText.setOnLongClickListener {

            if (!isGameOver && !cheatUsed) {
                score += 50
                cheatUsed = true

                updateScore()

                feedbackText.text = "SECRET BONUS! +50"
                feedbackText.setTextColor(
                    android.graphics.Color.rgb(167, 139, 250)
                )

                android.widget.Toast.makeText(
                    this,
                    "Easter egg unlocked! +50 points!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()

            } else if (cheatUsed) {
                android.widget.Toast.makeText(
                    this,
                    "You've already used the secret bonus!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }

            true
        }

        if (!isGameOver) {
            startTimer()
        } else {
            disableButtons()
            timerText.text = "0"
            feedbackText.text = "TIME'S UP!"
        }
    }

    private fun setupButtons() {
        colorButtons.forEach { button ->
            button.setOnClickListener {
                if (isGameOver) return@setOnClickListener

                val selectedColor = button.text.toString()

                if (selectedColor == currentColor) {
                    score += 10
                    feedbackText.text = "CORRECT! +10"
                    feedbackText.setTextColor(
                        android.graphics.Color.rgb(34, 197, 94)
                    )
                } else {
                    score = (score - 5).coerceAtLeast(0)
                    feedbackText.text = "WRONG! -5"
                    feedbackText.setTextColor(
                        android.graphics.Color.rgb(239, 68, 68)
                    )
                }

                updateScore()
                currentColor = colors.filter { it != currentColor }.random()
                updateInstruction()

                button.animate()
                    .scaleX(0.9f)
                    .scaleY(0.9f)
                    .setDuration(80)
                    .withEndAction {
                        button.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start()
                    }
                    .start()
            }
        }
    }

    private fun updateScore() {
        scoreText.text = score.toString()
    }

    private fun updateInstruction() {
        instructionText.text = "TAP $currentColor"
    }

    private fun startTimer() {
        gameTimer?.cancel()

        gameTimer = object : CountDownTimer(timeLeft, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                timeLeft = millisUntilFinished
                timerText.text =
                    ((millisUntilFinished + 999) / 1000).toString()
            }

            override fun onFinish() {
                timeLeft = 0
                isGameOver = true

                val resultsIntent = android.content.Intent(
                    this@GameActivity,
                    ResultsActivity::class.java
                )

                resultsIntent.putExtra(
                    "PLAYER_NAME",
                    intent.getStringExtra("PLAYER_NAME") ?: "PLAYER"
                )

                resultsIntent.putExtra("FINAL_SCORE", score)

                startActivity(resultsIntent)
                finish()
            }

        }.start()
    }

    private fun disableButtons() {
        colorButtons.forEach {
            it.isEnabled = false
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("SCORE", score)
        outState.putLong("TIME", timeLeft)
        outState.putString("COLOR", currentColor)
        outState.putBoolean("GAME_OVER", isGameOver)
        outState.putBoolean("CHEAT_USED", cheatUsed)

        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        gameTimer?.cancel()
        super.onDestroy()
    }
}
