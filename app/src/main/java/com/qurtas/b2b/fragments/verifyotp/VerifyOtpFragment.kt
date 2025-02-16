package com.qurtas.b2b.fragments.verifyotp

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.replace
import androidx.fragment.app.viewModels
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.DemoActivity
import com.qurtas.b2b.activity.MainActivity
import com.qurtas.b2b.databinding.DialogLocationPermissionBinding
import com.qurtas.b2b.databinding.FragmentVerifyOtpBinding
import com.qurtas.b2b.databinding.SuccessDialogBinding
import com.qurtas.b2b.dataclass.LoginRequest
import com.qurtas.b2b.dataclass.ResendOtpRequest
import com.qurtas.b2b.dataclass.VerifyOtpRequest
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.fragments.signup.RegisterUserFragment
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.Utils
import com.qurtas.b2b.utils.moveToPreviousPage
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyOtpFragment : Fragment() {
    private var _binding: FragmentVerifyOtpBinding? = null
    private val binding get() = _binding!!
    private val verifyOtpViewModel: VerifyOtpViewModel by viewModels()
    private var countryCode: String? = null
    private var mobileNumber: String? = null
    private var key: String? = null
    private var timer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVerifyOtpBinding.inflate(inflater, container, false)
        return binding.root
    }


    private val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            when (key) {
                "login" -> requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, LoginFragment()).commit()

                "signup" -> requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, RegisterUserFragment()).commit()

                else -> requireActivity().supportFragmentManager.popBackStack()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            countryCode = it.getString(QurtasConstants.COUNTRY_CODE)
            key = it.getString(QurtasConstants.KEY)
            mobileNumber = it.getString(QurtasConstants.MOBILE_NUMBER)
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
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
                        val otpVerificationRequest = ResendOtpRequest(countryCode!!, mobileNumber!!)
                        verifyOtpViewModel.resendOtp(otpVerificationRequest)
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
                    showToast(getString(R.string.please_enter_otp))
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
        callback.remove()
    }

    private fun observeVerifyOtpResponse() {
        verifyOtpViewModel.verifyOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResult.Success -> {
                    Prefs.putString(QurtasConstants.ACCESS_TOKEN, it.data.data.access_token)
                    SharedPreference.get(requireContext()).accessToken = it.data.data.access_token
                    SharedPreference.get(requireContext()).profileStatus =
                        it.data.data.is_user_verified

                    showLoading(false)
                    when (key) {
                        "login" -> {
                            startActivity(Intent(requireContext(), MainActivity::class.java))
                            requireActivity().finish()
                        }

                        "signup" -> openSuccessDialog()
                        else -> {}
                    }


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
        timer = object : CountDownTimer(90000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                binding.apply {
                    tvResendOtpInTime.isEnabled = false
                    val msg =
                        getString(R.string.resend_otp_in_90_seconds, secondsRemaining.toString())
                    val spannableString = SpannableString(msg).apply {
                        setSpan(UnderlineSpan(), 0, msg.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    tvResendOtpInTime.text = spannableString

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


    private fun openSuccessDialog() {
        val dialogBinding = SuccessDialogBinding.inflate(LayoutInflater.from(context))
        val dialog = Dialog(requireContext())
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogBinding.tvMsg.isVisible = true
        dialog.show()
        dialogBinding.tvOk.setOnClickListener {
            Handler(Looper.getMainLooper()).postDelayed({
                dialog.dismiss()
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, LoginFragment()).commit()
            }, 1000)
        }
    }


}