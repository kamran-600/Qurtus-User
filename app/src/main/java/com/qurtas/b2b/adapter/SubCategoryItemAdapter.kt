package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.ListItemCategoryItemsBinding
import com.qurtas.b2b.dataclass.SubCategoryResponse
import com.qurtas.b2b.utils.SharedPreference

class SubCategoryItemAdapter(
    private val subCategoryList: List<SubCategoryResponse.Data>,
    val onItemClick: (subCategoryId: Int, categoryId: Int) -> Unit
) :
    RecyclerView.Adapter<SubCategoryItemAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: ListItemCategoryItemsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListItemCategoryItemsBinding.inflate(
                android.view.LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return subCategoryList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = subCategoryList[position]


        holder.binding.apply {

            if (SharedPreference.get(root.context).selectedLanguage == "ar") {
                itemName.text = item.name_ar
            } else {
                itemName.text = item.name_en
            }
            Glide.with(root.context).load(item.image).placeholder(R.mipmap.ic_launcher)
                .into(itemImg)

            root.setOnClickListener {
                onItemClick(item.id, item.categories_id)
            }
        }
    }

}
