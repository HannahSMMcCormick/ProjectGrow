package com.example.projectglow2

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.projectglow2.databinding.ActivityToolkitBinding

class Toolkit : AppCompatActivity() {

    private lateinit var binding: ActivityToolkitBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityToolkitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val listItems = arrayOf("Mindmapping", "Timer", "Routine", "Dice")
        val listAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listItems)
        binding.listview.adapter = listAdapter

        binding.listview.setOnItemClickListener { parent, _, position, _ ->
            val selectedItem = parent.getItemAtPosition(position) as String
            when (selectedItem) {
                "Mindmapping" -> startActivity(Intent(this, MindmappingActivity::class.java))
                "Timer" -> startActivity(Intent(this, TimerActivity::class.java))
                "Routine" -> startActivity(Intent(this, RoutineActivity::class.java))
                "Dice" -> startActivity(Intent(this, DiceActivity::class.java))
            }
        }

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
                R.id.toolbox -> true
                else -> true
            }
        }

        binding.bottomNavigatorView.selectedItemId = R.id.toolbox
    }
}