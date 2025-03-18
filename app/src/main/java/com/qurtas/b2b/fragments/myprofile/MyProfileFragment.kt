package com.qurtas.b2b.fragments.myprofile

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.activity.LoginActivity
import com.qurtas.b2b.adapter.MyProfileAdapter
import com.qurtas.b2b.databinding.FragmentMyProfileBinding
import com.qurtas.b2b.dataclass.MyProfileItemDataClass
import com.qurtas.b2b.ui.m4.WishlistActivity
import com.qurtas.b2b.ui.m4.wallet.WalletActivity
import com.qurtas.b2b.ui.m5.SaveAddressOnProfileActivity
import com.qurtas.b2b.ui.m6.MyCreditsActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyProfileFragment : Fragment() {

    private var _binding: FragmentMyProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var myProfileAdapter: MyProfileAdapter
    private val myProfileViewModel: MyProfileViewModel by viewModels()
    private lateinit var sharedPreference: SharedPreference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreference = SharedPreference.get(requireContext())

        observeLogoutResponse()
        initView()
        initControl()




        binding.tvUserContact.text = sharedPreference.userPhoneNoWithCountryCode

        binding.tvUsername.text = sharedPreference.userName ?: "User Name"

    }


    private fun initView() {

        val profileItems = listOf(
            MyProfileItemDataClass(
                getString(R.string.wallet), resources.getDrawable(R.drawable.my_wallet)
            ),
            MyProfileItemDataClass(
                getString(R.string.my_credits), resources.getDrawable(R.drawable.my_credits)
            ),
            MyProfileItemDataClass(
                getString(R.string.refunds), resources.getDrawable(R.drawable.money)
            ),
            MyProfileItemDataClass(
                getString(R.string.terms_conditions),
                resources.getDrawable(R.drawable.terms_condition)
            ),
            MyProfileItemDataClass(
                getString(R.string.return_policy), resources.getDrawable(R.drawable.return_policy)
            ),
            MyProfileItemDataClass(
                getString(R.string.about_us), resources.getDrawable(R.drawable.about_us)
            ),
            MyProfileItemDataClass(
                getString(R.string.change_language),
                resources.getDrawable(R.drawable.change_language)
            ),
            MyProfileItemDataClass(
                getString(R.string.contact_us), resources.getDrawable(R.drawable.contact_us)
            ),
            MyProfileItemDataClass(
                getString(R.string.logout), resources.getDrawable(R.drawable.logout)
            ),
        )
        myProfileAdapter = MyProfileAdapter(requireContext(), profileItems) { item ->
            when (item.itemName) {
                getString(R.string.wallet) -> {
                    QurtasConstants.WALLET
                    startActivity(Intent(requireContext(), WalletActivity::class.java))
                }

                getString(R.string.logout) -> {
                    sharedPreference.isLoggedIn = "0"
                    sharedPreference.accessToken = ""
                    sharedPreference.removePreferences()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.putExtra("fromHome", "fromHome")
                    startActivity(intent)
                    requireActivity().finish()
                }

                getString(R.string.my_credits) -> {
                    moveActivity(MyCreditsActivity())
                }

                else -> null
            }
        }
        binding.rvItems.adapter = myProfileAdapter


    }

    private fun initControl() {

        Glide.with(requireContext()).load(sharedPreference.userProfile)
            .placeholder(R.drawable.profile).into(binding.ivUserImage)

        binding.clWishList.setOnClickListener {
            moveActivity(WishlistActivity())
        }

        binding.clSavedAddresses.setOnClickListener {
            moveActivity(SaveAddressOnProfileActivity())
        }


    }

    private fun observeLogoutResponse() {
        myProfileViewModel.logoutResponse.observe(viewLifecycleOwner) {
            when (it) {
                is ApiResult.Loading -> {
                }

                is ApiResult.Success -> {
                    showToast(it.data.message)
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}