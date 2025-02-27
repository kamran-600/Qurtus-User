package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.AddToCardItemBinding

class AddToCardItemAdapter : RecyclerView.Adapter<AddToCardItemAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AddToCardItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AddToCardItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return 7
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }
}
