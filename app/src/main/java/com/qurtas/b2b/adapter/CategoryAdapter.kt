package com.qurtas.b2b.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemCategoryBinding
import com.qurtas.b2b.dataclass.CategoryDataClass

class CategoryAdapter(private val context: Context, private val list: List<CategoryDataClass>) :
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

    override fun onBindViewHolder(holder: CategoryAdapter.CategoryViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {
            Glide.with(context).load(item.itemImage).into(ivCategoryImage)
            ivItemName.text = item.itemHeading
            parentView.setOnClickListener {
                llTop.setBackgroundResource(R.drawable.rounded_border_orange)
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}