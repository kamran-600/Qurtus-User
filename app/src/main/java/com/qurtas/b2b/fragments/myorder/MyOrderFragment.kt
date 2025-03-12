package com.qurtas.b2b.fragments.myorder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.qurtas.b2b.adapter.MyOrderDetailsAdapter
import com.qurtas.b2b.databinding.FragmentMyOrderBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyOrderFragment : Fragment() {

    private var _binding: FragmentMyOrderBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyOrderViewModel by viewModels()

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

        binding.rvMyOrders.adapter = MyOrderDetailsAdapter()
    }

    private fun initControl() {
        binding.ivNotification.setOnClickListener {
            binding.clFilter.isVisible = !binding.clFilter.isVisible
        }
    }

    private fun observer() {}


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}