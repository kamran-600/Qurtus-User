package com.qurtas.b2b.ui.product_details

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.adapter.ProductDescriptionAdapter
import com.qurtas.b2b.adapter.ProductDetailRatingAdapter
import com.qurtas.b2b.adapter.SimilarProductAdapter
import com.qurtas.b2b.databinding.ActivityProductDetailsBinding
import com.qurtas.b2b.databinding.AddToCardDialogBinding
import com.qurtas.b2b.ui.WishlistActivity
import com.qurtas.b2b.ui.m4.ProductImagesActivity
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
        initControl()
        observer()


    }

    private fun initView() {
        binding.rvDescription.adapter = ProductDescriptionAdapter()
        binding.rvSimilarProduct.adapter = SimilarProductAdapter {

        }
        binding.rvRatingList.adapter = ProductDetailRatingAdapter()
    }


    private fun initControl() {

        binding.ivBack.setOnClickListener { finish() }
        binding.ivWishlist.setOnClickListener { moveActivity(WishlistActivity()) }
        binding.tvAddToCard.setOnClickListener { openDialog() }
        binding.productImage.setOnClickListener { moveActivity(ProductImagesActivity()) }
        binding.ivShare.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Check out this amazing app!")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Download the app here: https://play.google.com/store/apps/details?id=$packageName"
                )
            }
            startActivity(Intent.createChooser(intent, "Share via"))

        }


    }

    private fun observer() {}


    private fun openDialog() {
        val dialogBinding = AddToCardDialogBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.show()




        dialogBinding.ivClose.setOnClickListener {
            dialog.dismiss()
        }
        dialogBinding.BuyCartonBtn.setOnClickListener {
            dialogBinding.BuyCartonBtn.isSelected = true
            dialogBinding.BuyIndividualUnitBtn.isSelected = false
        }
        dialogBinding.BuyIndividualUnitBtn.setOnClickListener {
            dialogBinding.BuyIndividualUnitBtn.isSelected = true
            dialogBinding.BuyCartonBtn.isSelected = false
        }
        dialogBinding.continueBtn.setOnClickListener {
            dialog.dismiss()
        }
    }


}