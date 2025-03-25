package com.qurtas.b2b.fragments.home

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.AllProductAdapter
import com.qurtas.b2b.adapter.FeaturedCategoriesAdapter
import com.qurtas.b2b.adapter.RecommendedProductAdapter
import com.qurtas.b2b.adapter.ViewPageAdapter
import com.qurtas.b2b.databinding.FragmentHomeBinding
import com.qurtas.b2b.dataclass.AddOrRemoveWishlistRequest
import com.qurtas.b2b.fragments.category.CategorySubCategoryViewModel
import com.qurtas.b2b.ui.m4.SearchActivity
import com.qurtas.b2b.ui.m4.product_details.ProductActivity
import com.qurtas.b2b.ui.m4.product_details.ProductDetailsActivity
import com.qurtas.b2b.ui.m5.AddToCartActivity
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


    }

    private fun initView() {


        binding.tvFeaturedCategories.isVisible = false
        binding.tvSeeMore.isVisible = false
        binding.viewPager2.isVisible = false
        binding.recommendedProducts.isVisible = false
        binding.tvSeeMore2.isVisible = false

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




        viewModelHome.banner("Bearer " + SharedPreference.get(requireContext()).accessToken)

        binding.tvUsername.text = buildString {
            append("Hi! ")
            append(SharedPreference.get(requireContext()).userName)
        }

        startAutoScroll()
    }


    private fun initControl() {

        binding.ivCart.setOnClickListener { moveActivity(AddToCartActivity()) }

        binding.tvSeeMore2.setOnClickListener {
            startActivity(
                Intent(requireContext(), ProductActivity::class.java).putExtra(
                    "comeFrom",
                    "recommanded"
                )
            )
        }
        binding.tvSeeMore3.setOnClickListener {
            startActivity(
                Intent(requireContext(), ProductActivity::class.java).putExtra(
                    "comeFrom",
                    "allproduct"
                )
            )
        }
        binding.tvSearchBar.setOnClickListener { moveActivity(SearchActivity()) }



        binding.tvSeeMore.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(
                R.id.bottomNav
            ).selectedItemId = R.id.category
        }
    }

    private fun observer() {


        //wishlist  response
        viewModelHome.addRemoveWishListResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    viewModelCategory.hitRecommendedProduct(
                        "Bearer " + SharedPreference.get(
                            requireContext()
                        ).accessToken.toString()
                    )
                    viewModelCategory.hitAllProduct("Bearer " + SharedPreference.get(requireContext()).accessToken.toString())

                    showToast(it.data.message)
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


        viewModelCategory.recommenedProductData.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {

                    binding.recommendedProducts.isVisible = it.data.data!!.isNotEmpty()
                    binding.tvSeeMore2.isVisible = it.data.data.isNotEmpty()
                    binding.rvRecommendedProduct.adapter = RecommendedProductAdapter(
                        it.data.data ?: arrayListOf(),
                        onClickItem = { productId ->
                            startActivity(
                                Intent(
                                    requireContext(), ProductDetailsActivity::class.java
                                ).putExtra("productId", productId)
                            )
                        },
                        wishListOnClick = { productId ->
                            viewModelHome.addRemoveWishList(
                                "Bearer " + SharedPreference.get(requireContext()).accessToken.toString(),
                                request = AddOrRemoveWishlistRequest(product_id = productId),
                            )
                        },
                    )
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

        viewModelCategory.allProductData.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.rvAll.adapter = AllProductAdapter(it.data.data ?: arrayListOf(),
                        onClickItem = { productId ->
                            startActivity(
                                Intent(
                                    requireContext(), ProductDetailsActivity::class.java
                                ).putExtra("productId", productId)
                            )
                        },
                        wishListOnClick = { productId ->
                            viewModelHome.addRemoveWishList(
                                "Bearer " + SharedPreference.get(requireContext()).accessToken.toString(),
                                request = AddOrRemoveWishlistRequest(product_id = productId),
                            )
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
                                "category_request", bundleOf("category_id" to categoryId)
                            )
                            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId =
                                R.id.category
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
                    binding.tvFeaturedCategories.isVisible = it.data.data.isNotEmpty()
                    binding.tvSeeMore.isVisible = it.data.data.isNotEmpty()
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

        autoScrollHandler.postDelayed(autoScrollRunnable!!, 4000)
    }

    private fun stopAutoScroll() {
        autoScrollRunnable?.let { autoScrollHandler.removeCallbacks(it) }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoScroll()
    }
}