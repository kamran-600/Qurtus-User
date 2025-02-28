package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemHomeBinding
import com.qurtas.b2b.dataclass.RecommendedResponse
import com.qurtas.b2b.utils.SharedPreference

class RecommendedProductAdapter(
    val list: ArrayList<RecommendedResponse.Data>,
    val onClickItem: (String) -> Unit,
    val wishListOnClick: (String) -> Unit
) :
    RecyclerView.Adapter<RecommendedProductAdapter.HomeViewHolder>() {

    inner class HomeViewHolder(val binding: ListItemHomeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
        return HomeViewHolder(
            ListItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {

            if (SharedPreference.get(root.context).profileStatus == 1) {
                tvPrice.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvSold.isVisible = true
            }
            if (item.wishListStatus == 1) ivAddFavorite.setImageResource(R.drawable.heart_fill) else ivAddFavorite.setImageResource(
                R.drawable.heart
            )

            Glide.with(ivItemImage)
                .load(list[position].image)
                .placeholder(R.drawable.img)
                .into(ivItemImage)
            tvName.text = list[position].productName_en
            tvPrice.text = "${list[position].selling_price}د.ع "
            tvPriceStrikethrough.text = "${list[position].mrp} د.ع "

            root.setOnClickListener {
                onClickItem(list[position].product_id.toString())
            }
            ivAddFavorite.setOnClickListener {
                wishListOnClick(list[position].id.toString())
            }
        }
    }
}