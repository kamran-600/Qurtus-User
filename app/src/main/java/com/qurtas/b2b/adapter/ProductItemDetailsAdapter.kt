package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.ProductDetailDescriptionItemBinding
import com.qurtas.b2b.dataclass.ProductDetailsResponse
import com.qurtas.b2b.utils.SharedPreference

class ProductItemDetailsAdapter(val aboutDetailsList: List<ProductDetailsResponse.Data.SingleProductDetails.AboutDetail>) :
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

            if (SharedPreference.get(root.context).selectedLanguage == "ar") tvName.text = item.name_ar else tvName.text = item.name_en
            if (SharedPreference.get(root.context).selectedLanguage == "ar") tvNameValue.text = item.type_ar else tvNameValue.text = item.type_en

        }
    }


}
