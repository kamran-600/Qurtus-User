package com.qurtas.b2b.fragments.login

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.InputFilter.LengthFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentLoginBinding
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.fragments.signup.RegisterUserFragment
import com.qurtas.b2b.fragments.verifyotp.VerifyOtpFragment
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.Utils
import com.qurtas.b2b.utils.getLatLong
import com.qurtas.b2b.utils.replaceFragment
import com.qurtas.b2b.utils.showToast
import com.qurtas.b2b.utils.spaceInputFilter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val loginViewModel: LoginViewModel by viewModels()
    private var countryCode: String = ""
    private var mobileNumber: String = ""
    private val LOCATION_PERMISSION_REQUEST_CODE = 100
    lateinit var sharedPreference: SharedPreference


    private var backPressedTime: Long = 0
    private val backPressInterval = 2000

    private val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            val currentTime = System.currentTimeMillis()

            if (currentTime - backPressedTime < backPressInterval) {
                requireActivity().finish()
            } else {
                backPressedTime = currentTime
                Toast.makeText(
                    requireContext(),
                    "Press back again to exit",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        checkLocationPermission()
        callback.isEnabled = true
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        sharedPreference = SharedPreference.get(requireContext())

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {


            etEnterMobileNumber.filters = arrayOf(spaceInputFilter, LengthFilter(10))
            observeLoginResponse()
            tvRegisterUser.setOnClickListener {
                replaceFragment(RegisterUserFragment())
            }
            tvRegisterUser.text = Utils.getColoredSpannable(
                requireContext(),
                getString(R.string.don_t_have_an_account_create_one),
                getString(R.string.create_one),
                R.color.project_color,
                1.1f,
                true
            )
            btnContinue.setOnClickListener {
                if (isValidate()) {
                    countryCode = ccp.selectedCountryCodeWithPlus
                    mobileNumber = etEnterMobileNumber.text.toString()

                    // Get Lat-Long asynchronously
                    context?.getLatLong { lat, long ->
                        if (lat != null && long != null) {
                            val loginRequest = LoginRequest(
                                countryCode,
                                mobileNumber,
                                latitude = lat,
                                longitude = long
                            )

                            // Call API only after location is retrieved
                            loginViewModel.login(loginRequest)
                        } else {
                            // Handle location failure case
                            Toast.makeText(context, "Failed to get location", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
            }


//            Utils.showPermissionDialog(requireContext(), onPermissionGranted = {
//
//            }, onPermissionDenied = {
//
//            }, false
//            )
//            Utils.showPermissionDialog(requireContext(), onPermissionGranted = {
//
//            }, onPermissionDenied = {
//
//            }, true
//            )

        }
    }

    private fun observeLoginResponse() {
        loginViewModel.loginResponse.observe(viewLifecycleOwner) {

            when (it) {
                is ApiResult.Success -> {

                    sharedPreference.profileStatus = it.data.data.is_user_verified
                    sharedPreference.userName = it.data.data.name
                    sharedPreference.userProfile = it.data.data.profile_image
                    sharedPreference.userPhoneNoWithCountryCode =
                        it.data.data.country_code + "-" + it.data.data.mobile
                    showToast(it.data.message)
                    Prefs.putString(QurtasConstants.ID, it.data.data.id.toString())
                    val verifyOtpFragment = VerifyOtpFragment()
                    val bundle = Bundle()

                    bundle.putString(QurtasConstants.KEY, "login")
                    bundle.putString(QurtasConstants.COUNTRY_CODE, countryCode)
                    bundle.putString(QurtasConstants.MOBILE_NUMBER, mobileNumber)
                    verifyOtpFragment.arguments = bundle
                    replaceFragment(verifyOtpFragment)


                    ProgressDialogUtils.getInstance().hideProgress()

                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                    ProgressDialogUtils.getInstance().hideProgress()

                }

                is ApiResult.Error -> {
                    ProgressDialogUtils.getInstance().hideProgress()
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
                }
            }
        }
    }

    private fun showLoading(showLoading: Boolean) {
        binding.apply {
            if (showLoading) {
                btnContinue.visibility = View.INVISIBLE
                progressBar.visibility = View.VISIBLE
            } else {
                btnContinue.visibility = View.VISIBLE
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun isValidate(): Boolean {
        when {
            binding.etEnterMobileNumber.text.isNullOrEmpty() -> showToast(getString(R.string.please_enter_mobile_number))
//            binding.etEnterMobileNumber.text.toString().length < 5 -> showToast(getString(R.string.please_enter_a_valid_mobile_number))
            binding.ccp.selectedCountryCodeWithPlus.isEmpty() -> showToast(getString(R.string.please_select_a_country_code))
            else -> return true
        }
        return false
    }

    private fun permissionDialog(list: List<String>) {
        Utils.showPermissionDialog(requireContext(), onPermissionGranted = {

            ActivityCompat.requestPermissions(
                requireActivity(),
                list.toTypedArray(),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }, onPermissionDenied = {}, false)
    }

    private fun getDeniedPermissions(): List<String> {
        val permissionToRequest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val deniedPermissions = permissionToRequest.filter {
            ContextCompat.checkSelfPermission(
                requireContext(),
                it
            ) != PackageManager.PERMISSION_GRANTED
        }
        return deniedPermissions
    }


    private fun checkLocationPermission() {
        val deniedPermissions = getDeniedPermissions()
        if (deniedPermissions.isNotEmpty()) {
            permissionDialog(deniedPermissions)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}