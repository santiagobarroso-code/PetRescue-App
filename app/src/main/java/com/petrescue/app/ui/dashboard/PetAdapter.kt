package com.petrescue.app.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.petrescue.app.R
import com.petrescue.app.data.model.Pet
import com.petrescue.app.databinding.ItemPetBinding

class PetAdapter(
    private val onToggleLost: (Pet) -> Unit,
    private val onDelete:     (Pet) -> Unit
) : ListAdapter<Pet, PetAdapter.PetViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val binding = ItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PetViewHolder(private val binding: ItemPetBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pet: Pet) {
            binding.tvPetName.text    = pet.nombre
            binding.tvPetSpecies.text = pet.especie
            binding.tvPetMeta.text    = listOfNotNull(
                pet.raza,
                pet.edad?.let { "$it años" }
            ).joinToString(" · ").ifEmpty { "Sin datos adicionales" }

            // Foto
            if (pet.fotoUrl != null) {
                Glide.with(binding.root)
                    .load(pet.fotoUrl)
                    .centerCrop()
                    .placeholder(R.drawable.ic_pet_placeholder)
                    .into(binding.ivPetPhoto)
            } else {
                binding.ivPetPhoto.setImageResource(R.drawable.ic_pet_placeholder)
            }

            // Estado
            val ctx = binding.root.context
            if (pet.isPerdido) {
                binding.chipStatus.text = "🔴 Perdido"
                binding.chipStatus.setChipBackgroundColorResource(R.color.red_pale)
                binding.chipStatus.setTextColor(ContextCompat.getColor(ctx, R.color.red))
                binding.btnToggleLost.text = "✅ Encontrado"
                binding.btnToggleLost.setBackgroundColor(ContextCompat.getColor(ctx, R.color.green_pale))
                binding.btnToggleLost.setTextColor(ContextCompat.getColor(ctx, R.color.green))
            } else {
                binding.chipStatus.text = "✅ En casa"
                binding.chipStatus.setChipBackgroundColorResource(R.color.green_pale)
                binding.chipStatus.setTextColor(ContextCompat.getColor(ctx, R.color.green))
                binding.btnToggleLost.text = "🔴 Reportar perdido"
                binding.btnToggleLost.setBackgroundColor(ContextCompat.getColor(ctx, R.color.red_pale))
                binding.btnToggleLost.setTextColor(ContextCompat.getColor(ctx, R.color.red))
            }

            binding.btnToggleLost.setOnClickListener { onToggleLost(pet) }
            binding.btnDelete.setOnClickListener     { onDelete(pet) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Pet>() {
        override fun areItemsTheSame(a: Pet, b: Pet)    = a.id == b.id
        override fun areContentsTheSame(a: Pet, b: Pet) = a == b
    }
}
