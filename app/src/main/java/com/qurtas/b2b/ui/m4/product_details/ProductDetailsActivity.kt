package com.qurtas.b2b.ui.m4.product_details

import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.bold
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.ProductDescriptionAdapter
import com.qurtas.b2b.adapter.ProductDetailRatingAdapter
import com.qurtas.b2b.adapter.ProductItemDetailsAdapter
import com.qurtas.b2b.adapter.SimilarProductAdapter
import com.qurtas.b2b.databinding.ActivityProductDetailsBinding
import com.qurtas.b2b.databinding.AddToCardDialogBinding
import com.qurtas.b2b.databinding.ChangePinCodeDialogBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.AddToCartRequest
import com.qurtas.b2b.dataclass.ProductDetailsRequest
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.m4.ProductImagesActivity
import com.qurtas.b2b.ui.m4.WishlistActivity
import com.qurtas.b2b.ui.m5.AddToCartActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProductDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailsBinding
    private val viewModel by viewModels<CategorySubCategoryViewModel>()
    private val homeViewModel by viewModels<HomeViewModel>()
    private lateinit var imageList: ArrayList<String>
    private lateinit var similarProductList: List<ProductDetailsResponse.Data.Similarproduct>
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    private lateinit var dialog: AlertDialog
    private lateinit var notifyDataAdapter: () -> Unit
    private lateinit var productRemainingItem: String
    private var productCartoonRemainingItem: String? = null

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
        binding.rvRatingList.adapter = ProductDetailRatingAdapter()

        viewModel.productDetailsHitApi(
            accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
            request = ProductDetailsRequest(id = intent.getStringExtra("productId").toString())
        )

        binding.tvSimilarProduct.setOnClickListener {
            binding.nestedScrollView.smoothScrollTo(0, binding.tvSimilarProducts.top)
        }


        if (sharedPreference.userProfileStatus == 0) {
            binding.tvPrice.visibility = View.INVISIBLE
            binding.tvPriceStrikethrough.visibility = View.INVISIBLE
            binding.vLine7.visibility = View.INVISIBLE
            binding.tvOfflinePrice.visibility = View.INVISIBLE
            binding.tvOfflinePriceTxt.visibility = View.INVISIBLE
        }


    }


    private fun initControl() {

        binding.ivBack.setOnClickListener {
            finish()
        }

        binding.tvAddressChange.setOnClickListener { openChangeAddressDialog() }
        binding.ivWishlist.setOnClickListener { moveActivity(WishlistActivity()) }


        binding.tvAddToCard.setOnClickListener {
            if (sharedPreference.userProfileStatus == 1) {
                openDialog()
            } else {
                showToast("Your account is not verify by admin")
            }
        }
        binding.tvBuyNow.setOnClickListener {
            if (sharedPreference.userProfileStatus == 1) {
                openDialog("buyNow")
            } else {
                showToast("Your account is not verify by admin")
            }
        }


        binding.productImage.setOnClickListener {
            startActivity(
                Intent(
                    this, ProductImagesActivity::class.java
                ).putStringArrayListExtra("imageList", imageList)
            )
        }
        binding.ivShare.setOnClickListener {
            binding.ivShare.isEnabled = false
            lifecycleScope.launch {
                delay(1000)
                binding.ivShare.isEnabled = true
            }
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


        viewModel.addToCartResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    dialog.dismiss()
                    startActivity(
                        Intent(
                            this, AddToCartActivity::class.java
                        ).putParcelableArrayListExtra(
                            "similarProductList", ArrayList(similarProductList)
                        )
                    )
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

        viewModel.productDetailsResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    //similar product list
                    productCartoonRemainingItem = it.data.data.singleProductDetails.qty

                    similarProductList = it.data.data.similarproducts
                    val adapter = SimilarProductAdapter(similarProductList,
                        onAddFavoriteClick = { productId, notifyAdapter ->
                            notifyDataAdapter = notifyAdapter

                            homeViewModel.addRemoveWishList(
                                "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                request = AddOrRemoveWishlistRequest(product_id = productId.toString()),
                            )

                        },
                        onClickItem = { productId ->
                            startActivity(
                                Intent(this, ProductDetailsActivity::class.java).putExtra(
                                    "productId", productId
                                )
                            )
                        })

                    binding.rvSimilarProduct.adapter = adapter
                    imageList =
                        it.data.data.singleProductDetails.product_image.map { it.image } as ArrayList<String>
                    //product details
                    binding.rvProductDescriptionDetail.adapter =
                        ProductItemDetailsAdapter(it.data.data.singleProductDetails.productdetails)
                    similarProductList = it.data.data.similarproducts
                    binding.tvSimilarProducts.isVisible = similarProductList.isNotEmpty()

                    binding.apply {
                        Glide.with(this@ProductDetailsActivity)
                            .load(it.data.data.singleProductDetails.image).into(productImage)
                        productRemainingItem =
                            it.data.data.singleProductDetails.warehouse_Stock_quantity.update_unit.toString()




                        tvProductName.text =
                            if (SharedPreference.get(this@ProductDetailsActivity).selectedLanguage == "ar") it.data.data.singleProductDetails.productName_ar else it.data.data.singleProductDetails.productName_en
                        tvProductAbout.text =
                            if (SharedPreference.get(this@ProductDetailsActivity).selectedLanguage == "ar") it.data.data.singleProductDetails.description_ar else it.data.data.singleProductDetails.description_en
                        tvPrice.text = it.data.data.singleProductDetails.selling_price + " د.ع"
                        tvPriceStrikethrough.text = it.data.data.singleProductDetails.mrp + " د.ع"
                        tvOfflinePrice.text =
                            it.data.data.singleProductDetails.direct_price + " د.ع"
                        tvReturnAvailable.text =
                            if (it.data.data.singleProductDetails.`return` == "0") it.data.data.singleProductDetails.days else it.data.data.singleProductDetails.days + " Days Return\nAvailable"
                        quantityAvailability(it.data.data.singleProductDetails.warehouse_Stock_quantity.update_unit)
                        tvPercentageOffer.text =
                            (it.data.data.singleProductDetails.discount ?: "0") + "% Off"
//                      product description list
                        rvDescription.adapter =
                            ProductDescriptionAdapter(it.data.data.singleProductDetails.aboutproducts)

                    }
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
                    Log.d("TAG", "called in activity")

                    notifyDataAdapter()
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

    private fun openDialog(key: String? = "") {
        val dialogBinding = AddToCardDialogBinding.inflate(layoutInflater)
        dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.window?.attributes?.windowAnimations = R.style.DialogAnimation
        dialog.show()


        // productCartoonRemainingItem is zero than  " BuyCartonBtn " is not visible
        dialogBinding.BuyCartonBtn.text = "Buy Carton (${productCartoonRemainingItem ?: 0} pieces)"

        dialogBinding.BuyCartonBtn.isVisible = (productCartoonRemainingItem ?: 0) != 0

        if (key == "buyNow") {
            dialogBinding.continueBtn.text = "Buy Now"
        }
        dialogBinding.BuyIndividualUnitBtn.isSelected = true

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
            if (dialogBinding.BuyIndividualUnitBtn.isSelected || dialogBinding.BuyCartonBtn.isSelected) {

                val orderType =
                    if (dialogBinding.BuyIndividualUnitBtn.isSelected) "single" else "carton"

                viewModel.addToCartHitApi(
                    accessToken = "Bearer " + SharedPreference.get(this).accessToken.toString(),
                    request = AddToCartRequest(
                        orderType = orderType,
                        product_id = intent.getStringExtra("productId").toString(),
                        qty = if (orderType == "single") "1" else productRemainingItem
                    )
                )
                //dismiss on response
            } else {
                showToast("Choose your Cartoons")
            }
        }


    }

    private fun quantityAvailability(qty: String?) {
        binding.apply {
            if ((qty ?: 0) != 0) {
                val last = "Last ${qty} pieces left, "
                val allLastTxt = SpannableStringBuilder(last).bold { append("Hurry Up !") }
                tvRemainingProduct.text = allLastTxt
                tvDeliveryDate.isVisible = true
                binding.tvRemainingProduct.isVisible = true
                tvBuyNow.visibility = View.VISIBLE
                tvAddToCard.visibility = View.VISIBLE
                vBlackBottom.visibility = View.VISIBLE

            } else {
                tvRemainingProduct.visibility = View.INVISIBLE
                tvBuyNow.visibility = View.INVISIBLE
                tvAddToCard.visibility = View.INVISIBLE
                vBlackBottom.visibility = View.VISIBLE
                tvDeliveryDate.isVisible = false

                tvOutOfStock.isVisible = true
                tvAvailableByDate.isVisible = true
                tvNotifyMe.isVisible = true

            }
        }
    }


    private fun openChangeAddressDialog() {
        val dialogBinding = ChangePinCodeDialogBinding.inflate(layoutInflater)
        dialog = MaterialAlertDialogBuilder(this).create()
        dialog.setView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.window?.attributes?.windowAnimations = R.style.DialogAnimation
        dialog.show()
        dialogBinding.ivClose.setOnClickListener {
            dialog.dismiss()
        }

    }


}