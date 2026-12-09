package com.example.fridgemanager.ui.fridge

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fridgemanager.data.CatalogProduct
import com.example.fridgemanager.data.ProductLookup
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.FoodOutcome
import com.example.fridgemanager.food.ShoppingItem
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.Tasks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.GregorianCalendar

@RunWith(AndroidJUnit4::class)
class FridgeViewModelTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val draft = Food("Manzana", "Fruta", "2 unidades", GregorianCalendar(2027, 0, 3))

    @Test
    fun addsConfirmedFoodWithoutReloadingOrSendingItTwice() {
        val write = TaskCompletionSource<String>()
        var reads = 0
        var writes = 0
        val existing = draft.copy(id = "existing", name = "Pera")
        val fridge = FridgeViewModel(
            loadFoods = {
                reads++
                Tasks.forResult(listOf(existing))
            },
            saveFood = {
                writes++
                write.task
            }
        )

        onMain { fridge.load() }
        onMain {
            fridge.openForm()
            fridge.save(draft)
            fridge.save(draft)
            assertTrue(fridge.isSaving)
            assertEquals(listOf(existing), fridge.foods)
            assertEquals(1, writes)
        }
        onMain { write.setResult("saved-id") }
        onMain {
            assertEquals(listOf(existing, draft.copy(id = "saved-id")), fridge.foods)
            assertEquals(1, reads)
            assertFalse(fridge.isSaving)
            assertFalse(fridge.formOpen)
        }
    }

    @Test
    fun scannedCodePrefillsFormAndOnlyConfirmationSavesIt() {
        val code = "01234565"
        val product = CatalogProduct(code, "Manzana")
        var saved: Food? = null
        val fridge = FridgeViewModel(
            loadFoods = { Tasks.forResult(emptyList()) },
            saveFood = {
                saved = it
                Tasks.forResult("scanned-id")
            },
            findProduct = {
                assertEquals(code, it)
                ProductLookup.Found(product)
            }
        )

        onMain { fridge.load() }
        onMain {
            fridge.scanBarcode { complete ->
                fridge.scanBarcode { error("El escáner ya está abierto") }
                complete(code, null)
            }
        }
        onMain {
            assertTrue(fridge.formOpen)
            assertFalse(fridge.barcodeScan.busy)
            assertEquals(product, fridge.barcodeScan.prefill?.product)
            assertEquals(null, saved)
            fridge.save(draft.copy(barcode = code))
        }
        onMain {
            assertEquals(code, saved?.barcode)
            assertEquals(code, fridge.foods.single().barcode)
            assertFalse(fridge.formOpen)
        }
    }

    @Test
    fun ignoresAnOldScanWhenTheFormWasClosed() {
        val fridge = FridgeViewModel(
            loadFoods = { Tasks.forResult(emptyList()) },
            findProduct = { error("Un escaneo cerrado no debe consultar el catálogo") }
        )
        lateinit var complete: (String?, Int?) -> Unit

        onMain { fridge.load() }
        onMain {
            fridge.openForm()
            fridge.scanBarcode { complete = it }
            fridge.closeForm()
            complete("01234565", null)
            assertFalse(fridge.formOpen)
            assertFalse(fridge.barcodeScan.busy)
            assertEquals(null, fridge.barcodeScan.prefill)
        }
    }

    @Test
    fun keepsFormOpenForRetryAfterSaveError() {
        val failedWrite = TaskCompletionSource<String>()
        val retryWrite = TaskCompletionSource<String>()
        var writes = 0
        val fridge = FridgeViewModel(
            loadFoods = { Tasks.forResult(emptyList()) },
            saveFood = { if (++writes == 1) failedWrite.task else retryWrite.task }
        )

        onMain { fridge.load() }
        onMain {
            fridge.openForm()
            fridge.save(draft)
            failedWrite.setException(IllegalStateException("Fallo de guardado simulado"))
        }
        onMain {
            assertTrue(fridge.formOpen)
            assertTrue(fridge.saveError)
            assertFalse(fridge.isSaving)
            assertTrue(fridge.foods.isEmpty())
            fridge.save(draft)
            assertFalse(fridge.saveError)
            retryWrite.setResult("retried-id")
        }
        onMain {
            assertEquals(listOf(draft.copy(id = "retried-id")), fridge.foods)
            assertFalse(fridge.formOpen)
        }
    }

    @Test
    fun updatesOnlySelectedQuantityAfterConfirmationAndAllowsRetry() {
        val failed = TaskCompletionSource<Unit>()
        val retry = TaskCompletionSource<Unit>()
        val food = draft.copy(id = "lettuce", name = "Lechuga")
        val other = draft.copy(id = "other")
        var writes = 0
        val fridge = FridgeViewModel(
            loadFoods = { Tasks.forResult(listOf(food, other)) },
            updateFoodQuantity = { id, quantity ->
                assertEquals(food.id, id)
                assertEquals("1 unidad", quantity)
                if (++writes == 1) failed.task else retry.task
            }
        )

        onMain { fridge.load() }
        onMain {
            fridge.openQuantityEditor(food)
            fridge.changeQuantity(" ")
            fridge.changeQuantity(" 1 unidad ")
            fridge.changeQuantity("1 unidad")
            assertEquals(1, writes)
            assertEquals(listOf(food, other), fridge.foods)
            failed.setException(IllegalStateException("Fallo simulado"))
        }
        onMain {
            assertTrue(fridge.saveError)
            assertEquals(food, fridge.editingFood)
            fridge.changeQuantity("1 unidad")
            retry.setResult(Unit)
        }
        onMain {
            assertEquals(listOf(food.copy(quantity = "1 unidad"), other), fridge.foods)
            assertEquals(null, fridge.editingFood)
            assertEquals(2, writes)
        }
    }

    @Test
    fun hidesRetiredFoodsAndCountsOnlyConfirmedDiscards() {
        val discarded = TaskCompletionSource<Unit>()
        val lettuce = draft.copy(id = "lettuce", name = "Lechuga")
        val banana = draft.copy(id = "banana", name = "Plátano")
        val fridge = FridgeViewModel(
            loadFoods = {
                Tasks.forResult(listOf(
                    lettuce, banana,
                    draft.copy(id = "previous", outcome = FoodOutcome.DISCARDED)
                ))
            },
            retireFood = { id, outcome ->
                when (outcome) {
                    FoodOutcome.CONSUMED -> {
                        assertEquals(banana.id, id)
                        Tasks.forResult(Unit)
                    }
                    FoodOutcome.DISCARDED -> {
                        assertEquals(lettuce.id, id)
                        discarded.task
                    }
                }
            }
        )

        onMain { fridge.load() }
        onMain {
            assertEquals(listOf(lettuce, banana), fridge.foods)
            assertEquals(1, fridge.discardedCount)
            fridge.openQuantityEditor(banana)
            fridge.recordOutcome(FoodOutcome.CONSUMED)
        }
        onMain {
            assertEquals(listOf(lettuce), fridge.foods)
            assertEquals(1, fridge.discardedCount)
            fridge.openQuantityEditor(lettuce)
            fridge.recordOutcome(FoodOutcome.DISCARDED)
            assertEquals(listOf(lettuce), fridge.foods)
            assertEquals(1, fridge.discardedCount)
            discarded.setResult(Unit)
        }
        onMain {
            assertTrue(fridge.foods.isEmpty())
            assertEquals(2, fridge.discardedCount)
        }
    }

    @Test
    fun purchaseUsesTheShoppingItemAndAddsOnlyTheConfirmedFood() {
        val item = ShoppingItem("pending", "Manzana", "2 unidades")
        val transaction = TaskCompletionSource<String>()
        var calls = 0
        val fridge = FridgeViewModel(
            loadFoods = { Tasks.forResult(emptyList()) },
            saveFood = { error("La compra debe usar la transacción") },
            storePurchase = { id, food ->
                assertEquals(item.id, id)
                assertEquals(draft, food)
                calls++
                transaction.task
            }
        )
        onMain { fridge.load() }
        onMain {
            fridge.openPurchase(item)
            assertEquals(item, fridge.purchase)
            fridge.closeForm()
            assertEquals(null, fridge.purchase)
            fridge.openPurchase(item)
            fridge.save(draft)
            fridge.save(draft)
            assertEquals(1, calls)
            assertTrue(fridge.foods.isEmpty())
            transaction.setResult("new-food")
        }
        onMain {
            assertEquals(listOf(draft.copy(id = "new-food")), fridge.foods)
            assertFalse(fridge.formOpen)
        }
    }

    @Test
    fun retiringWithRestockPassesTheOriginalFoodToTheAtomicWrite() {
        val food = draft.copy(id = "available")
        val fridge = FridgeViewModel(
            loadFoods = { Tasks.forResult(listOf(food)) },
            retireFood = { _, _ -> error("Se solicitó retirar y reponer juntos") },
            retireAndRestock = { selected, outcome ->
                assertEquals(food, selected)
                assertEquals(FoodOutcome.CONSUMED, outcome)
                Tasks.forResult(Unit)
            }
        )
        onMain { fridge.load() }
        onMain {
            fridge.openQuantityEditor(food)
            fridge.recordOutcome(FoodOutcome.CONSUMED, addToShopping = true)
        }
        onMain { assertTrue(fridge.foods.isEmpty()) }
    }

    @Test
    fun lateReadFromPreviousAccountCannotReplaceCurrentInventory() {
        val oldRead = TaskCompletionSource<List<Food>>()
        val newFood = draft.copy(id = "new", name = "Pera")
        var reads = 0
        val fridge = FridgeViewModel(
            loadFoods = { if (++reads == 1) oldRead.task else Tasks.forResult(listOf(newFood)) }
        )

        onMain {
            fridge.selectAccount("first")
            fridge.load()
            fridge.selectAccount("second")
            assertTrue(fridge.foods.isEmpty())
            fridge.load()
        }
        onMain { oldRead.setResult(listOf(draft.copy(id = "old"))) }
        onMain { assertEquals(listOf(newFood), fridge.foods) }
    }

    private fun onMain(action: () -> Unit) {
        // FutureTask propaga las aserciones al hilo de la prueba.
        val task = java.util.concurrent.FutureTask(action, Unit)
        instrumentation.runOnMainSync(task)
        task.get()
        instrumentation.waitForIdleSync()
    }
}
