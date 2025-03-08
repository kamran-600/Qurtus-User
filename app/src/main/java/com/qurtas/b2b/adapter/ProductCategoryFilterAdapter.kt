package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.FilterCategoryItemBinding
import com.qurtas.b2b.ui.m4.FilterActivity


class ProductCategoryFilterAdapter(
    private val list: List<FilterActivity.FilterDataModel>,
    private val onClickItem: (String) -> Unit
) : RecyclerView.Adapter<ProductCategoryFilterAdapter.ViewHolder>() {

    private var selectedPosition = 0

    init {
        if (list.isNotEmpty()) {
            onClickItem(list[selectedPosition].name)
        }
    }

    inner class ViewHolder(val binding: FilterCategoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            FilterCategoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            tvBrandName.text = list[position].name


            root.isSelected = (position == selectedPosition)

            root.setOnClickListener {
                if (selectedPosition != position) {
                    val previousPosition = selectedPosition
                    selectedPosition = position
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                }
                onClickItem(tvBrandName.text.toString())
            }
        }
    }
}
