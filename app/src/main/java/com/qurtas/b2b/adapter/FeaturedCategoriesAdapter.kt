package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.FeatureCategoriesItemBinding

class FeaturedCategoriesAdapter(val onItemClick: (Int) -> Unit) :
    RecyclerView.Adapter<FeaturedCategoriesAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: FeatureCategoriesItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            FeatureCategoriesItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 50
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.root.setOnClickListener {
            onItemClick(position)
        }
    }

}