package com.qurtas.b2b.fragments.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentLoginBinding
import com.qurtas.b2b.fragments.signup.CreateAccountFragment
import com.qurtas.b2b.fragments.verifyotp.VerifyOtpFragment
import com.qurtas.b2b.utils.Utils
import com.qurtas.b2b.utils.replaceFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {
            tvRegisterUser.setOnClickListener {
                replaceFragment(CreateAccountFragment())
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
//                if (etEnterMobileNumber.text.toString().length < 10) {
//                    showToast(getString(R.string.please_enter_a_valid_mobile_number))
//                } else if (ccp.selectedCountryCodeWithPlus.isEmpty()) {
//                    showToast(getString(R.string.please_select_a_country_code))
//                } else {
//                    loginViewModel.phoneNumber.value = etEnterMobileNumber.text.toString()
//                    loginViewModel.countryCode.value = ccp.selectedCountryCodeWithPlus
                replaceFragment(VerifyOtpFragment())
                //}
            }
            Utils.showPermissionDialog(requireContext(),
                onPermissionGranted = {

                }, onPermissionDenied = {

                }, false
            )
            Utils.showPermissionDialog(requireContext(),
                onPermissionGranted = {

                }, onPermissionDenied = {

                }, true
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}