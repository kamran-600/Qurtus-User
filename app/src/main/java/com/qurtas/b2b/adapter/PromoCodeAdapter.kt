package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.PromocodeItemBinding

class PromoCodeAdapter : RecyclerView.Adapter<PromoCodeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: PromocodeItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            PromocodeItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 8
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }
}
