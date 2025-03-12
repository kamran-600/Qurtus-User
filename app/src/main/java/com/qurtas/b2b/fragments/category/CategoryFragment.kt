package com.qurtas.b2b.fragments.category

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import com.qurtas.b2b.adapter.CategoryAdapter
import com.qurtas.b2b.adapter.SubCategoryItemAdapter
import com.qurtas.b2b.databinding.FragmentCategoryBinding
import com.qurtas.b2b.dataclass.SubCategoryRequest
import com.qurtas.b2b.ui.m4.SearchActivity
import com.qurtas.b2b.ui.m4.product_details.ProductActivity
import com.qurtas.b2b.ui.m5.AddToCartActivity
import com.qurtas.b2b.utils.ApiResult
import com.qurtas.b2b.utils.ProgressDialogUtils
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log
import com.qurtas.b2b.utils.moveActivity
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
        initControl()
        observer()

    }

    private fun initView() {

        //hit api
        viewModel.getCategoryList(SharedPreference.get(requireContext()).accessToken.toString())

    }

    private fun initControl() {
        binding.editTextSearch.setOnClickListener { moveActivity(SearchActivity()) }
        binding.ivCart.setOnClickListener { moveActivity(AddToCartActivity()) }
    }

    private fun observer() {
        var categoryId = 0
        setFragmentResultListener("category_request") { _, bundle ->
            categoryId = bundle.getInt("category_id")
        }
        viewModel.allCategoryListResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()

            when (it) {
                is ApiResult.Success -> {
                    val categoryList = it.data.data


                    if (categoryList.isNotEmpty()) {

                        val adapter = CategoryAdapter(categoryList, categoryId) { id, name ->
                            viewModel.getSubCategoryList(
                                SharedPreference.get(requireContext()).accessToken.toString(),
                                request = SubCategoryRequest(category_id = id)
                            )
                            binding.tvCategoryName.text = name
                        }

                        binding.rvCategory.adapter = adapter
                        adapter.selectFirstItem()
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




        viewModel.allSubCategoryListResponse.observe(viewLifecycleOwner) {
            ProgressDialogUtils.getInstance().hideProgress()
            when (it) {
                is ApiResult.Success -> {
                    binding.tvDataNotFound.isVisible = it.data.data.isEmpty()
                    binding.rvCategoryItems.adapter =
                        SubCategoryItemAdapter(it.data.data) { subCategoryId: Int, categoryId: Int ->
                            SharedPreference.get(requireContext()).categoryId = categoryId
                            SharedPreference.get(requireContext()).subCategoryId = subCategoryId

                            startActivity(
                                Intent(requireContext(), ProductActivity::class.java)
                                    .putExtra("subCategoryId", subCategoryId)
                                    .putExtra("categoryId", categoryId)
                            )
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