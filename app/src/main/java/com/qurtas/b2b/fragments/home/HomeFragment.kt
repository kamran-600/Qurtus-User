package com.qurtas.b2b.fragments.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.qurtas.b2b.adapter.HomeAdapter
import com.qurtas.b2b.adapter.ViewPageAdapter
import com.qurtas.b2b.databinding.FragmentHomeBinding
import com.qurtas.b2b.dataclass.HomeResponseDataClass

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var homeAdapter: HomeAdapter
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {
            rvHome.layoutManager = StaggeredGridLayoutManager(2, LinearLayoutManager.HORIZONTAL)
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
            homeAdapter = HomeAdapter(list)
            rvHome.adapter = homeAdapter

            viewPager2.adapter = ViewPageAdapter()

        }
    }

    
    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}