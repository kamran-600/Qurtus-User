package com.qurtas.b2b.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.adapter.DiscountListAdapter.ViewHolder
import com.qurtas.b2b.databinding.FilterCategoryItemBinding
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log


class CategoryListAdapter(
    private val list: List<CategoryResponse.Data>,
    private var selectedPosition: Int = -1,
    private val onClickItem: (Int) -> Unit
) : RecyclerView.Adapter<CategoryListAdapter.ViewHolder>() {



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
            tvBrandName.text = item.name_en
            tvBrandName.setTextColor(
                if (selectedPosition == position) Color.parseColor("#FF6600") else Color.parseColor(
                    "#80000000"
                )
            )
            log(selectedPosition.toString())

            root.setOnClickListener {
                if (selectedPosition != position) {
                    val prevSelectedPosition = selectedPosition
                    selectedPosition = holder.absoluteAdapterPosition
                    notifyItemChanged(prevSelectedPosition)
                    notifyItemChanged(selectedPosition)
                    onClickItem(item.id)
                }
            }
        }
    }

    fun clearAll() {
        val prevSelectedPosition = selectedPosition
        selectedPosition = -1
        onClickItem(0)
        notifyItemChanged(prevSelectedPosition)
    }
}
