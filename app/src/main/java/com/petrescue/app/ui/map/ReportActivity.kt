package com.petrescue.app.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.os.Environment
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
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.petrescue.app.R
import com.petrescue.app.data.model.Avistamiento
import com.petrescue.app.data.repository.FirebaseRepository
import com.petrescue.app.databinding.ActivityReportBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ReportActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityReportBinding
    private lateinit var pickMap: GoogleMap
    private val repo = FirebaseRepository()
    private var selectedLatLng: LatLng? = null
    private var photoUri: Uri? = null
    private var cameraUri: Uri? = null

    private val PUEBLA = LatLng(19.0414, -98.2063)

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { setPhoto(it) } }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success -> if (success) cameraUri?.let { setPhoto(it) } }

    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.any { it }) useMyLocation()
        else Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
    }

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { if (it) launchCamera() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Reportar avistamiento"

        setupSpinner()
        setupPhotoButton()
        binding.btnMyLocation.setOnClickListener { requestLocation() }
        binding.btnSave.setOnClickListener { saveReport() }

        val mapFrag = supportFragmentManager.findFragmentById(R.id.pickMap) as SupportMapFragment
        mapFrag.getMapAsync(this)
    }

    override fun onMapReady(gm: GoogleMap) {
        pickMap = gm
        pickMap.moveCamera(CameraUpdateFactory.newLatLngZoom(PUEBLA, 13f))
        pickMap.uiSettings.isZoomControlsEnabled = true
        pickMap.setOnMapClickListener { latlng -> setLocation(latlng) }
    }

    private fun setupSpinner() {
        val tipos = listOf("🔴 Mascota perdida (soy el dueño)", "🟡 Vi una mascota sin dueño", "🟢 Encontré a una mascota")
        binding.spinnerTipo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tipos)
    }

    private fun setupPhotoButton() {
        binding.cardPhoto.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Agregar foto")
                .setItems(arrayOf("📷 Tomar foto", "🖼️ Elegir de galería")) { _, which ->
                    when (which) {
                        0 -> {
                            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
                                launchCamera()
                            else cameraPermission.launch(Manifest.permission.CAMERA)
                        }
                        1 -> galleryLauncher.launch("image/*")
                    }
                }.show()
        }
    }

    private fun launchCamera() {
        val file = File.createTempFile(
            "AV_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}_", ".jpg",
            getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        )
        cameraUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        cameraLauncher.launch(cameraUri!!)
    }

    private fun setPhoto(uri: Uri) {
        photoUri = uri
        Glide.with(this).load(uri).centerCrop().into(binding.ivFoto)
        binding.tvPhotoHint.visibility = View.GONE
    }

    private fun requestLocation() {
        val perms = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (perms.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED })
            useMyLocation()
        else locationPermission.launch(perms)
    }

    private fun useMyLocation() {
        lifecycleScope.launch {
            try {
                val client = LocationServices.getFusedLocationProviderClient(this@ReportActivity)
                val loc = client.lastLocation.await()
                if (loc != null) setLocation(LatLng(loc.latitude, loc.longitude))
                else Toast.makeText(this@ReportActivity, "No se pudo obtener ubicación", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ReportActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setLocation(latlng: LatLng) {
        selectedLatLng = latlng
        pickMap.clear()
        pickMap.addMarker(MarkerOptions().position(latlng))
        pickMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latlng, 16f))
        binding.tvCoords.text = "📌 ${String.format("%.5f", latlng.latitude)}, ${String.format("%.5f", latlng.longitude)}"
    }

    private fun getTipoValue() = when (binding.spinnerTipo.selectedItemPosition) {
        0 -> "perdido"; 1 -> "avistado"; else -> "encontrado"
    }

    private fun getDireccion(latlng: LatLng): String {
        return try {
            val geo = Geocoder(this, Locale("es", "MX"))
            @Suppress("DEPRECATION")
            val addr = geo.getFromLocation(latlng.latitude, latlng.longitude, 1)?.firstOrNull()
            listOfNotNull(addr?.thoroughfare, addr?.subLocality, addr?.locality)
                .joinToString(", ").ifEmpty { "Puebla, México" }
        } catch (e: Exception) { "Puebla, México" }
    }

    private fun saveReport() {
        val desc = binding.etDesc.text.toString().trim()
        if (desc.isEmpty()) { binding.etDesc.error = "Describe a la mascota"; return }
        if (selectedLatLng == null) { Toast.makeText(this, "Marca la ubicación en el mapa", Toast.LENGTH_SHORT).show(); return }

        val av = Avistamiento(
            tipo        = getTipoValue(),
            descripcion = desc,
            telefono    = binding.etTel.text.toString().trim().ifEmpty { null },
            lat         = selectedLatLng!!.latitude,
            lng         = selectedLatLng!!.longitude,
            direccion   = getDireccion(selectedLatLng!!)
        )
        setLoading(true)
        lifecycleScope.launch {
            val result = repo.addAvistamiento(av, photoUri)
            setLoading(false)
            result.fold(
                onSuccess = { Toast.makeText(this@ReportActivity, "¡Reporte enviado! 📍", Toast.LENGTH_SHORT).show(); finish() },
                onFailure = { Toast.makeText(this@ReportActivity, "Error: ${it.message}", Toast.LENGTH_LONG).show() }
            )
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean { onBackPressedDispatcher.onBackPressed(); return true }
}
