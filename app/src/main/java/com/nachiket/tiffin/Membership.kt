package com.nachiket.tiffin

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Context.membershipData by preferencesDataStore(name = "membership")
internal const val DAY_MS = 24 * 60 * 60 * 1000L
internal fun renewalAt(start: Long) = start + DAY_MS
internal fun showOnLaunch(count: Int, purchasedAt: Long?) = count == 3 && purchasedAt == null

internal fun chargeDate(start: Long, zone: TimeZone = TimeZone.getDefault()): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).apply { timeZone = zone }
        .format(Date(renewalAt(start)))

internal data class Session(val count: Int, val purchasedAt: Long?, val autoOpen: Boolean)

// This object lives for one process. DataStore owns the values that survive its death.
internal object Membership {
    private val mutex = Mutex()
    private var entered = false
    private val launches = intPreferencesKey("launches")
    private val purchase = longPreferencesKey("purchased_at")

    suspend fun enter(context: Context): Session = mutex.withLock {
        val first = !entered
        val prefs = context.membershipData.edit {
            if (first) it[launches] = (it[launches] ?: 0) + 1
        }
        entered = true
        val count = prefs[launches] ?: 0
        Session(count, prefs[purchase], first && showOnLaunch(count, prefs[purchase]))
    }

    suspend fun purchase(context: Context, now: Long): Long {
        val prefs = context.membershipData.edit { if (it[purchase] == null) it[purchase] = now }
        return requireNotNull(prefs[purchase])
    }
}
