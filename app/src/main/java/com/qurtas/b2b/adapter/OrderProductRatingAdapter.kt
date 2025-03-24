package com.qurtas.b2b.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.databinding.OrderProductRatingItemBinding
import com.qurtas.b2b.dataclass.SingleOrderDetailsResponse
import com.qurtas.b2b.utils.SharedPreference

class OrderProductRatingAdapter(private val orderProductForRaringList: ArrayList<SingleOrderDetailsResponse.Data.OrderDetail>?) :
    RecyclerView.Adapter<OrderProductRatingAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: OrderProductRatingItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            OrderProductRatingItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return orderProductForRaringList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = orderProductForRaringList?.get(position)
        val context = holder.itemView.context
        holder.binding.apply {
            if (item != null) {
                Glide.with(context).load(item.order_product[0].image).into(productImage)
                tvProductName.text =
                    if (SharedPreference.get(context).selectedLanguage == "ar") item.order_product[0].productName_ar else item.order_product[0].productName_en
                productReturnPolicy.text =
                    if (item.order_product[0].`return` == "0") item.order_product[0].days else item.order_product[0].days + " Days return available"
                tvQuantity.text = "Quantity : ${item.qty}"
                productPrice.text = item.order_product[0].selling_price + " د.ع"
                tvPriceStrikethrough.text = item.order_product[0].mrp + " د.ع"
                tvPriceStrikethrough.paintFlags =
                    tvPriceStrikethrough.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG



            }
        }
    }
}
