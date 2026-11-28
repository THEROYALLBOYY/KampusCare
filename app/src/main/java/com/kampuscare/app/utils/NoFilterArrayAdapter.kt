package com.kampuscare.app.utils

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter

/**
 * ArrayAdapter untuk dropdown kategori yang SELALU menampilkan semua pilihan.
 * Adapter bawaan memfilter berdasarkan teks yang sedang tampil, sehingga setelah rotasi
 * atau setelah memilih, dropdown hanya menampilkan satu item.
 */
class NoFilterArrayAdapter(
    context: Context,
    layoutRes: Int,
    private val items: List<String>
) : ArrayAdapter<String>(context, layoutRes, items) {

    private val allItemsFilter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults =
            FilterResults().apply {
                values = items
                count = items.size
            }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            notifyDataSetChanged()
        }
    }

    override fun getFilter(): Filter = allItemsFilter
}
