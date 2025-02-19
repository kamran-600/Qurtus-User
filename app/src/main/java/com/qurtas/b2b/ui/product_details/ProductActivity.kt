package com.qurtas.b2b.ui.product_details

import android.content.pm.LauncherApps.ShortcutQuery
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.qurtas.b2b.adapter.ProductAdapter
import com.qurtas.b2b.databinding.ActivityProductBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductBySubCategoryRequest
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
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
        subCategoryProductAndSearch()

    }


    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }

        binding.etSearchBar.addTextChangedListener {
            subCategoryProductAndSearch(it.toString())
        }

    }

    private fun observer() {

        viewModel.subCategoryProductAndSearchResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()

                    val adapter = ProductAdapter(it.data.data) { productId ->
                        viewModel.addRemoveWishList(
                            "Bearer " + SharedPreference.get(this).accessToken.toString(),
                            request = AddOrRemoveWishlistRequest(product_id = productId),
                        )
                    }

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

        viewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    subCategoryProductAndSearch()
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
}