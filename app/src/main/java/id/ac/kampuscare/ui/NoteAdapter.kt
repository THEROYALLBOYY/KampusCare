package id.ac.kampuscare.ui

import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import id.ac.kampuscare.R
import id.ac.kampuscare.data.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteAdapter(private val click: (Note) -> Unit) : RecyclerView.Adapter<NoteAdapter.H>() {
    private var items: List<Note> = emptyList()
    fun submit(list: List<Note>) { items = list; notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int) =
        H(LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: H, position: Int) {
        val note = items[position]
        holder.title.text = note.title
        holder.meta.text = "${note.category} • ${note.location}"
        holder.date.text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id")).format(Date(note.createdAt))
        holder.itemView.setOnClickListener { click(note) }
    }
    class H(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.itemTitle)
        val meta: TextView = view.findViewById(R.id.itemMeta)
        val date: TextView = view.findViewById(R.id.itemDate)
    }
}
