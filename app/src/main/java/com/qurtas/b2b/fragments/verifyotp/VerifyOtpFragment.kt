package com.qurtas.b2b.fragments.verifyotp

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.databinding.FragmentVerifyOtpBinding
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.VerifyOtpRequest
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.Utils
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyOtpFragment : Fragment() {
    private var _binding: FragmentVerifyOtpBinding? = null
    private val binding get() = _binding!!
    private val verifyOtpViewModel: VerifyOtpViewModel by viewModels()
    private var countryCode: String? = null
    private var mobileNumber: String? = null
    private var timer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVerifyOtpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            countryCode = it.getString(QurtasConstants.COUNTRY_CODE)
            mobileNumber = it.getString(QurtasConstants.MOBILE_NUMBER)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {

            observeVerifyOtpResponse()
            observeResendOtpResponse()
            startTimer()

            if (tvResendOtpInTime.isEnabled) {
                tvResendOtpInTime.setOnClickListener {
                    if (!countryCode.isNullOrEmpty() && !mobileNumber.isNullOrEmpty()) {
                        val loginRequest = LoginRequest(countryCode!!, mobileNumber!!)
                        verifyOtpViewModel.resendOtp(loginRequest)
                    }
                }
            }

            tvResendOtp.text = Utils.getColoredSpannable(
                requireContext(),
                getString(R.string.did_not_receive_otp_resend_otp_in_90_seconds),
                getString(R.string.resend_otp_in_90_seconds),
                R.color.project_color,
                1.0f,
                true
            )
            btnSubmit.setOnClickListener {
                if (otpView.text.toString().length < 6) {
                    showToast(getString(R.string.please_enter_6_digit_otp))
                } else {
                    val verifyOtpRequest = VerifyOtpRequest(
                        Prefs.getString(QurtasConstants.ID, ""), otpView.text.toString()
                    )
                    verifyOtpViewModel.verifyOtp(verifyOtpRequest)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        _binding = null
    }

    private fun observeVerifyOtpResponse() {
        verifyOtpViewModel.verifyOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    Prefs.putString(QurtasConstants.ACCESS_TOKEN, it.data.data.access_token)
                    startActivity(Intent(requireContext(), MainActivity::class.java))
                    requireActivity().finish()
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
                btnSubmit.visibility = View.INVISIBLE
                progressBar.visibility = View.VISIBLE
            } else {
                btnSubmit.visibility = View.VISIBLE
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun observeResendOtpResponse() {
        verifyOtpViewModel.resendOtp.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResult.Success -> {
                    showToast(it.data.message)
                    showLoading(false)
                    startTimer()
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

    private fun startTimer() {
        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                binding.apply {
                    tvResendOtpInTime.isEnabled = false
                    tvResendOtpInTime.text =
                        getString(R.string.resend_otp_in_90_seconds, secondsRemaining.toString())
                }
            }

            override fun onFinish() {
                binding.apply {
                    tvResendOtpInTime.isEnabled = true
                    tvResendOtpInTime.text = getString(R.string.resend_otp)
                }
            }
        }
        timer?.start()
    }
}