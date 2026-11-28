package com.kampuscare.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kampuscare.app.BuildConfig
import com.kampuscare.app.R
import com.kampuscare.app.data.model.SortOrder
import com.kampuscare.app.databinding.FragmentSettingsBinding
import com.kampuscare.app.ui.form.FormActivity
import com.kampuscare.app.ui.main.MainNavigator
import com.kampuscare.app.utils.AppLog
import com.kampuscare.app.utils.IntentKeys
import com.kampuscare.app.viewmodel.CatatanViewModel

/** Layar 5 - Pengaturan: urutan daftar (SharedPreferences) dan identitas pengembang. */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels { CatatanViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLog.lifecycle(TAG, "onViewCreated")

        // Tampilkan pilihan yang tersimpan (dipulihkan dari SharedPreferences oleh ViewModel).
        viewModel.sortOrder.observe(viewLifecycleOwner) { order ->
            val id = if (order == SortOrder.OLDEST) R.id.rbOldest else R.id.rbNewest
            if (binding.rgSort.checkedRadioButtonId != id) binding.rgSort.check(id)
        }
        binding.rgSort.setOnCheckedChangeListener { _, checkedId ->
            viewModel.setSortOrder(if (checkedId == R.id.rbOldest) SortOrder.OLDEST else SortOrder.NEWEST)
        }

        // Alat uji U15 - hanya tampil pada build debug.
        binding.debugCard.isVisible = BuildConfig.DEBUG
        binding.btnDebugDetail.setOnClickListener {
            (activity as? MainNavigator)?.openDetail(IntentKeys.MISSING_ID_FOR_TEST)
        }
        binding.btnDebugForm.setOnClickListener {
            startActivity(FormActivity.newIntent(requireContext(), IntentKeys.MISSING_ID_FOR_TEST))
        }
    }

    override fun onDestroyView() {
        AppLog.lifecycle(TAG, "onDestroyView")
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val TAG = "SettingsFragment"
    }
}
