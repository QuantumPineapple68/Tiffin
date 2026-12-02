package com.nachiket.tiffin

import android.util.Log

interface Analytics {
    fun track(event: String, context: String = "")
}

object LogcatAnalytics : Analytics {
    override fun track(event: String, context: String) {
        Log.i("TiffinAnalytics", "$event $context")
    }
}
