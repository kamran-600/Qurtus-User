package com.qurtas.b2b.ui.m5

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.faltenreich.skeletonlayout.Skeleton
import com.faltenreich.skeletonlayout.createSkeleton
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.databinding.ActivityOrderPlacedSuccessfulBinding
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class OrderPlacedSuccessfulActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderPlacedSuccessfulBinding
    private lateinit var skeleton: Skeleton

    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderPlacedSuccessfulBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()
        enableTranslateActivityAnimation()



        initView()
        initControl()
        observer()

    }

    private fun initView() {
        skeleton = binding.main.createSkeleton()
        val unique_transactionId = intent.getStringExtra("unique_transactionId")

        categoryViewModel.orderCompleteStatusHitApi(
            accessToken = "Bearer " + sharedPreference.accessToken,
            orderId = unique_transactionId!!
        )
    }


    private fun initControl() {
        binding.trackOrderBtn.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("selectItemId", R.id.myOrder)
            })
        }

        binding.continueShoppingBtn.setOnClickListener {
            moveActivity(MainActivity())
            finishAffinity()
        }
    }

    private fun observer() {


        categoryViewModel.orderCompleteStatusResponse.observe(this) {
//            ProgressDialogUtils.getInstance().hideProgress()
            skeleton.showOriginal()
            when (it) {
                is ApiResult.Success -> {
                    binding.itemCountAndTotalAmount.text =
                        it.data.data.products_count.toString() + " Items\n" + "\"Total Amount : " + it.data.data.grand_total + " د.ع "
                    binding.tvAddress.text = it.data.data.address.address
                    binding.tvApartment.text = it.data.data.address.save_as_address
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    skeleton.showSkeleton()
//                    ProgressDialogUtils.getInstance().showProgress(this@OrderPlacedSuccessfulActivity, false)
                }
            }

        }


    }


}