package com.kampuscare.app.utils

import android.util.Log

/**
 * Pembungkus Logcat. Filter Logcat dengan tag "KampusCare" untuk melihat siklus hidup (lifecycle).
 * Hanya mencatat nama event dan ID; TIDAK mencatat isi catatan pengguna.
 */
object AppLog {
    private const val TAG = "KampusCare"

    fun d(source: String, message: String) {
        Log.d(TAG, "[$source] $message")
    }

    fun e(source: String, message: String, t: Throwable? = null) {
        Log.e(TAG, "[$source] $message", t)
    }

    fun lifecycle(source: String, event: String) = d(source, "lifecycle: $event")
}
