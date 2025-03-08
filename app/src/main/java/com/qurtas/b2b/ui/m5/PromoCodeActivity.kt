package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.PromoCodeAdapter
import com.qurtas.b2b.databinding.ActivityPromoCodeBinding
import com.qurtas.b2b.utils.statusBarTransparentBlack

class PromoCodeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPromoCodeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPromoCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()

        initView()
        initControl()
        observer()

    }

    private fun initView() {
        binding.rvPromocode.adapter = PromoCodeAdapter()

    }

    private fun initControl() {}
    private fun observer() {}


}