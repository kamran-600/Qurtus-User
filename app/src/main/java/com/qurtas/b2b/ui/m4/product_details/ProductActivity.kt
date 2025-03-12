package com.qurtas.b2b.ui.m4.product_details

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.bottomsheet.BottomSheetDialog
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
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.onSearch
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint
import java.util.ArrayList


@AndroidEntryPoint
class ProductActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()


    private var comeFrom = ""
    private var categoryId = 0
    private var minPrice = 0.01
    private var maxPrice = 1000.0
    private var brandIds = emptyList<Int>()
    private var discount = ""

//    private var categoryFilterList: List<String>? = null
//    private var brandList: List<Int>? = null
//    private var discountRangeList: List<String>? = null

    var selectedSortPosition = -1
    private lateinit var notifyDataAdapter: () -> Unit

    private val filterResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { it ->
            if (it.resultCode == Activity.RESULT_OK) {

                comeFrom = it.data?.getStringExtra("comeFrom") ?: ""
                categoryId = it.data?.getIntExtra("categoryId", 0) ?: 0
                minPrice = it.data?.getDoubleExtra("minPrice", 0.01) ?: 0.01
                maxPrice = it.data?.getDoubleExtra("maxPrice", 1000.0) ?: 1000.0
                brandIds = it.data?.getIntegerArrayListExtra("brandList") ?: emptyList()
                discount = it.data?.getStringExtra("discountRange") ?: ""

                if (it.data?.getStringExtra("comeFrom") == "from_search") {
                    binding.etSearchBar.setText(it.data?.getStringExtra("search_query"))
                    binding.etSearchBar.setText(it.data?.getStringExtra("search_query"))
                    searchProductApi(it.data?.getStringExtra("search_query") ?: "")

                } else if (it.data?.getStringExtra("comeFrom") == "allproduct") {
                    subCategoryProductAndSearch(
                        seeMoreProduct = it.data?.getStringExtra("comeFrom") ?: "",
                        category_id = it.data?.getIntExtra("categoryId", 0) ?: 0,
                        min_price = it.data?.getDoubleExtra("minPrice", 0.01),
                        max_price = it.data?.getDoubleExtra("maxPrice", 1000.0),
                        brand_id = it.data?.getIntegerArrayListExtra("brandList") ?: emptyList(),
                        discount = it.data?.getStringExtra("discountRange")
                    )

                } else if (it.data?.getStringExtra("comeFrom") == "recommanded") {
                    subCategoryProductAndSearch(
                        seeMoreProduct = it.data?.getStringExtra("comeFrom") ?: "",
                        category_id = it.data?.getIntExtra("categoryId", 0) ?: 0,
                        min_price = it.data?.getDoubleExtra("minPrice", 0.01),
                        max_price = it.data?.getDoubleExtra("maxPrice", 1000.0),
                        brand_id = it.data?.getIntegerArrayListExtra("brandList") ?: emptyList(),
                        discount = it.data?.getStringExtra("discountRange")
                    )
                } else {
                    subCategoryProductAndSearch(
                        category_id = it.data?.getIntExtra("categoryId", 0) ?: 0,
                        min_price = it.data?.getDoubleExtra("minPrice", 0.01),
                        max_price = it.data?.getDoubleExtra("maxPrice", 1000.0),
                        brand_id = it.data?.getIntegerArrayListExtra("brandList") ?: emptyList(),
                        discount = it.data?.getStringExtra("discountRange")
                    )

                }
            }
        }

    private lateinit var binding: ActivityProductBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()



        initView()
        initControl()
        observer()

    }

    private fun initView() {

        comeFrom = intent.getStringExtra("comeFrom") ?: ""
        categoryId = intent.getIntExtra("categoryId", 0) ?: 0
        minPrice = intent.getDoubleExtra("minPrice", 0.01)
        maxPrice = intent.getDoubleExtra("maxPrice", 1000.0)
        brandIds = intent.getIntegerArrayListExtra("brandList") ?: emptyList()
        discount = intent.getStringExtra("discountRange") ?: ""


//        // Retrieve data from Intent
//        log(intent.getStringExtra("categoryId").toString())
//        log(intent.getIntegerArrayListExtra("brandList")?.toList().toString())
//        discountRangeList = intent.getStringArrayListExtra("discountRangeList")?.toList()
//        brand_id = brandList.orEmpty().map { it.toString() }
//        min_price = minPrice!!,
//        max_price = maxPrice!!,

        // hit api

//        log((intent.getStringExtra("comeFrom").toString()))
        if (intent.getStringExtra("comeFrom") == "from_search") {
            binding.etSearchBar.setText(intent.getStringExtra("search_query"))
            searchProductApi(intent.getStringExtra("search_query") ?: "")

        } else if (intent.getStringExtra("comeFrom") == "allproduct") {
            subCategoryProductAndSearch(
                seeMoreProduct = comeFrom,
                category_id = categoryId,
                min_price = minPrice,
                max_price = maxPrice,
                brand_id = brandIds,
                discount = discount
            )

        } else if (intent.getStringExtra("comeFrom") == "recommanded") {
            subCategoryProductAndSearch(
                seeMoreProduct = comeFrom,
                category_id = categoryId,
                min_price = minPrice,
                max_price = maxPrice,
                brand_id = brandIds,
                discount = discount
            )
        } else {
            subCategoryProductAndSearch(
                category_id = categoryId,
                min_price = minPrice,
                max_price = maxPrice,
                brand_id = brandIds,
                discount = discount
            )

        }
    }


    private fun initControl() {


        binding.tvFilter.setOnClickListener {
            val intent = Intent(this, FilterActivity::class.java).apply {
                putExtra("minPrice", minPrice)
                putExtra("maxPrice", maxPrice)
                putExtra("categoryId", categoryId)
                putExtra("discountRange", discount)
                putIntegerArrayListExtra(
                    "brandList", ArrayList(brandIds)
                )
                putExtra("comeFrom", comeFrom)
            }
            filterResultLauncher.launch(intent)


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
                        SearchProductAdapter(
                            it.data.data,
                            onAddFavoriteCLick = { productId, notifyAdapter ->
                                notifyDataAdapter = notifyAdapter

                                viewModel.addRemoveWishList(
                                    "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                    request = AddOrRemoveWishlistRequest(product_id = productId),
                                )
                            },
                            onClickItem = { productId ->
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
                    /*  subCategoryProductAndSearch(
                          category_id = intent.getIntExtra("categoryId", 0) ?: 0,
                          min_price = intent.getDoubleExtra("minPrice", 0.01),
                          max_price = intent.getDoubleExtra("maxPrice", 1000.0),
                          brand_id = intent.getIntegerArrayListExtra("brandList") ?: emptyList(),
                          discount = intent.getStringExtra("discountRange")
                      )*/
                    notifyDataAdapter()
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
        category_id: Int = categoryId,
        min_price: Double? = 0.01,
        max_price: Double? = 1000.0,
        brand_id: List<Int> = brandIds,
        sort_by: String? = null,
        query: String? = null,
        discount: String? = this.discount,
        seeMoreProduct: String = comeFrom
    ) {
        viewModel.subCategoryProductAndSearch(
            accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
            request = ProductBySubCategoryRequest(
                brand_id = brand_id.map { it.toString() },
                category_id = category_id, //?: SharedPreference.get(this).categoryId.toString(),
                max_price = max_price,
                min_price = min_price,
                sort_by = sort_by ?: getSortingKey(selectedSortPosition),
                subcategory_id = SharedPreference.get(this).subCategoryId.toString(),
                search = query ?: binding.etSearchBar.text.toString(),
                discount = discount,
                see_more_button = seeMoreProduct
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

        dialogBinding.rvSortProduct.adapter = SortByProductBottomSheetAdapter(
            sortingList,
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