package com.qurtas.b2b.fragments.myorder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.faltenreich.skeletonlayout.Skeleton
import com.faltenreich.skeletonlayout.createSkeleton
import com.qurtas.b2b.adapter.MyOrderDetailsAdapter
import com.qurtas.b2b.databinding.FragmentMyOrderBinding
import com.qurtas.b2b.ui.m6.OrderDetailActivity
import com.qurtas.b2b.utils.moveActivity
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MyOrderFragment : Fragment() {

    private var _binding: FragmentMyOrderBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyOrderViewModel by viewModels()
    private lateinit var skeleton: Skeleton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initControl()
        observer()

    }


    private fun initView() {
        skeleton = binding.rvMyOrders.createSkeleton()
        filterDialogHide()
        setupFilterSelection()
        setupRecyclerView()
    }

    private fun initControl() {
        binding.root.setOnClickListener { filterDialogHide() }
        binding.ivFilter.setOnClickListener { toggleFilterVisibility() }
    }


    private fun observer() {}

    private fun setupRecyclerView() {
        binding.rvMyOrders.adapter = MyOrderDetailsAdapter { position ->
            filterDialogHide()
            moveActivity(OrderDetailActivity())
        }
    }

    private fun toggleFilterVisibility() {
        binding.clFilter.apply {
            if (isVisible) animateVisibility(false) else animateVisibility(true)
        }
    }

    private fun filterDialogHide() {
        if (binding.clFilter.isVisible) binding.clFilter.animateVisibility(false)
    }

    private fun View.animateVisibility(show: Boolean) {
        val fromScale = if (show) 0f else 1f
        val toScale = if (show) 1f else 0f
        val scaleAnim = ScaleAnimation(
            fromScale, toScale, fromScale, toScale,
            Animation.RELATIVE_TO_SELF, 1f,
            Animation.RELATIVE_TO_SELF, 0f
        ).apply {
            duration = 700
            interpolator = AccelerateDecelerateInterpolator()
            fillAfter = true
        }
        startAnimation(scaleAnim)
        isVisible = show
    }

    private fun setupFilterSelection() {
        val defaultColor = ContextCompat.getColor(requireContext(), android.R.color.darker_gray)
        val selectedColor = ContextCompat.getColor(requireContext(), android.R.color.black)

        listOf(
            binding.tvAll, binding.tvOngoing, binding.tvDelivered,
            binding.tvCancelled, binding.tvReturn
        ).apply {
            forEach { textView ->
                textView.setOnClickListener {
                    forEach { it.setTextColor(defaultColor) }
                    textView.setTextColor(selectedColor)
                    filterDialogHide()
                }
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}