package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ListItemCategoryItemsBinding
import com.qurtas.b2b.dataclass.CategoryDataClass

class CategoryItemAdapter(val list: List<CategoryDataClass>) :
    RecyclerView.Adapter<CategoryItemAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: ListItemCategoryItemsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListItemCategoryItemsBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }

}
