package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ProductDescriptionItemBinding
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.utils.SharedPreference

class ProductDescriptionAdapter(private val productDescriptionList: List<ProductDetailsResponse.Data.SingleProductDetails.Aboutproduct>) :
    RecyclerView.Adapter<ProductDescriptionAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: ProductDescriptionItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ProductDescriptionItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return productDescriptionList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = productDescriptionList[position]
        with(holder.binding) {
            val titleHtml = HtmlCompat.fromHtml(
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.about_ar else item.about_en,
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )
            tvTitle.text = titleHtml


        }

    }
}