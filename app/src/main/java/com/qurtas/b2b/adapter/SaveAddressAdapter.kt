package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.SaveAddressItemBinding

class SaveAddressAdapter : RecyclerView.Adapter<SaveAddressAdapter.ViewHolder>() {
    var selectedPosition = -1

    inner class ViewHolder(val binding: SaveAddressItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            SaveAddressItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 4
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.binding.apply {

            root.isSelected = selectedPosition == position
            root.setOnClickListener {
                if (selectedPosition != -1) {
                    notifyItemChanged(selectedPosition)
                }
                selectedPosition = position
                notifyItemChanged(position)
            }


        }
    }
}
