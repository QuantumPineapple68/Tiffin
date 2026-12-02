package com.nachiket.tiffin

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CatalogAndScreensTest {
    @get:Rule val compose = createComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun catalog() = runBlocking { KitchenRepository(context.assets).load() }

    @Test fun assetsAndMenuAreComplete() {
        val kitchens = catalog()
        assertEquals(12, kitchens.size)
        kitchens.forEach {
            assertEquals(7, it.menu.size)
            assertTrue(it.slots.isNotEmpty())
            context.assets.open(it.image).use { input -> assertNotNull(BitmapFactory.decodeStream(input)) }
        }
        assertTrue(parseCatalog("[]").isEmpty())
        assertTrue(runCatching { parseCatalog("[{}]") }.isFailure)
    }

    @Test fun emptyErrorAndRetryAreReachable() {
        var retry = false
        compose.setContent {
            var failed by remember { mutableStateOf(true) }
            if (failed) StatusScreen(Modifier, "Couldn’t open the kitchen list", action = { retry = true; failed = false })
            else StatusScreen(Modifier, "No kitchens available")
        }
        compose.onNodeWithText("Retry").performClick()
        compose.onNodeWithText("No kitchens available").assertIsDisplayed()
        assertTrue(retry)
    }

    @Test fun browseSubscribeAndUnlock() {
        val kitchens = catalog()
        compose.setContent {
            var selected by remember { mutableStateOf<Kitchen?>(null) }
            var wall by remember { mutableStateOf(false) }
            var paid by remember { mutableStateOf<Long?>(null) }
            val k = selected
            when {
                wall -> Paywall(Modifier.fillMaxSize(), KitchenUi(quote = 0L), { wall = false }, { paid = 1; wall = false })
                k != null -> KitchenDetail(Modifier.fillMaxSize(), k, paid, { selected = null }, { wall = true })
                else -> KitchenList(Modifier.fillMaxSize(), kitchens, rememberLazyListState()) { id -> selected = kitchens.first { it.id == id } }
            }
        }
        compose.onNodeWithText(kitchens.first().name).performClick()
        compose.onNodeWithText("Subscribe").performClick()
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Subscribe").performClick()
        compose.onNodeWithText("Start ₹1 trial").performScrollTo().performClick()
        compose.onNodeWithText("Membership active  ·  Full menu unlocked").assertIsDisplayed()
        compose.onNodeWithText("Sunday").performScrollTo().assertIsDisplayed()
    }
}
