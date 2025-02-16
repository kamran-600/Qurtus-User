package com.qurtas.b2b.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.RecommendedProductAdapter
import com.qurtas.b2b.databinding.ActivityWishlistBinding
import com.qurtas.b2b.utils.statusBarTransparent

class WishlistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWishlistBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControll()
        observer()


    }

    private fun initView() {

        binding.rvWishlist.adapter = RecommendedProductAdapter {

        }
    }


    private fun initControll() {
        binding.ivBack.setOnClickListener {
            finish()
        }


    }

    private fun observer() {}
}