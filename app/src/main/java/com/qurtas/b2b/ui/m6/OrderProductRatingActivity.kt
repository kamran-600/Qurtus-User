package com.qurtas.b2b.ui.m6

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.adapter.OrderProductRatingAdapter
import com.qurtas.b2b.databinding.ActivityOrderProductRatingBinding
import com.qurtas.b2b.dataclass.SingleOrderDetailsResponse
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrderProductRatingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderProductRatingBinding

    private val categoryViewModel: CategorySubCategoryViewModel by viewModels()
    private val sharedPreference by lazy { SharedPreference.get(this) }
    private var orderProductListForRaring: ArrayList<SingleOrderDetailsResponse.Data.OrderDetail>? =
        ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderProductRatingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()

    }

    private fun initView() {


        orderProductListForRaring =
            intent.getSerializableExtra("orderProductListForRaring") as? ArrayList<SingleOrderDetailsResponse.Data.OrderDetail>

        binding.rvOrderProductForRating.adapter =
            OrderProductRatingAdapter(orderProductListForRaring)

    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

//        binding.SubmitBtn.setOnClickListener {
//            categoryViewModel.addProductRatingAndReviewHitApi(
//                accessToken = "Bearer " + sharedPreference.accessToken,
//                request = OrderProductRatingRequest(
//                    orderid = orderProductListForRaring?.get(0)?.order_id.toString(),
//                    rating = 0,
//                    review_message = "",
//                    sub_orderid = orderProductListForRaring?.get(0)?.order_product?.get(0)?.id!!
//                )
//            )
//        }


//

    }

    private fun observer() {
    }

}