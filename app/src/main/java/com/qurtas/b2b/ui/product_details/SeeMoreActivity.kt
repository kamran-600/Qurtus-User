package com.qurtas.b2b.ui.product_details

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.SeeMoreProductAdapter
import com.qurtas.b2b.databinding.ActivitySeeMoreBinding
import com.qurtas.b2b.utils.statusBarTransparent

class SeeMoreActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySeeMoreBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeeMoreBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()

    }

    private fun initView() {
        binding.rvMoreProduct.adapter = SeeMoreProductAdapter()
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {}
}