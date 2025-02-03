package com.qurtas.b2b.fragments.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.replace
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.FeaturedCategoriesAdapter
import com.qurtas.b2b.adapter.HomeAdapter
import com.qurtas.b2b.adapter.ViewPageAdapter
import com.qurtas.b2b.databinding.FragmentHomeBinding
import com.qurtas.b2b.dataclass.HomeResponseDataClass
import com.qurtas.b2b.fragments.category.CategoryFragment

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val homeViewModel: HomeViewModel by viewModels()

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
        binding.apply {

            rvFeaturedCategories.adapter = FeaturedCategoriesAdapter {
               requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.category
            }


            val list = listOf(
                HomeResponseDataClass("Item 1", 10, 3.0f),
                HomeResponseDataClass("Item 2", 20, 4f),
                HomeResponseDataClass("Item 3", 30, 5f),
                HomeResponseDataClass("Item 4", 40, 4.5f),
                HomeResponseDataClass("Item 1", 10, 3.0f),
                HomeResponseDataClass("Item 2", 20, 4f),
                HomeResponseDataClass("Item 3", 30, 5f),
                HomeResponseDataClass("Item 4", 40, 4.5f),
                HomeResponseDataClass("Item 1", 10, 3.0f),
                HomeResponseDataClass("Item 2", 20, 4f),
                HomeResponseDataClass("Item 3", 30, 5f),
                HomeResponseDataClass("Item 4", 40, 4.5f),
                HomeResponseDataClass("Item 1", 10, 3.0f),
                HomeResponseDataClass("Item 2", 20, 4f),
                HomeResponseDataClass("Item 3", 30, 5f),
                HomeResponseDataClass("Item 4", 40, 4.5f),
            )
            rvHome.adapter = HomeAdapter(list)
            viewPager2.adapter = ViewPageAdapter()


        }
    }

    private fun initControll() {

    }

    private fun observer() {

    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}