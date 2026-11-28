package com.kampuscare.app.utils

object IntentKeys {
    /** Kunci Intent extra untuk mengirim ID catatan ke FormActivity (mode ubah). */
    const val EXTRA_NOTE_ID = "com.kampuscare.app.extra.NOTE_ID"

    /** Nilai penanda "tidak ada ID" = mode tambah. */
    const val NO_ID = -1L

    /** ID yang sengaja tidak ada, dipakai alat uji U15 (build debug). */
    const val MISSING_ID_FOR_TEST = 999_999_999L
}
