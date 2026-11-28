package com.kampuscare.app.utils

import android.content.res.ColorStateList
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.kampuscare.app.R
import com.kampuscare.app.data.model.Kategori

/**
 * Warna + ikon konsisten untuk tiap kategori. Status kategori TIDAK hanya dibedakan lewat warna:
 * selalu ada ikon dan teks nama kategori (aksesibilitas).
 */
object CategoryStyle {

    data class Style(
        @ColorRes val bg: Int,
        @ColorRes val fg: Int,
        @DrawableRes val icon: Int
    )

    fun of(kategori: String): Style = when (kategori) {
        Kategori.PENERANGAN -> Style(R.color.cat_light_bg, R.color.cat_light_fg, R.drawable.ic_lightbulb)
        Kategori.KEBERSIHAN -> Style(R.color.cat_clean_bg, R.color.cat_clean_fg, R.drawable.ic_cleaning)
        Kategori.PERABOT -> Style(R.color.cat_furniture_bg, R.color.cat_furniture_fg, R.drawable.ic_chair)
        Kategori.JARINGAN -> Style(R.color.cat_network_bg, R.color.cat_network_fg, R.drawable.ic_wifi)
        else -> Style(R.color.cat_other_bg, R.color.cat_other_fg, R.drawable.ic_more)
    }

    /** Mengisi TextView "pill" kategori: teks, warna latar, warna teks, dan ikon di kiri. */
    fun apply(textView: TextView, kategori: String) {
        val style = of(kategori)
        val ctx = textView.context
        val fg = ContextCompat.getColor(ctx, style.fg)

        textView.text = kategori
        textView.setTextColor(fg)
        textView.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, style.bg))

        val icon = ContextCompat.getDrawable(ctx, style.icon)?.mutate()?.also {
            DrawableCompat.setTint(it, fg)
        }
        textView.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null)
    }
}
