package com.petrescue.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.petrescue.app.R
import com.petrescue.app.data.model.Pet
import com.petrescue.app.data.repository.FirebaseRepository
import com.petrescue.app.databinding.ActivityMainBinding
import com.petrescue.app.ui.auth.AuthActivity
import com.petrescue.app.ui.map.MapActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val repo    = FirebaseRepository()
    private lateinit var adapter: PetAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        // Nombre del usuario
        val user = repo.currentUser
        binding.tvWelcome.text = "Hola, ${user?.displayName ?: "bienvenido"} 👋"

        setupRecycler()
        observePets()
        setupFab()
        setupMapBanner()
    }

    private fun setupRecycler() {
        adapter = PetAdapter(
            onToggleLost = { pet -> toggleLost(pet) },
            onDelete     = { pet -> confirmDelete(pet) }
        )
        binding.rvPets.layoutManager = LinearLayoutManager(this)
        binding.rvPets.adapter = adapter
    }

    private fun observePets() {
        lifecycleScope.launch {
            repo.getPetsFlow().collectLatest { pets ->
                binding.progressBar.visibility = View.GONE
                if (pets.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvPets.visibility      = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvPets.visibility      = View.VISIBLE
                    adapter.submitList(pets)
                }
                // Stats
                binding.tvStatTotal.text = pets.size.toString()
                binding.tvStatLost.text  = pets.count { it.isPerdido }.toString()
                binding.tvStatSafe.text  = pets.count { !it.isPerdido }.toString()
            }
        }
    }

    private fun setupFab() {
        binding.fabAddPet.setOnClickListener {
            startActivity(Intent(this, AddPetActivity::class.java))
        }
        binding.btnAddFirst.setOnClickListener {
            startActivity(Intent(this, AddPetActivity::class.java))
        }
    }

    private fun setupMapBanner() {
        binding.cardMap.setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }
    }

    private fun toggleLost(pet: Pet) {
        val nuevoEstado = if (pet.isPerdido) "en_casa" else "perdido"
        lifecycleScope.launch {
            repo.updatePetStatus(pet.id, nuevoEstado)
            val msg = if (nuevoEstado == "perdido")
                "Reporte activado. La comunidad fue notificada 📣"
            else
                "¡${pet.nombre} está en casa! 🎉"
            showSnackbar(msg)
        }
    }

    private fun confirmDelete(pet: Pet) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar mascota")
            .setMessage("¿Seguro que quieres eliminar a ${pet.nombre}?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch { repo.deletePet(pet.id) }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showSnackbar(msg: String) {
        com.google.android.material.snackbar.Snackbar
            .make(binding.root, msg, com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_map -> {
                startActivity(Intent(this, MapActivity::class.java)); true
            }
            R.id.action_logout -> {
                repo.logout()
                startActivity(Intent(this, AuthActivity::class.java))
                finishAffinity()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
