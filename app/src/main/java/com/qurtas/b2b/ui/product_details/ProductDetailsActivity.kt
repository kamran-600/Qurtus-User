package com.qurtas.b2b.ui.product_details

import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.bold
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.AddToCardActivity
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.adapter.ProductDescriptionAdapter
import com.qurtas.b2b.adapter.ProductDetailRatingAdapter
import com.qurtas.b2b.adapter.ProductItemDetailsAdapter
import com.qurtas.b2b.adapter.SimilarProductAdapter
import com.qurtas.b2b.databinding.ActivityProductDetailsBinding
import com.qurtas.b2b.databinding.AddToCardDialogBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.ProductDetailsRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.WishlistActivity
import com.qurtas.b2b.ui.m4.ProductImagesActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProductDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailsBinding
    private val viewModel by viewModels<CategorySubCategoryViewModel>()
    private val homeViewModel by viewModels<HomeViewModel>()
    private lateinit var imageList: ArrayList<String>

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
        binding.rvRatingList.adapter = ProductDetailRatingAdapter()

        viewModel.productDetailsHitApi(
            accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
            request = ProductDetailsRequest(id = intent.getStringExtra("productId").toString())
        )

    }


    private fun initControl() {

        binding.ivBack.setOnClickListener {
            moveActivity(MainActivity())
            finish()
        }
        binding.ivWishlist.setOnClickListener { moveActivity(WishlistActivity()) }
        binding.tvAddToCard.setOnClickListener { openDialog() }
        binding.productImage.setOnClickListener {
            startActivity(
                Intent(
                    this, ProductImagesActivity::class.java
                ).putStringArrayListExtra("imageList", imageList)
            )
        }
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

    private fun observer() {

        viewModel.productDetailsResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    imageList = it.data.data.singleProductDetails.product_image.map { it.image } as ArrayList<String>

                    //product details
                    binding.rvProductDescriptionDetail.adapter= ProductItemDetailsAdapter(it.data.data.singleProductDetails.about_details)


                    //similar product list
                    binding.rvSimilarProduct.adapter =
                        SimilarProductAdapter(it.data.data.similarproducts,
                            onAddFavoriteClick = { productId ->
                                homeViewModel.addRemoveWishList(
                                    "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                    request = AddOrRemoveWishlistRequest(product_id = productId.toString()),
                                )
                            },
                            onClickItem = { productId ->
                                /*startActivity(
                                    Intent(this, ProductDetailsActivity::class.java).putExtra(
                                        "productId", productId
                                    )
                                )*/
                            })

                    binding.apply {
                        Glide.with(this@ProductDetailsActivity)
                            .load(it.data.data.singleProductDetails.image).into(productImage)
                        if (SharedPreference.get(this@ProductDetailsActivity).selectedLanguage == "ar") tvProductName.text =
                            it.data.data.singleProductDetails.productName_ar else tvProductName.text =
                            it.data.data.singleProductDetails.productName_en
                        if (SharedPreference.get(this@ProductDetailsActivity).selectedLanguage == "ar") tvProductAbout.text =
                            it.data.data.singleProductDetails.description_ar else tvProductAbout.text =
                            it.data.data.singleProductDetails.description_en

                        tvPrice.text = it.data.data.singleProductDetails.selling_price + " د.ع"
                        tvPriceStrikethrough.text = it.data.data.singleProductDetails.mrp + " د.ع"
                        tvOfflinePrice.text =
                            it.data.data.singleProductDetails.direct_price + " د.ع"
                        if (it.data.data.singleProductDetails.`return` == "0") tvReturnAvailable.text =
                            it.data.data.singleProductDetails.days else tvReturnAvailable.text =
                            it.data.data.singleProductDetails.days + " Days Return\nAvailable"
                        quantityAvailability(it.data.data.singleProductDetails.qty)


                    }
                    //showToast(it.data.message)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@ProductDetailsActivity, false)
                }
            }
        }

        homeViewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance()
                        .showProgress(this@ProductDetailsActivity, false)
                }
            }

        }

    }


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
//            moveActivity(AddToCardActivity())
        }
    }

    private fun quantityAvailability(qty: String) {
        binding.apply {
            if (qty ?: 0 != 0) {
                val last = "Last ${qty} pieces left, "
                val allLastTxt = SpannableStringBuilder(last).bold { append("Hurry Up !") }
                tvRemainingProduct.text = allLastTxt
                tvDeliveryDate.isVisible = true
            } else {
                tvRemainingProduct.visibility = View.INVISIBLE
                tvBuyNow.visibility = View.INVISIBLE
                tvAddToCard.visibility = View.INVISIBLE
                tvDeliveryDate.isVisible = false

                tvOutOfStock.isVisible = true
                tvAvailableByDate.isVisible = true
                tvNotifyMe.isVisible = true

            }
        }
    }


}