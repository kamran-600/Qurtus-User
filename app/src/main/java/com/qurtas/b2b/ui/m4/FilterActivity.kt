package com.qurtas.b2b.ui.m4

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.ProductCategoryFilterAdapter
import com.qurtas.b2b.databinding.ActivityFilterBinding
import com.qurtas.b2b.utils.statusBarTransparent
import com.qurtas.b2b.utils.statusBarTransparentBlack

class FilterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFilterBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFilterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()

        initView()
        initControl()
        observer()

    }


    private fun initView() {
        val list = listOf(
            CategoryModel("Categories"),
            CategoryModel("Brand"),
            CategoryModel("Price Range"),
            CategoryModel("Discount Range")
        )

        binding.rvProductCategoryFilter.adapter = ProductCategoryFilterAdapter(list) { it ->
            when (it) {
                "Categories" -> {
                    binding.clCategories.isVisible = true
                    binding.clRangePrice.isVisible = false
                }

                "Brand" -> {
                    binding.clCategories.isVisible = true
                    binding.clRangePrice.isVisible = false
                }

                "Price Range" -> {
                    binding.clCategories.isVisible = false
                    binding.clRangePrice.isVisible = true

                }

                "Discount Range" -> {
                    binding.clCategories.isVisible = true
                    binding.clRangePrice.isVisible = false
                }

            }
        }
        binding.rvFilter.adapter = ProductCategoryFilterAdapter(list) {

        }
    }

    private fun initControl() {
        binding.tvClose.setOnClickListener { finish() }
    }

    private fun observer() {}


    data class CategoryModel(val name: String)
}
