package com.kampuscare.app.data.prefs

import android.content.Context
import com.kampuscare.app.data.model.SortOrder

/**
 * SharedPreferences: menyimpan PREFERENSI kecil (urutan daftar), bukan data catatan.
 * Catatan tetap di Room.
 */
class SortPreference(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun get(): SortOrder {
        val saved = prefs.getString(KEY_SORT_ORDER, SortOrder.NEWEST.name)
        return runCatching { SortOrder.valueOf(saved ?: SortOrder.NEWEST.name) }
            .getOrDefault(SortOrder.NEWEST)
    }

    fun set(order: SortOrder) {
        // commit() (sinkron) dipilih agar nilai pasti tertulis ke disk sebelum force stop; datanya hanya satu string kecil.
        prefs.edit().putString(KEY_SORT_ORDER, order.name).commit()
    }

    companion object {
        private const val FILE_NAME = "kampuscare_prefs"
        private const val KEY_SORT_ORDER = "sort_order"
    }
}
