package com.qurtas.b2b.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.qurtas.b2b.R
import com.qurtas.b2b.adapter.RecentSearchAdapter
import com.qurtas.b2b.adapter.RecommendedProductAdapter
import com.qurtas.b2b.adapter.SearchProductAdapter
import com.qurtas.b2b.databinding.ActivitySearchBinding
import com.qurtas.b2b.utils.statusBarTransparent

class SearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

        initView()
        initControl()
        observer()

    }

    private fun initView() {

        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.justifyContent = JustifyContent.FLEX_START
        binding.rvRecentSearch.layoutManager = layoutManager
        binding.rvRecentSearch.adapter = RecentSearchAdapter()


        binding.rvSearchProduct.adapter = SearchProductAdapter()
    }

    private fun initControl() {}

    private fun observer() {}

}