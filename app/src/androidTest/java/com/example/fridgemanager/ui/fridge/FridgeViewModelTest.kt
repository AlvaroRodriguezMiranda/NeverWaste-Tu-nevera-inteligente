package com.example.fridgemanager.ui.fridge

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fridgemanager.food.Food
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
