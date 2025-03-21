package com.qurtas.b2b.ui.m6

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.faltenreich.skeletonlayout.createSkeleton
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.adapter.OrderProductAdapter
import com.qurtas.b2b.adapter.ReturnOderReasonAdapter
import com.qurtas.b2b.databinding.ActivityOrderDetailBinding
import com.qurtas.b2b.databinding.CancelOrderBottomSheetBinding
import com.qurtas.b2b.dataclass.ReturnOrderReasonListResponse
import com.qurtas.b2b.dataclass.ReturnOrderRequest
import com.qurtas.b2b.dataclass.SingleOrderDetailsResponse
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.setSpannableText
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding
    private val categoryViewModel: CategorySubCategoryViewModel by viewModels()
    private val sharedPreference by lazy { SharedPreference.get(this) }
    private lateinit var bottomSheetDialog: BottomSheetDialog

    private lateinit var orderProductListForRaring:  ArrayList<SingleOrderDetailsResponse.Data.OrderDetail>
    private lateinit var retunOderReasonList: List<ReturnOrderReasonListResponse.Data>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()
    }

    private fun initView() {


        categoryViewModel.singleOrderDetailsHitApi(
            accessToken = "Bearer " + sharedPreference.accessToken,
            orderId = intent.getStringExtra("orderId") ?: ""
        )
        // cancel order reason list api
        categoryViewModel.returnOrderReasonListHitApi(accessToken = "Bearer " + sharedPreference.accessToken)


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.btnReturnOrder.setOnClickListener { cancelOrReturnOderBottomSheet() }


        binding.llRatingBar.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    OrderProductRatingActivity::class.java
                ).putExtra("orderProductListForRaring", orderProductListForRaring)
            )
        }

    }


    private fun observer() {
        val skeleton = binding.main.createSkeleton()
        categoryViewModel.singleOrderDetailsResponse.observe(this) {
            skeleton.showOriginal()
            when (it) {
                is ApiResult.Success -> {
                    binding.apply {
                        tvOrderId.text = "Order Id : " + it.data.data.order_details[0].order_id
                        tvPaymentMethod.text = it.data.data.payment_Method

                        val points = it.data.data.loyalty_point
                        val text = "Your Reward on this order is $points Loyalty Points"
                        binding.tvRewardOnThisOrder.setSpannableText(text, points)
                        tvShippingAddress.text = it.data.data.address?.address


                        //rvOrderProducts
                        orderProductListForRaring = ArrayList(it.data.data.order_details)
                        rvOrderProducts.adapter = OrderProductAdapter(it.data.data.order_details)

                        //amount calculation and set view
                        tvTotalMRP.text = it.data.data.total_mrp + " د.ع"
                        valueDiscountMRP.text = it.data.data.mrp_discount + " د.ع"
                        valueShipping.text =
                            if (it.data.data.shipping_charge == "0") "free" else it.data.data.shipping_charge + " د.ع"
                        valueCouponDiscount.text = it.data.data.Coupon_Amount + " د.ع"
                        binding.valueCouponDiscount.isVisible = it.data.data.Coupon_Amount != "0"
                        binding.labelCouponDiscount.isVisible = it.data.data.Coupon_Amount != "0"
                        valueTax.text = it.data.data.tax + " د.ع"
                        valueTotalAmount.text = it.data.data.grand_total + " د.ع"
                        tvSaveAmount.text = "You will save د.ع ${(it.data.data.mrp_discount.toInt() + it.data.data.Coupon_Amount.toInt())} on this order."


                    }
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    skeleton.showSkeleton()
                }
            }
        }


        categoryViewModel.returnOrderResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    bottomSheetDialog.dismiss()
                    showToast(it.data.message)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this, false)
                }
            }
        }


        categoryViewModel.returnOrderReasonListResponse.observe(this) {
            skeleton.showOriginal()

            when (it) {
                is ApiResult.Success -> {
                    retunOderReasonList = it.data.data
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    skeleton.showSkeleton()
                }
            }
        }

    }


    private fun cancelOrReturnOderBottomSheet() {
        val bottomSheet = CancelOrderBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog= BottomSheetDialog(this)
        bottomSheetDialog.setContentView(bottomSheet.root)
        bottomSheetDialog.show()


        var reasonId = 0
        var reasonName = ""

        bottomSheet.rvReasonList.adapter =
            ReturnOderReasonAdapter(retunOderReasonList) { Id, Name ->
                reasonId = Id
                reasonName = Name
                bottomSheet.etOtherReason.isVisible = Name == "Other"
            }



        bottomSheet.SubmitBtn.setOnClickListener {
            when {
                reasonId == 0 && reasonName.isEmpty() ->
                    showToast("Please select a reason for canceling the order")

                reasonName == "Other" && bottomSheet.etOtherReason.text.toString().isEmpty() ->
                    showToast("Please enter a reason for cancelation")

                reasonName == "Other" -> reasonName =
                    bottomSheet.etOtherReason.text.toString().trim()

                else -> {
                    categoryViewModel.returnOrderHitApi(
                        accessToken = "Bearer " + sharedPreference.accessToken,
                        request = ReturnOrderRequest(
                            orderid = intent.getStringExtra("orderId"),
                            reason_id = reasonId,
                            reason_text = reasonName
                        )
                    )
                }
            }
        }


    }




}