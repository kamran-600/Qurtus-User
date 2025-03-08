package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.databinding.ActivityOrderPlacedSuccessfulBinding
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack

class OrderPlacedSuccessfulActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderPlacedSuccessfulBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderPlacedSuccessfulBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()
        enableTranslateActivityAnimation()


        initView()
        initControl()
        observer()

    }

    private fun initView() {

    }

    private fun initControl() {
        binding.trackOrderBtn.setOnClickListener {
            showToast("Under Development...")
        }
        binding.continueShoppingBtn.setOnClickListener {
            moveActivity(MainActivity())
            finishAffinity()
        }
    }

    private fun observer() {

    }
}