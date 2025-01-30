package com.qurtas.b2b.activity

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityLoginBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.fragments.selectlanguage.SelectLanguageFragment
import com.qurtas.b2b.fragments.signup.RegisterUserFragment
import com.qurtas.b2b.fragments.splash.SplashFragment
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.addFragment
import com.qurtas.b2b.utils.replaceFragment
import com.qurtas.b2b.utils.showToast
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
        sharedPreference = SharedPreference.get(this)



        if (intent.getStringExtra("fromHome") == "fromHome") {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, LoginFragment()).commit()
            return
        } else {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SplashFragment()).commit()
        }

        if (sharedPreference.isLongedIn == "1") {
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()
        }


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
//            replaceFragment(SplashFragment())
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SplashFragment()).commit()

            val fragment =
                if (Prefs.getBoolean(QurtasConstants.IS_LANGUAGE_SELECTED, false)) LoginFragment()
                else SelectLanguageFragment()
            lifecycleScope.launch {
                delay(3000L)
                replaceFragment(fragment)
            }
        }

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
    }
}