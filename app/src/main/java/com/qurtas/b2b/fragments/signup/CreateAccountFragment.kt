package com.qurtas.b2b.fragments.signup

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentCreateAccountBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.utils.moveToPreviousPage
import com.qurtas.b2b.utils.replaceFragment
import com.qurtas.b2b.utils.showToast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CreateAccountFragment : Fragment() {

    private var _binding: FragmentCreateAccountBinding? = null
    private val binding get() = _binding!!
    private val createAccountViewModel: CreateAccountViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {
            tvGetUpdateOnWhatsapp.text = com.qurtas.b2b.utils.Utils.getColoredSpannable(
                requireContext(),
                getString(R.string.number_is_also_available_on_whatsapp_get_latest_updates),
                getString(R.string.get_latest_updates),
                R.color.project_color,
                1f,
                false
            )
            acceptTheTermsCondition.text = com.qurtas.b2b.utils.Utils.getColoredSpannable(
                requireContext(),
                getString(R.string.accept_the_terms_conditions),
                getString(R.string.terms_conditions),
                R.color.project_color,
                1f,
                false
            )
            tvAlreadyHaveAccountSignup.text = com.qurtas.b2b.utils.Utils.getColoredSpannable(
                requireContext(),
                getString(R.string.already_have_an_account_sign_up),
                getString(R.string.sign_up),
                R.color.project_color,
                1.1f,
                false
            )
            btnContinue.setOnClickListener {
                if (validateFields()) {
                    createAccountViewModel.fullName.value = etFullName.text.toString()
                    createAccountViewModel.businessName.value = etBusinessName.text.toString()
                    createAccountViewModel.mobileNumber.value = etEnterMobileNumber.text.toString()
                    createAccountViewModel.emailId.value = etEnterEmailId.text.toString()
                    showDialog()
                }
            }
            tvAlreadyHaveAccountSignup.setOnClickListener {
                replaceFragment(LoginFragment())
            }
        }
        moveToPreviousPage(LoginFragment())
    }


    private fun showDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_account_verified)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        lifecycleScope.launch {
            delay(2000)
            dialog.dismiss()
        }
    }

    private fun validateFields(): Boolean {
        binding.apply {
            return when {
                etFullName.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_full_name))
                    false
                }

                etBusinessName.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_business_name))
                    false
                }

                etEnterMobileNumber.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_mobile_number))
                    false
                }

                etEnterEmailId.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_enter_email_id))
                    false
                }

                !checkboxTermsCondition.isChecked -> {
                    showToast(getString(R.string.please_accept_terms_and_conditions))
                    false
                }

                else -> true
            }
        }
    }
}