package com.qurtas.b2b.ui.m4

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.qurtas.b2b.adapter.ProductMultipleImageAdapter
import com.qurtas.b2b.adapter.ViewPagerProductImagesAdapter
import com.qurtas.b2b.databinding.ActivityProductImagesBinding
import com.qurtas.b2b.utils.statusBarTransparentBlack
import com.qurtas.b2b.utils.viewPagerTransformation
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProductImagesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductImagesBinding

    private lateinit var pagerCallback: ViewPager2.OnPageChangeCallback

    private lateinit var imageList: ArrayList<String>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductImagesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparentBlack()


        initView()
        initControl()
        observer()

    }


    private fun initView() {
        imageList = intent.getStringArrayListExtra("imageList")!!

        binding.viewPagerProductImage.adapter = ViewPagerProductImagesAdapter(imageList)

        pagerCallback = object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.rvProductMultipleImage.smoothScrollToPosition(position)

                if (binding.viewPagerProductImage.currentItem == 0) {
                    binding.btnPrevious.visibility = View.INVISIBLE
                } else {
                    binding.btnPrevious.visibility = View.VISIBLE
                }
                if (binding.viewPagerProductImage.currentItem == imageList.size - 1) {
                    binding.btnNext.visibility = View.INVISIBLE
                } else {
                    binding.btnNext.visibility = View.VISIBLE
                }
                ProductMultipleImageAdapter.selectedPosition = position
                binding.rvProductMultipleImage.adapter?.notifyDataSetChanged()
            }
        }

        binding.viewPagerProductImage.registerOnPageChangeCallback(pagerCallback)


        binding.viewPagerProductImage.setPageTransformer { page, position ->
            viewPagerTransformation(
                page, position
            )
        }

        binding.rvProductMultipleImage.adapter =
            ProductMultipleImageAdapter(imageList) { position ->
                binding.viewPagerProductImage.setCurrentItem(position, true)
                val layoutManager =
                    binding.rvProductMultipleImage.layoutManager as LinearLayoutManager
                val lastVisible = layoutManager.findLastVisibleItemPosition()
                val firstVisible = layoutManager.findFirstVisibleItemPosition()
                if (position == lastVisible) {
                    val targetPos =
                        (position + 1).coerceAtMost(binding.rvProductMultipleImage.adapter!!.itemCount - 1)
                    binding.rvProductMultipleImage.smoothScrollToPosition(targetPos)
                }
                if (position == firstVisible && position > 0) {
                    val targetPos =
                        (position - 1).coerceAtMost(binding.rvProductMultipleImage.adapter!!.itemCount - 1)
                    binding.rvProductMultipleImage.smoothScrollToPosition(targetPos)

                }
            }
    }


    private fun initControl() {
        binding.ivBack.setOnClickListener { finish() }

        binding.btnNext.setOnClickListener {
            if (binding.viewPagerProductImage.currentItem < imageList.size - 1) {
                binding.viewPagerProductImage.currentItem += 1
            }
        }

        // Handle Previous Button Click
        binding.btnPrevious.setOnClickListener {

            if (binding.viewPagerProductImage.currentItem > 0) {
                binding.viewPagerProductImage.currentItem -= 1
            }
        }

    }

    private fun observer() {


    }

    override fun onDestroy() {
        super.onDestroy()
        binding.viewPagerProductImage.unregisterOnPageChangeCallback(pagerCallback)
    }


}