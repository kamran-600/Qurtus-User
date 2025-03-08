package com.qurtas.b2b.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityMainBinding
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreference: SharedPreference


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sharedPreference = SharedPreference.get(this)
        statusBarTransparent()

        sharedPreference.isLoggedIn = "1"

        onBackPress()

        initView()
    }

    private fun onBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
                if (bottomNav.selectedItemId != R.id.home) {
                    bottomNav.selectedItemId = R.id.home
                } else {
                    finish()
                }
            }
        })
    }

    private fun initView() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as? NavHostFragment
        navHostFragment?.let { navController ->
            binding.bottomNav.setupWithNavController(navController.navController)
        }


    }
}