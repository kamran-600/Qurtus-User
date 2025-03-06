package com.qurtas.b2b.ui.m4

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.CategoryListAdapter
import com.qurtas.b2b.adapter.DiscountListAdapter
import com.qurtas.b2b.adapter.FilterBrandListAdapter
import com.qurtas.b2b.adapter.ProductCategoryFilterAdapter
import com.qurtas.b2b.databinding.ActivityFilterBinding
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.ui.m4.product_details.ProductActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.drawerAnimation
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.formatTwoDigits
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack
import dagger.hilt.android.AndroidEntryPoint
import java.util.ArrayList
import java.util.Locale

@AndroidEntryPoint
class FilterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFilterBinding
    private val viewModelCategory: CategorySubCategoryViewModel by viewModels()

    private var selectedCategory: Int? = null
    private var brandList: List<Int>? = null
    private var discountRangePrice: String? = null
    private var minPrice: Double? = null
    private var maxPrice: Double? = null


    val discountList = listOf(
        FilterDataModel("Upto 3%"),
        FilterDataModel("Upto 5%"),
        FilterDataModel("Upto 7%"),
        FilterDataModel("Upto 10%"),
        FilterDataModel("Upto 12%"),
        FilterDataModel("Upto 15%"),
        FilterDataModel("Upto 20%"),
        FilterDataModel("Upto 30%"),
        FilterDataModel("Upto 50%"),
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

//        enableTranslateActivityAnimation()
        initView()
        initControl()
        observeViewModel()

    }

    private fun initView() {

        selectedCategory = intent.getIntExtra("categoryId", 0)
        discountRangePrice = intent.getStringExtra("discountRange")
        minPrice = intent.getDoubleExtra("minPrice", 0.0)
        maxPrice = intent.getDoubleExtra("maxPrice", 0.0)
        brandList = intent.getIntegerArrayListExtra("brandList") ?: emptyList()


        binding.rvProductCategoryFilter.adapter =
            ProductCategoryFilterAdapter(filterList) { selectedFilter ->
                binding.cbAllCategory.isChecked = false
                when (selectedFilter) {
                    "Categories" -> {
                        binding.cbAllCategory.visibility = View.GONE
                        viewModelCategory.getCategoryList(SharedPreference.get(this).accessToken.toString())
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
        categoryList: List<CategoryResponse.Data>
    ) {
        binding.clCategories.isVisible = true
        binding.clRangePrice.isVisible = false

//        binding.cbAllCategory.text = "Select All(${categoryList.size})"

        val selectedCategoryIndex =
            categoryList.indexOf(categoryList.find { it.id == selectedCategory })
        log(selectedCategoryIndex.toString())

        val adapter = CategoryListAdapter(
            categoryList,
//            if (selectedCategoryIndex >= 0) selectedCategoryIndex else 0
            selectedCategoryIndex
        ) { selectedCategory ->
            this.selectedCategory = selectedCategory
        }
        binding.rvFilter.adapter = adapter
        binding.tvClearForCurrentShowingAdapter.setOnClickListener {
            adapter.clearAll()
        }

    }


    private fun showBrandFilter() {
        binding.clCategories.isVisible = true
        binding.clRangePrice.isVisible = false
        binding.cbAllCategory.visibility = View.VISIBLE
        val accessToken = SharedPreference.get(this).accessToken
        categoryViewModel.brandListHitApi("Bearer $accessToken")
    }

    private fun showPriceRangeFilter() {
        binding.clCategories.isVisible = false
        binding.clRangePrice.isVisible = true
    }

    private fun showDiscountRangeFilter(discountList: List<FilterDataModel>) {
        binding.cbAllCategory.isVisible = false
        binding.clCategories.isVisible = true
        binding.clRangePrice.isVisible = false

        val selectedDiscountName = "Upto ${discountRangePrice}%"
        val selectedDiscountPosition =
            discountList.indexOf(discountList.find { it.name == selectedDiscountName })

        val adapter =
            DiscountListAdapter(discountList, selectedDiscountPosition) { selectedDiscount ->
                discountRangePrice = selectedDiscount
            }
        binding.rvFilter.adapter = adapter
        binding.tvClearForCurrentShowingAdapter.setOnClickListener { adapter.clearAll() }
//
//        binding.cbAllCategory.setOnClickListener { adapter.makeAllSelectedUnSelected() }
    }

    private fun initControl() {
        binding.tvClose.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.tvClearAll.setOnClickListener {
            clearAllFilter()
        }

        binding.tvApply.setOnClickListener {
            val intent = Intent().apply {
                putExtra("minPrice", minPrice?.formatTwoDigits())
                putExtra("maxPrice", maxPrice?.formatTwoDigits())
                putExtra("categoryId", selectedCategory)
                putIntegerArrayListExtra("brandList", ArrayList(brandList))
                putExtra("discountRange", discountRangePrice)
                putExtra("comeFrom", intent.getStringExtra("comeFrom"))
            }
            setResult(Activity.RESULT_OK, intent)
            finish()
//            enableTranslateActivityAnimation()
        }

        binding.priceRangeSlider.values =
            listOf(minPrice?.toFloat() ?: 0.01f, maxPrice?.toFloat() ?: 1000.0f)
        binding.tvMinPrice.text =
            String.format(Locale.getDefault(), "%.2f", binding.priceRangeSlider.values[0]) + " د.ع"
        binding.tvMaxPrice.text =
            String.format(Locale.getDefault(), "%.2f", binding.priceRangeSlider.values[1]) + " د.ع"

        binding.priceRangeSlider.addOnChangeListener { slider, _, _ ->
            minPrice = slider.values[0].toDouble()
            maxPrice = slider.values[1].toDouble()
            binding.tvMinPrice.text = String.format("%.2f", minPrice) + " د.ع"
            binding.tvMaxPrice.text = String.format("%.2f", maxPrice) + " د.ع"
        }
    }

    private fun observeViewModel() {

        viewModelCategory.allCategoryListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showCategoryFilter(it.data.data)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this, false)
                }

            }

        }



        categoryViewModel.brandListResponse.observe(this) { result ->
            ProgressDialogUtils.getInstance().hideProgress()
            when (result) {
                is ApiResult.Success -> {
                    binding.cbAllCategory.text = "Select All(${result.data.data.size})"
                    binding.cbAllCategory.isChecked = result.data.data.size == brandList?.size
                    log(brandList.toString())
                    val positions = result.data.data.mapIndexedNotNull { index, item ->
                        if (brandList?.contains(item.id) == true) index else null
                    }
                    val adapter = FilterBrandListAdapter(
                        result.data.data,
                        positions.toMutableList(),
                    ) { selectedBrands ->
                        log("selectedIds : $selectedBrands")
                        brandList = selectedBrands
                        log("brandList in adapter : $brandList")
                        binding.cbAllCategory.isChecked = result.data.data.size == brandList?.size
                    }
                    binding.rvFilter.adapter = adapter
                    binding.tvClearForCurrentShowingAdapter.setOnClickListener { adapter.clearAll() }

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
        binding.tvClearForCurrentShowingAdapter.performClick()
        brandList = emptyList()
        selectedCategory = null
        minPrice = null
        maxPrice = null
        discountRangePrice = null
        binding.cbAllCategory.isChecked = false
        val intent = Intent().apply {
            putExtra("comeFrom", intent.getStringExtra("comeFrom"))
        }
        setResult(Activity.RESULT_OK, intent)
        finish()

    }


    data class FilterDataModel(val name: String)
}
