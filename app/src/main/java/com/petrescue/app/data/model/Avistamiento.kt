package com.petrescue.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Avistamiento(
    @DocumentId val id: String = "",
    val uid: String = "",
    val tipo: String = "avistado",   // "perdido" | "avistado" | "encontrado"
    val descripcion: String = "",
    val telefono: String? = null,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val direccion: String? = null,
    val fotoUrl: String? = null,
    val reportadoPor: String? = null,
    val creadoEn: Timestamp? = null
)
