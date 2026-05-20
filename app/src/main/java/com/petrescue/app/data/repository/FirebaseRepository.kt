package com.petrescue.app.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.petrescue.app.data.model.Avistamiento
import com.petrescue.app.data.model.Pet
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth    = FirebaseAuth.getInstance()
    private val db      = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser

    // ── AUTH ────────────────────────────────────────────────

    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!
            // Actualizar nombre
            user.updateProfile(userProfileChangeRequest { displayName = name }).await()
            // Guardar en Firestore
            db.collection("usuarios").document(user.uid).set(
                mapOf(
                    "nombre"   to name,
                    "email"    to email,
                    "ciudad"   to "Puebla",
                    "creadoEn" to com.google.firebase.Timestamp.now()
                )
            ).await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() = auth.signOut()

    // ── MASCOTAS ─────────────────────────────────────────────

    fun getPetsFlow(): Flow<List<Pet>> = callbackFlow {
        val uid = currentUser?.uid ?: run { trySend(emptyList()); close(); return@callbackFlow }
        val listener = db.collection("mascotas")
            .whereEqualTo("uid", uid)
            .orderBy("creadoEn", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) return@addSnapshotListener
                val pets = snap?.documents?.mapNotNull { it.toObject(Pet::class.java) } ?: emptyList()
                trySend(pets)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addPet(pet: Pet, photoUri: Uri?): Result<Unit> {
        return try {
            var fotoUrl: String? = null
            if (photoUri != null) {
                val ref = storage.reference.child("mascotas/${currentUser!!.uid}/${System.currentTimeMillis()}")
                ref.putFile(photoUri).await()
                fotoUrl = ref.downloadUrl.await().toString()
            }
            val data = mapOf(
                "uid"         to (currentUser?.uid ?: ""),
                "nombre"      to pet.nombre,
                "especie"     to pet.especie,
                "raza"        to pet.raza,
                "edad"        to pet.edad,
                "descripcion" to pet.descripcion,
                "fotoUrl"     to fotoUrl,
                "estado"      to "en_casa",
                "creadoEn"    to com.google.firebase.Timestamp.now()
            )
            db.collection("mascotas").add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePetStatus(petId: String, estado: String): Result<Unit> {
        return try {
            db.collection("mascotas").document(petId).update("estado", estado).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePet(petId: String): Result<Unit> {
        return try {
            db.collection("mascotas").document(petId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── AVISTAMIENTOS ─────────────────────────────────────────

    fun getAvistamientosFlow(): Flow<List<Avistamiento>> = callbackFlow {
        val listener = db.collection("avistamientos")
            .orderBy("creadoEn", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) return@addSnapshotListener
                val list = snap?.documents?.mapNotNull { it.toObject(Avistamiento::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addAvistamiento(av: Avistamiento, photoUri: Uri?): Result<Unit> {
        return try {
            var fotoUrl: String? = null
            if (photoUri != null) {
                val uid = currentUser?.uid ?: "anon"
                val ref = storage.reference.child("avistamientos/$uid/${System.currentTimeMillis()}")
                ref.putFile(photoUri).await()
                fotoUrl = ref.downloadUrl.await().toString()
            }
            val data = mapOf(
                "uid"          to (currentUser?.uid ?: ""),
                "tipo"         to av.tipo,
                "descripcion"  to av.descripcion,
                "telefono"     to av.telefono,
                "lat"          to av.lat,
                "lng"          to av.lng,
                "direccion"    to av.direccion,
                "fotoUrl"      to fotoUrl,
                "reportadoPor" to (currentUser?.displayName ?: currentUser?.email ?: ""),
                "creadoEn"     to com.google.firebase.Timestamp.now()
            )
            db.collection("avistamientos").add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── FCM TOKEN ─────────────────────────────────────────────

    suspend fun saveFcmToken(token: String) {
        val uid = currentUser?.uid ?: return
        db.collection("usuarios").document(uid)
            .update("fcmToken", token, "notifActivas", true)
            .await()
    }
}
