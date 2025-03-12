package com.qurtas.b2b.ui.m5

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.PromoCodeAdapter
import com.qurtas.b2b.databinding.ActivityPromoCodeBinding
import com.qurtas.b2b.dataclass.ApplyPromoCodeRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PromoCodeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPromoCodeBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    var promocodeName: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPromoCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()

        initView()
        initControl()
        observer()

    }


    private fun initView() {

        categoryViewModel.allPromoCodeShowHitApi(accessToken = "Bearer " + sharedPreference.accessToken)

    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.btnApply.setOnClickListener {
            if (binding.etPromoCode.text.isNullOrEmpty()) {
                showToast("Please enter coupon code")
            } else {
                promocodeName = binding.etPromoCode.text.toString()
                categoryViewModel.applyPromoCodeHitApi(
                    accessToken = "Bearer " + sharedPreference.accessToken,
                    request = ApplyPromoCodeRequest(
                        Amount = intent.getIntExtra("totalAmount", 0),
                        coupon_code = binding.etPromoCode.text.toString()
                    )
                )
            }
        }
    }

    private fun observer() {


        categoryViewModel.allPromoCodeShowResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.rvPromocode.adapter = PromoCodeAdapter(it.data.data) { couponCode ->
                        promocodeName = couponCode
                        categoryViewModel.applyPromoCodeHitApi(
                            accessToken = "Bearer " + sharedPreference.accessToken,
                            request = ApplyPromoCodeRequest(
                                Amount = intent.getIntExtra("totalAmount", 0),
                                coupon_code = couponCode.toString()
                            )
                        )
                    }
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@PromoCodeActivity, false)
                }
            }

        }



        categoryViewModel.applyPromoCodeResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    startActivity(
                        Intent(this, AddToCartActivity::class.java).apply {
                            putExtra("DisCountValue", it.data.data.Coupon_Discount_Amount)
                            putExtra("couponName", promocodeName)
                            putExtra("fromPromoCode", "fromPromoCode")

                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                    )
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@PromoCodeActivity, false)
                }
            }

        }
    }


}