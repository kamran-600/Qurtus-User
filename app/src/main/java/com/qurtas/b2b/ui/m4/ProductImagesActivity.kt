package com.qurtas.b2b.ui.m4

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.ProductMultipleImage
import com.qurtas.b2b.adapter.ViewPagerProductImagesAdapter
import com.qurtas.b2b.databinding.ActivityProductImagesBinding
import com.qurtas.b2b.utils.statusBarTransparentBlack
import com.qurtas.b2b.utils.viewPagerTransformation

class ProductImagesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductImagesBinding

    val images = listOf(
        R.drawable.pages, R.drawable.img, R.drawable.img_, R.drawable.img
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductImagesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()


        initView()
        initControl()
        observer()

    }


    private fun initView() {


        binding.viewPagerProductImage.adapter = ViewPagerProductImagesAdapter(images)
        binding.viewPagerProductImage.setPageTransformer { page, position ->
            viewPagerTransformation(page, position)
        }

        binding.rvProductMultipleImage.adapter = ProductMultipleImage()
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { finish() }

        binding.btnNext.setOnClickListener {
            if (binding.viewPagerProductImage.currentItem < images.size - 1) {
                binding.viewPagerProductImage.currentItem += 1
            }
        }

        // Handle Previous Button Click
        binding.btnPrevious.setOnClickListener {
            if (binding.viewPagerProductImage.currentItem > 0) {
                binding.viewPagerProductImage.currentItem -= 1
            }
        }

    }

    private fun observer() {}

}