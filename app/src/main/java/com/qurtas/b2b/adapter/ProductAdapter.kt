package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemHomeAllBinding
import com.qurtas.b2b.dataclass.ProductBySubCategoryResponse
import com.qurtas.b2b.dataclass.ProductSearchResponse
import com.qurtas.b2b.utils.SharedPreference

class ProductAdapter(
    val itemList: List<ProductBySubCategoryResponse.Data>,
    val clickOnWishList: (productId: String) -> Unit,
    val onClickItem: (productId: String) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: ListItemHomeAllBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListItemHomeAllBinding.inflate(
                android.view.LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = itemList[position]

        with(holder.binding) {
            Glide.with(root.context).load(item.image).into(ivItemImage)
            if (SharedPreference.get(root.context).selectedLanguage == "ar") {
                tvName.text = item.productName_ar
            } else tvName.text = item.productName_en

            tvSold.text = "Sold " + item.qtysold
            tvPrice.text = item.selling_price + " د.ع"
            tvPriceStrikethrough.text = item.mrp
            tvItemCount.text =
                (item.qty ?: "0") + " " + root.context.getString(R.string.units_left_hurry)
            tvItemDiscount.text = "${(item.discount ?: "0")} % OFF"


            if (item.wishListStatus == 1) ivAddFavorite.setImageResource(R.drawable.heart_fill) else ivAddFavorite.setImageResource(
                R.drawable.heart
            )

            if (SharedPreference.get(root.context).profileStatus == 1) {
                tvPrice.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvSold.isVisible = true
            }

            ivAddFavorite.setOnClickListener {
                clickOnWishList(item.id.toString())
            }

            root.setOnClickListener {
                onClickItem(item.id.toString())
            }
        }
    }

}




