package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.FeatureCategoriesItemBinding
import com.qurtas.b2b.dataclass.CategoryResponse
import com.qurtas.b2b.utils.SharedPreference

class FeaturedCategoriesAdapter(
    val catrgorylist: List<CategoryResponse.Data>, val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<FeaturedCategoriesAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: FeatureCategoriesItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            FeatureCategoriesItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return catrgorylist.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val itemPosition = catrgorylist[position]
        holder.binding.apply {

            


            if (SharedPreference.get(root.context).selectedLanguage == "ar") {
                tvItemName.text = itemPosition.name_ar
            } else {
                tvItemName.text = itemPosition.name_en
            }


            Glide.with(root.context).load(itemPosition.image).into(holder.binding.itemImg)


            root.setOnClickListener {
                onItemClick(itemPosition.id)
            }
        }
    }

}