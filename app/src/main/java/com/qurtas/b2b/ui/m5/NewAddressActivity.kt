package com.qurtas.b2b.ui.m5

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter.LengthFilter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ActivityNewAddressBinding
import com.qurtas.b2b.dataclass.AddNewAddressRequest
import com.qurtas.b2b.dataclass.UpdateAddressRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.emailInputFilter
import com.qurtas.b2b.utils.enableTranslateActivityAnimation
import com.qurtas.b2b.utils.getLatLong
import com.qurtas.b2b.utils.isValidEmail
import com.qurtas.b2b.utils.nameInputFilter
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.spaceInputFilter
import com.qurtas.b2b.utils.statusBarTransparentBlack
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class NewAddressActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNewAddressBinding

    private val categoryViewModel by viewModels<CategorySubCategoryViewModel>()
    private val sharedPreference by lazy {
        SharedPreference.get(this)
    }

    private var addressType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()
        enableTranslateActivityAnimation()

        initView()
        initControl()
        observer()


    }

    private fun initView() {

        binding.etFullName.filters = arrayOf(nameInputFilter, LengthFilter(60))
        binding.etEmailID.filters = arrayOf(emailInputFilter)
        binding.etPINCode.filters = arrayOf(spaceInputFilter, LengthFilter(10))
        binding.etAddress.filters = arrayOf(spaceInputFilter, LengthFilter(100))
        binding.etLocalityTown.filters = arrayOf(spaceInputFilter, LengthFilter(100))
        binding.etCityDistrict.filters = arrayOf(spaceInputFilter, LengthFilter(100))
        binding.etState.filters = arrayOf(spaceInputFilter, LengthFilter(100))


        if (intent.getStringExtra("key") == "editAddress" || intent.getStringExtra("key") == "editAddressFromProfile") {
            categoryViewModel.showEditAddressHitApi(
                accessToken = "Bearer " + sharedPreference.accessToken,
                id = intent.getIntExtra("addressId", 0)
            )
        }


    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        handleAddressType()

        binding.btnAddAddress.setOnClickListener {
            if (isValid()) {
                this.getLatLong { lat, long ->

                    if (intent.getStringExtra("key") == "editAddress" || intent.getStringExtra("key") == "editAddressFromProfile") {
                        categoryViewModel.userUpdateAddressHitApi(
                            accessToken = "Bearer " + sharedPreference.accessToken,
                            request = UpdateAddressRequest(
                                address = binding.etAddress.text.toString(),
                                address_id = intent.getIntExtra("addressId", 0),
                                city = binding.etCityDistrict.text.toString(),
                                default = if (binding.cbMakeThisDefaultAddress.isChecked) 1 else 0,
                                email = binding.etEmailID.text.toString(),
                                latitude = lat.toString(),
                                locality_town = binding.etLocalityTown.text.toString(),
                                longitude = long.toString(),
                                name = binding.etFullName.text.toString(),
                                pincode = binding.etPINCode.text.toString(),
                                save_as_address = if (binding.tvHome.isSelected) "Home" else if (binding.tvWork.isSelected) "Work" else "Other",
                                state = binding.etState.text.toString()
                            )
                        )
                    } else {
                        categoryViewModel.addNewAddressHitApi(
                            accessToken = "Bearer " + sharedPreference.accessToken,
                            request = AddNewAddressRequest(
                                address = binding.etAddress.text.toString(),
                                city = binding.etCityDistrict.text.toString(),
                                default = if (binding.cbMakeThisDefaultAddress.isChecked) 1 else 0,
                                email = binding.etEmailID.text.toString(),
                                latitude = lat.toString(),
                                locality_town = binding.etLocalityTown.text.toString(),
                                longitude = long.toString(),
                                name = binding.etFullName.text.toString(),
                                pincode = binding.etPINCode.text.toString(),
                                save_as_address = if (binding.tvHome.isSelected) "Home" else if (binding.tvWork.isSelected) "Work" else "Other",
                                state = binding.etState.text.toString()
                            )
                        )
                    }
                }

            }
        }


    }

    private fun observer() {

        //updated address
        categoryViewModel.userUpdateAddressResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    if (intent.getStringExtra("key") == "editAddressFromProfile") {
                        startActivity(Intent(this, SaveAddressOnProfileActivity::class.java).apply {
                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        })
                    } else {
                        startActivity(Intent(this, AddToCartActivity::class.java).apply {
                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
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
                    ProgressDialogUtils.getInstance().showProgress(this@NewAddressActivity, false)
                }
            }

        }



        categoryViewModel.showEditAddressResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.apply {
                        etFullName.setText(it.data.data.name)
                        etEmailID.setText(it.data.data.email)
                        etPINCode.setText(it.data.data.pincode)
                        etAddress.setText(it.data.data.address)
                        etLocalityTown.setText(it.data.data.locality_town)
                        etCityDistrict.setText(it.data.data.city)
                        etState.setText(it.data.data.state)

                        cbMakeThisDefaultAddress.isChecked = it.data.data.default_address == "1"
                        tvHome.isSelected = it.data.data.save_as_address == "Home"
                        tvWork.isSelected = it.data.data.save_as_address == "Work"
                        tvOthers.isSelected = it.data.data.save_as_address == "Other"
                        textColorChange(tvHome, tvWork, tvOthers)
                        addressType = when {
                            tvHome.isSelected -> tvHome.text.toString()
                            tvWork.isSelected -> tvWork.text.toString()
                            tvOthers.isSelected -> tvOthers.text.toString()
                            else -> ""
                        }


                    }
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this@NewAddressActivity, false)
                }
            }

        }



        categoryViewModel.addNewAddressResponse.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    if (intent.getStringExtra("key") == "newAddress") {
                        startActivity(Intent(this, SaveAddressOnProfileActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        })
                    } else {
                        startActivity(Intent(this, SaveAddressActivity::class.java).apply {
                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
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
                    ProgressDialogUtils.getInstance().showProgress(this@NewAddressActivity, false)
                }
            }

        }


    }


    private fun handleAddressType() {
        binding.apply {
            tvHome.setOnClickListener {
                tvHome.isSelected = true
                tvWork.isSelected = false
                tvOthers.isSelected = false
                textColorChange(tvHome, tvWork, tvOthers)
                addressType = tvHome.text.toString()
            }
            tvWork.setOnClickListener {
                tvWork.isSelected = true
                tvHome.isSelected = false
                tvOthers.isSelected = false
                textColorChange(tvHome, tvWork, tvOthers)
                addressType = tvWork.text.toString()
            }
            tvOthers.setOnClickListener {
                tvOthers.isSelected = true
                tvWork.isSelected = false
                tvHome.isSelected = false
                textColorChange(tvHome, tvWork, tvOthers)
                addressType = tvOthers.text.toString()
            }
        }

    }


    private fun isValid(): Boolean {
        when {
            binding.etFullName.text.isNullOrEmpty() -> showToast("Please enter full name")
            binding.etEmailID.text.isNullOrEmpty() -> showToast("Please enter email id")
            binding.etEmailID.text.toString().isValidEmail()
                .not() -> showToast("Please enter valid email id")

            binding.etPINCode.text.isNullOrEmpty() -> showToast("Please enter pin code")
            binding.etAddress.text.isNullOrEmpty() -> showToast("Please enter address")
            binding.etLocalityTown.text.isNullOrEmpty() -> showToast("Please enter locality town")
            binding.etCityDistrict.text.isNullOrEmpty() -> showToast("Please enter city/district")
            binding.etState.text.isNullOrEmpty() -> showToast("Please enter state")

//            !binding.cbMakeThisDefaultAddress.isChecked -> showToast("Please make this default address")

            addressType.isNullOrEmpty() -> showToast("Please select address type")
            else -> return true
        }
        return false
    }

    private fun textColorChange(vararg textView: androidx.appcompat.widget.AppCompatTextView) {
        textView.forEach {
            if (it.isSelected) {
                it.setTextColor(resources.getColor(R.color.white))
            } else {
                it.setTextColor(resources.getColor(R.color.black))
            }
        }
    }

}
