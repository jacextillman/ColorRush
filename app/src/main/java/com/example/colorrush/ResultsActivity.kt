package com.example.colorrush

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        val playerNameText = findViewById<TextView>(R.id.resultPlayerName)
        val finalScoreText = findViewById<TextView>(R.id.finalScoreText)
        val resultMessage = findViewById<TextView>(R.id.resultMessage)
        val bestScoreText = findViewById<TextView>(R.id.bestScoreText)

        val playAgainButton = findViewById<Button>(R.id.playAgainButton)
        val shareScoreButton = findViewById<Button>(R.id.shareScoreButton)

        val playerName = intent.getStringExtra("PLAYER_NAME") ?: "PLAYER"
        val finalScore = intent.getIntExtra("FINAL_SCORE", 0)

        playerNameText.text = "WELL PLAYED, ${playerName.uppercase()}!"
        finalScoreText.text = finalScore.toString()

        val preferences = getSharedPreferences(
            "ColorRushData",
            MODE_PRIVATE
        )

        val previousBest = preferences.getInt("BEST_SCORE", 0)

        val newBest = maxOf(previousBest, finalScore)

        preferences.edit()
            .putInt("BEST_SCORE", newBest)
            .apply()

        bestScoreText.text = "PERSONAL BEST: $newBest"

        resultMessage.text = when {
            finalScore >= 200 -> "Incredible! You're a color master!"
            finalScore >= 100 -> "Great job! You've got quick reflexes!"
            finalScore >= 50 -> "Nice work! Keep practicing!"
            else -> "Good effort! Try again to beat your score!"
        }

        playAgainButton.setOnClickListener {
            val restartIntent = Intent(this, MainActivity::class.java)
            restartIntent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(restartIntent)
        }

        shareScoreButton.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "I just scored $finalScore points in Color Rush! Can you beat my score?"
                )
            }

            startActivity(Intent.createChooser(shareIntent, "Share your score"))
        }
    }
}
