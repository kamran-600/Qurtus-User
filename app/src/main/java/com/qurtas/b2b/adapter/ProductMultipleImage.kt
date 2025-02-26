package com.qurtas.b2b.adapter


import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.MultipleImagesItemBinding

class ProductMultipleImage :
    RecyclerView.Adapter<ProductMultipleImage.ViewHolder>() {
    inner class ViewHolder(val binding: MultipleImagesItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            MultipleImagesItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 4
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }

}
