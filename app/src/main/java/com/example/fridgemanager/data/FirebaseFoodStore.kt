package com.example.fridgemanager.data

import androidx.annotation.MainThread
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.toUtcDate
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.Calendar
import java.util.TimeZone

internal object FirebaseFoodStore {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private var signInTask: Task<FirebaseUser>? = null

    @MainThread
    private fun signedInUser(): Task<FirebaseUser> {
        auth.currentUser?.let { return Tasks.forResult(it) }
        signInTask?.takeUnless { it.isComplete }?.let { return it }

        return auth.signInAnonymously().continueWith { task ->
            checkNotNull(task.result.user)
        }.also { signInTask = it }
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
        return signedInUser().onSuccessTask { user ->
            foodsFor(user).add(fields).continueWith { task -> task.result.id }
        }
    }

    @MainThread
    fun loadFoods(): Task<List<Food>> = signedInUser().onSuccessTask { user ->
        foodsFor(user).get(Source.SERVER).continueWith { task ->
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

    private fun foodsFor(user: FirebaseUser) =
        firestore.collection("users").document(user.uid).collection("foods")
}
