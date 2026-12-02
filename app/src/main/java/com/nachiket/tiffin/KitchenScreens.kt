package com.nachiket.tiffin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale

internal val Paper = Color(0xFFFFFAF3)
internal val Ink = Color(0xFF24271F)
internal val Leaf = Color(0xFF214E39)
private val Muted = Color(0xFF535B50)
private val Rule = Color(0xFFDDDCD0)
private val Cream = Color(0xFFF0E7D4)
private val Serif = FontFamily.Serif
private val photos = object : LruCache<String, Bitmap>(6 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.byteCount
}

@Composable
private fun Photo(kitchen: Kitchen, modifier: Modifier) {
    val assets = LocalContext.current.assets
    val bitmap by produceState<Bitmap?>(photos.get(kitchen.image), kitchen.image) {
        value = photos.get(kitchen.image) ?: withContext(Dispatchers.IO) {
            try {
                assets.open(kitchen.image).use { BitmapFactory.decodeStream(it) }
                    ?.also { photos.put(kitchen.image, it) }
            } catch (_: IOException) { null }
        }
    }
    Box(modifier.background(Cream), contentAlignment = Alignment.Center) {
        val image = bitmap
        if (image == null) Text(kitchen.cook.take(1), fontSize = 32.sp, color = Leaf, fontFamily = Serif)
        else Image(image.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
private fun Kicker(text: String, color: Color = Leaf) {
    Text(text.uppercase(Locale.ENGLISH), color = color, fontSize = 11.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
}

@Composable
private fun Heading(text: String, large: Boolean = false) {
    Text(text, fontFamily = Serif, fontSize = if (large) 38.sp else 26.sp,
        lineHeight = if (large) 43.sp else 32.sp, color = Ink)
}

@Composable
private fun Meta(k: Kitchen) {
    val diet = if (k.veg) "Veg" else "Non-veg"
    Text("${k.cuisine}  ·  $diet  ·  ★ ${k.rating}", fontSize = 13.sp, color = Muted)
}

@Composable
private fun Action(label: String, enabled: Boolean = true, action: () -> Unit) {
    Button(onClick = action, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Leaf, contentColor = Color.White)) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
internal fun KitchenList(modifier: Modifier, kitchens: List<Kitchen>, list: LazyListState, open: (String) -> Unit) {
    LazyColumn(modifier = modifier, state = list, contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("tiffin.", color = Leaf, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 29.sp)
                Text("Pune, Maharashtra", color = Muted, fontSize = 13.sp)
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Rule)
            Heading("Kitchens near you", large = true)
            Text("${kitchens.size} home kitchens", Modifier.padding(top = 4.dp, bottom = 22.dp), color = Muted)
        }
        val first = kitchens.first()
        item(key = first.id) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Cream)
                .clickable(role = Role.Button) { open(first.id) }) {
                Photo(first, Modifier.fillMaxWidth().height(178.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Kicker(first.area)
                    Heading(first.name)
                    Meta(first)
                    Text("₹${first.price} per tiffin", color = Leaf, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        items(kitchens.drop(1), key = { it.id }) { kitchen ->
            Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { open(kitchen.id) }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Photo(kitchen, Modifier.size(86.dp).clip(RoundedCornerShape(12.dp)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Kicker(kitchen.area)
                    Text(kitchen.name, fontFamily = Serif, fontSize = 20.sp, lineHeight = 24.sp)
                    Meta(kitchen)
                    Text("₹${kitchen.price} per tiffin", fontSize = 14.sp, color = Leaf, fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(color = Rule)
        }
    }
}

private val weekdays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

@Composable
internal fun KitchenDetail(modifier: Modifier, kitchen: Kitchen, paidAt: Long?, back: () -> Unit, subscribe: () -> Unit) {
    Column(modifier) {
        TextButton(onClick = back, modifier = Modifier.padding(start = 8.dp)) { Text("‹  Kitchens") }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Photo(kitchen, Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp)))
            Kicker("${kitchen.area}  ·  Pune")
            Heading(kitchen.name, large = true)
            Meta(kitchen)
            Text("Cooked by ${kitchen.cook}  ·  ₹${kitchen.price} per tiffin", color = Muted)
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = Rule)
            Heading("Weekly menu")
            val visible = if (paidAt == null) kitchen.menu.take(2) else kitchen.menu
            visible.forEachIndexed { index, meal ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Text(weekdays[index], Modifier.weight(0.42f), fontSize = 14.sp, color = Muted)
                    Text(meal, Modifier.weight(0.58f), fontWeight = FontWeight.Medium)
                }
                HorizontalDivider(color = Rule)
            }
            if (paidAt == null) Text("Subscribe for the full week’s menu and delivery slots.", color = Muted)
            else {
                Heading("Delivery slots")
                kitchen.slots.forEach { Text(it, color = Leaf) }
            }
            Spacer(Modifier.height(16.dp))
        }
        Surface(color = Cream) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                if (paidAt == null) Action("Subscribe", action = subscribe)
                else Text("Membership active  ·  Full menu unlocked", color = Leaf, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun Paywall(modifier: Modifier, ui: KitchenUi, close: () -> Unit, purchase: () -> Unit) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("tiffin.", fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Leaf)
            TextButton(enabled = !ui.buying, onClick = close) { Text("Close  ×") }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Leaf).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Kicker("Tiffin membership", Color(0xFFE6D5A5))
            Text("A week of home cooking", color = Color.White, fontFamily = Serif, fontSize = 37.sp, lineHeight = 41.sp)
            Text("Explore seven days of dishes and see each kitchen’s delivery slots.", color = Color(0xFFE3EDE4))
        }
        Heading("How the trial works")
        Kicker("Today")
        Text("₹1 is charged now for your 24-hour trial.", fontSize = 17.sp, color = Ink)
        HorizontalDivider(color = Rule)
        Kicker("After 24 hours")
        Text("On ${chargeDate(ui.quote)}, your monthly plan starts automatically at ₹249 per month.", fontSize = 17.sp, color = Ink)
        ui.purchaseMessage?.let { Text(it, color = Leaf) }
        Action(if (ui.buying) "Saving…" else "Start ₹1 trial", !ui.buying, purchase)
        Text("Demo purchase. No money will be collected.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun StatusScreen(modifier: Modifier, title: String, loading: Boolean = false, action: (() -> Unit)? = null) {
    Box(modifier.padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (loading) CircularProgressIndicator(color = Leaf)
            Heading(title)
            if (action != null) Button(onClick = action) { Text("Retry") }
        }
    }
}
