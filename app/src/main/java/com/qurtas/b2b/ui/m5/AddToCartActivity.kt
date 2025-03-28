package com.qurtas.b2b.ui.m5

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.AddToCardItemAdapter
import com.qurtas.b2b.adapter.SimilarProductItemsYouMissedAdapter
import com.qurtas.b2b.databinding.ActivityAddToCartBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.dataclass.CartIncrementDecrementRequest
import com.qurtas.b2b.dataclass.PlacedOrderRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.fragments.home.HomeViewModel
import com.qurtas.b2b.ui.m4.product_details.ProductDetailsActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddToCartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddToCartBinding
    private val homeViewModel by viewModels<HomeViewModel>()
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    var totalAmount = 0
    var addressId: Int? = -1
    private var couponCodeName = ""
    private lateinit var notifyDataAdapter: () -> Unit

    private lateinit var loyaltyValue: String
//    private lateinit var totalGrant: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddToCartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()


    }

    private fun initView() {

        categoryViewModel.cartDetailsShowHitApi(accessToken = "Bearer " + sharedPreference.accessToken)
        categoryViewModel.loyaltyPointHitApi(accessToken = "Bearer " + sharedPreference.accessToken)


    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }



        binding.btnContinue.setOnClickListener {

            val placeOrderRequest = getAllDataRequestForPlaceOrder()
            startActivity(
                Intent(
                    this,
                    SaveAddressActivity::class.java
                ).putExtra("placeOrderRequest", placeOrderRequest)
            )

        }



        binding.tvApplyCoupons.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    PromoCodeActivity::class.java
                ).putExtra("totalAmount", totalAmount)
            )
        }
        binding.ivEditAddress.setOnClickListener {
            if (binding.tvShippingAddress.text.isNullOrEmpty()) {
                startActivity(
                    Intent(this, MapActivity::class.java)
                        .putExtra("key", "editAddress")
                        .putExtra("addressId", addressId)
                )
            } else {
                startActivity(
                    Intent(this, NewAddressActivity::class.java)
                        .putExtra("key", "editAddress")
                        .putExtra("addressId", addressId)
                )
            }
        }


    }


    @SuppressLint("SetTextI18n")
    private fun observer() {
        categoryViewModel.cartDetailsShowResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    val data = it.data.data
                    if (data.products.isEmpty()) {
                        binding.tvNoItemFound.isVisible = true
                        binding.nestedScrollView.isVisible = false
                        binding.cvButton.isVisible = false

                    } else {
                        binding.tvNoItemFound.isVisible = false
                        binding.nestedScrollView.isVisible = true
                        binding.cvButton.isVisible = true
                        //cart item
                        binding.rvAddToCardItem.adapter =
                            AddToCardItemAdapter(data.products) { itemId, updateKey, qtyCount ->
                                categoryViewModel.cartIncrementDecrementHitApi(
                                    accessToken = "Bearer " + sharedPreference.accessToken,
                                    request = CartIncrementDecrementRequest(
                                        cart_id = itemId.toString(), value = updateKey
                                    )
                                )
                            }

                        binding.tvShippingAddress.text = data.default_address?.address
                        addressId = data.default_address?.id
                        totalAmount = data.total_mrp
                        binding.tvTotalMRP.text = totalAmount.toString() + " د.ع"
                        binding.valueShipping.text =
                            if (data.shipping_Charge != 0) data.shipping_Charge.toString() + " د.ع" else "free"
                        binding.valueDiscountMRP.text = data.total_discount.toString() + " د.ع"
                        binding.valueTax.text = data.tax.toString() + " د.ع"

//                        totalGrant = (data.Total_Amount - binding.valueCouponDiscount.text.getAmountFromDirhamTxt()).toString()
                        binding.valueTotalAmount.text =
                            (data.Total_Amount - binding.valueCouponDiscount.text.getAmountFromDirhamTxt() - binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()).toString() + " د.ع"


                        binding.apply {
                            ivCloseCouponCode.setOnClickListener {
                                labelCouponDiscount.isVisible = false
                                valueCouponDiscount.isVisible = false
                                binding.ivCloseCouponCode.setImageResource(R.drawable.arrow_forward)

//                                valueTotalAmount.text = (data.Total_Amount - binding.valueCouponDiscount.text.getAmountFromDirhamTxt()).toString() + " د.ع"
                                valueTotalAmount.text =
                                    (binding.valueTotalAmount.text.getAmountFromDirhamTxt() + binding.valueCouponDiscount.text.getAmountFromDirhamTxt()).toString() + " د.ع"
                                tvApplyCoupons.text = getString(R.string.apply_coupons)

                                valueCouponDiscount.text = "0"


                                val saveAmount =
                                    binding.valueDiscountMRP.text.getAmountFromDirhamTxt() + binding.valueCouponDiscount.text.getAmountFromDirhamTxt() + binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()
                                binding.tvSaveAmount.text =
                                    "You will save " + (saveAmount.toString()) + " د.ع on this order"
                            }
                        }

                        val saveAmount =
                            data.total_discount + binding.valueCouponDiscount.text.getAmountFromDirhamTxt() + binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()
                        binding.tvSaveAmount.text =
                            "You will save " + (saveAmount.toString()) + " د.ع on this order"


                        //similar list
                        binding.tvItemsYouMissed.isVisible = data.similar_products.isEmpty().not()
                        binding.rvItemsYouMissed.adapter =
                            SimilarProductItemsYouMissedAdapter(data.similar_products,
                                onAddFavoriteClick = { productId, notifyAdapter ->
                                    notifyDataAdapter = notifyAdapter
                                    homeViewModel.addRemoveWishList(
                                        "Bearer " + SharedPreference.get(this).accessToken.toString(),
                                        request = AddOrRemoveWishlistRequest(product_id = productId.toString()),
                                    )
                                },
                                onClickItem = { productId ->
                                    startActivity(
                                        Intent(
                                            this@AddToCartActivity,
                                            ProductDetailsActivity::class.java
                                        ).putExtra("productId", productId)
                                    )

                                })

                    }
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@AddToCartActivity, false)
                }
            }

        }


        categoryViewModel.loyaltyPointResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    val data = it.data.data

                    val usableLoyalityPoints =
                        if (data.User_loyality_points < data.loyalty_table.redeem_min_coin_points) {
//                            showToast("You should have a minimum of ${data.loyalty_table.redeem_min_coin_points} points to use loyalty points")
                            0
                        } else if (data.User_loyality_points >= data.loyalty_table.redeem_min_coin_points && data.User_loyality_points <= data.loyalty_table.redeem_max_coin_points) {
                            data.User_loyality_points
                        } else {
                            data.loyalty_table.redeem_max_coin_points
                        }

                    loyaltyValue =
                        (usableLoyalityPoints.toDouble() * (data.loyalty_table.one_loyalty_point.toDouble())).toString()
                    binding.cbUseLoyaltyPoint.text =
                        "Use Loyalty Points (" + data.User_loyality_points.toString() + ")"

                    binding.cbUseLoyaltyPoint.setOnCheckedChangeListener { _, isChecked ->
                        if (data.loyalty_status == "Active") {

                            if (data.User_loyality_points < data.loyalty_table.redeem_min_coin_points) {
                                showToast("You should have a minimum of ${data.loyalty_table.redeem_min_coin_points} points to use loyalty points")
                                binding.cbUseLoyaltyPoint.isChecked = false
                                return@setOnCheckedChangeListener
                            }

                            if (isChecked) {
                                binding.valueLoyaltyPoint.text = loyaltyValue + " د.ع "
                                binding.valueTotalAmount.text =
                                    "${(binding.valueTotalAmount.text.getAmountFromDirhamTxt() - binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt())} د.ع"

                                val saveAmount =
                                    binding.valueDiscountMRP.text.getAmountFromDirhamTxt() + binding.valueCouponDiscount.text.getAmountFromDirhamTxt() + binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()
                                binding.tvSaveAmount.text =
                                    "You will save " + (saveAmount.toString()) + " د.ع on this order"

                            } else {

                                binding.valueTotalAmount.text =
                                    "${(binding.valueTotalAmount.text.getAmountFromDirhamTxt() + binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt())} د.ع"

                                binding.valueLoyaltyPoint.text = "0"

                                val saveAmount =
                                    binding.valueDiscountMRP.text.getAmountFromDirhamTxt() + binding.valueCouponDiscount.text.getAmountFromDirhamTxt() + binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()
                                binding.tvSaveAmount.text =
                                    "You will save " + (saveAmount.toString()) + " د.ع on this order"

                            }

                            binding.labelLoyaltyPoint.isVisible = isChecked
                            binding.valueLoyaltyPoint.isVisible = isChecked
                        } else {
                            binding.cbUseLoyaltyPoint.isChecked = false
                            showToast("Loyalty points are temporarily disabled. Please try again later")

                        }
                    }

                    /*
                                        binding.cbUseLoyaltyPoint.setOnClickListener {
                                            if (data.loyalty_status == "Active") {

                    //                            binding.cbUseLoyaltyPoint.isChecked = binding.cbUseLoyaltyPoint.isChecked.not()

                                                binding.valueTotalAmount.text =
                                                    if (binding.cbUseLoyaltyPoint.isChecked) "${(binding.valueTotalAmount.text.getAmountFromDirhamTxt() - loyaltyValue.toDouble())} د.ع" else "${(binding.valueTotalAmount.text.getAmountFromDirhamTxt() + loyaltyValue.toDouble())} د.ع"

                                                binding.labelLoyaltyPoint.isVisible =
                                                    binding.cbUseLoyaltyPoint.isChecked
                                                binding.valueLoyaltyPoint.isVisible =
                                                    binding.cbUseLoyaltyPoint.isChecked
                                            } else {
                                                binding.cbUseLoyaltyPoint.isChecked = false
                                                showToast("Loyalty points are temporarily disabled. Please try again later")

                                            }
                                        }
                    */

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@AddToCartActivity, false)
                }
            }

        }




        categoryViewModel.cartIncrementDecrementResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
