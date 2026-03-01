package com.example.projectglow2

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.projectglow2.databinding.ActivityFileShareBinding
import java.io.File
import android.content.Intent

class FileShare : AppCompatActivity() {

    private lateinit var binding: ActivityFileShareBinding
    private var photoUri: Uri? = null

    private val takePictureLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                val intent = Intent(this, EditPhotoActivity::class.java).apply {
                    putExtra(EditPhotoActivity.EXTRA_IMAGE_URI, photoUri.toString())
                }
                startActivity(intent)
            } else {
                // User cancelled; you can delete temp file if you want
            }
        }

    private val pickPngLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                // ✅ picked PNG uri
                // binding.previewImageView.setImageURI(it)
                // TODO: upload/share it
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFileShareBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.takePhotoButton.setOnClickListener {
            photoUri = createImageUri()
            takePictureLauncher.launch(photoUri)
        }

        binding.uploadPngButton.setOnClickListener {
            pickPngLauncher.launch("image/png")
        }
    }

    private fun createImageUri(): Uri {
        val dir = File(cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file
        )
    }
}