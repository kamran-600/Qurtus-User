package com.qurtas.b2b.adapter


import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.databinding.MultipleImagesItemBinding

class ProductMultipleImageAdapter(
    private val imageList: ArrayList<String>,
    val onItemClick: (Int) -> Unit
) :
    RecyclerView.Adapter<ProductMultipleImageAdapter.ViewHolder>() {


    companion object {
        var selectedPosition = 0
    }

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
            Glide.with(root.context).load(imageList[position]).into(productImages)


            imgLayout.isSelected = position == selectedPosition
            root.setOnClickListener {
                if (selectedPosition != position) {
                    selectedPosition = position
                    notifyDataSetChanged()
                    onItemClick(position)

                }
            }

        }
    }

}
