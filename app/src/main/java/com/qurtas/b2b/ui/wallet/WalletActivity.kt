package com.qurtas.b2b.ui.wallet

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.WalletHistoryAdapter
import com.qurtas.b2b.databinding.ActivityWalletBinding
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWalletBinding
    private lateinit var sharedPreference: SharedPreference
    private val viewModel by viewModels<WalletViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        sharedPreference = SharedPreference.get(this)

        initView()
        initControll()
        observe()
    }

    private fun initView() {

        if (sharedPreference.profileStatus == 1) {
            binding.tvWalletBalance.isVisible = true
        }

        //API Hit
        viewModel.walletTransaction("Bearer " + sharedPreference.accessToken.toString())
        binding.tvWalletBalance.text = SharedPreference.get(this).amount + " د.ع"


    }

    private fun initControll() {

        binding.apply {
            backBtn.setOnClickListener {
                finish()
            }
            btnAddMoney.setOnClickListener {
                startActivity(Intent(this@WalletActivity, AddMoneyActivity::class.java))
            }
            icDownload.setOnClickListener {

            }
        }


    }


    private fun observe() {
        viewModel.walletTransactionResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
//                    showToast(it.data.message)
                    binding.tvWalletBalance.text = it.data.data.WalletAmount.toString() + " د.ع"
                    sharedPreference.amount = it.data.data.WalletAmount.toString()
                    binding.rvWalletHistory.adapter =
                        WalletHistoryAdapter(it.data.data.all_transaction)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())

                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this, false)
                }
            }
        }

    }

    override fun onResume() {
        viewModel.walletTransaction("Bearer " + sharedPreference.accessToken.toString())
        super.onResume()
    }

}