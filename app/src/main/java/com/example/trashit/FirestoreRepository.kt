package com.example.trashit

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// ─── FIRESTORE REPOSITORY ─────────────────────────────────────────────────────
// Управлява цялата комуникация с Firebase базата данни
class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ─── ЗАПИС НА СИГНАЛ ──────────────────────────────────────────────────────
    // Записва сигнала в колекцията "reports" с автоматична дата и имейл на подателя
    fun saveReport(
        trashCanId: String,
        problemType: String,
        description: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val report = hashMapOf(
            "trashCanId" to trashCanId,
            "problemType" to problemType,
            "description" to description,
            // Датата се записва автоматично — потребителят не я въвежда ръчно
            "timestamp" to System.currentTimeMillis(),
            "resolved" to false,
            // Взима се от текущо влезлия потребител
            "userEmail" to (auth.currentUser?.email ?: "анонимен")
        )

        db.collection("reports")
            .add(report)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { exception -> onFailure(exception) }
    }
}