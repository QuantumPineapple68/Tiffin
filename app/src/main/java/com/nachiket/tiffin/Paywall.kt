package com.nachiket.tiffin

import android.app.Activity
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Forest = Color(0xFF153927)
private val Moss = Color(0xFF365C35)
private val Ivory = Color(0xFFFFF8E9)
private val Lime = Color(0xFFE2EDAB)
private val Olive = Color(0xFF647F2D)

@Composable
internal fun Paywall(modifier: Modifier, ui: KitchenUi, onDismiss: () -> Unit, purchase: () -> Unit) {
    val view = LocalView.current
    DisposableEffect(view) {
        val controller = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        val wasLight = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose { if (wasLight != null) controller.isAppearanceLightStatusBars = wasLight }
    }
    BoxWithConstraints(modifier.background(Color(0xFFF4E8D2))) {
        val viewportHeight = maxHeight
        var headerPixels by remember { mutableIntStateOf(0) }
        val headerHeight = with(LocalDensity.current) { headerPixels.toDp() }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = viewportHeight),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().onSizeChanged { headerPixels = it.height }.background(Brush.verticalGradient(listOf(Forest, Moss))), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 540.dp).fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("tiffin.", color = Ivory, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 27.sp)
                        IconButton(onClick = onDismiss, enabled = !ui.buying, modifier = Modifier.semantics { contentDescription = "Close" }) {
                            Box(Modifier.size(28.dp).background(Color.White.copy(alpha = 0.13f), CircleShape), contentAlignment = Alignment.Center) {
                                Canvas(Modifier.size(12.dp)) {
                                    drawLine(Ivory, Offset.Zero, Offset(size.width, size.height), 1.6.dp.toPx())
                                    drawLine(Ivory, Offset(size.width, 0f), Offset(0f, size.height), 1.6.dp.toPx())
                                }
                            }
                        }
                    }
                    Hero(Modifier.heightIn(min = (viewportHeight * .31f).coerceIn(160.dp, 280.dp)))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Benefit(Modifier.weight(1f), "Weekly\nmenus", 0)
                        Benefit(Modifier.weight(1f), "Home-style\nrecipes", 1)
                        Benefit(Modifier.weight(1f), "Delivery\nslots", 2)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().heightIn(min = (viewportHeight - headerHeight).coerceAtLeast(0.dp)).background(Moss), contentAlignment = Alignment.TopCenter) {
                Canvas(Modifier.matchParentSize()) {
                    val wave = Path().apply {
                        moveTo(0f, size.height * .20f)
                        cubicTo(size.width * .32f, size.height * .04f, size.width * .70f, size.height * .43f, size.width, size.height * .09f)
                        lineTo(size.width, size.height); lineTo(0f, size.height); close()
                    }
                    drawPath(wave, Color(0xFFF4E8D2))
                    for (side in listOf(-1f, 1f)) {
                        val edge = if (side < 0) size.width else 0f
                        val unit = 1.dp.toPx()
                        for (i in 0..2) {
                            val x = edge + side * i * 7 * unit
                            val y = size.height - (10 + i * 14) * unit
                            rotate(side * (42f + i * 12f), Offset(x, y)) {
                                drawOval(Moss.copy(alpha = .38f + .1f * i),
                                    Offset(x - 7 * unit, y - 32 * unit), Size(14 * unit, 34 * unit))
                            }
                        }
                    }
                }
                Column(Modifier.widthIn(max = 540.dp).fillMaxWidth().navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 22.dp)
                    .clip(RoundedCornerShape(28.dp)).background(Ivory).padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Here’s how your trial works", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                        color = Forest, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp)
                    Column {
                        Timeline("Today", "₹1 is charged now for your 24-hour trial.", true)
                        Timeline("After 24 hours", "On ${chargeDate(ui.quote)}, your monthly plan starts automatically at ₹249 per month.", false)
                    }
                    ui.purchaseMessage?.let { Text(it, color = Forest) }
                    Button(onClick = purchase, enabled = !ui.buying, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Ivory)) {
                        Text(if (ui.buying) "Saving…" else "Start ₹1 trial", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Canvas(Modifier.size(17.dp)) {
                            drawLine(Ivory, Offset(0f,size.height/2), Offset(size.width,size.height/2), 1.8.dp.toPx())
                            drawLine(Ivory, Offset(size.width*.60f,size.height*.12f), Offset(size.width,size.height/2), 1.8.dp.toPx())
                            drawLine(Ivory, Offset(size.width,size.height/2), Offset(size.width*.60f,size.height*.88f), 1.8.dp.toPx())
                        }
                    }
                    Text("Demo purchase. No money will be collected.", Modifier.fillMaxWidth(), color = MutedInk,
                        textAlign = TextAlign.Center, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

private val MutedInk = Color(0xFF424E40)

@Composable
private fun Hero(modifier: Modifier) {
    val assets = LocalContext.current.assets
    val photo by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null) {
        value = withContext(Dispatchers.IO) {
            assets.open("images/trial-tiffin.webp").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        }
    }
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
        val measure = rememberTextMeasurer()
        val density = LocalDensity.current
        val wideText = density.fontScale >= 1.4f
        val textFraction = if (wideText) .64f else .55f
        val textPixels = with(density) { (maxWidth * textFraction - 3.dp).toPx() }
        val titleSize = (32 downTo 16).firstOrNull { size ->
            measure.measure("Home-Cooked", TextStyle(fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, fontSize = size.sp),
                softWrap = false).size.width <= textPixels * .88f
        } ?: 16
        val picture = photo
        if (picture != null) Image(picture, null, Modifier.align(Alignment.CenterEnd).fillMaxWidth(1f - textFraction).heightIn(max = 238.dp),
            contentScale = ContentScale.Fit)
        Column(Modifier.fillMaxWidth(textFraction).padding(top = 6.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("♛  Tiffin subscription", Modifier.border(1.dp, Olive, CircleShape).background(Moss, CircleShape)
                .padding(horizontal = 9.dp, vertical = 3.dp), color = Ivory, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("A Week of\nHome-Cooked\nGoodness", fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold, color = Ivory, fontSize = titleSize.sp,
                lineHeight = (titleSize + 3).sp, letterSpacing = 0.sp, softWrap = false)
            Text("Discover a full week of fresh meals from home kitchens near you.", color = Ivory, fontSize = 14.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun Benefit(modifier: Modifier, label: String, icon: Int) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(28.dp).background(Moss, RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(17.dp)) {
                val w = size.width
                val pen = Stroke(1.4.dp.toPx())
                when (icon) {
                    0 -> {
                        drawArc(Lime,180f,180f,false,Offset(.07f*w,.32f*w),Size(.86f*w,.66f*w),style=pen)
                        drawLine(Lime,Offset(.04f*w,.75f*w),Offset(.96f*w,.75f*w),pen.width)
                        drawCircle(Lime,.07f*w,Offset(.5f*w,.24f*w))
                    }
                    1 -> {
                        val leaf = Path().apply {
                            moveTo(.13f*w,.83f*w); quadraticTo(.05f*w,.17f*w,.9f*w,.12f*w)
                            quadraticTo(.92f*w,.80f*w,.13f*w,.83f*w); close()
                        }
                        drawPath(leaf,Lime)
                        drawLine(Moss,Offset(.18f*w,.81f*w),Offset(.65f*w,.39f*w),pen.width)
                    }
                    else -> {
                        drawRect(Lime,Offset(.1f*w,.24f*w),Size(.8f*w,.65f*w),style=pen)
                        listOf(.29f,.70f).forEach { drawLine(Lime,Offset(it*w,.10f*w),Offset(it*w,.35f*w),pen.width) }
                        drawLine(Lime,Offset(.14f*w,.46f*w),Offset(.86f*w,.46f*w),pen.width)
                    }
                }
            }
        }
        Text(label, color = Ivory, fontSize = 11.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun Timeline(label: String, detail: String, first: Boolean) {
    Box(Modifier.fillMaxWidth()) {
        Canvas(Modifier.matchParentSize()) {
            val x = 6.dp.toPx()
            val y = 12.dp.toPx()
            if (first) drawLine(Olive, Offset(x,y), Offset(x,size.height), 1.dp.toPx())
            else drawLine(Olive,Offset(x,0f),Offset(x,y),1.dp.toPx())
            drawCircle(if (first) Olive else Ivory, 4.5.dp.toPx(), Offset(x,y))
            drawCircle(Olive, 4.5.dp.toPx(), Offset(x,y), style = Stroke(1.4.dp.toPx()))
        }
        Column(Modifier.padding(start = 22.dp, bottom = if (first) 14.dp else 0.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label.uppercase(java.util.Locale.ENGLISH), Modifier.background(Lime, CircleShape).padding(horizontal = 9.dp, vertical = 2.dp),
                color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp)
            Text(detail, color = Ink, fontSize = 16.sp, lineHeight = 21.sp)
        }
    }
}
