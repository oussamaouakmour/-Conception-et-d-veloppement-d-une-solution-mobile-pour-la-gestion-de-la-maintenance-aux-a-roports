package com.airports.morocco.anomalies.data.repository

import com.airports.morocco.anomalies.data.models.Anomalie
import com.airports.morocco.anomalies.data.models.Equipement
import com.airports.morocco.anomalies.data.models.Intervention
import com.airports.morocco.anomalies.data.models.Utilisateur
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // ============= Authentification =============

    suspend fun login(email: String, password: String): Result<Utilisateur> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: return Result.failure(Exception("User ID not found"))

            val userDoc = db.collection("utilisateurs").document(userId).get().await()
            val utilisateur = userDoc.toObject(Utilisateur::class.java)

            if (utilisateur != null) {
                Result.success(utilisateur)
            } else {
                Result.failure(Exception("User data not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        nom: String,
        role: String,
        specialite: String
    ): Result<Utilisateur> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = result.user?.uid ?: return Result.failure(Exception("User ID not found"))

            val utilisateur = Utilisateur(
                id = userId,
                nom = nom,
                role = role,
                specialite = specialite,
                statut = "Disponible",
                password = password,
                email = email
            )

            db.collection("utilisateurs").document(userId).set(utilisateur).await()
            Result.success(utilisateur)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // دالة إنشاء حساب Admin إذا لم يكن موجوداً
    suspend fun createAdminIfNotExists() {
        try {
            val adminEmail = "admin@airport.ma"
            val adminPassword = "admin123"

            // محاولة تسجيل الدخول للتأكد من وجود الحساب
            val signInResult = login(adminEmail, adminPassword)

            if (signInResult.isFailure) {
                // الحساب غير موجود، نقوم بإنشائه
                val registerResult = register(
                    email = adminEmail,
                    password = adminPassword,
                    nom = "Administrateur Principal",
                    role = "Superviseur",
                    specialite = "Administration"
                )

                if (registerResult.isSuccess) {
                    android.util.Log.d("FirebaseRepo", "✅ Compte Admin créé avec succès!")
                    android.util.Log.d("FirebaseRepo", "📧 Email: $adminEmail")
                    android.util.Log.d("FirebaseRepo", "🔑 Mot de passe: $adminPassword")
                } else {
                    android.util.Log.d("FirebaseRepo", "❌ Erreur création: ${registerResult.exceptionOrNull()?.message}")
                }
            } else {
                android.util.Log.d("FirebaseRepo", "✅ Compte Admin existe déjà!")
            }
        } catch (e: Exception) {
            android.util.Log.d("FirebaseRepo", "❌ Erreur: ${e.message}")
        }
    }

    suspend fun getCurrentUser(): Utilisateur? {
        val userId = auth.currentUser?.uid ?: return null
        val userDoc = db.collection("utilisateurs").document(userId).get().await()
        return userDoc.toObject(Utilisateur::class.java)
    }

    fun logout() {
        auth.signOut()
    }

    // ============= Anomalies =============

    fun getAnomalies(): Flow<List<Anomalie>> = flow {
        val snapshot = db.collection("anomalies")
            .orderBy("dateCreationTicket", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
        val anomalies = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Anomalie::class.java)?.copy(id = doc.id)
        }
        emit(anomalies)
    }

    fun getAnomaliesByEtat(etat: String): Flow<List<Anomalie>> = flow {
        val snapshot = db.collection("anomalies")
            .whereEqualTo("etat", etat)
            .orderBy("dateCreationTicket", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
        val anomalies = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Anomalie::class.java)?.copy(id = doc.id)
        }
        emit(anomalies)
    }

    suspend fun addAnomalie(anomalie: Anomalie): Result<String> {
        return try {
            val id = UUID.randomUUID().toString()
            val numeroTicket = "TKT-${System.currentTimeMillis()}"
            val anomalieWithId = anomalie.copy(
                id = id,
                numeroTicket = numeroTicket,
                dateCreationTicket = Date()
            )
            db.collection("anomalies").document(id).set(anomalieWithId).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAnomalieEtat(anomalieId: String, etat: String): Result<Unit> {
        return try {
            db.collection("anomalies").document(anomalieId).update("etat", etat).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============= Equipements =============

    fun getEquipements(): Flow<List<Equipement>> = flow {
        val snapshot = db.collection("equipements").get().await()
        val equipements = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Equipement::class.java)?.copy(id = doc.id)
        }
        emit(equipements)
    }

    suspend fun updateEquipementSante(equipementId: String, sante: String): Result<Unit> {
        return try {
            db.collection("equipements").document(equipementId).update("sante", sante).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============= Interventions =============

    suspend fun addIntervention(intervention: Intervention): Result<String> {
        return try {
            val id = UUID.randomUUID().toString()
            val interventionWithId = intervention.copy(
                id = id,
                heureDebut = Date()
            )
            db.collection("interventions").document(id).set(interventionWithId).await()

            updateAnomalieEtat(intervention.anomalieId, "En cours")

            db.collection("utilisateurs").document(intervention.technicienId)
                .update("statut", "Occupé").await()

            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeIntervention(
        interventionId: String,
        anomalieId: String,
        description: String
    ): Result<Unit> {
        return try {
            db.collection("interventions").document(interventionId).update(
                "heureFin", Date(),
                "description", description
            ).await()

            updateAnomalieEtat(anomalieId, "Résolue")

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getInterventionsByTechnicien(technicienId: String): Flow<List<Intervention>> = flow {
        val snapshot = db.collection("interventions")
            .whereEqualTo("technicienId", technicienId)
            .orderBy("heureDebut", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
        val interventions = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Intervention::class.java)?.copy(id = doc.id)
        }
        emit(interventions)
    }

    // ============= Utilisateurs =============

    fun getTechniciens(): Flow<List<Utilisateur>> = flow {
        val snapshot = db.collection("utilisateurs")
            .whereEqualTo("role", "Technicien")
            .get()
            .await()
        val techniciens = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Utilisateur::class.java)?.copy(id = doc.id)
        }
        emit(techniciens)
    }

    suspend fun updateTechnicienStatut(technicienId: String, statut: String): Result<Unit> {
        return try {
            db.collection("utilisateurs").document(technicienId).update("statut", statut).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============= Dashboard Stats =============

    suspend fun getDashboardStats(): DashboardStats {
        val anomaliesSnapshot = db.collection("anomalies").get().await()
        val anomalies = anomaliesSnapshot.documents

        val equipementsSnapshot = db.collection("equipements").get().await()
        val equipements = equipementsSnapshot.documents

        val interventionsEnCours = db.collection("interventions")
            .whereEqualTo("heureFin", null)
            .get()
            .await()

        val techniciensDisponibles = db.collection("utilisateurs")
            .whereEqualTo("role", "Technicien")
            .whereEqualTo("statut", "Disponible")
            .get()
            .await()

        return DashboardStats(
            totalAnomalies = anomalies.size,
            anomaliesHaute = anomalies.count { it.getString("gravite") == "Haute" },
            anomaliesMoyenne = anomalies.count { it.getString("gravite") == "Moyenne" },
            anomaliesFaible = anomalies.count { it.getString("gravite") == "Faible" },
            anomaliesEnAttente = anomalies.count { it.getString("etat") == "En attente" },
            anomaliesEnCours = anomalies.count { it.getString("etat") == "En cours" },
            anomaliesResolues = anomalies.count { it.getString("etat") == "Résolue" },
            totalEquipements = equipements.size,
            equipementsCritiques = equipements.count { it.getString("sante") == "Critique" },
            interventionsEnCours = interventionsEnCours.size(),
            techniciensDisponibles = techniciensDisponibles.size()
        )
    }
}

data class DashboardStats(
    val totalAnomalies: Int = 0,
    val anomaliesHaute: Int = 0,
    val anomaliesMoyenne: Int = 0,
    val anomaliesFaible: Int = 0,
    val anomaliesEnAttente: Int = 0,
    val anomaliesEnCours: Int = 0,
    val anomaliesResolues: Int = 0,
    val totalEquipements: Int = 0,
    val equipementsCritiques: Int = 0,
    val interventionsEnCours: Int = 0,
    val techniciensDisponibles: Int = 0
)