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

    private var categoryFilterList: List<String>? = null
    private var brandList: List<Int>? = null
    private var discountRangeList: List<String>? = null
    private var minPrice: Int? = null
    private var maxPrice: Int? = null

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

    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFilterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()

        initView()
        initControl()
        observeViewModel()
    }

    private fun initView() {


        binding.rvProductCategoryFilter.adapter =
            ProductCategoryFilterAdapter(filterList) { selectedFilter ->
                binding.cbAllCategory.isChecked = false
                when (selectedFilter) {
                    "Categories" -> {
                        showCategoryFilter(categoryList, discountList)
                    }

                    "Brand" -> {
                        showBrandFilter()
                    }

                    "Price Range" -> {
                        showPriceRangeFilter()
                    }

                    "Discount Range" -> {
                        showDiscountRangeFilter(discountList)
                    }
                }
            }
    }

    private fun showCategoryFilter(
        categoryList: List<FilterDataModel>,
        discountList: List<FilterDataModel>
    ) {
        binding.clCategories.isVisible = true
        binding.clRangePrice.isVisible = false
        val adapter = CategoryAndDiscountListAdapter(categoryList) { selectedCategories ->
            categoryFilterList = selectedCategories
            binding.cbAllCategory.isChecked = categoryList.size == selectedCategories.size
        }
        binding.rvFilter.adapter = adapter
        binding.cbAllCategory.setOnClickListener { adapter.makeAllSelectedUnSelected() }
    }

    private fun showBrandFilter() {
        binding.clCategories.isVisible = true
        binding.clRangePrice.isVisible = false
        val accessToken = SharedPreference.get(this).accessToken
        categoryViewModel.brandListHitApi("Bearer $accessToken")
    }

    private fun showPriceRangeFilter() {
        binding.clCategories.isVisible = false
        binding.clRangePrice.isVisible = true
    }

    private fun showDiscountRangeFilter(discountList: List<FilterDataModel>) {
        binding.clCategories.isVisible = true
        binding.clRangePrice.isVisible = false
        val adapter = CategoryAndDiscountListAdapter(discountList) { selectedDiscounts ->
            discountRangeList = selectedDiscounts
            binding.cbAllCategory.isChecked = discountList.size == selectedDiscounts.size
        }
        binding.rvFilter.adapter = adapter
        binding.cbAllCategory.setOnClickListener { adapter.makeAllSelectedUnSelected() }
    }

    private fun initControl() {
        binding.tvClose.setOnClickListener { finish() }
        binding.tvClearAll.setOnClickListener {
            clearAllFilter()
        }

        binding.tvApply.setOnClickListener {
            val intent = Intent(this, ProductActivity::class.java).apply {
                putExtra("minPrice", minPrice ?: 0)
                putExtra("maxPrice", maxPrice ?: 0)

                when {
                    !categoryFilterList.isNullOrEmpty() -> {
                        putStringArrayListExtra("categoryFilterList", ArrayList(categoryFilterList))
                    }

                    !brandList.isNullOrEmpty() -> {
                        putIntegerArrayListExtra("brandList", ArrayList(brandList))
                    }

                    !discountRangeList.isNullOrEmpty() -> {
                        putStringArrayListExtra("discountRangeList", ArrayList(discountRangeList))
                    }
                }
            }
            startActivity(intent)
            finish()
        }

        binding.priceRangeSlider.addOnChangeListener { slider, _, _ ->
            minPrice = slider.values[0].toInt()
            maxPrice = slider.values[1].toInt()
            binding.tvMinPrice.text = minPrice.toString() + " د.ع"
            binding.tvMaxPrice.text = maxPrice.toString() + " د.ع"
        }
    }

    private fun observeViewModel() {
        categoryViewModel.brandListResponse.observe(this) { result ->
            ProgressDialogUtils.getInstance().hideProgress()
            when (result) {
                is ApiResult.Success -> {
                    val adapter = FilterBrandListAdapter(result.data.data) { selectedBrands ->
                        brandList = selectedBrands
                        binding.cbAllCategory.isChecked =
                            result.data.data.size == selectedBrands.size
                    }
                    binding.rvFilter.adapter = adapter
                    binding.cbAllCategory.setOnClickListener { adapter.makeAllSelectedUnSelected() }
                }

                is ApiResult.APIError -> {
                    showToast(result.string)
                }

                is ApiResult.Error -> {
                    showToast(result.exception.message ?: "An error occurred")
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@FilterActivity, false)
                }
            }
        }
    }

    private fun clearAllFilter() {
        recreate()
//        showCategoryFilter(categoryList, discountList)
//        showBrandFilter()
//        showPriceRangeFilter()
//        showDiscountRangeFilter(discountList)

        if (binding.cbAllCategory.isChecked) {
            binding.cbAllCategory.isChecked = false
        }

    }


    data class FilterDataModel(val name: String)
}
