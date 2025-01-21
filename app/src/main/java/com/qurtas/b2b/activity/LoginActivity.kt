package com.qurtas.b2b.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityLoginBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.fragments.selectlanguage.SelectLanguageFragment
import com.qurtas.b2b.fragments.splash.SplashFragment
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.replaceFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.getStringExtra(QurtasConstants.FLAG) != null) {
            val flag = intent.getStringExtra(QurtasConstants.FLAG)
            val fragment = when (flag) {
                QurtasConstants.CHANGE_LANGUAGE -> SelectLanguageFragment()
                QurtasConstants.LOGOUT -> LoginFragment()
                else -> null
            }
            fragment?.let {
                replaceFragment(it)
            }
        } else {
            replaceFragment(SplashFragment())
            val fragment =
                if (Prefs.getBoolean(QurtasConstants.IS_LANGUAGE_SELECTED, false)) LoginFragment()
                else SelectLanguageFragment()
            lifecycleScope.launch {
                delay(2000L)
                replaceFragment(fragment)
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (shouldExit()) {
                    finish()
                } else {
                    val fragmentList = setOf(
                        SelectLanguageFragment::class.java, LoginFragment::class.java
                    )
                    val currentFragment =
                        supportFragmentManager.findFragmentById(R.id.fragment_container)
                    if (currentFragment != null && fragmentList.contains(currentFragment::class.java)) {
                        this@LoginActivity.finish()
                    }
                }
            }

            private fun shouldExit(): Boolean {
                return true
            }
        })
    }
}