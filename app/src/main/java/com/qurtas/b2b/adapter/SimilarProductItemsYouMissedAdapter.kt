package com.qurtas.b2b.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemHomeBinding
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.utils.SharedPreference
import java.util.ArrayList

class SimilarProductItemsYouMissedAdapter(
    private val similarProductList: List<ProductDetailsResponse.Data.Similarproduct>?,
    val onAddFavoriteClick: (position: Int, notifyAdapter: () -> Unit) -> Unit,
    val onClickItem: (String) -> Unit
) :
    RecyclerView.Adapter<SimilarProductItemsYouMissedAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ListItemHomeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListItemHomeBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return similarProductList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = similarProductList?.get(position)
        holder.binding.apply {

            if (SharedPreference.get(root.context).profileStatus == 1) {
                tvPrice.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvPriceStrikethrough.isVisible = true
                tvSold.isVisible = true
            }

            if (item?.wishListStatus == 1) ivAddFavorite.setImageResource(R.drawable.heart_fill) else ivAddFavorite.setImageResource(
                R.drawable.heart
            )

            Glide.with(root.context).load(item?.image).into(ivItemImage)
            if (SharedPreference.get(root.context).selectedLanguage == "ar") {
                tvName.text = item?.productName_ar
            } else if (item != null) {
                tvName.text = item.productName_en
            }

            tvSold.text = "Sold ${item?.qtysold}"
            tvPrice.text = (item?.selling_price ?: "0") + " د.ع"
            tvPriceStrikethrough.text = item?.mrp
            tvItemDiscount.text = (item?.discount ?: "0") + "% OFF"
            tvItemCount.text =
                (item?.qty ?: "0") + " " + root.context.getString(R.string.units_left_hurry)

            root.setOnClickListener {
                onClickItem(item?.id.toString())
            }
            ivAddFavorite.setOnClickListener {
                onAddFavoriteClick(item!!.id) {
                    Log.d("TAG", "called in adapter")
                    if (item?.wishListStatus == 0) {
                        item.wishListStatus = 1
                    } else item?.wishListStatus = 0
                    notifyDataSetChanged()
                }
            }
        }
    }
}
