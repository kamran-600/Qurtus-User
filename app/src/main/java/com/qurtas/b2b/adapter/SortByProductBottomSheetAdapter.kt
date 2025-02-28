package com.qurtas.b2b.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ItemSortByProductBinding
import com.qurtas.b2b.dataclass.SortingListModelRequest

class SortByProductBottomSheetAdapter(
    private val sortingList: List<SortingListModelRequest>,
    var selectedPosition: Int,
    val onItemClicked: (Int) -> Unit
) : RecyclerView.Adapter<SortByProductBottomSheetAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: ItemSortByProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemSortByProductBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int = sortingList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = sortingList[position]

        holder.binding.apply {
            tvItemName.text = item.name
            if (position == selectedPosition) {
                tvItemName.setTextColor(Color.BLACK)
            } else {
                tvItemName.setTextColor(Color.parseColor("#5E7A7474"))
            }

            root.setOnClickListener {
                if (selectedPosition != position) {
                    val previousPosition = selectedPosition
                    selectedPosition = holder.absoluteAdapterPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onItemClicked(position)
                }
            }
        }
    }
}
