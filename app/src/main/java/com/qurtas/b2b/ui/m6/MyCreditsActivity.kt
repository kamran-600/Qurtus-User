package com.qurtas.b2b.ui.m6

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.MyCreditHistoryAdapter
import com.qurtas.b2b.databinding.ActivityMyCreditsBinding
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.statusBarTransparent

class MyCreditsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyCreditsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyCreditsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()

    }

    private fun initView() {
        binding.rvMyCreditHistory.adapter = MyCreditHistoryAdapter()
    }

    private fun initControl() {
        binding.backBtn.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.tvPay.setOnClickListener { moveActivity(OutstandingPaymentActivity()) }
    }

    private fun observer() {}


}