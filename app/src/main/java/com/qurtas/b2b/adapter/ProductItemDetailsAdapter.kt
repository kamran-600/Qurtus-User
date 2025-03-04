package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ProductDetailDescriptionItemBinding
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.utils.SharedPreference

class ProductItemDetailsAdapter(val aboutDetailsList: List<ProductDetailsResponse.Data.SingleProductDetails.Productdetail>) :
    RecyclerView.Adapter<ProductItemDetailsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ProductDetailDescriptionItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ProductDetailDescriptionItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return aboutDetailsList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = aboutDetailsList[position]
        holder.binding.apply {

            tvName.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.name_ar else item.name_en
            tvNameValue.text =
                if (SharedPreference.get(root.context).selectedLanguage == "ar") item.type_ar else item.type_en

        }
    }


}
