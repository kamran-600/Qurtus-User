package com.qurtas.b2b.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.facebook.login.Login
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityLoginBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.fragments.selectlanguage.SelectLanguageFragment
import com.qurtas.b2b.fragments.splash.SplashFragment
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.replaceFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    lateinit var sharedPreference: SharedPreference


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        sharedPreference = SharedPreference.get(this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack() // Pop the top fragment
                } else {
                    // All fragments have been popped, allow the activity to finish
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })


        if (intent.getStringExtra("fromHome") == "fromHome") {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, LoginFragment()).commit()

        }else {

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SplashFragment()).commit()

            val fragment =
                if (sharedPreference.selectedLanguage.isEmpty()) SelectLanguageFragment()
                else LoginFragment()
            lifecycleScope.launch {
                delay(2000L)

                if (sharedPreference.isLoggedIn == "1") {
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finishAffinity()
                } else replaceFragment(fragment)
            }
        }


    }
}