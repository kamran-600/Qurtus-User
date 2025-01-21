package com.qurtas.b2b.fragments.verifyotp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.databinding.FragmentVerifyOtpBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.utils.Utils
import com.qurtas.b2b.utils.moveToPreviousPage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyOtpFragment : Fragment() {

    private var _binding: FragmentVerifyOtpBinding? = null
    private val binding get() = _binding!!
    private val verifyOtpViewModel: VerifyOtpViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVerifyOtpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {
            tvResendOtp.text = Utils.getColoredSpannable(
                requireContext(),
                getString(R.string.did_not_receive_otp_resend_otp_in_90_seconds),
                getString(R.string.resend_otp_in_90_seconds),
                R.color.project_color,
                1.0f,
                true
            )
            btnSubmit.setOnClickListener {
//                if (otpView.text.toString().length < 6) {
//                    showToast(getString(R.string.please_enter_6_digit_otp))
//                } else {
                startActivity(Intent(requireActivity(), MainActivity::class.java))
                //}
            }
        }
        //  On back press move to previous page
        moveToPreviousPage(LoginFragment())
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}