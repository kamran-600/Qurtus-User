package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityAddCardBinding
import com.qurtas.b2b.utils.statusBarTransparentBlack

class AddCardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddCardBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()

        initView()
        initControl()
        observer()

    }

    private fun initView() {}
    private fun initControl() {}
    private fun observer() {}


}