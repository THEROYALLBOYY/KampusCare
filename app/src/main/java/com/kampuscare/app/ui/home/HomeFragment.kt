package com.kampuscare.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kampuscare.app.databinding.FragmentHomeBinding
import com.kampuscare.app.ui.form.FormActivity
import com.kampuscare.app.ui.main.MainNavigator
import com.kampuscare.app.utils.AppLog
import com.kampuscare.app.viewmodel.CatatanViewModel

/** Layar 1 - Beranda: nama aplikasi, penjelasan, jumlah catatan (dari Room), tombol Tambah Catatan. */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!       // binding mengikuti lifecycle VIEW fragment

    private val viewModel: CatatanViewModel by activityViewModels { CatatanViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLog.lifecycle(TAG, "onViewCreated")

        // Jumlah catatan dinamis dari database Room (bukan hardcoded).
        viewModel.count.observe(viewLifecycleOwner) { binding.tvCount.text = it.toString() }

        binding.btnTambah.setOnClickListener {
            startActivity(FormActivity.newIntent(requireContext()))
        }
        binding.btnLihat.setOnClickListener {
            (activity as? MainNavigator)?.openList()
        }
    }

    override fun onDestroyView() {
        AppLog.lifecycle(TAG, "onDestroyView")
        _binding = null                           // lepas binding agar tidak bocor memori
        super.onDestroyView()
    }

    companion object {
        private const val TAG = "HomeFragment"
    }
}
