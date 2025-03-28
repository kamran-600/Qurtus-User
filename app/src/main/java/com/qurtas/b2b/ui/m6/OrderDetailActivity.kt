package com.qurtas.b2b.ui.m6

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.faltenreich.skeletonlayout.createSkeleton
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.OrderProductAdapter
import com.qurtas.b2b.adapter.ReturnOderReasonAdapter
import com.qurtas.b2b.databinding.ActivityOrderDetailBinding
import com.qurtas.b2b.databinding.CancelOrderBottomSheetBinding
import com.qurtas.b2b.databinding.DialogLayoutBinding
import com.qurtas.b2b.dataclass.CancelOrReturnOrderReasonListResponse
import com.qurtas.b2b.dataclass.CancelOrderRequest
import com.qurtas.b2b.dataclass.ReturnOrderRequest
import com.qurtas.b2b.dataclass.SingleOrderDetailsResponse
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.downloadPdf
import com.qurtas.b2b.utils.setSpannableText
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding
    private val categoryViewModel: CategorySubCategoryViewModel by viewModels()
    private val sharedPreference by lazy { SharedPreference.get(this) }
    private lateinit var bottomSheetDialog: BottomSheetDialog

    private lateinit var orderProductListForRaring: ArrayList<SingleOrderDetailsResponse.Data.OrderDetail>
    private lateinit var returnOderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>
    private lateinit var cancelOderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>
    private lateinit var bottomsheetDialog: BottomSheetDialog
    private lateinit var orderId: String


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

        orderId = intent.getStringExtra("orderId") ?: ""

        categoryViewModel.singleOrderDetailsHitApi(
            accessToken = "Bearer " + sharedPreference.accessToken, orderId = orderId
        )
        // cancel order reason list api
        categoryViewModel.returnOrderReasonListHitApi(accessToken = "Bearer " + sharedPreference.accessToken)
        categoryViewModel.cancelOrderReasonListHitApi(accessToken = "Bearer " + sharedPreference.accessToken)


    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.ratingBar.setOnClickListener {
            startActivity(
                Intent(
                    this, OrderProductRatingActivity::class.java
                ).putExtra("orderProductListForRaring", orderProductListForRaring)
            )
        }

        binding.btnDownloadInvoice.setOnClickListener {
            categoryViewModel.orderInvoiceLinkHitApi(
                accessToken = "Bearer " + sharedPreference.accessToken, orderId = orderId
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

                        orderStatusManage(it.data.data.order_delivered_status)

                        tvOrderId.text = "Order Id : " + it.data.data.order_details[0].order_id
                        tvPaymentMethod.text = it.data.data.payment_Method

                        val points = it.data.data.loyalty_point ?: "0"
                        val text = "Your Reward on this order is $points Loyalty Points"
                        binding.tvRewardOnThisOrder.setSpannableText(text, points)
                        tvShippingAddress.text = it.data.data.address?.address
                        tvAddressType.text = it.data.data.address?.save_as_address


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
                        tvSaveAmount.text =
                            "You will save د.ع ${(it.data.data.mrp_discount.toInt() + it.data.data.Coupon_Amount.toInt())} on this order."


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
                    returnOderReasonList = it.data.data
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

        categoryViewModel.cancelOrderReasonListResponse.observe(this) {
            skeleton.showOriginal()

            when (it) {
                is ApiResult.Success -> {
                    cancelOderReasonList = it.data.data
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



        categoryViewModel.cancelOrderResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    cancelOrderSuccessFullDialog()
                    bottomsheetDialog.dismiss()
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





        categoryViewModel.orderInvoiceLinkResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    downloadPdf(it.data.data.Path, "Order Invoice", progressBar = ProgressBar(this))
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


    }


    private fun cancelOrReturnOderBottomSheet(
        cancelOderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>,
        returnOderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>,
        orderStatus: String
    ) {
        val bottomSheet = CancelOrderBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(bottomSheet.root)
        bottomSheetDialog.show()


        var reasonId = 0
        var reasonName = ""

        bottomSheet.rvReasonList.adapter =
            ReturnOderReasonAdapter(cancelOderReasonList, returnOderReasonList) { Id, Name ->
                reasonId = Id
                reasonName = Name
                bottomSheet.etOtherReason.isVisible = Name == "Other"
            }

        bottomSheet.ivClose.setOnClickListener { bottomSheetDialog.dismiss() }


        bottomSheet.SubmitBtn.setOnClickListener {
            when {
                reasonId == 0 && reasonName.isEmpty() -> showToast("Please select a reason for canceling the order")

                reasonName == "Other" && bottomSheet.etOtherReason.text.toString()
                    .isEmpty() -> showToast("Please enter a reason for cancelation")

                reasonName == "Other" -> reasonName =
                    bottomSheet.etOtherReason.text.toString().trim()

                else -> {
                    if (orderStatus == "process") {
                        categoryViewModel.cancelOrderHitApi(
                            accessToken = "Bearer ${sharedPreference.accessToken}",
                            request = CancelOrderRequest(
                                orderid = orderId, reason_id = reasonId, reason_text = reasonName
                            )
                        )
                    } else if (orderStatus == "complete") {
                        categoryViewModel.returnOrderHitApi(
                            accessToken = "Bearer " + sharedPreference.accessToken,
                            request = ReturnOrderRequest(
                                orderid = orderId, reason_id = reasonId, reason_text = reasonName
                            )
                        )
                    }
                }
            }
        }


    }

    private fun orderStatusManage(orderDeliveredStatus: String) {
        binding.apply {

//     order_delivered_status enum           'pending','process','packed','shipped','out_for_delivery','failed_delivery','complete','cancelled','rejected','return'
                                                                            //     3                                               4

            when (orderDeliveredStatus) {
               "pending" -> {
                    tvOrderType.isVisible = false
                    btnReturnOrder.text = "Cancel Order"
                    binding.btnReturnOrder.setOnClickListener {
                        cancelOrReturnOderBottomSheet(
                            cancelOderReasonList, emptyList(), orderDeliveredStatus
                        )
                    }
                    //status manage
                    //status manage
                    ivConfirmed.isSelected = false
                    ivInProcess.isSelected = false
                    ivOnItsWay.isSelected = false
                    ivDelivered.isSelected = false
                }

               "process" -> {
                    tvOrderType.isVisible = false
                    btnReturnOrder.text = "Cancel Order"
                    binding.btnReturnOrder.setOnClickListener {
                        cancelOrReturnOderBottomSheet(
                            cancelOderReasonList, emptyList(), orderDeliveredStatus
                        )
                    }
                    //status manage
                    //status manage
                    ivConfirmed.isSelected = true
                    ivInProcess.isSelected = false
                    ivOnItsWay.isSelected = false
                    ivDelivered.isSelected = false
                }

               "packed" -> {
                    tvOrderType.isVisible = false
                    btnReturnOrder.text = "Cancel Order"
                    binding.btnReturnOrder.setOnClickListener {
                        cancelOrReturnOderBottomSheet(
                            cancelOderReasonList, emptyList(), orderDeliveredStatus
                        )
                    }
                    //status manage
                    //status manage
                    ivConfirmed.isSelected = true
                    ivInProcess.isSelected = true
                    ivOnItsWay.isSelected = false
                    ivDelivered.isSelected = false
                }

               "shipped", "out_for_delivery" -> {
                    tvOrderType.isVisible = false
                    btnReturnOrder.text = "Cancel Order"
                    binding.btnReturnOrder.setOnClickListener {
                        cancelOrReturnOderBottomSheet(
                            cancelOderReasonList, emptyList(), orderDeliveredStatus
                        )
                    }
                    //status manage
                    //status manage
                    ivConfirmed.isSelected = true
                    ivInProcess.isSelected = true
                    ivOnItsWay.isSelected = true
                    ivDelivered.isSelected = false
                }

                "complete" -> {
                    btnDownloadInvoice.isVisible = true
                    clRating.isVisible = true
                    tvReturnWindowWillClose.isVisible = true
                    tvOrderType.isVisible = false
                    btnReturnOrder.text = "Return Order"
                    binding.btnReturnOrder.setOnClickListener {
                        cancelOrReturnOderBottomSheet(
                            emptyList(), returnOderReasonList, orderDeliveredStatus
                        )
                    }
                    //status manage
                    ivConfirmed.isSelected = true
                    ivInProcess.isSelected = true
                    ivOnItsWay.isSelected = true
                    ivDelivered.isSelected = true
                }

                "cancelled" -> {
                    tvOrderType.text = "Cancelled"
                    tvOrderType.isVisible = true
                    btnReturnOrder.isVisible = false
                    tvSaveAmount.isVisible = false

                    //status manage
                    ivConfirmed.isSelected = false
                    ivInProcess.isSelected = false
                    ivOnItsWay.isSelected = false
                    ivDelivered.isSelected = false
                }

                "return" -> {
                    tvOrderType.text = "Order Return"
                    tvOrderType.isVisible = true
                    clReturnStatus.isVisible = true
                    clMainStatus.isVisible = false
                    btnReturnOrder.isVisible = false
                    tvSaveAmount.isVisible = false

                    //status manage
                    ivReturnConfirmed.isSelected = true
                    ivReturnInProcess.isSelected = true
                    ivReturnOnItsWay.isSelected = true
                    ivReturnDelivered.isSelected = true
                    ivReturnPaymentInitiated.isSelected = true

                }
            }
        }
    }

    private fun cancelOrderSuccessFullDialog() {
        val dialogBinding = DialogLayoutBinding.inflate(layoutInflater)
        val sucessDialog = MaterialAlertDialogBuilder(this).create()
        sucessDialog.setView(dialogBinding.root)
        sucessDialog.setCanceledOnTouchOutside(false)
        sucessDialog.show()

        dialogBinding.ivLogo.setImageResource(R.drawable.cancel_order_successful)
        dialogBinding.tvMsgName.text = "Order Cancelled Successfully"
        lifecycleScope.launch {
            delay(1500)
            sucessDialog.dismiss()
        }

    }

}

