package com.petrescue.app.ui.map

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.petrescue.app.R
import com.petrescue.app.data.model.Avistamiento
import com.petrescue.app.databinding.ItemAvistamientoBinding
import java.util.concurrent.TimeUnit

class AvistamientoAdapter(
    private val onClick: (Avistamiento) -> Unit
) : ListAdapter<Avistamiento, AvistamientoAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemAvistamientoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    inner class VH(private val b: ItemAvistamientoBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(av: Avistamiento) {
            b.tvDesc.text     = av.descripcion.take(60) + if (av.descripcion.length > 60) "…" else ""
            b.tvLocation.text = av.direccion ?: "Puebla, México"
            b.tvTime.text     = timeAgo(av.creadoEn?.toDate()?.time ?: 0)
            b.tvTipo.text     = when (av.tipo) {
                "perdido"    -> "🔴 Perdido"
                "avistado"   -> "🟡 Avistado"
                "encontrado" -> "🟢 Encontrado"
                else -> av.tipo
            }
            av.telefono?.let { b.tvTel.text = "📞 $it" }

            if (av.fotoUrl != null) {
                Glide.with(b.root).load(av.fotoUrl).centerCrop()
                    .placeholder(R.drawable.ic_pet_placeholder).into(b.ivFoto)
            } else {
                b.ivFoto.setImageResource(R.drawable.ic_pet_placeholder)
            }
            b.root.setOnClickListener { onClick(av) }
        }
    }

    private fun timeAgo(millis: Long): String {
        if (millis == 0L) return "Ahora"
        val diff = System.currentTimeMillis() - millis
        return when {
            diff < 60_000              -> "Hace un momento"
            diff < 3_600_000           -> "Hace ${TimeUnit.MILLISECONDS.toMinutes(diff)} min"
            diff < 86_400_000          -> "Hace ${TimeUnit.MILLISECONDS.toHours(diff)} h"
            else                       -> "Hace ${TimeUnit.MILLISECONDS.toDays(diff)} días"
        }
    }

    class Diff : DiffUtil.ItemCallback<Avistamiento>() {
        override fun areItemsTheSame(a: Avistamiento, b: Avistamiento) = a.id == b.id
        override fun areContentsTheSame(a: Avistamiento, b: Avistamiento) = a == b
    }
}
