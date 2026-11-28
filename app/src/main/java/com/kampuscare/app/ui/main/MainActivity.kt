package com.kampuscare.app.ui.main

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.kampuscare.app.R
import com.kampuscare.app.databinding.ActivityMainBinding
import com.kampuscare.app.ui.detail.DetailFragment
import com.kampuscare.app.ui.home.HomeFragment
import com.kampuscare.app.ui.notes.NotesFragment
import com.kampuscare.app.ui.settings.SettingsFragment
import com.kampuscare.app.utils.AppLog

/**
 * Activity utama = induk navigasi Fragment.
 *  - Tab (Beranda / Daftar / Pengaturan) memakai replace tanpa back stack.
 *  - Rincian ditumpuk di atas Daftar lewat back stack, jadi Back kembali ke Daftar.
 *  - Back di tab selain Beranda kembali ke Beranda; Back di Beranda menutup aplikasi.
 */
class MainActivity : AppCompatActivity(), MainNavigator {

    private lateinit var binding: ActivityMainBinding
    private var currentTab = TAB_HOME

    private val backToHomeCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            binding.bottomNav.selectedItemId = R.id.nav_home
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.lifecycle(TAG, "onCreate (recreated=${savedInstanceState != null})")
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState != null) {
            currentTab = savedInstanceState.getInt(KEY_TAB, TAB_HOME)
        }

        onBackPressedDispatcher.addCallback(this, backToHomeCallback)
        supportFragmentManager.addOnBackStackChangedListener { updateBackCallback() }

        // Tandai tab aktif TANPA memicu listener (listener dipasang setelahnya).
        binding.bottomNav.menu.findItem(menuIdFor(currentTab)).isChecked = true

        binding.bottomNav.setOnItemSelectedListener { item ->
            val tab = when (item.itemId) {
                R.id.nav_home -> TAB_HOME
                R.id.nav_list -> TAB_LIST
                R.id.nav_settings -> TAB_SETTINGS
                else -> return@setOnItemSelectedListener false
            }
            showTab(tab)
            true
        }
        // Menekan tab yang sedang aktif saat berada di Rincian -> kembali ke layar tab tersebut.
        binding.bottomNav.setOnItemReselectedListener {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }

        if (savedInstanceState == null) showTab(TAB_HOME)
        updateBackCallback()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, currentTab)
    }

    private fun showTab(tab: Int) {
        val fm = supportFragmentManager
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)   // buang Rincian bila ada
        val fragment: Fragment = when (tab) {
            TAB_LIST -> NotesFragment()
            TAB_SETTINGS -> SettingsFragment()
            else -> HomeFragment()
        }
        fm.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.container, fragment)
            .commit()
        currentTab = tab
        updateBackCallback()
    }

    private fun updateBackCallback() {
        backToHomeCallback.isEnabled =
            currentTab != TAB_HOME && supportFragmentManager.backStackEntryCount == 0
    }

    private fun menuIdFor(tab: Int) = when (tab) {
        TAB_LIST -> R.id.nav_list
        TAB_SETTINGS -> R.id.nav_settings
        else -> R.id.nav_home
    }

    // ---------- MainNavigator ----------
    override fun openDetail(noteId: Long) {
        val fm = supportFragmentManager
        if (fm.backStackEntryCount > 0) return        // sudah di Rincian: abaikan ketukan ganda
        AppLog.d(TAG, "openDetail id=$noteId")
        if (currentTab != TAB_LIST) {
            binding.bottomNav.selectedItemId = R.id.nav_list   // pastikan Rincian berada di atas tab Daftar
        }
        fm.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.container, DetailFragment.newInstance(noteId))
            .addToBackStack(null)
            .commit()
        fm.executePendingTransactions()
    }

    override fun openList() {
        binding.bottomNav.selectedItemId = R.id.nav_list
    }

    override fun backFromDetail() {
        supportFragmentManager.popBackStack()
    }

    // ---------- Lifecycle logging (lihat Logcat, tag "KampusCare") ----------
    override fun onStart() { super.onStart(); AppLog.lifecycle(TAG, "onStart") }
    override fun onResume() { super.onResume(); AppLog.lifecycle(TAG, "onResume") }
    override fun onPause() { super.onPause(); AppLog.lifecycle(TAG, "onPause") }
    override fun onStop() { super.onStop(); AppLog.lifecycle(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); AppLog.lifecycle(TAG, "onDestroy") }

    companion object {
        private const val TAG = "MainActivity"
        private const val KEY_TAB = "current_tab"
        private const val TAB_HOME = 0
        private const val TAB_LIST = 1
        private const val TAB_SETTINGS = 2
    }
}
