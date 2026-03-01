package com.example.projectglow2

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.appcompat.app.AppCompatActivity
import com.example.projectglow2.databinding.ActivityTimerBinding

class TimerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTimerBinding

    private enum class Phase { STUDY, BREAK }

    private var timer: CountDownTimer? = null
    private var running = false

    private var phase: Phase = Phase.STUDY
    private var currentRound = 1
    private var totalRounds = 4

    private var studyMillis = 25 * 60 * 1000L
    private var breakMillis = 5 * 60 * 1000L
    private var remainingMillis = studyMillis

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPickers()
        applyPickerValuesToConfig(resetRound = true)

        binding.startButton.setOnClickListener {
            if (!running) {
                // lock settings when starting
                applyPickerValuesToConfig(resetRound = true, onlyIfNotRunning = false)
                startCountdown(remainingMillis)
            } else {
                pauseTimer()
            }
        }

        binding.resetButton.setOnClickListener {
            resetAll()
        }

        // Bottom nav (same pattern you used)
        binding.bottomNavigatorView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    val intent = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.toolbox -> {
                    startActivity(Intent(this, Toolkit::class.java))
                    finish()
                    true
                }
                else -> true
            }
        }
    }

    private fun setupPickers() {
        binding.studyPicker.minValue = 1
        binding.studyPicker.maxValue = 180
        binding.studyPicker.value = 25

        binding.breakPicker.minValue = 1
        binding.breakPicker.maxValue = 60
        binding.breakPicker.value = 5

        binding.roundsPicker.minValue = 1
        binding.roundsPicker.maxValue = 20
        binding.roundsPicker.value = 4
    }

    private fun applyPickerValuesToConfig(resetRound: Boolean, onlyIfNotRunning: Boolean = true) {
        if (onlyIfNotRunning && running) return

        totalRounds = binding.roundsPicker.value
        studyMillis = binding.studyPicker.value * 60 * 1000L
        breakMillis = binding.breakPicker.value * 60 * 1000L

        if (resetRound) {
            currentRound = 1
            phase = Phase.STUDY
            remainingMillis = studyMillis
        }

        updateUi(remainingMillis)
    }

    private fun startCountdown(startFromMillis: Long) {
        timer?.cancel()
        running = true
        setPickersEnabled(false)
        binding.startButton.text = "Pause"

        timer = object : CountDownTimer(startFromMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateUi(millisUntilFinished)
            }

            override fun onFinish() {
                running = false
                timer = null
                GameStorage(this@TimerActivity).addCoins(10)
                // Move to next phase/round
                advancePomodoro()
            }
        }.start()
    }

    private fun pauseTimer() {
        timer?.cancel()
        timer = null
        running = false
        binding.startButton.text = "Start"
        // keep remainingMillis as-is so resume continues
        setPickersEnabled(true)
    }

    private fun advancePomodoro() {
        if (phase == Phase.STUDY) {
            // finished study -> go to break
            phase = Phase.BREAK
            remainingMillis = breakMillis
            updateUi(remainingMillis)
            startCountdown(remainingMillis)
        } else {
            // finished break -> next round or done
            if (currentRound >= totalRounds) {
                // done!
                phase = Phase.STUDY
                remainingMillis = studyMillis
                updateUi(remainingMillis)
                binding.startButton.text = "Start"
                setPickersEnabled(true)
                return
            }
            currentRound += 1
            phase = Phase.STUDY
            remainingMillis = studyMillis
            updateUi(remainingMillis)
            startCountdown(remainingMillis)
        }
    }

    private fun resetAll() {
        timer?.cancel()
        timer = null
        running = false
        binding.startButton.text = "Start"
        setPickersEnabled(true)
        applyPickerValuesToConfig(resetRound = true, onlyIfNotRunning = false)
    }

    private fun setPickersEnabled(enabled: Boolean) {
        binding.studyPicker.isEnabled = enabled
        binding.breakPicker.isEnabled = enabled
        binding.roundsPicker.isEnabled = enabled
    }

    private fun updateUi(millis: Long) {
        val totalSeconds = millis / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L

        binding.timerTextView.text = String.format("%02d:%02d", minutes, seconds)
        binding.phaseTextView.text = if (phase == Phase.STUDY) "Study" else "Break"
        binding.roundTextView.text = "Round $currentRound/$totalRounds"
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}