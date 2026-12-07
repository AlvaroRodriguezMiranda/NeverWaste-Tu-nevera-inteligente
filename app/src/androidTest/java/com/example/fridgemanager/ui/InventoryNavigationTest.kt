package com.example.fridgemanager.ui

import android.os.Build
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fridgemanager.R
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.FoodOutcome
import com.example.fridgemanager.ui.fridge.AddFoodDialog
import com.example.fridgemanager.ui.fridge.ChangeQuantityDialog
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class InventoryNavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun opensFridgeFirstAndRestoresFilterAfterVisitingStatistics() {
        val today = Calendar.getInstance()
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val later = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 30) }
        val foods = listOf(Food("Yogur", "Lácteos", "1 unidad", tomorrow), Food("Arroz", "Despensa", "500 g", later))

        showInventory(foods, today).use { scenario ->
            requireNode("Yogur")
            click(R.string.fridge_filter_expiring)
            click(R.string.statistics_title)
            requireNode(label(R.string.statistics_expiration))
            requireNode("Lácteos")

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            requireNode("Yogur")
            assertTrue(findNode("Arroz") == null)
        }
    }

    @Test
    fun addFromEmptyStatisticsReturnsToFridge() {
        var addCalls = 0
        showInventory(emptyList(), Calendar.getInstance(), onAdd = { addCalls++ }).use { scenario ->
            click(R.string.statistics_title)
            requireNode(label(R.string.statistics_empty_title))
            click(R.string.add_food)
            requireNode(label(R.string.fridge_empty_title))
            scenario.onActivity { assertEquals(1, addCalls) }
        }
    }

    @Test
    fun returnsHomeWhenPressingBackFromShopping() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    FridgeManagerTheme {
                        InventoryNavigation(
                            emptyList(), Calendar.getInstance(), statusMessage = null,
                            onAdd = {}, onSignOut = {},
                            shoppingContent = { Text(stringResource(R.string.shopping_title)) }
                        )
                    }
                }
            }
            click(R.string.shopping_tab)
            requireNode(label(R.string.shopping_title))
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            requireNode(label(R.string.fridge_empty_title))
        }
    }

    @Test
    fun savingZeroAsksForOutcomeBeforeRetiringFood() {
        var outcome: FoodOutcome? = null
        val food = Food("Lechuga", "Verduras", "0 unidades", Calendar.getInstance(), id = "lettuce")
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    FridgeManagerTheme {
                        ChangeQuantityDialog(
                            food, isSaving = false, saveError = false, onDismiss = {},
                            onSave = { error("Cero requiere confirmación") },
                            onRecordOutcome = { outcome = it }
                        )
                    }
                }
            }
            click(R.string.food_save)
            requireNode(label(R.string.food_consumed))
            scenario.onActivity { assertEquals(null, outcome) }
            click(R.string.food_discarded)
            scenario.onActivity { assertEquals(FoodOutcome.DISCARDED, outcome) }
        }
    }

    @Test
    fun categoryMenuAppliesTheSelectedOptionToTheForm() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    FridgeManagerTheme {
                        AddFoodDialog(false, false, onDismiss = {}, onSave = {})
                    }
                }
            }
            click(R.string.food_category)
            requireNode("Frutas")
            click("Legumbres")
            requireNode(label(R.string.food_quantity))
            requireNode("Legumbres")
        }
    }

    private fun showInventory(
        foods: List<Food>,
        today: Calendar,
        onAdd: () -> Unit = {}
    ): ActivityScenario<ComponentActivity> =
        ActivityScenario.launch(ComponentActivity::class.java).onActivity { activity ->
            activity.setContent {
                FridgeManagerTheme {
                    InventoryNavigation(foods, today, statusMessage = null, onAdd = onAdd, onSignOut = {})
                }
            }
        }

    private fun label(id: Int) = instrumentation.targetContext.getString(id)

    private fun click(id: Int) = click(label(id))

    private fun click(text: String) {
        val node = requireNode(text)
        val clickable = generateSequence(node) { it.parent }.firstOrNull { it.isClickable }
        assertTrue("No se pudo pulsar «$text»", clickable?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true)
    }

    // Espresso accede a una API interna de InputManager que no está disponible en API 37.
    private fun requireNode(text: String): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 5_000
        do {
            findNode(text)?.let { return it }
            SystemClock.sleep(100)
        } while (SystemClock.uptimeMillis() < deadline)
        val node = findNode(text)
        assertNotNull("No aparece «$text»", node)
        return requireNotNull(node)
    }

    private fun findNode(text: String): AccessibilityNodeInfo? =
        instrumentation.uiAutomation.rootInActiveWindow?.findText(text)

    private fun AccessibilityNodeInfo.findText(expected: String): AccessibilityNodeInfo? {
        val hint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) hintText else null
        val labels = listOf(text, contentDescription, hint)
        if (isVisibleToUser && labels.any { it?.toString() == expected }) {
            return this
        }
        return (0 until childCount).firstNotNullOfOrNull { getChild(it)?.findText(expected) }
    }
}
