package id.ac.kampuscare

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import id.ac.kampuscare.databinding.ActivityFormBinding
import id.ac.kampuscare.ui.NoteViewModel
import kotlinx.coroutines.launch

class FormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormBinding
    private lateinit var viewModel: NoteViewModel
    private var noteId = 0L
    private val categories = listOf("-- Pilih kategori --", "Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")
    private var loadedEditData = false

    companion object {
        const val EXTRA_ID = "note_id"
        private const val STATE_TITLE = "form_title"
        private const val STATE_CATEGORY = "form_category"
        private const val STATE_LOCATION = "form_location"
        private const val STATE_DESCRIPTION = "form_description"
        private const val STATE_EDIT_LOADED = "form_edit_loaded"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        noteId = intent.getLongExtra(EXTRA_ID, 0L)
        binding.categorySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        if (noteId > 0) binding.formHeading.text = "Ubah Catatan"

        if (savedInstanceState != null) {
            binding.titleInput.setText(savedInstanceState.getString(STATE_TITLE, ""))
            binding.locationInput.setText(savedInstanceState.getString(STATE_LOCATION, ""))
            binding.descriptionInput.setText(savedInstanceState.getString(STATE_DESCRIPTION, ""))
            binding.categorySpinner.setSelection(savedInstanceState.getInt(STATE_CATEGORY, 0))
            loadedEditData = savedInstanceState.getBoolean(STATE_EDIT_LOADED, false)
        } else if (noteId > 0) {
            lifecycleScope.launch {
                val note = viewModel.get(noteId)
                if (note == null) {
                    Toast.makeText(this@FormActivity, "Catatan tidak ditemukan", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    binding.titleInput.setText(note.title)
                    binding.locationInput.setText(note.location)
                    binding.descriptionInput.setText(note.description)
                    binding.categorySpinner.setSelection(categories.indexOf(note.category).coerceAtLeast(0))
                    loadedEditData = true
                }
            }
        }

        binding.saveNote.setOnClickListener {
            binding.errorText.visibility = View.GONE
            binding.saveNote.isEnabled = false
            val category = binding.categorySpinner.selectedItem?.toString().orEmpty()
            lifecycleScope.launch {
                val result = viewModel.save(noteId, binding.titleInput.text.toString(), category,
                    binding.locationInput.text.toString(), binding.descriptionInput.text.toString())
                if (result.isSuccess) {
                    Toast.makeText(this@FormActivity, "Catatan tersimpan", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    binding.saveNote.isEnabled = true
                    binding.errorText.text = result.exceptionOrNull()?.message ?: "Data tidak valid"
                    binding.errorText.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_TITLE, binding.titleInput.text.toString())
        outState.putInt(STATE_CATEGORY, binding.categorySpinner.selectedItemPosition)
        outState.putString(STATE_LOCATION, binding.locationInput.text.toString())
        outState.putString(STATE_DESCRIPTION, binding.descriptionInput.text.toString())
        outState.putBoolean(STATE_EDIT_LOADED, loadedEditData)
        super.onSaveInstanceState(outState)
    }
}
