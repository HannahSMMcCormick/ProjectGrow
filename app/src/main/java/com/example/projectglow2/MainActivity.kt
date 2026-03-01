package com.example.projectglow2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.projectglow2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storage: GameStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash BEFORE super.onCreate()
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        val returning = intent.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0
        if (!returning) {
            val start = System.currentTimeMillis()
            splash.setKeepOnScreenCondition {
                System.currentTimeMillis() - start < 2000
            }
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        storage = GameStorage(this)

        storage.coins = 10000
        storage.plantLevel = 1
        storage.plantXp = 0
        refreshPlantUi()

        // Plant buttons
        binding.waterButton.setOnClickListener {
            val cost = 5
            if (storage.spendCoins(cost)) {
                storage.addPlantXp(10)
                refreshPlantUi()
            } else {
                Toast.makeText(this, "Not enough coins!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.fertilizeButton.setOnClickListener {
            val cost = 15
            if (storage.spendCoins(cost)) {
                storage.addPlantXp(35)
                refreshPlantUi()
            } else {
                Toast.makeText(this, "Not enough coins!", Toast.LENGTH_SHORT).show()
            }
        }

        // Bottom navigation handling
        binding.bottomNavigatorView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> true

                R.id.toolbox -> {
                    startActivity(Intent(this, Toolkit::class.java))
                    true
                }

                R.id.file_share -> {

                    startActivity(Intent(this, FileShare::class.java))
                    true
                }

                R.id.resources -> true

                else -> false
            }
        }

        // Initial UI
        refreshPlantUi()
    }

    override fun onResume() {
        super.onResume()
        refreshPlantUi() // updates after returning from TimerActivity etc.
    }

    private fun refreshPlantUi() {
        binding.coinsTextView.text = "Coins: ${storage.coins}"
        binding.plantLevelTextView.text = "Plant Level: ${storage.plantLevel}"

        val resId = when (storage.plantLevel) {
            1 -> R.drawable.seed
            2 -> R.drawable.sprout
            3 -> R.drawable.sprout_bigger
            4 -> R.drawable.bigboisprout
            else -> R.drawable.flower
        }
        binding.plantImageView.setImageResource(resId)
    }
}