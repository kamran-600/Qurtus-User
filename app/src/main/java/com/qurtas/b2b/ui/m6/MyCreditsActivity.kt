package com.qurtas.b2b.ui.m6

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.MyCreditHistoryAdapter
import com.qurtas.b2b.databinding.ActivityMyCreditsBinding
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyCreditsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyCreditsBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy { SharedPreference.get(this) }
    private lateinit var outstandingDue: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyCreditsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()

    }

    private fun initView() {
        categoryViewModel.creditPointHitApi(accessToken = "Bearer " + sharedPreference.accessToken)
    }

    private fun initControl() {
        binding.backBtn.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.tvPay.setOnClickListener { moveActivity(OutstandingPaymentActivity()) }

        binding.tvPay.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    OutstandingPaymentActivity::class.java
                ).putExtra("outstandingDue", outstandingDue)
            )
        }

    }

    private fun observer() {

        categoryViewModel.creditPointResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    outstandingDue = it.data.data.used_amount.toString()
                    binding.tvCreditLimit.text = "Credit Limit \n${it.data.data.credit_limit}  د.ع "
                    binding.tvUsedAmount.text = "Used Amount \n${it.data.data.used_amount}  د.ع "
                    binding.tvOutstandingAmount.text =
                        it.data.data.used_amount.toString() + " د.ع "

                    binding.rvMyCreditHistory.adapter =
                        MyCreditHistoryAdapter(it.data.data.all_transaction)

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@MyCreditsActivity, false)
                }
            }
        }

    }


}