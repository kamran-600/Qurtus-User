package com.qurtas.b2b.fragments.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.qurtas.b2b.adapter.CategoryAdapter
import com.qurtas.b2b.adapter.CategoryItemAdapter
import com.qurtas.b2b.databinding.FragmentCategoryBinding
import com.qurtas.b2b.dataclass.CategoryDataClass
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private val categoryViewModel: CategoryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.apply {
            val list = listOf(
                CategoryDataClass("Category 1", "Heading 1"),
                CategoryDataClass("Category 2", "Heading 2"),
                CategoryDataClass("Category 3", "Heading 3"),
                CategoryDataClass("Category 4", "Heading 4"),
                CategoryDataClass("Category 1", "Heading 1"),
                CategoryDataClass("Category 2", "Heading 2"),
                CategoryDataClass("Category 3", "Heading 3"),
                CategoryDataClass("Category 4", "Heading 4"),
                CategoryDataClass("Category 1", "Heading 1"),
                CategoryDataClass("Category 2", "Heading 2"),
                CategoryDataClass("Category 3", "Heading 3"),
                CategoryDataClass("Category 4", "Heading 4"),
                CategoryDataClass("Category 1", "Heading 1"),
                CategoryDataClass("Category 2", "Heading 2"),
                CategoryDataClass("Category 3", "Heading 3"),
                CategoryDataClass("Category 4", "Heading 4"),
                CategoryDataClass("Category 1", "Heading 1"),
                CategoryDataClass("Category 2", "Heading 2"),
                CategoryDataClass("Category 3", "Heading 3"),
                CategoryDataClass("Category 4", "Heading 4"),
            )
            rvCategory.adapter = CategoryAdapter(list)

            rvCategoryItems.adapter = CategoryItemAdapter(list)
        }
    }






    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}