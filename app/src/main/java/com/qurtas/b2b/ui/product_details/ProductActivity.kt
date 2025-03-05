package com.qurtas.b2b.ui.product_details

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.ProductAdapter
import com.qurtas.b2b.adapter.SearchProductAdapter
import com.qurtas.b2b.adapter.SortByProductBottomSheetAdapter
import com.qurtas.b2b.databinding.ActivityProductBinding
import com.qurtas.b2b.databinding.SortByProductBottomsheetBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductBySubCategoryRequest
import com.qurtas.b2b.dataclass.ProductSearchRequest
import com.qurtas.b2b.dataclass.SortingListModelRequest
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.m4.FilterActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.drawerAnimation
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.onSearch
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class ProductActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()


//    private var categoryFilterList: List<String>? = null
//    private var brandList: List<Int>? = null
//    private var discountRangeList: List<String>? = null

    var selectedSortPosition = -1


    private lateinit var binding: ActivityProductBinding
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()



        initView()
        initControl()
        observer()
        enableTranslateActivityAnimation()
    }

    private fun initView() {

//
//        // Retrieve data from Intent

        log(intent.getStringExtra("categoryId").toString())
        log(intent.getIntegerArrayListExtra("brandList")?.toList().toString())
//        discountRangeList = intent.getStringArrayListExtra("discountRangeList")?.toList()
//        brand_id = brandList.orEmpty().map { it.toString() }
//        min_price = minPrice!!,
//        max_price = maxPrice!!,

        // hit api
        if (intent.getStringExtra("from_search") == "from_search") {
            binding.etSearchBar.setText(intent.getStringExtra("search_query"))
            searchProductApi(intent.getStringExtra("search_query") ?: "")
        } else {
            subCategoryProductAndSearch(
                category_id = intent.getStringExtra("categoryId"),
                min_price = intent.getDoubleExtra("minPrice", 0.0),
                max_price = intent.getDoubleExtra("maxPrice", 0.0),
                brand_id = intent.getIntegerArrayListExtra("brandList") ?: emptyList(),
                discount = intent.getStringExtra("discountRange")
            )

        }
    }


    private fun initControl() {


        binding.tvFilter.setOnClickListener {
            startActivity(Intent(this, FilterActivity::class.java).apply {
                putExtra("minPrice", intent.getDoubleExtra("minPrice", 0.01))
                putExtra("maxPrice", intent.getDoubleExtra("maxPrice", 1000.0))
                putExtra("categoryId", intent.getStringExtra("categoryId"))
                putExtra("discountRange", intent.getStringExtra("discountRange"))
                putIntegerArrayListExtra(
                    "brandList", intent.getIntegerArrayListExtra("brandList")
                )
            })
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(
                    Activity.OVERRIDE_TRANSITION_CLOSE,
                    R.anim.activity_slide_in_reverse,  // Activity A
                    R.anim.activity_slide_out_reverse  // Activity B
                )
            }else{
                onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        finish()
                        overridePendingTransition(R.anim.activity_slide_in_reverse, R.anim.activity_slide_out_reverse)
                    }

                })
            }
        }

        binding.tvSortBy.setOnClickListener { bottomSheetDialog() }

        binding.ivBack.setOnClickListener { finish() }
        binding.etSearchBar.onSearch {
            if (intent.getStringExtra("from_search") == "from_search") {
                searchProductApi(it)
            } else {
                subCategoryProductAndSearch(query = it)
            }
        }

    }

    private fun observer() {

        //search product
        viewModel.searchProductResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()
                    val adapter =
                        SearchProductAdapter(it.data.data, onAddFavoriteCLick = { productId ->
                            viewModel.addRemoveWishList(
                                "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                request = AddOrRemoveWishlistRequest(product_id = productId),
                            )
                        }, onClickItem = { productId ->
                            startActivity(
                                Intent(this, ProductDetailsActivity::class.java).putExtra(
                                    "productId", productId
                                )
                            )
                        })
                    binding.rvProduct.adapter = adapter
//                    showToast(it.data.message)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@ProductActivity, false)
                }
            }

        }

        //sub category
        viewModel.subCategoryProductAndSearchResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()

                    val adapter = ProductAdapter(
                        itemList = it.data.data,
                        clickOnWishList = { productId ->
                            viewModel.addRemoveWishList(
                                "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                request = AddOrRemoveWishlistRequest(product_id = productId),
                            )
                        },
                        onClickItem = { productId ->
                            startActivity(
                                Intent(
                                    this, ProductDetailsActivity::class.java
                                ).putExtra("productId", productId)
                            )
                        },
                    )

                    binding.rvProduct.adapter = adapter
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
//                    ProgressDialogUtils.getInstance().showProgress(this@ProductActivity, false)
                }
            }
        }
        //wishlist  response
        viewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    subCategoryProductAndSearch(
                        category_id = intent.getStringExtra("categoryId"),
                        min_price = intent.getDoubleExtra("minPrice", 0.0),
                        max_price = intent.getDoubleExtra("maxPrice", 0.0),
                        brand_id = intent.getIntegerArrayListExtra("brandList") ?: emptyList(),
                        discount = intent.getStringExtra("discountRange")
                    )
                    showToast(it.data.message)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@ProductActivity, false)
                }
            }
        }

    }

    private fun subCategoryProductAndSearch(
        category_id: String? = intent.getStringExtra("categoryId"),
        min_price: Double? = intent.getDoubleExtra("minPrice", 0.0),
        max_price: Double? = intent.getDoubleExtra("maxPrice", 0.0),
        brand_id: List<Int> = intent.getIntegerArrayListExtra("brandList") ?: emptyList(),
        sort_by: String? = null,
        query: String? = null,
        discount: String? = intent.getStringExtra("discountRange") ?: ""
    ) {
        viewModel.subCategoryProductAndSearch(
            accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
            request = ProductBySubCategoryRequest(
                brand_id = brand_id.map { it.toString() },
                category_id = category_id ?: SharedPreference.get(this).categoryId.toString(),
                max_price = max_price,
                min_price = min_price,
                sort_by = sort_by ?: getSortingKey(selectedSortPosition),
                subcategory_id = SharedPreference.get(this).subCategoryId.toString(),
                search = query ?: binding.etSearchBar.text.toString(),
                discount = discount
            )
        )
    }

    private fun searchProductApi(query: String = "") {
        viewModel.searchProduct(
            "Bearer " + SharedPreference.get(this).accessToken.toString(),
            ProductSearchRequest(search = query)
        )
    }

    private fun bottomSheetDialog() {
        val sortingList = listOf(
            SortingListModelRequest("Recommended"),
            SortingListModelRequest("Price - Low to High"),
            SortingListModelRequest("Price - High to Low"),
            SortingListModelRequest("Best Rating"),
            SortingListModelRequest("Popularity")
        )
        val dialogBinding = SortByProductBottomsheetBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(dialogBinding.root)
        dialog.show()

        dialogBinding.rvSortProduct.adapter = SortByProductBottomSheetAdapter(sortingList,
            selectedPosition = selectedSortPosition,
            onItemClicked = { position ->
                dialog.dismiss()
                selectedSortPosition = position
                subCategoryProductAndSearch(sort_by = getSortingKey(selectedSortPosition))
            })

        dialogBinding.tvClearAll.setOnClickListener {
            dialog.dismiss()
            selectedSortPosition = -1
            subCategoryProductAndSearch(sort_by = getSortingKey(-1))
        }

    }

    private fun getSortingKey(position: Int): String {
        val sortOption = when (position) {
            0 -> "recommended"
            1 -> "low_to_high"
            2 -> "high_to_low"
            3 -> "best_rating"
            4 -> "popularity"
            else -> ""
        }
        return sortOption

    }


}