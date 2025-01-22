package com.qurtas.b2b.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.FragmentMyOrderBinding
import com.qurtas.b2b.dataclass.MyOrderDetailsDataClass

class MyOrderDetailsAdapter(
    private val context: Context, private val list: List<MyOrderDetailsDataClass>
) : RecyclerView.Adapter<MyOrderDetailsAdapter.MyOrderDetailsViewHolder>() {

    inner class MyOrderDetailsViewHolder(val binding: FragmentMyOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrderDetailsViewHolder {
        return MyOrderDetailsViewHolder(
            FragmentMyOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyOrderDetailsViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {

        }
    }
}