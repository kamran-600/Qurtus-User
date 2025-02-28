package com.qurtas.b2b.ui.m4

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.slider.RangeSlider
import com.qurtas.b2b.adapter.CategoryAndDiscountListAdapter
import com.qurtas.b2b.adapter.FilterBrandListAdapter
import com.qurtas.b2b.adapter.ProductCategoryFilterAdapter
import com.qurtas.b2b.databinding.ActivityFilterBinding
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.ui.product_details.ProductActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class FilterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFilterBinding


    private var categoryFilterList: List<String>? = emptyList()
    private var brandList: List<Int>? = emptyList()
    private var minPrice: Int? = 0
    private var maxPrice: Int? = 0
    private var discountRangeList: List<String>? = emptyList()

    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()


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

        val discountList = listOf(
            FilterDataModel("10%"),
            FilterDataModel("20%"),
            FilterDataModel("30%"),
            FilterDataModel("40%"),
            FilterDataModel("50%")
        )

        val categoryList = listOf(
            FilterDataModel("Pens"),
            FilterDataModel("Folders"),
            FilterDataModel("Table Lamps"),
            FilterDataModel("Files"),
            FilterDataModel("Pen Holders")
        )


        val filterList = listOf(
            FilterDataModel("Categories"),
            FilterDataModel("Brand"),
            FilterDataModel("Price Range"),
            FilterDataModel("Discount Range")
        )
        binding.rvProductCategoryFilter.adapter = ProductCategoryFilterAdapter(filterList) {
            if (binding.cbAllCategory.isChecked) binding.cbAllCategory.isChecked = false
            when (it) {
                "Categories" -> {
                    binding.clCategories.isVisible = true
                    binding.clRangePrice.isVisible = false
                    val adapter = CategoryAndDiscountListAdapter(categoryList) { namesList ->
                        categoryFilterList = namesList
                        binding.cbAllCategory.isChecked = discountList.size == namesList.size
                    }

                    binding.rvFilter.adapter = adapter
                    binding.cbAllCategory.setOnClickListener {
                        adapter.makeAllSelectedUnSelected()
                    }
                }

                "Brand" -> {
                    binding.clCategories.isVisible = true
                    binding.clRangePrice.isVisible = false
                    categoryViewModel.brandListHitApi("Bearer " + SharedPreference.get(this).accessToken.toString())
                }

                "Price Range" -> {
                    binding.clCategories.isVisible = false
                    binding.clRangePrice.isVisible = true

                }

                "Discount Range" -> {
                    binding.clCategories.isVisible = true
                    binding.clRangePrice.isVisible = false
                    val adapter = CategoryAndDiscountListAdapter(discountList) { discountRangList ->
                        discountRangeList = discountRangList
                        binding.cbAllCategory.isChecked = discountList.size == discountRangList.size

                    }
                    binding.rvFilter.adapter = adapter
                    binding.cbAllCategory.setOnClickListener {
                        adapter.makeAllSelectedUnSelected()
                    }
                }

            }
        }


    }

    private fun initControl() {

        binding.tvClose.setOnClickListener { finish() }

        binding.tvApply.setOnClickListener {
            startActivity(Intent(this, ProductActivity::class.java).apply {
                putExtra("minPrice", minPrice)
                putExtra("maxPrice", maxPrice)
                putStringArrayListExtra("categoryListList", categoryFilterList as ArrayList<String>)
                putStringArrayListExtra("brandList", brandList?.map { it.toString() } as ArrayList<String>)
                putStringArrayListExtra("discountList", discountRangeList as ArrayList<String>)
            })
            finish()
        }

        binding.priceRangeSlider.addOnChangeListener(RangeSlider.OnChangeListener { slider, value, fromUser ->
            minPrice = slider.values[0].toString().toInt()
            maxPrice = slider.values[1].toString().toInt()
            binding.tvMinPrice.text = minPrice.toString()
            binding.tvMaxPrice.text = maxPrice.toString()
        })


    }


    private fun observer() {
        categoryViewModel.brandListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    val adapter = FilterBrandListAdapter(it.data.data) { brandIdList ->
                        brandList = brandIdList
                        binding.cbAllCategory.isChecked = it.data.data.size == brandIdList.size
                    }
                    binding.rvFilter.adapter = adapter
                    binding.cbAllCategory.setOnClickListener {
                        adapter.makeAllSelectedUnSelected()
                    }

//                    showToast(it.data.message)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@FilterActivity, false)
                }
            }

        }

    }


    data class FilterDataModel(val name: String)
}
