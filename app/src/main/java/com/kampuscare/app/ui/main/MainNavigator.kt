package com.kampuscare.app.ui.main

/** Kontrak navigasi yang diimplementasikan MainActivity; dipanggil oleh Fragment. */
interface MainNavigator {
    fun openDetail(noteId: Long)
    fun openList()
    fun backFromDetail()
}
