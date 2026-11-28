package com.kampuscare.app.ui.notes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kampuscare.app.R
import com.kampuscare.app.adapter.NoteAdapter
import com.kampuscare.app.data.model.SortOrder
import com.kampuscare.app.databinding.FragmentNotesBinding
import com.kampuscare.app.ui.form.FormActivity
import com.kampuscare.app.ui.main.MainNavigator
import com.kampuscare.app.utils.AppLog
import com.kampuscare.app.viewmodel.CatatanViewModel

/** Layar 2 - Daftar Catatan (RecyclerView) dengan state loading, kosong, dan berisi. */
class NotesFragment : Fragment() {

    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels { CatatanViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLog.lifecycle(TAG, "onViewCreated")

        val adapter = NoteAdapter { noteId ->
            (activity as? MainNavigator)?.openDetail(noteId)   // ID item yang ditekan dikirim ke Rincian
        }
        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotes.adapter = adapter

        val openForm = View.OnClickListener { startActivity(FormActivity.newIntent(requireContext())) }
        binding.fabTambah.setOnClickListener(openForm)
        binding.btnBuatPertama.setOnClickListener(openForm)

        viewModel.sortOrder.observe(viewLifecycleOwner) { order ->
            val label = if (order == SortOrder.OLDEST) R.string.sort_oldest else R.string.sort_newest
            binding.tvSortInfo.text = getString(R.string.sort_info, getString(label))
        }

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
            val empty = notes.isEmpty()
            binding.progress.isVisible = false
            binding.rvNotes.isVisible = !empty
            binding.fabTambah.isVisible = !empty
            binding.emptyGroup.isVisible = empty
        }
    }

    override fun onDestroyView() {
        AppLog.lifecycle(TAG, "onDestroyView")
        binding.rvNotes.adapter = null            // lepas adapter agar View tidak bocor
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val TAG = "NotesFragment"
    }
}
