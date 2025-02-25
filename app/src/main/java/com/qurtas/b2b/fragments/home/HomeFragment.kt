package com.qurtas.b2b.fragments.home

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.FeaturedCategoriesAdapter
import com.qurtas.b2b.adapter.RecommendedProductAdapter
import com.qurtas.b2b.adapter.ViewPageAdapter
import com.qurtas.b2b.databinding.FragmentHomeBinding
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.ui.SearchActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.moveActivity
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private val viewModelCategory: CategorySubCategoryViewModel by viewModels()
    private val viewModelHome: HomeViewModel by viewModels()

    private val autoScrollHandler = Handler(Looper.getMainLooper())
    private var autoScrollRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initControl()
        observer()
        binding.viewPager2.isVisible = false


    }

    private fun initView() {

        viewModelCategory.getCategoryList(SharedPreference.get(requireContext()).accessToken.toString())
        viewModelCategory.hitRecommendedProduct("Bearer " + SharedPreference.get(requireContext()).accessToken.toString())
        viewModelCategory.hitAllProduct("Bearer " + SharedPreference.get(requireContext()).accessToken.toString())


        autoScrollRunnable = object : Runnable {
            override fun run() {
                val itemCount = binding.viewPager2.adapter?.itemCount ?: return
                if (itemCount <= 1) return
                val nextItem = (binding.viewPager2.currentItem + 1) % itemCount


                binding.viewPager2.setCurrentItem(nextItem, true)
                autoScrollHandler.postDelayed(this, 3000L)
            }
        }


        //all product item
//        binding.rvAll.adapter = RecommendedProductAdapter {
////            moveActivity(ProductDetailsActivity())
//        }


        viewModelHome.banner("Bearer " + SharedPreference.get(requireContext()).accessToken)


        binding.tvUsername.text = buildString {
            append("Hi! ")
            append(SharedPreference.get(requireContext()).userName)
        }

        startAutoScroll()
    }


    private fun initControl() {

//        binding.tvSeeMore2.setOnClickListener { moveActivity(ProductActivity()) }
//        binding.tvSeeMore3.setOnClickListener { moveActivity(ProductActivity()) }
        binding.tvSearchBar.setOnClickListener { moveActivity(SearchActivity()) }



        binding.tvSeeMore.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(
                R.id.bottomNav
            ).selectedItemId = R.id.category
        }
    }

    private fun observer() {

        viewModelCategory.recommenedProductData.observe(viewLifecycleOwner){
            ProgressDialogUtils.getInstance().hideProgress()
            when(it){
                is ApiResult.Success -> {
                    binding.rvRecommendedProduct.adapter = RecommendedProductAdapter(it.data.data ?: arrayListOf(), onClickItem = {

                    })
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
            //all Recommended Product item

        }

        viewModelCategory.allProductData.observe(viewLifecycleOwner){
            ProgressDialogUtils.getInstance().hideProgress()
            when(it){
                is ApiResult.Success -> {
                    binding.rvAll.adapter = RecommendedProductAdapter(it.data.data ?: arrayListOf(), onClickItem = {
                    })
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
            //all Recommended Product item

        }


        viewModelHome.bannerResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.viewPager2.isVisible = it.data.data.isNotEmpty()
                    binding.viewPager2.adapter =
                        ViewPageAdapter(it.data.data, onItemClick = { categoryId ->
                            setFragmentResult(
                                "category_request",
                                bundleOf("category_id" to categoryId)
                            )
                            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId =
                                R.id.category
                        }, onItemTouch = {
                            when (it.action) {
                                MotionEvent.ACTION_DOWN -> {
                                    // Stop auto-scroll when the user interacts with the ViewPager
                                    stopAutoScroll()
                                    Log.d("TAG", "Stop Scroll")
                                    true
                                }

                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                    // Resume auto-scroll when the touch is released or canceled
                                    startAutoScroll()
                                    Log.d("TAG", "Start Scroll")
                                    true
                                }

                                else -> false
                            }
                        })
                    binding.dotsIndicator.attachTo(binding.viewPager2)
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






        viewModelCategory.allCategoryListResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.rvFeaturedCategories.adapter =
                        FeaturedCategoriesAdapter(it.data.data) { id ->
                            setFragmentResult("category_request", bundleOf("category_id" to id))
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

    private fun startAutoScroll() {

        autoScrollHandler.postDelayed(autoScrollRunnable!!, 3000)
    }

    private fun stopAutoScroll() {
        autoScrollRunnable?.let { autoScrollHandler.removeCallbacks(it) }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoScroll()
    }
}