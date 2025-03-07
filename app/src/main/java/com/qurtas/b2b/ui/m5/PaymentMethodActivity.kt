package com.qurtas.b2b.ui.m5

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.AddToCardItemAdapter
import com.qurtas.b2b.adapter.ProductItemsYouMissedAdapter
import com.qurtas.b2b.databinding.ActivityPaymentMethodBinding
import com.qurtas.b2b.databinding.AddToCardDialogBinding
import com.qurtas.b2b.databinding.BankDetailDialogBinding
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent

class PaymentMethodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentMethodBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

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
                showToast("Order Placed Successfully")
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
                tvUploadPaymentReceipt.visibility = View.VISIBLE
                tvUploadPaymentReceiptsTxt.visibility = View.VISIBLE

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
        dialog.show()
        dialogBinding.ivClose.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun isAnyPaymentMethodSelected(): Boolean {
        return binding.clTransferToBank.isSelected || binding.clCreditDebitCard.isSelected || binding.clWallet.isSelected || binding.clMyCredits.isSelected
    }

}