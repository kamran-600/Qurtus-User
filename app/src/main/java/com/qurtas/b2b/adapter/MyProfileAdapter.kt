package com.qurtas.b2b.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemMyProfileBinding
import com.qurtas.b2b.dataclass.MyProfileItemDataClass

class MyProfileAdapter(
    private val context: Context,
    private val list: List<MyProfileItemDataClass>,
    private val onItemClick: (MyProfileItemDataClass) -> Unit
) : RecyclerView.Adapter<MyProfileAdapter.ViewHolder>() {

    class ViewHolder(val binding: ListItemMyProfileBinding) : RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListItemMyProfileBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {
            ivItemIcon.setImageDrawable(item.itemIcon)
            tvItemName.text = item.itemName
            itemView.setOnClickListener {
                onItemClick(item)
            }
            if (item.itemName == context.getString(R.string.logout)) {
                tvItemName.setTextColor(context.resources.getColor(R.color.red))
            }
            if (item.itemName == context.getString(R.string.terms_conditions)) {
                tvStaticContent.isVisible = true
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}