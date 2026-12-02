package com.nachiket.tiffin

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class Kitchen(
    val id: String, val name: String, val cuisine: String, val cook: String, val area: String,
    val price: Int, val rating: Double, val veg: Boolean, val image: String,
    val menu: List<String>, val slots: List<String>
)

class KitchenRepository(private val assets: AssetManager) {
    suspend fun load(): List<Kitchen> = withContext(Dispatchers.IO) {
        assets.open("kitchens.json").bufferedReader().use { parseCatalog(it.readText()) }
    }
}

fun parseCatalog(json: String): List<Kitchen> {
    val array = JSONArray(json)
    val kitchens = List(array.length()) { index ->
        val k = array.getJSONObject(index)
        Kitchen(k.getString("id"), k.getString("name"), k.getString("cuisine"), k.getString("cook"),
            k.getString("area"), k.getInt("price"), k.getDouble("rating"), k.getBoolean("veg"),
            k.getString("image"), k.strings("menu"), k.strings("slots")).also {
            require(it.menu.size == 7 && it.slots.isNotEmpty() && it.price > 0 &&
                it.rating in 0.0..5.0 && it.image.matches(Regex("images/[a-z0-9_-]+\\.webp")))
        }
    }
    require(kitchens.distinctBy { it.id }.size == kitchens.size)
    return kitchens
}

private fun JSONObject.strings(key: String): List<String> {
    val array = getJSONArray(key)
    return List(array.length()) { array.getString(it) }
}
