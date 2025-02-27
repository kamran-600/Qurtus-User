package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.databinding.ProductImageViewPagerItemBinding

class ViewPagerProductImagesAdapter(val imagesList: ArrayList<String>) :
    RecyclerView.Adapter<ViewPagerProductImagesAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: ProductImageViewPagerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ProductImageViewPagerItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return imagesList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val imageItem = imagesList[position]
        holder.binding.apply {
            Glide.with(root.context).load(imageItem).into(viewPagerProductImage)
        }
    }

}
