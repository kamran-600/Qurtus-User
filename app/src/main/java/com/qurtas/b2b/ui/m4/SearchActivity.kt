package com.qurtas.b2b.ui.m4

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.qurtas.b2b.adapter.RecentSearchAdapter
import com.qurtas.b2b.adapter.SearchProductAdapter
import com.qurtas.b2b.databinding.ActivitySearchBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductHistorySingleClearRequest
import com.qurtas.b2b.dataclass.ProductSearchRequest
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.m4.product_details.ProductActivity
import com.qurtas.b2b.ui.m4.product_details.ProductDetailsActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding
    private var searchJob: Job? = null

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var notifyDataAdapter: () -> Unit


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
        binding.tvSearchProduct.isVisible = false
        binding.tvAllClear.isVisible = false


        //hit api
        viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())
        viewModel.hitRecentSearch("Bearer " + SharedPreference.get(this).accessToken.toString())


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        binding.root.setOnClickListener {
            binding.etSearchBar.clearFocus()
        }




        binding.etSearchBar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()

                // Cancel any previous job before starting a new one
                searchJob?.cancel()

                if (query.isNotEmpty()) {
                    searchJob = CoroutineScope(Dispatchers.IO).launch {
                        delay(2000)
                        searchProductApi(query)
                    }
                } else {
                    viewModel.hitRecentSearch("Bearer " + SharedPreference.get(this@SearchActivity).accessToken.toString())
                }
            }
        })

//        binding.etSearchBar.onSearch {
//            searchProductApi(it)
//        }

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
                        RecentSearchAdapter(it.data.data, onClearItem = { id ->
                            viewModel.productHistorySingleClear(
                                accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                request = ProductHistorySingleClearRequest(
                                    id = id
                                )
                            )
                        }, onItemCLick = { name ->
                            startActivity(
                                Intent(
                                    this@SearchActivity,
                                    ProductActivity::class.java
                                ).putExtra("comeFrom", "from_search")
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
                        RecentSearchAdapter(it.data.data, onClearItem = { id ->
                            viewModel.productHistorySingleClear(
                                accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                request = ProductHistorySingleClearRequest(
                                    id = id
                                )
                            )
                        }, onItemCLick = { name ->
                            log("name: "+name)
                            startActivity(
                                Intent(
                                    this@SearchActivity,
                                    ProductActivity::class.java
                                ).putExtra("comeFrom", "from_search")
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
//                    showToast(it.data.message)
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
                    viewModel.hitRecentSearch("Bearer " + SharedPreference.get(this).accessToken.toString())
                    viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())
//                    showToast(it.data.message)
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

        viewModel.recentSearchData.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvSearchProduct.isVisible = it.data.data.isNotEmpty()
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()

                    viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())

                    binding.rvSearchProduct.adapter =
                        SearchProductAdapter(searchList = it.data.data,
                            onAddFavoriteCLick = { productId, notifyAdapter ->
                                notifyDataAdapter = notifyAdapter
                                viewModel.addRemoveWishList(
                                    "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                    request = AddOrRemoveWishlistRequest(product_id = productId),
                                )
                            },
                            onClickItem = { productId ->
                                startActivity(
                                    Intent(
                                        this,
                                        ProductDetailsActivity::class.java
                                    ).putExtra("productId", productId)
                                )
                            })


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


        viewModel.searchProductResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()
                    binding.tvSearchProduct.isVisible = it.data.data.isNotEmpty()
                    viewModel.productHistoryDisplay("Bearer " + SharedPreference.get(this).accessToken.toString())
                    binding.rvSearchProduct.adapter =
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
                                        "productId",
                                        productId
                                    )
                                )
                            })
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
                    /* searchProductApi()*/
                    notifyDataAdapter()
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