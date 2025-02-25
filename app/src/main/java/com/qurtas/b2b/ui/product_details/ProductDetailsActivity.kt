package com.qurtas.b2b.ui.product_details

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.adapter.ProductDescriptionAdapter
import com.qurtas.b2b.adapter.ProductDetailRatingAdapter
import com.qurtas.b2b.adapter.SimilarProductAdapter
import com.qurtas.b2b.databinding.ActivityProductDetailsBinding
import com.qurtas.b2b.ui.WishlistActivity
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.statusBarTransparent

class ProductDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControll()
        observer()


    }

    private fun initView() {
        binding.rvDescription.adapter = ProductDescriptionAdapter()
        binding.rvSimilarProduct.adapter = SimilarProductAdapter {

        }
        binding.rvRatingList.adapter = ProductDetailRatingAdapter()
    }


    private fun initControll() {
        binding.ivBack.setOnClickListener {
            finish()
        }
        binding.ivWishlist.setOnClickListener {
            moveActivity(WishlistActivity())
        }

    }

    private fun observer() {}
}