package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemHomeAllBinding
import com.qurtas.b2b.dataclass.WishListDisplayResponse
import com.qurtas.b2b.utils.SharedPreference

class WishListAdapter(
    private val wishList: List<WishListDisplayResponse.Data>,
    private val onAddFavoriteClick: (productId: String) -> Unit,
    private val onClickItem: (productId: String) -> Unit
) : RecyclerView.Adapter<WishListAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ListItemHomeAllBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListItemHomeAllBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return wishList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = wishList[position]
        holder.binding.apply {
            ivAddFavorite.setImageResource(R.drawable.heart_fill)
            if (SharedPreference.get(root.context).userProfileStatus == 1) {
                tvPrice.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvSold.isVisible = true
            }

            if (item.product.isNotEmpty()) {
                val productItem = item.product[0]

                Glide.with(root.context).load(productItem.image).into(ivItemImage)

                tvName.text =
                    if (SharedPreference.get(root.context).selectedLanguage == "ar") productItem.productName_ar
                    else productItem.productName_en

                tvPrice.text = productItem.selling_price + " د.ع"
                tvPriceStrikethrough.text = productItem.mrp
                tvSold.text = "Sold ${productItem.qtysold}"
                tvItemDiscount.text = "${(productItem.discount ?: "0")} % OFF"
                tvItemCount.text = (productItem.warehouse_Stock_quantity.update_unit
                    ?: 0).toString() + " " + root.context.getString(R.string.units_left_hurry)



                ivAddFavorite.setOnClickListener {
                    onAddFavoriteClick(productItem.id.toString())
                }

                root.setOnClickListener {
                    onClickItem(productItem.id.toString())
                }


            } else {
                // Handle empty product list case
            }
        }
    }
}
