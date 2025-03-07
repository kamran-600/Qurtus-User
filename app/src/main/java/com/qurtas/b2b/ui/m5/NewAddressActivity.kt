package com.qurtas.b2b.ui.m5

import android.os.Bundle
import android.text.InputFilter.LengthFilter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.AddToCardItemAdapter
import com.qurtas.b2b.adapter.ProductItemsYouMissedAdapter
import com.qurtas.b2b.databinding.ActivityNewAddressBinding
import com.qurtas.b2b.utils.emailInputFilter
import com.qurtas.b2b.utils.isValidEmail
import com.qurtas.b2b.utils.nameInputFilter
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.spaceInputFilter
import com.qurtas.b2b.utils.statusBarTransparent

class NewAddressActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNewAddressBinding

    private var addressType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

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

    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        handleAddressType()

        binding.btnAddAddress.setOnClickListener {
            if (isValid()) {
                onBackPressedDispatcher.onBackPressed()
            }
        }


    }

    private fun observer() {}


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
