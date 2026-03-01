package com.example.projectglow2

import android.content.Context

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences("game_state", Context.MODE_PRIVATE)

    var coins: Int
        get() = prefs.getInt("coins", 100000)
        set(value) = prefs.edit().putInt("coins", value).apply()

    var plantLevel: Int
        get() = prefs.getInt("plantLevel", 1)
        set(value) = prefs.edit().putInt("plantLevel", value).apply()

    var plantXp: Int
        get() = prefs.getInt("plantXp", 0)
        set(value) = prefs.edit().putInt("plantXp", value).apply()

    fun addCoins(amount: Int) {
        coins = (coins + amount).coerceAtLeast(0)
    }

    fun spendCoins(amount: Int): Boolean {
        if (coins < amount) return false
        coins -= amount
        return true
    }

    fun addPlantXp(amount: Int) {
        plantXp += amount
        // simple leveling rule: need level*50 xp to level up
        val needed = plantLevel * 50
        if (plantXp >= needed) {
            plantXp -= needed
            plantLevel += 1
        }
    }
}