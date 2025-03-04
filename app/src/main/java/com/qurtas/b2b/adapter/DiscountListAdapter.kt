package com.qurtas.b2b.adapter

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.FilterCategoryItemBinding
import com.qurtas.b2b.ui.m4.FilterActivity
import com.qurtas.b2b.utils.log

class DiscountListAdapter(
    private val list: List<FilterActivity.FilterDataModel>,
    private var selectedPosition  : Int = -1,
    private val onClickItem: (String) -> Unit
) : RecyclerView.Adapter<DiscountListAdapter.ViewHolder>() {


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
                if (selectedPosition == position) Color.parseColor("#FF6600") else Color.parseColor(
                    "#80000000"
                )
            )

            root.setOnClickListener {
                if (selectedPosition != position) {
                    val prevSelectedPosition = selectedPosition
                    selectedPosition = holder.absoluteAdapterPosition
                    notifyItemChanged(prevSelectedPosition)
                    notifyItemChanged(selectedPosition)
                    onClickItem(item.name.filter { it.isDigit() })
                }
            }
        }
    }


    fun clearAll() {
        val prevSelectedPosition = selectedPosition
        selectedPosition = -1
        onClickItem("")
        notifyItemChanged(prevSelectedPosition)
    }
}
