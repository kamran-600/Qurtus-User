package com.qurtas.b2b.ui.m4

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.qurtas.b2b.adapter.ProductMultipleImage
import com.qurtas.b2b.adapter.ViewPagerProductImagesAdapter
import com.qurtas.b2b.databinding.ActivityProductImagesBinding
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.statusBarTransparentBlack
import com.qurtas.b2b.utils.viewPagerTransformation
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProductImagesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductImagesBinding
    private val viewModel by viewModels<CategorySubCategoryViewModel>()

    private lateinit var imageList: ArrayList<String>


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
        imageList = intent.getStringArrayListExtra("imageList")!!

        binding.viewPagerProductImage.adapter = ViewPagerProductImagesAdapter(imageList)
        binding.viewPagerProductImage.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                ProductMultipleImage.selectedPosition = position
                binding.rvProductMultipleImage.adapter?.notifyDataSetChanged()
            }
        })


        binding.viewPagerProductImage.setPageTransformer { page, position ->
            viewPagerTransformation(
                page,
                position
            )
        }

        binding.rvProductMultipleImage.adapter = ProductMultipleImage(imageList) { position ->
            binding.viewPagerProductImage.currentItem = position
        }
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { finish() }

        binding.btnNext.setOnClickListener {
            if (binding.viewPagerProductImage.currentItem < imageList.size - 1) {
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

    private fun observer() {


    }

}