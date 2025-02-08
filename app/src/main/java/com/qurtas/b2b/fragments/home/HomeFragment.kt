package com.qurtas.b2b.fragments.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.FeaturedCategoriesAdapter
import com.qurtas.b2b.adapter.HomeAdapter
import com.qurtas.b2b.adapter.ViewPageAdapter
import com.qurtas.b2b.databinding.FragmentHomeBinding
import com.qurtas.b2b.fragments.category.CategoryFragment
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CategorySubCategoryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initControll()
        observer()


    }

    private fun initView() {

        viewModel.getCategoryList(QurtasConstants.ACCESS_TOKEN)


        binding.rvHome.adapter = HomeAdapter()
        binding.rvAll.adapter = HomeAdapter()
        binding.viewPager2.adapter = ViewPageAdapter()
        binding.tvUsername.text = "Hi! " + SharedPreference.get(requireContext()).userName


    }

    private fun initControll() {
        binding.tvSeeMore.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId =
                R.id.category
        }

    }

    private fun observer() {
        viewModel.allCategoryListResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.rvFeaturedCategories.adapter = FeaturedCategoriesAdapter(it.data.data) {
                        requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId =
                            R.id.category
                    }
                }

                is ApiResult.APIError -> {
                    showToast(it.string)
                }

                is ApiResult.Error -> {
                    showToast(it.exception.message.toString())
                }

                is ApiResult.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
                }

            }

        }

    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}