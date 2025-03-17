package com.qurtas.b2b.ui.m5

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.SaveAddressAdapter
import com.qurtas.b2b.databinding.ActivitySaveAddressBinding
import com.qurtas.b2b.dataclass.PlacedOrderRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.getParcelableExtra
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.openAppInfo
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class SaveAddressActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySaveAddressBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }
    private var deleveryAddress = ""

    private lateinit var placedOrderRequest: PlacedOrderRequest

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySaveAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()


    }

    private fun initView() {
        categoryViewModel.getAllAddressHitApi(accessToken = "Bearer " + sharedPreference.accessToken)
        if (intent.hasExtra("placeOrderRequest")) {
            placedOrderRequest = getParcelableExtra<PlacedOrderRequest>("placeOrderRequest")!!
        }


    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.BtnAddNewAddress.setOnClickListener {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            } else {
                moveActivity(MapActivity())

            }

        }


        binding.btnProceed.setOnClickListener {
            if (placedOrderRequest.address_id > 0) {
                categoryViewModel.placeOrderHitApi(
                    accessToken = "Bearer " + sharedPreference.accessToken,
                    request = placedOrderRequest
                )
            } else {
                showToast("Please select address first")
            }
        }

    }

    private fun observer() {


        categoryViewModel.placeOrderResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    startActivity(
                        Intent(
                            this,
                            PaymentMethodActivity::class.java
                        ).putExtra("unique_transactionId", it.data.data.unique_transactionId)
                    )
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@SaveAddressActivity, false)
                }
            }

        }


        categoryViewModel.getAllAddressResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {

                    binding.rvSavedAddress.isVisible = it.data.data.isNotEmpty()
                    binding.tvSaveAddressTxt.isVisible = it.data.data.isNotEmpty()
                    binding.tvNoAddress.isVisible = it.data.data.isEmpty()

                    val defaultSelectedPosition = it.data.data.indexOfFirst { data ->
                        data.default_address == "1"
                    }

                    binding.rvSavedAddress.adapter = SaveAddressAdapter(
                        it.data.data, defaultSelectedPosition
                    ) { addressId, addressType, address ->

                        if (::placedOrderRequest.isInitialized) {
                            placedOrderRequest.address_id = addressId
                        }

                        deleveryAddress = addressType + " " + address
                    }

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@SaveAddressActivity, false)
                }
            }

        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        categoryViewModel.getAllAddressHitApi(accessToken = "Bearer " + sharedPreference.accessToken)

    }


    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permMap ->
            if (permMap.any { it.value }) {
                moveActivity(MapActivity())
            } else {
                showToast("Please Allow Location Permission")
                if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) || shouldShowRequestPermissionRationale(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                ) {
                    return@registerForActivityResult
                }
                openAppInfo()
            }
        }


}
