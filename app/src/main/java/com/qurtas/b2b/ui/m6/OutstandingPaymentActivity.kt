package com.qurtas.b2b.ui.m6

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.ViewGroup.MarginLayoutParams
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.marginBottom
import androidx.core.view.updateLayoutParams
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.databinding.ActivityOutstandingPaymentBinding
import com.qurtas.b2b.databinding.DialogLayoutBinding
import com.qurtas.b2b.dataclass.PayCreditAmountRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OutstandingPaymentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOutstandingPaymentBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy { SharedPreference.get(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOutstandingPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            // Get the height of the IME (keyboard)
            val imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            if (imeHeight > 0) {
                // Keyboard is visible, adjust padding or layout

                binding.btnCProceedToAddMoney.updateLayoutParams<MarginLayoutParams> {
                    bottomMargin = binding.btnCProceedToAddMoney.marginBottom + imeHeight
                }
            } else {
                // Keyboard is hidden, reset padding
                binding.btnCProceedToAddMoney.updateLayoutParams<MarginLayoutParams> {
                    bottomMargin = 50
                }
            }
            WindowInsetsCompat.CONSUMED // To make sure the system gestures aren't blocked
        }



        initView()
        initControl()
        observer()
    }


    private fun initView() {
        binding.tvOutstandingAmount.text = intent.getStringExtra("outstandingDue") + " د.ع"


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }


        binding.tvOutstanding.setOnClickListener {
            categoryViewModel.PayCreditAmountHitApi(
                accessToken = "Bearer " + sharedPreference.accessToken,
                request = PayCreditAmountRequest(
                    amount = binding.tvOutstandingAmount.text.split(" ")[0].toInt()
                )
            )
        }


        binding.btnCProceedToAddMoney.setOnClickListener {
            if (binding.etPayCustomAmount.text.isNullOrEmpty().not()) {
                categoryViewModel.PayCreditAmountHitApi(
                    accessToken = "Bearer " + sharedPreference.accessToken,
                    request = PayCreditAmountRequest(
                        amount = binding.etPayCustomAmount.text.toString().toInt()
                    )
                )
            } else showToast("Please enter amount")
        }


    }


    private fun observer() {

        categoryViewModel.PayCreditAmountResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    openDialog(it.data.data.credit)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@OutstandingPaymentActivity, false)
                }
            }
        }

    }


    private fun openDialog(amount: Int) {
        val dialogBinding = DialogLayoutBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.show()

        dialogBinding.tvMsgName.text = "$amount outstanding amount has been \ncleared sucessfully"

        Handler(mainLooper).postDelayed({
            dialog.dismiss()
        }, 2000)

        dialog.setOnDismissListener {
            startActivity(Intent(this, MyCreditsActivity::class.java).apply {
                flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
        }
    }


}