package com.qurtas.b2b.fragments.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.qurtas.b2b.adapter.CategoryAdapter
import com.qurtas.b2b.adapter.CategoryItemAdapter
import com.qurtas.b2b.databinding.FragmentCategoryBinding
import com.qurtas.b2b.ui.wallet.CategorySubCategoryViewModel
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.QurtasConstants
import com.qurtas.b2b.utils.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CategorySubCategoryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initControll()
        observer()




        binding.rvCategoryItems.adapter = CategoryItemAdapter()

    }

    private fun initView() {

        //hit api
        viewModel.getCategoryList(QurtasConstants.ACCESS_TOKEN)

    }

    private fun initControll() {}

    private fun observer() {
        viewModel.allCategoryListResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()

            when (it) {
                is ApiResult.Success -> {
                    binding.rvCategory.adapter = CategoryAdapter(it.data.data)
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