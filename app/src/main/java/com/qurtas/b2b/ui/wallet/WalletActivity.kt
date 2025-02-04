package com.qurtas.b2b.ui.wallet

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.WalletHistoryAdapter
import com.qurtas.b2b.databinding.ActivityWalletBinding
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.statusBarTransparent

class WalletActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWalletBinding
    private lateinit var sharedPreference: SharedPreference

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
        binding.rvWalletHistory.adapter = WalletHistoryAdapter()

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


    private fun observe() {}

}