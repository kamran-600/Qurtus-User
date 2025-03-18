package com.qurtas.b2b.ui.m6

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.databinding.ActivityOrderDetailBinding
import com.qurtas.b2b.utils.statusBarTransparent

class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()
    }

    private fun initView() {

        val text = "Your Reward on this order is 200 Loyalty Points"
        val spannable = SpannableString(text)
        spannable.setSpan(StyleSpan(Typeface.BOLD), 31, 34, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.setSpan(ForegroundColorSpan(Color.BLACK), 31, 34, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding.tvRewardOnThisOrder.text = spannable


    }
    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun observer() {}
}