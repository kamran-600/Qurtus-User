package com.qurtas.b2b.ui.m5

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.databinding.ActivityOrderPlacedSuccessfulBinding
import com.qurtas.b2b.dataclass.CompletePaymentRequest
import com.qurtas.b2b.dataclass.CompletePaymentResponse
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.getParcelableExtra
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparentBlack
import dagger.hilt.android.AndroidEntryPoint
import kotlin.random.Random


@AndroidEntryPoint
class OrderPlacedSuccessfulActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderPlacedSuccessfulBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderPlacedSuccessfulBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()
        enableTranslateActivityAnimation()


        initView()
        initControl()
        observer()

    }

    private fun initView() {
        val orderSuccessData = getParcelableExtra<CompletePaymentResponse.Data>("orderSuccessData")

        log(orderSuccessData.toString())
        binding.itemCountAndTotalAmount.text =
            "7 Items\nTotal Amount : ${orderSuccessData?.grand_total} د.ع "
//        binding.tvAddress.text = "null"
//        binding.tvExpectedDeliveryDate.text = "null"


    }


    private fun initControl() {
        binding.trackOrderBtn.setOnClickListener {
            showToast("Under Development...")
        }
        binding.continueShoppingBtn.setOnClickListener {
            moveActivity(MainActivity())
            finishAffinity()
        }
    }

    private fun observer() {

    }


}