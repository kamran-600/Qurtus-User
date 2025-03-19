package com.qurtas.b2b.ui.m6

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.qurtas.b2b.databinding.ActivityOrderDetailBinding
import com.qurtas.b2b.databinding.CancelOrderBottomSheetBinding
import com.qurtas.b2b.utils.statusBarTransparent

class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding

    private var deleteAccoutReasion: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()
    }

    private fun initView() {

        val text = "Your Reward on this order is 200 Loyalty Points"
        val spannable = SpannableString(text)
        val number = "200"
        val endIndex = text.indexOf(number) + number.length
        spannable.setSpan(StyleSpan(Typeface.BOLD), text.indexOf(number), endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.setSpan(ForegroundColorSpan(Color.BLACK), text.indexOf(number), endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding.tvRewardOnThisOrder.text = spannable



    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.btnCancelOrder.setOnClickListener { cancelOrderBottomSheet() }
    }

    private fun observer() {}


    private fun cancelOrderBottomSheet() {
        val bottomSheet = CancelOrderBottomSheetBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(bottomSheet.root)
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
        bottomSheet.backButton.setOnClickListener {
            dialog.dismiss()
        }


        bottomSheet.reason1.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = false
            deleteAccoutReasion = bottomSheet.reason1.text.toString()
        }
        bottomSheet.reason2.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = false
            deleteAccoutReasion = bottomSheet.reason2.text.toString()
        }
        bottomSheet.reason3.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = false
            deleteAccoutReasion = bottomSheet.reason3.text.toString()
        }
        bottomSheet.reason5.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = false
            deleteAccoutReasion = bottomSheet.reason5.text.toString()
        }
        bottomSheet.reason6.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = false
            deleteAccoutReasion = bottomSheet.reason6.text.toString()
        }
        bottomSheet.reason7.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = false
            deleteAccoutReasion = bottomSheet.reason7.text.toString()
        }

        bottomSheet.reason12.setOnClickListener {
            bottomSheet.etOtherReason.isVisible = true
        }
        bottomSheet.etOtherReason.addTextChangedListener {
            deleteAccoutReasion = it.toString()
        }
    }
}