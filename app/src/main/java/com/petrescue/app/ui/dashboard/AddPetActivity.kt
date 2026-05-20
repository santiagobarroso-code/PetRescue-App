package com.petrescue.app.ui.dashboard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.petrescue.app.R
import com.petrescue.app.data.model.Pet
import com.petrescue.app.data.repository.FirebaseRepository
import com.petrescue.app.databinding.ActivityAddPetBinding
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class AddPetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPetBinding
    private val repo = FirebaseRepository()
    private var photoUri: Uri? = null
    private var cameraImageUri: Uri? = null

    // Resultado de galería
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { setPhoto(it) }
    }

    // Resultado de cámara
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) cameraImageUri?.let { setPhoto(it) }
    }

    // Permisos de cámara
    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera() else Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Nueva mascota"

        setupSpeciesSpinner()
        setupPhotoButtons()
        binding.btnSave.setOnClickListener { savePet() }
    }

    private fun setupSpeciesSpinner() {
        val especies = listOf("Perro", "Gato", "Conejo", "Otro")
        binding.spinnerSpecies.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, especies)
    }

    private fun setupPhotoButtons() {
        binding.cardPhoto.setOnClickListener { showPhotoOptions() }
        binding.btnChangePhoto.setOnClickListener { showPhotoOptions() }
    }

    private fun showPhotoOptions() {
        AlertDialog.Builder(this)
            .setTitle("Agregar foto")
            .setItems(arrayOf("📷 Tomar foto", "🖼️ Elegir de galería")) { _, which ->
                when (which) {
                    0 -> {
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                            == PackageManager.PERMISSION_GRANTED) launchCamera()
                        else cameraPermission.launch(Manifest.permission.CAMERA)
                    }
                    1 -> galleryLauncher.launch("image/*")
                }
            }.show()
    }

    private fun launchCamera() {
        val file = createImageFile()
        cameraImageUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        cameraLauncher.launch(cameraImageUri!!)
    }

    private fun createImageFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val dir   = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("PET_${stamp}_", ".jpg", dir)
    }

    private fun setPhoto(uri: Uri) {
        photoUri = uri
        Glide.with(this).load(uri).centerCrop().into(binding.ivPetPhoto)
        binding.tvPhotoHint.visibility  = View.GONE
        binding.btnChangePhoto.visibility = View.VISIBLE
    }

    private fun savePet() {
        val nombre = binding.etName.text.toString().trim()
        val especie = binding.spinnerSpecies.selectedItem.toString()
        if (nombre.isEmpty()) {
            binding.etName.error = "El nombre es obligatorio"
            return
        }
        val pet = Pet(
            nombre      = nombre,
            especie     = especie,
            raza        = binding.etBreed.text.toString().trim().ifEmpty { null },
            edad        = binding.etAge.text.toString().trim().ifEmpty { null },
            descripcion = binding.etDesc.text.toString().trim().ifEmpty { null }
        )
        setLoading(true)
        lifecycleScope.launch {
            val result = repo.addPet(pet, photoUri)
            setLoading(false)
            result.fold(
                onSuccess = {
                    Toast.makeText(this@AddPetActivity, "¡Mascota registrada! 🐾", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onFailure = {
                    Toast.makeText(this@AddPetActivity, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean { onBackPressedDispatcher.onBackPressed(); return true }
}
