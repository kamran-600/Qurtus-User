package com.qurtas.b2b.ui.m5

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.qurtas.b2b.adapter.SaveAddressOnProfileAdapter
import com.qurtas.b2b.databinding.ActivitySaveAddressOnProfileBinding
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.statusBarTransparent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SaveAddressOnProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySaveAddressOnProfileBinding
    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySaveAddressOnProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()


    }

    private fun initView() {
        categoryViewModel.getAllAddressHitApi(accessToken = "Bearer " + sharedPreference.accessToken)

    }

    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.BtnAddNewAddress.setOnClickListener {
            startActivity(
                Intent(this, NewAddressActivity::class.java).putExtra(
                    "key",
                    "newAddress"
                )
            )
        }
    }

    private fun observer() {


        categoryViewModel.deleteAddressResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    categoryViewModel.getAllAddressHitApi(accessToken = "Bearer " + sharedPreference.accessToken)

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
                        .showProgress(this@SaveAddressOnProfileActivity, false)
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


                    binding.rvSavedAddress.adapter = SaveAddressOnProfileAdapter(
                        it.data.data,
                        onEditAddressClick = { addressId ->
                            startActivity(
                                Intent(this, NewAddressActivity::class.java)
                                    .putExtra("key", "editAddressFromProfile")
                                    .putExtra("addressId", addressId)
                            )
                        },
                        onDeleteAddressClick = { addressId ->
                            categoryViewModel.deleteAddressHitApi(
                                accessToken = "Bearer " + sharedPreference.accessToken,
                                id = addressId
                            )
                        }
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
                        .showProgress(this@SaveAddressOnProfileActivity, false)
                }
            }

        }


    }
}