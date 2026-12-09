package com.example.fridgemanager.data

import androidx.annotation.MainThread
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.FoodOutcome
import com.example.fridgemanager.food.isValidProductBarcode
import com.example.fridgemanager.food.productImageUrl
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

        return signedInUid().onSuccessTask { uid ->
            foodsFor(uid).add(newFoodFields(food)).continueWith { task -> task.result.id }
        }
    }

    private fun newFoodFields(food: Food): Map<String, Any> = buildMap {
        put("name", food.name.trim())
        put("category", food.category.trim())
        put("quantity", food.quantity.trim())
        put("expirationDate", food.expirationDate.toUtcDate())
        put("createdAt", FieldValue.serverTimestamp())
        food.barcode?.takeIf(::isValidProductBarcode)?.let { put("barcode", it) }
        productImageUrl(food.imageUrl)?.let { put("imageUrl", it) }
    }

    @MainThread
    fun updateQuantity(foodId: String, quantity: String): Task<Unit> = signedInUid().onSuccessTask { uid ->
        foodsFor(uid).document(foodId).update("quantity", quantity)
            .onSuccessTask { Tasks.forResult(Unit) }
    }

    @MainThread
    fun retireFood(foodId: String, outcome: FoodOutcome): Task<Unit> = signedInUid().onSuccessTask { uid ->
        foodsFor(uid).document(foodId).update("outcome", outcome.name)
            .onSuccessTask { Tasks.forResult(Unit) }
    }

    @MainThread
    fun retireAndRestock(food: Food, outcome: FoodOutcome): Task<Unit> = signedInUid().onSuccessTask { uid ->
        val shoppingItem = FirebaseShoppingStore.itemsFor(uid).document()
        firestore.runBatch { batch ->
            batch.update(foodsFor(uid).document(food.id), "outcome", outcome.name)
            batch.set(shoppingItem, FirebaseShoppingStore.fields(food.name, food.quantity, food.category))
        }.onSuccessTask { Tasks.forResult(Unit) }
    }

    @MainThread
    fun storePurchase(shoppingId: String, food: Food): Task<String> = signedInUid().onSuccessTask { uid ->
        val shoppingItem = FirebaseShoppingStore.itemsFor(uid).document(shoppingId)
        val newFood = foodsFor(uid).document()
        firestore.runTransaction { transaction ->
            check(transaction.get(shoppingItem).exists()) { "La compra ya salió de la lista." }
            transaction.set(newFood, newFoodFields(food))
            transaction.delete(shoppingItem)
            newFood.id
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
                    outcome = document.getString("outcome")?.let(FoodOutcome::valueOf),
                    barcode = (document.get("barcode") as? String)?.takeIf(::isValidProductBarcode),
                    imageUrl = productImageUrl(document.get("imageUrl") as? String),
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
