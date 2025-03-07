package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.AddToCardItemAdapter
import com.qurtas.b2b.adapter.ProductItemsYouMissedAdapter
import com.qurtas.b2b.databinding.ActivityAddToCartBinding
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.statusBarTransparent

class AddToCartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddToCartBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddToCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()


    }

    private fun initView() {
        binding.rvAddToCardItem.adapter = AddToCardItemAdapter()
        binding.rvItemsYouMissed.adapter = ProductItemsYouMissedAdapter()
        binding.btnContinue.setOnClickListener { moveActivity(SaveAddressActivity()) }
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun observer() {}

}