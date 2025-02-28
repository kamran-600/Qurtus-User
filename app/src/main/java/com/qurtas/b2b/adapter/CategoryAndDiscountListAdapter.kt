package com.qurtas.b2b.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.FilterCategoryItemBinding
import com.qurtas.b2b.ui.m4.FilterActivity

class CategoryAndDiscountListAdapter(
    private val list: List<FilterActivity.FilterDataModel>,
    private val onClickItem: (List<String>) -> Unit
) : RecyclerView.Adapter<CategoryAndDiscountListAdapter.ViewHolder>() {

    private val selectedPositions = mutableSetOf<Int>()

    inner class ViewHolder(val binding: FilterCategoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            FilterCategoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.apply {
            tvBrandName.text = item.name
            tvBrandName.setTextColor(
                if (selectedPositions.contains(position)) Color.parseColor("#FF6600") else Color.parseColor(
                    "#80000000"
                )
            )

            root.setOnClickListener {
                if (selectedPositions.contains(position)) {
                    selectedPositions.remove(position)
                } else {
                    selectedPositions.add(position)
                }
                notifyItemChanged(position)
                val selectedBrands = selectedPositions.map { list[it].name }
                onClickItem(selectedBrands)
            }
        }
    }

    fun makeAllSelectedUnSelected() {
        if (selectedPositions.size == list.size) {
            selectedPositions.clear()
        } else {
            selectedPositions.clear()
            selectedPositions.addAll(list.indices)
        }
        notifyDataSetChanged()
    }
}
