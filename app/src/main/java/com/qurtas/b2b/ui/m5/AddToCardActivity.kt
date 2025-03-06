package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.AddToCardItemAdapter
import com.qurtas.b2b.adapter.ProductItemsYouMissedAdapter
import com.qurtas.b2b.databinding.ActivityAddToCardBinding
import com.qurtas.b2b.utils.statusBarTransparent

class AddToCardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddToCardBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddToCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()


    }

    private fun initView() {
        binding.rvAddToCardItem.adapter= AddToCardItemAdapter()
        binding.rvItemsYouMissed.adapter= ProductItemsYouMissedAdapter()
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { finish() }
    }

    private fun observer() {}

}