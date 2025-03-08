package com.qurtas.b2b.ui.m5

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.AddToCardItemAdapter
import com.qurtas.b2b.adapter.SimilarProductItemsYouMissedAdapter
import com.qurtas.b2b.databinding.ActivityAddToCartBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddToCartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddToCartBinding
    private val homeViewModel by viewModels<HomeViewModel>()


    private lateinit var notifyDataAdapter: () -> Unit


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddToCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()


    }

    private fun initView() {

        val similarProductList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(
                "similarProductList",
                ProductDetailsResponse.Data.Similarproduct::class.java
            )
        } else {
            intent.getParcelableArrayListExtra("similarProductList")
        }
        binding.tvItemsYouMissed.isVisible = similarProductList!!.isNotEmpty()
        binding.rvItemsYouMissed.adapter = SimilarProductItemsYouMissedAdapter(similarProductList,
            onAddFavoriteClick = { productId, notifyAdapter ->
                notifyDataAdapter = notifyAdapter
                homeViewModel.addRemoveWishList(
                    "Bearer " + SharedPreference.get(this).accessToken.toString(),
                    request = AddOrRemoveWishlistRequest(product_id = productId.toString()),
                )
            },
            onClickItem = {}
        )



        binding.rvAddToCardItem.adapter = AddToCardItemAdapter()

        binding.btnContinue.setOnClickListener { moveActivity(SaveAddressActivity()) }
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.tvApplyCoupons.setOnClickListener { moveActivity(PromoCodeActivity()) }
    }

    private fun observer() {
        homeViewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    notifyDataAdapter()
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@AddToCartActivity, false)
                }
            }

        }


    }

}