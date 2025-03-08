package com.qurtas.b2b.ui.m5

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityPaymentMethodBinding
import com.qurtas.b2b.databinding.BankDetailDialogBinding
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PaymentMethodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentMethodBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()

    }

    private fun initView() {

    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        handlePaymentMethodClick()
        binding.btnProceed.setOnClickListener {
            if (isAnyPaymentMethodSelected()) {
                moveActivity(OrderPlacedSuccessfulActivity())
            } else {
                showToast("Please select payment method")
            }
        }
    }

    private fun observer() {}

    private fun handlePaymentMethodClick() {
        binding.apply {
            clTransferToBank.setOnClickListener {
                paymentInstructionDialog()
                it.isSelected = true
                clCreditDebitCard.isSelected = false
                clWallet.isSelected = false
                clMyCredits.isSelected = false
            }
            clCreditDebitCard.setOnClickListener {
                it.isSelected = true
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE

                clTransferToBank.isSelected = false
                clWallet.isSelected = false
                clMyCredits.isSelected = false
            }
            clWallet.setOnClickListener {
                it.isSelected = true
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE

                clCreditDebitCard.isSelected = false
                clTransferToBank.isSelected = false
                clMyCredits.isSelected = false
            }
            clMyCredits.setOnClickListener {
                it.isSelected = true
                tvUploadPaymentReceipt.visibility = View.INVISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.INVISIBLE

                clCreditDebitCard.isSelected = false
                clWallet.isSelected = false
                clTransferToBank.isSelected = false
            }
        }


    }

    private fun paymentInstructionDialog() {
        val dialogBinding = BankDetailDialogBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.getWindow()!!.getAttributes().windowAnimations = R.style.DialogAnimation
        dialog.show()

        dialogBinding.ivClose.setOnClickListener {
            dialog.dismiss()
        }
        dialog.setOnDismissListener {
            lifecycleScope.launch {
                delay(200)
                binding.tvUploadPaymentReceipt.visibility = View.VISIBLE
                binding.tvUploadPaymentReceiptsTxt.visibility = View.VISIBLE
            }
        }
    }

    private fun isAnyPaymentMethodSelected(): Boolean {
        return binding.clTransferToBank.isSelected || binding.clCreditDebitCard.isSelected || binding.clWallet.isSelected || binding.clMyCredits.isSelected
    }

}