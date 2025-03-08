package com.qurtas.b2b.fragments.selectlanguage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.pixplicity.easyprefs.library.Prefs
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FragmentSelectLanguageBinding
import com.qurtas.b2b.fragments.login.LoginFragment
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.replaceFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SelectLanguageFragment : Fragment() {

    private var _binding: FragmentSelectLanguageBinding? = null
    private val binding get() = _binding!!
    private var isEnglishSelected: Boolean = false
    private var isArabicSelected: Boolean = false
    private val sharedPreference by lazy {
        SharedPreference.get(requireContext())
    }
    private val viewModel: SelectLanguageViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSelectLanguageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.apply {

            clEnglish.setOnClickListener {
                isEnglishSelected = true
                clEnglish.setBackgroundResource(R.drawable.rounded_border_orange)
                arabic.setBackgroundResource(R.drawable.rounded_border_black)
                checkUk.setBackgroundResource(R.drawable.baseline_check_24_orange)
                checkIraq.setBackgroundResource(R.drawable.baseline_check_24)
            }
            clEnglish.performClick()
            /* arabic.setOnClickListener {
                 isArabicSelected = true
                 clEnglish.setBackgroundResource(R.drawable.rounded_border_black)
                 arabic.setBackgroundResource(R.drawable.rounded_border_orange)
                 checkIraq.setBackgroundResource(R.drawable.baseline_check_24_orange)
                 checkUk.setBackgroundResource(R.drawable.baseline_check_24)
             }*/
            btnContinue.setOnClickListener {
                if (isEnglishSelected || isArabicSelected) {
                    replaceFragment(LoginFragment())
                    sharedPreference.selectedLanguage = if (isEnglishSelected) "en" else "ar"
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}