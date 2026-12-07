package com.example.fridgemanager.data

import com.example.fridgemanager.food.ShoppingItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges

internal object FirebaseShoppingStore {
    fun itemsFor(uid: String) =
        FirebaseFirestore.getInstance().collection("users").document(uid).collection("shopping")

    fun fields(name: String, quantity: String, category: String) =
        mapOf("name" to name.trim(), "quantity" to quantity.trim(), "category" to category.trim())

    fun observe(uid: String, onChange: (List<ShoppingItem>?) -> Unit) =
        itemsFor(uid).orderBy("name").addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                onChange(null)
            } else if (snapshot != null && !snapshot.metadata.hasPendingWrites()) {
                onChange(snapshot.documents.map { document ->
                    ShoppingItem(
                        id = document.id,
                        name = document.getString("name").orEmpty(),
                        quantity = document.getString("quantity").orEmpty(),
                        category = document.getString("category").orEmpty()
                    )
                })
            }
        }

    fun add(uid: String, name: String, quantity: String) =
        itemsFor(uid).add(fields(name, quantity, category = ""))

    fun remove(uid: String, id: String) = itemsFor(uid).document(id).delete()
}
