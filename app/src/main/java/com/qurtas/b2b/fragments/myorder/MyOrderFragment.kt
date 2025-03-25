package com.qurtas.b2b.fragments.myorder

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.CancelOrderReasonAdapter
import com.qurtas.b2b.adapter.MyOrderDetailsAdapter
import com.qurtas.b2b.databinding.CancelOrderBottomSheetBinding
import com.qurtas.b2b.databinding.DialogLayoutBinding
import com.qurtas.b2b.databinding.FragmentMyOrderBinding
import com.qurtas.b2b.dataclass.CancelOrReturnOrderReasonListResponse
import com.qurtas.b2b.dataclass.CancelOrderRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.ui.m6.OrderDetailActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.internal.http2.Settings


@AndroidEntryPoint
class MyOrderFragment : Fragment() {

    private var _binding: FragmentMyOrderBinding? = null
    private val binding get() = _binding!!
    private val categoryViewModel: CategorySubCategoryViewModel by viewModels()
    private val sharedPreference by lazy { SharedPreference.get(requireContext()) }
    private var deleteAccoutReasion: String? = null
    private lateinit var bottomsheetDialog: BottomSheetDialog

    private lateinit var cancelOrderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initControl()
        observer()

    }


    private fun initView() {




        //my order list api
        categoryViewModel.myOrdersHitApi(accessToken = "Bearer " + sharedPreference.accessToken)

        // cancel order reason list api
        categoryViewModel.cancelOrderReasonListHitApi(accessToken = "Bearer " + sharedPreference.accessToken)


        filterDialogHide()
        setupFilterSelection()
    }

    private fun initControl() {
        binding.root.setOnClickListener { filterDialogHide() }
        binding.ivFilter.setOnClickListener { toggleFilterVisibility() }
    }


    private fun observer() {
        categoryViewModel.myOrdersResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {

                    binding.rvMyOrders.adapter =
                        MyOrderDetailsAdapter(
                            it.data.data,
                            clickOnTrackOrder = { orderId ->
                                filterDialogHide()
                                startActivity(
                                    Intent(
                                        requireContext(), OrderDetailActivity::class.java
                                    ).putExtra("orderId", orderId.toString())
                                )
                            },
                            clickOnCancelOrder = { orderId ->
                                cancelOrderBottomSheet(orderId)
                            },
                            onItemCLick = { orderId ->
                                filterDialogHide()
                                startActivity(
                                    Intent(
                                        requireContext(), OrderDetailActivity::class.java
                                    ).putExtra("orderId", orderId.toString())
                                )
                            })
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
                }
            }



            categoryViewModel.cancelOrderResponse.observe(viewLifecycleOwner) {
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
                        ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
                    }
                }
            }
        }



        categoryViewModel.cancelOrderReasonListResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    cancelOrderReasonList = it.data.data
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
                }
            }
        }

    }

    private fun toggleFilterVisibility() {
        binding.clFilter.apply {
            if (isVisible) animateVisibility(false) else animateVisibility(true)
        }
    }

    private fun filterDialogHide() {
        if (binding.clFilter.isVisible) binding.clFilter.animateVisibility(false)
    }

    private fun View.animateVisibility(show: Boolean) {
        val fromScale = if (show) 0f else 1f
        val toScale = if (show) 1f else 0f
        val scaleAnim = ScaleAnimation(
            fromScale,
            toScale,
            fromScale,
            toScale,
            Animation.RELATIVE_TO_SELF,
            1f,
            Animation.RELATIVE_TO_SELF,
            0f
        ).apply {
            duration = 700
            interpolator = AccelerateDecelerateInterpolator()
            fillAfter = true
        }
        startAnimation(scaleAnim)
        isVisible = show
    }

    private fun setupFilterSelection() {
        val defaultColor = ContextCompat.getColor(requireContext(), android.R.color.darker_gray)
        val selectedColor = ContextCompat.getColor(requireContext(), android.R.color.black)

        listOf(
            binding.tvAll,
            binding.tvOngoing,
            binding.tvDelivered,
            binding.tvCancelled,
            binding.tvReturn
        ).apply {
            forEach { textView ->
                textView.setOnClickListener {
                    forEach { it.setTextColor(defaultColor) }
                    textView.setTextColor(selectedColor)
                    filterDialogHide()
                }
            }
        }
    }


    private fun cancelOrderBottomSheet(orderId: Int) {
        val bottomSheet = CancelOrderBottomSheetBinding.inflate(layoutInflater)
        bottomsheetDialog = BottomSheetDialog(requireContext())
        bottomsheetDialog.setContentView(bottomSheet.root)
        bottomsheetDialog.show()


        var reasonId: Int = 0
        var reasonName: String = ""

        bottomSheet.rvReasonList.adapter =
            CancelOrderReasonAdapter(cancelOrderReasonList) { Id, Name ->
                reasonId = Id
                reasonName = Name
                bottomSheet.etOtherReason.isVisible = Name == "Other"

            }

        bottomSheet.etOtherReason.addTextChangedListener {
            deleteAccoutReasion = it.toString()
        }
        bottomSheet.ivClose.setOnClickListener { bottomsheetDialog.dismiss() }

        bottomSheet.SubmitBtn.setOnClickListener {
            when {
                reasonId == 0 && reasonName.isEmpty() ->
                    showToast("Please select a reason for canceling the order")

                reasonName == "Other" && bottomSheet.etOtherReason.text.toString().isEmpty() ->
                    showToast("Please enter a reason for cancelation")

                reasonName == "Other" -> reasonName =
                    bottomSheet.etOtherReason.text.toString().trim()

                else -> {
                    categoryViewModel.cancelOrderHitApi(
                        accessToken = "Bearer ${sharedPreference.accessToken}",
                        request = CancelOrderRequest(
                            orderid = orderId.toString(),
                            reason_id = reasonId,
                            reason_text = reasonName
                        )
                    )
                }
            }
        }

    }


    private fun cancelOrderSuccessFullDialog() {
        val dialogBinding = DialogLayoutBinding.inflate(layoutInflater)
        val sucessDialog = MaterialAlertDialogBuilder(requireContext()).create()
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



    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}