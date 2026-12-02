package com.nachiket.tiffin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KitchenUi(
    val loading: Boolean = true, val loadError: Boolean = false,
    val kitchens: List<Kitchen> = emptyList(), val selected: String? = null,
    val paywall: String? = null, val quote: Long = 0L, val purchasedAt: Long? = null,
    val buying: Boolean = false, val purchaseMessage: String? = null
)

class KitchenViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {
    private val repository = KitchenRepository(app.assets)
    private val analytics: Analytics = LogcatAnalytics
    private val mutableState = MutableStateFlow(KitchenUi())
    val state = mutableState.asStateFlow()

    private var session: Session? = null

    init { load() }

    fun load() {
        mutableState.update { it.copy(loading = true, loadError = false) }
        viewModelScope.launch {
            try {
                val membership = session ?: Membership.enter(getApplication()).also { session = it }
                val kitchens = repository.load()
                val selection = saved.get<String>("kitchen")?.takeIf { id -> kitchens.any { it.id == id } }
                val savedWall = saved.get<String>("wall")
                val wall = when {
                    membership.purchasedAt != null -> null
                    savedWall != null -> savedWall
                    membership.autoOpen -> "third_launch"
                    else -> null
                }
                saved["wall"] = wall
                val quote = if (savedWall != null) saved.get<Long>("quote") ?: System.currentTimeMillis() else System.currentTimeMillis()
                saved["quote"] = quote
                mutableState.value = KitchenUi(loading = false, kitchens = kitchens, selected = selection,
                    paywall = wall, quote = quote, purchasedAt = membership.purchasedAt)
                if (wall != null && savedWall == null) analytics.track("paywall_viewed", wall)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutableState.update { it.copy(loading = false, loadError = true) }
            }
        }
    }

    fun openKitchen(id: String) {
        saved["kitchen"] = id
        mutableState.update { it.copy(selected = id) }
        analytics.track("kitchen_opened", id)
    }

    fun subscribe() {
        val current = state.value
        if (current.purchasedAt != null || current.paywall != null) return
        analytics.track("subscribe_tapped", current.selected.orEmpty())
        val now = System.currentTimeMillis()
        saved["quote"] = now
        saved["wall"] = "subscribe"
        mutableState.update { it.copy(paywall = "subscribe", quote = now, purchaseMessage = null) }
        analytics.track("paywall_viewed", "subscribe")
    }

    fun back() {
        if (state.value.buying) return
        if (state.value.paywall != null) {
            saved.remove<String>("wall")
            mutableState.update { it.copy(paywall = null, purchaseMessage = null) }
        } else {
            saved.remove<String>("kitchen")
            mutableState.update { it.copy(selected = null) }
        }
    }

    fun purchase() {
        val current = state.value
        if (current.buying || current.purchasedAt != null || current.paywall == null) return
        val now = System.currentTimeMillis()
        if (chargeDate(now) != chargeDate(current.quote)) {
            saved["quote"] = now
            mutableState.update { it.copy(quote = now, purchaseMessage = "The start date changed. Review it and confirm again.") }
            return
        }
        mutableState.update { it.copy(buying = true, purchaseMessage = null) }
        viewModelScope.launch {
            try {
                val paid = Membership.purchase(getApplication(), now)
                saved.remove<String>("wall")
                mutableState.update { it.copy(paywall = null, purchasedAt = paid, buying = false) }
                analytics.track("trial_started", current.paywall)
            } catch (e: java.io.IOException) {
                mutableState.update { it.copy(buying = false, purchaseMessage = "Couldn’t save your trial. Please try again.") }
            }
        }
    }
}
