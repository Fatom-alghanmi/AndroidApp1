package com.trios2025dej.androidapp1

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var timerText: TextView
    private lateinit var countText: TextView
    private lateinit var symbolText: TextView
    private lateinit var topScoresText: TextView
    private lateinit var tapButton: ImageButton
    private lateinit var resetButton: Button
    private lateinit var resetHighScoresButton: Button

    private var score = 0
    private var isRunning = false
    private lateinit var timer: CountDownTimer
    private val topScores = mutableListOf<Int>()

    private lateinit var tapSound: MediaPlayer
    private lateinit var gameOverSound: MediaPlayer

    private val PREFS_NAME = "HighScores"
    private val SCORES_KEY = "TopScores"

    private val symbols = listOf("✔", "✖", "⭐", "❤️")
    private var currentSymbol = "✔"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        timerText = findViewById(R.id.timerText)
        countText = findViewById(R.id.countText)
        symbolText = findViewById(R.id.symbolText)
        topScoresText = findViewById(R.id.topScoresText)
        tapButton = findViewById(R.id.tapButton)
        resetButton = findViewById(R.id.resetButton)
        resetHighScoresButton = findViewById(R.id.resetHighScoresButton)

        // MediaPlayer initialization
        tapSound = MediaPlayer.create(this, R.raw.tap_sound)
        gameOverSound = MediaPlayer.create(this, R.raw.game_over)

        loadTopScores()
        displayTopScores()

        val totalTime = 20 * 1000L
        timer = object : CountDownTimer(totalTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                timerText.text = "Time left: $seconds"
                currentSymbol = symbols.random()
                symbolText.text = currentSymbol
            }

            override fun onFinish() {
                timerText.text = "Time's Up!"
                tapButton.isEnabled = false
                isRunning = false
                gameOverSound.start()
                updateTopScores()
            }
        }

        tapButton.setOnClickListener {
            if (!isRunning) {
                isRunning = true
                timer.start()
            }
            if (currentSymbol == "✔") {
                score++
                tapSound.start()
            } else {
                if (score > 0) score--
            }
            countText.text = "Score: $score"
        }

        resetButton.setOnClickListener {
            if (isRunning) timer.cancel()
            score = 0
            countText.text = "Score: 0"
            timerText.text = "Time left: 20"
            tapButton.isEnabled = true
            isRunning = false
            symbolText.text = ""
        }

        resetHighScoresButton.setOnClickListener {
            clearHighScores()
            topScoresText.text = "Top 5 Scores:"
            Toast.makeText(this, "High Scores Reset!", Toast.LENGTH_SHORT).show()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun updateTopScores() {
        topScores.add(score)
        topScores.sortDescending()
        if (topScores.size > 5) topScores.removeAt(topScores.lastIndex)
        saveTopScores()
        displayTopScores()
    }

    private fun displayTopScores() {
        val text = StringBuilder("Top 5 Scores:\n")
        topScores.forEachIndexed { index, s -> text.append("${index + 1}: $s\n") }
        topScoresText.text = text.toString()
    }

    private fun saveTopScores() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(SCORES_KEY, topScores.joinToString(","))
        editor.apply()
    }

    private fun loadTopScores() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = sharedPref.getString(SCORES_KEY, "")
        if (!saved.isNullOrEmpty()) {
            topScores.clear()
            topScores.addAll(saved.split(",").map { it.toInt() })
        }
    }

    private fun clearHighScores() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPref.edit().remove(SCORES_KEY).apply()
        topScores.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        tapSound.release()
        gameOverSound.release()
    }
}
