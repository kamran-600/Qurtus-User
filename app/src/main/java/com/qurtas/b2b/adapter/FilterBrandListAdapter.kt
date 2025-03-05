package com.qurtas.b2b.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.FilterCategoryItemBinding
import com.qurtas.b2b.dataclass.ProductBrandListResponse
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.log

class FilterBrandListAdapter(
    private val brandList: List<ProductBrandListResponse.Data>,
    private val selectedPositions: MutableList<Int> = mutableListOf(),
    private val onClickItem: (List<Int>) -> Unit
) : RecyclerView.Adapter<FilterBrandListAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: FilterCategoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            FilterCategoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int = brandList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = brandList[position]

        holder.binding.apply {
            tvBrandName.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.name_en else item.name_en
            tvBrandName.setTextColor(
                if (selectedPositions.contains(position)) {
                    Color.parseColor("#FF6600")
                } else Color.parseColor(
                    "#80000000"
                )
            )
            log("${selectedPositions} \ncontains : $position +${selectedPositions.contains(position)}")


            root.setOnClickListener {
                if (selectedPositions.contains(position)) {
                    selectedPositions.remove(position)
                } else {
                    selectedPositions.add(position)
                }
                notifyItemChanged(position)
                val selectedBrands = selectedPositions.map { brandList[it].id }
                onClickItem(selectedBrands)
            }
        }
    }

    fun makeAllSelectedUnSelected() {
        if (selectedPositions.size == brandList.size) {
            selectedPositions.clear()
        } else {
            selectedPositions.clear()
            selectedPositions.addAll(brandList.indices)
        }
        val selectedBrands = selectedPositions.map { brandList[it].id }
        onClickItem(selectedBrands)
        notifyDataSetChanged()
    }

    fun clearAll() {
        selectedPositions.clear()
        val selectedBrands = selectedPositions.map { brandList[it].id }
        onClickItem(selectedBrands)
        notifyDataSetChanged()
    }
}
