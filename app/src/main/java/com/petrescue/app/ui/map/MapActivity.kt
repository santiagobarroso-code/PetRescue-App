package com.petrescue.app.ui.map

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.petrescue.app.R
import com.petrescue.app.data.model.Avistamiento
import com.petrescue.app.data.repository.FirebaseRepository
import com.petrescue.app.databinding.ActivityMapBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapBinding
    private lateinit var map: GoogleMap
    private val repo = FirebaseRepository()
    private lateinit var adapter: AvistamientoAdapter
    private val markers = mutableMapOf<String, Marker>()
    private var allAvistamientos = listOf<Avistamiento>()
    private var currentFilter = "todos"

    private val PUEBLA = LatLng(19.0414, -98.2063)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mapa de avistamientos"

        setupMap()
        setupRecycler()
        setupFilters()
        binding.fabReport.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(PUEBLA, 13f))
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isMapToolbarEnabled   = false
        observeAvistamientos()
    }

    private fun setupRecycler() {
        adapter = AvistamientoAdapter { av ->
            // Clic en tarjeta → volar al marcador
            if (av.lat != 0.0 && av.lng != 0.0) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(av.lat, av.lng), 16f))
                markers[av.id]?.showInfoWindow()
            }
        }
        binding.rvAvistamientos.layoutManager = LinearLayoutManager(this)
        binding.rvAvistamientos.adapter = adapter
    }

    private fun setupFilters() {
        val chips = mapOf(
            "todos"      to binding.chipTodos,
            "perdido"    to binding.chipPerdido,
            "avistado"   to binding.chipAvistado,
            "encontrado" to binding.chipEncontrado
        )
        chips.forEach { (tipo, chip) ->
            chip.setOnClickListener {
                chips.values.forEach { it.isChecked = false }
                chip.isChecked = true
                currentFilter = tipo
                renderFiltered()
            }
        }
        binding.chipTodos.isChecked = true
    }

    private fun observeAvistamientos() {
        lifecycleScope.launch {
            repo.getAvistamientosFlow().collectLatest { list ->
                allAvistamientos = list
                binding.progressBar.visibility = View.GONE
                renderFiltered()
            }
        }
    }

    private fun renderFiltered() {
        val filtered = if (currentFilter == "todos") allAvistamientos
        else allAvistamientos.filter { it.tipo == currentFilter }

        binding.tvCount.text = "${filtered.size} reportes"
        adapter.submitList(filtered)

        // Limpiar y redibujar marcadores
        markers.values.forEach { it.remove() }
        markers.clear()

        filtered.forEach { av ->
            if (av.lat == 0.0 && av.lng == 0.0) return@forEach
            val color = when (av.tipo) {
                "perdido"    -> BitmapDescriptorFactory.HUE_RED
                "avistado"   -> BitmapDescriptorFactory.HUE_YELLOW
                "encontrado" -> BitmapDescriptorFactory.HUE_GREEN
                else         -> BitmapDescriptorFactory.HUE_ORANGE
            }
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(av.lat, av.lng))
                    .title(labelTipo(av.tipo))
                    .snippet(av.descripcion.take(60))
                    .icon(BitmapDescriptorFactory.defaultMarker(color))
            )
            marker?.tag = av.id
            marker?.let { markers[av.id] = it }
        }
    }

    private fun labelTipo(tipo: String) = when (tipo) {
        "perdido"    -> "🔴 Perdido"
        "avistado"   -> "🟡 Avistado"
        "encontrado" -> "🟢 Encontrado"
        else -> tipo
    }

    override fun onSupportNavigateUp(): Boolean { onBackPressedDispatcher.onBackPressed(); return true }
}
