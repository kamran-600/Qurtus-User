package com.qurtas.b2b.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemHomeAllBinding
import com.qurtas.b2b.dataclass.ProductSearchResponse
import com.qurtas.b2b.utils.SharedPreference

class SearchProductAdapter(
    private val searchList: List<ProductSearchResponse.Data>,
    val onAddFavoriteCLick: (productId: String, notifyAdapter: () -> Unit) -> Unit,
    val onClickItem: (productId: String) -> Unit
) : RecyclerView.Adapter<SearchProductAdapter.HomeViewHolder>() {

    inner class HomeViewHolder(val binding: ListItemHomeAllBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
        return HomeViewHolder(
            ListItemHomeAllBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return searchList.size
    }

    override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {
        val item = searchList[position]
        holder.binding.apply {
            if (SharedPreference.get(root.context).userProfileStatus == 1) {
                tvPrice.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvSold.isVisible = true
            }
            Glide.with(root.context).load(item.image).into(ivItemImage)
            if (item.wishListStatus == 0) ivAddFavorite.setImageResource(R.drawable.heart) else ivAddFavorite.setImageResource(
                R.drawable.heart_fill
            )


            tvName.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.productName_ar
                else item.productName_en

            tvPrice.text = item.selling_price + " د.ع"
            tvPriceStrikethrough.text = item.mrp
            tvSold.text = "Sold ${item.qtysold}"
            tvItemDiscount.text = "${item.discount} % OFF"
            tvItemCount.text =
                (item.warehouse_Stock_quantity.update_unit ?: 0).toString() + " " + root.context.getString(R.string.units_left_hurry)


            ivAddFavorite.setOnClickListener {
                onAddFavoriteCLick(item.id.toString()) {
                    Log.d("TAG", "called in adapter")
                    if (item.wishListStatus == 0) {
                        item.wishListStatus = 1
                    } else item.wishListStatus = 0
                    notifyDataSetChanged()
                }
            }
            root.setOnClickListener {
                onClickItem(item.id.toString())
            }

        }
    }
}