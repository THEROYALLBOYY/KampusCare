package com.kampuscare.app.ui.detail

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kampuscare.app.R

/**
 * Dialog konfirmasi hapus (Batal / Hapus). Memakai DialogFragment supaya dialog bertahan saat rotasi.
 * Hasil dikirim lewat Fragment Result API; tidak ada penghapusan di sini.
 */
class DeleteConfirmDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val judul = requireArguments().getString(ARG_JUDUL).orEmpty()
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, judul))
            .setNegativeButton(R.string.btn_batal, null)          // Batal: tutup saja, data tidak berubah
            .setPositiveButton(R.string.btn_hapus) { _, _ ->
                parentFragmentManager.setFragmentResult(REQUEST_KEY, bundleOf(RESULT_CONFIRMED to true))
            }
            .create()
    }

    override fun onStart() {
        super.onStart()
        // Tombol Hapus berwarna merah agar jelas berbeda dari Batal.
        (dialog as? AlertDialog)?.getButton(AlertDialog.BUTTON_POSITIVE)
            ?.setTextColor(ContextCompat.getColor(requireContext(), R.color.error))
    }

    companion object {
        const val TAG = "DeleteConfirmDialog"
        const val REQUEST_KEY = "delete_confirm_request"
        const val RESULT_CONFIRMED = "confirmed"
        private const val ARG_JUDUL = "judul"

        fun newInstance(judul: String) = DeleteConfirmDialogFragment().apply {
            arguments = bundleOf(ARG_JUDUL to judul)
        }
    }
}
