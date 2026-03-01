package com.example.projectglow2

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.projectglow2.databinding.ActivityEditPhotoBinding

class EditPhotoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditPhotoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPhotoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uriStr = intent.getStringExtra(EXTRA_IMAGE_URI)
        val uri = uriStr?.let { Uri.parse(it) }

        // Display the photo
        binding.photoView.setImageURI(uri)

        // Tint options (you can add more)
        val options = listOf(
            "None",
            "Blue",
            "Yellow",
            "Green",
            "Rose"
        )

        binding.tintSpinner.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)

        fun currentTintColor(): Int {
            return when (binding.tintSpinner.selectedItem as String) {
                "Blue" -> 0xFF1E88E5.toInt()
                "Yellow" -> 0xFFFFEB3B.toInt()
                "Green" -> 0xFF43A047.toInt()
                "Rose" -> 0xFFE91E63.toInt()
                else -> 0x00000000
            }
        }

        // Intensity slider (0..100)
        binding.intensitySeek.progress = 0
        binding.intensitySeek.setOnSeekBarChangeListener(SimpleSeekBar { progress ->
            val tintName = binding.tintSpinner.selectedItem as String
            if (tintName == "None") {
                binding.overlayView.setTint(0x00000000, 0f)
            } else {
                binding.overlayView.setTint(currentTintColor(), progress / 100f)
            }
        })

        // When spinner changes, re-apply intensity with new color
        binding.tintSpinner.setSelection(0)
        binding.tintSpinner.setOnItemSelectedListener(SimpleItemSelected {
            val progress = binding.intensitySeek.progress
            val tintName = binding.tintSpinner.selectedItem as String
            if (tintName == "None") {
                binding.overlayView.setTint(0x00000000, 0f)
            } else {
                binding.overlayView.setTint(currentTintColor(), progress / 100f)
            }
        })

        // Ruler toggle
        binding.rulerSwitch.setOnCheckedChangeListener { _, isChecked ->
            binding.overlayView.setRulerEnabled(isChecked)
        }
    }

    companion object {
        const val EXTRA_IMAGE_URI = "extra_image_uri"
    }
}