package com.kampuscare.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kampuscare.app.data.entity.Catatan
import com.kampuscare.app.databinding.ItemNoteBinding
import com.kampuscare.app.utils.CategoryStyle
import com.kampuscare.app.utils.DateFormatter

/** Adapter RecyclerView daftar catatan. Klik item mengirim ID catatan yang dipilih. */
class NoteAdapter(
    private val onItemClick: (noteId: Long) -> Unit
) : ListAdapter<Catatan, NoteAdapter.NoteViewHolder>(DIFF) {

    inner class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Catatan) {
            binding.tvJudul.text = note.judul
            CategoryStyle.apply(binding.tvKategori, note.kategori)
            binding.tvLokasi.text = note.lokasi
            binding.tvWaktu.text = DateFormatter.format(note.waktuDibuat)
            binding.root.setOnClickListener { onItemClick(note.id) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Catatan>() {
            override fun areItemsTheSame(oldItem: Catatan, newItem: Catatan) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Catatan, newItem: Catatan) = oldItem == newItem
        }
    }
}
