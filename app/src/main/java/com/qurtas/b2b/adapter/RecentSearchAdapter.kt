package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.RecentlySearchItemBinding
import com.qurtas.b2b.dataclass.ProductHistoryDisplayResponse

class RecentSearchAdapter(
    private val searchList: List<ProductHistoryDisplayResponse.Data>,
    private val onItemCLick: (name: String) -> Unit,
    private val onClearItem: (id: String) -> Unit
) :
    RecyclerView.Adapter<RecentSearchAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: RecentlySearchItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            RecentlySearchItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return searchList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = searchList[position]
        with(holder.binding) {
            tvSearchItem.text = item.name

            ivCloseIcon.setOnClickListener {
                onClearItem(item.id.toString())
            }
            root.setOnClickListener {
                onItemCLick(item.name.toString())
            }
        }
    }
}