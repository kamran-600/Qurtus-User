package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ListItemsMyOrdersBinding

class MyOrderDetailsAdapter(val onItemClicked: (position: Int) -> Unit) :
    RecyclerView.Adapter<MyOrderDetailsAdapter.MyOrderDetailsViewHolder>() {

    inner class MyOrderDetailsViewHolder(val binding: ListItemsMyOrdersBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrderDetailsViewHolder {
        return MyOrderDetailsViewHolder(
            ListItemsMyOrdersBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return 9
    }

    override fun onBindViewHolder(holder: MyOrderDetailsViewHolder, position: Int) {
        holder.binding.apply {
            root.setOnClickListener { onItemClicked(position) }
        }
    }
}