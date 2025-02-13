package com.qurtas.b2b.adapter

import android.content.SharedPreferences
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ListItemHomeBinding
import com.qurtas.b2b.dataclass.HomeResponseDataClass
import com.qurtas.b2b.utils.SharedPreference

class HomeAdapter(val onClickItem: (Int) -> Unit) :
    RecyclerView.Adapter<HomeAdapter.HomeViewHolder>() {

    inner class HomeViewHolder(val binding: ListItemHomeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
        return HomeViewHolder(
            ListItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {
        holder.binding.apply {

            if (SharedPreference.get(root.context).profileStatus == 1) {
                tvPrice.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvSold.isVisible = true
            }
            root.setOnClickListener {
                onClickItem(position)
            }
        }
    }
}