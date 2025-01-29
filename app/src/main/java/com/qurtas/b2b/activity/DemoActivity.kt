package com.qurtas.b2b.activity

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityDemoBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.utils.SharedPreference

class DemoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDemoBinding
    private lateinit var sharedPreference: SharedPreference

    private var backPressedTime: Long = 0
    private val backPressInterval = 2000

    private val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            val currentTime = System.currentTimeMillis()

            if (currentTime - backPressedTime < backPressInterval) {
                finishAffinity()
            } else {
                backPressedTime = currentTime
                Toast.makeText(
                    this@DemoActivity,
                    "Press back again to exit",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, callback)
        sharedPreference = SharedPreference.get(this)

        sharedPreference.isLongedIn = "1"


        //In M2 u can use main activity
        binding.logout.setOnClickListener {
            sharedPreference.isLongedIn = "0"
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("fromHome", "fromHome")
            startActivity(intent)
            finish()
        }


    }
}