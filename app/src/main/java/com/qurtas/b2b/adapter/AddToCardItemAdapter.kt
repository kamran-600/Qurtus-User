package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.AddToCardItemBinding
import com.qurtas.b2b.utils.showToast

class AddToCardItemAdapter : RecyclerView.Adapter<AddToCardItemAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AddToCardItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AddToCardItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return 4
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        var count = 0
        holder.binding.apply {
            tvCount.text = count.toString()

            tvPlus.setOnClickListener {
                if (count == 20) {
                    root.context.showToast("You can select only 20 product")
                    return@setOnClickListener
                }
                count++
                tvCount.text = count.toString()
            }
            tvMinus.setOnClickListener {
                if (count == 0) {
                    //item remove from cart
                    return@setOnClickListener
                }
                count--
                tvCount.text = count.toString()
            }
        }
    }
}
