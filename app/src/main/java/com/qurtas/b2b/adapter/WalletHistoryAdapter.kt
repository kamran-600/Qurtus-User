package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.WalletHistoryItemBinding

class WalletHistoryAdapter() :
    RecyclerView.Adapter<WalletHistoryAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: WalletHistoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            WalletHistoryItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 50
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }

}
