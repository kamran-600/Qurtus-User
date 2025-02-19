package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemCategoryBinding
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.utils.SharedPreference

class CategoryAdapter(
    val categoryList: List<CategoryResponse.Data>, val selectedCategoryId: Int? = null,
    val onItemClick: (Int, String) -> Unit
) :
    RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    val position =
        categoryList.indexOf(categoryList.find { it.id == selectedCategoryId } ?: categoryList[0])

    private var selectedPosition = position

    inner class CategoryViewHolder(val binding: ListItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CategoryAdapter.CategoryViewHolder {
        return CategoryViewHolder(
            ListItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }


    override fun getItemCount(): Int {
        return categoryList.size
    }


    override fun onBindViewHolder(holder: CategoryAdapter.CategoryViewHolder, position: Int) {

        val item = categoryList[position]

        holder.binding.apply {

            Glide.with(root.context).load(item.image).into(ivCategory)
            tvCategoryName.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.name_ar else item.name_en


            llTop.isSelected = position == selectedPosition
            tvCategoryName.setTextColor(root.context.getColor(if (position == selectedPosition) R.color.project_color else R.color.black))
            root.setOnClickListener {
                if (selectedPosition != position) {
                    selectedPosition = position
                    notifyDataSetChanged()
                    onItemClick(item.id, item.name_en)
                }
            }


        }


    }

    fun selectFirstItem() {
        onItemClick(categoryList[selectedPosition].id, categoryList[selectedPosition].name_en)

    }
}