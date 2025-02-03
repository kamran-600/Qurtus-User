package com.qurtas.b2b.ui.wallet

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityAddMoneyBinding
import com.qurtas.b2b.utils.statusBarTransparent

class AddMoneyActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddMoneyBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMoneyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        initView()
        initControll()
        observe()

    }

    private fun initView() {}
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

    }

    private fun observe() {}


}