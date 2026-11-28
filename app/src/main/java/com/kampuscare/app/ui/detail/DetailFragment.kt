package com.kampuscare.app.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kampuscare.app.R
import com.kampuscare.app.data.entity.Catatan
import com.kampuscare.app.databinding.FragmentDetailBinding
import com.kampuscare.app.ui.form.FormActivity
import com.kampuscare.app.ui.main.MainNavigator
import com.kampuscare.app.utils.AppLog
import com.kampuscare.app.utils.CategoryStyle
import com.kampuscare.app.utils.DateFormatter
import com.kampuscare.app.viewmodel.CatatanViewModel
import com.kampuscare.app.viewmodel.DetailState
import com.kampuscare.app.viewmodel.UiEvent

/** Layar 3 - Rincian Catatan. Menerima ID lewat arguments, lalu membaca data dari Room via ViewModel. */
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels { CatatanViewModel.Factory }

    private val noteId: Long get() = requireArguments().getLong(ARG_NOTE_ID)
    private var currentNote: Catatan? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLog.lifecycle(TAG, "onViewCreated (id=$noteId)")

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        viewModel.selectNote(noteId)
        viewModel.detail.observe(viewLifecycleOwner) { render(it) }

        binding.btnUbah.setOnClickListener {
            // Explicit Intent ke FormActivity membawa ID catatan (mode ubah).
            startActivity(FormActivity.newIntent(requireContext(), noteId))
        }
        binding.btnHapus.setOnClickListener {
            val judul = currentNote?.judul ?: return@setOnClickListener
            if (childFragmentManager.findFragmentByTag(DeleteConfirmDialogFragment.TAG) == null) {
                DeleteConfirmDialogFragment.newInstance(judul)
                    .show(childFragmentManager, DeleteConfirmDialogFragment.TAG)
            }
        }
        binding.btnKembali.setOnClickListener {
            (activity as? MainNavigator)?.backFromDetail()
        }

        // Pengguna menekan "Hapus" pada dialog -> baru benar-benar menghapus lewat ViewModel -> Repository -> DAO.
        childFragmentManager.setFragmentResultListener(
            DeleteConfirmDialogFragment.REQUEST_KEY, viewLifecycleOwner
        ) { _, bundle ->
            if (bundle.getBoolean(DeleteConfirmDialogFragment.RESULT_CONFIRMED)) {
                viewModel.deleteNote(noteId)
            }
        }

        viewModel.events.observe(viewLifecycleOwner) { event ->
            when (event.getContentIfNotHandled()) {
                UiEvent.NoteDeleted -> {
                    Toast.makeText(requireContext(), R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                    (activity as? MainNavigator)?.backFromDetail()
                }
                UiEvent.DeleteNotFound ->
                    Toast.makeText(requireContext(), R.string.notfound_desc, Toast.LENGTH_LONG).show()
                UiEvent.DeleteFailed ->
                    Toast.makeText(requireContext(), R.string.msg_delete_failed, Toast.LENGTH_LONG).show()
                null -> Unit
            }
        }
    }

    private fun render(state: DetailState) {
        val b = binding
        b.progress.isVisible = state is DetailState.Loading
        b.contentGroup.isVisible = state is DetailState.Found
        b.notFoundGroup.isVisible = state is DetailState.NotFound

        currentNote = (state as? DetailState.Found)?.note
        currentNote?.let { note ->
            CategoryStyle.apply(b.tvKategori, note.kategori)
            b.tvJudul.text = note.judul
            b.tvLokasi.text = note.lokasi
            b.tvWaktu.text = DateFormatter.format(note.waktuDibuat)
            b.tvDeskripsi.text = note.deskripsi
        }
    }

    override fun onDestroyView() {
        AppLog.lifecycle(TAG, "onDestroyView")
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val TAG = "DetailFragment"
        private const val ARG_NOTE_ID = "note_id"

        fun newInstance(noteId: Long) = DetailFragment().apply {
            arguments = bundleOf(ARG_NOTE_ID to noteId)
        }
    }
}
