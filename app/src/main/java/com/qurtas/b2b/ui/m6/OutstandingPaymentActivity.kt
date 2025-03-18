package com.qurtas.b2b.ui.m6

import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.databinding.ActivityOutstandingPaymentBinding
import com.qurtas.b2b.databinding.DialogLayoutBinding
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent

class OutstandingPaymentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOutstandingPaymentBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOutstandingPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }


    private fun initView() {}

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.btnCProceedToAddMoney.setOnClickListener {
            if (binding.etPayCustomAmount.text.isNullOrEmpty().not()) {
                openDialog()
            } else showToast("Please enter amount")
        }

    }


    private fun observer() {}


    private fun openDialog() {
        val dialogBinding = DialogLayoutBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.show()

        dialogBinding.tvMsgName.text = "1000 outstanding amount has been \ncleared sucessfully"

        Handler(mainLooper).postDelayed({
            dialog.dismiss()
        }, 2000)

        dialog.setOnDismissListener {
            finish()
        }
    }


}