package com.qurtas.b2b.ui.product_details

import android.content.Intent
import android.os.Bundle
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
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.m4.FilterActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.onSearch
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class ProductActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()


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
        // hit api

        if (intent.getStringExtra("from_search") == "from_search") {
            binding.etSearchBar.setText(intent.getStringExtra("search_query"))
            searchProductApi(intent.getStringExtra("search_query") ?: "")
        } else {
            subCategoryProductAndSearch()
        }


    }


    private fun initControl() {

        binding.tvFilter.setOnClickListener { moveActivity(FilterActivity()) }
        binding.tvSortBy.setOnClickListener { bottomSheetDialog() }

        binding.ivBack.setOnClickListener { finish() }
        binding.etSearchBar.onSearch {
            if (intent.getStringExtra("from_search") == "from_search") {
                searchProductApi(it)
            } else {
                subCategoryProductAndSearch(it)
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
                    subCategoryProductAndSearch()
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

    private fun subCategoryProductAndSearch(query: String = "") {
        viewModel.subCategoryProductAndSearch(
            accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
            request = ProductBySubCategoryRequest(
                category_id = intent.getStringExtra("categoryId").toString(),
                search = query,
                subcategory_id = intent.getStringExtra("subCategoryId").toString()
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
        val dialogBinding = SortByProductBottomsheetBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(dialogBinding.root)
        dialog.show()

        dialogBinding.rvSortProduct.adapter = SortByProductBottomSheetAdapter()

        dialogBinding.tvClearAll.setOnClickListener {
            dialog.dismiss()
        }

    }


}