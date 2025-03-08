package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.SaveAddressAdapter
import com.qurtas.b2b.databinding.ActivitySaveAddressBinding
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.statusBarTransparent

class SaveAddressActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySaveAddressBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySaveAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()


    }

    private fun initView() {

        binding.rvSavedAddress.adapter = SaveAddressAdapter()

    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.BtnAddNewAddress.setOnClickListener { moveActivity(NewAddressActivity()) }
        binding.btnProceed.setOnClickListener { moveActivity(PaymentMethodActivity()) }

    }

    private fun observer() {}

}
