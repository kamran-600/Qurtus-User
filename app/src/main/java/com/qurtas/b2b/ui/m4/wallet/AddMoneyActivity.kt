package com.qurtas.b2b.ui.m4.wallet

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.ViewGroup.MarginLayoutParams
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.postDelayed
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.marginBottom
import androidx.core.view.updateLayoutParams
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityAddMoneyBinding
import com.qurtas.b2b.databinding.DialogLayoutBinding
import com.qurtas.b2b.dataclass.AddMoneyCompletePaymentRequest
import com.qurtas.b2b.dataclass.AddMoneyWalletRequest
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddMoneyActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddMoneyBinding
    private val viewModel: WalletViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMoneyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        initView()
        initControll()
        observe()

    }

    private fun initView() {

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            // Get the height of the IME (keyboard)
            val imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            if (imeHeight > 0) {
                // Keyboard is visible, adjust padding or layout

                binding.proceedBtn.updateLayoutParams<MarginLayoutParams> {
                    bottomMargin = binding.proceedBtn.marginBottom + imeHeight
                }
            } else {
                // Keyboard is hidden, reset padding
                binding.proceedBtn.updateLayoutParams<MarginLayoutParams> {
                    bottomMargin = 70
                }
            }
            WindowInsetsCompat.CONSUMED // To make sure the system gestures aren't blocked
        }



        binding.tvWalletBalance.text = SharedPreference.get(this).amount + " د.ع"
    }

    private fun initControll() {

        binding.apply {

            backBtn.setOnClickListener {
                finish()
            }
            addAmount500.setOnClickListener {
                etAddMoney.setText("500")
            }
            addAmount1000.setOnClickListener {
                etAddMoney.setText("1000")
            }
            addAmount1500.setOnClickListener {
                etAddMoney.setText("1500")
            }
        }

        binding.proceedBtn.setOnClickListener {
            if (binding.etAddMoney.text.toString() == "0") {
                showToast("Please enter amount")
                return@setOnClickListener
            }
            if (binding.etAddMoney.text.toString().isNotEmpty()) {
                viewModel.addMoneyWallet(
                    "Bearer " + SharedPreference.get(this).accessToken.toString(),
                    request = AddMoneyWalletRequest(amount = binding.etAddMoney.text.toString())
                )
            } else {
                showToast(getString(R.string.please_enter_amount))
            }
        }

    }

    private fun observe() {

        viewModel.addMoneyWalletResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    viewModel.addMoneyCompletePayment(
                        "Bearer " + SharedPreference.get(this).accessToken,
                        request = AddMoneyCompletePaymentRequest(
                            online_transactionid = "3456788765345xfgcfc",
                            payment_method = "card",
                            status = "1",
                            transactionid = it.data.data.transactionid
                        ),
                    )
                    binding.etAddMoney.text!!.clear()
                    binding.tvWalletBalance.text =
                        (SharedPreference.get(this).amount!!.toInt() + (it.data.data.credit).toInt()).toString() + " د.ع "

//                    showToast(it.data.message)
//                    finish()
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

        viewModel.addMoneyCompletePaymentResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    openDialog()/*   showToast(it.data.message)*/
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                    Log.d("TAG", "addMoneyCompletePaymentResponse1: ${it.string}")
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                    Log.d(
                        "TAG",
                        "addMoneyCompletePaymentResponse2: ${it.exception.message.toString()}"
                    )
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this, false)
                }
            }
        }

    }

    private fun openDialog() {
        val dialogBinding = DialogLayoutBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.show()
        dialog.setOnDismissListener {
            finish()
        }
        Handler(mainLooper).postDelayed({
            dialog.dismiss()
        }, 1500)
    }

}