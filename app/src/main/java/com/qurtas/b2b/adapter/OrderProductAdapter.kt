package com.qurtas.b2b.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.databinding.OrderProductSingleItemBinding
import com.qurtas.b2b.dataclass.SingleOrderDetailsResponse
import com.qurtas.b2b.utils.SharedPreference

class OrderProductAdapter(
    private val orderProductList: List<SingleOrderDetailsResponse.Data.OrderDetail>,
) :
    RecyclerView.Adapter<OrderProductAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: OrderProductSingleItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            OrderProductSingleItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return orderProductList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = orderProductList[position]
        val context = holder.itemView.context
        holder.binding.apply {

            Glide.with(context).load(item.order_product[0].image).into(productImage)

            tvProductName.text =
                if (SharedPreference.get(context).selectedLanguage == "ar") item.order_product[0].productName_ar else item.order_product[0].productName_en
            productPrice.text = item.order_product[0].selling_price + " د.ع"
            tvPriceStrikethrough.text = item.order_product[0].mrp + " د.ع"
            tvProductQuantity.text = "Quantity: " + item.qty
            tvPriceStrikethrough.paintFlags =
                tvPriceStrikethrough.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            productReturnPolicy.isVisible = item.order_product[0].`return` != "0"
            productReturnPolicy.text = if (item.order_product[0].`return` == "0") item.order_product[0].days else item.order_product[0].days + " Days return available"

        }
    }


}
