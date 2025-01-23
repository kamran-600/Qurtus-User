package com.qurtas.b2b.fragments.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentLoginBinding
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.fragments.signup.RegisterUserFragment
import com.qurtas.b2b.fragments.verifyotp.VerifyOtpFragment
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.Utils
import com.qurtas.b2b.utils.replaceFragment
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val loginViewModel: LoginViewModel by viewModels()
    private var countryCode: String = ""
    private var mobileNumber: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {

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
                if (etEnterMobileNumber.text.toString().length < 10) {
                    showToast(getString(R.string.please_enter_a_valid_mobile_number))
                } else if (ccp.selectedCountryCodeWithPlus.isEmpty()) {
                    showToast(getString(R.string.please_select_a_country_code))
                } else {
                    countryCode = ccp.selectedCountryCodeWithPlus
                    mobileNumber = etEnterMobileNumber.text.toString()
                    val loginRequest = LoginRequest(countryCode, mobileNumber)
                    loginViewModel.login(loginRequest)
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
                    showToast(it.data.message)
                    Prefs.putString(QurtasConstants.ID, it.data.data.id.toString())
                    val verifyOtpFragment = VerifyOtpFragment()
                    val bundle = Bundle()
                    bundle.putString(QurtasConstants.COUNTRY_CODE, countryCode)
                    bundle.putString(QurtasConstants.MOBILE_NUMBER, mobileNumber)
                    verifyOtpFragment.arguments = bundle
                    replaceFragment(verifyOtpFragment)
                    showLoading(false)
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                    showLoading(false)
                }

                is ApiResult.Error -> {
                    showLoading(false)
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    showLoading(true)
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

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}