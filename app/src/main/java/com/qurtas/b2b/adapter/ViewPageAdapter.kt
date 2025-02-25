package com.qurtas.b2b.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.HomePageViewPagerItemBinding
import com.qurtas.b2b.dataclass.BannerResponse
import com.qurtas.b2b.utils.log

class ViewPageAdapter(
    val bannerList: List<BannerResponse.Data>,
    val onItemClick: (categoryId: Int) -> Unit,

) :
    RecyclerView.Adapter<ViewPageAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: HomePageViewPagerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            HomePageViewPagerItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return bannerList.size
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = bannerList[position]
        holder.binding.apply {
            Glide.with(root.context).load(item.banner).into(ivPoster)
        }

//        holder.binding.root.setOnTouchListener { _, event ->
//            onItemTouch(event)
//            false
//        }

        holder.binding.root.setOnClickListener {
            onItemClick(item.category_id)
        }


    }
}


/*
        holder.binding.root.setOnTouchListener { _, event ->
            return@setOnTouchListener onItemTouch(event)
        }

        holder.binding.root.setOnClickListener {
            onItemClick(item.category_id)
        }*/
