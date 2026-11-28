package com.kampuscare.app.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Memformat timestamp (Long) menjadi teks tampilan. Nilai di database tetap Long. */
object DateFormatter {
    fun format(timestamp: Long): String =
        SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(timestamp))
}
