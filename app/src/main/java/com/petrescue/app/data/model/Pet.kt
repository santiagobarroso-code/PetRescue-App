package com.petrescue.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Pet(
    @DocumentId val id: String = "",
    val uid: String = "",
    val nombre: String = "",
    val especie: String = "",
    val raza: String? = null,
    val edad: String? = null,
    val descripcion: String? = null,
    val fotoUrl: String? = null,
    val estado: String = "en_casa", // "en_casa" | "perdido"
    val creadoEn: Timestamp? = null
) {
    val isPerdido get() = estado == "perdido"
}
