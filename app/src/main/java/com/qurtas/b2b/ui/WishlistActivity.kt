package com.qurtas.b2b.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.WishListAdapter
import com.qurtas.b2b.databinding.ActivityWishlistBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.product_details.ProductDetailsActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class WishlistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWishlistBinding
    private val viewModel: HomeViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()


    }

    private fun initView() {

        viewModel.showWishList("Bearer " + SharedPreference.get(this).accessToken.toString())


    }


    private fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }


    }

    private fun observer() {

        viewModel.showWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {

                    binding.tvWishItemCount.text = "${it.data.data.size} Items in Wishlist"
                    binding.tvNoDataFound.isVisible = it.data.data.isEmpty()
                    binding.tvWishItemCount.isVisible = it.data.data.isNotEmpty()


                    binding.rvWishlist.adapter =
                        WishListAdapter(it.data.data,
                            onAddFavoriteClick = { productId ->
                                viewModel.addRemoveWishList(
                                    "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                    request = AddOrRemoveWishlistRequest(product_id = productId),
                                )
                            }, onClickItem = { productId ->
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
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@WishlistActivity, false)
                }

            }


        }

        viewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    viewModel.showWishList("Bearer " + SharedPreference.get(this).accessToken.toString())
                    showToast(it.data.message)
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
                    ProgressDialogUtils.getInstance().showProgress(this@WishlistActivity, false)
                }
            }
        }

    }
}