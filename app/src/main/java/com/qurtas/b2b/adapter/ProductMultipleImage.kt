package com.qurtas.b2b.adapter


import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.databinding.MultipleImagesItemBinding

class ProductMultipleImage(val imageList: ArrayList<String>) :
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
        return imageList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            Glide.with(root.context).load(imageList[position]).into(productImage)
        }
    }

}
