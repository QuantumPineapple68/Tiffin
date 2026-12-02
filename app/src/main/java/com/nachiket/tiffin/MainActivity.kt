package com.nachiket.tiffin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This app deliberately uses a light paper surface in both system themes.
        val lightBars = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.DKGRAY)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        val vm = ViewModelProvider(this)[KitchenViewModel::class.java]
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Leaf, background = Paper, surface = Paper, onSurface = Ink)) {
                Surface(Modifier.fillMaxSize(), color = Paper) {
                    val ui by vm.state.collectAsState()
                    val list = rememberLazyListState()
                    val kitchen = ui.kitchens.find { it.id == ui.selected }
                    BackHandler(enabled = ui.paywall != null || kitchen != null) { vm.back() }
                    val screen = Modifier.fillMaxSize().safeDrawingPadding()
                    when {
                        ui.loading -> StatusScreen(screen, "Opening the kitchens…", loading = true)
                        ui.loadError -> StatusScreen(screen, "Couldn’t open the kitchen list", action = vm::load)
                        ui.paywall != null -> Paywall(Modifier.fillMaxSize(), ui, vm::back, vm::purchase)
                        kitchen != null -> KitchenDetail(screen, kitchen, ui.purchasedAt, vm::back, vm::subscribe)
                        ui.kitchens.isEmpty() -> StatusScreen(screen, "No kitchens available")
                        else -> KitchenList(screen, ui.kitchens, list, vm::openKitchen)
                    }
                }
            }
        }
    }
}
