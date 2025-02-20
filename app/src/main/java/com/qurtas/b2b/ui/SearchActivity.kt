package com.qurtas.b2b.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.qurtas.b2b.adapter.RecentSearchAdapter
import com.qurtas.b2b.adapter.SearchProductAdapter
import com.qurtas.b2b.databinding.ActivitySearchBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductHistorySingleClearRequest
import com.qurtas.b2b.dataclass.ProductSearchRequest
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.product_details.ProductActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.onSearch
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

        binding.tvLatestSearchResult.isVisible = false
        binding.tvAllClear.isVisible = false


        //hit api

        searchProductApi()
        viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        binding.root.setOnClickListener {
            binding.etSearchBar.clearFocus()
        }

        binding.etSearchBar.onSearch { it ->
            searchProductApi(it)
        }

        binding.tvAllClear.setOnClickListener {
            viewModel.productHistoryClearAll("Bearer " + SharedPreference.get(this).accessToken.toString())
        }


    }

    private fun observer() {


        viewModel.productHistoryDisplayResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {

                    binding.tvLatestSearchResult.isVisible = it.data.data.isNotEmpty()
                    binding.tvAllClear.isVisible = it.data.data.isNotEmpty()

                    val layoutManager = FlexboxLayoutManager(this)
                    layoutManager.justifyContent = JustifyContent.FLEX_START
                    binding.rvRecentSearch.layoutManager = layoutManager

                    //single item clear
                    binding.rvRecentSearch.adapter =
                        RecentSearchAdapter(it.data.data.distinctBy { it.name }.reversed(),
                            onClearItem = { id ->
                                viewModel.productHistorySingleClear(
                                    accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                    request = ProductHistorySingleClearRequest(
                                        id = id
                                    )
                                )
                            },
                            onItemCLick = { name ->
                                startActivity(
                                    Intent(this@SearchActivity, ProductActivity::class.java)
                                        .putExtra("from_search", "from_search")
                                        .putExtra("search_query", name)
                                )
//                                binding.etSearchBar.setText(name)
//                                binding.etSearchBar.setSelection(name.length)
//                                searchProductApi(name)
                            })

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    if (binding.etSearchBar.text.isNullOrEmpty()) ProgressDialogUtils.getInstance()
                        .showProgress(this@SearchActivity, false)
                }
            }
        }

        //single search clear response
        viewModel.productHistorySingleClearResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())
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

        //all clear search  response
        viewModel.productHistoryClearAllResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())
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

        viewModel.searchProductResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()
                    viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())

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
                    if (binding.etSearchBar.text.isNullOrEmpty()) ProgressDialogUtils.getInstance()
                        .showProgress(this@SearchActivity, false)
                }
            }
        }

        viewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()

            when (it) {
                is ApiResult.Success -> {
                    searchProductApi()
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


    private fun searchProductApi(query: String = "") {
        viewModel.searchProduct(
            "Bearer " + SharedPreference.get(this).accessToken.toString(),
            ProductSearchRequest(search = query)
        )
    }





}