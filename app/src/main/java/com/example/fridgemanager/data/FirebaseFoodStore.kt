package com.example.fridgemanager.data

import androidx.annotation.MainThread
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.toUtcDate
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.Calendar
import java.util.TimeZone

internal object FirebaseFoodStore {
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private fun signedInUid(): Task<String> {
        val session = FirebaseAccountStore.session
        return if (session != null && !session.isAnonymous) {
            Tasks.forResult(session.uid)
        } else {
            Tasks.forException(IllegalStateException("Inicia sesión para acceder a la nevera."))
        }
    }

    @MainThread
    fun saveFood(food: Food): Task<String> {
        if (food.id.isNotEmpty() ||
            food.name.isBlank() || food.category.isBlank() || food.quantity.isBlank()
        ) {
            return Tasks.forException(
                IllegalArgumentException("Se requiere un alimento nuevo con sus campos completos.")
            )
        }

        val fields = mapOf(
            "name" to food.name.trim(),
            "category" to food.category.trim(),
            "quantity" to food.quantity.trim(),
            "expirationDate" to food.expirationDate.toUtcDate(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        return signedInUid().onSuccessTask { uid ->
            foodsFor(uid).add(fields).continueWith { task -> task.result.id }
        }
    }

    @MainThread
    fun loadFoods(): Task<List<Food>> = signedInUid().onSuccessTask { uid ->
        foodsFor(uid).get(Source.SERVER).continueWith { task ->
            task.result.documents.map { document ->
                val expiration = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    time = checkNotNull(document.getDate("expirationDate"))
                }
                Food(
                    id = document.id,
                    name = checkNotNull(document.getString("name")),
                    category = checkNotNull(document.getString("category")),
                    quantity = checkNotNull(document.getString("quantity")),
                    expirationDate = expiration,
                    createdAt = checkNotNull(
                        document.getDate("createdAt", ServerTimestampBehavior.ESTIMATE)
                    )
                )
            }
        }
    }

    private fun foodsFor(uid: String) =
        firestore.collection("users").document(uid).collection("foods")
}
