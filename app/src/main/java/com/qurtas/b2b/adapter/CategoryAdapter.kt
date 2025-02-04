package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemCategoryBinding
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.utils.SharedPreference

class CategoryAdapter(val categoryList: List<CategoryResponse.Data>) :
    RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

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
            if (SharedPreference.get(root.context).selectedLanguage == "ar") {
                tvCategoryName.text = item.name_ar
            } else {
                tvCategoryName.text = item.name_en
            }
            Glide.with(root.context).load(item.image).into(ivCategory)



            parentView.setOnClickListener {
                llTop.setBackgroundResource(R.drawable.rounded_border_orange)
            }
        }
    }


}