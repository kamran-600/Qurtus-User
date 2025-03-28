package com.qurtas.b2b.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemsMyOrdersBinding
import com.qurtas.b2b.dataclass.MyOrderResponse
import com.qurtas.b2b.utils.SharedPreference
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class MyOrderDetailsAdapter(
    private val myOrderList: List<MyOrderResponse.Data>,
    val clickOnTrackOrder: (orderId: Int) -> Unit,
    val clickOnCancelOrder: (orderId: Int) -> Unit,
    val onItemCLick: (orderId: Int) -> Unit,
) :
    RecyclerView.Adapter<MyOrderDetailsAdapter.MyOrderDetailsViewHolder>() {

    inner class MyOrderDetailsViewHolder(val binding: ListItemsMyOrdersBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrderDetailsViewHolder {
        return MyOrderDetailsViewHolder(
            ListItemsMyOrdersBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return myOrderList.size
    }

    override fun onBindViewHolder(holder: MyOrderDetailsViewHolder, position: Int) {
        val item = myOrderList[position]

        holder.binding.apply {
            if (item.order_details.isNotEmpty()) {

//     order_delivered_status enum           'pending','process','packed','shipped','out_for_delivery','failed_delivery','complete','cancelled','rejected','return'
//                'pending','process','packed  // show cancel order btn else hide

//        order_status enum        'pending','accepted','complete','cancelled','rejected','return'


                when (item.order_delivered_status) {
                    "pending", "process", "packed" -> {
                        tvCancelOrder.isVisible = true
                    }

                    else -> tvCancelOrder.isVisible = false
                }

//                when (item.order_delivered_status) {
                when (item.order_status) {
                   "pending", "accepted" /*"process"*/ -> {
                        ivOrderType.setImageResource(R.drawable.order_in_transit)
                        tvOrderType.text = "Order In Transit"
                        tvArrivedBy.text =
                            "Arriving By " + formatDate(item.order_details[0].updated_at)
                    }

                    "complete" -> {
                        ivOrderType.setImageResource(R.drawable.order_delivered)
                        tvOrderType.text = "Order Delivered"
                        tvArrivedBy.text =
                            "Arriving By " + formatDate(item.order_details[0].updated_at)
                        rateNow.isVisible = true
                        ratingBar.isVisible = true
                        tvTrackOrder.isVisible = false
//                        tvCancelOrder.isVisible = false
                    }

                    "cancelled", "rejected" -> {
                        ivOrderType.setImageResource(R.drawable.cancelled)
                        tvOrderType.text = "Order cancelled"
                        tvArrivedBy.text =
                            "delivered on " + formatDate(item.order_details[0].updated_at)
                        lineVisible.isVisible = true
                        tvTrackOrder.isVisible = false
//                        tvCancelOrder.isVisible = false
                    }

                    "return" -> {
                        ivOrderType.setImageResource(R.drawable.return_request)
                        tvOrderType.text = "Return requested"
                        tvArrivedBy.text =
                            "Pick up by " + formatDate(item.order_details[0].updated_at)
                        tvTrackOrder.text = "Track request"
                        tvCancelOrder.text = "Cancel return"
                    }
                }

                if (item.order_details[0].order_product.isNotEmpty()) {
                    Glide.with(root.context)
                        .load(item.order_details[0].order_product[0].image).into(productImage)
                }

                tvProductName.text =
                    if (SharedPreference.get(root.context).selectedLanguage == "ar") item.order_details[0].order_product[0].productName_ar else item.order_details[0].order_product[0].productName_en
                tvOrderDesc.text =
                    if (SharedPreference.get(root.context).selectedLanguage == "ar") item.order_details[0].order_product[0].description_ar else item.order_details[0].order_product[0].description_en

                tvPrice.text = item.order_details[0].price + " د.ع"
                tvPriceStrikethrough.text = item.order_details[0].order_product[0].mrp + " د.ع"
                tvPriceStrikethrough.paintFlags =
                    tvPriceStrikethrough.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                tvTrackOrder.setOnClickListener { clickOnTrackOrder(item.order_details[0].order_id) }
                tvCancelOrder.setOnClickListener { clickOnCancelOrder(item.order_details[0].order_id) }
                root.setOnClickListener { onItemCLick(item.order_details[0].order_id) }





            }

        }
    }

    fun formatDate(inputDate: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val outputFormat = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault())
        val date = inputFormat.parse(inputDate) ?: return "Invalid Date"
        return outputFormat.format(date)
    }
}