package com.kampuscare.app.ui.form

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.snackbar.Snackbar
import com.kampuscare.app.R
import com.kampuscare.app.data.entity.Catatan
import com.kampuscare.app.data.model.Kategori
import com.kampuscare.app.data.model.Rules
import com.kampuscare.app.data.repository.FieldError
import com.kampuscare.app.data.repository.FormField
import com.kampuscare.app.data.repository.NoteInput
import com.kampuscare.app.data.repository.ValidationErrors
import com.kampuscare.app.databinding.ActivityFormBinding
import com.kampuscare.app.utils.AppLog
import com.kampuscare.app.utils.IntentKeys
import com.kampuscare.app.utils.NoFilterArrayAdapter
import com.kampuscare.app.viewmodel.FormEvent
import com.kampuscare.app.viewmodel.FormViewModel

/**
 * Layar 4 - Form Tambah/Ubah. Dibuka lewat Explicit Intent.
 *  - Tanpa extra ID  -> mode tambah (form kosong).
 *  - Dengan extra ID -> mode ubah (data dibaca dari database berdasarkan ID).
 */
class FormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBinding
    private val viewModel: FormViewModel by viewModels { FormViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.lifecycle(TAG, "onCreate (recreated=${savedInstanceState != null})")
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val noteId = intent.getLongExtra(IntentKeys.EXTRA_NOTE_ID, IntentKeys.NO_ID)
        viewModel.start(noteId)

        binding.toolbar.setTitle(
            if (viewModel.isEditMode) R.string.title_form_edit else R.string.title_form_add
        )
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupInputs()
        setupObservers()
        binding.btnSimpan.setOnClickListener { submit() }
    }

    private fun setupInputs() {
        // Helper text & penghitung karakter mengikuti Rules (satu sumber angka).
        binding.tilJudul.helperText = getString(R.string.helper_judul, Rules.JUDUL_MIN, Rules.JUDUL_MAX)
        binding.tilJudul.counterMaxLength = Rules.JUDUL_MAX
        binding.tilLokasi.helperText = getString(R.string.helper_lokasi, Rules.LOKASI_MIN, Rules.LOKASI_MAX)
        binding.tilLokasi.counterMaxLength = Rules.LOKASI_MAX
        binding.tilDeskripsi.helperText =
            getString(R.string.helper_deskripsi, Rules.DESKRIPSI_MIN, Rules.DESKRIPSI_MAX)
        binding.tilDeskripsi.counterMaxLength = Rules.DESKRIPSI_MAX

        // Dropdown kategori. Teks "Pilih kategori" hanya placeholder, bukan salah satu item.
        binding.actvKategori.setAdapter(NoFilterArrayAdapter(this, R.layout.item_dropdown, Kategori.SEMUA))
        if (viewModel.kategori.isNotEmpty()) {
            binding.actvKategori.setText(viewModel.kategori, false)   // pulihkan setelah rotasi
        }
        binding.actvKategori.setOnItemClickListener { _, _, position, _ ->
            viewModel.kategori = Kategori.SEMUA[position]
            binding.tilKategori.error = null
            viewModel.clearError(FormField.KATEGORI)
        }

        // Hapus pesan error sebuah field begitu pengguna mulai memperbaikinya.
        // (hasFocus() mencegah error terhapus oleh pemulihan teks otomatis saat rotasi)
        binding.etJudul.doAfterTextChanged {
            if (binding.etJudul.hasFocus()) { binding.tilJudul.error = null; viewModel.clearError(FormField.JUDUL) }
        }
        binding.etLokasi.doAfterTextChanged {
            if (binding.etLokasi.hasFocus()) { binding.tilLokasi.error = null; viewModel.clearError(FormField.LOKASI) }
        }
        binding.etDeskripsi.doAfterTextChanged {
            if (binding.etDeskripsi.hasFocus()) { binding.tilDeskripsi.error = null; viewModel.clearError(FormField.DESKRIPSI) }
        }
    }

    private fun setupObservers() {
        viewModel.isSaving.observe(this) { saving ->
            binding.btnSimpan.isEnabled = !saving
            binding.btnSimpan.setText(if (saving) R.string.btn_menyimpan else R.string.btn_simpan)
            binding.progress.isVisible = saving           // status "sedang proses" (bukan sukses/gagal)
        }

        viewModel.errors.observe(this) { showErrors(it) }

        // Mode ubah: isi form dari data database, SEKALI saja.
        viewModel.loadedNote.observe(this) { note ->
            if (note != null && !viewModel.prefilled) {
                // post{} -> dijalankan setelah pemulihan state view selesai, sehingga tidak ditimpa.
                binding.root.post {
                    if (!isFinishing && !isDestroyed && !viewModel.prefilled) {
                        applyPrefill(note)
                        viewModel.prefilled = true
                    }
                }
            }
        }

        viewModel.events.observe(this) { event ->
            when (val e = event.getContentIfNotHandled()) {
                is FormEvent.Saved -> {
                    Toast.makeText(
                        this,
                        if (e.isEdit) R.string.msg_updated else R.string.msg_saved,
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()                                // kembali ke layar sebelumnya
                }
                is FormEvent.Invalid -> focusField(e.firstField)
                FormEvent.NotFound -> {
                    Toast.makeText(this, R.string.msg_note_not_found, Toast.LENGTH_LONG).show()
                    finish()
                }
                FormEvent.Failed ->
                    Snackbar.make(binding.root, R.string.msg_save_failed, Snackbar.LENGTH_LONG).show()
                null -> Unit
            }
        }
    }

    private fun applyPrefill(note: Catatan) {
        binding.etJudul.setText(note.judul)
        binding.etLokasi.setText(note.lokasi)
        binding.etDeskripsi.setText(note.deskripsi)
        viewModel.kategori = note.kategori
        binding.actvKategori.setText(note.kategori, false)
    }

    private fun submit() {
        viewModel.save(
            NoteInput(
                judul = binding.etJudul.text?.toString().orEmpty(),
                kategori = viewModel.kategori,
                lokasi = binding.etLokasi.text?.toString().orEmpty(),
                deskripsi = binding.etDeskripsi.text?.toString().orEmpty()
            )
        )
    }

    // ---------- Error validasi ----------
    private fun showErrors(errors: ValidationErrors) {
        // Hanya mengatur pesan error; isi field TIDAK disentuh sehingga input pengguna tetap ada.
        binding.tilJudul.error = errors.judul?.let { messageFor(FormField.JUDUL, it) }
        binding.tilKategori.error = errors.kategori?.let { messageFor(FormField.KATEGORI, it) }
        binding.tilLokasi.error = errors.lokasi?.let { messageFor(FormField.LOKASI, it) }
        binding.tilDeskripsi.error = errors.deskripsi?.let { messageFor(FormField.DESKRIPSI, it) }
    }

    private fun messageFor(field: FormField, error: FieldError): String = when (field) {
        FormField.JUDUL -> when (error) {
            FieldError.TOO_SHORT -> getString(R.string.err_judul_short, Rules.JUDUL_MIN)
            FieldError.TOO_LONG -> getString(R.string.err_judul_long, Rules.JUDUL_MAX)
            else -> getString(R.string.err_judul_empty)
        }
        FormField.KATEGORI -> getString(R.string.err_kategori)
        FormField.LOKASI -> when (error) {
            FieldError.TOO_SHORT -> getString(R.string.err_lokasi_short, Rules.LOKASI_MIN)
            FieldError.TOO_LONG -> getString(R.string.err_lokasi_long, Rules.LOKASI_MAX)
            else -> getString(R.string.err_lokasi_empty)
        }
        FormField.DESKRIPSI -> when (error) {
            FieldError.TOO_SHORT -> getString(R.string.err_deskripsi_short, Rules.DESKRIPSI_MIN)
            FieldError.TOO_LONG -> getString(R.string.err_deskripsi_long, Rules.DESKRIPSI_MAX)
            else -> getString(R.string.err_deskripsi_empty)
        }
    }

    private fun focusField(field: FormField) {
        when (field) {
            FormField.JUDUL -> binding.etJudul.requestFocus()
            FormField.KATEGORI -> binding.actvKategori.requestFocus()
            FormField.LOKASI -> binding.etLokasi.requestFocus()
            FormField.DESKRIPSI -> binding.etDeskripsi.requestFocus()
        }
    }

    // ---------- Lifecycle logging ----------
    override fun onStart() { super.onStart(); AppLog.lifecycle(TAG, "onStart") }
    override fun onResume() { super.onResume(); AppLog.lifecycle(TAG, "onResume") }
    override fun onPause() { super.onPause(); AppLog.lifecycle(TAG, "onPause") }
    override fun onStop() { super.onStop(); AppLog.lifecycle(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); AppLog.lifecycle(TAG, "onDestroy") }

    companion object {
        private const val TAG = "FormActivity"

        /** Mode tambah: tanpa ID. */
        fun newIntent(context: Context): Intent = Intent(context, FormActivity::class.java)

        /** Mode ubah: membawa ID catatan lewat Explicit Intent. */
        fun newIntent(context: Context, noteId: Long): Intent =
            Intent(context, FormActivity::class.java).putExtra(IntentKeys.EXTRA_NOTE_ID, noteId)
    }
}
