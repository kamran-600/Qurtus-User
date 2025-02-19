package com.qurtas.b2b.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableStateListOf
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.qurtas.b2b.adapter.RecentSearchAdapter
import com.qurtas.b2b.adapter.SearchProductAdapter
import com.qurtas.b2b.databinding.ActivitySearchBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductSearchRequest
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()

    }

    private fun initView() {

        searchProduct()


        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.justifyContent = JustifyContent.FLEX_START
        binding.rvRecentSearch.layoutManager = layoutManager
        binding.rvRecentSearch.adapter = RecentSearchAdapter()


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }


        binding.etSearchBar.addTextChangedListener {
            searchProduct(it.toString())
        }


    }

    private fun observer() {

        viewModel.searchProductResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()


                    binding.rvSearchProduct.adapter =
                        SearchProductAdapter(it.data.data) { productId ->
                            viewModel.addRemoveWishList(
                                "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                request = AddOrRemoveWishlistRequest(product_id = productId),
                            )
                        }
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                    log(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                    log(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
//                    ProgressDialogUtils.getInstance().showProgress(this@SearchActivity, false)
                }
            }
        }



        viewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()

            when (it) {
                is ApiResult.Success -> {
                    searchProduct()
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                    log(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                    log(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@SearchActivity, false)
                }
            }

        }

    }


    private fun searchProduct(query: String = "") {
        viewModel.searchProduct(
            "Bearer " + SharedPreference.get(this).accessToken.toString(),
            ProductSearchRequest(search = query)
        )
    }
}