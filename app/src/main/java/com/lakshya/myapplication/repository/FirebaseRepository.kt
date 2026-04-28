package com.lakshya.myapplication.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.lakshya.myapplication.data.Incident
import com.lakshya.myapplication.data.RemoteTrigger
import com.lakshya.myapplication.data.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid
    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    suspend fun signUp(email: String, pass: String) {
        auth.createUserWithEmailAndPassword(email, pass).await()
    }

    suspend fun signIn(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass).await()
    }

    suspend fun signInWithCredential(credential: AuthCredential) {
        auth.signInWithCredential(credential).await()
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun saveUser(user: User) {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Cannot save user: not logged in")

        val data = mapOf(
            "name" to user.name,
            "dob" to user.dob,
            "gender" to user.gender,
            "bloodGroup" to user.bloodGroup,
            "phone" to user.phone,
            "emergencyContactName" to user.emergencyContactName,
            "emergencyContactPhone" to user.emergencyContactPhone,
            "medicalHistory" to user.medicalHistory,
            "otherConditions" to user.otherConditions,
            "medicalFiles" to user.medicalFiles,
            "isOnboarded" to user.isOnboarded
        )

        withTimeout(10_000L) {
            firestore.collection("users").document(uid).set(data).await()
        }
    }

    suspend fun getUser(userId: String): User? {
        return try {
            withTimeout(10_000L) {
                firestore.collection("users").document(userId).get().await()
                    .toObject(User::class.java)
            }
        } catch (e: Exception) {
            Log.e("Medlink", "getUser failed: ${e.message}")
            null
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun triggerEmergency(context: Context, source: String, userName: String) {
        val uid = auth.currentUser?.uid ?: return
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        try {
            val location: Location? = try {
                fusedLocationClient.lastLocation.await()
            } catch (e: Exception) { null }

            val incident = Incident(
                userId = uid,
                userName = userName,
                latitude = location?.latitude ?: 0.0,
                longitude = location?.longitude ?: 0.0,
                source = source
            )
            withTimeout(10_000L) {
                firestore.collection("incidents").add(incident).await()
            }
            Log.d("Medlink", "Emergency triggered for $userName via $source")
        } catch (e: Exception) {
            Log.e("Medlink", "Error triggering emergency", e)
        }
    }

    fun getIncidents(): Flow<List<Incident>> = callbackFlow {
        val subscription = firestore.collection("incidents")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val incidents = snapshot.toObjects(Incident::class.java)
                    trySend(incidents)
                }
            }
        awaitClose { subscription.remove() }
    }

    fun listenToRemoteTrigger(onTrigger: (String) -> Unit): ListenerRegistration {
        return firestore.collection("remote_triggers").document("demo_trigger")
            .addSnapshotListener { snapshot, _ ->
                val trigger = snapshot?.toObject(RemoteTrigger::class.java)
                if (trigger?.active == true) {
                    onTrigger(trigger.type)
                    firestore.collection("remote_triggers").document("demo_trigger")
                        .update("active", false)
                }
            }
    }

    suspend fun simulateTrigger(type: String) {
        firestore.collection("remote_triggers").document("demo_trigger")
            .set(RemoteTrigger(type = type, active = true)).await()
    }
}