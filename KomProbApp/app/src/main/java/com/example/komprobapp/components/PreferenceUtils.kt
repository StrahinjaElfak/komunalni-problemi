package com.example.komprobapp.components

import android.content.Context

fun saveServiceState(context: Context, isRunning: Boolean) {
    val prefs = context.getSharedPreferences("service_prefs", Context.MODE_PRIVATE)
    prefs.edit().putBoolean("isRunning", isRunning).apply()
}

fun loadServiceState(context: Context): Boolean {
    val prefs = context.getSharedPreferences("service_prefs", Context.MODE_PRIVATE)
    return prefs.getBoolean("isRunning", false)
}