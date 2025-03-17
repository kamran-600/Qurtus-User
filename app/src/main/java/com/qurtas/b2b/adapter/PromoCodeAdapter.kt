package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.PromocodeItemBinding
import com.qurtas.b2b.dataclass.GetPromoCodeListResponse
import com.qurtas.b2b.utils.SharedPreference
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

class PromoCodeAdapter(
    private val promoCodeList: List<GetPromoCodeListResponse.Data>?,
    val onApplyCouponClick: (couponCode: String?) -> Unit
) :
    RecyclerView.Adapter<PromoCodeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: PromocodeItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            PromocodeItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return promoCodeList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = promoCodeList?.get(position)
        holder.binding.apply {

            tvVoucher.text = item?.coupon_code
            tvFirstPurchase.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item?.title_ar else item?.title_en

            tvValidUntilDate.text = formatValidUntil(item?.end_date)
            tvOfferOnCoupon.text =
                if (item?.discount_type == "1") item.discount_value.toDouble().roundToInt()
                    .toString() + "% off for your next order" else item?.discount_value?.toDouble()
                    ?.roundToInt().toString() + " flat off for your next order"

            btnApply.setOnClickListener {
                onApplyCouponClick(item?.coupon_code)
            }

        }

    }

    fun formatValidUntil(dateString: String?): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outputFormat = SimpleDateFormat("M.d.yy", Locale.US)
        return try {
            val date = inputFormat.parse(dateString)
            val formattedDate = outputFormat.format(date!!)
            """Valid Until $formattedDate"""
        } catch (e: Exception) {
            "Invalid Date Format"
        }
    }
}
