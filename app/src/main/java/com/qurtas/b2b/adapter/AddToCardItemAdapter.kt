package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.AddToCardItemBinding
import com.qurtas.b2b.dataclass.CartDetailsShowResponse
import com.qurtas.b2b.dataclass.CartIncrementDecrementRequest
import com.qurtas.b2b.utils.SharedPreference
import com.qurtas.b2b.utils.showToast

class AddToCardItemAdapter(
    private val productList: List<CartDetailsShowResponse.Data.Product>,
    val itemIncrementDecrement: (itemId: Int, updateKey: String, qtyCount: Int) -> Unit
) :
    RecyclerView.Adapter<AddToCardItemAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: AddToCardItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AddToCardItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = productList[position]
//        var count = 1
        holder.binding.apply {
//            tvCount.text = count.toString()

            Glide.with(root.context).load(item.product_details.image)
                .placeholder(R.drawable.placeholder_img).into(productImage)
            tvProductName.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.product_details.productName_ar else item.product_details.productName_en
            productDescription.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.product_details.productName_ar else item.product_details.productName_en
            productVariant.text =
                item.product_details.product_feature.joinToString(", ") { it.name_en + " " + it.type_en }

            productReturnPolicy.text =
                if (item.product_details.`return` == "0") item.product_details.days else item.product_details.days + " Days return available"
//            productDeliveryDate.text=item.product_details.
            tvPriceStrikethrough.text =
                if (item.orderType == "carton") item.product_details.cartonmrp + " د.ع" else item.product_details.mrp + " د.ع"
            productPrice.text =
                if (item.orderType == "carton") (item.product_details.cartonsellingprice
                    ?: "0") + " د.ع" else (item.product_details.selling_price ?: "0") + " د.ع"

            tvCount.text =
                if (item.orderType == "carton") (item.qty / item.carter_qty).toString() else item.qty.toString()

            tvPlus.setOnClickListener {
                if (item.product_details.cart_qty_limit == (item.qty / item.carter_qty).toString()) {
                    if (item.orderType == "carton") root.context.showToast("You can only add ${item.product_details.cart_qty_limit} Product") else root.context.showToast(
                        "You can only add ${item.product_details.cart_qty_limit} Corton"
                    )
                    return@setOnClickListener
                }
                itemIncrementDecrement(item.id, "increment", item.qty)
                tvCount.text =
                    if (item.orderType == "carton") (item.qty / item.carter_qty).toString() else item.qty.toString()
            }
            tvMinus.setOnClickListener {
                itemIncrementDecrement(item.id, "decrement", item.qty)
                tvCount.text =
                    if (item.orderType == "carton") (item.qty / item.carter_qty).toString() else item.qty.toString()
            }
        }
    }
}