//                    showToast(it.data.message)
                    categoryViewModel.cartDetailsShowHitApi(accessToken = "Bearer " + sharedPreference.accessToken)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@AddToCartActivity, false)
                }
            }

        }




        homeViewModel.addRemoveWishListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    notifyDataAdapter()
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@AddToCartActivity, false)
                }
            }

        }


    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasExtra("fromPromoCode")) {
            val discountValue = intent.getIntExtra("DisCountValue", 0)
            val fromPromoCode = intent.getStringExtra("fromPromoCode") == "fromPromoCode"

            // Update total amount
            binding.valueTotalAmount.text =
                "${(binding.valueTotalAmount.text.getAmountFromDirhamTxt() - discountValue)} د.ع"

            // Manage visibility based on promo code
            binding.labelCouponDiscount.isVisible = fromPromoCode
            binding.valueCouponDiscount.isVisible = fromPromoCode
            binding.ivCloseCouponCode.setImageResource(if (fromPromoCode) R.drawable.baseline_cancel_24 else R.drawable.arrow_forward)

            // Update coupon details
            couponCodeName = intent.getStringExtra("couponName") ?: ""
            binding.tvApplyCoupons.text = couponCodeName
            binding.labelCouponDiscount.text = "Coupon Discount ($couponCodeName)"
            binding.valueCouponDiscount.text = "$discountValue د.ع"

            val saveAmount =
                binding.valueDiscountMRP.text.getAmountFromDirhamTxt() + binding.valueCouponDiscount.text.getAmountFromDirhamTxt() + binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()
            binding.tvSaveAmount.text =
                "You will save " + (saveAmount.toString()) + " د.ع on this order"

        } else {
            binding.tvApplyCoupons.text = getString(R.string.apply_coupons)
            categoryViewModel.cartDetailsShowHitApi(accessToken = "Bearer " + sharedPreference.accessToken)
        }
    }


    private fun getAllDataRequestForPlaceOrder(): PlacedOrderRequest {
        val isCouponUse = if (intent.hasExtra("fromPromoCode")) "yes" else "no"
        return PlacedOrderRequest(
            Coupon_Amount = binding.valueCouponDiscount.text.getAmountFromDirhamTxt().toString(),
            Coupon_code = couponCodeName,
            Coupon_id = "0",
            Coupon_use = isCouponUse,
            address_id = addressId ?: 0,
            grand_total = binding.valueTotalAmount.text.getAmountFromDirhamTxt().toString(),
            loyalty_amount = if (binding.cbUseLoyaltyPoint.isChecked) binding.valueLoyaltyPoint.text.getAmountFromDirhamTxt()
                .toString() else "0",
            loyalty_point = if (binding.cbUseLoyaltyPoint.isChecked) binding.cbUseLoyaltyPoint.text.getAmountFromDirhamTxt()
                .toString() else "0",
            mrp_discount = binding.valueDiscountMRP.text.getAmountFromDirhamTxt().toString(),
            shipping_charge = if (binding.valueShipping.text.toString() == "free") "0" else binding.valueShipping.text.getAmountFromDirhamTxt()
                .toString(),
            tax = binding.valueTax.text.getAmountFromDirhamTxt().toString(),
            total_mrp = binding.tvTotalMRP.text.getAmountFromDirhamTxt().toString(),
            use_loyality = if (binding.cbUseLoyaltyPoint.isChecked) "yes" else "no"
        )
    }

    private fun CharSequence?.getAmountFromDirhamTxt(): Int {
        return if (this.isNullOrEmpty()) 0
        else this.replace(Regex("د.ع"), "").trim().toDouble().toInt()
    }

}