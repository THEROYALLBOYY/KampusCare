package com.kampuscare.app.viewmodel

/**
 * Pembungkus untuk kejadian sekali-pakai (toast, navigasi) lewat LiveData, supaya tidak terulang
 * ketika Activity/Fragment dibuat ulang (mis. saat rotasi).
 */
class Event<out T>(private val content: T) {
    private var handled = false

    fun getContentIfNotHandled(): T? =
        if (handled) null else {
            handled = true
            content
        }
}
