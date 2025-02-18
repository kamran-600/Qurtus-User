package com.qurtas.b2b.ui.product_details

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.ProductAdapter
import com.qurtas.b2b.databinding.ActivityProductBinding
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


        viewModel.subCategoryProductAndSearch(
            accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
            request = ProductBySubCategoryRequest(
                category_id = intent.getStringExtra("categoryId").toString(),
                search = binding.etSearchBar.text.toString(),
                subcategory_id = intent.getStringExtra("subCategoryId").toString()
            )
        )


    }


    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {
        viewModel.subCategoryProductAndSearchResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.rvProduct.adapter = ProductAdapter(it.data.data)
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
}